package app.hopnhat.m0lab

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.concurrent.ConcurrentHashMap

data class ReplyTarget(val key: String, val packageName: String, val platform: Int, val title: String, val time: Long,
    val action: Notification.Action, val input: RemoteInput, @Volatile var removed: Boolean = false)

object ProbeTargets {
    private val targets = ConcurrentHashMap<String, ReplyTarget>()
    fun list(): List<ReplyTarget> = targets.values.sortedByDescending { it.time }
    fun put(target: ReplyTarget) {
        targets[target.key] = target
        if (targets.size > 20) targets.values.minByOrNull { it.time }?.let { targets.remove(it.key) }
    }
    fun removed(key: String) { targets[key]?.removed = true }
    fun clear() { targets.clear() }
}

class ProbeNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        LabRuntime.listenerConnected = true
        LabJournal.record(this, LabEvent.LISTENER_CONNECTED)
        // Do not scan notifications that existed before the user enabled this experiment.
    }

    override fun onListenerDisconnected() {
        LabRuntime.listenerConnected = false
        LabJournal.record(this, LabEvent.LISTENER_DISCONNECTED)
        if (getSharedPreferences("lab", MODE_PRIVATE).getStringSet("notification_packages", emptySet()).orEmpty().isNotEmpty()) {
            requestRebind(ComponentName(this, ProbeNotificationListener::class.java))
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val selected = getSharedPreferences("lab", MODE_PRIVATE).getStringSet("notification_packages", emptySet()).orEmpty()
        if (!NotificationPolicy.accepts(sbn.packageName, selected)) return
        val platform = NotificationPolicy.packages.getValue(sbn.packageName)
        val notification = sbn.notification
        try {
            val extras = notification.extras
            val remoteInputs = notification.actions.orEmpty().sumOf { it.remoteInputs?.size ?: 0 }
            val summary = notification.flags and Notification.FLAG_GROUP_SUMMARY != 0
            LabJournal.record(this, LabEvent.NOTIFICATION_POSTED, "platform" to platform,
                "group_summary" to summary, "title_present" to extras.containsKey(Notification.EXTRA_TITLE),
                "text_present" to extras.containsKey(Notification.EXTRA_TEXT),
                "big_text_present" to extras.containsKey(Notification.EXTRA_BIG_TEXT),
                "messaging_style" to (extras.getString(Notification.EXTRA_TEMPLATE) == Notification.MessagingStyle::class.java.name),
                "messages_count" to (extras.getParcelableArray(Notification.EXTRA_MESSAGES)?.size ?: 0),
                "shortcut_present" to !notification.shortcutId.isNullOrBlank(), "remote_input_count" to remoteInputs)
            if (summary) return
            val action = notification.actions.orEmpty().firstOrNull { candidate ->
                candidate.remoteInputs.orEmpty().any { it.allowFreeFormInput }
            } ?: return
            val input = action.remoteInputs.first { it.allowFreeFormInput }
            // The title is shown only on the secure local confirmation screen; never journaled.
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().take(160)
            ProbeTargets.put(ReplyTarget(sbn.key, sbn.packageName, platform, title, sbn.postTime, action, input))
        } catch (_: RuntimeException) {
            LabJournal.record(this, LabEvent.NOTIFICATION_POSTED, "platform" to platform, "state" to -1)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        val selected = getSharedPreferences("lab", MODE_PRIVATE).getStringSet("notification_packages", emptySet()).orEmpty()
        if (!NotificationPolicy.accepts(sbn.packageName, selected)) return
        ProbeTargets.removed(sbn.key)
        LabJournal.record(this, LabEvent.NOTIFICATION_REMOVED, "platform" to NotificationPolicy.packages.getValue(sbn.packageName))
    }

    companion object {
        fun reply(context: Context, target: ReplyTarget, text: String): Boolean {
            require(text.isNotBlank() && text.length <= 4_000)
            val selected = context.getSharedPreferences("lab", MODE_PRIVATE).getStringSet("notification_packages", emptySet()).orEmpty()
            if (!NotificationPolicy.accepts(target.packageName, selected)) return false
            val bundle = Bundle().apply { putCharSequence(target.input.resultKey, text) }
            val intent = Intent()
            RemoteInput.addResultsToIntent(arrayOf(target.input), intent, bundle)
            val handedOff = try { target.action.actionIntent.send(context, 0, intent); true }
            catch (_: PendingIntent.CanceledException) { false }
            catch (_: SecurityException) { false }
            LabJournal.record(context, LabEvent.REPLY_ATTEMPT, "platform" to target.platform,
                "state" to if (target.removed) 1 else 0, "handoff" to handedOff)
            return handedOff
        }
    }
}
