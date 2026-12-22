package com.ameer.diagnostics.obd

import org.junit.Assert.*
import org.junit.Test

class Elm327CommandPolicyTest {
    @Test fun allowsRequiredAdapterSetupCommands() {
        listOf("ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0", "ATDPN", "ATDP").forEach {
            assertTrue(it, Elm327CommandPolicy.isAllowed(it))
        }
    }

    @Test fun allowsOnlyReadOnlyObdServices() {
        listOf("0100", "010C", "03", "07", "0A", "0902", "020C00").forEach {
            assertTrue(it, Elm327CommandPolicy.isAllowed(it))
        }
    }

    @Test fun rejectsClearActuationCodingAndUnknownCommands() {
        listOf("04", "04FF", "11", "2E1234", "3101FF00", "ATSH7E0", "AT@1", "RESET").forEach {
            assertFalse(it, Elm327CommandPolicy.isAllowed(it))
        }
    }
}
