package app.hopnhat

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.appcompat.app.AppCompatDelegate
import app.hopnhat.model.ThemeMode
import app.hopnhat.model.ThemeCatalog
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.robolectric.Shadows.shadowOf
import app.hopnhat.model.Appearance
import app.hopnhat.model.WallpaperTarget
import app.hopnhat.ui.WallpaperImporter
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "vi-rVN-w390dp-h844dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WorkspaceUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test
    fun navigatesFiveScreensAndSearchesWithoutAccents() {
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Minh Anh").fetchSemanticsNodes().isNotEmpty() }
        capture("inbox-vi-light")
        ui.onNodeWithText("Dòng thời gian").performClick()
        ui.onNodeWithText("Theo nền tảng").performClick()
        ui.onNodeWithText("Minh Anh").performClick()
        ui.onNodeWithText("lofi-chill-12.mp3").assertExists()
        capture("chat-vi-light")
        ui.onNodeWithContentDescription("Đính kèm").performClick()
        ui.onNodeWithText("Gửi bản gốc, không nén").assertExists()
        capture("attachments-vi-light")
        ui.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        ui.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        ui.onNodeWithText("Tìm kiếm").performClick()
        ui.onNode(hasSetTextAction()).performTextInput("hoa don")
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Hóa đơn điện").fetchSemanticsNodes().isNotEmpty() }
        capture("search-vi-light")
        ui.onNodeWithText("Kết nối").performClick()
        ui.onNodeWithText("Giữ app chạy nền").assertExists()
        capture("connections-vi-light")
    }

    @Test
    fun changesThemeAndLanguageWithoutLosingAppearance() {
        ui.waitUntil(15_000) { ui.onAllNodesWithContentDescription("Giao diện").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Giao diện").performClick()
        ui.onNodeWithTag("appearance-list").performScrollToNode(hasText("Tối"))
        ui.onNodeWithText("Tối", useUnmergedTree = true).performClick()
        ui.waitUntil(10_000) { (ui.activity.application as HopNhatApplication).appearanceStore.appearance.value?.mode == ThemeMode.DARK }
        ui.onNodeWithTag("appearance-list").performScrollToIndex(0)
        ui.waitForIdle()
        val background = ui.onRoot().captureToImage().toPixelMap()[2, 2]
        assertTrue(background.red < 0.2f && background.green < 0.2f)
        val heading = ui.onNodeWithText("Giao diện").captureToImage().toPixelMap()
        assertTrue((0 until heading.width).any { x -> (0 until heading.height).any { y -> heading[x, y].red > 0.6f } })
        capture("appearance-vi-dark")
        ui.onNodeWithTag("appearance-list").performScrollToNode(hasText("English"))
        ui.onNodeWithText("English", useUnmergedTree = true).performClick()
        ui.runOnIdle { assertEquals("en", AppCompatDelegate.getApplicationLocales().toLanguageTags()) }
        // Robolectric records LocaleManager changes but needs an explicit resource configuration update.
        RuntimeEnvironment.setQualifiers("en-rUS-w390dp-h844dp-mdpi")
        ui.activityRule.scenario.recreate()
        ui.waitUntil(15_000) { ui.onAllNodesWithTag("appearance-list").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag("appearance-list").performScrollToIndex(0)
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Appearance").fetchSemanticsNodes().isNotEmpty() }
        capture("appearance-en-dark")
        ui.activityRule.scenario.recreate()
        ui.waitUntil(15_000) { ui.onAllNodesWithTag("appearance-list").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag("appearance-list").performScrollToIndex(0)
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Appearance").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Back").performClick()
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Inbox").fetchSemanticsNodes().isNotEmpty() }
        capture("inbox-en-dark")
        ui.onNodeWithText("Timeline").performClick()
        ui.onNodeWithText("Minh Anh").assertIsDisplayed()
        val name = ui.onNodeWithText("Minh Anh").captureToImage().toPixelMap()
        assertTrue((0 until name.width).any { x -> (0 until name.height).any { y -> name[x, y].red > 0.6f } })
        capture("timeline-en-dark")
    }

    @Test
    fun selectsNamedThemesAcrossTheAppAndPersistsTheChoice() {
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Minh Anh").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Giao diện").performClick()
        val store = (ui.activity.application as HopNhatApplication).appearanceStore
        val names = listOf("Activate UMBRA protocol", "Bearded Theme Themanopia (Experimental)", "Bearded Theme Solarized Light")
        for ((index, name) in names.withIndex()) {
            ui.onNodeWithTag("appearance-list").performScrollToNode(hasText("Chọn theme"))
            ui.onNodeWithText("Chọn theme").performClick()
            ui.onNode(hasSetTextAction()).performTextInput(name)
            ui.onNode(hasText(name) and !hasSetTextAction()).performClick()
            val expectedId = ThemeCatalog.presets.single { it.name == name }.id
            ui.waitUntil(10_000) { store.appearance.value?.themeId == expectedId }
            ui.onNodeWithText(name).assertIsDisplayed()
            capture("theme-selected-$index")
        }
        ui.activityRule.scenario.recreate()
        ui.waitUntil(15_000) { ui.onAllNodesWithText(names.last()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag("appearance-list").performScrollToIndex(0)
        ui.onNodeWithContentDescription("Quay lại").performClick()
        capture("inbox-solarized-light")
        ui.onNodeWithText("Minh Anh").performClick()
        capture("chat-solarized-light")
    }

    @Test
    fun importsPrivateWallpaperAndResetsWithoutDeletingAnActiveReference() {
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Minh Anh").fetchSemanticsNodes().isNotEmpty() }
        val application = ui.activity.application as HopNhatApplication
        val bitmap = Bitmap.createBitmap(2048, 1024, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.rgb(45, 104, 118)) }
        val encoded = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }.toByteArray()
        bitmap.recycle()
        val uri = Uri.parse("content://hopnhat-test/wallpaper")
        shadowOf(application.contentResolver).registerInputStream(uri, ByteArrayInputStream(encoded))
        val path = runBlocking { WallpaperImporter(application).import(uri) }
        assertTrue(File(path).canonicalPath.startsWith(File(application.filesDir, "wallpapers").canonicalPath + File.separator))
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(path, bounds)
        assertTrue(bounds.outWidth <= 1600 && bounds.outHeight <= 1600)
        runBlocking {
            application.appearanceStore.setWallpaper(WallpaperTarget.APP, path)
            application.appearanceStore.setWallpaper(WallpaperTarget.CHAT, path)
            application.appearanceStore.update { it.copy(wallpaperOpacity = 0.4f) }
        }
        ui.waitUntil(15_000) { ui.onAllNodesWithTag("wallpaper-ready").fetchSemanticsNodes().isNotEmpty() }
        capture("inbox-custom-wallpaper")
        ui.onNodeWithText("Minh Anh").performClick()
        ui.waitUntil(15_000) { ui.onAllNodesWithTag("wallpaper-ready").fetchSemanticsNodes().size == 1 }
        capture("chat-custom-wallpaper")
        val composerBounds = ui.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        ui.onNodeWithContentDescription("Gửi").performClick()
        assertEquals(composerBounds, ui.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot)
        assertEquals(1, ui.onAllNodesWithTag("wallpaper-ready").fetchSemanticsNodes().size)
        runBlocking { application.appearanceStore.setWallpaper(WallpaperTarget.APP, null) }
        assertTrue(File(path).exists())
        runBlocking { application.appearanceStore.update { Appearance() } }
        assertFalse(File(path).exists())
    }

    @Test
    @Config(sdk = [26])
    fun startsOnAndroid8WithoutRequestingPersonalDataPermissions() {
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Minh Anh").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Hợp Nhất").assertExists()
        capture("inbox-api26-vi-light")
    }

    @Test
    fun refusesRemoteAndInvalidWallpaperContent() {
        val application = ui.activity.application
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { WallpaperImporter(application).import(Uri.parse("https://example.invalid/image.jpg")) }
        }
        val uri = Uri.parse("content://hopnhat-test/not-an-image")
        shadowOf(application.contentResolver).registerInputStream(uri, ByteArrayInputStream("invalid".toByteArray()))
        assertThrows(IllegalArgumentException::class.java) { runBlocking { WallpaperImporter(application).import(uri) } }
        assertTrue(application.cacheDir.listFiles().orEmpty().none { it.name.startsWith("wallpaper-") })
    }

    private fun capture(name: String) {
        ui.waitForIdle()
        val directory = File(System.getProperty("hopnhat.evidenceDir")!!).apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { output ->
            ui.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }

    @Test
    fun controlsLocalChatAndRequiresConfirmationBeforeDeleting() {
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Minh Anh").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Minh Anh").performClick()
        ui.onNodeWithContentDescription("Tùy chọn cuộc trò chuyện").performClick()
        capture("chat-local-options")
        ui.onNodeWithText("Chặn trong Hợp Nhất").performClick()
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Đã chặn cục bộ · tắt soạn tin trong Hợp Nhất").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithTag("chat-composer").assertIsNotEnabled()
        ui.onNodeWithContentDescription("Gửi").assertIsNotEnabled()
        capture("chat-blocked-local")
        ui.waitUntil(10_000) { ui.onAllNodes(hasContentDescription("Tùy chọn cuộc trò chuyện") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Tùy chọn cuộc trò chuyện").performClick()
        ui.onNodeWithText("Bỏ chặn trong Hợp Nhất").performClick()
        ui.waitUntil(10_000) { ui.onAllNodes(hasContentDescription("Gửi") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        ui.waitUntil(10_000) { ui.onAllNodes(hasContentDescription("Tùy chọn cuộc trò chuyện") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Tùy chọn cuộc trò chuyện").performClick()
        ui.onNodeWithText("Tắt thông báo trong Hợp Nhất").performClick()
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Đã tắt thông báo trong Hợp Nhất · chưa đồng bộ nền tảng gốc").fetchSemanticsNodes().isNotEmpty() }
        ui.waitUntil(10_000) { ui.onAllNodes(hasContentDescription("Tùy chọn cuộc trò chuyện") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Tùy chọn cuộc trò chuyện").performClick()
        ui.onNodeWithText("Xóa khỏi thiết bị này").performClick()
        capture("chat-delete-confirmation")
        ui.onNodeWithText("Hủy").performClick()
        ui.onNodeWithText("Minh Anh").assertExists()
        ui.onNodeWithContentDescription("Tùy chọn cuộc trò chuyện").performClick()
        ui.onNodeWithText("Xóa khỏi thiết bị này").performClick()
        ui.onNodeWithText("Xóa", substring = false).performClick()
        ui.waitUntil(10_000) { ui.onAllNodesWithText("Hợp Nhất").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Minh Anh").assertDoesNotExist()
        ui.activityRule.scenario.recreate()
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Hợp Nhất").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Minh Anh").assertDoesNotExist()
    }

    @Test
    fun changesTransparencyAndShowsFileActions() {
        ui.waitUntil(15_000) { ui.onAllNodesWithText("Minh Anh").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Giao diện").performClick()
        ui.onNodeWithTag("appearance-list").performScrollToNode(hasTestTag("panel-transparency"))
        ui.onNodeWithTag("panel-transparency").performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(100f)) }
        ui.waitUntil(10_000) { (ui.activity.application as HopNhatApplication).appearanceStore.appearance.value?.panelTransparency == 100 }
        ui.onNodeWithTag("appearance-list").performScrollToNode(hasTestTag("bubble-transparency"))
        ui.onNodeWithTag("bubble-transparency").performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(40f)) }
        ui.waitUntil(10_000) { (ui.activity.application as HopNhatApplication).appearanceStore.appearance.value?.bubbleTransparency == 40 }
        capture("appearance-transparency")
        ui.onNodeWithTag("appearance-list").performScrollToIndex(0)
        ui.onNodeWithContentDescription("Quay lại").performClick()
        capture("inbox-transparent-panels")
        ui.onNodeWithText("Minh Anh").performClick()
        ui.onNodeWithTag("save-m1").assertExists()
        ui.onNodeWithTag("share-m1").assertExists()
        capture("chat-transparency-file-actions")
        ui.onNodeWithTag("chat-messages").performScrollToNode(hasTestTag("save-m5"))
        ui.onNodeWithTag("save-m5").assertIsDisplayed()
        capture("chat-pdf-file-actions")
    }
}
