package com.ameer.diagnostics.obd

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class GenericObdScanCoordinatorTest {
    private class FakeTransport(private val vinResponse: String = "OK>") : VCITransport {
        override var isConnected: Boolean = true
            private set
        private var command = ""
        override suspend fun connect() { isConnected = true }
        override suspend fun disconnect() { isConnected = false }
        override suspend fun write(command: String) { this.command = command }
        override suspend fun readResponse(timeoutMs: Long): String = when (command) {
            "ATDPN" -> "A6>"
            "0100" -> "41 00 00 10 00 00>"
            "010C" -> "41 0C 1A F8>"
            "0101" -> "41 01 00 00 00 00>"
            "03" -> "43 03 00>"
            "07" -> "47 00 00>"
            "0A" -> "4A 00 00>"
            "0902" -> vinResponse
            else -> "OK>"
        }
    }

    @Test fun runsReadOnlyGenericScanUsingAdvertisedPids() = runBlocking {
        val transport = FakeTransport()
        val result = GenericObdScanCoordinator(Elm327Client(transport)).scan(
            vehicle = VehicleIdentity(make = "Test", model = "Vehicle"),
            adapterName = "Fixture adapter"
        )
        assertEquals(VehicleProtocol.ISO_15765_4_CAN, result.negotiatedProtocol!!.protocol)
        assertTrue(result.supportedPids.contains(0x0C))
        assertEquals(1, result.session.liveValues.size)
        assertEquals("010C", result.session.liveValues.single().pid)
        assertEquals("Test", result.session.vehicle.make)
        assertTrue(result.session.warnings.isEmpty())
        assertNotNull(result.session.readiness)
        assertTrue(result.session.supportedPids.contains(0x0C))
    }

    @Test fun readsVinWhenVehicleDoesNotAlreadyHaveOne() = runBlocking {
        val vinResponse = "49 02 01 31 48 47 43 4D 38 32 36 33 33 41 30 30 34 33 35 32>"
        val result = GenericObdScanCoordinator(Elm327Client(FakeTransport(vinResponse)))
            .scan(vehicle = VehicleIdentity(make = "Honda", model = "Accord"))
        assertEquals("1HGCM82633A004352", result.session.vehicle.vin)
    }

}
