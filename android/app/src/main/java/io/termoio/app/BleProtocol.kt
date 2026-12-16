package io.termoio.app

/** v1 compatível; v2 fornece calibração e demanda de bancada, não confirmação de relé. */
internal object BleProtocol {
    const val SERVICE = "dca10001-4e70-4a22-9000-7465726d6f69"
    const val TELEMETRY = "dca10002-4e70-4a22-9000-7465726d6f69"
    data class Reading(val sequence:Int,val temperature:Double?,val raw:Double?=null,
        val offset:Double?=null,val target:Double?=null,val demand:Boolean?=null,
        val fault:Boolean?=null,val waiting:Boolean?=null)
    fun decode(bytes:ByteArray):Reading? {
        if(bytes.size!=6&&bytes.size!=12)return null
        fun u(i:Int)=bytes[i].toInt() and 255
        fun s(i:Int)=(u(i) or (u(i+1) shl 8)).toShort().toDouble()/100.0
        val seq=u(2) or (u(3) shl 8)
        if(u(0)==1&&bytes.size==6){
            if(u(1) !in 0..1)return null
            if(u(1)==0)return Reading(seq,null)
            return if(BridgeContract.validTemperature(s(4)))Reading(seq,s(4)) else null
        }
        if(u(0)!=2||bytes.size!=12||u(1)>15)return null
        val ok=u(1) and 1 != 0
        if(ok&&(!BridgeContract.validTemperature(s(4))||!BridgeContract.validTemperature(s(6))))return null
        if(s(8) !in -10.0..10.0||!BridgeContract.validTemperature(s(10)))return null
        return Reading(seq,if(ok)s(6) else null,if(ok)s(4) else null,s(8),s(10),
            u(1) and 2 != 0,u(1) and 4 != 0,u(1) and 8 != 0)
    }
}
