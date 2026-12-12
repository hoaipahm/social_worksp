# Publication Workflow

## Objective

Preserve the paused Android project in `https://github.com/hoaipahm/social_worksp.git` with professional English documentation and one file per new commit. More commits represent real file-level work; empty commits or artificial repetition are not used.

## Procedure

1. **Inspect the source.** Read project requirements, manifests, build files, privacy notes, test configuration, and the latest archived-session checkpoint.
2. **Inspect the remote.** Fetch the remote without changing its branches. The remote `main` contains a separate initial history; do not overwrite it or merge unrelated histories into a bulk snapshot commit.
3. **Create an isolated publication branch.** Start `archive/project-pause-2026-12-12` from `origin/main` using a separate worktree. Preserve the active local checkout and its previous history.
4. **Inventory all project files.** Copy source, build configuration, fixtures, licensed assets, scripts, and design records. Canonicalize the landing page as `README.md` and place the original HTML reference under `docs/reference/chat-mockup.html`.
5. **Prepare English information.** Rewrite project documentation and design annotations in English, retain real application localization, preserve original upstream theme names and license texts, and document the pause honestly.
6. **Review publication scope.** Exclude local SDK/tool caches, credentials, signing material, device journals/screenshots, compiled outputs, and machine-specific properties. Scan the exact candidate files and inspect findings without printing secret values.
7. **Verify the snapshot.** Run project/lab boundary checks, parse JSON/XML, check Python syntax, review Markdown links and changed text, and run relevant Gradle tests/build/lint where available. Record current and prior evidence separately.
8. **Commit one file at a time.** Review status and diff, use explicit path staging, verify the index contains exactly one path, then commit with an English Conventional Commit subject under 72 characters and a brief purpose body when useful.
9. **Audit the history.** Check that every new commit has one changed path, every planned file is committed, messages meet the format, and the working tree is clean. Save the actual commit/file mapping as a local report.
10. **Push normally.** Push the publication branch without force. Do not rewrite existing local or remote commits.
11. **Verify delivery.** Compare local HEAD with the remote branch SHA, verify a fresh clone/source inventory, and inspect the hosted CI run if one is available. Report failures or pending checks explicitly.

## Commit pattern

```text
feat(chat): add local conversation actions

File: feature/shell/src/main/kotlin/app/hopnhat/shell/ChatScreen.kt
Purpose: expose the saved prototype's chat controls and file actions.
Snapshot: paused M0 implementation; see docs/handover.md for limitations.
```

The commit manifest lists the exact purpose and subject for each file. This is a file-by-file archival import; intermediate commits may reference files introduced by later commits. Buildability is verified at the complete snapshot, not asserted for every intermediate file import.

## Language policy

Project documentation, commit subjects/bodies, code comments, and identifiers are English. Vietnamese remains intentional in `values-vi` resources, synthetic localization fixtures, and the product's proper name where required. Upstream license wording and original palette names are preserved.

## Exclusions

| Excluded | Reason |
| :--- | :--- |
| `.tools/`, `.gradle/`, `.kotlin/`, build directories | Downloaded tooling, caches, generated reports, compiled output |
| `local.properties`, IDE state | Machine-specific paths and editor state |
| Keys, keystores, `.env`, secret configuration | Private credentials or signing material |
| `docs/evidence/local/`, `.review/` | Private screenshots, device metadata, raw experiment artifacts |

Generated synthetic demo media, licensed font files, the Gradle wrapper JAR, and reviewed HTML sketches are source-controlled project inputs, not accidentally included build output.
