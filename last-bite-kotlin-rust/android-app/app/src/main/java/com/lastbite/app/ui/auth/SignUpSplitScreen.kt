package com.lastbite.app.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lastbite.app.R
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.motion.MotionTokens
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidOutlineButton
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.SlidingSegmentedPill

@Composable
fun SignUpSplitScreen(state: AppState) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Buyer, 1 = Vendor
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_signup),
                contentDescription = "Last Bite community header",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = "← Back",
                style = MaterialTheme.typography.labelLarge.copy(color = androidx.compose.ui.graphics.Color.White),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f))
                    .clickable { state.navigateTo(Screen.Welcome) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(LastBiteColors.CardWhite)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Last Bite",
                style = MaterialTheme.typography.labelMedium.copy(color = LastBiteColors.Primary)
            )
            Text(
                text = if (selectedTab == 0) "Create an account" else "Partner Portal",
                style = MaterialTheme.typography.headlineLarge
            )

            SlidingSegmentedPill(
                options = listOf("Buyer", "Vendor"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(MotionTokens.reducedMotionFade(180)) togetherWith
                        fadeOut(MotionTokens.reducedMotionFade(120))
                },
                label = "authSplit"
            ) { tab ->
                if (tab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Instant access to closing-time meals near Alun-Alun Lumajang.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LastBiteColors.Primary,
                                unfocusedBorderColor = LastBiteColors.Hairline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LastBiteColors.Primary,
                                unfocusedBorderColor = LastBiteColors.Hairline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        FluidPrimaryButton(
                            text = "Create Account",
                            onClick = { state.navigateTo(Screen.BuyerExploreHome) }
                        )
                        FluidOutlineButton(
                            text = "Continue with Google",
                            onClick = { state.navigateTo(Screen.BuyerExploreHome) }
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Sell daily surplus safely, track your monthly SDG 12 impact, and verify buyer QR passes at pickup.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        FluidPrimaryButton(
                            text = "Register as a Food Vendor",
                            onClick = { state.navigateTo(Screen.MerchantRegistration) }
                        )
                        FluidOutlineButton(
                            text = "Open Vendor Dashboard (Demo)",
                            onClick = { state.navigateTo(Screen.VendorProductDashboard) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Are you reviewing partners? ",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Admin Console",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = LastBiteColors.Primary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.clickable { state.navigateTo(Screen.AdminVendorVerification) }
                )
            }
        }
    }
}
