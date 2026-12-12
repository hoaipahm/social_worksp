package app.hopnhat

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import app.hopnhat.model.Appearance
import app.hopnhat.model.ThemeCatalog
import app.hopnhat.model.isDark
import app.hopnhat.ui.presetColorScheme
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePaletteTest {
    @Test
    fun includesEveryPinnedThemeWithDistinctPersistentIds() {
        assertEquals(67, ThemeCatalog.presets.size)
        assertEquals(3, ThemeCatalog.presets.count { it.family == "Cyberpunk" })
        assertEquals(64, ThemeCatalog.presets.count { it.family == "Bearded" })
        assertEquals(12, ThemeCatalog.presets.count { !it.dark })
        assertEquals(67, ThemeCatalog.presets.map { it.id }.toSet().size)
        assertEquals(ThemeCatalog.DEFAULT_ID, ThemeCatalog.validId("removed-theme"))
        for (preset in ThemeCatalog.presets) {
            assertEquals(preset.dark, Appearance(themeId = preset.id).isDark(!preset.dark))
        }
    }

    @Test
    fun allThemeTextAndIconPairsRemainReadable() {
        for (preset in ThemeCatalog.presets) {
            val colors = presetColorScheme(preset)
            val pairs = listOf(
                colors.onBackground to colors.background, colors.onSurface to colors.surface,
                colors.onSurfaceVariant to colors.surface, colors.onSurfaceVariant to colors.surfaceVariant,
                colors.onPrimary to colors.primary, colors.onPrimaryContainer to colors.primaryContainer,
                colors.onSecondary to colors.secondary, colors.onSecondaryContainer to colors.secondaryContainer,
                colors.inverseOnSurface to colors.inverseSurface, colors.onError to colors.error,
                colors.onErrorContainer to colors.errorContainer,
            )
            for ((foreground, background) in pairs) {
                assertTrue("${preset.name}: contrast ${ratio(foreground, background)}", ratio(foreground, background) >= 4.49f)
            }
        }
    }

    private fun ratio(first: Color, second: Color): Float =
        (max(first.luminance(), second.luminance()) + 0.05f) / (min(first.luminance(), second.luminance()) + 0.05f)
}
