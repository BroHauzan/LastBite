package com.lastbite.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.lastbite.app.R
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.CircularBackButton
import com.lastbite.app.ui.components.FluidOutlineButton
import com.lastbite.app.ui.components.FluidPrimaryButton

/**
 * Pixel-faithful Sign Up screen matching Stitch `Sign Up - Last Bite (Split)`.
 */
@Composable
fun SignUpSplitScreen(state: AppState) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(LastBiteColors.Olive)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_signup),
                contentDescription = "Paper bag with fresh produce",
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
                .padding(horizontal = 24.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Sign Up", style = MaterialTheme.typography.headlineLarge)
                Text("Create an account to rescue surplus meals", style = MaterialTheme.typography.bodyMedium)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Email Address", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("you@example.com", color = LastBiteColors.Subtle) },
                    leadingIcon = { Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(18.dp)) },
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

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Password", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Create a password", color = LastBiteColors.Subtle) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        Icon(
                            if (showPassword) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle password",
                            tint = LastBiteColors.Subtle,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { showPassword = !showPassword }
                        )
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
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

            Spacer(Modifier.height(2.dp))
            FluidPrimaryButton(
                text = "Create Account",
                onClick = { state.navigateTo(Screen.BuyerExploreHome) },
                height = 48.dp,
                shapeRadius = 12.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = LastBiteColors.Hairline)
                Text("Or", style = MaterialTheme.typography.labelSmall)
                HorizontalDivider(modifier = Modifier.weight(1f), color = LastBiteColors.Hairline)
            }

            FluidOutlineButton(
                text = "Continue with Google",
                onClick = { state.navigateTo(Screen.BuyerExploreHome) },
                height = 48.dp,
                shapeRadius = 12.dp,
                leading = {
                    Text(
                        "G",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color(0xFF4285F4),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            )

            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row {
                    Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Sign in",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = LastBiteColors.Ink,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        modifier = Modifier.clickable { state.navigateTo(Screen.BuyerExploreHome) }
                    )
                }
                Row {
                    Text("Are you a food vendor? ", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Partner Portal",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = LastBiteColors.Olive,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        modifier = Modifier.clickable { state.navigateTo(Screen.MerchantRegistration) }
                    )
                }
            }
        }
    }
}
