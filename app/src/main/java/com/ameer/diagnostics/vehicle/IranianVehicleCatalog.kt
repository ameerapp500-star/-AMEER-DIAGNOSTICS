package com.ameer.diagnostics.vehicle

import java.util.Locale

enum class VehicleSupportLevel {
    MODEL_CATALOG_ONLY,
    GENERIC_OBD2_EXPECTED_BY_MARKET_YEAR,
    VEHICLE_AND_ADAPTER_VERIFIED
}

data class IranianVehicleModel(
    val id: String,
    val makeId: String,
    val makeName: String,
    val modelName: String,
    val aliases: Set<String>,
    val platformNotes: String,
    val knownEngineFamilies: Set<String> = emptySet(),
    val knownEcuFamilies: Set<String> = emptySet(),
    val supportLevel: VehicleSupportLevel = VehicleSupportLevel.MODEL_CATALOG_ONLY,
    val evidenceUrls: List<String> = emptyList()
)

object IranianVehicleCatalog {
    const val IRAN_FULL_OBD2_MARKET_YEAR = 2012

    val models: List<IranianVehicleModel> = listOf(
        model("ikco", "Iran Khodro", "Samand", setOf("سمند", "Samand LX", "Samand EL", "Samand EF7"),
            "IKCO sedan; engine/ECU variant depends on year and trim.",
            setOf("XU7", "TU5", "EF7"), setOf("SAGEM S2000", "Siemens"),
            listOf("https://en.wikipedia.org/wiki/IKCO_Samand", "https://cargeek.live/docs/EMS_Explained.pdf")),
        model("ikco", "Iran Khodro", "Soren", setOf("سورن", "Soren", "Soren Plus", "سورن پلاس"),
            "Samand-derived family; exact ECU must be identified from vehicle data.",
            setOf("EF7", "XU7P"), emptySet()),
        model("ikco", "Iran Khodro", "Dena", setOf("دنا", "Dena Plus", "Dena پلاس"),
            "IKCO Dena family; variant-specific ECU coverage is not yet verified.",
            setOf("EF7", "TU5P"), emptySet()),
        model("ikco", "Iran Khodro", "Peugeot Pars", setOf("پژو پارس", "Pars", "Persia", "Pars LX", "Pars ELX"),
            "Iranian-built Peugeot-derived family; XU7/TU5 and ECU variants differ by trim/year.",
            setOf("XU7", "XU7P", "TU5"), setOf("SAGEM S2000", "Bosch ME7.4.4", "Bosch MP7.3"),
            listOf("https://en.wikipedia.org/wiki/Peugeot_Pars", "https://cargeek.live/docs/EMS_Explained.pdf")),
        model("ikco", "Iran Khodro", "Peugeot 405", setOf("پژو ۴۰۵", "405 GLX", "405 SLX", "Peugeot 405"),
            "Locally assembled variants; ECU depends on production year and engine.",
            setOf("XU7", "TU5"), setOf("SAGEM S2000", "Siemens", "SL96"),
            listOf("https://cargeek.live/docs/EMS_Explained.pdf")),
        model("ikco", "Iran Khodro", "Peugeot 206", setOf("پژو ۲۰۶", "206 تیپ ۲", "206 تیپ ۵", "206 SD", "206 Type 2", "206 Type 5"),
            "Iran-localized 206 variants; engine and ECU differ by type/year.",
            setOf("TU3", "TU5"), setOf("Bosch ME7.4.4", "Bosch ME7.4.5"),
            listOf("https://cargeek.live/docs/EMS_Explained.pdf")),
        model("ikco", "Iran Khodro", "Peugeot 207i", setOf("پژو ۲۰۷", "207i", "207i Sedan"),
            "Iranian-market 207i; do not assume equivalence with every export 207.",
            setOf("TU5", "TU5P"), emptySet()),
        model("ikco", "Iran Khodro", "Runna", setOf("رانا", "Runna Plus", "رانا پلاس"),
            "IKCO compact sedan; variant-specific diagnostic data required.",
            setOf("TU5", "TU5P"), emptySet()),
        model("ikco", "Iran Khodro", "Arisun", setOf("آریسان", "Arisun 2", "آریسان ۲"),
            "IKCO pickup family; engine and fuel-system variants must be selected.",
            setOf("XU7", "XU7P"), emptySet()),
        model("ikco", "Iran Khodro", "ROA", setOf("روآ", "Peugeot ROA", "RD"),
            "Peugeot 405-derived local platform with distinct drivetrain variants.",
            setOf("OHV", "XU7"), setOf("Siemens", "SAGEM S2000"),
            listOf("https://cargeek.live/docs/EMS_Explained.pdf")),
        model("saipa", "SAIPA", "Pride", setOf("پراید", "Pride 131", "Pride 132", "Pride 111", "Pride 141"),
            "SAIPA Pride body variants; identify engine ECU and production year."),
        model("saipa", "SAIPA", "Tiba", setOf("تیبا", "Tiba 1", "Tiba 2", "تیبا ۲"),
            "SAIPA compact family; ECU compatibility requires variant confirmation."),
        model("saipa", "SAIPA", "Saina", setOf("ساینا", "Saina S", "Saina EX", "Saina CVT"),
            "SAIPA Saina; CVT/EASYU calibration differs from manual variants.",
            knownEcuFamilies = setOf("EASYU 2.5"),
            evidenceUrls = listOf("https://cargeek.live/docs/Saina_Quick_OBD_Codes_Diagnosis.pdf")),
        model("saipa", "SAIPA", "Quick", setOf("کوییک", "Quick R", "Quick S", "Quick GX", "Quick CVT"),
            "SAIPA Quick family; CVT/EASYU strategy is specifically documented for selected variants.",
            knownEcuFamilies = setOf("EASYU 2.5"),
            evidenceUrls = listOf("https://cargeek.live/docs/Saina_Quick_OBD_Codes_Diagnosis.pdf")),
        model("saipa", "SAIPA", "Shahin", setOf("شاهین", "Shahin G", "Shahin CVT", "Shahin Plus"),
            "SAIPA Shahin family; turbo/CVT and year-specific ECU profiles are not yet verified."),
        model("saipa", "SAIPA", "Atlas", setOf("اطلس", "Atlas G", "Atlas GL"),
            "SAIPA Atlas; model is catalogued, diagnostic profile remains unverified."),
        model("saipa", "SAIPA", "151", setOf("وانت ۱۵۱", "Saipa 151", "Pride Pickup"),
            "SAIPA light pickup; confirm engine and ECU identification before enhanced scans."),
        model("pars_khodro", "Pars Khodro", "Tondar 90", setOf("تندر ۹۰", "L90", "Logan", "Tondar90"),
            "Locally assembled Renault/Dacia Logan family; market and year variants differ.",
            evidenceUrls = listOf("https://en.wikipedia.org/wiki/Renault_Pars")),
        model("pars_khodro", "Pars Khodro", "Sandero", setOf("ساندرو", "Sandero Stepway", "استپ وی"),
            "Locally assembled Renault/Dacia-derived model; ECU coverage not yet verified.",
            evidenceUrls = listOf("https://en.wikipedia.org/wiki/Pars_Khodro")),
        model("pars_khodro", "Pars Khodro", "H220 / H230", setOf("H220", "H230", "اچ ۲۲۰", "اچ ۲۳۰"),
            "Pars Khodro compact models; exact supplier ECU and protocol require evidence."),
        model("pars_khodro", "Pars Khodro", "H320 / H330", setOf("H320", "H330", "اچ ۳۲۰", "اچ ۳۳۰"),
            "Pars Khodro models; exact supplier ECU and protocol require evidence.")
    )

    private fun model(
        makeId: String,
        makeName: String,
        modelName: String,
        aliases: Set<String>,
        notes: String,
        knownEngineFamilies: Set<String> = emptySet(),
        knownEcuFamilies: Set<String> = emptySet(),
        evidenceUrls: List<String> = emptyList()
    ) = IranianVehicleModel(
        id = "${makeId}_${modelName.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_')}",
        makeId = makeId,
        makeName = makeName,
        modelName = modelName,
        aliases = aliases + modelName,
        platformNotes = notes,
        knownEngineFamilies = knownEngineFamilies,
        knownEcuFamilies = knownEcuFamilies,
        evidenceUrls = evidenceUrls
    )

    fun makes(): List<String> = models.map { it.makeName }.distinct().sorted()

    fun search(query: String): List<IranianVehicleModel> {
        val q = normalize(query)
        if (q.isBlank()) return emptyList()
        return models.filter { model ->
            normalize(model.makeName).contains(q) ||
                normalize(model.modelName).contains(q) ||
                model.aliases.any { normalize(it).contains(q) }
        }.distinctBy { it.id }
    }

    fun find(makeId: String, modelOrAlias: String): IranianVehicleModel? {
        val make = makeId.trim().lowercase(Locale.ROOT)
        val query = normalize(modelOrAlias)
        return models.firstOrNull {
            it.makeId.equals(make, true) &&
                (normalize(it.modelName) == query || it.aliases.any { alias -> normalize(alias) == query })
        }
    }

    /** Market-level baseline only. Never upgrades a vehicle to verified without a real adapter test. */
    fun genericObdExpectation(modelYear: Int, market: String): VehicleSupportLevel =
        if (market.equals("IR", true) && modelYear >= IRAN_FULL_OBD2_MARKET_YEAR)
            VehicleSupportLevel.GENERIC_OBD2_EXPECTED_BY_MARKET_YEAR
        else VehicleSupportLevel.MODEL_CATALOG_ONLY

    private fun normalize(value: String) = value.trim().lowercase(Locale.ROOT)
        .replace("ي", "ی").replace("ك", "ک")
        .replace(Regex("[\\s_\\-]+"), "")
}
