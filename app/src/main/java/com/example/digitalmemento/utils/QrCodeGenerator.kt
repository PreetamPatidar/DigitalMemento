package com.example.digitalmemento.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.util.EnumMap
import java.util.UUID

/**
 * Utility for generating unique Memento tokens and rendering crisp QR code bitmaps.
 * As per specifications, the QR code contains ONLY the unique memento token,
 * avoiding leaking personal recipient details inside the barcode itself.
 */
object QrCodeGenerator {

    /**
     * Generates a unique Memento ID with the format: DM-XXXXXXXX
     */
    fun generateMementoId(): String {
        val uniquePart = UUID.randomUUID().toString()
            .replace("-", "")
            .take(8)
            .uppercase()
        return "DM-$uniquePart"
    }

    /**
     * Generates a square QR code Bitmap from the given content string.
     */
    fun generateQrBitmap(
        content: String,
        size: Int = 512,
        foregroundHex: Int = Color.BLACK,
        backgroundHex: Int = Color.WHITE
    ): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
                put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
                put(EncodeHintType.MARGIN, 2)
            }

            val bitMatrix = QRCodeWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                size,
                size,
                hints
            )

            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)

            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) foregroundHex else backgroundHex
                }
            }

            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
