# Safety policy

This project is not yet a validated workshop scan tool.

1. Start with read-only OBD services only.
2. Never send arbitrary raw commands to an ECU.
3. Keep destructive or state-changing services out of the public API until a dedicated review.
4. Require explicit operator confirmation and vehicle-specific preconditions for any future state-changing function.
5. Do not claim support for a module, model year, trim or function without a tested coverage record.
6. A DTC is a diagnostic clue, not proof that a particular component has failed.
7. ECU programming requires verified OEM procedures, stable regulated power, licensed software and qualified operation.
