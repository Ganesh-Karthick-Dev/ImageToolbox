# Privacy, Permissions & Data Safety Audit — Pixelora Studio

> **Application:** Pixelora Studio (`com.ganeshkarthick.pixelora`)
> **Publisher:** Ganesh Karthick
> **Support Email (Placeholder):** `support@pixelora.example.com`
> **Privacy Policy URL (Placeholder):** `https://pixelora.example.com/privacy`

---

## 1. Core Privacy Architecture

Pixelora Studio is designed as a **local-first image and document studio**:
- **Offline Image & PDF Processing:** Compression, exact resizing, cropping, format conversion, EXIF stripping, watermarking, PDF creation/editing, Tesseract OCR, and ONNX background removal run locally on the user's device.
- **No Advertising SDKs:** `AD_ID` and `ACCESS_ADSERVICES_AD_ID` are explicitly removed in `app/src/main/AndroidManifest.xml` (`tools:node="remove"`), and `READ_PHONE_STATE` is stripped.
- **Analytics & Crashlytics Disabled by Default:**
  - `app/src/main/AndroidManifest.xml` sets `firebase_crashlytics_collection_enabled = false` and `firebase_analytics_collection_enabled = false`.
  - `SettingsState.Default` sets `allowCollectCrashlytics = false` and `allowCollectAnalytics = false`.
  - The `foss` flavor compiles zero Firebase/GMS libraries (`core/crash/src/foss` is a complete no-op stub).

---

## 2. Network-Dependent Features Inventory

All network requests are strictly user-initiated or opt-in:

| Feature / Component | Endpoint / Service | Data Sent | Purpose & Disclosure |
|---|---|---|---|
| **Load Image from Net** (`feature:load-net-image`) | User-provided image URL | HTTP GET to user-entered URL | Downloads an image URL explicitly entered by the user. |
| **Link Previews** (`SettingsState.isLinkPreviewEnabled`) | User-provided URL metadata | HTTP GET for OpenGraph/meta tags | Optional URL preview inside link-supported screens; toggleable in Settings. |
| **On-Demand AI / OCR / Search Models** (`core:data/remote`) | `RES_BASE_URL` / `HF_BASE_URL` / Tesseract tessdata | HTTP GET for model weights | Downloads optional local models (LaMa, RealESRGAN, PaddleOCR, Tesseract, CLIP) only when user clicks Download or enables Semantic Search. |
| **Emoji Kitchen Assets** (`feature:emoji-kitchen`) | `EMOJI_KITCHEN_HOME_URL` | HTTP GET | Downloads sticker assets only when user downloads the pack. |
| **Firebase Analytics / Crashlytics** (`market` flavor only) | Google Firebase | Crash stack traces / screen telemetry **only if** user enables opt-in switches | Disabled by default (`false`). Absent entirely in `foss` builds. |

> [!NOTE]
> **Transport Security (Hardened in Phase 8):** `app/src/main/AndroidManifest.xml` explicitly sets `android:usesCleartextTraffic="false"`. Only HTTPS image URLs and model/asset downloads are permitted unless a narrow `network_security_config.xml` exception is later introduced.

---

## 3. Android Permissions Audit (`app/src/main/AndroidManifest.xml`)

| Permission | Status | Justification & Play Store Scoped Storage Alignment |
|---|---|---|
| `READ_MEDIA_IMAGES` (API 33+) | **Retained** | Read user photos in the embedded gallery picker and batch tools. Prefer Android Photo Picker (`PickVisualMedia`) wherever full gallery browsing is not required. |
| `READ_MEDIA_VISUAL_USER_SELECTED` (API 34+) | **Retained** | Supports Android 14+ partial/selected photo access cleanly. |
| `READ_EXTERNAL_STORAGE` | **Scoped (`maxSdkVersion="32"`)** | Legacy read access strictly capped to Android 12 (API 32) and below. |
| `WRITE_EXTERNAL_STORAGE` | **Scoped (`maxSdkVersion="29"`)** | Legacy write access strictly capped to Android 10 (API 29) and below; Android 11+ uses MediaStore & SAF. |
| `MANAGE_EXTERNAL_STORAGE` | **REMOVED (Phase 8)** | Removed to comply with Google Play All Files Access policy; `ContextUtils.isExternalStorageManagerUnavailable()` automatically falls back to Scoped Storage / SAF / Photo Picker. |
| `ACCESS_MEDIA_LOCATION` | **Retained** | Preserves or strips GPS EXIF tags accurately when reading original photos. |
| `CAMERA` | **Retained** | Optional runtime permission to capture photos directly into editing/scanning tools. |
| `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_DATA_SYNC` | **Retained (`dataSync` on `KeepAliveForegroundService`)** | Declared on `KeepAliveForegroundService` (`core/data/src/main/AndroidManifest.xml`, `exported="false"`) to prevent OS termination during long-running local batch image exports. |
| `FOREGROUND_SERVICE_MEDIA_PROJECTION` & `PROJECT_MEDIA` | **REMOVED (Phase 8)** | Removed because the app does not perform MediaProjection screen capture. |
| `READ_CONTACTS` | **REMOVED (Phase 8)** | Removed from manifest; `ContactPickerButton` checks `isPermissionDeclared(READ_CONTACTS)` and hides contact import so vCard/Phone/SMS QR tools remain manual-input without sensitive permissions. |
| `INTERNET` & `ACCESS_NETWORK_STATE` | **Retained** | User-initiated HTTPS URL image loading, optional model downloads, and optional opt-in Firebase (`market` only). |

---

## 4. Google Play Data Safety Questionnaire Draft

*Applies to `foss` commercial build (recommended) or `market` build with Firebase opt-in disabled by default:*

- **Does your app collect or share any of the required user data types?**
  - **If shipping `foss` flavor (no Firebase SDK):** **No** (no user data is collected or transmitted to developer or third-party servers; all image editing occurs on-device).
  - **If shipping `market` flavor with Firebase SDK linked:** Declare optional **App activity / Crash logs & Diagnostics** collected *only if user opts in* (or remove Firebase SDKs entirely to declare **No data collected**).
- **Is all user data collected by your app encrypted in transit?** Yes (HTTPS for model downloads / Firebase; recommend setting `usesCleartextTraffic="false"`).
- **Do you provide a way for users to request that their data be deleted?** Yes (local app data/history/models can be cleared in Settings -> Storage / Usage Statistics; no cloud account exists).
- **Advertising ID declaration:** **No** (`AD_ID` removed via manifest).

---

## 5. Privacy Policy Requirements (`https://pixelora.example.com/privacy`)

Before Play Store submission, publish a live Privacy Policy at `PRIVACY_POLICY_URL` containing:
1. Developer/Publisher identity (**Ganesh Karthick**) and contact email (`SUPPORT_EMAIL`).
2. Statement that **photos, PDFs, signatures, ID photos, and OCR text are processed locally on-device** and never uploaded to Pixelora servers.
3. Disclosure of optional network features (user-entered URL image loading, optional on-demand model downloads from configured repositories, and opt-in diagnostics if `market` build includes Firebase).
4. Explanation of requested permissions (Photos/Media, Camera, Notification on Android 13+ for batch progress).
5. Children's privacy notice (not directed at children under 13) and effective date.
