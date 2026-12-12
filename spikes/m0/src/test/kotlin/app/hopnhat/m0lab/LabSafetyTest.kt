package app.hopnhat.m0lab

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.RemoteInput
import android.app.Person
import android.content.Context
import android.content.Intent
import android.service.notification.StatusBarNotification
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class LabSafetyTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test fun acceptsOnlyExplicitlySelectedNotificationPackages() {
        assertFalse(NotificationPolicy.accepts("com.whatsapp", emptySet()))
        assertFalse(NotificationPolicy.accepts("com.example.private", setOf("com.example.private")))
        assertFalse(NotificationPolicy.accepts("com.whatsapp.fake", setOf("com.whatsapp.fake")))
        assertTrue(NotificationPolicy.accepts("com.whatsapp", setOf("com.whatsapp")))
        assertFalse(NotificationPolicy.accepts("com.whatsapp.w4b", setOf("com.whatsapp")))
    }

    @Test fun rejectsCredentialsAndNotificationContentFromReportSchema() {
        assertThrows(IllegalArgumentException::class.java) {
            LabJournal.encode(LabEvent.HEARTBEAT, mapOf("password" to 1))
        }
        assertThrows(IllegalArgumentException::class.java) {
            LabJournal.encode(LabEvent.NOTIFICATION_POSTED, mapOf("state" to "secret message"))
        }
        val record = JSONObject(LabJournal.encode(LabEvent.NOTIFICATION_POSTED,
            mapOf("text_present" to true, "platform" to 1, "messages_count" to 2)))
        assertEquals("NOTIFICATION_POSTED", record.getString("event"))
        assertTrue(record.getBoolean("text_present"))
        assertFalse(record.has("text"))
        assertFalse(record.has("title"))
    }

    @Test fun blocksSpoofedDomainsCleartextAndCredentialUrls() {
        assertTrue(WebPlatform.FACEBOOK.allows("https://www.facebook.com/login/"))
        assertTrue(WebPlatform.MESSENGER.allows("https://static.xx.fbcdn.net/image.png"))
        listOf("http://www.facebook.com/", "https://facebook.com.evil.test/", "https://evilfacebook.com/",
            "https://facebook.com@evil.test/", "https://user:secret@facebook.com/", "https://facebook.com:444/",
            "file:///data/data/private", "javascript:alert(1)", "content://private/data", "https://127.0.0.1/")
            .forEach { assertFalse(it, WebPlatform.FACEBOOK.allows(it)) }
        assertFalse(WebPlatform.ZALO.allows("https://www.facebook.com/"))
        assertTrue(WebPlatform.ZALO.allows(WebPlatform.ZALO.entry))
    }

    @Test fun cannotPassSoakWithShortDurationRestartOldHeartbeatOrReboot() {
        assertFalse(SoakSnapshot(86_399_999, 0, 0, true).observationReady)
        assertFalse(SoakSnapshot(86_400_000, 1, 0, true).observationReady)
        assertFalse(SoakSnapshot(86_400_000, 0, 180_001, true).observationReady)
        assertFalse(SoakSnapshot(86_400_000, 0, 0, false).observationReady)
        assertTrue(SoakSnapshot(86_400_000, 0, 60_000, true).observationReady)
    }

    @Test fun explicitStopEndsOldObservationEvenWhenServiceIsAlreadyStopped() {
        val preferences = context.getSharedPreferences("lab", Context.MODE_PRIVATE)
        preferences.edit().putBoolean("soak_requested", true).commit()
        LabRuntime.serviceRunning = false
        val controller = Robolectric.buildActivity(LabActivity::class.java).setup()
        try {
            fun findStop(view: android.view.View): android.widget.Button? {
                if (view is android.widget.Button && view.text.toString() == context.getString(R.string.stop)) return view
                if (view is android.view.ViewGroup) for (index in 0 until view.childCount) {
                    findStop(view.getChildAt(index))?.let { return it }
                }
                return null
            }
            findStop(controller.get().findViewById(android.R.id.content))!!.performClick()
            assertFalse(preferences.getBoolean("soak_requested", true))
        } finally { controller.pause().stop().destroy() }
    }

    @Test fun buildsThirdPartyTelegramAuthorizationWithoutClaimingOfficialSmsApis() {
        val phone = authorizationRequest(TelegramState.PHONE, "+10000000000")!!
        assertEquals("setAuthenticationPhoneNumber", phone.getString("@type"))
        val settings = phone.getJSONObject("settings")
        assertFalse(settings.getBoolean("allow_sms_retriever_api"))
        assertTrue(settings.isNull("firebase_authentication_settings"))
        assertEquals(0, settings.getJSONArray("authentication_tokens").length())
        val email = authorizationRequest(TelegramState.EMAIL_CODE, "12345")!!.getJSONObject("code")
        assertEquals("emailAddressAuthenticationCode", email.getString("@type"))
        assertNull(authorizationRequest(TelegramState.READY, "not a message"))
        assertNull(authorizationRequest(TelegramState.UNSUPPORTED, "not a registration"))
    }

    @Test fun doesNotCountOutgoingBacklogOrUnknownMessagesAsFreshIncomingEvidence() {
        assertTrue(isFreshIncomingMessage(JSONObject().put("is_outgoing", false).put("date", 100), 100))
        assertFalse(isFreshIncomingMessage(JSONObject().put("is_outgoing", true).put("date", 101), 100))
        assertFalse(isFreshIncomingMessage(JSONObject().put("is_outgoing", false).put("date", 99), 100))
        assertFalse(isFreshIncomingMessage(JSONObject().put("date", 101), 100))
    }

    @Test
    @Config(sdk = [26])
    fun refusesUnsupportedWebProfileWithoutCrashingLifecycleOnAndroid8() {
        val controller = Robolectric.buildActivity(ZaloWebActivity::class.java).create().start().resume()
        try { assertTrue(controller.get().isFinishing) }
        finally { controller.pause().stop().destroy() }
    }

    @Test fun ignoresUnselectedNotificationsWithoutCreatingReplyTargets() {
        ProbeTargets.clear()
        val listener = Robolectric.buildService(ProbeNotificationListener::class.java).create().get()
        val notification = Notification.Builder(context, "test").setContentTitle("Private sender")
            .setContentText("Private content").setSmallIcon(R.drawable.ic_lab).build()
        val event = StatusBarNotification("com.whatsapp", "com.whatsapp", 1, null, 1, 0, 0,
            notification, android.os.Process.myUserHandle(), 1)
        listener.onNotificationPosted(event)
        assertTrue(ProbeTargets.list().isEmpty())
    }

    @Test fun recordsMessageStructureWithoutExportingSyntheticContentOrTitles() = runBlocking {
        ProbeTargets.clear()
        context.getSharedPreferences("lab", Context.MODE_PRIVATE).edit()
            .putStringSet("notification_packages", setOf("com.whatsapp")).commit()
        val controller = Robolectric.buildService(ProbeNotificationListener::class.java).create()
        try {
            val person = Person.Builder().setName("Synthetic private sender").build()
            val pending = PendingIntent.getBroadcast(context, 1, Intent("test.REPLY").setPackage(context.packageName), PendingIntent.FLAG_MUTABLE)
            val input = RemoteInput.Builder("test-reply").setLabel("Reply").build()
            val action = Notification.Action.Builder(null, "Reply", pending).addRemoteInput(input).build()
            val style = Notification.MessagingStyle(person)
                .addMessage("Synthetic secret one", 1, person).addMessage("Synthetic secret two", 2, person)
            val notification = Notification.Builder(context, "test").setStyle(style)
                .setSmallIcon(R.drawable.ic_lab).setShortcutId("synthetic-chat").addAction(action).build()
            val event = StatusBarNotification("com.whatsapp", "com.whatsapp", 2, null, 1, 0, 0,
                notification, android.os.Process.myUserHandle(), 2)
            controller.get().onNotificationPosted(event)
            assertEquals(1, ProbeTargets.list().size)
            controller.get().onNotificationRemoved(event)
            assertTrue(ProbeTargets.list().single().removed)
            LabJournal.flush()
            val output = ByteArrayOutputStream()
            LabJournal.export(context, output)
            val raw = output.toString("UTF-8")
            assertFalse(raw.contains("Synthetic secret"))
            assertFalse(raw.contains("Synthetic private sender"))
            assertFalse(raw.contains("test-reply"))
            val posted = raw.lineSequence().filter { it.isNotBlank() }.map(::JSONObject)
                .last { it.getString("event") == "NOTIFICATION_POSTED" }
            assertEquals(2, posted.getInt("messages_count"))
            assertEquals(1, posted.getInt("remote_input_count"))
            assertTrue(posted.getBoolean("messaging_style"))
            assertTrue(posted.getBoolean("shortcut_present"))
        } finally { controller.destroy(); ProbeTargets.clear() }
    }

    @Test fun cannotReplyToBusinessPackageAfterOnlyRegularWhatsappIsSelected() {
        context.getSharedPreferences("lab", Context.MODE_PRIVATE).edit()
            .putStringSet("notification_packages", setOf("com.whatsapp")).commit()
        val pending = PendingIntent.getBroadcast(context, 3, Intent("test.REPLY").setPackage(context.packageName), PendingIntent.FLAG_MUTABLE)
        val input = RemoteInput.Builder("reply").build()
        val action = Notification.Action.Builder(null, "Reply", pending).addRemoteInput(input).build()
        val stale = ReplyTarget("test", "com.whatsapp.w4b", 2, "Synthetic target", 0, action, input)
        assertFalse(ProbeNotificationListener.reply(context, stale, "Synthetic reply"))
    }

    @Test fun createsVisibleStoppableForegroundObservation() {
        val controller = Robolectric.buildService(SoakService::class.java).create()
        val service = controller.get()
        try {
            assertTrue(LabRuntime.serviceRunning)
            val manager = context.getSystemService(NotificationManager::class.java)
            assertNotNull(manager.getNotificationChannel("m0-soak"))
            assertEquals(100, shadowOf(service).lastForegroundNotificationId)
            service.onStartCommand(Intent(service, SoakService::class.java).setAction(SoakService.STOP), 0, 1)
            assertFalse(context.getSharedPreferences("lab", Context.MODE_PRIVATE).getBoolean("soak_requested", true))
        } finally { controller.destroy() }
        assertFalse(LabRuntime.serviceRunning)
    }

    @Test
    @Config(sdk = [26])
    fun startsObservationOnAndroid8WithoutCallingNewForegroundOverloads() {
        val controller = Robolectric.buildService(SoakService::class.java).create()
        try { assertEquals(100, shadowOf(controller.get()).lastForegroundNotificationId) }
        finally { controller.destroy() }
    }

    @Test
    @Config(sdk = [34])
    fun selectsSpecialUseOnAndroid14InsteadOfDataSync() {
        val controller = Robolectric.buildService(SoakService::class.java).create()
        try {
            assertEquals(android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                controller.get().foregroundServiceType)
        } finally { controller.destroy() }
    }
}
