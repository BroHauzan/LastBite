package com.lastbite.app.ui.buyer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.ProductWithDistance
import com.lastbite.app.core.Screen
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.PricePair
import com.lastbite.app.ui.components.StatusPill
import com.lastbite.app.ui.components.drawableForImageKey

@Composable
fun BuyerExploreHomeScreen(state: AppState) {
    val categories = remember {
        listOf(
            "all" to "All",
            "bakery" to "Bakery",
            "meals" to "Meals",
            "drinks" to "Drinks",
            "produce" to "Produce"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = LastBiteColors.Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Lumajang",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Text(
                                text = "Within ${state.radiusKm.toInt()} km · ${state.products.size} closing deals",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        val basketCount = state.basketCount()
                        val basketInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .padding(end = 74.dp) // room for demo switcher pill
                                .fluidPress(basketInteraction, pressedScale = 0.92f)
                                .clip(CircleShape)
                                .background(LastBiteColors.CardWhite)
                                .border(1.dp, LastBiteColors.Hairline, CircleShape)
                                .clickable(
                                    interactionSource = basketInteraction,
                                    indication = null
                                ) { state.navigateTo(Screen.BuyerReservationSummary) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ShoppingBag,
                                    contentDescription = "Basket",
                                    tint = LastBiteColors.Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "$basketCount",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    // Search bar
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = {
                            state.searchQuery = it
                            state.refreshProducts()
                        },
                        placeholder = { Text("Search bakery, meals, coffee...") },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = LastBiteColors.Subtle
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = LastBiteColors.CardWhite,
                            unfocusedContainerColor = LastBiteColors.CardWhite,
                            focusedBorderColor = LastBiteColors.Primary,
                            unfocusedBorderColor = LastBiteColors.Hairline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { (key, label) ->
                            val selected = state.selectedCategory == key
                            val chipInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .fluidPress(chipInteraction, pressedScale = 0.94f, enableHaptic = true)
                                    .clip(CircleShape)
                                    .background(if (selected) LastBiteColors.Primary else LastBiteColors.CardWhite)
                                    .border(
                                        1.dp,
                                        if (selected) LastBiteColors.Primary else LastBiteColors.Hairline,
                                        CircleShape
                                    )
                                    .clickable(
                                        interactionSource = chipInteraction,
                                        indication = null
                                    ) {
                                        state.selectedCategory = key
                                        state.refreshProducts()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) Color.White else LastBiteColors.Ink
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // SDG 12 Impact Highlight Banner
            item {
                val impactKg = state.impact?.totalFoodRescuedKg ?: 4.25
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(LastBiteColors.PrimaryPressed, LastBiteColors.PrimaryBright)
                            )
                        )
                        .clickable { state.navigateTo(Screen.Sdgs12ImpactProfile) }
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "SDG 12 IMPACT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        )
                        Text(
                            text = "$impactKg kg Food Rescued",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${state.products.size} closing deals within ${state.radiusKm.toInt()} km",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Closing Soon",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Map View",
                        style = MaterialTheme.typography.labelLarge.copy(color = LastBiteColors.Primary),
                        modifier = Modifier.clickable { state.navigateTo(Screen.NearbyMapDiscovery) }
                    )
                }
            }

            if (state.products.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No surplus deals match your filter right now.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                itemsIndexed(state.products, key = { _, p -> p.id }) { index, product ->
                    SurplusDealCard(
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
                            .padding(horizontal = 20.dp)
                            .staggeredReveal(index)
                    )
                }
            }
        }
    }
}

@Composable
private fun SurplusDealCard(
    product: ProductWithDistance,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fluidPress(interaction, pressedScale = 0.975f)
            .clip(RoundedCornerShape(22.dp))
            .background(LastBiteColors.CardWhite)
            .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
        ) {
            Image(
                painter = painterResource(id = drawableForImageKey(product.imageKey)),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusPill(
                    text = "-${product.discountPercent}%",
                    bgColor = LastBiteColors.FlashCoral,
                    textColor = Color.White
                )
                StatusPill(
                    text = "${product.stock} left · ${product.minutesLeft}m",
                    bgColor = Color(0xCC181D13),
                    textColor = Color.White
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.vendorName,
                        style = MaterialTheme.typography.labelMedium.copy(color = LastBiteColors.Primary)
                    )
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                val addInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .fluidPress(addInteraction, pressedScale = 0.88f, enableHaptic = true)
                        .clip(CircleShape)
                        .background(LastBiteColors.SageTint)
                        .clickable(
                            interactionSource = addInteraction,
                            indication = null,
                            onClick = onQuickAdd
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Add to basket",
                        tint = LastBiteColors.PrimaryPressed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PricePair(product.rescuePriceIdr, product.originalPriceIdr)
                Text(
                    text = "By ${product.pickupEnd} · ${product.distanceKm} km",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
