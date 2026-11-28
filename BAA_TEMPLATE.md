# Business Associate Agreement (BAA) Template — HIPAA Compliant

**For:** TransCycle Health Inc. ("Business Associate") and Covered Entity Clinics
**Effective Date:** [DATE]
**Version:** 1.0

---

## 1. Definitions

| Term | Definition |
|------|------------|
| **BAA** | Business Associate Agreement |
| **Breach** | Acquisition, access, use, or disclosure of unsecured PHI not permitted by Privacy Rule |
| **Covered Entity** | Health care provider, health plan, or health care clearinghouse (the Clinic) |
| **Business Associate** | TransCycle Health Inc. (creates, receives, maintains, transmits PHI on behalf of CE) |
| **ePHI** | Electronic Protected Health Information |
| **PHI** | Protected Health Information (45 CFR §160.103) |
| **Security Incident** | Attempted or successful unauthorized access, use, disclosure, modification, or destruction of information |
| **Subcontractor** | Entity to whom BA delegates PHI functions (must sign BAA flow-down) |
| **HIPAA** | Health Insurance Portability and Accountability Act of 1996 + HITECH + Omnibus Rule |
| **NIST 800-53** | Security and Privacy Controls for Federal Information Systems |

---

## 2. Permitted Uses and Disclosures

### 2.1 Permitted Uses
Business Associate may **only** use/disclose PHI:
- To perform **Services** described in Clinic Services Agreement (SaaS access, dashboard, FHIR integration)
- For **proper management and administration** of BA (legal, accounting, compliance)
- To carry out **legal responsibilities** of BA

### 2.2 Prohibited Uses
BA shall **NOT**:
- Use PHI for marketing, advertising, or research without CE written authorization
- Sell PHI (45 CFR §164.502(a)(5)(ii))
- Use PHI for BA's own commercial advantage
- Disclose PHI to subcontractors without BAA flow-down
- Combine PHI with other data to create de-identified datasets without CE approval

### 2.3 Minimum Necessary
BA shall limit PHI access to **minimum necessary** for Services (45 CFR §164.502(b), §164.514(d)).

---

## 3. Safeguards (Administrative, Physical, Technical)

BA shall implement **NIST 800-53 Rev. 5** controls mapped to HIPAA Security Rule:

### 3.1 Administrative Safeguards (45 CFR §164.308)
| Control | Implementation |
|---------|----------------|
| **Security Officer** | Designated CISO (contact: ciso@transcycle.health) |
| **Workforce Training** | Annual HIPAA training + role-based security training (tracked in LMS) |
| **Access Management** | Role-based access (RBAC), quarterly access reviews, immediate revocation on termination |
| **Incident Response** | IR Plan (NIST 800-61), 72h detection → 60d breach notification |
| **BAA Flow-Down** | All subcontractors sign BAA before PHI access |
| **Contingency Plan** | Daily encrypted backups, RTO < 4h, RPO < 1h, annual DR test |

### 3.2 Physical Safeguards (45 CFR §164.310)
| Control | Implementation |
|---------|----------------|
| **Facility Access** | Cloud infrastructure (Railway, Supabase) — SOC 2 Type II, ISO 27001 |
| **Workstation Security** | Encrypted disks (FileVault/BitLocker), auto-lock 15min, remote wipe (MDM) |
| **Device Media** | No PHI on portable media; disposal per NIST 800-88 |

### 3.3 Technical Safeguards (45 CFR §164.312)
| Control | Implementation |
|---------|----------------|
| **Access Control** | Unique user IDs, MFA (TOTP/WebAuthn), emergency access procedure |
| **Audit Controls** | Immutable audit logs (Sentry + Supabase pgAudit), 7-year retention |
| **Integrity** | TLS 1.3 everywhere, AES-256-GCM at rest, HMAC-SHA256 for API integrity |
| **Transmission Security** | TLS 1.3 + certificate pinning, no plaintext PHI in transit |
| **Encryption** | **At rest:** AES-256-GCM (Supabase pgcrypto, Railway volumes). **In transit:** TLS 1.3. **Key mgmt:** AWS KMS / GCP KMS (FIPS 140-2 Level 3) |

---

## 4. Subcontractors (Flow-Down BAAs)

| Subcontractor | Service | BAA Status | Data Processed |
|---------------|---------|------------|----------------|
| **Supabase** | PostgreSQL database, auth, storage | ✅ Executed | ePHI (patient records, clinical notes) |
| **Railway** | Application hosting, compute | ✅ Executed | ePHI (in-memory processing) |
| **Sentry** | Error tracking, performance monitoring | ✅ Executed | **No PHI** — scrubbed via `beforeSend` |
| **Stripe** | Billing, subscriptions | ✅ Executed | **No PHI** — payment data only |
| **SendGrid** | Transactional email (appointment reminders) | ✅ Executed | **Minimal PHI** — patient name, appointment time |
| **GitHub** | Source code, CI/CD | ✅ Executed | **No PHI** — code only |

**All subcontractors:** Execute BAA before onboarding. Maintain current BAA inventory. Notify CE of changes within 30 days.

---

## 5. Individual Rights Support (45 CFR §164.524, §164.526, §164.528)

BA shall assist CE within **10 business days**:

| Right | BA Support |
|-------|------------|
| **Access (45 CFR §164.524)** | Provide patient data export via Clinic Dashboard (FHIR Bundle, JSON, PDF) |
| **Amendment (45 CFR §164.526)** | Enable clinician to append amendments; maintain audit trail |
| **Accounting of Disclosures (45 CFR §164.528)** | Provide disclosure log (date, recipient, purpose, what disclosed) |

---

## 6. Breach Notification

| Event | Timeline | Method |
|-------|----------|--------|
| **Security Incident detected** | Within 24 hours | Internal IR team → CISO |
| **Confirmed Breach (BA → CE)** | **Without unreasonable delay, max 60 calendar days** | Written notice to CE Privacy Officer + email |
| **Breach Details** | Included in notice | Description, PHI types, steps to mitigate, contact info |

**BA bears all costs** of breach response (forensics, notification, credit monitoring, regulatory fines).

---

## 7. Term and Termination

### 7.1 Term
Effective Date → termination of Clinic Services Agreement.

### 7.2 Termination for Cause
Either party may terminate with **30 days written notice** for material breach uncured after 15 days.

### 7.3 Effect of Termination
| Action | Timeline |
|--------|----------|
| **Return/destroy all PHI** | Within 30 days of termination |
| **Certification of destruction** | Within 45 days (signed by BA Security Officer) |
| **Retain only** | PHI required by law (min 6 years per HIPAA) |

### 7.4 Survival
Sections 3, 4, 5, 6, 7, 8, 9, 10 survive termination indefinitely.

---

## 8. HIPAA Audit Rights

| Right | Details |
|-------|---------|
| **CE Audit** | Annual on-site/remote audit (BA provides SOC 2 Type II report in lieu) |
| **Scope** | BA's HIPAA compliance, subcontractor BAAs, incident logs, access logs |
| **Cost** | BA bears cost of SOC 2; CE bears cost of on-site audit |
| **Confidentiality** | Audit findings subject to NDA |

---

## 9. State Law Preemption

**Stricter law applies:**

| State | Law | Key Requirements |
|-------|-----|------------------|
| **Texas** | HB 300 | Broader PHI definition, stricter breach notice (60d → 30d), higher penalties |
| **California** | CMIA (Civil Code §56) | Patient authorization for most disclosures, stricter consent |
| **New York** | SHIELD Act | Expanded breach definition, data security requirements |
| **Illinois** | BIPA | Biometric data protections (if applicable) |

BA shall comply with **all applicable state laws** where CE operates.

---

## 10. Indemnification

### 10.1 BA Indemnifies CE
Uncapped for:
- HIPAA violations (civil/criminal penalties)
- BA's negligence/willful misconduct
- Subcontractor BAA breaches
- Failure to notify breach per Section 6

### 10.2 CE Indemnifies BA
For:
- CE's failure to provide accurate patient data
- CE's misuse of platform beyond Services scope
- Third-party claims arising from CE's clinical decisions

---

## 11. Insurance

BA shall maintain:
| Policy | Minimum Limit |
|--------|---------------|
| **Cyber Liability** | $5M (covers HIPAA fines, breach response, ransomware) |
| **Professional E&O** | $2M |
| **General Liability** | $1M |
| **Workers' Comp** | Statutory |

CE named as additional insured on Cyber/E&O. Certificates provided annually.

---

## 12. Dispute Resolution

1. **Good faith negotiation** (30 days)
2. **Mediation** (JAMS, San Francisco/Madrid)
3. **Binding Arbitration** (JAMS Streamlined Rules, 1 arbitrator)
4. **Governing Law:** Delaware (US) / Spain (EU) — per Clinic Services Agreement

---

## 13. General Provisions

- **Amendment:** Writing signed by both parties
- **Assignment:** BA may not assign without CE consent (except to affiliate/successor)
- **No Third-Party Beneficiaries:** Except patients (as HIPAA intended beneficiaries)
- **Force Majeure:** Pandemic, war, cloud provider outage, regulatory change
- **Notices:** Email + certified mail to legal@transcycle.health / CE Privacy Officer

---

## 14. Signatures

**Covered Entity (Clinic)**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

**Business Associate — TransCycle Health Inc.**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

---

## Appendix A: NIST 800-53 Control Mapping

| HIPAA Standard | NIST 800-53 Control | BA Implementation |
|----------------|---------------------|-------------------|
| §164.308(a)(1) | PM-1, PM-9, PL-1 | Security Program Plan, Risk Assessment |
| §164.308(a)(3) | AC-1, AC-2, AC-3, AC-6 | Access Control Policy, Least Privilege |
| §164.308(a)(4) | AT-1, AT-2, AT-3 | Security Training Program |
| §164.308(a)(5) | AU-1, AU-2, AU-3, AU-6 | Audit Logging, Review, Alerting |
| §164.308(a)(6) | IR-1, IR-2, IR-4, IR-6 | Incident Response Plan, Testing |
| §164.310(a) | PE-1, PE-2, PE-3 | Physical Access Authorizations |
| §164.312(a) | IA-1, IA-2, IA-5, IA-8 | Identification & Authentication (MFA) |
| §164.312(b) | AU-1, AU-2, AU-3 | Audit Controls |
| §164.312(c) | SC-1, SC-8, SC-13, SC-28 | Transmission Confidentiality, Integrity |
| §164.312(d) | IA-1, IA-2, IA-5 | Person/Entity Authentication |
| §164.312(e) | SC-1, SC-13, SC-28 | Transmission Security (TLS 1.3, AES-256) |

---

*This template requires legal review before execution. Customize for each clinic engagement.*