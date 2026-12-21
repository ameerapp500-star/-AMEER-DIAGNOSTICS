# VCI selection requirements

Do not purchase an adapter based only on an ELM327 label or a marketing claim.

## Required evidence before selection
- Published Android SDK/API or documented protocol suitable for independent integration.
- Explicit transport details (Bluetooth Classic, BLE, USB host or Wi-Fi).
- Supported protocols: ISO 15765-4 CAN at minimum for OBD-II; CAN FD/DoIP only if genuinely required and documented.
- Clear licensing terms for redistribution and commercial use.
- Firmware update process and vendor support.
- Confirmation that the SDK works on the target Android version.

## Candidate evaluation
Score each candidate on protocol coverage, Android integration, documentation quality, licensing, availability in Iraq, support and total cost. A PC-only J2534 interface is not automatically compatible with an Android app.

## Purchase gate
No purchase is approved until the exact model, SDK access, compatibility and total delivered cost are confirmed.
\n\n## Supported architecture target\nThe codebase now separates adapter transport, vehicle protocol and ECU module coverage. See `VCI_COMPATIBILITY_MATRIX.md` for the targeted adapter families. None of the listed hardware families should be treated as supported until a matching Android driver/provider is implemented and validated. Generic ELM-compatible OBD access does not imply ABS, SRS, transmission or body-module access.\n