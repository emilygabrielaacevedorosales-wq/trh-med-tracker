# Data Licensing Agreement — Pharma/Academic Research

**Between:** TransCycle Health Inc. ("Licensor") and [LICENSEE NAME] ("Licensee")
**Effective Date:** [DATE]
**Version:** 1.0

---

## 1. Licensed Dataset

### 1.1 Dataset Description
| Field | Specification |
|-------|---------------|
| **Dataset Name** | TRH Real-World Evidence (RWE) Dataset v[VERSION] |
| **Cohort** | Transgender/gender-diverse adults (≥18) on hormone therapy |
| **Size** | ~[N] patients, [M] medication records, [K] lab observations |
| **Timeframe** | [START DATE] to [END DATE] (rolling 90-day lag) |
| **Refresh** | Quarterly (Q1/Q2/Q3/Q4) + annual full refresh |
| **Format** | Parquet (columnar) + FHIR R4 Bundles + Data Dictionary (JSON) |
| **Delivery** | Secure SFTP (Licensor) → Licensee VPC / Snowflake / S3 |

### 1.2 Data Fields (Representative)
| Domain | Fields |
|--------|--------|
| **Demographics** | Age (binned), Gender Identity (coded), Country/Region (NUTS2), Ethnicity (optional, binned) |
| **Medications** | Drug (RxNorm), Dose, Route, Frequency, Start/Stop Dates, Brand/Generic |
| **Regimens** | Monotherapy vs. Combination, Anti-androgen type, Progestogen use |
| **Labs** | Estradiol, Testosterone, SHBG, LH, FSH, Prolactin, Liver (ALT/AST/GGT), Lipids, Glucose, HbA1c, Creatinine/eGFR |
| **Outcomes** | Dose changes, Regimen switches, Adverse events (coded), Patient-reported symptoms |
| **Temporal** | Time on therapy, Time between labs, Visit frequency |

### 1.3 Anonymization Standard
| Technique | Parameter | Validation |
|-----------|-----------|------------|
| **k-Anonymity** | **k ≥ 5** (minimum 5 records per equivalence class) | Automated check per release |
| **l-Diversity** | **l ≥ 3** distinct sensitive values per equivalence class | Per sensitive attribute (diagnosis, outcome) |
| **Differential Privacy** | **ε = 1.0** (Laplace noise on counts/aggregates) | Applied to published statistics |
| **Generalization** | Age: 5-year bins; Geography: NUTS2; Dates: Month/Year only | No exact dates, no ZIP codes |
| **Suppression** | Rare combinations (<5) suppressed | Automated |
| **Perturbation** | Lab values: ±2% uniform noise (preserves distribution) | Validated by statistician |

**Re-identification Risk:** Assessed **< 0.01%** per ISO 27559 / NIST 800-188.

---

## 2. Permitted Uses

### 2.1 Authorized Uses
- **Pharmacovigilance / Safety Surveillance** (FDA FAERS, EMA EudraVigilance alignment)
- **Health Economics & Outcomes Research (HEOR)** — Cost-effectiveness, QoL, adherence
- **Clinical Research** — Retrospective cohort studies, RWE publications
- **Regulatory Submissions** — FDA REAL Framework, EMA RWE Guideline, HTA dossiers
- **Medical Education** — De-identified case studies, guideline development support
- **Internal Analytics** — Licensee's product development, market access, forecasting

### 2.2 Prohibited Uses
| Prohibited | Details |
|------------|---------|
| **Re-identification** | Any attempt to link to identifiable individuals |
| **Direct Marketing** | Patient-level targeting, DTC advertising |
| **Insurance/Employment** | Underwriting, risk rating, eligibility decisions |
| **Law Enforcement** | Investigations, surveillance (except valid legal process) |
| **Commercial Resale** | Sublicensing, redistributing raw data |
| **AI Training (Patient-Level)** | Training ML models on row-level data without Licensor approval |
| **Clinical Decision Support** | Real-time patient care (use Clinic Dashboard instead) |

### 2.3 AI/ML Use (Conditional)
- **Approved:** Aggregate statistics, synthetic data generation (with Licensor review)
- **Requires Amendment:** Patient-level model training, federated learning
- **Output Restriction:** Model outputs must pass **same anonymization standards** before use

---

## 3. Security Requirements

### 3.1 Licensee Obligations
| Requirement | Standard |
|-------------|----------|
| **Encryption at Rest** | AES-256 (FIPS 140-2 Level 2+) |
| **Encryption in Transit** | TLS 1.3 |
| **Access Control** | RBAC + MFA, least privilege, quarterly reviews |
| **Audit Logging** | Immutable logs (7 years): access, queries, exports |
| **Network** | Private VPC/VNet, no public internet egress for data |
| **Personnel** | Background checks, annual privacy training, NDAs |
| **Incident Response** | 24h detection → 72h notification to Licensor |

### 3.2 Certifications (Preferred)
- SOC 2 Type II
- ISO 27001
- HITRUST CSF
- FedRAMP (US government)

### 3.3 Audit Rights
- **Annual self-attestation** (security questionnaire)
- **On-site audit** (Licensor cost) every 2 years or post-incident
- **Penetration test** results shared annually

---

## 4. Publication & Dissemination

### 4.1 Pre-Publication Review
| Material | Review Period | Licensor Rights |
|----------|---------------|-----------------|
| **Abstracts/Posters** | 15 business days | Comment only (no veto) |
| **Manuscripts** | 30 business days | Comment + **veto if PHI risk** |
| **Regulatory Docs** | 10 business days | Comment only |
| **Internal Presentations** | None | N/A |

### 4.2 Publication Requirements
- **Acknowledge:** "Data provided by TransCycle Health Inc. under license"
- **Disclaimer:** "Views are authors'; not necessarily TransCycle Health Inc."
- **No PHI:** No patient-level data in publications (aggregates only, n≥5 per cell)
- **Licensor Copy:** Provide final published version within 30 days

### 4.3 Intellectual Property
- **Licensor retains** all rights to Dataset, anonymization methodology, data dictionary
- **Licensee owns** analytical outputs, publications, derived insights
- **Joint IP:** Co-developed methodologies → joint ownership (separate agreement)

---

## 5. Fees & Payment

### 5.1 License Fees
| Component | Fee | Frequency |
|-----------|-----|-----------|
| **Annual License** | $[XXX,XXX] | Annual in advance |
| **Per-Study Fee** | $[XX,XXX] | Per regulatory submission/publication |
| **Data Refresh** | Included | Quarterly |
| **Custom Extracts** | $[X,XXX]/extract | On request |
| **Analytics Support** | $[XXX]/hour | Optional, pre-approved |

### 5.2 Payment Terms
- **Net 30** from invoice
- **Late fee:** 1.5%/month
- **Currency:** USD (US) / EUR (EU)
- **Taxes:** Licensee responsible for VAT/GST; Licensor provides W-8BEN-E / EU VAT ID

### 5.3 Fee Escalation
- **Year 2+:** CPI-U + 2% (max 5%/year)
- **Scope Change:** New fields/cohorts → negotiated amendment

---

## 6. Term & Termination

### 6.1 Term
- **Initial Term:** 2 years from Effective Date
- **Renewal:** Auto-renew 1-year terms unless 90 days notice

### 6.2 Termination
| Event | Notice | Effect |
|-------|--------|--------|
| **Material Breach** | 30 days written | Cure period 15 days |
| **Insolvency** | Immediate | N/A |
| **Regulatory Prohibition** | Immediate | N/A |
| **Convenience (Licensee)** | 90 days | No refund |
| **Convenience (Licensor)** | 180 days | Pro-rata refund |

### 6.3 Post-Termination Obligations
| Obligation | Timeline |
|------------|----------|
| **Destroy all Dataset copies** | 30 days (certification required) |
| **Destroy derived datasets** | 30 days (except published results) |
| **Cease all processing** | Termination date |
| **Audit certification** | 45 days |

### 6.4 Survival
Sections 2, 3, 4, 6, 7, 8, 9, 10 survive indefinitely.

---

## 7. Representations & Warranties

### 7.1 Licensor Warranties
- Owns/controls Dataset rights
- Anonymization meets stated standards (Section 1.3)
- No known PHI in delivered Dataset
- Compliance with GDPR, HIPAA, CCPA in data collection

### 7.2 Licensee Warranties
- Valid IRB/Ethics approval for research uses
- Compliance with FDA REAL Framework / EMA RWE Guideline
- No prohibited uses (Section 2.2)
- Adequate security (Section 3)

### 7.3 Disclaimers
**DATASET PROVIDED "AS IS" — NO WARRANTY OF:**
- Completeness, accuracy, timeliness
- Fitness for specific research question
- Regulatory acceptance (FDA/EMA/HTA)
- Absence of bias (selection, confounding, missing data)

**LICENSEE ASSUMES ALL RISK** in research conclusions.

---

## 8. Indemnification

### 8.1 Licensor Indemnifies Licensee
- IP infringement (Dataset)
- Breach of Section 7.1 warranties
- PHI disclosure in Dataset

### 8.2 Licensee Indemnifies Licensor
- Prohibited uses (Section 2.2)
- Re-identification attempts
- Breach of Section 3 (security)
- Regulatory non-compliance in submissions
- Licensee's research conclusions

### 8.3 Cap
- **General:** 2x annual fees
- **PHI/IP Breach:** Uncapped
- **Willful Misconduct:** Uncapped

---

## 9. Regulatory Alignment

### 9.1 FDA REAL Framework
Dataset designed to support:
- **Data Quality:** Source verification, completeness metrics, lineage
- **Relevance:** Transgender hormone therapy population
- **Reliability:** Anonymization audit trail, reproducibility
- **Transparency:** Data dictionary, anonymization methodology published

### 9.2 EMA RWE Guideline
- **Source Population:** Clearly defined (inclusion/exclusion)
- **Data Collection:** Prospective (app) + retrospective (EHR via FHIR)
- **Quality Management:** SOPs for extraction, transformation, loading

### 9.3 HTA Readiness
- **EQ-5D-5L** mapped from symptom tracking
- **Resource Use:** Medication costs, lab frequency, visit counts
- **Subgroups:** By gender identity, age, regimen, geography

---

## 10. Governing Law & Disputes

| Region | Law | Jurisdiction | Arbitration |
|--------|-----|--------------|-------------|
| **US Licensee** | Delaware | Delaware Chancery Court | JAMS (NYC) |
| **EU/UK Licensee** | Spanish | Courts of Madrid | ICC (Madrid) |
| **Other** | Spanish | Courts of Madrid | ICC (Madrid) |

**Medication:** Mandatory before arbitration (30 days).

---

## 11. General Provisions

- **Assignment:** Licensee may not assign without Licensor consent (except to affiliate/successor)
- **Force Majeure:** Pandemic, war, regulatory change, data source loss
- **Notices:** Email + certified mail
- **Entire Agreement:** This + DPA/BAA if PHI involved
- **Amendments:** Writing signed by both parties
- **Counterparts:** Electronic signatures valid

---

## 12. Annexes

| Annex | Description |
|-------|-------------|
| **Annex A** | Data Dictionary (field definitions, codes, value sets) |
| **Annex B** | Anonymization Methodology (technical specification) |
| **Annex C** | Anonymization Audit Report (third-party) |
| **Annex D** | Re-identification Risk Assessment (ISO 27559) |
| **Annex E** | Security Questionnaire (Licensee completion) |
| **Annex F** | Publication Review Process (detailed) |
| **Annex G** | Fee Schedule (current year) |
| **Annex H** | DPA/BAA (if applicable — separate execution) |

---

## 13. Signatures

**TransCycle Health Inc. (Licensor)**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

**[LICENSEE NAME]**

________________________________________
Name: _________________________________
Title: _________________________________
Date: _________________________________

---

*This agreement requires legal review. Customize anonymization parameters, fees, and regulatory alignment per Licensee use case.*