package io.termoio.app
import org.junit.Assert.*
import org.junit.Test
class BleCalibrationTest {
    @Test fun calibratedReading(){
        val r=BleProtocol.decode(byteArrayOf(2,1,1,0,-48,7,52,8,100,0,8,7))!!
        assertEquals(20.0,r.raw!!,0.001);assertEquals(21.0,r.temperature!!,0.001)
        assertEquals(1.0,r.offset!!,0.001);assertEquals(18.0,r.target!!,0.001)
    }
    @Test fun invalidSensorNeverAppearsAsZero(){
        val r=BleProtocol.decode(byteArrayOf(2,4,1,0,0,0,0,0,100,0,8,7))!!
        assertNull(r.temperature);assertNull(r.raw);assertEquals(true,r.fault)
    }
}
