# Google Play Store Commercial Launch Checklist — Pixelora Studio

- **App Name:** Pixelora Studio
- **Application ID:** `com.ganeshkarthick.pixelora`
- **Selected Release Flavor:** `foss` (`bundleFossRelease` — zero ads, zero billing/IAP SDKs, zero Firebase/telemetry)
- **Publisher:** Ganesh Karthick

---

## 1. Paid Business Model & Pricing Rules (₹20 Launch / ₹50 Reference)

Pixelora Studio is a **one-time Paid Android Application** processed strictly through Google Play Billing (Play Store purchase flow — **no AdMob, no ads, no IAP SDK, no Razorpay/BillDesk, no external payment links**).

### How Google Play Pricing & ₹50 -> ₹20 Sales Work
> [!IMPORTANT]
> **Never hardcode fake discounts or strikethrough prices in the app or store text.** Google Play requires any discounted price to be backed by an active **Play Console Price Sale** against an established base price.

- **Important Account & Eligibility Check for ₹50 -> ₹20 Promotional Sale:**
  - Google Play **App price sales** allow temporarily discounting a paid app from its base price (`₹50`) to a promotional price (`₹20`) for **1 to 8 days** per sale campaign, subject to Play Console **30-day cooldown / EU/regional Omnibus prior-price rules** (a base price generally must have been live as a paid listing before a strikethrough discount campaign runs, or Play Console will restrict sale creation on a brand-new unpublished listing).
  - **Recommended Play Console Pricing Execution:**
    1. Open **Google Play Console -> Monetize with Play -> App pricing**, set the app to **Paid** (`₹20 INR` initial launch price directly, **or** set base price `₹50 INR` once live and check **Monetize with Play -> Sales -> Create sale** to see whether Play Console permits an immediate `₹20` launch sale on your listing/region).
    2. If **Create sale** is blocked on day 1 before a base price history exists, publish at **`₹20` directly** as the honest launch price (without claiming "50% off"), and raise to `₹50` later or schedule a genuine sale once eligible.

---

## 2. Merchant Account, Account Type & Release Track Readiness (Verify in Play Console)
- [ ] **Google Play Payments Profile & Merchant Account:** Verify an active **Google Payments Merchant Account** linked to your Play Console developer account before Play allows setting an app as **Paid** (free apps cannot be converted back to paid later — **you must set the app to Paid BEFORE first publishing!**).
- [ ] **India-Specific Merchant Verification:** Confirm PAN/GST/identity & Indian bank account (IFSC + SWIFT/payout verification) are **Verified** under **Setup -> Payments profile** and **Settings -> Developer account**.
- [ ] **Personal vs Organization Account Rules:**
  - **Personal developer accounts created after Nov 2023** require a **Closed Testing** run with at least **12 opted-in testers continuously for 14 days** before applying for **Production access** in Play Console.
  - **Organization accounts** (with D-U-N-S verification) can apply for Production directly after Internal Testing.
  - **First Upload Target:** Always upload the first signed `foss` Release AAB to **Internal Testing** first, verify install/crash-free flows on real devices, and check Play Console's **Policy & Publishing Overview** tab to confirm exact Closed Testing / Production eligibility for this account.
- [ ] **Target API Requirement:** `targetSdk` is `37` (`minSdk 24`), exceeding Google Play's current Android 14/15/16 target API level requirements.
- [ ] **Play App Signing:** Enroll in **Play App Signing** and upload your dedicated release AAB signed by `pixelora-upload.jks` (`RSA 4096`).

---

## 3. Legal & License Compliance Status
- [x] Remove `com.github.T8RIN.ImageToolboxLibs:djvu-coder` (GPL-2.0).
- [x] Remove `com.github.T8RIN.ImageToolboxLibs:gmic` (CeCILL-2.1).
- [x] Remove `com.github.T8RIN.ImageToolboxLibs:raw-coder` (LibRaw LGPL-2.1/CDDL-1.0).
- [x] Remove `com.github.junrar:junrar` (UnRAR License).
- [x] Remove non-commercial (`CC BY-NC-SA 3.0`), unlicensed, trademarked, and `CC BY-SA 3.0` fonts (11 deleted; 18 OFL-1.1 / DejaVu fonts retained).
- [x] Replace `avatar.webp` and `filter_preview_source*.webp` with Pixelora Studio first-party assets.
- [x] Disable unverified remote HuggingFace AI / PaddleOCR / RemoteResources downloads (`Constants.kt`, `NeuralModel`, `AutoEraseBackgroundCardState`, `RecognitionEngineSelector`).
- [ ] Inspect downloaded `.aar` native `.so` files (`libarchive` & `ImageToolboxLibs:*`) and generated `AboutLibraries` output from the CI build to verify zero unexpected copyleft native codecs.
- [ ] Verify root `NOTICE` and Apache 2.0 `LICENSE` attribution remain intact and verify `Settings -> About app -> Open Source Licenses` inside the built APK.

---

## 4. Permissions & Manifest Hardening
- [x] Removed `MANAGE_EXTERNAL_STORAGE`, `READ_CONTACTS`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`, and `PROJECT_MEDIA` from `app/src/main/AndroidManifest.xml`.
- [x] Scoped `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`) and `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion="29"`).
- [x] Set `android:usesCleartextTraffic="false"`.
- [x] Verified `KeepAliveForegroundService` declares `android:foregroundServiceType="dataSync"` in `core/data/src/main/AndroidManifest.xml`.
- [ ] Execute on-device/emulator QA of all 11 core journeys + Android 13+ notifications, Android 14+ partial photo picker, and Android 16 predictive back.

---

## 5. Play Console App Content & Store Listing Details
- **App Title:** `Pixelora Studio` (15/30 chars)
- **Short Description:** [`fastlane/metadata/android/en-US/short_description.txt`](../fastlane/metadata/android/en-US/short_description.txt) (73/80 chars)
- **Full Description:** [`fastlane/metadata/android/en-US/full_description.txt`](../fastlane/metadata/android/en-US/full_description.txt)
- **Release Notes:** [`fastlane/metadata/android/en-US/changelogs/280.txt`](../fastlane/metadata/android/en-US/changelogs/280.txt)
- **App Category:** Photography (or Tools)
- **Content Rating (IARC):** Complete questionnaire — Utility / Photography app, no violence, no gambling, no user-generated social feeds, no digital purchases inside app.
- **Target Audience:** Ages 13+ / General utility audience (not directed at children).
- **App Access Declaration:** All functionality is available without login credentials or special test accounts.
- **Ads Declaration:** "No, my app does not contain ads" (`AD_ID` stripped).
- **Data Safety Form:** Declare **No user data collected or shared** for the `foss` release build (all image, PDF, EXIF, OCR, and `u2netp` background removal execute offline on-device; only user-initiated HTTPS URL/Tesseract `tessdata` fetches use network).
- **Foreground Service Declaration:** Declare `dataSync` (used by `KeepAliveForegroundService` for long batch export jobs).

### Owner-Provided Live Legal Details Required Before Submission
- [ ] Replace `PUBLISHER_WEBSITE`, `SUPPORT_EMAIL`, and `PRIVACY_POLICY_URL` in [`Constants.kt`](../core/domain/src/main/kotlin/com/t8rin/imagetoolbox/core/domain/Constants.kt#L23-L25) with real live publisher domain, monitored support email, and live HTTPS Privacy Policy URL.
- [ ] Host a live Privacy Policy page matching [`docs/PRIVACY_AUDIT.md`](PRIVACY_AUDIT.md) Section 5.

---

## 6. Store Listing Graphic Assets (Generated & Ready for Review)
- [x] High-res App Icon (`512 × 512` 32-bit PNG): [`fastlane/metadata/android/en-US/images/icon.png`](../fastlane/metadata/android/en-US/images/icon.png)
- [x] Feature Graphic (`1024 × 500` PNG): [`fastlane/metadata/android/en-US/images/featureGraphic.png`](../fastlane/metadata/android/en-US/images/featureGraphic.png)
- [x] 4 Phone Store Graphics (`1080 × 1920` PNG): [`fastlane/metadata/android/en-US/images/phoneScreenshots/`](../fastlane/metadata/android/en-US/images/phoneScreenshots/) (supplement with live device captures after installing CI/local APK).
