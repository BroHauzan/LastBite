package com.lastbite.app.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val ok: Boolean,
    val data: T? = null,
    val error: String? = null
)

@Serializable
data class Vendor(
    val id: String,
    val name: String,
    val category: String,
    val email: String,
    val address: String,
    val lat: Double,
    val lon: Double,
    val status: String, // pending | approved | rejected
    val rating: Float,
    @SerialName("monthly_impact_kg") val monthlyImpactKg: Double,
    @SerialName("open_until") val openUntil: String
)

@Serializable
data class ProductWithDistance(
    val id: String,
    @SerialName("vendor_id") val vendorId: String,
    @SerialName("vendor_name") val vendorName: String,
    @SerialName("vendor_address") val vendorAddress: String,
    val name: String,
    val description: String,
    val category: String,
    @SerialName("original_price_idr") val originalPriceIdr: Int,
    @SerialName("rescue_price_idr") val rescuePriceIdr: Int,
    val stock: Int,
    @SerialName("weight_kg") val weightKg: Double,
    @SerialName("pickup_start") val pickupStart: String,
    @SerialName("pickup_end") val pickupEnd: String,
    @SerialName("minutes_left") val minutesLeft: Int,
    val lat: Double,
    val lon: Double,
    @SerialName("image_key") val imageKey: String,
    val active: Boolean,
    @SerialName("distance_km") val distanceKm: Double,
    @SerialName("discount_percent") val discountPercent: Int
)

@Serializable
data class OrderItem(
    @SerialName("product_id") val productId: String,
    @SerialName("product_name") val productName: String,
    @SerialName("vendor_name") val vendorName: String,
    val quantity: Int,
    @SerialName("unit_price_idr") val unitPriceIdr: Int,
    @SerialName("weight_kg") val weightKg: Double
)

@Serializable
data class RescueOrder(
    val id: String,
    @SerialName("vendor_id") val vendorId: String,
    @SerialName("vendor_name") val vendorName: String,
    @SerialName("vendor_address") val vendorAddress: String,
    val items: List<OrderItem>,
    @SerialName("total_idr") val totalIdr: Int,
    @SerialName("total_saved_idr") val totalSavedIdr: Int,
    @SerialName("total_weight_kg") val totalWeightKg: Double,
    @SerialName("pickup_deadline") val pickupDeadline: String,
    @SerialName("minutes_left") val minutesLeft: Int,
    @SerialName("qr_payload") val qrPayload: String,
    val status: String, // pending_pickup | completed | cancelled
    @SerialName("created_label") val createdLabel: String
)

@Serializable
data class RescueHistoryEntry(
    @SerialName("vendor_name") val vendorName: String,
    @SerialName("date_label") val dateLabel: String,
    @SerialName("weight_kg") val weightKg: Double
)

@Serializable
data class ImpactSummary(
    @SerialName("user_name") val userName: String,
    @SerialName("user_email") val userEmail: String,
    @SerialName("total_food_rescued_kg") val totalFoodRescuedKg: Double,
    @SerialName("co2_avoided_kg") val co2AvoidedKg: Double,
    @SerialName("pickups_completed") val pickupsCompleted: Int,
    @SerialName("money_saved_idr") val moneySavedIdr: Int,
    @SerialName("recent_rescues") val recentRescues: List<RescueHistoryEntry>
)

@Serializable
data class ReservationItemRequest(
    @SerialName("product_id") val productId: String,
    val quantity: Int
)

@Serializable
data class AddProductRequest(
    @SerialName("vendor_id") val vendorId: String,
    val name: String,
    val description: String,
    val category: String,
    @SerialName("original_price_idr") val originalPriceIdr: Int,
    @SerialName("rescue_price_idr") val rescuePriceIdr: Int,
    val stock: Int,
    @SerialName("weight_kg") val weightKg: Double,
    @SerialName("pickup_start") val pickupStart: String,
    @SerialName("pickup_end") val pickupEnd: String
)

@Serializable
data class RegisterVendorRequest(
    val name: String,
    val category: String,
    val email: String,
    val address: String,
    val lat: Double,
    val lon: Double
)

fun formatIdrShort(amount: Int): String = if (amount >= 1000) "${amount / 1000}k" else "Rp $amount"
fun formatIdrFull(amount: Int): String = "Rp %,d".format(amount).replace(',', '.')
