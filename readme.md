# Clap App

## Description

Clap App is a simple Android application that demonstrates sound playback in response to user interaction. When the user taps a central button on the screen, a clap sound is played. This project showcases basic Android development concepts including UI creation with Jetpack Compose and sound management using the `MediaPlayer` API.

## Features

*   **Tap to Play**: Plays a clap sound when the main screen button is tapped.
*   **Sound Restart**: If the sound is already playing and the button is tapped again, the sound restarts from the beginning.
*   **Jetpack Compose UI**: The user interface is built entirely with Jetpack Compose, showcasing modern Android UI development practices.

## Technologies Used

*   **Kotlin**: The primary programming language for development.
*   **Jetpack Compose**: Used for building the user interface.
*   **Android MediaPlayer API**: Used for sound playback.
*   **Android SDK**: Built targeting Android 16 (API Level 36).
*   **Gradle**: For build automation.

## How to Build

1.  Clone the repository or open the project in Android Studio.
2.  Ensure you have the Android SDK for API Level 36 installed.
3.  Sync the project with Gradle files.
4.  Build and run the application on an Android device or emulator.

## Publication versioning

As the release owner, I want each new Play deployment to receive an increasing version
and each debug build to receive a random version, so development builds do not consume release numbers.

- The manually dispatched **Deploy to Google Play** workflow passes its run number to Gradle before building the signed production draft. Run 7 shipped 1.0.2 (7). Run 8 builds 1.0.3 (8), and run 9 builds 1.0.4 (9). Retrying the same run preserves its number.
- Local release builds default to 1.0.3 (8). To reproduce a CI release locally, pass e.g. `-PplayRunNumber=9` to Gradle.
- Each debug build gets a random eight-digit version code and a SemVer prerelease name such as `1.0.3-debug.12345678`. This does not advance the Play sequence.

For a minor or major bump, set `playSeriesVersion` and `playSeriesFirstRun` together in `gradle.properties`. For example, anchoring `1.1.0` at run 10 produces `1.1.0 (10)` followed by `1.1.1 (11)`.

Acceptance checks: inspect the packaged manifests of two successive debug builds, then build releases with simulated run numbers 8 and 9 and verify the pairs above. Verify that both releases target API 36 and retain the existing application ID.

## Changelog

### Recent Updates

*   **(2025-08-05)** - Fix: Ensured that the clap sound restarts correctly from the beginning on every tap. The `SoundPlayer` logic was updated to handle `MediaPlayer` state more robustly.
*   **(2025-08-05)** - Chore: Updated target and compile SDK versions to 35 (Android 15) to meet Play Console requirements.


## Pre-push checks and publishing

After cloning, install Gitleaks v8 (on macOS, `brew install gitleaks`) and run
`git config --local core.hooksPath .quality/hooks`. The pre-push hook checks the
outgoing commits for credentials and runs unit tests, ktlint and detekt on the
commit being pushed. Keep local credentials in an ignored `secrets.properties`
or `keystore.properties` file. Supply CI credentials via GitHub Actions Secrets.

Use **Deploy to Google Play** for public releases. After the signed production
draft is verified in Play Console, ask the release owner to choose a full rollout
or an available staged percentage before distributing it to users.
