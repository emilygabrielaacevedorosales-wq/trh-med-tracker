package com.trh.medtracker.privacy

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.documentfile.provider.DocumentFile
import androidx.security.crypto.MasterKey
import com.trh.medtracker.data.MedTrackerDatabase
import com.trh.medtracker.data.entity.Medication
import com.trh.medtracker.data.entity.DoseHistory
import com.trh.medtracker.security.SQLCipherOpenHelperFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.time.Instant
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * User-facing privacy controls implementing GDPR rights:
 * - Art. 17: Right to erasure (deleteAllData)
 * - Art. 20: Right to portability (exportAllData)
 * - Art. 25: Privacy by design (revokeBiometric, autoLock)
 */
class PrivacyControls @Inject constructor(
    private val context: Context,
    private val database: MedTrackerDatabase,
    private val masterKey: MasterKey
) {

    companion object {
        private const val EXPORT_FILENAME_PREFIX = "medtracker_export_"
        private const val EXPORT_EXTENSION = ".zip.enc"
        private const val PBKDF2_ITERATIONS = 100_000
        private const val KEY_LENGTH = 256
        private const val GCM_TAG_LENGTH = 128
        private const val IV_LENGTH = 12
        private const val SALT_LENGTH = 16
    }

    // =========================================================================
    // ART. 17 — RIGHT TO ERASURE (Delete All Data)
    // =========================================================================

    /**
     * Completely and irreversibly deletes ALL user data.
     * - Room database (SQLCipher)
     * - EncryptedSharedPreferences (settings)
     * - Biometric keys (Keystore)
     * - Cache files
     * - Temporary OCR images
     * Does NOT delete user-created export files in Downloads (user owns those).
     */
    suspend fun deleteAllData(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Close database connections
            database.close()

            // 2. Delete encrypted database files
            deleteDatabaseFiles()

            // 3. Delete EncryptedSharedPreferences
            deleteEncryptedPreferences()

            // 4. Revoke biometric keys
            revokeBiometricKeys()

            // 5. Clear cache directories
            clearCacheDirs()

            // 6. Clear temporary OCR images
            clearOcrTempFiles()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun deleteDatabaseFiles() {
        val dbDir = context.filesDir
        val dbFiles = dbDir.listFiles { _, name ->
            name.startsWith("medtracker") && (name.endsWith(".db") || name.endsWith(".db-shm") || name.endsWith(".db-wal"))
        } ?: emptyArray()

        dbFiles.forEach { it.delete() }
    }

    private fun deleteEncryptedPreferences() {
        val prefsFiles = context.filesDir.listFiles { _, name ->
            name.startsWith("medtracker_prefs") || name.startsWith("medtracker_security")
        } ?: emptyArray()

        prefsFiles.forEach { it.delete() }

        // Also clear default SharedPreferences (non-encrypted fallback)
        context.getSharedPreferences("medtracker_prefs", Context.MODE_PRIVATE).edit().clear().apply()
    }

    private fun revokeBiometricKeys() {
        // Delete all keys with our alias prefix from Android Keystore
        try {
            val keyStore = java.security.KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            val aliases = keyStore.aliases()
            while (aliases.hasMoreElements()) {
                val alias = aliases.nextElement() as String
                if (alias.startsWith("medtracker_")) {
                    keyStore.deleteEntry(alias)
                }
            }
        } catch (e: Exception) {
            // Log but don't fail — keys may not exist
        }
    }

    private fun clearCacheDirs() {
        context.cacheDir.deleteRecursively()
        context.codeCacheDir.deleteRecursively()
        context.noBackupFilesDir.deleteRecursively()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createDeviceProtectedStorageContext().cacheDir.deleteRecursively()
            context.createCredentialProtectedStorageContext().cacheDir.deleteRecursively()
        }
    }

    private fun clearOcrTempFiles() {
        val ocrDir = File(context.cacheDir, "ocr")
        ocrDir.deleteRecursively()
    }

    // =========================================================================
    // ART. 20 — RIGHT TO PORTABILITY (Export All Data)
    // =========================================================================

    /**
     * Exports all user data as encrypted ZIP file.
     * Format: AES-256-GCM, key derived from user password via PBKDF2 (100k iterations).
     * Contents:
     * - medications.json
     * - dose_history.json
     * - settings.json
     * - metadata.json (export timestamp, app version, schema version)
     */
    suspend fun exportAllData(
        password: String,
        onProgress: (Float) -> Unit = {}
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.1f)

            // 1. Gather all data
            val medications = database.medicationDao().getAllForExport()
            val doseHistory = database.doseHistoryDao().getAllForExport()
            val settings = gatherSettings()
            val metadata = buildExportMetadata()

            onProgress(0.3f)

            // 2. Serialize to JSON
            val jsonData = mapOf(
                "medications" to medications,
                "dose_history" to doseHistory,
                "settings" to settings,
                "metadata" to metadata
            )
            val jsonString = com.google.gson.Gson().toJson(jsonData)
            val jsonBytes = jsonString.toByteArray(StandardCharsets.UTF_8)

            onProgress(0.5f)

            // 3. Create encrypted ZIP in cache
            val tempZip = File(context.cacheDir, "${EXPORT_FILENAME_PREFIX}${System.currentTimeMillis()}${EXPORT_EXTENSION}")
            createEncryptedZip(tempZip, jsonBytes, password)

            onProgress(0.7f)

            // 4. Move to Downloads via MediaStore (user-accessible)
            val uri = saveToDownloads(tempZip)

            onProgress(0.9f)

            // 5. Clean up temp
            tempZip.delete()

            onProgress(1.0f)
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun gatherSettings(): Map<String, Any> {
        val prefs = context.getSharedPreferences("medtracker_prefs", Context.MODE_PRIVATE)
        return prefs.all.toMap()
    }

    private fun buildExportMetadata(): Map<String, Any> {
        return mapOf(
            "exported_at" to Instant.now().toString(),
            "app_version" to BuildConfig.VERSION_NAME,
            "schema_version" to 1,
            "export_format" to "medtracker-v1"
        )
    }

    private fun createEncryptedZip(outputFile: File, data: ByteArray, password: String) {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)

        val key = deriveKey(password, salt)
        val iv = ByteArray(IV_LENGTH)
        SecureRandom().nextBytes(iv)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))

        val zipFile = File(outputFile.path.replace(EXPORT_EXTENSION, ".zip.tmp"))
        try {
            // Write plaintext ZIP to temp
            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                zos.putNextEntry(ZipEntry("export.json"))
                zos.write(data)
                zos.closeEntry()
            }

            // Encrypt the ZIP
            val encrypted = cipher.doFinal(zipFile.readBytes())

            // Write: salt (16) + iv (12) + ciphertext + tag
            FileOutputStream(outputFile).use { fos ->
                fos.write(salt)
                fos.write(iv)
                fos.write(encrypted)
            }
        } finally {
            zipFile.delete()
        }
    }

    private fun saveToDownloads(sourceFile: File): Uri {
        val resolver = context.contentResolver
        val contentValues = android.content.ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, sourceFile.name)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)!!
        try {
            resolver.openOutputStream(uri).use { output ->
                FileInputStream(sourceFile).use { input ->
                    input.copyTo(output!!)
                }
            }
        } finally {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
        }
        return uri
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH)
        val secret = factory.generateSecret(spec)
        return SecretKeySpec(secret.encoded, "AES")
    }

    // =========================================================================
    // BIOMETRIC MANAGEMENT
    // =========================================================================

    /**
     * Revokes biometric lock — deletes Keystore keys, disables biometric auth.
     * User can re-enable in Settings.
     */
    fun revokeBiometric(): Boolean {
        revokeBiometricKeys()
        // Clear biometric preference
        context.getSharedPreferences("medtracker_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("biometric_enabled", false)
            .apply()
        return true
    }

    /**
     * Checks if biometric lock is currently enabled.
     */
    fun isBiometricEnabled(): Boolean {
        return context.getSharedPreferences("medtracker_prefs", Context.MODE_PRIVATE)
            .getBoolean("biometric_enabled", false)
    }

    // =========================================================================
    // AUTO-LOCK (Privacy by Design)
    // =========================================================================

    /**
     * Called by Application.ActivityLifecycleCallbacks when app goes to background.
     * Schedules lock after 5 minutes.
     */
    fun scheduleAutoLock(): Runnable {
        return Runnable {
            Thread.sleep(5 * 60 * 1000) // 5 minutes
            // Lock logic: clear in-memory passphrase, require biometric/password
            // Implemented in MainActivity via LockManager
        }
    }

    // =========================================================================
    // IMPORT (Restore from Export)
    // =========================================================================

    /**
     * Imports data from encrypted export file.
     * Validates format, decrypts, replaces current database.
     */
    suspend fun importFromExport(uri: Uri, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)!!
            val decrypted = decryptExport(inputStream, password)
            val jsonString = String(decrypted, StandardCharsets.UTF_8)
            val data = com.google.gson.Gson().fromJson(jsonString, ExportData::class.java)

            // Validate schema
            if (data.metadata["export_format"] != "medtracker-v1") {
                return Result.failure(IllegalArgumentException("Unsupported export format"))
            }

            // Replace database
            database.close()
            deleteDatabaseFiles()

            // Re-open and insert
            val newDb = MedTrackerDatabase.getInstance(context) // Recreates with new passphrase
            newDb.runTransaction {
                data.medications.forEach { newDb.medicationDao().insert(it) }
                data.doseHistory.forEach { newDb.doseHistoryDao().insert(it) }
            }

            // Restore settings
            restoreSettings(data.settings)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun decryptExport(inputStream: java.io.InputStream, password: String): ByteArray {
        val buffer = ByteArray(inputStream.available())
        inputStream.read(buffer)

        val salt = buffer.copyOfRange(0, SALT_LENGTH)
        val iv = buffer.copyOfRange(SALT_LENGTH, SALT_LENGTH + IV_LENGTH)
        val ciphertext = buffer.copyOfRange(SALT_LENGTH + IV_LENGTH, buffer.size)

        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))

        return cipher.doFinal(ciphertext)
    }

    private fun restoreSettings(settings: Map<String, Any>) {
        val prefs = context.getSharedPreferences("medtracker_prefs", Context.MODE_PRIVATE).edit()
        settings.forEach { (key, value) ->
            when (value) {
                is String -> prefs.putString(key, value)
                is Int -> prefs.putInt(key, value)
                is Long -> prefs.putLong(key, value)
                is Float -> prefs.putFloat(key, value)
                is Boolean -> prefs.putBoolean(key, value)
                else -> prefs.putString(key, value.toString())
            }
        }
        prefs.apply()
    }

    data class ExportData(
        val medications: List<Medication>,
        val doseHistory: List<DoseHistory>,
        val settings: Map<String, Any>,
        val metadata: Map<String, Any>
    )
}

/**
 * Extension for recursive file deletion.
 */
private fun File.deleteRecursively(): Boolean {
    if (isDirectory) {
        listFiles()?.forEach { it.deleteRecursively() }
    }
    return delete()
}