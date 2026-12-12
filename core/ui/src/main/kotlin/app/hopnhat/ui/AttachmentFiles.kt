package app.hopnhat.ui

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import app.hopnhat.model.ChatMessage
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Exports only existing, app-owned attachments; never fetches a remote URL. */
class AttachmentFiles(private val context: Context) {
    fun file(message: ChatMessage): File {
        val root = File(context.filesDir, "attachments").canonicalFile
        val file = File(requireNotNull(message.attachmentPath)).canonicalFile
        require(file.path.startsWith(root.path + File.separator) && file.isFile && file.length() > 0) {
            "Attachment is not available in app-owned storage"
        }
        require(!message.attachmentMimeType.isNullOrBlank()) { "Attachment MIME type is missing" }
        return file
    }

    suspend fun saveToDownloads(message: ChatMessage): Uri = withContext(Dispatchers.IO) {
        check(Build.VERSION.SDK_INT >= 29) { "Use the system document picker on Android 8 and 9" }
        val source = file(message)
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, source.name)
            put(MediaStore.MediaColumns.MIME_TYPE, message.attachmentMimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/HopNhat")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
        try {
            checkNotNull(resolver.openOutputStream(uri)).use { output -> source.inputStream().use { it.copyTo(output) } }
            check(resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null) == 1)
            uri
        } catch (failure: Throwable) {
            try { resolver.delete(uri, null, null) }
            catch (cleanupFailure: Exception) { failure.addSuppressed(cleanupFailure) }
            throw failure
        }
    }

    suspend fun saveToDocument(message: ChatMessage, uri: Uri) = withContext(Dispatchers.IO) {
        val source = file(message)
        check(uri.scheme == "content") { "Expected a system document URI" }
        checkNotNull(context.contentResolver.openOutputStream(uri, "w")).use { output ->
            source.inputStream().use { it.copyTo(output) }
        }
    }

    fun shareIntent(message: ChatMessage): Intent {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".attachments", file(message))
        return Intent(Intent.ACTION_SEND).apply {
            type = message.attachmentMimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("attachment", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
