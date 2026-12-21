# Roadmap

## Milestone 1 — Android foundation (repository bootstrap)
- [x] Kotlin + Jetpack Compose app shell
- [x] Arabic-first diagnostic dashboard
- [x] VCI transport abstraction
- [x] Read-only OBD service request boundary
- [x] Basic PID and DTC decoders
- [x] Starter Arabic DTC explanations
- [x] Unit tests for pure decoding logic
- [ ] Run Gradle build and unit tests in CI

## Milestone 2 — Real VCI integration
- [ ] Select a VCI with documented Android SDK/API and supported protocol list
- [ ] Implement adapter-specific Bluetooth/USB/Wi-Fi transport
- [ ] Connection lifecycle, timeouts, retries and cancellation
- [ ] Normalize ELM/vendor responses and adapter errors
- [ ] Test with recorded protocol fixtures

## Milestone 3 — Robust OBD-II
- [ ] Supported PID bitmap traversal (01 00 / 20 / 40 / 60...)
- [ ] Correct per-PID response parsing and validation
- [ ] Freeze-frame support
- [ ] VIN multi-frame parsing
- [ ] Readiness monitors and MIL status
- [ ] Scan session persistence and export

## Milestone 4 — Advanced diagnostics
- [ ] ISO-TP segmentation/reassembly
- [ ] UDS session and service layer
- [ ] ECU discovery and topology, vehicle-specific
- [ ] ABS/SRS/transmission/body modules where documented
- [ ] OEM security gateway and licensed data integrations

## Milestone 5 — Workshop-grade product
- [ ] Active tests after independent safety review
- [ ] Service functions and resets with verified procedures
- [ ] Vehicle coverage matrix and regression fleet
- [ ] Arabic PDF reports and customer history
- [ ] Release signing, privacy/security review and field validation

## Explicitly out of scope until validated
Clearing codes, actuator tests, coding, adaptation, security access and ECU flashing are not implemented in this milestone.
