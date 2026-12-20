package com.lastbite.app.ui.buyer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastbite.app.R
import com.lastbite.app.core.AppState
import com.lastbite.app.core.ProductWithDistance
import com.lastbite.app.core.Screen
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.PricePair
import com.lastbite.app.ui.components.drawableForImageKey

/**
 * Pixel-faithful Buyer Explore screen matching Stitch `Buyer - Explore (Home Discovery)`:
 * - Clean white background with Lumajang location header & Search/Filter circular buttons
 * - 4 soft sage square category tiles (Bakery, Meals, Drinks, Produce)
 * - Olive gradient impact banner with circular plated bowl clipped on the right
 * - 2-COLUMN GRID with centered CIRCULAR food photos, price pair on top, compact olive '+' bottom-right
 */
@Composable
fun BuyerExploreHomeScreen(state: AppState) {
    val categories = remember {
        listOf(
            Triple("bakery", "Bakery", Icons.Rounded.BakeryDining),
            Triple("meals", "Meals", Icons.Rounded.LunchDining),
            Triple("drinks", "Drinks", Icons.Rounded.LocalCafe),
            Triple("produce", "Produce", Icons.Rounded.Eco),
        )
    }
    val productRows = remember(state.products) { state.products.chunked(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp, start = 18.dp, end = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(LastBiteColors.SageTile),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = LastBiteColors.Olive,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text("Lumajang", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Within ${state.radiusKm.toInt()} km",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Row(
                    modifier = Modifier.padding(end = 68.dp), // room for discreet demo pill
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeaderIconCircle(Icons.Rounded.Search) {
                        state.navigateTo(Screen.NearbyMapDiscovery)
                    }
                    HeaderIconCircle(Icons.Rounded.Tune) {
                        state.selectedCategory = "all"
                        state.refreshProducts()
                    }
                }
            }
        }

        // 4 Clean Square Category Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                categories.forEach { (key, label, icon) ->
                    val selected = state.selectedCategory == key
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fluidPress(interaction, pressedScale = 0.93f, enableHaptic = true)
                            .clickable(interactionSource = interaction, indication = null) {
                                state.selectedCategory = if (selected) "all" else key
                                state.refreshProducts()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.05f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) LastBiteColors.Olive else LastBiteColors.SageTile),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) Color.White else LastBiteColors.Olive,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (selected) LastBiteColors.OliveDark else LastBiteColors.Ink,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        // Compact Olive Impact Banner with Circular Plate on Right
        item {
            val kg = state.impact?.totalFoodRescuedKg ?: 2.4
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(LastBiteColors.OliveDark, LastBiteColors.OliveBright)
                        )
                    )
                    .clickable { state.navigateTo(Screen.Sdgs12ImpactProfile) }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 18.dp, end = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "$kg kg",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Food Rescued",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "${state.products.size} closing deals within ${state.radiusKm.toInt()} km",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.hero_welcome),
                    contentDescription = "Rescued meal bowl",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = 18.dp)
                        .size(100.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                )
            }
        }

        // Section header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Closing Soon", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "See All",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = LastBiteColors.Olive,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.clickable { state.navigateTo(Screen.NearbyMapDiscovery) }
                )
            }
        }

        // 2-Column Grid of Minimal Circular-Photo Cards
        items(productRows.size) { rowIndex ->
            val pair = productRows[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEachIndexed { colIndex, product ->
                    ExploreGridCard(
                        product = product,
                        onClick = {
                            state.selectedProduct = product
                            state.navigateTo(Screen.BuyerFoodDetail)
                        },
                        onQuickAdd = {
                            state.addToBasket(product.id)
                            state.toastMessage = "Added ${product.name}"
                        },
                        modifier = Modifier
                            .weight(1f)
                            .staggeredReveal(rowIndex * 2 + colIndex)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HeaderIconCircle(icon: ImageVector, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(34.dp)
            .fluidPress(interaction, pressedScale = 0.9f)
            .clip(CircleShape)
            .background(LastBiteColors.InputFill)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = LastBiteColors.Ink, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ExploreGridCard(
    product: ProductWithDistance,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fluidPress(interaction, pressedScale = 0.968f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(18.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            PricePair(product.rescuePriceIdr, product.originalPriceIdr)
        }

        // Centered CIRCULAR food photo matching Stitch exactly!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(drawableForImageKey(product.imageKey)),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "By ${product.pickupEnd}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = LastBiteColors.Ink,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "${product.distanceKm} km away",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            val addInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .fluidPress(addInteraction, pressedScale = 0.86f, enableHaptic = true)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LastBiteColors.Olive)
                    .clickable(interactionSource = addInteraction, indication = null, onClick = onQuickAdd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Add",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
