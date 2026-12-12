package app.hopnhat.shell

import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import app.hopnhat.ui.AppIcons as Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.hopnhat.model.Conversation
import app.hopnhat.model.Platform
import app.hopnhat.ui.LocalPanelAlpha

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun InboxScreen(conversations: List<Conversation>?, demo: Boolean, openChat: (String) -> Unit, openSettings: () -> Unit, openSearch: () -> Unit) {
    var timeline by rememberSaveable { mutableStateOf(false) }
    val groups = remember(conversations) { conversations.orEmpty().groupBy { it.platform } }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 22.dp, end = 16.dp, top = 20.dp, bottom = 14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.app_title), Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
                IconButton(onClick = openSearch) { Icon(Icons.Outlined.Search, stringResource(R.string.search)) }
                IconButton(onClick = openSettings) { Icon(Icons.Outlined.Palette, stringResource(R.string.appearance)) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (demo) {
                    Box(Modifier.size(5.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    Text(stringResource(R.string.unread_summary, conversations.orEmpty().sumOf { it.unreadCount }), style = MaterialTheme.typography.labelSmall)
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.demo_data), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else Text(stringResource(R.string.not_connected), style = MaterialTheme.typography.bodySmall)
            }
        }
        PrimaryTabRow(selectedTabIndex = if (timeline) 1 else 0,
            containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 22.dp).padding(bottom = 18.dp),
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp) }) {
            listOf(R.string.by_platform, R.string.timeline).forEachIndexed { index, label ->
                Tab(selected = timeline == (index == 1), onClick = { timeline = index == 1 },
                    selectedContentColor = MaterialTheme.colorScheme.onSurface,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = { Text(stringResource(label), maxLines = 1, style = MaterialTheme.typography.labelLarge) })
            }
        }
        if (conversations == null) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        else if (conversations.isEmpty()) EmptyState(Icons.Outlined.Inbox, R.string.empty_inbox, R.string.empty_inbox_detail)
        else if (timeline) LazyColumn(Modifier.fillMaxSize().padding(horizontal = 14.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(conversations, key = { it.id }, contentType = { "conversation" }) { ConversationRow(it, true, openChat) }
        } else LazyColumn(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(13.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(Platform.entries, key = { it.name }, contentType = { "platform" }) { platform ->
                val group = groups[platform].orEmpty()
                PlatformGroup(platform, group, openChat)
            }
        }
    }
}

@Composable
private fun PlatformGroup(platform: Platform, conversations: List<Conversation>, openChat: (String) -> Unit) {
    var expanded by rememberSaveable(platform.name) { mutableStateOf(platform == Platform.TELEGRAM || platform == Platform.ZALO) }
    val expansionLabel = stringResource(if (expanded) R.string.expanded else R.string.collapsed)
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface.copy(alpha = LocalPanelAlpha.current)) {
        Column {
            Row(Modifier.fillMaxWidth().semantics { stateDescription = expansionLabel }
                .clickable(role = Role.Button) { expanded = !expanded }.heightIn(min = 58.dp).padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlatformBadge(platform)
                Column(Modifier.weight(1f)) {
                    Text(platform.label, style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(if (platform == Platform.TELEGRAM || platform == Platform.EMAIL) R.string.group_full else R.string.group_notifications, conversations.size),
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                UnreadBadge(conversations.sumOf { it.unreadCount })
                Icon(if (expanded) Icons.Outlined.ExpandMore else Icons.Outlined.ChevronRight,
                    contentDescription = platform.label, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AnimatedVisibility(expanded,
                enter = expandVertically(tween(180)) + fadeIn(tween(120)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), thickness = 0.5.dp)
                LazyColumn(Modifier.heightIn(max = 152.dp)) {
                    items(conversations, key = { it.id }) { ConversationRow(it, false, openChat, transparentBackground = true) }
                }
                if (conversations.size > 2) Text(stringResource(R.string.scroll_all, conversations.size),
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.35f * LocalPanelAlpha.current)).padding(5.dp),
                    style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            }
        }
    }
}

@Composable
internal fun ConversationRow(conversation: Conversation, showPlatform: Boolean, openChat: (String) -> Unit, transparentBackground: Boolean = false) {
    val initials = remember(conversation.title) { conversation.title.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) } }
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface.copy(alpha = if (transparentBackground) 0f else LocalPanelAlpha.current)).clickable { openChat(conversation.id) }
        .padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(initials, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge) }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showPlatform) {
                    PlatformBadge(conversation.platform, true)
                    Spacer(Modifier.width(6.dp))
                }
                Text(conversation.title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(conversation.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(conversation.preview, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                UnreadBadge(conversation.unreadCount)
            }
        }
    }
}

@Composable
internal fun PlatformBadge(platform: Platform, compact: Boolean = false) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = if (compact) RoundedCornerShape(4.dp) else RoundedCornerShape(8.dp)) {
        Text(platform.shortLabel, Modifier.padding(horizontal = if (compact) 4.dp else 6.dp, vertical = if (compact) 2.dp else 6.dp), color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 9.sp else 10.sp,
                lineHeight = if (compact) 12.sp else 16.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun UnreadBadge(count: Int) {
    if (count > 0) Surface(color = MaterialTheme.colorScheme.inverseSurface, shape = RoundedCornerShape(6.dp)) {
        Text(if (count > 99) "99+" else count.toString(), Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.inverseOnSurface)
    }
}
