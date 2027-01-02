# Thela

Thela (Hindi for a street cart) is an Android app for finding and sharing good, cheap street food.

College students exploring new areas of Bengaluru struggle to find good, cheap street food. Today they rely on friends, chance or Google Maps, which showed mostly restaurants (golgappa at ₹600 for 10 pieces) when we searched. We want them to find a nearby stall with its price and quantity, and to add one they liked in about 20 seconds.

## Project status

**A basic UI runs on an Android phone. It has a real map, but the stalls are samples and nothing is saved.**

What works now:

- Browse sample stalls on a real street map and in a list, and filter by dish.
- See where you are and how far each stall is, if you allow location.
- Open a stall to see its price, reviews, comments and status.
- Add a stall with a photo, food, price, quantity and review. The app asks "Is it this one?" when needed.
- See your own posts in the food diary.

What does not exist yet:

- Real accounts. Sign-in only asks for a name.
- Saving or sharing. Everything you add is gone when the app closes, and removal requests go nowhere.
- Admin screens

Decided so far:

- It will be an Android app.
- The people who eat at a stall add it. There is no special vendor account.
- It covers all street food, and users can search for one dish.
- The first version has six features: find nearby stalls, add a stall, view a stall, verify a stall, keep a food diary and request removal.
- Stalls appear as circles about 100 m across. If a stall with the same food is already there, the app asks "Is it this one?" and adds the review to it if so.
- Anyone can look without an account. Adding a stall needs one.
- Directions, a home screen widget and nearby alerts are not in the first version.

The app uses Kotlin, Jetpack Compose and MapLibre. Maps come from [OpenFreeMap](https://openfreemap.org/) and use [OpenStreetMap](https://www.openstreetmap.org/copyright) data. The backend and database are [not chosen yet](docs/TECH_STACK.md), and one [open question](docs/REQUIREMENTS.md#open-questions) remains.

## Run it on a phone

You need Android Studio, and a phone with Android 8 or newer.

1. On the phone, open Settings > About phone and tap Build number 7 times. Then turn on USB debugging.
2. Connect the phone by USB and allow debugging when it asks.
3. Open this folder in Android Studio, choose the phone and press Run.

Or use the terminal on a Mac:

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew installDebug
./gradlew testDebugUnitTest
```

If Gradle cannot find the Android SDK, open the project in Android Studio once. The first build downloads a few hundred MB.

## Documents

| Document | What it covers | Status |
|---|---|---|
| [Requirements](docs/REQUIREMENTS.md) | What users can do, and what is in the first version | Drafted, with one open question |
| [Roadmap](docs/ROADMAP.md) | What gets built, in what order | Drafted |
| [Technology choices](docs/TECH_STACK.md) | Tools compared and chosen | Started |
| [Architecture](docs/ARCHITECTURE.md) | User journey, data and how the parts connect | Blank template |
| [Engineering practices](docs/BEST_PRACTICES.md) | Coding and testing rules | Started |
| [Decisions](docs/DECISIONS.md) | Important choices and the reasons for them | Started |
| [Progress](docs/PROGRESS.md) | Log of completed work and next steps | Started |
| [AI context](AI_CONTEXT.md) | Short project brief for AI assistants | Drafted |
| [Agent instructions](AGENTS.md) | Rules for AI coding assistants | Rules and test commands added |

## Project improvements and learnings

**How the plan improved**

- Started with golgappa only. It now covers all street food, with search by dish.
- Exact pins became 100 m circles, because carts move.
- Repeat posts now ask "Is it this one?", so one stall's reviews do not land on another.
- Vendors can request removal, because they never agreed to be listed.

**What we learned**

- Saying "I need this" is not the same as adding stalls. This still needs testing with real students.
- Adding a stall must take less effort than an Instagram post, or people will not bother.
- Similar apps already exist, so Thela must be better at quick adding and showing price with quantity.

**What to improve next**

- Run a one-week test with about 10 friends and count how many post more than once.
- Try the existing street food apps and note what they do badly.
- Later: a home screen widget and alerts about new stalls nearby.

## Before finishing the planning documents

1. Fill in every document and remove the bracketed prompts and CampusFix examples.
2. Check all ten files for private information.
3. Review the changes with `git status` and `git diff` before committing.
