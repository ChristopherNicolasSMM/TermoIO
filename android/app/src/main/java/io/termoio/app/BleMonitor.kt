package io.termoio.app

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.os.SystemClock
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Cliente GATT de bancada: telemetria e configuração protegida.
 * Todas as transições ocorrem na thread principal; callbacks antigos são descartados.
 * O serviço foreground é responsável pela continuidade fora da Activity.
 */
@SuppressLint("MissingPermission")
internal class BleMonitor(private val context: Context, private val slot:String="discovery") {
    private val prefs=context.getSharedPreferences("ble_monitor_"+slot,Context.MODE_PRIVATE)
    private var desired:String?=null
    private var generation=0
    private var attempts=0
    private var lastRecord=0L
    private var operationGeneration=0
    private var continuous=false
    private var subscribedAt=0L
    private var lastFailure:String?=null
    private val historyWorker=java.util.concurrent.Executors.newSingleThreadExecutor()
    private val historyDb=LocalDatabase(context)
    private val handler = Handler(Looper.getMainLooper())
    private val adapter get() = context.getSystemService(BluetoothManager::class.java)?.adapter
    private val found = linkedMapOf<String, BluetoothDevice>()
    private var scan: ScanCallback? = null
    private var gatt: BluetoothGatt? = null
    private var state = "idle"
    private var reading: BleProtocol.Reading? = null
    private var receivedAt = 0L
    private val service = UUID.fromString(BleProtocol.SERVICE)
    private val characteristic = UUID.fromString(BleProtocol.TELEMETRY)
    private val configUuid=UUID.fromString(ConfigPacket.CONFIG)
    private val writeUuid=UUID.fromString(ConfigPacket.WRITE)
    private var pendingNonce:ByteArray?=null
    private val resultUuid=UUID.fromString(ConfigPacket.RESULT)
    private var operation="idle"
    private var configSnapshot:JSONObject?=null
    private var pendingConfig:ByteArray?=null
    private var configResult="idle"
    private val cccd = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    fun permissions(): Array<String> = if (Build.VERSION.SDK_INT >= 31)
        arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        else arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)

    fun permitted() = permissions().all { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    fun startScan() {
        check(permitted()) { "Permissão BLE ausente" }
        disconnect()
        val scanner = adapter?.bluetoothLeScanner ?: error("Bluetooth indisponível")
        found.clear()
        state = "scanning"
        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                handler.post { if (scan === this) found[result.device.address] = result.device }
            }
            override fun onScanFailed(errorCode: Int) {
                handler.post { if (scan === this) { stopScan(); state = "scan_error_$errorCode" } }
            }
        }
        scan = callback
        try {
            scanner.startScan(listOf(ScanFilter.Builder().setServiceUuid(ParcelUuid(service)).build()),
                ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), callback)
        } catch (e: Exception) { scan = null; state = "scan_error"; throw e }
        handler.postDelayed({ if (scan === callback) stopScan() }, 10000)
    }

    fun stopScan() {
        val callback = scan ?: return
        scan = null
        try { adapter?.bluetoothLeScanner?.stopScan(callback) } catch (_: SecurityException) {}
        if (state == "scanning") state = "idle"
    }

    fun devices(): JSONArray = JSONArray().apply {
        found.forEach { (address, device) ->
            put(JSONObject().put("address",address).put("name",
                if (permitted()) device.name ?: "TermoIO BLE" else "TermoIO BLE"))
        }
    }

    fun connect(address: String) {
        check(permitted())
        val device = found[address] ?: error("Dispositivo não descoberto")
        disconnect()
        desired=address
        prefs.edit().putString("address",address).apply()
        try{open(device)}catch(e:Exception){fail("connect_error");throw e}
    }

    fun connectKnown(address:String){
        check(permitted());disconnect();desired=address
        prefs.edit().putString("address",address).apply()
        try{open(adapter?.getRemoteDevice(address)?:error("Bluetooth indisponível"))}catch(e:Exception){fail("connect_error");throw e}
    }
    private fun open(device:BluetoothDevice){
        state = "connecting"
        val connection = device.connectGatt(context,false,callback,BluetoothDevice.TRANSPORT_LE)
            ?: error("Falha ao iniciar GATT")
        gatt = connection
        handler.postDelayed({ if (gatt === connection && state != "subscribed") fail("connection_timeout") }, 15000)
    }

    private val callback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            handler.post {
                if (gatt !== g) return@post
                if (status != BluetoothGatt.GATT_SUCCESS || newState == BluetoothProfile.STATE_DISCONNECTED) {
                    fail("disconnected"); return@post
                }
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    state = "discovering"
                    try { if (!g.discoverServices()) fail("discovery_error") } catch (_: SecurityException) { fail("permission_revoked") }
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            handler.post {
                if (gatt !== g) return@post
                val c = g.getService(service)?.getCharacteristic(characteristic)
                val descriptor = c?.getDescriptor(cccd)
                if (status != BluetoothGatt.GATT_SUCCESS || c == null || descriptor == null) {
                    fail("protocol_not_found"); return@post
                }
                try {
                    if (!g.setCharacteristicNotification(c,true)) { fail("notification_error"); return@post }
                    // API antiga para preservar Android 8; operação serial até confirmação CCCD.
                    @Suppress("DEPRECATION")
                    descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    @Suppress("DEPRECATION")
                    if (!g.writeDescriptor(descriptor)) fail("subscription_error")
                } catch (_: SecurityException) { fail("permission_revoked") }
            }
        }

        @Deprecated("Compatibilidade Android 8 a 12")
        override fun onCharacteristicRead(g:BluetoothGatt,c:BluetoothGattCharacteristic,status:Int){
            @Suppress("DEPRECATION")
            acceptRead(g,c.uuid,c.value?.clone()?:byteArrayOf(),status)
        }
        override fun onCharacteristicRead(g:BluetoothGatt,c:BluetoothGattCharacteristic,value:ByteArray,status:Int){
            acceptRead(g,c.uuid,value.clone(),status)
        }
        override fun onCharacteristicWrite(g:BluetoothGatt,c:BluetoothGattCharacteristic,status:Int){
            handler.post {
                if(gatt!==g||c.uuid!=writeUuid||operation!="write")return@post
                if(status!=BluetoothGatt.GATT_SUCCESS){operation="idle";configResult="unknown";pendingConfig=null;pendingNonce=null;return@post}
                operation="ack"
                handler.postDelayed({if(gatt===g&&operation=="ack")readAck(g)},500)
                timeout(g,"ack")
            }
        }
        override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            handler.post {
                if (gatt !== g || descriptor.uuid != cccd) return@post
                if (status == BluetoothGatt.GATT_SUCCESS) { state = "subscribed"; attempts=0; subscribedAt=SystemClock.elapsedRealtime(); watchLink(g) } else fail("subscription_error")
            }
        }

        @Deprecated("Compatibilidade Android 8 a 12")
        override fun onCharacteristicChanged(g: BluetoothGatt, c: BluetoothGattCharacteristic) {
            @Suppress("DEPRECATION")
            val data = c.value?.clone() ?: return
            accept(g,c.uuid,data)
        }

        override fun onCharacteristicChanged(g: BluetoothGatt, c: BluetoothGattCharacteristic, value: ByteArray) {
            accept(g,c.uuid,value.clone())
        }
    }

    // Uma conexão silenciosa também é falha, mesmo sem callback de desconexão.
    private fun watchLink(g:BluetoothGatt){
        handler.postDelayed({
            if(gatt===g&&state=="subscribed"){
                val base=if(receivedAt!=0L)receivedAt else subscribedAt
                if(SystemClock.elapsedRealtime()-base>15000)fail("telemetry_timeout")
                else watchLink(g)
            }
        },5000)
    }
    fun setContinuous(value:Boolean){continuous=value}
    fun isContinuous()=continuous
    private fun accept(g: BluetoothGatt, uuid: UUID, data: ByteArray) {
        handler.post {
            if (gatt !== g || uuid != characteristic) return@post
            val decoded = BleProtocol.decode(data)
            reading = decoded
            receivedAt = if (decoded == null) 0 else SystemClock.elapsedRealtime()
            val t=decoded?.temperature
            val address=desired
            if(state=="subscribed"&&t!=null&&address!=null&&(lastRecord==0L||receivedAt-lastRecord>=60000)){
                lastRecord=receivedAt
                val stamp=System.currentTimeMillis()
                historyWorker.execute {
                    try{historyDb.recordPhysical(address,t,stamp)}catch(e:Exception){android.util.Log.e("TermoIO","Histórico físico indisponível",e)}
                }
            }
        }
    }

    // Uma operação GATT por vez. Leitura protegida aciona o pareamento Android.
    fun pair(){
        val g=gatt?:error("Sem conexão")
        check(state=="subscribed"&&operation=="idle")
        if(g.device.bondState!=BluetoothDevice.BOND_BONDED)check(g.device.createBond())
    }
    fun readConfig(){
        val g=gatt?:error("Sem conexão")
        check(state=="subscribed"&&operation=="idle")
        check(g.device.bondState==BluetoothDevice.BOND_BONDED)
        val c=g.getService(service)?.getCharacteristic(configUuid)?:error("Firmware sem configuração")
        configSnapshot=null;configResult="reading";operation="read"
        if(!g.readCharacteristic(c)){operation="idle";error("Leitura não iniciada")}
        timeout(g,"read")
    }
    fun saveConfig(args:JSONObject){
        val g=gatt?:error("Sem conexão")
        check(state=="subscribed"&&operation=="idle"&&g.device.bondState==BluetoothDevice.BOND_BONDED)
        val c=g.getService(service)?.getCharacteristic(writeUuid)?:error("Atualize firmware para escrita transacional")
        val packet=ConfigPacket.encode(args)
        check(configSnapshot!=null) {"Leia a configuração primeiro"}
        val nonce=ByteArray(4).also{java.security.SecureRandom().nextBytes(it)}
        pendingNonce=nonce;pendingConfig=packet;configResult="pending";operation="write"
        @Suppress("DEPRECATION")
        c.value=packet+nonce
        @Suppress("DEPRECATION")
        if(!g.writeCharacteristic(c)){operation="idle";pendingConfig=null;configResult="unknown";error("Escrita não iniciada")}
        timeout(g,"write")
    }
    private fun timeout(g:BluetoothGatt, expected:String){
        val ticket=++operationGeneration
        handler.postDelayed({if(gatt===g&&operation==expected&&operationGeneration==ticket){
            configResult="unknown";fail("config_timeout")
        }},10000)
    }
    private fun readAck(g:BluetoothGatt){
        val c=g.getService(service)?.getCharacteristic(resultUuid)
        if(c==null||!g.readCharacteristic(c)){configResult="unknown";fail("ack_error");return}
    }
    private fun acceptRead(g:BluetoothGatt,uuid:UUID,data:ByteArray,status:Int){
        handler.post {
            if(gatt!==g)return@post
            if(status!=BluetoothGatt.GATT_SUCCESS){operation="idle";configResult="unknown";pendingConfig=null;return@post}
            if(uuid==configUuid&&operation=="read"){
                configSnapshot=try{ConfigPacket.decode(data)}catch(_:Exception){null}
                configResult=if(configSnapshot!=null)"read" else "unknown"
                operation="idle"
            } else if(uuid==configUuid&&operation=="verify"){
                val wanted=pendingConfig
                configSnapshot=try{ConfigPacket.decode(data)}catch(_:Exception){null}
                // Confirmação requer ACK correspondente e releitura do estado.
                configResult=if(wanted!=null&&data.contentEquals(wanted))"verified_state" else "unknown"
                pendingConfig=null;operation="idle"
            } else if(uuid==resultUuid&&operation=="ack"){
                val wanted=pendingConfig
                if(wanted!=null&&data.size==5&&pendingNonce?.contentEquals(data.copyOfRange(1,5))==true){
                    // ACK da transação atual: reler estado efetivo antes de informar sucesso.
                    if(data[0].toInt()!=1){configResult="rejected";pendingConfig=null;operation="idle";return@post}
                    val c=g.getService(service)?.getCharacteristic(configUuid)
                    operation="verify"
                    if(c==null||!g.readCharacteristic(c)){configResult="unknown";pendingConfig=null;operation="idle"}
                    else timeout(g,"verify")
                } else {
                    // O ACK pode não estar pronto: leitura posterior, sem reenviar a escrita.
                    handler.postDelayed({if(gatt===g&&operation=="ack")readAck(g)},400)
                }
            }
        }
    }
    fun status(): JSONObject {
        val fresh = state == "subscribed" && receivedAt != 0L && SystemClock.elapsedRealtime()-receivedAt <= 5000
        return JSONObject().put("state",state).put("fresh",fresh)
            .put("temperature",if (fresh) reading?.temperature ?: JSONObject.NULL else JSONObject.NULL)
            .put("sequence",if (fresh) reading?.sequence ?: JSONObject.NULL else JSONObject.NULL)
            .put("raw",if(fresh) reading?.raw ?: JSONObject.NULL else JSONObject.NULL)
            .put("offset",if(fresh) reading?.offset ?: JSONObject.NULL else JSONObject.NULL)
            .put("target",if(fresh) reading?.target ?: JSONObject.NULL else JSONObject.NULL)
            .put("demand",if(fresh) reading?.demand ?: JSONObject.NULL else JSONObject.NULL)
            .put("fault",if(fresh) reading?.fault ?: JSONObject.NULL else JSONObject.NULL)
            .put("waiting",if(fresh) reading?.waiting ?: JSONObject.NULL else JSONObject.NULL)
            .put("bonded",try{gatt?.device?.bondState==BluetoothDevice.BOND_BONDED}catch(_:SecurityException){false})
            .put("config",configSnapshot ?: JSONObject.NULL).put("configResult",configResult).put("operation",operation)
            .put("continuous",continuous).put("lastFailure",lastFailure ?: JSONObject.NULL)
            .put("address",desired ?: JSONObject.NULL)
            .put("remembered",prefs.getString("address",null) ?: JSONObject.NULL)
            .put("authenticated",false)
    }

    // Reconexão somente ao endereço selecionado; nunca reaplicar comandos.
    fun restore(){
        val address=prefs.getString("address",null)?:return
        if(desired!=null||!permitted())return
        desired=address
        scheduleRetry()
    }
    private fun scheduleRetry(){
        val address=desired?:return
        val token=++generation
        val wait=(2000L shl attempts.coerceAtMost(4)).coerceAtMost(30000L)
        attempts++
        state="reconnecting"
        handler.postDelayed({
            if(generation==token&&desired==address){
                try{check(permitted());open(adapter?.getRemoteDevice(address)?:error("Bluetooth indisponível"))}
                catch(_:Exception){scheduleRetry()}
            }
        },wait)
    }
    private fun fail(reason: String) { closeLink(); lastFailure=reason; state=reason; scheduleRetry() }

    fun disconnect() {
        desired=null;generation++;attempts=0
        prefs.edit().remove("address").apply()
        closeLink()
    }
    fun shutdown(){
        desired=null;generation++;closeLink()
        handler.removeCallbacksAndMessages(null)
        historyWorker.execute{historyDb.close()}
        historyWorker.shutdown()
    }
    private fun closeLink() {
        stopScan()
        val old = gatt
        gatt = null; reading = null; receivedAt = 0; lastRecord=0; state = "idle"
        operationGeneration++;operation="idle";pendingConfig=null;configSnapshot=null;configResult="unknown"
        try { old?.disconnect() } catch (_: SecurityException) {}
        try { old?.close() } catch (_: SecurityException) {}
    }
}
