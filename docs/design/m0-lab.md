# M0 Lab Design

A separate experimental APK, `app.hopnhat.m0lab`, covers S1–S6 without replacing the offline demo or live database. This is a feasibility harness, not a production inbox connector.

```text
Hop Nhat · M0 Lab
  Data boundary / Stop all experiments
  S1     Start service / Stop
         Uptime, network, battery, heartbeat, restarts
         Under 24h: observing, never automatically passed
  S2–S3  Select allowed apps / Open notification access
         Default none; structural numeric metadata only
         Select test target / Enter reply / Confirm handoff
  S4     Own Telegram API → phone → code → optional 2FA
         Protected auth screen; no raw response log
  S5     Gmail address + app password / Start IDLE / Stop
         Validated TLS, read-only INBOX, event/cycle counters
  S6     Zalo / WhatsApp / Messenger / Facebook
         Official origin, separate profile, no DOM inspection
  Export filtered journal / Clear journal
```

English/Vietnamese resources, scrollable content, and minimum 48dp action targets. Permission controls open Android settings; the user confirms there. Notification titles remain only in protected RAM target selection, never export. Each reply needs target/content confirmation; HANDED_OFF does not mean delivered/read, and original notifications remain intact.

Credentials never enter Intents, saved state, journals, or Git. API 28+ uses separate web processes/data directories; API 26–27 isolation remains uncertified. S1 tests specialUse without evading service policy through dataSync/type switching. A gate requires real measured evidence, not a button that marks everything passed.
