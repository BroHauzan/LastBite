package com.lastbite.app.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** All 14 screens across Auth, Buyer, Vendor, and Admin flows. */
enum class Screen {
    // Auth & Onboarding (4)
    Welcome,
    SignUpSplit,
    MerchantRegistration,
    MerchantPendingVerification,

    // Buyer Flow (6)
    BuyerExploreHome,
    NearbyMapDiscovery,
    BuyerFoodDetail,
    BuyerReservationSummary,
    QrPickupPass,
    Sdgs12ImpactProfile,

    // Vendor Flow (3)
    VendorProductDashboard,
    AddSurplusProduct,
    VendorQrScanner,

    // Admin Flow (1)
    AdminVendorVerification
}

enum class DemoRole(val label: String) {
    Auth("Auth"),
    Buyer("Buyer"),
    Vendor("Vendor"),
    Admin("Admin")
}

class AppState {
    private val json = Json { ignoreUnknownKeys = true }

    // Default coordinate: Alun-Alun Lumajang
    val userLat = -8.1335
    val userLon = 113.2248

    var currentScreen by mutableStateOf(Screen.Welcome)
    var previousScreen by mutableStateOf<Screen?>(null)
    var activeRole by mutableStateOf(DemoRole.Auth)

    var selectedCategory by mutableStateOf("all")
    var searchQuery by mutableStateOf("")
    var radiusKm by mutableDoubleStateOf(3.0)

    var products by mutableStateOf<List<ProductWithDistance>>(emptyList())
    var vendors by mutableStateOf<List<Vendor>>(emptyList())
    var orders by mutableStateOf<List<RescueOrder>>(emptyList())
    var impact by mutableStateOf<ImpactSummary?>(null)

    var selectedProduct by mutableStateOf<ProductWithDistance?>(null)
    var activeOrder by mutableStateOf<RescueOrder?>(null)
    var registeredVendor by mutableStateOf<Vendor?>(null)
    var toastMessage by mutableStateOf<String?>(null)

    // Basket: productId -> quantity
    val basket = mutableStateMapOf<String, Int>()

    init {
        refreshAll()
    }

    fun navigateTo(screen: Screen) {
        previousScreen = currentScreen
        currentScreen = screen
        activeRole = when (screen) {
            Screen.Welcome, Screen.SignUpSplit,
            Screen.MerchantRegistration, Screen.MerchantPendingVerification -> DemoRole.Auth
            Screen.VendorProductDashboard, Screen.AddSurplusProduct,
            Screen.VendorQrScanner -> DemoRole.Vendor
            Screen.AdminVendorVerification -> DemoRole.Admin
            else -> DemoRole.Buyer
        }
    }

    fun switchRole(role: DemoRole) {
        when (role) {
            DemoRole.Auth -> navigateTo(Screen.Welcome)
            DemoRole.Buyer -> navigateTo(Screen.BuyerExploreHome)
            DemoRole.Vendor -> navigateTo(Screen.VendorProductDashboard)
            DemoRole.Admin -> navigateTo(Screen.AdminVendorVerification)
        }
    }

    fun refreshAll() {
        refreshProducts()
        refreshVendors()
        refreshOrders()
        refreshImpact()
        if (activeOrder == null) {
            activeOrder = orders.firstOrNull()
        }
    }

    fun refreshProducts() {
        val catArg = if (selectedCategory == "all") "" else selectedCategory
        val raw = LastBiteNative.queryProductsJson(userLat, userLon, radiusKm, catArg, searchQuery)
        val resp = json.decodeFromString<ApiResponse<List<ProductWithDistance>>>(raw)
        if (resp.ok && resp.data != null) {
            products = resp.data
        }
    }

    fun refreshVendors() {
        val raw = LastBiteNative.getVendorsJson()
        val resp = json.decodeFromString<ApiResponse<List<Vendor>>>(raw)
        if (resp.ok && resp.data != null) {
            vendors = resp.data
            registeredVendor = registeredVendor?.let { current ->
                vendors.find { it.id == current.id } ?: current
            } ?: vendors.firstOrNull()
        }
    }

    fun refreshOrders() {
        val raw = LastBiteNative.getOrdersJson()
        val resp = json.decodeFromString<ApiResponse<List<RescueOrder>>>(raw)
        if (resp.ok && resp.data != null) {
            orders = resp.data
        }
    }

    fun refreshImpact() {
        val raw = LastBiteNative.getImpactJson()
        val resp = json.decodeFromString<ApiResponse<ImpactSummary>>(raw)
        if (resp.ok && resp.data != null) {
            impact = resp.data
        }
    }

    fun addToBasket(productId: String) {
        val current = basket[productId] ?: 0
        val maxStock = products.find { it.id == productId }?.stock ?: 1
        if (current < maxStock) {
            basket[productId] = current + 1
        }
    }

    fun decrementBasket(productId: String) {
        val current = basket[productId] ?: 0
        if (current <= 1) basket.remove(productId) else basket[productId] = current - 1
    }

    fun basketCount(): Int = basket.values.sum()

    fun confirmReservation(): Result<RescueOrder> {
        val reqs = basket.map { ReservationItemRequest(it.key, it.value) }
        val raw = LastBiteNative.createReservationJson(json.encodeToString(reqs))
        val resp = json.decodeFromString<ApiResponse<RescueOrder>>(raw)
        return if (resp.ok && resp.data != null) {
            basket.clear()
            activeOrder = resp.data
            refreshAll()
            Result.success(resp.data)
        } else {
            Result.failure(Exception(resp.error ?: "Reservation failed"))
        }
    }

    fun verifyQrPickup(rawQr: String): Result<RescueOrder> {
        val raw = LastBiteNative.verifyQrPickupJson(rawQr)
        val resp = json.decodeFromString<ApiResponse<RescueOrder>>(raw)
        return if (resp.ok && resp.data != null) {
            activeOrder = resp.data
            refreshAll()
            Result.success(resp.data)
        } else {
            Result.failure(Exception(resp.error ?: "Verification failed"))
        }
    }

    fun addSurplusProduct(req: AddProductRequest): Result<Boolean> {
        val raw = LastBiteNative.addProductJson(json.encodeToString(req))
        val resp = json.decodeFromString<ApiResponse<ProductWithDistance>>(raw)
        return if (resp.ok) {
            refreshProducts()
            Result.success(true)
        } else {
            Result.failure(Exception(resp.error ?: "Failed to publish product"))
        }
    }

    fun toggleProductActive(productId: String) {
        LastBiteNative.toggleProductActiveJson(productId)
        refreshProducts()
    }

    fun registerVendor(req: RegisterVendorRequest): Result<Vendor> {
        val raw = LastBiteNative.registerVendorJson(json.encodeToString(req))
        val resp = json.decodeFromString<ApiResponse<Vendor>>(raw)
        return if (resp.ok && resp.data != null) {
            registeredVendor = resp.data
            refreshVendors()
            Result.success(resp.data)
        } else {
            Result.failure(Exception(resp.error ?: "Registration failed"))
        }
    }

    fun setVendorStatus(vendorId: String, status: String) {
        LastBiteNative.setVendorStatusJson(vendorId, status)
        refreshVendors()
    }
}
