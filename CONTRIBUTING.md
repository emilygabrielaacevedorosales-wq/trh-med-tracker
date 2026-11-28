# Contributing to TRH Med Tracker

Thank you for your interest in contributing! This project helps trans and gender-diverse people track their hormone therapy safely and privately. Every contribution matters.

---

## 📋 Table of Contents

1. [Code of Conduct](#code-of-conduct)
2. [Ways to Contribute](#ways-to-contribute)
3. [Development Setup](#development-setup)
4. [Pull Request Process](#pull-request-process)
5. [Coding Standards](#coding-standards)
6. [Testing Requirements](#testing-requirements)
7. [Security & Privacy](#security--privacy)
8. [Medical Content Guidelines](#medical-content-guidelines)
9. [Release Process](#release-process)
10. [Recognition](#recognition)

---

## Code of Conduct

**This project follows the [Contributor Covenant v2.1](CODE_OF_CONDUCT.md).** By participating, you agree to uphold this code. Please read it before contributing.

---

## Ways to Contribute

### 🐛 Bug Reports
- Search existing issues first
- Use the bug report template
- Include: device, Android version, app version, steps to reproduce, logs (no health data!)

### ✨ Feature Requests
- Open a discussion first for significant features
- Consider: local-first architecture, privacy impact, medical scope
- Small improvements welcome directly via PR

### 📝 Documentation
- Fix typos, clarify wording, add translations
- Update in-app help text, README, legal docs
- Medical disclaimer accuracy is critical

### 🌍 Translations
- Add/edit `res/values-<lang>/strings.xml`
- Focus on: Spanish, Catalan, Basque, Galician, English, French, German, Portuguese, Italian
- Medical terms: use standard clinical terminology per language

### 💻 Code Contributions
- Bug fixes, performance, accessibility, UI polish
- New features aligned with roadmap (check issues labeled `help wanted`)
- Refactoring with tests

### 🔒 Security
- **Report vulnerabilities privately:** security@trh-med-tracker.app (or GitHub Security Advisories)
- Do NOT open public issues for security flaws

---

## Development Setup

### Prerequisites
- **JDK 21** (Temurin/Eclipse Adoptium recommended)
- **Android Studio Ladybug+** or **IntelliJ IDEA** with Android plugin
- **Android SDK 34** (compileSdk), **minSdk 24**
- **Gradle 8.5+** (wrapper included)

### Clone & Build
```bash
git clone https://github.com/your-org/trh-med-tracker.git
cd trh-med-tracker
./gradlew assembleDebug
```

### Run Tests
```bash
# Unit tests
./gradlew test

# Instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest

# All checks (lint, detekt, tests)
./gradlew check
```

### Key Gradle Tasks
| Task | Purpose |
|------|---------|
| `assembleDebug` | Build debug APK |
| `assembleRelease` | Build release AAB (requires signing config) |
| `test` | Unit tests |
| `connectedAndroidTest` | Instrumented tests |
| `lint` | Android Lint |
| `detekt` | Kotlin static analysis |
| `ktlintCheck` | Kotlin formatting check |
| `ktlintFormat` | Auto-format Kotlin |

---

## Pull Request Process

### 1. Before You Start
- Check existing issues/PRs for duplicates
- For new features: open a Discussion or Issue first
- Fork the repo, create a branch: `feat/short-description` or `fix/short-description`

### 2. Development
- Write code following [Coding Standards](#coding-standards)
- Add/update tests for new functionality
- Update documentation if user-facing changes
- Run `./gradlew check` locally — must pass

### 3. Commit Messages
Follow [Conventional Commits](https://www.conventionalcommits.org/):
```
feat: add biometric lock timeout setting
fix: prevent crash on empty medication list
docs: update medical disclaimer for v1.1
refactor: extract dose calculation to UseCase
test: add unit tests for ExportUseCase
security: update SQLCipher to 4.6.0
```

### 4. PR Requirements
- [ ] Targets `main` branch
- [ ] Passes all CI checks (lint, detekt, tests)
- [ ] Includes tests for new code (>80% coverage for new logic)
- [ ] Updates CHANGELOG.md (unreleased section)
- [ ] No health data in screenshots/logs
- [ ] Signed-off commits (DCO): `git commit -s`

### 5. Review Process
- Maintainers review within 5 business days
- Address feedback promptly
- Squash commits on merge (maintainers handle)
- Merged PRs auto-close linked issues

---

## Coding Standards

### Language
- **Kotlin 1.9+** (modern idioms, coroutines, flow)
- **No Java** in new code (legacy only)

### Architecture
- **Clean Architecture** + **MVVM** + **UseCases**
- Modules: `app`, `data`, `domain`, `presentation`, `shared`
- Dependency direction: `presentation` → `domain` ← `data`

### Key Patterns
| Pattern | Usage |
|---------|-------|
| Repository | Data layer abstraction (`MedicationRepository`) |
| UseCase | Single-responsibility business logic (`CalculateNextDoseUseCase`) |
| StateFlow/LiveData | UI state (`MedicationListViewModel`) |
| Sealed classes | State/Result modeling (`Result<Success, Error>`) |
| Coroutines + Flow | Async, streams (`Flow<List<Medication>>`) |

### Formatting
- **ktlint** (standard Android style) — run `./gradlew ktlintFormat`
- **detekt** for static analysis — zero tolerance for warnings
- **Max line length:** 120 chars
- **Indentation:** 4 spaces, no tabs

### Naming
| Element | Convention |
|---------|------------|
| Packages | `com.trh.medtracker.<layer>.<feature>` |
| Classes | PascalCase (`MedicationRepository`) |
| Functions/Properties | camelCase (`getMedications()`) |
| Constants | UPPER_SNAKE_CASE (`MAX_DOSE_ENTRIES`) |
| Boolean | `is`/`has`/`can`/`should` prefix (`isExpired`) |
| Coroutines | Suspend functions for one-shots, Flow for streams |

### Imports
- Explicit imports (no `.*`)
- Group: stdlib → AndroidX → Third-party → Project
- Remove unused (IDE auto-organize)

### Architecture Rules (Enforced by Detekt)
- ❌ No `android.*` in `domain` module
- ❌ No `presentation` imports in `data`/`domain`
- ❌ No direct ViewModel instantiation
- ✅ Use `@Inject` / Koin for DI
- ✅ Repository interfaces in `domain`, implementations in `data`

---

## Testing Requirements

### Unit Tests (Domain/Data Layers)
- **Target:** >90% coverage for `domain` and `data` modules
- **Framework:** JUnit 5 + Mockito-Kotlin + Turbine (Flow testing)
- **Location:** `module/src/test/kotlin/...`
- **Run:** `./gradlew :domain:test :data:test`

### Instrumented Tests (UI/Integration)
- **Framework:** Espresso + Robolectric (for non-UI)
- **Location:** `app/src/androidTest/kotlin/...`
- **Run:** `./gradlew connectedAndroidTest`

### Test Principles
- **Test behavior, not implementation**
- **One assertion per test** (generally)
- **Descriptive names:** `shouldReturnNextDose_whenScheduleIsDaily()`
- **Arrange-Act-Assert** structure
- **No flaky tests** — fix or quarantine immediately

### Test Data
- **Never use real health data** in tests
- Use **fakes/builders** for test objects
- `TestDataFactory` for common scenarios

---

## Security & Privacy

### Non-Negotiables
- **Zero telemetry/analytics/crash reporting SDKs**
- **Zero third-party network calls** except GitHub version check
- **All health data encrypted at rest** (SQLCipher, EncryptedPreferences)
- **No backup** (`android:allowBackup="false"`)
- **Certificate pinning** for GitHub API
- **Biometric keys in Keystore** (hardware-backed when available)

### Adding Dependencies
- **Audit first:** `./gradlew dependencyCheckAnalyze` (OWASP)
- **Prefer:** AndroidX, Google, JetBrains, well-maintained OSS
- **Avoid:** Analytics, crash reporting, advertising, tracking SDKs
- **Document:** Add to `LICENSES_THIRD_PARTY.md`

### Secrets
- **Never commit:** API keys, keystore passwords, signing configs
- Use `.env` (gitignored) or CI secrets for local/CI builds
- `local.properties` for SDK paths only

### Security Reviews
- Required for: crypto changes, new permissions, network calls, export/import
- Request review via PR label `security-review`

---

## Medical Content Guidelines

**This is critical.** Inaccurate medical content can cause harm.

### Reference Ranges & Alerts
- **Source required:** WPATH SOC v8, Endocrine Society guidelines, PMID/DOI
- **Format:** `ranges.yaml` + `alerts.yaml` (synced from trh-literature-watcher)
- **Never hardcode** ranges in Kotlin — always from config
- **Version ranges:** Include `effectiveDate`, `sourceGuideline`, `version`

### Adding Medical Content
1. Open issue with **source citation** (PMID, DOI, guideline URL)
2. PR updates `resources/ranges.yaml` + `resources/alerts.yaml`
3. **Two maintainer approvals** required (one clinical background preferred)
4. Changelog entry: `CHANGELOG.md` with clinical rationale

### Disclaimer Updates
- Any change to `MEDICAL_DISCLAIMER.md` requires legal review
- In-app disclaimer must match repo version exactly

### Prohibited
- ❌ Dosage recommendations
- ❌ "Safe/unsafe" labels without guideline backing
- ❌ Drug interaction claims beyond published evidence
- ❌ Diagnostic language ("your levels indicate...")

---

## Release Process

### Versioning
**Semantic Versioning:** `MAJOR.MINOR.PATCH`
- MAJOR: Breaking changes, architecture shifts
- MINOR: New features, backward compatible
- PATCH: Bug fixes, translations, docs

### Release Checklist
- [ ] All CI passes on `main`
- [ ] CHANGELOG.md updated
- [ ] Version bumped in `gradle.properties` + `app/build.gradle.kts`
- [ ] Signed AAB built: `./gradlew bundleRelease`
- [ ] Internal test track on Play Console
- [ ] Privacy Policy / Legal docs current
- [ ] Data Safety form updated if needed
- [ ] GitHub Release with notes + checksums
- [ ] F-Droid metadata updated (if applicable)

### Signing
- **Play App Signing** (Google manages release key)
- **Upload key** stored securely (CI secret, not in repo)
- **Debug key** auto-generated (not for distribution)

---

## Recognition

Contributors are recognized in:
- `CONTRIBUTORS.md` (auto-generated from git)
- GitHub Release notes
- In-app "About → Contributors" screen (optional)

**Thank you for making trans healthcare tools better!** 🏳️‍⚧️

---

## Questions?

- **General:** GitHub Discussions
- **Bugs:** GitHub Issues (template)
- **Security:** security@trh-med-tracker.app
- **Medical content:** Tag `@medical-reviewers` in PR
- **Legal/Privacy:** Tag `@legal-counsel` in PR

---

*Last updated: January 15, 2025*
*Version 1.0*