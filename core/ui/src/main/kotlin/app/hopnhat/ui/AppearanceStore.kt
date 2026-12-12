package app.hopnhat.ui

import android.content.Context
import app.hopnhat.model.Appearance
import app.hopnhat.model.ThemeMode
import app.hopnhat.model.ThemeCatalog
import app.hopnhat.model.WallpaperTarget
import app.hopnhat.model.transparencyStep
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AppearanceStore(context: Context, scope: CoroutineScope) {
    private val preferences = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    private val state = MutableStateFlow<Appearance?>(null)
    val appearance = state.asStateFlow()
    private val mutex = Mutex()

    init {
        scope.launch(Dispatchers.IO) {
            state.value = Appearance(
                themeId = ThemeCatalog.validId(preferences.getString("theme_id", ThemeCatalog.DEFAULT_ID)!!),
                mode = runCatching { ThemeMode.valueOf(preferences.getString("mode", "SYSTEM")!!) }.getOrDefault(ThemeMode.SYSTEM),
                accent = preferences.getLong("accent", 0xFFB84630),
                appWallpaper = existingFile("app_wallpaper"),
                chatWallpaper = existingFile("chat_wallpaper"),
                wallpaperOpacity = preferences.getFloat("opacity", 0.18f).coerceIn(0f, 0.4f),
                panelTransparency = transparencyStep(preferences.getInt("panel_transparency", 0)),
                bubbleTransparency = transparencyStep(preferences.getInt("bubble_transparency", 0)),
            )
        }
    }

    suspend fun update(transform: (Appearance) -> Appearance) = mutex.withLock {
        val previous = state.value ?: return@withLock
        val requested = transform(previous)
        val next = requested.copy(
            panelTransparency = transparencyStep(requested.panelTransparency),
            bubbleTransparency = transparencyStep(requested.bubbleTransparency),
        )
        kotlinx.coroutines.withContext(Dispatchers.IO) {
            check(preferences.edit()
                .putString("theme_id", ThemeCatalog.validId(next.themeId))
                .putString("mode", next.mode.name)
                .putLong("accent", next.accent)
                .putString("app_wallpaper", next.appWallpaper)
                .putString("chat_wallpaper", next.chatWallpaper)
                .putFloat("opacity", next.wallpaperOpacity.coerceIn(0f, 0.4f))
                .putInt("panel_transparency", next.panelTransparency)
                .putInt("bubble_transparency", next.bubbleTransparency)
                .commit()) { "Could not save appearance settings" }
            state.value = next
            listOf(previous.appWallpaper, previous.chatWallpaper).filterNotNull()
                .filter { it != next.appWallpaper && it != next.chatWallpaper }
                .forEach { File(it).delete() }
        }
    }

    suspend fun setWallpaper(target: WallpaperTarget, path: String?) = update {
        when (target) {
            WallpaperTarget.APP -> it.copy(appWallpaper = path)
            WallpaperTarget.CHAT -> it.copy(chatWallpaper = path)
        }
    }

    private fun existingFile(key: String): String? =
        preferences.getString(key, null)?.takeIf { File(it).isFile }
}
