package com.ameer.diagnostics.i18n

import org.junit.Assert.*
import org.junit.Test

class LanguageCatalogTest {
    @Test fun offersMultipleLanguagesIncludingArabicAndEnglish() {
        val tags = LanguageCatalog.languages.map { it.tag }
        assertTrue(tags.contains("ar"))
        assertTrue(tags.contains("en"))
        assertTrue(tags.size >= 10)
    }

    @Test fun normalizesRegionalLanguageTags() {
        assertEquals("ar", LanguageCatalog.normalize("ar-IQ"))
        assertEquals("en", LanguageCatalog.normalize("en-US"))
        assertEquals("en", LanguageCatalog.normalize("unsupported"))
    }

    @Test fun rtlLanguagesAreMarkedCorrectly() {
        assertTrue(LanguageCatalog.language("ar").isRtl)
        assertTrue(LanguageCatalog.language("fa").isRtl)
        assertTrue(LanguageCatalog.language("ku").isRtl)
        assertFalse(LanguageCatalog.language("en").isRtl)
    }

    @Test fun everyLanguageHasNonEmptyCoreTranslations() {
        LanguageCatalog.languages.forEach {
            val strings = LanguageCatalog.strings(it.tag)
            assertTrue(strings.appSubtitle.isNotBlank())
            assertTrue(strings.toolsTitle.isNotBlank())
            assertTrue(strings.safetyNotice.isNotBlank())
        }
    }
}
