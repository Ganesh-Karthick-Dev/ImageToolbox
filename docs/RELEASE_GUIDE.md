# Release & Signing Guide — Pixelora Studio

## 1. Prerequisites
- **JDK 21** (configured via `JAVA_HOME`)
- **Android SDK** with Build Tools & Platform **API 37** (`ANDROID_HOME` or `local.properties` `sdk.dir=...`)
- All commercial license blockers in [`docs/COMMERCIAL_LICENSE_AUDIT.md`](COMMERCIAL_LICENSE_AUDIT.md) resolved before public release.

---

## 2. Generate a Production Upload Keystore

**Never commit `.jks` / `.keystore` files or passwords to Git.** Generate your keystore outside the repository (or in a gitignored path):

```bash
keytool -genkeypair -v \
  -keystore pixelora-upload.jks \
  -alias pixelora_upload \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

Keep a secure offline backup of `pixelora-upload.jks` and enable **Play App Signing** in Google Play Console.

---

## 3. Configure Release Signing

[`app/build.gradle.kts`](../app/build.gradle.kts) automatically detects signing credentials from **either**:

### Option A: Environment Variables (Recommended for CI/CD)
```bash
export PIXELORA_KEYSTORE_PATH="/secure/path/pixelora-upload.jks"
export PIXELORA_KEYSTORE_PASSWORD="your-store-password"
export PIXELORA_KEY_ALIAS="pixelora_upload"
export PIXELORA_KEY_PASSWORD="your-key-password"
```

### Option B: Local `keystore.properties` (Gitignored)
Create `keystore.properties` in the repository root:
```properties
storeFile=/secure/path/pixelora-upload.jks
storePassword=your-store-password
keyAlias=pixelora_upload
keyPassword=your-key-password
```

---

## 4. Versioning Strategy
Defined in [`gradle/libs.versions.toml`](../gradle/libs.versions.toml):
- `versionCode` (monotonically increasing integer for Google Play, e.g., `280` -> `281`).
- `versionName` (semantic version, e.g., `4.3.0-rc03` -> `1.0.0` for initial Pixelora Studio commercial launch, overridable via `VERSION_NAME` env var).

---

## 5. Build Commands

### Run Unit Tests
```bash
./gradlew :core:domain:testFossDebugUnitTest :core:settings:testFossDebugUnitTest :core:data:testFossDebugUnitTest :feature:settings:testFossDebugUnitTest
```

### Build Debug APK
```bash
# Privacy-first FOSS flavor (recommended if not using Firebase/ML Kit)
./gradlew :app:assembleFossDebug

# Market flavor (requires valid Pixelora google-services.json)
./gradlew :app:assembleMarketDebug
```

### Build Release APK (Internal Testing)
```bash
./gradlew :app:assembleFossRelease
# or
./gradlew :app:assembleMarketRelease
```
Output directory: `app/build/outputs/apk/<flavor>/release/`

### Build Release Android App Bundle (Google Play AAB)
```bash
./gradlew :app:bundleFossRelease
# or
./gradlew :app:bundleMarketRelease
```
Output directory: `app/build/outputs/bundle/<flavor>Release/`

---

## 6. Pre-Release Environment & Branding Verification
Before generating the final store AAB:
1. Update `PUBLISHER_WEBSITE`, `SUPPORT_EMAIL`, and `PRIVACY_POLICY_URL` in [`Constants.kt`](../core/domain/src/main/kotlin/com/t8rin/imagetoolbox/core/domain/Constants.kt).
2. If releasing the `market` flavor, replace the placeholder `app/src/market/*/google-services.json` files with your own Firebase project configuration.
3. Verify APK/AAB signature with `apksigner verify` or `jarsigner -verify`.
