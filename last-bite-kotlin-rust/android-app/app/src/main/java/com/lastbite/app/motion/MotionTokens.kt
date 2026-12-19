package com.lastbite.app.motion

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.pow

/**
 * Apple WWDC "Designing Fluid Interfaces" motion system translated cleanly to Jetpack Compose.
 *
 * Principles enforced:
 * - Default UI springs are critically damped (dampingRatio = 1.0f, NO overshoot).
 * - Under-damped bounce (dampingRatio ≈ 0.8f) is reserved STRICTLY for momentum/flick gestures.
 * - Response (seconds) converts to physical stiffness: stiffness = (2π / response)².
 * - Exponential-decay momentum projection predicts resting snap targets from release velocity.
 * - Rubber-banding applies progressive soft resistance past container boundaries.
 * - Reduced motion replaces slides/springs with short opacity cross-fades.
 */
object MotionTokens {

    /**
     * Converts Apple's (damping, responseSeconds) spring pair into Jetpack Compose stiffness.
     * ωn = 2π / response  =>  k = ωn² (for unit mass = 1.0)
     */
    fun stiffnessForResponse(responseSeconds: Float): Float {
        val omega = (2.0 * Math.PI) / responseSeconds.coerceAtLeast(0.08f)
        return (omega * omega).toFloat()
    }

    /** Critically damped default for move / reposition / tab indicator (damping 1.0, response 0.36s). */
    fun <T> defaultSpring(response: Float = 0.36f): SpringSpec<T> = SpringSpec(
        dampingRatio = Spring.DampingRatioNoBouncy, // 1.0f
        stiffness = stiffnessForResponse(response),
    )

    /** Snappy critically damped response for press feedback & micro toggles (damping 1.0, response 0.22s). */
    fun <T> pressSpring(): SpringSpec<T> = defaultSpring(response = 0.22f)

    /** Smooth critically damped layout / sheet morph (damping 1.0, response 0.40s). */
    fun <T> layoutSpring(): SpringSpec<T> = defaultSpring(response = 0.40f)

    /** Under-damped momentum spring ONLY for gesture flick / drag release (damping 0.8, response 0.32s). */
    fun <T> momentumSpring(response: Float = 0.32f): SpringSpec<T> = SpringSpec(
        dampingRatio = 0.8f,
        stiffness = stiffnessForResponse(response),
    )

    /** Spatial IntOffset spring for sliding panels & screens along symmetric paths. */
    val spatialOffsetSpring: FiniteAnimationSpec<IntOffset> = SpringSpec(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = stiffnessForResponse(0.38f),
    )

    /** Gentle opacity fade used when system reduced-motion is enabled. */
    fun <T> reducedMotionFade(durationMs: Int = 180): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs)

    /**
     * Apple's exact exponential-decay momentum projection function (WWDC 2018).
     * Projects where an object would naturally coast given its release velocity (px/s).
     */
    fun project(initialVelocityPxPerSec: Float, decelerationRate: Float = 0.998f): Float {
        return (initialVelocityPxPerSec / 1000f) * decelerationRate / (1f - decelerationRate)
    }

    /**
     * Apple's rubber-banding equation for soft, continuous edge resistance.
     * The further past a boundary the user drags, the less the content follows.
     */
    fun rubberband(overshoot: Float, dimension: Float, constant: Float = 0.55f): Float {
        if (dimension <= 0f) return 0f
        return (overshoot * dimension * constant) / (dimension + constant * abs(overshoot))
    }

    /** Converts velocity (px/s) to relative spring velocity when needed. */
    fun relativeVelocity(gestureVelocity: Float, current: Float, target: Float): Float {
        val distance = target - current
        return if (abs(distance) < 0.5f) 0f else gestureVelocity / distance
    }
}

val LocalReducedMotion = compositionLocalOf { false }

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isReducedMotionEnabled(context) }
}

private fun isReducedMotionEnabled(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f
        )
        scale == 0f
    } catch (_: Throwable) {
        false
    }
}
