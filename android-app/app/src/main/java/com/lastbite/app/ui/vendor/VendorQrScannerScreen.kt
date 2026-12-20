package com.lastbite.app.ui.vendor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.CircularBackButton
import com.lastbite.app.ui.components.FluidPrimaryButton

/**
 * Pixel-faithful Vendor QR Scanner matching Stitch screenshot:
 * Pitch dark matte viewfinder with 4 minimal white corner L-brackets + crisp white bottom sheet.
 */
@Composable
fun VendorQrScannerScreen(state: AppState) {
    val activeOrder = state.orders.firstOrNull { it.status == "pending_pickup" } ?: state.activeOrder
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.ScannerDark)
    ) {
        // Pitch dark camera area with thin white L-brackets
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularBackButton(
                    onClick = { state.navigateBack() },
                    tint = Color.White,
                    bgColor = Color.White.copy(alpha = 0.14f)
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        "Scan QR Pass",
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                }
                Spacer(Modifier.width(34.dp))
            }

            // Minimal 4 corner scanner brackets
            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(185.dp)
            ) {
                val len = 34f
                val stroke = 4.5f
                val bracketColor = if (isSuccess) Color(0xFF81C76A) else Color.White.copy(alpha = 0.85f)
                val w = size.width
                val h = size.height
                // Top-left
                drawLine(bracketColor, Offset(0f, len), Offset(0f, 0f), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, 0f), Offset(len, 0f), stroke, StrokeCap.Round)
                // Top-right
                drawLine(bracketColor, Offset(w - len, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(w, 0f), Offset(w, len), stroke, StrokeCap.Round)
                // Bottom-left
                drawLine(bracketColor, Offset(0f, h - len), Offset(0f, h), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, h), Offset(len, h), stroke, StrokeCap.Round)
                // Bottom-right
                drawLine(bracketColor, Offset(w - len, h), Offset(w, h), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(w, h - len), Offset(w, h), stroke, StrokeCap.Round)
            }
        }

        // Crisp white bottom order sheet
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.95f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (activeOrder != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Order ${activeOrder.id}", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "+${activeOrder.totalWeightKg} kg impact",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = LastBiteColors.Olive,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    HorizontalDivider(color = LastBiteColors.Hairline)
                    activeOrder.items.forEach { item ->
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("${item.quantity}x ${item.productName}", style = MaterialTheme.typography.bodyMedium)
                            Text(formatIdrShort(item.unitPriceIdr * item.quantity), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    HorizontalDivider(color = LastBiteColors.Hairline)
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Cash Due at Counter", style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatIdrShort(activeOrder.totalIdr),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
                statusMsg?.let { msg ->
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isSuccess) LastBiteColors.Olive else LastBiteColors.RejectRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            FluidPrimaryButton(
                text = if (isSuccess) "Done — Cash Verified" else "Confirm Cash Received",
                shapeRadius = 14.dp,
                onClick = {
                    val code = activeOrder?.id ?: "#LB-2048"
                    state.verifyQrPickup(code)
                        .onSuccess {
                            isSuccess = true
                            statusMsg = "Order ${it.id} verified! +${it.totalWeightKg} kg added to SDG 12."
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        .onFailure {
                            isSuccess = false
                            statusMsg = it.message
                        }
                }
            )
        }
    }
}
