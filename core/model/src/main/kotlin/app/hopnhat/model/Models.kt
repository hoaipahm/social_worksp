package app.hopnhat.model

import java.text.Normalizer
import java.util.Locale

enum class Platform(val label: String, val shortLabel: String, val color: Long) {
    TELEGRAM("Telegram", "TG", 0xFF1A78AB),
    ZALO("Zalo", "Z", 0xFF0B5BD3),
    WHATSAPP("WhatsApp", "WA", 0xFF0F7A41),
    MESSENGER("Messenger", "MS", 0xFF7A3FE0),
    EMAIL("Email", "@", 0xFFB1500A),
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage(val tag: String) { VIETNAMESE("vi"), ENGLISH("en"), SYSTEM("") }
enum class WallpaperTarget { APP, CHAT }

data class Appearance(
    val themeId: String = ThemeCatalog.DEFAULT_ID,
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val accent: Long = 0xFFB84630,
    val appWallpaper: String? = null,
    val chatWallpaper: String? = null,
    val wallpaperOpacity: Float = 0.18f,
    val panelTransparency: Int = 0,
    val bubbleTransparency: Int = 0,
)

data class Conversation(
    val id: String,
    val platform: Platform,
    val title: String,
    val preview: String,
    val timeLabel: String,
    val timestamp: Long,
    val unreadCount: Int,
    val blocked: Boolean = false,
    val muted: Boolean = false,
)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val body: String,
    val outgoing: Boolean,
    val kind: String = "TEXT",
    val timeLabel: String = "",
    val durationLabel: String? = null,
    val transferProgress: Float? = null,
    val attachmentPath: String? = null,
    val attachmentMimeType: String? = null,
)

fun transparencyAlpha(percent: Int): Float = 1f - percent.coerceIn(0, 100) / 100f

fun transparencyStep(percent: Int): Int = ((percent.coerceIn(0, 100) + 5) / 10) * 10

fun normalizeVietnamese(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace('đ', 'd').replace('Đ', 'd')
        .lowercase(Locale.ROOT)

fun effectiveDarkMode(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
}
