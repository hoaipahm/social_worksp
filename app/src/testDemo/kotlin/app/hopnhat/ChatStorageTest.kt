package app.hopnhat

import android.content.Context
import android.app.Application
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import app.hopnhat.database.WorkspaceDatabase
import app.hopnhat.database.WorkspaceRepository
import app.hopnhat.model.Appearance
import app.hopnhat.model.transparencyAlpha
import app.hopnhat.model.transparencyStep
import app.hopnhat.testing.DemoFixtures
import app.hopnhat.ui.AppearanceStore
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class ChatStorageTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun persistsBlockMuteAndDeletionWithoutReseedingDeletedConversations() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, WorkspaceDatabase::class.java).build()
        try {
            val repository = WorkspaceRepository(database)
            repository.seedDemo(DemoFixtures.conversations, DemoFixtures.messages)
            repository.setBlocked("tg-minh", true)
            repository.setMuted("tg-minh", true)
            var chat = repository.conversations().first().first { it.id == "tg-minh" }
            assertTrue(chat.blocked)
            assertTrue(chat.muted)
            repository.setBlocked("tg-minh", false)
            repository.setMuted("tg-minh", false)
            chat = repository.conversations().first().first { it.id == "tg-minh" }
            assertFalse(chat.blocked)
            assertFalse(chat.muted)
            repository.deleteConversation("tg-minh")
            assertTrue(repository.messages("tg-minh").first().isEmpty())
            assertTrue(repository.search("minh anh").first().isEmpty())
            repository.conversations().first().forEach { repository.deleteConversation(it.id) }
            repository.seedDemo(DemoFixtures.conversations, DemoFixtures.messages)
            assertTrue(repository.conversations().first().isEmpty())
            assertTrue(repository.messages("tg-minh").first().isEmpty())
        } finally { database.close() }
    }

    @Test
    fun upgradesVersionOneWithoutDroppingChats() = runBlocking {
        val path = context.getDatabasePath("demo-m0.db")
        path.parentFile!!.mkdirs()
        val schema = JSONObject(File("../core/database/schemas/app.hopnhat.database.WorkspaceDatabase/1.json").readText())
            .getJSONObject("database")
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            val entities = schema.getJSONArray("entities")
            for (index in 0 until entities.length()) {
                val entity = entities.getJSONObject(index)
                old.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", entity.getString("tableName")))
                val indices = entity.getJSONArray("indices")
                for (i in 0 until indices.length()) old.execSQL(indices.getJSONObject(i).getString("createSql")
                    .replace("\${TABLE_NAME}", entity.getString("tableName")))
            }
            old.execSQL("CREATE TABLE room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)")
            old.execSQL("INSERT INTO room_master_table VALUES(42, ?)", arrayOf(schema.getString("identityHash")))
            old.execSQL("INSERT INTO conversation VALUES('existing','TELEGRAM','Existing chat','Preview','10:00',1,2,'existing chat')")
            old.version = 1
        }
        val database = WorkspaceDatabase.create(context, demo = true)
        try {
            val repository = WorkspaceRepository(database)
            val chat = repository.conversations().first().single()
            assertEquals("existing", chat.id)
            assertFalse(chat.blocked)
            assertFalse(chat.muted)
            assertFalse(repository.storageError.value)
            repository.deleteConversation("existing")
            repository.seedDemo(DemoFixtures.conversations, DemoFixtures.messages)
            assertTrue(repository.conversations().first().isEmpty())
        } finally { database.close() }
    }

    @Test
    fun savesTransparencyStepsAndRestoresThemFromPreferences() = runBlocking {
        assertEquals(1f, transparencyAlpha(-10), 0f)
        assertEquals(0f, transparencyAlpha(110), 0f)
        assertEquals(0.6f, transparencyAlpha(40), 0.0001f)
        assertEquals(40, transparencyStep(44))
        assertEquals(50, transparencyStep(45))
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = AppearanceStore(context, scope)
            withTimeout(5_000) { store.appearance.filterNotNull().first() }
            store.update { it.copy(panelTransparency = 100, bubbleTransparency = 40) }
            val restored = AppearanceStore(context, scope)
            val appearance = withTimeout(5_000) { restored.appearance.filterNotNull().first() }
            assertEquals(100, appearance.panelTransparency)
            assertEquals(40, appearance.bubbleTransparency)
            restored.update { it.copy(panelTransparency = -1, bubbleTransparency = 107) }
            assertEquals(0, restored.appearance.value!!.panelTransparency)
            assertEquals(100, restored.appearance.value!!.bubbleTransparency)
            restored.update { Appearance() }
            assertEquals(0, restored.appearance.value!!.bubbleTransparency)
        } finally { scope.cancel() }
    }
}
