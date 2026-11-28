# TRH Med Tracker

**Aplicación Android nativa para el seguimiento de terapia hormonal (TRH) con enfoque en privacidad, offline-first y adherencia médica.**

[![CI](https://github.com/trh-health/trh-med-tracker/workflows/CI/badge.svg)](https://github.com/trh-health/trh-med-tracker/actions/workflows/ci.yml)
[![Release](https://github.com/trh-health/trh-med-tracker/workflows/Release/badge.svg)](https://github.com/trh-health/trh-med-tracker/actions/workflows/release.yml)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.23-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Compose-2024.02.00-brightgreen.svg)](https://developer.android.com/jetpack/compose)

---

## 📱 Características Principales

### 💊 Gestión de Medicamentos
- **Tipos soportados**: Estradiol, Progesterona, Testosterona, Antiandrógenos, Análogos GnRH, Otros
- **Vías de administración**: Oral, Sublingual, Transdérmico (parche/gel), IM, SC, Implante, Nasal, Vaginal, Rectal
- **Frecuencias flexibles**: Diario, Semanal, Quincenal, Mensual, Cada X días, Personalizado (RRULE)
- **Rotación de sitios de inyección** con algoritmo de enfriamiento configurable
- **Control de stock** con alertas de bajo stock y expiración

### ⏰ Recordatorios Inteligentes
- Notificaciones exactas con WorkManager + AlarmManager
- Ventanas configurables: recordatorio, vencida, omitida automática
- Acciones directas: "Tomada", "Omitir", "Posponer"
- Horario silencioso con override para alertas críticas
- Soporte para Wear OS (planeado)

### 📊 Análisis de Laboratorio
- **OCR integrado** (ML Kit) para escanear resultados desde fotos
- Rangos de referencia específicos para población trans (WPATH, Endocrine Society, guías locales)
- Interpretación automática con flags: Normal, Bajo, Alto, Crítico
- Gráficas de tendencias con zonas de referencia y rango terapéutico óptimo
- Comparación con rangos de población seleccionable

### 📈 Adherencia y Estadísticas
- Cálculo de adherencia: global, por medicamento, por semana/mes
- Puntuación "a tiempo" (ventana configurable ±30 min por defecto)
- Desviación media, rachas, predicciones
- Exportación PDF/CSV/JSON para consultas médicas

### 🔒 Privacidad y Seguridad
- **Cifrado local** (AES-256-GCM via Jetpack Security)
- **Bloqueo biométrico** (huella/rostro) con fallback PIN
- **Modo discreto**: cambio dinámico de icono y nombre de app
- **Offline-first**: sincronización opcional, datos nunca salen sin consentimiento
- **Auto-eliminación** configurable (GDPR/LOPD ready)

---

## 🏗️ Arquitectura

### Capas (Clean Architecture)

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                       │
│  Compose UI + ViewModels + State (UiState sealed classes)   │
├─────────────────────────────────────────────────────────────┤
│                      DOMAIN LAYER                           │
│  UseCases + Repository Interfaces + DoseScheduler (pure)    │
├─────────────────────────────────────────────────────────────┤
│                       DATA LAYER                            │
│  Room DAOs + Repository Impl + GitHub API + ML Kit OCR      │
├─────────────────────────────────────────────────────────────┤
│                    PLATFORM LAYER                           │
│  WorkManager + NotificationManager + BiometricPrompt        │
└─────────────────────────────────────────────────────────────┘
```

### Principios de Diseño

1. **Offline-first**: Room como source of truth, sincronización en background
2. **Inmutabilidad**: Data classes + sealed classes para estados UI
3. **Testabilidad**: Domain layer 100% Kotlin puro, sin dependencias Android
4. **Reactividad**: Flows en toda la cadena (DB → Repository → ViewModel → UI)
5. **Single Source of Truth**: Una sola entidad por concepto, sin duplicados

### Módulos Principales

| Módulo | Responsabilidad |
|--------|-----------------|
| `data/local` | Room DB, DAOs, Entities, TypeConverters |
| `data/remote/github` | Descarga de rangos/alertas/findings desde GitHub Releases |
| `data/remote/ocr` | ML Kit Text Recognition + parsing de resultados lab |
| `domain/scheduler` | **DoseScheduler** - motor puro de cálculo de dosis |
| `domain/model` | Repository interfaces + UiState sealed classes + Result wrapper |
| `presentation/*` | Pantallas Compose + ViewModels |
| `di/*` | Módulos Hilt (Database, Network, Repository, WorkManager) |

---

## 🚀 Inicio Rápido

### Requisitos
- Android Studio Koala (2024.1.1) o superior
- JDK 17
- Android SDK 34 (compileSdk)
- Dispositivo/emulador API 26+ (Android 8.0)

### Clonar y compilar

```bash
git clone https://github.com/trh-health/trh-med-tracker.git
cd trh-med-tracker

# Debug build
./gradlew assembleDebug

# Release build (requiere keystore en variables de entorno)
./gradlew bundleRelease
```

### Variables de entorno para release

```bash
export KEYSTORE_PATH=/path/to/keystore.jks
export KEYSTORE_PASSWORD=your_keystore_password
export KEY_ALIAS=your_key_alias
export KEY_PASSWORD=your_key_password
export GITHUB_TOKEN=ghp_xxxxxxxxxxxx  # Opcional: para repos privados
```

---

## 🧪 Testing

```bash
# Unit tests (JUnit + MockK + Turbine)
./gradlew test

# Instrumented tests (requiere emulador)
./gradlew connectedAndroidTest

# Static analysis
./gradlew detekt lint

# Coverage report (Kover)
./gradlew koverHtmlReport
```

### Estructura de tests

```
app/src/test/           # Unit tests (rápidos, sin Android)
  ├── domain/scheduler/ # DoseSchedulerTest - 100% coverage objetivo
  ├── domain/model/     # Repository contract tests
  └── util/             # ExtensionsTest

app/src/androidTest/    # Instrumented tests
  ├── data/local/       # Room DAO tests
  ├── presentation/     # Compose UI tests
  └── integration/      # Flujos completos
```

---

## 📦 Dependencias Clave

| Categoría | Librerías |
|-----------|-----------|
| **UI** | Compose BOM, Material3, Navigation, Material Icons |
| **DB** | Room 2.6 (Kotlin Flow + RxJava opcional) |
| **DI** | Hilt 2.51 (compiler + navigation + work) |
| **Background** | WorkManager 2.9 (RxJava + Coroutines) |
| **Network** | Retrofit 2.11 + OkHttp 4.12 + Kotlinx Serialization |
| **Images** | Coil 2.5 (Compose) |
| **Charts** | MPAndroidChart 3.1 (via Compose interop) |
| **OCR** | ML Kit Text Recognition 17.2 |
| **Security** | Jetpack Security Crypto 1.1 + Biometric 1.2 |
| **Testing** | JUnit 5, MockK, Turbine, Compose Testing, Robolectric |
| **Quality** | Detekt 1.23, Android Lint, Dependency Check |

---

## 📁 Estructura del Proyecto

```
trh-med-tracker/
├── app/
│   ├── src/main/
│   │   ├── java/com/trh/medtracker/
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   │   ├── dao/           # 7 DAOs
│   │   │   │   │   ├── entity/        # 7 Entidades Room
│   │   │   │   │   ├── database/      # AppDatabase + callbacks
│   │   │   │   │   └── converter/     # TypeConverters (Instant, Enum, List, Map)
│   │   │   │   ├── remote/
│   │   │   │   │   ├── github/        # API + Repository + Models (YAML/JSON)
│   │   │   │   │   └── ocr/           # OcrService + MlKitOcrService
│   │   │   │   └── repository/        # Implementaciones Repository
│   │   │   ├── domain/
│   │   │   │   ├── model/             # Repository interfaces + UiState + Result
│   │   │   │   ├── usecase/           # Casos de uso (por crear)
│   │   │   │   └── scheduler/         # DoseScheduler + Config + AdherenceResult
│   │   │   ├── presentation/          # Pantallas Compose (por crear)
│   │   │   │   ├── home/
│   │   │   │   ├── medication/
│   │   │   │   ├── labs/
│   │   │   │   ├── adherence/
│   │   │   │   ├── settings/
│   │   │   │   └── common/
│   │   │   ├── di/                    # 5 módulos Hilt
│   │   │   ├── util/                  # Extensions.kt
│   │   │   └── MainApplication.kt     # Hilt entry point
│   │   ├── res/
│   │   │   ├── values/                # strings, colors, dimens, themes
│   │   │   └── xml/                   # file_paths, backup_rules, data_extraction
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── .github/workflows/
│   ├── ci.yml                         # Lint, test, build, security
│   └── release.yml                    # Release + Play Console deploy
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── README.md
├── LICENSE
└── .gitignore
```

---

## ⚙️ Configuración Avanzada

### Rangos de Referencia Personalizados

La app descarga rangos desde GitHub Releases (archivo `ranges.yaml`). Formato:

```yaml
version: "1.0"
source: "WPATH SOC 8 + Endocrine Society"
lastUpdated: "2024-01-15"
ranges:
  - marker: "Estradiol"
    displayName: "Estradiol"
    unit: "PG_ML"
    populationKey: "transfem_hrt"
    populationDescription: "Mujeres trans en TRH feminizante"
    sexAssignedAtBirth: "MALE"
    genderIdentity: "WOMAN"
    hrtRegimen: "E2_oral_4mg"
    min: 100
    max: 300
    optimalMin: 150
    optimalMax: 250
    criticalLow: 50
    criticalHigh: 500
    source: "ENDOCRINE_SOCIETY"
    sourceUrl: "https://..."
    citation: "Hembree et al. 2017"
```

### Reglas de Alerta (`alerts.yaml`)

```yaml
version: "1.0"
lastUpdated: "2024-01-15"
rules:
  - id: "dose_due_15min"
    name: "Recordatorio 15 min"
    description: "Notifica 15 minutos antes de cada dosis"
    triggerType: "DOSE_DUE"
    triggerConfig:
      minutesBefore: "15"
    severity: "INFO"
    priority: 10
    sendPush: true
    playSound: true
    vibrate: true
    cooldownMinutes: 30
```

### Hallazgos Clínicos (`findings.json`)

Base de conocimiento para mostrar información contextual en resultados de laboratorio.

---

## 🔄 Sincronización y Backup

### Estrategia Offline-First
1. **Escritura inmediata** en Room (source of truth)
2. **Marcado `syncStatus = PENDING`** en entidades modificadas
3. **WorkManager periódico** (configurable, default 6h) procesa cola de sincronización
4. **Resolución de conflictos**: Last-write-wins + prompt usuario si hay datos divergentes
5. **Backup cifrado** opcional a Google Drive / almacenamiento local

### Exportación de Datos
- **PDF**: Reporte completo con gráficas, adherencia, análisis
- **CSV**: Datos tabulares para Excel/Sheets
- **JSON**: Backup completo portable
- **Cifrado**: AES-256-GCM con contraseña usuario

---

## 🎨 Temas y Accesibilidad

### Temas Soportados
- **Sistema** (respeta configuración dispositivo)
- **Claro** (Material3 Light)
- **Oscuro** (Material3 Dark)
- **Dinámico** (Material You / Monet en Android 12+)

### Accesibilidad (WCAG 2.1 AA)
- Contraste mínimo 4.5:1 en todos los temas
- Escalado de fuente hasta 200%
- Etiquetas semánticas en todos los controles
- Navegación por teclado/TalkBack
- Anuncios de estado para lectores de pantalla
- Tamaños de touch target ≥ 48dp

---

## 📋 Roadmap

### v1.0 (MVP)
- [x] Arquitectura base + Room + Hilt + WorkManager
- [x] DoseScheduler (motor puro)
- [x] GitHub Repository (rangos/alertas/findings)
- [x] ML Kit OCR Service
- [ ] Pantallas Compose (Home, Medicamentos, Labs, Adherencia, Ajustes)
- [ ] ViewModels + State management
- [ ] Notificaciones exactas + acciones
- [ ] Biometric lock + Discrete mode
- [ ] Export PDF/CSV/JSON
- [ ] Onboarding flow

### v1.1
- [ ] Gráficas interactivas (MPAndroidChart + Compose)
- [ ] Mapa corporal SVG para sitios de inyección
- [ ] Widget pantalla de bloqueo
- [ ] Soporte Wear OS
- [ ] Importación CSV/Excel
- [ ] Sincronización con Health Connect

### v2.0
- [ ] Multi-dispositivo (sync encriptado E2E)
- [ ] Compartir datos con profesional (QR efímero)
- [ ] Recordatorios por voz
- [ ] IA: predicción de niveles hormonales
- [ ] Comunidad: rangos crowdsourced (opt-in)

---

## 🤝 Contribuir

1. Fork del repositorio
2. Crea rama feature: `git checkout -b feature/nueva-funcionalidad`
3. Commit con conventional commits: `git commit -m "feat: añadir X"`
4. Push: `git push origin feature/nueva-funcionalidad`
5. Abre Pull Request

### Estándares de Código
- **Kotlin**: [Official Style Guide](https://developer.android.com/kotlin/style-guide)
- **Commits**: [Conventional Commits](https://www.conventionalcommits.org/)
- **PR**: Template obligatorio, CI debe pasar, 1 approval mínimo
- **Tests**: Cobertura mínima 80% en domain layer

### Reportar Issues
Usa plantillas:
- 🐛 Bug Report
- ✨ Feature Request
- 📚 Documentation
- 🔒 Security (privado: security@trh-health.org)

---

## 📄 Licencia

```
MIT License

Copyright (c) 2024 TRH Health Team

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

---

## 🙏 Agradecimientos

- **WPATH** - Standards of Care para rangos de referencia
- **Endocrine Society** - Guías clínicas
- **ML Kit Team** - OCR on-device
- **Compose Team** - UI toolkit moderno
- **Comunidad trans** - Feedback y testing real

---

## 📞 Contacto

- **Web**: https://trh-health.org
- **Email**: hello@trh-health.org
- **Security**: security@trh-health.org
- **GitHub**: https://github.com/trh-health/trh-med-tracker

---

*Hecho con ❤️ para la comunidad trans y no binaria. Tu salud, tu control, tu privacidad.*