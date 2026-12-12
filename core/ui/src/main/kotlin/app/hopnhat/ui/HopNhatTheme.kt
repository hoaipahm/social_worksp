package app.hopnhat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hopnhat.model.Appearance
import app.hopnhat.model.isDark
import app.hopnhat.model.ThemeCatalog
import app.hopnhat.model.transparencyAlpha
import coil3.compose.AsyncImage
import java.io.File

private val VietnamFont = FontFamily(Font(R.font.be_vietnam_pro_regular), Font(R.font.be_vietnam_pro_bold, FontWeight.Bold))

val LocalPanelAlpha = staticCompositionLocalOf { 1f }

private fun appTextStyle(size: Int, height: Int, bold: Boolean = false) = TextStyle(
    fontFamily = VietnamFont, fontSize = size.sp, lineHeight = height.sp,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
)

@Composable
fun HopNhatTheme(appearance: Appearance, content: @Composable () -> Unit) {
    val dark = appearance.isDark(isSystemInDarkTheme())
    val accent = Color(appearance.accent)
    val colors = if (dark) darkColorScheme(
        primary = if (appearance.accent == 0xFFB84630) Color(0xFFECA88F) else lerp(accent, Color.White, 0.55f),
        onPrimary = Color(0xFF242B29), primaryContainer = Color(0xFF583B32), onPrimaryContainer = Color(0xFFFFDAD0),
        secondary = Color(0xFFD8DED6), onSecondary = Color(0xFF202B2C),
        secondaryContainer = Color(0xFF344344), onSecondaryContainer = Color(0xFFE8EDE5),
        tertiary = Color(0xFFC4CDB1), onTertiary = Color(0xFF273022),
        background = Color(0xFF161C1D), onBackground = Color(0xFFEEECE3),
        surface = Color(0xFF20292A), onSurface = Color(0xFFEEECE3),
        surfaceContainer = Color(0xFF2B3536), surfaceContainerLow = Color(0xFF20292A),
        surfaceContainerHigh = Color(0xFF303A3B), surfaceContainerHighest = Color(0xFF354042),
        onSurfaceVariant = Color(0xFFBAC3BC), outline = Color(0xFF8A948E), outlineVariant = Color(0xFF46514D),
        inverseSurface = Color(0xFFD8DED6), inverseOnSurface = Color(0xFF202B2C),
    ) else lightColorScheme(
        primary = accent, onPrimary = Color.White,
        primaryContainer = Color(0xFFF4DFD6), onPrimaryContainer = Color(0xFF682A1B),
        secondary = Color(0xFF202B2C), onSecondary = Color(0xFFFFFDF8),
        secondaryContainer = Color(0xFFE4E8DD), onSecondaryContainer = Color(0xFF26342B),
        tertiary = Color(0xFF54624D), onTertiary = Color.White,
        background = Color(0xFFF5F1E8), onBackground = Color(0xFF202B2C),
        surface = Color(0xFFFFFDF8), onSurface = Color(0xFF202B2C),
        surfaceContainer = Color(0xFFEBE6DC), surfaceContainerLow = Color(0xFFFFFDF8),
        surfaceContainerHigh = Color(0xFFE7E2D8), surfaceContainerHighest = Color(0xFFE1DCD1),
        onSurfaceVariant = Color(0xFF59635E), outline = Color(0xFF7A8279), outlineVariant = Color(0xFFD8D6CB),
        inverseSurface = Color(0xFF202B2C), inverseOnSurface = Color(0xFFFFFDF8),
    )
    val typography = Typography(
        headlineLarge = appTextStyle(32, 40, true).copy(letterSpacing = (-0.8).sp),
        headlineMedium = appTextStyle(30, 38, true).copy(letterSpacing = (-0.6).sp),
        titleLarge = appTextStyle(21, 28, true), titleMedium = appTextStyle(16, 23, true), titleSmall = appTextStyle(14, 20, true),
        bodyLarge = appTextStyle(15, 22), bodyMedium = appTextStyle(14, 20), bodySmall = appTextStyle(12, 18),
        labelLarge = appTextStyle(13, 18, true), labelMedium = appTextStyle(12, 17),
        labelSmall = appTextStyle(11, 16).copy(fontFeatureSettings = "tnum"),
    )
    val shapes = Shapes(extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp), extraLarge = RoundedCornerShape(24.dp))
    val scheme = remember(appearance.themeId) {
        ThemeCatalog.find(appearance.themeId)?.let(::presetColorScheme)
    }
    CompositionLocalProvider(LocalPanelAlpha provides transparencyAlpha(appearance.panelTransparency)) {
        MaterialTheme(colorScheme = scheme ?: colors, typography = typography, shapes = shapes, content = content)
    }
}

@Composable
fun WallpaperSurface(path: String?, opacity: Float, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    var ready by remember(path) { mutableStateOf(false) }
    Box(modifier.background(MaterialTheme.colorScheme.background)) {
        if (path != null) AsyncImage(
            model = File(path), contentDescription = null, contentScale = ContentScale.Crop,
            alpha = opacity.coerceIn(0f, 0.4f),
            onSuccess = { ready = true },
            modifier = Modifier.fillMaxSize().testTag(if (ready) "wallpaper-ready" else "wallpaper-loading"),
        )
        content()
    }
}
