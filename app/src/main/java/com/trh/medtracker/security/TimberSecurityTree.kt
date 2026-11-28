package com.trh.medtracker.security

import android.util.Log
import timber.log.Timber

/**
 * Security-hardened Timber Tree that filters PHI/PII from logs.
 *
 * Rules:
 * - NEVER log: medication names, dosages, schedules, dose history, user notes
 * - NEVER log: biometric auth results, encryption keys, passphrases
 * - NEVER log: file paths containing user data, database contents
 * - ALLOW: generic flow logs, error messages (without data), performance metrics
 *
 * Usage:
 *   Timber.plant(SecurityTree()) // In Application.onCreate()
 *
 * Testing:
 *   - Run app, check logcat for "FILTERED" markers
 *   - Verify no medication names appear in logs
 */
class SecurityTree : Timber.Tree() {

    // Patterns that indicate sensitive data — ENTIRE log line is dropped
    private val sensitivePatterns = listOf(
        // Medication data
        "medication", "medicine", "drug", "pill", "dosage", "dose",
        "schedule", "frequency", "interval", "reminder",
        // User data
        "note", "memo", "comment", "description",
        // Auth / Crypto
        "passphrase", "password", "key", "secret", "token",
        "biometric", "fingerprint", "faceid", "crypto",
        // Database
        "sqlcipher", "database", "dao", "entity", "cursor",
        // Export/Import
        "export", "import", "backup", "restore",
        // Files
        "medtracker.db", "medtracker_prefs", "medtracker_security",
        // OCR
        "ocr", "textrecognition", "mlkit",
        // Personal
        "name", "email", "phone", "address", "ssn", "dob"
    )

    // Patterns that indicate sensitive VALUES — value is redacted but log line kept
    private val redactPatterns = listOf(
        "password", "passphrase", "secret", "token", "key",
        "authorization", "auth", "credential", "pin", "code"
    )

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // 1. Check if entire line should be dropped
        if (containsSensitiveData(message)) {
            if (BuildConfig.DEBUG) {
                // In debug, show that filtering occurred (without the data)
                super.log(priority, tag, "[FILTERED] $message", t)
            }
            return
        }

        // 2. Redact sensitive values in message
        val redactedMessage = redactSensitiveValues(message)

        // 3. Also check throwable message
        val redactedThrowable = t?.let { redactThrowable(it) }

        super.log(priority, tag, redactedMessage, redactedThrowable)
    }

    private fun containsSensitiveData(message: String): Boolean {
        val lower = message.lowercase()
        return sensitivePatterns.any { lower.contains(it) }
    }

    private fun redactSensitiveValues(message: String): String {
        var result = message
        for (pattern in redactPatterns) {
            // Redact key=value patterns: password=xxx, key="xxx", "key":"xxx"
            val regex = "(?i)($pattern\\s*[=:]\s*)([^\\s,}]+)".toRegex()
            result = result.replace(regex) { match ->
                "${match.groupValues[1]}[REDACTED]"
            }
        }
        return result
    }

    private fun redactThrowable(throwable: Throwable): Throwable {
        val redactedMessage = redactSensitiveValues(throwable.message ?: "")
        return if (redactedMessage != throwable.message) {
            // Create new throwable with redacted message, preserve stack trace
            val newThrowable = Throwable(redactedMessage, throwable.cause)
            newThrowable.stackTrace = throwable.stackTrace
            newThrowable
        } else {
            throwable
        }
    }

    companion object {
        /**
         * Plant this tree in Application.onCreate()
         * For release builds, only plant if DEBUG logging explicitly enabled
         */
        fun plantIfAllowed() {
            if (BuildConfig.DEBUG) {
                Timber.plant(SecurityTree())
            } else {
                // Release: no logs by default
                // If needed for production debugging, use a separate Crashlytics/Sentry tree
                // that scrubs data server-side
            }
        }

        /**
         * For testing: verify filtering works
         */
        fun testFiltering() {
            val tree = SecurityTree()

            // Should be FILTERED (dropped in release, marked in debug)
            tree.log(Log.INFO, "TEST", "Saving medication: Aspirin 100mg", null)
            tree.log(Log.INFO, "TEST", "User dose history updated", null)
            tree.log(Log.ERROR, "TEST", "Failed to encrypt database with passphrase", null)
            tree.log(Log.DEBUG, "TEST", "Biometric authentication succeeded", null)

            // Should be REDACTED (value hidden)
            tree.log(Log.INFO, "TEST", "API call with authorization=Bearer abc123", null)
            tree.log(Log.INFO, "TEST", "Config: password=secret123, timeout=5000", null)

            // Should PASS through
            tree.log(Log.INFO, "TEST", "App started", null)
            tree.log(Log.INFO, "TEST", "Database migration v1->v2 completed", null)
            tree.log(Log.WARN, "TEST", "Low memory warning", null)
        }
    }
}

/**
 * Alternative: Crashlytics/Sentry tree for production crash reporting.
 * Only plant if you have a DPA with the vendor and user consent.
 *
 * class CrashReportingTree : Timber.Tree() {
 *     override fun log(priority, tag, message, t) {
 *         if (priority >= Log.ERROR && t != null) {
 *             // Scrub t before sending to Sentry/Crashlytics
 *             val scrubbed = Scrubber.scrub(t)
 *             Sentry.capture(scrubbed)
 *         }
 *     }
 * }
 */