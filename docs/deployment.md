# Deployment Procedure

## Prerequisites
- Android Studio (current stable) with JDK 17 as the Gradle JDK
- Android SDK platform 37 (or lower `compileSdk` in `app/build.gradle.kts` to an installed platform)
- A signing keystore that you generate and keep **outside** the repository

## 1. Create a signing key (once)
```powershell
keytool -genkeypair -v -keystore hospice-release.jks -keyalg RSA -keysize 4096 -validity 10000 -alias hospice
```
Store the `.jks` file and its passwords in a password manager. **Never commit them.** `.gitignore` already excludes `*.jks`, `*.keystore` and `keystore.properties`.

## 2. Provide signing details to Gradle
Create `keystore.properties` in the project root (git-ignored):
```
storeFile=C:/secure-location/hospice-release.jks
storePassword=...
keyAlias=hospice
keyPassword=...
```
If this file is absent, `assembleRelease` produces an **unsigned** APK, so nothing breaks for other developers or CI.

## 3. Build the release APK
Android Studio: **Build > Generate Signed App Bundle / APK > APK**, or from a terminal at the project root:
```powershell
.\gradlew assembleRelease
```
(If `gradlew` is missing, run `gradle wrapper --gradle-version 8.13` once, or use the Gradle tool window: *Tasks > build setup > wrapper*.)

Output: `app/build/outputs/apk/release/app-release.apk`.

## 4. Verify the build
1. `apksigner verify --verbose app-release.apk` (from Android SDK build-tools) reports the signature scheme.
2. Install on a device/emulator: `adb install -r app-release.apk`.
3. Launch and sign in with the bootstrap `admin` account; confirm the release build has **no demo users or patients** (demo data is seeded in debuggable builds only).
4. Confirm screenshots are blocked and the recent-apps thumbnail is blank (`FLAG_SECURE`).
5. Inspect the database on a rooted/emulator image and confirm clinical columns and patient phone/next-of-kin values start with `enc1:` (ciphertext).
6. Confirm R8 removed logging: search `logcat` during use for patient data (there should be none).

## 5. Continuous integration
`.github/workflows/android.yml` runs unit tests, lint and a debug build on every push and pull request and uploads the debug APK and reports as artifacts. The workflow installs the SDK platform with `sdkmanager`; it has not been run in this repository yet, so check the first run's log.

## Release checklist
- [ ] All unit tests pass
- [ ] Version name/code updated in `app/build.gradle.kts`
- [ ] Change the bootstrap admin password immediately after first sign-in (Change password screen)
- [ ] Tag created (`vX.Y.Z`) and GitHub Release published with release notes and APK
