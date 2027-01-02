# Technology choices

| Layer | Requirement | Options | Choice | Trade-off |
|---|---|---|---|---|
| App | An Android app that uses the camera and location | Kotlin with Jetpack Compose, Flutter, React Native | Kotlin with Jetpack Compose ([D10](DECISIONS.md)) | Android only. An iPhone app would be separate work. |
| Map | Show stalls as 100 m circles on real streets | Google Maps, MapLibre with OpenFreeMap | MapLibre with OpenFreeMap ([D11](DECISIONS.md)) | Free and no key, but depends on a donation-funded service |
| Location | Know where the user is | Android's own location service, Google Play services | Android's own location service | No extra library. The first exact fix can be slow indoors. |
| Backend | Share stalls between phones, accounts and admin checks | Supabase, Firebase, Appwrite | Supabase, proposed ([D12](DECISIONS.md)) | See the comparison below |
| Database | Stalls with many reviews, photos and comments | Postgres (Supabase), Firestore (Firebase), TablesDB (Appwrite) | Postgres, proposed | Tables and access rules must be designed first |

## Backend comparison

Free plans, checked on 2026-12-31.

| Need | Supabase | Firebase | Appwrite |
|---|---|---|---|
| Bank card needed | No card needed for the free plan's limits | Yes, because storing photos needs the pay-as-you-go Blaze plan | No card needed for the free plan's limits |
| Photo storage | 1 GB | 5 GB per month at no cost in some US regions, then charged | 2 GB |
| Monthly users | 50,000 | 50,000 | 75,000 |
| Finding nearby stalls | PostGIS sorts and filters by distance | Extra location codes, then filtering in the app | Not checked |
| Closest region | Mumbai | Not checked | Singapore |
| Pauses when unused | After about a week of low activity | Not found | After a week of inactivity |

Assuming 150 KB a photo, 1 GB holds about 6,500 photos.

Sources: [Supabase pricing](https://supabase.com/pricing), [Supabase pausing](https://supabase.com/docs/guides/platform/free-project-pausing), [PostGIS on Supabase](https://supabase.com/docs/guides/database/extensions/postgis), [Firebase pricing](https://firebase.google.com/pricing), [Firebase storage changes](https://firebase.google.com/docs/storage/faqs-storage-changes-announced-sept-2024), [Firestore location queries](https://firebase.google.com/docs/firestore/solutions/geoqueries), [Appwrite pricing](https://appwrite.io/pricing).

## Evidence

- Jetpack Compose is [Android's recommended toolkit](https://developer.android.com/compose) for building screens.
- Android Studio and the Android SDK were already installed on the development computer.
- [OpenFreeMap](https://openfreemap.org/) says its public maps are free, with no key and no limit on requests, and that credit is required.
- Google Maps was not tried.
- Flutter and React Native were not tried. The choice rests on v1 being Android only.

Reconsider if an iPhone version becomes part of the plan.
