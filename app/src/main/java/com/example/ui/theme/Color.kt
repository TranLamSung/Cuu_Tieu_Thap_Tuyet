package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==================== LIGHT MODE: THỦY MẶC (CỔ TRANG SÁNG - DEFAULT) ====================
val InkPaperBackdrop = Color(0xFFE2ECF3)      // Outer wide-screen soft ink-wash backdrop
val InkPaperBackground = Color(0xFFF8FAFC)    // Nền trắng ngà thanh thoát (#F8FAFC)
val InkSkyPale = Color(0xFFE0F2FE)            // Xanh da trời nhạt (#E0F2FE)
val InkSkyWash = Color(0xFFBAE6FD)            // Xanh da trời viền / wash (#BAE6FD)
val InkCardSurface = Color(0xFFFFFFFF)        // Thẻ giấy tuyên trắng sáng
val InkCardElevated = Color(0xFFF0F9FF)       // Thẻ nổi ánh xanh da trời rất nhạt
val InkHeaderSurface = Color(0xFFF1F8FD)      // Khối thanh cố định ánh xanh thủy mặc
val InkTrackLight = Color(0xFFDCEBF5)         // Rãnh thanh tiến trình thủy mặc

val InkCerulean = Color(0xFF0284C7)           // Xanh da trời đậm chủ đạo (#0284C7)
val InkCeruleanBright = Color(0xFF0EA5E9)     // Xanh thiên thanh rực rỡ
val InkCeruleanSoft = Color(0xFF38BDF8)       // Xanh ngọc da trời sáng
val InkBorderLight = Color(0xFF7DD3FC)        // Viền mảnh thanh thoát

val SumiInkPrimary = Color(0xFF0F172A)        // Mực tàu đậm (chữ chính)
val SumiInkSecondary = Color(0xFF334155)      // Mực tàu trung (chữ phụ)
val SumiInkMuted = Color(0xFF64748B)          // Mực nhạt (ghi chú / khóa)

// Light Mode Vital & Semantic Accents (high contrast on bright rice paper)
val HpLightStart = Color(0xFFDC2626)
val HpLightEnd = Color(0xFFF87171)
val StaminaLightStart = Color(0xFF059669)
val StaminaLightEnd = Color(0xFF34D399)
val GoldLightAccent = Color(0xFFB45309)
val GoldButtonStart = Color(0xFFD97706)
val GoldButtonEnd = Color(0xFFF59E0B)

// ==================== DARK MODE: DẠ NGỌC (XANH ĐÊM THỦY MẶC) ====================
val SkyJadeAbyss = Color(0xFF071218)          // Outer wide-screen frame backdrop
val SkyJadeBackground = Color(0xFF0D1B22)     // Nền xanh đêm thủy mặc (#0D1B22)
val SkyJadeSurface = Color(0xFF12252F)        // Header / nav container
val SkyJadeCard = Color(0xFF162E3A)           // Card surface (#162E3A)
val SkyJadeCardElevated = Color(0xFF1D3B4A)   // Highlighted/elevated card
val SkyJadeTrack = Color(0xFF0A171E)          // Progress bar recess track

val SkyJadeBorder = Color(0xFF38BDF8)         // Viền sáng (#38BDF8)
val SkyJadeGlowStart = Color(0xFF29B6F6)      // Nút / thanh phát sáng (#29B6F6)
val SkyJadeGlowEnd = Color(0xFF80DEEA)        // Điểm sáng cuối (#80DEEA)
val SkyJadeSoftTint = Color(0xFF1A4254)       // Soft tonal container

val InkPrimary = Color(0xFFEBF6FA)            // Chữ trắng sương
val InkSecondary = Color(0xFFA7C8D6)          // Chữ phụ ánh ngọc
val InkMuted = Color(0xFF6B8E9E)              // Chữ mờ
val InkOnGlow = Color(0xFF061A22)             // Chữ đậm trên nền sáng ngọc

// Dark Mode Vital Bars
val HpCoralStart = Color(0xFFE84855)
val HpCoralEnd = Color(0xFFFF7B7B)
val StaminaEmeraldStart = Color(0xFF10B981)
val StaminaEmeraldEnd = Color(0xFF6EE7B7)

// Soft Refined Vital Bars (Thanh thoát, dịu mắt)
val HpSoftLightStart = Color(0xFFE79A9A)
val HpSoftLightEnd = Color(0xFFF2BABA)
val HpSoftLightTrack = Color(0xFFF6EBEB)
val HpSoftDarkStart = Color(0xFF7D343C)
val HpSoftDarkEnd = Color(0xFF9C4650)

val StaminaSoftLightStart = Color(0xFF8CC9A8)
val StaminaSoftLightEnd = Color(0xFFAEDEC3)
val StaminaSoftLightTrack = Color(0xFFEAF3EE)
val StaminaSoftDarkStart = Color(0xFF2B6852)
val StaminaSoftDarkEnd = Color(0xFF3F856B)

// Realm Resources (used dynamically across both themes)
val ResourceLockedColor = Color(0xFF8A99A8)
val QiBloodStart = Color(0xFF7F1D26)          // Khí Huyết — Đỏ đậm cổ điển (trầm)
val QiBloodEnd = Color(0xFF9E2A35)
val QiBloodOvercap = Color(0xFF6B141D)        // Nén Khí Huyết 101-999 (đỏ huyết trầm đậm)
val InternalForceStart = Color(0xFFE9D896)    // Nội Kình — Vàng nhạt thanh tao
val InternalForceEnd = Color(0xFFF5E9B8)
val TransformForceStart = Color(0xFFBDD4C4)   // Hóa Kình — Lục ngọc nhạt cổ điển
val TransformForceEnd = Color(0xFFD5E6DA)
val TrueQiStart = Color(0xFFF6F2E7)           // Chân Khí — Trắng sữa ngà ngọc
val TrueQiEnd = Color(0xFFFFFDF8)

// Currency Icon Palette (metallic sycee & coin tones)
val CoinGold = Color(0xFFF59E0B)
val CoinGoldBright = Color(0xFFFDE047)
val CoinGoldDeep = Color(0xFFB45309)
val CoinSilver = Color(0xFF94A3B8)
val CoinSilverBright = Color(0xFFE2E8F0)
val CoinSilverDeep = Color(0xFF475569)
val CoinCopper = Color(0xFFD97706)
val CoinCopperBright = Color(0xFFFDBA74)
val CoinCopperDeep = Color(0xFF92400E)

// Martial Quality / Phẩm Chất Tokens (calibrated for crisp readability in both Light & Dark)
val RarityPham = Color(0xFF64748B)            // Phàm Phẩm
val RarityLinh = Color(0xFF059669)            // Linh Phẩm
val RarityHuyen = Color(0xFF0284C7)           // Huyền Phẩm
val RarityDia = Color(0xFF9333EA)             // Địa Phẩm
val RarityThien = Color(0xFFD97706)           // Thiên Phẩm

// 10-Tier Equipment & Manual Rarity Palette (Nhất Phẩm -> Cửu Phẩm + Thập Tuyệt)
val RarityNhatPham = Color(0xFF64748B)        // 1. Nhất Phẩm
val RarityNhiPham = Color(0xFF475569)         // 2. Nhị Phẩm
val RarityTamPham = Color(0xFF059669)         // 3. Tam Phẩm
val RarityTuPham = Color(0xFF0D9488)          // 4. Tứ Phẩm
val RarityNguPham = Color(0xFF0284C7)         // 5. Ngũ Phẩm
val RarityLucPham = Color(0xFF2563EB)         // 6. Lục Phẩm
val RarityThatPham = Color(0xFF7C3AED)        // 7. Thất Phẩm
val RarityBatPham = Color(0xFF9333EA)         // 8. Bát Phẩm
val RarityCuuPham = Color(0xFFD97706)         // 9. Cửu Phẩm
val RarityThapTuyet = Color(0xFFDC2626)       // 10. Thập Tuyệt

// Semantic Status
val StatusGold = Color(0xFFD97706)
val StatusSuccess = Color(0xFF10B981)
val StatusDanger = Color(0xFFEF4444)
