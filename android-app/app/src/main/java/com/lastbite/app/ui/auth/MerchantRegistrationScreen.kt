package com.lastbite.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lastbite.app.R
import com.lastbite.app.core.AppState
import com.lastbite.app.core.RegisterVendorRequest
import com.lastbite.app.core.Screen
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.CircularBackButton
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.MiniMapPreviewCard

/**
 * Pixel-faithful Merchant Partner Registration matching Stitch screenshot.
 */
@Composable
fun MerchantRegistrationScreen(state: AppState) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("bakery") }
    var pinned by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .background(LastBiteColors.Olive)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_merchant),
                contentDescription = "Croissant basket",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            CircularBackButton(
                onClick = { state.navigateBack() },
                tint = Color.White,
                bgColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Join as a Partner", style = MaterialTheme.typography.headlineLarge)
                Text("List your closing-time surplus in minutes", style = MaterialTheme.typography.bodyMedium)
            }

            StitchInputField(
                label = "Business Name",
                value = name,
                onValueChange = { name = it },
                placeholder = "Roti Cen Bakery",
                icon = Icons.Rounded.Storefront
            )

            StitchInputField(
                label = "Food Category",
                value = category.replaceFirstChar { it.uppercase() },
                onValueChange = { },
                placeholder = "Bakery, Meals, or Beverages",
                icon = Icons.Rounded.Restaurant,
                readOnly = true,
                trailing = {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = LastBiteColors.Subtle,
                        modifier = Modifier.clickable {
                            category = when (category) {
                                "bakery" -> "meals"
                                "meals" -> "drinks"
                                "drinks" -> "produce"
                                else -> "bakery"
                            }
                        }
                    )
                }
            )

            StitchInputField(
                label = "Business Email",
                value = email,
                onValueChange = { email = it },
                placeholder = "owner@business.com",
                icon = Icons.Rounded.MailOutline
            )

            Text("Store GPS Pin", style = MaterialTheme.typography.labelLarge)
            MiniMapPreviewCard(
                badgeText = if (pinned) "Pin Verified" else "Pin My Location",
                height = 96.dp,
                onClick = { pinned = true }
            )

            Spacer(Modifier.height(4.dp))
            FluidPrimaryButton(
                text = "Submit Application  →",
                onClick = {
                    state.registerVendor(
                        RegisterVendorRequest(
                            name = name.ifBlank { "Roti Cen Bakery" },
                            category = category,
                            email = email.ifBlank { "owner@business.com" },
                            address = "Jl. PB Sudirman No. 12, Lumajang",
                            lat = -8.1335,
                            lon = 113.2248
                        )
                    )
                    state.navigateTo(Screen.MerchantPendingVerification)
                },
                shapeRadius = 25.dp,
                height = 50.dp
            )
        }
    }
}

@Composable
private fun StitchInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    readOnly: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            placeholder = { Text(placeholder, color = LastBiteColors.Subtle) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(18.dp)) },
            trailingIcon = trailing,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = LastBiteColors.InputFill,
                unfocusedContainerColor = LastBiteColors.InputFill,
                focusedBorderColor = LastBiteColors.Olive,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
