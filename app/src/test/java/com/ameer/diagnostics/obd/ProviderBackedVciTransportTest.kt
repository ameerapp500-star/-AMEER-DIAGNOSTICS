package com.ameer.diagnostics.obd

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.nio.charset.StandardCharsets

class ProviderBackedVciTransportTest {
    private class FakeProvider : VciDriverProvider {
        override val driverId = "fake"
        val writes = mutableListOf<String>()
        override fun supports(descriptor: VciDescriptor) = descriptor.driverId == driverId
        override suspend fun connect(descriptor: VciDescriptor) = VciConnectionInfo(
            descriptor, "test-fw", VciCompatibility.genericObdReadOnly, VehicleProtocol.ISO_15765_4_CAN
        )
        override suspend fun disconnect() {}
        override suspend fun write(payload: ByteArray) {
            writes += String(payload, StandardCharsets.US_ASCII)
        }
        override suspend fun read(timeoutMs: Long) = "41 0C 1A F8>".toByteArray(StandardCharsets.US_ASCII)
    }

    private fun descriptor() = VciDescriptor(
        id = "test", displayName = "Test adapter", family = AdapterFamily.ELM327_COMPATIBLE,
        transportKinds = setOf(VciTransportKind.BLUETOOTH_CLASSIC), driverId = "fake"
    )

    @Test fun bridgesInitializationAndReadOnlyObdRequests() = runBlocking {
        val provider = FakeProvider()
        val transport = ProviderBackedVciTransport(provider, descriptor())
        transport.connect()
        assertTrue(transport.isConnected)
        transport.write("ATZ")
        transport.write("010C")
        transport.write("020C00")
        assertEquals(listOf("ATZ", "010C", "020C00"), provider.writes)
        assertTrue(transport.readResponse().contains("41 0C"))
        transport.disconnect()
        assertFalse(transport.isConnected)
    }

    @Test fun rejectsClearCodesAndUnknownCommands() = runBlocking {
        val provider = FakeProvider()
        val transport = ProviderBackedVciTransport(provider, descriptor())
        transport.connect()
        try {
            transport.write("04")
            fail("Clear-DTC service must be blocked")
        } catch (_: IllegalArgumentException) { }
        try {
            transport.write("ATSH7E0")
            fail("Unreviewed adapter commands must be blocked")
        } catch (_: IllegalArgumentException) { }
        assertTrue(provider.writes.isEmpty())
    }

    @Test fun rejectsUnsupportedDriver() = runBlocking {
        val provider = FakeProvider()
        val wrong = descriptor().copy(driverId = "missing")
        val transport = ProviderBackedVciTransport(provider, wrong)
        try {
            transport.connect()
            fail("Unknown driver must not connect")
        } catch (_: IllegalStateException) { }
    }
}
