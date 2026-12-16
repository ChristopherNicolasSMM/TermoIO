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
 * Cliente GATT de homologação: somente leitura e notificações.
 * Todas as transições ocorrem na thread principal; callbacks antigos são descartados.
 * Sem conexão em segundo plano, pareamento autenticado ou reconexão automática nesta fase.
 */
@SuppressLint("MissingPermission")
internal class BleMonitor(private val context: Context) {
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
    private val cccd = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    fun permissions(): Array<String> = if (Build.VERSION.SDK_INT >= 31)
        arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)

    fun permitted() = permissions().all { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    fun startScan() {
        check(permitted()) { "Permissão BLE ausente" }
        stopScan()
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

        override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            handler.post {
                if (gatt !== g || descriptor.uuid != cccd) return@post
                if (status == BluetoothGatt.GATT_SUCCESS) state = "subscribed" else fail("subscription_error")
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

    private fun accept(g: BluetoothGatt, uuid: UUID, data: ByteArray) {
        handler.post {
            if (gatt !== g || uuid != characteristic) return@post
            val decoded = BleProtocol.decode(data)
            reading = decoded
            receivedAt = if (decoded == null) 0 else SystemClock.elapsedRealtime()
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
            .put("authenticated",false)
    }

    private fun fail(reason: String) { disconnect(); state = reason }

    fun disconnect() {
        stopScan()
        val old = gatt
        gatt = null; reading = null; receivedAt = 0; state = "idle"
        try { old?.disconnect() } catch (_: SecurityException) {}
        try { old?.close() } catch (_: SecurityException) {}
    }
}
