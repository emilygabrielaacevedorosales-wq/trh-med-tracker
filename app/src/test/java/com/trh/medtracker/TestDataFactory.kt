package com.trh.medtracker

import com.trh.medtracker.data.local.entity.*
import com.trh.medtracker.domain.scheduler.DoseScheduler
import com.trh.medtracker.domain.scheduler.SchedulerConfig
import java.time.*
import java.util.*

/**
 * Centralized test data factory for generating realistic domain objects.
 * Provides consistent, reusable test fixtures across unit, integration, and UI tests.
 */
object TestDataFactory {

    private val random = Random(42) // Fixed seed for reproducibility

    // =========================================================================
    // Time utilities
    // =========================================================================

    val FIXED_ZONE: ZoneId = ZoneId.of("UTC")
    val FIXED_NOW: Instant = Instant.parse("2024-01-15T10:00:00Z")
    val FIXED_DATE: LocalDate = FIXED_NOW.atZone(FIXED_ZONE).toLocalDate()

    fun fixedInstant(daysOffset: Int = 0, hoursOffset: Int = 0, minutesOffset: Int = 0): Instant {
        return FIXED_NOW.plus(daysOffset, ChronoUnit.DAYS)
            .plus(hoursOffset, ChronoUnit.HOURS)
            .plus(minutesOffset, ChronoUnit.MINUTES)
    }

    fun fixedLocalDate(daysOffset: Int = 0): LocalDate {
        return FIXED_DATE.plusDays(daysOffset.toLong())
    }

    // =========================================================================
    // Medication factory
    // =========================================================================

    fun medication(
        id: String = UUID.randomUUID().toString(),
        name: String = "Estradiol",
        type: MedicationType = MedicationType.ESTRADIOL,
        strength: Double = 2.0,
        strengthUnit: String = "mg",
        route: Route = Route.SUBLINGUAL,
        doseAmount: Double = 2.0,
        doseUnit: String = "mg",
        frequencyUnit: FrequencyUnit = FrequencyUnit.DAILY,
        frequencyValue: Int = 1,
        timeOfDay: String = "08:00,20:00",
        startDate: Instant = FIXED_NOW.minus(30, ChronoUnit.DAYS),
        endDate: Instant? = null,
        isActive: Boolean = true,
        requiresSiteRotation: Boolean = false,
        allowedSites: List<InjectionSite> = emptyList(),
        currentStock: Int = 60,
        lowStockThreshold: Int = 10,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    ): Medication {
        return Medication(
            id = id,
            name = name,
            type = type,
            strength = strength,
            strengthUnit = strengthUnit,
            route = route,
            doseAmount = doseAmount,
            doseUnit = doseUnit,
            frequencyUnit = frequencyUnit,
            frequencyValue = frequencyValue,
            timeOfDay = timeOfDay,
            startDate = startDate,
            endDate = endDate,
            isActive = isActive,
            requiresSiteRotation = requiresSiteRotation,
            allowedSites = allowedSites,
            currentStock = currentStock,
            lowStockThreshold = lowStockThreshold,
            syncStatus = syncStatus
        )
    }

    fun injectableMedication(
        id: String = UUID.randomUUID().toString(),
        name: String = "Testosterone Cypionate",
        type: MedicationType = MedicationType.TESTOSTERONE,
        doseAmount: Double = 100.0,
        doseUnit: String = "mg",
        timeOfDay: String = "09:00",
        frequencyUnit: FrequencyUnit = FrequencyUnit.WEEKLY,
        allowedSites: List<InjectionSite> = InjectionSite.values().toList()
    ): Medication {
        return medication(
            id = id,
            name = name,
            type = type,
            strength = 200.0,
            strengthUnit = "mg/mL",
            route = Route.INJECTION_IM,
            doseAmount = doseAmount,
            doseUnit = doseUnit,
            frequencyUnit = frequencyUnit,
            timeOfDay = timeOfDay,
            requiresSiteRotation = true,
            allowedSites = allowedSites
        )
    }

    fun patchMedication(
        id: String = UUID.randomUUID().toString(),
        name: String = "Estradiol Patch",
        doseAmount: Double = 1.0,
        doseUnit: String = "patch",
        timeOfDay: String = "08:00",
        frequencyUnit: FrequencyUnit = FrequencyUnit.EVERY_X_DAYS,
        frequencyValue: Int = 7
    ): Medication {
        return medication(
            id = id,
            name = name,
            type = MedicationType.ESTRADIOL,
            strength = 0.1,
            strengthUnit = "mg/day",
            route = Route.TRANSDERMAL_PATCH,
            doseAmount = doseAmount,
            doseUnit = doseUnit,
            frequencyUnit = frequencyUnit,
            frequencyValue = frequencyValue,
            timeOfDay = timeOfDay
        )
    }

    fun prnMedication(
        id: String = UUID.randomUUID().toString(),
        name: String = "Progesterone PRN",
        doseAmount: Double = 100.0,
        doseUnit: String = "mg",
        timeOfDay: String = "22:00"
    ): Medication {
        return medication(
            id = id,
            name = name,
            type = MedicationType.PROGESTERONE,
            strength = 100.0,
            strengthUnit = "mg",
            route = Route.ORAL,
            doseAmount = doseAmount,
            doseUnit = doseUnit,
            frequencyUnit = FrequencyUnit.DAILY,
            timeOfDay = timeOfDay,
            isActive = true
        ).copy(isPrn = true)
    }

    // =========================================================================
    // DoseSchedule factory
    // =========================================================================

    fun doseSchedule(
        id: String = UUID.randomUUID().toString(),
        medicationId: String = UUID.randomUUID().toString(),
        scheduledTime: Instant = FIXED_NOW,
        windowStart: Instant? = null,
        windowEnd: Instant? = null,
        status: DoseStatus = DoseStatus.PENDING,
        doseAmount: Double = 2.0,
        doseUnit: String = "mg",
        plannedSite: InjectionSite? = null,
        isRecurring: Boolean = true,
        recurrenceRule: String? = "FREQ=DAILY",
        syncStatus: SyncStatus = SyncStatus.SYNCED
    ): DoseSchedule {
        val config = SchedulerConfig(timeZone = FIXED_ZONE)
        return DoseSchedule(
            id = id,
            medicationId = medicationId,
            scheduledTime = scheduledTime,
            windowStart = windowStart ?: scheduledTime.minus(config.reminderWindow, ChronoUnit.MINUTES),
            windowEnd = windowEnd ?: scheduledTime.plus(config.autoSkipWindow, ChronoUnit.MINUTES),
            status = status,
            doseAmount = doseAmount,
            doseUnit = doseUnit,
            plannedSite = plannedSite,
            isRecurring = isRecurring,
            recurrenceRule = recurrenceRule,
            syncStatus = syncStatus
        )
    }

    fun doseSchedulesForMedication(
        medication: Medication,
        from: Instant = FIXED_NOW,
        days: Int = 7,
        lastUsedSite: InjectionSite? = null
    ): List<DoseSchedule> {
        val scheduler = DoseScheduler(SchedulerConfig(timeZone = FIXED_ZONE))
        return scheduler.generateSchedules(medication, from, from.plus(days, ChronoUnit.DAYS))
    }

    // =========================================================================
    // DoseEvent factory
    // =========================================================================

    fun doseEvent(
        id: String = UUID.randomUUID().toString(),
        medicationId: String = UUID.randomUUID().toString(),
        scheduleId: String? = UUID.randomUUID().toString(),
        takenAt: Instant = FIXED_NOW,
        scheduledAt: Instant? = FIXED_NOW.minus(15, ChronoUnit.MINUTES),
        doseAmount: Double = 2.0,
        doseUnit: String = "mg",
        status: DoseStatus = DoseStatus.TAKEN,
        injectionSite: InjectionSite? = null,
        sitePainLevel: Int? = null,
        deviationMinutes: Long = 0,
        source: DoseEvent.EventSource = DoseEvent.EventSource.MANUAL,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    ): DoseEvent {
        return DoseEvent(
            id = id,
            medicationId = medicationId,
            scheduleId = scheduleId,
            takenAt = takenAt,
            scheduledAt = scheduledAt,
            doseAmount = doseAmount,
            doseUnit = doseUnit,
            status = status,
            injectionSite = injectionSite,
            sitePainLevel = sitePainLevel,
            deviationMinutes = deviationMinutes,
            source = source,
            syncStatus = syncStatus
        )
    }

    fun doseEventsForMedication(
        medicationId: String,
        scheduleIds: List<String>,
        count: Int = 10,
        adherenceRate: Double = 0.9
    ): List<DoseEvent> {
        val events = mutableListOf<DoseEvent>()
        val takenCount = (count * adherenceRate).toInt()

        for (i in 0 until count) {
            val scheduleId = scheduleIds[i % scheduleIds.size]
            val scheduledAt = FIXED_NOW.minus((count - i).toLong(), ChronoUnit.DAYS).plus(8, ChronoUnit.HOURS)
            val isTaken = i < takenCount
            val deviation = if (isTaken) random.nextLong(-15, 15) else 0

            events.add(doseEvent(
                medicationId = medicationId,
                scheduleId = scheduleId,
                scheduledAt = scheduledAt,
                takenAt = scheduledAt.plus(deviation, ChronoUnit.MINUTES),
                status = if (isTaken) DoseStatus.TAKEN else DoseStatus.MISSED,
                deviationMinutes = deviation
            ))
        }

        return events
    }

    // =========================================================================
    // LabResult factory
    // =========================================================================

    fun labResult(
        id: String = UUID.randomUUID().toString(),
        marker: String = "Estradiol",
        displayName: String = "Estradiol (E2)",
        value: Double = 150.0,
        unit: LabUnit = LabUnit.PG_ML,
        testDate: Instant = FIXED_NOW.minus(7, ChronoUnit.DAYS),
        labName: String = "LabCorp",
        refMin: Double? = 50.0,
        refMax: Double? = 200.0,
        refUnit: LabUnit? = LabUnit.PG_ML,
        refPopulation: String = "Transfeminine HRT",
        flag: LabResult.LabFlag = LabResult.LabFlag.NORMAL,
        interpretation: String? = "Within therapeutic range",
        source: LabResult.ResultSource = LabResult.ResultSource.MANUAL
    ): LabResult {
        return LabResult(
            id = id,
            marker = marker,
            displayName = displayName,
            value = value,
            unit = unit,
            testDate = testDate,
            labName = labName,
            refMin = refMin,
            refMax = refMax,
            refUnit = refUnit,
            refPopulation = refPopulation,
            flag = flag,
            interpretation = interpretation,
            source = source
        )
    }

    fun labResultAbnormal(
        id: String = UUID.randomUUID().toString(),
        marker: String = "Testosterone",
        value: Double = 800.0,
        unit: LabUnit = LabUnit.NG_DL,
        flag: LabResult.LabFlag = LabResult.LabFlag.HIGH
    ): LabResult {
        return labResult(
            id = id,
            marker = marker,
            displayName = "Testosterone Total",
            value = value,
            unit = unit,
            refMin = 100.0,
            refMax = 50.0, // Intentionally wrong for transmasc
            refUnit = LabUnit.NG_DL,
            refPopulation = "Transmasculine HRT",
            flag = flag,
            interpretation = "Above reference range for transmasculine HRT"
        )
    }

    fun labResultCritical(
        id: String = UUID.randomUUID().toString(),
        marker: String = "Potassium",
        value: Double = 6.5,
        unit: LabUnit = LabUnit.MMOL_L,
        flag: LabResult.LabFlag = LabResult.LabFlag.CRITICAL_HIGH
    ): LabResult {
        return labResult(
            id = id,
            marker = marker,
            displayName = "Potassium",
            value = value,
            unit = unit,
            refMin = 3.5,
            refMax = 5.0,
            refUnit = LabUnit.MMOL_L,
            refPopulation = "General Adult",
            flag = flag,
            interpretation = "Critical high - contact provider immediately"
        )
    }

    fun labResultsSeries(
        marker: String = "Estradiol",
        count: Int = 12,
        baseValue: Double = 150.0,
        variance: Double = 30.0,
        intervalDays: Int = 30
    ): List<LabResult> {
        return (0 until count).map { i ->
            val date = FIXED_NOW.minus((count - i).toLong() * intervalDays, ChronoUnit.DAYS)
            val value = baseValue + random.nextGaussian() * variance
            labResult(
                marker = marker,
                displayName = "Estradiol (E2)",
                value = maxOf(0.0, value),
                testDate = date,
                labName = if (i % 2 == 0) "LabCorp" else "Quest"
            )
        }
    }

    // =========================================================================
    // ReferenceRange factory
    // =========================================================================

    fun referenceRange(
        id: String = UUID.randomUUID().toString(),
        marker: String = "Estradiol",
        displayName: String = "Estradiol (E2)",
        unit: LabUnit = LabUnit.PG_ML,
        populationKey: String = "transfem_hrt",
        populationDescription: String = "Transfeminine on HRT",
        min: Double = 100.0,
        max: Double = 300.0,
        optimalMin: Double? = 150.0,
        optimalMax: Double? = 250.0,
        criticalLow: Double? = 50.0,
        criticalHigh: Double? = 500.0,
        source: ReferenceRange.RangeSource = ReferenceRange.RangeSource.WPATH,
        sourceUrl: String? = "https://www.wpath.org",
        citation: String? = "WPATH SOC 8",
        version: String = "1.0",
        isActive: Boolean = true,
        isDefault: Boolean = true
    ): ReferenceRange {
        return ReferenceRange(
            id = id,
            marker = marker,
            displayName = displayName,
            unit = unit,
            populationKey = populationKey,
            populationDescription = populationDescription,
            min = min,
            max = max,
            optimalMin = optimalMin,
            optimalMax = optimalMax,
            criticalLow = criticalLow,
            criticalHigh = criticalHigh,
            source = source,
            sourceUrl = sourceUrl,
            citation = citation,
            version = version,
            effectiveDate = FIXED_NOW.minus(365, ChronoUnit.DAYS),
            isActive = isActive,
            isDefault = isDefault
        )
    }

    fun referenceRangesStandardSet(): List<ReferenceRange> {
        return listOf(
            referenceRange(
                marker = "Estradiol",
                displayName = "Estradiol (E2)",
                unit = LabUnit.PG_ML,
                populationKey = "transfem_hrt",
                populationDescription = "Transfeminine on HRT",
                min = 100.0,
                max = 300.0,
                optimalMin = 150.0,
                optimalMax = 250.0,
                criticalLow = 50.0,
                criticalHigh = 500.0
            ),
            referenceRange(
                marker = "Testosterone_total",
                displayName = "Testosterone Total",
                unit = LabUnit.NG_DL,
                populationKey = "transmasc_hrt",
                populationDescription = "Transmasculine on HRT",
                min = 300.0,
                max = 1000.0,
                optimalMin = 400.0,
                optimalMax = 800.0,
                criticalLow = 100.0,
                criticalHigh = 1500.0
            ),
            referenceRange(
                marker = "SHBG",
                displayName = "SHBG",
                unit = LabUnit.NMOL_L,
                populationKey = "transfem_hrt",
                populationDescription = "Transfeminine on HRT",
                min = 30.0,
                max = 150.0,
                optimalMin = 50.0,
                optimalMax = 100.0,
                criticalLow = 10.0,
                criticalHigh = 200.0
            ),
            referenceRange(
                marker = "Progesterone",
                displayName = "Progesterone",
                unit = LabUnit.NG_ML,
                populationKey = "transfem_hrt_luteal",
                populationDescription = "Transfeminine on HRT (luteal phase equivalent)",
                min = 5.0,
                max = 20.0,
                optimalMin = 10.0,
                optimalMax = 15.0,
                criticalLow = 1.0,
                criticalHigh = 40.0
            )
        )
    }

    // =========================================================================
    // AlertRule factory
    // =========================================================================

    fun alertRule(
        id: String = UUID.randomUUID().toString(),
        name: String = "Estradiol High Alert",
        description: String = "Alert when estradiol exceeds therapeutic range",
        triggerType: AlertRule.TriggerType = AlertRule.TriggerType.LAB_ABNORMAL,
        severity: AlertSeverity = AlertSeverity.WARNING,
        triggerConfig: Map<String, String> = mapOf("marker" to "Estradiol", "threshold" to "300"),
        isEnabled: Boolean = true,
        targetMarker: String? = "Estradiol"
    ): AlertRule {
        return AlertRule(
            id = id,
            name = name,
            description = description,
            triggerType = triggerType,
            triggerConfig = triggerConfig,
            severity = severity,
            isEnabled = isEnabled,
            targetMarker = targetMarker
        )
    }

    fun adherenceAlertRule(
        id: String = UUID.randomUUID().toString(),
        threshold: Double = 0.8
    ): AlertRule {
        return alertRule(
            id = id,
            name = "Low Adherence Alert",
            description = "Alert when medication adherence drops below 80%",
            triggerType = AlertRule.TriggerType.ADHERENCE_LOW,
            severity = AlertSeverity.WARNING,
            triggerConfig = mapOf("threshold" to threshold.toString())
        )
    }

    // =========================================================================
    // GitHub Release fixtures
    // =========================================================================

    fun githubRangesYaml(): String {
        return """
            ranges:
              - marker: "Estradiol"
                displayName: "Estradiol (E2)"
                unit: "PG_ML"
                populationKey: "transfem_hrt"
                populationDescription: "Transfeminine on HRT"
                min: 100.0
                max: 300.0
                optimalMin: 150.0
                optimalMax: 250.0
                criticalLow: 50.0
                criticalHigh: 500.0
                source: "WPATH"
                sourceUrl: "https://www.wpath.org"
                citation: "WPATH SOC 8"
              - marker: "Testosterone_total"
                displayName: "Testosterone Total"
                unit: "NG_DL"
                populationKey: "transmasc_hrt"
                populationDescription: "Transmasculine on HRT"
                min: 300.0
                max: 1000.0
                optimalMin: 400.0
                optimalMax: 800.0
                criticalLow: 100.0
                criticalHigh: 1500.0
                source: "ENDOCRINE_SOCIETY"
                sourceUrl: "https://www.endocrine.org"
                citation: "Endocrine Society Guidelines 2017"
            """.trimIndent()
    }

    fun githubAlertsYaml(): String {
        return """
            rules:
              - id: "alert-estradiol-high"
                name: "Estradiol High"
                description: "Estradiol above therapeutic range"
                triggerType: "LAB_ABNORMAL"
                triggerConfig:
                  marker: "Estradiol"
                  threshold: "300"
                severity: "WARNING"
                isEnabled: true
                priority: 10
                sendPush: true
                targetMarker: "Estradiol"
              - id: "alert-testosterone-low"
                name: "Testosterone Low"
                description: "Testosterone below therapeutic range for transmasc"
                triggerType: "LAB_ABNORMAL"
                triggerConfig:
                  marker: "Testosterone_total"
                  threshold: "300"
                severity: "WARNING"
                isEnabled: true
                priority: 10
                sendPush: true
                targetMarker: "Testosterone_total"
              - id: "alert-adherence-low"
                name: "Low Adherence"
                description: "Medication adherence below 80%"
                triggerType: "ADHERENCE_LOW"
                triggerConfig:
                  threshold: "0.8"
                severity: "WARNING"
                isEnabled: true
                priority: 5
                sendPush: true
            """.trimIndent()
    }

    fun githubFindingsJson(): String {
        return """
            {
              "findings": [
                {
                  "findingId": "pmid-12345678",
                  "source": {
                    "id": "pubmed",
                    "name": "PubMed",
                    "url": "https://pubmed.ncbi.nlm.nih.gov/12345678/",
                    "retrievedAt": "2024-01-15T10:00:00Z"
                  },
                  "population": {
                    "genderIdentity": ["transfeminine"],
                    "ageRange": "18-65",
                    "sampleSize": 245
                  },
                  "interventions": [
                    {
                      "type": "hormone",
                      "name": "Estradiol",
                      "route": "sublingual",
                      "dose": "2mg",
                      "frequency": "twice daily"
                    }
                  ],
                  "outcomes": [
                    {
                      "marker": "Estradiol",
                      "unit": "pg/mL",
                      "timepoint": "3_months",
                      "referenceRange": {
                        "low": 100,
                        "high": 300
                      }
                    }
                  ],
                  "conclusions": [
                    "Sublingual estradiol 2mg twice daily achieves therapeutic levels in 85% of patients"
                  ],
                  "tags": ["guideline", "hrt", "transfeminine"],
                  "extractedAt": "2024-01-15T10:00:00Z",
                  "extractorVersion": "1.0.0"
                }
              ]
            }
            """.trimIndent()
    }

    // =========================================================================
    // OCR fixtures
    // =========================================================================

    fun ocrTextOutput(): String {
        return """
            LabCorp
            Patient: Jane Doe
            Date: 01/15/2024

            Test                    Result    Flag    Reference Range
            Estradiol (E2)          152      pg/mL   50-200
            Testosterone Total      45       ng/dL   10-50
            SHBG                    85       nmol/L  30-150
            Progesterone            1.2      ng/mL   0.2-1.5
            """.trimIndent()
    }

    fun ocrTextOutputSpanish(): String {
        return """
            Laboratorio Clínico
            Paciente: María García
            Fecha: 15/01/2024

            Análisis                Resultado  Ref. Range
            Estradiol (E2)          180        50-200 pg/mL
            Testosterona Total      35         10-50 ng/dL
            SHBG                    92         30-150 nmol/L
            """.trimIndent()
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    fun randomInstant(from: Instant = FIXED_NOW.minus(365, ChronoUnit.DAYS), to: Instant = FIXED_NOW): Instant {
        val diff = to.toEpochMilli() - from.toEpochMilli()
        return from.plus(random.nextLong(diff), ChronoUnit.MILLIS)
    }

    fun randomEnum<T : Enum<T>>(enumClass: Class<T>): T {
        val values = enumClass.enumConstants
        return values[random.nextInt(values.size)]
    }

    fun randomAdherenceResult(
        totalScheduled: Int = 60,
        adherenceRate: Double = 0.9
    ): DoseScheduler.AdherenceResult {
        val taken = (totalScheduled * adherenceRate).toInt()
        val missed = totalScheduled - taken
        return DoseScheduler.AdherenceResult(
            totalScheduled = totalScheduled,
            taken = taken,
            missed = missed,
            skipped = 0,
            partial = 0,
            adherenceRate = adherenceRate,
            onTimeRate = 0.85,
            averageDeviationMinutes = 12.5
        )
    }
}