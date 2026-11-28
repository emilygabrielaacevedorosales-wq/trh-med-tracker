package com.trh.medtracker.data.remote.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.trh.medtracker.domain.model.ParsedLabResult
import com.trh.medtracker.domain.model.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MlKitOcrService @Inject constructor(
    private val context: Context
) : OcrService {

    private val textRecognizer: TextRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val logger = Logger("MlKitOcrService")

    override suspend fun recognizeText(imageUri: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val inputImage = createInputImage(imageUri)
            val result = textRecognizer.process(inputImage).await()
            Result.Success(result.text)
        } catch (e: Exception) {
            logger.e("OCR recognition failed", e)
            Result.Error("Failed to recognize text", e)
        }
    }

    override suspend fun recognizeAndParseLabResults(imageUri: String): Result<List<ParsedLabResult>> = withContext(Dispatchers.IO) {
        try {
            val textResult = recognizeText(imageUri)
            return@withContext when (textResult) {
                is Result.Success -> {
                    val parsed = parseLabResults(textResult.data)
                    Result.Success(parsed)
                }
                is Result.Error -> Result.Error(textResult.message, textResult.exception)
                is Result.Loading -> Result.Error("OCR still loading")
            }
        } catch (e: Exception) {
            logger.e("Lab result parsing failed", e)
            Result.Error("Failed to parse lab results", e)
        }
    }

    override fun isAvailable(): Boolean {
        return true // ML Kit text recognition is always available
    }

    override fun getSupportedLanguages(): List<String> {
        return listOf("es", "en", "pt", "fr", "de", "it")
    }

    override suspend fun prepareModel(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // ML Kit downloads model on first use automatically
            // This just triggers the download
            val testImage = InputImage.fromBitmap(Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888), 0)
            textRecognizer.process(testImage).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("Failed to prepare OCR model", e)
        }
    }

    private fun createInputImage(uriString: String): InputImage {
        val uri = Uri.parse(uriString)
        return when (uri.scheme) {
            "content", "file" -> {
                val inputStream: InputStream = context.contentResolver.openInputStream(uri)!!
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()
                InputImage.fromBitmap(bitmap, 0)
            }
            else -> throw IllegalArgumentException("Unsupported URI scheme: ${uri.scheme}")
        }
    }

    /**
     * Parse lab results from OCR text using regex patterns.
     * Supports common lab report formats.
     */
    private fun parseLabResults(text: String): List<ParsedLabResult> {
        val results = mutableListOf<ParsedLabResult>()
        val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }

        // Common patterns for lab results
        val patterns = listOf(
            // Pattern: Marker Value Unit RefRange Flag
            Pattern.compile(
                "(?i)(.+?)\\s+(\\d+(?:[.,]\\d+)?)\\s*(\\w+(?:/\\w+)?)\\s*(?:(\\d+(?:[.,]\\d+)?)\\s*[-–]\\s*(\\d+(?:[.,]\\d+)?)\\s*(\\w+(?:/\\w+)?))?\\s*([HL*])?"
            ),
            // Pattern: Marker: Value Unit (Ref: Min-Max)
            Pattern.compile(
                "(?i)(.+?):\\s*(\\d+(?:[.,]\\d+)?)\\s*(\\w+(?:/\\w+)?)\\s*\\(?:ref|reference)?\\.?\\s*(\\d+(?:[.,]\\d+)?)\\s*[-–]\\s*(\\d+(?:[.,]\\d+)?)\\s*(\\w+(?:/\\w+)?)\\)?"
            ),
            // Pattern: Marker = Value Unit
            Pattern.compile(
                "(?i)(.+?)\\s*[=:]\\s*(\\d+(?:[.,]\\d+)?)\\s*(\\w+(?:/\\w+)?)"
            )
        )

        val knownMarkers = setOf(
            "estradiol", "e2", "testosterone", "total testosterone", "free testosterone",
            "progesterone", "fsh", "lh", "shbg", "prolactin", "tsh", "ft3", "ft4",
            "alt", "ast", "ggt", "bilirubin", "albumin", "creatinine", "gfr",
            "hdl", "ldl", "triglycerides", "cholesterol", "glucose", "hba1c",
            "hemoglobin", "hematocrit", "rbc", "wbc", "platelets", "mcv", "mch",
            "vitamin d", "b12", "folate", "ferritin", "iron", "transferrin",
            "cortisol", "dhea-s", "androstenedione", "17-oh progesterone"
        )

        for (line in lines) {
            val lowerLine = line.lowercase()

            // Check if line contains a known marker
            val matchedMarker = knownMarkers.find { lowerLine.contains(it) }
            if (matchedMarker == null) continue

            // Try each pattern
            for (pattern in patterns) {
                val matcher = pattern.matcher(line)
                if (matcher.find()) {
                    val marker = normalizeMarker(matcher.group(1) ?: matchedMarker)
                    val valueStr = matcher.group(2)?.replace(",", ".") ?: continue
                    val unit = matcher.group(3)?.uppercase() ?: ""
                    val value = valueStr.toDoubleOrNull() ?: continue

                    val refMin = matcher.group(4)?.replace(",", ".")?.toDoubleOrNull()
                    val refMax = matcher.group(5)?.replace(",", ".")?.toDoubleOrNull()
                    val refUnit = matcher.group(6)?.uppercase()
                    val flag = matcher.group(7)?.uppercase()

                    val refRange = if (refMin != null && refMax != null) {
                        "$refMin-$refMax ${refUnit ?: unit}"
                    } else null

                    results.add(ParsedLabResult(
                        marker = marker,
                        value = value,
                        unit = unit,
                        referenceRange = refRange,
                        flag = flag,
                        confidence = 0.85
                    ))
                    break
                }
            }
        }

        return results.distinctBy { it.marker }
    }

    private fun normalizeMarker(raw: String): String {
        val normalized = raw.trim().lowercase()
            .replace("total ", "")
            .replace("free ", "")
            .replace("sérum", "")
            .replace("suero", "")
            .replace("plasma", "")
            .replace("sangre", "")
            .replace("blood", "")
            .trim()

        return when (normalized) {
            "e2", "estradiol total", "estradiol" -> "Estradiol"
            "testosterone", "testosterona total", "testosterona" -> "Testosterone_total"
            "free testosterone", "testosterona libre" -> "Testosterone_free"
            "progesterone", "progesterona" -> "Progesterone"
            "fsh", "hormona foliculoestimulante" -> "FSH"
            "lh", "hormona luteinizante" -> "LH"
            "shbg", "globulina fijadora de hormonas sexuales" -> "SHBG"
            "prolactin", "prolactina" -> "Prolactin"
            "tsh", "hormona estimulante de tiroides" -> "TSH"
            "ft3", "t3 libre" -> "FT3"
            "ft4", "t4 libre" -> "FT4"
            "alt", "alt (sgpt)", "alanina aminotransferasa" -> "ALT"
            "ast", "ast (sgot)", "aspartato aminotransferasa" -> "AST"
            "ggt", "gamma-gt", "glutamiltransferasa" -> "GGT"
            "bilirubin", "bilirrubina total" -> "Bilirubin_total"
            "albumin", "albúmina" -> "Albumin"
            "creatinine", "creatinina" -> "Creatinine"
            "gfr", "tfg", "filtrado glomerular" -> "GFR"
            "hdl", "colesterol hdl" -> "HDL"
            "ldl", "colesterol ldl" -> "LDL"
            "triglycerides", "triglicéridos" -> "Triglycerides"
            "cholesterol", "colesterol total" -> "Cholesterol_total"
            "glucose", "glucosa" -> "Glucose"
            "hba1c", "hemoglobina glicosilada" -> "HbA1c"
            "hemoglobin", "hemoglobina" -> "Hemoglobin"
            "hematocrit", "hematocrito" -> "Hematocrit"
            "rbc", "eritrocitos", "glóbulos rojos" -> "RBC"
            "wbc", "leucocitos", "glóbulos blancos" -> "WBC"
            "platelets", "plaquetas", "trombocitos" -> "Platelets"
            "mcv", "volumen corpuscular medio" -> "MCV"
            "mch", "hemoglobina corpuscular media" -> "MCH"
            "vitamin d", "vitamina d", "25-oh vitamina d" -> "Vitamin_D"
            "b12", "vitamina b12", "cobalamina" -> "B12"
            "folate", "ácido fólico", "folato" -> "Folate"
            "ferritin", "ferritina" -> "Ferritin"
            "iron", "hierro", "hierro sérico" -> "Iron"
            "transferrin", "transferrina" -> "Transferrin"
            "cortisol" -> "Cortisol"
            "dhea-s", "dhea sulfato", "dheas" -> "DHEA_S"
            "androstenedione", "androstenediona" -> "Androstenedione"
            "17-oh progesterone", "17-oh progesterona" -> "Progesterone_17OH"
            else -> normalized.uppercaseFirst()
        }
    }

    private class Logger(tag: String) {
        fun e(message: String, throwable: Throwable? = null) {
            Log.e(tag, message, throwable)
        }
    }
}