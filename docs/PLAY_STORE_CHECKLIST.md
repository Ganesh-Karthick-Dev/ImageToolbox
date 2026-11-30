# Google Play Store Commercial Launch Checklist — Pixelora Studio

- **App Name:** Pixelora Studio
- **Application ID:** `com.ganeshkarthick.pixelora`
- **Publisher:** Ganesh Karthick

---

## 1. Paid Release & Launch Pricing Setup (₹50 -> ₹30)
> [!IMPORTANT]
> **Never hardcode fake discounts or promotional banners inside app code.** Google Play enforces strict price-transparency rules.

1. In **Google Play Console -> Monetize with Play -> App pricing**:
   - Set the app to **Paid** and configure the base price (e.g., **₹50 INR** in India, auto-converted or custom-priced per country).
2. After the app is published or configured as Paid, create a **Price Sale** in **Google Play Console -> Monetize with Play -> Sales**:
   - Select **App price sale**.
   - Set the discounted launch price (**₹30 INR**), start date, and end date (Google Play allows sales of up to 8 days per campaign window; consult current Play Console rules).
   - Google Play automatically renders the strikethrough original price (`₹50`) and offer price (`₹30`) natively on the Play Store listing.

---

## 2. Legal & License Compliance Blockers
- [x] Remove `com.github.T8RIN.ImageToolboxLibs:djvu-coder` (GPL-2.0) — removed in Phase 8.
- [ ] Remove `com.github.T8RIN.ImageToolboxLibs:gmic` (CeCILL-2.1) or obtain legal sign-off (`:feature:filters` & `:feature:texture-generation`).
- [ ] Audit `raw-coder` (LGPL-2.1/CDDL) and `libarchive` / `junrar` native binaries.
- [x] Remove non-commercial (`CC BY-NC-SA 3.0`), unlicensed/All-Rights-Reserved, trademarked, and `CC BY-SA 3.0` fonts from `core/resources/src/main/res/font/` — 11 fonts removed in Phase 8 after embedded TTF `name` table inspection; 18 OFL-1.1 / DejaVu fonts retained.
- [ ] Replace `filter_preview_source*.webp` with Pixelora-owned photography.
- [ ] Verify root `NOTICE` and Apache 2.0 `LICENSE` attribution remain intact, and verify `AboutLibraries` license screen displays cleanly.

---

## 3. Permissions & Manifest Hardening
- [x] Remove `MANAGE_EXTERNAL_STORAGE` from `app/src/main/AndroidManifest.xml` — removed in Phase 8.
- [x] Add `android:maxSdkVersion="32"` to `READ_EXTERNAL_STORAGE` and `android:maxSdkVersion="29"` to `WRITE_EXTERNAL_STORAGE` — applied in Phase 8.
- [x] Remove `READ_CONTACTS`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`, and `PROJECT_MEDIA` — removed in Phase 8 (`ContactPickerButton` guarded with `isPermissionDeclared`).
- [x] Set `android:usesCleartextTraffic="false"` — applied in Phase 8.
- [x] Verify `android:foregroundServiceType="dataSync"` on `KeepAliveForegroundService` in `core/data/src/main/AndroidManifest.xml` — verified.
- [ ] Test Android 13+ (`POST_NOTIFICATIONS`), Android 14+ (`READ_MEDIA_VISUAL_USER_SELECTED` partial photo picker), and Android 16 (`targetSdk 37` edge-to-edge & predictive back).

---

## 4. Play Console App Content Declarations
- [ ] **Privacy Policy:** Live HTTPS URL matching `PRIVACY_POLICY_URL` in `Constants.kt`.
- [ ] **Data Safety Form:** Match [`docs/PRIVACY_AUDIT.md`](PRIVACY_AUDIT.md) (recommended: ship `foss`-equivalent build without Firebase SDK so Data Safety accurately declares zero data collection).
- [ ] **Ads:** "No, my app does not contain ads" (`AD_ID` removed).
- [ ] **Content Rating (IARC):** Complete questionnaire (Utility / Photography, no violence/user-generated social feeds).
- [ ] **Target Audience:** Ages 13+ / General utility audience.
- [ ] **Foreground Service Declaration:** Declare `dataSync` (batch export keep-alive for `KeepAliveForegroundService`).

---

## 5. Store Listing Assets
- [ ] App Icon: `512 × 512` PNG (32-bit, exported from Pixelora Studio vector icon).
- [ ] Feature Graphic: `1024 × 500` PNG/JPEG (Deep Violet & Charcoal studio showcase).
- [ ] Phone Screenshots (minimum 4–8):
  1. Home Dashboard (Deep Violet & Charcoal theme + Quick Studio Actions)
  2. Target KB Compression (`WeightResize` with `20 KB`–`1 MB` quick presets)
  3. Passport & Signature Presets (`ResizeAndConvert` / `PresetSelector`)
  4. Image to PDF & Document Scanner
  5. Background Removal & Filters
  6. EXIF Privacy Inspector & Cleaner
- [ ] Update `fastlane/metadata/android/en-US/` and `ru/` if multi-language store listing is used.
- [ ] Run Internal Testing track release first and validate crash-free startup on Android 7 (API 24) through Android 16+.
