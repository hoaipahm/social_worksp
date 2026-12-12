package app.hopnhat.shell

import androidx.compose.foundation.layout.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import app.hopnhat.ui.AppIcons as Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.*
import app.hopnhat.database.WorkspaceRepository
import app.hopnhat.model.Appearance
import app.hopnhat.ui.AppearanceStore
import app.hopnhat.ui.WallpaperSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HopNhatApp(repository: WorkspaceRepository, store: AppearanceStore, appearance: Appearance, demo: Boolean) {
    val navigation = rememberNavController()
    val entry by navigation.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "inbox"
    val model: ShellViewModel = viewModel(factory = viewModelFactory { initializer { ShellViewModel(repository) } })
    val conversations by model.conversations.collectAsStateWithLifecycle()
    val storageError by repository.storageError.collectAsStateWithLifecycle()
    val snackbars = remember { SnackbarHostState() }
    val tabs = listOf(
        Triple("inbox", R.string.inbox, Icons.Outlined.Inbox),
        Triple("items", R.string.items, Icons.Outlined.CheckCircleOutline),
        Triple("search", R.string.search, Icons.Outlined.Search),
        Triple("connections", R.string.connections, Icons.Outlined.Power),
    )
    val mainTab = tabs.any { it.first == route }
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        snackbarHost = { SnackbarHost(snackbars) },
        bottomBar = {
            if (mainTab) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { (destination, label, icon) ->
                    NavigationBarItem(
                        selected = route == destination,
                        onClick = {
                            navigation.navigate(destination) {
                                popUpTo(navigation.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, null, Modifier.size(22.dp)) },
                        label = { Text(stringResource(label), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.surface,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.onSurface,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        WallpaperSurface(if (route.startsWith("chat/")) null else appearance.appWallpaper, appearance.wallpaperOpacity,
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            if (storageError) {
                EmptyState(Icons.Outlined.Inbox, R.string.storage_error, R.string.storage_error_detail)
                return@WallpaperSurface
            }
            NavHost(navigation, startDestination = "inbox",
                enterTransition = { fadeIn(tween(120, delayMillis = 60)) },
                exitTransition = { fadeOut(tween(60)) },
                popEnterTransition = { fadeIn(tween(120, delayMillis = 60)) },
                popExitTransition = { fadeOut(tween(60)) }) {
                composable("inbox") {
                    InboxScreen(conversations, demo, { navigation.navigate("chat/$it") }, { navigation.navigate("settings") }, { navigation.navigate("search") })
                }
                composable("items") {
                    Column(Modifier.fillMaxSize().padding(20.dp)) {
                        ScreenHeading(stringResource(R.string.items), demo)
                        EmptyState(Icons.Outlined.CheckCircleOutline, R.string.task_empty, R.string.task_detail)
                    }
                }
                composable("search") {
                    val query by model.query.collectAsStateWithLifecycle()
                    val results by model.results.collectAsStateWithLifecycle()
                    SearchScreen(query, { model.query.value = it }, results, demo) { navigation.navigate("chat/$it") }
                }
                composable("connections") { ConnectionsScreen(demo) { navigation.navigate("settings") } }
                composable("settings") {
                    AppearanceScreen(store, appearance, { navigation.popBackStack() })
                }
                composable("chat/{id}") { backStack ->
                    val id = backStack.arguments?.getString("id").orEmpty()
                    val conversation = conversations?.firstOrNull { it.id == id }
                    val messages by remember(repository, id) { repository.messages(id) }
                        .collectAsStateWithLifecycle(initialValue = emptyList())
                    ChatScreen(conversation, messages, appearance, demo,
                        { navigation.popBackStack() }, { navigation.navigate("settings") },
                        onAction = { action ->
                            when (action) {
                                ConversationAction.BLOCK -> repository.setBlocked(id, conversation?.blocked != true)
                                ConversationAction.MUTE -> repository.setMuted(id, conversation?.muted != true)
                                ConversationAction.DELETE -> {
                                    repository.deleteConversation(id)
                                    navigation.popBackStack()
                                }
                            }
                        })
                }
            }
        }
    }
}

@Composable
internal fun ScreenHeading(title: String, demo: Boolean, action: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            if (demo) Text(stringResource(R.string.demo_data), Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        action?.invoke()
    }
}

@Composable
internal fun EmptyState(icon: androidx.compose.ui.graphics.vector.ImageVector, title: Int, detail: Int) {
    Column(Modifier.fillMaxWidth().padding(vertical = 64.dp, horizontal = 20.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(icon, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(detail), style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
