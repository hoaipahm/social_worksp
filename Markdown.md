# Architecture Diagrams

> Supporting views of the [system design](docs/system-design.md). Planned production components are explicitly distinguished from the saved M0 modules. These diagrams do not certify working connectors.

## 1. System context

```mermaid
flowchart LR
    User[Phone owner] --> App[Hop Nhat Android workspace]
    App --> Direct[Official Telegram and Email protocols]
    Original[Original messaging apps] --> Android[Android notifications]
    Android --> App
    App --> Web[User-operated official websites]
    App --> Local[(Private local storage)]
```

One phone, no project backend. No website content is scraped into storage.

## 2. Connection tiers and fidelity

```mermaid
flowchart TB
    A[Tier A: official protocol] --> F3[F3: supported full direct capability]
    B[Tier B: notification bridge] --> F2[F2: text plus web where feasible]
    W[Tier W: official website] --> F2
    B --> F1[F1: read only without a reply path]
    C[Tier C: optional unofficial sidecar] --> F3
    W --> Browser[Independent browsing; no ingest]
```

C is future, disabled, and limited to the full edition. Current live has no production connector.

## 3. Planned incoming flow

```mermaid
sequenceDiagram
    participant P as Platform / notification source
    participant C as Connector
    participant I as Ingest pipeline
    participant D as Local database
    participant U as UI
    P->>C: Incoming update
    C->>I: Ordered ConnectorEvent
    I->>I: Normalize and deduplicate
    I->>D: Atomic message, metadata, and search update
    D-->>U: Flow / Paging update
    I-->>U: Notification / suggestion events
```

Only ingest writes incoming production message state. Connectors do not write workspace rows directly.

## 4. Planned outgoing flow

```mermaid
sequenceDiagram
    participant U as User / UI
    participant D as Database
    participant O as Outbox dispatcher
    participant C as Connector
    U->>D: Atomic queued message + outbox row
    D-->>U: Immediate optimistic message
    D->>O: Wake due work
    O->>C: Send with stable clientId
    alt Direct success
        C-->>D: SENT + external ID
    else Notification reply handoff
        C-->>D: HANDED_OFF only
    else Temporary failure
        C-->>O: Classified retry with backoff
    else Permanent failure
        C-->>D: FAILED and user retry/edit options
    end
```

An uncertain send outcome must be reconciled before resending. A successful RemoteInput call does not prove delivery.

## 5. Connector lifecycle

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Connecting: Start
    Connecting --> Online: Authenticated connection
    Connecting --> AuthRequired: User setup required
    Connecting --> Failed: Permanent failure
    Online --> Degraded: Network / server loss
    Online --> AuthRequired: Session revoked
    Degraded --> Connecting: Backoff or network change
    AuthRequired --> Connecting: User completes setup
    Online --> Idle: Stop
    Failed --> Connecting: Explicit retry
```

Use independent supervisor scopes. One failed connector does not fail the others.

## 6. Planned data relationships

```mermaid
erDiagram
    ACCOUNT ||--o{ CHANNEL_LINK : owns
    ACCOUNT ||--o{ IDENTITY : contains
    CONTACT ||--o{ IDENTITY : groups
    ACCOUNT ||--o{ CONVERSATION : contains
    CONVERSATION ||--o{ MESSAGE : contains
    CONVERSATION ||--o{ PARTICIPANT : includes
    IDENTITY ||--o{ PARTICIPANT : identifies
    MESSAGE ||--o{ ATTACHMENT : references
    MESSAGE ||--o{ REACTION : receives
    MESSAGE ||--o{ OUTBOX : queues
    MESSAGE o|--o{ ITEM : originates
    CHANNEL_LINK ||--o{ GAP : records
    CONVERSATION ||--o| DRAFT : retains
```

See the planned SQL in [schema.sql](docs/reference/schema.sql); implemented M0 Room schemas are smaller and versioned separately.

## 7. Notification bridge boundary

```mermaid
flowchart TD
    N[Posted notification] --> Allow{Package selected?}
    Allow -->|No| Drop[Discard before extras]
    Allow -->|Yes| Parse[Inspect allowed structure]
    Parse --> Dedup[Skip summary / deduplicate]
    Dedup --> Meta[Numeric lab journal or future normalized event]
    Parse --> Choice[User selects target and enters reply]
    Choice --> Confirm{User confirms?}
    Confirm -->|Yes and current action exists| Reply[RemoteInput handoff]
    Confirm -->|No| Stop[No external send]
    Reply --> Handed[HANDED_OFF; delivery unconfirmed]
```

Lab journals never contain notification title/body/OTP text. Real-platform acceptance requires real user-arranged samples, not only synthetic tests.

## 8. Official web boundary

```mermaid
flowchart LR
    User[User action] --> Origin[Allowed official HTTPS origin]
    Origin --> View[Separate platform WebView profile]
    View --> Login[User-operated authentication]
    View --> Picker[System file picker / confirmed download]
    View --> Permission[User-approved camera / microphone]
    View --> External[Confirmed external-browser handoff]
```

No DOM access, injection, or automated website actions. A page-load callback does not establish login/session/file support.

## 9. Background observation and gaps

```mermaid
flowchart TD
    Start[Start verified final lab build] --> Service[Foreground service with stop action]
    Service --> Beat[Heartbeat / battery / network / screen metadata]
    Service --> Real[Authenticated connector probes when ready]
    Beat --> Evidence[24-72h observation with gaps and restarts]
    Real --> Evidence
    Down[Listener / phone unavailable] --> Gap[Record potential missing-message interval]
    Gap --> Explain[Explain limits and offer original history]
```

Restart the observation checkpoint after the last APK update. Charging heartbeat alone cannot establish battery drain or message delivery.

## 10. Media lifecycle

```mermaid
stateDiagram-v2
    [*] --> REMOTE
    REMOTE --> DOWNLOADING: User/policy request
    DOWNLOADING --> READY: Verified file
    DOWNLOADING --> FAILED: Interrupted/error
    FAILED --> DOWNLOADING: Supported resume/retry
    READY --> EXPORTED: Explicit save/share
    [*] --> UPLOADING: Future supported direct send
    UPLOADING --> READY: Confirmed upload
```

M0 implements synthetic local files and export/share. Network transfer, upload resume, and playback remain future work.

## 11. Navigation

```mermaid
flowchart TD
    Inbox[Inbox: grouped / timeline] --> Chat[Conversation]
    Chat --> Attach[Attachment sheet]
    Chat --> Appearance[Appearance]
    Chat --> Web[Full-experience handoff]
    Search[Search] --> Chat
    Connections[Connections] --> Web
    Connections --> Appearance
    Tasks[Tasks introduction] --> Future[Future M8 tasks / bills / notes]
```

Appearance settings persist independently of navigation. App and chat wallpaper scopes must remain separate through IME and Snackbar transitions.

## 12. Search and identity

```mermaid
flowchart LR
    Original[Original local text] --> Normalize[NFD / marks / barred-d / lowercase]
    Query[Query] --> Normalize
    Normalize --> Index[Future FTS with tested SQLite build]
    Index --> Results[Ranked filtered local results]
    Identity[Stable account identity] --> Suggest[Evidence-based contact suggestion]
    Suggest --> Confirm[User-approved merge / unmerge]
```

Current M0 search is limited to conversation metadata. A matching display name is not sufficient identity evidence.

## 13. Messages into workspace items

```mermaid
flowchart LR
    Message[Message text] --> Rules[Deterministic date / money / link rules]
    Rules --> Suggest[Suggestion with confidence and source]
    Suggest --> User[User review]
    User --> Item[Task / bill / reminder / note / parcel]
    Item --> Origin[Link back to original message]
```

No automatic item creation unless an explicit user-authored rule permits it. Local AI is optional and must be benchmarked before use.

## 14. Key handling

```mermaid
flowchart TD
    Keystore[Non-exportable Android Keystore key] --> Wrapped[Wrapped random data keys]
    Wrapped --> Database[Future encrypted workspace database]
    Wrapped --> TDLib[TDLib session database key]
    Wrapped --> Files[Future encrypted file/session storage]
    Password[User backup password] --> KDF[Reviewed Argon2 derivation]
    KDF --> Backup[Future AEAD backup]
```

M0 workspace Room storage is not SQLCipher-encrypted. Do not confuse the lab's wrapped TDLib key with complete application encryption.

## 15. Actual module boundary

```mermaid
flowchart LR
    App[app] --> Shell[feature:shell]
    App --> Model[core:model]
    App --> DB[core:database]
    App --> UI[core:ui]
    App -->|demo only| Testing[testing]
    Shell --> Model
    Shell --> DB
    Shell --> UI
    Lab[spikes:m0] --> Native[Optional locally built TDLib JNI]
```

The lab is separate from demo/live persistence. `core:model` remains Android-independent.

## 16. Milestone path

```mermaid
flowchart LR
    M0[M0 feasibility: open / paused] --> M1[M1 real Telegram text]
    M1 --> M2[M2 encrypted core / background]
    M2 --> M3[M3 Email]
    M3 --> M4[M4 notification bridge]
    M4 --> M5[M5 feasible official web]
    M5 --> M6[M6 media]
    M6 --> M7[M7 inbox / notifications]
    M7 --> M8[M8 tasks / bills / backup]
    M8 --> M9[M9 identity / OS integration]
    M9 --> M10[M10 optional direct clients / AI]
```

## 17. Acceptance checklist

- Read the requirements and exact source before changing behavior.
- Keep one ingest writer, honest capabilities, demo/live isolation, and no fabricated metrics.
- Preserve bilingual resources, semantic colors, local attribution, and press feedback.
- Test the actual affected theme/wallpaper/IME state.
- Use private on-device authentication and explicit reply confirmation.
- Keep numeric device evidence separate from source-controlled fixtures.
- Complete real-account and long-running gates before claiming milestone acceptance.
- Follow the pause handover and publication verification report when resuming.
