package app.hopnhat.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import app.hopnhat.model.ThemePreset
import kotlin.math.max
import kotlin.math.min

private fun contrast(first: Color, second: Color): Float =
    (max(first.luminance(), second.luminance()) + 0.05f) / (min(first.luminance(), second.luminance()) + 0.05f)

private fun ink(background: Color): Color =
    if (contrast(Color.White, background) >= contrast(Color.Black, background)) Color.White else Color.Black

private fun readable(color: Color, background: Color, ratio: Float = 4.5f): Color {
    if (contrast(color, background) >= ratio) return color
    val target = ink(background)
    var low = 0f
    var high = 1f
    repeat(12) {
        val middle = (low + high) / 2f
        if (contrast(lerp(color, target, middle), background) >= ratio) high = middle else low = middle
    }
    return lerp(color, target, high)
}

fun presetColorScheme(preset: ThemePreset): ColorScheme {
    val background = Color(preset.background)
    val surface = Color(preset.surface)
    val elevated = Color(preset.elevated)
    val foreground = readable(Color(preset.foreground), surface)
    val accent = readable(Color(preset.accent), surface)
    val primaryContainer = lerp(surface, accent, 0.18f)
    val secondaryContainer = lerp(surface, foreground, 0.12f)
    val error = readable(Color(preset.error), surface)
    val errorContainer = lerp(surface, error, 0.18f)
    val base = if (preset.dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent, onPrimary = ink(accent),
        primaryContainer = primaryContainer, onPrimaryContainer = readable(accent, primaryContainer),
        secondary = foreground, onSecondary = ink(foreground),
        secondaryContainer = secondaryContainer, onSecondaryContainer = readable(foreground, secondaryContainer),
        tertiary = accent, onTertiary = ink(accent),
        tertiaryContainer = primaryContainer, onTertiaryContainer = readable(accent, primaryContainer),
        background = background, onBackground = readable(foreground, background),
        surface = surface, onSurface = foreground,
        surfaceVariant = elevated, onSurfaceVariant = readable(Color(preset.muted), surface),
        surfaceContainerLowest = background, surfaceContainerLow = surface,
        surfaceContainer = surface, surfaceContainerHigh = elevated,
        surfaceContainerHighest = lerp(surface, foreground, 0.08f),
        surfaceDim = background, surfaceBright = elevated,
        inverseSurface = foreground, inverseOnSurface = ink(foreground), inversePrimary = readable(accent, foreground),
        outline = readable(Color(preset.border), surface, 3f), outlineVariant = lerp(surface, foreground, 0.22f),
        surfaceTint = accent, scrim = Color.Black,
        error = error, onError = ink(error), errorContainer = errorContainer, onErrorContainer = readable(error, errorContainer),
        primaryFixed = primaryContainer, primaryFixedDim = primaryContainer,
        onPrimaryFixed = readable(accent, primaryContainer), onPrimaryFixedVariant = readable(foreground, primaryContainer),
        secondaryFixed = secondaryContainer, secondaryFixedDim = secondaryContainer,
        onSecondaryFixed = readable(foreground, secondaryContainer), onSecondaryFixedVariant = readable(foreground, secondaryContainer),
        tertiaryFixed = primaryContainer, tertiaryFixedDim = primaryContainer,
        onTertiaryFixed = readable(accent, primaryContainer), onTertiaryFixedVariant = readable(foreground, primaryContainer),
    )
}
