pub mod geo;
pub mod models;
pub mod qr;
pub mod store;

use std::panic::{catch_unwind, AssertUnwindSafe};
use std::sync::{Mutex, OnceLock};

use jni::objects::{JClass, JString};
use jni::sys::{jdouble, jstring};
use jni::JNIEnv;
use serde::Serialize;

use crate::models::{
    AddProductRequest, ApiResponse, FoodCategory, RegisterVendorRequest, ReservationItemRequest,
    VendorStatus,
};
use crate::store::AppStore;

static STORE: OnceLock<Mutex<AppStore>> = OnceLock::new();

fn store() -> &'static Mutex<AppStore> {
    STORE.get_or_init(|| Mutex::new(AppStore::seeded()))
}

fn to_json<T: Serialize>(resp: ApiResponse<T>) -> String {
    serde_json::to_string(&resp)
        .unwrap_or_else(|_| r#"{"ok":false,"data":null,"error":"serialization_error"}"#.to_string())
}

fn return_jstring(env: &mut JNIEnv, json: String) -> jstring {
    env.new_string(json)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

fn get_string(env: &mut JNIEnv, input: &JString) -> Result<String, String> {
    if input.is_null() {
        return Ok(String::new());
    }
    env.get_string(input)
        .map(|s| s.into())
        .map_err(|e| format!("Invalid JNI string: {e}"))
}

fn parse_category(raw: &str) -> Option<FoodCategory> {
    match raw.trim().to_lowercase().as_str() {
        "bakery" => Some(FoodCategory::Bakery),
        "meals" => Some(FoodCategory::Meals),
        "drinks" | "beverages" => Some(FoodCategory::Drinks),
        "produce" => Some(FoodCategory::Produce),
        _ => None,
    }
}

fn parse_vendor_status(raw: &str) -> Result<VendorStatus, String> {
    match raw.trim().to_lowercase().as_str() {
        "pending" => Ok(VendorStatus::Pending),
        "approved" => Ok(VendorStatus::Approved),
        "rejected" => Ok(VendorStatus::Rejected),
        other => Err(format!("Unknown vendor status: {other}")),
    }
}

fn guard_json<F>(f: F) -> String
where
    F: FnOnce() -> String,
{
    catch_unwind(AssertUnwindSafe(f)).unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"error":"internal_rust_panic"}"#.to_string()
    })
}

// ---------------------------------------------------------------------------
// JNI Exports for com.lastbite.app.core.LastBiteNative
// ---------------------------------------------------------------------------

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_queryProductsJson(
    mut env: JNIEnv,
    _class: JClass,
    user_lat: jdouble,
    user_lon: jdouble,
    radius_km: jdouble,
    category: JString,
    search: JString,
) -> jstring {
    let json = guard_json(|| {
        let cat = get_string(&mut env, &category).ok().and_then(|s| parse_category(&s));
        let query = get_string(&mut env, &search).ok();
        let guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        let items = guard.query_products(user_lat, user_lon, radius_km, cat, query.as_deref());
        to_json(ApiResponse::success(items))
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_getVendorsJson(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let json = guard_json(|| {
        let guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        to_json(ApiResponse::success(guard.vendors.clone()))
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_getOrdersJson(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let json = guard_json(|| {
        let guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        to_json(ApiResponse::success(guard.orders.clone()))
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_getImpactJson(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let json = guard_json(|| {
        let guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        to_json(ApiResponse::success(guard.impact.clone()))
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_createReservationJson(
    mut env: JNIEnv,
    _class: JClass,
    items_json: JString,
) -> jstring {
    let json = guard_json(|| {
        let raw = match get_string(&mut env, &items_json) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let reqs: Vec<ReservationItemRequest> = match serde_json::from_str(&raw) {
            Ok(r) => r,
            Err(e) => return to_json(ApiResponse::<()>::err(format!("Invalid JSON: {e}"))),
        };
        let mut guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        match guard.create_reservation(&reqs) {
            Ok(order) => to_json(ApiResponse::success(order)),
            Err(e) => to_json(ApiResponse::<()>::err(e)),
        }
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_verifyQrPickupJson(
    mut env: JNIEnv,
    _class: JClass,
    raw_qr: JString,
) -> jstring {
    let json = guard_json(|| {
        let qr_str = match get_string(&mut env, &raw_qr) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let mut guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        match guard.verify_and_complete_qr(&qr_str) {
            Ok(order) => to_json(ApiResponse::success(order)),
            Err(e) => to_json(ApiResponse::<()>::err(e)),
        }
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_addProductJson(
    mut env: JNIEnv,
    _class: JClass,
    payload_json: JString,
) -> jstring {
    let json = guard_json(|| {
        let raw = match get_string(&mut env, &payload_json) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let req: AddProductRequest = match serde_json::from_str(&raw) {
            Ok(r) => r,
            Err(e) => return to_json(ApiResponse::<()>::err(format!("Invalid JSON: {e}"))),
        };
        let mut guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        match guard.add_product(req) {
            Ok(p) => to_json(ApiResponse::success(p)),
            Err(e) => to_json(ApiResponse::<()>::err(e)),
        }
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_toggleProductActiveJson(
    mut env: JNIEnv,
    _class: JClass,
    product_id: JString,
) -> jstring {
    let json = guard_json(|| {
        let id = match get_string(&mut env, &product_id) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let mut guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        match guard.toggle_product_active(&id) {
            Ok(p) => to_json(ApiResponse::success(p)),
            Err(e) => to_json(ApiResponse::<()>::err(e)),
        }
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_registerVendorJson(
    mut env: JNIEnv,
    _class: JClass,
    payload_json: JString,
) -> jstring {
    let json = guard_json(|| {
        let raw = match get_string(&mut env, &payload_json) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let req: RegisterVendorRequest = match serde_json::from_str(&raw) {
            Ok(r) => r,
            Err(e) => return to_json(ApiResponse::<()>::err(format!("Invalid JSON: {e}"))),
        };
        let mut guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        match guard.register_vendor(req) {
            Ok(v) => to_json(ApiResponse::success(v)),
            Err(e) => to_json(ApiResponse::<()>::err(e)),
        }
    });
    return_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_lastbite_app_core_LastBiteNative_setVendorStatusJson(
    mut env: JNIEnv,
    _class: JClass,
    vendor_id: JString,
    status_str: JString,
) -> jstring {
    let json = guard_json(|| {
        let id = match get_string(&mut env, &vendor_id) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let raw_status = match get_string(&mut env, &status_str) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let status = match parse_vendor_status(&raw_status) {
            Ok(s) => s,
            Err(e) => return to_json(ApiResponse::<()>::err(e)),
        };
        let mut guard = match store().lock() {
            Ok(g) => g,
            Err(_) => return to_json(ApiResponse::<()>::err("Store lock poisoned")),
        };
        match guard.set_vendor_status(&id, status) {
            Ok(v) => to_json(ApiResponse::success(v)),
            Err(e) => to_json(ApiResponse::<()>::err(e)),
        }
    });
    return_jstring(&mut env, json)
}
