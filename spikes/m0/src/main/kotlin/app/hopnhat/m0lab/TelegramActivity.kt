package app.hopnhat.m0lab

import android.os.*
import android.widget.TextView
import kotlinx.coroutines.*

class TelegramActivity : LabScreen() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var nativeStatus = R.string.native_checking
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status: TextView
    private val refresh = object : Runnable {
        override fun run() {
            val elapsed = if (TelegramProbe.readySince > 0) (SystemClock.elapsedRealtime() - TelegramProbe.readySince) / 60_000 else 0
            status.text = getString(nativeStatus) + "\n" + getString(R.string.telegram_status, TelegramProbe.state.name, TelegramProbe.errorCode, TelegramProbe.newMessages, elapsed)
            handler.postDelayed(this, 1_000)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        layout(R.string.telegram_probe, secure = true)
        text(getString(R.string.telegram_scope))
        officialLink(R.string.telegram_api_page, "https://my.telegram.org/apps")
        status = text("")
        val apiId = field(R.string.api_id)
        val apiHash = field(R.string.api_hash, secret = true)
        val start = button(R.string.start_telegram) {
            if (!LabRuntime.serviceRunning) { message(R.string.start_soak_first); return@button }
            val id = apiId.text.toString().toIntOrNull()
            val hash = apiHash.text.toString().trim()
            if (id == null || id <= 0 || !hash.matches(Regex("[a-fA-F0-9]{32}"))) { message(R.string.invalid_credentials); return@button }
            if (TelegramProbe.start(applicationContext, id, hash)) { apiId.text.clear(); apiHash.text.clear() }
            else message(R.string.native_or_running)
        }.apply { isEnabled = false }
        scope.launch {
            val nativeReady = withContext(Dispatchers.IO) { TelegramProbe.nativeAvailable() }
            nativeStatus = if (nativeReady) R.string.native_ready else R.string.native_missing
            start.isEnabled = nativeReady
            LabJournal.record(this@TelegramActivity, LabEvent.TELEGRAM_STATE, "native_ready" to nativeReady, "state" to TelegramProbe.state.ordinal)
        }
        text(getString(R.string.telegram_steps))
        val value = field(R.string.auth_value, secret = true)
        button(R.string.submit_auth) {
            val submitted = value.text.toString()
            value.text.clear()
            if (!TelegramProbe.submit(submitted)) message(R.string.auth_not_ready)
        }
        button(R.string.close_telegram) { TelegramProbe.close() }
        button(R.string.logout_telegram) {
            android.app.AlertDialog.Builder(this).setMessage(R.string.confirm_logout)
                .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.logout_telegram) { _, _ -> TelegramProbe.logOut() }.show()
        }
    }
    override fun onResume() { super.onResume(); handler.post(refresh) }
    override fun onPause() { handler.removeCallbacks(refresh); super.onPause() }
    override fun onDestroy() { scope.cancel(); super.onDestroy() }
}
