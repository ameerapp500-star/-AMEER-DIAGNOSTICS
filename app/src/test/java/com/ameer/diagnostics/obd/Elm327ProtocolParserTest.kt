package com.ameer.diagnostics.obd

import org.junit.Assert.*
import org.junit.Test

class Elm327ProtocolParserTest {
    @Test fun parsesAutomaticCanProtocol() {
        val parsed = Elm327ProtocolParser.parseProtocolNumber("A6\r\r>")
        assertNotNull(parsed)
        assertEquals(6, parsed!!.protocolNumber)
        assertTrue(parsed.automaticSelection)
        assertEquals(VehicleProtocol.ISO_15765_4_CAN, parsed.protocol)
    }

    @Test fun parsesKwpAndJ1850Variants() {
        assertEquals(VehicleProtocol.ISO_14230_4_KWP, Elm327ProtocolParser.parseProtocolNumber("5")!!.protocol)
        assertEquals(VehicleProtocol.SAE_J1850_VPW, Elm327ProtocolParser.parseProtocolNumber("2")!!.protocol)
    }

    @Test fun rejectsMalformedProtocolResponse() {
        assertNull(Elm327ProtocolParser.parseProtocolNumber("NO DATA"))
    }

    @Test fun classifiesCommonAdapterErrors() {
        assertEquals(AdapterResponseState.NO_DATA, Elm327ProtocolParser.classifyResponse("NO DATA"))
        assertEquals(AdapterResponseState.UNABLE_TO_CONNECT, Elm327ProtocolParser.classifyResponse("UNABLE TO CONNECT"))
        assertEquals(AdapterResponseState.BUS_INIT_ERROR, Elm327ProtocolParser.classifyResponse("BUS INIT: ERROR"))
        assertEquals(AdapterResponseState.OK, Elm327ProtocolParser.classifyResponse("OK"))
    }
}
