package com.lastbite.app.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.delay

/**
 * Instant pointer-down spring feedback (Apple Principle §1: Response — kill latency).
 * Scales subtly on touch-DOWN (never waiting for click release) using a critically damped spring.
 * Respects LocalReducedMotion by skipping scale changes when reduced motion is active.
 */
fun Modifier.fluidPress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f,
    enableHaptic: Boolean = false,
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(isPressed) {
        if (isPressed && enableHaptic) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val targetScale = if (isPressed && !reducedMotion) pressedScale else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (reducedMotion) MotionTokens.reducedMotionFade(100)
        else MotionTokens.pressSpring(),
        label = "fluidPressScale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Lightweight staggered reveal for list cards & grouped content (20–40ms step).
 * Uses GPU-composited graphicsLayer only (zero layout thrashing).
 */
@Composable
fun Modifier.staggeredReveal(
    index: Int,
    stepDelayMs: Long = 35L,
): Modifier {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (reducedMotion) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        delay((index.coerceAtMost(8)) * stepDelayMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = MotionTokens.defaultSpring(response = 0.38f)
        )
    }

    return this.graphicsLayer {
        alpha = progress.value
        if (!reducedMotion) {
            translationY = (1f - progress.value) * 24f
        }
    }
}

/**
 * Modifier helper for quick non-ripple tap with instant scale down.
 */
fun Modifier.instantTap(onClick: () -> Unit): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val scale = remember { Animatable(1f) }
    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .pointerInput(onClick) {
            detectTapGestures(
                onPress = {
                    if (!reducedMotion) {
                        scale.animateTo(0.965f, MotionTokens.pressSpring())
                    }
                    val released = tryAwaitRelease()
                    if (!reducedMotion) {
                        scale.animateTo(1f, MotionTokens.pressSpring())
                    }
                    if (released) onClick()
                }
            )
        }
}
