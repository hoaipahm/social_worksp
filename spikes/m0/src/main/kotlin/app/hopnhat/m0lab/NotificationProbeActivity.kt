package app.hopnhat.m0lab

import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.widget.CheckBox
import android.widget.EditText

class NotificationProbeActivity : LabScreen() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        layout(R.string.notification_probe, secure = true)
        text(getString(R.string.notification_scope))
        val preferences = getSharedPreferences("lab", MODE_PRIVATE)
        val selected = preferences.getStringSet("notification_packages", emptySet()).orEmpty().toMutableSet()
        NotificationPolicy.packages.forEach { (packageName, _) ->
            CheckBox(this).apply {
                text = packageName
                isChecked = packageName in selected
                minHeight = dp(48)
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selected.add(packageName) else selected.remove(packageName)
                    preferences.edit().putStringSet("notification_packages", selected.toSet()).apply()
                    ProbeTargets.clear()
                }
                column.addView(this)
            }
        }
        button(R.string.notification_access) {
            if (selected.isEmpty()) { message(R.string.select_platform); return@button }
            try {
                if (Build.VERSION.SDK_INT >= 30) startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
                    .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, ComponentName(this, ProbeNotificationListener::class.java).flattenToString()))
                else startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            } catch (_: RuntimeException) { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        text(getString(R.string.restricted_settings_help))
        button(R.string.refresh_targets) { showTargets() }
        button(R.string.clear_targets) { ProbeTargets.clear(); message(R.string.cleared) }
        text(getString(R.string.listener_status, LabRuntime.listenerConnected.toString()))
    }

    private fun showTargets() {
        val targets = ProbeTargets.list()
        if (targets.isEmpty()) { message(R.string.no_targets); return }
        val labels = targets.map { target ->
            val platform = listOf("Zalo", "Messenger", "WhatsApp")[target.platform]
            val time = android.text.format.DateFormat.format("HH:mm:ss", target.time)
            "$platform · $time · ${target.title} · ${getString(if (target.removed) R.string.removed else R.string.active)}"
        }.toTypedArray()
        AlertDialog.Builder(this).setTitle(R.string.choose_target).setItems(labels) { _, index ->
            val target = targets[index]
            val input = EditText(this).apply { hint = getString(R.string.reply_text); isSaveEnabled = false }
            AlertDialog.Builder(this).setTitle(R.string.confirm_reply).setMessage(labels[index])
                .setView(input).setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.send_reply) { _, _ ->
                    val text = input.text.toString().trim()
                    input.text.clear()
                    if (text.isEmpty() || text.length > 4_000) message(R.string.reply_invalid)
                    else message(if (ProbeNotificationListener.reply(this, target, text)) R.string.handed_off else R.string.reply_failed)
                }.show()
        }.setNegativeButton(R.string.cancel, null).show()
    }
}
