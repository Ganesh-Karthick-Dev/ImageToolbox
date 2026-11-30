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

---

## Files Changed Log

- **Root & Docs:** `NOTICE`, `README.md`, `PRODUCTION_TODO.md`, `.gitignore`, `docs/COMMERCIAL_LICENSE_AUDIT.md`, `docs/DEPENDENCY_AUDIT.md`, `docs/WHITE_LABEL_CHANGES.md`, `docs/PRIVACY_AUDIT.md`, `docs/RELEASE_GUIDE.md`, `docs/PLAY_STORE_CHECKLIST.md`
- **Build, Gradle & Firebase:** `gradle/libs.versions.toml`, `build-logic/convention/src/main/kotlin/ImageToolboxApplicationPlugin.kt`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `core/data/build.gradle.kts`, `core/crash/src/market/java/com/t8rin/imagetoolbox/core/crash/data/AnalyticsManagerImpl.kt` (deleted fake `app/src/market/*/google-services.json`)
- **Resources & Fastlane:** `core/resources/src/main/res/values/strings.xml`, `core/resources/src/main/res/values/colors.xml`, `core/resources/src/main/res/values-night/colors.xml`, `core/resources/src/main/res/drawable/ic_launcher_foreground.xml`, `core/resources/src/main/res/drawable/ic_launcher_monochrome_24.xml`, `core/resources/src/main/res/drawable/ic_notification_icon.xml`, `core/resources/src/main/res/drawable/ic_logo_animated.xml`, `core/resources/src/main/res/drawable-v31/ic_logo_animated.xml`, deleted 11 font `.ttf` files in `core/resources/src/main/res/font/`, `fastlane/metadata/android/en-US/images/icon.svg`, `fastlane/metadata/android/en-US/full_description.txt`, `fastlane/metadata/android/en-US/short_description.txt`
- **Domain, Data, Help & Settings:** `core/domain/src/main/kotlin/com/t8rin/imagetoolbox/core/domain/Constants.kt`, `BuiltInImageExportProfile.kt`, `DomainAspectRatio.kt`, `core/data/src/main/java/com/t8rin/imagetoolbox/core/data/di/ImageLoaderModule.kt`, `SavingFolder.kt`, `AndroidFileController.kt`, `core/settings/src/main/java/com/t8rin/imagetoolbox/core/settings/domain/model/SettingsState.kt`, `DomainFontFamily.kt`, `FontTypeMappings.kt`, `UiFontFamily.kt`, `UiSettingsState.kt`, `SettingsGroup.kt`, `feature/help/src/main/java/com/t8rin/imagetoolbox/feature/help/data/ImageFormatTips.kt`, `feature/settings/src/main/java/com/t8rin/imagetoolbox/feature/settings/presentation/components/AuthorSettingItem.kt`, `AuthorLinksSheet.kt`, `DonateContainerContent.kt`, `DonateDialog.kt`
- **UI & Features:** `core/ui/src/main/kotlin/com/t8rin/imagetoolbox/core/ui/widget/color_picker/ColorTupleDefaults.kt`, `ContactPicker.kt`, `ResizeImageField.kt`, `ImageExportProfileSelector.kt`, `feature/root/src/main/java/com/t8rin/imagetoolbox/feature/root/presentation/screenLogic/RootComponent.kt`, `feature/main/src/main/java/com/t8rin/imagetoolbox/feature/main/presentation/components/PixeloraHeroDashboardCard.kt`, `ScreenPreferenceSelection.kt`, `feature/weight-resize/src/main/java/com/t8rin/imagetoolbox/feature/weight_resize/presentation/WeightResizeContent.kt`
- **Unit Tests:** `core/domain/src/test/kotlin/com/t8rin/imagetoolbox/core/domain/image/model/BuiltInImageExportProfileTest.kt`, `core/domain/src/test/kotlin/com/t8rin/imagetoolbox/core/domain/model/DomainAspectRatioTest.kt`

---

## Remaining Pre-Release Blockers (Must Resolve Before Google Play Paid Launch)

1. **Run Gradle Build & Tests in JDK 21 + Android SDK 37 Environment (Environmental Blocker Locally):**
   `.\gradlew.bat :core:domain:testFossDebugUnitTest :core:settings:testFossDebugUnitTest :core:data:testFossDebugUnitTest :feature:settings:testFossDebugUnitTest :app:assembleFossDebug :app:bundleFossRelease --no-daemon`
2. **Copyleft Blocker (`CeCILL-2.1`):** Remove or replace `com.github.T8RIN.ImageToolboxLibs:gmic` (`:feature:filters` and `:feature:texture-generation`), or release full source code under CeCILL-2.1 before commercial distribution.
3. **LGPL / Native Codec Audit:** Confirm LGPL-2.1/CDDL-1.0 obligations for `raw-coder` (LibRaw), `libarchive` native codecs, `junrar` (`market` only), and remaining `ImageToolboxLibs:*` binaries (`libheif`/`x265`, etc.).
4. **Firebase (`market` Flavor Only):** If shipping `market` instead of `foss`, add your own Pixelora `google-services.json` locally (gitignored) — or build and ship the `foss` flavor (zero GMS/Firebase telemetry).
5. **Sample Preview Photos & Remote Assets:** Replace `filter_preview_source*.webp` with Pixelora-owned photography, audit `image_toolbox_universal_bold.gz`, and self-host/verify upstream HuggingFace ONNX model licenses (`HF_BASE_URL`) before enabling remote downloads commercially.
6. **Configurable Placeholders:** Replace `PUBLISHER_WEBSITE`, `SUPPORT_EMAIL`, and `PRIVACY_POLICY_URL` in `Constants.kt` with live production URLs/email before Play Store submission.
