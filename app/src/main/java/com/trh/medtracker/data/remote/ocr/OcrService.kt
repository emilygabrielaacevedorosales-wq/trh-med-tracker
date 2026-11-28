package com.trh.medtracker.data.remote.ocr

import com.trh.medtracker.domain.model.ParsedLabResult
import com.trh.medtracker.domain.model.Result
import kotlinx.coroutines.flow.Flow

/**
 * Interface for OCR text recognition from lab result images.
 */
interface OcrService {

    /**
     * Recognize text from an image URI.
     * Returns raw extracted text.
     */
    suspend fun recognizeText(imageUri: String): Result<String>

    /**
     * Recognize text and parse lab results in one call.
     */
    suspend fun recognizeAndParseLabResults(imageUri: String): Result<List<ParsedLabResult>>

    /**
     * Check if OCR is available on device.
     */
    fun isAvailable(): Boolean

    /**
     * Get supported languages.
     */
    fun getSupportedLanguages(): List<String>

    /**
     * Prepare/download model if needed.
     */
    suspend fun prepareModel(): Result<Unit>
}

/**
 * OCR result with structured data.
 */
data class OcrResult(
    val fullText: String,
    val blocks: List<TextBlock>,
    val confidence: Double
)

data class TextBlock(
    val text: String,
    val boundingBox: Rect,
    val confidence: Double,
    val lines: List<TextLine>
)

data class TextLine(
    val text: String,
    val boundingBox: Rect,
    val confidence: Double,
    val elements: List<TextElement>
)

data class TextElement(
    val text: String,
    val boundingBox: Rect,
    val confidence: Double
)

data class Rect(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}