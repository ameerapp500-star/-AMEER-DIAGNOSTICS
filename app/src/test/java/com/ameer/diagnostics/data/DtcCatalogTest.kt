package com.ameer.diagnostics.data

import org.junit.Assert.*
import org.junit.Test

class DtcCatalogTest {
    @Test fun findsGenericCodesCaseInsensitively() {
        assertEquals("P0300", DtcCatalog.find(" p0300 ")!!.code)
        assertNotNull(DtcCatalog.find("P0700"))
    }

    @Test fun unknownCodesAreNotGuessed() {
        assertNull(DtcCatalog.find("P1ABC"))
    }

    @Test fun catalogContainsUniqueCodes() {
        val codes = DtcCatalog.all().map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        assertTrue(codes.size >= 25)
    }
}
