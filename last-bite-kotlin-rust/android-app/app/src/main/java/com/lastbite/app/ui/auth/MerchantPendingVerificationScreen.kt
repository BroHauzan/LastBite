package com.lastbite.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidOutlineButton
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill

@Composable
fun MerchantPendingVerificationScreen(state: AppState) {
    val vendor = state.registeredVendor ?: state.vendors.firstOrNull()
    val isApproved = vendor?.status == "approved"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(if (isApproved) LastBiteColors.SageTint else LastBiteColors.AmberSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isApproved) Icons.Rounded.CheckCircle else Icons.Rounded.HourglassTop,
                    contentDescription = null,
                    tint = if (isApproved) LastBiteColors.Primary else LastBiteColors.AmberBadge,
                    modifier = Modifier.size(36.dp)
                )
            }

            StatusPill(
                text = if (isApproved) "Approved Partner" else "Pending Admin Approval",
                bgColor = if (isApproved) LastBiteColors.SageTint else LastBiteColors.AmberSoft,
                textColor = if (isApproved) LastBiteColors.PrimaryPressed else LastBiteColors.AmberBadge
            )

            Text(
                text = if (isApproved) "You're verified!" else "Application Under Review",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = "We are verifying your store location. Approval confirmation will be sent to ${vendor?.email ?: "owner@business.com"}.",
                style = MaterialTheme.typography.bodyMedium
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(LastBiteColors.CardWhite)
                    .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow("Store", vendor?.name ?: "Roti Cen Bakery")
                InfoRow("Category", vendor?.category?.replaceFirstChar { it.uppercase() } ?: "Bakery")
                InfoRow("Location", vendor?.address ?: "Jl. PB Sudirman No. 12, Lumajang")
                InfoRow("GPS Pin", "Verified")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FluidPrimaryButton(
                text = if (isApproved) "Open Vendor Dashboard" else "Check Verification Status",
                onClick = {
                    state.refreshVendors()
                    if (isApproved) {
                        state.navigateTo(Screen.VendorProductDashboard)
                    } else {
                        state.navigateTo(Screen.AdminVendorVerification)
                    }
                }
            )
            FluidOutlineButton(
                text = "Back to Home",
                onClick = { state.navigateTo(Screen.Welcome) }
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}
