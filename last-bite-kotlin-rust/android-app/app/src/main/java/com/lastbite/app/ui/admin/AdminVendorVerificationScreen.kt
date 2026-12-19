package com.lastbite.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.lastbite.app.ui.components.SlidingSegmentedPill
import com.lastbite.app.ui.components.StatusPill

@Composable
fun AdminVendorVerificationScreen(state: AppState) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Pending, 1=Approved, 2=Rejected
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
            .background(LastBiteColors.SurfaceBg)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Vendor Approvals", style = MaterialTheme.typography.headlineLarge)
            StatusPill(
                text = "Admin",
                bgColor = LastBiteColors.SageTint,
                textColor = LastBiteColors.PrimaryPressed
            )
        }

        SlidingSegmentedPill(
            options = listOf("Pending ($pendingCount)", "Approved", "Rejected"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No $statusFilter vendors in queue.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                itemsIndexed(filtered, key = { _, v -> v.id }) { index, vendor ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredReveal(index)
                            .clip(RoundedCornerShape(20.dp))
                            .background(LastBiteColors.CardWhite)
                            .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(vendor.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${vendor.category.replaceFirstChar { it.uppercase() }} · ${vendor.email}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            StatusPill(
                                text = vendor.status.replaceFirstChar { it.uppercase() },
                                bgColor = when (vendor.status) {
                                    "approved" -> LastBiteColors.SageTint
                                    "rejected" -> LastBiteColors.RejectTint
                                    else -> LastBiteColors.AmberSoft
                                },
                                textColor = when (vendor.status) {
                                    "approved" -> LastBiteColors.PrimaryPressed
                                    "rejected" -> LastBiteColors.RejectRed
                                    else -> LastBiteColors.AmberBadge
                                }
                            )
                        }

                        Text(
                            text = "${vendor.address}\nGPS: ${vendor.lat}, ${vendor.lon}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (vendor.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                val rejectInteraction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .fluidPress(rejectInteraction, pressedScale = 0.95f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(LastBiteColors.RejectTint)
                                        .clickable(
                                            interactionSource = rejectInteraction,
                                            indication = null
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            state.setVendorStatus(vendor.id, "rejected")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Reject",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = LastBiteColors.RejectRed,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }

                                val approveInteraction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(44.dp)
                                        .fluidPress(approveInteraction, pressedScale = 0.95f, enableHaptic = true)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(LastBiteColors.OliveHeader)
                                        .clickable(
                                            interactionSource = approveInteraction,
                                            indication = null
                                        ) {
                                            state.setVendorStatus(vendor.id, "approved")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Approve & Send Email",
                                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
