---
name: Hop Nhat
description: Warm, readable Android conversations with fast reading and reply flows.
colors:
  primary: "#B84630"
  on-primary: "#FFFFFF"
  primary-container: "#F4DFD6"
  on-primary-container: "#682A1B"
  secondary: "#202B2C"
  on-secondary: "#FFFDF8"
  secondary-container: "#E4E8DD"
  on-secondary-container: "#26342B"
  tertiary: "#54624D"
  background: "#F5F1E8"
  surface: "#FFFDF8"
  surface-container: "#EBE6DC"
  surface-container-high: "#E7E2D8"
  surface-container-highest: "#E1DCD1"
  on-surface: "#202B2C"
  on-surface-variant: "#59635E"
  outline: "#7A8279"
  outline-variant: "#D8D6CB"
  inverse-surface: "#202B2C"
  inverse-on-surface: "#FFFDF8"
  dark-primary: "#ECA88F"
  dark-on-primary: "#242B29"
  dark-primary-container: "#583B32"
  dark-on-primary-container: "#FFDAD0"
  dark-secondary: "#D8DED6"
  dark-on-secondary: "#202B2C"
  dark-secondary-container: "#344344"
  dark-on-secondary-container: "#E8EDE5"
  dark-tertiary: "#C4CDB1"
  dark-on-tertiary: "#273022"
  dark-background: "#161C1D"
  dark-surface: "#20292A"
  dark-surface-container: "#2B3536"
  dark-surface-container-high: "#303A3B"
  dark-surface-container-highest: "#354042"
  dark-on-surface: "#EEECE3"
  dark-on-surface-variant: "#BAC3BC"
  dark-outline: "#8A948E"
  dark-outline-variant: "#46514D"
  dark-inverse-surface: "#D8DED6"
  dark-inverse-on-surface: "#202B2C"
  telegram: "#1A78AB"
  zalo: "#0B5BD3"
  whatsapp: "#0F7A41"
  messenger: "#7A3FE0"
  email: "#B1500A"
typography:
  headline-large:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "32px"
    fontWeight: 700
    lineHeight: "40px"
    letterSpacing: "-0.8px"
  headline-medium:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "30px"
    fontWeight: 700
    lineHeight: "38px"
    letterSpacing: "-0.6px"
  title-large:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "21px"
    fontWeight: 700
    lineHeight: "28px"
  title-medium:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "16px"
    fontWeight: 700
    lineHeight: "23px"
  title-small:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "14px"
    fontWeight: 700
    lineHeight: "20px"
  body-large:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "15px"
    fontWeight: 400
    lineHeight: "22px"
  body-medium:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: "20px"
  body-small:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "12px"
    fontWeight: 400
    lineHeight: "18px"
  label-large:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "13px"
    fontWeight: 700
    lineHeight: "18px"
  label-medium:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "12px"
    fontWeight: 400
    lineHeight: "17px"
  label-small:
    fontFamily: "Be Vietnam Pro, sans-serif"
    fontSize: "11px"
    fontWeight: 400
    lineHeight: "16px"
    fontFeature: '"tnum"'
rounded:
  extra-small: "6px"
  small: "10px"
  medium: "12px"
  large: "16px"
  extra-large: "24px"
  platform: "8px"
  platform-compact: "4px"
spacing:
  xs: "4px"
  sm: "8px"
  md: "12px"
  row: "14px"
  lg: "16px"
  xl: "20px"
  header: "22px"
  xxl: "24px"
components:
  send-button:
    backgroundColor: "{colors.secondary}"
    textColor: "{colors.on-secondary}"
    rounded: "{rounded.large}"
    size: "48px"
  composer-field:
    backgroundColor: "{colors.background}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.large}"
  platform-group:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.large}"
  conversation-row:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    padding: "14px"
  unread-badge:
    backgroundColor: "{colors.inverse-surface}"
    textColor: "{colors.inverse-on-surface}"
    typography: "{typography.label-small}"
    rounded: "{rounded.extra-small}"
    padding: "1px 6px"
  incoming-bubble:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.large}"
    padding: "12px"
  outgoing-bubble:
    backgroundColor: "{colors.inverse-surface}"
    textColor: "{colors.inverse-on-surface}"
    rounded: "{rounded.large}"
    padding: "12px"
  theme-choice:
    textColor: "{colors.on-surface}"
    padding: "10px 4px"
  bottom-navigation:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-small}"
---


# Design System: Hop Nhat

> **Direction: Conversation Rhythm.** A source-grounded record of the Compose prototype, preserved while development is paused.

## Visual direction

Names, previews, and a consistent time/unread column establish the reading rhythm. Soft square avatars and text channel labels support scanning. Warm cream, deep ink, and terracotta create identity while navigation and feedback remain native Material 3.

The selected sketch is [rhythm.html](.impeccable/mocks/decision/rhythm.html). Actual Compose code in `HopNhatTheme.kt` and `feature/shell` takes precedence over illustrative HTML. The original reference in [chat-mockup.html](docs/reference/chat-mockup.html) records screen content and flow; its placeholder connection statistics are not product evidence.

## Tokens and units

The frontmatter preserves the custom palette and machine-readable tokens. CSS `px` values represent nominal Android `dp` geometry or `sp` typography for design tooling. Android continues to support density and system font scaling. Generated OKLCH ramps in the design sidecar are illustrative swatches, not extra runtime palettes.

| Token | Light | Dark |
| :--- | :--- | :--- |
| Background | `#F5F1E8` | `#161C1D` |
| Surface | `#FFFDF8` | `#20292A` |
| On surface | `#202B2C` | `#EEECE3` |
| Supporting text | `#59635E` | `#BAC3BC` |
| Primary | `#B84630` | `#ECA88F` |
| Surface container | `#EBE6DC` | `#2B3536` |

Use semantic foreground/background pairs. Incoming bubbles use surface/onSurface; outgoing bubbles and unread counters use inverseSurface/inverseOnSurface. Do not hard-code white text across themes. Platform names remain visible when their badges adopt the selected global palette.

## Typography and geometry

- Be Vietnam Pro, regular and bold, with the OFL notice included.
- Headlines: 30–32sp. Titles: 14–21sp. Body: 14–15sp. Supporting text: 12sp. Metadata: 11sp.
- Spacing follows 4/8/12/16/20/24dp steps. Screen margins range from 16–22dp.
- Corners: 6/10/12/16/24dp. List avatars are 42dp with medium corners; chat avatars are 40dp.
- Target touch size: 48dp. Send controls and radio rows set this explicitly; other controls often inherit Material minimums.
- Keep names and previews readable using ellipsis, rather than shrinking text to fit.

## Surfaces and wallpapers

Use color layers and 0.5dp dividers. There is no custom decorative blur or shadow; sheets, dialogs, and controls retain Material elevation where applicable.

User-selected images are local personalization, not distributed brand artwork. Wallpaper image intensity is limited to 0–40%. Panel and bubble transparency are separate 0–100% settings in 10% steps; only background fill changes. Text/icons remain opaque. Menus and dialogs retain legible fills.

App and chat wallpapers are separate scopes. The app image must not appear as a strip inside chat. Opening the IME, multiline composition, or a Snackbar must not shift or recrop the chat image unexpectedly. Cancellation or import/save failure preserves the confirmed configuration.

## Components

| Component | Contract |
| :--- | :--- |
| Header | Clear product/screen name, useful metadata, labeled native icon actions |
| Inbox tabs | Transparent PrimaryTabRow, native indicator, immediate list replacement |
| Platform group | Rounded surface, channel label, name/count, unread state, accessible expand/collapse |
| Conversation row | Two-initial avatar, bold name, single-line preview, aligned time/unread column |
| Unread badge | Hidden at zero, capped visually at `99+`, semantic inverse colors |
| Composer | Native TextField, hidden indicator, large corners, keyboard/focus semantics preserved |
| Send action | Filled icon button, 48dp, secondary/onSecondary pair, native press feedback |
| Search | Single-line OutlinedTextField and horizontally scrollable Material FilterChips |
| Appearance | LazyColumn with stable section keys; persistent settings and visible error feedback |
| Bottom navigation | Inbox, Tasks, Search, Connections; selected indicator follows semantic colors |
| Attachments | Native ModalBottomSheet; limited channels show a truthful handoff explanation |
| Local chat menu | Block/unblock, mute/unmute, confirmed deletion; explicitly local scope |
| File actions | Existing app-owned file only; system Downloads/Save As and read-only sharing |

The Tasks destination introduces future M8 behavior. Demo send feedback is a Snackbar, never confirmation of network delivery. Photo/video/upload illustrations are labeled sample content.

## Theme picker

The offline catalog contains 67 imported presets: 3 Cyberpunk and 64 Bearded, with 12 light and 55 dark palettes. The custom Hop Nhat option remains separately available. See [catalog](docs/design/theme-catalog.json) and [import provenance](docs/design/theme-import.md).

The sheet occupies 85% of its available height, with 16dp horizontal margins. It supports case-insensitive trimmed search, family filters, stable lazy-row keys/content types, and an empty state. Changing query/family returns the list to the top. A 3dp drawn scrollbar has a minimum 24dp thumb.

Rows use 48×40dp swatches with 8dp corners and two 3dp foreground/accent lines. Names allow two lines; family and light/dark metadata remain visible. Swatches show source colors, while runtime Material roles may adjust contrast. License text loads from local assets on IO and renders lazily with loading/error states.

## Motion and feedback

Forward/back navigation uses fade-through: 60ms exit, then 120ms entry after a 60ms delay. Inbox mode changes replace content immediately and retain the native tab indicator. Group expansion/shrink uses 180ms with a 120ms fade. Native ripple, focus, enabled, and disabled states remain intact.

Compose follows system duration scaling. Reduced-motion hardware acceptance, all font scales, and comprehensive TalkBack checks have not been completed.

## Evidence and limits

Earlier Redmi captures cover selected light/dark states, wallpaper fixes, IME, and selected presets. JVM renders support tests but do not certify device smoothness. Prior R8 process-cold starts after the first run were 429–603ms; first starts after installation/update included 1571ms and 2182ms. Warm scroll had 1/511 modern janky frames, while an initial mixed walkthrough had 88/707. These are different workloads and do not establish a zero-lag result.

## Implementation rules

- Keep semantic color pairs, original preset names, local attribution, and lazy loading.
- Preserve native keyboard, sheet, focus, and press feedback.
- Inspect the exact affected wallpaper/IME/theme state before claiming a fix.
- Keep sample/unconnected labels and channel limitations near the relevant content.
- Never distribute personal wallpapers or promote HTML screenshots into runtime evidence.
- Never describe a planned feature, performance target, or open M0 gate as completed.
