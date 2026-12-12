# M0 Status

> **Paused on 12 December 2026. M0 has not passed.** The demo and isolated lab exist; production send/receive and the complete S1–S6 evidence do not.

## Implementation snapshot

| Area | Implemented | Remaining |
| :--- | :--- | :--- |
| Android workspace | Multi-module Gradle, isolated variants, Compose, Room, Java 17 | Successful hosted CI result |
| Inbox | 16 synthetic conversations, collapsible groups, timeline, unread badges | Real connectors and large-data Paging |
| Chat | Demo composition/IME, independent background, local menu, sample file save/share | Real send/receive, player, network transfers/outbox, remote synchronization |
| Search | Accent-insensitive Room conversation search and platform filter | Message FTS and large data |
| Tasks | Separate introduction to future M8 | Actual tasks/bills/reminders/notes |
| Connections | Truthful unconnected state and settings routes | Production authentication and measured health |
| Appearance | Language/mode/accent, app/chat images, independent transparency, custom launcher icon | Per-conversation wallpaper and arbitrary theme-package import |
| Theme catalog | 67 sourced presets, lazy/search/filter/scroll, global semantic colors, persistence | First-use performance acceptance |
| Incoming notifications | Requirements and lab listener scaffolding | Production engine, permissions/channels/deep links, real background receipt |
| Remote information edits | Requirements and permission/capability rules | Supported connector operations and actual acknowledgment |
| M0 Lab | Separate package, service metadata, allow-list, auth/web probes | Native packaging and complete real-account/device gates |

## Earlier verified observations

These are prior local results recorded before this publication. Raw reports remain in ignored local evidence folders and are not included in a clone.

- 124 matching English/Vietnamese shell strings; source architecture, manifest, and demo/live boundaries passed.
- Model: 3 tests passed. App: 17 passed and 1 FileProvider test skipped on Windows. Coverage includes schema 1→2 migration, persisted appearance, no reseeding after deleting all conversations, file-scope validation, complete PDF export, pending-download cleanup, and API 26 Save As provider behavior.
- Lab: the prior archived session reported 9/9 tests. Current publication checks are recorded separately in verification.md.
- Demo debug, live debug, and optimized demo builds previously succeeded. Demo/live lint recorded zero errors with warnings. Live APK inspection found no fixtures.
- Redmi API 33 walkthroughs covered inbox/timeline/chat/IME/attachments/search/tasks/connections and language/light/dark states. Selected-preset checks covered UMBRA, Themanopia, Solarized Light, and Milkshake Mint; contrast assertions covered all 67 palettes. This is not individual visual acceptance of every preset on every device.
- Earlier device checks exercised panel transparency 100%, bubble transparency 40%, menu block/unblock, and separate wallpaper scopes.
- Generated JPG/WAV/MP4/PDF exports in `Download/HopNhat` matched source SHA-256 values. The actual MIUI system share chooser opened; no recipient/app was selected by the tool.
- Android 8 behavior was supported by Robolectric API 26 tests, not a physical Android 8/9 picker test. TalkBack, large text, reduced motion, and other manufacturers remain incomplete.

## Prior performance evidence

| Workload | Recorded result | Limit |
| :--- | :--- | :--- |
| Early process-cold debug | 3908, 3919, 2861ms | Debug build |
| R8 repeated process-cold | 581, 503, 603, 429, 531ms | Activity first frame, not fully drawn inbox |
| First start after install/update | 1571 and 2182ms | Does not consistently meet 1500ms target |
| Initial mixed walkthrough | 88/707 modern janky frames, 12.45%; P95 24ms | Includes navigation and IME |
| Eight loaded-content scroll passes | 1/511 modern janky frames, 0.20%; legacy 6.85%; P95 22ms | Small demo data; not universal ≥58fps |
| Demo RAM PSS | 96,545KB | No production TDLib/web workload |
| Later R8 process-cold sample | 1021, 763, 657, 603, 585ms | First Activity frame only |

No zero-lag claim is justified. Separate picker opening, theme switching, first-use navigation, warm scroll, and fully drawn content when resuming performance work.

## Open gates and checkpoint

See the [experiment matrix](spikes/README.md). S1 has short service observations, S2 has a connected listener on the target phone, S3 lacks real notification compatibility evidence, S4 lacks the final native artifact and authenticated background receipt, S5 lacks confirmed authenticated mobile IDLE, and S6 lacks full single-phone web acceptance.

The previous TDLib build reached linking; `.tools/tdlib-android` was absent at pause inspection. A lab APK built without native output must not be described as a functioning Telegram integration.

See [handover.md](handover.md) for the ordered resume procedure and [verification.md](verification.md) for publication-time checks. No acceptance state changes merely because source is pushed to GitHub.
