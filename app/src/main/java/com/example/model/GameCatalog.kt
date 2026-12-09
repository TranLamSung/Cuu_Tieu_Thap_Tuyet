package com.example.model

object GameCatalog {
    const val SECT_ENTRY_FEE_COPPER: Long = 10_000L       // 10 Bạc nhập môn
    const val SECT_MONTHLY_TUITION_BASE: Long = 3_000L    // 3 Bạc / tháng
    const val MAX_TUITION_DEBT_MONTHS: Int = 3            // Nợ quá 3 tháng bị trục xuất
    const val SECT_MONTH_COOLDOWN_SEC: Double = 60.0      // 60 giây = 1 tháng trong game
    const val CHU_THIEN_DURATION_SEC: Double = 9.0        // Chu thiên chuẩn 9 giây
    const val BASE_HP_REGEN_PER_SEC: Double = 0.09        // Hồi 0.09 HP/s
    const val BASE_STAMINA_REGEN_PER_SEC: Double = 0.09   // Hồi 0.09 Thể lực/s
    const val MAX_CONG_PHAP_SLOTS: Int = 1
    const val MAX_VO_KY_SLOTS: Int = 1
    const val THAM_NGO_BASE_XP: Double = 50.0
    const val MAX_SOIL_LEVEL: Int = 10
    const val TOTAL_FARM_PLOTS: Int = 9
    const val PHAM_NHAN_BREAKTHROUGH_MIN: Double = 100.0
    const val PHAM_NHAN_MAX_QI_BLOOD: Double = 999.0
    const val QI_BLOOD_PER_INTERNAL_FORCE: Double = 999.0 // 999 Khí Huyết = 1 Nội Kình
    const val QI_BLOOD_BONUS_PCT_PER_POINT: Double = 0.1  // Mỗi điểm 101..999 cộng +0.1%
    const val REAL_SECONDS_PER_GAME_DAY: Double = 6.0     // 6 giây thực = 1 ngày trong giang hồ

    // Gói thời gian Tự Động Vận Công (tiêu tốn Vàng: 1 Vàng = 60 giây)
    val autoCultivatePacks: List<AutoCultivatePack> = listOf(
        AutoCultivatePack(goldCost = 1L, durationSec = 60.0, label = "1 Phút (60s)"),
        AutoCultivatePack(goldCost = 5L, durationSec = 300.0, label = "5 Phút (300s)"),
        AutoCultivatePack(goldCost = 10L, durationSec = 600.0, label = "10 Phút (600s)")
    )

    val plotUnlockCosts: List<Long> = listOf(
        0L,
        0L,
        2_500L,     // Ô 3: 2 Bạc 500 Đồng
        8_000L,     // Ô 4: 8 Bạc
        25_000L,    // Ô 5: 25 Bạc
        75_000L,    // Ô 6: 75 Bạc
        180_000L,   // Ô 7: 180 Bạc
        420_000L,   // Ô 8: 420 Bạc
        950_000L    // Ô 9: 950 Bạc
    )

    fun soilUpgradeCost(currentLevel: Int): Long = when (currentLevel) {
        1 -> 3_000L       // 3 Bạc -> Cấp 2
        2 -> 12_000L      // 12 Bạc -> Cấp 3
        3 -> 40_000L      // 40 Bạc -> Cấp 4
        4 -> 150_000L     // 150 Bạc -> Cấp 5
        5 -> 350_000L     // 350 Bạc -> Cấp 6
        6 -> 800_000L     // 800 Bạc -> Cấp 7
        7 -> 1_800_000L   // 1 Vàng 800 Bạc -> Cấp 8
        8 -> 4_000_000L   // 4 Vàng -> Cấp 9
        9 -> 9_000_000L   // 9 Vàng -> Cấp 10
        else -> 0L
    }

    fun soilSpeedBonusPercent(soilLevel: Int): Int = (soilLevel.coerceIn(1, MAX_SOIL_LEVEL) - 1) * 15

    fun soilSpeedMultiplier(soilLevel: Int): Double = 1.0 + soilSpeedBonusPercent(soilLevel) / 100.0

    fun soilYieldBonus(soilLevel: Int): Int = when {
        soilLevel >= 10 -> 3
        soilLevel >= 7 -> 2
        soilLevel >= 4 -> 1
        else -> 0
    }

    fun seedUnlockedAtSoilLevel(soilLevel: Int): SeedDef? =
        seeds.find { it.requiredSoilLevel == soilLevel }

    // ==================== CÔNG PHÁP & VÕ KỸ ====================
    val martialArts: List<MartialArtDef> = listOf(
        // Phàm Phẩm Hạ (giới hạn Phàm Nhân)
        MartialArtDef(
            id = "vk_bat_doan_cam",
            name = "Bát Đoạn Cẩm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 2.0,
            statBonus = StatBlock(strength = 1, vitality = 2),
            hpRegenBonus = 0.02,
            description = "Võ kỹ nhập môn Thanh Vân Võ Quán, điều hòa gân cốt và mở khóa Khí Huyết.",
            isSectStarter = true,
            grade = MartialGrade.PHAM_HA
        ),
        MartialArtDef(
            id = "cp_dan_khi_tho_nap",
            name = "Thổ Nạp Dẫn Khí Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.PHAM,
            priceCopper = 600L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 3.8,
            statBonus = StatBlock(vitality = 1, spirit = 2),
            staminaRegenBonus = 0.02,
            description = "Công pháp nhập môn sơ cấp giúp ổn định nhịp thở và tụ Khí Huyết.",
            grade = MartialGrade.PHAM_HA
        ),
        MartialArtDef(
            id = "vk_thiet_quyen_co",
            name = "Thôn Trang Thiết Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.PHAM,
            priceCopper = 850L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 2.4,
            statBonus = StatBlock(strength = 2, agility = 1),
            description = "Quyền pháp dân gian đánh chắc từng bộ vị, rèn gân cốt Phàm Nhân.",
            grade = MartialGrade.PHAM_HA
        ),
        // Phàm Phẩm Trung (hỗ trợ đột phá & tu luyện tới Minh Kình)
        MartialArtDef(
            id = "cp_duong_sinh_quyet",
            name = "Thanh Phong Thổ Nạp Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.PHAM,
            priceCopper = 2_000L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 5.5,
            statBonus = StatBlock(vitality = 2, spirit = 2),
            staminaRegenBonus = 0.03,
            description = "Tâm pháp hít thở cơ bản giúp tụ khí huyết và đột phá lên Minh Kình.",
            grade = MartialGrade.PHAM_TRUNG
        ),
        MartialArtDef(
            id = "vk_thai_to_quyen",
            name = "Thái Tổ Trường Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.PHAM,
            priceCopper = 3_500L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 3.2,
            statBonus = StatBlock(strength = 3, agility = 2),
            description = "Quyền pháp cương mãnh lưu truyền rộng rãi, tăng mạnh sức mạnh và nén huyết.",
            grade = MartialGrade.PHAM_TRUNG
        ),
        // Phàm Phẩm Thượng (hỗ trợ tối đa Minh Kình)
        MartialArtDef(
            id = "cp_cuong_thach_cong",
            name = "Cương Thạch Luyện Kình Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.PHAM,
            priceCopper = 6_500L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 7.4,
            statBonus = StatBlock(strength = 3, vitality = 4, spirit = 2),
            hpRegenBonus = 0.04,
            description = "Công pháp Phàm Phẩm thượng thừa giúp đả thông Minh Kình viên mãn.",
            grade = MartialGrade.PHAM_THUONG
        ),
        MartialArtDef(
            id = "vk_toai_thach_chuong",
            name = "Toái Thạch Chưởng",
            type = MartialType.VO_KY,
            rarity = ItemRarity.PHAM,
            priceCopper = 7_500L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 4.2,
            statBonus = StatBlock(strength = 5, agility = 3),
            description = "Chưởng lực phá đá nứt bia, phát huy uy lực tối đa ở cảnh giới Minh Kình.",
            grade = MartialGrade.PHAM_THUONG
        ),
        // Hoàng Phẩm (hỗ trợ tối đa Ám Kình)
        MartialArtDef(
            id = "cp_huyen_ngoc_cong",
            name = "Huyền Ngọc Dưỡng Khí Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.LINH,
            priceCopper = 15_000L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 10.0,
            statBonus = StatBlock(vitality = 4, spirit = 4, comprehension = 2),
            hpRegenBonus = 0.06,
            staminaRegenBonus = 0.06,
            description = "Công pháp dẫn khí như ngọc bích, tu luyện thuận lợi xuyên suốt tới Ám Kình.",
            grade = MartialGrade.HOANG
        ),
        MartialArtDef(
            id = "vk_thanh_van_kiem",
            name = "Thanh Vân Tam Kiếm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.LINH,
            priceCopper = 18_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 5.8,
            statBonus = StatBlock(strength = 6, agility = 6, comprehension = 2),
            description = "Ba thức kiếm nhanh như mây trôi, thúc đẩy Nội Kình tuần hoàn.",
            grade = MartialGrade.HOANG
        ),
        MartialArtDef(
            id = "vk_thiet_bo_sam",
            name = "Thiết Bố Sam",
            type = MartialType.VO_KY,
            rarity = ItemRarity.LINH,
            priceCopper = 22_000L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 4.6,
            statBonus = StatBlock(vitality = 8, strength = 4),
            hpRegenBonus = 0.08,
            description = "Hoành luyện ngoại công hộ thể, tăng mạnh Thể Chất và khả năng hồi phục.",
            grade = MartialGrade.HOANG
        ),
        MartialArtDef(
            id = "cp_hoang_sa_am_kinh",
            name = "Hoàng Sa Ám Kình Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.LINH,
            priceCopper = 32_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 13.5,
            statBonus = StatBlock(strength = 6, vitality = 6, spirit = 7, comprehension = 4),
            hpRegenBonus = 0.09,
            staminaRegenBonus = 0.09,
            description = "Tâm pháp Hoàng Phẩm thượng đẳng chuyên luyện Nội Kình ẩn tàng tới Ám Kình Viên Mãn.",
            grade = MartialGrade.HOANG
        ),
        // Huyền Phẩm (hỗ trợ tối đa Tông Sư)
        MartialArtDef(
            id = "cp_bich_hai_trieu_sinh",
            name = "Bích Hải Triều Sinh Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.HUYEN,
            priceCopper = 65_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 19.0,
            statBonus = StatBlock(spirit = 10, vitality = 8, comprehension = 6),
            hpRegenBonus = 0.14,
            staminaRegenBonus = 0.16,
            description = "Nội kình cuồn cuộn như sóng biển triều dâng, thích hợp đột phá tới Tông Sư.",
            grade = MartialGrade.HUYEN
        ),
        MartialArtDef(
            id = "vk_du_van_bo",
            name = "Du Vân Đạp Tuyết Bộ",
            type = MartialType.VO_KY,
            rarity = ItemRarity.HUYEN,
            priceCopper = 58_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 9.5,
            statBonus = StatBlock(agility = 16, spirit = 6),
            staminaRegenBonus = 0.12,
            description = "Thân pháp khinh công thượng thừa, bước đi không lưu dấu tuyết.",
            grade = MartialGrade.HUYEN
        ),
        MartialArtDef(
            id = "vk_huyen_am_chi",
            name = "Huyền Âm Thấu Cốt Chỉ",
            type = MartialType.VO_KY,
            rarity = ItemRarity.HUYEN,
            priceCopper = 92_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 12.0,
            statBonus = StatBlock(strength = 14, agility = 12, comprehension = 8),
            description = "Chỉ kình âm nhu xuyên giáp, trợ lực ngưng tụ Hóa Kình Tông Sư.",
            grade = MartialGrade.HUYEN
        ),
        // Địa Phẩm (hỗ trợ tối đa Hậu Thiên)
        MartialArtDef(
            id = "cp_thai_cuc_hoa_kinh",
            name = "Thái Cực Hóa Kình Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.DIA,
            priceCopper = 260_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 38.0,
            statBonus = StatBlock(strength = 14, vitality = 16, agility = 14, spirit = 20, comprehension = 16),
            hpRegenBonus = 0.30,
            staminaRegenBonus = 0.30,
            description = "Chuyển cương thành nhu, cô đọng Hóa Kình viên dung qua Đại Tông Sư tới Hậu Thiên.",
            grade = MartialGrade.DIA
        ),
        MartialArtDef(
            id = "vk_pha_khong_chuong",
            name = "Phá Không Thập Bát Chưởng",
            type = MartialType.VO_KY,
            rarity = ItemRarity.DIA,
            priceCopper = 220_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 18.0,
            statBonus = StatBlock(strength = 28, vitality = 14, agility = 12),
            description = "Chưởng phong chấn nát không trung, cộng hưởng Hóa Kình cực mạnh.",
            grade = MartialGrade.DIA
        ),
        MartialArtDef(
            id = "cp_dia_sat_chan_kinh",
            name = "Địa Sát Hỗn Nguyên Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.DIA,
            priceCopper = 420_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 48.0,
            statBonus = StatBlock(strength = 22, vitality = 26, spirit = 24, comprehension = 20),
            hpRegenBonus = 0.40,
            staminaRegenBonus = 0.35,
            description = "Dẫn địa mạch linh khí nhập thể, đặt nền móng vững chắc cho Hậu Thiên Chân Khí.",
            grade = MartialGrade.DIA
        ),
        MartialArtDef(
            id = "vk_thap_phuong_tram",
            name = "Thập Phương Phá Quân Trảm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.DIA,
            priceCopper = 380_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 24.0,
            statBonus = StatBlock(strength = 34, agility = 24, vitality = 18),
            description = "Đao khí hoành tảo thiên quân, chém mở bích chướng Hậu Thiên.",
            grade = MartialGrade.DIA
        ),
        // Thiên Phẩm (hỗ trợ tối đa Tiên Thiên)
        MartialArtDef(
            id = "cp_cuu_tieu_thap_tuyet",
            name = "Cửu Tiêu Thập Tuyệt Chân Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_200_000L, // 1 Vàng 200 Bạc
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 82.0,
            statBonus = StatBlock(strength = 36, vitality = 40, agility = 36, spirit = 48, comprehension = 42),
            hpRegenBonus = 0.75,
            staminaRegenBonus = 0.75,
            description = "Trấn thế kỳ thư dẫn thẳng tới cảnh giới Tiên Thiên Viên Mãn.",
            grade = MartialGrade.THIEN
        ),
        MartialArtDef(
            id = "vk_thien_ngoai_phi_tien",
            name = "Thiên Ngoại Thanh Ngọc Kiếm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.THIEN,
            priceCopper = 950_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 40.0,
            statBonus = StatBlock(strength = 44, agility = 44, spirit = 26, comprehension = 22),
            description = "Nhất kiếm xé mây xanh, tụ thiên địa linh khí vào chu thiên.",
            grade = MartialGrade.THIEN
        ),
        MartialArtDef(
            id = "vk_cuu_tieu_kiem_quyet",
            name = "Cửu Tiêu Vô Cực Kiếm Pháp",
            type = MartialType.VO_KY,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_500_000L,
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 52.0,
            statBonus = StatBlock(strength = 52, agility = 48, spirit = 36, comprehension = 32),
            hpRegenBonus = 0.45,
            description = "Thập thức kiếm ý vô song, kiếm xuất dẫn động Chân Khí Tiên Thiên.",
            grade = MartialGrade.THIEN
        )
    )

    // ==================== BỘ VÕ HỌC (SET BONUS) ====================
    val martialSets: List<MartialSetDef> = listOf(
        MartialSetDef(
            id = "set_thanh_phong",
            name = "Bộ Thanh Phong Nhập Môn",
            martialArtIds = listOf("vk_bat_doan_cam", "cp_duong_sinh_quyet", "vk_thai_to_quyen"),
            statBonus = StatBlock(strength = 2, vitality = 2, spirit = 2),
            cultivationSpeedBonusPct = 10.0,
            maxHpBonusPct = 10.0,
            effectSummary = "+10% Tốc độ vận công • +10% Sinh lực tối đa • +2 SM, TC, TT"
        ),
        MartialSetDef(
            id = "set_khai_son_pham",
            name = "Bộ Cương Thạch Khai Sơn",
            martialArtIds = listOf("cp_dan_khi_tho_nap", "vk_thiet_quyen_co", "cp_cuong_thach_cong", "vk_toai_thach_chuong"),
            statBonus = StatBlock(strength = 5, vitality = 5, agility = 3),
            hpRegenBonus = 0.08,
            cultivationSpeedBonusPct = 12.0,
            maxHpBonusPct = 10.0,
            effectSummary = "+12% Tốc độ vận công • +10% Sinh lực tối đa • Hồi HP +0.08/s • +5 SM & TC, +3 TP"
        ),
        MartialSetDef(
            id = "set_thanh_van",
            name = "Bộ Thanh Vân Hoàng Ngọc",
            martialArtIds = listOf("cp_huyen_ngoc_cong", "vk_thiet_bo_sam", "vk_thanh_van_kiem", "cp_hoang_sa_am_kinh"),
            statBonus = StatBlock(vitality = 6, spirit = 5, comprehension = 5),
            staminaRegenBonus = 0.12,
            cultivationSpeedBonusPct = 14.0,
            maxStaminaBonusPct = 12.0,
            effectSummary = "+14% Tốc độ vận công • +12% Thể lực tối đa • Hồi TL +0.12/s • +6 TC, +5 TT & NT"
        ),
        MartialSetDef(
            id = "set_bich_hai",
            name = "Bộ Bích Hải Du Vân",
            martialArtIds = listOf("cp_bich_hai_trieu_sinh", "vk_du_van_bo", "vk_huyen_am_chi"),
            statBonus = StatBlock(agility = 10, spirit = 10, comprehension = 8),
            hpRegenBonus = 0.15,
            cultivationSpeedBonusPct = 16.0,
            maxHpBonusPct = 15.0,
            effectSummary = "+16% Tốc độ vận công • +15% Sinh lực tối đa • Hồi HP +0.15/s • +10 TP & TT, +8 NT"
        ),
        MartialSetDef(
            id = "set_thai_cuc",
            name = "Bộ Thái Cực Địa Sát",
            martialArtIds = listOf("cp_thai_cuc_hoa_kinh", "vk_pha_khong_chuong", "cp_dia_sat_chan_kinh", "vk_thap_phuong_tram"),
            statBonus = StatBlock(strength = 18, vitality = 18, comprehension = 14),
            hpRegenBonus = 0.30,
            staminaRegenBonus = 0.30,
            cultivationSpeedBonusPct = 20.0,
            maxHpBonusPct = 20.0,
            effectSummary = "+20% Tốc độ vận công • +20% Sinh lực tối đa • Hồi HP/TL +0.30/s • +18 SM & TC, +14 NT"
        ),
        MartialSetDef(
            id = "set_cuu_tieu",
            name = "Bộ Cửu Tiêu Thập Tuyệt",
            martialArtIds = listOf("cp_cuu_tieu_thap_tuyet", "vk_thien_ngoai_phi_tien", "vk_cuu_tieu_kiem_quyet"),
            statBonus = StatBlock(strength = 30, vitality = 30, agility = 30, spirit = 30, comprehension = 30),
            hpRegenBonus = 0.60,
            staminaRegenBonus = 0.60,
            cultivationSpeedBonusPct = 28.0,
            maxHpBonusPct = 25.0,
            maxStaminaBonusPct = 20.0,
            effectSummary = "+28% Tốc độ vận công • +25% Sinh lực • +20% Thể lực • +30 Ngũ Đại Căn Cốt"
        )
    )

    fun thamNgoCost(rarity: ItemRarity): Long = when (rarity) {
        ItemRarity.PHAM -> 400L
        ItemRarity.LINH -> 1_200L
        ItemRarity.HUYEN -> 4_000L
        ItemRarity.DIA -> 12_000L
        ItemRarity.THIEN -> 35_000L
    }

    // ==================== ĐAN DƯỢC & THUỐC ====================
    val consumables: List<ConsumableDef> = listOf(
        ConsumableDef(
            id = "pill_kim_sang",
            name = "Kim Sang Dược",
            rarity = ItemRarity.PHAM,
            priceCopper = 220L,
            hpRestore = 55.0,
            description = "Thuốc trị thương thôn quê, hồi nhanh 55 Sinh Lực."
        ),
        ConsumableDef(
            id = "pill_hoi_luc",
            name = "Hồi Lực Hoàn",
            rarity = ItemRarity.PHAM,
            priceCopper = 260L,
            staminaRestore = 60.0,
            description = "Bổ sung 60 Thể Lực để tiếp tục vận công hoặc làm thuê."
        ),
        ConsumableDef(
            id = "pill_khi_huyet_so",
            name = "Tráng Cốt Khí Huyết Đan",
            rarity = ItemRarity.PHAM,
            priceCopper = 1_200L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 45.0,
            description = "Nén thêm +45 Khí Huyết (hiệu lực đến cực hạn 999 cho Phàm Nhân)."
        ),
        ConsumableDef(
            id = "pill_long_huyet",
            name = "Xích Huyết Ngưng Tủy Đan",
            rarity = ItemRarity.LINH,
            priceCopper = 4_800L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 180.0,
            hpRestore = 60.0,
            description = "Linh đan thượng hạng nén +180 Khí Huyết một lần dùng."
        ),
        ConsumableDef(
            id = "pill_tay_tuy",
            name = "Dịch Cân Tẩy Tủy Tán",
            rarity = ItemRarity.LINH,
            priceCopper = 3_200L,
            statTemperAll = 1,
            description = "Tăng +1 toàn bộ 5 chỉ số cơ bản (không vượt trần cảnh giới hiện tại)."
        ),
        ConsumableDef(
            id = "pill_tu_kinh",
            name = "Tụ Kình Đan",
            rarity = ItemRarity.LINH,
            priceCopper = 6_500L,
            targetResource = RealmResourceType.INTERNAL_FORCE,
            resourceGain = 32.0,
            description = "Bồi bổ +32 Nội Kình cho võ giả Minh Kình và Ám Kình."
        ),
        ConsumableDef(
            id = "pill_ngo_dao",
            name = "Thanh Tâm Ngộ Võ Trà",
            rarity = ItemRarity.HUYEN,
            priceCopper = 9_000L,
            masteryXpBoost = 95.0,
            staminaRestore = 40.0,
            description = "Tăng +95 độ thuần thục cho tất cả Công Pháp & Võ Kỹ đang gắn."
        ),
        ConsumableDef(
            id = "pill_hoa_kinh",
            name = "Ngọc Lộ Hóa Kình Đan",
            rarity = ItemRarity.HUYEN,
            priceCopper = 35_000L,
            targetResource = RealmResourceType.TRANSFORM_FORCE,
            resourceGain = 140.0,
            description = "Ngưng tụ +140 Hóa Kình cho Tông Sư và Đại Tông Sư."
        ),
        ConsumableDef(
            id = "pill_chan_khi",
            name = "Cửu Chuyển Chân Khí Đan",
            rarity = ItemRarity.DIA,
            priceCopper = 160_000L,
            targetResource = RealmResourceType.TRUE_QI,
            resourceGain = 420.0,
            hpRestore = 800.0,
            staminaRestore = 300.0,
            description = "Kỳ đan chứa thiên địa tinh hoa, tăng +420 Chân Khí."
        )
    )

    // ==================== BỘ TRANG BỊ VÕ LÂM (SET BONUS 2 / 4 / 6 MÓN) ====================
    val equipmentSets: List<EquipmentSetDef> = listOf(
        EquipmentSetDef(
            id = "eq_set_thanh_phong",
            name = "Bộ Thanh Phong",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(strength = 2, vitality = 2),
                    description = "+2 Sức Mạnh, +2 Thể Chất"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 35.0,
                    hpRegenBonus = 0.04,
                    description = "+35 Sinh Lực tối đa, +0.04/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 4, vitality = 4, agility = 4, spirit = 4, comprehension = 4),
                    maxStaminaBonus = 25.0,
                    staminaRegenBonus = 0.05,
                    description = "+4 Ngũ Đại Căn Cốt, +25 Thể Lực, +0.05/s Hồi Thể Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_han_thiet",
            name = "Bộ Hàn Thiết",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(strength = 6, agility = 6),
                    description = "+6 Sức Mạnh, +6 Thân Pháp"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 140.0,
                    hpRegenBonus = 0.12,
                    description = "+140 Sinh Lực tối đa, +0.12/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 10, vitality = 10, agility = 10, spirit = 10, comprehension = 10),
                    maxStaminaBonus = 80.0,
                    staminaRegenBonus = 0.15,
                    description = "+10 Ngũ Đại Căn Cốt, +80 Thể Lực, +0.15/s Hồi Thể Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_huyen_am",
            name = "Bộ Huyền Âm (Ám Kình)",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(agility = 10, spirit = 10),
                    description = "+10 Thân Pháp, +10 Tinh Thần"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 260.0,
                    hpRegenBonus = 0.22,
                    description = "+260 Sinh Lực tối đa, +0.22/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 16, vitality = 16, agility = 16, spirit = 16, comprehension = 16),
                    maxStaminaBonus = 140.0,
                    staminaRegenBonus = 0.26,
                    description = "+16 Ngũ Đại Căn Cốt, +140 Thể Lực, +0.26/s Hồi Thể Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_cuu_tieu",
            name = "Bộ Lưu Vân Cửu Tiêu",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(spirit = 15, comprehension = 15),
                    description = "+15 Tinh Thần, +15 Ngộ Tính"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 450.0,
                    hpRegenBonus = 0.35,
                    description = "+450 Sinh Lực tối đa, +0.35/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 22, vitality = 22, agility = 22, spirit = 22, comprehension = 22),
                    maxStaminaBonus = 200.0,
                    staminaRegenBonus = 0.40,
                    description = "+22 Ngũ Đại Căn Cốt, +200 Thể Lực, +0.40/s Hồi Thể Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_tien_thien",
            name = "Bộ Cửu Tiêu Thần Trang",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(strength = 28, spirit = 28),
                    description = "+28 Sức Mạnh, +28 Tinh Thần"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 950.0,
                    hpRegenBonus = 0.65,
                    description = "+950 Sinh Lực tối đa, +0.65/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 40, vitality = 40, agility = 40, spirit = 40, comprehension = 40),
                    maxStaminaBonus = 420.0,
                    staminaRegenBonus = 0.75,
                    description = "+40 Ngũ Đại Căn Cốt, +420 Thể Lực, +0.75/s Hồi Thể Lực"
                )
            )
        )
    )

    // ==================== TRANG BỊ (6 Ô VÕ LÂM — PHÂN BỐ ĐỦ 7 CẢNH GIỚI) ====================
    val equipments: List<EquipmentDef> = listOf(
        // --- 1. Phàm Nhân (Bộ Thanh Phong) ---
        EquipmentDef(
            id = "eq_wp_bamboo",
            name = "Thanh Trúc Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = ItemRarity.PHAM,
            priceCopper = 1_500L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(strength = 2, agility = 1),
            description = "Kiếm trúc dẻo dai của đệ tử mới nhập môn.",
            setId = "eq_set_thanh_phong"
        ),
        EquipmentDef(
            id = "eq_hm_cloth",
            name = "Thanh Phong Quan Mão",
            slot = EquipmentSlot.HELMET,
            rarity = ItemRarity.PHAM,
            priceCopper = 1_100L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(spirit = 2, comprehension = 1),
            maxHpBonus = 15.0,
            description = "Khăn vấn đầu vải thanh lam giúp định thần khi tọa thiền.",
            setId = "eq_set_thanh_phong"
        ),
        EquipmentDef(
            id = "eq_ar_cloth",
            name = "Võ Phục Vải Thô",
            slot = EquipmentSlot.ARMOR,
            rarity = ItemRarity.PHAM,
            priceCopper = 1_200L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(vitality = 2),
            maxHpBonus = 25.0,
            hpRegenBonus = 0.02,
            description = "Áo võ thoáng nhẹ, bền chắc khi luyện công.",
            setId = "eq_set_thanh_phong"
        ),
        EquipmentDef(
            id = "eq_pt_cloth",
            name = "Thanh Phong Hạ Y",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.PHAM,
            priceCopper = 1_000L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(vitality = 1, agility = 2),
            maxStaminaBonus = 15.0,
            description = "Quần võ ống gọn bó cổ chân, thuận tiện luyện tấn pháp.",
            setId = "eq_set_thanh_phong"
        ),
        EquipmentDef(
            id = "eq_bt_straw",
            name = "Thảo Hài Bền Bỉ",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.PHAM,
            priceCopper = 900L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(agility = 2),
            maxStaminaBonus = 15.0,
            staminaRegenBonus = 0.02,
            description = "Giày cỏ đan chặt tay, đỡ mỏi chân khi gánh nước làm đồng.",
            setId = "eq_set_thanh_phong"
        ),
        EquipmentDef(
            id = "eq_ac_wood",
            name = "Bội Ngọc Trầm Hương",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.PHAM,
            priceCopper = 2_400L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(spirit = 2, comprehension = 2),
            staminaRegenBonus = 0.03,
            description = "Hương trầm dịu nhẹ giúp tĩnh tâm khi hành chu thiên.",
            setId = "eq_set_thanh_phong"
        ),

        // --- 2. Minh Kình (Bộ Hàn Thiết) ---
        EquipmentDef(
            id = "eq_wp_iron",
            name = "Hàn Thiết Trường Đao",
            slot = EquipmentSlot.WEAPON,
            rarity = ItemRarity.LINH,
            priceCopper = 14_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(strength = 7, vitality = 2, agility = 3),
            description = "Rèn từ hàn thiết phương bắc, sắc bén nặng tay.",
            setId = "eq_set_han_thiet"
        ),
        EquipmentDef(
            id = "eq_hm_iron",
            name = "Hàn Thiết Khôi Mão",
            slot = EquipmentSlot.HELMET,
            rarity = ItemRarity.LINH,
            priceCopper = 13_500L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(vitality = 4, spirit = 5, comprehension = 3),
            maxHpBonus = 65.0,
            hpRegenBonus = 0.03,
            description = "Mão hộ đầu khảm hàn thiết, giữ thanh tỉnh trước kình phong.",
            setId = "eq_set_han_thiet"
        ),
        EquipmentDef(
            id = "eq_ar_silk",
            name = "Thanh Lam Tằm Giáp",
            slot = EquipmentSlot.ARMOR,
            rarity = ItemRarity.LINH,
            priceCopper = 16_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(vitality = 6, agility = 3),
            maxHpBonus = 95.0,
            hpRegenBonus = 0.06,
            description = "Dệt từ tơ tằm băng, nhẹ như lông vũ mà khó đâm thủng.",
            setId = "eq_set_han_thiet"
        ),
        EquipmentDef(
            id = "eq_pt_iron",
            name = "Huyền Thiết Hộ Thoái",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.LINH,
            priceCopper = 13_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(vitality = 5, agility = 5),
            maxHpBonus = 55.0,
            maxStaminaBonus = 45.0,
            staminaRegenBonus = 0.04,
            description = "Hạ y gia cố giáp nhẹ bảo vệ khớp gối và kinh mạch chân.",
            setId = "eq_set_han_thiet"
        ),
        EquipmentDef(
            id = "eq_bt_wind",
            name = "Truy Phong Hài",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.LINH,
            priceCopper = 12_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(agility = 8, vitality = 2),
            maxStaminaBonus = 50.0,
            staminaRegenBonus = 0.07,
            description = "Đế khâu da hươu núi, bước chân nhẹ nhàng bền sức.",
            setId = "eq_set_han_thiet"
        ),
        EquipmentDef(
            id = "eq_ac_skyjade",
            name = "Thiên Thanh Ngọc Bội",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.HUYEN,
            priceCopper = 52_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(spirit = 14, comprehension = 12),
            hpRegenBonus = 0.09,
            staminaRegenBonus = 0.11,
            description = "Cổ ngọc màu xanh da trời tỏa hàn khí dưỡng thần.",
            setId = "eq_set_han_thiet"
        ),

        // --- 3. Ám Kình (Bộ Huyền Âm) ---
        EquipmentDef(
            id = "eq_wp_am_kinh",
            name = "Thanh Sương Đoản Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = ItemRarity.HUYEN,
            priceCopper = 42_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(strength = 13, agility = 9, spirit = 6),
            description = "Thân kiếm mảnh lạnh lẽo, dẫn phát Ám Kình xuyên thấu.",
            setId = "eq_set_huyen_am"
        ),
        EquipmentDef(
            id = "eq_hm_am_kinh",
            name = "Huyền Âm Nguyệt Quán",
            slot = EquipmentSlot.HELMET,
            rarity = ItemRarity.HUYEN,
            priceCopper = 38_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(spirit = 11, comprehension = 9, vitality = 5),
            maxHpBonus = 130.0,
            hpRegenBonus = 0.08,
            description = "Đạo quán hắc ngọc ngưng thần, hỗ trợ kiểm soát kình lực.",
            setId = "eq_set_huyen_am"
        ),
        EquipmentDef(
            id = "eq_ar_am_kinh",
            name = "Huyền Âm Kình Y",
            slot = EquipmentSlot.ARMOR,
            rarity = ItemRarity.HUYEN,
            priceCopper = 48_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(vitality = 14, agility = 8, spirit = 6),
            maxHpBonus = 190.0,
            hpRegenBonus = 0.12,
            description = "Áo dệt gân thú âm hàn, tiêu tán chấn động nội kình.",
            setId = "eq_set_huyen_am"
        ),
        EquipmentDef(
            id = "eq_pt_am_kinh",
            name = "Huyền Âm Tật Bộ Quần",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.HUYEN,
            priceCopper = 36_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(agility = 12, vitality = 9),
            maxStaminaBonus = 85.0,
            staminaRegenBonus = 0.09,
            description = "Quần võ khinh linh tăng tốc bộ pháp Ám Kình.",
            setId = "eq_set_huyen_am"
        ),
        EquipmentDef(
            id = "eq_bt_am_kinh",
            name = "Vô Ảnh Hài",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.HUYEN,
            priceCopper = 34_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(agility = 14, comprehension = 5),
            maxStaminaBonus = 90.0,
            staminaRegenBonus = 0.11,
            description = "Đế giày mềm êm ái, cước bộ không tiếng động.",
            setId = "eq_set_huyen_am"
        ),
        EquipmentDef(
            id = "eq_ac_am_kinh",
            name = "Huyền Âm Lệnh Bài",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.HUYEN,
            priceCopper = 55_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(spirit = 13, comprehension = 13, strength = 6),
            hpRegenBonus = 0.10,
            staminaRegenBonus = 0.10,
            description = "Ngọc bài tĩnh tâm trợ giúp Ám Kình viên mãn.",
            setId = "eq_set_huyen_am"
        ),

        // --- 4 & 5. Tông Sư & Đại Tông Sư (Bộ Lưu Vân Cửu Tiêu) ---
        EquipmentDef(
            id = "eq_wp_jade",
            name = "Bích Tiêu Ngọc Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = ItemRarity.HUYEN,
            priceCopper = 78_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(strength = 18, agility = 12, spirit = 10),
            description = "Thân kiếm trong như xanh ngọc da trời, dẫn kình cực nhạy.",
            setId = "eq_set_cuu_tieu"
        ),
        EquipmentDef(
            id = "eq_pt_cloud",
            name = "Lưu Vân Hộ Tĩnh Quần",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.HUYEN,
            priceCopper = 72_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(agility = 16, vitality = 14, strength = 8),
            maxHpBonus = 220.0,
            maxStaminaBonus = 110.0,
            staminaRegenBonus = 0.14,
            description = "Dệt từ tơ băng ngàn năm, hạ bàn vững như bàn thạch.",
            setId = "eq_set_cuu_tieu"
        ),
        EquipmentDef(
            id = "eq_bt_mist",
            name = "Đạp Vụ Ngọc Hài",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.HUYEN,
            priceCopper = 68_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(agility = 20, comprehension = 6),
            maxStaminaBonus = 120.0,
            staminaRegenBonus = 0.16,
            description = "Khảm phù văn khinh linh, lướt qua mây mù không tốn sức.",
            setId = "eq_set_cuu_tieu"
        ),
        EquipmentDef(
            id = "eq_hm_cloud",
            name = "Lưu Vân Tử Kim Quán",
            slot = EquipmentSlot.HELMET,
            rarity = ItemRarity.DIA,
            priceCopper = 195_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(spirit = 22, comprehension = 18, vitality = 12),
            maxHpBonus = 360.0,
            hpRegenBonus = 0.16,
            description = "Đạo quán tử kim khắc vân mây, ngưng tụ thần thức cực nhanh.",
            setId = "eq_set_cuu_tieu"
        ),
        EquipmentDef(
            id = "eq_ar_cloud",
            name = "Lưu Vân Huyền Bào",
            slot = EquipmentSlot.ARMOR,
            rarity = ItemRarity.DIA,
            priceCopper = 240_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(vitality = 26, spirit = 18, comprehension = 10),
            maxHpBonus = 520.0,
            hpRegenBonus = 0.25,
            description = "Đạo bào cổ dệt văn mây xanh, tự động tụ linh hộ thân.",
            setId = "eq_set_cuu_tieu"
        ),
        EquipmentDef(
            id = "eq_wp_dai_tong_su",
            name = "Long Tuyền Hóa Kình Thương",
            slot = EquipmentSlot.WEAPON,
            rarity = ItemRarity.DIA,
            priceCopper = 260_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(strength = 30, vitality = 18, agility = 20),
            hpRegenBonus = 0.18,
            description = "Thần thương đúc từ tinh thiết Long Tuyền, phóng xuất Hóa Kình như rồng.",
            setId = "eq_set_cuu_tieu"
        ),

        // --- 6 & 7. Hậu Thiên & Tiên Thiên (Bộ Cửu Tiêu Thần Trang) ---
        EquipmentDef(
            id = "eq_ac_nineheavens",
            name = "Cửu Tiêu Linh Ấn",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.THIEN,
            priceCopper = 880_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(strength = 18, vitality = 22, agility = 18, spirit = 36, comprehension = 34),
            maxHpBonus = 800.0,
            maxStaminaBonus = 240.0,
            hpRegenBonus = 0.45,
            staminaRegenBonus = 0.45,
            description = "Tín vật thượng cổ cộng hưởng thẳng với Chân Khí Hậu Thiên.",
            setId = "eq_set_cuu_tieu"
        ),
        EquipmentDef(
            id = "eq_wp_hau_thien",
            name = "Thái Hư Chân Khí Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = ItemRarity.DIA,
            priceCopper = 520_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(strength = 38, agility = 28, spirit = 26, comprehension = 20),
            hpRegenBonus = 0.28,
            description = "Thần kiếm ngưng tụ Chân Khí Hậu Thiên, kiếm mang dài ba trượng.",
            setId = "eq_set_tien_thien"
        ),
        EquipmentDef(
            id = "eq_ar_hau_thien",
            name = "Hậu Thiên Hỗn Nguyên Giáp",
            slot = EquipmentSlot.ARMOR,
            rarity = ItemRarity.DIA,
            priceCopper = 580_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(vitality = 38, spirit = 28, strength = 18),
            maxHpBonus = 1100.0,
            hpRegenBonus = 0.42,
            description = "Bí giáp hộ thể của cường giả Hậu Thiên, vạn pháp khó xâm.",
            setId = "eq_set_tien_thien"
        ),
        EquipmentDef(
            id = "eq_hm_tien_thien",
            name = "Cửu Tiêu Đế Ngọc Quán",
            slot = EquipmentSlot.HELMET,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_150_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(spirit = 48, comprehension = 42, vitality = 26),
            maxHpBonus = 1400.0,
            hpRegenBonus = 0.55,
            description = "Thần quán kết tinh từ ngọc tủy Cửu Tiêu, khai mở linh giác Tiên Thiên.",
            setId = "eq_set_tien_thien"
        ),
        EquipmentDef(
            id = "eq_pt_tien_thien",
            name = "Tiên Thiên Tinh Vân Hộ Thoái",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_050_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(agility = 44, vitality = 36, strength = 28),
            maxHpBonus = 1200.0,
            maxStaminaBonus = 460.0,
            staminaRegenBonus = 0.58,
            description = "Dệt từ sợi tinh quang, thân pháp như điện xẹt giữa trời sao.",
            setId = "eq_set_tien_thien"
        ),
        EquipmentDef(
            id = "eq_bt_tien_thien",
            name = "Lăng Tiêu Ngự Phong Hài",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.THIEN,
            priceCopper = 980_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(agility = 50, comprehension = 30),
            maxStaminaBonus = 520.0,
            staminaRegenBonus = 0.65,
            description = "Đạp gió bước trên mây, tốc độ tu hành và di chuyển cực hạn.",
            setId = "eq_set_tien_thien"
        ),
        EquipmentDef(
            id = "eq_ac_tien_thien",
            name = "Thập Tuyệt Tạo Hóa Ngọc Bội",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_650_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(strength = 36, vitality = 36, agility = 36, spirit = 52, comprehension = 52),
            maxHpBonus = 1800.0,
            maxStaminaBonus = 600.0,
            hpRegenBonus = 0.85,
            staminaRegenBonus = 0.85,
            description = "Chí bảo Tiên Thiên chứa đựng nguyên khí tạo hóa vĩnh hằng.",
            setId = "eq_set_tien_thien"
        )
    )

    // ==================== TỬU QUÁN: MÓN ĂN & MỸ TỬU THEO CẢNH GIỚI ====================
    val foods: List<FoodDef> = listOf(
        // Phàm Nhân
        FoodDef("food_tea", "Trà Xanh Thôn Quê", 25L, 8.0, 22.0, "Ấm bụng, giải khát nhanh sau buổi làm đồng.", MajorRealm.PHAM_NHAN),
        FoodDef("food_mantou", "Màn Thầu Nóng Hổi", 60L, 18.0, 42.0, "Hai chiếc màn thầu trắng mềm bổ sung thể lực.", MajorRealm.PHAM_NHAN),
        FoodDef("food_noodle", "Mì Thịt Kho Huyện Trấn", 150L, 45.0, 75.0, "Nước dùng đậm đà, hồi nhanh sinh lực lẫn thể lực.", MajorRealm.PHAM_NHAN, qiBloodGain = 2.0),
        FoodDef("food_rice_wine", "Thanh Khê Mễ Tửu", 280L, 60.0, 95.0, "Rượu gạo ủ chum ấm kinh mạch, trợ thêm chút Khí Huyết.", MajorRealm.PHAM_NHAN, qiBloodGain = 5.0),
        // Minh Kình
        FoodDef("food_chicken", "Gà Hầm Kỷ Tử", 420L, 120.0, 140.0, "Món bổ dưỡng giúp võ giả khôi phục khí sắc.", MajorRealm.MINH_KINH, qiBloodGain = 10.0),
        FoodDef("food_tiger_wine", "Hổ Cốt Tráng Kình Tửu", 950L, 210.0, 200.0, "Mỹ tửu ngâm dược thảo tráng cốt, tăng thể lực & Nội Kình.", MajorRealm.MINH_KINH, qiBloodGain = 18.0),
        // Ám Kình
        FoodDef("food_deer", "Lẩu Nhung Hươu Dược Thiện", 1_500L, 450.0, 320.0, "Hầm cùng thảo dược quý, hồi phục dồi dào cho cao thủ Ám Kình.", MajorRealm.AM_KINH, qiBloodGain = 28.0),
        FoodDef("food_orchid_wine", "Túy Nguyệt Ngọc Lộ Tửu", 2_800L, 620.0, 420.0, "Rượu ủ hoa lan núi cao, thanh lọc nội tức.", MajorRealm.AM_KINH, qiBloodGain = 42.0),
        // Tông Sư
        FoodDef("food_feast", "Ngọc Lộ Tiên Yến", 5_500L, 1_100.0, 560.0, "Yến tiệc thượng hạng dành cho cao thủ Tông Sư.", MajorRealm.TONG_SU, qiBloodGain = 70.0),
        FoodDef("food_bamboo_wine", "Trúc Diệp Thanh Bách Niên", 9_000L, 1_450.0, 720.0, "Danh tửu ủ trăm năm dưới rặng trúc, dưỡng Hóa Kình.", MajorRealm.TONG_SU, qiBloodGain = 105.0),
        // Đại Tông Sư
        FoodDef("food_bear_paw", "Bát Trân Linh Thảo Yến", 18_000L, 2_200.0, 880.0, "Tám món kỳ trân nấu cùng nhân sâm núi cao.", MajorRealm.DAI_TONG_SU, qiBloodGain = 160.0),
        // Hậu Thiên
        FoodDef("food_dragon_broth", "Long Tủy Ngọc Dịch Thang", 42_000L, 3_600.0, 1_150.0, "Canh linh thảo ngưng tụ Chân Khí Hậu Thiên.", MajorRealm.HAU_THIEN, qiBloodGain = 250.0),
        // Tiên Thiên
        FoodDef("food_immortal_wine", "Cửu Tiêu Quỳnh Tương Tửu", 95_000L, 6_000.0, 1_500.0, "Tiên tửu chí bảo của tửu quán, một chén hồi mãn sinh thể lực.", MajorRealm.TIEN_THIEN, qiBloodGain = 420.0)
    )

    // ==================== HẠT GIỐNG & LINH DƯỢC (10 LOẠI TƯƠNG ỨNG 10 CẤP ĐẤT 1-10) ====================
    val seeds: List<SeedDef> = listOf(
        // Cấp 1 — Phàm Phẩm
        SeedDef(
            id = "seed_barley",
            name = "Hạt Lúa Mạch Linh",
            cropId = "crop_barley",
            cropName = "Lúa Mạch Vàng",
            requiredSoilLevel = 1,
            rarity = ItemRarity.PHAM,
            seedPriceCopper = 30L,
            cropSellCopper = 95L,
            growSeconds = 12.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 3.0,
            isHerb = true,
            hpRestore = 12.0,
            staminaRestore = 18.0
        ),
        // Cấp 2 — Phàm Phẩm
        SeedDef(
            id = "seed_blood_grass",
            name = "Hạt Cỏ Huyết Nhung",
            cropId = "crop_blood_grass",
            cropName = "Cỏ Huyết Nhung",
            requiredSoilLevel = 2,
            rarity = ItemRarity.PHAM,
            seedPriceCopper = 75L,
            cropSellCopper = 190L,
            growSeconds = 20.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 8.0,
            isHerb = true,
            hpRestore = 20.0,
            staminaRestore = 8.0
        ),
        // Cấp 3 — Phàm Phẩm
        SeedDef(
            id = "seed_thanh_tam",
            name = "Hạt Thanh Tâm Thảo",
            cropId = "crop_thanh_tam",
            cropName = "Thanh Tâm Thảo",
            requiredSoilLevel = 3,
            rarity = ItemRarity.PHAM,
            seedPriceCopper = 180L,
            cropSellCopper = 460L,
            growSeconds = 28.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 14.0,
            isHerb = true,
            hpRestore = 24.0,
            staminaRestore = 28.0
        ),
        // Cấp 4 — Linh Phẩm
        SeedDef(
            id = "seed_jade_tea",
            name = "Hạt Trà Bích Ngọc",
            cropId = "crop_jade_tea",
            cropName = "Lá Trà Bích Ngọc",
            requiredSoilLevel = 4,
            rarity = ItemRarity.LINH,
            seedPriceCopper = 420L,
            cropSellCopper = 1_100L,
            growSeconds = 36.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 24.0,
            isHerb = true,
            hpRestore = 32.0,
            staminaRestore = 40.0
        ),
        // Cấp 5 — Linh Phẩm
        SeedDef(
            id = "seed_ginseng",
            name = "Hạt Nhân Sâm Núi",
            cropId = "crop_ginseng",
            cropName = "Nhân Sâm Mười Năm",
            requiredSoilLevel = 5,
            rarity = ItemRarity.LINH,
            seedPriceCopper = 950L,
            cropSellCopper = 2_500L,
            growSeconds = 48.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 40.0,
            isHerb = true,
            hpRestore = 65.0,
            staminaRestore = 25.0
        ),
        // Cấp 6 — Huyền Phẩm
        SeedDef(
            id = "seed_lingzhi",
            name = "Bào Tử Linh Chi Lam",
            cropId = "crop_lingzhi",
            cropName = "Linh Chi Lam Ngọc",
            requiredSoilLevel = 6,
            rarity = ItemRarity.HUYEN,
            seedPriceCopper = 2_400L,
            cropSellCopper = 6_400L,
            growSeconds = 62.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 68.0,
            isHerb = true,
            hpRestore = 95.0,
            staminaRestore = 45.0
        ),
        // Cấp 7 — Huyền Phẩm
        SeedDef(
            id = "seed_chu_qua",
            name = "Hạt Xích Diễm Chu Quả",
            cropId = "crop_chu_qua",
            cropName = "Xích Diễm Chu Quả",
            requiredSoilLevel = 7,
            rarity = ItemRarity.HUYEN,
            seedPriceCopper = 6_500L,
            cropSellCopper = 17_500L,
            growSeconds = 80.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 115.0,
            isHerb = true,
            hpRestore = 140.0,
            staminaRestore = 60.0,
            statBoost = StatBlock(strength = 1)
        ),
        // Cấp 8 — Địa Phẩm
        SeedDef(
            id = "seed_snow_lotus",
            name = "Hạt Tuyết Liên Cổ",
            cropId = "crop_snow_lotus",
            cropName = "Thiên Sơn Tuyết Liên",
            requiredSoilLevel = 8,
            rarity = ItemRarity.DIA,
            seedPriceCopper = 18_000L,
            cropSellCopper = 48_000L,
            growSeconds = 100.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 185.0,
            isHerb = true,
            hpRestore = 220.0,
            staminaRestore = 90.0,
            statBoost = StatBlock(vitality = 1, spirit = 1)
        ),
        // Cấp 9 — Thiên Phẩm
        SeedDef(
            id = "seed_sky_fruit",
            name = "Hạt Cửu Tiêu Linh Quả",
            cropId = "crop_sky_fruit",
            cropName = "Cửu Tiêu Linh Quả",
            requiredSoilLevel = 9,
            rarity = ItemRarity.THIEN,
            seedPriceCopper = 52_000L,
            cropSellCopper = 140_000L,
            growSeconds = 130.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 300.0,
            isHerb = true,
            hpRestore = 340.0,
            staminaRestore = 140.0,
            statBoost = StatBlock(agility = 1, comprehension = 1)
        ),
        // Cấp 10 — Thiên Phẩm (Tử Kim)
        SeedDef(
            id = "seed_tu_kim_lien",
            name = "Hạt Tử Kim Đạo Liên",
            cropId = "crop_tu_kim_lien",
            cropName = "Tử Kim Đạo Liên",
            requiredSoilLevel = 10,
            rarity = ItemRarity.THIEN,
            seedPriceCopper = 150_000L,
            cropSellCopper = 420_000L,
            growSeconds = 170.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 520.0,
            isHerb = true,
            statBoost = StatBlock(
                strength = 2,
                vitality = 2,
                agility = 2,
                spirit = 2,
                comprehension = 2
            ),
            restoreFullVitals = true
        )
    )

    // ==================== LÀM THUÊ TẠI THÔN ====================
    val villageJobs: List<VillageJobDef> = listOf(
        VillageJobDef(
            id = "job_water",
            name = "Gánh Nước Đầu Thôn",
            durationSeconds = 4.0,
            staminaCost = 5.0,
            rewardCopper = 180L,
            statFocus = "Thể Chất",
            temperChance = 0.20,
            description = "Gánh nước giếng cho các hộ quanh làng, công nhanh dễ làm."
        ),
        VillageJobDef(
            id = "job_wood",
            name = "Chẻ Củi Đổi Gạo",
            durationSeconds = 6.0,
            staminaCost = 8.0,
            rewardCopper = 420L,
            statFocus = "Sức Mạnh",
            temperChance = 0.25,
            description = "Chẻ củi khô cho lò rèn, rèn lực tay vững chãi."
        ),
        VillageJobDef(
            id = "job_grain",
            name = "Bốc Vác Kho Thóc",
            durationSeconds = 9.0,
            staminaCost = 12.0,
            rewardCopper = 950L,
            statFocus = "Sức Mạnh",
            temperChance = 0.30,
            description = "Khuân bao lúa lên xe ngựa, gần tròn 1 bạc mỗi chuyến."
        ),
        VillageJobDef(
            id = "job_herbs",
            name = "Hái Thuốc Sườn Đồi",
            durationSeconds = 12.0,
            staminaCost = 15.0,
            rewardCopper = 1_850L,
            statFocus = "Ngộ Tính",
            temperChance = 0.35,
            description = "Tìm thảo dược hoang giao cho tiệm thuốc huyện trấn."
        ),
        VillageJobDef(
            id = "job_patrol",
            name = "Tuần Đêm Bảo Thôn",
            durationSeconds = 16.0,
            staminaCost = 20.0,
            rewardCopper = 3_600L,
            statFocus = "Thân Pháp",
            temperChance = 0.40,
            description = "Canh gác cổng làng ban đêm, xua đuổi sơn tặc lẻ tẻ."
        ),
        VillageJobDef(
            id = "job_escort",
            name = "Hộ Tống Thương Đội",
            durationSeconds = 22.0,
            staminaCost = 28.0,
            rewardCopper = 12_000L,
            minRealm = MajorRealm.MINH_KINH,
            statFocus = "Tinh Thần",
            temperChance = 0.45,
            description = "Bảo kê xe hàng vượt đèo sang phủ kế bên, thù lao hậu hĩnh."
        )
    )

    // ==================== KHU SẢN NGHIỆP ====================
    val businesses: List<BusinessDef> = listOf(
        BusinessDef(
            id = "biz_tea_stall",
            name = "Quán Trà Đầu Ngõ",
            priceCopper = 3_500L,
            incomePerMinuteCopper = 900L, // 15 đồng/s
            description = "Sạp trà mộc mạc đón khách bộ hành nghỉ chân."
        ),
        BusinessDef(
            id = "biz_rice_mill",
            name = "Xưởng Xay Xát Lúa",
            priceCopper = 14_000L,
            incomePerMinuteCopper = 3_600L, // 60 đồng/s
            description = "Xay thóc cho cả ba thôn lân cận, thu bạc đều đặn."
        ),
        BusinessDef(
            id = "biz_herb_shop",
            name = "Dược Đường Thanh Tâm",
            priceCopper = 55_000L,
            incomePerMinuteCopper = 14_400L, // 240 đồng/s
            description = "Thu mua thảo dược và bào chế thuốc trị thương."
        ),
        BusinessDef(
            id = "biz_forge",
            name = "Lò Rèn Hàn Thiết",
            priceCopper = 180_000L,
            incomePerMinuteCopper = 48_000L, // 800 đồng/s
            description = "Đúc nông cụ và binh khí cho võ giả qua đường."
        ),
        BusinessDef(
            id = "biz_inn",
            name = "Tửu Lâu Bích Ngọc",
            priceCopper = 600_000L,
            incomePerMinuteCopper = 165_000L, // 2 bạc 750 đồng/s
            description = "Tửu lâu nổi danh khắp huyện, tấp nập thương nhân."
        ),
        BusinessDef(
            id = "biz_guild",
            name = "Tiêu Cục Cửu Tiêu",
            priceCopper = 2_000_000L, // 2 Vàng
            incomePerMinuteCopper = 600_000L, // 10 bạc/s
            description = "Thương hội hộ tống liên tỉnh, sinh lời không ngừng."
        ),
        BusinessDef(
            id = "biz_silk_house",
            name = "Lăng La Tơ Lụa Phường",
            priceCopper = 5_500_000L, // 5 Vàng 500 Bạc
            incomePerMinuteCopper = 1_800_000L, // 30 bạc/s
            description = "Phường dệt gấm vóc cung cấp cho phủ thành các tỉnh.",
            minRealm = MajorRealm.AM_KINH
        ),
        BusinessDef(
            id = "biz_jade_mine",
            name = "Bích Ngọc Khoáng Mạch",
            priceCopper = 18_000_000L, // 18 Vàng
            incomePerMinuteCopper = 6_000_000L, // 100 bạc/s
            description = "Khai thác linh ngọc trong sơn mạch, tiền bạc chảy như suối.",
            minRealm = MajorRealm.TONG_SU
        ),
        BusinessDef(
            id = "biz_treasure_pavilion",
            name = "Tụ Bảo Hoàng Các",
            priceCopper = 65_000_000L, // 65 Vàng
            incomePerMinuteCopper = 24_000_000L, // 400 bạc/s
            description = "Đấu giá thần binh và bảo vật giang hồ quy mô liên châu.",
            minRealm = MajorRealm.DAI_TONG_SU
        ),
        BusinessDef(
            id = "biz_sky_bank",
            name = "Cửu Tiêu Ngân Trang",
            priceCopper = 220_000_000L, // 220 Vàng
            incomePerMinuteCopper = 90_000_000L, // 1 Vàng 500 Bạc/s
            description = "Tổng hành dinh tiền trang lưu thông ngân phiếu khắp thiên hạ.",
            minRealm = MajorRealm.HAU_THIEN
        )
    )

    fun martialArtById(id: String): MartialArtDef? = martialArts.find { it.id == id }
    fun martialSetById(id: String): MartialSetDef? = martialSets.find { it.id == id }
    fun martialSetForArt(artId: String): MartialSetDef? = martialSets.find { artId in it.martialArtIds }
    fun equipmentById(id: String): EquipmentDef? = equipments.find { it.id == id }
    fun equipmentSetById(id: String): EquipmentSetDef? = equipmentSets.find { it.id == id }
    fun consumableById(id: String): ConsumableDef? = consumables.find { it.id == id }
    fun foodById(id: String): FoodDef? = foods.find { it.id == id }
    fun seedById(id: String): SeedDef? = seeds.find { it.id == id }
    fun seedByCropId(cropId: String): SeedDef? = seeds.find { it.cropId == cropId }
    fun jobById(id: String): VillageJobDef? = villageJobs.find { it.id == id }
    fun businessById(id: String): BusinessDef? = businesses.find { it.id == id }

    fun businessUpgradeCost(def: BusinessDef, currentLevel: Int): Long {
        if (currentLevel <= 0) return def.priceCopper
        val factor = Math.pow(1.48, currentLevel.toDouble())
        return (def.priceCopper * factor).toLong()
    }

    fun monthlyTuitionCost(realm: MajorRealm): Long = SECT_MONTHLY_TUITION_BASE
}
