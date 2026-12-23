# Mini Calendar

Pick a date, add events, tap an event to delete it. Stored on the device.

## Build
- Android Studio: open this folder and press Run.
- Command line (JDK 17 + Android SDK 35): `./gradlew assembleDebug`
- GitHub: push to `main`, then download `app-debug` from the Actions run.
- Release: `git tag v1.0 && git push origin v1.0` (attaches a debug-signed APK).

Each CI run uses a new debug key, so uninstall the old APK before installing a newer one.
