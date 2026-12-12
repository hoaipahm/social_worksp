# System Design

> **Design baseline v0.2 · preserved 12 December 2026.** This document describes the intended system. Read [M0 status](m0-status.md) for implemented behavior and [handover](handover.md) for the pause checkpoint. A requirement below is not a claim that it is implemented.

## Contents

1. [Purpose and invariants](#1-purpose-and-invariants)
2. [Connection tiers](#2-connection-tiers)
3. [Architecture](#3-architecture)
4. [Data model](#4-data-model)
5. [Connector contract](#5-connector-contract)
6. [Platform integration](#6-platform-integration)
7. [Realtime and outbox](#7-realtime-and-outbox)
8. [Background execution](#8-background-execution)
9. [Media](#9-media)
10. [Notifications](#10-notifications)
11. [Experience and personalization](#11-experience-and-personalization)
12. [Search](#12-search)
13. [Identity](#13-identity)
14. [Workspace utilities](#14-workspace-utilities)
15. [Security and privacy](#15-security-and-privacy)
16. [Platform and release risks](#16-platform-and-release-risks)
17. [Performance budgets](#17-performance-budgets)
18. [Testing and acceptance](#18-testing-and-acceptance)
19. [Module boundaries](#19-module-boundaries)
20. [Roadmap](#20-roadmap)
21. [Decision register](#21-decision-register)
22. [Risk register and references](#22-risk-register-and-references)

## 1. Purpose and invariants

Build an open-source personal Android workspace for Telegram, Email, Zalo, WhatsApp, Messenger, and Facebook. Conversations remain easy to scan by platform or chronology; supported media and message-to-task/bill/note actions belong in one experience. The first architecture runs on one everyday phone, without a project account, backend, or auxiliary always-on computer.

Goals include a 10,000-conversation inbox, an app-side incoming-event-to-visible-update p95 of at most 200ms, immediate optimistic composition, local ownership, and honest channel fidelity. These are acceptance targets, not M0 results.

Calls/video calls, stories, payments, mini-apps, iOS, multiuser hosting, spam/marketing automation, website scraping, and a first-release desktop app are outside scope. Single-phone operation makes QR-only authentication a feasibility risk. Account credentials belong to the user; test accounts are preferred for experiments.

### Mandatory connection rules

| ID | Rule | Required proof |
| :--- | :--- | :--- |
| K1 | Live contains no sample fixtures or fake connector | Source boundary and packaged APK inspection |
| K2 | Health, latency, session age, and queue counts are measured | Actual monitor data, not hard-coded numbers |
| K3 | Offline/degraded states remain truthful | Network and connector state transitions |
| K4 | Every connector milestone includes real-account acceptance | Device send/receive/recovery evidence |
| K5 | Demo is labeled and uses separate application data | Flavor isolation and visible sample labels |
| K6 | Encrypted connections only | TLS for HTTP/Web/Email; official TDLib/MTProto for Telegram under ADR-023 |
| K7 | A real Telegram vertical slice precedes broader feature work | M1 real login → inbox → receive/send |

Other invariants: the UI reads local storage; one ingest writer owns incoming persistence; connectors emit events; task extraction suggests before creation; website tabs never feed the inbox; channels expose real capabilities; a failed connector must not crash its peers. New screens require a design before implementation.

## 2. Connection tiers

| Tier | Mechanism | Unified inbox | Limitations |
| :--- | :--- | :--- | :--- |
| A | Official client library/protocol or OS API | Yes | Platform-specific capabilities and account setup |
| B | Original-app NotificationListener + RemoteInput | Text and available previews | No full history/media; depends on original notifications |
| W | Official website in a user-operated WebView | No | Login/WebView acceptance must be tested per platform |
| C | Optional unofficial client in an isolated sidecar | Potentially full | Account/maintenance risks; `full` edition only, M10 |

Tier B and W complement one another: B supplies limited local text, W provides user-operated full website interactions where supported. No DOM reading, injected scripts, JavaScript bridge, or automated page actions are allowed.

### Intended default fidelity

| Platform | Path | Fidelity |
| :--- | :--- | :--- |
| Telegram | A / official TDLib | F3: full supported direct capability |
| Email | A / IMAP + SMTP | F3 |
| Zalo | B + W | F2: text + web, subject to S6 |
| WhatsApp | B + W | F2, subject to S6 |
| Messenger | B + W | F2, subject to S6 |
| Facebook outside Messenger | W | Website only; excluded from unified inbox |
| Optional SMS | A / OS | Text only |

F1 means read-only notifications without a valid reply path. Capabilities determine which actions the UI exposes. An unavailable website must not be advertised as a working full-fidelity fallback.

## 3. Architecture

```mermaid
flowchart TB
    UI[Compose screens and ViewModels] --> UC[Use cases]
    DB[(Room / future SQLCipher)] -->|Flow and Paging| UI
    UC --> OUT[Persistent outbox]
    OUT --> MAN[Connector manager]
    MAN --> CON[Direct and notification connectors]
    CON -->|ConnectorEvent| ING[Normalize / deduplicate / ingest]
    ING -->|Single writer transaction| DB
    ING --> NOT[Notifier and rule evaluation]
    ING --> EXT[Task and bill suggestions]
    UI --> WEB[User-operated official WebViews]
```

Production design: a main foreground connector service supervises independent IO coroutine scopes. Ingest processing is ordered per conversation. UI/ViewModels remain on main and observe immutable StateFlow/Room state. Web tabs have an independent browsing lifecycle and do not emit connector events. Optional C sidecars use a small versioned local contract.

The current M0 implementation has smaller modules and no production ingest/outbox/connector stack. Lab WebViews use isolated processes/data directories on API 28+, an explicit exception to the simplified single-main-process diagram.

## 4. Data model

The full [reference SQL](reference/schema.sql) is a planned schema, not the current Room database. Actual M0 schemas are versioned under `core/database/schemas`.

| Entity | Responsibility |
| :--- | :--- |
| `account` | Platform account and derived fidelity |
| `channel_link` | One account's A/B/W/C path and health/authentication state |
| `contact`, `identity` | User-approved person grouping across platform identities |
| `conversation`, `participant` | Thread, permissions/capabilities, unread/pin/mute/snooze metadata |
| `message` | Ordered content, source/link, delivery state, reply/edit/delete/star metadata |
| `attachment`, `reaction` | Media state, remote/local references, hashes, reactions |
| `outbox`, `draft`, `scheduled_send` | Durable external operations and local composition |
| `item` | Task, bill, reminder, note, parcel; source-message provenance |
| `rule` | User-defined conditions/actions |
| `gap` | Possible missed-message interval per link |
| `email_meta` | Message-ID/thread headers, UID/UIDVALIDITY, HTML reference |
| `message_fts` | Normalized search index |

Use internal UUIDv7 identifiers in the planned model; platform external keys are scoped to accounts/conversations. Store UTC epoch milliseconds, preserve original display text alongside normalized search columns, and keep platform extensions in structured extras instead of adding many platform-specific main-table columns.

An account may use B and W simultaneously. Store the source link on messages/conversations. A future direct identity must not silently absorb a notification-derived thread based only on title.

### States and retention

Outgoing: `QUEUED → SENDING → SENT → DELIVERED → READ`. Tier B ends at `HANDED_OFF` unless actual delivery evidence exists. Retryable/permanent `FAILED` and pre-send `CANCELLED` are explicit. Incoming messages become `RECEIVED`.

Text, items, and small thumbnails are retained by default. Original media uses a configurable 2GB LRU budget; starred/pinned exceptions are preserved. Do not duplicate TDLib's media cache. Website cookies/cache persist until explicit per-platform sign-out/clear. The design suggests short redacted diagnostic retention; the lab's actual numeric journal is a separate experiment record.

## 5. Connector contract

The target contract exposes account/platform/tier, capabilities, `StateFlow<ConnectorState>`, `Flow<ConnectorEvent>`, lifecycle methods, send/edit/delete/read/react, paged history, upload/download progress, handoff, and measured health. See [connector interface reference](reference/connector-contract.md).

Capabilities include text/media send, media receive, history, new chat, edit/delete/react, quote reply, typing, receipt control, group administration, voice, and resumable upload. Missing capability means hiding/disabling the operation and offering a truthful supported alternative.

Required behavior:

1. Sending the same `clientId` twice does not duplicate an external message.
2. Only events leave connectors; they never write workspace message rows directly.
3. Maintain receive order per conversation and classify retryability/reason for errors.
4. Recover from network loss and server closure; authentication failure pauses until user action.
5. Emit gap intervals where history cannot recover missed content.
6. Measure health from real activity.

Reconnect backoff: 1, 2, 4, 8, 16, 30, 60 seconds with ±20% jitter, reset on success. A network change can trigger an immediate attempt. After ten consecutive non-network failures, isolate the connector and show a problem instead of retrying indefinitely.

## 6. Platform integration

### Telegram

Build official TDLib through JNI from pinned source. Each user supplies their own API ID/hash; no shared keys are embedded. Handle all supported authorization states, including phone, code, password, and email when requested. Protect the database key using Android Keystore wrapping.

Map new/content/deleted/send-result/read/chat/action updates into normalized events. Keep TDLib chat/user caches from updates; load chat/history pages as needed. Store remote media references. Only acknowledge read when the user actually opens the conversation and quiet reading is disabled. TDLib handles supported catch-up after downtime; do not promise recovery before observing it.

### Email

Treat one mail thread as a conversation and each mail as a message. Use TLS-authenticated IMAP IDLE on INBOX and SMTP for sends. Refresh IDLE initially around 9–14 minutes, then choose from mobile-network evidence. Reconcile by UID/UIDVALIDITY, optionally CONDSTORE/QRESYNC; use periodic work for non-INBOX folders. Populate In-Reply-To/References and append Sent mail only if needed.

App passwords or separately implemented OAuth require user setup. HTML email rendering disables JavaScript, removes executable/embedded forms, blocks remote resources by default, and opens links with visible destinations. Archive/delete/star/read/reply-all/forward/newsletter detection are later production functions. The current lab opens INBOX read-only and records counters only.

### Notification bridge

Allow only explicitly selected packages. Discard others before reading extras. Initial package candidates: `com.zing.zalo`, `com.facebook.orca`, `com.whatsapp`; Lite/Business variants require separate testing.

Parse available MessagingStyle messages, Person/shortcut metadata, group/title/text fields, available preview URIs, reply actions, and contentIntent. Prefer shortcut ID, then reliable Person key, then a title-derived fallback for thread identity. A rename can split fallback threads, so provide manual merge. Never auto-merge based on a matching name alone.

Deduplicate cumulative notifications by conversation/sender/time/content hash; skip group summaries. Use current RemoteInput actions only after the user selects a target and confirms content. A successful PendingIntent call means `HANDED_OFF`, not delivered/read. Preserve original notifications by default to keep their reply actions. Test behavior after dismissal separately for every app version.

Known limitations: only content posted after access exists; long text/media may be truncated; muted or currently open original-app conversations may produce no notification; read state does not propagate automatically; sensitive/OTP content may be hidden on newer Android versions. Maintain anonymized parser fixtures and a per-version compatibility matrix.

### Official web

Use platform-owned HTTPS domains, visible origin, back/reload/open-browser/sign-out controls, and a scoped profile. No page-content extraction or automated login/clicking. Disable broad file access; use system file selection and explicit downloads. Camera/microphone require a platform-origin request plus user approval/runtime permission. No background web keepalive.

Single-phone login must be proven for each platform. QR-only pairing cannot be assumed usable on the same device. Test supported phone-code/password paths; if unavailable, exclude that web promise and keep a truthful limited notification path. A loaded QR/page is not a successful login.

### Optional direct clients and SMS

Future C candidates are whatsmeow (Go) and zca-js (TypeScript), isolated behind sidecars, limited to `full`, disabled by default. Zalo's one-web-listener constraint means C and W may conflict. Require explicit opt-in, secondary-account advice, user-initiated sends, rate limits, health monitoring, and a quick return to B+W. No Messenger C client is selected.

SMS is optional text-only, no first-release MMS. Request OS SMS permissions only when enabled; verify sideload/restricted-setting behavior and avoid any dependency on reading OTP content. New platforms implement the shared contract or an independent WebTab without changing the main ingest/UI architecture.

## 7. Realtime and outbox

| Segment | Target p95 |
| :--- | :--- |
| Connector event → transaction committed | ≤30ms |
| Commit → visible UI update | ≤50ms |
| Total app-side incoming path | ≤200ms |
| Notification after commit | ≤100ms |
| Send press → optimistic row | ≤1 frame |
| Send press → dispatcher handoff | ≤50ms |

Platform delivery delay remains external. Avoid display batching/polling and main-thread persistence.

Create the optimistic message and outbox row atomically. A waiting dispatcher processes due operations in conversation order. Retry transient errors with backoff; permanent failures expose retry/edit/delete. Reconcile uncertain send outcomes before resending. Use platform idempotency keys where supported.

Sort by `(timestamp, sequence)`, limiting timestamp correction to avoid disruptive jumps. Optional undo delays dispatch 5–10 seconds. Scheduled sends enter the same outbox and require actual send capability plus appropriate alarm permission; they are not supported through tier B.

## 8. Background execution

Background viability is the largest one-phone risk. A foreground service requires a correct declared type, visible low-importance persistent notification, safe stop behavior, and device evidence. Do not rely on an unlimited `dataSync` service or evade limits by lowering target SDK/changing types after timeout.

The lab tests `specialUse`. Newer Android restrictions and manufacturer policies require separate acceptance. User-operated battery/autostart settings, network callbacks, short scoped wake locks, health monitoring, and carefully justified recovery work are candidates, not universal guarantees. Reboot, task removal, force-stop, and exact-alarm policy need explicit tests.

Keep a real heartbeat, last-event/latency state, permission state, service age, reconnects, and seven-day gaps. Rebind a disconnected notification listener through supported APIs; prompt the user if recovery fails.

When the only phone is unavailable, nothing else receives on its behalf. Direct protocols can reconcile supported history; B cannot reconstruct notifications never observed. Record `[from, to]` gap intervals and show a possible-missing-messages warning with an official-web/original-app route. Health silence alone is not proof of lost messages.

Battery measurement needs unplugged observation and real authenticated sockets. A heartbeat while charging or without connectors proves neither daily drain nor background delivery. Multi-device/Matrix-style hosting is a future option, not a first-release dependency.

## 9. Media

Planned types: images, videos, music/audio, voice, documents, stickers, and locations. Thumbnail lists open appropriate viewers; one global Media3/MediaSession player handles audio, headset/lock-screen controls, and a mini player. These production player paths are not in M0.

Store remote metadata first. Prefetch thumbnails; default image originals download on Wi-Fi and small mobile transfers (initial 2MB threshold), video/music/files on tap, voice automatically. Make thresholds user-configurable. Transfers expose progress, cancel, retry, and supported resume; originals remain private unless explicitly exported.

Upload work survives screen changes. Respect connector size limits, original/compressed choices, per-file cancellation, and persisted progress. Large-file validation includes at least 100MB Telegram transfer interrupted by network loss. Avoid duplicated TDLib media storage.

Use a configurable 2GB LRU cache with pinned/starred exclusions, preserve thumbnails/metadata, and report usage by platform/type. A unified gallery/file/link collection includes only local accessible data; website media is excluded until explicitly saved.

M0 includes four synthetic local fixtures and real export/share: Android 10+ MediaStore Downloads, API 26–28 Save As, and a read-only FileProvider URI/system chooser. An incomplete upload illustration is not a downloadable attachment. The user selects any recipient.

## 10. Notifications

Real incoming messages must eventually show Android notifications outside the app, including background reception, subject to permissions/channels/Do Not Disturb/OS policy. Tapping opens the exact account and conversation. Denial, revocation, and disabled channels must be visible rather than reported as working.

| Channel | Intended importance / purpose |
| :--- | :--- |
| `messages` | High; ordinary chat and heads-up support where allowed |
| `priority` | Important conversations; still respect system policy |
| `email` | Default; mail |
| `items` | Default; tasks/bill reminders |
| `delivery` | Low; progress and transfer state |
| `service` | Minimal; persistent service |
| `attention` | Connection/authentication/permission/gap problems |

Use MessagingStyle, conversation shortcuts, grouping, and capability-aware reply/read/snooze/mute/task actions. Optional picture/bubble/Wear extensions require testing. Prefer making original-app channels silent rather than disabling original notifications entirely: disabling them removes B's input. Do not cancel originals automatically. W creates no separate inbox notifications.

Later controls include per-person/group/platform/schedule muting, focus, digest, high-volume-group suppression, read-state synchronization where supported, and lock-screen privacy. Acceptance covers foreground/background/locked, pre/post API 33, denied/revoked access, channel/DND changes, exact deep link, dedupe, and no stale replay.

## 11. Experience and personalization

Bottom destinations: Inbox, Tasks, Search, Connections. Web opens from a conversation or connection entry. Settings include appearance, notifications, privacy, storage, rules, backup, and advanced options.

The inbox offers grouped platform sections and a chronological timeline. Stable lazy keys, collapsed-child omission, retained scroll positions, and future Paging support large datasets. The original grouped design uses inner scrolling with discoverable overflow; a platform-tab alternative remains a future usability comparison at M7. Local actions, unread, pin/archive/snooze, and eventual swipe/triage behavior are capability-aware.

Connection and fidelity badges reflect measured reality: full, text+web, read-only, attention, offline, possible missing messages. Static canvas values such as latency or days online are placeholders.

### Accepted appearance requirements

- Vietnamese/English/system locale, light/dark/system mode, persistent custom accent.
- Separate app and default chat wallpapers, picked through system UI without broad media permission.
- Validate 20MB and 80MP limits, sample decode to a maximum 1600px edge, apply EXIF rotation, re-encode metadata-free JPEG privately on IO, and delete replaced files.
- Wallpaper intensity 0–40%; independent panel and bubble transparency 0–100% in 10% steps. Foreground content remains opaque.
- All 67 requested presets retain source names/IDs, light/dark identity, offline lazy selection, name search, family filters, and attribution. Global semantic roles include icons/badges/sheets, but do not alter official websites or the Android launcher theme.
- Custom Hop Nhat restores manual mode/accent controls. Unknown IDs fall back safely without deleting wallpapers.
- A distinct adaptive/monochrome launcher icon; visible native press feedback; no heavy decorative runtime assets.
- Current local chat actions use explicit local scope; confirmed deletion must not re-seed all deleted demo conversations.

### Remote information changes

Future conversation details may edit local name/photo/notes and, when supported, remote attributes. Check capability and current permission by account/conversation/attribute. Do not assume support from a platform name. Keep confirmed values on denied/offline/conflict responses, expose retry, and report remote success only after actual acknowledgment. No silent fallback from failed remote edit to local success.

The [design system](../DESIGN.md) defines the selected Conversation Rhythm direction. New screens need explicit sketches, including onboarding, authentication, limited-channel chat, official web, failures, new chat, email thread, task creation, settings, and tier-C consent/withdrawal.

## 12. Search

Index local messages, conversation titles, tasks, bills, notes, and file/link metadata; website content is excluded. Normalize stored text and query identically: NFD, remove combining marks, map Vietnamese barred d/D to d, lowercase. Preserve originals for display/highlights.

FTS5 with unicode61 is the target, but Room's built-in FTS support and the selected SQLCipher build must be verified. Use a tested FTS4 fallback if necessary. Create/update the index in the same ingest transaction. Support prefix/phrase/exclusion, platform/person/type/time/unread filters, recency/title-aware ranking, and conversation-scoped search. Debounce around 200ms, cancel stale queries, limit/page results, and never run heavy queries on main.

M0 currently searches conversation metadata in a small Room dataset; it is not a million-message FTS benchmark.

## 13. Identity

One contact can own identities from multiple platforms. Match reliable phone/email or stable identifiers as suggestions, explain evidence, and require confirmation where uncertain. Display-name equality is insufficient. Support manual merge/unmerge and viewing one person's conversations across channels without losing original source/thread identities. Contacts permission remains optional.

## 14. Workspace utilities

All entries below are planned unless the M0 status says otherwise. P1 is core, P2 a later enhancement, P3 optional. The Tasks tab is currently introductory.

| Area | Planned work |
| :--- | :--- |
| Inbox P1 | Pin/archive/mute, snooze, importance, unread aggregation, needs-reply queue |
| Inbox P2 | Custom cross-platform groups, starred/read-later, per-person view, newsletter grouping, triage |
| Composition P1 | Draft persistence, optimistic outbox/retry, capability-aware quick reply |
| Composition P2 | Undo/schedule on supported direct channels, templates, Share target, Telegram Saved Messages |
| Tasks P1 | Message → task/reminder/bill with source link, due date, state, recurrence, integer VND |
| Tasks P2 | Markdown notes, parcel references, calendar insert Intent, follow-up/birthday reminders, local morning summary |
| Files P1/P2 | Unified gallery, file vault, links, folder export, system Share to user cloud apps, PDF/image preview |
| Files P3 | Document scanning and optional link previews; default-off previews avoid unsolicited requests to destination sites |
| Rules P2 | Conditions on platform/person/group/regex/files/time/unread; label/notify/mute/archive/star/item actions; dry run |
| Integrations | App shortcuts P1; widgets/tiles/deep links P2; explicit-permission local automation and HTTPS webhooks P3 |
| Vietnam | Accent-insensitive search and local date/money parsing P1; optional financial ledger, VietQR, lunar calendar, task templates P3 |
| System | Contacts/calendar/SMS as optional scoped integrations; later Wear OS and Android Auto compatibility |
| Backup P1 | Password-encrypted `.hnbak` using reviewed Argon2 + AEAD; restore on a clean phone; off-device reminders |
| Export P1 | Per-conversation/all JSON/Markdown/HTML with media; task/bill CSV |
| Future P3 | Telegram history import, paired desktop/multi-device options |
| Privacy | Quiet reading, app lock, lock-screen privacy P1; private conversation lock, local expiry, discreet mode P2 |
| Analytics P3 | Local-only message/response/bill summaries; no telemetry |

Extraction uses deterministic rules before AI. Parse Vietnamese dates/times, integer VND expressions, bill keywords, URLs, and validated carrier patterns. Ask about ambiguous dates/amounts. Show confidence and origin. A suggestion creates nothing until accepted unless a user-authored rule explicitly permits it. Notification gaps limit completeness.

Optional local AI may summarize, translate, OCR, transcribe, suggest replies, or enhance extraction. Benchmark real Vietnamese quality and device speed before promising support. Cloud AI is a separate default-off option: disclose provider and exact outgoing excerpt; never send protected/sensitive conversation content. Metadata-only HTTPS webhooks and local automation require explicit opt-in and rate limits. Broad outbound automation is not a first-release goal.

Financial-ledger extraction is default-off, restricted to user-selected banking sources, encrypted, never logged/exported to a service automatically, and never dependent on OTP access. Verify current VietQR specifications before implementation. Multiple-recipient sending is optional, tightly limited, and disabled for tier C.

## 15. Security and privacy

Production plans include SQLCipher, Keystore-wrapped data keys, biometric/PIN lock, scoped file encryption where appropriate, encrypted backups, redacted diagnostics, and a user-operated wipe/sign-out flow. M0 Room is not encrypted; do not label it encrypted or store real imported conversations there.

Ask for permissions just in time, explain purpose, and preserve unrelated functionality on denial. Notification access, own notifications, foreground service, optional battery/alarm/contact/SMS/camera/microphone permissions have separate purposes. System pickers replace broad storage permission.

Only configured platform/mail endpoints and explicit user URLs may be contacted. HTTP/Web/Email require valid TLS certificates/hostnames; no trust-all or cleartext downgrade. Telegram uses official TDLib/MTProto, which must not be described as transport TLS or end-to-end encryption for cloud chats. Android cleartext flags do not certify native-network behavior.

No telemetry, project account, ads, or remote-control agent. Credentials/tokens/cookies/phone numbers/real notification contents/device serials never belong in Git. Numeric lab metadata has an allow-listed schema; screenshots of authenticated accounts are not routine evidence. User-selected wallpapers stay local.

## 16. Platform and release risks

Official clients/protocols still require compliance with provider terms. Notification access does not bypass OS privacy policy. Web embedding/login support and relevant platform terms need current verification before release. Unofficial clients may stop working or risk accounts, so they remain optional, isolated, and disabled.

The project is unaffiliated with referenced platforms and uses text labels rather than logos. Do not add mass harvesting, spam, or anti-abuse bypass functionality. A project-wide GPL-3.0-or-later license was proposed but not finalized; audit included/transitive licenses before redistribution.

## 17. Performance budgets

| Metric | Design target, not achieved certification |
| :--- | :--- |
| Cold start to usable inbox | ≤1.5 seconds on the target midrange phone |
| Scroll | ≥58fps at 60Hz |
| App-side incoming update | ≤200ms p95 |
| Optimistic send display | ≤1 frame |
| Background RAM including TDLib, excluding web | ≤200MB |
| Idle background battery | ≤3–5% per day |
| Media cache | Default configurable 2GB |
| Text storage | Rough estimate ~1GB for several million messages; measure |

Use WAL/small indexed transactions, stable lazy lists, Paging, bounded image caches, IO work off main, released inactive players/WebViews, connection reuse, and charge/Wi-Fi scheduling for nonessential work. Baseline Profiles/Macrobenchmark are planned; fixture snapshots and build duration are not runtime benchmarks. Separate first use, process-cold start, fully drawn content, warm scroll, picker open, theme change, and mixed IME transitions.

## 18. Testing and acceptance

Use unit tests for normalization/extraction/dedupe/outbox/backoff/merge/parser rules; shared connector-contract tests; Room transaction/migration integration; Compose screenshot/state tests; fixture E2E in demo; real-account device testing; and 24–72-hour soak/network recovery experiments.

A connector is complete only after contract coverage, real send/receive where supported, correct capabilities/fidelity, measured latency, sustained background observation, recovery from network/service changes, a clean live scan, and a compatibility/troubleshooting record. Tier-B tests include both active-listener receipt and explicit gaps during downtime.

M0's decision gate is S1–S6. Later spikes include S7 FTS/SQLCipher, S8 interrupted ≥100MB media, S9 Vietnamese local-AI quality, S10 licenses, optional S11 direct clients, optional S12 SMS. CI configuration alone does not satisfy a real-account gate.

## 19. Module boundaries

Current modules: `app`, `core:model`, `core:database`, `core:ui`, `feature:shell`, `testing`, and `spikes:m0`. Avoid empty future modules. The app wires dependencies; the model remains Android-independent. Features do not import connectors/testing directly. Demo wiring is source-set-specific.

Future modules may include connector API/implementations, ingest, outbox, extraction, items, media, notifications, search, identity, rules, security, and split feature destinations. Framework choices such as Hilt/Koin, SQLCipher, Paging, Media3, and production IMAP/SMTP are design candidates unless declared in actual build files. Version catalogs and wrapper checksums pin the implemented toolchain.

## 20. Roadmap

| Milestone | Scope | Exit evidence |
| :--- | :--- | :--- |
| M0 | Feasibility gates, Android shell, demo/design, CI | S1–S6 documented on the target phone; explicit decisions; matched screen states |
| M1 | Real Telegram text vertical slice | Real login/inbox/send/receive; clean live artifact |
| M2 | Encrypted data, ingest/outbox/search, health/gaps/background | ≥24h, preferably 72h recovery/soak; correct fidelity; accent-insensitive search |
| M3 | IMAP/SMTP threaded Email | Idle receipt and correctly threaded send/reply |
| M4 | Notification bridge for three apps | Actual parser/reply evidence and initial compatibility matrix |
| M5 | Feasible official web paths | Single-phone login/files; one week of daily five-channel use at declared fidelity |
| M6 | Direct-channel media and gallery/player | Interrupted ≥100MB Telegram transfer completes |
| M7 | Full inbox organization, smart notifications, app lock | Daily usability and a chosen scrolling default |
| M8 | Tasks/bills/notes/rules/backup | Bill/reminder within two actions; restore on clean device |
| M9 | Identity and OS integration | Confirmed cross-channel person view, widgets/share/links |
| M10+ | Optional C/AI/finance/webhooks/desktop | Explicit scope, opt-in, evidence, and safe withdrawal |

Original estimates were rough part-time planning ranges, not commitments. Development is now paused; no delivery date is asserted.

## 21. Decision register

| ADR | Decision |
| :--- | :--- |
| 001 | One phone, no project backend |
| 002 | Local-first UI |
| 003 | A/B/W/C tiers, C disabled |
| 004 | Notification bridge is the default limited inbox path |
| 005 | Do not rely on continuous dataSync service quota |
| 006 | One ingest writer |
| 007 | Compare grouped and platform-tab scrolling |
| 008 | Application-side Vietnamese normalization |
| 009 | Isolate optional C by module/flavor/sidecar |
| 010 | GPL-3.0-or-later proposed; licensing review pending |
| 011 | User-owned Telegram API credentials |
| 012 | IMAP IDLE, optional future JMAP |
| 013 | Avoid duplicate Telegram media cache |
| 014 | No remote telemetry |
| 015 | Optional local AI, disabled |
| 016 | Web browsing only; no DOM/injection/automation |
| 017 | Demo/live isolation |
| 018 | Android-independent core except OS adapters |
| 019 | Per-channel fidelity instead of a misleading global badge |
| 020 | Suggestions before creation, rules before AI |
| 021 | Facebook outside Messenger is web-only |
| [022](adr/022-appearance-and-performance.md) | M0 appearance/language/performance requirements |
| [023](adr/023-telegram-transport-clarification.md) | TLS versus TDLib/MTProto clarification |

ADRs 001–021 are summarized design decisions; only 022/023 have separate files in this snapshot.

## 22. Risk register and references

| Risk | Required response |
| :--- | :--- |
| R1/R3/R9: killed services, quotas, drain/leaks | Device/type-specific S1, safe stop, real soak/profiling |
| R2/R5: changed notification formats or access denial | Versioned parser fixtures, compatibility records, user-operated access flow |
| R4/R6/R10: unofficial clients or changing terms | Disabled optional sidecar, reviewed limits, quick fallback |
| R7/R8/R18: sole-phone loss, local/financial exposure | Encrypted off-device backup and scoped protected storage |
| R11: scope growth | Milestone exits, defer optional utilities, preserve pause state |
| R12: unavailable FTS5 combination | S7, tested FTS4 fallback |
| R13: misuse | No spam/harvesting functionality; bounded explicit outbound actions |
| R14/R15: QR/WebView login failure | Per-platform S6 and external-browser alternative |
| R16: missing notification content | Explicit gaps and original-history handoff |
| R17: wrong extraction | Suggestions, confidence, source links, user correction |

### Reference index

These links were retained from the design baseline. This publication does not claim a fresh review of changing platform policy.

- [Android foreground-service timeouts](https://developer.android.com/develop/background-work/services/fgs/timeout)
- [Android foreground-service type changes](https://developer.android.com/about/versions/15/changes/foreground-service-types)
- [TDLib getting started](https://core.telegram.org/tdlib/getting-started)
- [Telegram MTProto transports](https://core.telegram.org/mtproto/transports)
- [whatsmeow](https://github.com/tulir/whatsmeow)
- [zca-js](https://npmjs.com/package/zca-js)
- [Beeper open source](https://developers.beeper.com/open-source/index.md)
- [Beeper bridges](https://developers.beeper.com/bridges)
- [Restricted-settings background reference](https://androidauthority.com/android-15-restricted-settings-sideloading-3481098)

Provider terms, current personal-account API availability, sideload restrictions, newer Android privacy rules, web embedding/login, email limits/OAuth policies, Vietnamese AI quality, carrier formats, and VietQR specifications all require renewed verification before implementation/release.
