use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "snake_case")]
pub enum FoodCategory {
    Bakery,
    Meals,
    Drinks,
    Produce,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "snake_case")]
pub enum VendorStatus {
    Pending,
    Approved,
    Rejected,
}

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq, Eq)]
#[serde(rename_all = "snake_case")]
pub enum OrderStatus {
    PendingPickup,
    Completed,
    Cancelled,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Vendor {
    pub id: String,
    pub name: String,
    pub category: FoodCategory,
    pub email: String,
    pub address: String,
    pub lat: f64,
    pub lon: f64,
    pub status: VendorStatus,
    pub rating: f32,
    pub monthly_impact_kg: f64,
    pub open_until: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct SurplusProduct {
    pub id: String,
    pub vendor_id: String,
    pub vendor_name: String,
    pub vendor_address: String,
    pub name: String,
    pub description: String,
    pub category: FoodCategory,
    pub original_price_idr: u32,
    pub rescue_price_idr: u32,
    pub stock: u32,
    pub weight_kg: f64,
    pub pickup_start: String,
    pub pickup_end: String,
    pub minutes_left: u32,
    pub lat: f64,
    pub lon: f64,
    pub image_key: String,
    pub active: bool,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct ProductWithDistance {
    #[serde(flatten)]
    pub product: SurplusProduct,
    pub distance_km: f64,
    pub discount_percent: u32,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct OrderItem {
    pub product_id: String,
    pub product_name: String,
    pub vendor_name: String,
    pub quantity: u32,
    pub unit_price_idr: u32,
    pub weight_kg: f64,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct RescueOrder {
    pub id: String,
    pub vendor_id: String,
    pub vendor_name: String,
    pub vendor_address: String,
    pub items: Vec<OrderItem>,
    pub total_idr: u32,
    pub total_saved_idr: u32,
    pub total_weight_kg: f64,
    pub pickup_deadline: String,
    pub minutes_left: u32,
    pub qr_payload: String,
    pub status: OrderStatus,
    pub created_label: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct ImpactSummary {
    pub user_name: String,
    pub user_email: String,
    pub total_food_rescued_kg: f64,
    pub co2_avoided_kg: f64,
    pub pickups_completed: u32,
    pub money_saved_idr: u32,
    pub recent_rescues: Vec<RescueHistoryEntry>,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct RescueHistoryEntry {
    pub vendor_name: String,
    pub date_label: String,
    pub weight_kg: f64,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct ApiResponse<T> {
    pub ok: bool,
    pub data: Option<T>,
    pub error: Option<String>,
}

impl<T> ApiResponse<T> {
    pub fn success(data: T) -> Self {
        Self {
            ok: true,
            data: Some(data),
            error: None,
        }
    }

    pub fn err(msg: impl Into<String>) -> Self {
        Self {
            ok: false,
            data: None,
            error: Some(msg.into()),
        }
    }
}

#[derive(Debug, Clone, Deserialize)]
pub struct ReservationItemRequest {
    pub product_id: String,
    pub quantity: u32,
}

#[derive(Debug, Clone, Deserialize)]
pub struct AddProductRequest {
    pub vendor_id: String,
    pub name: String,
    pub description: String,
    pub category: FoodCategory,
    pub original_price_idr: u32,
    pub rescue_price_idr: u32,
    pub stock: u32,
    pub weight_kg: f64,
    pub pickup_start: String,
    pub pickup_end: String,
}

#[derive(Debug, Clone, Deserialize)]
pub struct RegisterVendorRequest {
    pub name: String,
    pub category: FoodCategory,
    pub email: String,
    pub address: String,
    pub lat: f64,
    pub lon: f64,
}
