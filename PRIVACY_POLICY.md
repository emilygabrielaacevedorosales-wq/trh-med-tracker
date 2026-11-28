# Privacy Policy — trh-med-tracker

**Effective Date:** January 15, 2025
**Version:** 1.0
**Contact:** privacy@trh-med-tracker.app (or GitHub Issues)

---

## 1. Summary — Your Data Stays On Your Device

**trh-med-tracker is a local-first medication tracker.** All your data — medications, doses, schedules, notes, photos — is stored **exclusively on your device**. We (the developers) **never see, collect, transmit, or have access to your health data.**

No accounts. No cloud sync. No analytics. No third-party trackers.

---

## 2. What Data We Process (And Why)

| Data Category | Examples | Purpose | Legal Basis (GDPR Art. 6) |
|---------------|----------|---------|---------------------------|
| Medication records | Name, dosage, form, strength, schedule | Core tracking function | Legitimate interest (Art. 6(1)(f)) — your health management |
| Dose history | Taken/missed timestamps, notes | Adherence tracking, export | Legitimate interest |
| Reminder settings | Times, sounds, vibration, snooze | Local notifications | Legitimate interest |
| App preferences | Theme, language, biometric lock | User experience | Legitimate interest |
| OCR images (temporary) | Medication label photos | Auto-fill medication details | Legitimate interest — deleted after processing |
| Export files (user-initiated) | Encrypted ZIP of all above | Backup, portability | Your explicit action (Art. 6(1)(a)) |

**We do NOT process:** Location, contacts, call logs, advertising ID, device fingerprinting, usage analytics, crash reports to third parties.

---

## 3. How Your Data Is Protected

### 3.1 Encryption at Rest
- **Database:** SQLCipher (AES-256-GCM, PBKDF2-HMAC-SHA256, 64,000 iterations)
- **Settings:** Android EncryptedPreferences (AES-256-GCM, Keystore-backed master key)
- **Exports:** AES-256-GCM with your password (PBKDF2, 100,000 iterations)

### 3.2 Encryption in Transit
- **Only network call:** GitHub API (api.github.com) for version checks
- **Protocol:** TLS 1.3 with certificate pinning (SHA-256)
- **No personal data transmitted** — only app version string

### 3.3 Access Controls
- **Optional biometric lock:** Fingerprint/Face ID encrypts the database master key via Android Keystore (hardware-backed when available)
- **Auto-lock:** App locks after 5 minutes in background
- **Screenshot prevention:** Sensitive screens block screenshots/recordings

### 3.4 Data Minimization
- Camera permission: Only for OCR (on-device ML Kit), images deleted immediately
- Media permission: Only to save export files you create
- Notifications: Local only, no FCM/third-party push

---

## 4. Your Rights (GDPR & Global)

| Right | How to Exercise |
|-------|-----------------|
| **Access (Art. 15)** | In-app: Settings → Export All Data (encrypted JSON) |
| **Rectification (Art. 16)** | Edit any record directly in the app |
| **Erasure (Art. 17)** | In-app: Settings → Delete All Data (wipes everything instantly) |
| **Portability (Art. 20)** | Export function produces machine-readable JSON |
| **Restriction (Art. 18)** | Stop using the app; data remains encrypted until deleted |
| **Objection (Art. 21)** | N/A — no automated processing/profiling |
| **Withdraw consent** | N/A — no consent-based processing |

**No formal request needed.** All controls are in the app. We cannot access your data to fulfill requests.

---

## 5. Data Retention & Deletion

| Data | Retention | Deletion Method |
|------|-----------|-----------------|
| Medication/dose records | Until you delete | "Delete All Data" or uninstall app |
| Settings/preferences | Until you delete | "Delete All Data" or uninstall app |
| OCR temp images | Session only | Auto-deleted after processing |
| Export files | Until you delete | Manual delete from Files app |
| Biometric keys | Until revoked | Settings → Revoke Biometric Lock |

**Uninstalling the app** deletes all app-private data (database, DataStore, cache, Keystore keys). Export files in shared storage remain until you delete them.

---

## 6. Children's Privacy

This app is not directed at children under 13 (or 16 in EU). We do not knowingly collect data from children. If a parent discovers a child using the app for health management, they can use "Delete All Data" or uninstall.

---

## 7. Third-Party Services

**None.** Zero third-party SDKs. No Firebase, Google Analytics, Crashlytics, Sentry, Amplitude, Mixpanel, Adjust, AppsFlyer, Facebook SDK, etc.

The only external connection is a **single HTTPS request to api.github.com** to check for app updates. This request contains:
- App version (e.g., "1.2.3")
- No device identifiers, no user data, no health data

---

## 8. International Transfers

**No international transfers occur.** All processing happens on your device. The GitHub API version check routes through GitHub's global CDN but carries no personal data.

---

## 9. Security Incidents

Since we do not store or process your data centrally, **there is no central database to breach.** If your device is compromised:
1. Use "Revoke Biometric Lock" in app settings (or uninstall/reinstall)
2. Use "Delete All Data" to wipe the encrypted database
3. Rotate your device lock screen credentials

---

## 10. Changes to This Policy

We may update this policy for:
- New Android/Play Store requirements
- Regulatory changes (GDPR, ePrivacy, state laws)
- Feature additions (always local-first)

**Material changes** will be highlighted in-app and on GitHub releases. Continued use constitutes acceptance.

---

## 11. Legal Basis Summary (GDPR Article 13/14)

| Element | Details |
|---------|---------|
| **Controller** | You (the user) — you determine purposes and means |
| **Processor** | This app (tool running on your device) |
| **DPO** | Not required (Art. 37) — no large-scale processing |
| **Representative (EU)** | Not required — no establishment, no targeting (Art. 27) |
| **Supervisory Authority** | Your national DPA (for complaints) |

---

## 12. Contact & Complaints

**Developer:** TRH Med Tracker Team
**GitHub:** https://github.com/your-org/trh-med-tracker
**Issues:** https://github.com/your-org/trh-med-tracker/issues

**Complaints:** You may lodge a complaint with your supervisory authority (e.g., AEPD in Spain, ICO in UK, CNIL in France, BfDI in Germany).

---

## 13. Platform-Specific Disclosures

### Google Play Data Safety
- **Data collected:** None
- **Data shared:** None
- **Data encrypted in transit:** Yes (TLS 1.3 + pinning)
- **User can request deletion:** Yes (in-app)
- **Data types:** Health & fitness (user-entered, local only)

### Android Permissions Justification
| Permission | Reason | Revocable |
|------------|--------|-----------|
| CAMERA | OCR medication labels (on-device) | Yes (Settings → Apps → Permissions) |
| READ_MEDIA_IMAGES | Save export files to Downloads | Yes |
| POST_NOTIFICATIONS | Local dose reminders | Yes |
| SCHEDULE_EXACT_ALARM | Precise reminder timing | Yes |
| FOREGROUND_SERVICE | Reliable alarm delivery (Android 14+) | Yes |
| INTERNET | Version check only (GitHub API) | No (required for update check) |
| BIOMETRIC | Optional app lock | Yes (in-app toggle) |
| USE_BIOMETRIC | Optional app lock | Yes (in-app toggle) |

---

## 14. Open Source & Transparency

**Source code:** https://github.com/your-org/trh-med-tracker
**License:** MIT (or your chosen license)
**Build reproducibility:** GitHub Actions builds, signed by Play App Signing

You can verify the code matches what's on your device.

---

*This policy is part of our commitment to privacy by design (GDPR Art. 25). Your health data is yours alone.*