# Last Bite — Kotlin (Jetpack Compose) + Rust Core (JNI)

Aplikasi mobile food rescue (**SDG 12**) dengan **14 layar lengkap** (Auth, Buyer, Vendor, Admin), logika inti **Rust memory-safe**, dan sistem animasi **Apple-style fluid physics** berdasarkan *WWDC Designing Fluid Interfaces*.

## Arsitektur

- **`lastbite-core/` (Rust JNI Library — `481 KB` release stripped)**
  - `src/geo.rs` — Kalkulasi jarak GPS **Haversine** dan filter radius.
  - `src/store.rs` — Local store thread-safe dengan seed data Lumajang, reservasi atomik (mencegah overselling), manajemen stok, dan **SDGs 12 Impact Tracker**.
  - `src/qr.rs` — Generator & parser payload **QR Pickup Pass** (Cash on Pickup, checksum FNV-1a).
  - `src/lib.rs` — Panic-safe JNI bridge (`catch_unwind`) ke `com.lastbite.app.core.LastBiteNative`.
  - Release profile: `opt-level = "z"`, `lto = true`, `codegen-units = 1`, `strip = true`, `panic = "abort"`.
  - **Unit test:** `9/9 PASSED` (`cargo test`).

- **`android-app/` (Native Kotlin + Jetpack Compose)**
  - **Motion System (`motion/MotionTokens.kt` & `FluidModifiers.kt`)**
    - Spring `(damping, response)` ala Apple: default `dampingRatio = 1.0f` (critically damped, tanpa bounce berlebihan), dan `0.8f` khusus untuk release momentum/flick.
    - **Momentum projection** eksponensial Apple: `current + (v / 1000) * d / (1 - d)`.
    - **Rubber-banding** di batas drag pada draggable preview sheet (`NearbyMapDiscoveryScreen`).
    - **Instant pointer-down press feedback** (`scale = 0.965f` langsung saat disentuh, bukan menunggu release).
    - **Optical typography** (tracking negatif pada display heading, normal pada body, positif tipis pada label kecil).
    - **Translucent frosted bottom navigation** + **haptic harmony** + dukungan **`ANIMATOR_DURATION_SCALE` (reduced motion)**.
  - **Aset gambar** diekstrak & dioptimalkan dari desain Stitch (`~22 MB` → `~1.0 MB`).
  - **QR Code asli** dirender via `zxing-core` dari payload Rust.
  - **Floating Demo Role Switcher** di pojok kanan atas untuk pindah instan antara **Auth / Buyer / Vendor / Admin**.

## Daftar 14 Layar

1. Welcome (`WelcomeScreen`)
2. Sign Up Split `Buyer | Vendor` (`SignUpSplitScreen`)
3. Merchant Partner Registration (`MerchantRegistrationScreen`)
4. Merchant Pending Verification (`MerchantPendingVerificationScreen`)
5. Buyer Explore Home Discovery (`BuyerExploreHomeScreen`)
6. Nearby Map Discovery (`NearbyMapDiscoveryScreen`)
7. Buyer Food Detail Editorial (`BuyerFoodDetailScreen`)
8. Buyer Reservation Summary (`BuyerReservationSummaryScreen`)
9. QR Pickup Pass (`QrPickupPassScreen`)
10. SDGs 12 Impact Profile (`Sdgs12ImpactProfileScreen`)
11. Vendor Product Dashboard (`VendorProductDashboardScreen`)
12. Add Surplus Product (`AddSurplusProductScreen`)
13. Vendor QR Scanner & Cash Verification (`VendorQrScannerScreen`)
14. Admin Vendor Verification (`AdminVendorVerificationScreen`)

## Cara Build APK

> **Catatan:** Android SDK & NDK tidak terpasang di sandbox ini, sehingga file `.apk` belum dikompilasi langsung di environment ini. `lastbite-core` sudah terverifikasi `cargo test` (9/9 pass) dan `cargo build --release` (`481 KB`).

### Opsi A — Otomatis via GitHub Actions (Paling Mudah)
1. Upload/push isi folder ini ke repository GitHub baru.
2. Buka tab **Actions** → pilih **Build Last Bite APK (Kotlin + Rust)** → klik **Run workflow**.
3. Setelah selesai, download artifact **`LastBite-APK`** yang berisi `app-release.apk`.

### Opsi B — Build Lokal (Linux / macOS)
Pastikan Android SDK, NDK, Java 17, Gradle, dan Rust sudah terpasang, lalu jalankan:
```bash
chmod +x build-apk.sh
./build-apk.sh
```
Output APK akan tersedia di `android-app/app/build/outputs/apk/release/`.
