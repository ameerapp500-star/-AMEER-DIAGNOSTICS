package com.ameer.diagnostics.obd

/**
 * Reassembles ISO-TP payloads from already-separated CAN data frames.
 * CAN identifiers and adapter prompts must be removed by the VCI transport first.
 */
class IsoTpReassembler {
    private var expectedLength: Int = 0
    private var nextSequence: Int = 1
    private val payload = ArrayList<Int>()

    fun reset() {
        expectedLength = 0
        nextSequence = 1
        payload.clear()
    }

    /** Returns a complete ISO-TP payload, or null while more frames are required. */
    fun accept(frame: List<Int>): List<Int>? {
        if (frame.isEmpty() || frame.any { it !in 0..255 }) return fail()
        return when (frame[0] ushr 4) {
            0x0 -> {
                val length = frame[0] and 0x0F
                if (length == 0 || length > frame.size - 1) return fail()
                reset()
                frame.subList(1, 1 + length).toList()
            }
            0x1 -> {
                if (frame.size < 2) return fail()
                val length = ((frame[0] and 0x0F) shl 8) or frame[1]
                if (length <= 0 || length > 4095 || frame.size < 3) return fail()
                reset()
                expectedLength = length
                payload.addAll(frame.drop(2).take(length))
                if (payload.size >= expectedLength) finish() else null
            }
            0x2 -> {
                if (expectedLength == 0) return fail()
                val sequence = frame[0] and 0x0F
                if (sequence != nextSequence) return fail()
                nextSequence = (nextSequence + 1) and 0x0F
                payload.addAll(frame.drop(1).take(expectedLength - payload.size))
                if (payload.size >= expectedLength) finish() else null
            }
            // Flow-control frames are handled by the transmitter, not the reassembler.
            0x3 -> null
            else -> fail()
        }
    }

    private fun finish(): List<Int> {
        val result = payload.take(expectedLength)
        reset()
        return result
    }

    private fun fail(): Nothing? {
        reset()
        return null
    }

    fun acceptHex(frame: String): List<Int>? = accept(ObdDecoders.parseHexBytes(frame))
}
