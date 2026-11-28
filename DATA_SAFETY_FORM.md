# Google Play Data Safety Form — trh-med-tracker

**Package Name:** com.trh.medtracker
**Version:** 1.0+
**Target SDK:** 34 (Android 14)
**Min SDK:** 24 (Android 7.0)

---

## Section 1: Data Collection Overview

### Does your app collect or share any of the required user data types?
**Answer: NO**

**Justification:** trh-med-tracker is a **local-first** application. All user data (medications, doses, schedules, notes, photos) is stored exclusively on the user's device using encrypted storage (SQLCipher, EncryptedPreferences). The app does not transmit any personal or health data to any server, including our own.

The only network connection is a **single HTTPS request to api.github.com** to check for app updates. This request:
- Contains only the app version string (e.g., "1.2.3")
- Does NOT include: device IDs, advertising IDs, user identifiers, health data, or any personal information
- Uses TLS 1.3 with certificate pinning
- Occurs at most once per app launch (user-configurable)

---

## Section 2: Data Types (All "No")

| Data Category | Collected? | Shared? | Notes |
|---------------|------------|---------|-------|
| **Personal Info** | | | |
| Name | No | No | Not collected |
| Email address | No | No | No accounts/auth |
| Phone number | No | No | Not collected |
| Address | No | No | Not collected |
| **Health & Fitness** | | | |
| Health info (user-entered) | **No** (local only) | No | Stored encrypted on device only |
| Fitness info | No | No | Not collected |
| **Location** | | | |
| Approximate location | No | No | No location permission |
| Precise location | No | No | No location permission |
| **Photos & Videos** | | | |
| Photos (OCR temp) | **No** (local only) | No | Processed on-device, auto-deleted |
| Videos | No | No | Not collected |
| **Audio** | | | |
| Audio files | No | No | Not collected |
| **Files & Docs** | | | |
| Files (exports) | **No** (user-controlled) | No | User creates encrypted exports locally |
| **App Info & Performance** | | | |
| Crash logs | No | No | No crash reporting SDK |
| Diagnostics | No | No | No analytics SDK |
| **Device IDs** | | | |
| Device ID | No | No | Not collected |
| Advertising ID | No | No | No ads, no ad SDKs |
| **Other** | | | |
| In-app messages | No | No | Not applicable |
| User-generated content | **No** (local only) | No | Stored on device |

---

## Section 3: Data Handling Practices

### 3.1 Data Encryption

| State | Encrypted? | Standard |
|-------|------------|----------|
| **In transit** | Yes (only version check) | TLS 1.3, Certificate Pinning (SHA-256) |
| **At rest** | Yes | AES-256-GCM (SQLCipher, EncryptedPreferences, Export ZIP) |

### 3.2 User Control

| Control | Available? | Method |
|---------|------------|--------|
| Request data deletion | **Yes** | In-app: Settings → "Delete All Data" (instant, irreversible) |
| Access/port data | **Yes** | In-app: Settings → "Export All Data" (encrypted JSON, user password) |
| Opt out of collection | N/A | No collection occurs |
| Revoke permissions | **Yes** | Android Settings → App → Permissions |

### 3.3 Data Sharing

| Recipient | Data Shared | Purpose |
|-----------|-------------|---------|
| **None** | **None** | **N/A** |

No third-party SDKs, no analytics, no crash reporting, no advertising, no social features, no cloud backup.

---

## Section 4: Compliance & Certifications

| Regulation | Status | Notes |
|------------|--------|-------|
| **GDPR** | Compliant by design | Art. 25 (privacy by design), Art. 17 (erasure), Art. 20 (portability) |
| **HIPAA** | Not applicable | Not a covered entity or business associate |
| **CCPA/CPRA** | Compliant | No sale of personal information, no collection |
| **COPPA** | Compliant | Not directed at children |
| **ePrivacy** | Compliant | No tracking, no cookies, no online identifiers |

---

## Section 5: Play Console Form Responses (Copy-Paste Ready)

### Data Collection & Security
```
Does your app collect or share any of the required user data types?
☐ Yes  ☑ No
```

### Data Types (All unchecked)
```
[ ] Personal info (name, email, phone, address)
[ ] Health & fitness
[ ] Location
[ ] Photos & videos
[ ] Audio
[ ] Files & docs
[ ] App info & performance
[ ] Device IDs
[ ] Other
```

### Data Handling
```
Is all user data encrypted in transit?
☑ Yes (TLS 1.3 + certificate pinning for single version-check API call)

Can users request deletion of their data?
☑ Yes (In-app "Delete All Data" button - instant, complete wipe)

Do you have a privacy policy?
☑ Yes (https://github.com/your-org/trh-med-tracker/blob/main/PRIVACY_POLICY.md)
```

---

## Section 6: Supporting Evidence (For Play Review)

If Google requests verification, provide:

1. **Source code** — GitHub repo showing no analytics/tracking SDKs in `build.gradle.kts`
2. **Network traffic capture** — PCAP showing only `api.github.com` TLS 1.3 handshake
3. **Privacy Policy URL** — Live link in Play Console and in-app
4. **In-app deletion demo** — Screen recording of Settings → Delete All Data
5. **Export demo** — Screen recording of Settings → Export All Data (encrypted ZIP)
6. **Permission rationale** — In-app dialogs explaining each permission
7. **SQLCipher/EncryptedPreferences implementation** — `SecurityModule.kt` source

---

## Section 7: Common Reviewer Questions & Answers

| Question | Answer |
|----------|--------|
| "You declare no health data collected, but it's a medication tracker" | Health data is **user-entered and stored locally on device only**. The app developer never collects, receives, or processes it. This is "on-device processing" — not collection by the app provider. |
| "Why INTERNET permission?" | Single HTTPS GET to `api.github.com` for version check. No personal data. Certificate pinned. |
| "Why CAMERA permission?" | On-device OCR (ML Kit) to scan medication labels. Images processed in memory, deleted immediately. No upload. |
| "Why READ_MEDIA_IMAGES?" | To save user-initiated encrypted export files to Downloads folder. User controls this. |
| "Is SQLCipher FIPS validated?" | SQLCipher uses OpenSSL/BoringSSL. FIPS validation not required for consumer app. AES-256-GCM is NIST-approved. |
| "How do you handle backup?" | `android:allowBackup="false"` in manifest. User exports are explicit, encrypted, user-controlled. |

---

## Section 8: Version History

| Form Version | App Version | Date | Changes |
|--------------|-------------|------|---------|
| 1.0 | 1.0.0 | 2025-01-15 | Initial submission |

---

**Prepared by:** CISO
**Reviewed by:** Legal Counsel
**Next Review:** Before each major release or Play Policy update