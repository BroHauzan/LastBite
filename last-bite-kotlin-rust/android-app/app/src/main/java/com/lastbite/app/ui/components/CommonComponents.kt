package com.lastbite.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.QrCode2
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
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

/**
 * Primary action button with instant pointer-down scale feedback & haptic harmony.
 */
@Composable
fun FluidPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = LastBiteColors.Primary,
    contentColor: Color = Color.White,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .fluidPress(interaction, pressedScale = 0.965f, enableHaptic = enabled)
            .clip(RoundedCornerShape(16.dp))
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
                fontWeight = FontWeight.SemiBold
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
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .fluidPress(interaction, pressedScale = 0.97f)
            .clip(RoundedCornerShape(16.dp))
            .background(LastBiteColors.CardWhite)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(color = contentColor)
        )
    }
}

/**
 * Sliding segmented pill (Apple iOS style) using critically damped spring offset.
 */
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
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(LastBiteColors.InputFill)
            .padding(4.dp)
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
                .shadow(2.dp, RoundedCornerShape(10.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(10.dp))
                .background(LastBiteColors.CardWhite)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val active = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (active) LastBiteColors.Ink else LastBiteColors.Muted,
                    animationSpec = MotionTokens.reducedMotionFade(150),
                    label = "pillText"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = textColor,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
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
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = formatIdrShort(rescuePriceIdr),
            style = MaterialTheme.typography.titleLarge.copy(
                color = LastBiteColors.Primary,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = formatIdrShort(originalPriceIdr),
            style = MaterialTheme.typography.bodyMedium.copy(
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
    textColor: Color = LastBiteColors.PrimaryPressed,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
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
 * Translucent floating bottom navigation chrome (Apple Principle §12: Materials & Depth).
 * Bright top edge highlight simulates light catching the frosted layer while content scrolls underneath.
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(16.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f))
                .clip(CircleShape)
                .background(LastBiteColors.TranslucentGlass)
                .border(1.dp, LastBiteColors.TranslucentHighlight, CircleShape)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentScreen == tab.screen
                val interaction = remember { MutableInteractionSource() }
                val tint by animateColorAsState(
                    targetValue = if (selected) LastBiteColors.Primary else LastBiteColors.Subtle,
                    animationSpec = MotionTokens.reducedMotionFade(150),
                    label = "navTint"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .fluidPress(interaction, pressedScale = 0.92f)
                        .clickable(
                            interactionSource = interaction,
                            indication = null
                        ) { onNavigate(tab.screen) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tint,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}
