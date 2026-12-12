package app.hopnhat

import android.content.ContentProvider
import android.app.Application
import android.content.ContentValues
import android.content.Intent
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import app.hopnhat.model.ChatMessage
import app.hopnhat.ui.AttachmentFiles
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowContentResolver

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AttachmentFilesTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val files get() = AttachmentFiles(context)

    private fun provider(authority: String): DownloadTestProvider {
        val info = ProviderInfo().apply {
            this.authority = authority
            exported = true
            applicationInfo = context.applicationInfo
        }
        val provider = Robolectric.buildContentProvider(DownloadTestProvider::class.java).create(info).get()
        ShadowContentResolver.registerProviderInternal(authority, provider)
        return provider
    }

    private fun attachment(extension: String = "pdf", mime: String = "application/pdf"): ChatMessage {
        val destination = File(context.filesDir, "attachments/hopnhat-sample.$extension")
        destination.parentFile!!.mkdirs()
        context.assets.open("attachments/${destination.name}").use { input -> destination.outputStream().use { input.copyTo(it) } }
        return ChatMessage("test", "test-chat", "Sample", false, attachmentPath = destination.path, attachmentMimeType = mime)
    }

    @Test
    fun sharesEachFixtureUsingReadOnlyContentUris() {
        // FileProvider uses Android slash semantics, which do not match Windows JVM paths.
        assumeTrue("FileProvider is verified on the Android device on Windows hosts", File.separatorChar == '/')
        listOf("jpg" to "image/jpeg", "wav" to "audio/wav", "mp4" to "video/mp4", "pdf" to "application/pdf").forEach { (extension, mime) ->
            val message = attachment(extension, mime)
            val intent = files.shareIntent(message)
            val uri = intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)!!
            assertEquals(Intent.ACTION_SEND, intent.action)
            assertEquals(mime, intent.type)
            assertEquals("content", uri.scheme)
            assertEquals(context.packageName + ".attachments", uri.authority)
            assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, intent.flags)
            assertEquals(uri, intent.clipData!!.getItemAt(0).uri)
            val source = files.file(message).readBytes()
            val shared = context.contentResolver.openInputStream(uri)!!.use { it.readBytes() }
            assertArrayEquals(source, shared)
        }
    }

    @Test
    fun rejectsMissingEmptyAndOutOfScopeFiles() {
        val message = attachment()
        assertThrows(IllegalArgumentException::class.java) { files.file(message.copy(attachmentPath = null)) }
        val outside = File(context.filesDir, "private.txt").apply { writeText("private") }
        assertThrows(IllegalArgumentException::class.java) { files.shareIntent(message.copy(attachmentPath = outside.path)) }
        assertThrows(IllegalArgumentException::class.java) { files.file(message.copy(attachmentPath = outside.parentFile!!.path + "/attachments/../private.txt")) }
        files.file(message).writeBytes(byteArrayOf())
        assertThrows(IllegalArgumentException::class.java) { files.file(message) }
    }

    @Test
    fun publishesDownloadsOnlyAfterCopyingAllBytes() = runBlocking {
        val provider = provider(MediaStore.AUTHORITY)
        val message = attachment()
        files.saveToDownloads(message)
        assertEquals("Download/HopNhat", provider.inserted!!.getAsString(MediaStore.MediaColumns.RELATIVE_PATH))
        assertEquals(1, provider.inserted!!.getAsInteger(MediaStore.MediaColumns.IS_PENDING))
        assertEquals(0, provider.updated!!.getAsInteger(MediaStore.MediaColumns.IS_PENDING))
        assertArrayEquals(files.file(message).readBytes(), provider.destination.readBytes())
        assertFalse(provider.deleted)
    }

    @Test
    fun removesPendingDownloadWhenPublishingFails() = runBlocking {
        val provider = provider(MediaStore.AUTHORITY)
        provider.failPublish = true
        val message = attachment()
        try {
            files.saveToDownloads(message)
            fail("Expected a publish failure")
        } catch (_: IllegalStateException) {
            assertTrue(provider.deleted)
        }
    }

    @Test
    @Config(sdk = [26])
    fun writesLegacySaveAsDocumentWithoutStoragePermission() = runBlocking {
        val provider = provider("hopnhat-download-test")
        val message = attachment()
        files.saveToDocument(message, Uri.parse("content://hopnhat-download-test/selected.pdf"))
        assertArrayEquals(files.file(message).readBytes(), provider.destination.readBytes())
    }
}

class DownloadTestProvider : ContentProvider() {
    var inserted: ContentValues? = null
    var updated: ContentValues? = null
    var deleted = false
    var failPublish = false
    val destination: File get() = File(context!!.cacheDir, "test-download")
    override fun onCreate() = true
    override fun insert(uri: Uri, values: ContentValues?): Uri {
        inserted = ContentValues(values)
        return Uri.withAppendedPath(uri, "42")
    }
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor =
        ParcelFileDescriptor.open(destination, ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_TRUNCATE)
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        updated = ContentValues(values)
        return if (failPublish) 0 else 1
    }
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int { deleted = true; return 1 }
    override fun getType(uri: Uri) = "application/pdf"
    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
}
