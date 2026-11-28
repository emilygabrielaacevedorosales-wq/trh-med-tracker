# App Store Compliance — TRH Med Tracker

**Platform:** iOS (App Store) + Android (Google Play)
**Bundle ID:** `com.trh.medtracker`
**Team ID:** [Apple Developer Team ID]
**Target:** App Store approval + Google Play approval

---

## 1. Apple App Store (iOS / iPadOS)

### 1.1 App Store Review Guidelines Mapping

| Guideline | TRH Med Tracker Compliance | Evidence |
|-----------|---------------------------|----------|
| **1.1.1** (Copycats) | Original health tracking app for trans HRT | Unique PK modeling + virtual cycle |
| **1.4.3** (Spam) | Single purpose, no duplicate apps | One app per platform |
| **2.1** (App Completeness) | Fully functional at submission | TestFlight beta testing complete |
| **2.3.1** (Accurate Metadata) | Accurate name, description, screenshots | No misleading claims |
| **2.3.2** (Medical Apps) | **Not a medical device** — disclaimer prominent | Medical Disclaimer in-app + metadata |
| **3.1.1** (In-App Purchase) | **Free app — no IAP, no subscriptions** | N/A |
| **4.0** (Design) | Native SwiftUI, accessibility support | Dynamic Type, VoiceOver, high contrast |
| **5.1.1** (Data Collection) | **No data collected** — local-first | Privacy manifest, nutrition labels |
| **5.1.2** (Data Use) | No tracking, no advertising | No IDFA, no Firebase, no analytics |
| **5.1.3** (Data Sharing) | No third-party sharing | Zero third-party SDKs |
| **5.1.4** (Data Security) | AES-256-GCM, TLS 1.3, biometric | Security implementation docs |
| **5.2** (Intellectual Property) | Original code, MIT licensed | Source code on GitHub |
| **5.3** (Gambling) | N/A | N/A |

### 1.2 HealthKit Integration (If Applicable)
> **Currently: NO HealthKit integration** — avoids Medical Device classification.
> If added later:
> - Require **HealthKit entitlement** + purpose string
> - **No clinical data writing** to HealthKit (read-only if any)
> - Medical Disclaimer: "HealthKit data not used for clinical decisions"

### 1.3 Privacy Manifest (`PrivacyInfo.xcprivacy`)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<plist version="1.0">
<dict>
    <key>NSPrivacyTracking</key>
    <false/>
    <key>NSPrivacyTrackingDomains</key>
    <array/>
    <key>NSPrivacyCollectedDataTypes</key>
    <array>
        <dict>
            <key>NSPrivacyCollectedDataType</key>
            <string>NSPrivacyCollectedDataTypeHealth</string>
            <key>NSPrivacyCollectedDataTypeLinked</key>
            <false/>
            <key>NSPrivacyCollectedDataTypeTracking</key>
            <false/>
            <key>NSPrivacyCollectedDataTypePurposes</key>
            <array>
                <string>NSPrivacyCollectedDataTypePurposeAppFunctionality</string>
            </array>
        </dict>
    </array>
    <key>NSPrivacyAccessedAPITypeReasons</key>
    <dict>
        <key>NSPrivacyAccessedAPICategoryFileTimestamp</key>
        <array>
            <string>C617.1</string> <!-- App initialization -->
        </array>
        <key>NSPrivacyAccessedAPICategoryDiskSpace</key>
        <array>
            <string>E174.1</string> <!-- Export space check -->
        </array>
    </dict>
</dict>
</plist>
```

### 1.4 Nutrition Labels (App Store Connect)
| Data Type | Collected? | Linked to User? | Used for Tracking? | Purposes |
|-----------|------------|-----------------|-------------------|----------|
| **Health & Fitness** | Yes (user-entered) | **No** (local only) | **No** | App Functionality |
| **Identifiers** | No | N/A | N/A | N/A |
| **Usage Data** | No | N/A | N/A | N/A |
| **Diagnostics** | No | N/A | N/A | N/A |
| **Contact Info** | No | N/A | N/A | N/A |
| **User Content** | No | N/A | N/A | N/A |
| **Search History** | No | N/A | N/A | N/A |
| **Browsing History** | No | N/A | N/A | N/A |
| **Location** | No | N/A | N/A | N/A |
| **Contacts** | No | N/A | N/A | N/A |
| **Purchases** | No | N/A | N/A | N/A |
| **Financial Info** | No | N/A | N/A | N/A |
| **Sensitive Info** | No | N/A | N/A | N/A |

**Key Declaration:** "Data collected is **not linked to your identity** and is **stored locally on your device only**."

### 1.5 App Store Connect Metadata
| Field | Value |
|-------|-------|
| **App Name** | TRH Med Tracker (≤30 chars) |
| **Subtitle** | Hormone Therapy Medication Tracker |
| **Keywords** | hormone,therapy,transgender,medication,tracker,health,privacy |
| **Description** | Lead with: "Local-first medication tracker for hormone therapy. No cloud. No accounts. Your data stays on your device." Include Medical Disclaimer. |
| **Category** | Medical (Primary) / Health & Fitness (Secondary) |
| **Age Rating** | 17+ (Medical/Treatment Information) |
| **License Agreement** | Standard Apple EULA + custom EULA reference |
| **Privacy Policy URL** | https://github.com/your-org/trh-med-tracker/blob/main/PRIVACY_POLICY.md |
| **Support URL** | https://github.com/your-org/trh-med-tracker/issues |
| **Marketing URL** | https://trh-med-tracker.app |

### 1.6 Screenshots Requirements
| Device | Screenshots | Content |
|--------|-------------|---------|
| **iPhone 6.7"** | 5-10 | 1. Home (med list), 2. Add Med (OCR), 3. Schedule, 4. Virtual Cycle, 5. Settings (Privacy) |
| **iPhone 6.5"** | 5-10 | Same as above |
| **iPad Pro 12.9"** | 5-10 | iPad-optimized layout (split view) |

**No PHI in screenshots** — use placeholder data.

### 1.7 Medical Device Disclaimer (App Store Connect)
> **App Store Connect → App Information → Medical Device:** "This app is **not a medical device**. It does not diagnose, treat, or provide medical advice. It is a personal medication tracking tool. Consult a healthcare professional for medical decisions."

---

## 2. Google Play Store (Android)

### 2.1 Target API & Build Requirements
| Requirement | Value |
|-------------|-------|
| **Target SDK** | 34 (Android 14) |
| **Min SDK** | 24 (Android 7.0) |
| **Format** | Android App Bundle (.aab) |
| **Architecture** | 64-bit (arm64-v8a, x86_64) |
| **Signing** | Play App Signing (Google manages release key) |

### 2.2 Data Safety Form (Play Console)
**Already documented in:** `GOOGLE_PLAY_DATA_SAFETY.md`

**Summary for Play Console:**
```
Data Collected: NO
Data Shared: NO
Encryption in Transit: YES (TLS 1.3 + pinning for version check only)
User Deletion: YES (in-app "Delete All Data")
Privacy Policy: YES (GitHub URL)
```

### 2.3 Permissions Justification (Play Console)
| Permission | Justification | User-Facing Rationale |
|------------|---------------|----------------------|
| `CAMERA` | On-device OCR for medication labels (ML Kit) | "Scan medication labels to auto-fill details. Images processed locally, deleted immediately." |
| `READ_MEDIA_IMAGES` | Save encrypted export files to Downloads | "Save your encrypted backup files to your device." |
| `POST_NOTIFICATIONS` | Local dose reminders | "Receive medication reminders at scheduled times." |
| `SCHEDULE_EXACT_ALARM` | Precise reminder timing (Android 14+) | "Ensure reminders fire at exact scheduled times." |
| `FOREGROUND_SERVICE` | Reliable alarm delivery | "Keep reminders working reliably in background." |
| `INTERNET` | GitHub version check only | "Check for app updates (optional, disableable)." |
| `BIOMETRIC` / `USE_BIOMETRIC` | Optional app lock | "Lock app with fingerprint/Face ID for privacy." |

### 2.4 Content Rating (Google Play Console → Policy → Content Rating)
| Questionnaire Answer | Rating |
|---------------------|--------|
| **Violence** | None |
| **Sexual Content** | None |
| **Profanity** | None |
| **Controlled Substances** | **References to medications** (hormones) — **Medical** |
| **User-Generated Content** | None |
| **Gambling** | None |
| **Minimum Age** | **16+** (Medical info, not for children) |

**Result:** **Teen (13+)** or **Mature 17+** depending on medication references. Select **Mature 17+** for safety.

### 2.5 Target Audience & Content
| Setting | Value |
|---------|-------|
| **Target Age** | 16+ (not designed for children) |
| **Store Listing** | No child-appealing content |
| **Ads** | None |
| **In-App Purchases** | None |

### 2.6 Play Integrity API
- **Not used** — no license verification needed (free app)
- If added later: Standard integrity check, no personal data

---

## 3. Cross-Platform Compliance Checklist

### Pre-Submission
- [ ] **Privacy Policy** live at URL (GitHub Pages or custom domain)
- [ ] **Medical Disclaimer** accessible in-app (Settings → Legal)
- [ ] **Terms of Service** accessible in-app
- [ ] **Data Safety / Nutrition Labels** match actual app behavior
- [ ] **Network traffic capture** (PCAP) showing only `api.github.com`
- [ ] **Accessibility audit** (VoiceOver, TalkBack, Dynamic Type, contrast)
- [ ] **Localization** — EN, ES (minimum); CA, EU, FR, DE, PT, IT (target)
- [ ] **Crash-free rate** > 99.9% in TestFlight / Internal Testing
- [ ] **No PHI in logs/crashes** — Sentry `beforeSend` scrubs all health data
- [ ] **Backup disabled** — `android:allowBackup="false"`, iOS `UIFileSharingEnabled=false`
- [ ] **Keychain/Keystore** — biometric keys in hardware-backed storage
- [ ] **Certificate pinning** — GitHub API only

### iOS Specific
- [ ] **PrivacyInfo.xcprivacy** included in bundle
- [ ] **HealthKit** not used (or properly configured if added)
- [ ] **App Store Connect** metadata complete
- [ ] **TestFlight** beta testing with external testers (≥10)
- [ ] **App Review Information** — demo account if needed (not needed for this app)
- [ ] **Export Compliance** — uses encryption (AES-256) → **YES** (ENC/CCATS if required)

### Android Specific
- [ ] **Play Console** Data Safety form complete
- [ ] **Target SDK 34** + 64-bit + App Bundle
- [ ] **Internal/Closed/Open Testing** tracks populated
- [ ] **Pre-launch Report** (Firebase Test Lab) — review crashes
- [ ] **Play Integrity** not required (free app)
- [ ] **Families Policy** — not applicable (16+)

---

## 4. Common Rejection Reasons & Mitigations

| Rejection | Mitigation |
|-----------|------------|
| **2.3.1 (Metadata misleading)** | Ensure "local-first" claims match reality; no "cloud sync" language |
| **5.1.1 (Data collection)** | Privacy manifest + nutrition labels accurately declare NO collection |
| **5.1.4 (Security)** | Provide encryption details (AES-256-GCM, TLS 1.3, pinning) in review notes |
| **Medical Device** | Clear disclaimer in metadata + in-app; no diagnostic claims |
| **Guideline 1.4.3 (Spam)** | Unique functionality (PK modeling + virtual cycle) documented |
| **Accessibility** | VoiceOver/TalkBack labels on all interactive elements; Dynamic Type support |
| **Crashes** | TestFlight/Pre-launch report clean; symbolicate crashes |

---

## 5. Review Notes Template (App Store Connect / Play Console)

### For Apple Review Team
```
TRH Med Tracker is a LOCAL-FIRST medication tracker for hormone therapy.
- NO user data collected/transmitted (all on-device encrypted)
- NO accounts, NO cloud, NO analytics, NO ads
- Single network call: api.github.com (version check only, TLS 1.3 + pinning)
- NOT a medical device — prominent disclaimer in-app and in metadata
- Target audience: Adults 16+ managing hormone therapy
- Privacy Policy: https://github.com/your-org/trh-med-tracker/blob/main/PRIVACY_POLICY.md
- Medical Disclaimer: Accessible in Settings → Legal → Medical Disclaimer
```

### For Google Play Review Team
```
Data Safety Form: "No data collected" — local-first architecture.
- All health data encrypted on device (SQLCipher AES-256-GCM)
- Only network call: GitHub API version check (TLS 1.3, certificate pinned)
- No third-party SDKs (no Firebase, Analytics, Crashlytics, Ads)
- User can delete all data instantly in-app
- Permissions justified in-store listing and in-app rationales
- Privacy Policy: https://github.com/your-org/trh-med-tracker/blob/main/PRIVACY_POLICY.md
```

---

## 6. Post-Launch Monitoring

| Metric | Target | Tool |
|--------|--------|------|
| **Crash-free Rate** | > 99.9% | Play Console / App Store Connect |
| **ANR Rate** | < 0.47% | Play Console |
| **Review Score** | > 4.5★ | Both stores |
| **Update Frequency** | Monthly (security) / Quarterly (features) | CI/CD |
| **Policy Changes** | Monitor Apple/Google policy blogs | Alerts |

---

## 7. Regional Compliance

| Region | Requirement | Status |
|--------|-------------|--------|
| **EU (GDPR)** | Privacy Policy, DPA, Art. 27 rep (not needed) | ✅ |
| **UK (UK GDPR)** | Same as EU + UK Addendum for SCCs | ✅ |
| **US (CCPA/CPRA)** | No sale, deletion rights, privacy policy | ✅ |
| **California (CMIA)** | Medical info confidentiality | ✅ (local-only) |
| **Texas (HB 300)** | Stricter PHI protections | ✅ (local-only) |
| **Brazil (LGPD)** | LGPD compliance | ✅ (local-only) |
| **Canada (PIPEDA)** | PIPEDA compliance | ✅ (local-only) |

---

## 8. Export Compliance (Encryption)

| Classification | Details |
|----------------|---------|
| **Encryption Used** | AES-256-GCM (SQLCipher, EncryptedPreferences, Export) |
| **Export Control** | **EAR 5D002** (mass market encryption) |
| **CCATS** | **Not required** — qualifies for **License Exception ENC** (mass market, publicly available) |
| **Self-Classification** | ECCN 5D002.c.1 (mass market) |
| **Annual Report** | Not required for License Exception ENC |

**App Store Connect → Export Compliance:** Select "Yes" for encryption, "No" for CCATS, provide ECCN 5D002.c.1.

---

*Update this document before each major release. Store-specific guidelines change quarterly.*