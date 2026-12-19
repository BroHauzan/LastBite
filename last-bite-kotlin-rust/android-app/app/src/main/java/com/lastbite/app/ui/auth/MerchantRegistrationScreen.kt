package com.lastbite.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.R
import com.lastbite.app.core.AppState
import com.lastbite.app.core.RegisterVendorRequest
import com.lastbite.app.core.Screen
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill

@Composable
fun MerchantRegistrationScreen(state: AppState) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("Jl. PB Sudirman No. 12, Lumajang") }
    var selectedCategory by remember { mutableStateOf("bakery") }
    var pinned by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val categories = listOf("bakery" to "Bakery", "meals" to "Meals", "drinks" to "Drinks", "produce" to "Produce")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_merchant),
                contentDescription = "Partner kitchen",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = "← Back",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable { state.navigateTo(Screen.SignUpSplit) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-20).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(LastBiteColors.CardWhite)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = "Join as a Partner", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "List your closing-time surplus in minutes. Approval confirmation is sent via domain email.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Business Name") },
                placeholder = { Text("e.g. Roti Cen Bakery") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Food Category", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { (key, label) ->
                    val active = selectedCategory == key
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) LastBiteColors.Primary else LastBiteColors.InputFill)
                            .clickable { selectedCategory = key }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (active) Color.White else LastBiteColors.Ink
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMsg = null },
                label = { Text("Business Email") },
                placeholder = { Text("owner@business.com") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Store Address") },
                singleLine = false,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // WhatsApp-sharelock-style coordinate pin
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (pinned) LastBiteColors.SageTint else LastBiteColors.InputFill)
                    .border(
                        1.dp,
                        if (pinned) LastBiteColors.Primary else LastBiteColors.Hairline,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { pinned = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = if (pinned) LastBiteColors.Primary else LastBiteColors.Muted
                    )
                    Column {
                        Text(
                            text = if (pinned) "GPS Pin Locked" else "Pin My Location",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = if (pinned) "-8.1335, 113.2248 · Lumajang" else "Tap to attach store coordinates",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                if (pinned) StatusPill(text = "Verified")
            }

            errorMsg?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = LastBiteColors.RejectRed,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Spacer(Modifier.height(4.dp))
            FluidPrimaryButton(
                text = "Submit Application",
                onClick = {
                    val result = state.registerVendor(
                        RegisterVendorRequest(
                            name = name.ifBlank { "Toko Kue Baru" },
                            category = selectedCategory,
                            email = email.ifBlank { "partner@lastbite.id" },
                            address = address,
                            lat = -8.1335,
                            lon = 113.2248
                        )
                    )
                    result.onSuccess {
                        state.navigateTo(Screen.MerchantPendingVerification)
                    }.onFailure {
                        errorMsg = it.message
                    }
                }
            )
        }
    }
}
