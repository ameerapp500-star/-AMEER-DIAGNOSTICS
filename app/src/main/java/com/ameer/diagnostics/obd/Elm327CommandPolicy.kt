package com.ameer.diagnostics.obd

/** Strict allowlist shared by real ELM transports and unit tests. */
object Elm327CommandPolicy {
    private val allowed = Regex("(?i)^(AT(Z|E0|L0|S0|H0|SP0|DPN|DP)|0[12379A][0-9A-F]{0,2}|02[0-9A-F]{4})$")

    fun isAllowed(command: String): Boolean = allowed.matches(command.trim())
}
