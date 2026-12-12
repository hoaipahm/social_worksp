# Publication Verification

> **Checkpoint: 12 December 2026.** Development is paused. These checks validate the archived source snapshot; they do not complete M0 or authenticate any account.

## Local build and tests

The Gradle verification completed successfully in **1 minute 59 seconds**: 432 actionable tasks, 22 executed and 410 up to date. Gradle reused valid local outputs where applicable. Android/Kotlin/Java sources, build configuration, resources, schemas, and binary inputs in the publication were byte-compared against the checked source; no runtime-source differences were found.

| Check | Result | Scope |
| :--- | :--- | :--- |
| Model JVM tests | 3 passed | Android-independent model behavior |
| App JVM tests | 17 passed, 1 skipped | Compose/Robolectric, storage/migration, palettes, file actions |
| Lab JVM tests | 14 passed | Probe state, notification/journal/credential boundaries |
| Demo debug build | Passed | Saved offline prototype |
| Live debug build | Passed | Empty live shell; no production connector |
| Demo benchmark R8 build | Passed | Optimized profileable demo, not a production release |
| Lab debug build | Passed | JNI output absent; compilation does not prove native availability |
| Demo lint | 0 errors, 8 warnings | Existing warnings retained |
| Live lint | 0 errors, 9 warnings | Existing warnings retained |
| Lab lint | 0 errors, 25 warnings | Existing warnings retained |
| Live APK inspection | Passed; 9 DEX files | No prohibited sample markers or fixture assets |

The skipped test is the known Android FileProvider/JVM Windows path-separator case. Earlier real-device sharing was recorded separately. No dependency upgrade or unrelated warning cleanup is included in this publication.

## Static and documentation review

- Project validator passed: 124 matching shell strings, source/architecture isolation, and manifest checks.
- Lab validator passed: 93 matching strings and isolated probe boundaries.
- JSON, XML, and Python sources were parsed. The publication contains 6 JSON files, 24 XML files, and 15 Python scripts.
- Markdown local-file links, English information records, code comments, inventory coverage, and whitespace were reviewed.
- All 147 original project files are represented, including the canonical `README.md` and relocated `docs/reference/chat-mockup.html`.
- The publication adds nine English documentation/reference files: 156 files across 157 file-level commits after the existing remote initial commit. One additional `.gitattributes` correction explicitly preserves demo media as binary; the PDF's format whitespace and offsets remain unchanged.
- Pattern scanning found no private keys, common service tokens, literal credential assignments, personal mailbox addresses, or machine-specific user paths in the candidate text. This is a bounded source scan, not a guarantee about every possible secret representation.
- Tool caches, SDKs, signing material, machine-specific properties, compiled outputs, and raw device evidence are excluded. Synthetic demo media, licensed fonts, and the Gradle wrapper are intentional source inputs.

## Commands

```powershell
python scripts/check-project.py
python scripts/check-m0-lab.py
python scripts/check-live-apk.py app/build/outputs/apk/liveSafe/debug/app-live-safe-debug.apk

.\gradlew.bat :core:model:test :app:testDemoSafeDebugUnitTest `
  :app:assembleDemoSafeDebug :app:assembleLiveSafeDebug `
  :app:assembleDemoSafeBenchmark :app:lintDemoSafeDebug `
  :app:lintLiveSafeDebug :spikes:m0:testDebugUnitTest `
  :spikes:m0:assembleDebug :spikes:m0:lintDebug `
  --console plain --max-workers=2

git diff --check
```

Windows validation used the project's isolated Gradle/Android user homes. See the development guide to configure them on another machine.

## History and remote delivery

The publication branch starts at the existing remote initial commit rather than rewriting either history. Each new commit uses explicit single-path staging and an English Conventional Commit subject. Before push, the history is audited for one path per commit, the expected inventory, and a clean worktree. After push, compare the remote branch SHA with local HEAD and verify the delivered tree from a fresh clone.

These final delivery checks are operational results reported with the task completion. The process document does not itself imply that a push or hosted CI run succeeded.

## Not re-certified

- No new phone interaction, permission grant, account login, notification reply, or message send.
- No native TDLib artifact or on-device JNI acceptance.
- No authenticated Gmail IDLE/mobile-network acceptance.
- No completed S1–S6, 24–72-hour soak, full web login/files/media, or production notification engine.
- No all-device, full accessibility, first-use performance, or zero-lag certification.
- A GitHub Actions definition is included; hosted execution must be checked separately after publication.

Earlier Redmi measurements and screenshots remain prior local evidence. See the M0 status and handover for their limits.
