package com.lastbite.app.ui.vendor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill
import com.lastbite.app.ui.components.drawableForImageKey

@Composable
fun VendorProductDashboardScreen(state: AppState) {
    val vendor = state.vendors.find { it.id == "v_roti_cen" } ?: state.vendors.firstOrNull()
    val pendingPickups = state.orders.count { it.status == "pending_pickup" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 56.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = vendor?.name ?: "Roti Cen Bakery",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(text = "Open")
                        Text(
                            text = "Until ${vendor?.openUntil ?: "21:30"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VendorKpiCard(
                    value = "${vendor?.monthlyImpactKg ?: 18.5} kg",
                    label = "Monthly Impact",
                    modifier = Modifier.weight(1f)
                )
                VendorKpiCard(
                    value = "${state.products.size}",
                    label = "Active Items",
                    modifier = Modifier.weight(1f)
                )
                VendorKpiCard(
                    value = "$pendingPickups",
                    label = "Pending QR",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LastBiteColors.OliveHeader)
                        .clickable { state.navigateTo(Screen.VendorQrScanner) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Scan QR", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LastBiteColors.SageTint)
                        .border(1.dp, LastBiteColors.SageBorder, RoundedCornerShape(14.dp))
                        .clickable { state.navigateTo(Screen.AddSurplusProduct) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = LastBiteColors.PrimaryPressed, modifier = Modifier.size(18.dp))
                        Text("Add Product", style = MaterialTheme.typography.labelLarge.copy(color = LastBiteColors.PrimaryPressed))
                    }
                }
            }
        }

        item {
            Text("Today's Surplus", style = MaterialTheme.typography.headlineMedium)
        }

        itemsIndexed(state.products, key = { _, p -> p.id }) { index, product ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredReveal(index)
                    .clip(RoundedCornerShape(18.dp))
                    .background(LastBiteColors.CardWhite)
                    .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(drawableForImageKey(product.imageKey)),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${formatIdrShort(product.rescuePriceIdr)} · ${product.pickupStart}–${product.pickupEnd}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${product.stock} portions remaining",
                        style = MaterialTheme.typography.labelSmall.copy(color = LastBiteColors.Primary)
                    )
                }
                Switch(
                    checked = product.active,
                    onCheckedChange = { state.toggleProductActive(product.id) },
                    colors = SwitchDefaults.colors(checkedTrackColor = LastBiteColors.Primary)
                )
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            FluidPrimaryButton(
                text = "Publish New Surplus Item",
                onClick = { state.navigateTo(Screen.AddSurplusProduct) }
            )
        }
    }
}

@Composable
private fun VendorKpiCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(LastBiteColors.CardWhite)
            .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                color = LastBiteColors.PrimaryPressed,
                fontWeight = FontWeight.Bold
            )
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
