# HUNTER AI — Android fitness companion

HUNTER AI is a native Android application built with Kotlin, Jetpack Compose, Room, Firebase Authentication/Firestore, Firebase App Check, and Firebase AI Logic.

## Current project modules

- Onboarding and user fitness profile
- Dashboard, nutrition logging, food-photo analysis, and weekly meal plans
- Workout plans and workout-session logging
- Progress, measurements, XP, ranks, quests, and reminders
- Local persistence with Room and preferences with DataStore
- Optional Firebase sign-in/synchronization and Gemini-powered AI features

The offline sample AI repository is a test/fallback implementation. Food-photo results and AI-generated plans should always be reviewed by the user; visual nutrition estimates are not measurements.

## Build in GitHub Codespaces

1. Upload this project ZIP to your GitHub repository (or upload/extract the updated project files).
2. Open the repository in **GitHub Codespaces**.
3. In the terminal, if the ZIP is in the repository root, run:

   ```bash
   unzip -o hunter-ai-nov-29-2026-7-39-21-am.zip -d .
   chmod +x ./gradlew
   ./gradlew --version
   ```

   If you have uploaded the updated project ZIP under a different name, replace the ZIP filename above. Do not extract it into an extra nested folder; `settings.gradle.kts` should be in the Codespaces workspace root.

4. Build and run tests:

   ```bash
   ./gradlew --no-daemon testDebugUnitTest
   ./gradlew --no-daemon assembleDebug
   ```

   Or run both with one command:

   ```bash
   ./scripts/codespaces-build.sh
   ```

5. The build scripts create a local debug signing keystore automatically when it is missing. This file is ignored by Git and is only for debug builds.
6. The debug APK is generated at:

   `app/build/outputs/apk/debug/app-debug.apk`

The included `gradlew` launcher downloads the pinned Gradle 9.3.1 distribution if it is not already cached. Use Java 21 (Java 17 or newer is required). The Android SDK platform and build tools are installed by the included GitHub Actions workflow.

## Firebase and Gemini setup

- `app/google-services.json` must belong to the Firebase project configured for this app and contain an Android client matching `com.aistudio.hunterai.k7m2x9`.
- Enable the Firebase products actually used by the app: Authentication, Cloud Firestore, App Check, and Firebase AI Logic.
- Configure the production App Check provider and allowed app domains/keys in Firebase Console. Debug App Check tokens are for development only; never publish a debug token.
- Confirm the selected Gemini model is available to the Firebase project and region, and that billing/quota and safety settings are configured.
- Never commit service-account private keys, signing keystores, passwords, debug App Check tokens, or other private credentials. Firebase client configuration/API keys are identifiers, not authorization controls; protect backend data with Authentication, App Check, and restrictive Firestore Security Rules.

## Build notes

- `minSdk` is 24 (Android 7.0+); `targetSdk` is 36.
- Release signing requires a private upload keystore and the `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables. Do not put these values in source control.
- The GitHub Actions workflow runs unit/Robolectric tests and builds a debug APK on pushes and pull requests. Download the APK from the workflow's Artifacts section.
- If Android SDK platform `android-36.1` is unavailable in your runner image, install the platform version required by the `compileSdk` declaration in `app/build.gradle.kts`.

## Build locally

Open the repository root in Android Studio with JDK 21 and allow Gradle sync to complete. Then run the same Gradle commands listed above.
