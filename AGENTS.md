# Instructions for coding assistants

Read README.md, AI_CONTEXT.md, docs/PROGRESS.md and the relevant design documents. Inspect existing files. If instructions conflict, explain the conflict and ask for clarification.

- Plan substantial changes before editing. Stay within the requested scope.
- Preserve existing conventions and unrelated work. Ask before changing the stack or adding dependencies.
- Never include secrets or personal data in examples or commits. Do not force-push or perform destructive operations.
- Run relevant checks. Report changed files, results and anything untested.
- Keep README.md, AI_CONTEXT.md and everything in docs/ up to date. When something is decided or changed, update every document it affects in the same piece of work. Record only what was actually agreed or verified, and mark assumptions as assumptions.

- The project owner does all Git and GitHub work. Do not create branches, commit or push.

Project-specific checks: run `./gradlew assembleDebug testDebugUnitTest`, then check the changed screens on a phone.
