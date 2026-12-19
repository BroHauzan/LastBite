package com.lastbite.app.ui.buyer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.lastbite.app.ui.components.PricePair
import com.lastbite.app.ui.components.StatusPill
import com.lastbite.app.ui.components.drawableForImageKey

@Composable
fun BuyerFoodDetailScreen(state: AppState) {
    val product = state.selectedProduct ?: state.products.firstOrNull() ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 110.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                Image(
                    painter = painterResource(drawableForImageKey(product.imageKey)),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.42f))
                        .clickable { state.navigateTo(Screen.BuyerExploreHome) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(LastBiteColors.CardWhite)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredReveal(0),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.vendorName,
                        style = MaterialTheme.typography.labelLarge.copy(color = LastBiteColors.Primary)
                    )
                    StatusPill(
                        text = "${product.stock} portions left",
                        bgColor = LastBiteColors.AmberSoft,
                        textColor = LastBiteColors.AmberBadge
                    )
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.staggeredReveal(1)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.staggeredReveal(2)
                ) {
                    PricePair(product.rescuePriceIdr, product.originalPriceIdr)
                    StatusPill(
                        text = "Save ${product.discountPercent}%",
                        bgColor = LastBiteColors.SageTint,
                        textColor = LastBiteColors.PrimaryPressed
                    )
                }

                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyLarge.copy(color = LastBiteColors.Muted),
                    modifier = Modifier.staggeredReveal(3)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredReveal(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailMetricCard(
                        icon = Icons.Rounded.Schedule,
                        label = "Pickup By",
                        value = product.pickupEnd,
                        modifier = Modifier.weight(1f)
                    )
                    DetailMetricCard(
                        icon = Icons.Rounded.LocationOn,
                        label = "Distance",
                        value = "${product.distanceKm} km",
                        modifier = Modifier.weight(1f)
                    )
                    DetailMetricCard(
                        icon = Icons.Rounded.Eco,
                        label = "SDG 12",
                        value = "+${product.weightKg} kg",
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LastBiteColors.SageSoft)
                        .border(1.dp, LastBiteColors.SageBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = product.vendorAddress,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "Pay cash at counter when showing your QR Pickup Pass.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Fixed translucent bottom CTA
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
                text = "Reserve Now — ${formatIdrShort(product.rescuePriceIdr)}",
                onClick = {
                    state.addToBasket(product.id)
                    state.navigateTo(Screen.BuyerReservationSummary)
                }
            )
        }
    }
}

@Composable
private fun DetailMetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(LastBiteColors.InputFill)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = LastBiteColors.Primary, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}
