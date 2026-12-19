package com.lastbite.app.ui.buyer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AppState
import com.lastbite.app.core.formatIdrShort
import com.lastbite.app.motion.staggeredReveal
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.StatusPill

@Composable
fun Sdgs12ImpactProfileScreen(state: AppState) {
    val impact = state.impact ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LastBiteColors.SurfaceBg),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 56.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(LastBiteColors.Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AR",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Column {
                    Text(impact.userName, style = MaterialTheme.typography.headlineMedium)
                    Text(impact.userEmail, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(LastBiteColors.PrimaryPressed, LastBiteColors.PrimaryBright)
                        )
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Total Food Rescued (SDG 12)",
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.85f))
                )
                Text(
                    text = "${"%.2f".format(impact.totalFoodRescuedKg)} kg",
                    style = MaterialTheme.typography.displayLarge.copy(color = Color.White)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ImpactMiniStat("CO₂ Avoided", "${"%.1f".format(impact.co2AvoidedKg)} kg")
                    ImpactMiniStat("Pickups", "${impact.pickupsCompleted} done")
                    ImpactMiniStat("Saved", "Rp ${formatIdrShort(impact.moneySavedIdr)}")
                }
            }
        }

        item {
            Text("Recent Rescues", style = MaterialTheme.typography.headlineMedium)
        }

        itemsIndexed(impact.recentRescues) { index, entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredReveal(index)
                    .clip(RoundedCornerShape(18.dp))
                    .background(LastBiteColors.CardWhite)
                    .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(entry.vendorName, style = MaterialTheme.typography.titleMedium)
                    Text(entry.dateLabel, style = MaterialTheme.typography.bodyMedium)
                }
                StatusPill(text = "+${"%.2f".format(entry.weightKg)} kg")
            }
        }
    }
}

@Composable
private fun ImpactMiniStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.78f))
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
