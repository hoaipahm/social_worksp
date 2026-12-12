package app.hopnhat.m0lab

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.widget.TextView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*

class LabActivity : LabScreen() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status: TextView
    private val refresh = object : Runnable {
        override fun run() { updateStatus(); handler.postDelayed(this, 1_000) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        layout(R.string.app_name)
        text(getString(R.string.lab_scope))
        status = text("")
        button(R.string.start_soak) {
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            } else startSoak()
        }
        button(R.string.stop) {
            getSharedPreferences("lab", MODE_PRIVATE).edit().putBoolean("soak_requested", false).apply()
            if (LabRuntime.serviceRunning) startService(Intent(this, SoakService::class.java).setAction(SoakService.STOP))
            else {
                ImapProbe.stop()
                TelegramProbe.close()
                LabJournal.record(this, LabEvent.SERVICE_STOP, "state" to 0)
            }
        }
        button(R.string.battery_settings) {
            try { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
            catch (_: RuntimeException) { openAppSettings() }
        }
        val preferences = getSharedPreferences("lab", MODE_PRIVATE)
        android.widget.CheckBox(this).apply {
            setText(R.string.restore_boot)
            isChecked = preferences.getBoolean("restore_on_boot", false)
            setOnCheckedChangeListener { _, checked -> preferences.edit().putBoolean("restore_on_boot", checked).apply() }
            column.addView(this)
        }
        button(R.string.notification_probe) { startActivity(Intent(this, NotificationProbeActivity::class.java)) }
        button(R.string.telegram_probe) { startActivity(Intent(this, TelegramActivity::class.java)) }
        button(R.string.imap_probe) { startActivity(Intent(this, ImapActivity::class.java)) }
        text(getString(R.string.web_scope))
        button(R.string.web_zalo) { openWeb(ZaloWebActivity::class.java) }
        button(R.string.web_whatsapp) { openWeb(WhatsappWebActivity::class.java) }
        button(R.string.web_messenger) { openWeb(MessengerWebActivity::class.java) }
        button(R.string.web_facebook) { openWeb(FacebookWebActivity::class.java) }
        button(R.string.export_report) {
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/x-ndjson"
                putExtra(Intent.EXTRA_TITLE, "hopnhat-m0-metadata.jsonl")
            }, 2)
        }
        text(getString(R.string.no_gate_claim))
    }

    private fun openWeb(activity: Class<*>) {
        if (Build.VERSION.SDK_INT < 28) { message(R.string.web_api_limit); return }
        startActivity(Intent(this, activity))
    }

    private fun startSoak() {
        try { ContextCompat.startForegroundService(this, Intent(this, SoakService::class.java)) }
        catch (_: RuntimeException) { message(R.string.start_failed) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startSoak()
        else if (requestCode == 1) message(R.string.notification_denied)
    }

    private fun openAppSettings() { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) }

    private fun updateStatus() {
        val preferences = getSharedPreferences("lab", MODE_PRIVATE)
        val now = SystemClock.elapsedRealtime()
        val boot = Settings.Global.getInt(contentResolver, Settings.Global.BOOT_COUNT, -1)
        val snapshot = SoakSnapshot((now - preferences.getLong("session_start", now)).coerceAtLeast(0),
            (preferences.getInt("service_starts", 1) - 1).coerceAtLeast(0),
            (now - preferences.getLong("last_heartbeat", now)).coerceAtLeast(0), boot == preferences.getInt("boot", -2))
        status.text = getString(R.string.soak_status, getString(if (LabRuntime.serviceRunning) R.string.running else R.string.stopped),
            snapshot.elapsedMs / 60_000, snapshot.restarts, snapshot.lastHeartbeatAgeMs / 1000,
            getString(when (LabRuntime.network) { 1 -> R.string.wifi; 2 -> R.string.cellular; else -> R.string.offline })) +
            "\n" + getString(if (snapshot.observationReady && LabRuntime.serviceRunning) R.string.review_observation else R.string.wait_24h) +
            if (LabJournal.writeFailed) "\n" + getString(R.string.journal_failed) else ""
    }

    override fun onResume() { super.onResume(); handler.post(refresh) }
    override fun onPause() { handler.removeCallbacks(refresh); super.onPause() }
    override fun onDestroy() { scope.cancel(); super.onDestroy() }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 2 || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        scope.launch {
            try {
                LabJournal.flush()
                withContext(Dispatchers.IO) {
                    checkNotNull(contentResolver.openOutputStream(uri)).use { LabJournal.export(applicationContext, it) }
                }
                message(R.string.exported)
            } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { message(R.string.export_failed) }
        }
    }
}
