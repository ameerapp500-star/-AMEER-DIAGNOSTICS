# VCI and diagnostic coverage strategy

## Core rule

The application uses a driver-provider architecture. A device is considered usable only when an installed provider can open its documented transport and complete a capability handshake. A Bluetooth name, USB VID/PID, product label, or ELM327 marketing claim alone is not proof of compatibility.

## Adapter families targeted by the architecture

| Family | Planned integration path | Current status |
|---|---|---|
| ELM327-compatible Bluetooth Classic | Android RFCOMM/SPP + ELM ASCII command driver | Implemented for paired SPP adapters; no physical hardware validation yet |
| ELM327-compatible BLE | Vendor/service-specific BLE profile | Not implemented |
| ELM327-compatible USB | Android USB Host driver and device permissions | Not implemented |
| Wi-Fi OBD adapters | Documented TCP/UDP adapter protocol | Not implemented |
| STN-based adapters (e.g. OBDLink family) | Vendor-documented STN command set / SDK | Not implemented |
| J2534 pass-thru | Vendor SDK and platform support assessment | Not implemented; PC J2534 does not imply Android support |
| CAN FD interfaces | Vendor API + CAN FD transport and ISO-TP validation | Not implemented |
| DoIP interfaces | Vendor API + DoIP/UDS transport | Not implemented |
| OEM diagnostic interfaces | Licensed manufacturer SDK/API | Not implemented |

This matrix is a target integration plan, not a claim that every listed adapter currently works.

## Current generic scan workflow\n\nThe Android app now connects to paired Bluetooth Classic SPP adapters, sends allowlisted ELM initialization commands and reads the negotiated protocol. The generic scan coordinator traverses advertised Mode 01 PID blocks, reads catalogued standard live PIDs, readiness status, stored/pending/permanent DTCs and attempts standardized VIN retrieval. Mode 02 freeze-frame requests are available for explicit PID/frame requests. This is generic powertrain OBD-II coverage only; it does not scan enhanced ECU modules.\n\n## Diagnostic coverage levels

1. **Generic OBD-II**: emissions-related powertrain data and standardized read-only services exposed by the vehicle and adapter.
2. **Enhanced powertrain**: manufacturer-specific engine/transmission data, requiring OEM definitions and a compatible interface.
3. **All-module diagnostics**: ABS, SRS, body, chassis, HVAC, TPMS, gateway and other ECUs, requiring vehicle-specific topology, addressing, definitions and often OEM licensing.
4. **Advanced network diagnostics**: CAN FD, DoIP, UDS and security-gateway access, each requiring validated transport and authorization.

The app must display each module as supported, unsupported, or not yet verified. It must never infer that ABS/SRS/transmission are supported merely because a generic OBD adapter connected.

## Driver contract

Each provider declares:
- stable driver ID and supported transport type;
- adapter identity and firmware when available;
- protocols and read-only services verified by handshake;
- supported ECU/module families;
- timeout, cancellation and disconnect behavior;
- evidence/version of vendor SDK or protocol documentation.

Providers may only expose read-only operations in the current product scope.

## Hardware validation gate

Before marking an adapter family supported:
- obtain exact model and hardware/firmware revision;
- confirm Android SDK/API and commercial redistribution terms;
- test pairing/permissions/reconnect and low-power behavior;
- validate protocol negotiation and multi-frame responses;
- collect sanitized fixtures across representative vehicles;
- test timeouts, malformed frames and adapter disconnects;
- publish a compatibility entry with tested Android versions and vehicle scope.

No universal compatibility promise is possible without this evidence.
