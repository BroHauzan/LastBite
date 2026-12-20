package com.lastbite.app.ui.vendor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.AddProductRequest
import com.lastbite.app.core.AppState
import com.lastbite.app.core.Screen
import com.lastbite.app.theme.LastBiteColors
import com.lastbite.app.ui.components.CircularBackButton
import com.lastbite.app.ui.components.FluidPrimaryButton

/**
 * Pixel-faithful Add Surplus Product matching Stitch screenshot.
 */
@Composable
fun AddSurplusProductScreen(state: AppState) {
    var name by remember { mutableStateOf("Assorted Croissant Box") }
    var category by remember { mutableStateOf("bakery") }
    var origPriceText by remember { mutableStateOf("40000") }
    var rescuePriceText by remember { mutableStateOf("18000") }
    var stockText by remember { mutableStateOf("3") }
    var weightText by remember { mutableStateOf("0.45") }
    var pickupStart by remember { mutableStateOf("20:00") }
    var pickupEnd by remember { mutableStateOf("21:30") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val origPrice = origPriceText.toIntOrNull() ?: 0
    val rescuePrice = rescuePriceText.toIntOrNull() ?: 0
    val discountPct = if (origPrice > 0 && rescuePrice < origPrice) {
        (((origPrice - rescuePrice).toDouble() / origPrice) * 100).toInt()
    } else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularBackButton(onClick = { state.navigateBack() })
                Text("Add Surplus Item", style = MaterialTheme.typography.titleLarge)
            }
            Text("Step 1 of 1", style = MaterialTheme.typography.labelSmall)
        }

        // Photo upload placeholder card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LastBiteColors.InputFill)
                .border(1.dp, LastBiteColors.Hairline, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = LastBiteColors.Subtle, modifier = Modifier.size(22.dp))
                Text("Take or upload food photo", style = MaterialTheme.typography.labelSmall)
            }
        }

        Text("Product Name", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; errorMsg = null },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = LastBiteColors.Hairline,
                focusedBorderColor = LastBiteColors.Olive
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Category", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("bakery" to "Bakery", "meals" to "Meals", "drinks" to "Drinks", "produce" to "Produce").forEach { (k, l) ->
                val active = category == k
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) LastBiteColors.Olive else Color.White)
                        .border(1.dp, if (active) LastBiteColors.Olive else LastBiteColors.Hairline, CircleShape)
                        .clickable { category = k }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(l, style = MaterialTheme.typography.labelMedium.copy(color = if (active) Color.White else LastBiteColors.Ink))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Original Price", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(
                    value = origPriceText,
                    onValueChange = { origPriceText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = LastBiteColors.Hairline, focusedBorderColor = LastBiteColors.Olive)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Rescue Price", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(
                    value = rescuePriceText,
                    onValueChange = { rescuePriceText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = LastBiteColors.Hairline, focusedBorderColor = LastBiteColors.Olive)
                )
            }
        }
        if (discountPct > 0) {
            Text(
                "$discountPct% discount applied",
                style = MaterialTheme.typography.labelSmall.copy(color = LastBiteColors.Olive, fontWeight = FontWeight.SemiBold)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Stock Quantity", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = LastBiteColors.Hairline, focusedBorderColor = LastBiteColors.Olive)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Est. Weight per Box", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = LastBiteColors.Hairline, focusedBorderColor = LastBiteColors.Olive)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = LastBiteColors.Muted, modifier = Modifier.size(14.dp))
            Text("Flash Pickup Window", style = MaterialTheme.typography.labelLarge)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Start Time", style = MaterialTheme.typography.labelSmall)
                OutlinedTextField(
                    value = pickupStart,
                    onValueChange = { pickupStart = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = LastBiteColors.Hairline, focusedBorderColor = LastBiteColors.Olive)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("End Time", style = MaterialTheme.typography.labelSmall)
                OutlinedTextField(
                    value = pickupEnd,
                    onValueChange = { pickupEnd = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = LastBiteColors.Hairline, focusedBorderColor = LastBiteColors.Olive)
                )
            }
        }

        errorMsg?.let { Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = LastBiteColors.RejectRed)) }

        Spacer(Modifier.height(6.dp))
        FluidPrimaryButton(
            text = "Publish Surplus Item",
            onClick = {
                state.addSurplusProduct(
                    AddProductRequest(
                        vendorId = "v_roti_cen",
                        name = name,
                        description = "Fresh closing-time batch rescued today.",
                        category = category,
                        originalPriceIdr = origPrice,
                        rescuePriceIdr = rescuePrice,
                        stock = stockText.toIntOrNull() ?: 1,
                        weightKg = weightText.toDoubleOrNull() ?: 0.45,
                        pickupStart = pickupStart,
                        pickupEnd = pickupEnd
                    )
                ).onSuccess { state.navigateTo(Screen.VendorProductDashboard) }
                    .onFailure { errorMsg = it.message }
            },
            shapeRadius = 14.dp
        )
    }
}
