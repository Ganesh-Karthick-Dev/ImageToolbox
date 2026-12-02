# Commercial License & Asset Audit — Pixelora Studio

> **Scope:** Full repository audit of `ImageToolbox` (forked at `4.3.0-rc03`, `versionCode 280`) prior to commercial Google Play distribution as **Pixelora Studio** (`com.ganeshkarthick.pixelora`).
> **Audit Policy:** Nothing is assumed to be Apache 2.0 solely because of the root `LICENSE` file. Unverified or copyleft-restricted dependencies and assets are explicitly flagged as **Release Blockers**.

---

## 1. Root License & Upstream Attribution Obligations

- **Root License:** Apache License, Version 2.0 (`LICENSE`).
- **Original Copyright Owner:** `T8RIN (Malik Mukhametzyanov)` — Copyright (c) 2022–2026.
- **Commercial Redistribution:** Permitted under Apache 2.0 (Section 2 & Section 9), provided we satisfy Section 4:
  1. **4(a):** Include a copy of the Apache 2.0 `LICENSE` with the distribution.
  2. **4(b):** Carry prominent modification notices in modified files/distribution.
  3. **4(c):** Retain all upstream copyright, patent, trademark, and attribution notices in source files (no copyright headers removed).
  4. **4(d):** Include a readable `NOTICE` file (`NOTICE` added at repository root and surfaced via About / Open Source Licenses).
  5. **Section 6 (Trademarks):** Do not use "ImageToolbox", "Image Toolbox", or "T8RIN" branding as our product identity. Only use upstream names as required to describe the origin of the work and in `NOTICE`.

---

## 2. Gradle Modules & Build Variants Audit

### Module Inventory (`settings.gradle.kts`)
- **Application module:** `:app`
- **Core modules (10):** `:core:settings`, `:core:resources`, `:core:data`, `:core:domain`, `:core:ui`, `:core:games`, `:core:di`, `:core:crash`, `:core:ksp`, `:core:utils`, `:core:filters`
- **Feature modules (71):** `:feature:main`, `:feature:root`, `:feature:resize-convert`, `:feature:weight-resize`, `:feature:crop`, `:feature:pdf-tools`, `:feature:erase-background`, `:feature:recognize-text`, `:feature:watermarking`, `:feature:format-conversion`, `:feature:edit-exif`, `:feature:delete-exif`, `:feature:settings`, `:feature:libraries-info`, and 57 additional specialized editing/utility modules.
- **Internal library modules (18):** `:lib:neural-tools`, `:lib:collages`, `:lib:ascii`, `:lib:opencv-tools`, `:lib:documentscanner`, `:lib:snowfall`, `:lib:curves`, `:lib:dynamic-theme`, `:lib:palette`, `:lib:modalsheet`, `:lib:qrose`, `:lib:cropper`, `:lib:colors`, `:lib:gesture`, `:lib:image`, `:lib:zoomable`, `:lib:fast-scroller`, `:lib:archive`.
- **Verification modules (2):** `:benchmark`, `:instrumentation-tests`.

### Build Flavors (`foss` vs `market`)
Defined in `app/build.gradle.kts` and `build-logic/convention/src/main/kotlin/com/t8rin/imagetoolbox/ConfigureKotlinAndroid.kt`:

| Capability | `foss` Flavor | `market` Flavor |
|---|---|---|
| Google Services / GMS | Disabled (`gmsEnabled = false`) | Enabled (`gmsEnabled = true`) |
| QR Code Scanner | `quickie-foss` (ZXing) | `quickie-bundled` (ML Kit) |
| Background Remover | ONNX (`u2netp.onnx` in `:lib:neural-tools`) | ML Kit Subject & Selfie Segmentation + ONNX |
| Document Scanner | OpenCV (`:lib:documentscanner`) | ML Kit Document Scanner + OpenCV |
| RAR Extraction | Disabled (no `junrar`) | `com.github.junrar:junrar` |
| Firebase Crashlytics & Analytics | No-op stub (`core/crash/src/foss`) | Firebase SDK (`core/crash/src/market`) |
| Google Play In-App Review / Update | Excluded / No-op | `play:review-ktx`, `play:app-update-ktx` |

**Build Types:** `debug` (`.debug` suffix), `release` (R8 minification + resource shrinking + `OptimizeReleaseApksTask`), `benchmark` (release copy signed with debug key).

---

## 3. Release Blockers — Dependencies & Assets Requiring Resolution Before Paid Launch

> [!CAUTION]
> The items below have copyleft licenses, proprietary brand trademarks, or unverified redistribution rights. **Do not publish a closed-source commercial APK/AAB containing these components without legal clearance or removal.**

### 3.1 Copyleft / Restricted Native & Java Dependencies

| Dependency (`libs.versions.toml`) | Module Usage | Underlying Upstream / License | Status & Required Action |
|---|---|---|---|
| `com.github.T8RIN.ImageToolboxLibs:djvu-coder` (`8.4.1`) | ~~`:core:data`~~ | Wraps **DjVuLibre** (**GPL-2.0**) | **REMEDIATED (Removed in Phase 8):** Removed from `gradle/libs.versions.toml`, `core/data/build.gradle.kts`, `ImageLoaderModule.kt`, and `ImageFormatTips.kt`. |
| `com.github.T8RIN.ImageToolboxLibs:gmic` (`8.4.1`) | ~~`:feature:filters`~~, ~~`:feature:texture-generation`~~ | Wraps **G'MIC** (**CeCILL-2.1**) | **REMEDIATED (Removed in Launch Prep):** Removed `toolbox-gmic` from `gradle/libs.versions.toml`, `feature/filters`, and `feature/texture-generation`. Deleted 166 G'MIC `*Filter.kt` implementations + `GMICFilterTransformation.kt`, rewrote `DisplacementFilter` in pure Kotlin bitmap sampling, and replaced G'MIC textures (`OrganicFibers`, `GmicReactionDiffusion`, `Truchet`) with pure Android Canvas/Bitmap generators. |
| `com.github.T8RIN.ImageToolboxLibs:raw-coder` (`8.4.1`) | ~~`:core:data`~~, ~~`:feature:settings`~~ | Wraps **LibRaw** (**LGPL-2.1 / CDDL-1.0**) | **REMEDIATED (Removed in Launch Prep):** Removed `toolbox-rawCoder` from `gradle/libs.versions.toml`, `:core:data`, and `:feature:settings`; deleted `RawUtils.kt` and removed `RawDecoder` / `isRawUri` / `readRawInfo` hooks so zero LGPL/CDDL LibRaw binaries ship in Pixelora Studio. |
| `me.zhanghai.android.libarchive:library` (`1.1.7`) | `:lib:archive` | Apache-2.0 JNI wrapper + `libarchive` (**BSD-2-Clause**) | **RETAINED (Verify Native Binary Config):** Wrapper & `libarchive` core are Apache-2.0 / BSD-2-Clause; transitive `commons-compress` (Apache-2.0) and `xz` (0BSD/Public Domain) are permissive. Note: local host has no Gradle cache/JDK to inspect the downloaded `.aar` native `.so` symbol table directly — verify in CI/local APK analyzer that no GPL/LZO optional codec is linked, or strip unused codecs if needed. |
| `com.github.junrar:junrar` (`8.1.2`) | ~~`:lib:archive` (`market` only)~~ | **UnRAR License** | **REMEDIATED (Removed in Launch Prep):** Removed `junrar` from `gradle/libs.versions.toml`, `lib/archive/build.gradle.kts`, and `market` `RarEngine.kt` (now delegates to `libarchive` like `foss`). |
| `com.github.T8RIN.ImageToolboxLibs:*` (`8.4.1`) | `:core:data`, `:feature:filters` | Wrapper repo (`T8RIN/ImageToolboxLibs`) | **AUDIT REQUIRED ON BINARY DOWNLOAD:** Confirm transitive native codecs bundled inside retained `ImageToolboxLibs:*` `.aar` artifacts (`gpuimage`, `androidwm`, `gif-converter`, `apng`, `jp2decoder`, `qoi-coder`, `awebp`, `psd`, `fast-noise`, `histogram`, `advanced-crop`, `exif`, `jhlabs`, `tiff-coder`, `archive-brotli`, `fractal-engine`) once resolved by Gradle in CI (e.g., check if `libheif`/`x265` or LGPL codecs are statically/dynamically linked). |

### 3.2 Bundled Fonts (`core/resources/src/main/res/font/`)

Every bundled `.ttf` file's embedded OpenType `name` table (Name IDs `0` Copyright, `1` Family, `13` License Description, `14` License URL) was inspected directly in Python. **11 problematic font files were deleted in Phase 8** (with legacy saved ordinals mapped safely to `DomainFontFamily.System`), leaving **18 verified commercial-safe font files**:

#### Retained & Verified Commercial-Safe (18 `.ttf` Files)
1. `bad_script_regular.ttf` — SIL Open Font License 1.1 (`http://scripts.sil.org/OFL`, Cyreal 2011)
2. `caveat_regular.ttf` & `caveat_variable.ttf` — SIL Open Font License 1.1 (`http://scripts.sil.org/OFL`, The Caveat Project Authors)
3. `comfortaa_regular.ttf` & `comfortaa_varibale.ttf` — SIL Open Font License 1.1 (`http://scripts.sil.org/OFL`, The Comfortaa Project Authors)
4. `dejavu_regular.ttf` — Bitstream Vera / DejaVu Permissive & Public Domain (`http://dejavu.sourceforge.net/wiki/index.php/License`)
5. `handjet_varibale.ttf` — SIL Open Font License 1.1 (`https://scripts.sil.org/OFL`, The Handjet Project Authors)
6. `jura_variable.ttf` — SIL Open Font License 1.1 (`https://scripts.sil.org/OFL`, The Jura Project Authors)
7. `montserrat_regular.ttf` & `montserrat_variable.ttf` — SIL Open Font License 1.1 (`http://scripts.sil.org/OFL`, The Montserrat Project Authors)
8. `nunito_variable.ttf` — SIL Open Font License 1.1 (`https://scripts.sil.org/OFL`, The Nunito Project Authors)
9. `podkova_variable.ttf` — SIL Open Font License 1.1 (`http://scripts.sil.org/OFL`, The Podkova Project Authors)
10. `ruslan_display_regular.ttf` — SIL Open Font License 1.1 (`http://scripts.sil.org/OFL`, Denis Masharov / Vladimir Rabdu)
11. `tektur_variable.ttf` — SIL Open Font License 1.1 (`https://scripts.sil.org/OFL`, The Tektur Project Authors)
12. `ysabeau_sc_variable.ttf` — SIL Open Font License 1.1 (`https://scripts.sil.org/OFL`, The Ysabeau Project Authors)
13. `axotrel_regular.ttf` — Embedded Name ID 13 states `Open Font License` (`Copyright Piotrkowy 2020`)
14. `tokeely_brookings_regular.ttf` — Embedded Name ID 13 states `Licensed under SIL Open Font License` (`Copyright (c) 2020 by Peter Wiegel`)
15. `unisource_regular.ttf` — Embedded Name ID 13 states `Open Font License` (`Copyright Font Amateur 2018`)

#### Removed Font Blockers (Deleted from Repository in Phase 8)
- `alegreya_sans_regular.ttf` — **CRITICAL BLOCKER REMOVED:** Embedded TTF Name ID 13/14 revealed `Alegreya Sans SFN` by flakke (2023) under **CC BY-NC-SA 3.0** (`http://creativecommons.org/licenses/by-nc-sa/3.0/`), which explicitly **forbids commercial use**.
- `cattedrale_regular.ttf` — **REMOVED:** Embedded Name ID 0 states `Copyright © 2019 by Kadek Mahardika. All rights reserved.` with no open redistribution license.
- `frm32_regular.ttf` — **REMOVED:** Embedded table lists `Anonymous` with no license grant.
- `minecraft_gnu_regular.ttf` — **REMOVED:** FontStruct License + "Minecraft" registered trademark conflict.
- `nokia_pixel_regular.ttf` — **REMOVED:** "Nokia" registered trademark risk.
- `nothing_font_regular.ttf` — **REMOVED:** "Nothing" brand trademark risk.
- `granite_fixed_regular.ttf`, `lcd_moving_regular.ttf`, `lcd_octagon_regular.ttf`, `wopr_tweaked_regular.ttf`, `ztivalia_regular.ttf` — **REMOVED:** Embedded Name ID 14 cites **CC BY-SA 3.0** (`http://creativecommons.org/licenses/by-sa/3.0/`), a ShareAlike copyleft license with unclear APK-bundling derivative terms.

### 3.3 Bundled AI Models, Media & Static Assets

| Asset Path | Purpose | License / Attribution Status |
|---|---|---|
| `lib/neural-tools/src/main/assets/u2netp.onnx` | Offline portrait/subject background removal | **Apache 2.0** (U-2-Net, Xuebin Qin et al.) — Commercial-safe with attribution. |
| `lib/neural-tools/src/main/assets/version-RFB-320.onnx` | Face detection | **MIT** (Linzaer Ultra-Light-Fast-Generic-Face-Detector-1MB) — Commercial-safe. |
| `lib/opencv-tools/src/main/assets/face_detection_yunet_2026may.onnx` | Face detection (OpenCV YuNet) | **MIT** (OpenCV Zoo) — Commercial-safe. |
| `core/resources/src/main/assets/lottie/**` & `svg/**` | Animated/vector emoji assets | **Apache 2.0 / CC-BY 4.0** (Google Noto Emoji / Animated Noto Emoji) — Retain attribution in `NOTICE`. |
| `core/resources/src/main/res/raw/image_toolbox_universal_bold.gz` | Compressed font/glyph pack | Derived from Google/open font pack; verify source glyph licenses before enabling in commercial release. |
| `core/resources/src/main/res/drawable/filter_preview_source*.webp` | Filter preview charts | **REMEDIATED (Launch Prep):** Replaced all 3 files with first-party Pixelora Studio synthetic tonal/color/contrast test charts generated in Python (`PIL`). Remaining `lookup*.webp` HALD LUT tables are pixel color-map lookup arrays. |
| `core/resources/src/main/res/drawable/avatar.webp` | Settings / contributor avatar | **REMEDIATED (Launch Prep):** Replaced file with first-party Pixelora Studio hexagonal prism emblem (`256 × 256` WebP). |
| `feature/code-preview/src/main/assets/code-preview/**` | Highlight.js / Base16 CSS themes | **BSD-3-Clause / MIT** — Commercial-safe with notice. |
| `lib/collages/src/main/assets/collages/layouts.xz` | Collage frame layout definitions | Apache 2.0 (upstream ImageToolbox). |
| `lib/colors/src/main/assets/color_names.json` | Color name dictionary | Verify source (color-names / Wikipedia list); MIT/CC0. |

---

## 4. Network Services, Telemetry & Remote Resource Audit

1. **Firebase Crashlytics & Analytics (`market` flavor only):**
   - Previously enabled by default in `SettingsState.Default` (`allowCollectCrashlytics = true`, `allowCollectAnalytics = true`).
   - **Remediated in Phases 3 & 8:** Both flags default to `false` in `SettingsState.Default` and `AndroidManifest.xml`. All fake/upstream `google-services.json` files have been **removed**, `google-services.json` is gitignored, `ImageToolboxApplicationPlugin.kt` applies Google Services / Crashlytics plugins only when a real local `google-services.json` is present, and `AnalyticsManagerImpl.kt` guards calls with `runCatching`.
2. **Remote Resource & Model Downloads (`Constants.kt`):**
   - **REMEDIATED (Launch Prep):** `RES_HOST`, `LENS_PROFILES_LINK`, `RES_BASE_URL`, `HF_BASE_URL`, and `EMOJI_KITCHEN_HOME_URL` are cleared (`""`) in `Constants.kt`.
   - `InitNeuralTool.kt`, `AndroidRemoteResourcesStore.kt`, `AndroidFontLibrary.kt`, `NeuralModel.kt`, `AutoEraseBackgroundCardState.kt`, `RecognitionEngineSelector.kt`, `EmojiKitchenSetup.kt`, `EmojiKitchenCollectionInfoCard.kt`, and `LensProfilesLinkItem.kt` disable remote downloads from `T8RIN` HuggingFace/GitHub repos in this release.
   - Background removal defaults exclusively to bundled **Apache-2.0 `u2netp.onnx`** (`foss`), excluding downloadable **CC-BY-NC-4.0 `RMBG`** and **AGPL-3.0 `YOLO`**.
   - OCR defaults exclusively to **Apache-2.0 Tesseract** (official `github.com/tesseract-ocr/tessdata*` on-demand language packs), hiding unverified PaddleOCR downloads.
3. **In-App Update Checker:**
   - `showUpdateDialogOnStartup` and `allowBetas` are disabled (`false`) by default in `SettingsState.Default` for Google Play compliance.

---

## 5. Summary of Actions (Completed vs Remaining Verification)

1. ~~Remove `djvu-coder` (GPL-2.0)~~ — **Completed (Phase 8).**
2. ~~Remove `gmic` (CeCILL-2.1)~~ — **Completed (Launch Prep).**
3. ~~Remove `raw-coder` (LibRaw LGPL-2.1/CDDL-1.0) & `junrar` (UnRAR)~~ — **Completed (Launch Prep).**
4. ~~Audit and remove non-commercial / unlicensed / trademarked / CC BY-SA bundled fonts~~ — **Completed (Phase 8)** (11 fonts deleted; 18 OFL-1.1 / Bitstream Vera fonts retained).
5. ~~Replace `avatar.webp` and `filter_preview_source*.webp` with first-party assets~~ — **Completed (Launch Prep).**
6. ~~Disable unverified remote HuggingFace AI / PaddleOCR / RemoteResources downloads~~ — **Completed (Launch Prep).**
7. ~~Remove fake `google-services.json` files and select `foss` for first Play release~~ — **Completed (Phase 8 & Launch Prep).**
8. **CI BINARY CHECK REQUIRED:** Because this local host has no Gradle cache/JDK/Android SDK, inspect the resolved `AboutLibraries` output and `.so`/`.aar` native binary licenses (`libarchive` & `ImageToolboxLibs:*`) once the CI workflow downloads Maven/JitPack dependencies.
