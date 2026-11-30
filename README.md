<div align="center">
<img src="./fastlane/metadata/android/en-US/images/icon.svg" width="120" alt="Pixelora Studio Icon" />

# Pixelora Studio

**Privacy-first commercial Android image & document studio**

Package ID: `com.ganeshkarthick.pixelora` • Publisher: **Ganesh Karthick** • Minimum SDK: **API 24** • Target SDK: **API 37**

</div>

---

## Overview

**Pixelora Studio** (`Pixelora`) is a modern, Material 3 white-label Android image and document studio built on a Deep Violet, Electric Purple, and Charcoal aesthetic. It combines local-first photo compression, exact pixel resizing, passport/ID and digital signature presets, PDF creation and editing, OCR, background removal, watermarking, and EXIF privacy controls without invasive ads or default tracking.

---

## Key Capabilities

- **Target KB Compression & Quick Size Presets:** Compress images to exact KB limits with one-tap `20 KB` – `1 MB` portal presets (`feature:weight-resize`).
- **Exact Pixel Resizing & Document Presets:** Resize by exact pixel dimensions with one-tap Passport (`413×531`), US Visa (`600×600`), Exam ID (`200×230`), and Digital Signature (`300×100`, `140×60`, `400×177`) profiles (`core:domain`, `core:ui`, `feature:resize-convert`).
- **Passport & Signature Crop Ratios:** Built-in `7:9` (35×45 mm), `3:1`, and `7:3` crop aspect ratios (`DomainAspectRatio`).
- **PDF & Document Studio:** Images-to-PDF, PDF-to-Images, merge, split, compress, watermark, protect/unlock, and document scanning.
- **Batch Processing:** Multi-image resizing, format conversion, renaming, watermarking, and EXIF stripping.
- **Format Conversion:** JPEG, PNG, WebP, AVIF, JPEG XL (JXL), HEIC/HEIF, TIFF, QOI, ICO, GIF, and APNG.
- **Privacy & EXIF Management:** View, edit, or strip all EXIF/XMP/GPS metadata locally on-device.
- **Offline OCR & Background Removal:** Local Tesseract OCR and ONNX (`u2netp.onnx`) background removal.

---

## Build Flavors

| Feature | `foss` Flavor | `market` Flavor |
|---|---|---|
| Telemetry / Firebase | None | Opt-in only (disabled by default; requires own `google-services.json`) |
| QR Scanner | ZXing (`quickie-foss`) | ML Kit (`quickie-bundled`) |
| Background Remover | ONNX (`u2netp.onnx`) | ML Kit + ONNX |
| Document Scanner | OpenCV | ML Kit + OpenCV |

---

## Documentation

- [`PRODUCTION_TODO.md`](PRODUCTION_TODO.md) — Phase-by-phase progress and pre-launch release blockers
- [`docs/COMMERCIAL_LICENSE_AUDIT.md`](docs/COMMERCIAL_LICENSE_AUDIT.md) — Third-party licenses, bundled fonts, models, and copyleft blockers
- [`docs/DEPENDENCY_AUDIT.md`](docs/DEPENDENCY_AUDIT.md) — Full library inventory from `gradle/libs.versions.toml`
- [`docs/WHITE_LABEL_CHANGES.md`](docs/WHITE_LABEL_CHANGES.md) — Complete branding, theme, UI, and feature changelog
- [`docs/PRIVACY_AUDIT.md`](docs/PRIVACY_AUDIT.md) — Permissions justification, network features, Data Safety draft, and Privacy Policy requirements
- [`docs/RELEASE_GUIDE.md`](docs/RELEASE_GUIDE.md) — Keystore generation, signing configuration, and APK/AAB build commands
- [`docs/PLAY_STORE_CHECKLIST.md`](docs/PLAY_STORE_CHECKLIST.md) — Paid release setup (₹50 / ₹30 launch sale) and Play Console compliance checklist

---

## Building Locally

Requires **JDK 21** (`JAVA_HOME`) and **Android SDK API 37** (`ANDROID_HOME`). See [`docs/RELEASE_GUIDE.md`](docs/RELEASE_GUIDE.md) for signing setup.

```bash
# Run core unit tests
./gradlew :core:domain:testFossDebugUnitTest :core:settings:testFossDebugUnitTest :core:data:testFossDebugUnitTest :feature:settings:testFossDebugUnitTest

# Build Debug APK
./gradlew :app:assembleFossDebug

# Build Release AAB (with release signing configured)
./gradlew :app:bundleFossRelease
```

---

## Upstream Attribution & License

Pixelora Studio is a derivative work based on **[ImageToolbox](https://github.com/T8RIN/ImageToolbox)** by **Malik Mukhametzyanov (`T8RIN`)**, licensed under the **Apache License, Version 2.0**.

- See [`LICENSE`](LICENSE) for the full Apache 2.0 license text.
- See [`NOTICE`](NOTICE) for required copyright and modification notices.
- Review [`docs/COMMERCIAL_LICENSE_AUDIT.md`](docs/COMMERCIAL_LICENSE_AUDIT.md) for copyleft dependencies and assets that must be resolved before commercial distribution.
