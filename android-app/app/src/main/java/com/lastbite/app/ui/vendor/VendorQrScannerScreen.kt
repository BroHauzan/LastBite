package com.lastbite.app.ui.vendor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill

@Composable
fun VendorQrScannerScreen(state: AppState) {
    val activeOrder = state.orders.firstOrNull { it.status == "pending_pickup" } ?: state.activeOrder
    var inputCode by remember { mutableStateOf(activeOrder?.id ?: "#LB-2048") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141812))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable { state.navigateTo(Screen.VendorProductDashboard) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Text(
                    "Scan QR Pass",
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                )
            }

            // Camera viewfinder frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E241B))
                    .border(2.dp, if (isSuccess) LastBiteColors.PrimaryBright else Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = if (isSuccess) LastBiteColors.PrimaryBright else Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = if (isSuccess) "Verified & SDG 12 Updated!" else "Point camera at buyer QR pass",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
                    )
                }
            }

            OutlinedTextField(
                value = inputCode,
                onValueChange = { inputCode = it; statusMsg = null },
                label = { Text("Or enter Order ID / QR payload") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = LastBiteColors.PrimaryBright,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = LastBiteColors.PrimaryBright,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(LastBiteColors.CardWhite)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeOrder != null) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Order ${activeOrder.id}", style = MaterialTheme.typography.titleLarge)
                    StatusPill(text = "+${activeOrder.totalWeightKg} kg impact")
                }
                activeOrder.items.forEach { item ->
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("${item.quantity}x ${item.productName}", style = MaterialTheme.typography.bodyMedium)
                        Text(formatIdrShort(item.unitPriceIdr * item.quantity), style = MaterialTheme.typography.labelLarge)
                    }
                }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("Cash Due at Counter", style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatIdrShort(activeOrder.totalIdr),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = LastBiteColors.Primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            statusMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isSuccess) LastBiteColors.PrimaryPressed else LastBiteColors.RejectRed,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            FluidPrimaryButton(
                text = "Confirm Cash Received",
                onClick = {
                    state.verifyQrPickup(inputCode)
                        .onSuccess { completed ->
                            isSuccess = true
                            statusMsg = "Order ${completed.id} completed! +${completed.totalWeightKg} kg added to SDG 12 impact."
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        .onFailure { err ->
                            isSuccess = false
                            statusMsg = err.message
                        }
                }
            )
        }
    }
}
