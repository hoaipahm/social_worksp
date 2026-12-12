# Third-Party Notices

## Project license status

GPL-3.0-or-later was proposed in the original design. This snapshot does not introduce a new project-wide license grant. Resolve the repository's own licensing before a public release or reuse that requires permission.

## Included assets and source

| Component | Source / role | License record |
| :--- | :--- | :--- |
| Be Vietnam Pro | Regular/bold font files used by the app and embedded sketches | `licenses/BeVietnamPro-OFL.txt` |
| Cyberpunk palettes | Pinned upstream theme data, adapted to Android semantic roles | `licenses/Cyberpunk-GPL-3.0.txt` and packaged asset copy |
| Bearded palettes | Pinned upstream palette data, original names retained | `licenses/Bearded-GPL-3.0.txt` and packaged asset copy |
| TDLib JsonClient | Local JNI declarations matching the pinned official JSONJava ABI | Native TDLib remains under its upstream Boost Software License 1.0 |
| Gradle wrapper | Build launcher and wrapper JAR | Original generated launcher notices retained |

Cyberpunk's package metadata and checked-in license differ at the pinned revision. The actual GPL-3.0 license text is preserved; this project does not relabel the imported data as MIT-only. Generated palette data retains its SPDX GPL-3.0-only notice.

## Build-time native dependencies

TDLib and OpenSSL are built from the versions/checksums in `scripts/tdlib/sources.json`. Their compiled output is not included in Git. The Docker export copies TDLib's Boost and OpenSSL's Apache-2.0 license texts into the native output, and the lab packages those texts when the output exists. Validate provenance and licensing before distributing native binaries.

## Dependency records

Gradle dependencies are declared in the version catalog and module build files. The lab additionally declares Angus/Jakarta Mail and activation artifacts. This notice is not a completed transitive-license audit; dependency compatibility remains an open release task.

## Original reference material

The original chat canvas HTML and local design sketches are retained as design inputs. They are not runtime proof, platform branding, or permission to redistribute third-party platform logos. Demo attachments are generated synthetic content; the original HTML embeds design-reference resources and must not be treated as a source of real account state.
