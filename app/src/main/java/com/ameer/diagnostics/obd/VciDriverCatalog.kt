package com.ameer.diagnostics.obd

enum class DriverImplementationState { IMPLEMENTED, INTERFACE_ONLY, SDK_REQUIRED, NOT_IMPLEMENTED }

data class VciDriverTarget(
    val family: AdapterFamily,
    val transports: Set<VciTransportKind>,
    val state: DriverImplementationState,
    val requirements: String
)

/** Inventory is intentionally separate from installed/working drivers. */
object VciDriverCatalog {
    val targets = listOf(
        VciDriverTarget(AdapterFamily.ELM327_COMPATIBLE, setOf(VciTransportKind.BLUETOOTH_CLASSIC), DriverImplementationState.IMPLEMENTED, "Bluetooth Classic SPP; adapter firmware compatibility still requires physical validation."),
        VciDriverTarget(AdapterFamily.ELM327_COMPATIBLE, setOf(VciTransportKind.BLE), DriverImplementationState.NOT_IMPLEMENTED, "Requires BLE GATT profile discovery and a compatible adapter."),
        VciDriverTarget(AdapterFamily.ELM327_COMPATIBLE, setOf(VciTransportKind.USB_HOST), DriverImplementationState.NOT_IMPLEMENTED, "Requires USB host permission, serial driver and device validation."),
        VciDriverTarget(AdapterFamily.ELM327_COMPATIBLE, setOf(VciTransportKind.WIFI, VciTransportKind.TCP_IP), DriverImplementationState.NOT_IMPLEMENTED, "Requires socket lifecycle, endpoint discovery and adapter-specific framing."),
        VciDriverTarget(AdapterFamily.STN_BASED, setOf(VciTransportKind.BLUETOOTH_CLASSIC, VciTransportKind.USB_HOST), DriverImplementationState.SDK_REQUIRED, "Requires documented STN/OBDLink command set or vendor SDK and validation."),
        VciDriverTarget(AdapterFamily.J2534, setOf(VciTransportKind.USB_HOST, VciTransportKind.VENDOR_SDK), DriverImplementationState.SDK_REQUIRED, "Requires a J2534 vendor implementation; Android compatibility is device-specific."),
        VciDriverTarget(AdapterFamily.DOIP_INTERFACE, setOf(VciTransportKind.WIFI, VciTransportKind.TCP_IP), DriverImplementationState.INTERFACE_ONLY, "DoIP transport and vehicle activation/discovery remain to be implemented and validated."),
        VciDriverTarget(AdapterFamily.CAN_FD_INTERFACE, setOf(VciTransportKind.USB_HOST, VciTransportKind.VENDOR_SDK), DriverImplementationState.INTERFACE_ONLY, "Requires CAN-FD capable hardware and a documented API."),
        VciDriverTarget(AdapterFamily.OEM_VENDOR_SDK, setOf(VciTransportKind.VENDOR_SDK), DriverImplementationState.SDK_REQUIRED, "Requires licensed OEM SDK access and approved credentials.")
    )

    fun implemented(): List<VciDriverTarget> =
        targets.filter { it.state == DriverImplementationState.IMPLEMENTED }
}
