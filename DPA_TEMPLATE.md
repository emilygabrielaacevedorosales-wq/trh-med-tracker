# Data Processing Addendum (DPA) — GDPR Article 28

**Between:** TransCycle Health Inc. ("Processor") and Controller (Clinic / Data Controller)
**Effective Date:** [DATE]
**Version:** 1.0

---

## 1. Subject Matter, Duration, Nature, Purpose

| Element | Details |
|---------|---------|
| **Subject Matter** | Processing of personal data for TRH Med Tracker Clinic Dashboard services |
| **Duration** | Term of Clinic Services Agreement + 30 days post-termination |
| **Nature** | SaaS platform: patient management, clinical dashboard, FHIR integration, analytics |
| **Purpose** | Provide medication tracking, clinical decision support reference ranges, appointment scheduling, patient communication |

---

## 2. Categories of Data Subjects & Personal Data

### 2.1 Data Subjects
- **Patients** (transgender/gender-diverse individuals on hormone therapy)
- **Clinicians** (endocrinologists, GPs, nurses, pharmacists)
- **Clinic Staff** (administrators, front desk, billing)

### 2.2 Personal Data Categories
| Category | Data Types | Special Category (Art. 9) |
|----------|------------|---------------------------|
| **Identity** | Name, email, phone, date of birth, national ID, pronouns | No |
| **Health Data** | Medications, doses, lab results, diagnoses, clinical notes, hormone levels, menstrual/bleeding patterns | **Yes (Art. 9(1))** |
| **Administrative** | Appointments, billing codes, insurance, consent records | No |
| **Technical** | IP address, device ID, login timestamps, audit logs, error reports | No |
| **Biometric** | Face/Fingerprint (optional app lock — stored on device only, not transmitted) | **Yes (Art. 9(1))** |

---

## 3. Controller Obligations & Instructions

### 3.1 Controller Responsibilities
- Ensure **lawful basis** for each processing activity (Art. 6 + Art. 9)
- Provide **privacy notice** to patients (Art. 13/14)
- Obtain **explicit consent** where required (Art. 9(2)(a))
- Conduct **DPIA** for high-risk processing (Art. 35) — Processor assists
- Maintain **Record of Processing Activities (ROPA)** (Art. 30)

### 3.2 Documented Instructions
Controller instructs Processor via:
1. This DPA
2. Clinic Services Agreement (Scope of Services)
3. Written instructions via Clinic Dashboard settings
4. Data Processing Instructions Addendum (Annex 1)

**Processor shall not process outside instructions** unless required by EU/Member State law (Art. 28(3)(a)).

---

## 4. Processor Obligations

### 4.1 Confidentiality (Art. 28(3)(b))
- All personnel sign **confidentiality agreements** (perpetual for health data)
- Annual confidentiality training
- Access on **need-to-know** basis only

### 4.2 Security of Processing (Art. 28(3)(c), Art. 32)
| Measure | Implementation |
|---------|----------------|
| **Pseudonymization** | Patient IDs hashed (SHA-256 + salt) in analytics; direct identifiers separated |
| **Encryption at Rest** | AES-256-GCM (Supabase pgcrypto, Railway encrypted volumes) |
| **Encryption in Transit** | TLS 1.3 everywhere (internal + external) |
| **Resilience** | Multi-AZ deployment (Railway), automated failover, RTO < 4h |
| **Testing** | Annual pentest (OWASP ASVS), quarterly vulnerability scans, continuous SAST/DAST |
| **Certifications** | SOC 2 Type II, ISO 27001 (Supabase, Railway) |

### 4.3 Sub-processors (Art. 28(2), (4))
| Sub-processor | Purpose | Location | Safeguards |
|---------------|---------|----------|------------|
| **Supabase** | Database, Auth, Storage | US (EU region available) | SCCs, SOC 2, ISO 27001, DPA |
| **Railway** | App Hosting, Compute | US (EU region available) | SCCs, SOC 2 |
| **Sentry** | Error Monitoring | US | SCCs, **No PHI** (scrubbed) |
| **Stripe** | Billing | US/EU | SCCs, PCI DSS, **No PHI** |
| **SendGrid** | Transactional Email | US/EU | SCCs, **Minimal PHI** |
| **GitHub** | Source Code, CI/CD | US | SCCs, **No PHI** |

**Sub-processor Flow-Down:** All sub-processors bound by **written contract** with **same data protection obligations** (Art. 28(4)).

**Prior Notification:** Processor informs Controller of **any intended changes** to sub-processors **30 days in advance**. Controller may object within 14 days.

### 4.4 Data Subject Rights Assistance (Art. 28(3)(e))
Processor assists Controller within **10 business days**:

| Right | Processor Support |
|-------|-------------------|
| **Access (Art. 15)** | Patient data export via Dashboard (FHIR Bundle, JSON, CSV) |
| **Rectification (Art. 16)** | Enable clinician edit; audit trail maintained |
| **Erasure (Art. 17)** | "Delete Patient" function (cascades to sub-processors via API) |
| **Restriction (Art. 18)** | "Restrict Processing" flag (blocks all non-essential processing) |
| **Portability (Art. 20)** | Machine-readable export (FHIR R4 Bundle) |
| **Objection (Art. 21)** | Opt-out flags respected in processing logic |
| **Automated Decisions (Art. 22)** | No solely automated decisions with legal effects |

### 4.5 Breach Notification (Art. 33, 28(3)(f))
| Event | Timeline | Details |
|-------|----------|---------|
| **Processor detects breach** | **Without undue delay, max 24h** | Notify Controller DPO + Security Officer |
| **Notification Content** | Per Art. 33(3) | Nature, categories, approx. numbers, DPO contact, likely consequences, measures taken |

### 4.6 DPIA Cooperation (Art. 28(3)(f), Art. 35)
Processor provides:
- Technical/organizational measures documentation
- Sub-processor inventory
- Data flow diagrams
- Security certifications (SOC 2, ISO 27001)
- **No charge** for standard cooperation; custom DPIA support at agreed rates

### 4.7 Deletion/Return on Termination (Art. 28(3)(g))
| Action | Timeline |
|--------|----------|
| **Delete all personal data** | Within 30 days of termination |
| **Destroy backups** | Within 60 days (backup rotation) |
| **Certification of deletion** | Signed by Processor DPO within 45 days |
| **Exception** | Data required by law (retained per retention schedule) |

### 4.8 Audit Rights (Art. 28(3)(h))
| Right | Details |
|-------|---------|
| **Controller Audit** | Annual, on-site or remote (Controller bears cost) |
| **Scope** | Processor's Art. 32 measures, sub-processor compliance, incident logs |
| **Report** | Shared with Controller; confidential |
| **Alternative** | SOC 2 Type II report accepted in lieu of on-site audit |

---

## 5. International Transfers (Chapter V GDPR)

### 5.1 Transfer Mechanism
| Sub-processor | Mechanism | Status |
|---------------|-----------|--------|
| **Supabase (US)** | **SCCs (2021/914) Module 2** + UK Addendum | ✅ Executed |
| **Railway (US)** | **SCCs Module 2** | ✅ Executed |
| **Sentry (US)** | **SCCs Module 2** | ✅ Executed |
| **Stripe (US/EU)** | **SCCs Module 2** + Adequacy (EU entities) | ✅ Executed |
| **SendGrid (US)** | **SCCs Module 2** | ✅ Executed |
| **GitHub (US)** | **SCCs Module 2** | ✅ Executed |

### 5.2 Supplementary Measures (Schrems II)
- **Encryption in transit/rest** (Processor holds keys — sub-processors cannot decrypt PHI)
- **Pseudonymization** before transfer to analytics sub-processors
- **Contractual commitments** from sub-processors to challenge government access requests
- **Transparency reports** monitored quarterly

### 5.3 EU/UK Representation (Art. 27)
**Not required** — Processor is not established in EU/UK but processes data of EU/UK data subjects **on behalf of EU/UK Controllers** (Art. 3(2) — Processor role).

---

## 6. Liability (Art. 82 GDPR)

| Principle | Application |
|-----------|-------------|
| **Joint/ Several Liability** | Controller + Processor jointly liable for full damage |
| **Processor Liability** | Only for non-compliance with Processor-specific obligations or acting outside Controller instructions |
| **Exculpation** | Processor not liable if proves "not in any way responsible" for damaging event |
| **Indemnification** | Mutual indemnification per Clinic Services Agreement Section 10 |

---

## 7. Records of Processing Activities (Art. 30)

Processor maintains **ROPA** including:
- Controller name + contact
- Processing purposes
- Data subject + personal data categories
- Sub-processor list
- Third-country transfers + safeguards
- Retention schedules
- Security measures (Art. 32 summary)

**Available to Controller** on request (redacted for security-sensitive details).

---

## 8. Data Protection Officer (Art. 37)

| Role | Contact |
|------|---------|
| **Processor DPO** | dpo@transcycle.health |
| **Controller DPO** | [Controller to provide] |

DPOs serve as **primary contact** for DPA matters, supervisory authorities, data subjects.

---

## 9. Term & Termination

| Provision | Details |
|-----------|---------|
| **Term** | Aligned with Clinic Services Agreement |
| **Termination for Cause** | 30 days written notice for material breach |
| **Effect of Termination** | Section 4.7 applies (deletion/return) |
| **Survival** | Sections 4, 5, 6, 7, 8 survive indefinitely |

---

## 10. Governing Law & Jurisdiction

- **Governing Law:** Spanish law (Controller in Spain) / Delaware law (Controller in US)
- **Jurisdiction:** Courts of Madrid (EU) / Delaware Chancery Court (US)
- **Supervisory Authority:** AEPD (Spain) / ICO (UK) / State AG (US)

---

## 11. Annexes

| Annex | Description |
|-------|-------------|
| **Annex 1** | Data Processing Instructions (Controller → Processor) |
| **Annex 2** | Technical/Organizational Measures (Art. 32 detail) |
| **Annex 3** | Sub-processor Inventory (current as of Effective Date) |
| **Annex 4** | SCCs (Controller → Processor) — if Controller in EU, Processor in US |
| **Annex 5** | Data Flow Diagram |

---

## 12. Signatures

**Controller**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

**Processor — TransCycle Health Inc.**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

---

*This DPA incorporates GDPR Art. 28 requirements. Customize Annexes for each engagement.*