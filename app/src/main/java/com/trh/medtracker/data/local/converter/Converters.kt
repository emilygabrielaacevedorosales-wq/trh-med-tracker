package com.trh.medtracker.data.local.converter

import androidx.room.TypeConverter
import com.google.common.reflect.TypeToken
import com.trh.medtracker.data.local.entity.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.lang.reflect.Type
import java.time.Instant
import java.util.*

class Converters {

    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun instantToTimestamp(instant: Instant?): Long? {
        return instant?.toEpochMilli()
    }

    @TypeConverter
    fun timestampToInstant(timestamp: Long?): Instant? {
        return timestamp?.let { Instant.ofEpochMilli(it) }
    }

    @TypeConverter
    fun enumToString(enum: Enum<*>?): String? {
        return enum?.name
    }

    @TypeConverter
    fun <E : Enum<E>> stringToEnum(enumClass: Class<E>, value: String?): E? {
        return value?.let { Enum.valueOf(enumClass, it) }
    }

    // MedicationType
    @TypeConverter
    fun medicationTypeToString(type: MedicationType?): String? = type?.name

    @TypeConverter
    fun stringToMedicationType(value: String?): MedicationType? = value?.let { MedicationType.valueOf(it) }

    // Route
    @TypeConverter
    fun routeToString(route: Route?): String? = route?.name

    @TypeConverter
    fun stringToRoute(value: String?): Route? = value?.let { Route.valueOf(it) }

    // FrequencyUnit
    @TypeConverter
    fun frequencyUnitToString(unit: FrequencyUnit?): String? = unit?.name

    @TypeConverter
    fun stringToFrequencyUnit(value: String?): FrequencyUnit? = value?.let { FrequencyUnit.valueOf(it) }

    // DoseStatus
    @TypeConverter
    fun doseStatusToString(status: DoseStatus?): String? = status?.name

    @TypeConverter
    fun stringToDoseStatus(value: String?): DoseStatus? = value?.let { DoseStatus.valueOf(it) }

    // InjectionSite
    @TypeConverter
    fun injectionSiteToString(site: InjectionSite?): String? = site?.name

    @TypeConverter
    fun stringToInjectionSite(value: String?): InjectionSite? = value?.let { InjectionSite.valueOf(it) }

    // LabUnit
    @TypeConverter
    fun labUnitToString(unit: LabUnit?): String? = unit?.name

    @TypeConverter
    fun stringToLabUnit(value: String?): LabUnit? = value?.let { LabUnit.valueOf(it) }

    // AlertSeverity
    @TypeConverter
    fun alertSeverityToString(severity: AlertSeverity?): String? = severity?.name

    @TypeConverter
    fun stringToAlertSeverity(value: String?): AlertSeverity? = value?.let { AlertSeverity.valueOf(it) }

    // SyncStatus
    @TypeConverter
    fun syncStatusToString(status: SyncStatus?): String? = status?.name

    @TypeConverter
    fun stringToSyncStatus(value: String?): SyncStatus? = value?.let { SyncStatus.valueOf(it) }

    // AppTheme
    @TypeConverter
    fun appThemeToString(theme: AppTheme?): String? = theme?.name

    @TypeConverter
    fun stringToAppTheme(value: String?): AppTheme? = value?.let { AppTheme.valueOf(it) }

    // NotificationTiming
    @TypeConverter
    fun notificationTimingToString(timing: NotificationTiming?): String? = timing?.name

    @TypeConverter
    fun stringToNotificationTiming(value: String?): NotificationTiming? = value?.let { NotificationTiming.valueOf(it) }

    // TriggerType
    @TypeConverter
    fun triggerTypeToString(type: AlertRule.TriggerType?): String? = type?.name

    @TypeConverter
    fun stringToTriggerType(value: String?): AlertRule.TriggerType? = value?.let { AlertRule.TriggerType.valueOf(it) }

    // RangeSource
    @TypeConverter
    fun rangeSourceToString(source: ReferenceRange.RangeSource?): String? = source?.name

    @TypeConverter
    fun stringToRangeSource(value: String?): ReferenceRange.RangeSource? = value?.let { ReferenceRange.RangeSource.valueOf(it) }

    // Sex
    @TypeConverter
    fun sexToString(sex: ReferenceRange.Sex?): String? = sex?.name

    @TypeConverter
    fun stringToSex(value: String?): ReferenceRange.Sex? = value?.let { ReferenceRange.Sex.valueOf(it) }

    // Gender
    @TypeConverter
    fun genderToString(gender: ReferenceRange.Gender?): String? = gender?.name

    @TypeConverter
    fun stringToGender(value: String?): ReferenceRange.Gender? = value?.let { ReferenceRange.Gender.valueOf(it) }

    // CyclePhase
    @TypeConverter
    fun cyclePhaseToString(phase: ReferenceRange.CyclePhase?): String? = phase?.name

    @TypeConverter
    fun stringToCyclePhase(value: String?): ReferenceRange.CyclePhase? = value?.let { ReferenceRange.CyclePhase.valueOf(it) }

    // LabFlag
    @TypeConverter
    fun labFlagToString(flag: LabResult.LabFlag?): String? = flag?.name

    @TypeConverter
    fun stringToLabFlag(value: String?): LabResult.LabFlag? = value?.let { LabResult.LabFlag.valueOf(it) }

    // ResultSource
    @TypeConverter
    fun resultSourceToString(source: LabResult.ResultSource?): String? = source?.name

    @TypeConverter
    fun stringToResultSource(value: String?): LabResult.ResultSource? = value?.let { LabResult.ResultSource.valueOf(it) }

    // EventSource
    @TypeConverter
    fun eventSourceToString(source: DoseEvent.EventSource?): String? = source?.name

    @TypeConverter
    fun stringToEventSource(value: String?): DoseEvent.EventSource? = value?.let { DoseEvent.EventSource.valueOf(it) }

    // UnitSystem
    @TypeConverter
    fun unitSystemToString(system: AppSettings.UnitSystem?): String? = system?.name

    @TypeConverter
    fun stringToUnitSystem(value: String?): AppSettings.UnitSystem? = value?.let { AppSettings.UnitSystem.valueOf(it) }

    // ExportFormat
    @TypeConverter
    fun exportFormatToString(format: AppSettings.ExportFormat?): String? = format?.name

    @TypeConverter
    fun stringToExportFormat(value: String?): AppSettings.ExportFormat? = value?.let { AppSettings.ExportFormat.valueOf(it) }

    // LogLevel
    @TypeConverter
    fun logLevelToString(level: AppSettings.LogLevel?): String? = level?.name

    @TypeConverter
    fun stringToLogLevel(value: String?): AppSettings.LogLevel? = value?.let { AppSettings.LogLevel.valueOf(it) }

    // List<String>
    @TypeConverter
    fun listToString(list: List<String>?): String? {
        return list?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun stringToList(value: String?): List<String> {
        return value?.let { json.decodeFromString(typeOf<List<String>>(), it) } ?: emptyList()
    }

    // List<InjectionSite>
    @TypeConverter
    fun injectionSiteListToString(list: List<InjectionSite>?): String? {
        return list?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun stringToInjectionSiteList(value: String?): List<InjectionSite> {
        return value?.let { json.decodeFromString(typeOf<List<InjectionSite>>(), it) } ?: emptyList()
    }

    // Map<String, String>
    @TypeConverter
    fun mapToString(map: Map<String, String>?): String? {
        return map?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun stringToMap(value: String?): Map<String, String> {
        val type = object : TypeToken<Map<String, String>>() {}.type
        return value?.let { json.decodeFromString(type, it) } ?: emptyMap()
    }

    // Map<String, String> for triggerConfig
    @TypeConverter
    fun triggerConfigToString(config: Map<String, String>?): String? = mapToString(config)

    @TypeConverter
    fun stringToTriggerConfig(value: String?): Map<String, String> = stringToMap(value)

    // Custom fields map
    @TypeConverter
    fun customFieldsToString(fields: Map<String, String>?): String? = mapToString(fields)

    @TypeConverter
    fun stringToCustomFields(value: String?): Map<String, String> = stringToMap(value)

    private fun <T> typeOf(): Type = object : TypeToken<T>() {}.type
}