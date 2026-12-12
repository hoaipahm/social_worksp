package app.hopnhat.m0lab

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.*
import android.provider.MediaStore
import android.view.ViewGroup
import android.webkit.*
import android.widget.*
import java.io.File
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.*
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

abstract class PlatformWebActivity : Activity() {
    protected abstract val platform: WebPlatform
    private lateinit var web: WebView
    private lateinit var origin: TextView
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private var mediaRequest: PermissionRequest? = null
    private var download: Job? = null
    private var legacyFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true
        if (Build.VERSION.SDK_INT < 28) { finish(); return }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        origin = TextView(this).apply { textSize = 16f; setPadding(20, 12, 20, 12); text = platform.entry }
        root.addView(origin)
        val tools = LinearLayout(this)
        tools.addView(Button(this).apply { setText(R.string.back); setOnClickListener { if (web.canGoBack()) web.goBack() else finish() } })
        tools.addView(Button(this).apply {
            setText(R.string.open_browser)
            setOnClickListener {
                val current = web.url ?: platform.entry
                if (platform.allows(current)) confirmExternal(current)
            }
        })
        tools.addView(CheckBox(this).apply {
            setText(R.string.desktop_site)
            setOnCheckedChangeListener { _, desktop ->
                val agent = WebSettings.getDefaultUserAgent(this@PlatformWebActivity)
                web.settings.userAgentString = if (desktop) agent.replace(Regex("\\(Linux; Android[^)]*\\)"), "(X11; Linux x86_64)").replace(" Mobile", "") else agent
                web.reload()
            }
        })
        root.addView(tools)
        WebView.setWebContentsDebuggingEnabled(false)
        web = WebView(this)
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            safeBrowsingEnabled = true
            mediaPlaybackRequiresUserGesture = true
            setSupportMultipleWindows(false)
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)
        ServiceWorkerController.getInstance().setServiceWorkerClient(object : ServiceWorkerClient() {
            override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? = blockedResponse(request.url.toString())
        })
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (platform.allows(request.url.toString())) return false
                LabJournal.record(this@PlatformWebActivity, LabEvent.WEB_BLOCKED, "platform" to platform.ordinal)
                if (request.isForMainFrame) confirmExternal(request.url.toString())
                return true
            }
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                return blockedResponse(request.url.toString())
            }
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                origin.text = Uri.parse(url).let { "${it.scheme}://${it.host.orEmpty()}" }
            }
            override fun onPageFinished(view: WebView, url: String) {
                CookieManager.getInstance().flush()
                LabJournal.record(this@PlatformWebActivity, if (platform.allows(url)) LabEvent.WEB_FINISHED else LabEvent.WEB_ERROR,
                    "platform" to platform.ordinal)
            }
            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                handler.cancel()
                LabJournal.record(this@PlatformWebActivity, LabEvent.WEB_ERROR, "platform" to platform.ordinal, "tls" to false)
                origin.setText(R.string.web_tls_error)
            }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) {
                    LabJournal.record(this@PlatformWebActivity, LabEvent.WEB_ERROR, "platform" to platform.ordinal, "state" to error.errorCode)
                    origin.setText(R.string.web_load_failed)
                }
            }
            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
                if (request.isForMainFrame) LabJournal.record(this@PlatformWebActivity, LabEvent.WEB_ERROR,
                    "platform" to platform.ordinal, "http_status" to errorResponse.statusCode)
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                LabJournal.record(this@PlatformWebActivity, LabEvent.WEB_FILE_PICKER, "platform" to platform.ordinal)
                try {
                    startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                        val types = params.acceptTypes.filter { it.matches(Regex("[A-Za-z0-9.+*-]+/[A-Za-z0-9.+*-]+")) }
                        if (types.isNotEmpty()) putExtra(Intent.EXTRA_MIME_TYPES, types.toTypedArray())
                        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, params.mode == FileChooserParams.MODE_OPEN_MULTIPLE)
                    }, 1)
                } catch (_: RuntimeException) { fileCallback?.onReceiveValue(null); fileCallback = null }
                return true
            }
            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    if (!platform.allows(request.origin.toString())) { request.deny(); return@runOnUiThread }
                    val supported = request.resources.filter { it == PermissionRequest.RESOURCE_VIDEO_CAPTURE || it == PermissionRequest.RESOURCE_AUDIO_CAPTURE }
                    if (supported.isEmpty()) { request.deny(); return@runOnUiThread }
                    mediaRequest?.deny()
                    mediaRequest = request
                    AlertDialog.Builder(this@PlatformWebActivity).setTitle(R.string.web_media_permission)
                        .setMessage(request.origin.host).setNegativeButton(R.string.cancel) { _, _ -> request.deny(); mediaRequest = null }
                        .setOnCancelListener { request.deny(); mediaRequest = null }
                        .setPositiveButton(R.string.continue_action) { _, _ ->
                            val permissions = supported.map { if (it == PermissionRequest.RESOURCE_VIDEO_CAPTURE) Manifest.permission.CAMERA else Manifest.permission.RECORD_AUDIO }
                            requestPermissions(permissions.toTypedArray(), 3)
                        }.show()
                }
            }
            override fun onPermissionRequestCanceled(request: PermissionRequest) { if (mediaRequest === request) mediaRequest = null }
        }
        web.setDownloadListener { url, agent, disposition, mime, _ ->
            if (!platform.allows(url)) { toast(R.string.web_download_unsupported); return@setDownloadListener }
            val name = URLUtil.guessFileName(url, disposition, mime).replace(Regex("[^\\p{L}\\p{N}._ -]"), "_").take(100).trim('.').ifBlank { "m0-download" }
            AlertDialog.Builder(this).setTitle(R.string.confirm_download).setMessage(name)
                .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.continue_action) { _, _ -> download(url, agent, mime ?: "application/octet-stream", name) }.show()
        }
        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) web.loadUrl(platform.entry)
    }

    private fun confirmExternal(url: String) {
        val uri = Uri.parse(url)
        if (uri.scheme != "https" || uri.host.isNullOrBlank() || !uri.userInfo.isNullOrEmpty()) { toast(R.string.web_blocked); return }
        AlertDialog.Builder(this).setTitle(R.string.open_browser).setMessage("https://${uri.host}")
            .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.continue_action) { _, _ ->
                try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: RuntimeException) { toast(R.string.web_load_failed) }
            }.show()
    }

    private fun blockedResponse(url: String): WebResourceResponse? =
        if (platform.allows(url)) null else WebResourceResponse("text/plain", "UTF-8", 403, "Blocked", emptyMap(), byteArrayOf().inputStream())

    private fun download(url: String, agent: String, mime: String, name: String) {
        if (download?.isActive == true) { toast(R.string.already_running); return }
        download = scope.launch {
            var temporary: File? = null
            try {
                val file = withContext(Dispatchers.IO) {
                    val output = File.createTempFile("web-", ".part", cacheDir)
                    temporary = output
                    var current = url
                    var completed = false
                    for (redirect in 0..5) {
                        check(platform.allows(current))
                        val connection = URL(current).openConnection() as HttpsURLConnection
                        connection.instanceFollowRedirects = false
                        connection.connectTimeout = 15_000
                        connection.readTimeout = 30_000
                        connection.setRequestProperty("User-Agent", agent)
                        CookieManager.getInstance().getCookie(current)?.let { connection.setRequestProperty("Cookie", it) }
                        try {
                            val code = connection.responseCode
                            if (code in 300..399) { current = URL(URL(current), checkNotNull(connection.getHeaderField("Location"))).toString(); continue }
                            check(code == 200 && connection.contentLengthLong <= MAX_BYTES)
                            connection.inputStream.use { input -> output.outputStream().use { sink ->
                                val buffer = ByteArray(32 * 1024)
                                var total = 0L
                                while (true) {
                                    currentCoroutineContext().ensureActive()
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    total += count
                                    check(total <= MAX_BYTES)
                                    sink.write(buffer, 0, count)
                                }
                            } }
                            completed = true
                            break
                        } finally { connection.disconnect() }
                    }
                    check(completed && output.length() > 0)
                    output
                }
                if (Build.VERSION.SDK_INT >= 29) {
                    withContext(Dispatchers.IO) { publish(file, mime, name) }
                    toast(R.string.web_saved)
                } else {
                    legacyFile = file
                    temporary = null
                    startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE); type = mime; putExtra(Intent.EXTRA_TITLE, name)
                    }, 2)
                }
            } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { toast(R.string.web_download_failed) }
            finally { temporary?.delete() }
        }
    }

    @androidx.annotation.RequiresApi(29)
    private fun publish(file: File, mime: String, name: String) {
        val uri = checkNotNull(contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/HopNhat-M0Lab")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }))
        try {
            checkNotNull(contentResolver.openOutputStream(uri)).use { output -> file.inputStream().use { it.copyTo(output) } }
            check(contentResolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null) == 1)
        } catch (failure: Throwable) {
            try { contentResolver.delete(uri, null, null) } catch (cleanup: Exception) { failure.addSuppressed(cleanup) }
            throw failure
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1) {
            val uris = if (resultCode == RESULT_OK) {
                val clip = data?.clipData
                if (clip != null) (0 until clip.itemCount.coerceAtMost(20)).map { clip.getItemAt(it).uri }
                else listOfNotNull(data?.data)
            } else emptyList()
            fileCallback?.onReceiveValue(uris.filter { it.scheme == "content" }.takeIf { it.isNotEmpty() }?.toTypedArray())
            fileCallback = null
        } else if (requestCode == 2) {
            val file = legacyFile
            legacyFile = null
            val uri = data?.data
            if (resultCode == RESULT_OK && uri != null && file != null) scope.launch {
                try {
                    withContext(Dispatchers.IO) { checkNotNull(contentResolver.openOutputStream(uri)).use { sink -> file.inputStream().use { it.copyTo(sink) } } }
                    toast(R.string.exported)
                } catch (exception: CancellationException) { throw exception }
                catch (_: Exception) { toast(R.string.export_failed) }
                finally { file.delete() }
            } else file?.delete()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != 3) return
        val request = mediaRequest ?: return
        mediaRequest = null
        val granted = request.resources.filter {
            when (it) {
                PermissionRequest.RESOURCE_VIDEO_CAPTURE -> checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                PermissionRequest.RESOURCE_AUDIO_CAPTURE -> checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                else -> false
            }
        }
        if (granted.isEmpty()) request.deny() else request.grant(granted.toTypedArray())
        LabJournal.record(this, LabEvent.WEB_MEDIA, "platform" to platform.ordinal,
            "camera" to (PermissionRequest.RESOURCE_VIDEO_CAPTURE in granted), "microphone" to (PermissionRequest.RESOURCE_AUDIO_CAPTURE in granted))
    }

    override fun onSaveInstanceState(outState: Bundle) { if (::web.isInitialized) web.saveState(outState); super.onSaveInstanceState(outState) }
    override fun onPause() {
        if (::web.isInitialized) { CookieManager.getInstance().flush(); web.onPause() }
        super.onPause()
    }
    override fun onResume() { super.onResume(); if (::web.isInitialized) web.onResume() }
    override fun onDestroy() {
        fileCallback?.onReceiveValue(null)
        mediaRequest?.deny()
        scope.cancel()
        legacyFile?.delete()
        if (::web.isInitialized) { (web.parent as? ViewGroup)?.removeView(web); web.destroy() }
        super.onDestroy()
    }
    private fun toast(resource: Int) { Toast.makeText(this, resource, Toast.LENGTH_LONG).show() }
    companion object {
        private const val MAX_BYTES = 50L * 1024 * 1024
    }
}

class ZaloWebActivity : PlatformWebActivity() { override val platform = WebPlatform.ZALO }
class WhatsappWebActivity : PlatformWebActivity() { override val platform = WebPlatform.WHATSAPP }
class MessengerWebActivity : PlatformWebActivity() { override val platform = WebPlatform.MESSENGER }
class FacebookWebActivity : PlatformWebActivity() { override val platform = WebPlatform.FACEBOOK }
