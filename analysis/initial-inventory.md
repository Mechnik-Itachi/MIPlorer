# Initial APK inventory

Source file: `input/MiXplorer_Super-6.71.16.apk`

| Property | Observed value |
|---|---:|
| APK size | 9.2 MiB |
| ZIP entries | 571 |
| DEX files | 1 (`classes.dex`) |
| DEX size | 8,368,440 bytes |
| DEX strings | 39,110 |
| DEX types | 6,892 |
| DEX methods | 36,558 |
| DEX class definitions | 5,399 |
| XML resources in archive | 135 |
| Layout XML files | 48 |
| Menu XML files | 27 |

## Native libraries

The APK includes `libmixbox.so`, `libconscrypt_jni.so`, and `libmixr.so` for `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`.

## Identifiable application classes

The DEX contains readable class names including:

- `com.mixplorer.activities.BrowseActivity`
- `com.mixplorer.activities.ArchiveActivity`
- `com.mixplorer.activities.CodeEditorActivity`
- `com.mixplorer.activities.ImageViewerActivity`
- `com.mixplorer.activities.PreferenceActivity`
- `com.mixplorer.activities.TextEditorActivity`
- `com.mixplorer.services.OperationService`
- `com.mixplorer.providers.FileProvider`
- `com.mixplorer.widgets.MiEditor`

The DEX also contains obfuscated short class names (for example `com.mixplorer.activities.a` and several `libs.*` classes). Expect mixed recoverability.

## Build metadata found in APK

`META-INF/com/android/build/gradle/app-metadata.properties` reports `androidGradlePluginVersion=9.5.3`.

This is metadata embedded in the APK, not proof that the complete original Gradle project or its exact dependency declarations can be recovered. The manifest must be decoded before setting the application ID, min SDK, target SDK, or version values.

## Signing metadata

The archive contains `META-INF/TESTKEY.SF` and `META-INF/TESTKEY.RSA`. This indicates a TESTKEY signing identity. These entries are signature/certificate material, not a usable private signing keystore.
