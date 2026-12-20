# MIPlorer v0.11 technical preparation report

## Project configuration

- Android Gradle Plugin: 8.7.3
- Gradle distribution: 8.9
- Java source/target: 17
- compileSdk / targetSdk: 35
- minSdk: 26
- Application ID: `com.mechnikitachi.miplorer`
- AndroidX enabled

The AGP 8.7.x and Gradle 8.9 pairing is intentional. Use JDK 17 for the Gradle process.

## Checks performed in this environment

- Parsed all 5 XML files successfully.
- Checked all 21 Java `R.id` references against IDs declared in XML.
- Checked balanced Java braces, brackets and parentheses with a string/comment-aware lexical scan.
- Reviewed manifest declarations, FileProvider authority and provider paths.
- Reviewed Java source for several high-impact operation hazards.

## Corrections in v0.11

- Prevented copying a local directory into itself or one of its descendants.
- Added the equivalent ancestor check for SAF directories.
- Made SAF-to-local copies choose a non-conflicting destination name instead of risking overwriting an existing file.
- Prevented starting a second file operation while another operation is active, avoiding interference through the shared cancellation flag.
- Captured the destination tab before creating a folder so changing tabs cannot redirect the operation mid-flight.
- Routed directory opening through navigation rather than trying to open a directory with an external viewer.
- Updated app version metadata to 0.11.

## Not verified

This environment does not contain an Android SDK or a Gradle executable, and the archive does not include the binary Gradle Wrapper JAR. Therefore `assembleDebug`, Android resource linking, Java compilation against Android APIs, installation and device runtime behavior have **not** been verified.

The first build must be performed in CodeAssist or another Android build environment with JDK 17, Android SDK Platform 35 and network access to resolve Gradle/Maven dependencies.

## Known limitations before first APK

- The operation dialog is an indeterminate spinner, not byte/file-level progress.
- Cancellation is cooperative and may leave partially copied destination data after an interrupted recursive copy.
- The app-private starting location is not the device's entire shared storage. Shared folders require a user-granted SAF tree.
- The trash is app-private and is removed if app data is cleared or the app is uninstalled.
- SAF providers vary; rename, delete and document metadata behavior must be tested against more than one provider where possible.
- The UI is a first implementation and needs accessibility/large-text review on the target phone.
