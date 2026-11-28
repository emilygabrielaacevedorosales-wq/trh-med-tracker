package com.trh.medtracker.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.trh.medtracker.data.local.entity.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Extension functions for common operations.
 */

// Instant extensions
fun Instant.toLocalDateTime(zone: ZoneId = ZoneId.systemDefault()): java.time.LocalDateTime {
    return atZone(zone).toLocalDateTime()
}

fun Instant.toLocalDate(zone: ZoneId = ZoneId.systemDefault()): java.time.LocalDate {
    return atZone(zone).toLocalDate()
}

fun Instant.toLocalTime(zone: ZoneId = ZoneId.systemDefault()): java.time.LocalTime {
    return atZone(zone).toLocalTime()
}

fun Instant.format(pattern: String, zone: ZoneId = ZoneId.systemDefault(), locale: Locale = Locale.getDefault()): String {
    return DateTimeFormatter.ofPattern(pattern, locale).withZone(zone).format(this)
}

fun Instant.formatDate(locale: Locale = Locale.getDefault()): String {
    return format("dd/MM/yyyy", locale = locale)
}

fun Instant.formatTime(locale: Locale = Locale.getDefault()): String {
    return format("HH:mm", locale = locale)
}

fun Instant.formatDateTime(locale: Locale = Locale.getDefault()): String {
    return format("dd/MM/yyyy HH:mm", locale = locale)
}

fun Instant.getRelativeTimeString(context: Context): String {
    val now = Instant.now()
    val diff = java.time.Duration.between(this, now).abs()
    val isPast = this < now

    return when {
        diff < java.time.Duration.ofMinutes(1) -> context.getString(R.string.just_now)
        diff < java.time.Duration.ofHours(1) -> {
            val mins = diff.toMinutes()
            if (isPast) context.getString(R.string.minutes_ago, mins) else context.getString(R.string.in_minutes, mins)
        }
        diff < java.time.Duration.ofDays(1) -> {
            val hours = diff.toHours()
            if (isPast) context.getString(R.string.hours_ago, hours) else context.getString(R.string.in_hours, hours)
        }
        diff < java.time.Duration.ofDays(7) -> {
            val days = diff.toDays()
            if (isPast) context.getString(R.string.days_ago, days) else context.getString(R.string.in_days, days)
        }
        else -> formatDate()
    }
}

// Medication extensions
fun Medication.getNextDoseTime(): Instant? {
    return timesOfDay.map { timeStr ->
        val time = java.time.LocalTime.parse(timeStr)
        val today = Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()
        today.atTime(time).atZone(ZoneId.systemDefault()).toInstant()
    }.firstOrNull { it > Instant.now() }
}

fun Medication.isLowStock(): Boolean {
    return currentStock > 0 && currentStock <= lowStockThreshold
}

fun Medication.isOutOfStock(): Boolean {
    return currentStock <= 0
}

fun Medication.daysUntilExpiration(): Int? {
    return expirationDate?.let { java.time.Duration.between(Instant.now(), it).toDays().toInt() }
}

fun Medication.isExpiringSoon(days: Int = 30): Boolean {
    return expirationDate?.let { java.time.Duration.between(Instant.now(), it).toDays() <= days } == true
}

// DoseSchedule extensions
fun DoseSchedule.getStatusDisplayName(context: Context): String {
    return when (status) {
        DoseStatus.PENDING -> context.getString(R.string.status_pending)
        DoseStatus.TAKEN -> context.getString(R.string.status_taken)
        DoseStatus.MISSED -> context.getString(R.string.status_missed)
        DoseStatus.SKIPPED -> context.getString(R.string.status_skipped)
        DoseStatus.PARTIAL -> context.getString(R.string.status_partial)
    }
}

fun DoseSchedule.getTimeUntilDue(): Long {
    return java.time.Duration.between(Instant.now(), scheduledTime).toMillis()
}

fun DoseSchedule.isDueSoon(thresholdMinutes: Int = 30): Boolean {
    val diff = java.time.Duration.between(Instant.now(), scheduledTime)
    return diff.toMinutes() <= thresholdMinutes && diff.toMinutes() >= 0
}

fun DoseSchedule.isOverdue(): Boolean {
    return Instant.now() > windowEnd
}

// LabResult extensions
fun LabResult.getFlagColor(): Int {
    return flag.colorRes
}

fun LabResult.getDisplayValueWithUnit(): String {
    return "$value ${unit.symbol}"
}

// Number extensions
fun Double.formatDecimal(minFraction: Int = 0, maxFraction: Int = 2): String {
    return java.text.DecimalFormat("#,##0.##").apply {
        minimumFractionDigits = minFraction
        maximumFractionDigits = maxFraction
    }.format(this)
}

fun Int.formatWithSeparator(): String {
    return java.text.NumberFormat.getInstance(Locale.getDefault()).format(this)
}

// File extensions
fun Context.saveTextToFile(text: String, fileName: String): Uri? {
    return try {
        val file = File(cacheDir, fileName)
        FileOutputStream(file).use { it.write(text.toByteArray()) }
        FileProvider.getUriForFile(this, "${packageName}.provider", file)
    } catch (e: Exception) {
        null
    }
}

// String extensions
fun String.toInstantOrNull(pattern: String = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"): Instant? {
    return try {
        Instant.parse(this)
    } catch (e: Exception) {
        null
    }
}

fun String.parseTimeOrNull(): java.time.LocalTime? {
    return try {
        java.time.LocalTime.parse(this)
    } catch (e: Exception) {
        null
    }
}

// Collection extensions
fun <T> List<T>.maxByOrNull(selector: (T) -> Comparable<*>?): T? {
    var maxElem: T? = null
    var maxValue: Comparable<*>? = null
    for (elem in this) {
        val value = selector(elem)
        if (value != null && (maxValue == null || value > maxValue)) {
            maxValue = value
            maxElem = elem
        }
    }
    return maxElem
}

fun <T> List<T>.minByOrNull(selector: (T) -> Comparable<*>?): T? {
    var minElem: T? = null
    var minValue: Comparable<*>? = null
    for (elem in this) {
        val value = selector(elem)
        if (value != null && (minValue == null || value < minValue)) {
            minValue = value
            minElem = elem
        }
    }
    return minElem
}

fun <T> List<T>.distinctBy(selector: (T) -> Any): List<T> {
    val seen = mutableSetOf<Any>()
    val result = mutableListOf<T>()
    for (elem in this) {
        val key = selector(elem)
        if (key !in seen) {
            seen.add(key)
            result.add(elem)
        }
    }
    return result
}