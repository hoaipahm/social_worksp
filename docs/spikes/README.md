# M0 Feasibility Experiments

> **Paused; M0 incomplete.** Target previously identified through ADB: Redmi 2201117TG (`spes`), Android 13 / API 33. Device serials and account details are excluded.

| ID | Experiment | Prior evidence | Still required |
| :--- | :--- | :--- | :--- |
| S1 | Valid foreground service, 24–72h | Short real heartbeat/battery/network/screen-off observations | Fresh long session after final APK; gaps/restarts and unplugged drain; authenticated socket workload |
| S2 | Notification access after sideload | User handled MIUI access; listener callback connected | This certifies only the observed API 33 flow, not newer Android sensitive-content behavior |
| S3 | Zalo/Messenger/WhatsApp notifications | Harness and synthetic JVM parser tests | Actual per-version notifications, MessagingStyle/shortcut/RemoteInput, confirmed replies, behavior after dismissal |
| S4 | Official native TDLib | Pinned source compiled to linking | Export native library, JNI self-test, own API credentials, test login, fresh incoming message after ≥1h screen-off |
| S5 | Mobile-network IMAP IDLE | TLS/read-only probe and authentication-required attempts | User-entered app password/OAuth setup, authenticated IDLE, multiple refresh/reconnect cycles on cellular |
| S6 | Official websites on one phone | Separate profiles/processes; page callbacks for selected platforms | One-phone login, persistence, file select/download, user-approved camera/microphone, per-platform feasibility |

Do not mark a gate passed because source, a harness, or unit tests exist. Credentials are entered on the device and never committed. The last native export directory was absent at the pause checkpoint.

## Tools and boundaries

- Lab APK: `spikes/m0/build/outputs/apk/debug/m0-debug.apk`.
- Package: `app.hopnhat.m0lab`, independent of demo/live.
- Procedure: [M0 Lab runbook](m0-lab-runbook.md).
- Build provenance: `scripts/tdlib/sources.json` and Dockerfile.
- Transport decision: [ADR-023](../adr/023-telegram-transport-clarification.md).
- Collector: fixed numeric journal only; no system notification dump.
- Raw local results: ignored `docs/evidence/local/m0-lab/`; absent from a source clone.

## Previously observed original-app versions

| App | Package | Version | Real parser/reply acceptance |
| :--- | :--- | :--- | :--- |
| Zalo | `com.zing.zalo` | 26.12.01 | Not yet observed |
| Messenger | `com.facebook.orca` | 590.0.0.61.199 | Not yet observed |
| WhatsApp | `com.whatsapp` | 2.26.48.78 | Not yet observed |

Messenger Lite and WhatsApp Business were not found in the scoped package query. These are earlier observations, not a refreshed package inventory.

Later spikes: FTS5/SQLCipher, interrupted large media, Vietnamese local-model quality, licenses, optional direct clients, and optional SMS. They do not replace S1–S6.
