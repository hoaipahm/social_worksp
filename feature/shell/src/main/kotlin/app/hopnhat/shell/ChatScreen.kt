package app.hopnhat.shell

import android.app.Activity
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import app.hopnhat.ui.AppIcons as Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.hopnhat.model.*
import app.hopnhat.ui.WallpaperSurface
import app.hopnhat.ui.LocalPanelAlpha
import app.hopnhat.ui.AttachmentFiles
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal enum class ConversationAction { BLOCK, MUTE, DELETE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatScreen(conversation: Conversation?, messages: List<ChatMessage>, appearance: Appearance, demo: Boolean,
    back: () -> Unit, openSettings: () -> Unit, onAction: suspend (ConversationAction) -> Unit) {
    var attachments by rememberSaveable { mutableStateOf(false) }
    var original by rememberSaveable { mutableStateOf(true) }
    var draft by rememberSaveable(conversation?.id) { mutableStateOf("") }
    var notice by remember { mutableStateOf(false) }
    val snackbars = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val files = remember(context) { AttachmentFiles(context.applicationContext) }
    var menu by remember { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var pendingSave by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingMime by rememberSaveable { mutableStateOf<String?>(null) }
    val actionError = stringResource(R.string.chat_action_failed)
    val fileError = stringResource(R.string.file_action_failed)
    val savedMessage = stringResource(R.string.file_saved)
    val documentSaved = stringResource(R.string.document_saved)
    val localUpdated = stringResource(R.string.local_chat_updated)
    val shareTitle = stringResource(R.string.share_file)
    val blocked = conversation?.blocked == true
    val panelColor = MaterialTheme.colorScheme.surface.copy(alpha = LocalPanelAlpha.current)
    val menuLabel = stringResource(R.string.chat_options)
    fun showNotice(message: String) { scope.launch { snackbars.showSnackbar(message) } }
    fun runAction(action: ConversationAction) {
        if (busy || conversation == null) return
        busy = true
        scope.launch {
            try {
                onAction(action)
                if (action != ConversationAction.DELETE) showNotice(localUpdated)
            } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { showNotice(actionError) }
            finally { busy = false }
        }
    }
    val saveDocument = rememberLauncherForActivityResult(StartActivityForResult()) { result ->
        val message = pendingPath?.let { path -> ChatMessage(pendingSave.orEmpty(), "", "", false,
            attachmentPath = path, attachmentMimeType = pendingMime) }
        pendingSave = null
        pendingPath = null
        pendingMime = null
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null && message != null) {
            busy = true
            scope.launch {
                try { files.saveToDocument(message, uri); showNotice(documentSaved) }
                catch (exception: CancellationException) { throw exception }
                catch (_: Exception) { showNotice(fileError) }
                finally { busy = false }
            }
        }
    }
    fun save(message: ChatMessage) {
        if (busy || pendingSave != null) return
        busy = true
        scope.launch {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    files.saveToDownloads(message)
                    showNotice(savedMessage)
                } else {
                    val file = files.file(message)
                    pendingSave = message.id
                    pendingPath = file.path
                    pendingMime = message.attachmentMimeType
                    saveDocument.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = message.attachmentMimeType
                        putExtra(Intent.EXTRA_TITLE, file.name)
                    })
                }
            } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { pendingSave = null; pendingPath = null; pendingMime = null; showNotice(fileError) }
            finally { busy = false }
        }
    }
    val previewMessage = stringResource(R.string.demo_send_disabled)
    val notificationChannel = conversation?.platform in listOf(Platform.ZALO, Platform.WHATSAPP, Platform.MESSENGER)
    WallpaperSurface(appearance.chatWallpaper, appearance.wallpaperOpacity, Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().imePadding()) {
        Surface(color = panelColor, contentColor = MaterialTheme.colorScheme.onSurface) {
            Column {
                Row(Modifier.fillMaxWidth().padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = back) { Icon(Icons.Outlined.ArrowBack, stringResource(R.string.back)) }
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(conversation?.title.orEmpty().split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) },
                                style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(conversation?.title.orEmpty(), style = MaterialTheme.typography.titleMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(conversation?.platform?.label.orEmpty(),
                            style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = openSettings) { Icon(Icons.Outlined.Palette, stringResource(R.string.appearance)) }
                    Box {
                        TextButton(onClick = { menu = true }, enabled = !busy && conversation != null,
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).semantics { contentDescription = menuLabel }) {
                            Text("⋮", style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.testTag("chat-menu"))
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text(stringResource(if (conversation?.muted == true) R.string.unmute_chat else R.string.mute_chat)) },
                                onClick = { menu = false; runAction(ConversationAction.MUTE) })
                            DropdownMenuItem(text = { Text(stringResource(if (blocked) R.string.unblock_chat else R.string.block_chat)) },
                                onClick = { menu = false; runAction(ConversationAction.BLOCK) })
                            DropdownMenuItem(text = { Text(stringResource(R.string.delete_chat), color = MaterialTheme.colorScheme.error) },
                                onClick = { menu = false; confirmDelete = true })
                            Text(stringResource(R.string.local_chat_scope), Modifier.widthIn(max = 280.dp).padding(16.dp),
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (demo) Text(stringResource(R.string.demo_data), Modifier.padding(start = 60.dp, bottom = 10.dp),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (blocked || conversation?.muted == true) Text(
                    stringResource(if (blocked) R.string.chat_blocked else R.string.chat_muted),
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
        Box(Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize().testTag("chat-messages"), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.today), style = MaterialTheme.typography.labelSmall) } }
                if (notificationChannel) item { Text(stringResource(R.string.notification_limit), style = MaterialTheme.typography.bodySmall) }
                items(messages, key = { it.id }, contentType = { it.kind }) { message ->
                    MessageBubble(message, appearance.bubbleTransparency, demo, busy || pendingSave != null,
                        save = { save(message) }, share = {
                            try { context.startActivity(Intent.createChooser(files.shareIntent(message), shareTitle)) }
                            catch (_: Exception) { scope.launch { snackbars.showSnackbar(fileError) } }
                        })
                }
            }
        }
        Surface(color = panelColor, contentColor = MaterialTheme.colorScheme.onSurface) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { attachments = true }, enabled = !blocked) { Icon(Icons.Outlined.AttachFile, stringResource(R.string.attachments)) }
                TextField(draft, { draft = it }, Modifier.weight(1f).testTag("chat-composer"),
                    enabled = !blocked,
                    placeholder = { Text(stringResource(R.string.message_hint, conversation?.title.orEmpty()), maxLines = 1) },
                    maxLines = 3, shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = LocalPanelAlpha.current),
                        unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = LocalPanelAlpha.current),
                        disabledContainerColor = MaterialTheme.colorScheme.background.copy(alpha = LocalPanelAlpha.current),
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    ))
                FilledIconButton(onClick = {
                    if (snackbars.currentSnackbarData == null) scope.launch { snackbars.showSnackbar(previewMessage) }
                }, enabled = !blocked, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(16.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary)) {
                    Icon(Icons.Outlined.ArrowUpward, stringResource(R.string.send))
                }
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
    SnackbarHost(snackbars, Modifier.align(Alignment.BottomCenter).imePadding().padding(bottom = 88.dp))
    }
    if (confirmDelete) AlertDialog(onDismissRequest = { if (!busy) confirmDelete = false },
        title = { Text(stringResource(R.string.delete_chat)) },
        text = { Text(stringResource(R.string.delete_chat_detail)) },
        confirmButton = { TextButton(enabled = !busy, onClick = { confirmDelete = false; runAction(ConversationAction.DELETE) }) {
            Text(stringResource(R.string.confirm_delete), color = MaterialTheme.colorScheme.error)
        } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } })
    val lightBars = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    if (attachments) ModalBottomSheet(onDismissRequest = { attachments = false },
        properties = ModalBottomSheetProperties(isAppearanceLightStatusBars = lightBars, isAppearanceLightNavigationBars = lightBars)) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.attachments), style = MaterialTheme.typography.titleLarge)
            if (notificationChannel) {
                Text(stringResource(R.string.notification_limit))
                Button(onClick = { notice = true; attachments = false }) { Text(stringResource(R.string.open_full)) }
            } else {
                val choices = listOf(R.string.photos to Icons.Outlined.Image, R.string.video to Icons.Outlined.Videocam,
                    R.string.music to Icons.Outlined.MusicNote, R.string.files to Icons.Outlined.InsertDriveFile,
                    R.string.location to Icons.Outlined.LocationOn, R.string.contacts to Icons.Outlined.PersonOutline)
                choices.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { (label, icon) ->
                            TextButton(onClick = { notice = true }) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(icon, null, Modifier.size(36.dp)); Text(stringResource(label))
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.send_original), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.original_detail), style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(original, { original = it })
                }
                Text(stringResource(R.string.attachment_detail), style = MaterialTheme.typography.bodySmall)
                if (notice) Text(stringResource(R.string.placeholder_action), color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, transparency: Int, demo: Boolean, busy: Boolean, save: () -> Unit, share: () -> Unit) {
    val foreground = if (message.outgoing && transparency < 50) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (message.outgoing) Alignment.End else Alignment.Start) {
        Surface(shape = RoundedCornerShape(16.dp), modifier = Modifier.widthIn(max = 285.dp),
            color = (if (message.outgoing) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surface)
                .copy(alpha = transparencyAlpha(transparency)),
            contentColor = foreground) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (message.kind) {
                    "IMAGE" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(R.string.attachment_photo_one, R.string.attachment_photo_two).forEach { label ->
                                Box(Modifier.size(96.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                                    Text(stringResource(label), color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                        Text(message.body, style = MaterialTheme.typography.bodyMedium)
                    }
                    "AUDIO" -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.PlayCircle, null, Modifier.size(36.dp))
                        Column {
                            Text(message.body, style = MaterialTheme.typography.titleSmall)
                            message.durationLabel?.let { Text(it, style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                    "VIDEO" -> Box(Modifier.size(200.dp, 110.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.PlayCircle, stringResource(R.string.video), Modifier.size(42.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    "UPLOAD" -> {
                        Box(Modifier.size(200.dp, 100.dp), contentAlignment = Alignment.Center) {
                            message.transferProgress?.let { progress ->
                                CircularProgressIndicator(progress = { progress.coerceIn(0f, 1f) },
                                    color = foreground,
                                    trackColor = foreground.copy(alpha = 0.2f))
                            }
                        }
                        Text(stringResource(R.string.upload_sample, message.body), style = MaterialTheme.typography.labelSmall)
                    }
                    "FILE" -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Description, null)
                        Column { Text(message.body, style = MaterialTheme.typography.titleSmall); Text(stringResource(R.string.file_sample), style = MaterialTheme.typography.bodySmall) }
                    }
                    else -> Text(message.body, style = MaterialTheme.typography.bodyMedium)
                }
                if (message.attachmentPath != null) {
                    if (demo) Text(stringResource(R.string.sample_attachment), style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = save, enabled = !busy, modifier = Modifier.testTag("save-${message.id}"),
                            colors = ButtonDefaults.textButtonColors(contentColor = foreground)) {
                            Text(stringResource(R.string.save_file), color = LocalContentColor.current)
                        }
                        TextButton(onClick = share, enabled = !busy, modifier = Modifier.testTag("share-${message.id}"),
                            colors = ButtonDefaults.textButtonColors(contentColor = foreground)) {
                            Text(stringResource(R.string.share_file), color = LocalContentColor.current)
                        }
                    }
                }
            }
        }
        if (message.timeLabel.isNotEmpty()) Text(message.timeLabel, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.labelSmall)
    }
}
