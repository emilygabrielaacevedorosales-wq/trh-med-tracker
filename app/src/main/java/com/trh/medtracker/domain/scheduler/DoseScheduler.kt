package com.trh.medtracker.domain.scheduler

import com.trh.medtracker.data.local.entity.DoseSchedule
import com.trh.medtracker.data.local.entity.DoseStatus
import com.trh.medtracker.data.local.entity.FrequencyUnit
import com.trh.medtracker.data.local.entity.InjectionSite
import com.trh.medtracker.data.local.entity.Medication
import com.trh.medtracker.data.local.entity.Route
import java.time.*
import java.time.temporal.ChronoUnit
import java.util.*

/**
 * Pure Kotlin dose scheduling engine.
 * 100% testable, no Android dependencies.
 * Handles:
 * - Recurring schedule generation
 * - Time windows (reminder, due, overdue, auto-skip)
 * - Injection site rotation
 * - DST transitions
 * - Timezone handling
 */
class DoseScheduler(
    private val config: SchedulerConfig = SchedulerConfig()
) {

    /**
     * Generate dose schedules for a medication over a date range.
     */
    fun generateSchedules(
        medication: Medication,
        from: Instant,
        to: Instant,
        lastUsedSites: Map<String, InjectionSite> = emptyMap()
    ): List<DoseSchedule> {
        val schedules = mutableListOf<DoseSchedule>()
        val times = parseTimesOfDay(medication.timeOfDay)
        val zone = config.timeZone

        var currentDate = from.atZone(zone).toLocalDate()
        val endDate = to.atZone(zone).toLocalDate()

        var siteRotationIndex = lastUsedSites[medication.id]?.let { medication.allowedSites.indexOf(it) } ?: -1

        while (!currentDate.isAfter(endDate)) {
            val isWithinMedicationRange = isDateInMedicationRange(currentDate, medication)

            if (isWithinMedicationRange) {
                for (time in times) {
                    val scheduledDateTime = currentDate.atTime(time).atZone(zone).toInstant()

                    // Only generate if within the requested range
                    if (scheduledDateTime >= from && scheduledDateTime <= to) {
                        val windowStart = scheduledDateTime.minus(config.reminderWindow, ChronoUnit.MINUTES)
                        val windowEnd = scheduledDateTime.plus(config.autoSkipWindow, ChronoUnit.MINUTES)

                        var plannedSite: InjectionSite? = null
                        if (medication.requiresSiteRotation && medication.allowedSites.isNotEmpty()) {
                            siteRotationIndex = (siteRotationIndex + 1) % medication.allowedSites.size
                            plannedSite = medication.allowedSites[siteRotationIndex]
                        }

                        schedules.add(DoseSchedule(
                            medicationId = medication.id,
                            scheduledTime = scheduledDateTime,
                            windowStart = windowStart,
                            windowEnd = windowEnd,
                            doseAmount = medication.doseAmount,
                            doseUnit = medication.doseUnit,
                            plannedSite = plannedSite,
                            isRecurring = true,
                            recurrenceRule = buildRecurrenceRule(medication)
                        ))
                    }
                }
            }

            currentDate = advanceDate(currentDate, medication)
        }

        return schedules
    }

    /**
     * Generate schedules for a single day (for widgets, notifications).
     */
    fun generateSchedulesForDay(
        medication: Medication,
        date: LocalDate,
        lastUsedSite: InjectionSite? = null
    ): List<DoseSchedule> {
        val startOfDay = date.atStartOfDay(config.timeZone).toInstant()
        val endOfDay = date.plusDays(1).atStartOfDay(config.timeZone).toInstant().minusMillis(1)
        return generateSchedules(medication, startOfDay, endOfDay, mapOf(medication.id to lastUsedSite))
    }

    /**
     * Get the next dose for a medication.
     */
    fun getNextDose(
        medication: Medication,
        from: Instant = Instant.now(),
        existingSchedules: List<DoseSchedule> = emptyList()
    ): DoseSchedule? {
        val pendingSchedules = existingSchedules.filter { it.status == DoseStatus.PENDING && it.scheduledTime >= from }
        if (pendingSchedules.isNotEmpty()) {
            return pendingSchedules.minByOrNull { it.scheduledTime }
        }

        // Generate next few days to find the next dose
        val generated = generateSchedules(medication, from, from.plus(14, ChronoUnit.DAYS))
        return generated.firstOrNull { it.scheduledTime >= from }
    }

    /**
     * Recalculate schedules when medication changes.
     * Preserves taken/missed doses, regenerates future pending doses.
     */
    fun recalculateSchedules(
        medication: Medication,
        existingSchedules: List<DoseSchedule>,
        from: Instant = Instant.now(),
        horizonDays: Int = 90
    ): List<DoseSchedule> {
        val preserved = existingSchedules.filter { schedule ->
            // Keep: taken, partial, skipped, and past missed doses
            schedule.status != DoseStatus.PENDING || schedule.scheduledTime < from
        }

        val futurePending = existingSchedules.filter { schedule ->
            schedule.status == DoseStatus.PENDING && schedule.scheduledTime >= from
        }

        // Get last used injection site from recent taken doses
        val lastSite = existingSchedules
            .filter { it.status == DoseStatus.TAKEN && it.plannedSite != null }
            .maxByOrNull { it.scheduledTime }
            ?.plannedSite

        val newSchedules = generateSchedules(
            medication,
            from,
            from.plus(horizonDays, ChronoUnit.DAYS),
            mapOf(medication.id to lastSite)
        )

        return (preserved + newSchedules).sortedBy { it.scheduledTime }
    }

    /**
     * Calculate adherence statistics for a medication.
     */
    fun calculateAdherence(
        schedules: List<DoseSchedule>,
        events: List<DoseEvent>,
        from: Instant,
        to: Instant
    ): AdherenceResult {
        val relevantSchedules = schedules.filter { it.scheduledTime >= from && it.scheduledTime <= to }
        val relevantEvents = events.filter { it.takenAt >= from && it.takenAt <= to }

        var taken = 0
        var missed = 0
        var skipped = 0
        var partial = 0
        var onTime = 0
        var totalDeviation = 0L
        var deviationCount = 0

        for (schedule in relevantSchedules) {
            when (schedule.status) {
                DoseStatus.TAKEN -> {
                    taken++
                    val event = relevantEvents.find { it.scheduleId == schedule.id }
                    if (event != null) {
                        totalDeviation += abs(event.deviationMinutes)
                        deviationCount++
                        if (abs(event.deviationMinutes) <= config.onTimeWindowMinutes) {
                            onTime++
                        }
                    } else if (abs(schedule.scheduledTime.toEpochMilli() - schedule.windowStart.toEpochMilli()) <= config.onTimeWindowMinutes * 60 * 1000) {
                        onTime++
                    }
                }
                DoseStatus.MISSED -> missed++
                DoseStatus.SKIPPED -> skipped++
                DoseStatus.PARTIAL -> partial++
            }
        }

        val totalScheduled = relevantSchedules.count { it.status != DoseStatus.SKIPPED }
        val totalActionable = taken + missed + partial
        val adherenceRate = if (totalActionable > 0) taken.toDouble() / totalActionable else 1.0
        val onTimeRate = if (taken > 0) onTime.toDouble() / taken else 1.0
        val avgDeviation = if (deviationCount > 0) totalDeviation.toDouble() / deviationCount else 0.0

        return AdherenceResult(
            totalScheduled = totalScheduled,
            taken = taken,
            missed = missed,
            skipped = skipped,
            partial = partial,
            adherenceRate = adherenceRate,
            onTimeRate = onTimeRate,
            averageDeviationMinutes = avgDeviation
        )
    }

    /**
     * Determine the next injection site based on rotation logic.
     */
    fun getNextInjectionSite(
        medication: Medication,
        recentEvents: List<DoseEvent>,
        cooldownDays: Int = 7
    ): InjectionSite? {
        if (!medication.requiresSiteRotation || medication.allowedSites.isEmpty()) return null

        val cutoff = Instant.now().minus(cooldownDays, ChronoUnit.DAYS)
        val recentSites = recentEvents
            .filter { it.injectionSite != null && it.takenAt >= cutoff }
            .mapNotNull { it.injectionSite }
            .distinct()

        // Find first site not used recently
        for (site in medication.allowedSites) {
            if (site !in recentSites) {
                return site
            }
        }

        // All sites used recently, return the least recently used
        val siteLastUsed = recentEvents
            .filter { it.injectionSite != null }
            .groupBy { it.injectionSite!! }
            .mapValues { (_, events) -> events.maxByOrNull { it.takenAt }!!.takenAt }

        return medication.allowedSites.minByOrNull { siteLastUsed[it] ?: Instant.EPOCH }
    }

    // Private helpers

    private fun parseTimesOfDay(timeOfDay: String): List<LocalTime> {
        return timeOfDay.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .mapNotNull { timeStr ->
                try {
                    LocalTime.parse(timeStr)
                } catch (e: DateTimeParseException) {
                    null
                }
            }
    }

    private fun isDateInMedicationRange(date: LocalDate, medication: Medication): Boolean {
        val zone = config.timeZone
        val startDate = medication.startDate.atZone(zone).toLocalDate()
        val endDate = medication.endDate?.atZone(zone).toLocalDate()

        if (date.isBefore(startDate)) return false
        if (endDate != null && date.isAfter(endDate)) return false

        return when (medication.frequencyUnit) {
            FrequencyUnit.DAILY -> true
            FrequencyUnit.WEEKLY -> date.dayOfWeek.value == startDate.dayOfWeek.value
            FrequencyUnit.BIWEEKLY -> {
                val weeksBetween = ChronoUnit.WEEKS.between(startDate, date)
                weeksBetween % 2 == 0
            }
            FrequencyUnit.MONTHLY -> date.dayOfMonth == startDate.dayOfMonth
            FrequencyUnit.EVERY_X_DAYS -> {
                val daysBetween = ChronoUnit.DAYS.between(startDate, date)
                daysBetween % medication.frequencyValue == 0
            }
            FrequencyUnit.CUSTOM -> {
                // Custom recurrence handled via RRULE in recurrenceRule field
                true // Will be filtered by RRULE evaluation
            }
        }
    }

    private fun advanceDate(current: LocalDate, medication: Medication): LocalDate {
        return when (medication.frequencyUnit) {
            FrequencyUnit.DAILY -> current.plusDays(1)
            FrequencyUnit.WEEKLY -> current.plusWeeks(1)
            FrequencyUnit.BIWEEKLY -> current.plusWeeks(2)
            FrequencyUnit.MONTHLY -> current.plusMonths(1)
            FrequencyUnit.EVERY_X_DAYS -> current.plusDays(medication.frequencyValue.toLong())
            FrequencyUnit.CUSTOM -> current.plusDays(1) // RRULE handles actual dates
        }
    }

    private fun buildRecurrenceRule(medication: Medication): String? {
        return when (medication.frequencyUnit) {
            FrequencyUnit.DAILY -> "FREQ=DAILY"
            FrequencyUnit.WEEKLY -> "FREQ=WEEKLY;BYDAY=${medication.startDate.atZone(config.timeZone).dayOfWeek.name.substring(0,2)}"
            FrequencyUnit.BIWEEKLY -> "FREQ=WEEKLY;INTERVAL=2;BYDAY=${medication.startDate.atZone(config.timeZone).dayOfWeek.name.substring(0,2)}"
            FrequencyUnit.MONTHLY -> "FREQ=MONTHLY;BYMONTHDAY=${medication.startDate.atZone(config.timeZone).dayOfMonth}"
            FrequencyUnit.EVERY_X_DAYS -> "FREQ=DAILY;INTERVAL=${medication.frequencyValue}"
            FrequencyUnit.CUSTOM -> null // Custom RRULE stored separately
        }
    }
}

/**
 * Configuration for the dose scheduler.
 */
data class SchedulerConfig(
    val timeZone: ZoneId = ZoneId.systemDefault(),
    val reminderWindow: Long = 30,           // Minutes before dose to show reminder
    val dueWindow: Long = 15,                // Minutes after dose time to consider "due"
    val overdueWindow: Long = 60,            // Minutes after dose time to consider "overdue"
    val autoSkipWindow: Long = 240,          // Minutes after dose time to auto-mark as missed
    val onTimeWindowMinutes: Int = 30,       // Minutes deviation to consider "on time"
    val maxGenerationHorizonDays: Int = 365  // Maximum days to generate ahead
)

/**
 * Result of adherence calculation.
 */
data class AdherenceResult(
    val totalScheduled: Int,
    val taken: Int,
    val missed: Int,
    val skipped: Int,
    val partial: Int,
    val adherenceRate: Double,        // 0.0 - 1.0
    val onTimeRate: Double,           // 0.0 - 1.0
    val averageDeviationMinutes: Double
) {
    val adherencePercent: Int
        get() = (adherenceRate * 100).roundToInt()

    val onTimePercent: Int
        get() = (onTimeRate * 100).roundToInt()

    val isOnTrack: Boolean
        get() = adherenceRate >= 0.8
}