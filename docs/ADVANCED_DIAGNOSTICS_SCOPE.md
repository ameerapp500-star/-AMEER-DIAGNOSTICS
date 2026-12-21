# Advanced diagnostics implementation scope

## Added in this development batch
- Read-only UDS request primitives for ReadDataByIdentifier (0x22) and ReadDTCInformation (0x19 subfunctions 0x02 and 0x0A).
- UDS positive/negative response classification.
- ISO-TP CAN data-frame encoder and flow-control frame model.
- Explicit module coverage states for engine, transmission, ABS, SRS, BCM/body, chassis, HVAC, TPMS, cluster, gateway, hybrid/EV and ADAS.
- VCI target inventory separating the existing Bluetooth Classic ELM327 transport from BLE, USB, Wi-Fi, STN/OBDLink, J2534, DoIP, CAN-FD and OEM SDK work.
- OEM diagnostic record model with source, evidence, licensing and exact vehicle applicability checks.
- Iranian-market vehicle family identification profiles. These are identification hints, not ECU address or diagnostic compatibility claims.

## Not represented as complete
- No BLE GATT, USB serial, Wi-Fi socket, J2534, STN/OBDLink, DoIP or CAN-FD hardware driver is included by these models.
- UDS request builders and ISO-TP frame encoding are not a live vehicle transport. The current ELM327 SPP bridge is not upgraded into a full CAN/ISO-TP flow-control driver by this batch.
- No ABS/SRS/TCM/BCM/gateway/ADAS/EV module has been physically scanned or validated.
- The Iranian directory does not contain verified ECU addresses or manufacturer-specific fault databases.
- OEM content must come from official or licensed sources and be validated for make, model, year, engine and ECU. Community/unverified content must remain labelled as such.
- No security access, routine control, actuator tests, DTC clearing, coding, adaptation, immobilizer operations or ECU flashing are added.

## Required next engineering work
1. Add a concrete CAN-capable VCI driver with bidirectional frame I/O, receive filtering, ISO-TP flow-control timing, cancellation and recorded hardware fixtures.
2. Add a vehicle/ECU identification handshake and a verified address/topology database for each supported market variant.
3. Obtain licensed OEM DTC/DID/service information and validate each record with source traceability.
4. Validate on controlled bench setups and real vehicles with suitable hardware before marking any module VERIFIED.
5. Keep per-adapter, per-vehicle, per-ECU test evidence and regression fixtures.
