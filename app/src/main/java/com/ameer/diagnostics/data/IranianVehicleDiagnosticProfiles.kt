package com.ameer.diagnostics.data

/**
 * Vehicle-family index only. ECU addresses, OEM DTCs and module coverage are deliberately
 * left unspecified until supported by official/licensed evidence for the exact market/trim.
 */
data class IranianVehicleDiagnosticProfile(
    val make: String,
    val modelAliases: Set<String>,
    val market: String = "IR",
    val profileStatus: String = "IDENTIFICATION_ONLY",
    val notes: String
)

object IranianVehicleDiagnosticProfiles {
    val profiles = listOf(
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Samand", "سمند"), notes = "Engine/ECU family must be confirmed by VIN, engine code and ECU identification."),
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Soren", "سورن"), notes = "Do not infer ECU or ABS/SRS coverage from model name alone."),
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Dena", "دنا", "Dena Plus", "دنا پلاس"), notes = "Trim, engine and model-year differences require separate evidence."),
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Peugeot Pars", "پژو پارس", "Pars"), notes = "Market and engine variants must be identified."),
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Peugeot 405", "پژو ۴۰۵", "405"), notes = "Legacy variants may use different ECU/protocol combinations."),
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Peugeot 206", "پژو ۲۰۶", "206"), notes = "Body style, engine and multiplex architecture require verification."),
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Peugeot 207i", "پژو ۲۰۷", "207i"), notes = "Do not assume compatibility with other market 207 variants."),
        IranianVehicleDiagnosticProfile("Iran Khodro", setOf("Runna", "رانا"), notes = "Exact ECU identity required."),
        IranianVehicleDiagnosticProfile("SAIPA", setOf("Pride", "پراید"), notes = "Year and ECU variant required before protocol selection."),
        IranianVehicleDiagnosticProfile("SAIPA", setOf("Tiba", "تیبا"), notes = "Exact ECU identity required."),
        IranianVehicleDiagnosticProfile("SAIPA", setOf("Saina", "ساینا"), notes = "Model-year and trim-specific coverage required."),
        IranianVehicleDiagnosticProfile("SAIPA", setOf("Quick", "کوییک", "Quik"), notes = "Model-year and trim-specific coverage required."),
        IranianVehicleDiagnosticProfile("SAIPA", setOf("Shahin", "شاهین"), notes = "Do not infer gateway or enhanced module coverage."),
        IranianVehicleDiagnosticProfile("SAIPA", setOf("Atlas", "اطلس"), notes = "Official ECU/protocol evidence required."),
        IranianVehicleDiagnosticProfile("Pars Khodro", setOf("Tondar 90", "تندر ۹۰", "L90"), notes = "Powertrain and market configuration must be verified."),
        IranianVehicleDiagnosticProfile("Pars Khodro", setOf("Sandero", "ساندرو"), notes = "Exact market/trim/ECU identity required.")
    )
}
