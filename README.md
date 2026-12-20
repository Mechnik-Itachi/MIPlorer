# MIPlorer v0.11 — GitHub Actions build preparation

## Build with GitHub Actions

This project is configured to build the debug APK in GitHub Actions. The workflow is located at `.github/workflows/android-build.yml`.

It runs on pushes to `main` or `master`, pull requests, and manual dispatch. It installs Temurin JDK 17, Android SDK platform 35 and Build Tools 35.0.0, then uses Gradle 8.9 to run `:app:assembleDebug`.

After a successful run, download the `MIPlorer-debug-apk` artifact from the workflow run's **Artifacts** section. The expected file is `app-debug.apk`.

## Manual trigger

In the GitHub repository, open **Actions → Android Build → Run workflow**. Select the branch and start the workflow.

## Important

This workflow is a build configuration, not proof that the project compiles. The first GitHub Actions run is the actual compilation test. If it fails, use the first relevant `:app:` error in the log to fix the source or dependency configuration. No signing secrets are required for this debug APK.
