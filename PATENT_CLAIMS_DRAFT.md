# Patent Claims Draft — TransCycle & Health

**Confidential — Attorney-Client Privileged**
**Prepared for:** USPTO Provisional → PCT → National Phase
**Priority Date Target:** [FILING DATE]
**Inventors:** [Founder], [CTO], [Lead Architect]

---

## Patent Family Overview

| Application | Title | Status | Jurisdictions |
|-------------|-------|--------|---------------|
| **Priority 1 (Provisional)** | Pharmacokinetic Modeling System for Hormone Replacement Therapy with Virtual Cycle Mapping | Drafting | US (Provisional) |
| **Priority 2 (Provisional)** | Discrete Mode for Sensitive Health Applications | Drafting | US (Provisional) |
| **PCT/US2025/XXXXX** | Combined PCT (both inventions) | Planned | US, EP, CA, JP, AU, BR, MX, AR, CO |
| **National Phase** | Individual country filings | Planned (30 mo from priority) | Per PCT designation |

---

## PRIORITY 1: Pharmacokinetic Modeling System for Hormone Replacement Therapy with Virtual Cycle Mapping

### Technical Field
Systems and methods for personalized pharmacokinetic (PK) modeling of hormone replacement therapy (HRT) regimens, incorporating virtual menstrual/bleeding cycle mapping for transgender and gender-diverse patients.

### Background Problem
Current HRT monitoring tools:
- Use population averages, not personalized PK
- Cannot model multi-drug regimens (estradiol + anti-androgen + progestogen)
- Ignore virtual cycle physiology in transgender patients
- Lack ghost period / breakthrough bleeding detection
- No calibration from sparse patient lab data

### Invention Summary
A computational system that:
1. **Models 6+ drug PK profiles** simultaneously (oral/transdermal/injectable estradiol, spironolactone, cyproterone, bicalutamide, finasteride, dutasteride, progesterone, testosterone)
2. **Maps to 28-day virtual cycle** with follicular, ovulatory, luteal, menstrual phases — personalized to patient's hormone regimen
3. **Detects ghost periods** (hormone withdrawal bleeding without endometrium) via PK trough analysis
4. **Self-calibrates** using patient's sparse lab results (Bayesian updating of clearance/volume parameters)
5. **Generates clinical alerts** when predicted levels exceed personalized therapeutic windows

---

### Claim Set 1: System Claims (Apparatus)

#### Claim 1 (Independent)
A computer-implemented system for personalized hormone therapy monitoring, comprising:
- a non-transitory memory storing executable instructions; and
- one or more processors configured to execute the instructions to:
  - maintain a **pharmacokinetic model** for each of a plurality of hormone medications in a patient's regimen, each model comprising drug-specific absorption, distribution, metabolism, and elimination (ADME) parameters including at least clearance (CL), volume of distribution (Vd), bioavailability (F), and half-life (t½);
  - receive **patient-specific calibration data** comprising at least two serum hormone concentration measurements with associated timestamps and corresponding dosing history;
  - perform **Bayesian parameter estimation** to update the ADME parameters for each medication using the patient-specific calibration data, yielding personalized PK parameters;
  - generate a **virtual cycle timeline** of 28 days comprising at least four phases (follicular, ovulatory, luteal, menstrual) mapped to the patient's dosing schedule, wherein phase boundaries are determined by predicted hormone concentration inflection points;
  - predict **hourly hormone concentration profiles** across the virtual cycle for each medication using the personalized PK parameters and the patient's dosing schedule;
  - detect **ghost period events** by identifying predicted hormone troughs coinciding with the virtual menstrual phase that fall below a personalized breakthrough threshold;
  - generate **clinical alerts** when any predicted concentration exceeds a patient-specific therapeutic window derived from clinical guidelines and the personalized PK parameters; and
  - output the virtual cycle timeline, predicted concentration profiles, ghost period predictions, and clinical alerts to a user interface.

#### Claim 2
The system of claim 1, wherein the plurality of hormone medications comprises at least one estrogen (selected from estradiol valerate, estradiol hemihydrate, estradiol cypionate, estradiol enanthate, ethinyl estradiol, conjugated estrogens), at least one anti-androgen (selected from spironolactone, cyproterone acetate, bicalutamide, finasteride, dutasteride), and optionally at least one progestogen (selected from progesterone, medroxyprogesterone acetate, norethisterone).

#### Claim 3
The system of claim 1, wherein the Bayesian parameter estimation employs a **population prior** derived from published pharmacokinetic studies for each medication, and updates the prior using the patient-specific calibration data via Markov Chain Monte Carlo (MCMC) or variational inference to obtain posterior distributions for each ADME parameter.

#### Claim 4
The system of claim 1, wherein the virtual cycle timeline phase boundaries are dynamically adjusted based on the **predicted estradiol/progesterone ratio**, such that the follicular phase ends at the predicted estradiol peak, the ovulatory phase spans the estradiol peak ±24 hours, the luteal phase corresponds to sustained progesterone elevation, and the menstrual phase corresponds to the predicted hormone withdrawal interval.

#### Claim 5
The system of claim 1, wherein the ghost period detection comprises:
- identifying a **predicted estradiol trough** during the virtual menstrual phase;
- comparing the trough concentration to a **personalized breakthrough threshold** calculated as 20-30% of the patient's mean predicted estradiol concentration during the luteal phase; and
- flagging a ghost period event when the trough falls below the threshold for ≥48 consecutive hours.

#### Claim 6
The system of claim 1, wherein the clinical alerts comprise at least one of:
- **supra-therapeutic alert**: predicted concentration >120% of upper therapeutic window;
- **sub-therapeutic alert**: predicted concentration <80% of lower therapeutic window;
- **accumulation alert**: predicted trough concentration increasing >15% per cycle over 3 consecutive cycles;
- **interaction alert**: predicted PK parameter shift >25% when a new medication is added to the regimen.

#### Claim 7
The system of claim 1, further comprising a **local-first encrypted database** on the patient's device storing all patient-specific data, wherein the PK modeling executes entirely on the patient's device without transmitting health data to any external server.

---

### Claim Set 2: Method Claims (Process)

#### Claim 8 (Independent)
A computer-implemented method for personalized hormone therapy monitoring, executed by one or more processors, comprising:
- maintaining a pharmacokinetic model for each medication in a patient's hormone regimen, each model comprising drug-specific ADME parameters;
- receiving patient-specific calibration data comprising serum hormone measurements with timestamps and dosing history;
- performing Bayesian parameter estimation to update the ADME parameters using the calibration data, yielding personalized PK parameters;
- generating a 28-day virtual cycle timeline comprising at least four phases mapped to the patient's dosing schedule, wherein phase boundaries are determined by predicted hormone concentration inflection points;
- predicting hourly hormone concentration profiles across the virtual cycle using the personalized PK parameters;
- detecting ghost period events by identifying predicted hormone troughs during the virtual menstrual phase below a personalized breakthrough threshold;
- generating clinical alerts when predicted concentrations exceed patient-specific therapeutic windows; and
- outputting the virtual cycle timeline, predicted profiles, ghost period predictions, and alerts.

#### Claim 9
The method of claim 8, wherein the Bayesian parameter estimation uses a **hierarchical model** with population-level hyperparameters for each medication class, allowing information sharing across patients while preserving individual parameter estimates.

#### Claim 10
The method of claim 8, further comprising **validating predictions** against subsequent lab measurements and computing a **prediction accuracy score** (mean absolute percentage error), wherein the system automatically requests recalibration when accuracy falls below a threshold.

#### Claim 11
The method of claim 8, wherein the virtual cycle timeline is **synchronized** with the patient's actual bleeding/spotting patterns (if any) via user-reported data, adjusting phase boundaries to minimize discrepancy between virtual and reported cycles.

---

### Claim Set 3: Computer Program Product Claims

#### Claim 12 (Independent)
A non-transitory computer-readable storage medium storing instructions that, when executed by one or more processors, cause the processors to perform the method of claim 8.

---

### Claim Set 4: UI/UX Integration Claims

#### Claim 13
A user interface for a hormone therapy monitoring application, displayed on a mobile device, comprising:
- a **virtual cycle calendar view** depicting a 28-day cycle with color-coded phases (follicular, ovulatory, luteal, menstrual);
- a **concentration heatmap** overlay showing predicted hourly hormone levels for each medication across the cycle;
- a **ghost period indicator** visually marking predicted breakthrough bleeding windows;
- an **alert banner** displaying active clinical alerts with severity coding; and
- a **calibration prompt** appearing when prediction accuracy falls below threshold, guiding the user to enter recent lab results.

---

## PRIORITY 2: Discrete Mode for Sensitive Health Applications

### Technical Field
Systems and methods for providing plausible deniability and enhanced privacy for sensitive health applications through dynamic application disguise, biometric gating, and local-only encryption.

### Background Problem
Users in hostile environments (anti-LGBTQ+ regions, abusive households, restrictive workplaces) cannot safely have identifiable health apps on their devices. Existing "decoy" apps are static and easily detected.

### Invention Summary
A runtime application disguise system that:
1. **Dynamically changes** app icon, label, and package name at install-time and runtime
2. **Biometric gate** (fingerprint/face) with **duress mode** (alternate fingerprint → decoy content)
3. **Local-only encryption** with keys in hardware-backed Keystore/StrongBox
4. **Plausible deniability** via benign decoy content (calculator, weather, notes)
5. **No network signature** — zero telemetry, zero crash reporting, zero update checks when disabled

---

### Claim Set 5: Discrete Mode System Claims

#### Claim 14 (Independent)
A computer-implemented system for providing plausible deniability for a sensitive health application on a mobile device, comprising:
- a non-transitory memory storing executable instructions for both a **primary application** (health tracking) and a **decoy application** (benign utility); and
- one or more processors configured to execute the instructions to:
  - at **install time**, present a **decoy identity** (icon, label, package name) to the operating system and app launcher;
  - upon **launch**, present a **biometric authentication prompt** before revealing the primary application;
  - upon **successful primary biometric authentication**, decrypt the primary application's encrypted database using a key derived from the biometric credential and stored in a hardware-backed keystore, and display the primary application;
  - upon **duress biometric authentication** (pre-registered alternate biometric), decrypt a **decoy database** containing benign content and display the decoy application;
  - support **runtime identity switching** via a hidden gesture or code, changing the displayed icon, label, and recent-task thumbnail to the decoy identity without restarting the application process;
  - enforce **local-only operation** by disabling all network requests when a "discrete mode" flag is enabled, including update checks, telemetry, and crash reporting; and
  - store all health data **encrypted at rest** using AES-256-GCM with keys never leaving the hardware-backed keystore.

#### Claim 15
The system of claim 14, wherein the decoy application comprises a **fully functional calculator, weather widget, or notes app** with persistent local storage, such that forensic analysis reveals only the decoy application's data structures.

#### Claim 16
The system of claim 14, wherein the runtime identity switching modifies the **ActivityManager task description** and **PackageManager application label/icon cache** via reflection or system APIs, and clears the recent tasks screenshot to prevent leakage of primary application content.

#### Claim 17
The system of claim 14, wherein the biometric authentication uses **Android BiometricPrompt with CRYPTO_OBJECT**, such that the decryption key is bound to the biometric credential and **cannot be extracted** even with root access.

#### Claim 18
The system of claim 14, further comprising a **panic gesture** (triple-tap power button, shake, or custom pattern) that instantly:
- locks the primary application;
- switches to decoy identity;
- wipes encryption keys from memory; and
- displays the decoy application.

---

### Claim Set 6: Discrete Mode Method Claims

#### Claim 19 (Independent)
A computer-implemented method for providing plausible deniability for a sensitive health application, executed by one or more processors of a mobile device, comprising:
- installing the application with a decoy identity (icon, label, package name);
- upon launch, presenting a biometric authentication prompt;
- upon primary biometric authentication, decrypting and displaying the primary health application;
- upon duress biometric authentication, decrypting and displaying a decoy application with benign content;
- supporting runtime identity switching to the decoy identity without process restart;
- enforcing local-only operation by disabling all network requests when discrete mode is enabled; and
- storing all health data encrypted at rest with keys in a hardware-backed keystore.

---

## Filing Strategy & Timeline

| Milestone | Target Date | Action |
|-----------|-------------|--------|
| **Invention Disclosure** | Complete | Internal review with inventors |
| **Prior Art Search** | +2 weeks | USPTO/EPO databases, Google Patents, IEEE Xplore |
| **Provisional 1 Filing** | +4 weeks | USPTO (Priority 1: PK Modeling) |
| **Provisional 2 Filing** | +4 weeks | USPTO (Priority 2: Discrete Mode) |
| **PCT Filing** | +12 months | WIPO (claims combining both) |
| **National Phase Entry** | +30 months | US, EP, CA, JP, AU, BR, MX, AR, CO |
| **Prosecution** | Ongoing | Respond to office actions, amend claims |

---

## Budget Estimate (USD)

| Stage | Attorney Fees | Official Fees | Total |
|-------|---------------|---------------|-------|
| **Provisional (2)** | $8,000 | $300 | $8,300 |
| **PCT Filing** | $12,000 | $4,500 | $16,500 |
| **National Phase (8 countries)** | $60,000 | $25,000 | $85,000 |
| **Prosecution (est. 3 rounds × 8)** | $48,000 | $15,000 | $63,000 |
| **Maintenance (years 1-20, 8 countries)** | - | $80,000 | $80,000 |
| **TOTAL (20 years)** | **$128,000** | **$124,800** | **~$253,000** |

---

## Freedom to Operate (FTO) Notes

| Risk Area | Mitigation |
|-----------|------------|
| **PK modeling apps** (MyTherapy, Medisafe) | Claims limited to *virtual cycle mapping + ghost period detection + Bayesian calibration* — not general medication tracking |
| **Cycle tracking apps** (Clue, Flo) | Claims specific to *transgender HRT regimens + multi-drug PK* — not menstrual cycle prediction |
| **Decoy apps** (Calculator#, Hide It Pro) | Claims cover *runtime identity switching + duress biometric + hardware-bound keys + local-only enforcement* — not static disguise |
| **Health privacy apps** (Signal, Proton) | Claims specific to *health app context + plausible deniability for HRT* — not general messaging |

---

## Next Steps

1. **Finalize invention disclosures** with inventors (technical diagrams, code references)
2. **Conduct prior art search** (focus: PK modeling + transgender health + decoy apps)
3. **Draft provisional specifications** with enablement detail (pseudocode, equations, UI flows)
4. **File provisionals** before any public disclosure (GitHub, conferences, app store)
5. **Assign patent rights** to TransCycle Health Inc. via IP Assignment Agreements
6. **Monitor competitor filings** (quarterly patent landscape review)

---

*This draft is for internal review only. Do not distribute outside legal/engineering leadership. Final claims require patent attorney review before filing.*