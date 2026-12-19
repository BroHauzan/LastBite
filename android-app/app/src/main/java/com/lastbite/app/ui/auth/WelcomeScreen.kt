package com.lastbite.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lastbite.app.R
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidOutlineButton
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill

@Composable
fun WelcomeScreen(state: AppState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
    ) {
        Image(
            painter = painterResource(id = R.drawable.hero_welcome),
            contentDescription = "Fresh surplus food editorial",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.62f)
                .align(Alignment.TopCenter)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.62f)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.6f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.35f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(LastBiteColors.CardWhite)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StatusPill(
                text = "SDG 12 · LUMAJANG",
                bgColor = LastBiteColors.SageTint,
                textColor = LastBiteColors.PrimaryPressed,
                modifier = Modifier.staggeredReveal(0)
            )
            Text(
                text = "Rescue quality surplus food before it goes to waste.",
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.staggeredReveal(1)
            )
            Text(
                text = "Save closing-time meals from nearby stores at up to 55% off and support SDG 12.",
                style = MaterialTheme.typography.bodyLarge.copy(color = LastBiteColors.Muted),
                modifier = Modifier.staggeredReveal(2)
            )
            Spacer(Modifier.height(6.dp))
            FluidPrimaryButton(
                text = "Let's Explore",
                onClick = { state.navigateTo(Screen.BuyerExploreHome) },
                modifier = Modifier.staggeredReveal(3)
            )
            FluidOutlineButton(
                text = "Sign Up or Partner Portal",
                onClick = { state.navigateTo(Screen.SignUpSplit) },
                modifier = Modifier.staggeredReveal(4)
            )
        }
    }
}
