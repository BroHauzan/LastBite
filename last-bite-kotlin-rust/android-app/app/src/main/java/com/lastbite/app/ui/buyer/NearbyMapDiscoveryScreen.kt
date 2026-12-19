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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.PricePair
import com.lastbite.app.ui.components.drawableForImageKey
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Nearby Map Discovery featuring:
 * - Live Haversine radius slider backed by Rust core.
 * - Draggable preview sheet with Apple 1:1 tracking, rubber-banding,
 *   velocity handoff, and exponential-decay momentum projection.
 */
@Composable
fun NearbyMapDiscoveryScreen(state: AppState) {
    val scope = rememberCoroutineScope()
    val products = state.products
    var activeIndex by remember { mutableIntStateOf(0) }
    val activeProduct = products.getOrNull(activeIndex.coerceIn(0, (products.size - 1).coerceAtLeast(0)))

    // Draggable bottom sheet offset (0f = expanded, 140f = peek)
    val sheetOffsetY = remember { Animatable(0f) }
    val velocityTracker = remember { VelocityTracker() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE7EFE4))
    ) {
        // Stylized Lumajang street map canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Subtle city roads grid
            val roadColor = Color.White.copy(alpha = 0.72f)
            drawLine(roadColor, Offset(0f, h * 0.28f), Offset(w, h * 0.34f), strokeWidth = 22f)
            drawLine(roadColor, Offset(0f, h * 0.52f), Offset(w, h * 0.46f), strokeWidth = 18f)
            drawLine(roadColor, Offset(w * 0.22f, 0f), Offset(w * 0.34f, h), strokeWidth = 20f)
            drawLine(roadColor, Offset(w * 0.68f, 0f), Offset(w * 0.58f, h), strokeWidth = 16f)

            // Alun-Alun park block
            drawRoundRect(
                color = Color(0xFFCDE2C5),
                topLeft = Offset(w * 0.34f, h * 0.27f),
                size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.14f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f)
            )

            // Haversine radius circle
            val radiusPx = (state.radiusKm / 5.0).toFloat() * (w * 0.46f)
            drawCircle(
                color = LastBiteColors.Primary.copy(alpha = 0.10f),
                radius = radiusPx,
                center = Offset(w * 0.46f, h * 0.34f)
            )
            drawCircle(
                color = LastBiteColors.Primary.copy(alpha = 0.45f),
                radius = radiusPx,
                center = Offset(w * 0.46f, h * 0.34f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                )
            )
            // User GPS dot
            drawCircle(
                color = Color(0xFF2563EB),
                radius = 12f,
                center = Offset(w * 0.46f, h * 0.34f)
            )
            drawCircle(
                color = Color.White,
                radius = 5f,
                center = Offset(w * 0.46f, h * 0.34f)
            )
        }

        // Map pin pills positioned around Alun-Alun Lumajang
        val pinOffsets = remember {
            listOf(
                0.56f to 0.28f,
                0.28f to 0.38f,
                0.66f to 0.44f,
                0.24f to 0.24f,
                0.48f to 0.48f,
                0.70f to 0.22f
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxW = maxWidth
            val maxH = maxHeight
            products.take(6).forEachIndexed { idx, p ->
                val (fx, fy) = pinOffsets[idx % pinOffsets.size]
                val selected = idx == activeIndex
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .offset(x = maxW * fx - 26.dp, y = maxH * fy - 16.dp)
                        .fluidPress(interaction, pressedScale = 0.90f, enableHaptic = true)
                        .shadow(if (selected) 8.dp else 4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(if (selected) LastBiteColors.Primary else LastBiteColors.CardWhite)
                        .border(
                            1.5.dp,
                            if (selected) Color.White else LastBiteColors.Primary.copy(alpha = 0.3f),
                            CircleShape
                        )
                        .clickable(
                            interactionSource = interaction,
                            indication = null
                        ) {
                            activeIndex = idx
                            scope.launch {
                                sheetOffsetY.animateTo(0f, MotionTokens.defaultSpring(0.32f))
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = formatIdrShort(p.rescuePriceIdr),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) Color.White else LastBiteColors.Ink,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Top translucent radius control card
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, end = 96.dp, top = 8.dp)
                .shadow(10.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(18.dp))
                .background(LastBiteColors.TranslucentGlass)
                .border(1.dp, LastBiteColors.TranslucentHighlight, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Within ${"%.1f".format(state.radiusKm)} km · Lumajang",
                style = MaterialTheme.typography.labelLarge
            )
            Slider(
                value = state.radiusKm.toFloat(),
                onValueChange = {
                    state.radiusKm = it.toDouble()
                    state.refreshProducts()
                },
                valueRange = 0.5f..5.0f,
                colors = SliderDefaults.colors(
                    thumbColor = LastBiteColors.Primary,
                    activeTrackColor = LastBiteColors.Primary
                ),
                modifier = Modifier.height(26.dp)
            )
        }

        // Draggable Apple-physics preview sheet with momentum projection & rubber-banding
        if (activeProduct != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 92.dp, start = 16.dp, end = 16.dp)
                    .offset { IntOffset(0, sheetOffsetY.value.roundToInt()) }
                    .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = Color.Black.copy(alpha = 0.14f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(LastBiteColors.CardWhite)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                            },
                            onDragEnd = {
                                val velocity = velocityTracker.calculateVelocity().y
                                val projected = sheetOffsetY.value + MotionTokens.project(velocity, 0.99f)
                                val target = if (projected > 75f) 110f else 0f
                                scope.launch {
                                    // Momentum-driven release uses damping = 0.8f with velocity handoff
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
                                // Rubber-band past top (0f) and bottom (110f) bounds
                                val clamped = when {
                                    next < 0f -> -MotionTokens.rubberband(-next, 240f)
                                    next > 110f -> 110f + MotionTokens.rubberband(next - 110f, 240f)
                                    else -> next
                                }
                                scope.launch { sheetOffsetY.snapTo(clamped) }
                            }
                        )
                    }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(LastBiteColors.Hairline)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(drawableForImageKey(activeProduct.imageKey)),
                        contentDescription = activeProduct.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${activeProduct.vendorName} · ${activeProduct.distanceKm} km",
                            style = MaterialTheme.typography.labelMedium.copy(color = LastBiteColors.Primary)
                        )
                        Text(
                            text = activeProduct.name,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Pickup by ${activeProduct.pickupEnd} · ${activeProduct.stock} left",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        PricePair(activeProduct.rescuePriceIdr, activeProduct.originalPriceIdr)
                    }
                }

                FluidPrimaryButton(
                    text = "View Deal",
                    onClick = {
                        state.selectedProduct = activeProduct
                        state.navigateTo(Screen.BuyerFoodDetail)
                    }
                )
            }
        }
    }
}
