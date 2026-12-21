# Android app operation and first vehicle test

## Current executable transport

The app supports paired **Bluetooth Classic SPP ELM327-compatible** adapters through Android's RFCOMM serial profile. It does not currently implement BLE GATT, Wi-Fi sockets, USB host, STN vendor APIs, J2534, DoIP or OEM SDK drivers. A device name containing "OBD" is not proof of compatibility; the app attempts ELM initialization and protocol identification.

## Pairing and connecting

1. With the vehicle safely parked, plug a compatible ELM327 adapter into the diagnostic connector.
2. Turn ignition to ON. Follow the adapter/vehicle instructions; do not start a scan while driving.
3. Open Android Settings -> Bluetooth and pair the adapter. Enter the pairing PIN supplied with the adapter if requested.
4. Open AMEER DIAGNOSTICS, grant the Bluetooth Connect permission, then refresh the paired-device list.
5. Select the adapter. The app opens Bluetooth SPP, sends only the allowlisted ELM setup commands and reads the negotiated protocol.
6. If initialization fails, check adapter power, pairing, ignition state and whether the adapter is Bluetooth Classic SPP rather than BLE-only.

## Vehicle entry

Enter make, model, model year and engine code where known. Iranian market aliases include IKCO, SAIPA and Pars Khodro models. A model-directory match is not evidence that the ECU or VCI combination is supported. Do not guess the engine/ECU identity.

## Scan scope

The full scan button runs generic standardized OBD-II powertrain/emissions reads only:
- Supported Mode 01 PID blocks and catalogued live PIDs.
- Readiness status.
- Stored Mode 03, pending Mode 07 and permanent Mode 0A DTCs.
- The app stores the actual received scan session in private app storage and can preview/share/delete the text report.

No Mode 04 clearing, actuator tests, security access, coding, adaptation or flashing is exposed. Generic OBD-II does not imply ABS, SRS, transmission, body, HVAC, TPMS, gateway, hybrid/EV or ADAS support.

## If a scan fails

The report's warnings contain the failed operation and adapter response. A timeout, NO DATA or protocol negotiation failure is not an empty/healthy scan. Preserve the report and adapter model/firmware details for diagnosis.

## Hardware validation status

The transport and UI are implemented, but no physical VCI or vehicle has been used to validate this release. Validate with an actual known-good ELM327 Classic SPP adapter before relying on results. BLE-only adapters are not supported by this transport.
