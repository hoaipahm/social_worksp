package app.hopnhat

import android.content.Context
import app.hopnhat.database.WorkspaceRepository
import app.hopnhat.testing.DemoFixtures
import java.io.File

internal suspend fun initializeFlavor(context: Context, repository: WorkspaceRepository) {
    val directory = File(context.filesDir, "attachments").apply { mkdirs() }
    val types = mapOf("IMAGE" to ("jpg" to "image/jpeg"), "AUDIO" to ("wav" to "audio/wav"),
        "VIDEO" to ("mp4" to "video/mp4"), "FILE" to ("pdf" to "application/pdf"))
    val messages = DemoFixtures.messages.map { message ->
        val type = types[message.kind] ?: return@map message
        val name = "hopnhat-sample.${type.first}"
        val destination = File(directory, name)
        if (!destination.isFile || destination.length() == 0L) {
            val temporary = File.createTempFile("sample-", ".part", directory)
            try {
                context.assets.open("attachments/$name").use { input -> temporary.outputStream().use { input.copyTo(it) } }
                check(temporary.renameTo(destination)) { "Could not prepare sample attachment" }
            } finally { temporary.delete() }
        }
        message.copy(attachmentPath = destination.absolutePath, attachmentMimeType = type.second)
    }
    repository.seedDemo(DemoFixtures.conversations, messages)
}
