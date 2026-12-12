# Pause Handover

| Field | Checkpoint |
| :--- | :--- |
| Date | 12 December 2026, Asia/Ho_Chi_Minh |
| Decision | Pause development and publish the complete source snapshot |
| Branch | `archive/project-pause-2026-12-12` |
| Stage | M0 prototype and isolated feasibility lab |
| Acceptance | M0 incomplete; no production messaging connector |

## What to preserve

The offline demo, separate live shell, Room schema 1/2, bilingual resources, design system, 67-theme catalog, file fixtures, native build recipe, and M0 Lab are included. Existing local changes are preserved in the original working directory. The publication is assembled in an isolated Git worktree based on the remote initial commit, with one file per new commit.

Raw screenshots/journals, SDKs, caches, keystores, credentials, and compiled APK/native outputs remain outside Git. The absence of raw evidence in a clean clone is deliberate; prior measurements are documented with their scope.

## Last active work

The previous archived session was building official TDLib for the Redmi and preparing a final lab APK before a long background observation. Compilation reached the native link step. At the pause inspection, `.tools/tdlib-android` did not exist, so there was no final exported library to validate or package. Docker's Linux-engine query also failed; do not assume that an old build is still healthy or complete.

The lab had previously recorded foreground-service heartbeat and a connected notification listener after the user handled MIUI permission screens. These were short observations, not a completed 24–72-hour soak. Gmail attempts had returned an authentication-required state; no successful authenticated IDLE session was confirmed. Real notification samples and complete single-phone web login/file/media tests were still missing.

## Resume in this order

1. Read this file, the current M0 status, experiment matrix, privacy boundary, and verification report.
2. Check Git status and installed build identity. Preserve existing user data and use the isolated lab package.
3. Inspect the previous Docker build/cache and native linker before launching another expensive build. Reconfirm pinned source provenance.
4. Export the arm64 native artifact, validate its ELF/JNI/license properties, rebuild the lab, and compare packaged native bytes. Perform a real on-device JNI self-test.
5. Let the user enter private Telegram API credentials and a test account directly on the protected device screen. Never put secrets into Git, chat, Intent arguments, or diagnostic logs.
6. Complete S3 with real user-arranged notifications and individually confirmed reply tests. Do not substitute JVM fixtures for real compatibility evidence.
7. Complete S5 with a user-entered Google app password or a separately designed OAuth flow. Verify authenticated IDLE and reconnects on mobile data.
8. Complete S6 platform by platform: one-phone login, session persistence, file selection/download, and user-approved camera/microphone. Page-load callbacks alone are insufficient.
9. Install the verified final APK only with the existing task authorization rechecked. Start a fresh long-running session after the last update; keep prior smoke sessions separate.
10. Measure at least 24 hours, preferably 72, including network changes and unplugged battery intervals. Update each gate from actual evidence before starting M1 production integration.

## Decisions that remain in force

- One personal phone, local first, no project backend.
- No fixtures in live; no invented health/performance numbers.
- Official TDLib/MTProto is accepted for Telegram; HTTP/Web/Email still require TLS.
- Web is user-operated browsing, with no DOM scraping, injected scripts, or automation.
- M0 block/mute/delete are local. Remote success requires a real supported operation and acknowledgment.
- Tasks, bills, AI, optional direct clients, and desktop work remain later milestones.
- No project-wide license grant is finalized; third-party licenses remain attached.

## Outstanding acceptance

See [M0 status](m0-status.md) and [S1–S6](spikes/README.md). First-use performance, broad accessibility/device coverage, native packaging, authenticated background delivery, and hosted CI remain separate acceptance items.

No further feature development or device experiment was performed as part of the publication task.
