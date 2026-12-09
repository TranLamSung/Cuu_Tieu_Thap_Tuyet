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
        AutoCultivatePack(goldCost = 1L, durationSec = 60.0, label = "Nhất Khắc (60s)"),
        AutoCultivatePack(goldCost = 5L, durationSec = 300.0, label = "Ngũ Khắc (300s)"),
        AutoCultivatePack(goldCost = 10L, durationSec = 600.0, label = "Thập Khắc (600s)")
    )

    // ==================== VÕ QUÁN: 10 CẤP BẬC TỪ KÝ DANH ĐẾN QUÁN CHỦ ====================
    const val MAX_SECT_RANK: Int = 10
    const val SECT_CAREER_CONTRIB_PER_CYCLE: Double = 15.0
    const val SECT_CAREER_CONTRIB_PER_MONTH: Double = 45.0
    const val SECT_PRACTICE_CONTRIB_GAIN: Double = 30.0
    const val SECT_PRACTICE_STAMINA_COST: Double = 10.0
    const val SECT_PRACTICE_COST_COPPER: Long = 9_000L   // 9 Bạc / lần Khảo Hạch

    val sectRanks: List<SectRankDef> = listOf(
        SectRankDef(
            rank = 1,
            title = "Ký Danh Đệ Tử",
            requiredContribution = 0.0,
            monthlyTuitionCopper = 3_000L, // 3 Bạc
            rewardConsumableIds = listOf("pill_khi_huyet_so" to 3),
            summaryNote = "Đóng 3 Bạc/tháng • +3 Khí Huyết Đan"
        ),
        SectRankDef(
            rank = 2,
            title = "Ngoại Môn Đệ Tử",
            requiredContribution = 60.0,
            monthlyTuitionCopper = 5_000L, // 5 Bạc
            rewardConsumableIds = listOf("pill_khi_huyet_so" to 4),
            summaryNote = "Đóng 5 Bạc/tháng • +4 Khí Huyết Đan"
        ),
        SectRankDef(
            rank = 3,
            title = "Nội Môn Đệ Tử",
            requiredContribution = 140.0,
            monthlyTuitionCopper = 8_000L, // 8 Bạc
            rewardConsumableIds = listOf("pill_khi_huyet_so" to 5),
            summaryNote = "Đóng 8 Bạc/tháng • +5 Khí Huyết Đan"
        ),
        SectRankDef(
            rank = 4,
            title = "Chân Truyền Đệ Tử",
            requiredContribution = 260.0,
            monthlyTuitionCopper = 12_000L, // 12 Bạc
            rewardConsumableIds = listOf("pill_khi_huyet_so" to 6),
            summaryNote = "Đóng 12 Bạc/tháng • +6 Khí Huyết Đan"
        ),
        SectRankDef(
            rank = 5,
            title = "Chấp Sự",
            requiredContribution = 420.0,
            monthlyTuitionCopper = 18_000L, // 18 Bạc
            rewardConsumableIds = listOf("pill_tu_kinh" to 2),
            summaryNote = "Đóng 18 Bạc/tháng • +2 Tụ Kình Đan"
        ),
        SectRankDef(
            rank = 6,
            title = "Giáo Tập",
            requiredContribution = 650.0,
            monthlyTuitionCopper = 26_000L, // 26 Bạc
            rewardConsumableIds = listOf("pill_tu_kinh" to 3),
            summaryNote = "Đóng 26 Bạc/tháng • +3 Tụ Kình Đan"
        ),
        SectRankDef(
            rank = 7,
            title = "Đường Chủ",
            requiredContribution = 950.0,
            monthlyTuitionCopper = 0L,
            monthlyStipendCopper = 18_000L, // Bổng lộc 18 Bạc/tháng
            rewardConsumableIds = listOf("pill_tu_kinh" to 2, "meat_ho_cot" to 1),
            summaryNote = "Miễn học phí • Bổng lộc 18 Bạc + 2 Tụ Kình Đan + 1 Thịt Hổ Cốt Quý"
        ),
        SectRankDef(
            rank = 8,
            title = "Trưởng Lão",
            requiredContribution = 1_350.0,
            monthlyTuitionCopper = 0L,
            monthlyStipendCopper = 55_000L, // Bổng lộc 55 Bạc/tháng
            rewardConsumableIds = listOf("pill_hoa_kinh" to 2, "meat_huyen_giao" to 2),
            summaryNote = "Miễn học phí • Bổng lộc 55 Bạc + 2 Hóa Kình Đan + 2 Thịt Huyền Giao Long"
        ),
        SectRankDef(
            rank = 9,
            title = "Phó Quán Chủ",
            requiredContribution = 1_900.0,
            monthlyTuitionCopper = 0L,
            monthlyStipendCopper = 140_000L, // Bổng lộc 140 Bạc/tháng
            rewardConsumableIds = listOf("pill_chan_khi" to 2, "meat_ky_lan" to 2),
            summaryNote = "Miễn học phí • Bổng lộc 140 Bạc + 2 Chân Khí Đan + 2 Thịt Kỳ Lân"
        ),
        SectRankDef(
            rank = 10,
            title = "Quán Chủ",
            requiredContribution = 2_600.0,
            monthlyTuitionCopper = 0L,
            monthlyStipendCopper = 0L,
            summaryNote = "Chưởng quản Thanh Vân Võ Quán • Sáp nhập thành Sản Nghiệp Cấp 1"
        )
    )

    fun sectRankDef(rank: Int): SectRankDef =
        sectRanks.find { it.rank == rank.coerceIn(1, MAX_SECT_RANK) } ?: sectRanks.first()

    fun nextSectRankDef(rank: Int): SectRankDef? =
        sectRanks.find { it.rank == rank + 1 }

    fun monthlyTuitionCostForRank(rank: Int): Long = sectRankDef(rank).monthlyTuitionCopper

    val plotUnlockCosts: List<Long> = listOf(
        0L,
        0L,
        4_200L,     // Ô 3: 4 Bạc 200 Đồng
        12_500L,    // Ô 4: 12 Bạc 500 Đồng
        38_000L,    // Ô 5: 38 Bạc
        110_000L,   // Ô 6: 110 Bạc
        260_000L,   // Ô 7: 260 Bạc
        620_000L,   // Ô 8: 620 Bạc
        1_400_000L  // Ô 9: 1 Vàng 400 Bạc
    )

    fun soilUpgradeCost(currentLevel: Int): Long = when (currentLevel) {
        1 -> 4_500L       // 4 Bạc 500 Đồng -> Cấp 2
        2 -> 18_000L      // 18 Bạc -> Cấp 3
        3 -> 60_000L      // 60 Bạc -> Cấp 4
        4 -> 220_000L     // 220 Bạc -> Cấp 5
        5 -> 520_000L     // 520 Bạc -> Cấp 6
        6 -> 1_150_000L   // 1 Vàng 150 Bạc -> Cấp 7
        7 -> 2_600_000L   // 2 Vàng 600 Bạc -> Cấp 8
        8 -> 5_800_000L   // 5 Vàng 800 Bạc -> Cấp 9
        9 -> 13_000_000L  // 13 Vàng -> Cấp 10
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
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 2.0,
            statBonus = StatBlock(strength = 1, vitality = 2),
            hpRegenBonus = 0.02,
            description = "Tâm pháp nhập môn Thanh Vân Võ Quán (Phàm Phẩm Hạ), điều hòa gân cốt và khai mở tầng Khí Huyết.",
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
            id = "cp_tinh_tam_quyet",
            name = "Tĩnh Tâm Tụ Huyết Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.PHAM,
            priceCopper = 1_100L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 4.4,
            statBonus = StatBlock(vitality = 2, spirit = 2),
            hpRegenBonus = 0.02,
            description = "Tâm pháp Phàm Phẩm Hạ giữ tâm tĩnh lặng, tăng lượng Khí Huyết hấp thu mỗi chu thiên.",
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
            id = "cp_xich_huyet_tam_phap",
            name = "Xích Huyết Dưỡng Nguyên Pháp",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.PHAM,
            priceCopper = 3_200L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 6.2,
            statBonus = StatBlock(vitality = 5, spirit = 2),
            hpRegenBonus = 0.03,
            description = "Luyện hóa khí huyết tuần hoàn tứ chi, trợ lực tiến nhập Minh Kình.",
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
        MartialArtDef(
            id = "vk_thanh_phong_cuoc",
            name = "Thanh Phong Liên Hoàn Cước",
            type = MartialType.VO_KY,
            rarity = ItemRarity.PHAM,
            priceCopper = 4_100L,
            minRealm = MajorRealm.PHAM_NHAN,
            baseCycleYield = 3.5,
            statBonus = StatBlock(agility = 6),
            staminaRegenBonus = 0.02,
            description = "Cước pháp linh hoạt nhanh nhẹn, chuyên cường hóa thân pháp.",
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
            statBonus = StatBlock(strength = 4, vitality = 5),
            hpRegenBonus = 0.04,
            description = "Công pháp Phàm Phẩm thượng thừa chuyên rèn gân cốt đả thông Minh Kình.",
            grade = MartialGrade.PHAM_THUONG
        ),
        MartialArtDef(
            id = "cp_bach_luyen_kinh",
            name = "Bách Luyện Minh Kình Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.PHAM,
            priceCopper = 8_200L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 8.4,
            statBonus = StatBlock(vitality = 6, spirit = 5),
            hpRegenBonus = 0.04,
            staminaRegenBonus = 0.04,
            description = "Tôi luyện thể phách và nội tức, tụ Nội Kình nhanh chóng.",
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
            statBonus = StatBlock(strength = 8),
            description = "Chưởng lực phá đá nứt bia, phát huy cực đại Sức Mạnh ở Minh Kình.",
            grade = MartialGrade.PHAM_THUONG
        ),
        MartialArtDef(
            id = "vk_ho_hinh_quyen",
            name = "Mãnh Hổ Phá Sơn Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.PHAM,
            priceCopper = 9_500L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 4.8,
            statBonus = StatBlock(strength = 6, vitality = 4),
            description = "Quyền thế như hổ xuống núi, chấn động kình lực ngoại da.",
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
            statBonus = StatBlock(spirit = 6, comprehension = 4),
            hpRegenBonus = 0.06,
            staminaRegenBonus = 0.06,
            description = "Công pháp dẫn khí thanh minh, tăng mạnh Tinh Thần & Ngộ Tính tới Ám Kình.",
            grade = MartialGrade.HOANG
        ),
        MartialArtDef(
            id = "cp_liet_hoa_hoang_kinh",
            name = "Liệt Hỏa Phần Kình Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.LINH,
            priceCopper = 26_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 12.2,
            statBonus = StatBlock(strength = 10, spirit = 8),
            staminaRegenBonus = 0.08,
            description = "Tâm pháp thuần dương rực cháy, thúc đẩy Nội Kình vận chuyển mãnh liệt.",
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
            statBonus = StatBlock(vitality = 11, spirit = 12),
            hpRegenBonus = 0.09,
            staminaRegenBonus = 0.09,
            description = "Tâm pháp Hoàng Phẩm chuyên luyện Nội Kình ẩn tàng tới Ám Kình Viên Mãn.",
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
            statBonus = StatBlock(agility = 8, comprehension = 6),
            description = "Ba thức kiếm nhanh như mây trôi, mài giũa Thân Pháp và Ngộ Tính.",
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
            statBonus = StatBlock(vitality = 12),
            hpRegenBonus = 0.08,
            description = "Hoành luyện ngoại công hộ thể, chuyên cường hóa Thể Chất và hồi phục.",
            grade = MartialGrade.HOANG
        ),
        MartialArtDef(
            id = "vk_toai_phong_kiem",
            name = "Toái Phong Đoạt Mệnh Kiếm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.LINH,
            priceCopper = 34_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 7.4,
            statBonus = StatBlock(strength = 11, agility = 11),
            description = "Kiếm ảnh phân tách kình phong, phát huy Sức Mạnh & Thân Pháp ở Ám Kình.",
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
            statBonus = StatBlock(spirit = 14, comprehension = 10),
            hpRegenBonus = 0.14,
            staminaRegenBonus = 0.16,
            description = "Nội kình cuồn cuộn như sóng biển, khai mở Tinh Thần & Ngộ Tính tới Tông Sư.",
            grade = MartialGrade.HUYEN
        ),
        MartialArtDef(
            id = "cp_tu_ha_huyen_cong",
            name = "Tử Hà Huyền Chân Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.HUYEN,
            priceCopper = 88_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 23.0,
            statBonus = StatBlock(vitality = 16, spirit = 19),
            hpRegenBonus = 0.18,
            staminaRegenBonus = 0.18,
            description = "Hấp thu tử khí bình minh, luyện Nội Kình chuyển hóa Hóa Kình Tông Sư.",
            grade = MartialGrade.HUYEN
        ),
        MartialArtDef(
            id = "cp_van_kiem_quy_tong",
            name = "Vạn Kiếm Quy Tông Tâm Pháp",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.HUYEN,
            priceCopper = 125_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 27.5,
            statBonus = StatBlock(spirit = 28, comprehension = 24),
            hpRegenBonus = 0.20,
            staminaRegenBonus = 0.22,
            description = "Tâm pháp Huyền Phẩm ngưng luyện Hóa Kình sắc bén qua thần thức.",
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
            statBonus = StatBlock(agility = 22),
            staminaRegenBonus = 0.12,
            description = "Thân pháp khinh công thượng thừa, tập trung tuyệt đối vào Thân Pháp.",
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
            statBonus = StatBlock(strength = 18, comprehension = 16),
            description = "Chỉ kình âm nhu xuyên giáp, trợ lực ngưng tụ Hóa Kình Tông Sư.",
            grade = MartialGrade.HUYEN
        ),
        MartialArtDef(
            id = "vk_huyen_thiet_thuong",
            name = "Huyền Thiết Bát Quái Thương",
            type = MartialType.VO_KY,
            rarity = ItemRarity.HUYEN,
            priceCopper = 115_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 14.5,
            statBonus = StatBlock(strength = 24, vitality = 18),
            hpRegenBonus = 0.10,
            description = "Thương pháp xoay chuyển bát phương, kết hợp Sức Mạnh & Thể Chất.",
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
            statBonus = StatBlock(spirit = 42, comprehension = 38),
            hpRegenBonus = 0.30,
            staminaRegenBonus = 0.30,
            description = "Chuyển cương thành nhu, khai thông Tinh Thần & Ngộ Tính tới Hậu Thiên.",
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
            statBonus = StatBlock(vitality = 50, spirit = 42),
            hpRegenBonus = 0.40,
            staminaRegenBonus = 0.35,
            description = "Dẫn địa mạch linh khí nhập thể, đặt nền móng Thể Chất cho Chân Khí.",
            grade = MartialGrade.DIA
        ),
        MartialArtDef(
            id = "cp_thien_canh_dia_sat",
            name = "Thiên Cương Địa Sát Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.DIA,
            priceCopper = 580_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 56.0,
            statBonus = StatBlock(strength = 62, vitality = 64),
            hpRegenBonus = 0.46,
            staminaRegenBonus = 0.42,
            description = "Hợp nhất thiên cương địa sát, đẩy Sức Mạnh & Thể Chất lên đỉnh Hậu Thiên.",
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
            statBonus = StatBlock(strength = 54),
            description = "Chưởng phong chấn nát không trung, dồn toàn lực vào Sức Mạnh.",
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
            statBonus = StatBlock(strength = 44, agility = 32),
            description = "Đao khí hoành tảo thiên quân, sắc bén về Sức Mạnh & Thân Pháp.",
            grade = MartialGrade.DIA
        ),
        MartialArtDef(
            id = "vk_dia_long_chuan_quyen",
            name = "Địa Long Phiên Thiên Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.DIA,
            priceCopper = 490_000L,
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 30.0,
            statBonus = StatBlock(strength = 48, vitality = 42),
            hpRegenBonus = 0.25,
            description = "Quyền kình chấn động sơn xuyên, chuyên dùng ở cảnh giới Hậu Thiên.",
            grade = MartialGrade.DIA
        ),
        // Thiên Phẩm (hỗ trợ tối đa Tiên Thiên)
        MartialArtDef(
            id = "cp_thai_co_hon_don",
            name = "Thái Cổ Hỗn Độn Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.THIEN,
            priceCopper = 920_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 68.0,
            statBonus = StatBlock(spirit = 88, comprehension = 78),
            hpRegenBonus = 0.62,
            staminaRegenBonus = 0.62,
            description = "Thần công thượng cổ khai mở cực hạn Tinh Thần & Ngộ Tính tới Tiên Thiên.",
            grade = MartialGrade.THIEN
        ),
        MartialArtDef(
            id = "cp_cuu_tieu_thap_tuyet",
            name = "Cửu Tiêu Thập Tuyệt Chân Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_200_000L, // 1 Vàng 200 Bạc
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 82.0,
            statBonus = StatBlock(spirit = 104, comprehension = 98),
            hpRegenBonus = 0.75,
            staminaRegenBonus = 0.75,
            description = "Trấn thế kỳ thư tụ Chân Khí Tiên Thiên, tăng mạnh Tinh Thần & Ngộ Tính.",
            grade = MartialGrade.THIEN
        ),
        MartialArtDef(
            id = "cp_van_co_thanh_thanh",
            name = "Vạn Cổ Trường Thanh Đạo Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_650_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 98.0,
            statBonus = StatBlock(vitality = 128, spirit = 110),
            hpRegenBonus = 0.95,
            staminaRegenBonus = 0.95,
            description = "Đạo quyết vô thượng bồi dưỡng Thể Chất trường sinh và Chân Khí vô tận.",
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
            statBonus = StatBlock(agility = 78, comprehension = 58),
            description = "Nhất kiếm xé mây xanh, chuyên luyện Thân Pháp và Ngộ Tính cực hạn.",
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
            statBonus = StatBlock(strength = 88, agility = 80),
            hpRegenBonus = 0.45,
            description = "Thập thức kiếm ý vô song, tập trung vào Sức Mạnh & Thân Pháp đỉnh cao.",
            grade = MartialGrade.THIEN
        ),
        MartialArtDef(
            id = "vk_thien_loi_cuu_phap",
            name = "Cửu Tiêu Thần Lôi Chỉ",
            type = MartialType.VO_KY,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_850_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 62.0,
            statBonus = StatBlock(strength = 104, agility = 94),
            staminaRegenBonus = 0.55,
            description = "Dẫn cửu thiên thần lôi tụ nơi đầu ngón tay, tuyệt kỹ đỉnh cao Tiên Thiên.",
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
            id = "set_tho_nap_co",
            name = "Bộ Tĩnh Tâm Thổ Nạp",
            martialArtIds = listOf("cp_dan_khi_tho_nap", "cp_tinh_tam_quyet", "vk_thiet_quyen_co"),
            statBonus = StatBlock(strength = 3, vitality = 4, spirit = 3),
            hpRegenBonus = 0.05,
            cultivationSpeedBonusPct = 10.0,
            maxStaminaBonusPct = 8.0,
            effectSummary = "+10% Tốc độ vận công • +8% Thể lực tối đa • Hồi Sinh Lực +0.05/s • +3 SM/TT, +4 TC"
        ),
        MartialSetDef(
            id = "set_khai_son_pham",
            name = "Bộ Cương Thạch Khai Sơn",
            martialArtIds = listOf("cp_xich_huyet_tam_phap", "vk_thanh_phong_cuoc", "cp_cuong_thach_cong", "vk_toai_thach_chuong"),
            statBonus = StatBlock(strength = 6, vitality = 6, agility = 4),
            hpRegenBonus = 0.08,
            cultivationSpeedBonusPct = 12.0,
            maxHpBonusPct = 10.0,
            effectSummary = "+12% Tốc độ vận công • +10% Sinh lực tối đa • Hồi Sinh Lực +0.08/s • +6 SM & TC, +4 TP"
        ),
        MartialSetDef(
            id = "set_thanh_van",
            name = "Bộ Thanh Vân Hoàng Ngọc",
            martialArtIds = listOf("cp_huyen_ngoc_cong", "vk_thiet_bo_sam", "vk_thanh_van_kiem", "cp_hoang_sa_am_kinh"),
            statBonus = StatBlock(vitality = 6, spirit = 5, comprehension = 5),
            staminaRegenBonus = 0.12,
            cultivationSpeedBonusPct = 14.0,
            maxStaminaBonusPct = 12.0,
            effectSummary = "+14% Tốc độ vận công • +12% Thể lực tối đa • Hồi Thể Lực +0.12/s • +6 TC, +5 TT & NT"
        ),
        MartialSetDef(
            id = "set_liet_hoa_hoang",
            name = "Bộ Liệt Hỏa Toái Phong",
            martialArtIds = listOf("cp_bach_luyen_kinh", "vk_ho_hinh_quyen", "cp_liet_hoa_hoang_kinh", "vk_toai_phong_kiem"),
            statBonus = StatBlock(strength = 10, vitality = 8, agility = 8),
            hpRegenBonus = 0.12,
            cultivationSpeedBonusPct = 15.0,
            maxHpBonusPct = 14.0,
            effectSummary = "+15% Tốc độ vận công • +14% Sinh lực tối đa • Hồi Sinh Lực +0.12/s • +10 SM, +8 TC & TP"
        ),
        MartialSetDef(
            id = "set_bich_hai",
            name = "Bộ Bích Hải Du Vân",
            martialArtIds = listOf("cp_bich_hai_trieu_sinh", "vk_du_van_bo", "vk_huyen_am_chi"),
            statBonus = StatBlock(agility = 10, spirit = 10, comprehension = 8),
            hpRegenBonus = 0.15,
            cultivationSpeedBonusPct = 16.0,
            maxHpBonusPct = 15.0,
            effectSummary = "+16% Tốc độ vận công • +15% Sinh lực tối đa • Hồi Sinh Lực +0.15/s • +10 TP & TT, +8 NT"
        ),
        MartialSetDef(
            id = "set_tu_ha_huyen",
            name = "Bộ Tử Hà Vạn Kiếm",
            martialArtIds = listOf("cp_tu_ha_huyen_cong", "cp_van_kiem_quy_tong", "vk_huyen_thiet_thuong"),
            statBonus = StatBlock(strength = 14, vitality = 14, spirit = 16, comprehension = 12),
            hpRegenBonus = 0.22,
            staminaRegenBonus = 0.22,
            cultivationSpeedBonusPct = 18.0,
            maxStaminaBonusPct = 16.0,
            effectSummary = "+18% Tốc độ vận công • +16% Thể lực tối đa • Hồi Sinh/Thể Lực +0.22/s • +14 SM/TC, +16 TT"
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
            effectSummary = "+20% Tốc độ vận công • +20% Sinh lực tối đa • Hồi Sinh/Thể Lực +0.30/s • +18 SM & TC, +14 NT"
        ),
        MartialSetDef(
            id = "set_thien_cuong_long",
            name = "Bộ Thiên Cương Địa Long",
            martialArtIds = listOf("cp_thien_canh_dia_sat", "vk_dia_long_chuan_quyen", "cp_thai_co_hon_don"),
            statBonus = StatBlock(strength = 26, vitality = 26, spirit = 26, comprehension = 22),
            hpRegenBonus = 0.45,
            staminaRegenBonus = 0.45,
            cultivationSpeedBonusPct = 24.0,
            maxHpBonusPct = 22.0,
            effectSummary = "+24% Tốc độ vận công • +22% Sinh lực tối đa • Hồi Sinh/Thể Lực +0.45/s • +26 SM/TC/TT"
        ),
        MartialSetDef(
            id = "set_cuu_tieu",
            name = "Bộ Cửu Tiêu Thập Tuyệt",
            martialArtIds = listOf("cp_cuu_tieu_thap_tuyet", "cp_van_co_thanh_thanh", "vk_thien_ngoai_phi_tien", "vk_cuu_tieu_kiem_quyet", "vk_thien_loi_cuu_phap"),
            statBonus = StatBlock(strength = 36, vitality = 36, agility = 36, spirit = 36, comprehension = 36),
            hpRegenBonus = 0.70,
            staminaRegenBonus = 0.70,
            cultivationSpeedBonusPct = 30.0,
            maxHpBonusPct = 28.0,
            maxStaminaBonusPct = 24.0,
            effectSummary = "+30% Tốc độ vận công • +28% Sinh lực • +24% Thể lực • +36 Ngũ Đại Căn Cốt"
        )
    )

    fun thamNgoCost(rarity: ItemRarity): Long = when (rarity) {
        ItemRarity.PHAM -> 650L
        ItemRarity.LINH -> 2_000L
        ItemRarity.HUYEN -> 6_800L
        ItemRarity.DIA -> 20_000L
        ItemRarity.THIEN -> 58_000L
    }

    // ==================== ĐAN DƯỢC & THUỐC (ĐỦ MỌI CẤP CẢNH GIỚI) ====================
    val consumables: List<ConsumableDef> = listOf(
        // Hồi phục Sinh Lực / Thể Lực các bậc
        ConsumableDef(
            id = "pill_kim_sang",
            name = "Kim Sang Dược",
            rarity = ItemRarity.PHAM,
            priceCopper = 320L,
            hpRestore = 55.0,
            description = "Linh tán trị thương cổ phương, hồi nhanh 55 Sinh Lực.",
            minRealm = MajorRealm.PHAM_NHAN
        ),
        ConsumableDef(
            id = "pill_hoi_luc",
            name = "Hồi Lực Hoàn",
            rarity = ItemRarity.PHAM,
            priceCopper = 380L,
            staminaRestore = 60.0,
            description = "Bổ sung 60 Thể Lực để tiếp tục rèn luyện hoặc hành tẩu.",
            minRealm = MajorRealm.PHAM_NHAN
        ),
        ConsumableDef(
            id = "pill_tieu_hoan_dan",
            name = "Tiểu Hoàn Đan",
            rarity = ItemRarity.LINH,
            priceCopper = 2_100L,
            hpRestore = 240.0,
            staminaRestore = 140.0,
            description = "Linh đan trị nội thương, hồi +240 Sinh Lực và +140 Thể Lực.",
            minRealm = MajorRealm.MINH_KINH
        ),
        ConsumableDef(
            id = "pill_dai_hoan_dan",
            name = "Đại Hoàn Đan",
            rarity = ItemRarity.HUYEN,
            priceCopper = 12_500L,
            hpRestore = 850.0,
            staminaRestore = 320.0,
            description = "Danh dược giang hồ hồi +850 Sinh Lực và +320 Thể Lực tức thời.",
            minRealm = MajorRealm.TONG_SU
        ),
        ConsumableDef(
            id = "pill_sinh_sinh_tao_hoa",
            name = "Sinh Sinh Tạo Hóa Đan",
            rarity = ItemRarity.DIA,
            priceCopper = 68_000L,
            hpRestore = 2_800.0,
            staminaRestore = 800.0,
            description = "Kỳ đan dưỡng nguyên khí, hồi +2800 Sinh Lực và +800 Thể Lực.",
            minRealm = MajorRealm.HAU_THIEN
        ),

        // Đan Khí Huyết & Phá Cảnh (Phàm Nhân -> Minh Kình)
        ConsumableDef(
            id = "pill_khi_huyet_so",
            name = "Tráng Cốt Khí Huyết Đan",
            rarity = ItemRarity.PHAM,
            priceCopper = 1_800L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 45.0,
            description = "Nén thêm +45 Khí Huyết (hiệu lực đến cực hạn 999 cho Phàm Nhân).",
            minRealm = MajorRealm.PHAM_NHAN
        ),
        ConsumableDef(
            id = "pill_long_huyet",
            name = "Xích Huyết Ngưng Tủy Đan",
            rarity = ItemRarity.LINH,
            priceCopper = 7_200L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 180.0,
            hpRestore = 60.0,
            description = "Linh đan thượng hạng nén +180 Khí Huyết một lần dùng.",
            minRealm = MajorRealm.PHAM_NHAN
        ),
        ConsumableDef(
            id = "pill_pha_minh_dan",
            name = "Trúc Cơ Phá Kình Đan",
            rarity = ItemRarity.LINH,
            priceCopper = 14_000L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 400.0,
            hpRestore = 100.0,
            staminaRestore = 80.0,
            description = "Phá Cảnh Đan sơ cấp giúp Phàm Nhân nhanh chóng đạt 999 Khí Huyết tiến vào Minh Kình.",
            minRealm = MajorRealm.PHAM_NHAN
        ),

        // Đan Nội Kình & Phá Cảnh (Minh Kình -> Ám Kình -> Tông Sư)
        ConsumableDef(
            id = "pill_tu_kinh",
            name = "Tụ Kình Đan",
            rarity = ItemRarity.LINH,
            priceCopper = 6_500L,
            targetResource = RealmResourceType.INTERNAL_FORCE,
            resourceGain = 32.0,
            description = "Bồi bổ +32 Nội Kình cho võ giả Minh Kình và Ám Kình.",
            minRealm = MajorRealm.MINH_KINH
        ),
        ConsumableDef(
            id = "pill_ngung_am_pha_canh",
            name = "Ngưng Ám Phá Cảnh Đan",
            rarity = ItemRarity.HUYEN,
            priceCopper = 22_000L,
            targetResource = RealmResourceType.INTERNAL_FORCE,
            resourceGain = 140.0,
            hpRestore = 250.0,
            staminaRestore = 150.0,
            description = "Phá Cảnh Đan chuyên dụng tăng +140 Nội Kình, trợ lực đột phá qua Ám Kình.",
            minRealm = MajorRealm.AM_KINH
        ),

        // Đan Hóa Kình & Phá Cảnh (Tông Sư -> Đại Tông Sư -> Hậu Thiên)
        ConsumableDef(
            id = "pill_hoa_kinh",
            name = "Ngọc Lộ Hóa Kình Đan",
            rarity = ItemRarity.HUYEN,
            priceCopper = 35_000L,
            targetResource = RealmResourceType.TRANSFORM_FORCE,
            resourceGain = 140.0,
            description = "Ngưng tụ +140 Hóa Kình cho Tông Sư và Đại Tông Sư.",
            minRealm = MajorRealm.TONG_SU
        ),
        ConsumableDef(
            id = "pill_tong_su_pha_canh",
            name = "Long Hổ Phá Cảnh Đan",
            rarity = ItemRarity.DIA,
            priceCopper = 95_000L,
            targetResource = RealmResourceType.TRANSFORM_FORCE,
            resourceGain = 480.0,
            hpRestore = 600.0,
            staminaRestore = 250.0,
            description = "Phá Cảnh Đan cao cấp tăng +480 Hóa Kình, đột phá bình cảnh Đại Tông Sư.",
            minRealm = MajorRealm.DAI_TONG_SU
        ),

        // Đan Chân Khí & Phá Cảnh (Hậu Thiên -> Tiên Thiên)
        ConsumableDef(
            id = "pill_chan_khi",
            name = "Cửu Chuyển Chân Khí Đan",
            rarity = ItemRarity.DIA,
            priceCopper = 160_000L,
            targetResource = RealmResourceType.TRUE_QI,
            resourceGain = 420.0,
            hpRestore = 800.0,
            staminaRestore = 300.0,
            description = "Kỳ đan chứa thiên địa tinh hoa, tăng +420 Chân Khí.",
            minRealm = MajorRealm.HAU_THIEN
        ),
        ConsumableDef(
            id = "pill_thai_at_chan_khi",
            name = "Thái Ất Quy Chân Đan",
            rarity = ItemRarity.THIEN,
            priceCopper = 420_000L,
            targetResource = RealmResourceType.TRUE_QI,
            resourceGain = 1_350.0,
            hpRestore = 2_200.0,
            staminaRestore = 650.0,
            description = "Thần đan Thiên Phẩm tăng +1350 Chân Khí, hộ tâm đột phá Tiên Thiên Viên Mãn.",
            minRealm = MajorRealm.TIEN_THIEN
        ),

        // Đan Tăng Vĩnh Viễn Ngũ Đại Căn Cốt & Ngộ Võ Trà
        ConsumableDef(
            id = "pill_tay_tuy",
            name = "Dịch Cân Tẩy Tủy Tán",
            rarity = ItemRarity.LINH,
            priceCopper = 3_200L,
            statTemperAll = 1,
            description = "Tăng +1 vĩnh viễn Ngũ Đại Căn Cốt (không vượt trần cảnh giới hiện tại).",
            minRealm = MajorRealm.PHAM_NHAN
        ),
        ConsumableDef(
            id = "pill_tay_tuy_kim",
            name = "Tẩy Tủy Kim Đan",
            rarity = ItemRarity.HUYEN,
            priceCopper = 18_000L,
            statTemperAll = 3,
            hpRestore = 200.0,
            description = "Tẩy tủy phạt mao, tăng +3 vĩnh viễn toàn bộ 5 chỉ số căn cốt.",
            minRealm = MajorRealm.AM_KINH
        ),
        ConsumableDef(
            id = "pill_thien_dia_tay_tuy",
            name = "Thiên Địa Tạo Hóa Tẩy Tủy Đan",
            rarity = ItemRarity.DIA,
            priceCopper = 75_000L,
            statTemperAll = 6,
            hpRestore = 600.0,
            staminaRestore = 250.0,
            description = "Linh đan Địa Phẩm tăng +6 vĩnh viễn Ngũ Đại Căn Cốt.",
            minRealm = MajorRealm.DAI_TONG_SU
        ),
        ConsumableDef(
            id = "pill_cuu_tieu_can_cot",
            name = "Cửu Tiêu Căn Cốt Thần Đan",
            rarity = ItemRarity.THIEN,
            priceCopper = 240_000L,
            statTemperAll = 12,
            hpRestore = 1_500.0,
            staminaRestore = 500.0,
            description = "Thần đan Tiên Thiên tăng +12 vĩnh viễn Ngũ Đại Căn Cốt.",
            minRealm = MajorRealm.HAU_THIEN
        ),
        ConsumableDef(
            id = "pill_ngo_dao",
            name = "Thanh Tâm Ngộ Võ Trà",
            rarity = ItemRarity.HUYEN,
            priceCopper = 9_000L,
            masteryXpBoost = 95.0,
            staminaRestore = 40.0,
            description = "Tăng +95 độ thuần thục cho tất cả Công Pháp & Võ Kỹ đang gắn.",
            minRealm = MajorRealm.MINH_KINH
        ),
        ConsumableDef(
            id = "pill_hon_nguyen_ngo_dao",
            name = "Hỗn Nguyên Ngộ Đạo Đan",
            rarity = ItemRarity.THIEN,
            priceCopper = 85_000L,
            masteryXpBoost = 320.0,
            staminaRestore = 200.0,
            description = "Tăng +320 độ thuần thục cho bí tịch đang gắn, tăng tốc đạt Viên Mãn.",
            minRealm = MajorRealm.TONG_SU
        ),

        // Thịt Thú Quý (Bổng Lộc Võ Quán Cấp 7–9 & Cửa Hàng cao cấp)
        ConsumableDef(
            id = "meat_ho_cot",
            name = "Thịt Hổ Cốt Quý",
            rarity = ItemRarity.LINH,
            priceCopper = 9_500L,
            resourceGain = 48.0,
            hpRestore = 320.0,
            staminaRestore = 180.0,
            description = "Thịt linh thú núi cao, bồi bổ Khí Huyết/Kình Lực tùy cảnh giới cùng Sinh & Thể Lực.",
            minRealm = MajorRealm.PHAM_NHAN,
            isPreciousMeat = true
        ),
        ConsumableDef(
            id = "meat_huyen_giao",
            name = "Thịt Huyền Giao Long",
            rarity = ItemRarity.HUYEN,
            priceCopper = 38_000L,
            resourceGain = 145.0,
            hpRestore = 950.0,
            staminaRestore = 380.0,
            description = "Thịt giao long đầm sâu ẩn chứa tinh huyết dồi dào, hồi phục & tăng mạnh nội tức.",
            minRealm = MajorRealm.MINH_KINH,
            isPreciousMeat = true
        ),
        ConsumableDef(
            id = "meat_ky_lan",
            name = "Thịt Kỳ Lân Thượng Cổ",
            rarity = ItemRarity.DIA,
            priceCopper = 140_000L,
            resourceGain = 420.0,
            hpRestore = 2_600.0,
            staminaRestore = 820.0,
            description = "Thần thú trân vị trong bổng lộc Phó Quán Chủ, đại bổ nguyên khí và Chân Khí.",
            minRealm = MajorRealm.TONG_SU,
            isPreciousMeat = true
        )
    )

    // ==================== BỘ TRANG BỊ VÕ LÂM (7 BỘ ĐỦ 6 MÓN CHO 7 CẢNH GIỚI) ====================
    val equipmentSets: List<EquipmentSetDef> = listOf(
        EquipmentSetDef(
            id = "eq_set_thanh_phong",
            name = "Bộ Thanh Phong (Phàm Nhân)",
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
            name = "Bộ Hàn Thiết (Minh Kình)",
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
            name = "Bộ Lưu Vân (Tông Sư)",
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
            id = "eq_set_long_tuyen",
            name = "Bộ Long Tuyền (Đại Tông Sư)",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(strength = 20, vitality = 20),
                    description = "+20 Sức Mạnh, +20 Thể Chất"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 680.0,
                    hpRegenBonus = 0.48,
                    description = "+680 Sinh Lực tối đa, +0.48/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 28, vitality = 28, agility = 28, spirit = 28, comprehension = 28),
                    maxStaminaBonus = 280.0,
                    staminaRegenBonus = 0.52,
                    description = "+28 Ngũ Đại Căn Cốt, +280 Thể Lực, +0.52/s Hồi Thể Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_thai_hu",
            name = "Bộ Thái Hư (Hậu Thiên)",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(spirit = 26, comprehension = 26),
                    description = "+26 Tinh Thần, +26 Ngộ Tính"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 1_050.0,
                    hpRegenBonus = 0.65,
                    description = "+1050 Sinh Lực tối đa, +0.65/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 36, vitality = 36, agility = 36, spirit = 36, comprehension = 36),
                    maxStaminaBonus = 360.0,
                    staminaRegenBonus = 0.68,
                    description = "+36 Ngũ Đại Căn Cốt, +360 Thể Lực, +0.68/s Hồi Thể Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_tien_thien",
            name = "Bộ Cửu Tiêu Thần Trang (Tiên Thiên)",
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(strength = 34, spirit = 34),
                    description = "+34 Sức Mạnh, +34 Tinh Thần"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 1_600.0,
                    hpRegenBonus = 0.85,
                    description = "+1600 Sinh Lực tối đa, +0.85/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(strength = 48, vitality = 48, agility = 48, spirit = 48, comprehension = 48),
                    maxStaminaBonus = 500.0,
                    staminaRegenBonus = 0.90,
                    description = "+48 Ngũ Đại Căn Cốt, +500 Thể Lực, +0.90/s Hồi Thể Lực"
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
            priceCopper = 1_450L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(vitality = 1, agility = 2),
            maxStaminaBonus = 15.0,
            description = "Hạ y vải thanh lam buộc dải lụa gọn gàng, thuận tiện luyện tấn pháp.",
            setId = "eq_set_thanh_phong"
        ),
        EquipmentDef(
            id = "eq_bt_straw",
            name = "Thanh Sơn Thảo Lý",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.PHAM,
            priceCopper = 1_300L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(agility = 2),
            maxStaminaBonus = 15.0,
            staminaRegenBonus = 0.02,
            description = "Thảo hài bện chặt từ cỏ núi Thanh Sơn, vững bước khi gánh thủy làm đồng.",
            setId = "eq_set_thanh_phong"
        ),
        EquipmentDef(
            id = "eq_ac_wood",
            name = "Trầm Hương Mộc Bội",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.PHAM,
            priceCopper = 3_400L,
            minRealm = MajorRealm.PHAM_NHAN,
            statBonus = StatBlock(spirit = 2, comprehension = 2),
            staminaRegenBonus = 0.03,
            description = "Hương trầm dịu nhẹ giúp tĩnh tâm khi vận hành chu thiên.",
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
            id = "eq_ac_han_thiet",
            name = "Hàn Thiết Hộ Tâm Ngọc",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.LINH,
            priceCopper = 15_500L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(spirit = 7, comprehension = 6, vitality = 3),
            hpRegenBonus = 0.05,
            staminaRegenBonus = 0.06,
            description = "Ngọc bội khảm hàn thiết giúp ổn định Nội Kình ở cảnh giới Minh Kình.",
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
            setId = null
        ),

        // --- 3. Ám Kình (Bộ Huyền Âm — đủ 6 món) ---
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
            name = "Huyền Âm Tật Bộ Hạ Y",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.HUYEN,
            priceCopper = 46_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(agility = 12, vitality = 9),
            maxStaminaBonus = 85.0,
            staminaRegenBonus = 0.09,
            description = "Hạ y huyền thanh khinh linh tựa khói, trợ lực bộ pháp Ám Kình.",
            setId = "eq_set_huyen_am"
        ),
        EquipmentDef(
            id = "eq_bt_am_kinh",
            name = "Vô Ảnh Vân Lý",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.HUYEN,
            priceCopper = 44_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(agility = 14, comprehension = 5),
            maxStaminaBonus = 90.0,
            staminaRegenBonus = 0.11,
            description = "Đế hài khâu tơ mềm êm ái, bước đi vô thanh tựa bóng mây.",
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

        // --- 4. Tông Sư (Bộ Lưu Vân — đủ 6 món) ---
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
            id = "eq_hm_luu_van",
            name = "Lưu Vân Thanh Ngọc Quán",
            slot = EquipmentSlot.HELMET,
            rarity = ItemRarity.HUYEN,
            priceCopper = 70_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(spirit = 16, comprehension = 14, vitality = 10),
            maxHpBonus = 240.0,
            hpRegenBonus = 0.13,
            description = "Mão ngọc xanh dưỡng thần thức của bậc Tông Sư.",
            setId = "eq_set_cuu_tieu"
        ),
        EquipmentDef(
            id = "eq_ar_luu_van",
            name = "Lưu Vân Bạch Lân Giáp",
            slot = EquipmentSlot.ARMOR,
            rarity = ItemRarity.HUYEN,
            priceCopper = 88_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(vitality = 20, spirit = 14, agility = 8),
            maxHpBonus = 340.0,
            hpRegenBonus = 0.18,
            description = "Nội giáp nhẹ như mây nhưng chống chịu Hóa Kình cực tốt.",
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
            id = "eq_ac_luu_van",
            name = "Lưu Vân Tông Sư Ngọc",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.HUYEN,
            priceCopper = 95_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(spirit = 18, comprehension = 18, strength = 8),
            hpRegenBonus = 0.15,
            staminaRegenBonus = 0.16,
            description = "Ngọc bội Tông Sư giúp dẫn Hóa Kình chu thiên liên tục.",
            setId = "eq_set_cuu_tieu"
        ),

        // --- 5. Đại Tông Sư (Bộ Long Tuyền — đủ 6 món) ---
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
            setId = "eq_set_long_tuyen"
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
            setId = "eq_set_long_tuyen"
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
            setId = "eq_set_long_tuyen"
        ),
        EquipmentDef(
            id = "eq_pt_dai_tong_su",
            name = "Long Tuyền Hộ Tĩnh Quần",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.DIA,
            priceCopper = 210_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(agility = 24, vitality = 22, strength = 14),
            maxHpBonus = 400.0,
            maxStaminaBonus = 180.0,
            staminaRegenBonus = 0.22,
            description = "Hạ y dệt chỉ kim tuyến Long Tuyền, vững như núi Thái Sơn.",
            setId = "eq_set_long_tuyen"
        ),
        EquipmentDef(
            id = "eq_bt_dai_tong_su",
            name = "Long Tuyền Đạp Vân Ngoa",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.DIA,
            priceCopper = 198_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(agility = 28, comprehension = 14),
            maxStaminaBonus = 200.0,
            staminaRegenBonus = 0.26,
            description = "Chiến ngoa Đại Tông Sư bước đi như rồng lượn mây.",
            setId = "eq_set_long_tuyen"
        ),
        EquipmentDef(
            id = "eq_ac_dai_tong_su",
            name = "Long Tuyền Phá Cảnh Ấn",
            slot = EquipmentSlot.ACCESSORY,
            rarity = ItemRarity.DIA,
            priceCopper = 285_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(spirit = 26, comprehension = 26, vitality = 16),
            hpRegenBonus = 0.22,
            staminaRegenBonus = 0.24,
            description = "Ấn ngọc cổ giúp Đại Tông Sư cảm ngộ thiên địa trước thềm Hậu Thiên.",
            setId = "eq_set_long_tuyen"
        ),

        // --- 6. Hậu Thiên (Bộ Thái Hư — đủ 6 món) ---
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
            setId = "eq_set_thai_hu"
        ),
        EquipmentDef(
            id = "eq_hm_hau_thien",
            name = "Thái Hư Linh Ngọc Quán",
            slot = EquipmentSlot.HELMET,
            rarity = ItemRarity.DIA,
            priceCopper = 460_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(spirit = 34, comprehension = 30, vitality = 20),
            maxHpBonus = 750.0,
            hpRegenBonus = 0.30,
            description = "Linh quán trấn giữ nê hoàn cung, tăng tốc độ tụ Chân Khí.",
            setId = "eq_set_thai_hu"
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
            setId = "eq_set_thai_hu"
        ),
        EquipmentDef(
            id = "eq_pt_hau_thien",
            name = "Thái Hư Ngự Khí Quần",
            slot = EquipmentSlot.PANTS,
            rarity = ItemRarity.DIA,
            priceCopper = 480_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(agility = 32, vitality = 28, strength = 20),
            maxHpBonus = 720.0,
            maxStaminaBonus = 290.0,
            staminaRegenBonus = 0.34,
            description = "Hạ y dệt linh tơ Hậu Thiên, khuếch tán Chân Khí xuống hai chân.",
            setId = "eq_set_thai_hu"
        ),
        EquipmentDef(
            id = "eq_bt_hau_thien",
            name = "Thái Hư Bộ Hư Hài",
            slot = EquipmentSlot.BOOTS,
            rarity = ItemRarity.DIA,
            priceCopper = 450_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(agility = 36, comprehension = 22),
            maxStaminaBonus = 320.0,
            staminaRegenBonus = 0.38,
            description = "Đạp hư không như đi đất bằng, tiêu hao thể lực cực thấp.",
            setId = "eq_set_thai_hu"
        ),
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
            setId = "eq_set_thai_hu"
        ),

        // --- 7. Tiên Thiên (Bộ Cửu Tiêu Thần Trang — đủ 6 món) ---
        EquipmentDef(
            id = "eq_wp_tien_thien",
            name = "Cửu Tiêu Phá Kiếp Thần Kiếm",
            slot = EquipmentSlot.WEAPON,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_450_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(strength = 54, agility = 44, spirit = 40, comprehension = 34),
            maxHpBonus = 1200.0,
            hpRegenBonus = 0.65,
            description = "Thần kiếm chí tôn kết tinh thiên lôi và tiên thiên tử khí.",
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
            id = "eq_ar_tien_thien",
            name = "Thập Tuyệt Tiên Thiên Thần Bào",
            slot = EquipmentSlot.ARMOR,
            rarity = ItemRarity.THIEN,
            priceCopper = 1_580_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(vitality = 56, spirit = 44, strength = 32),
            maxHpBonus = 2200.0,
            hpRegenBonus = 0.90,
            description = "Thần bào trấn phái lưu chuyển hào quang Tiên Thiên bất hoại.",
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

    // ==================== TỬU QUÁN: MÓN ĂN & MỸ TỬU ĐỦ 7 CẢNH GIỚI ====================
    val foods: List<FoodDef> = listOf(
        // 1. Phàm Nhân
        FoodDef("food_tea", "Thanh Khê Lục Trà", 40L, 8.0, 22.0, "Chén trà xuân ấm bụng, giải khát nhanh sau buổi lao dịch.", MajorRealm.PHAM_NHAN),
        FoodDef("food_mantou", "Bạch Ngọc Màn Thầu", 95L, 18.0, 42.0, "Màn thầu bột mạch trắng mềm bổ sung thể lực.", MajorRealm.PHAM_NHAN),
        FoodDef("food_noodle", "Dương Xuân Miến Phủ Thành", 220L, 45.0, 75.0, "Nước dùng thanh ngọt đậm đà, hồi nhanh sinh lực lẫn thể lực.", MajorRealm.PHAM_NHAN, qiBloodGain = 2.0),
        FoodDef("food_rice_wine", "Thanh Khê Mễ Tửu", 420L, 60.0, 95.0, "Rượu gạo ủ chum ấm kinh mạch, trợ thêm chút Khí Huyết.", MajorRealm.PHAM_NHAN, qiBloodGain = 5.0),
        // 2. Minh Kình
        FoodDef("food_chicken", "Kỷ Tử Tần Kê Thang", 640L, 120.0, 140.0, "Món bổ dưỡng giúp võ giả khôi phục khí sắc.", MajorRealm.MINH_KINH, qiBloodGain = 10.0),
        FoodDef("food_boar_stew", "Sơn Trư Khương Chưng Nhục", 980L, 175.0, 170.0, "Thịt thú núi săn chắc chưng gừng, cường kiện gân cốt ngoại da.", MajorRealm.MINH_KINH, qiBloodGain = 14.0),
        FoodDef("food_tiger_wine", "Hổ Cốt Tráng Kình Tửu", 1_450L, 210.0, 200.0, "Mỹ tửu ngâm dược thảo tráng cốt, tăng thể lực & Nội Kình.", MajorRealm.MINH_KINH, qiBloodGain = 18.0),
        // 3. Ám Kình
        FoodDef("food_deer", "Lộc Nhung Dược Thiện Đỉnh", 2_250L, 450.0, 320.0, "Hầm cùng thảo dược quý, hồi phục dồi dào cho cao thủ Ám Kình.", MajorRealm.AM_KINH, qiBloodGain = 28.0),
        FoodDef("food_snake_soup", "Bạch Xà Linh Chi Thang", 3_150L, 540.0, 360.0, "Ôn dưỡng kinh mạch ẩn sâu, phục hồi nhanh nội kình.", MajorRealm.AM_KINH, qiBloodGain = 34.0),
        FoodDef("food_orchid_wine", "Túy Nguyệt Ngọc Lộ Tửu", 4_200L, 620.0, 420.0, "Rượu ủ hoa lan núi cao, thanh lọc nội tức.", MajorRealm.AM_KINH, qiBloodGain = 42.0),
        // 4. Tông Sư
        FoodDef("food_feast", "Ngọc Lộ Tiên Yến", 8_200L, 1_100.0, 560.0, "Yến tiệc thượng hạng dành cho cao thủ Tông Sư.", MajorRealm.TONG_SU, qiBloodGain = 70.0),
        FoodDef("food_sturgeon", "Nhân Sâm Chưng Ngư Yến", 10_800L, 1_280.0, 640.0, "Món trân vị sông lớn hầm sâm núi, điều hòa Hóa Kình.", MajorRealm.TONG_SU, qiBloodGain = 88.0),
        FoodDef("food_bamboo_wine", "Trúc Diệp Thanh Bách Niên", 13_500L, 1_450.0, 720.0, "Danh tửu ủ trăm năm dưới rặng trúc, dưỡng Hóa Kình.", MajorRealm.TONG_SU, qiBloodGain = 105.0),
        // 5. Đại Tông Sư
        FoodDef("food_bear_paw", "Bát Trân Linh Thảo Yến", 26_000L, 2_200.0, 880.0, "Tám món kỳ trân nấu cùng nhân sâm núi cao.", MajorRealm.DAI_TONG_SU, qiBloodGain = 160.0),
        FoodDef("food_phoenix_soup", "Thượng Cổ Dược Thiện Thang", 35_000L, 2_650.0, 960.0, "Canh bồi nguyên đại bổ cho bậc Đại Tông Sư.", MajorRealm.DAI_TONG_SU, qiBloodGain = 195.0),
        FoodDef("food_snow_wine", "Thiên Sơn Băng Liên Tửu", 44_000L, 3_000.0, 1_050.0, "Rượu ủ tuyết liên vách đá, lắng đọng Hóa Kình tinh thuần.", MajorRealm.DAI_TONG_SU, qiBloodGain = 220.0),
        // 6. Hậu Thiên
        FoodDef("food_dragon_broth", "Long Tủy Ngọc Dịch Thang", 62_000L, 3_600.0, 1_150.0, "Canh linh thảo ngưng tụ Chân Khí Hậu Thiên.", MajorRealm.HAU_THIEN, qiBloodGain = 250.0),
        FoodDef("food_spirit_banquet", "Hậu Thiên Linh Quả Yến", 82_000L, 4_200.0, 1_280.0, "Yến tiệc linh quả thượng hạng, bổ sung đại lượng Chân Khí.", MajorRealm.HAU_THIEN, qiBloodGain = 310.0),
        FoodDef("food_amber_wine", "Hổ Phách Chân Khí Tửu", 98_000L, 4_700.0, 1_360.0, "Mỹ tửu ngàn năm sắc hổ phách, dưỡng đan điền Hậu Thiên.", MajorRealm.HAU_THIEN, qiBloodGain = 360.0),
        // 7. Tiên Thiên
        FoodDef("food_immortal_feast", "Tiên Thiên Tạo Hóa Ngự Thiện", 120_000L, 5_400.0, 1_440.0, "Mỹ thực dung nạp nguyên khí thiên địa, hồi sinh thể lực cực nhanh.", MajorRealm.TIEN_THIEN, qiBloodGain = 390.0),
        FoodDef("food_immortal_wine", "Cửu Tiêu Quỳnh Tương Tửu", 145_000L, 6_000.0, 1_500.0, "Tiên tửu chí bảo của tửu quán, một chén hồi mãn sinh thể lực.", MajorRealm.TIEN_THIEN, qiBloodGain = 420.0)
    )

    // ==================== HẠT GIỐNG & LINH DƯỢC (20 LOẠI PHỦ ĐỦ 10 CẤP ĐẤT 1-10) ====================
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
        SeedDef(
            id = "seed_sweet_clover",
            name = "Hạt Thanh Diệp Thảo",
            cropId = "crop_sweet_clover",
            cropName = "Thanh Diệp Thảo",
            requiredSoilLevel = 1,
            rarity = ItemRarity.PHAM,
            seedPriceCopper = 42L,
            cropSellCopper = 125L,
            growSeconds = 15.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 4.0,
            isHerb = true,
            hpRestore = 16.0,
            staminaRestore = 14.0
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
        SeedDef(
            id = "seed_ginger_root",
            name = "Củ Địa Khương Đỏ",
            cropId = "crop_ginger_root",
            cropName = "Địa Khương Linh Căn",
            requiredSoilLevel = 2,
            rarity = ItemRarity.PHAM,
            seedPriceCopper = 105L,
            cropSellCopper = 270L,
            growSeconds = 23.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 10.0,
            isHerb = true,
            hpRestore = 15.0,
            staminaRestore = 24.0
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
        SeedDef(
            id = "seed_iron_bamboo",
            name = "Mầm Thiết Trúc Căn",
            cropId = "crop_iron_bamboo",
            cropName = "Thiết Trúc Măng",
            requiredSoilLevel = 3,
            rarity = ItemRarity.PHAM,
            seedPriceCopper = 240L,
            cropSellCopper = 620L,
            growSeconds = 32.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 18.0,
            isHerb = true,
            hpRestore = 32.0,
            staminaRestore = 22.0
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
        SeedDef(
            id = "seed_chrysanthemum",
            name = "Hạt Kim Cúc Dưỡng Thần",
            cropId = "crop_chrysanthemum",
            cropName = "Hoàng Kim Linh Cúc",
            requiredSoilLevel = 4,
            rarity = ItemRarity.LINH,
            seedPriceCopper = 560L,
            cropSellCopper = 1_450L,
            growSeconds = 42.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 30.0,
            isHerb = true,
            hpRestore = 42.0,
            staminaRestore = 48.0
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
        SeedDef(
            id = "seed_hoang_tinh",
            name = "Củ Hoàng Tinh Linh Thảo",
            cropId = "crop_hoang_tinh",
            cropName = "Thái Bạch Hoàng Tinh",
            requiredSoilLevel = 5,
            rarity = ItemRarity.LINH,
            seedPriceCopper = 1_300L,
            cropSellCopper = 3_400L,
            growSeconds = 54.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 50.0,
            isHerb = true,
            hpRestore = 72.0,
            staminaRestore = 45.0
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
        SeedDef(
            id = "seed_orchid_spirit",
            name = "Mầm U Lan Tụ Khí",
            cropId = "crop_orchid_spirit",
            cropName = "U Lan Tụ Khí Hoa",
            requiredSoilLevel = 6,
            rarity = ItemRarity.HUYEN,
            seedPriceCopper = 3_400L,
            cropSellCopper = 9_200L,
            growSeconds = 70.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 85.0,
            isHerb = true,
            hpRestore = 110.0,
            staminaRestore = 75.0,
            statBoost = StatBlock(spirit = 1)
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
        SeedDef(
            id = "seed_wind_vine",
            name = "Hạt Truy Phong Đằng",
            cropId = "crop_wind_vine",
            cropName = "Truy Phong Linh Đằng",
            requiredSoilLevel = 7,
            rarity = ItemRarity.HUYEN,
            seedPriceCopper = 8_800L,
            cropSellCopper = 23_500L,
            growSeconds = 88.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 135.0,
            isHerb = true,
            hpRestore = 150.0,
            staminaRestore = 110.0,
            statBoost = StatBlock(agility = 1)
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
        SeedDef(
            id = "seed_earth_dragon_ginseng",
            name = "Mầm Địa Long Huyết Sâm",
            cropId = "crop_earth_dragon_ginseng",
            cropName = "Địa Long Huyết Sâm",
            requiredSoilLevel = 8,
            rarity = ItemRarity.DIA,
            seedPriceCopper = 26_000L,
            cropSellCopper = 68_000L,
            growSeconds = 112.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 230.0,
            isHerb = true,
            hpRestore = 280.0,
            staminaRestore = 120.0,
            statBoost = StatBlock(strength = 1, vitality = 1)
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
        SeedDef(
            id = "seed_star_bud",
            name = "Hạt Tinh Thần Đạo Nha",
            cropId = "crop_star_bud",
            cropName = "Tinh Thần Linh Nha",
            requiredSoilLevel = 9,
            rarity = ItemRarity.THIEN,
            seedPriceCopper = 74_000L,
            cropSellCopper = 195_000L,
            growSeconds = 145.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 380.0,
            isHerb = true,
            hpRestore = 420.0,
            staminaRestore = 180.0,
            statBoost = StatBlock(spirit = 2, comprehension = 1)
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
        ),
        SeedDef(
            id = "seed_cuu_tieu_than_moc",
            name = "Mầm Cửu Tiêu Thần Mộc Quả",
            cropId = "crop_cuu_tieu_than_moc",
            cropName = "Cửu Tiêu Thần Quả",
            requiredSoilLevel = 10,
            rarity = ItemRarity.THIEN,
            seedPriceCopper = 220_000L,
            cropSellCopper = 620_000L,
            growSeconds = 195.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 680.0,
            isHerb = true,
            statBoost = StatBlock(
                strength = 3,
                vitality = 3,
                agility = 3,
                spirit = 3,
                comprehension = 3
            ),
            restoreFullVitals = true
        )
    )

    // ==================== NHIỆM VỤ THÔN & GIANG HỒ (ĐỦ 7 CẢNH GIỚI) ====================
    val villageJobs: List<VillageJobDef> = listOf(
        // 1. Phàm Nhân
        VillageJobDef(
            id = "job_water",
            name = "Dẫn Thủy Nhập Thôn",
            durationSeconds = 5.0,
            staminaCost = 6.0,
            rewardCopper = 120L,
            minRealm = MajorRealm.PHAM_NHAN,
            statFocus = "Thể Chất",
            temperChance = 0.16,
            description = "Gánh nước giếng Thanh Khê cho các hộ quanh thôn, công nhọc rèn sức bền."
        ),
        VillageJobDef(
            id = "job_wood",
            name = "Phá Sài Rèn Lực",
            durationSeconds = 7.0,
            staminaCost = 10.0,
            rewardCopper = 280L,
            minRealm = MajorRealm.PHAM_NHAN,
            statFocus = "Sức Mạnh",
            temperChance = 0.22,
            description = "Bổ củi khô cho lò rèn thôn, rèn lực cổ tay vững chãi."
        ),
        VillageJobDef(
            id = "job_grain",
            name = "Vận Lương Nhập Thương",
            durationSeconds = 11.0,
            staminaCost = 14.0,
            rewardCopper = 650L,
            minRealm = MajorRealm.PHAM_NHAN,
            statFocus = "Sức Mạnh",
            temperChance = 0.26,
            description = "Khuân thóc lúa lên xe ngựa vào kho huyện, tiền công ổn định.",
            rewardConsumableId = "pill_kim_sang",
            rewardConsumableQty = 1
        ),
        VillageJobDef(
            id = "job_herbs",
            name = "Thái Dược Thanh Sơn",
            durationSeconds = 15.0,
            staminaCost = 18.0,
            rewardCopper = 1_300L,
            minRealm = MajorRealm.PHAM_NHAN,
            statFocus = "Ngộ Tính",
            temperChance = 0.30,
            description = "Lên sườn núi hái thảo dược hoang giao cho dược đường huyện trấn.",
            rewardSeedId = "seed_blood_grass",
            rewardSeedQty = 1
        ),
        VillageJobDef(
            id = "job_patrol",
            name = "Tuần Đêm Bảo Thôn",
            durationSeconds = 19.0,
            staminaCost = 24.0,
            rewardCopper = 2_600L,
            minRealm = MajorRealm.PHAM_NHAN,
            statFocus = "Thân Pháp",
            temperChance = 0.35,
            description = "Canh gác cổng thôn ban đêm, xua đuổi sơn tặc lẻ tẻ.",
            rewardConsumableId = "pill_hoi_luc",
            rewardConsumableQty = 1
        ),
        // 2. Minh Kình
        VillageJobDef(
            id = "job_escort",
            name = "Hộ Tống Thương Đội",
            durationSeconds = 20.0,
            staminaCost = 28.0,
            rewardCopper = 12_000L,
            minRealm = MajorRealm.MINH_KINH,
            statFocus = "Tinh Thần",
            temperChance = 0.45,
            description = "Bảo kê xe hàng vượt đèo sang phủ kế bên, thù lao hậu hĩnh.",
            rewardConsumableId = "pill_khi_huyet_so",
            rewardConsumableQty = 1
        ),
        VillageJobDef(
            id = "job_bandit_camp",
            name = "Tiễu Phỉ Thanh Sơn Trại",
            durationSeconds = 24.0,
            staminaCost = 34.0,
            rewardCopper = 22_000L,
            minRealm = MajorRealm.MINH_KINH,
            statFocus = "Sức Mạnh",
            temperChance = 0.48,
            description = "Phối hợp quan phủ dẹp loạn thảo khấu Thanh Sơn, thưởng bạc và linh đan.",
            rewardConsumableId = "pill_tieu_hoan_dan",
            rewardConsumableQty = 1,
            rewardSeedId = "seed_jade_tea",
            rewardSeedQty = 1
        ),
        // 3. Ám Kình
        VillageJobDef(
            id = "job_beast_forest",
            name = "Tiễu Trừ Yêu Thú Hắc Lâm",
            durationSeconds = 28.0,
            staminaCost = 42.0,
            rewardCopper = 48_000L,
            minRealm = MajorRealm.AM_KINH,
            statFocus = "Thân Pháp",
            temperChance = 0.52,
            description = "Săn giết dã thú nhiễm yêu khí quấy phá vùng phụ cận Thanh Khê.",
            rewardConsumableId = "pill_tu_kinh",
            rewardConsumableQty = 2
        ),
        VillageJobDef(
            id = "job_secret_courier",
            name = "Áp Giải Mật Hàm Phủ Thành",
            durationSeconds = 32.0,
            staminaCost = 48.0,
            rewardCopper = 75_000L,
            minRealm = MajorRealm.AM_KINH,
            statFocus = "Ngộ Tính",
            temperChance = 0.55,
            description = "Hộ tống mật thư của tổng đà giữa vòng vây thích khách.",
            rewardConsumableId = "pill_tay_tuy",
            rewardConsumableQty = 1,
            rewardSeedId = "seed_lingzhi",
            rewardSeedQty = 1
        ),
        // 4. Tông Sư
        VillageJobDef(
            id = "job_demon_cave",
            name = "Thanh Tẩy Hang Yêu Lang",
            durationSeconds = 36.0,
            staminaCost = 58.0,
            rewardCopper = 150_000L,
            minRealm = MajorRealm.TONG_SU,
            statFocus = "Sức Mạnh",
            temperChance = 0.60,
            description = "Dẫn đầu võ giả tiêu diệt đàn yêu lang thành tinh trong hẻm núi.",
            rewardConsumableId = "pill_hoa_kinh",
            rewardConsumableQty = 1
        ),
        VillageJobDef(
            id = "job_sect_envoy",
            name = "Hộ Pháp Thương Hội Liên Châu",
            durationSeconds = 40.0,
            staminaCost = 66.0,
            rewardCopper = 220_000L,
            minRealm = MajorRealm.TONG_SU,
            statFocus = "Thể Chất",
            temperChance = 0.62,
            description = "Tọa trấn bảo tiêu cho chuyến hàng trân bảo liên châu.",
            rewardConsumableId = "pill_ngo_dao",
            rewardConsumableQty = 1,
            rewardSeedId = "seed_chu_qua",
            rewardSeedQty = 1
        ),
        // 5. Đại Tông Sư
        VillageJobDef(
            id = "job_ancient_tomb",
            name = "Thám Hiểm Cổ Mộ Kiếm Trủng",
            durationSeconds = 45.0,
            staminaCost = 82.0,
            rewardCopper = 420_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statFocus = "Ngộ Tính",
            temperChance = 0.68,
            description = "Phá giải kiếm trận cổ xưa để thu hồi di vật và đan dược tiền nhân.",
            rewardConsumableId = "pill_thien_dia_tay_tuy",
            rewardConsumableQty = 1
        ),
        VillageJobDef(
            id = "job_highland_beast",
            name = "Truy Sát Yêu Vương Tuyết Sơn",
            durationSeconds = 50.0,
            staminaCost = 92.0,
            rewardCopper = 620_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statFocus = "Tinh Thần",
            temperChance = 0.72,
            description = "Đánh bại yêu thú cấp vương tọa trấn đỉnh tuyết sơn.",
            rewardConsumableId = "pill_tong_su_pha_canh",
            rewardConsumableQty = 1,
            rewardSeedId = "seed_snow_lotus",
            rewardSeedQty = 1
        ),
        // 6. Hậu Thiên
        VillageJobDef(
            id = "job_secret_realm_hau",
            name = "Thám Hiểm Bí Cảnh Huyền Minh",
            durationSeconds = 55.0,
            staminaCost = 115.0,
            rewardCopper = 1_250_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statFocus = "Tinh Thần",
            temperChance = 0.78,
            description = "Tiến vào bí cảnh cổ đại thu thập thiên tài địa bảo và Chân Khí đan.",
            rewardConsumableId = "pill_chan_khi",
            rewardConsumableQty = 1,
            rewardSeedId = "seed_sky_fruit",
            rewardSeedQty = 1
        ),
        VillageJobDef(
            id = "job_dragon_escort",
            name = "Hộ Tống Linh Mạch Thương Thuyền",
            durationSeconds = 60.0,
            staminaCost = 130.0,
            rewardCopper = 1_850_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statFocus = "Thể Chất",
            temperChance = 0.80,
            description = "Bảo vệ thuyền vận chuyển linh thạch qua vực xoáy hiểm trở.",
            rewardConsumableId = "pill_sinh_sinh_tao_hoa",
            rewardConsumableQty = 1
        ),
        // 7. Tiên Thiên
        VillageJobDef(
            id = "job_nine_heavens_trial",
            name = "Trấn Áp Thú Triều Cửu Tiêu",
            durationSeconds = 68.0,
            staminaCost = 160.0,
            rewardCopper = 3_600_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statFocus = "Sức Mạnh",
            temperChance = 0.88,
            description = "Ra tay chấn nhiếp vạn thú triều tụ hội nơi chân núi Cửu Tiêu.",
            rewardConsumableId = "pill_thai_at_chan_khi",
            rewardConsumableQty = 1,
            rewardSeedId = "seed_tu_kim_lien",
            rewardSeedQty = 1
        ),
        VillageJobDef(
            id = "job_immortal_ruin",
            name = "Khám Phá Di Tích Thượng Cổ",
            durationSeconds = 75.0,
            staminaCost = 185.0,
            rewardCopper = 5_500_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statFocus = "Ngộ Tính",
            temperChance = 0.92,
            description = "Tìm kiếm truyền thừa cổ tiên trong động phủ vùi lấp ngàn năm.",
            rewardConsumableId = "pill_hon_nguyen_ngo_dao",
            rewardConsumableQty = 1,
            rewardSeedId = "seed_cuu_tieu_than_moc",
            rewardSeedQty = 1
        )
    )

    // ==================== KHU SẢN NGHIỆP ====================
    val businesses: List<BusinessDef> = listOf(
        BusinessDef(
            id = "biz_tea_stall",
            name = "Thanh Khê Trà Quán",
            priceCopper = 5_000L,
            incomePerMinuteCopper = 900L, // 15 đồng/s
            description = "Trà quán mộc mạc đầu thôn đón khách bộ hành dừng chân."
        ),
        BusinessDef(
            id = "biz_rice_mill",
            name = "Thủy Xa Thung Mễ Phường",
            priceCopper = 20_000L,
            incomePerMinuteCopper = 3_600L, // 60 đồng/s
            description = "Phường xay xát thóc lúa bằng guồng nước cho ba thôn lân cận."
        ),
        BusinessDef(
            id = "biz_herb_shop",
            name = "Thanh Tâm Dược Đường",
            priceCopper = 78_000L,
            incomePerMinuteCopper = 14_400L, // 240 đồng/s
            description = "Thu mua linh thảo cùng bào chế kim sang dược."
        ),
        BusinessDef(
            id = "biz_forge",
            name = "Hàn Thiết Chú Kiếm Lò",
            priceCopper = 260_000L,
            incomePerMinuteCopper = 48_000L, // 800 đồng/s
            description = "Lò đúc nông cụ và binh khí cho võ giả qua đường.",
            minRealm = MajorRealm.MINH_KINH
        ),
        BusinessDef(
            id = "biz_martial_armory",
            name = "Thanh Phong Binh Khí Phố",
            priceCopper = 520_000L,
            incomePerMinuteCopper = 96_000L, // 1 Bạc 600 Đồng/s
            description = "Phân hiệu rèn đúc đao kiếm & hộ giáp cho đệ tử các môn phái.",
            minRealm = MajorRealm.MINH_KINH
        ),
        BusinessDef(
            id = "biz_inn",
            name = "Bích Ngọc Tửu Lâu",
            priceCopper = 850_000L,
            incomePerMinuteCopper = 165_000L, // 2 bạc 750 đồng/s
            description = "Tửu lâu nổi danh khắp huyện, tấp nập thương lữ giang hồ.",
            minRealm = MajorRealm.MINH_KINH
        ),
        BusinessDef(
            id = "biz_guild",
            name = "Cửu Tiêu Long Môn Tiêu Cục",
            priceCopper = 2_800_000L, // 2 Vàng 800 Bạc
            incomePerMinuteCopper = 600_000L, // 10 bạc/s
            description = "Thương hội hộ tiêu liên tỉnh, sinh tài không ngừng.",
            minRealm = MajorRealm.AM_KINH
        ),
        BusinessDef(
            id = "biz_silk_house",
            name = "Lăng La Cẩm Tú Phường",
            priceCopper = 7_500_000L, // 7 Vàng 500 Bạc
            incomePerMinuteCopper = 1_800_000L, // 30 bạc/s
            description = "Phường dệt gấm vóc cung ứng cho phủ thành các châu.",
            minRealm = MajorRealm.AM_KINH
        ),
        BusinessDef(
            id = "biz_jade_mine",
            name = "Bích Ngọc Khoáng Mạch",
            priceCopper = 24_000_000L, // 24 Vàng
            incomePerMinuteCopper = 6_000_000L, // 100 bạc/s
            description = "Khai thác linh ngọc trong sơn mạch, ngân lượng chảy như suối.",
            minRealm = MajorRealm.TONG_SU
        ),
        BusinessDef(
            id = "biz_alchemy_guild",
            name = "Thái Hòa Luyện Đan Các",
            priceCopper = 48_000_000L, // 48 Vàng
            incomePerMinuteCopper = 13_200_000L, // 220 bạc/s
            description = "Liên minh luyện đan sư cung cấp linh đan cho các đại tông môn.",
            minRealm = MajorRealm.TONG_SU
        ),
        BusinessDef(
            id = "biz_treasure_pavilion",
            name = "Tụ Bảo Hoàng Các",
            priceCopper = 85_000_000L, // 85 Vàng
            incomePerMinuteCopper = 24_000_000L, // 400 bạc/s
            description = "Đấu giá thần binh và bảo vật giang hồ quy mô liên châu.",
            minRealm = MajorRealm.DAI_TONG_SU
        ),
        BusinessDef(
            id = "biz_sky_bank",
            name = "Cửu Tiêu Thông Bảo Tiền Trang",
            priceCopper = 280_000_000L, // 280 Vàng
            incomePerMinuteCopper = 90_000_000L, // 1 Vàng 500 Bạc/s
            description = "Tổng hành dinh tiền trang lưu thông ngân phiếu khắp thiên hạ.",
            minRealm = MajorRealm.HAU_THIEN
        ),
        BusinessDef(
            id = "biz_immortal_auction",
            name = "Tiên Thiên Đấu Giá Hội",
            priceCopper = 680_000_000L, // 680 Vàng
            incomePerMinuteCopper = 240_000_000L, // 4 Vàng/s
            description = "Hội đấu giá bí tịch Thiên Phẩm và thần binh thượng cổ.",
            minRealm = MajorRealm.TIEN_THIEN
        ),
        BusinessDef(
            id = "biz_vo_quan",
            name = "Thanh Vân Võ Quán",
            priceCopper = 12_000_000L, // 12 Vàng để nâng từ Cấp 1 -> 10
            incomePerMinuteCopper = 1_200_000L, // 20 Bạc/s mỗi cấp
            maxLevel = 10,
            description = "Sáp nhập tự động khi đạt Quán Chủ (Cấp 10 Võ Quán), thu học phí đệ tử hàng khắc.",
            minRealm = MajorRealm.PHAM_NHAN,
            isSectEstate = true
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
    fun seedSellPriceCopper(seed: SeedDef): Long = (seed.seedPriceCopper / 2L).coerceAtLeast(1L)
    fun jobById(id: String): VillageJobDef? = villageJobs.find { it.id == id }
    fun businessById(id: String): BusinessDef? = businesses.find { it.id == id }

    fun businessUpgradeCost(def: BusinessDef, currentLevel: Int): Long {
        if (currentLevel <= 0) return def.priceCopper
        val factor = Math.pow(1.56, currentLevel.toDouble())
        return (def.priceCopper * factor).toLong()
    }

    fun monthlyTuitionCost(realm: MajorRealm): Long = SECT_MONTHLY_TUITION_BASE
}
