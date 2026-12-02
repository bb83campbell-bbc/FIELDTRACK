# FIELDTRACK Android starter

An Android-first Kotlin + Jetpack Compose starter for a public Texas hunting companion.

## Included in this starter
- Compose app shell and bottom navigation
- Dashboard metrics
- Add/list hunting properties
- Deer sighting form and in-session list
- Trail-camera observation log
- Texas Parks & Wildlife official resource directory

## Important prototype limitations
- Data is in memory only; it is not persisted after process death.
- No login, cloud backend, GPS, map tiles, property boundary tools, photo upload, weather API or offline mode yet.
- The regulations directory links to TPWD. It does not calculate legal seasons or bag limits.
- This is a source-code starter, not a signed APK or Play Store release.

## Build
Open this folder in Android Studio (Hedgehog or newer), allow Gradle sync, then run the `app` configuration on an Android device or emulator.

Package: `com.fieldtrack.app`
Minimum Android: API 26
Target Android: API 35
