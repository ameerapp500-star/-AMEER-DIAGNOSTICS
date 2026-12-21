package com.ameer.diagnostics.vehicle

import org.junit.Assert.*
import org.junit.Test

class IranianVehicleCatalogTest {
    @Test fun findsIranianModelsByArabicAndLatinAliases() {
        assertEquals("Samand", IranianVehicleCatalog.search("سمند").first().modelName)
        assertTrue(IranianVehicleCatalog.search("Quick CVT").any { it.makeId == "saipa" })
        assertTrue(IranianVehicleCatalog.search("پژو پارس").any { it.modelName == "Peugeot Pars" })
    }

    @Test fun separatesMakeFamiliesAndModelLookup() {
        assertEquals("SAIPA", IranianVehicleCatalog.find("saipa", "ساینا")?.makeName)
        assertEquals("Pars Khodro", IranianVehicleCatalog.find("pars_khodro", "L90")?.makeName)
        assertNull(IranianVehicleCatalog.find("ikco", "ساینا"))
    }

    @Test fun marketYearBaselineNeverClaimsVehicleWasVerified() {
        assertEquals(
            VehicleSupportLevel.GENERIC_OBD2_EXPECTED_BY_MARKET_YEAR,
            IranianVehicleCatalog.genericObdExpectation(2012, "IR")
        )
        assertEquals(
            VehicleSupportLevel.MODEL_CATALOG_ONLY,
            IranianVehicleCatalog.genericObdExpectation(2011, "IR")
        )
        assertEquals(
            VehicleSupportLevel.MODEL_CATALOG_ONLY,
            IranianVehicleCatalog.genericObdExpectation(2020, "IQ")
        )
    }

    @Test fun modelCatalogDoesNotPretendAllEcusAreKnown() {
        val dena = IranianVehicleCatalog.find("ikco", "Dena")!!
        assertEquals(VehicleSupportLevel.MODEL_CATALOG_ONLY, dena.supportLevel)
        assertTrue(dena.knownEcuFamilies.isEmpty())
        val quick = IranianVehicleCatalog.find("saipa", "Quick")!!
        assertTrue(quick.knownEcuFamilies.contains("EASYU 2.5"))
    }
}
