package com.lastbite.app.ui.buyer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.CircularBackButton
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.MiniMapPreviewCard
import com.lastbite.app.ui.components.drawableForImageKey

/**
 * Pixel-faithful Buyer Food Detail matching Stitch `Buyer - Food Detail (Editorial)`:
 * - Inset rounded-corner hero photo (NOT full-bleed)
 * - Clean white canvas with inline metadata columns (no heavy gray boxes)
 * - Mini map preview card with Directions pill
 * - Bottom bar: inline `− 1 +` pill stepper + solid olive `Reserve & Get QR Pass`
 */
@Composable
fun BuyerFoodDetailScreen(state: AppState) {
    val product = state.selectedProduct ?: state.products.firstOrNull() ?: return
    var qty by remember { mutableIntStateOf(1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Inset rounded hero image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(drawableForImageKey(product.imageKey)),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                CircularBackButton(
                    onClick = { state.navigateBack() },
                    bgColor = Color.White.copy(alpha = 0.88f),
                    tint = LastBiteColors.Ink,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(product.vendorName, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${product.stock} portions left",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = LastBiteColors.Ink,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Text(product.name, style = MaterialTheme.typography.headlineLarge)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    formatIdrShort(product.rescuePriceIdr),
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp)
                )
                Text(
                    formatIdrShort(product.originalPriceIdr),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = LastBiteColors.Subtle,
                        textDecoration = TextDecoration.LineThrough
                    )
                )
                Text(
                    "Save ${product.discountPercent}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = LastBiteColors.Olive,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyLarge.copy(color = LastBiteColors.Muted)
            )

            HorizontalDivider(color = LastBiteColors.Hairline)

            // Minimal 3-column inline text row matching Stitch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailInlineStat("Pickup By", product.pickupEnd)
                DetailInlineStat("Distance", "${product.distanceKm} km")
                DetailInlineStat("SDG 12 Saved", "+${product.weightKg} kg", LastBiteColors.Olive)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = LastBiteColors.Olive, modifier = Modifier.size(15.dp))
                Text(
                    "${product.vendorAddress} — Pay cash at counter",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            MiniMapPreviewCard(
                badgeText = "Directions",
                height = 90.dp,
                onClick = { state.navigateTo(Screen.NearbyMapDiscovery) }
            )
        }

        // Fixed clean white bottom action bar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .border(0.5.dp, LastBiteColors.Hairline)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(LastBiteColors.InputFill)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val minusInteraction = remember { MutableInteractionSource() }
                Icon(
                    Icons.Rounded.Remove,
                    contentDescription = "Decrease",
                    tint = LastBiteColors.Ink,
                    modifier = Modifier
                        .size(20.dp)
                        .fluidPress(minusInteraction, 0.85f)
                        .clickable(interactionSource = minusInteraction, indication = null) {
                            if (qty > 1) qty--
                        }
                )
                Text("$qty", style = MaterialTheme.typography.titleMedium)
                val plusInteraction = remember { MutableInteractionSource() }
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Increase",
                    tint = LastBiteColors.Ink,
                    modifier = Modifier
                        .size(20.dp)
                        .fluidPress(plusInteraction, 0.85f)
                        .clickable(interactionSource = plusInteraction, indication = null) {
                            if (qty < product.stock) qty++
                        }
                )
            }

            FluidPrimaryButton(
                text = "Reserve & Get QR Pass",
                onClick = {
                    repeat(qty) { state.addToBasket(product.id) }
                    state.navigateTo(Screen.BuyerReservationSummary)
                },
                shapeRadius = 24.dp,
                height = 48.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DetailInlineStat(
    label: String,
    value: String,
    valueColor: Color = LastBiteColors.Ink,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = valueColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
