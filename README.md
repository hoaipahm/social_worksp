# Hop Nhat · Social Workspace

**A personal Android workspace for conversations across platforms.**

Telegram, Email, Zalo, WhatsApp, Messenger, and Facebook in one planned experience, with an explicit distinction between direct messaging, notification access, and official websites.

> **Project paused — 12 December 2026.** This branch preserves the current source and an English handover. M0 is an incomplete prototype, not a production messaging client. The demo uses labeled sample data; the live inbox has no working connector.

[Getting started](docs/development.md) · [System design](docs/system-design.md) · [Architecture diagrams](Markdown.md) · [Current status](docs/m0-status.md) · [Pause handover](docs/handover.md)

## At a glance

| Area | Snapshot |
| :--- | :--- |
| Platform | Android 8.0+ / API 26+, Kotlin, Jetpack Compose |
| Storage | Room; M0 does not implement SQLCipher |
| Runtime model | Local first, one personal phone, no project backend |
| Build variants | Separate `demo` / `live` and `safe` / `full` dimensions |
| Experimental app | Separate `app.hopnhat.m0lab` package for S1–S6 |
| Primary test device | Redmi 2201117TG, Android 13 / API 33 |
| Documentation language | English; application resources retain English and Vietnamese |
| Release readiness | M0 gates open; development paused |

## What exists today

- A grouped inbox and timeline, local conversation search, chat previews, attachment sheets, connection status, and a Tasks introduction.
- Persistent language, appearance, accent, independent app/chat wallpapers, and panel/bubble transparency in 10% steps.
- An offline catalog of 67 imported palettes: 3 Cyberpunk and 64 Bearded, plus the custom Hop Nhat palette.
- Local block, mute, and confirmed deletion. These actions do not change the original platform.
- Generated demo JPG, WAV, MP4, and PDF attachments with real system Downloads and Share actions.
- An isolated M0 Lab with a foreground-service probe, notification allow-list, Telegram authentication scaffolding, Gmail IMAP IDLE probe, and separate official-site WebViews.
- JVM tests, source-boundary checks, live-APK inspection, and a GitHub Actions workflow.

**Still missing:** production connectors, real inbox send/receive, a notification engine, remote profile changes, media playback/network transfers, encrypted workspace storage, and completed S1–S6 experiments. Native TDLib compilation had reached linking; no final exported native library was present at the pause checkpoint.

## Quick start

Prerequisites: JDK 17, Python 3.12+, Android SDK Platform 37.2, and Build Tools 36.0.0. Dependency versions are pinned in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

```powershell
# Optional: provision isolated Windows tooling and fetch licensed fonts.
python scripts/bootstrap-android.py
python scripts/fetch-fonts.py

# Configure local.properties with your Android SDK location, then validate.
python scripts/check-project.py
python scripts/check-m0-lab.py
.\scripts\build.ps1
```

Bootstrap does not imply acceptance of Android SDK licenses. Review and accept them using the official SDK Manager. Existing SDK users can run `gradlew` directly. See the [development guide](docs/development.md) for commands, artifacts, and toolchain details.

## Repository map

```text
app/                 Application wiring, variants, launcher, demo assets, UI tests
core/model/          Android-independent models and generated theme presets
core/database/       Room entities, DAO, schemas, and migration
core/ui/             Theme, preferences, wallpaper import, file export/share
feature/shell/       Compose screens, navigation, and view model
testing/             Demo fixtures; excluded from live dependencies
spikes/m0/           Isolated Android feasibility lab
scripts/             Build, validation, profiling, and native-build tools
docs/                Architecture, status, runbooks, and handover
licenses/            Third-party font and theme license texts
.impeccable/         Design direction records, tokens, and illustrative HTML
```

## Documentation

| Document | Purpose |
| :--- | :--- |
| [System design](docs/system-design.md) | Product requirements, architecture, connection tiers, data flow, and security boundaries |
| [Architecture diagrams](Markdown.md) | Mermaid views of planned flows and current module boundaries |
| [Product brief](PRODUCT.md) | Audience, purpose, constraints, and product principles |
| [Design system](DESIGN.md) | Palette, typography, geometry, components, and interaction rules |
| [Development](docs/development.md) | Setup, build, test, and native-build instructions |
| [M0 status](docs/m0-status.md) | Implemented behavior, previous evidence, and unresolved gates |
| [M0 experiments](docs/spikes/README.md) | S1–S6 status and required evidence |
| [Lab runbook](docs/spikes/m0-lab-runbook.md) | User-operated device experiments and safe metadata collection |
| [Privacy](docs/privacy-m0.md) | Actual permissions, data handling, and prototype limitations |
| [Handover](docs/handover.md) | Pause checkpoint and ordered resume procedure |
| [Publication workflow](docs/publication-workflow.md) | Snapshot preparation, one-file commits, and remote verification |
| [Commit manifest](docs/commit-manifest.md) | File-by-file purpose and planned commit message |
| [Verification](docs/verification.md) | Checks run for this publication and their limits |

## Connection model

| Tier | Mechanism | Unified inbox | Intended use |
| :--- | :--- | :--- | :--- |
| A | Official client protocols / OS APIs | Yes | Telegram, Email, optional SMS |
| B | Original-app notifications and `RemoteInput` | Limited text | Zalo, WhatsApp, Messenger |
| W | Official website in a user-operated WebView | No | Full website interactions where single-phone login works |
| C | Optional unofficial clients | Potentially | Future `full` edition only; disabled by default |

This is the target architecture. The current live app does not provide these connectors. Website content is never scraped into the inbox. HTTP, Web, and Email require TLS; Telegram uses official TDLib/MTProto as recorded in [ADR-023](docs/adr/023-telegram-transport-clarification.md).

## Verification boundaries

Earlier local checks built demo debug, live debug, and an R8 demo; exercised the demo on a Redmi; and ran JVM tests. Those observations are documented as prior evidence, not a claim that this publication completed device acceptance. No experiment is marked complete solely because a harness or test exists.

Raw screenshots, device journals, credentials, build outputs, signing keys, SDKs, and caches are excluded from Git. Synthetic demo attachments and licensed font assets are included intentionally. No account credentials are required to build the ordinary demo/live shell.

## Contribution and licensing

Read [CONTRIBUTING.md](CONTRIBUTING.md) before making changes. Keep identifiers, comments, commit messages, and project documentation in English. Preserve the bilingual user interface.

The original project proposed **GPL-3.0-or-later**, but a project-wide license grant has not been finalized. Do not infer one from this README. Third-party assets retain their own licenses; see [third-party notices](docs/third-party-notices.md). The project is not affiliated with the messaging platforms it references.
