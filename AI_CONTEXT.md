# Project context

- Name: Thela
- Users and problem: College students exploring new areas of Bengaluru struggle to find good, cheap street food, and sharing what they find takes too much effort.
- First release: An Android app where students find street food stalls on a map, search by dish, add a stall in about 20 seconds, view its details, see whether it is verified, and keep a food diary. Vendors can request removal (F01 to F06). Stalls are shown as circles about 100 m across. Only contributing needs an account.
- Technologies: Android ([D01](docs/DECISIONS.md)). The UI uses Kotlin and Jetpack Compose (D10, proposed). The map uses MapLibre with OpenFreeMap (D11, proposed). Supabase is recommended for the backend (D12), but not chosen yet.
- Current state: A basic UI with a real map, the phone's location, sample stalls and name-only sign-in. Nothing is saved. There are no admin screens.
- Current task: Test posting a stall on a phone, and get the project owner's choice of backend. The project owner handles all Git and GitHub work.
- Out of scope: home screen widget, alerts about new stalls nearby, directions, special vendor accounts.
- Open question: What does Thela do better than Street Saathi, an existing app?

Read [progress](docs/PROGRESS.md) and [requirements](docs/REQUIREMENTS.md). Before editing, restate the task and flag missing information. Refresh this brief when priorities change.
