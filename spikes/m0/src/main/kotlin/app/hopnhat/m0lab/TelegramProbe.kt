package app.hopnhat.m0lab

import android.content.Context
import android.os.Build
import android.os.SystemClock
import java.io.File
import kotlinx.coroutines.*
import org.drinkless.tdlib.JsonClient
import org.json.JSONObject

enum class TelegramState { STOPPED, STARTING, PHONE, CODE, PASSWORD, EMAIL, EMAIL_CODE, READY, UNSUPPORTED, CLOSING, ERROR }

internal fun isFreshIncomingMessage(message: JSONObject, sinceSeconds: Long): Boolean =
    !message.optBoolean("is_outgoing", true) && message.optLong("date", 0) >= sinceSeconds

internal fun authorizationRequest(state: TelegramState, value: String): JSONObject? = when (state) {
    TelegramState.PHONE -> JSONObject().put("@type", "setAuthenticationPhoneNumber").put("phone_number", value)
        .put("settings", JSONObject().put("@type", "phoneNumberAuthenticationSettings")
            .put("allow_flash_call", false).put("allow_missed_call", false).put("is_current_phone_number", false)
            .put("has_unknown_phone_number", false).put("allow_sms_retriever_api", false)
            .put("firebase_authentication_settings", JSONObject.NULL).put("authentication_tokens", org.json.JSONArray()))
    TelegramState.CODE -> JSONObject().put("@type", "checkAuthenticationCode").put("code", value)
    TelegramState.PASSWORD -> JSONObject().put("@type", "checkAuthenticationPassword").put("password", value)
    TelegramState.EMAIL -> JSONObject().put("@type", "setAuthenticationEmailAddress").put("email_address", value)
    TelegramState.EMAIL_CODE -> JSONObject().put("@type", "checkAuthenticationEmailCode")
        .put("code", JSONObject().put("@type", "emailAddressAuthenticationCode").put("code", value))
    else -> null
}

object TelegramProbe {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var worker: Job? = null
    @Volatile private var clientId = 0
    @Volatile private var closingSince = 0L
    @Volatile private var nativeLoaded = false
    @Volatile var state = TelegramState.STOPPED
        private set
    @Volatile var errorCode = 0
        private set
    @Volatile var newMessages = 0
        private set
    @Volatile var readySince = 0L
        private set
    @Volatile var authPending = false
        private set
    val ready: Boolean get() = state == TelegramState.READY

    @Synchronized fun nativeAvailable(): Boolean {
        if (nativeLoaded) return true
        return try {
            System.loadLibrary("tdjsonjava")
            JsonClient.execute(JSONObject().put("@type", "setLogStream").put("log_stream", JSONObject().put("@type", "logStreamEmpty")).toString())
            val response = JsonClient.execute(JSONObject().put("@type", "getTextEntities").put("text", "").toString())
            nativeLoaded = response != null && JSONObject(response).optString("@type") == "textEntities"
            nativeLoaded
        } catch (_: LinkageError) { false } catch (_: Exception) { false }
    }

    @Synchronized fun start(context: Context, apiId: Int, apiHash: String): Boolean {
        if (worker?.isActive == true || !nativeLoaded) return false
        require(apiId > 0 && apiHash.matches(Regex("[a-fA-F0-9]{32}")))
        val app = context.applicationContext
        state = TelegramState.STARTING
        errorCode = 0
        newMessages = 0
        readySince = 0
        authPending = false
        closingSince = 0
        worker = scope.launch {
            try {
                JsonClient.execute(JSONObject().put("@type", "setLogStream").put("log_stream", JSONObject().put("@type", "logStreamEmpty")).toString())
                JsonClient.execute(JSONObject().put("@type", "setLogVerbosityLevel").put("new_verbosity_level", 0).toString())
                clientId = JsonClient.createClientId()
                send("getAuthorizationState")
                val directory = File(app.filesDir, "tdlib").apply { mkdirs() }
                var liveSinceSeconds = Long.MAX_VALUE
                while (isActive) {
                    if (closingSince != 0L && SystemClock.elapsedRealtime() - closingSince > 10_000) break
                    val raw = JsonClient.receive(1.0) ?: continue
                    val event = JSONObject(raw)
                    if (event.optInt("@client_id", clientId) != clientId) continue
                    if (event.optString("@extra") == "m0_auth") authPending = false
                    when (event.optString("@type")) {
                        "updateAuthorizationState" -> {
                            authPending = false
                            errorCode = 0
                            val authorization = event.getJSONObject("authorization_state").getString("@type")
                            state = when (authorization) {
                                "authorizationStateWaitTdlibParameters" -> {
                                    val parameters = JSONObject().put("@type", "setTdlibParameters")
                                        .put("use_test_dc", false).put("database_directory", directory.path)
                                        .put("files_directory", File(directory, "files").path)
                                        .put("database_encryption_key", WrappedDatabaseKey.load(app))
                                        .put("use_file_database", false).put("use_chat_info_database", false)
                                        .put("use_message_database", false).put("use_secret_chats", false)
                                        .put("api_id", apiId).put("api_hash", apiHash).put("system_language_code", "en")
                                        .put("device_model", Build.MODEL).put("system_version", Build.VERSION.RELEASE)
                                        .put("application_version", "0.1-m0-lab")
                                    JsonClient.send(clientId, parameters.toString())
                                    TelegramState.STARTING
                                }
                                "authorizationStateWaitPhoneNumber" -> TelegramState.PHONE
                                "authorizationStateWaitCode" -> TelegramState.CODE
                                "authorizationStateWaitPassword" -> TelegramState.PASSWORD
                                "authorizationStateWaitEmailAddress" -> TelegramState.EMAIL
                                "authorizationStateWaitEmailCode" -> TelegramState.EMAIL_CODE
                                "authorizationStateReady" -> {
                                    liveSinceSeconds = System.currentTimeMillis() / 1000
                                    readySince = SystemClock.elapsedRealtime()
                                    TelegramState.READY
                                }
                                "authorizationStateClosed" -> TelegramState.STOPPED
                                "authorizationStateClosing", "authorizationStateLoggingOut" -> TelegramState.CLOSING
                                else -> TelegramState.UNSUPPORTED
                            }
                            LabJournal.record(app, LabEvent.TELEGRAM_STATE, "state" to state.ordinal, "authenticated" to ready)
                            if (authorization == "authorizationStateClosed") break
                        }
                        "updateNewMessage" -> {
                            if (ready && isFreshIncomingMessage(event.getJSONObject("message"), liveSinceSeconds)) {
                                newMessages++
                                LabJournal.record(app, LabEvent.TELEGRAM_NEW_MESSAGE, "new_messages" to 1,
                                    "duration_ms" to (SystemClock.elapsedRealtime() - readySince),
                                    "interactive" to app.getSystemService(android.os.PowerManager::class.java).isInteractive)
                            }
                        }
                        "error" -> {
                            errorCode = event.optInt("code")
                            LabJournal.record(app, LabEvent.TELEGRAM_ERROR, "state" to errorCode)
                        }
                    }
                }
            } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { state = TelegramState.ERROR; LabJournal.record(app, LabEvent.TELEGRAM_ERROR, "state" to -1) }
            finally { clientId = 0; authPending = false; if (state != TelegramState.ERROR) state = TelegramState.STOPPED }
        }
        return true
    }

    fun submit(value: String): Boolean {
        val id = clientId
        if (value.isBlank() || value.length > 512 || id == 0 || authPending) return false
        val request = authorizationRequest(state, value) ?: return false
        request.put("@extra", "m0_auth")
        errorCode = 0
        authPending = true
        JsonClient.send(id, request.toString())
        return true
    }

    private fun send(type: String) {
        val id = clientId
        if (id != 0) JsonClient.send(id, JSONObject().put("@type", type).toString())
    }
    fun close() {
        if (clientId != 0) { closingSince = SystemClock.elapsedRealtime(); state = TelegramState.CLOSING; send("close") }
    }
    fun logOut() { if (clientId != 0) send("logOut") }
    fun networkChanged() {
        val id = clientId
        if (id == 0) return
        val network = when (LabRuntime.network) { 0 -> "networkTypeNone"; 1 -> "networkTypeWiFi"; 2 -> "networkTypeMobile"; else -> "networkTypeOther" }
        JsonClient.send(id, JSONObject().put("@type", "setNetworkType").put("type", JSONObject().put("@type", network)).toString())
    }
}
