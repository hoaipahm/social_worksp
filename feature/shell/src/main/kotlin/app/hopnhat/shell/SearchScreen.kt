package app.hopnhat.shell

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import app.hopnhat.ui.AppIcons as Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.hopnhat.model.Conversation
import app.hopnhat.model.Platform

@Composable
internal fun SearchScreen(query: String, changeQuery: (String) -> Unit, results: List<Conversation>, demo: Boolean, openChat: (String) -> Unit) {
    var platformFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val filtered = remember(results, platformFilter) { results.filter { platformFilter == null || it.platform.name == platformFilter } }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeading(stringResource(R.string.search), demo)
        OutlinedTextField(value = query, onValueChange = changeQuery,
            label = { Text(stringResource(R.string.search_hint)) }, singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, null) }, modifier = Modifier.fillMaxWidth())
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            item { FilterChip(platformFilter == null, { platformFilter = null }, { Text(stringResource(R.string.all) + " · ${results.size}") }) }
            items(Platform.entries) { platform ->
                FilterChip(platformFilter == platform.name, { platformFilter = platform.name },
                    { Text(platform.label + " · ${results.count { it.platform == platform }}") })
            }
        }
        if (filtered.isEmpty()) EmptyState(Icons.Outlined.Search, R.string.no_results, R.string.search_hint)
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { result ->
                Surface(shape = MaterialTheme.shapes.large) { ConversationRow(result, true, openChat) }
            }
        }
    }
}
