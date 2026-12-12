package app.hopnhat.model

data class ThemePreset(
    val id: String,
    val name: String,
    val family: String,
    val dark: Boolean,
    val background: Long,
    val surface: Long,
    val elevated: Long,
    val foreground: Long,
    val muted: Long,
    val accent: Long,
    val border: Long,
    val error: Long,
)

object ThemeCatalog {
    const val DEFAULT_ID = "hopnhat"
    val presets: List<ThemePreset> = importedThemePresets
    private val byId = presets.associateBy { it.id }
    fun find(id: String): ThemePreset? = byId[id]
    fun validId(id: String): String = if (id == DEFAULT_ID || id in byId) id else DEFAULT_ID
}

fun Appearance.isDark(systemDark: Boolean): Boolean =
    ThemeCatalog.find(themeId)?.dark ?: effectiveDarkMode(mode, systemDark)
