# Connector Contract Reference

This is the planned production contract, not an implemented M0 connector.

```kotlin
interface Connector {
    val accountId: AccountId
    val platform: Platform
    val tier: Tier                           // A, B, or C
    val capabilities: Set<Capability>
    val state: StateFlow<ConnectorState>     // Idle, Connecting, Online, Degraded, AuthRequired, Failed
    val events: Flow<ConnectorEvent>

    suspend fun start()
    suspend fun stop()

    suspend fun send(cmd: SendCommand): SendResult         // Idempotent by clientId
    suspend fun edit(cmd: EditCommand): OpResult
    suspend fun delete(cmd: DeleteCommand): OpResult
    suspend fun markRead(conv: ConversationRef, upTo: MessageRef): OpResult
    suspend fun react(cmd: ReactCommand): OpResult

    suspend fun fetchHistory(conv: ConversationRef, before: MessageRef?, limit: Int): HistoryPage
    fun download(att: AttachmentRef): Flow<TransferProgress>
    fun upload(att: LocalAttachment): Flow<TransferProgress>

    /** Offer a supported full-experience handoff for a limited channel. */
    fun handoff(conv: ConversationRef): Handoff?           // OpenWebTab(platform) | OpenNativeApp(pkg, intent)

    suspend fun health(): HealthReport                      // Measured health for Connections (K2)
}

enum class Capability {
    SEND_TEXT, SEND_MEDIA, RECEIVE_MEDIA, HISTORY, START_NEW_CHAT,
    EDIT, DELETE, REACT, QUOTE_REPLY, TYPING_INDICATOR,
    CONTROL_READ_RECEIPT, GROUP_ADMIN, VOICE_MESSAGE, RESUME_UPLOAD
}

sealed interface ConnectorEvent {
    data class MessageReceived(val msg: RawMessage) : ConnectorEvent
    data class MessageUpdated(val ref: MessageRef, val patch: MessagePatch) : ConnectorEvent
    data class MessageDeleted(val ref: MessageRef) : ConnectorEvent
    data class ReceiptUpdated(val ref: MessageRef, val status: Receipt) : ConnectorEvent
    data class ConversationUpdated(val conv: RawConversation) : ConnectorEvent
    data class Typing(val conv: ConversationRef, val who: IdentityRef) : ConnectorEvent
    data class AuthRequired(val reason: AuthReason) : ConnectorEvent
    data class GapDetected(val fromTs: Long, val toTs: Long, val reason: GapReason) : ConnectorEvent
    data class Diagnostic(val level: Level, val message: String) : ConnectorEvent
}
```
