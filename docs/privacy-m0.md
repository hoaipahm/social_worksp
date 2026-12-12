# M0 Privacy and Data Boundaries

## Offline demo and live shell

The ordinary app preview stores local preferences, selected/re-encoded wallpapers, and demo or empty live Room rows. Demo and live have separate application data. Demo contains 16 synthetic conversations; live has no fixture dependency and seeds no sample conversations.

The ordinary shell does not implement real account login, message import, or a production notification listener. It does not request contacts/SMS/broad storage access. The manifest disables backup and cleartext traffic. A user chooses images through system UI; the app samples, rotates, removes original metadata, and writes private copies without uploading them.

Room is not SQLCipher-encrypted in M0. Full database encryption belongs to a later milestone. Do not describe current workspace storage as encrypted or put real imported conversations into the preview. No project account, telemetry, ads, or remote-control service is included.

## Isolated M0 Lab

The lab uses `app.hopnhat.m0lab`, independent of demo/live manifests and databases. It experiments with Internet/network state, own notification permission, `specialUse` foreground service, user-selected boot behavior, and notification access. Website camera/microphone access is requested only after an allowed origin asks and the user approves.

The earlier Redmi session recorded a listener connection after the user handled MIUI permissions. No ADB permission-forcing or Android notification dump is part of the collector.

### Notification data

- The allow-list is empty by default. Unselected packages are rejected before reading extras.
- The journal records fixed event names and numeric/boolean structural fields, not titles, message bodies, OTPs, phone numbers, or sender identities.
- A selected notification title exists only in RAM on the protected target-selection screen so the user can choose correctly.
- Reply content is entered by the user, and each handoff requires confirmation. The tool does not choose a recipient or send a test automatically.
- Removing a package from the allow-list stops processing it. Original notifications are not deleted automatically.

### Authentication and sessions

Credentials, API hashes, and verification codes are entered directly on the protected device screen. They do not travel through Intent arguments, saved form state, Git, or reports. Authentication fields disable state persistence/autofill and the screen sets FLAG_SECURE.

The IMAP password remains in RAM for reconnection and its character array is cleared on stop. Managed-memory strings created by libraries or the IME cannot be guaranteed to disappear immediately. Gmail's experiment uses TLS hostname validation and read-only INBOX access; it does not fetch mail sender/subject/body for the journal.

TDLib uses a Keystore-wrapped database key. Its official MTProto transport is accepted under ADR-023; cloud chats are not described as end-to-end encrypted or transport TLS. A missing native library means the probe cannot authenticate, even if Kotlin source compiles.

### Websites

Each platform uses a separate process/data directory on API 28+. No injected code, JS bridge, or DOM scraping. The website owns its session in the lab-private profile. Cookies are not exported; they are used only for the website session and explicitly confirmed same-scope HTTPS downloads. Do not capture logged-in accounts as routine evidence. API 26–27 isolation remains uncertified.

### Reports and stopping

LabJournal accepts a fixed enum and allow-listed number/boolean fields. The collector reads only the lab journal and validates its schema before displaying or saving it. Raw logs, overview images, and native provenance remain in ignored `docs/evidence/local/`.

The service has an explicit stop action. The user may revoke Android notification access, clear lab data, or uninstall the lab. Uninstalling does not remove files previously exported by deliberate user action. A Git publication does not imply that a device service has stopped, that an account was logged out, or that its external credentials were revoked.
