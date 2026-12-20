package com.lastbite.app.ui.buyer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.CircularBackButton
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.drawableForImageKey

/**
 * Pixel-faithful Buyer Reservation Summary matching Stitch `Your Basket`.
 */
@Composable
fun BuyerReservationSummaryScreen(state: AppState) {
    val basketProducts = state.basket.entries.mapNotNull { (id, qty) ->
        state.products.find { it.id == id }?.let { it to qty }
    }
    val totalIdr = basketProducts.sumOf { (p, q) -> p.rescuePriceIdr * q }
    val totalWeightKg = basketProducts.sumOf { (p, q) -> p.weightKg * q }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularBackButton(onClick = { state.navigateBack() })
                Text("Your Basket", style = MaterialTheme.typography.headlineMedium)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(LastBiteColors.InputFill)
                    .clickable { state.basket.clear() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear", tint = LastBiteColors.Muted, modifier = Modifier.size(18.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (basketProducts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Your basket is empty", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                items(basketProducts, key = { (p, _) -> p.id }) { (product, qty) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                .size(54.dp)
                                .clip(CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, style = MaterialTheme.typography.titleMedium)
                            Text(product.vendorName, style = MaterialTheme.typography.labelSmall)
                            Text(formatIdrShort(product.rescuePriceIdr), style = MaterialTheme.typography.labelLarge)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(LastBiteColors.SageTile)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Remove,
                                contentDescription = "Less",
                                tint = LastBiteColors.OliveDark,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { state.decrementBasket(product.id) }
                            )
                            Text("$qty", style = MaterialTheme.typography.labelLarge)
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "More",
                                tint = LastBiteColors.OliveDark,
                                modifier = Modifier
                                    .size(15.dp)
                                    .clickable { state.addToBasket(product.id) }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = LastBiteColors.Olive, modifier = Modifier.size(16.dp))
                            Text("Pickup before 21:30", style = MaterialTheme.typography.labelLarge)
                        }
                        Text("42m left", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Bottom anchored summary matching Stitch
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HorizontalDivider(color = LastBiteColors.Hairline)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Payment Method", style = MaterialTheme.typography.bodyMedium)
                Text("Cash on Pickup", style = MaterialTheme.typography.labelLarge)
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Food Waste Saved", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "+${"%.2f".format(totalWeightKg)} kg",
                    style = MaterialTheme.typography.labelLarge.copy(color = LastBiteColors.Olive)
                )
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Total Due at Store", style = MaterialTheme.typography.titleMedium)
                Text(
                    formatIdrShort(totalIdr),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            errorMsg?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = LastBiteColors.RejectRed))
            }
            FluidPrimaryButton(
                text = if (basketProducts.isEmpty()) "Explore Deals"
                else "Generate QR Pass — ${formatIdrShort(totalIdr)}",
                shapeRadius = 24.dp,
                onClick = {
                    if (basketProducts.isEmpty()) {
                        state.navigateTo(Screen.BuyerExploreHome)
                    } else {
                        state.confirmReservation()
                            .onSuccess { state.navigateTo(Screen.QrPickupPass) }
                            .onFailure { errorMsg = it.message }
                    }
                }
            )
        }
    }
}
