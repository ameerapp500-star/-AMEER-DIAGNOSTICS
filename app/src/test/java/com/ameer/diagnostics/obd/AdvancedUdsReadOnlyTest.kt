package com.ameer.diagnostics.obd

import org.junit.Assert.*
import org.junit.Test

class AdvancedUdsReadOnlyTest {
    @Test fun buildsReadOnlyRequests() {
        assertEquals(listOf(0x22, 0xF1, 0x90), UdsReadOnlyProtocol.readDataByIdentifier(listOf(UdsReadOnlyProtocol.Did(0xF190))))
        assertEquals(listOf(0x19, 0x02, 0xFF), UdsReadOnlyProtocol.reportDtcsByStatusMask())
        assertEquals(listOf(0x19, 0x0A, 0xFF), UdsReadOnlyProtocol.reportSupportedDtcs())
    }

    @Test fun classifiesPositiveAndNegativeResponses() {
        assertEquals(UdsResponse.Positive(listOf(0x62, 0xF1, 0x90)), UdsReadOnlyProtocol.classifyResponse(listOf(0x62, 0x62, 0xF1, 0x90), 0x22))
        assertEquals(UdsResponse.Negative(0x31), UdsReadOnlyProtocol.classifyResponse(listOf(0x7F, 0x22, 0x31), 0x22))
    }

    @Test fun encodesIsoTpSingleAndMultiFrames() {
        assertEquals(listOf(listOf(0x03, 0x22, 0xF1, 0x90, 0, 0, 0, 0)), IsoTpFrameEncoder.encode(listOf(0x22, 0xF1, 0x90)))
        val frames = IsoTpFrameEncoder.encode((0..9).toList())
        assertEquals(2, frames.size)
        assertEquals(0x10, frames.first()[0] and 0xF0)
        assertEquals(0x21, frames.last()[0])
    }
}
