use crate::geo::haversine_km;
use crate::models::{
    AddProductRequest, FoodCategory, ImpactSummary, OrderItem, OrderStatus, ProductWithDistance,
    RegisterVendorRequest, RescueHistoryEntry, RescueOrder, ReservationItemRequest,
    SurplusProduct, Vendor, VendorStatus,
};
use crate::qr::{build_qr_payload, extract_order_id};

pub const DEFAULT_LAT: f64 = -8.1335;
pub const DEFAULT_LON: f64 = 113.2248;
/// Average kg CO2 equivalent avoided per kg of food waste rescued (SDG 12 benchmark).
const CO2_PER_KG_FOOD: f64 = 2.5;

pub struct AppStore {
    pub vendors: Vec<Vendor>,
    pub products: Vec<SurplusProduct>,
    pub orders: Vec<RescueOrder>,
    pub impact: ImpactSummary,
    next_order_num: u32,
    next_product_num: u32,
    next_vendor_num: u32,
}

impl Default for AppStore {
    fn default() -> Self {
        Self::seeded()
    }
}

impl AppStore {
    pub fn seeded() -> Self {
        let vendors = vec![
            Vendor {
                id: "v_roti_cen".into(),
                name: "Roti Cen Bakery".into(),
                category: FoodCategory::Bakery,
                email: "owner@roticen.id".into(),
                address: "Jl. PB Sudirman No. 12, Lumajang".into(),
                lat: -8.1372,
                lon: 113.2295,
                status: VendorStatus::Pending,
                rating: 4.9,
                monthly_impact_kg: 18.5,
                open_until: "21:30".into(),
            },
            Vendor {
                id: "v_mbak_sari".into(),
                name: "Warung Mbak Sari".into(),
                category: FoodCategory::Meals,
                email: "sari.kitchen@gmail.com".into(),
                address: "Jl. Ahmad Yani No. 28, Lumajang".into(),
                lat: -8.1398,
                lon: 113.2312,
                status: VendorStatus::Pending,
                rating: 4.8,
                monthly_impact_kg: 14.2,
                open_until: "21:00".into(),
            },
            Vendor {
                id: "v_kopi_senja".into(),
                name: "Kopi Senja Lumajang".into(),
                category: FoodCategory::Drinks,
                email: "halo@kopisenja.id".into(),
                address: "Jl. Alun-Alun Timur No. 5, Lumajang".into(),
                lat: -8.1348,
                lon: 113.2270,
                status: VendorStatus::Pending,
                rating: 4.7,
                monthly_impact_kg: 9.4,
                open_until: "22:00".into(),
            },
            Vendor {
                id: "v_warung_sehat".into(),
                name: "Warung Sehat".into(),
                category: FoodCategory::Produce,
                email: "team@warungsehat.id".into(),
                address: "Jl. Basuki Rahmat No. 19, Lumajang".into(),
                lat: -8.1282,
                lon: 113.2215,
                status: VendorStatus::Approved,
                rating: 4.8,
                monthly_impact_kg: 22.1,
                open_until: "20:45".into(),
            },
        ];

        let products = vec![
            SurplusProduct {
                id: "p_croissant".into(),
                vendor_id: "v_roti_cen".into(),
                vendor_name: "Roti Cen Bakery".into(),
                vendor_address: "Jl. PB Sudirman No. 12".into(),
                name: "Assorted Croissant Box".into(),
                description: "Freshly baked butter croissants and spiced cinnamon rolls from today's batch, rescued before closing time.".into(),
                category: FoodCategory::Bakery,
                original_price_idr: 40_000,
                rescue_price_idr: 18_000,
                stock: 3,
                weight_kg: 0.45,
                pickup_start: "20:00".into(),
                pickup_end: "21:30".into(),
                minutes_left: 42,
                lat: -8.1372,
                lon: 113.2295,
                image_key: "food_croissant".into(),
                active: true,
            },
            SurplusProduct {
                id: "p_pandan".into(),
                vendor_id: "v_roti_cen".into(),
                vendor_name: "Roti Cen Bakery".into(),
                vendor_address: "Jl. PB Sudirman No. 12".into(),
                name: "Pandan Sponge Box".into(),
                description: "Soft fragrant pandan sponge slices and coconut custard buns baked fresh this morning.".into(),
                category: FoodCategory::Bakery,
                original_price_idr: 34_000,
                rescue_price_idr: 15_000,
                stock: 2,
                weight_kg: 0.40,
                pickup_start: "20:00".into(),
                pickup_end: "21:30".into(),
                minutes_left: 42,
                lat: -8.1372,
                lon: 113.2295,
                image_key: "food_pandan".into(),
                active: true,
            },
            SurplusProduct {
                id: "p_chicken".into(),
                vendor_id: "v_mbak_sari".into(),
                vendor_name: "Warung Mbak Sari".into(),
                vendor_address: "Jl. Ahmad Yani No. 28".into(),
                name: "Honey Grilled Chicken".into(),
                description: "Char-grilled honey glazed chicken thigh with warm steamed rice and house sambal.".into(),
                category: FoodCategory::Meals,
                original_price_idr: 35_000,
                rescue_price_idr: 15_000,
                stock: 4,
                weight_kg: 0.50,
                pickup_start: "19:30".into(),
                pickup_end: "21:00".into(),
                minutes_left: 28,
                lat: -8.1398,
                lon: 113.2312,
                image_key: "food_chicken".into(),
                active: true,
            },
            SurplusProduct {
                id: "p_teriyaki".into(),
                vendor_id: "v_kopi_senja".into(),
                vendor_name: "Kopi Senja Lumajang".into(),
                vendor_address: "Jl. Alun-Alun Timur No. 5".into(),
                name: "Sesame Teriyaki Bowl".into(),
                description: "Savory roasted sesame teriyaki rice bowl topped with crisp greens and soft egg.".into(),
                category: FoodCategory::Meals,
                original_price_idr: 48_000,
                rescue_price_idr: 22_000,
                stock: 2,
                weight_kg: 0.48,
                pickup_start: "19:45".into(),
                pickup_end: "20:45".into(),
                minutes_left: 19,
                lat: -8.1348,
                lon: 113.2270,
                image_key: "food_teriyaki".into(),
                active: true,
            },
            SurplusProduct {
                id: "p_latte".into(),
                vendor_id: "v_kopi_senja".into(),
                vendor_name: "Kopi Senja Lumajang".into(),
                vendor_address: "Jl. Alun-Alun Timur No. 5".into(),
                name: "Iced Palm Sugar Latte".into(),
                description: "Small-batch espresso layered with fresh milk and organic Lumajang palm sugar.".into(),
                category: FoodCategory::Drinks,
                original_price_idr: 26_000,
                rescue_price_idr: 12_000,
                stock: 5,
                weight_kg: 0.32,
                pickup_start: "20:00".into(),
                pickup_end: "22:00".into(),
                minutes_left: 65,
                lat: -8.1348,
                lon: 113.2270,
                image_key: "food_latte".into(),
                active: true,
            },
            SurplusProduct {
                id: "p_salad".into(),
                vendor_id: "v_warung_sehat".into(),
                vendor_name: "Warung Sehat".into(),
                vendor_address: "Jl. Basuki Rahmat No. 19".into(),
                name: "Fresh Harvest Produce Bag".into(),
                description: "Curated bag of ripe local greens, cherry tomatoes, and seasonal fruit ready for tonight's dinner.".into(),
                category: FoodCategory::Produce,
                original_price_idr: 38_000,
                rescue_price_idr: 16_000,
                stock: 3,
                weight_kg: 0.90,
                pickup_start: "19:00".into(),
                pickup_end: "20:45".into(),
                minutes_left: 34,
                lat: -8.1282,
                lon: 113.2215,
                image_key: "food_salad".into(),
                active: true,
            },
        ];

        let seed_order_id = "#LB-2048".to_string();
        let orders = vec![RescueOrder {
            id: seed_order_id.clone(),
            vendor_id: "v_roti_cen".into(),
            vendor_name: "Roti Cen Bakery".into(),
            vendor_address: "Jl. PB Sudirman No. 12".into(),
            items: vec![
                OrderItem {
                    product_id: "p_croissant".into(),
                    product_name: "Assorted Croissant Box".into(),
                    vendor_name: "Roti Cen Bakery".into(),
                    quantity: 1,
                    unit_price_idr: 18_000,
                    weight_kg: 0.45,
                },
                OrderItem {
                    product_id: "p_pandan".into(),
                    product_name: "Pandan Sponge Box".into(),
                    vendor_name: "Roti Cen Bakery".into(),
                    quantity: 1,
                    unit_price_idr: 15_000,
                    weight_kg: 0.40,
                },
            ],
            total_idr: 33_000,
            total_saved_idr: 41_000,
            total_weight_kg: 0.85,
            pickup_deadline: "21:30".into(),
            minutes_left: 42,
            qr_payload: build_qr_payload(&seed_order_id, 33_000, "v_roti_cen"),
            status: OrderStatus::PendingPickup,
            created_label: "Today, 20:48".into(),
        }];

        let impact = ImpactSummary {
            user_name: "Alya Rahman".into(),
            user_email: "user@gmail.com".into(),
            total_food_rescued_kg: 4.25,
            co2_avoided_kg: round2(4.25 * CO2_PER_KG_FOOD),
            pickups_completed: 9,
            money_saved_idr: 185_000,
            recent_rescues: vec![
                RescueHistoryEntry {
                    vendor_name: "Roti Cen Bakery".into(),
                    date_label: "Yesterday, 20:45".into(),
                    weight_kg: 0.85,
                },
                RescueHistoryEntry {
                    vendor_name: "Warung Sehat".into(),
                    date_label: "8 Dec, 21:10".into(),
                    weight_kg: 0.60,
                },
                RescueHistoryEntry {
                    vendor_name: "Kopi Senja".into(),
                    date_label: "5 Dec, 20:30".into(),
                    weight_kg: 0.40,
                },
            ],
        };

        Self {
            vendors,
            products,
            orders,
            impact,
            next_order_num: 2049,
            next_product_num: 100,
            next_vendor_num: 100,
        }
    }

    pub fn query_products(
        &self,
        user_lat: f64,
        user_lon: f64,
        radius_km: f64,
        category: Option<FoodCategory>,
        search: Option<&str>,
    ) -> Vec<ProductWithDistance> {
        let needle = search.map(|s| s.trim().to_lowercase()).filter(|s| !s.is_empty());

        let mut list: Vec<ProductWithDistance> = self
            .products
            .iter()
            .filter(|p| p.active && p.stock > 0)
            .filter(|p| category.as_ref().map_or(true, |c| &p.category == c))
            .filter(|p| {
                needle.as_ref().map_or(true, |q| {
                    p.name.to_lowercase().contains(q)
                        || p.vendor_name.to_lowercase().contains(q)
                        || p.description.to_lowercase().contains(q)
                })
            })
            .map(|p| {
                let distance_km = haversine_km(user_lat, user_lon, p.lat, p.lon);
                let discount_percent = if p.original_price_idr > 0 {
                    (((p.original_price_idr.saturating_sub(p.rescue_price_idr)) as f64
                        / p.original_price_idr as f64)
                        * 100.0)
                        .round() as u32
                } else {
                    0
                };
                ProductWithDistance {
                    product: p.clone(),
                    distance_km,
                    discount_percent,
                }
            })
            .filter(|item| item.distance_km <= radius_km)
            .collect();

        list.sort_by(|a, b| {
            a.distance_km
                .partial_cmp(&b.distance_km)
                .unwrap_or(std::cmp::Ordering::Equal)
        });
        list
    }

    pub fn create_reservation(
        &mut self,
        requests: &[ReservationItemRequest],
    ) -> Result<RescueOrder, String> {
        if requests.is_empty() {
            return Err("Your basket is empty.".into());
        }

        // First pass: validate stock atomically before mutating anything.
        for req in requests {
            if req.quantity == 0 {
                return Err("Quantity must be at least 1.".into());
            }
            let product = self
                .products
                .iter()
                .find(|p| p.id == req.product_id)
                .ok_or_else(|| format!("Product '{}' not found.", req.product_id))?;
            if !product.active {
                return Err(format!("'{}' is currently unavailable.", product.name));
            }
            if product.stock < req.quantity {
                return Err(format!(
                    "Only {} left for '{}'.",
                    product.stock, product.name
                ));
            }
        }

        let mut items = Vec::with_capacity(requests.len());
        let mut total_idr = 0u32;
        let mut total_saved_idr = 0u32;
        let mut total_weight_kg = 0.0f64;
        let mut vendor_id = String::new();
        let mut vendor_name = String::new();
        let mut vendor_address = String::new();
        let mut pickup_deadline = String::new();
        let mut minutes_left = 45u32;

        // Second pass: decrement stock & construct order items.
        for req in requests {
            let p = self
                .products
                .iter_mut()
                .find(|p| p.id == req.product_id)
                .unwrap();
            p.stock -= req.quantity;
            if vendor_id.is_empty() {
                vendor_id = p.vendor_id.clone();
                vendor_name = p.vendor_name.clone();
                vendor_address = p.vendor_address.clone();
                pickup_deadline = p.pickup_end.clone();
                minutes_left = p.minutes_left;
            }
            total_idr += p.rescue_price_idr * req.quantity;
            total_saved_idr += p.original_price_idr.saturating_sub(p.rescue_price_idr) * req.quantity;
            total_weight_kg += p.weight_kg * f64::from(req.quantity);

            items.push(OrderItem {
                product_id: p.id.clone(),
                product_name: p.name.clone(),
                vendor_name: p.vendor_name.clone(),
                quantity: req.quantity,
                unit_price_idr: p.rescue_price_idr,
                weight_kg: p.weight_kg,
            });
        }

        let id = format!("#LB-{}", self.next_order_num);
        self.next_order_num += 1;

        let qr_payload = build_qr_payload(&id, total_idr, &vendor_id);
        let order = RescueOrder {
            id,
            vendor_id,
            vendor_name,
            vendor_address,
            items,
            total_idr,
            total_saved_idr,
            total_weight_kg: round2(total_weight_kg),
            pickup_deadline,
            minutes_left,
            qr_payload,
            status: OrderStatus::PendingPickup,
            created_label: "Just now".into(),
        };

        self.orders.insert(0, order.clone());
        Ok(order)
    }

    pub fn verify_and_complete_qr(&mut self, raw_qr: &str) -> Result<RescueOrder, String> {
        let order_id = extract_order_id(raw_qr)
            .ok_or_else(|| "Invalid QR Pickup Pass format.".to_string())?;

        let order = self
            .orders
            .iter_mut()
            .find(|o| o.id.eq_ignore_ascii_case(&order_id))
            .ok_or_else(|| format!("Order {order_id} not found."))?;

        if order.status == OrderStatus::Completed {
            return Err(format!("Order {} was already picked up.", order.id));
        }
        if order.status == OrderStatus::Cancelled {
            return Err(format!("Order {} was cancelled.", order.id));
        }

        order.status = OrderStatus::Completed;
        let completed = order.clone();

        // Update SDG 12 Impact Tracker atomically.
        self.impact.total_food_rescued_kg =
            round2(self.impact.total_food_rescued_kg + completed.total_weight_kg);
        self.impact.co2_avoided_kg =
            round2(self.impact.total_food_rescued_kg * CO2_PER_KG_FOOD);
        self.impact.pickups_completed += 1;
        self.impact.money_saved_idr += completed.total_saved_idr;
        self.impact.recent_rescues.insert(
            0,
            RescueHistoryEntry {
                vendor_name: completed.vendor_name.clone(),
                date_label: "Just now".into(),
                weight_kg: completed.total_weight_kg,
            },
        );

        if let Some(vendor) = self.vendors.iter_mut().find(|v| v.id == completed.vendor_id) {
            vendor.monthly_impact_kg = round2(vendor.monthly_impact_kg + completed.total_weight_kg);
        }

        Ok(completed)
    }

    pub fn add_product(&mut self, req: AddProductRequest) -> Result<SurplusProduct, String> {
        if req.name.trim().is_empty() {
            return Err("Product name cannot be empty.".into());
        }
        if req.rescue_price_idr >= req.original_price_idr {
            return Err("Rescue price must be lower than original price.".into());
        }
        if req.stock == 0 {
            return Err("Stock quantity must be at least 1.".into());
        }

        let vendor = self
            .vendors
            .iter()
            .find(|v| v.id == req.vendor_id)
            .cloned()
            .ok_or_else(|| "Vendor not found.".to_string())?;

        let image_key = match req.category {
            FoodCategory::Bakery => "food_croissant",
            FoodCategory::Meals => "food_chicken",
            FoodCategory::Drinks => "food_latte",
            FoodCategory::Produce => "food_salad",
        }
        .to_string();

        let id = format!("p_custom_{}", self.next_product_num);
        self.next_product_num += 1;

        let product = SurplusProduct {
            id,
            vendor_id: vendor.id,
            vendor_name: vendor.name,
            vendor_address: vendor.address,
            name: req.name.trim().to_string(),
            description: req.description.trim().to_string(),
            category: req.category,
            original_price_idr: req.original_price_idr,
            rescue_price_idr: req.rescue_price_idr,
            stock: req.stock,
            weight_kg: round2(req.weight_kg.max(0.1)),
            pickup_start: req.pickup_start,
            pickup_end: req.pickup_end,
            minutes_left: 55,
            lat: vendor.lat,
            lon: vendor.lon,
            image_key,
            active: true,
        };

        self.products.insert(0, product.clone());
        Ok(product)
    }

    pub fn toggle_product_active(&mut self, product_id: &str) -> Result<SurplusProduct, String> {
        let p = self
            .products
            .iter_mut()
            .find(|p| p.id == product_id)
            .ok_or_else(|| "Product not found.".to_string())?;
        p.active = !p.active;
        Ok(p.clone())
    }

    pub fn register_vendor(&mut self, req: RegisterVendorRequest) -> Result<Vendor, String> {
        if req.name.trim().is_empty() || req.email.trim().is_empty() {
            return Err("Business name and email are required.".into());
        }
        let id = format!("v_custom_{}", self.next_vendor_num);
        self.next_vendor_num += 1;

        let vendor = Vendor {
            id,
            name: req.name.trim().to_string(),
            category: req.category,
            email: req.email.trim().to_string(),
            address: req.address.trim().to_string(),
            lat: req.lat,
            lon: req.lon,
            status: VendorStatus::Pending,
            rating: 5.0,
            monthly_impact_kg: 0.0,
            open_until: "21:00".into(),
        };
        self.vendors.insert(0, vendor.clone());
        Ok(vendor)
    }

    pub fn set_vendor_status(
        &mut self,
        vendor_id: &str,
        status: VendorStatus,
    ) -> Result<Vendor, String> {
        let v = self
            .vendors
            .iter_mut()
            .find(|v| v.id == vendor_id)
            .ok_or_else(|| "Vendor not found.".to_string())?;
        v.status = status;
        Ok(v.clone())
    }
}

fn round2(val: f64) -> f64 {
    (val * 100.0).round() / 100.0
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn query_products_filters_by_category_and_radius() {
        let store = AppStore::seeded();
        let bakery = store.query_products(
            DEFAULT_LAT,
            DEFAULT_LON,
            3.0,
            Some(FoodCategory::Bakery),
            None,
        );
        assert_eq!(bakery.len(), 2);
        assert!(bakery[0].discount_percent >= 50);
    }

    #[test]
    fn atomic_reservation_decrements_stock_and_builds_qr() {
        let mut store = AppStore::seeded();
        let initial_stock = store
            .products
            .iter()
            .find(|p| p.id == "p_croissant")
            .unwrap()
            .stock;

        let order = store
            .create_reservation(&[ReservationItemRequest {
                product_id: "p_croissant".into(),
                quantity: 2,
            }])
            .expect("reservation should succeed");

        let after_stock = store
            .products
            .iter()
            .find(|p| p.id == "p_croissant")
            .unwrap()
            .stock;

        assert_eq!(after_stock, initial_stock - 2);
        assert_eq!(order.total_idr, 36_000);
        assert!(order.qr_payload.contains(&order.id));
    }

    #[test]
    fn overselling_is_rejected_without_mutating_stock() {
        let mut store = AppStore::seeded();
        let err = store
            .create_reservation(&[ReservationItemRequest {
                product_id: "p_pandan".into(),
                quantity: 99,
            }])
            .unwrap_err();
        assert!(err.contains("Only"));
        assert_eq!(
            store
                .products
                .iter()
                .find(|p| p.id == "p_pandan")
                .unwrap()
                .stock,
            2
        );
    }

    #[test]
    fn qr_verification_updates_sdg12_impact_once() {
        let mut store = AppStore::seeded();
        let before_kg = store.impact.total_food_rescued_kg;
        let completed = store
            .verify_and_complete_qr("#LB-2048")
            .expect("first verification succeeds");
        assert_eq!(completed.status, OrderStatus::Completed);
        assert!(store.impact.total_food_rescued_kg > before_kg);

        // Second scan of same QR must fail
        assert!(store.verify_and_complete_qr("#LB-2048").is_err());
    }

    #[test]
    fn admin_vendor_status_transition() {
        let mut store = AppStore::seeded();
        let updated = store
            .set_vendor_status("v_roti_cen", VendorStatus::Approved)
            .expect("should approve");
        assert_eq!(updated.status, VendorStatus::Approved);
    }
}
