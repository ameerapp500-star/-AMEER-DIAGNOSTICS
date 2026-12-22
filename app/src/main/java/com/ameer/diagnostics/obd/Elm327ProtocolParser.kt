package com.ameer.diagnostics.obd

data class Elm327ProtocolInfo(
    val protocolNumber: Int,
    val automaticSelection: Boolean,
    val protocol: VehicleProtocol?,
    val displayName: String
)

enum class AdapterResponseState { OK, NO_DATA, UNABLE_TO_CONNECT, BUS_INIT_ERROR, STOPPED, ERROR, UNKNOWN }

object Elm327ProtocolParser {
    private val protocolNames = mapOf(
        1 to ("SAE J1850 PWM" to VehicleProtocol.SAE_J1850_PWM),
        2 to ("SAE J1850 VPW" to VehicleProtocol.SAE_J1850_VPW),
        3 to ("ISO 9141-2" to VehicleProtocol.ISO_9141_2),
        4 to ("ISO 14230-4 KWP (5-baud)" to VehicleProtocol.ISO_14230_4_KWP),
        5 to ("ISO 14230-4 KWP (fast init)" to VehicleProtocol.ISO_14230_4_KWP),
        6 to ("ISO 15765-4 CAN 11-bit / 500 kbit/s" to VehicleProtocol.ISO_15765_4_CAN),
        7 to ("ISO 15765-4 CAN 29-bit / 500 kbit/s" to VehicleProtocol.ISO_15765_4_CAN),
        8 to ("ISO 15765-4 CAN 11-bit / 250 kbit/s" to VehicleProtocol.ISO_15765_4_CAN),
        9 to ("ISO 15765-4 CAN 29-bit / 250 kbit/s" to VehicleProtocol.ISO_15765_4_CAN),
        10 to ("SAE J1939 CAN" to VehicleProtocol.J1939),
        11 to ("User-defined protocol 1" to VehicleProtocol.VENDOR_DEFINED),
        12 to ("User-defined protocol 2" to VehicleProtocol.VENDOR_DEFINED)
    )

    fun parseProtocolNumber(response: String): Elm327ProtocolInfo? {
        val token = response.trim().uppercase().lineSequence()
            .map { it.trim().replace(">", "") }
            .firstOrNull { it.matches(Regex("A?[0-9A-C]")) } ?: return null
        val automatic = token.startsWith("A")
        val number = token.removePrefix("A").toIntOrNull(16) ?: return null
        val details = protocolNames[number]
        return Elm327ProtocolInfo(
            protocolNumber = number,
            automaticSelection = automatic,
            protocol = details?.second,
            displayName = details?.first ?: "Unknown / vendor-defined protocol"
        )
    }

    fun classifyResponse(response: String): AdapterResponseState {
        val normalized = response.uppercase()
        return when {
            "UNABLE TO CONNECT" in normalized -> AdapterResponseState.UNABLE_TO_CONNECT
            "BUS INIT" in normalized && "ERROR" in normalized -> AdapterResponseState.BUS_INIT_ERROR
            "NO DATA" in normalized -> AdapterResponseState.NO_DATA
            "STOPPED" in normalized -> AdapterResponseState.STOPPED
            "ERROR" in normalized || "?" in normalized -> AdapterResponseState.ERROR
            "OK" in normalized -> AdapterResponseState.OK
            else -> AdapterResponseState.UNKNOWN
        }
    }
}
