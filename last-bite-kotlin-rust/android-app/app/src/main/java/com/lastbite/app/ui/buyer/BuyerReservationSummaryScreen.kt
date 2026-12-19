package com.lastbite.app.ui.buyer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill
import com.lastbite.app.ui.components.drawableForImageKey

@Composable
fun BuyerReservationSummaryScreen(state: AppState) {
    val basketProducts = state.basket.entries.mapNotNull { (id, qty) ->
        state.products.find { it.id == id }?.let { it to qty }
    }
    val totalIdr = basketProducts.sumOf { (p, q) -> p.rescuePriceIdr * q }
    val totalWeightKg = basketProducts.sumOf { (p, q) -> p.weightKg * q }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(LastBiteColors.CardWhite)
                        .border(1.dp, LastBiteColors.Hairline, CircleShape)
                        .clickable { state.navigateTo(Screen.BuyerExploreHome) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", modifier = Modifier.size(16.dp))
                }
                Text("Your Basket", style = MaterialTheme.typography.headlineMedium)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (basketProducts.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Your basket is empty", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Pick a closing-time surplus box to generate your QR pass.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(basketProducts, key = { (p, _) -> p.id }) { (product, qty) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, style = MaterialTheme.typography.titleMedium)
                                Text(product.vendorName, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatIdrShort(product.rescuePriceIdr),
                                    style = MaterialTheme.typography.labelLarge.copy(color = LastBiteColors.Primary)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StepperBtn(icon = Icons.Rounded.Remove) { state.decrementBasket(product.id) }
                                Text("$qty", style = MaterialTheme.typography.titleMedium)
                                StepperBtn(icon = Icons.Rounded.Add) { state.addToBasket(product.id) }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(LastBiteColors.CardWhite)
                                .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(20.dp))
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Payment Method", style = MaterialTheme.typography.bodyMedium)
                                Text("Cash on Pickup", style = MaterialTheme.typography.labelLarge)
                            }
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Pickup Window", style = MaterialTheme.typography.bodyMedium)
                                StatusPill(text = "Before 21:30 · 42m left", bgColor = LastBiteColors.AmberSoft, textColor = LastBiteColors.AmberBadge)
                            }
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Food Waste Saved", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "+${"%.2f".format(totalWeightKg)} kg",
                                    style = MaterialTheme.typography.labelLarge.copy(color = LastBiteColors.Primary)
                                )
                            }
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Text("Total Due at Store", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    formatIdrShort(totalIdr),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = LastBiteColors.Primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    errorMsg?.let { msg ->
                        item {
                            Text(
                                msg,
                                style = MaterialTheme.typography.bodyMedium.copy(color = LastBiteColors.RejectRed)
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(LastBiteColors.TranslucentGlass)
                .border(1.dp, LastBiteColors.TranslucentHighlight)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            FluidPrimaryButton(
                text = if (basketProducts.isEmpty()) "Explore Deals"
                else "Generate QR Pass — ${formatIdrShort(totalIdr)}",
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

@Composable
private fun StepperBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(32.dp)
            .fluidPress(interaction, pressedScale = 0.86f, enableHaptic = true)
            .clip(CircleShape)
            .background(LastBiteColors.SageTint)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = LastBiteColors.PrimaryPressed, modifier = Modifier.size(16.dp))
    }
}
