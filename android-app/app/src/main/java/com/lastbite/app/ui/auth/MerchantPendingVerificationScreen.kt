package com.lastbite.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill

/**
 * Pixel-faithful Merchant Pending Verification matching Stitch screenshot:
 * Solid matte olive header with circular mail icon + white rounded-top sheet.
 */
@Composable
fun MerchantPendingVerificationScreen(state: AppState) {
    val vendor = state.registeredVendor ?: state.vendors.firstOrNull()
    val isApproved = vendor?.status == "approved"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.Olive)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isApproved) Icons.Rounded.CheckCircle else Icons.Rounded.MarkEmailRead,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = if (isApproved) "Application Approved" else "Application Under Review",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatusPill(
                    text = if (isApproved) "Approved Partner" else "Pending Admin Approval",
                    bgColor = if (isApproved) LastBiteColors.SageTint else LastBiteColors.AmberSoft,
                    textColor = if (isApproved) LastBiteColors.OliveDark else LastBiteColors.AmberBadge
                )

                Text(
                    text = "We are verifying your store location. Approval\nconfirmation will be sent to\n${vendor?.email ?: "owner@business.com"}.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PendingDetailRow(Icons.Rounded.Storefront, "Store", vendor?.name ?: "Roti Cen Bakery")
                    HorizontalDivider(color = LastBiteColors.Hairline)
                    PendingDetailRow(Icons.Rounded.LocalOffer, "Category", vendor?.category?.replaceFirstChar { it.uppercase() } ?: "Bakery")
                    HorizontalDivider(color = LastBiteColors.Hairline)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(16.dp))
                            Text("Location", style = MaterialTheme.typography.bodyMedium)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = vendor?.address ?: "Jl. PB Sudirman No.\n12, Lumajang",
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.End
                            )
                            StatusPill(text = "Pin Verified")
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FluidPrimaryButton(
                    text = if (isApproved) "Open Vendor Dashboard" else "Check Verification Status",
                    onClick = {
                        state.refreshVendors()
                        if (isApproved) state.navigateTo(Screen.VendorProductDashboard)
                        else state.navigateTo(Screen.AdminVendorVerification)
                    },
                    shapeRadius = 25.dp
                )
                Text(
                    "Back to Sign In",
                    style = MaterialTheme.typography.labelMedium.copy(color = LastBiteColors.Muted),
                    modifier = Modifier.clickable { state.navigateTo(Screen.SignUpSplit) }
                )
            }
        }
    }
}

@Composable
private fun PendingDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}
