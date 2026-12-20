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
 * Exact matte olive-botanical palette matched 1:1 to Google Stitch screenshots.
 */
object LastBiteColors {
    val Olive = Color(0xFF52733E)          // Primary brand olive green from Stitch
    val OliveDark = Color(0xFF425E31)      // Pressed / deep accent
    val OliveBright = Color(0xFF5F8548)    // Subtle card gradient highlight
    val OliveHeader = Color(0xFF52733E)    // Pending verification / banners
    val Primary = Olive
    val PrimaryPressed = OliveDark
    val PrimaryBright = OliveBright

    val SageTile = Color(0xFFF3F6F0)       // Soft category tile / icon box
    val SageTint = Color(0xFFEBF1E6)       // Active light green badge
    val SageSoft = Color(0xFFF6F8F4)       // Subtle tinted container
    val SageBorder = Color(0xFFDCE4D5)

    val FlashCoral = Color(0xFFE35D43)
    val AmberBadge = Color(0xFFA86A1E)
    val AmberSoft = Color(0xFFFDF3E1)

    val SurfaceBg = Color(0xFFFFFFFF)      // Clean crisp white Stitch canvas
    val SurfaceAlt = Color(0xFFF7F8F6)     // Subtle off-white for map/cards
    val CardWhite = Color(0xFFFFFFFF)
    val TranslucentGlass = Color(0xE8FFFFFF)
    val TranslucentHighlight = Color(0xFFFFFFFF)

    val Ink = Color(0xFF1A1E17)            // Deep warm charcoal
    val Muted = Color(0xFF666E60)          // Secondary neutral
    val Subtle = Color(0xFF9AA195)         // Placeholder / strikethrough
    val Hairline = Color(0xFFECEEE9)       // Ultra-subtle hairline divider
    val InputFill = Color(0xFFF5F6F3)      // Clean filled input from Stitch

    val RejectRed = Color(0xFF991B1B)
    val RejectBorder = Color(0xFFEAD4D4)
    val RejectTint = Color(0xFFFCF4F4)

    val ScannerDark = Color(0xFF111310)    // Matte black camera viewfinder
}

private val LastBiteTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.022).em,
        color = LastBiteColors.Ink
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.02).em,
        color = LastBiteColors.Ink
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.015).em,
        color = LastBiteColors.Ink
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.01).em,
        color = LastBiteColors.Ink
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.005).em,
        color = LastBiteColors.Ink
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.em,
        color = LastBiteColors.Ink
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.em,
        color = LastBiteColors.Muted
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.005.em,
        color = LastBiteColors.Ink
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.01.em,
        color = LastBiteColors.Muted
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.02.em,
        color = LastBiteColors.Subtle
    )
)

private val LightColors = lightColorScheme(
    primary = LastBiteColors.Olive,
    onPrimary = Color.White,
    primaryContainer = LastBiteColors.SageTint,
    onPrimaryContainer = LastBiteColors.OliveDark,
    secondary = LastBiteColors.OliveBright,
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
