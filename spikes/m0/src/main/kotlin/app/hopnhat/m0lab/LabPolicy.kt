package app.hopnhat.m0lab

import java.net.URI
import java.util.Locale

enum class WebPlatform(val entry: String, val domains: Set<String>) {
    ZALO("https://chat.zalo.me/", setOf("zalo.me", "zaloapp.com", "zaloapp.vn", "zdn.vn")),
    WHATSAPP("https://web.whatsapp.com/", setOf("whatsapp.com", "whatsapp.net")),
    MESSENGER("https://www.messenger.com/", setOf("messenger.com", "facebook.com", "fbcdn.net", "fbsbx.com")),
    FACEBOOK("https://www.facebook.com/", setOf("facebook.com", "fbcdn.net", "fbsbx.com"));

    fun allows(url: String): Boolean = try {
        val uri = URI(url)
        val host = uri.host?.lowercase(Locale.ROOT)
        uri.scheme.equals("https", true) && uri.rawUserInfo == null && (uri.port == -1 || uri.port == 443) &&
            host != null && domains.any { host == it || host.endsWith(".$it") }
    } catch (_: Exception) { false }
}

object NotificationPolicy {
    val packages = linkedMapOf("com.zing.zalo" to 0, "com.facebook.orca" to 1,
        "com.facebook.mlite" to 1, "com.whatsapp" to 2, "com.whatsapp.w4b" to 2)
    fun accepts(packageName: String, selected: Set<String>): Boolean = packageName in packages && packageName in selected
}

data class SoakSnapshot(val elapsedMs: Long, val restarts: Int, val lastHeartbeatAgeMs: Long, val sameBoot: Boolean) {
    val observationReady: Boolean get() = sameBoot && elapsedMs >= 86_400_000L && restarts == 0 && lastHeartbeatAgeMs in 0..180_000
}
