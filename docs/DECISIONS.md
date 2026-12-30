# Decision log

Copy this section for each significant decision. Keep previous entries when a decision changes.

## D01 — Build an Android app
- Date and owner: 2026-12-30, project owner
- Status: accepted
- Context: Users add a stall while standing at it, using their phone.
- Alternatives: a website that works on phones
- Choice and reason: Android app. [Reason to be added by the project owner.]
- Consequences: A home screen widget is possible later. iPhone users cannot use the first version.
- Revisit when: [trigger]

## D02 — Eaters add stalls, vendors do not need accounts
- Date and owner: 2026-12-23, project owner
- Status: accepted
- Context: The app is for people who eat street food and want to share or find a stall.
- Alternatives: vendors sign up, or approve their own listing
- Choice and reason: Eaters add stalls. Vendor accounts do not fit the intended users and are more than the project can manage.
- Consequences: Adding a stall stays quick. Vendors have not agreed to be listed, so the app needs a way to handle objections.
- Revisit when: vendors ask to manage or remove their own listing.

## D03 — Limit the first version to five features
- Date and owner: 2026-12-30, project owner
- Status: accepted
- Context: The first version needs to be small enough to build and still cover finding, adding and trusting a stall.
- Alternatives: also include the home screen widget and nearby alerts
- Choice and reason: Build F01 to F05 from the [requirements](REQUIREMENTS.md). The widget needs a working app first, and alerts need enough users.
- Consequences: The app can be shown sooner. Adding a stall means opening the app, and new stalls depend on people finding them on the map.
- Revisit when: students say adding is too slow, or stalls stay Unverified for too long.

## D04 — Cover all street food, with search by dish
- Date and owner: 2026-12-31, project owner
- Status: accepted
- Context: Students look for different foods, and the owner's own best find was a momo stall.
- Alternatives: golgappa only
- Choice and reason: Accept all street food and let users search for one dish. The diary is more useful when it covers everything they eat.
- Consequences: Every stall needs a food type. The map may look empty if stalls are spread out, so testing should start in one area.
- Revisit when: a search for a common dish usually shows no stalls.

## D05 — Show stalls as circles and combine repeat posts
- Date and owner: 2026-12-31, project owner
- Status: accepted
- Context: Carts move, and several people may post the same stall.
- Alternatives: exact pins; a separate pin for every post
- Choice and reason: Show a circle about 100 m across. A repeat post of the same stall inside the circle adds a review to it. This keeps the map tidy and all reviews together.
- Consequences: Users must look around within the circle. The app needs a way to tell two nearby stalls apart, which is still an open question.
- Revisit when: users cannot find stalls, or different stalls get combined.

## D06 — Require an account only to contribute
- Date and owner: 2026-12-31, project owner
- Status: accepted
- Context: Most people only want to look, but the 2-person check and the diary need to know who posted.
- Alternatives: no accounts; sign-in for everyone
- Choice and reason: Viewing needs no account. Adding a stall does.
- Consequences: Looking is quick, but signing in slows down a person's first post.
- Revisit when: people stop at the sign-in step.

## D07 — Let vendors request removal
- Date and owner: 2026-12-31, project owner
- Status: accepted. Adds to D02.
- Context: Vendors have not agreed to be listed.
- Alternatives: remove a stall as soon as someone asks
- Choice and reason: A vendor signs in with a normal account and requests removal. The admin checks before removing, so that others cannot remove stalls unfairly.
- Consequences: The admin must handle requests, and the stall stays visible until then. Vendors without a smartphone need someone's help.
- Revisit when: requests wait too long.

## D08 — Ask "Is it this one?" before combining posts
- Date and owner: 2026-12-31, project owner
- Status: accepted. Completes D05.
- Context: Two different stalls can sell the same food within one circle.
- Alternatives: combine every post inside the circle; always create a new stall
- Choice and reason: If a stall with the same food type is there, show its photo and ask. This keeps one stall's reviews from landing on another.
- Consequences: Adds one tap to some posts. A wrong answer can still create a duplicate or a mixed-up review. A stall that sells two foods may appear twice.
- Revisit when: testers often answer wrongly, or duplicates become common.

## D09 — [short title]
- Date and owner: [date, name]
- Status: [proposed, accepted or superseded]
- Context: [requirement or constraint]
- Alternatives: [options considered]
- Choice and reason: [evidence]
- Consequences: [benefit and cost]
- Revisit when: [trigger]

CampusFix example: Manual refresh keeps v1 simple but can show stale information. Reconsider if dispatchers need immediate alerts.
