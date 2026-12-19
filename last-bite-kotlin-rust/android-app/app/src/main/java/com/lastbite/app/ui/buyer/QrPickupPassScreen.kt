package com.lastbite.app.ui.buyer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidOutlineButton
import com.lastbite.app.ui.components.QrCodeCanvas
import com.lastbite.app.ui.components.StatusPill

@Composable
fun QrPickupPassScreen(state: AppState) {
    val order = state.activeOrder ?: state.orders.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pickup Pass", style = MaterialTheme.typography.headlineLarge)
            if (order != null) {
                StatusPill(
                    text = if (order.status == "completed") "Picked Up" else "Cash on Pickup",
                    bgColor = if (order.status == "completed") LastBiteColors.SageTint else LastBiteColors.AmberSoft,
                    textColor = if (order.status == "completed") LastBiteColors.PrimaryPressed else LastBiteColors.AmberBadge
                )
            }
        }

        if (order == null) {
            Text("No active pickup pass yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredReveal(0)
                    .shadow(12.dp, RoundedCornerShape(26.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                    .clip(RoundedCornerShape(26.dp))
                    .background(LastBiteColors.CardWhite)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = order.vendorName,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "${order.vendorAddress} · Before ${order.pickupDeadline}",
                    style = MaterialTheme.typography.bodyMedium
                )

                QrCodeCanvas(
                    payload = order.qrPayload,
                    size = 216.dp,
                    modifier = Modifier.border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(18.dp))
                )

                Text(
                    text = order.id,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = LastBiteColors.Primary,
                        fontWeight = FontWeight.Bold
                    )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LastBiteColors.InputFill)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    order.items.forEach { item ->
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("${item.quantity}x ${item.productName}", style = MaterialTheme.typography.bodyMedium)
                            Text(formatIdrShort(item.unitPriceIdr * item.quantity), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Pay Cash at Counter", style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatIdrShort(order.totalIdr),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = LastBiteColors.Primary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                StatusPill(
                    text = "+${order.totalWeightKg} kg food waste saved upon pickup",
                    bgColor = LastBiteColors.SageTint,
                    textColor = LastBiteColors.PrimaryPressed
                )
            }

            FluidOutlineButton(
                text = "Test Scan in Vendor Mode",
                onClick = { state.navigateTo(Screen.VendorQrScanner) }
            )
        }
    }
}
