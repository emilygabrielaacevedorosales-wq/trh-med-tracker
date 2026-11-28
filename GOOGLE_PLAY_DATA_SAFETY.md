# Google Play Data Safety — TRH Med Tracker

**Package:** `com.trh.medtracker`
**Version:** 1.0+
**Prepared for:** Play Console Data Safety Form
**Status:** Ready for submission

---

## Quick Answers (Copy-Paste for Play Console)

### Data Collection
```
Does your app collect or share any of the required user data types?
☐ Yes  ☑ No
```

### Data Types — All UNCHECKED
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
☑ Yes (In-app "Delete All Data" button — instant, complete wipe)

Do you have a privacy policy?
☑ Yes → https://github.com/your-org/trh-med-tracker/blob/main/PRIVACY_POLICY.md
```

---

## Detailed Justification (For Reviewer Reference)

### Why "No Data Collected"?
TRH Med Tracker is **local-first by architecture**:
- All medication records, doses, schedules, notes, photos stored **only on user's device**
- Encrypted at rest: **SQLCipher (AES-256-GCM)**, **EncryptedPreferences (AES-256-GCM, Keystore-backed)**
- **No backend, no cloud, no analytics, no crash reporting SDKs, no advertising IDs**
- Developer **never receives, processes, or has access to** user health data

### Single Network Call: GitHub Version Check
| Aspect | Detail |
|--------|--------|
| Endpoint | `https://api.github.com/repos/your-org/trh-med-tracker/releases/latest` |
| Frequency | At most once per app launch (user-configurable, can disable) |
| Data sent | App version string only (e.g., `"1.2.3"`) |
| Data received | Latest release version, release notes URL |
| Encryption | TLS 1.3 + SHA-256 certificate pinning |
| Personal data | **None** — no device ID, no user ID, no health data |
| Purpose | Notify user of updates (security, features, bug fixes) |

### Permissions & Justification
| Permission | Purpose | Data Access | Revocable |
|------------|---------|-------------|-----------|
| `CAMERA` | On-device OCR (ML Kit) to scan medication labels | Processes image in memory, **auto-deletes immediately**, no storage | Yes |
| `READ_MEDIA_IMAGES` | Save user-initiated encrypted export to Downloads | User-controlled file creation only | Yes |
| `POST_NOTIFICATIONS` | Local dose reminders (no FCM/push) | None | Yes |
| `SCHEDULE_EXACT_ALARM` | Precise reminder timing (Android 14+) | None | Yes |
| `FOREGROUND_SERVICE` | Reliable alarm delivery | None | Yes |
| `INTERNET` | GitHub version check only | Version string only | No (required) |
| `BIOMETRIC` / `USE_BIOMETRIC` | Optional app lock (hardware-backed Keystore) | Biometric auth only, no data leaves device | Yes (in-app toggle) |

### User Controls (In-App)
| Control | Location | Effect |
|---------|----------|--------|
| Delete All Data | Settings → Danger Zone | **Instant, irreversible** wipe of database, preferences, Keystore keys |
| Export All Data | Settings → Data | Encrypted ZIP (AES-256-GCM, PBKDF2 100k iterations, user password) |
| Revoke Biometric Lock | Settings → Security | Removes Keystore key, falls back to password |
| Disable Version Check | Settings → About | Stops all network traffic |
| Revoke Permissions | Android Settings → App → Permissions | Standard Android permission model |

### Encryption Summary
| State | Algorithm | Implementation |
|-------|-----------|----------------|
| **At rest (database)** | AES-256-GCM | SQLCipher 4.x, PBKDF2-HMAC-SHA256, 64,000 iterations |
| **At rest (preferences)** | AES-256-GCM | Android EncryptedPreferences, Keystore-backed master key |
| **At rest (exports)** | AES-256-GCM | Custom, PBKDF2-HMAC-SHA256, 100,000 iterations, user password |
| **In transit** | TLS 1.3 + Pinning | OkHttp + CertificatePinner (SHA-256 of GitHub leaf cert) |

### Compliance
| Regulation | Status | Basis |
|------------|--------|-------|
| GDPR | Compliant by design | Art. 25 (PbD), Art. 17 (erasure), Art. 20 (portability), no Art. 27 rep needed |
| HIPAA | Not applicable | Not a covered entity/BAA |
| CCPA/CPRA | Compliant | No sale, no collection |
| COPPA | Compliant | Not directed at children (<13/16) |
| ePrivacy | Compliant | No tracking, cookies, online identifiers |

### Supporting Evidence (If Requested)
1. **Source code** — `build.gradle.kts` shows zero analytics/tracking/crash SDKs
2. **Network capture** — PCAP showing only `api.github.com` TLS 1.3 handshake
3. **Privacy Policy URL** — Live in Play Console and in-app (Settings → Legal)
4. **Deletion demo** — Screen recording: Settings → Delete All Data → confirmed wipe
5. **Export demo** — Screen recording: Settings → Export All Data → encrypted ZIP created
6. **Permission rationale** — In-app dialogs before each permission request
7. **Crypto implementation** — `SecurityModule.kt` (SQLCipher, EncryptedPreferences, Export encryption)

### Common Reviewer Q&A
| Question | Answer |
|----------|--------|
| "Health data declared but 'no collection'?" | Health data is **user-entered, stored locally on device only**. Developer never collects/receives/processes it. This is **on-device processing** — not collection by app provider. |
| "Why INTERNET permission?" | Single HTTPS GET to `api.github.com` for version check. No personal data. Certificate pinned. |
| "Why CAMERA?" | On-device OCR (ML Kit) for medication labels. Images processed in memory, deleted immediately. No upload. |
| "Why READ_MEDIA_IMAGES?" | Save user-initiated encrypted exports to Downloads. User controls. |
| "Is backup disabled?" | Yes: `android:allowBackup="false"` + `android:fullBackupContent="@xml/backup_rules"` (empty). |
| "How is biometric data handled?" | Android BiometricPrompt → Keystore. **Biometric template never leaves TEE/StrongBox**. App only receives auth result. |

---

## Version History
| Form Version | App Version | Date | Notes |
|--------------|-------------|------|-------|
| 1.0 | 1.0.0 | 2025-01-15 | Initial submission |

---

**Prepared by:** CISO / Legal Counsel
**Next Review:** Before each major release or Play Policy update
**Privacy Policy URL:** https://github.com/your-org/trh-med-tracker/blob/main/PRIVACY_POLICY.md