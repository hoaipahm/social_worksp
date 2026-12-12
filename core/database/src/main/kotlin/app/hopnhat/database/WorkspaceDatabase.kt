package app.hopnhat.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import androidx.room.ColumnInfo
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.hopnhat.model.ChatMessage
import app.hopnhat.model.Conversation
import app.hopnhat.model.Platform
import app.hopnhat.model.normalizeVietnamese
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch

@Entity(tableName = "conversation", indices = [Index("timestamp")])
data class ConversationRow(
    @PrimaryKey val id: String,
    val platform: String,
    val title: String,
    val preview: String,
    val timeLabel: String,
    val timestamp: Long,
    val unreadCount: Int,
    val searchText: String,
    @ColumnInfo(defaultValue = "0") val blocked: Boolean = false,
    @ColumnInfo(defaultValue = "0") val muted: Boolean = false,
)

@Entity(tableName = "message", indices = [Index("conversationId")])
data class MessageRow(
    @PrimaryKey val id: String,
    val conversationId: String,
    val body: String,
    val outgoing: Boolean,
    val kind: String,
    val timeLabel: String,
    val sequence: Int,
    val durationLabel: String? = null,
    val transferProgress: Float? = null,
    val attachmentPath: String? = null,
    val attachmentMimeType: String? = null,
)

@Entity(tableName = "workspace_metadata")
data class WorkspaceMetadata(@PrimaryKey val key: String, val value: String)

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM conversation ORDER BY timestamp DESC, id LIMIT :limit")
    fun conversations(limit: Int = 500): Flow<List<ConversationRow>>

    @Query("SELECT * FROM conversation WHERE searchText LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT 100")
    fun search(query: String): Flow<List<ConversationRow>>

    @Query("SELECT * FROM message WHERE conversationId = :id ORDER BY sequence LIMIT 100")
    fun messages(id: String): Flow<List<MessageRow>>

    @Query("SELECT COUNT(*) FROM conversation")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM workspace_metadata WHERE `key` = 'demo_seeded'")
    suspend fun demoSeeded(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMetadata(row: WorkspaceMetadata)

    @Query("UPDATE conversation SET blocked = :blocked WHERE id = :id")
    suspend fun setBlocked(id: String, blocked: Boolean): Int

    @Query("UPDATE conversation SET muted = :muted WHERE id = :id")
    suspend fun setMuted(id: String, muted: Boolean): Int

    @Query("DELETE FROM message WHERE conversationId = :id")
    suspend fun deleteMessages(id: String)

    @Query("DELETE FROM conversation WHERE id = :id")
    suspend fun deleteConversation(id: String): Int

    @Query("UPDATE message SET attachmentPath = :path, attachmentMimeType = :mime WHERE id = :id AND attachmentPath IS NULL")
    suspend fun attachFile(id: String, path: String, mime: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConversations(rows: List<ConversationRow>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMessages(rows: List<MessageRow>)
}

@Database(entities = [ConversationRow::class, MessageRow::class, WorkspaceMetadata::class], version = 2, exportSchema = true)
abstract class WorkspaceDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE conversation ADD COLUMN blocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE conversation ADD COLUMN muted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE message ADD COLUMN attachmentPath TEXT")
                db.execSQL("ALTER TABLE message ADD COLUMN attachmentMimeType TEXT")
                db.execSQL("CREATE TABLE IF NOT EXISTS workspace_metadata (`key` TEXT NOT NULL, value TEXT NOT NULL, PRIMARY KEY(`key`))")
                db.execSQL("INSERT INTO workspace_metadata (`key`, value) SELECT 'demo_seeded', '1' WHERE EXISTS (SELECT 1 FROM conversation)")
            }
        }

        fun create(context: Context, demo: Boolean): WorkspaceDatabase =
            Room.databaseBuilder(context, WorkspaceDatabase::class.java, if (demo) "demo-m0.db" else "live-m0.db")
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}

class WorkspaceRepository(private val database: WorkspaceDatabase) {
    private val dao = database.workspaceDao()
    private val storageFailed = MutableStateFlow(false)
    val storageError = storageFailed.asStateFlow()
    fun conversations(): Flow<List<Conversation>> = dao.conversations().map { rows -> rows.map { it.toModel() } }
        .catch { storageFailed.value = true; emit(emptyList()) }
    fun search(query: String): Flow<List<Conversation>> =
        dao.search(normalizeVietnamese(query)).map { rows -> rows.map { it.toModel() } }
            .catch { storageFailed.value = true; emit(emptyList()) }
    fun messages(id: String): Flow<List<ChatMessage>> = dao.messages(id).map { rows ->
        rows.map { ChatMessage(it.id, it.conversationId, it.body, it.outgoing, it.kind, it.timeLabel, it.durationLabel, it.transferProgress, it.attachmentPath, it.attachmentMimeType) }
    }.catch { storageFailed.value = true; emit(emptyList()) }

    fun reportStorageFailure() { storageFailed.value = true }

    suspend fun setBlocked(id: String, blocked: Boolean) { check(dao.setBlocked(id, blocked) == 1) }
    suspend fun setMuted(id: String, muted: Boolean) { check(dao.setMuted(id, muted) == 1) }

    suspend fun deleteConversation(id: String) = database.withTransaction {
        dao.deleteMessages(id)
        check(dao.deleteConversation(id) == 1)
    }

    suspend fun seedDemo(conversations: List<Conversation>, messages: List<ChatMessage>) {
        database.withTransaction {
            if (dao.demoSeeded() == 0) {
                dao.insertConversations(conversations.map {
                    ConversationRow(it.id, it.platform.name, it.title, it.preview, it.timeLabel,
                        it.timestamp, it.unreadCount, normalizeVietnamese(it.title + " " + it.preview))
                })
                dao.insertMessages(messages.mapIndexed { index, message ->
                    MessageRow(message.id, message.conversationId, message.body, message.outgoing,
                        message.kind, message.timeLabel, index, message.durationLabel, message.transferProgress,
                        message.attachmentPath, message.attachmentMimeType)
                })
                dao.insertMetadata(WorkspaceMetadata("demo_seeded", "1"))
            }
            messages.forEach { message ->
                val path = message.attachmentPath
                val mime = message.attachmentMimeType
                if (path != null && mime != null) dao.attachFile(message.id, path, mime)
            }
        }
    }

    private fun ConversationRow.toModel() =
        Conversation(id, Platform.valueOf(platform), title, preview, timeLabel, timestamp, unreadCount, blocked, muted)
}
