const EARTH_RADIUS_KM: f64 = 6371.0;

/// Computes great-circle distance between two GPS coordinates in kilometers
/// using the Haversine formula.
pub fn haversine_km(lat1: f64, lon1: f64, lat2: f64, lon2: f64) -> f64 {
    let d_lat = (lat2 - lat1).to_radians();
    let d_lon = (lon2 - lon1).to_radians();
    let lat1_rad = lat1.to_radians();
    let lat2_rad = lat2.to_radians();

    let a = (d_lat / 2.0).sin().powi(2)
        + lat1_rad.cos() * lat2_rad.cos() * (d_lon / 2.0).sin().powi(2);
    let c = 2.0 * a.sqrt().atan2((1.0 - a).sqrt());

    ((EARTH_RADIUS_KM * c) * 100.0).round() / 100.0
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn same_point_is_zero() {
        let d = haversine_km(-8.1335, 113.2248, -8.1335, 113.2248);
        assert!(d.abs() < 1e-6);
    }

    #[test]
    fn lumajang_nearby_points_reasonable() {
        let d = haversine_km(-8.1335, 113.2248, -8.1390, 113.2290);
        assert!(d > 0.5 && d < 1.2, "got {d}");
    }
}
