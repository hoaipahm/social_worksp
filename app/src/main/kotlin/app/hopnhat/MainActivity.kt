package app.hopnhat

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.hopnhat.shell.HopNhatApp
import app.hopnhat.ui.HopNhatTheme
import app.hopnhat.model.isDark

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = getSharedPreferences("locale_setup", MODE_PRIVATE)
        if (!preferences.getBoolean("initialized", false)) {
            preferences.edit().putBoolean("initialized", true).apply()
            if (AppCompatDelegate.getApplicationLocales().isEmpty) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("vi"))
            }
        }
        enableEdgeToEdge()
        val application = application as HopNhatApplication
        setContent {
            val appearance by application.appearanceStore.appearance.collectAsStateWithLifecycle()
            appearance?.let { settings ->
                val dark = settings.isDark(isSystemInDarkTheme())
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
                HopNhatTheme(settings) {
                    HopNhatApp(application.repository, application.appearanceStore, settings, BuildConfig.IS_DEMO)
                }
            }
        }
    }
}
