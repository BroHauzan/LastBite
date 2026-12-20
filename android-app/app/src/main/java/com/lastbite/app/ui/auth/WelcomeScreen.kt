package com.lastbite.app.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastbite.app.R
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidPrimaryButton

/**
 * Pixel-faithful Welcome screen matching Stitch screenshot `Welcome - Last Bite`:
 * Full-bleed matte olive green canvas with subtle botanical doodle rings,
 * centered circular white plate photo, bold white headline, and single crisp white CTA.
 */
@Composable
fun WelcomeScreen(state: AppState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.Olive)
    ) {
        // Subtle organic botanical circle pattern mimicking Stitch background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 2.5f)
            val tint = Color.White.copy(alpha = 0.065f)
            val cols = 5
            val rows = 10
            val cellW = size.width / cols
            val cellH = size.height / rows
            for (r in 0..rows) {
                for (c in 0..cols) {
                    val cx = c * cellW + (if (r % 2 == 0) 0f else cellW * 0.4f)
                    val cy = r * cellH
                    if ((r + c) % 2 == 0) {
                        drawCircle(tint, radius = 26f, center = Offset(cx, cy), style = stroke)
                    } else {
                        drawOval(
                            tint,
                            topLeft = Offset(cx - 18f, cy - 12f),
                            size = androidx.compose.ui.geometry.Size(36f, 24f),
                            style = stroke
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(40.dp))

            // Centered circular plated meal photo floating cleanly on olive canvas
            Box(
                modifier = Modifier
                    .staggeredReveal(0)
                    .size(218.dp)
                    .shadow(24.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.25f))
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(8.dp, Color.White, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hero_welcome),
                    contentDescription = "Quality surplus food plate",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Rescue quality surplus food\nbefore it goes to waste.",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color.White,
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.staggeredReveal(1)
                )
                Text(
                    text = "Save closing-time meals from nearby stores at\nup to 50% off and support SDG 12.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.staggeredReveal(2)
                )
            }

            FluidPrimaryButton(
                text = "Let's Explore",
                onClick = { state.navigateTo(Screen.SignUpSplit) },
                containerColor = Color.White,
                contentColor = LastBiteColors.OliveDark,
                height = 50.dp,
                shapeRadius = 14.dp,
                modifier = Modifier.staggeredReveal(3)
            )
        }
    }
}
