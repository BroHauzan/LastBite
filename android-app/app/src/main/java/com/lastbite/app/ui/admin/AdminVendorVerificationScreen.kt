package com.lastbite.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.MiniMapPreviewCard
import com.lastbite.app.ui.components.SlidingSegmentedPill
import com.lastbite.app.ui.components.StatusPill

/**
 * Pixel-faithful Admin Vendor Verification matching Stitch screenshot:
 * 3-tab pill bar, vendor card with embedded mini map preview + GPS coordinates,
 * soft-red outlined Reject + solid olive Approve & Send Email.
 */
@Composable
fun AdminVendorVerificationScreen(state: AppState) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current

    val pendingCount = state.vendors.count { it.status == "pending" }
    val statusFilter = when (selectedTab) {
        0 -> "pending"
        1 -> "approved"
        else -> "rejected"
    }
    val filtered = state.vendors.filter { it.status == statusFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 68.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Vendor Approvals", style = MaterialTheme.typography.headlineMedium)
            StatusPill(
                text = "Admin",
                bgColor = LastBiteColors.InputFill,
                textColor = LastBiteColors.Muted
            )
        }

        SlidingSegmentedPill(
            options = listOf("Pending ($pendingCount)", "Approved", "Rejected"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(filtered, key = { _, v -> v.id }) { idx, vendor ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredReveal(idx)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(vendor.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            vendor.category.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(14.dp))
                        Text(vendor.email, style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(14.dp))
                        Text(vendor.address, style = MaterialTheme.typography.labelSmall)
                    }

                    if (vendor.status == "pending") {
                        MiniMapPreviewCard(
                            badgeText = "${vendor.lat}, ${vendor.lon}",
                            height = 84.dp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val rejectInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .fluidPress(rejectInteraction, 0.95f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LastBiteColors.RejectTint)
                                    .border(1.dp, LastBiteColors.RejectBorder, RoundedCornerShape(10.dp))
                                    .clickable(interactionSource = rejectInteraction, indication = null) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        state.setVendorStatus(vendor.id, "rejected")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Reject", style = MaterialTheme.typography.labelMedium.copy(color = LastBiteColors.RejectRed, fontWeight = FontWeight.Bold))
                            }
                            val approveInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(40.dp)
                                    .fluidPress(approveInteraction, 0.95f, enableHaptic = true)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LastBiteColors.Olive)
                                    .clickable(interactionSource = approveInteraction, indication = null) {
                                        state.setVendorStatus(vendor.id, "approved")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Approve & Send Email", style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}
