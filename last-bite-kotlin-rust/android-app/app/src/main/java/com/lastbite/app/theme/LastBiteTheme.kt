package com.lastbite.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Exact botanical editorial palette extracted from Last Bite Stitch designs.
 */
object LastBiteColors {
    val Primary = Color(0xFF42792F)
    val PrimaryPressed = Color(0xFF2D5A1E)
    val PrimaryBright = Color(0xFF55963E)
    val OliveHeader = Color(0xFF4D6B3C)
    val OliveDark = Color(0xFF3D572E)

    val SageTint = Color(0xFFEFF4EC)
    val SageSoft = Color(0xFFF4F9F2)
    val SageBorder = Color(0xFFDCE5D7)
    val SagePill = Color(0xFFE3ECE0)

    val FlashCoral = Color(0xFFE35D43)
    val AmberBadge = Color(0xFFB87320)
    val AmberSoft = Color(0xFFFFF4E5)

    val SurfaceBg = Color(0xFFF7F8F7)
    val CardWhite = Color(0xFFFFFFFF)
    val TranslucentGlass = Color(0xCCFFFFFF) // ~80% white frosted chrome
    val TranslucentHighlight = Color(0x88FFFFFF) // subtle top light-catch border

    val Ink = Color(0xFF181D13)
    val Muted = Color(0xFF5C6458)
    val Subtle = Color(0xFF6B7280)
    val Hairline = Color(0xFFE5E7EB)
    val InputFill = Color(0xFFF3F4F6)

    val RejectRed = Color(0xFF991B1B)
    val RejectTint = Color(0xFFFDECEC)
}

/**
 * Apple WWDC Optical Typography discipline:
 * - Large display headings: negative tracking (-0.02em to -0.025em), tight leading.
 * - Body copy: near-zero tracking (0em), generous leading (1.42x).
 * - Small labels/caps: slight positive tracking (+0.02em to +0.04em) for crisp legibility.
 */
private val LastBiteTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.025).em,
        color = LastBiteColors.Ink
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.02).em,
        color = LastBiteColors.Ink
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.015).em,
        color = LastBiteColors.Ink
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.01).em,
        color = LastBiteColors.Ink
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.005).em,
        color = LastBiteColors.Ink
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.em,
        color = LastBiteColors.Ink
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.em,
        color = LastBiteColors.Muted
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.005.em,
        color = LastBiteColors.Ink
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.015.em,
        color = LastBiteColors.Muted
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.025.em,
        color = LastBiteColors.Subtle
    )
)

private val LightColors = lightColorScheme(
    primary = LastBiteColors.Primary,
    onPrimary = Color.White,
    primaryContainer = LastBiteColors.SageTint,
    onPrimaryContainer = LastBiteColors.PrimaryPressed,
    secondary = LastBiteColors.OliveHeader,
    onSecondary = Color.White,
    background = LastBiteColors.SurfaceBg,
    onBackground = LastBiteColors.Ink,
    surface = LastBiteColors.CardWhite,
    onSurface = LastBiteColors.Ink,
    surfaceVariant = LastBiteColors.InputFill,
    onSurfaceVariant = LastBiteColors.Muted,
    error = LastBiteColors.RejectRed,
    onError = Color.White,
    outline = LastBiteColors.Hairline,
)

@Composable
fun LastBiteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = LastBiteTypography,
        content = content
    )
}
