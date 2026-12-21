# Roadmap

## Milestone 1 — Android foundation
- [x] Multi-language app interface (Arabic, English, Kurdish, Turkish, Persian, French, German, Spanish, Russian, Chinese and Hindi)
- [x] Persistent in-app language selection and automatic RTL/LTR layout direction
- [x] Localized diagnostic text reports and PID labels
- [x] Kotlin + Jetpack Compose app shell
- [x] Arabic-first diagnostic dashboard
- [x] Hardware-neutral VCI transport abstraction (vendor driver pending)
- [x] Read-only OBD service request boundary
- [x] Basic PID and DTC decoders
- [x] Starter Arabic DTC explanations
- [x] Unit tests for decoding logic
- [ ] Successful Android CI build and unit-test run

## Milestone 2 — Offline OBD protocol core
- [x] Supported PID bitmap parsing and next-block traversal
- [x] Standard Mode 01 live PID response decoding for selected PIDs
- [x] Mode 02 freeze-frame PID parsing for selected PIDs
- [x] Mode 01 readiness/MIL status parsing
- [x] VIN parsing after ISO-TP reassembly
- [x] ISO-TP single/first/consecutive-frame reassembly from offline frames
- [ ] Recorded real-adapter fixture validation

## Milestone 3 — Application data and reporting
- [x] Arabic text report builder
- [x] Private local scan-report archive (save/list/read/delete)
- [ ] PDF export and share flow
- [ ] Vehicle profile and supported-PID coverage display

## Milestone 4 — Real VCI integration
- [x] Capability-based VCI descriptor, transport/protocol/module model and driver-provider registry
- [x] Provider-to-OBD transport bridge with strict read-only command allowlist
- [x] Generic OBD-II capability profile that does not claim enhanced ECU coverage
- [x] Generic OBD-II scan orchestration for advertised PIDs, readiness and standard DTC services
- [x] Read-only Mode 02 freeze-frame request path and standard response layout parser
- [x] ELM protocol-number detection and common adapter-response classification
- [x] Add explicit VCI transport target inventory and implementation-state reporting
- [ ] Implement and validate actual BLE / USB Host / Wi-Fi drivers
- [ ] Add vendor SDK providers for STN/OBDLink and supported commercial interfaces
- [ ] Validate exact adapter models and firmware against real vehicles
- [x] Add driver target inventory for ELM327, STN/OBDLink, J2534, DoIP, CAN-FD and OEM SDK families
- [ ] Select a VCI with documented Android SDK/API and supported protocol list
- [ ] Implement adapter-specific Bluetooth/USB/Wi-Fi transport
- [ ] Connection lifecycle, timeouts, retries and cancellation
- [ ] Normalize ELM/vendor responses and adapter errors
- [ ] Validate with recorded protocol fixtures and a real vehicle

## Milestone 5 — Advanced diagnostics
- [x] Add read-only UDS 0x22/0x19 request builders and response classification (protocol layer only)
- [x] Add ISO-TP CAN frame encoder and flow-control frame model (not yet wired to a live CAN driver)
- [ ] UDS session/service layer with validated transport
- [ ] ECU discovery and topology, vehicle-specific
- [x] Add explicit per-module coverage states and prerequisites; no unsupported module is claimed as scanned
- [ ] ABS/SRS/transmission/body modules where documented and licensed
- [ ] Obtain and integrate official/licensed OEM DTC/DID datasets for exact vehicle variants
- [ ] OEM security gateway and licensed data integrations

## Milestone 6 — Workshop-grade product
- [ ] Active tests only after independent safety review
- [ ] Service functions/resets with verified OEM procedures
- [ ] Vehicle coverage matrix and regression fleet
- [ ] Arabic PDF reports and customer history
- [ ] Release signing, privacy/security review and field validation

## Explicitly excluded until independently validated
Clearing codes, actuator tests, security access, coding, adaptation and ECU flashing are not implemented.
