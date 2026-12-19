package com.lastbite.app.core

/**
 * Direct JNI bridge to `liblastbite_core.so` (Rust core engine).
 * All business logic (Haversine geo filtering, atomic stock reservation,
 * QR Pickup Pass payload generation/verification, SDGs 12 impact math)
 * executes natively in memory-safe Rust.
 */
object LastBiteNative {
    init {
        System.loadLibrary("lastbite_core")
    }

    external fun queryProductsJson(
        userLat: Double,
        userLon: Double,
        radiusKm: Double,
        category: String,
        search: String
    ): String

    external fun getVendorsJson(): String
    external fun getOrdersJson(): String
    external fun getImpactJson(): String
    external fun createReservationJson(itemsJson: String): String
    external fun verifyQrPickupJson(rawQr: String): String
    external fun addProductJson(payloadJson: String): String
    external fun toggleProductActiveJson(productId: String): String
    external fun registerVendorJson(payloadJson: String): String
    external fun setVendorStatusJson(vendorId: String, statusStr: String): String
}
