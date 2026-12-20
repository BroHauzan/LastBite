package com.lastbite.app.ui.buyer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Logout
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.theme.LastBiteColors

/**
 * Pixel-faithful SDGs 12 Impact & Profile matching Stitch screenshot.
 */
@Composable
fun Sdgs12ImpactProfileScreen(state: AppState) {
    val impact = state.impact ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 54.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(LastBiteColors.SageTile),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("AR", style = MaterialTheme.typography.titleMedium.copy(color = LastBiteColors.OliveDark, fontWeight = FontWeight.Bold))
                    }
                    Column {
                        Text(impact.userName, style = MaterialTheme.typography.titleLarge)
                        Text(impact.userEmail, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Icon(
                    Icons.Rounded.Logout,
                    contentDescription = "Sign out",
                    tint = LastBiteColors.Subtle,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { state.navigateTo(Screen.Welcome) }
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(LastBiteColors.Olive)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Total Food Rescued (SDG 12)",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.85f))
                    )
                    Text(
                        "${"%.2f".format(impact.totalFoodRescuedKg)} kg",
                        style = MaterialTheme.typography.displayLarge.copy(color = Color.White, fontSize = 30.sp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${impact.pickupsCompleted} Pickups Completed",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.9f))
                    )
                    Text(
                        "Rp ${formatIdrShort(impact.moneySavedIdr)} Saved",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        item {
            Text("Recent Rescues", style = MaterialTheme.typography.titleLarge)
        }

        itemsIndexed(impact.recentRescues) { idx, entry ->
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(entry.vendorName, style = MaterialTheme.typography.titleMedium)
                        Text(entry.dateLabel, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        "+${"%.2f".format(entry.weightKg)} kg",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = LastBiteColors.Olive,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                if (idx < impact.recentRescues.lastIndex) {
                    HorizontalDivider(color = LastBiteColors.Hairline)
                }
            }
        }
    }
}
