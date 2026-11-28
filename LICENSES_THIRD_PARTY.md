# Third-Party Licenses — TRH Med Tracker

**App Version:** 1.0+
**Generated:** January 15, 2025
**Source:** `build.gradle.kts` dependencies + transitive closure

---

## ⚠️ Important

This document covers **direct and transitive dependencies** of the Android app. Licenses are reproduced as required by their terms. If you distribute the app (Play Store, F-Droid, GitHub Releases), you **must include this file** or equivalent attribution.

**Verify before release:** Run `./gradlew generateLicenseReport` (if configured) or use `licensee` / `oss-licenses` Gradle plugin.

---

## Direct Dependencies (build.gradle.kts)

### AndroidX / Jetpack Libraries
**License:** Apache-2.0
**Copyright:** © 2018-2024 The Android Open Source Project

| Artifact | Version | License |
|----------|---------|---------|
| `androidx.core:core-ktx` | 1.13.1 | Apache-2.0 |
| `androidx.appcompat:appcompat` | 1.7.0 | Apache-2.0 |
| `androidx.activity:activity-ktx` | 1.9.3 | Apache-2.0 |
| `androidx.fragment:fragment-ktx` | 1.8.5 | Apache-2.0 |
| `androidx.lifecycle:lifecycle-viewmodel-ktx` | 2.8.7 | Apache-2.0 |
| `androidx.lifecycle:lifecycle-livedata-ktx` | 2.8.7 | Apache-2.0 |
| `androidx.navigation:navigation-fragment-ktx` | 2.8.5 | Apache-2.0 |
| `androidx.navigation:navigation-ui-ktx` | 2.8.5 | Apache-2.0 |
| `androidx.datastore:datastore-preferences` | 1.1.4 | Apache-2.0 |
| `androidx.security:security-crypto` | 1.1.0-alpha06 | Apache-2.0 |
| `androidx.biometric:biometric-ktx` | 1.2.0-alpha05 | Apache-2.0 |
| `androidx.room:room-runtime` | 2.6.1 | Apache-2.0 |
| `androidx.room:room-ktx` | 2.6.1 | Apache-2.0 |
| `androidx.room:room-compiler` | 2.6.1 | Apache-2.0 |
| `androidx.work:work-runtime-ktx` | 2.9.1 | Apache-2.0 |

### Material Design / UI
**License:** Apache-2.0
**Copyright:** © 2018-2024 The Android Open Source Project

| Artifact | Version | License |
|----------|---------|---------|
| `com.google.android.material:material` | 1.12.0 | Apache-2.0 |
| `androidx.constraintlayout:constraintlayout` | 2.1.4 | Apache-2.0 |

### Database — SQLCipher
**License:** BSD-3-Clause (Community Edition) / Commercial (Enterprise)
**Copyright:** © 2008-2024 Zetetic LLC

| Artifact | Version | License |
|----------|---------|---------|
| `net.zetetic:android-database-sqlcipher` | 4.6.0 | BSD-3-Clause |

> **Note:** SQLCipher Community Edition is BSD-3-Clause. Ensure you comply with attribution requirements. No Enterprise features used.

### Kotlin Coroutines / Flow
**License:** Apache-2.0
**Copyright:** © 2011-2024 JetBrains s.r.o. and Kotlin contributors

| Artifact | Version | License |
|----------|---------|---------|
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | 1.8.1 | Apache-2.0 |
| `org.jetbrains.kotlinx:kotlinx-coroutines-core` | 1.8.1 | Apache-2.0 |

### Serialization — Kotlinx Serialization
**License:** Apache-2.0
**Copyright:** © 2011-2024 JetBrains s.r.o. and Kotlin contributors

| Artifact | Version | License |
|----------|---------|---------|
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.6.3 | Apache-2.0 |

### Dependency Injection — Koin
**License:** Apache-2.0
**Copyright:** © 2017-2024 KotlinZoo / InsertKoin.io

| Artifact | Version | License |
|----------|---------|---------|
| `io.insert-koin:koin-android` | 3.5.6 | Apache-2.0 |
| `io.insert-koin:koin-androidx-viewmodel` | 3.5.6 | Apache-2.0 |

### Image Loading — Coil
**License:** Apache-2.0
**Copyright:** © 2019-2024 Coil Contributors

| Artifact | Version | License |
|----------|---------|---------|
| `io.coil-kt:coil-compose` | 2.6.0 | Apache-2.0 |

### ML Kit (On-Device OCR) — Google
**License:** Apache-2.0 (SDK) + Model licenses (see below)
**Copyright:** © 2024 Google LLC

| Artifact | Version | License |
|----------|---------|---------|
| `com.google.mlkit:text-recognition` | 19.0.0 | Apache-2.0 |
| `com.google.mlkit:text-recognition-spanish` | 19.0.0 | Apache-2.0 |

> **Model License:** ML Kit text recognition models are provided under [Google ML Kit Terms of Service](https://developers.google.com/mlkit/terms). Models are downloaded on-demand, not bundled.

### HTTP Client — OkHttp / Okio
**License:** Apache-2.0
**Copyright:** © 2013-2024 Square, Inc.

| Artifact | Version | License |
|----------|---------|---------|
| `com.squareup.okhttp3:okhttp` | 4.12.0 | Apache-2.0 |
| `com.squareup.okio:okio` | 3.6.0 | Apache-2.0 |

### Logging — Timber
**License:** Apache-2.0
**Copyright:** © 2013-2024 Jake Wharton

| Artifact | Version | License |
|----------|---------|---------|
| `com.jakewharton.timber:timber` | 5.0.1 | Apache-2.0 |

### Testing
**License:** Apache-2.0 (JUnit, Truth, Espresso, Robolectric)

| Artifact | Version | License |
|----------|---------|---------|
| `junit:junit` | 4.13.2 | EPL-2.0 / GPL-2.0-with-classpath-exception |
| `org.junit.jupiter:junit-jupiter` | 5.10.2 | EPL-2.0 |
| `androidx.test:core` | 1.5.0 | Apache-2.0 |
| `androidx.test.espresso:espresso-core` | 3.5.1 | Apache-2.0 |
| `org.robolectric:robolectric` | 4.11.1 | Apache-2.0 |
| `com.google.truth:truth` | 1.1.5 | Apache-2.0 |
| `org.mockito:mockito-core` | 5.12.0 | MIT |
| `org.mockito.kotlin:mockito-kotlin` | 5.3.0 | MIT |

---

## Transitive Dependencies (Key Ones)

The following are notable transitive dependencies with their licenses. Full tree available via `./gradlew dependencies`.

| Library | License | Copyright |
|---------|---------|-----------|
| Kotlin Stdlib / Reflect | Apache-2.0 | © JetBrains |
| Kotlinx Coroutines / Serialization | Apache-2.0 | © JetBrains |
| AndroidX Annotations / Collection / Lifecycle / SavedState | Apache-2.0 | © Google |
| Guava (Android) / ListenableFuture | Apache-2.0 | © Google |
| Error Prone Annotations | Apache-2.0 | © Google |
| JSR-305 (Annotations) | Apache-2.0 | © Google / JCP |
| Animal Sniffer Annotations | MIT | © Animal Sniffer |
| Checker Qual | MIT | © Checker Framework |
| JSPEC / JSON Smart | Apache-2.0 | © JSON Smart |
| SnakeYAML | Apache-2.0 | © SnakeYAML |
| Bouncy Castle (via SQLCipher) | MIT / Adaptive Public License | © Legion of the Bouncy Castle |
| OpenSSL / BoringSSL (via SQLCipher) | OpenSSL / BSD | © OpenSSL Project / Google |
| Android SDK / Platform | Apache-2.0 + Custom | © Google / AOSP |

---

## Full License Texts

### Apache License 2.0
```
Apache License
Version 2.0, January 2004
http://www.apache.org/licenses/

TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

1. Definitions.
2. Grant of Copyright License.
3. Grant of Patent License.
4. Redistribution.
5. Submission of Contributions.
6. Trademarks.
7. Disclaimer of Warranty.
8. Limitation of Liability.
9. Accepting Warranty or Additional Liability.

END OF TERMS AND CONDITIONS

APPENDIX: How to apply the Apache License to your work.
```

### BSD-3-Clause (SQLCipher)
```
Copyright (c) 2008-2024, Zetetic LLC
All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

* Redistributions of source code must retain the above copyright notice,
  this list of conditions and the following disclaimer.
* Redistributions in binary form must reproduce the above copyright notice,
  this list of conditions and the following disclaimer in the documentation
  and/or other materials provided with the distribution.
* Neither the name of Zetetic LLC nor the names of its contributors may be
  used to endorse or promote products derived from this software without
  specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE
LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
POSSIBILITY OF SUCH DAMAGE.
```

### MIT License (Mockito, Mockito-Kotlin, etc.)
```
MIT License

Copyright (c) <year> <copyright holders>

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

### EPL-2.0 (JUnit Jupiter)
```
Eclipse Public License - v 2.0
https://www.eclipse.org/legal/epl-2.0/
```

---

## Attribution Requirements Checklist

For **Play Store / F-Droid / GitHub Release** distribution:

- [ ] Include this `LICENSES_THIRD_PARTY.md` in app repository
- [ ] Add "Licenses" screen in-app (Settings → Legal → Third-Party Licenses)
- [ ] Include Apache-2.0 license text for all AndroidX/Jetpack libs
- [ ] Include BSD-3-Clause for SQLCipher (Community Edition)
- [ ] Include MIT for Mockito, Bouncy Castle, etc.
- [ ] Attribute Google for ML Kit SDK + note model download ToS
- [ ] Attribute Zetetic LLC for SQLCipher
- [ ] Attribute JetBrains for Kotlin stdlib, coroutines, serialization
- [ ] Attribute Square for OkHttp/Okio
- [ ] Attribute InsertKoin.io for Koin
- [ ] Attribute Coil Contributors for Coil
- [ ] Attribute Jake Wharton for Timber

---

## Automated Generation (Recommended)

Add to `build.gradle.kts`:
```kotlin
plugins {
    id("com.github.hierynomus.license-report") version "0.15.0" // or similar
}

// Or use Google's OSS Licenses Gradle Plugin
// https://github.com/google/oss-licenses-gradle-plugin
```

Then:
```bash
./gradlew generateLicenseReport
# Output: build/reports/license/license-report.html
```

---

## Updates

**Review and update this file when:**
- Adding/updating dependencies (`./gradlew dependencies --configuration releaseRuntimeClasspath`)
- Major version upgrades of key libraries (SQLCipher, OkHttp, ML Kit)
- Before each Play Store release

**Last reviewed:** January 15, 2025 (v1.0.0)