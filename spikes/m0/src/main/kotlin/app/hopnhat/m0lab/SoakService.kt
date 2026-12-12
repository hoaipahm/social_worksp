package app.hopnhat.m0lab

import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.net.*
import android.os.*
import android.provider.Settings
import kotlinx.coroutines.*

object LabRuntime {
    @Volatile var serviceRunning = false
    @Volatile var listenerConnected = false
    @Volatile var network = 0
    @Volatile var imapState = ImapState.STOPPED
    @Volatile var imapCycles = 0
    @Volatile var imapNewMessages = 0
}

class SoakService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val preferences by lazy { getSharedPreferences("lab", MODE_PRIVATE) }
    private val connectivity by lazy { getSystemService(ConnectivityManager::class.java) }
    private var registered = false
    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) = updateNetwork()
        override fun onLost(network: Network) = updateNetwork()
    }

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("m0-soak", getString(R.string.service_channel), NotificationManager.IMPORTANCE_LOW))
        val launch = PendingIntent.getActivity(this, 0, Intent(this, LabActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 1, Intent(this, SoakService::class.java).setAction(STOP), PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(this, "m0-soak").setSmallIcon(R.drawable.ic_lab_notification)
            .setContentTitle(getString(R.string.service_title)).setContentText(getString(R.string.service_detail))
            .setContentIntent(launch).setOngoing(true).addAction(Notification.Action.Builder(null, getString(R.string.stop), stop).build()).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(100, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(100, notification)
        LabRuntime.serviceRunning = true
        val boot = Settings.Global.getInt(contentResolver, Settings.Global.BOOT_COUNT, -1)
        val continuing = preferences.getBoolean("soak_requested", false)
        val sameBoot = preferences.getInt("boot", -2) == boot
        val starts = if (continuing && sameBoot) preferences.getInt("service_starts", 0) + 1 else 1
        val now = SystemClock.elapsedRealtime()
        preferences.edit().putBoolean("soak_requested", true).putInt("service_starts", starts).putInt("boot", boot)
            .putLong("segment_start", now).apply {
                if (!continuing || !sameBoot) putLong("session_start", now)
            }.apply()
        LabJournal.record(this, LabEvent.SERVICE_START, "service_start_count" to starts, "boot_changed" to !sameBoot)
        try {
            connectivity.registerDefaultNetworkCallback(callback)
            registered = true
        } catch (_: RuntimeException) { LabJournal.record(this, LabEvent.NETWORK_CHANGED, "network" to 0) }
        scope.launch {
            while (isActive) { heartbeat(); delay(60_000) }
        }
    }

    private fun updateNetwork() {
        val capabilities = connectivity.getNetworkCapabilities(connectivity.activeNetwork)
        val previous = LabRuntime.network
        LabRuntime.network = when {
            capabilities == null || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) -> 0
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> 2
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> 1
            else -> 3
        }
        if (previous != LabRuntime.network) {
            LabJournal.record(this, LabEvent.NETWORK_CHANGED, "network" to LabRuntime.network)
            ImapProbe.networkChanged()
            TelegramProbe.networkChanged()
        }
    }

    private fun heartbeat() {
        updateNetwork()
        val now = SystemClock.elapsedRealtime()
        val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val last = preferences.getLong("last_heartbeat", now)
        val elapsed = now - preferences.getLong("session_start", now)
        preferences.edit().putLong("last_heartbeat", now).apply()
        LabJournal.record(this, LabEvent.HEARTBEAT, "session_elapsed_ms" to elapsed,
            "since_heartbeat_ms" to (now - last), "network" to LabRuntime.network,
            "battery_percent" to (if (level >= 0 && scale > 0) 100 * level / scale else -1),
            "charging" to ((battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0),
            "interactive" to getSystemService(PowerManager::class.java).isInteractive,
            "authenticated" to (LabRuntime.imapState == ImapState.IDLE || TelegramProbe.ready))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) {
            preferences.edit().putBoolean("soak_requested", false).apply()
            ImapProbe.stop()
            TelegramProbe.close()
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        LabJournal.record(this, LabEvent.SERVICE_TIMEOUT, "state" to fgsType)
        preferences.edit().putBoolean("soak_requested", false).apply()
        stopSelf()
    }

    override fun onDestroy() {
        LabRuntime.serviceRunning = false
        if (registered) connectivity.unregisterNetworkCallback(callback)
        scope.cancel()
        ImapProbe.stop()
        TelegramProbe.close()
        LabJournal.record(this, LabEvent.SERVICE_STOP)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    companion object { const val STOP = "app.hopnhat.m0lab.STOP" }
}

class LabBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val preferences = context.getSharedPreferences("lab", Context.MODE_PRIVATE)
        if (preferences.getBoolean("restore_on_boot", false) && preferences.getBoolean("soak_requested", false)) {
            LabJournal.record(context, LabEvent.BOOT)
            try { context.startForegroundService(Intent(context, SoakService::class.java)) }
            catch (_: RuntimeException) { preferences.edit().putBoolean("soak_requested", false).apply() }
        }
    }
}
