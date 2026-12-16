package io.termoio.app
import org.junit.Assert.*
import org.junit.Test

class BleProtocolTest {
    @Test fun positiveAndNegative() {
        assertEquals(BleProtocol.Reading(1,18.4), BleProtocol.decode(byteArrayOf(1,1,1,0,48,7)))
        assertEquals(BleProtocol.Reading(2,-1.0), BleProtocol.decode(byteArrayOf(1,1,2,0,-100,-1)))
    }
    @Test fun sensorFailure() {
        assertEquals(BleProtocol.Reading(3,null),BleProtocol.decode(byteArrayOf(1,0,3,0,0,0)))
    }
    @Test fun rejectsMalformed() {
        assertNull(BleProtocol.decode(byteArrayOf(1)))
        assertNull(BleProtocol.decode(byteArrayOf(2,1,0,0,0,0)))
        assertNull(BleProtocol.decode(byteArrayOf(1,2,0,0,0,0)))
        assertNull(BleProtocol.decode(byteArrayOf(1,1,0,0,-1,127)))
    }
}
