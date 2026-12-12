package app.hopnhat.m0lab

import android.content.Context
import jakarta.mail.*
import jakarta.mail.event.MessageCountAdapter
import jakarta.mail.event.MessageCountEvent
import java.util.Properties
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import org.eclipse.angus.mail.imap.IMAPFolder
import org.eclipse.angus.mail.imap.IMAPStore

enum class ImapState { STOPPED, CONNECTING, IDLE, BACKOFF, AUTH_REQUIRED, ERROR, STOPPING }

object ImapProbe {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    @Volatile private var store: IMAPStore? = null
    private val networkWake = Channel<Unit>(Channel.CONFLATED)

    @Synchronized fun start(context: Context, username: String, password: CharArray): Boolean {
        if (job?.isActive == true || LabRuntime.imapState == ImapState.STOPPING) { password.fill('\u0000'); return false }
        require(username.length in 3..254 && '@' in username && password.isNotEmpty())
        val app = context.applicationContext
        LabRuntime.imapCycles = 0
        LabRuntime.imapNewMessages = 0
        job = scope.launch {
            var attempts = 0
            try {
                while (isActive) {
                    try {
                        LabRuntime.imapState = ImapState.CONNECTING
                        LabJournal.record(app, LabEvent.IMAP_CONNECTING)
                        val properties = Properties().apply {
                            setProperty("mail.imaps.ssl.enable", "true")
                            setProperty("mail.imaps.ssl.checkserveridentity", "true")
                            setProperty("mail.imaps.connectiontimeout", "15000")
                            setProperty("mail.imaps.timeout", "720000")
                            setProperty("mail.imaps.writetimeout", "15000")
                            setProperty("mail.imaps.peek", "true")
                        }
                        val connection = Session.getInstance(properties).getStore("imaps") as IMAPStore
                        store = connection
                        connection.connect("imap.gmail.com", 993, username, String(password))
                        check(connection.hasCapability("IDLE")) { "IDLE is unavailable" }
                        val folder = connection.getFolder("INBOX") as IMAPFolder
                        folder.open(Folder.READ_ONLY)
                        attempts = 0
                        LabJournal.record(app, LabEvent.IMAP_CONNECTED, "tls" to true, "authenticated" to true,
                            "is_cellular" to (LabRuntime.network == 2))
                        folder.addMessageCountListener(object : MessageCountAdapter() {
                            override fun messagesAdded(event: MessageCountEvent) {
                                val count = event.messages.size
                                LabRuntime.imapNewMessages += count
                                LabJournal.record(app, LabEvent.IMAP_NEW_MESSAGE, "new_messages" to count,
                                    "is_cellular" to (LabRuntime.network == 2))
                            }
                        })
                        val refresher = launch {
                            while (isActive) {
                                delay(9 * 60_000L)
                                folder.doCommand { protocol -> protocol.noop(); null }
                            }
                        }
                        try {
                            while (isActive && connection.isConnected) {
                                LabRuntime.imapState = ImapState.IDLE
                                LabRuntime.imapCycles++
                                val began = android.os.SystemClock.elapsedRealtime()
                                folder.idle(true)
                                LabJournal.record(app, LabEvent.IMAP_IDLE, "idle_cycles" to LabRuntime.imapCycles,
                                    "duration_ms" to (android.os.SystemClock.elapsedRealtime() - began),
                                    "is_cellular" to (LabRuntime.network == 2))
                            }
                        } finally {
                            refresher.cancel()
                            try { folder.close(false) } catch (_: Exception) { /* The store close below releases the socket. */ }
                        }
                    } catch (exception: CancellationException) { throw exception }
                    catch (_: AuthenticationFailedException) {
                        LabRuntime.imapState = ImapState.AUTH_REQUIRED
                        LabJournal.record(app, LabEvent.IMAP_ERROR, "state" to ImapState.AUTH_REQUIRED.ordinal)
                        break
                    } catch (_: Exception) {
                        if (!isActive) break
                        LabRuntime.imapState = ImapState.BACKOFF
                        LabJournal.record(app, LabEvent.IMAP_RECONNECT, "state" to LabRuntime.imapState.ordinal)
                        attempts++
                    } finally {
                        val previous = store
                        store = null
                        try { previous?.close() } catch (_: Exception) { /* Closing a failed connection is best effort. */ }
                    }
                    if (isActive) withTimeoutOrNull((1_000L shl attempts.coerceAtMost(6)).coerceAtMost(60_000)) { networkWake.receive() }
                }
            } finally {
                password.fill('\u0000')
                if (LabRuntime.imapState != ImapState.AUTH_REQUIRED) LabRuntime.imapState = ImapState.STOPPED
                LabJournal.record(app, LabEvent.IMAP_STOP)
            }
        }
        return true
    }

    fun networkChanged() {
        networkWake.trySend(Unit)
        scope.launch { try { store?.close() } catch (_: Exception) { /* Reconnect loop owns the next attempt. */ } }
    }

    @Synchronized fun stop() {
        if (job?.isActive != true) { LabRuntime.imapState = ImapState.STOPPED; return }
        LabRuntime.imapState = ImapState.STOPPING
        job?.cancel()
        scope.launch { try { store?.close() } catch (_: Exception) { /* Cancellation still wipes credentials. */ } }
    }
}
