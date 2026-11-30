# Third-Party Dependency Inventory — Pixelora Studio

Source of truth: [`gradle/libs.versions.toml`](../gradle/libs.versions.toml), [`build.gradle.kts`](../build.gradle.kts), and module `build.gradle.kts` files.

| Category | Artifact / Module | Version | Flavor Scope | License | Commercial Status |
|---|---|---|---|---|---|
| **AndroidX / Jetpack** | `androidx.core:core-ktx`, `appcompat`, `activity-compose`, `documentfile`, `work-runtime-ktx`, `lifecycle-process`, `core-splashscreen`, `datastore-*`, `graphics-path`, `fragment-compose`, `pdf-viewer-fragment`, `palette` | Catalog versions | All | Apache-2.0 | Safe |
| **Compose / Material 3** | `androidx.compose.*`, `material3`, `material3-window-size-class`, `com.google.android.material:material`, `material-kolor` | `1.13.0` / `1.5.0` / `5.0.1` | All | Apache-2.0 / MIT | Safe |
| **DI / Architecture / Navigation** | `com.google.dagger:hilt-android`, `com.arkivanov.decompose:decompose`, `extensions-compose` | `2.60.1` / `3.6.2` | All | Apache-2.0 | Safe |
| **Kotlin / Serialization / Coroutines** | `kotlin-*`, `kotlinx-serialization-json`, `kotlinx-collections-immutable` | `2.4.21` / `1.13.0` / `0.5.2` | All | Apache-2.0 | Safe |
| **Networking / Media Loading** | `io.ktor:ktor-client-okhttp`, `ktor-client-logging`, `io.coil-kt.coil3:*`, `com.hashsequence:coil-resvg` | `3.6.1` / `3.6.3` / `1.1.2` | All | Apache-2.0 / MIT | Safe |
| **JSON / HTML / Markdown** | `com.squareup.moshi:moshi-kotlin`, `moshi-adapters`, `org.jsoup:jsoup`, `org.commonmark:commonmark`, `snowball-stemmer` | `1.15.2` / `1.24.1` / `0.33.0` | All | Apache-2.0 / MIT / BSD | Safe |
| **Image Codecs & Filters** | `io.github.awxkee:avif-coder`, `jxl-coder`, `jxl-coder-libjxl`, `com.github.awxkee:aire`, `jpegli-coder` | `3.0.2` / `2.6.2` / `0.18.1` / `1.0.2` | All | Apache-2.0 / BSD-3-Clause | Safe (check `jxl-coder` transitive patents/BSD notices) |
| **PDF & Barcodes** | `com.tom-roush:pdfbox-android`, `com.google.zxing:core` | `2.0.27.0` / `3.5.4` | All | Apache-2.0 | Safe |
| **QR Scanner** | `com.github.T8RIN.QuickieExtended:quickie-foss` | `1.19.0` | `foss` | Apache-2.0 | Safe |
| **QR Scanner** | `com.github.T8RIN.QuickieExtended:quickie-bundled` | `1.19.0` | `market` | Apache-2.0 + Google ML Kit ToS | Safe for Google Play |
| **OCR & Vision / ML** | `cz.adaptech.tesseract4android:tesseract4android` | `4.9.0` | All | Apache-2.0 | Safe |
| **OCR & Vision / ML** | `org.opencv:opencv` | `5.1.0` | All | Apache-2.0 | Safe |
| **OCR & Vision / ML** | `com.microsoft.onnxruntime:onnxruntime-android`, `com.github.T8RIN:OnnxRuntimeGenAIAndroid` | `1.32.0` / `0.17.0` | All | MIT | Safe |
| **ML Kit (Google Play)** | `play-services-mlkit-document-scanner`, `segmentation-selfie`, `play-services-mlkit-subject-segmentation` | `16.0.0*` | `market` | Google APIs Terms of Service | Safe for Google Play |
| **Play Services & Firebase** | `play:app-update*`, `play:review-ktx`, `firebase-crashlytics`, `firebase-analytics` | `2.1.0` / `2.0.2` / `BoM 35.2.0` | `market` only (excluded from `foss`; plugin gated by real `google-services.json`) | Google APIs Terms of Service / Apache-2.0 | Safe (`foss` excludes all; supply own `google-services.json` for `market`) |
| **Cryptography** | `org.bouncycastle:bcpkix-jdk18on`, `bcprov-jdk18on`, `bcutil-jdk18on` | `1.87` | All | MIT (BouncyCastle) | Safe |
| **Archives** | `org.apache.commons:commons-compress`, `org.tukaani:xz`, `toolbox-archiveBrotli` | `1.28.0` / `1.12` / `8.4.1` | All | Apache-2.0 / 0BSD / MIT | Safe |
| **Archives (Review)** | `me.zhanghai.android.libarchive:library` | `1.1.7` | All | Apache-2.0 wrapper; `libarchive` BSD + optional codecs | **Verify native codecs** |
| **Archives (Review)** | `com.github.junrar:junrar` | `8.1.2` | `market` | UnRAR License | **Review / consider removing** |
| **UI Helpers & Shapes** | `com.mikepenz:aboutlibraries-compose-m3`, `com.github.LottieFiles:dotlottie-android`, `reorderable`, `konfetti-compose`, `squircle-shape-android`, `capsule`, `backdrop`, `flinger`, `shadow-gadgets`, `ComposeShadowsPlus`, `LazyColumnScrollbar`, `compose-highlight`, `ComposeFadingEdges`, `Trickle`, `KotlinEvaluator` | Catalog versions | All | Apache-2.0 / MIT / ISC | Safe |
| **Removed Copyleft** | ~~`com.github.T8RIN.ImageToolboxLibs:djvu-coder`~~ | `8.4.1` | **Removed** | **GPL-2.0** (DjVuLibre) | **REMOVED in Phase 8** (`libs.versions.toml`, `:core:data`, `ImageLoaderModule`, `ImageFormatTips`) |
| **Copyleft Blocker** | `com.github.T8RIN.ImageToolboxLibs:gmic` | `8.4.1` | `:feature:filters`, `:feature:texture-generation` | **CeCILL-2.1** (G'MIC) | **OPEN BLOCKER — Remove/replace filters & textures before proprietary release** |
| **Copyleft Conditional** | `com.github.T8RIN.ImageToolboxLibs:raw-coder` | `8.4.1` | `:core:data` | **LGPL-2.1 / CDDL-1.0** (LibRaw) | **Conditional — Audit / isolate or remove** |
| **ImageToolboxLibs Suite** | `gpuimage`, `androidwm`, `gif-converter`, `apng`, `jp2decoder`, `qoi-coder`, `awebp`, `psd`, `fast-noise`, `histogram`, `advanced-crop`, `exif`, `jhlabs`, `tiff-coder`, `fractal-engine` | `8.4.1` | All | Mixed Apache-2.0 / BSD / MIT / LGPL upstream libraries | **Verify each native wrapper notice in `ImageToolboxLibs`** |
| **Testing & Static Analysis** | `junit`, `kotlin-test`, `androidx.test.*`, `espresso-core`, `uiautomator`, `benchmark-macro-junit4`, `detekt-*` | Catalog versions | Test / Build | EPL / Apache-2.0 / MIT | Not shipped in release APK/AAB |
