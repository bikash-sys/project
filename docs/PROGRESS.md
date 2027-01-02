# Progress log

Add the newest entry first. Keep planned work separate from completed work.

## 2026-12-31 — Add a real map
- Completed: Replaced the drawn map with MapLibre and OpenFreeMap. Added the phone's location, real distances and 100 m circles.
- Evidence: 17 unit tests pass. The map, circles, tapping a stall, moving the map, distances and finding an exact location were checked on an Android 16 phone.
- Still untested: Refusing location, having no internet, other phones, and posting a stall with a real photo.
- Blocker: none
- Next action: Post a stall on the phone, and choose a backend from the comparison in TECH_STACK.md (project owner).
- Related decisions: D11, D12

## 2026-12-31 — Build a basic UI
- Completed: Built the map, stall, add, diary and sign-in screens with sample data. Installed the app on an Android 16 phone.
- Evidence: 11 unit tests pass. Search by dish, stall details, sign-in, missing-field messages, the empty diary and the removal question were checked on the phone.
- Still untested: Taking a photo and posting a stall on the phone. Posting and "Is it this one?" are covered only by unit tests.
- Blocker: none
- Next action: Post a stall on the phone and give feedback on the UI (project owner).
- Related decisions: D10

## 2026-12-31 — Settle the open questions
- Completed: Agreed on all street food, search by dish, 100 m circles, sign-in to contribute and removal requests (F06). Directions are not in v1. Added an "Is it this one?" check for repeat posts. Named the app Thela. Added improvements and learnings to the README.
- Evidence: REQUIREMENTS.md and D04 to D09. Committed in 86ef19e and 3088250, except the name, the learnings and the list of existing apps.
- Still untested: Whether students will add stalls more than once. Details marked Proposed are not approved.
- Blocker: none
- Next action: Try Street Saathi in one area of Bengaluru and note what is missing (project owner). Then compare technologies in TECH_STACK.md.
- Related decisions: D04, D05, D06, D07, D08, D09

## 2026-12-30 — Agree on the first version
- Completed: Agreed on five features. Wrote the requirements, roadmap and AI context.
- Evidence: REQUIREMENTS.md lists F01 to F05. Nothing is committed yet.
- Still untested: Whether students will add stalls more than once. Details marked Proposed are not approved.
- Blocker: Open questions in REQUIREMENTS.md (project owner).
- Next action: Decide whether v1 covers golgappa only or other street food too (project owner).
- Related decisions: D03

## 2026-12-30 — Set up the project folder
- Completed: Copied the ten template files into the project. Wrote the README. Recorded the first two decisions.
- Evidence: All ten Markdown files are in the project folder. Nothing is committed yet.
- Still untested: Whether students will add stalls, and do so more than once.
- Blocker: none
- Next action: Agree on the first version's features and fill in REQUIREMENTS.md (project owner).
- Related decisions: D01, D02

## [Date] — [session goal]
- Completed: [verified changes only]
- Evidence: [commit, demo or check result]
- Still untested: [remaining checks]
- Blocker: [question and who can resolve it]
- Next action: [one concrete task and owner]
- Related decisions: [IDs]

CampusFix example: The ticket journey is drafted. Ask the warden whether residents may reopen closed tickets, then update F01.
