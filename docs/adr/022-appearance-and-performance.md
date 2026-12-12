# ADR-022: M0 Language, Appearance, and Performance

| Field | Value |
| :--- | :--- |
| Status | Accepted on 12 December 2026; subsequent appearance additions documented below |
| Scope | M0 shell, local personalization, and validation targets |

## Decision

- Support Vietnamese, English, and system language using Android resources and per-app locales. Changing UI language does not translate messages.
- Support light/dark/system mode and a custom accent. Later global-palette requirements supersede the initial fixed platform-color idea: icons/badges use semantic roles while text labels identify platforms.
- Choose app/default-chat images through Photo Picker with OpenDocument fallback. No broad media permission.
- Limit input to 20MB/80MP, sampled decode to a 1600px maximum edge, EXIF rotation, private JPEG re-encoding without original metadata, all on IO.
- Wallpaper intensity is 0–40%. Later accepted controls add independent panel/bubble transparency from 0–100% in 10% steps. Foreground content remains legible.
- Persist settings/images per application ID. Replacing/resetting removes old private images. No website injection/theme change.
- Per-conversation image overrides and arbitrary package import/export remain outside M0. The later explicitly requested offline catalog of 67 imported presets is included.

## Architecture

Create only used modules: app, core:model/database/ui, feature:shell, testing, and the later isolated spikes:m0 lab. Small source files hold screens; split feature modules when real domains justify them. M0 uses constructor wiring; a DI framework is deferred.

M0 Room stores sample or empty live conversations, not production account sessions. SQLCipher/full data architecture belongs to M2. Never advertise current workspace storage as encrypted. Model code does not import Android; UI/database are explicit adapters.

## Performance acceptance

Cold start to usable inbox ≤1.5s on the target phone; scrolling targets ≥58fps at 60Hz. Record actual frame/jank/RAM and distinguish first frame from fully drawn. Use stable lazy keys, omit collapsed children, debounce search around 200ms with limited results, and keep image/preferences IO off main.

Sixteen demo conversations do not represent 10,000 conversations or millions of messages. Large-data Paging/FTS and benchmark work remains. Background ≥24h (preferably 72h), battery, and RAM including real connectors require the corresponding experiments.

## Retained references

- [Per-app languages](https://developer.android.com/guide/topics/resources/app-languages)
- [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker)
- [AGP 9.5 notes](https://developer.android.com/build/releases/agp-9-5-0-release-notes)
- [Built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin)

These are baseline references, not a fresh platform-policy review at publication.
