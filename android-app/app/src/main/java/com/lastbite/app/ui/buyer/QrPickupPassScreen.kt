package com.lastbite.app.ui.buyer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.CircularBackButton
import com.lastbite.app.ui.components.QrCodeCanvas

/**
 * Pixel-faithful QR Pickup Pass matching Stitch screenshot:
 * Clean pure white ticket with top bar (back / Pickup Pass / Directions),
 * large centered QR code directly on white, bold order ID below, and bottom line-item summary.
 */
@Composable
fun QrPickupPassScreen(state: AppState) {
    val order = state.activeOrder ?: state.orders.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 78.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularBackButton(onClick = { state.navigateBack() })
                Text("Pickup Pass", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Directions",
                    style = MaterialTheme.typography.labelLarge.copy(color = LastBiteColors.Olive),
                    modifier = Modifier.clickable { state.navigateTo(Screen.NearbyMapDiscovery) }
                )
            }

            if (order != null) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "${order.vendorName} · ${order.vendorAddress}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Pickup before ${order.pickupDeadline} (${order.minutesLeft}m left)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QrCodeCanvas(payload = order.qrPayload, size = 210.dp)
                    Text(
                        text = order.id,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        if (order != null) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(color = LastBiteColors.Hairline)
                order.items.forEach { item ->
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("${item.quantity}x ${item.productName}", style = MaterialTheme.typography.bodyMedium)
                        Text(formatIdrShort(item.unitPriceIdr * item.quantity), style = MaterialTheme.typography.labelLarge)
                    }
                }
                HorizontalDivider(color = LastBiteColors.Hairline)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Pay Cash at Counter", style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatIdrShort(order.totalIdr),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Eco, contentDescription = null, tint = LastBiteColors.Olive, modifier = Modifier.size(14.dp))
                    Text(
                        "+${order.totalWeightKg} kg food waste saved upon pickup",
                        style = MaterialTheme.typography.labelSmall.copy(color = LastBiteColors.Muted)
                    )
                }
            }
        }
    }
}
