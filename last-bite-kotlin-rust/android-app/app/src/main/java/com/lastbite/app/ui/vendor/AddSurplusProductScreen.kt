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
import androidx.compose.material.icons.rounded.ArrowBackIosNew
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
import com.lastbite.app.ui.components.FluidPrimaryButton
import com.lastbite.app.ui.components.StatusPill

@Composable
fun AddSurplusProductScreen(state: AppState) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("Fresh closing-time batch rescued today.") }
    var category by remember { mutableStateOf("bakery") }
    var origPriceText by remember { mutableStateOf("40000") }
    var rescuePriceText by remember { mutableStateOf("18000") }
    var stockText by remember { mutableStateOf("4") }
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
            .background(LastBiteColors.SurfaceBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(LastBiteColors.CardWhite)
                    .border(1.dp, LastBiteColors.Hairline, CircleShape)
                    .clickable { state.navigateTo(Screen.VendorProductDashboard) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", modifier = Modifier.size(16.dp))
            }
            Column {
                Text("Add Surplus Item", style = MaterialTheme.typography.headlineMedium)
                Text("Step 1 of 1", style = MaterialTheme.typography.bodyMedium)
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; errorMsg = null },
            label = { Text("Product Name") },
            placeholder = { Text("e.g. Cinnamon Brioche Box") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("bakery" to "Bakery", "meals" to "Meals", "drinks" to "Drinks", "produce" to "Produce").forEach { (k, l) ->
                val active = category == k
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) LastBiteColors.Primary else LastBiteColors.CardWhite)
                        .border(1.dp, if (active) LastBiteColors.Primary else LastBiteColors.Hairline, CircleShape)
                        .clickable { category = k }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(l, style = MaterialTheme.typography.labelMedium.copy(color = if (active) Color.White else LastBiteColors.Ink))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = origPriceText,
                onValueChange = { origPriceText = it },
                label = { Text("Original Price (Rp)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = rescuePriceText,
                onValueChange = { rescuePriceText = it },
                label = { Text("Rescue Price (Rp)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        if (discountPct > 0) {
            StatusPill(
                text = "$discountPct% discount applied",
                bgColor = LastBiteColors.SageTint,
                textColor = LastBiteColors.PrimaryPressed
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = stockText,
                onValueChange = { stockText = it },
                label = { Text("Stock Qty") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("Weight / Box (kg)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = pickupStart,
                onValueChange = { pickupStart = it },
                label = { Text("Start Time") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = pickupEnd,
                onValueChange = { pickupEnd = it },
                label = { Text("End Time") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        errorMsg?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = LastBiteColors.RejectRed, fontWeight = FontWeight.Medium))
        }

        FluidPrimaryButton(
            text = "Publish Surplus Item",
            onClick = {
                val req = AddProductRequest(
                    vendorId = "v_roti_cen",
                    name = name,
                    description = description,
                    category = category,
                    originalPriceIdr = origPrice,
                    rescuePriceIdr = rescuePrice,
                    stock = stockText.toIntOrNull() ?: 1,
                    weightKg = weightText.toDoubleOrNull() ?: 0.45,
                    pickupStart = pickupStart,
                    pickupEnd = pickupEnd
                )
                state.addSurplusProduct(req)
                    .onSuccess { state.navigateTo(Screen.VendorProductDashboard) }
                    .onFailure { errorMsg = it.message }
            }
        )
    }
}
