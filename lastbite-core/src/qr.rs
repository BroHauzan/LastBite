/// Generates a compact, deterministic Pickup Pass QR payload string.
/// Contains order ID + verification checksum (Cash on Pickup, NOT QRIS).
pub fn build_qr_payload(order_id: &str, total_idr: u32, vendor_id: &str) -> String {
    let checksum = simple_fnv1a(format!("{order_id}:{total_idr}:{vendor_id}").as_bytes());
    format!("LASTBITE|ORD:{order_id}|VND:{vendor_id}|CASH:{total_idr}|SIG:{checksum:08X}")
}

/// Parses an order ID from either a full LASTBITE QR payload or a bare order ID like "#LB-2048".
pub fn extract_order_id(raw: &str) -> Option<String> {
    let trimmed = raw.trim();
    if trimmed.is_empty() {
        return None;
    }
    if let Some(rest) = trimmed.strip_prefix("LASTBITE|") {
        for part in rest.split('|') {
            if let Some(id) = part.strip_prefix("ORD:") {
                let clean = id.trim();
                if !clean.is_empty() {
                    return Some(clean.to_string());
                }
            }
        }
        return None;
    }
    // Accept raw order ID for quick manual verification / demo
    let normalized = if trimmed.starts_with('#') {
        trimmed.to_string()
    } else {
        format!("#{}", trimmed.to_uppercase())
    };
    Some(normalized)
}

fn simple_fnv1a(bytes: &[u8]) -> u32 {
    let mut hash: u32 = 0x811c_9dc5;
    for &b in bytes {
        hash ^= u32::from(b);
        hash = hash.wrapping_mul(0x0100_0193);
    }
    hash
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn roundtrip_payload_extract() {
        let payload = build_qr_payload("#LB-2048", 33_000, "v_roti_cen");
        assert!(payload.starts_with("LASTBITE|ORD:#LB-2048|"));
        assert_eq!(extract_order_id(&payload).as_deref(), Some("#LB-2048"));
    }

    #[test]
    fn extract_raw_order_id() {
        assert_eq!(extract_order_id("lb-2048").as_deref(), Some("#LB-2048"));
        assert_eq!(extract_order_id("#LB-2048").as_deref(), Some("#LB-2048"));
        assert_eq!(extract_order_id("   "), None);
    }
}
