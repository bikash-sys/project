# Engineering practices

- Naming and modules: rules about stalls go in `Stalls.kt`, app state in `ThelaViewModel.kt`, and each screen in its own file under `ui/`, such as `ui/MapScreen.kt`.
- Validate input and permissions on the server. Keep credentials outside Git.
- Define how the interface handles loading, empty results, errors and retries.
- For each requirement, test success, invalid input and denied access where relevant.
- Review staged changes and explain any AI-generated code before committing.

## Verification

- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`
- Install on a connected phone: `./gradlew installDebug`

Then open each changed screen on a real phone. No lint rules are set up yet.
