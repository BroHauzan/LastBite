package com.lastbite.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastbite.app.R
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.LocalReducedMotion
import com.lastbite.app.motion.MotionTokens
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.theme.LastBiteColors

fun drawableForImageKey(key: String): Int = when (key) {
    "food_croissant" -> R.drawable.food_croissant
    "food_chicken" -> R.drawable.food_chicken
    "food_teriyaki" -> R.drawable.food_teriyaki
    "food_salad" -> R.drawable.food_salad
    "food_pandan" -> R.drawable.food_pandan
    "food_latte" -> R.drawable.food_latte
    "hero_signup" -> R.drawable.hero_signup
    "hero_merchant" -> R.drawable.hero_merchant
    else -> R.drawable.food_croissant
}

@Composable
fun FluidPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = LastBiteColors.Olive,
    contentColor: Color = Color.White,
    height: Dp = 50.dp,
    shapeRadius: Dp = 14.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .fluidPress(interaction, pressedScale = 0.968f, enableHaptic = enabled)
            .clip(RoundedCornerShape(shapeRadius))
            .background(if (enabled) containerColor else LastBiteColors.Hairline)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (enabled) contentColor else LastBiteColors.Subtle,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        )
    }
}

@Composable
fun FluidOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = LastBiteColors.Hairline,
    contentColor: Color = LastBiteColors.Ink,
    height: Dp = 48.dp,
    shapeRadius: Dp = 14.dp,
    leading: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .fluidPress(interaction, pressedScale = 0.972f)
            .clip(RoundedCornerShape(shapeRadius))
            .background(LastBiteColors.CardWhite)
            .border(1.dp, borderColor, RoundedCornerShape(shapeRadius))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(color = contentColor)
        )
    }
}

@Composable
fun CircularBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LastBiteColors.Ink,
    bgColor: Color = LastBiteColors.InputFill,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(34.dp)
            .fluidPress(interaction, pressedScale = 0.9f)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Rounded.ChevronLeft,
            contentDescription = "Back",
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Clean Stitch-style mini map preview card with roads, park block, and green pin marker.
 */
@Composable
fun MiniMapPreviewCard(
    badgeText: String? = null,
    height: Dp = 84.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF3F5F1))
            .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFFDEE7D7),
                topLeft = Offset(w * 0.08f, h * 0.14f),
                size = Size(w * 0.28f, h * 0.56f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = Color(0xFFE6ECE1),
                topLeft = Offset(w * 0.62f, h * 0.22f),
                size = Size(w * 0.24f, h * 0.48f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawLine(Color.White, Offset(0f, h * 0.62f), Offset(w, h * 0.34f), strokeWidth = 10f)
            drawLine(Color.White, Offset(w * 0.38f, 0f), Offset(w * 0.48f, h), strokeWidth = 8f)
            drawLine(Color.White, Offset(w * 0.72f, 0f), Offset(w * 0.68f, h), strokeWidth = 6f)
        }

        // Green map pin centered
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(28.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(LastBiteColors.Olive)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        if (badgeText != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = LastBiteColors.Olive,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = LastBiteColors.Ink,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
fun SlidingSegmentedPill(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LastBiteColors.InputFill)
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / options.size
        val targetOffset = segmentWidth * selectedIndex
        val animatedOffset by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = if (reducedMotion) MotionTokens.reducedMotionFade(120)
            else MotionTokens.defaultSpring(response = 0.28f),
            label = "pillOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = animatedOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(1.5.dp, RoundedCornerShape(9.dp), ambientColor = Color.Black.copy(alpha = 0.06f))
                .clip(RoundedCornerShape(9.dp))
                .background(LastBiteColors.CardWhite)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val active = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (active) LastBiteColors.Ink else LastBiteColors.Muted,
                    animationSpec = MotionTokens.reducedMotionFade(140),
                    label = "pillText"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = textColor,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PricePair(
    rescuePriceIdr: Int,
    originalPriceIdr: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = formatIdrShort(rescuePriceIdr),
            style = MaterialTheme.typography.titleMedium.copy(
                color = LastBiteColors.Ink,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = formatIdrShort(originalPriceIdr),
            style = MaterialTheme.typography.labelSmall.copy(
                color = LastBiteColors.Subtle,
                textDecoration = TextDecoration.LineThrough
            )
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    bgColor: Color = LastBiteColors.SageTint,
    textColor: Color = LastBiteColors.OliveDark,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = textColor,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

private data class NavTab(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

/**
 * Exact Stitch Buyer Explore bottom nav:
 * - On Explore: clean pill with active olive green rounded capsule containing icon + label.
 * - On Map / Impact / Pass: crisp minimal icon + tiny label row matching Stitch screenshots.
 */
@Composable
fun BuyerBottomNavBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = remember {
        listOf(
            NavTab(Screen.BuyerExploreHome, "Explore", Icons.Rounded.Explore),
            NavTab(Screen.NearbyMapDiscovery, "Map", Icons.Rounded.Map),
            NavTab(Screen.QrPickupPass, "Pass", Icons.Rounded.QrCode2),
            NavTab(Screen.Sdgs12ImpactProfile, "Impact", Icons.Rounded.Eco),
        )
    }

    if (currentScreen == Screen.BuyerExploreHome) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(12.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f))
                    .clip(CircleShape)
                    .background(Color(0xF5FFFFFF))
                    .border(1.dp, LastBiteColors.Hairline, CircleShape)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentScreen == tab.screen
                    val interaction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .fluidPress(interaction, pressedScale = 0.92f)
                            .clip(CircleShape)
                            .background(if (selected) LastBiteColors.Olive else Color.Transparent)
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) { onNavigate(tab.screen) }
                            .padding(
                                horizontal = if (selected) 16.dp else 12.dp,
                                vertical = 9.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) Color.White else LastBiteColors.Subtle,
                            modifier = Modifier.size(19.dp)
                        )
                        if (selected) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(0.5.dp, LastBiteColors.Hairline)
                .navigationBarsPadding()
                .height(60.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentScreen == tab.screen
                val interaction = remember { MutableInteractionSource() }
                val tint = if (selected) LastBiteColors.Olive else LastBiteColors.Subtle
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .fluidPress(interaction, pressedScale = 0.92f)
                        .clickable(interactionSource = interaction, indication = null) {
                            onNavigate(tab.screen)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun VendorBottomNavBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        Triple("Products", Icons.Rounded.Inventory2, Screen.VendorProductDashboard),
        Triple("Orders", Icons.Rounded.ReceiptLong, Screen.QrPickupPass),
        Triple("Scan QR", Icons.Rounded.QrCodeScanner, Screen.VendorQrScanner),
        Triple("Store", Icons.Rounded.Storefront, Screen.AddSurplusProduct),
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(0.5.dp, LastBiteColors.Hairline)
            .navigationBarsPadding()
            .height(60.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, icon, target) ->
            val selected = currentScreen == target
            val tint = if (selected) LastBiteColors.Olive else LastBiteColors.Subtle
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onNavigate(target) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(2.dp))
                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = tint))
            }
        }
    }
}
