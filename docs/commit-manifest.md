# File-by-File Commit Manifest

This paused snapshot contains **156 files across 157 file-level commits** after the existing remote initial commit. Each new commit stages exactly one file; no bulk import, squash, amend, rebase, or empty commit is used.

The table records each exact subject and responsibility. Commit bodies identify the path and purpose. Intermediate file-import commits need not build; validation applies to the complete tree. Use `git log --reverse --name-only origin/main..HEAD` to inspect the actual mapping.

| # | File | Commit subject | Responsibility |
| ---: | :--- | :--- | :--- |
| 1 | `.gitattributes` | `chore(git): define portable text and binary attributes` | Normalize source line endings and preserve binary assets. |
| 2 | `.github/workflows/android.yml` | `ci(android): validate variants and upload prototype APKs` | Define source checks, tests, builds, lint, live isolation, and artifact upload. |
| 3 | `.gitignore` | `chore(git): exclude private tooling and generated artifacts` | Keep SDKs, caches, local evidence, credentials, and signing files outside Git. |
| 4 | `.impeccable/design.json` | `docs(tokens): preserve machine-readable design semantics` | Keep palette/component data and translate design annotations into English. |
| 5 | `.impeccable/direction-options.json` | `docs(direction): preserve evaluated design alternatives` | Record selected and declined directions with their risks and retained principles. |
| 6 | `.impeccable/direction-reasoning.md` | `docs(direction): explain the selected conversation rhythm` | Preserve reference lineage, selection rationale, and evidence limits. |
| 7 | `.impeccable/mocks/decision/editorial.html` | `docs(sketches): preserve the editorial design option` | Keep the editorial English first-viewport composition as illustrative design input. |
| 8 | `.impeccable/mocks/decision/ink.html` | `docs(sketches): preserve the ink design option` | Keep the ink English first-viewport composition as illustrative design input. |
| 9 | `.impeccable/mocks/decision/rhythm.html` | `docs(sketches): preserve the rhythm design option` | Keep the rhythm English first-viewport composition as illustrative design input. |
| 10 | `.impeccable/proposed-tokens.md` | `docs(tokens): preserve the original visual proposal` | Document initial palette, typography, spacing, and later accepted changes. |
| 11 | `.impeccable/quality-bar.md` | `docs(quality): define prototype visual acceptance` | Record exact-state checks, theme coverage, performance phases, and hardware limits. |
| 12 | `.impeccable/surfaces/n-kotlin-app-hopnhat-shell-inboxscreen-kt-d58bec50.md` | `docs(inbox-design): bind the direction to Compose sources` | Associate the conversation layout contract with the actual inbox/chat/theme files. |
| 13 | `.impeccable/surfaces/workspace.md` | `docs(surface): define the Android workspace direction` | Preserve the selected visual contract and prototype evidence boundary. |
| 14 | `CONTRIBUTING.md` | `docs(contributing): define source and commit standards` | Document language, privacy, validation, and one-file archival commit requirements. |
| 15 | `DESIGN.md` | `docs(design): document the Conversation Rhythm system` | Preserve semantic tokens, typography, components, motion, and evidence boundaries. |
| 16 | `Markdown.md` | `docs(architecture): map planned flows with Mermaid` | Explain connection tiers, data flow, storage, security, and milestone boundaries. |
| 17 | `PRODUCT.md` | `docs(product): define the personal messaging workspace` | Preserve the product audience, priorities, constraints, and incomplete M0 scope. |
| 18 | `README.md` | `docs(readme): introduce the paused Android workspace` | Provide an English landing page with capabilities, setup, navigation, and honest limits. |
| 19 | `app/build.gradle.kts` | `build(app): configure isolated variants and R8 profiling` | Wire demo/live, safe/full, tests, benchmark, and local debug signing. |
| 20 | `app/proguard-rules.pro` | `build(r8): preserve required prototype runtime metadata` | Record the app-specific shrinker configuration for optimized variants. |
| 21 | `app/src/benchmark/AndroidManifest.xml` | `build(benchmark): enable profiling for optimized demo builds` | Declare the benchmark variant manifest and its explicit Android scope. |
| 22 | `app/src/demo/AndroidManifest.xml` | `build(demo): label the sample application distinctly` | Declare the demo variant manifest and its explicit Android scope. |
| 23 | `app/src/demo/assets/attachments/hopnhat-sample.jpg` | `test(attachments): add the generated JPG sample` | Provide one synthetic JPG fixture for offline demo export/share acceptance. |
| 24 | `app/src/demo/assets/attachments/hopnhat-sample.mp4` | `test(attachments): add the generated MP4 sample` | Provide one synthetic MP4 fixture for offline demo export/share acceptance. |
| 25 | `app/src/demo/assets/attachments/hopnhat-sample.pdf` | `test(attachments): add the generated PDF sample` | Provide one synthetic PDF fixture for offline demo export/share acceptance. |
| 26 | `app/src/demo/assets/attachments/hopnhat-sample.wav` | `test(attachments): add the generated WAV sample` | Provide one synthetic WAV fixture for offline demo export/share acceptance. |
| 27 | `app/src/demo/kotlin/app/hopnhat/FlavorInitializer.kt` | `feat(demo): seed isolated sample conversations and files` | Initialize only the demo database/assets with synthetic content. |
| 28 | `app/src/demo/res/values/strings.xml` | `feat(i18n): add English demo resources` | Define English labels and accessible text for the demo interface. |
| 29 | `app/src/live/kotlin/app/hopnhat/FlavorInitializer.kt` | `feat(live): initialize the workspace without sample data` | Keep live startup free of demo fixture imports and seeding. |
| 30 | `app/src/main/AndroidManifest.xml` | `build(app): declare the private workspace activity and provider` | Declare the app variant manifest and its explicit Android scope. |
| 31 | `app/src/main/kotlin/app/hopnhat/HopNhatApplication.kt` | `feat(app): initialize the application dependency graph` | Own application startup and flavor-specific initialization. |
| 32 | `app/src/main/kotlin/app/hopnhat/MainActivity.kt` | `feat(app): host the Compose workspace activity` | Connect activity lifecycle, locale, and application UI. |
| 33 | `app/src/main/res/drawable/ic_launcher.xml` | `feat(app): draw the fallback conversation launcher icon` | Provide the app Android resource: ic launcher. |
| 34 | `app/src/main/res/drawable/ic_launcher_foreground.xml` | `feat(app): draw the interlocking conversation launcher mark` | Provide the app Android resource: ic launcher foreground. |
| 35 | `app/src/main/res/drawable/ic_launcher_monochrome.xml` | `feat(app): draw the monochrome conversation launcher mark` | Provide the app Android resource: ic launcher monochrome. |
| 36 | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | `feat(app): add the adaptive launcher layer configuration` | Provide the app Android resource: ic launcher. |
| 37 | `app/src/main/res/mipmap-anydpi-v33/ic_launcher.xml` | `feat(app): enable themed monochrome launcher icons` | Provide the app Android resource: ic launcher. |
| 38 | `app/src/main/res/values/colors.xml` | `feat(app): define launcher and platform resource colors` | Provide the app Android resource: colors. |
| 39 | `app/src/main/res/values/strings.xml` | `feat(i18n): add English app resources` | Define English labels and accessible text for the app interface. |
| 40 | `app/src/main/res/values/styles.xml` | `feat(app): define native activity window styling` | Provide the app Android resource: styles. |
| 41 | `app/src/main/res/xml/attachment_paths.xml` | `feat(app): limit shared attachment provider paths` | Provide the app Android resource: attachment paths. |
| 42 | `app/src/main/res/xml/locales_config.xml` | `feat(app): declare English and Vietnamese app locales` | Provide the app Android resource: locales config. |
| 43 | `app/src/main/res/xml/network_security_config.xml` | `feat(app): reject cleartext application connections` | Provide the app Android resource: network security config. |
| 44 | `app/src/testDemo/kotlin/app/hopnhat/AttachmentFilesTest.kt` | `test(files): cover scoped attachment export and failure cleanup` | Verify allowed files, Save As, Downloads integrity, cleanup, and platform sharing constraints. |
| 45 | `app/src/testDemo/kotlin/app/hopnhat/ChatStorageTest.kt` | `test(storage): cover migration and persistent local chat actions` | Verify schema migration, local state, and no reseeding after delete-all. |
| 46 | `app/src/testDemo/kotlin/app/hopnhat/ThemePaletteTest.kt` | `test(themes): check catalog completeness and palette contrast` | Validate every imported preset identity and semantic color pairs. |
| 47 | `app/src/testDemo/kotlin/app/hopnhat/WorkspaceUiTest.kt` | `test(ui): cover workspace navigation and appearance state` | Exercise prototype screens and persistence through Compose/Robolectric. |
| 48 | `build.gradle.kts` | `build(root): declare shared Gradle plugin aliases` | Establish the root Android and Kotlin build plugin configuration. |
| 49 | `core/database/build.gradle.kts` | `build(database): configure Room generation and schemas` | Wire the Android storage adapter and versioned Room schema export. |
| 50 | `core/database/schemas/app.hopnhat.database.WorkspaceDatabase/1.json` | `docs(room): preserve exported database schema 1` | Retain Room schema 1 for migration review and reproducibility. |
| 51 | `core/database/schemas/app.hopnhat.database.WorkspaceDatabase/2.json` | `docs(room): preserve exported database schema 2` | Retain Room schema 2 for migration review and reproducibility. |
| 52 | `core/database/src/main/kotlin/app/hopnhat/database/WorkspaceDatabase.kt` | `feat(storage): persist local chat state with schema migration` | Define Room entities/DAO and safe migration for local conversation state. |
| 53 | `core/model/build.gradle.kts` | `build(model): configure Android-independent Kotlin types` | Keep common models independent of Android and enable JVM tests. |
| 54 | `core/model/src/main/kotlin/app/hopnhat/model/ImportedThemePresets.kt` | `feat(themes): add all pinned imported palette definitions` | Provide the generated offline catalog with original names and provenance. |
| 55 | `core/model/src/main/kotlin/app/hopnhat/model/Models.kt` | `feat(model): define platform and conversation value types` | Share Android-independent workspace and message state. |
| 56 | `core/model/src/main/kotlin/app/hopnhat/model/ThemePreset.kt` | `feat(themes): model stable palette identity and source metadata` | Describe preset colors, family, mode, and stable identifiers. |
| 57 | `core/model/src/test/kotlin/app/hopnhat/model/ModelsTest.kt` | `test(model): verify normalization and shared model behavior` | Test Android-independent model invariants and search normalization. |
| 58 | `core/ui/build.gradle.kts` | `build(ui): configure Compose and image adapters` | Declare dependencies for theming, preferences, wallpaper, and file actions. |
| 59 | `core/ui/src/main/assets/theme-licenses/Bearded-GPL-3.0.txt` | `docs(licenses): package the Bearded GPL notice` | Bundle in-app attribution and the original Bearded license text. |
| 60 | `core/ui/src/main/assets/theme-licenses/Cyberpunk-GPL-3.0.txt` | `docs(licenses): package the Cyberpunk GPL notice` | Bundle in-app attribution and the original Cyberpunk license text. |
| 61 | `core/ui/src/main/kotlin/app/hopnhat/ui/AppIcons.kt` | `feat(icons): define native vector conversation controls` | Provide reusable Compose glyphs without platform brand logos. |
| 62 | `core/ui/src/main/kotlin/app/hopnhat/ui/AppearanceStore.kt` | `feat(appearance): persist local theme and transparency settings` | Read and save appearance choices independently from Compose screen state. |
| 63 | `core/ui/src/main/kotlin/app/hopnhat/ui/AttachmentFiles.kt` | `feat(files): export and share scoped local attachments` | Validate file scope, manage downloads/Save As, and grant read-only share URIs. |
| 64 | `core/ui/src/main/kotlin/app/hopnhat/ui/HopNhatTheme.kt` | `feat(theme): apply typography and semantic app colors` | Map persistent choices to the Compose Material theme. |
| 65 | `core/ui/src/main/kotlin/app/hopnhat/ui/PresetColorScheme.kt` | `feat(themes): adapt palettes to legible Material roles` | Generate semantic foreground/background pairs with contrast adjustment. |
| 66 | `core/ui/src/main/kotlin/app/hopnhat/ui/WallpaperImporter.kt` | `feat(wallpaper): import bounded metadata-free private images` | Validate, sample, rotate, re-encode, and store user-selected wallpapers on IO. |
| 67 | `core/ui/src/main/res/font/be_vietnam_pro_bold.ttf` | `chore(fonts): include licensed Be Vietnam Pro bold` | Bundle the unchanged upstream bold font used by Compose and design sketches. |
| 68 | `core/ui/src/main/res/font/be_vietnam_pro_regular.ttf` | `chore(fonts): include licensed Be Vietnam Pro regular` | Bundle the unchanged upstream regular font used by Compose and design sketches. |
| 69 | `docs/adr/022-appearance-and-performance.md` | `docs(adr): preserve M0 appearance and performance decisions` | Explain accepted personalization, modular scope, and unproven performance budgets. |
| 70 | `docs/adr/023-telegram-transport-clarification.md` | `docs(adr): clarify official MTProto and TLS requirements` | Preserve the accepted Telegram transport distinction without claiming completed S4. |
| 71 | `docs/commit-manifest.md` | `docs(history): index every file-level snapshot commit` | List each published file with its exact commit subject and responsibility. |
| 72 | `docs/design/chat-controls.md` | `docs(chat): specify local actions and file export flows` | Preserve sketches and constraints for transparency, menus, downloads, and sharing. |
| 73 | `docs/design/m0-appearance.md` | `docs(appearance): specify persistent personalization states` | Document theme, wallpaper, transparency, cancellation, and failure behavior. |
| 74 | `docs/design/m0-lab.md` | `docs(lab-design): sketch the isolated experiment interface` | Record S1-S6 controls, protected states, and metadata-only boundaries. |
| 75 | `docs/design/theme-catalog.json` | `docs(themes): preserve all 67 sourced palette identities` | Keep original names, stable IDs, light/dark identity, and pinned provenance. |
| 76 | `docs/design/theme-import.md` | `docs(themes): explain offline palette adaptation` | Document pinned sources, semantic conversion, licenses, and limited performance evidence. |
| 77 | `docs/development.md` | `docs(setup): explain reproducible builds and validation` | Document prerequisites, variants, native build, artifacts, and device boundaries. |
| 78 | `docs/handover.md` | `docs(handover): record the project pause checkpoint` | Explain the native linking blocker and ordered evidence-based resume procedure. |
| 79 | `docs/m0-status.md` | `docs(status): distinguish implemented M0 from open gates` | Preserve prior observations and incomplete connector, performance, and device acceptance. |
| 80 | `docs/privacy-m0.md` | `docs(privacy): define shell and lab data boundaries` | Explain actual permissions, numeric journals, protected auth, and local data limitations. |
| 81 | `docs/publication-workflow.md` | `docs(publishing): explain the file-by-file snapshot process` | Describe remote-history preservation, review, individual commits, and push verification. |
| 82 | `docs/reference/chat-mockup.html` | `docs(reference): preserve the original chat canvas` | Archive the original visual input under an English path without treating it as evidence. |
| 83 | `docs/reference/connector-contract.md` | `docs(connectors): preserve the planned event contract` | Describe shared lifecycle, capability, operation, handoff, and health interfaces. |
| 84 | `docs/reference/schema.sql` | `docs(schema): preserve the planned workspace data model` | Retain the full reference SQL with English comments, separate from actual M0 schemas. |
| 85 | `docs/resume-2026-12-12.md` | `docs(recovery): preserve the archived request checkpoint` | Record transparency, local chat actions, file export, tests, and remaining limits. |
| 86 | `docs/spikes/README.md` | `docs(spikes): track S1-S6 evidence and missing acceptance` | List each experiment's observed state and the evidence still required. |
| 87 | `docs/spikes/m0-lab-runbook.md` | `docs(lab): define user-operated device experiments` | Document deliberate permissions, private authentication, real samples, and collection. |
| 88 | `docs/system-design.md` | `docs(spec): preserve the complete target architecture` | Record product invariants, contracts, data, utilities, roadmap, and risks in English. |
| 89 | `docs/third-party-notices.md` | `docs(licenses): inventory included assets and native inputs` | Record third-party provenance and the unresolved project-wide license decision. |
| 90 | `docs/verification.md` | `docs(verification): record publication checks and limits` | Separate current static/build checks from prior device observations and open gates. |
| 91 | `feature/shell/build.gradle.kts` | `build(shell): wire Compose screens and local adapters` | Declare feature dependencies without importing connectors or demo fixtures. |
| 92 | `feature/shell/src/main/kotlin/app/hopnhat/shell/AppearanceScreen.kt` | `feat(appearance): render persistent personalization controls` | Expose lazy theme, language, wallpaper, and transparency settings. |
| 93 | `feature/shell/src/main/kotlin/app/hopnhat/shell/ChatScreen.kt` | `feat(chat): render local chat actions and attachment controls` | Provide demo message UI, local menu, composer, file actions, and wallpaper scope. |
| 94 | `feature/shell/src/main/kotlin/app/hopnhat/shell/ConnectionsScreen.kt` | `feat(connections): show truthful unconnected prototype status` | Explain channel limitations and expose relevant system settings routes. |
| 95 | `feature/shell/src/main/kotlin/app/hopnhat/shell/HopNhatApp.kt` | `feat(navigation): wire workspace destinations and transitions` | Host bottom navigation, chat routes, appearance, and prototype feedback. |
| 96 | `feature/shell/src/main/kotlin/app/hopnhat/shell/InboxScreen.kt` | `feat(inbox): render grouped and chronological conversations` | Display collapsible lazy groups, unread metadata, and the timeline view. |
| 97 | `feature/shell/src/main/kotlin/app/hopnhat/shell/SearchScreen.kt` | `feat(search): render filtered local conversation results` | Show query input, platform filters, and accessible result navigation. |
| 98 | `feature/shell/src/main/kotlin/app/hopnhat/shell/ShellViewModel.kt` | `feat(shell): coordinate local workspace state and actions` | Observe Room/preferences and dispatch scoped UI actions without connectors. |
| 99 | `feature/shell/src/main/kotlin/app/hopnhat/shell/ThemePicker.kt` | `feat(themes): add searchable lazy preset selection` | Provide family filters, stable rows, scroll indication, and local license reading. |
| 100 | `feature/shell/src/main/res/values-vi/strings.xml` | `feat(i18n): add Vietnamese shell resources` | Define Vietnamese labels and accessible text for the shell interface. |
| 101 | `feature/shell/src/main/res/values/strings.xml` | `feat(i18n): add English shell resources` | Define English labels and accessible text for the shell interface. |
| 102 | `gradle.properties` | `build(gradle): configure bounded JVM and Android defaults` | Set encoding, worker limits, caching, AndroidX, and Kotlin conventions. |
| 103 | `gradle/libs.versions.toml` | `build(deps): pin the Android and Kotlin dependency catalog` | Record reproducible plugin and library versions used by this snapshot. |
| 104 | `gradle/wrapper/gradle-wrapper.jar` | `build(wrapper): add the Gradle bootstrap runtime` | Include the wrapper binary needed to bootstrap the pinned Gradle distribution. |
| 105 | `gradle/wrapper/gradle-wrapper.properties` | `build(wrapper): pin the Gradle distribution checksum` | Select and verify the reproducible Gradle download. |
| 106 | `gradlew` | `build(wrapper): add the Unix Gradle launcher` | Provide the portable Unix entry point used by clean builds and CI. |
| 107 | `gradlew.bat` | `build(wrapper): add the Windows Gradle launcher` | Provide the Windows wrapper entry point without requiring global Gradle. |
| 108 | `licenses/BeVietnamPro-OFL.txt` | `docs(licenses): preserve the Be Vietnam Pro OFL notice` | Retain the upstream font attribution and redistribution terms. |
| 109 | `licenses/Bearded-GPL-3.0.txt` | `docs(licenses): preserve the Bearded GPL notice` | Retain source-level attribution and the original Bearded license text. |
| 110 | `licenses/Cyberpunk-GPL-3.0.txt` | `docs(licenses): preserve the Cyberpunk GPL notice` | Retain source-level attribution and the original Cyberpunk license text. |
| 111 | `scripts/bootstrap-android.py` | `build(tooling): provision isolated verified Android tools` | Download and verify local build tools without replacing global installations. |
| 112 | `scripts/build.ps1` | `build(windows): wrap Gradle with project-local caches` | Provide consistent Windows task execution and propagate Gradle failure. |
| 113 | `scripts/capture-app-profile.py` | `chore(profiling): capture app-scoped performance evidence` | Provide local prototype profiling without querying unrelated personal data. |
| 114 | `scripts/check-live-apk.py` | `test(live): reject packaged sample content and fixtures` | Inspect built DEX/assets for prohibited demo markers. |
| 115 | `scripts/check-m0-lab.py` | `test(lab): validate resources and numeric journal fields` | Enforce lab translations, manifest boundaries, and allow-listed metadata schemas. |
| 116 | `scripts/check-project.py` | `test(boundaries): validate resources and flavor isolation` | Check localization parity, architecture imports, manifests, and sample boundaries. |
| 117 | `scripts/check-tdlib-artifact.py` | `test(native): verify TDLib ELF and packaged provenance` | Check architecture/JNI/licenses and compare native bytes in the built APK. |
| 118 | `scripts/collect-m0-report.py` | `feat(lab-report): collect validated numeric device evidence` | Read only the lab journal and summarize observations without notification content. |
| 119 | `scripts/design-sketches.py` | `chore(sketches): generate English Android design options` | Generate illustrative first-viewport compositions with licensed embedded fonts. |
| 120 | `scripts/device-ui.py` | `chore(device): exercise scoped prototype UI states` | Support deliberate local UI inspection and captures in the allowed app scope. |
| 121 | `scripts/fetch-fonts.py` | `build(fonts): fetch licensed Be Vietnam Pro inputs` | Download unchanged regular/bold fonts and their upstream license. |
| 122 | `scripts/generate-demo-attachments.py` | `test(media): generate synthetic demo attachment inputs` | Create small original JPG/WAV/MP4/PDF fixtures without personal content. |
| 123 | `scripts/import-theme-catalog.py` | `build(themes): generate pinned offline palette data` | Import source palettes without executing editor extensions. |
| 124 | `scripts/inspect-toolchain.py` | `build(metadata): inspect official dependency repositories` | Collect upstream toolchain metadata without modifying global tools. |
| 125 | `scripts/m0-lab-device.py` | `chore(lab-device): guard overview-only device controls` | Avoid login/notification capture while exercising allowed native lab controls. |
| 126 | `scripts/measure-performance.ps1` | `chore(metrics): measure startup frames and app memory` | Collect app-scoped Activity/frame/PSS observations with explicit limits. |
| 127 | `scripts/profile-theme-flow.py` | `chore(themes): profile first-use appearance phases` | Separate picker, theme, navigation, and scroll measurements. |
| 128 | `scripts/tdlib/Dockerfile` | `build(tdlib): compile pinned Android JNI sources` | Build official arm64 JSONJava with verified OpenSSL and exported licenses. |
| 129 | `scripts/tdlib/sources.json` | `build(tdlib): lock native source revisions and checksums` | Record TDLib/OpenSSL/NDK versions, minimum API, ABI, and experiment scope. |
| 130 | `settings.gradle.kts` | `build(settings): register repositories and project modules` | Resolve dependencies centrally and include the shell and isolated M0 lab. |
| 131 | `spikes/m0/build.gradle.kts` | `build(lab): isolate feasibility probes and native inputs` | Configure the separate lab package, mail dependency, tests, and optional JNI files. |
| 132 | `spikes/m0/src/main/AndroidManifest.xml` | `build(lab): declare isolated probe permissions and components` | Declare the lab variant manifest and its explicit Android scope. |
| 133 | `spikes/m0/src/main/java/org/drinkless/tdlib/JsonClient.java` | `feat(lab-jni): declare the pinned TDLib JSONJava native ABI` | Provide local JNI declarations with explicit native loading by the probe. |
| 134 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/ImapActivity.kt` | `feat(lab-mail): protect user-operated Gmail probe setup` | Collect credentials on-device and expose explicit start/stop controls. |
| 135 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/ImapProbe.kt` | `feat(lab-mail): observe authenticated read-only IMAP IDLE` | Probe validated TLS, IDLE refresh, reconnects, and numeric counters. |
| 136 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/LabActivity.kt` | `feat(lab): expose experiment status and stop controls` | Provide the native overview and explicit routes to S1-S6 probes. |
| 137 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/LabApplication.kt` | `feat(lab): initialize isolated lab runtime state` | Own lab process setup without importing production/demo storage. |
| 138 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/LabJournal.kt` | `feat(lab-journal): restrict evidence to fixed numeric events` | Record allow-listed experiment metadata without free-text content. |
| 139 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/LabPolicy.kt` | `feat(lab-policy): constrain selected packages and web origins` | Centralize allow-list and platform scope decisions for probes. |
| 140 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/LabViews.kt` | `feat(lab-ui): define protected native probe controls` | Share lab view helpers, auth-field behavior, and readable action layouts. |
| 141 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/NotificationProbeActivity.kt` | `feat(lab-notifications): confirm selected notification reply handoffs` | Let the user choose test targets/content and confirm each external reply. |
| 142 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/PlatformWebActivity.kt` | `feat(lab-web): isolate user-operated official website probes` | Restrict origin/profile access and require deliberate file/media permissions. |
| 143 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/ProbeNotificationListener.kt` | `feat(lab-notifications): inspect only selected notification structure` | Reject unselected packages early and record structural counters only. |
| 144 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/SoakService.kt` | `feat(lab-service): observe background heartbeat and network state` | Run the stoppable foreground harness with measured uptime/battery/screen metadata. |
| 145 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/TelegramActivity.kt` | `feat(lab-telegram): protect private TDLib authentication input` | Expose actual authorization states without putting secrets in saved state or logs. |
| 146 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/TelegramProbe.kt` | `feat(lab-telegram): drive official JSONJava authorization states` | Load JNI deliberately, handle auth, and count fresh incoming updates. |
| 147 | `spikes/m0/src/main/kotlin/app/hopnhat/m0lab/WrappedDatabaseKey.kt` | `feat(lab-security): wrap the TDLib database key with Keystore` | Keep the experiment database key outside plaintext persisted configuration. |
| 148 | `spikes/m0/src/main/res/drawable/ic_lab.xml` | `feat(lab): draw the separate feasibility lab launcher mark` | Provide the lab Android resource: ic lab. |
| 149 | `spikes/m0/src/main/res/drawable/ic_lab_notification.xml` | `feat(lab): draw the lab service notification icon` | Provide the lab Android resource: ic lab notification. |
| 150 | `spikes/m0/src/main/res/values-vi/strings.xml` | `feat(i18n): add Vietnamese lab resources` | Define Vietnamese labels and accessible text for the lab interface. |
| 151 | `spikes/m0/src/main/res/values/strings.xml` | `feat(i18n): add English lab resources` | Define English labels and accessible text for the lab interface. |
| 152 | `spikes/m0/src/main/res/values/styles.xml` | `feat(lab): define native activity window styling` | Provide the lab Android resource: styles. |
| 153 | `spikes/m0/src/main/res/xml/no_data_extraction.xml` | `feat(lab): exclude lab data from cloud and device backup` | Provide the lab Android resource: no data extraction. |
| 154 | `spikes/m0/src/test/kotlin/app/hopnhat/m0lab/LabSafetyTest.kt` | `test(lab): cover auth parser and metadata safety boundaries` | Verify journal restrictions, allow-list handoff, parser behavior, and Telegram state helpers. |
| 155 | `testing/build.gradle.kts` | `build(testing): isolate synthetic demo fixture data` | Keep sample content in a module consumed only by demo wiring. |
| 156 | `testing/src/main/kotlin/app/hopnhat/testing/DemoFixtures.kt` | `feat(demo): define labeled synthetic workspace content` | Seed the isolated offline demo with sample conversations and messages. |

## Additional binary-integrity correction

An additional single-file commit, `fix(git): preserve demo media as binary inputs`, extends `.gitattributes` for JPG/JPEG/MP4/WAV/PDF. The first staged PDF exposed legal format whitespace being interpreted as text. Preserve its bytes and offsets rather than editing the generated PDF. Existing commits were retained unchanged.
