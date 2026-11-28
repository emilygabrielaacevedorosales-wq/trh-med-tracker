# Security & Compliance Documentation — trh-med-tracker

**Version:** 1.0
**Date:** 2025-01-15
**Classification:** Internal — Security Documentation
**Owner:** CISO

---

## 1. Threat Model (STRIDE)

### 1.1 System Context

```
┌─────────────────────────────────────────────────────────────────┐
│                      trh-med-tracker                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │   Room DB   │  │ DataStore   │  │   Files     │             │
│  │ (SQLCipher) │  │ (Encrypted) │  │ (Export)    │             │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘             │
│         │                │                │                    │
│         └────────────────┼────────────────┘                    │
│                          ▼                                    │
│              ┌─────────────────────┐                          │
│              │   App Process       │                          │
│              │  (No Network)       │                          │
│              └──────────┬──────────┘                          │
│                         │                                     │
│         ┌───────────────┼───────────────┐                     │
│         ▼               ▼               ▼                     │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐           │
│  │   Camera    │  │Biometric    │  │ Notifications│          │
│  │  (OCR)      │  │  Lock       │  │  (Local)    │           │
│  └─────────────┘  └─────────────┘  └─────────────┘           │
│                                                               │
│  ┌─────────────┐                                               │
│  │ GitHub API  │  (HTTPS + Cert Pinning)                       │
│  │ (Updates)   │                                               │
│  └─────────────┘                                               │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 Asset Inventory

| Asset | Classification | Location | Encryption | Retention |
|-------|---------------|----------|------------|-----------|
| Medication records | PHI-equivalent | Room DB | AES-256-GCM (SQLCipher) | User-controlled |
| Dose history | PHI-equivalent | Room DB | AES-256-GCM (SQLCipher) | User-controlled |
| User settings (reminders, theme) | PII | DataStore | EncryptedPreferences | User-controlled |
| Exported backup files | PHI-equivalent | External storage | AES-256-GCM (ZIP) | User-controlled |
| OCR images (temp) | PHI-equivalent | Cache dir | None (auto-deleted) | Session only |
| Biometric keys | Auth secrets | Keystore | Hardware-backed | Until revoked |

### 1.3 STRIDE Analysis

| Threat Category | Vector | Likelihood | Impact | Mitigation | Residual Risk |
|----------------|--------|------------|--------|------------|---------------|
| **Spoofing** | App impersonation via malicious update | Low | High | Cert pinning GitHub API, Play Store signing | Low |
| **Tampering** | DB modification via root/ADB | Medium | High | SQLCipher encryption, integrity checks | Low |
| **Tampering** | Exported file modification | Low | Medium | AES-256-GCM authenticated encryption | Low |
| **Repudiation** | User denies actions | N/A | N/A | Local-only, no audit trail needed | N/A |
| **Info Disclosure** | DB extraction via backup/ADB | Medium | Critical | SQLCipher + no backup flag | Low |
| **Info Disclosure** | Settings via DataStore | Low | Medium | EncryptedPreferences | Low |
| **Info Disclosure** | Logs containing PHI | Medium | High | Timber filter, no PHI in logs | Low |
| **Info Disclosure** | OCR temp images | Low | Medium | Auto-delete, no backup | Low |
| **Info Disclosure** | Network traffic (updates) | Low | Low | HTTPS + cert pinning | Low |
| **DoS** | Notification spam | Low | Low | Rate limiting, user control | Low |
| **Elevation** | Biometric bypass | Low | High | Hardware-backed Keystore, CryptoObject | Low |

### 1.4 Attack Surface Summary

**Minimal by design:**
- ✅ No authentication system (no credentials to steal)
- ✅ No cloud sync (no data in transit to servers)
- ✅ On-device OCR (no image upload)
- ✅ Local-only notifications
- ✅ Single network call: GitHub API for version check (pinned)

---

## 2. Mitigations Implemented

### 2.1 Data at Rest

| Component | Technology | Configuration |
|-----------|------------|---------------|
| Room Database | SQLCipher (net.zetetic:android-database-sqlcipher:4.5.4) | AES-256, PBKDF2-HMAC-SHA256, 64000 iterations |
| DataStore | EncryptedPreferences (androidx.security:security-crypto:1.1.0-alpha03) | AES-256-GCM, Master key in Keystore |
| Export Files | Custom AES-256-GCM | User-provided password → PBKDF2 (100k iter) → key |
| Biometric Keys | Android Keystore | Hardware-backed (StrongBox when available), auth required per use |

### 2.2 Data in Transit

| Endpoint | Protocol | Pinning | Purpose |
|----------|----------|---------|---------|
| `api.github.com` | HTTPS (TLS 1.3) | SHA-256 pins (2 backup) | Version check only |

**Network Security Config:** `res/xml/network_security_config.xml` — cleartextTraffic=false, cert pinning enforced.

### 2.3 Application Hardening

| Control | Implementation |
|---------|----------------|
| Biometric Lock | Optional, BiometricPrompt + CryptoObject, encrypts master key |
| Auto-lock | 5 min background → `ActivityLifecycleCallbacks` → lock screen |
| Anti-tamper | `BuildConfig.DEBUG` checks, SafetyNet/Play Integrity API (optional) |
| Root detection | Optional warning (not blocking) |
| Screenshot prevention | `FLAG_SECURE` on sensitive screens (diary, export) |
| Keyboard caching | `textNoSuggestions` on PHI input fields |

### 2.4 Privacy Controls (User-Facing)

| Feature | Implementation | GDPR Article |
|---------|----------------|--------------|
| Delete All Data | `PrivacyControls.deleteAllData()` — wipes DB, DataStore, cache, exports | Art. 17 |
| Export All Data | `PrivacyControls.exportAllData(password)` — encrypted ZIP (AES-256-GCM) | Art. 20 |
| Revoke Biometric | `PrivacyControls.revokeBiometric()` — deletes Keystore keys | Art. 25 |
| No Analytics | Zero third-party SDKs, no Firebase, no crashlytics | Art. 25 |
| Local-only | No network permission except `INTERNET` for updates | Art. 25 |

---

## 3. Compliance Rationale

### 3.1 GDPR (General Data Protection Regulation)

| Requirement | Status | Evidence |
|-------------|--------|----------|
| **Art. 5** Lawfulness, fairness, transparency | ✅ | Local-only, no processing by controller |
| **Art. 5** Purpose limitation | ✅ | Medication tracking only |
| **Art. 5** Data minimization | ✅ | Only required fields, no telemetry |
| **Art. 5** Storage limitation | ✅ | User controls retention via delete |
| **Art. 5** Integrity & confidentiality | ✅ | Encryption at rest + in transit |
| **Art. 6** Lawful basis | ✅ | Legitimate interest (user health management) |
| **Art. 7** Consent | N/A | No consent needed — local processing |
| **Art. 12-14** Transparency | ✅ | Privacy Policy in app + Play Store |
| **Art. 15** Right of access | ✅ | Export function shows all data |
| **Art. 16** Rectification | ✅ | User edits records directly |
| **Art. 17** Right to erasure | ✅ | "Delete All Data" button |
| **Art. 18** Restriction | ✅ | User can stop using app anytime |
| **Art. 20** Portability | ✅ | Encrypted JSON export |
| **Art. 25** Privacy by design | ✅ | Local-first, encryption default, no tracking |
| **Art. 30** Records of processing | ✅ | This document |
| **Art. 32** Security of processing | ✅ | Encryption, Keystore, cert pinning |
| **Art. 33-34** Breach notification | N/A | No controller, no central database |

**Controller/Processor Analysis:** The **user is the data controller**. The app is a **tool** (processor-equivalent) running entirely on user's device. No data leaves device except version check (no personal data).

### 3.2 HIPAA (Health Insurance Portability and Accountability Act)

**Applicability:** **Does not apply.**

**Rationale:**
- App is not a "Covered Entity" (health plan, provider, clearinghouse)
- App is not a "Business Associate" (no PHI created/received on behalf of covered entity)
- No PHI transmitted to/from covered entities
- User self-enters data for personal use only

**Documentation:** This analysis serves as the documented determination per 45 CFR §164.306.

### 3.3 Medical Device Regulation (EU MDR 2017/745 / IVDR 2017/746)

**Classification:** **Not a Medical Device (SaMD)**

**Rationale per MDCG 2019-11:**
- **Intended purpose:** "Record, display, and remind medication doses; show public reference ranges; user-configurable alerts"
- **No diagnosis:** Does not interpret results, suggest treatments, or calculate doses
- **No monitoring of vital physiological processes:** User enters data manually or via OCR of labels
- **No therapeutic/diagnostic claim:** Marketing describes "medication tracker" not "clinical decision support"

**Risk Class:** N/A (not a device)

**If regulatory interpretation changes:** Technical file preparation documented in `REGULATORY_STRATEGY.md`.

### 3.4 Google Play Data Safety

| Question | Answer | Notes |
|----------|--------|-------|
| Does app collect personal data? | **No** | Local-only processing |
| Does app share data with third parties? | **No** | Zero network calls with user data |
| Is data encrypted in transit? | **Yes** | TLS 1.3 + cert pinning (GitHub API only) |
| Can users request deletion? | **Yes** | "Delete All Data" in-app |
| Data types collected | **None** | All data user-entered, stored locally |

---

## 4. Security Code Reference

### 4.1 Key Files

| File | Purpose |
|------|---------|
| `SecurityModule.kt` | Hilt module: EncryptedRoom, EncryptedDataStore, BiometricManager, CertificatePinner |
| `PrivacyControls.kt` | User-facing: deleteAllData(), exportAllData(), revokeBiometric() |
| `NetworkSecurityConfig.xml` | Cert pinning, cleartext disabled |
| `TimberSecurityTree.kt` | Log filtering (no PHI in logs) |

### 4.2 Cryptographic Parameters

| Algorithm | Parameters | Use Case |
|-----------|------------|----------|
| AES-256-GCM | 96-bit IV, 128-bit tag | Export encryption, SQLCipher |
| PBKDF2-HMAC-SHA256 | 100,000 iterations (export), 64,000 (SQLCipher) | Key derivation |
| ECDSA P-256 | Android Keystore | Biometric CryptoObject |
| TLS 1.3 | X25519, AES-256-GCM | GitHub API |

---

## 5. Incident Response

**Scope:** Local-only app → no centralized incident possible.

| Scenario | Response |
|----------|----------|
| User device compromised | User revokes biometric, deletes app data, reinstalls |
| Malicious update detected | Cert pinning blocks, Play Store removes |
| Vulnerability in dependency | Dependabot alert → patch → release |

**No breach notification required** (no controller, no central data).

---

## 6. Maintenance & Review

| Activity | Frequency | Owner |
|----------|-----------|-------|
| Dependency updates (Dependabot) | Weekly automated | DevOps |
| Security dependency scan | Per release | CI/CD |
| Cert pin rotation | Annual / on CA change | CISO |
| Privacy policy review | Annual / regulation change | Legal |
| Threat model review | Major release | CISO + CTO |

---

## 7. References

- [OWASP MASVS](https://mas.owasp.org/MASTG/General/0x04g-MASVS/)
- [Android Security Best Practices](https://developer.android.com/topic/security/best-practices)
- [GDPR Text](https://eur-lex.europa.eu/eli/reg/2016/679/oj)
- [MDCG 2019-11 Qualification of Software](https://ec.europa.eu/docsroom/documents/41883)
- [Google Play Data Safety](https://support.google.com/googleplay/android-developer/answer/10787469)

---

**Approved by:** CISO
**Next Review:** 2025-07-15