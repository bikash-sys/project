# Technology choices

| Layer | Requirement | Options | Choice | Trade-off |
|---|---|---|---|---|
| App | An Android app that uses the camera and location | Kotlin with Jetpack Compose, Flutter, React Native | Kotlin with Jetpack Compose ([D10](DECISIONS.md)) | Android only. An iPhone app would be separate work. |
| Map | Show stalls as 100 m circles on real streets | Google Maps, an OpenStreetMap-based map | Not chosen. The app draws a sample map for now. | To be compared |
| Backend | Share stalls between phones, accounts and admin checks | To be compared | Not chosen | To be compared |
| Database | Stalls with many reviews, photos and comments | To be compared | Not chosen | To be compared |

## Evidence

- Jetpack Compose is [Android's recommended toolkit](https://developer.android.com/compose) for building screens.
- Android Studio and the Android SDK were already installed on the development computer.
- Flutter and React Native were not tried. The choice rests on v1 being Android only.

Reconsider if an iPhone version becomes part of the plan.
