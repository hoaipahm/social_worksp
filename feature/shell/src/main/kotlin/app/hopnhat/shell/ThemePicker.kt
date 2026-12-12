package app.hopnhat.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.hopnhat.model.ThemeCatalog
import app.hopnhat.model.ThemePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ThemePicker(selectedId: String, choose: (String) -> Unit, dismiss: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var family by rememberSaveable { mutableStateOf("all") }
    var showLicenses by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val filtered = remember(query, family) {
        ThemeCatalog.presets.filter { (family == "all" || it.family == family) && it.name.contains(query.trim(), ignoreCase = true) }
    }
    LaunchedEffect(query, family) { listState.scrollToItem(0) }
    val scrollbar = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val lightBars = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    ModalBottomSheet(onDismissRequest = dismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        properties = ModalBottomSheetProperties(isAppearanceLightStatusBars = lightBars, isAppearanceLightNavigationBars = lightBars)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(horizontal = 16.dp)) {
            Text(stringResource(R.string.theme_catalog_title, ThemeCatalog.presets.size), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(top = 12.dp),
                label = { Text(stringResource(R.string.find_theme)) }, singleLine = true)
            LazyRow(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("all", "Cyberpunk", "Bearded")) { value ->
                    FilterChip(family == value, { family = value },
                        label = { Text(if (value == "all") stringResource(R.string.all) else value) })
                }
            }
            ThemeChoice(null, selectedId == ThemeCatalog.DEFAULT_ID) { choose(ThemeCatalog.DEFAULT_ID) }
            HorizontalDivider()
            if (filtered.isEmpty()) Text(stringResource(R.string.no_results), Modifier.padding(16.dp))
            LazyColumn(state = listState, modifier = Modifier.weight(1f).drawWithContent {
                drawContent()
                val layout = listState.layoutInfo
                val visible = layout.visibleItemsInfo
                if (visible.isNotEmpty() && layout.totalItemsCount > visible.size) {
                    val rowSize = visible.sumOf { it.size }.toFloat() / visible.size
                    val extent = rowSize * layout.totalItemsCount
                    val height = (size.height * size.height / extent).coerceIn(24.dp.toPx(), size.height)
                    val offset = listState.firstVisibleItemIndex * rowSize + listState.firstVisibleItemScrollOffset
                    val top = (offset / (extent - size.height).coerceAtLeast(1f) * (size.height - height)).coerceIn(0f, size.height - height)
                    drawRoundRect(scrollbar, Offset(size.width - 3.dp.toPx(), top), Size(3.dp.toPx(), height), CornerRadius(2.dp.toPx()))
                }
            }, contentPadding = PaddingValues(bottom = 20.dp)) {
                items(filtered, key = { it.id }, contentType = { "theme" }) { preset ->
                    ThemeChoice(preset, selectedId == preset.id) { choose(preset.id) }
                }
            }
            TextButton(onClick = { showLicenses = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.theme_licenses))
            }
        }
    }
    if (showLicenses) ThemeLicenses { showLicenses = false }
}

@Composable
private fun ThemeLicenses(dismiss: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val paragraphs by produceState<List<String>?>(null) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("theme-licenses/Bearded-GPL-3.0.txt").bufferedReader().use { it.readText() }.split("\n\n")
            }.getOrDefault(emptyList())
        }
    }
    AlertDialog(onDismissRequest = dismiss, title = { Text(stringResource(R.string.theme_licenses)) },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Text(stringResource(R.string.theme_credits)) }
                item { Text("https://github.com/prometheux-ar/cyberpunk\nhttps://github.com/BeardedBear/bearded-theme", style = MaterialTheme.typography.bodySmall) }
                when {
                    paragraphs == null -> item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    paragraphs!!.isEmpty() -> item { Text(stringResource(R.string.license_unavailable)) }
                    else -> items(paragraphs!!) { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }, confirmButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.close)) } })
}

@Composable
private fun ThemeChoice(preset: ThemePreset?, checked: Boolean, choose: () -> Unit) {
    Row(Modifier.fillMaxWidth().semantics { selected = checked }.clickable(role = Role.RadioButton, onClick = choose)
        .padding(vertical = 10.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val background = preset?.let { Color(it.background) } ?: MaterialTheme.colorScheme.background
        val foreground = preset?.let { Color(it.foreground) } ?: MaterialTheme.colorScheme.onBackground
        val accent = preset?.let { Color(it.accent) } ?: MaterialTheme.colorScheme.primary
        Column(Modifier.size(48.dp, 40.dp).background(background, RoundedCornerShape(8.dp)).padding(8.dp),
            verticalArrangement = Arrangement.SpaceEvenly) {
            Box(Modifier.fillMaxWidth().height(3.dp).background(foreground))
            Box(Modifier.fillMaxWidth(0.65f).height(3.dp).background(accent))
        }
        Column(Modifier.weight(1f)) {
            Text(preset?.name ?: stringResource(R.string.default_theme), style = MaterialTheme.typography.labelLarge,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(preset?.let { it.family + " · " + stringResource(if (it.dark) R.string.dark else R.string.light) }
                ?: stringResource(R.string.custom_theme_detail), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        RadioButton(checked, onClick = null)
    }
}
