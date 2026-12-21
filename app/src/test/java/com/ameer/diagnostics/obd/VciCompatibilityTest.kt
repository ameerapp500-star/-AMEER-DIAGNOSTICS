package com.ameer.diagnostics.obd

import org.junit.Assert.*
import org.junit.Test

class VciCompatibilityTest {
    private val generic = VciCompatibility.genericObdReadOnly

    @Test fun genericObdProfileDoesNotClaimEnhancedModules() {
        assertTrue(generic.canScan(DiagnosticModule.ENGINE))
        assertFalse(generic.canScan(DiagnosticModule.ABS))
        assertFalse(generic.canScan(DiagnosticModule.SRS_AIRBAG))
        assertEquals(setOf(0x01, 0x02, 0x03, 0x07, 0x09, 0x0A), generic.readOnlyObdServices)
    }

    @Test fun protocolMustBeDeclaredByAdapter() {
        assertTrue(VciCompatibility.validateProtocol(VehicleProtocol.ISO_15765_4_CAN, generic).isSuccess)
        assertTrue(VciCompatibility.validateProtocol(VehicleProtocol.DOIP, generic).isFailure)
    }

    @Test fun missingHandshakeNeverClaimsModuleSupport() {
        val modules = VciCompatibility.moduleAvailability(null)
        assertTrue(modules.none { it.available })
    }

    @Test fun driverRegistryOnlyResolvesMatchingInstalledDriver() {
        val descriptor = VciDescriptor(
            id = "generic-elm",
            displayName = "Generic ELM-compatible",
            family = AdapterFamily.ELM327_COMPATIBLE,
            transportKinds = setOf(VciTransportKind.BLUETOOTH_CLASSIC),
            driverId = "elm-bluetooth"
        )
        val registry = VciDriverRegistry()
        assertNull(registry.resolve(descriptor))
        assertFalse(registry.isSupportedByInstalledDriver(descriptor))
    }
}
