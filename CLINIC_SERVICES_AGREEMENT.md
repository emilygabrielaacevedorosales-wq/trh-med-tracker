# Clinic Services Agreement — B2B SaaS

**Between:** TransCycle Health Inc. ("Company") and [CLINIC NAME] ("Clinic")
**Effective Date:** [DATE]
**Version:** 1.0

---

## 1. Services

### 1.1 SaaS Access
Company grants Clinic a **non-exclusive, non-transferable** right to access:
- **Clinic Dashboard** — Patient management, clinical views, analytics
- **TRH Med Tracker App (Clinic-branded)** — White-label mobile app for patients
- **FHIR Integration** — Read/write to Clinic EHR (Epic, Cerner, Athena, custom)
- **Reference Range Engine** — WPATH/Endocrine Society guidelines + Clinic overrides
- **Alerting Engine** — Missed doses, out-of-range labs, interaction flags

### 1.2 Support & Maintenance
| Tier | Response Time | Hours | Channels |
|------|---------------|-------|----------|
| **Standard** | 24h business | Mon-Fri 9-18 CET | Email, Portal |
| **Priority** | 4h business | Mon-Fri 9-18 CET | Email, Portal, Phone |
| **24/7 Critical** | 1h | 24/7/365 | Phone, PagerDuty |

**Maintenance Window:** Sundays 02:00-06:00 UTC (advance notice for emergency patches).

### 1.3 Service Level Agreement (SLA)
| Metric | Target | Credit |
|--------|--------|--------|
| **Uptime** | 99.9% monthly | 10% monthly fee per 0.1% below |
| **API Latency (p95)** | < 500ms | Service credit per schedule |
| **Support Response** | Per tier above | 5% monthly fee per missed SLA |

**Exclusions:** Force majeure, Clinic network issues, scheduled maintenance, third-party API failures.

---

## 2. Fees & Payment

### 2.1 Pricing Model
| Component | Price | Billing |
|-----------|-------|---------|
| **Platform Base** | €[X]/month | Monthly in advance |
| **Per Provider** | €[Y]/provider/month | Monthly in advance |
| **Per Patient** | €[Z]/patient/month | Monthly in arrears |
| **FHIR Integration** | €[W]/connection/month | Monthly in advance |
| **White-label Setup** | €[V] one-time | On signing |
| **Implementation** | €[U] one-time | 50% signing, 50% go-live |

### 2.2 Payment Terms
- **Net 30** from invoice date
- **Late fee:** 1.5%/month (18% APR) or max allowed by law
- **Currency:** EUR (EU clinics) / USD (US clinics)
- **Taxes:** Clinic responsible for VAT/sales tax; Company provides valid EU VAT ID

### 2.3 Price Changes
- **12-month price lock** from Effective Date
- Thereafter: **90 days notice**, max 5% increase/year (CPI-linked)

---

## 3. Implementation & Onboarding

### 3.1 Implementation Plan (Typical 8-12 weeks)
| Phase | Duration | Deliverables |
|-------|----------|--------------|
| **Discovery** | 2 weeks | Requirements, FHIR mapping, workflow design |
| **Configuration** | 3 weeks | Dashboard setup, reference ranges, alerts, branding |
| **Integration** | 3 weeks | FHIR sandbox → production, SSO (SAML/OIDC), directory sync |
| **Training** | 1 week | Clinician/admin train-the-trainer, patient onboarding materials |
| **Go-Live** | 1 week | Hypercare support, issue triage, go-live checklist |

### 3.2 Clinic Responsibilities
- Designate **Project Lead** + **Clinical Champion**
- Provide **FHIR endpoint** + test credentials
- Review/approve **reference range configurations**
- Complete **BAA + DPA** before PHI processing
- Conduct **patient consent** workflow validation

### 3.3 Data Migration
- **Scope:** Historical medication data, patient demographics (agreed in Discovery)
- **Method:** FHIR Bundle import + validation scripts
- **Validation:** Clinic signs off on 10% sample + aggregate counts

---

## 4. PHI Handling & Compliance

### 4.1 BAA Incorporated
**Business Associate Agreement (BAA)** and **Data Processing Addendum (DPA)** are incorporated by reference. Clinic = Covered Entity / Controller; Company = Business Associate / Processor.

### 4.2 FHIR Integration Scope
| Resource | Read | Write | Notes |
|----------|------|-------|-------|
| **Patient** | ✅ | ❌ | Demographics only |
| **MedicationRequest** | ✅ | ✅ | Prescriptions |
| **MedicationStatement** | ✅ | ✅ | Patient-reported |
| **Observation (labs)** | ✅ | ❌ | Hormone levels, liver, lipids |
| **Appointment** | ✅ | ✅ | Scheduling sync |
| **CarePlan** | ✅ | ❌ | Treatment plans |
| **Consent** | ✅ | ✅ | HIPAA/GDPR consent |

**Versioning:** FHIR R4 (US Core / EU Core profiles). Backward compatibility 12 months.

---

## 5. White-Label & Branding

### 5.1 Clinic Branding
- App name: "[Clinic Name] Hormone Tracker" (or Clinic choice)
- Logo, colors, splash screen, app store listing
- Custom domain: `clinic.trh-health.com` → `tracking.clinicname.health`

### 5.2 App Store Submission
| Platform | Responsibility |
|----------|----------------|
| **Apple App Store** | Company submits under Company Developer Account (Clinic as "App Store Connect User") |
| **Google Play Store** | Company submits under Company Developer Account |
| **Updates** | Company manages; Clinic approves release notes |
| **Removal** | Clinic may request removal (30 days notice) |

### 5.3 Intellectual Property
- **Company owns:** Platform, core IP, reference range engine, alerting logic
- **Clinic owns:** Patient data, clinical configurations, branding assets
- **Joint:** Co-branded UI elements (license: perpetual, royalty-free for Clinic)

---

## 6. Data Ownership & Portability

### 6.1 Data Ownership
| Data | Owner |
|------|-------|
| **Patient Health Data** | Clinic (Controller) |
| **Clinical Configurations** | Clinic |
| **Usage Analytics (aggregated)** | Company (for product improvement) |
| **Platform Logs/Metadata** | Company |

### 6.2 Data Export
- **On-demand:** Clinic Dashboard → Export (FHIR Bundle, CSV, PDF)
- **On termination:** Full export within **60 days** (Section 11.3)
- **Format:** FHIR R4, CSV, JSON — Clinic choice
- **Cost:** Included in fees (up to 1 full export/quarter; additional at cost)

---

## 7. Intellectual Property

### 7.1 Company IP
- **Patents:** PK algorithm (US 17/XXX,XXX), Discrete Mode (US 17/XXX,XXX), Virtual Cycle Mapping
- **Trademarks:** "TransCycle" ®, "TransCycle & Health" ®, Logo ® (US, EU, UK, CA, MX, BR, AR, CO)
- **Trade Secrets:** PK parameters, correction factors, ghost period thresholds, calibration logic
- **Copyright:** Platform code, UI, documentation, reference range database

### 7.2 License Grant
Clinic receives **license to use** Services per Agreement. **No assignment** of IP rights.

### 7.3 Feedback
Clinic feedback → Company owns all rights (irrevocable, royalty-free, worldwide).

---

## 8. Confidentiality

### 8.1 Definition
Non-public information: PHI, trade secrets, pricing, algorithms, patient data, business plans.

### 8.2 Obligations
- **Perpetual** for trade secrets/PHI
- **3 years** for other confidential information post-termination
- **Standard exceptions:** Public domain, independent development, legal compulsion

### 8.3 Data Protection
Company implements **Section 3 (BAA) + Section 4 (DPA)** safeguards.

---

## 9. Warranties & Disclaimers

### 9.1 Mutual Warranties
- Authority to enter Agreement
- Compliance with applicable laws
- No conflicting obligations

### 9.2 Company Warranties
- Services perform materially per Documentation
- No malicious code (viruses, backdoors, time bombs)
- Valid BAA/DPA with all sub-processors

### 9.3 Disclaimers
**NO WARRANTY** that:
- Services are error-free or uninterrupted
- Reference ranges are clinically appropriate for all patients
- Services comply with all laws in all jurisdictions (Clinic responsible for local compliance)
- Services replace clinical judgment

**MEDICAL DISCLAIMER:** Services provide **reference information only**. Not medical advice. Clinician responsible for all treatment decisions.

---

## 10. Limitation of Liability

| Cap | Amount |
|-----|--------|
| **General Liability** | 12 months' fees paid by Clinic |
| **PHI Breach (Company fault)** | **Uncapped** |
| **IP Infringement** | Uncapped |
| **Gross Negligence/Willful Misconduct** | Uncapped |
| **Consequential Damages** | **Excluded** (lost profits, data, reputation) |

**Clinic Liability Cap:** 12 months' fees (except PHI breach, IP, gross negligence).

---

## 11. Term & Termination

### 11.1 Term
- **Initial Term:** 12 months from Go-Live
- **Renewal:** Auto-renew 12 months unless 90 days notice

### 11.2 Termination for Cause
| Event | Notice | Cure Period |
|-------|--------|-------------|
| **Material breach** | 30 days written | 15 days |
| **Non-payment** | 15 days written | 10 days |
| **Insolvency/Bankruptcy** | Immediate | N/A |
| **Regulatory prohibition** | Immediate | N/A |

### 11.3 Effect of Termination
| Action | Timeline |
|--------|----------|
| **Services cease** | Termination date |
| **Data export** | Within 60 days (Section 6.2) |
| **PHI deletion** | Per BAA/DPA (30 days) |
| **Refund** | Pro-rata for prepaid unused term (if Company terminates for convenience) |

---

## 12. Indemnification

### 12.1 Company Indemnifies Clinic
- IP infringement (Company IP)
- PHI breach (Company fault)
- BAA/DPA violations
- Gross negligence/willful misconduct

### 12.2 Clinic Indemnifies Company
- Clinic's clinical decisions using Services
- Patient data accuracy/completeness
- Clinic's compliance with local laws
- Clinic branding/IP infringement

### 12.3 Procedure
- Prompt written notice
- Indemnitor controls defense (with consent)
- No settlement admitting liability without consent

---

## 13. Insurance

| Policy | Minimum | Company | Clinic |
|--------|---------|---------|--------|
| **Cyber Liability** | $5M | ✅ | Recommended |
| **Professional E&O** | $2M | ✅ | ✅ (medical malpractice) |
| **General Liability** | $1M | ✅ | ✅ |
| **Workers' Comp** | Statutory | ✅ | ✅ |

Certificates exchanged annually.

---

## 14. Force Majeure

Neither party liable for delays/failures due to:
- Pandemic, epidemic, public health emergency
- War, terrorism, civil unrest
- Government action, regulatory change
- Cloud provider outage (AWS, GCP, Azure, Railway, Supabase)
- Internet infrastructure failure

**Mitigation:** Affected party uses commercially reasonable efforts.

---

## 15. General Provisions

### 15.1 Assignment
- **Company:** May assign to affiliate or successor (merger, acquisition)
- **Clinic:** May not assign without Company consent (not unreasonably withheld)

### 15.2 Notices
- **Email:** legal@transcycle.health / [Clinic legal email]
- **Mail:** TransCycle Health Inc., [Address] / Clinic address
- **Effective:** Upon receipt (email) or 3 business days (mail)

### 15.3 Governing Law & Jurisdiction
| Region | Law | Jurisdiction |
|--------|-----|--------------|
| **EU/UK Clinics** | Spanish Law | Courts of Madrid |
| **US Clinics** | Delaware Law | Delaware Chancery Court |
| **Other** | Spanish Law | Courts of Madrid |

### 15.4 Dispute Resolution
1. Executive negotiation (30 days)
2. Mediation (JAMS/CEDECA)
3. Binding arbitration (1 arbitrator, English/Spanish)
4. **Exception:** Injunctive relief in court

### 15.5 Entire Agreement
This Agreement + BAA + DPA + Order Forms = entire agreement.

### 15.6 Severability
Unenforceable provisions severed; remainder valid.

### 15.7 Counterparts
Electronic signatures valid (DocuSign, qualified eIDAS).

---

## 16. Signatures

**TransCycle Health Inc.**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

**[CLINIC NAME]**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

---

## Annexes

| Annex | Description |
|-------|-------------|
| **Annex A** | Order Form (pricing, users, modules) |
| **Annex B** | BAA (incorporated) |
| **Annex C** | DPA (incorporated) |
| **Annex D** | SLA Details & Credit Schedule |
| **Annex E** | Implementation Plan Template |
| **Annex F** | FHIR Integration Specification |
| **Annex G** | White-Label Branding Guidelines |
| **Annex H** | Data Processing Instructions (DPA Annex 1) |

---

*This agreement requires legal review. Customize pricing, jurisdictions, and annexes per engagement.*