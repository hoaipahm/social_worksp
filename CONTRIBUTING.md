# Contributing

> Development is paused. Read the handover before proposing or resuming work.

## Working agreement

1. Read the relevant source, configuration, design, and requirements before changing behavior.
2. Keep identifiers, comments, commit messages, and project documentation in English. Retain the bilingual app resources.
3. Prefer small, correct changes that follow the current architecture. Android-independent model code must not import Android APIs.
4. Keep fixtures in demo/testing. Features must not depend on connectors directly; the app is the composition root.
5. Never commit credentials, personal notifications, device identifiers, local screenshots, signing material, or build/tool caches.
6. Add meaningful regression coverage for behavior changes and run relevant checks. Review the final diff.
7. Describe observed, blocked, and untested behavior separately. A mock, screenshot, or passing unit test does not prove network delivery.

## Commit convention

Use English Conventional Commits in imperative mood, with a subject no longer than 72 characters and no final period. Examples:

```text
fix(storage): preserve deletion across demo restarts
test(lab): reject notifications outside the selected allow-list
docs(handover): record the paused native build checkpoint
```

For this archival publication, every new commit changes exactly one file. Do not squash, amend, rebase, or rewrite existing history without an explicit request. Stage explicit paths rather than using a bulk `git add`.

## Validation

Follow the development guide. At minimum, run the project and lab validators, relevant unit tests/build/lint, and `git diff --check`. UI changes require inspection in the exact affected state. Real-account/device experiments require deliberate user participation; no script may automatically grant permissions or send test messages to others.

## Scope and licensing

Do not add spam, mass harvesting, or platform anti-abuse bypass functionality. Optional unofficial clients remain disabled and outside the current M0 implementation. Review third-party notices before redistributing assets; a project-wide license has not yet been finalized.
