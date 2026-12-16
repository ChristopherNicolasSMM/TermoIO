package io.termoio.app

import org.junit.Assert.*
import org.junit.Test

class BridgeContractTest {
    @Test fun identifiers() {
        assertTrue(BridgeContract.validId("sim_01"))
        listOf("", "a/b", "x y", "a".repeat(65)).forEach { assertFalse(BridgeContract.validId(it)) }
    }
    @Test fun names() {
        assertTrue(BridgeContract.validName("Fermentador 01"))
        assertFalse(BridgeContract.validName(" "))
        assertFalse(BridgeContract.validName("a\nb"))
    }
    @Test fun thermalBounds() {
        assertTrue(BridgeContract.validTemperature(-55.0))
        assertTrue(BridgeContract.validTemperature(125.0))
        listOf(-56.0,126.0,Double.NaN,Double.POSITIVE_INFINITY).forEach { assertFalse(BridgeContract.validTemperature(it)) }
    }
    @Test fun hysteresisAndMode() {
        assertTrue(BridgeContract.validHysteresis(0.5))
        assertFalse(BridgeContract.validHysteresis(0.0))
        assertFalse(BridgeContract.validHysteresis(Double.NaN))
        assertTrue(BridgeContract.validMode("cool"))
        assertFalse(BridgeContract.validMode("force"))
    }
}
