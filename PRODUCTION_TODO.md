# Pixelora Studio — Production Readiness & Transformation Tracker

- **Branch:** `feature/pixelora-white-label`
- **Target Product:** Pixelora Studio (`Pixelora`)
- **Application ID:** `com.ganeshkarthick.pixelora`
- **Publisher:** Ganesh Karthick
- **Base Upstream:** ImageToolbox `4.3.0-rc03` (`versionCode 280`, Apache 2.0)

---

## Phase Progress

- [x] **Phase 1: Repository & License Audit**
  - Created branch `feature/pixelora-white-label`.
  - Created root `NOTICE` preserving upstream Apache 2.0 attribution.
  - Created `docs/COMMERCIAL_LICENSE_AUDIT.md` and `docs/DEPENDENCY_AUDIT.md`.
- [x] **Phase 2: Build Configuration & Application Identity**
  - Updated `app/build.gradle.kts` (`applicationId = "com.ganeshkarthick.pixelora"`, `.debug` suffix, `archivesName`, `file_provider` & `app_launcher_name` resValues, env/local-properties release signing config).
  - Updated `.gitignore` for `keystore.properties`, `*.jks`, `*.keystore`, `*.p12`, `*.pk8`, `*.pem`.
  - Replaced upstream Firebase `google-services.json` files (`app/src/market/debug/` and `release/`) with non-upstream placeholders.
- [x] **Phase 3: White-Label Branding**
  - Updated `Constants.kt`, `strings.xml`, `SavingFolder.kt` (`Documents/Pixelora`), `AndroidFileController.kt` (EXIF `Software` & metadata prefix), `AndroidManifest.xml` (`application/x-pixelora-*` MIME types), `AuthorSettingItem.kt`, `AuthorLinksSheet.kt`, and `SettingsGroup.kt`.
  - Redesigned vector icons (`ic_launcher_foreground.xml`, `ic_launcher_monochrome_24.xml`, `ic_notification_icon.xml`, `ic_logo_animated.xml`, `drawable-v31/ic_logo_animated.xml`) and updated `fastlane/metadata/android/en-US/`.
- [x] **Phase 4: UI/UX Redesign (Deep Violet, Electric Purple & Charcoal)**
  - Updated `values/colors.xml`, `values-night/colors.xml`, `UiSettingsState.kt` (`defaultColorTuple`), `ColorTupleDefaults.kt`, and `SettingsState.Default` (dark charcoal default, dynamic colors off by default, tool search & favorites tab enabled, clean top bar).
  - Created `PixeloraHeroDashboardCard.kt` and integrated it into `ScreenPreferenceSelection.kt`.
- [x] **Phase 5: Product Differentiation & Unit Tests**
  - Added `PassportAndId` & `SignatureAndDocument` platforms + 8 presets in `BuiltInImageExportProfile.kt`, icons in `ImageExportProfileSelector.kt`, and strings in `strings.xml`.
  - Added `7:9`, `3:1`, `7:3` aspect ratios in `DomainAspectRatio.kt`.
  - Added one-tap Target KB presets (`20 KB` – `1 MB`) in `WeightResizeContent.kt` and exact pixel dimension presets in `ResizeImageField.kt`.
  - Updated `BuiltInImageExportProfileTest.kt` and created `DomainAspectRatioTest.kt`.
- [x] **Phase 6: Privacy & Permissions Audit**
  - Created `docs/PRIVACY_AUDIT.md` and `docs/WHITE_LABEL_CHANGES.md`.
- [x] **Phase 7: Release Documentation & Final Verification**
  - Created `docs/RELEASE_GUIDE.md`, `docs/PLAY_STORE_CHECKLIST.md`, and updated `README.md`.
- [x] **Phase 8: Commercial Release Hardening**
  - **License Remediation:** Removed GPL-2.0 `toolbox-djvuCoder` (`libs.versions.toml`, `core:data`, `ImageLoaderModule`, `ImageFormatTips`). Inspected embedded TTF `name` tables for all 29 fonts and deleted 11 problematic `.ttf` files (`alegreya_sans_regular.ttf` [CC BY-NC-SA 3.0], `cattedrale_regular.ttf` [All Rights Reserved], `frm32_regular.ttf` [Anonymous], `minecraft_gnu_regular.ttf`, `nokia_pixel_regular.ttf`, `nothing_font_regular.ttf`, and 5 CC BY-SA 3.0 fonts), mapping legacy ordinals to `System` in `DomainFontFamily.kt` and retaining 18 verified OFL-1.1 / Bitstream Vera fonts.
  - **Android & Play Store Compliance:** Removed `MANAGE_EXTERNAL_STORAGE`, `READ_CONTACTS` (`ContactPickerButton` guarded with `isPermissionDeclared`), `FOREGROUND_SERVICE_MEDIA_PROJECTION`, and `PROJECT_MEDIA`; capped `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`) and `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion="29"`); set `android:usesCleartextTraffic="false"`; verified `KeepAliveForegroundService` declares `android:foregroundServiceType="dataSync"`.
  - **Build & Firebase Hardening:** Deleted fake `app/src/market/*/google-services.json` files, gitignored `google-services.json`, gated `google-services` / `crashlytics` plugins & tasks in `ImageToolboxApplicationPlugin.kt` and `app/build.gradle.kts` on `gmsEnabled` + real config file presence, and wrapped `AnalyticsManagerImpl.kt` with `runCatching`.
  - **Upstream Popup & Copy Cleanup:** Disabled upstream Telegram/Donate dialogs when links are unconfigured (`SettingsState.Default.isTelegramGroupOpened = true`, `RootComponent.kt`, `DonateContainerContent.kt`, `DonateDialog.kt`) and updated remaining `ImageToolbox` UI copy in `strings.xml` while keeping Apache 2.0 `upstream_attribution_sub`.
  - **Verification Output:** All 11 XML/SVG files passed `ET.parse` validation; static grep confirmed zero lingering references to removed fonts, `djvuCoder`, or fake `google-services.json`. Running `.\gradlew.bat :core:domain:testFossDebugUnitTest :app:assembleFossDebug :app:bundleFossRelease --no-daemon` exited with code `1`: `ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.`
- [x] **Launch Prep: Fast-Track Commercial Readiness**
  - **License Blockers Removed:** Removed CeCILL-2.1 `toolbox-gmic` (deleted 166 G'MIC filters + `GMICFilterTransformation.kt`, rewrote `DisplacementFilter` and procedural textures in pure Kotlin), LGPL-2.1/CDDL-1.0 `toolbox-rawCoder` (deleted `RawUtils.kt` and removed LibRaw references), and UnRAR `junrar` (market `RarEngine.kt` uses BSD `libarchive`).
  - **Assets & Remote Endpoints:** Replaced `avatar.webp` and `filter_preview_source*.webp` with Pixelora Studio first-party assets; cleared `RES_HOST`, `LENS_PROFILES_LINK`, `RES_BASE_URL`, `HF_BASE_URL`, and `EMOJI_KITCHEN_HOME_URL` in `Constants.kt`; scoped background removal to bundled Apache-2.0 `u2netp.onnx` and OCR to Apache-2.0 `Tesseract`; removed Boosty URL from `.github/FUNDING.yml`.
  - **CI Build Pipeline & Store Listing:** Updated `.github/workflows/android_foss.yml` for JDK 21 + Android SDK 37 FOSS unit tests, debug/release APK, release AAB, optional `PIXELORA_KEYSTORE_BASE64` signing, and `SHA256SUMS.txt`. Generated `fastlane/metadata/android/en-US/images/` (`icon.png`, `featureGraphic.png`, 4 `phoneScreenshots/*.png`, and `changelogs/`). Updated `PLAY_STORE_CHECKLIST.md` for `₹20` paid launch / `₹50 -> ₹20` Play Console sale rules.

---

## Files Changed Log

- **Root, CI & Docs:** `NOTICE`, `README.md`, `PRODUCTION_TODO.md`, `.gitignore`, `.github/FUNDING.yml`, `.github/workflows/android_foss.yml`, `docs/COMMERCIAL_LICENSE_AUDIT.md`, `docs/DEPENDENCY_AUDIT.md`, `docs/WHITE_LABEL_CHANGES.md`, `docs/PRIVACY_AUDIT.md`, `docs/RELEASE_GUIDE.md`, `docs/PLAY_STORE_CHECKLIST.md`
- **Build, Gradle & Firebase:** `gradle/libs.versions.toml`, `build-logic/convention/src/main/kotlin/ImageToolboxApplicationPlugin.kt`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `core/data/build.gradle.kts`, `feature/filters/build.gradle.kts`, `feature/texture-generation/build.gradle.kts`, `feature/settings/build.gradle.kts`, `lib/archive/build.gradle.kts`, `lib/archive/src/market/java/com/t8rin/archive/RarEngine.kt`, `core/crash/src/market/java/com/t8rin/imagetoolbox/core/crash/data/AnalyticsManagerImpl.kt` (deleted fake `app/src/market/*/google-services.json`)
- **Resources & Fastlane:** `core/resources/src/main/res/values/strings.xml`, `colors.xml`, `values-night/colors.xml`, vector drawables (`ic_launcher_foreground`, `ic_launcher_monochrome_24`, `ic_notification_icon`, `ic_logo_animated`, `drawable-v31/ic_logo_animated`), replaced `avatar.webp` & `filter_preview_source*.webp`, deleted 11 font `.ttf` files in `core/resources/src/main/res/font/`, `fastlane/metadata/android/en-US/` (`icon.svg`, `icon.png`, `featureGraphic.png`, `phoneScreenshots/*.png`, `changelogs/`, `full_description.txt`, `short_description.txt`)
- **Domain, Data, Help, Filters & Settings:** `Constants.kt`, `BuiltInImageExportProfile.kt`, `DomainAspectRatio.kt`, `InitNeuralTool.kt`, `ImageLoaderModule.kt`, `AndroidImageGetter.kt`, `AndroidImageTransformer.kt`, `AndroidRemoteResourcesStore.kt`, `SavingFolder.kt`, `AndroidFileController.kt` (deleted `RawUtils.kt`), `SettingsState.kt`, `DomainFontFamily.kt`, `FontTypeMappings.kt`, `UiFontFamily.kt`, `UiSettingsState.kt`, `SettingsGroup.kt`, `AndroidFontLibrary.kt`, `ImageFormatTips.kt`, `LensProfilesLinkItem.kt`, `RawDevelopSettingsCard.kt`, `AuthorSettingItem.kt`, `AuthorLinksSheet.kt`, `DonateContainerContent.kt`, `DonateDialog.kt`
- **UI & Features:** `ColorTupleDefaults.kt`, `ContactPicker.kt`, `ResizeImageField.kt`, `ImageExportProfileSelector.kt`, `RootComponent.kt`, `PixeloraHeroDashboardCard.kt`, `ScreenPreferenceSelection.kt`, `WeightResizeContent.kt`, `DisplacementFilter.kt` (deleted `GMICFilterTransformation.kt` + 166 G'MIC `*Filter.kt` files), `AndroidTextureGenerator.kt`, `NeuralModel.kt`, `AutoEraseBackgroundCardState.kt`, `RecognitionEngineSelector.kt`, `EmojiKitchenSetup.kt`, `EmojiKitchenCollectionInfoCard.kt`
- **Tests:** `BuiltInImageExportProfileTest.kt`, `DomainAspectRatioTest.kt`, `FilterCacheKeyTest.kt`, `FilterRegistryTest.kt`, `FilterRenderingRegressionTest.kt`

---

## Remaining Manual / CI Steps Before Google Play Publication

1. **Execute CI / Gradle Build & Download Signed AAB (Environment Blocker Locally):**
   - Local Windows host lacks JDK 21 and Android SDK API 37. Review changes, push `feature/pixelora-white-label` (after setting `PIXELORA_KEYSTORE_BASE64`, `PIXELORA_KEYSTORE_PASSWORD`, `PIXELORA_KEY_ALIAS`, `PIXELORA_KEY_PASSWORD` secrets), run workflow **Pixelora Studio FOSS CI** (`android_foss.yml`), and verify all unit tests, debug/release APKs, release AAB, `SHA256SUMS.txt`, and native `.aar` codecs (`libarchive` / `ImageToolboxLibs:*`).
2. **Replace Configurable Placeholders in `Constants.kt`:**
   - Replace `PUBLISHER_WEBSITE`, `SUPPORT_EMAIL`, and `PRIVACY_POLICY_URL` with live production values and publish the Privacy Policy at `PRIVACY_POLICY_URL`.
3. **Run On-Device Manual QA Across the 11 Core User Journeys:**
   - Verify launch, import, Target KB compression, exact resize, format conversion, PDF creation, Passport/ID presets, Signature resize, OCR (Tesseract), export/share, and Settings/About on real Android hardware before promotion.
4. **Play Console Setup & Merchant Readiness:**
   - Confirm Google Play Merchant Profile & India-specific verification, enroll in Play App Signing, set app as **Paid** at `₹20` (or verify `₹50 -> ₹20` Price Sale eligibility before publishing), upload signed `bundleFossRelease` AAB to **Internal Testing**, complete App Content/Data Safety/IARC/Target Audience declarations, and satisfy Closed Testing rules if on a post-Nov-2023 personal account.
