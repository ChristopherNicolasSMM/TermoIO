package io.termoio.app

import org.json.JSONObject
import kotlin.math.roundToInt

/** Mesma representação little-endian do firmware; validação final pertence ao ESP32. */
internal object ConfigPacket {
    const val CONFIG = "dca10003-4e70-4a22-9000-7465726d6f69"
    const val WRITE = "dca10005-4e70-4a22-9000-7465726d6f69"
    const val RESULT = "dca10004-4e70-4a22-9000-7465726d6f69"
    fun encode(a:JSONObject):ByteArray {
        val mode=a.getInt("mode"); require(mode in 0..2)
        val target=a.getDouble("target");val hy=a.getDouble("hysteresis")
        val offset=a.getDouble("offset");val low=a.getDouble("low");val high=a.getDouble("high")
        val delay=a.getInt("delay")
        require(BridgeContract.validTemperature(target)&&BridgeContract.validHysteresis(hy)&&offset in -10.0..10.0)
        require(BridgeContract.validTemperature(low)&&BridgeContract.validTemperature(high)&&target-hy>low&&target+hy<high&&delay in 300..3600)
        val p=ByteArray(16);p[0]=1;p[1]=mode.toByte()
        p[2]=((if(a.getBoolean("enabled"))1 else 0) or (if(a.getBoolean("resume"))2 else 0)).toByte()
        fun put(i:Int,v:Int){p[i]=v.toByte();p[i+1]=(v shr 8).toByte()}
        listOf(target,hy,offset,low,high).forEachIndexed{i,v->put(4+i*2,(v*100).roundToInt())}
        put(14,delay);return p
    }
    fun decode(p:ByteArray):JSONObject {
        require(p.size==16&&p[0].toInt()==1&&p[1].toInt() in 0..2&&p[2].toInt() in 0..3&&p[3].toInt()==0)
        fun u(i:Int)=(p[i].toInt() and 255) or ((p[i+1].toInt() and 255) shl 8)
        fun s(i:Int)=u(i).toShort().toDouble()/100
        return JSONObject().put("mode",p[1].toInt()).put("enabled",p[2].toInt() and 1 !=0)
            .put("resume",p[2].toInt() and 2 !=0).put("target",s(4)).put("hysteresis",s(6))
            .put("offset",s(8)).put("low",s(10)).put("high",s(12)).put("delay",u(14))
    }
}
