package com.lastbite.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.lastbite.app.theme.LastBiteColors

/**
 * Renders a razor-sharp QR Pickup Pass directly from the Rust-generated payload using ZXing core.
 */
@Composable
fun QrCodeCanvas(
    payload: String,
    size: Dp = 200.dp,
    modifier: Modifier = Modifier,
    foreground: Color = LastBiteColors.Ink,
    background: Color = Color.White,
) {
    val matrix = remember(payload) {
        try {
            val hints = mapOf(EncodeHintType.MARGIN to 0)
            QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 41, 41, hints)
        } catch (_: Throwable) {
            null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .padding(14.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val m = matrix ?: return@Canvas
            val cols = m.width
            val rows = m.height
            val cellW = this.size.width / cols
            val cellH = this.size.height / rows

            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    if (m.get(x, y)) {
                        drawRect(
                            color = foreground,
                            topLeft = Offset(x * cellW, y * cellH),
                            size = Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                }
            }
        }
    }
}
