package com.lastbite.app.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.motion.LocalReducedMotion
import com.lastbite.app.motion.MotionTokens
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.admin.AdminVendorVerificationScreen
import com.lastbite.app.ui.auth.MerchantPendingVerificationScreen
import com.lastbite.app.ui.auth.MerchantRegistrationScreen
import com.lastbite.app.ui.auth.SignUpSplitScreen
import com.lastbite.app.ui.auth.WelcomeScreen
import com.lastbite.app.ui.buyer.*
import com.lastbite.app.ui.components.BuyerBottomNavBar
import com.lastbite.app.ui.components.DemoRoleSwitcher
import com.lastbite.app.ui.components.VendorBottomNavBar
import com.lastbite.app.ui.vendor.AddSurplusProductScreen
import com.lastbite.app.ui.vendor.VendorProductDashboardScreen
import com.lastbite.app.ui.vendor.VendorQrScannerScreen
import kotlinx.coroutines.delay

@Composable
fun LastBiteRoot() {
    val state = remember { AppState() }
    val reducedMotion = LocalReducedMotion.current

    // Intercept Android edge-swipe & hardware Back button to pop in-app back stack
    BackHandler(enabled = state.canGoBack()) {
        state.navigateBack()
    }

    val showBuyerNav = state.currentScreen in setOf(
        Screen.BuyerExploreHome,
        Screen.NearbyMapDiscovery,
        Screen.QrPickupPass,
        Screen.Sdgs12ImpactProfile
    )
    val showVendorNav = state.currentScreen == Screen.VendorProductDashboard

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(1800)
            state.toastMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.currentScreen,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(MotionTokens.reducedMotionFade(180)) togetherWith
                        fadeOut(MotionTokens.reducedMotionFade(140))
                } else {
                    val dir = if (state.lastNavForward) 1 else -1
                    (slideInHorizontally(MotionTokens.spatialOffsetSpring) { it / 4 * dir } +
                        fadeIn(MotionTokens.reducedMotionFade(200))) togetherWith
                        (slideOutHorizontally(MotionTokens.spatialOffsetSpring) { -it / 5 * dir } +
                            fadeOut(MotionTokens.reducedMotionFade(160)))
                }
            },
            label = "screenTransition"
        ) { screen ->
            when (screen) {
                Screen.Welcome -> WelcomeScreen(state)
                Screen.SignUpSplit -> SignUpSplitScreen(state)
                Screen.MerchantRegistration -> MerchantRegistrationScreen(state)
                Screen.MerchantPendingVerification -> MerchantPendingVerificationScreen(state)
                Screen.BuyerExploreHome -> BuyerExploreHomeScreen(state)
                Screen.NearbyMapDiscovery -> NearbyMapDiscoveryScreen(state)
                Screen.BuyerFoodDetail -> BuyerFoodDetailScreen(state)
                Screen.BuyerReservationSummary -> BuyerReservationSummaryScreen(state)
                Screen.QrPickupPass -> QrPickupPassScreen(state)
                Screen.Sdgs12ImpactProfile -> Sdgs12ImpactProfileScreen(state)
                Screen.VendorProductDashboard -> VendorProductDashboardScreen(state)
                Screen.AddSurplusProduct -> AddSurplusProductScreen(state)
                Screen.VendorQrScanner -> VendorQrScannerScreen(state)
                Screen.AdminVendorVerification -> AdminVendorVerificationScreen(state)
            }
        }

        if (showBuyerNav) {
            BuyerBottomNavBar(
                currentScreen = state.currentScreen,
                onNavigate = { state.navigateTo(it) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        if (showVendorNav) {
            VendorBottomNavBar(
                currentScreen = state.currentScreen,
                onNavigate = { state.navigateTo(it) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        DemoRoleSwitcher(
            activeRole = state.activeRole,
            onSwitchRole = { state.switchRole(it) },
            modifier = Modifier.align(Alignment.TopEnd)
        )

        state.toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showBuyerNav || showVendorNav) 86.dp else 36.dp)
                    .clip(CircleShape)
                    .background(LastBiteColors.Ink)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                )
            }
        }
    }
}
