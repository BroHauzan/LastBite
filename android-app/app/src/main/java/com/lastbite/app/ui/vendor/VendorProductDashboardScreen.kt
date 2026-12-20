package com.lastbite.app.ui.vendor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.drawableForImageKey

/**
 * Pixel-faithful Vendor Product Dashboard matching Stitch screenshot.
 */
@Composable
fun VendorProductDashboardScreen(state: AppState) {
    val vendor = state.vendors.find { it.id == "v_roti_cen" } ?: state.vendors.firstOrNull()
    val pendingPickups = state.orders.count { it.status == "pending_pickup" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 52.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(vendor?.name ?: "Roti Cen Bakery", style = MaterialTheme.typography.headlineMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(LastBiteColors.Olive))
                        Text("Open", style = MaterialTheme.typography.labelSmall.copy(color = LastBiteColors.Muted))
                    }
                }
                Row(
                    modifier = Modifier
                        .padding(end = 66.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LastBiteColors.InputFill)
                        .clickable { state.navigateTo(Screen.VendorQrScanner) }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = LastBiteColors.Ink, modifier = Modifier.size(15.dp))
                    Text("Scan QR", style = MaterialTheme.typography.labelMedium.copy(color = LastBiteColors.Ink))
                }
            }
        }

        // Solid Olive Monthly Impact Card matching Stitch
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(LastBiteColors.Olive)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "MONTHLY IMPACT",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.8f))
                        )
                        Text(
                            "${vendor?.monthlyImpactKg ?: 18.5} kg Food Rescued",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Eco, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.18f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                        Text("${state.products.size} Active Items", style = MaterialTheme.typography.labelMedium.copy(color = Color.White))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                        Text("$pendingPickups Pending Pickups", style = MaterialTheme.typography.labelMedium.copy(color = Color.White))
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Today's Surplus", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(LastBiteColors.Olive)
                        .clickable { state.navigateTo(Screen.AddSurplusProduct) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Add Product", style = MaterialTheme.typography.labelMedium.copy(color = Color.White))
                }
            }
        }

        itemsIndexed(state.products, key = { _, p -> p.id }) { idx, product ->
            var displayStock by remember(product.stock) { mutableIntStateOf(product.stock) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredReveal(idx)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(16.dp))
                    .padding(10.dp),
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${formatIdrShort(product.rescuePriceIdr)} · Pickup ${product.pickupStart}–${product.pickupEnd}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Remove,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp).clickable { if (displayStock > 0) displayStock-- }
                        )
                        Text("$displayStock", style = MaterialTheme.typography.labelMedium.copy(color = LastBiteColors.Ink, fontWeight = FontWeight.Bold))
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp).clickable { displayStock++ }
                        )
                    }
                }
                Switch(
                    checked = product.active,
                    onCheckedChange = { state.toggleProductActive(product.id) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = LastBiteColors.Olive,
                        uncheckedTrackColor = LastBiteColors.Hairline
                    )
                )
            }
        }
    }
}
