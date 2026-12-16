package io.termoio.app

/** Validação independente de Android, compartilhada pelos testes JVM. */
internal object BridgeContract {
    const val MAX_MESSAGE = 16384
    fun validId(value: String) = value.matches(Regex("[A-Za-z0-9_-]{1,64}"))
    fun validName(value: String) = value.isNotBlank() && value.length <= 80 && value.none { it.isISOControl() }
    fun validTemperature(value: Double) = value.isFinite() && value in -55.0..125.0
    fun validHysteresis(value: Double) = value.isFinite() && value in 0.1..10.0
    fun validMode(value: String) = value in setOf("cool","heat","monitor")
}
