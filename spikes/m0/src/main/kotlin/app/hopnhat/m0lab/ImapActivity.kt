package app.hopnhat.m0lab

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView

class ImapActivity : LabScreen() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status: TextView
    private val refresh = object : Runnable {
        override fun run() {
            status.text = getString(R.string.imap_status, LabRuntime.imapState.name, LabRuntime.imapCycles,
                LabRuntime.imapNewMessages, getString(if (LabRuntime.network == 2) R.string.cellular else R.string.not_cellular))
            handler.postDelayed(this, 1_000)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        layout(R.string.imap_probe, secure = true)
        text(getString(R.string.imap_scope))
        officialLink(R.string.gmail_app_password_page, "https://myaccount.google.com/apppasswords")
        status = text("")
        val username = field(R.string.email)
        val password = field(R.string.app_password, secret = true)
        button(R.string.start_imap) {
            if (!LabRuntime.serviceRunning) { message(R.string.start_soak_first); return@button }
            val account = username.text.toString().trim()
            val secret = password.text.toString().replace(" ", "").toCharArray()
            if (account.length !in 3..254 || '@' !in account || secret.isEmpty()) {
                secret.fill('\u0000'); message(R.string.invalid_credentials); return@button
            }
            if (ImapProbe.start(applicationContext, account, secret)) { username.text.clear(); password.text.clear() }
            else message(R.string.already_running)
        }
        button(R.string.stop_imap) { ImapProbe.stop() }
    }
    override fun onResume() { super.onResume(); handler.post(refresh) }
    override fun onPause() { handler.removeCallbacks(refresh); super.onPause() }
}
