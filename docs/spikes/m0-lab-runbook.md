# M0 Lab Runbook

> Resume only when development is explicitly restarted. The lab is a separate experimental APK, not a production connector. See [handover](../handover.md) first.

## Start a valid observation

1. Verify the built APK and native provenance, then install deliberately without deleting demo/original-app data.
2. Open `app.hopnhat.m0lab`, read its scope, and use the service start control. The user handles Android notification permission.
3. Updating or force-stopping the APK can stop the service. After the last update, stop the short smoke session and start a fresh observation. Keep old journal entries separate.
4. The user chooses battery/autostart settings. Tools do not grant permissions, disable the network, enable camera/microphone, or reboot the phone automatically.

## S1 · Background service

Record elapsed realtime, heartbeat interval, battery/charging, network, screen state, and restart counts. Observe at least 24h, preferably 72h. Include unplugged periods for drain and real authenticated connections for delivery. A heartbeat-only charging run proves only that the harness stayed alive.

Track reboot/restart/gaps/network loss/permission changes. The `specialUse` experiment on API 33 does not certify later Android service quotas or every manufacturer's behavior. Persistent notification includes Stop.

## S2–S3 · Notifications

1. Select only test packages; default is none.
2. The user enables Notification access. If sideload restrictions apply, the user handles App info → Allow restricted settings, then returns. No ADB access forcing.
3. Arrange one real test notification from each selected platform, with the original app outside the exact conversation.
4. Record structural flags/counts only. Target titles remain in RAM on a screenshot-protected screen; do not capture that screen with real content.
5. The user selects the exact target, enters a test reply, and confirms. Record HANDED_OFF only; the user verifies actual receipt in the original app.
6. Repeat after the user dismisses the original notification. Do not dismiss it automatically.
7. Record app version, MessagingStyle, shortcut identity, RemoteInput presence, and the actual result. Missing accounts/apps are untested, not passed.

## S4 · Telegram

- Build official arm64 TDLib from the pinned source; validate JNI/ELF/license and APK bytes.
- Obtain a private API ID/hash from [Telegram API development tools](https://my.telegram.org). See the retained [API setup reference](https://core.telegram.org/api/obtaining_api_id).
- Enter credentials and a test account on the protected device screen. Handle PHONE/CODE/PASSWORD/EMAIL states as actually requested. Never use chat, Intent/ADB parameters, or Git for secrets.
- At READY, record the baseline and arrange a new incoming message after at least one hour screen-off. Count only fresh incoming updates since READY; backlog is not the test message.
- Close preserves the protected session; logout requires explicit confirmation because it changes the real Telegram session. Do not automatically create accounts or confirm external pairing.

## S5 · Gmail IDLE

- Use a test account supporting an app password after 2-Step Verification, or design OAuth separately. Retained [Google reference](https://support.google.com/accounts/answer/185833).
- The user enters email/app password directly. Use `imap.gmail.com:993`, TLS hostname validation, INBOX READ_ONLY, and numeric event counts without fetching message content.
- The user switches to mobile data. Observe authenticated IDLE, refresh, network changes, and reconnection across several cycles. Initial refresh interval is nine minutes; Wi-Fi evidence is not mobile evidence.
- The user arranges incoming mail; the tool does not send mail to anyone. Stop closes sockets and clears the password array. Process death requires re-entry.
- AUTH_REQUIRED is not successful authentication. Do not weaken account protections if app-password setup is unavailable.

## S6 · Official websites

Test each platform separately: page load, login without another phone, close/reopen session persistence, system file picker, explicit HTTPS download, and user-approved camera/microphone. No JS bridge, injected script, DOM reading, or automatic website operation.

Profiles/processes are separate on API 28+. API 26–27 is explicitly uncertified and may need external browsing. External navigation needs confirmation; TLS failures are rejected. The spike limits downloads to 50MB and does not implement blob downloads. Do not enable broad file access to bypass a limitation.

Do not screenshot authenticated accounts without explicit permission. A loaded page/QR is not successful one-phone login.

## Collect evidence

```powershell
.\scripts\build.ps1 -Tasks ':spikes:m0:testDebugUnitTest', ':spikes:m0:assembleDebug', ':spikes:m0:lintDebug'
python scripts/check-m0-lab.py
python scripts/collect-m0-report.py DEVICE_SERIAL
```

The collector reads only the lab's `files/m0-events.jsonl`, validates the numeric schema, and saves to ignored `docs/evidence/local/m0-lab/`. It never dumps original-app notifications. Update the experiment matrix from actual evidence, distinguishing observed, blocked, and untested cases.
