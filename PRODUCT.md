# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

Kotlin, Jetpack Compose, Material 3, Navigation Compose, and Room. Local first. The system design is the requirements reference; Markdown.md contains supporting diagrams.

## Users

Individuals in Vietnam using one Android phone. Reading and replying to conversations quickly is the primary task. Tasks and bills belong in a separate destination.

## Product Purpose

Bring messaging connection paths into one personal mobile workspace, communicate each channel's limits, and turn messages into useful actions when requested.

## Positioning

One phone, no project backend. Planned direct Telegram/Email access; notification and official-web paths for Zalo, WhatsApp, and Messenger. Capabilities and missing-message windows must remain visible.

## Operating Context

Android API 26+; the primary test phone runs Android 13. Frequent conversations, cross-platform switching, and accent-insensitive Vietnamese search. Development is paused at an incomplete M0 preview.

## Capabilities and Constraints

- English, Vietnamese, and system language; light, dark, and system appearance.
- Independent app/chat wallpapers and persistent panel/bubble transparency.
- All 67 requested Cyberpunk/Bearded palette names, kept intact. Searchable, filtered, lazy selection with global semantic colors and local licenses.
- Bottom navigation: Inbox, Tasks, Search, Connections. Websites open from relevant conversations or connection entries.
- No website DOM access, JavaScript injection, or automatic identity merging based only on display names.
- Demo/live isolation and visible sample labels. No fabricated connection or performance statistics.
- No SQLCipher or production connector in M0. Demo startup/frame/RAM observations do not certify connector performance.
- Incoming real messages must eventually produce Android notifications, respecting permissions, channels, Do Not Disturb, and OS limits.
- Remote conversation/profile edits require connector capability, current permission, and remote confirmation. Local edits must never imply remote success.
- Device interaction and permission/account setup are explicit user operations; build scripts do not grant permissions or sign in.

## Brand Commitments

Hop Nhat, Be Vietnam Pro, warm cream surfaces, ink typography, and terracotta accents. Use text channel labels rather than third-party platform logos. Preserve native Android interaction feedback.

## Evidence on Hand

Android source, the original HTML reference, design sketches, earlier Robolectric renders, and earlier Redmi captures. Raw device evidence remains local and ignored. Dark-mode contrast, unread placement, IME layout, and wallpaper fixes require inspection in the exact affected state.

## Product Principles

- Prioritize content, unread signals, and fast reading/replying.
- Describe actual capability, privacy boundaries, and verification scope.
- Suggest tasks before creating them; require acceptance unless an explicit user rule applies.
- Preserve legibility and responsive interaction during personalization.

## Accessibility & Inclusion

Target 48dp touch areas, system font scaling, TalkBack, two languages, and 4.5:1 normal-text contrast. Follow system animation settings while retaining visible press feedback. Hardware acceptance remains incomplete.
