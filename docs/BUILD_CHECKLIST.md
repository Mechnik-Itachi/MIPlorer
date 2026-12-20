# First build and device checklist

## Import

1. Extract the archive.
2. Open the `MIPlorer-v0.10` directory (the one containing `settings.gradle`) in CodeAssist as an existing Gradle project.
3. Select JDK 17 if prompted.
4. Ensure Android SDK Platform 35 is installed.
5. Allow Gradle to download the Android Gradle Plugin and AndroidX dependencies.

## Debug build

Run the Gradle task `:app:assembleDebug`.

Expected APK:

`app/build/outputs/apk/debug/app-debug.apk`

If the build fails, preserve the first complete error message and the file/line it identifies. Separate dependency/SDK download failures from Java or resource compilation errors.

## Device checks

Use a disposable test directory, not personal files.

- Launch the app on Android 15.
- Create a folder and a small text file in the app-private starting location.
- Select a test directory through the SAF picker.
- Force-stop and reopen the app; verify the selected SAF tree is restored.
- Test create, rename, open, copy, move and delete.
- Test local-to-SAF and SAF-to-local copies.
- Try copying a folder into itself and into one of its descendants; the app should reject it.
- Create an existing destination filename and verify a transfer creates a numbered copy rather than overwriting it.
- Test multi-selection, cut/copy, paste and trash restore.
- Test favorites and operation history after restarting the app.
- Test large text/display scaling and touch target usability.

## Not yet proven

No Android compilation, APK installation or runtime test has been completed as part of this source preparation. Record the first build result before calling the project build-ready.
