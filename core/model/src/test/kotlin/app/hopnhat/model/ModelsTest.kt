package app.hopnhat.model

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {
    @Test fun normalizesVietnameseIncludingCrossedD() {
        assertEquals("hoa don dien", normalizeVietnamese("HÓA ĐƠN ĐIỆN"))
        assertEquals("", normalizeVietnamese(""))
    }

    @Test fun searchNormalizationDoesNotDependOnDeviceLocale() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertEquals("invoice", normalizeVietnamese("INVOICE"))
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test fun explicitThemeOverridesSystemPreference() {
        assertFalse(effectiveDarkMode(ThemeMode.LIGHT, true))
        assertTrue(effectiveDarkMode(ThemeMode.DARK, false))
        assertTrue(effectiveDarkMode(ThemeMode.SYSTEM, true))
        assertFalse(effectiveDarkMode(ThemeMode.SYSTEM, false))
    }
}
