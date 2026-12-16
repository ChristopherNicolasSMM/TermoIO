package io.termoio.app

/** Contrato binário v1: leitura apenas, sem comando capaz de energizar saída. */
internal object BleProtocol {
    const val SERVICE = "dca10001-4e70-4a22-9000-7465726d6f69"
    const val TELEMETRY = "dca10002-4e70-4a22-9000-7465726d6f69"
    data class Reading(val sequence: Int, val temperature: Double?)
    fun decode(bytes: ByteArray): Reading? {
        if (bytes.size != 6 || bytes[0].toInt() != 1 || bytes[1].toInt() !in 0..1) return null
        fun u(i: Int) = bytes[i].toInt() and 255
        val seq = u(2) or (u(3) shl 8)
        if (u(1) == 0) return Reading(seq,null)
        val temp = (u(4) or (u(5) shl 8)).toShort().toDouble() / 100.0
        return if (BridgeContract.validTemperature(temp)) Reading(seq,temp) else null
    }
}
