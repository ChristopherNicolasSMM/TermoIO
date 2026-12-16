package io.termoio.app
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Cada controlador tem sua própria conexão, fila GATT, timeout e histórico.
 * Limite conservador de quatro sessões; capacidade real depende do Android.
 * Seleção explícita não altera as demais conexões.
 */
internal class MultiMonitor(private val context:Context){
    private val discovery=BleMonitor(context,"discovery")
    private val prefs=context.getSharedPreferences("multi_monitor",Context.MODE_PRIVATE)
    private val sessions=linkedMapOf<String,BleMonitor>()
    private var selected:String?=null
    private var continuous=false
    fun permissions()=discovery.permissions()
    fun permitted()=discovery.permitted()
    fun startScan()=discovery.startScan()
    fun devices()=discovery.devices()
    private fun remember(){prefs.edit().putStringSet("addresses",sessions.keys.toSet()).apply()}
    fun connect(address:String){
        val existing=sessions[address]
        if(existing!=null){selected=address;return}
        check(sessions.size<4){"Limite de quatro controladores"}
        val found=devices()
        require((0 until found.length()).any{found.getJSONObject(it).getString("address")==address})
        val session=BleMonitor(context,address.replace(":",""))
        sessions[address]=session;selected=address;remember()
        session.connectKnown(address)
    }
    fun select(address:String){require(sessions.containsKey(address));selected=address}
    private fun active()=sessions[selected]?:error("Selecione um controlador")
    fun pair()=active().pair()
    fun readConfig()=active().readConfig()
    fun saveConfig(args:JSONObject){
        require(args.getString("address")==selected){"Controlador selecionado mudou"}
        active().saveConfig(args)
    }
    fun disconnectSelected(){
        val address=selected?:return
        sessions.remove(address)?.let{it.disconnect();it.shutdown()}
        selected=sessions.keys.firstOrNull();remember()
    }
    fun disconnect(){
        discovery.stopScan()
        sessions.values.forEach{it.disconnect();it.shutdown()}
        sessions.clear();selected=null;remember()
    }
    fun restore(){
        if(!permitted())return
        val addresses=prefs.getStringSet("addresses",emptySet())?.toList().orEmpty().take(4)
        addresses.forEach{address->
            if(!sessions.containsKey(address)){
                val s=BleMonitor(context,address.replace(":",""))
                sessions[address]=s
                try{s.connectKnown(address)}catch(_:Exception){}
            }
        }
        if(selected==null)selected=sessions.keys.firstOrNull()
    }
    fun setContinuous(value:Boolean){continuous=value}
    fun isContinuous()=continuous
    fun status():JSONObject{
        val result=sessions[selected]?.status()?:JSONObject().put("state","idle").put("fresh",false)
            .put("address",JSONObject.NULL).put("temperature",JSONObject.NULL).put("config",JSONObject.NULL)
            .put("operation","idle").put("configResult","idle").put("bonded",false)
        val scan=discovery.status().optString("state")
        return result.put("scanState",scan).put("continuous",continuous)
            .put("sessions",JSONArray().apply{sessions.forEach{(address,s)->put(s.status().put("address",address))}})
    }
}
