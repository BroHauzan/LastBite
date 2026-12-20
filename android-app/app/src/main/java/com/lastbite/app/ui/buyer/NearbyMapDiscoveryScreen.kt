package com.lastbite.app.ui.buyer

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.MotionTokens
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.PricePair
import com.lastbite.app.ui.components.drawableForImageKey
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Pixel-faithful Nearby Map Discovery matching Stitch screenshot:
 * Light warm-gray Lumajang street grid, olive speech-bubble price markers,
 * top floating pill search bar, and compact white preview card with `View` button.
 * Retains Apple momentum-projection & rubber-banding physics on the preview card!
 */
@Composable
fun NearbyMapDiscoveryScreen(state: AppState) {
    val scope = rememberCoroutineScope()
    val products = state.products
    var activeIndex by remember { mutableIntStateOf(0) }
    val activeProduct = products.getOrNull(activeIndex.coerceIn(0, (products.size - 1).coerceAtLeast(0)))

    val sheetOffsetY = remember { Animatable(0f) }
    val velocityTracker = remember { VelocityTracker() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F1))
    ) {
        // Minimal Lumajang street grid matching Stitch map aesthetic
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Grid streets
            for (i in 1..4) {
                drawLine(Color.White, Offset(w * (i * 0.2f), 0f), Offset(w * (i * 0.2f), h), strokeWidth = 14f)
            }
            for (j in 1..6) {
                drawLine(Color.White, Offset(0f, h * (j * 0.14f)), Offset(w, h * (j * 0.14f)), strokeWidth = 14f)
            }
            // Diagonal main road Jl. PB Sudirman
            drawLine(Color.White, Offset(0f, h * 0.56f), Offset(w, h * 0.36f), strokeWidth = 24f)

            // Alun-Alun green park blocks
            drawRoundRect(
                color = Color(0xFFDEE7D7),
                topLeft = Offset(w * 0.18f, h * 0.26f),
                size = Size(w * 0.25f, h * 0.13f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color(0xFFE7EDE2),
                topLeft = Offset(w * 0.62f, h * 0.18f),
                size = Size(w * 0.22f, h * 0.10f),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // User location dot
            drawCircle(Color.White, radius = 14f, center = Offset(w * 0.34f, h * 0.38f))
            drawCircle(LastBiteColors.Olive, radius = 8f, center = Offset(w * 0.34f, h * 0.38f))
        }

        // Minimal street labels
        Text(
            "LUMAJANG",
            style = MaterialTheme.typography.labelSmall.copy(color = LastBiteColors.Muted, fontWeight = FontWeight.Bold),
            modifier = Modifier.offset(x = 160.dp, y = 110.dp)
        )
        Text(
            "Alun-Alun",
            style = MaterialTheme.typography.labelSmall.copy(color = LastBiteColors.OliveDark),
            modifier = Modifier.offset(x = 92.dp, y = 265.dp)
        )

        // Compact olive price markers
        val pinOffsets = remember {
            listOf(0.56f to 0.40f, 0.22f to 0.22f, 0.72f to 0.34f, 0.68f to 0.50f, 0.32f to 0.52f)
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxW = maxWidth
            val maxH = maxHeight
            products.take(5).forEachIndexed { idx, p ->
                val (fx, fy) = pinOffsets[idx % pinOffsets.size]
                val selected = idx == activeIndex
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .offset(x = maxW * fx - 22.dp, y = maxH * fy - 14.dp)
                        .fluidPress(interaction, pressedScale = 0.88f, enableHaptic = true)
                        .shadow(if (selected) 8.dp else 4.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) LastBiteColors.Olive else LastBiteColors.OliveDark)
                        .border(if (selected) 2.dp else 0.dp, Color.White, RoundedCornerShape(10.dp))
                        .clickable(interactionSource = interaction, indication = null) {
                            activeIndex = idx
                            scope.launch { sheetOffsetY.animateTo(0f, MotionTokens.defaultSpring(0.3f)) }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        formatIdrShort(p.rescuePriceIdr),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Top floating location pill
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, end = 92.dp, top = 8.dp)
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = LastBiteColors.Olive, modifier = Modifier.size(16.dp))
                Text(
                    "Within ${state.radiusKm.toInt()} km · Lumajang",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Icon(Icons.Rounded.Tune, contentDescription = null, tint = LastBiteColors.Muted, modifier = Modifier.size(18.dp))
        }

        // Compact bottom preview card with Apple momentum-projection drag
        if (activeProduct != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 72.dp, start = 14.dp, end = 14.dp)
                    .offset { IntOffset(0, sheetOffsetY.value.roundToInt()) }
                    .fillMaxWidth()
                    .shadow(14.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.12f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { velocityTracker.resetTracking() },
                            onDragEnd = {
                                val velocity = velocityTracker.calculateVelocity().y
                                val projected = sheetOffsetY.value + MotionTokens.project(velocity, 0.99f)
                                val target = if (projected > 65f) 80f else 0f
                                scope.launch {
                                    sheetOffsetY.animateTo(
                                        targetValue = target,
                                        animationSpec = MotionTokens.momentumSpring(0.32f),
                                        initialVelocity = velocity
                                    )
                                }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val next = sheetOffsetY.value + dragAmount
                                val clamped = when {
                                    next < 0f -> -MotionTokens.rubberband(-next, 200f)
                                    next > 80f -> 80f + MotionTokens.rubberband(next - 80f, 200f)
                                    else -> next
                                }
                                scope.launch { sheetOffsetY.snapTo(clamped) }
                            }
                        )
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(drawableForImageKey(activeProduct.imageKey)),
                    contentDescription = activeProduct.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "${activeProduct.vendorName} · ${activeProduct.distanceKm} km",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(activeProduct.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Pickup by ${activeProduct.pickupEnd} · ${activeProduct.stock} left",
                        style = MaterialTheme.typography.labelSmall
                    )
                    PricePair(activeProduct.rescuePriceIdr, activeProduct.originalPriceIdr)
                }
                val viewInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fluidPress(viewInteraction, 0.92f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LastBiteColors.Olive)
                        .clickable(interactionSource = viewInteraction, indication = null) {
                            state.selectedProduct = activeProduct
                            state.navigateTo(Screen.BuyerFoodDetail)
                        }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text("View", style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
