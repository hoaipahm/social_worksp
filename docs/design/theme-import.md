# Offline Theme Catalog

The requested catalog contains 67 original upstream names plus the custom Hop Nhat option: 3 Cyberpunk, 64 Bearded; 12 light and 55 dark palettes. Stable identifiers and complete provenance are in [theme-catalog.json](theme-catalog.json).

## Sources and conversion

| Family | Pinned source | Import method |
| :--- | :--- | :--- |
| Cyberpunk | [632f187](https://github.com/prometheux-ar/cyberpunk/tree/632f187e343fafc499d89f5ddaa6895ebc10ab94) | Read the three declared JSONC files without executing extension code |
| Bearded | [d7fe40e](https://github.com/BeardedBear/bearded-theme/tree/d7fe40e1977589849ab81cba0d4301c9f4396493) | Match all 64 package 11.0.0 names against generated `dist/zed/themes/bearded-theme.json` palettes |

Some upstream uiTheme metadata identifies a light palette as hc-black. Use the generated Bearded appearance field rather than guessing from names. This is Android palette adaptation, not a bundled VS Code extension.

The importer handles JSONC and composites alpha colors over their source backgrounds. Generated Kotlin data is mapped to Material roles by PresetColorScheme, which adjusts contrast. Source swatches are illustrative; every editor color is not copied unchanged.

## Scope and persistence

Backgrounds, text, icons, avatars, badges, controls, tabs, navigation, sheets/dialogs, and Snackbar use semantic colors. Vector glyphs and Be Vietnam Pro remain unchanged. Personal wallpapers persist. Website pages and the Android launcher theme are outside scope.

Imported presets retain their native light/dark identity. Selecting the custom option restores system/light/dark and accent controls. Persist theme_id; unknown IDs fall back safely without deleting images.

## Runtime and evidence

The catalog is generated Kotlin: no network/JSON parsing when selecting. Construct/cache only the selected ColorScheme. Lazy rows use stable keys/content types; in-memory name/family filtering and drawn scrollbar avoid eager full rendering. License text loads on IO only when opened and displays lazily.

Earlier R8 builds and catalog/palette/UI tests passed. Contrast checks covered all 67 presets; selected UI/device checks covered UMBRA, Themanopia, Solarized Light, and Milkshake Mint. This does not establish individual visual acceptance for all themes or all devices.

Earlier warm scroll: 1/511 modern janky frames (0.20%), legacy 6.85%, P95 22ms. Initial mixed flow: 88/707 (12.45%), P95 24ms. Repeated process-cold R8: 429–603ms; initial post-install/update observations included 1571/2182ms. PSS: 96,545KB. First-use acceptance remains open; see M0 status.

## Attribution

Cyberpunk by Max / prometheux-ar; Bearded Theme by BeardedBear. Original GPL-3.0 texts are retained in `licenses/` and packaged `assets/theme-licenses/`. Cyberpunk's package metadata says MIT while its pinned license file says GPL-3.0; preserve the actual text and discrepancy rather than claiming MIT-only. Generated data carries SPDX GPL-3.0-only. No upstream endorsement is implied.
