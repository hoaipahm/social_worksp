package app.hopnhat.shell

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import app.hopnhat.ui.AppIcons as Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import app.hopnhat.model.*
import app.hopnhat.ui.AppearanceStore
import app.hopnhat.ui.WallpaperImporter
import app.hopnhat.ui.LocalPanelAlpha
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun AppearanceScreen(store: AppearanceStore, appearance: Appearance, back: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }
    var target by rememberSaveable { mutableStateOf(WallpaperTarget.APP) }
    var showThemes by rememberSaveable { mutableStateOf(false) }
    val customTheme = appearance.themeId == ThemeCatalog.DEFAULT_ID
    val slider = rememberSliderState(appearance.wallpaperOpacity, 0, 0f..0.4f)
    LaunchedEffect(appearance.wallpaperOpacity) { slider.value = appearance.wallpaperOpacity }
    fun update(transform: (Appearance) -> Appearance) {
        scope.launch {
            try { store.update(transform) } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { error = R.string.save_error }
        }
    }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            var importedPath: String? = null
            var saved = false
            try {
                importedPath = WallpaperImporter(context.applicationContext).import(uri)
                withContext(NonCancellable) {
                    store.setWallpaper(target, importedPath)
                    saved = true
                }
            }
            catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { error = R.string.image_error }
            finally {
                if (!saved) withContext(NonCancellable + Dispatchers.IO) { importedPath?.let { File(it).delete() } }
                busy = false
            }
        }
    }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("appearance-list"), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item(key = "heading") {
            Row(Modifier.padding(top = 16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                IconButton(onClick = back) { Icon(Icons.Outlined.ArrowBack, stringResource(R.string.back)) }
                Text(stringResource(R.string.appearance), style = MaterialTheme.typography.headlineMedium)
            }
        }
        item(key = "themes") {
            SettingsSection(R.string.theme_catalog) {
                Text(ThemeCatalog.find(appearance.themeId)?.name ?: stringResource(R.string.default_theme),
                    style = MaterialTheme.typography.titleSmall)
                Text(stringResource(if (customTheme) R.string.custom_theme_detail else R.string.preset_theme_detail),
                    style = MaterialTheme.typography.bodySmall)
                Button(onClick = { showThemes = true }) { Text(stringResource(R.string.choose_theme)) }
            }
        }
        item(key = "language") {
            SettingsSection(R.string.language) {
                val locale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                listOf(AppLanguage.VIETNAMESE to R.string.vietnamese, AppLanguage.ENGLISH to R.string.english, AppLanguage.SYSTEM to R.string.follow_system).forEach { (language, label) ->
                    ChoiceRow(stringResource(label), locale == language.tag) {
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
                    }
                }
            }
        }
        item(key = "display") {
            SettingsSection(R.string.display_mode) {
                listOf(ThemeMode.SYSTEM to R.string.follow_system, ThemeMode.LIGHT to R.string.light, ThemeMode.DARK to R.string.dark).forEach { (mode, label) ->
                    ChoiceRow(stringResource(label), appearance.mode == mode, enabled = customTheme) { update { it.copy(mode = mode) } }
                }
            }
        }
        item(key = "accent") {
            SettingsSection(R.string.accent_color) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf(0xFFB84630, 0xFF1A78AB, 0xFF0F7A41, 0xFF7A3FE0).forEachIndexed { index, color ->
                        val label = stringResource(R.string.color_choice, index + 1)
                        Box(Modifier.size(52.dp).padding(5.dp)
                            .border(if (appearance.accent == color) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            .padding(5.dp).background(Color(color), CircleShape)
                            .semantics { contentDescription = label }.clickable(enabled = customTheme) { update { it.copy(accent = color) } })
                    }
                }
            }
        }
        items(listOf(WallpaperTarget.APP to R.string.app_wallpaper, WallpaperTarget.CHAT to R.string.chat_wallpaper), key = { it.first.name }) { (wallpaperTarget, label) ->
            val selected = (if (wallpaperTarget == WallpaperTarget.APP) appearance.appWallpaper else appearance.chatWallpaper) != null
            SettingsSection(label) {
                Text(stringResource(if (selected) R.string.image_selected else R.string.default_background), style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = !busy, onClick = {
                        target = wallpaperTarget
                        picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                    }) { Text(stringResource(R.string.choose_image)) }
                    if (selected) TextButton(enabled = !busy, onClick = {
                        update { if (wallpaperTarget == WallpaperTarget.APP) it.copy(appWallpaper = null) else it.copy(chatWallpaper = null) }
                    }) { Text(stringResource(R.string.remove_image)) }
                }
            }
        }
        item(key = "opacity") {
            SettingsSection(R.string.wallpaper_opacity) {
                Slider(state = slider, onValueChange = { slider.value = it },
                    onValueChangeFinished = { update { it.copy(wallpaperOpacity = slider.value) } })
            }
        }
        item(key = "transparency") {
            SettingsSection(R.string.transparency) {
                Text(stringResource(R.string.transparency_detail), style = MaterialTheme.typography.bodySmall)
                TransparencyControl(R.string.panel_transparency, appearance.panelTransparency, "panel-transparency") { value ->
                    update { it.copy(panelTransparency = value) }
                }
                TransparencyControl(R.string.bubble_transparency, appearance.bubbleTransparency, "bubble-transparency") { value ->
                    update { it.copy(bubbleTransparency = value) }
                }
            }
        }
        if (busy) item(key = "progress") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        error?.let { message -> item(key = "error") { Text(stringResource(message), color = MaterialTheme.colorScheme.error) } }
        item(key = "privacy") { Text(stringResource(R.string.image_privacy), style = MaterialTheme.typography.bodySmall) }
        item(key = "scope") { Text(stringResource(R.string.theme_scope), style = MaterialTheme.typography.bodySmall) }
        item(key = "reset") {
            OutlinedButton(onClick = { update { Appearance() } }, modifier = Modifier.padding(bottom = 24.dp)) {
                Text(stringResource(R.string.reset_appearance))
            }
        }
    }
    if (showThemes) ThemePicker(appearance.themeId, choose = { id ->
        update { current -> current.copy(themeId = id,
            mode = ThemeCatalog.find(id)?.let { if (it.dark) ThemeMode.DARK else ThemeMode.LIGHT } ?: current.mode) }
        showThemes = false
    }, dismiss = { showThemes = false })
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun TransparencyControl(label: Int, value: Int, tag: String, save: (Int) -> Unit) {
    val slider = rememberSliderState(value.toFloat(), 9, 0f..100f)
    LaunchedEffect(value) { slider.value = value.toFloat() }
    val description = stringResource(label)
    Text(stringResource(R.string.transparency_value, description, transparencyStep(slider.value.toInt())))
    Slider(state = slider, onValueChange = { slider.value = it },
        onValueChangeFinished = { save(transparencyStep(slider.value.toInt())) },
        modifier = Modifier.testTag(tag).semantics { contentDescription = description })
}

@Composable
private fun SettingsSection(title: Int, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface.copy(alpha = LocalPanelAlpha.current),
        contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, enabled: Boolean = true, choose: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = choose).heightIn(min = 48.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        RadioButton(selected, choose, enabled = enabled)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
