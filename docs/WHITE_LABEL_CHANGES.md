# White-Label Transformation Log — ImageToolbox to Pixelora Studio

All source modifications performed on branch `feature/pixelora-white-label` while preserving upstream Apache 2.0 attribution and file copyright headers.

---

## 1. Brand & Product Identity
- **App Name:** `Pixelora Studio`
- **Short / Launcher Name:** `Pixelora`
- **Application ID:** `com.ganeshkarthick.pixelora` (`.debug` suffix for debug builds)
- **FileProvider Authority:** `com.ganeshkarthick.pixelora.fileprovider` (`.debug` suffix for debug builds)
- **Output Folder:** `Documents/Pixelora` (`SavingFolder.kt`, `strings.xml`)
- **Default Filename Prefix:** `Pixelora` (`SettingsState.kt`, `strings.xml`)
- **EXIF Software / Parameter Prefix:** `Pixelora Studio <version> (<code>)` and `Pixelora parameters: ` (`AndroidFileController.kt`)
- **Backup & Template Extensions:** `.pixelora_backup`, `.pixelora_template` (`Constants.kt`)
- **Custom Intent MIME Types:** Added `application/x-pixelora-project` and `application/x-pixelora-collage` alongside upstream project MIME types for compatibility (`app/src/main/AndroidManifest.xml`).

---

## 2. Build, Signing & Firebase Isolation
- Updated [`app/build.gradle.kts`](../app/build.gradle.kts):
  - Set `applicationId = "com.ganeshkarthick.pixelora"`.
  - Configured `archivesName = "pixelora-studio-${android.defaultConfig.versionName}"`.
  - Updated `debug` and `release` `resValue`s for `app_launcher_name` and `file_provider`.
  - Added reproducible `release` signing configuration reading from `PIXELORA_KEYSTORE_*` environment variables or gitignored `keystore.properties`.
- Updated [`build-logic/convention/src/main/kotlin/ImageToolboxApplicationPlugin.kt`](../build-logic/convention/src/main/kotlin/ImageToolboxApplicationPlugin.kt) and [`app/build.gradle.kts`](../app/build.gradle.kts) so `com.google.gms.google-services` and `com.google.firebase.crashlytics` plugins/tasks only activate when `gmsEnabled == true` AND a real local `google-services.json` exists.
- Deleted upstream/placeholder `app/src/market/debug/google-services.json` and `app/src/market/release/google-services.json` files and added `google-services.json` / `**/google-services.json` to [`.gitignore`](../.gitignore).
- Guarded `AnalyticsManagerImpl.kt` (`core:crash` `market`) with `runCatching` so missing Firebase initialization never crashes.

---

## 3. Visual Branding, Icons & Settings Cleanup
- Redesigned vector icons with the **Pixelora Studio** hexagonal lens/prism emblem:
  - `core/resources/src/main/res/drawable/ic_launcher_foreground.xml`
  - `core/resources/src/main/res/drawable/ic_launcher_monochrome_24.xml`
  - `core/resources/src/main/res/drawable/ic_notification_icon.xml`
  - `core/resources/src/main/res/drawable/ic_logo_animated.xml`
  - `core/resources/src/main/res/drawable-v31/ic_logo_animated.xml`
  - `fastlane/metadata/android/en-US/images/icon.svg`
- Updated `AuthorSettingItem.kt` and `AuthorLinksSheet.kt`:
  - Replaced upstream developer photo (`R.drawable.avatar`) with the Pixelora Studio emblem.
  - Added configurable Website (`PUBLISHER_WEBSITE`), Support Email (`SUPPORT_EMAIL`), GitHub, and **Open Source Attribution** (`Based on ImageToolbox by Malik Mukhametzyanov (T8RIN) • Apache 2.0`).
- Removed upstream personal donation (`Setting.Donate`), Russian partner promo (`Setting.FreeSoftwarePartner`), and upstream Telegram channels (`Setting.TelegramGroup`, `Setting.TelegramChannel`) from `SettingsGroup.kt`.
- Updated privacy & commercial defaults in `SettingsState.Default`:
  - `allowCollectCrashlytics = false`, `allowCollectAnalytics = false`, `showUpdateDialogOnStartup = false`, `allowBetas = false`, `isTelegramGroupOpened = true`.
- Guarded `RootComponent.kt` (`_showTelegramGroupDialog = false`), `DonateContainerContent.kt` (filter blank URLs), `DonateDialog.kt`, and `strings.xml` (`image_toolbox_in_telegram`, `wallpapers_export_not_avaialbe`, `help_tip_setting_free_software_partner_step_2`) so no upstream Telegram/donation popups or ImageToolbox copy appear in UI.

---

## 4. UI/UX Redesign (Deep Violet, Electric Purple & Charcoal)
- Updated splash/adaptive icon palette in `values/colors.xml` (`#6D28D9` / `#FFFFFF`) and `values-night/colors.xml` (`#13111C` / `#C084FC`).
- Updated `defaultColorTuple` in `UiSettingsState.kt` (`#7C3AED` / `#8B5CF6` primary, `#A855F7` secondary, `#D946EF` tertiary, `#13111C` charcoal surface) and placed Pixelora's violet tuple first in `ColorTupleDefaults.kt`.
- Set dark charcoal studio defaults (`NightMode.Dark`, `isDynamicColors = false`, `screensSearchEnabled = true`, `showFavoriteToolsInGroupedMode = true`, `snowfallMode = SnowfallMode.Disabled`, `emojisCount = 0`).
- Created `PixeloraHeroDashboardCard.kt` and integrated it at the top of `ScreenPreferenceSelection.kt` with **Import & Edit Photos**, instant search trigger, and 8 commercial quick-action chips.

---

## 5. Product Differentiation & Unit Tests
- Added `PassportAndId` and `SignatureAndDocument` platforms + 8 standard presets (`413×531`, `600×600`, `213×213`, `200×230`, `300×100`, `140×60`, `400×177`, `200×200`) to `BuiltInImageExportProfile.kt` and mapped their icons in `ImageExportProfileSelector.kt`.
- Added Passport (`7:9`) and Signature (`3:1`, `7:3`) aspect ratios to `DomainAspectRatio.defaultList`.
- Added one-tap Target KB quick presets (`20 KB` – `1 MB`) in `WeightResizeContent.kt`.
- Added one-tap exact pixel dimension presets in `ResizeImageField.kt`.
- Updated `BuiltInImageExportProfileTest.kt` and added `DomainAspectRatioTest.kt`.

---

## 6. Commercial Release Hardening (Phase 8)
- Removed GPL-2.0 `toolbox-djvuCoder` from `gradle/libs.versions.toml`, `core/data/build.gradle.kts`, `ImageLoaderModule.kt`, and `ImageFormatTips.kt`.
- Deleted 11 non-commercial / unlicensed / trademarked / CC BY-SA 3.0 fonts from `core/resources/src/main/res/font/`, `FontTypeMappings.kt`, and `UiFontFamily.kt`, with legacy ordinals mapped safely to `DomainFontFamily.System` in `DomainFontFamily.kt`.
- Hardened `app/src/main/AndroidManifest.xml`: removed `MANAGE_EXTERNAL_STORAGE`, `READ_CONTACTS` (`ContactPickerButton` guarded with `isPermissionDeclared`), `FOREGROUND_SERVICE_MEDIA_PROJECTION`, and `PROJECT_MEDIA`; capped `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`) and `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion="29"`); set `android:usesCleartextTraffic="false"`.

---

## 7. Final Fast-Track Launch Prep (Remaining Blockers Removed)
- Removed CeCILL-2.1 `toolbox-gmic` from `gradle/libs.versions.toml`, `feature/filters`, and `feature/texture-generation`; deleted 166 G'MIC `*Filter.kt` files + `GMICFilterTransformation.kt`; implemented pure Kotlin `DisplacementFilter` and procedural Kotlin replacements for `OrganicFibers`, `GmicReactionDiffusion`, and `Truchet` textures.
- Removed LGPL-2.1/CDDL-1.0 `toolbox-rawCoder` from `gradle/libs.versions.toml`, `core/data`, `feature/settings`, `ImageLoaderModule`, `AndroidImageGetter`, `AndroidImageTransformer`, and `RawDevelopSettingsCard`; deleted `RawUtils.kt`.
- Removed UnRAR `junrar` from `gradle/libs.versions.toml`, `lib/archive/build.gradle.kts`, and `lib/archive/src/market/.../RarEngine.kt` (delegates to BSD `libarchive`).
- Replaced `avatar.webp` and `filter_preview_source*.webp` with Pixelora Studio first-party assets, and generated `fastlane/metadata/android/en-US/images/` (`icon.png`, `featureGraphic.png`, 4 `phoneScreenshots/*.png`, `changelogs/`).
- Cleared remote HuggingFace/GitHub endpoints (`RES_HOST`, `LENS_PROFILES_LINK`, `RES_BASE_URL`, `HF_BASE_URL`, `EMOJI_KITCHEN_HOME_URL`) in `Constants.kt`; gated `NeuralModel`, `InitNeuralTool`, `AndroidFontLibrary`, `AndroidRemoteResourcesStore`, `AutoEraseBackgroundCardState` (`u2netp.onnx` default only), `RecognitionEngineSelector` (`Tesseract` only), `LensProfilesLinkItem`, and `EmojiKitchen` links; removed Boosty link in `.github/FUNDING.yml`.
- Updated [`.github/workflows/android_foss.yml`](../.github/workflows/android_foss.yml) to run unit tests, build FOSS debug/release APKs and FOSS release AAB, verify SHA-256 checksums, and apply optional CI keystore secrets on JDK 21 + Android SDK 37.
