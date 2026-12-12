package app.hopnhat.m0lab

import android.content.Context
import android.os.SystemClock
import java.io.File
import java.io.RandomAccessFile
import java.io.OutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import org.json.JSONObject

enum class LabEvent {
    SERVICE_START, HEARTBEAT, SERVICE_STOP, SERVICE_TIMEOUT, NETWORK_CHANGED, BOOT,
    LISTENER_CONNECTED, LISTENER_DISCONNECTED, NOTIFICATION_POSTED, NOTIFICATION_REMOVED,
    REPLY_ATTEMPT, IMAP_CONNECTING, IMAP_CONNECTED, IMAP_IDLE, IMAP_NEW_MESSAGE, IMAP_RECONNECT,
    IMAP_STOP, IMAP_ERROR, WEB_FINISHED, WEB_ERROR, WEB_BLOCKED, WEB_FILE_PICKER, WEB_MEDIA,
    TELEGRAM_STATE, TELEGRAM_NEW_MESSAGE, TELEGRAM_ERROR,
}

/** The export schema cannot contain arbitrary strings, notification contents or credentials. */
object LabJournal {
    private val keys = setOf("network", "battery_percent", "charging", "interactive", "service_start_count",
        "session_elapsed_ms", "since_heartbeat_ms", "group_summary", "title_present", "text_present",
        "big_text_present", "messaging_style", "messages_count", "shortcut_present", "remote_input_count", "platform",
        "handoff", "authenticated", "idle_cycles", "new_messages", "duration_ms", "http_status", "tls",
        "state", "is_cellular", "file_chooser", "camera", "microphone", "boot_changed", "native_ready")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private sealed interface Entry {
        data class Record(val context: Context, val line: String) : Entry
        data class Barrier(val completed: CompletableDeferred<Unit>) : Entry
    }
    private val queue = Channel<Entry>(capacity = 512)
    @Volatile var writeFailed = false
        private set

    init {
        scope.launch {
            for (entry in queue) {
                if (entry is Entry.Barrier) { entry.completed.complete(Unit); continue }
                val (context, line) = entry as Entry.Record
                try {
                    val file = file(context)
                    synchronized(this@LabJournal) {
                        RandomAccessFile(file, "rw").use { output ->
                            output.channel.lock().use {
                                check(output.length() < 16L * 1024 * 1024) { "Journal size limit reached" }
                                output.seek(output.length())
                                output.write((line + "\n").toByteArray(Charsets.UTF_8))
                            }
                        }
                    }
                } catch (_: Exception) { writeFailed = true }
            }
        }
    }

    fun encode(event: LabEvent, fields: Map<String, Any>): String {
        require(fields.keys.all { it in keys }) { "Unknown journal field" }
        require(fields.values.all { it is Int || it is Long || it is Boolean }) { "Journal values must be numeric or boolean" }
        return JSONObject().apply {
            put("event", event.name)
            put("wall_ms", System.currentTimeMillis())
            put("elapsed_ms", SystemClock.elapsedRealtime())
            fields.forEach { (key, value) -> put(key, value) }
        }.toString()
    }

    fun record(context: Context, event: LabEvent, vararg fields: Pair<String, Any>) {
        val line = encode(event, fields.toMap())
        if (!queue.trySend(Entry.Record(context.applicationContext, line)).isSuccess) writeFailed = true
    }

    suspend fun flush() = withTimeout(5_000) {
        val completed = CompletableDeferred<Unit>()
        queue.send(Entry.Barrier(completed))
        completed.await()
    }

    fun export(context: Context, output: OutputStream) = synchronized(this) {
        val file = file(context)
        RandomAccessFile(file, "rw").use { input ->
            input.channel.lock().use {
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    output.write(buffer, 0, count)
                }
            }
        }
    }

    private fun file(context: Context): File = File(context.filesDir, "m0-events.jsonl")
}
