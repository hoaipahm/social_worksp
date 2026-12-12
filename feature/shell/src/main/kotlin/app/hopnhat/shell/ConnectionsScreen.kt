package app.hopnhat.shell

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import app.hopnhat.ui.AppIcons as Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.hopnhat.model.Platform

@Composable
internal fun ConnectionsScreen(demo: Boolean, openSettings: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.connections), demo) {
            IconButton(onClick = openSettings) { Icon(Icons.Outlined.Palette, stringResource(R.string.appearance)) }
        }
        Text(stringResource(R.string.local_first), style = MaterialTheme.typography.bodySmall)
        Surface(shape = MaterialTheme.shapes.large) {
            Column {
                Platform.entries.sortedBy { if (it == Platform.EMAIL) 1 else if (it == Platform.TELEGRAM) 0 else 2 }.forEach { platform ->
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PlatformBadge(platform)
                        Column(Modifier.weight(1f)) {
                            Text(platform.label, style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(if (platform == Platform.TELEGRAM || platform == Platform.EMAIL) R.string.direct_connection else R.string.via_notification),
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            Text(stringResource(if (demo) R.string.sample_status else R.string.setup_required), style = MaterialTheme.typography.labelSmall)
                            Text(stringResource(R.string.no_measurement), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        Surface(shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.background), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.background_detail), style = MaterialTheme.typography.bodySmall)
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }) {
                    Text(stringResource(R.string.open_settings))
                }
            }
        }
        Text(stringResource(R.string.privacy_status), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 16.dp))
    }
}
