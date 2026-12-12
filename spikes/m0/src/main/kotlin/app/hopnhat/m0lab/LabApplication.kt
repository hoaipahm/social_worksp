package app.hopnhat.m0lab

import android.app.Application
import android.os.Build
import android.webkit.WebView

class LabApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 28) {
            val process = getProcessName().substringAfter(':', "")
            if (process.startsWith("web_")) WebView.setDataDirectorySuffix(process)
        }
    }
}
