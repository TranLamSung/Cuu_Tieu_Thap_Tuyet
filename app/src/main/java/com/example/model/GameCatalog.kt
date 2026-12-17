package com.example.model

object GameCatalog {
    const val SECT_ENTRY_FEE_COPPER: Long = 25_000L       // 25 Bạc nhập môn
    const val SECT_MONTHLY_TUITION_BASE: Long = 10_000L   // 10 Bạc / tháng
    const val MAX_TUITION_DEBT_MONTHS: Int = 3            // Nợ quá 3 tháng bị trục xuất
    const val SECT_MONTH_COOLDOWN_SEC: Double = 90.0      // Chu kỳ Học Phí / Phát Đan Dược: 90 giây thực tế
    const val CHU_THIEN_DURATION_SEC: Double = 9.0        // Chu thiên chuẩn 9 giây
    const val BASE_HP_REGEN_PER_SEC: Double = 0.0000000001        // Mặc định hồi 0.0000000001 HP/s
    const val BASE_STAMINA_REGEN_PER_SEC: Double = 0.0000000001   // Mặc định hồi 0.0000000001 Thể lực/s
    const val CORE_MARTIAL_ID: String = "cp_cuu_tieu_thap_tuyet_quyet"
    const val MAX_CORE_MARTIAL_TIER: Int = 10
    const val MAX_PEDESTAL_LEVEL: Int = 10
    const val MAX_PEDESTAL_SLOTS: Int = 3
    const val MAX_ESTATE_LEVEL: Int = 10
    const val MAX_SOIL_LEVEL: Int = 10
    const val TOTAL_FARM_PLOTS: Int = 9
    const val UNIFIED_SPIRIT_EYE_SPEED_MULTIPLIER: Double = 3.0
    const val UNIFIED_SPIRIT_EYE_YIELD_MULTIPLIER: Int = 9
    const val MAX_EQUIPMENT_ENHANCE: Int = 10
    const val MAX_EQUIPMENT_TIER: Int = 10
    const val PHAM_TRAN_BREAKTHROUGH_MIN: Double = 200.0
    const val PHAM_TRAN_MAX_QI_BLOOD: Double = 999.0
    const val QI_BLOOD_CYCLE_HP_COST: Double = 99.0        // Chu Thiên Phàm Trần: 99 máu -> +1 Khí Huyết
    const val QI_BLOOD_PER_INTERNAL_FORCE: Double = 999.0 // 999 Khí Huyết = 1 Nội Kình
    const val QI_BLOOD_BONUS_PCT_PER_POINT: Double = 0.0  // Nén Khí Huyết chỉ quy đổi Nội Kình, không cộng vào 5 chỉ số khác
    const val REAL_SECONDS_PER_GAME_DAY: Double = 24.0    // 24 giây thực tế = 1 ngày trong game
    const val DAYS_PER_MONTH: Int = 30
    const val MONTHS_PER_YEAR: Int = 12
    const val DAYS_PER_YEAR: Int = DAYS_PER_MONTH * MONTHS_PER_YEAR // 360 ngày / năm
    const val STAMINA_MAX: Double = 100.0
    const val SATIETY_MAX: Double = 100.0
    const val SATIETY_DAYS_TO_ZERO: Double = 3.0
    const val SATIETY_DECAY_PER_GAME_DAY: Double = SATIETY_MAX / SATIETY_DAYS_TO_ZERO // 100 -> 0 trong 3 ngày game
    const val SATIETY_SLOW_THRESHOLD: Double = 30.0          // Dưới 30%: giảm 70% tốc độ mọi hoạt động
    const val SATIETY_TIER_20_THRESHOLD: Double = 20.0       // Dưới 20%: giảm 85% tốc độ
    const val SATIETY_TIER_10_THRESHOLD: Double = 10.0       // Dưới 10%: giảm 90% tốc độ
    const val SATIETY_TIER_5_THRESHOLD: Double = 5.0         // Dưới 5%: giảm 99% tốc độ
    const val SATIETY_LOW_SPEED_MULTIPLIER: Double = 0.30    // Dưới 30%: còn 30% tốc độ (-70%)
    const val SATIETY_TIER_20_MULTIPLIER: Double = 0.15      // Dưới 20%: còn 15% tốc độ (-85%)
    const val SATIETY_TIER_10_MULTIPLIER: Double = 0.10      // Dưới 10%: còn 10% tốc độ (-90%)
    const val PHAM_TRAN_STAGE1_STAT_CAP: Double = 10.0       // Chặng 1 Phàm Nhân: rèn Ngũ Đại Căn Cốt tối đa 10.0
    const val ESSENCE_PER_QI_BLOOD: Double = 120.0           // Chặng 2 Phàm Trần: 120 tinh chất = 1 Khí Huyết
    const val STARVATION_RECOVERY_MULTIPLIER: Double = 0.01  // Dưới 5% (và 0%): giảm 99% tốc độ mọi hoạt động (chỉ còn 1%)
    const val STARVATION_DRAIN_AFTER_DAYS: Int = 0          // Chạm 0% là trừ HP theo mỗi ngày game
    const val STARVATION_HP_DRAIN_PER_GAME_DAY: Double = 45.0 // Mức nền Phàm Trần: -45 HP/ngày
    const val BED_REST_HP_BASE_MULT: Double = 2.0        // Giường Nghỉ Ngơi: hệ số hồi Sinh Lực cơ bản
    const val BED_REST_HP_PER_ESTATE_LVL: Double = 0.25    // Mỗi cấp Tiểu Viện tăng +25% hiệu suất Giường
    const val BED_REST_STAMINA_BASE_MULT: Double = 2.2
    const val BED_REST_STAMINA_PER_ESTATE_LVL: Double = 0.25
    const val WATER_DURATION_SEC: Double = 120.0           // Tưới nước duy trì 120s cho mỗi ô Linh Điền
    const val WATER_GROW_SPEED_BONUS_PCT: Double = 25.0    // Ô được tưới tăng +25% tốc độ sinh trưởng
    const val WATER_STAMINA_COST: Double = 2.0
    const val AUTO_SUSTAIN_SATIETY_THRESHOLD: Double = 30.0
    const val AUTO_REST_RESUME_STAMINA: Double = 90.0
    const val OFFLINE_AGE_SPEED_MULTIPLIER: Double = 0.15
    const val OFFLINE_MIN_LIFESPAN_BUFFER_DAYS: Double = 360.0
    const val MAX_OFFLINE_TUITION_DEBT_MONTHS: Int = 2
    const val COOKING_SPEED_BUFF_DURATION_SEC: Double = 300.0
    const val COOKING_SPEED_BUFF_MAX_SEC: Double = 600.0
    const val EXPEDITION_DURATION_SEC: Double = 15.0
    const val EXPEDITION_HEAL_HP_THRESHOLD: Double = 0.35
    const val EXPEDITION_LOW_HP_STOP_THRESHOLD: Double = 0.15
    const val EXPEDITION_RESUME_HP_THRESHOLD: Double = 0.80

    fun satietyDecayPerGameDay(majorRealm: MajorRealm): Double = SATIETY_DECAY_PER_GAME_DAY

    fun satietySpeedMultiplier(satiety: Double): Double = when {
        satiety < SATIETY_TIER_5_THRESHOLD -> STARVATION_RECOVERY_MULTIPLIER // < 5%: -99%
        satiety < SATIETY_TIER_10_THRESHOLD -> SATIETY_TIER_10_MULTIPLIER    // < 10%: -90%
        satiety < SATIETY_TIER_20_THRESHOLD -> SATIETY_TIER_20_MULTIPLIER    // < 20%: -85%
        satiety < SATIETY_SLOW_THRESHOLD -> SATIETY_LOW_SPEED_MULTIPLIER     // < 30%: -70%
        else -> 1.0
    }

    fun satietyPenaltyPercent(satiety: Double): Int = when {
        satiety < SATIETY_TIER_5_THRESHOLD -> 99
        satiety < SATIETY_TIER_10_THRESHOLD -> 90
        satiety < SATIETY_TIER_20_THRESHOLD -> 85
        satiety < SATIETY_SLOW_THRESHOLD -> 70
        else -> 0
    }

    fun starvationHpDrainPerGameDay(majorRealm: MajorRealm): Double = when (majorRealm) {
        MajorRealm.PHAM_TRAN -> 45.0
        MajorRealm.MINH_KINH -> 90.0
        MajorRealm.AM_KINH -> 180.0
        MajorRealm.TONG_SU -> 350.0
        MajorRealm.DAI_TONG_SU -> 700.0
        MajorRealm.HAU_THIEN -> 1_400.0
        MajorRealm.TIEN_THIEN -> 2_800.0
    }

    private fun StatBlock(
        lucDao: Int = 0,
        thanPhap: Int = 0,
        thePhach: Int = 0,
        ngoTinh: Int = 0,
        canCo: Int = 0
    ): com.example.model.StatBlock = com.example.model.StatBlock(
        lucDao = lucDao.toDouble(),
        thanPhap = thanPhap.toDouble(),
        thePhach = thePhach.toDouble(),
        ngoTinh = ngoTinh.toDouble(),
        canCo = canCo.toDouble()
    )

    // Gói thời gian Tự Động Vận Công (tiêu tốn Vàng: 1 Vàng = 60 giây)
    val autoCultivatePacks: List<AutoCultivatePack> = listOf(
        AutoCultivatePack(goldCost = 1L, durationSec = 60.0, label = "Nhất Khắc (60s)"),
        AutoCultivatePack(goldCost = 5L, durationSec = 300.0, label = "Ngũ Khắc (300s)"),
        AutoCultivatePack(goldCost = 10L, durationSec = 600.0, label = "Thập Khắc (600s)")
    )

    // ==================== VÕ QUÁN: 10 CẤP BẬC TỪ KÝ DANH ĐẾN QUÁN CHỦ ====================
    const val MAX_SECT_RANK: Int = 10
    const val SECT_PRACTICE_CONTRIB_GAIN: Double = 10.0   // Khảo hạch: thưởng duy nhất +10 Cống Hiến
    const val SECT_PRACTICE_STAMINA_COST: Double = 40.0   // Khảo hạch: tiêu hao 40 Thể Lực
    const val SECT_PRACTICE_COST_COPPER: Long = 25_000L   // Khảo hạch: 25 Bạc / lần
    const val SECT_EXAM_DURATION_SEC: Double = 10.0       // Thời gian hoàn thành 1 lần Khảo Hạch (giây)
    const val PROFESSION_MAX_TIER: Int = 7
    const val PROFESSION_MAX_LEVEL: Int = 10

    val sectRanks: List<SectRankDef> = listOf(
        SectRankDef(
            rank = 1,
            title = "Ký Danh Đệ Tử",
            requiredContribution = 0.0,
            monthlyTuitionCopper = 10_000L, // 10 Bạc
            rewardConsumableIds = listOf("pill_khi_huyet_so" to 1),
            summaryNote = "Đóng 10 Bạc/90s • +1 Tráng Cốt Khí Huyết Đan"
        ),
        SectRankDef(
            rank = 2,
            title = "Ngoại Môn Đệ Tử",
            requiredContribution = 60.0,
            monthlyTuitionCopper = 16_000L, // 16 Bạc
            rewardConsumableIds = listOf("pill_khi_huyet_so" to 2),
            summaryNote = "Đóng 16 Bạc/90s • +2 Tráng Cốt Khí Huyết Đan"
        ),
        SectRankDef(
            rank = 3,
            title = "Nội Môn Đệ Tử",
            requiredContribution = 140.0,
            monthlyTuitionCopper = 25_000L, // 25 Bạc
            rewardConsumableIds = listOf("pill_khi_huyet_so" to 3),
            summaryNote = "Đóng 25 Bạc/90s • +3 Tráng Cốt Khí Huyết Đan"
        ),
        SectRankDef(
            rank = 4,
            title = "Chân Truyền Đệ Tử",
            requiredContribution = 260.0,
            monthlyTuitionCopper = 38_000L, // 38 Bạc
            rewardConsumableIds = listOf("pill_long_huyet" to 1),
            summaryNote = "Đóng 38 Bạc/90s • +1 Xích Huyết Ngưng Tủy Đan"
        ),
        SectRankDef(
            rank = 5,
            title = "Chấp Sự",
            requiredContribution = 420.0,
            monthlyTuitionCopper = 55_000L, // 55 Bạc
            rewardConsumableIds = listOf("pill_tu_kinh" to 1),
            summaryNote = "Đóng 55 Bạc/90s • +1 Tụ Kình Đan"
        ),
        SectRankDef(
            rank = 6,
            title = "Giáo Tập",
            requiredContribution = 650.0,
            monthlyTuitionCopper = 80_000L, // 80 Bạc
            rewardConsumableIds = listOf("pill_tu_kinh" to 2),
            summaryNote = "Đóng 80 Bạc/90s • +2 Tụ Kình Đan"
        ),
        SectRankDef(
            rank = 7,
            title = "Đường Chủ",
            requiredContribution = 950.0,
            monthlyTuitionCopper = 0L,
            monthlyStipendCopper = 18_000L, // Bổng lộc 18 Bạc/90s
            rewardConsumableIds = listOf("pill_tu_kinh" to 3, "meat_ho_cot" to 1),
            summaryNote = "Miễn học phí • Bổng lộc 18 Bạc + 3 Tụ Kình Đan + 1 Thịt Hổ Cốt Quý"
        ),
        SectRankDef(
            rank = 8,
            title = "Trưởng Lão",
            requiredContribution = 1_350.0,
            monthlyTuitionCopper = 0L,
            monthlyStipendCopper = 55_000L, // Bổng lộc 55 Bạc/90s
            rewardConsumableIds = listOf("pill_hoa_kinh" to 2, "meat_huyen_giao" to 1),
            summaryNote = "Miễn học phí • Bổng lộc 55 Bạc + 2 Ngọc Lộ Hóa Kình Đan + 1 Thịt Huyền Giao Long"
        ),
        SectRankDef(
            rank = 9,
            title = "Phó Quán Chủ",
            requiredContribution = 1_900.0,
            monthlyTuitionCopper = 0L,
            monthlyStipendCopper = 140_000L, // Bổng lộc 140 Bạc/90s
            rewardConsumableIds = listOf("pill_chan_khi" to 2, "meat_ky_lan" to 1),
            summaryNote = "Miễn học phí • Bổng lộc 140 Bạc + 2 Cửu Chuyển Chân Khí Đan + 1 Thịt Kỳ Lân"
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
        0L,         // Ô 1: Mở sẵn khởi đầu
        1_500L,     // Ô 2: 1 Bạc 500 Đồng
        4_200L,     // Ô 3: 4 Bạc 200 Đồng
        12_500L,    // Ô 4: 12 Bạc 500 Đồng
        38_000L,    // Ô 5: 38 Bạc
        110_000L,   // Ô 6: 110 Bạc
        260_000L,   // Ô 7: 260 Bạc
        620_000L,   // Ô 8: 620 Bạc
        1_400_000L  // Ô 9: 1 Vàng 400 Bạc
    )

    // ==================== BỘ VẬT PHẨM KHAI MẠCH (CHẶNG 1 PHÀM TRẦN) ====================
    val khaiMachItems: List<KhaiMachItemDef> = listOf(
        KhaiMachItemDef(
            id = "km_huyet_mach_thao",
            name = "Huyết Mạch Thảo",
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_500L, // 1 Bạc 500 Đồng
            description = "Dược thảo ôn hòa dẫn huyết khí lưu thông thập nhị kinh mạch."
        ),
        KhaiMachItemDef(
            id = "km_thong_khieu_dan",
            name = "Thông Khiếu Khai Mạch Đan",
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 3_500L, // 3 Bạc 500 Đồng
            description = "Linh đan sơ cấp đả thông huyệt đạo quan trọng cho người bước vào võ đạo."
        ),
        KhaiMachItemDef(
            id = "km_tinh_tam_huong",
            name = "Tĩnh Tâm Ngưng Khí Hương",
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 2_000L, // 2 Bạc
            description = "Hương trầm trấn tĩnh tâm thần, bảo hộ kinh mạch lúc khai mở tầng Khí Huyết."
        )
    )

    fun khaiMachItemById(id: String): KhaiMachItemDef? = khaiMachItems.find { it.id == id }

    // ==================== TIỂU VIỆN 10 CẤP ĐỘ ====================
    val estateLevels: List<EstateLevelDef> = listOf(
        EstateLevelDef(1, "Lều Tranh Sơ Khai", "Lều Tranh", 0L, 0.00, 0.00, 0.0, 0.0, "Mái lều đơn sơ che nắng mưa nơi đầu thôn."),
        EstateLevelDef(2, "Lều Tranh Kiên Cố", "Lều Tranh", 2_500L, 0.02, 0.02, 3.0, 5.0, "Gia cố phên tre tường đất, tĩnh tâm nghỉ ngơi tốt hơn."),
        EstateLevelDef(3, "Lều Tranh Tĩnh Tâm", "Lều Tranh", 8_000L, 0.05, 0.04, 6.0, 10.0, "Có bàn gỗ tọa thiền và bếp sưởi ấm, giảm hao Độ No."),
        EstateLevelDef(4, "Nhà Gỗ Thanh Trúc", "Nhà Gỗ", 28_000L, 0.10, 0.09, 10.0, 15.0, "Nhà gỗ thông thoáng dựng từ trúc thanh sơn."),
        EstateLevelDef(5, "Nhà Gỗ Song Hiên", "Nhà Gỗ", 85_000L, 0.18, 0.16, 15.0, 20.0, "Hai gian rộng rãi có sân luyện quyền riêng biệt."),
        EstateLevelDef(6, "Mộc Các Tĩnh Tu", "Nhà Gỗ", 240_000L, 0.30, 0.26, 22.0, 25.0, "Lầu gỗ hai tầng tụ linh khí nhẹ nhàng."),
        EstateLevelDef(7, "Thanh Thạch Tĩnh Viện", "Tĩnh Viện Đá Xanh", 750_000L, 0.48, 0.40, 30.0, 30.0, "Xây bằng đá xanh mát lạnh giúp kình lực vận hành thông suốt."),
        EstateLevelDef(8, "Ngọc Thạch Biệt Viện", "Tĩnh Viện Đá Xanh", 2_200_000L, 0.75, 0.60, 40.0, 35.0, "Khảm thạch tụ linh nơi tĩnh thất, đẩy nhanh Chu Thiên.", requiredRealm = MajorRealm.AM_KINH, requiredReputation = 200),
        EstateLevelDef(9, "Huyền Thạch Đạo Viện", "Tĩnh Viện Đá Xanh", 6_500_000L, 1.15, 0.90, 52.0, 42.0, "Đạo viện huyền thạch khắc trận văn dưỡng nguyên khí.", requiredRealm = MajorRealm.TONG_SU, requiredReputation = 500),
        EstateLevelDef(10, "Cửu Tiêu Trạch Viện", "Cửu Tiêu Trạch Viện", 20_000_000L, 1.80, 1.40, 70.0, 50.0, "Đỉnh cao động phủ nhân gian tụ hội linh mạch Cửu Tiêu (yêu cầu Tông Sư & 1.000 Danh Vọng).", requiredRealm = MajorRealm.TONG_SU, requiredReputation = 1_000)
    )

    // ==================== VÕ QUÁN: ĐÃI NGỘ GIÁO ĐẦU & KHÁCH KHANH (TỪ HẬU THIÊN) ====================
    val sectPatronStipends: List<SectPatronStipendDef> = listOf(
        SectPatronStipendDef(
            mode = SectPrivilegeMode.GIAO_DAU,
            title = "Giáo Đầu Thanh Vân Võ Quán",
            minRealm = MajorRealm.HAU_THIEN,
            monthlyGold = 2L,
            yearlyGold = 25L,
            monthlyRewards = mapOf("pill_chan_khi" to 2, "meat_huyen_giao" to 2),
            yearlyRewards = mapOf("pill_cuu_tieu_can_cot" to 1, "meat_ky_lan" to 3),
            description = "Từ Hậu Thiên trở đi miễn hoàn toàn học phí phàm trần; định kỳ nhận bổng lộc Vàng, đan dược & thịt linh thú."
        ),
        SectPatronStipendDef(
            mode = SectPrivilegeMode.KHACH_KHANH,
            title = "Khách Khanh Tôn Sư Cửu Tiêu",
            minRealm = MajorRealm.TIEN_THIEN,
            monthlyGold = 8L,
            yearlyGold = 100L,
            monthlyRewards = mapOf("pill_thai_at_chan_khi" to 2, "meat_ky_lan" to 2),
            yearlyRewards = mapOf("pill_hon_nguyen_ngo_dao" to 2, "pill_cuu_tieu_can_cot" to 2),
            description = "Đãi ngộ tối cao bậc Tiên Thiên: bổng lộc Vàng hậu hĩnh theo tháng/năm cả khi hành tẩu hoặc ngoại tuyến."
        )
    )

    // ==================== BẾP LỬA NẤU ĂN: NGUYÊN LIỆU & CÔNG THỨC ====================
    val cookingIngredients: List<CookingIngredientDef> = listOf(
        CookingIngredientDef("ing_lua_gao", "Lúa Gạo Thơm", ItemRarity.NHAT_PHAM, 25L, "Gạo mới sát từ đồng Thanh Khê, nguyên liệu nền cho cơm cháo.", linkedCropId = "crop_barley"),
        CookingIngredientDef("ing_rau_cu", "Rau Củ Xanh", ItemRarity.NHAT_PHAM, 20L, "Rau củ tươi mát bổ sung chất xơ và giải nhiệt kinh mạch.", linkedCropId = "crop_barley"),
        CookingIngredientDef("ing_thit_thu", "Thịt Thú Rừng", ItemRarity.NHI_PHAM, 85L, "Thịt nạc thú săn vùng núi, giàu đạm và tinh chất Khí Huyết."),
        CookingIngredientDef("ing_linh_moc_nhi", "Linh Mộc Nhĩ", ItemRarity.TAM_PHAM, 240L, "Nấm rừng hấp thụ sương sớm, dưỡng huyết ôn bổ ngũ tạng.", linkedCropId = "crop_thanh_tam"),
        CookingIngredientDef("ing_thit_linh_thu", "Thịt Linh Thú", ItemRarity.TU_PHAM, 650L, "Thịt thú chứa linh khí đậm đặc, chuyển hóa lượng lớn tinh chất Khí Huyết.")
    )

    val cookingRecipes: List<CookingRecipeDef> = listOf(
        CookingRecipeDef(
            id = "recipe_com_thao_moc",
            name = "Cơm Nắm Thảo Mộc",
            rarity = ItemRarity.NHAT_PHAM,
            ingredients = mapOf("ing_lua_gao" to 2, "ing_rau_cu" to 1),
            satietyRestore = 32.0,
            nutritionEssenceGain = 45.0,
            hpRestore = 18.0,
            staminaRestore = 24.0,
            description = "Món ăn dân dã chắc bụng, hồi Độ No nhanh và tích 45 tinh chất Khí Huyết."
        ),
        CookingRecipeDef(
            id = "recipe_chao_duong_huyet",
            name = "Cháo Gạo Thịt Bồi Bổ",
            rarity = ItemRarity.NHI_PHAM,
            ingredients = mapOf("ing_lua_gao" to 2, "ing_thit_thu" to 1),
            satietyRestore = 48.0,
            nutritionEssenceGain = 99.0,
            hpRestore = 42.0,
            staminaRestore = 38.0,
            description = "Ninh nhừ trên bếp lửa Tiểu Viện, hồi 48 Độ No và chuyển hóa tròn 1 Khí Huyết (99 tinh chất)."
        ),
        CookingRecipeDef(
            id = "recipe_canh_rau_thit_linh",
            name = "Canh Thảo Dược Hầm Thú",
            rarity = ItemRarity.TAM_PHAM,
            ingredients = mapOf("ing_rau_cu" to 2, "ing_thit_thu" to 1, "ing_linh_moc_nhi" to 1),
            satietyRestore = 65.0,
            nutritionEssenceGain = 198.0,
            hpRestore = 95.0,
            staminaRestore = 60.0,
            minEstateLevel = 2,
            description = "Canh thuốc ôn dưỡng khí huyết, hồi 65 Độ No và cộng 198 tinh chất (2 Khí Huyết)."
        ),
        CookingRecipeDef(
            id = "recipe_linh_thu_ham_sam",
            name = "Thịt Linh Thú Hầm Bổ",
            rarity = ItemRarity.TU_PHAM,
            ingredients = mapOf("ing_lua_gao" to 2, "ing_linh_moc_nhi" to 2, "ing_thit_linh_thu" to 1),
            satietyRestore = 95.0,
            nutritionEssenceGain = 495.0,
            hpRestore = 220.0,
            staminaRestore = 100.0,
            minEstateLevel = 3,
            description = "Mỹ thực thượng hạng tại Tiểu Viện, hồi gần đầy Độ No và cộng 495 tinh chất (5 Khí Huyết)."
        ),
        CookingRecipeDef(
            id = "recipe_sam_ho_canh",
            name = "Nhân Sâm Hổ Cốt Canh",
            rarity = ItemRarity.NGU_PHAM,
            ingredients = mapOf("crop_ginseng" to 2, "meat_ho_cot" to 1),
            satietyRestore = 100.0,
            nutritionEssenceGain = 0.0,
            hpRestore = 450.0,
            staminaRestore = 250.0,
            minEstateLevel = 5,
            description = "Canh đại bổ Ngũ Phẩm từ Nhân Sâm & Hổ Cốt, tăng Tu Vi trực tiếp (+35 Nội Kình) và +15% tốc độ tu luyện (300s).",
            minRealm = MajorRealm.AM_KINH,
            cultivationGainByResource = mapOf(
                RealmResourceType.QI_BLOOD to 150.0,
                RealmResourceType.INTERNAL_FORCE to 35.0,
                RealmResourceType.TRANSFORM_FORCE to 12.0,
                RealmResourceType.TRUE_QI to 6.0
            ),
            cultivationSpeedBuffPct = 15.0,
            cultivationSpeedBuffDurationSec = COOKING_SPEED_BUFF_DURATION_SEC
        ),
        CookingRecipeDef(
            id = "recipe_linh_chi_giao_thang",
            name = "Linh Chi Giao Long Thang",
            rarity = ItemRarity.LUC_PHAM,
            ingredients = mapOf("crop_lingzhi" to 2, "meat_huyen_giao" to 1),
            satietyRestore = 100.0,
            nutritionEssenceGain = 0.0,
            hpRestore = 1_200.0,
            staminaRestore = 500.0,
            minEstateLevel = 6,
            description = "Linh thang Lục Phẩm từ Linh Chi & Huyền Giao, tăng +90 Nội Kình / +45 Hóa Kình & +25% tốc độ tu luyện (300s).",
            minRealm = MajorRealm.TONG_SU,
            cultivationGainByResource = mapOf(
                RealmResourceType.INTERNAL_FORCE to 90.0,
                RealmResourceType.TRANSFORM_FORCE to 45.0,
                RealmResourceType.TRUE_QI to 18.0
            ),
            cultivationSpeedBuffPct = 25.0,
            cultivationSpeedBuffDurationSec = COOKING_SPEED_BUFF_DURATION_SEC
        ),
        CookingRecipeDef(
            id = "recipe_chu_qua_tuyet_lien",
            name = "Chu Quả Tuyết Liên Đan Thiện",
            rarity = ItemRarity.BAT_PHAM,
            ingredients = mapOf("crop_chu_qua" to 2, "crop_snow_lotus" to 1, "meat_huyen_giao" to 1),
            satietyRestore = 100.0,
            nutritionEssenceGain = 0.0,
            hpRestore = 3_000.0,
            staminaRestore = 900.0,
            minEstateLevel = 8,
            description = "Đan thiện Bát Phẩm hầm Chu Quả & Tuyết Liên, tăng +160 Hóa Kình / +90 Chân Khí & +35% tốc độ tu luyện (300s).",
            minRealm = MajorRealm.HAU_THIEN,
            cultivationGainByResource = mapOf(
                RealmResourceType.TRANSFORM_FORCE to 160.0,
                RealmResourceType.TRUE_QI to 90.0
            ),
            cultivationSpeedBuffPct = 35.0,
            cultivationSpeedBuffDurationSec = COOKING_SPEED_BUFF_DURATION_SEC
        ),
        CookingRecipeDef(
            id = "recipe_cuu_tieu_ky_lan_yen",
            name = "Cửu Tiêu Kỳ Lân Tiên Yến",
            rarity = ItemRarity.CUU_PHAM,
            ingredients = mapOf("crop_sky_fruit" to 2, "crop_snow_lotus" to 1, "meat_ky_lan" to 1),
            satietyRestore = 100.0,
            nutritionEssenceGain = 0.0,
            hpRestore = 6_000.0,
            staminaRestore = 1_500.0,
            minEstateLevel = 9,
            description = "Tiên yến Cửu Phẩm từ Cửu Tiêu Linh Quả & Thịt Kỳ Lân, tăng +380 Chân Khí & +50% tốc độ tu luyện (300s).",
            minRealm = MajorRealm.TIEN_THIEN,
            cultivationGainByResource = mapOf(
                RealmResourceType.TRUE_QI to 380.0
            ),
            cultivationSpeedBuffPct = 50.0,
            cultivationSpeedBuffDurationSec = COOKING_SPEED_BUFF_DURATION_SEC
        )
    )

    // ==================== LINH ĐIỀN 10 Ô: PHÂN BÓN & CHĂM SÓC ====================
    val fertilizers: List<FertilizerDef> = listOf(
        FertilizerDef(
            id = "fert_tro_thao_moc",
            name = "Phân Tro Thảo Mộc",
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 90L,
            speedBonusPct = 30.0,
            yieldBonus = 1,
            durationSec = 120.0,
            minRealm = MajorRealm.PHAM_TRAN,
            description = "Tro rơm ủ thảo mộc, tăng +30% tốc độ lớn và +1 sản lượng thu hoạch."
        ),
        FertilizerDef(
            id = "fert_linh_dam_tu_nhien",
            name = "Phân Linh Đạm Tự Nhiên",
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 450L,
            speedBonusPct = 55.0,
            yieldBonus = 2,
            durationSec = 240.0,
            minRealm = MajorRealm.MINH_KINH,
            description = "Bùn phù sa ủ dược thảo lâu năm, tăng +55% tốc độ lớn và +2 sản lượng."
        ),
        FertilizerDef(
            id = "fert_linh_nhuong_cao_cap",
            name = "Linh Nhưỡng Tinh Hoa",
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 2_400L,
            speedBonusPct = 85.0,
            yieldBonus = 3,
            durationSec = 360.0,
            minRealm = MajorRealm.TONG_SU,
            description = "Đất tinh hoa nghiền mịn bồi bổ linh căn, tăng +85% tốc độ & +3 sản lượng."
        ),
        FertilizerDef(
            id = "fert_tien_thien_linh_dich",
            name = "Tiên Thiên Linh Tuyền Dịch",
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 15_000L,
            speedBonusPct = 130.0,
            yieldBonus = 5,
            durationSec = 600.0,
            minRealm = MajorRealm.HAU_THIEN,
            description = "Linh dịch cô đọng thúc đẩy thần thảo nở rộ với tốc độ +130% và +5 sản lượng."
        )
    )

    // ==================== TÀNG THƯ CÁC 10 TẦNG (BAO GỒM TẦNG 10 CẤM ĐỊA TU TIÊN) ====================
    val libraryFloors: List<LibraryFloorDef> = listOf(
        LibraryFloorDef(1, "Tầng 1 • Nhập Môn Phàm Tục", "Công pháp & quyền cước Nhất Phẩm", MajorRealm.PHAM_TRAN, requiredReputation = 0, allowedRarities = setOf(ItemRarity.NHAT_PHAM), description = "Lưu giữ các bí tịch căn bản cho võ giả sơ nhập."),
        LibraryFloorDef(2, "Tầng 2 • Khai Mạch Tráng Cốt", "Bí tịch Nhị Phẩm", MajorRealm.PHAM_TRAN, requiredReputation = 0, allowedRarities = setOf(ItemRarity.NHI_PHAM), description = "Bí tịch Nhị Phẩm giúp Phàm Nhân đặt nền đột phá Minh Kình."),
        LibraryFloorDef(3, "Tầng 3 • Minh Kình Ngoại Lộ", "Bí tịch Tam Phẩm", MajorRealm.MINH_KINH, requiredReputation = 40, allowedRarities = setOf(ItemRarity.TAM_PHAM), description = "Mở khóa khi bước vào Minh Kình và có tối thiểu 40 Danh Vọng."),
        LibraryFloorDef(4, "Tầng 4 • Ám Kình Ẩn Tàng", "Bí tịch Tứ Phẩm", MajorRealm.MINH_KINH, minSubRealm = SubRealm.TRONG_9, requiredReputation = 120, allowedRarities = setOf(ItemRarity.TU_PHAM), description = "Bí tịch Tứ Phẩm chuyên luyện Ám Kình thâm hậu."),
        LibraryFloorDef(5, "Tầng 5 • Tông Sư Hóa Kình", "Bí tịch Ngũ Phẩm", MajorRealm.AM_KINH, requiredReputation = 250, allowedRarities = setOf(ItemRarity.NGU_PHAM), description = "Công pháp chuyển hóa nội kình thành Hóa Kình tùy tâm."),
        LibraryFloorDef(6, "Tầng 6 • Đại Tông Sư Điện", "Bí tịch Lục Phẩm", MajorRealm.TONG_SU, requiredReputation = 450, allowedRarities = setOf(ItemRarity.LUC_PHAM), description = "Tuyệt học Lục Phẩm trấn giữ danh tiếng Tông Sư."),
        LibraryFloorDef(7, "Tầng 7 • Thiên Cương Hộ Thể", "Bí tịch Thất Phẩm", MajorRealm.DAI_TONG_SU, requiredReputation = 750, allowedRarities = setOf(ItemRarity.THAT_PHAM), description = "Công pháp tiến vào cảnh giới Hậu Thiên Chân Khí."),
        LibraryFloorDef(8, "Tầng 8 • Thái Cổ Huyền Đàn", "Bí tịch Bát Phẩm", MajorRealm.HAU_THIEN, requiredReputation = 1_100, allowedRarities = setOf(ItemRarity.BAT_PHAM), description = "Cổ kinh Bát Phẩm ít người chạm tới trong võ lâm."),
        LibraryFloorDef(9, "Tầng 9 • Tiên Thiên Đạo Các", "Bí tịch Cửu Phẩm", MajorRealm.HAU_THIEN, minSubRealm = SubRealm.TRONG_9, requiredReputation = 1_600, allowedRarities = setOf(ItemRarity.CUU_PHAM), description = "Kỳ thư Cửu Phẩm đặt nền Tiên Thiên cực cảnh."),
        LibraryFloorDef(10, "Tầng 10 • Cấm Địa Truyền Thừa", "Công pháp Tu Tiên Nhập Đạo", MajorRealm.TIEN_THIEN, minSubRealm = SubRealm.TRONG_9, requiredReputation = 2_400, allowedRarities = setOf(ItemRarity.THAP_TUYET), isForbiddenTuTienFloor = true, description = "Cấm địa tuyệt mật chỉ mở cho bậc Tiên Thiên Cửu Trọng / Thập Tuyệt tìm đường Tu Tiên.")
    )

    // ==================== ĐỘT PHÁ CỬU CỰC - THẬP TUYỆT (TRỌNG 9 -> TRỌNG 10) ====================
    val thapTuyetRequirements: List<ThapTuyetRequirementDef> = listOf(
        ThapTuyetRequirementDef(
            majorRealm = MajorRealm.MINH_KINH,
            requiredMinBaseStat = 135.0,
            requiredManualGrade = MartialGrade.TAM_PHAM,
            requiredMasteredManualsCount = 2,
            requiredCoreMartialTier = 2,
            requiredPillId = "pill_ngung_am_pha_canh",
            requiredPillCount = 1,
            requiredKhaiMachCompressedQi = 180.0,
            bonusStatReward = 30.0,
            description = "Phá hạn Minh Kình Thập Tuyệt: Ngũ Đại Căn Cốt 135+, 2 bí tịch Viên Mãn, Cửu Tiêu Quyết bậc 2+, 1 Ngưng Ám Phá Cảnh Đan."
        ),
        ThapTuyetRequirementDef(
            majorRealm = MajorRealm.AM_KINH,
            requiredMinBaseStat = 4_455.0,
            requiredManualGrade = MartialGrade.TU_PHAM,
            requiredMasteredManualsCount = 4,
            requiredCoreMartialTier = 4,
            requiredPillId = "pill_tay_tuy_kim",
            requiredPillCount = 1,
            requiredKhaiMachCompressedQi = 360.0,
            bonusStatReward = 990.0,
            description = "Phá hạn Ám Kình Thập Tuyệt: Ngũ Đại Căn Cốt 4.455+, 4 bí tịch Viên Mãn, Cửu Tiêu Quyết bậc 4+, 1 Tẩy Tủy Kim Đan."
        ),
        ThapTuyetRequirementDef(
            majorRealm = MajorRealm.TONG_SU,
            requiredMinBaseStat = 147_015.0,
            requiredManualGrade = MartialGrade.NGU_PHAM,
            requiredMasteredManualsCount = 6,
            requiredCoreMartialTier = 5,
            requiredPillId = "pill_tong_su_pha_canh",
            requiredPillCount = 1,
            requiredKhaiMachCompressedQi = 580.0,
            bonusStatReward = 32_670.0,
            description = "Phá hạn Tông Sư Thập Tuyệt: Ngũ Đại Căn Cốt 147.015+, 6 bí tịch Viên Mãn, Cửu Tiêu Quyết bậc 5+, 1 Long Hổ Phá Cảnh Đan."
        ),
        ThapTuyetRequirementDef(
            majorRealm = MajorRealm.DAI_TONG_SU,
            requiredMinBaseStat = 4_851_495.0,
            requiredManualGrade = MartialGrade.LUC_PHAM,
            requiredMasteredManualsCount = 8,
            requiredCoreMartialTier = 6,
            requiredPillId = "pill_thien_dia_tay_tuy",
            requiredPillCount = 1,
            requiredKhaiMachCompressedQi = 760.0,
            bonusStatReward = 1_078_110.0,
            description = "Phá hạn Đại Tông Sư Thập Tuyệt: Ngũ Đại Căn Cốt 4,85 Tr+, 8 bí tịch Viên Mãn, Cửu Tiêu Quyết bậc 6+, 1 Thiên Địa Tạo Hóa Tẩy Tủy Đan."
        ),
        ThapTuyetRequirementDef(
            majorRealm = MajorRealm.HAU_THIEN,
            requiredMinBaseStat = 160_099_335.0,
            requiredManualGrade = MartialGrade.BAT_PHAM,
            requiredMasteredManualsCount = 10,
            requiredCoreMartialTier = 8,
            requiredPillId = "pill_cuu_tieu_can_cot",
            requiredPillCount = 1,
            requiredKhaiMachCompressedQi = 900.0,
            bonusStatReward = 35_577_630.0,
            description = "Phá hạn Hậu Thiên Thập Tuyệt: Ngũ Đại Căn Cốt 160,10 Tr+, 10 bí tịch Viên Mãn, Cửu Tiêu Quyết bậc 8+, 1 Cửu Tiêu Căn Cốt Thần Đan."
        ),
        ThapTuyetRequirementDef(
            majorRealm = MajorRealm.TIEN_THIEN,
            requiredMinBaseStat = 5_283_278_055.0,
            requiredManualGrade = MartialGrade.THAP_TUYET,
            requiredMasteredManualsCount = 12,
            requiredCoreMartialTier = 9,
            requiredPillId = "pill_thai_at_chan_khi",
            requiredPillCount = 2,
            requiredKhaiMachCompressedQi = 999.0,
            bonusStatReward = 1_174_061_790.0,
            description = "Cửu Cực Tiên Thiên Thập Tuyệt: Nén Khí Huyết cực hạn 999, Căn Cốt 5,28 Tỷ+, 12 bí tịch Viên Mãn, Cửu Tiêu Quyết bậc 9, 2 Thái Ất Quy Chân Đan."
        )
    )

    fun estateLevelDef(level: Int): EstateLevelDef =
        estateLevels.find { it.level == level.coerceIn(1, MAX_ESTATE_LEVEL) } ?: estateLevels.first()

    fun estateUpgradeCost(currentLevel: Int): Long {
        if (currentLevel >= MAX_ESTATE_LEVEL) return 0L
        return estateLevels.find { it.level == currentLevel + 1 }?.upgradeCostCopper ?: 0L
    }

    // ==================== ĐÀI TỰ ĐỘNG TREO (CẤP 1 -> CẤP 10) ====================
    // Cấp 1–3: 1 ô treo | Cấp 4–7: 2 ô treo | Cấp 8–10: 3 ô treo
    val pedestalLevels: List<PedestalLevelDef> = listOf(
        PedestalLevelDef(1, "Đài Treo Mộc Đàn", 1, 15.0, 5.0, 0L, MajorRealm.PHAM_TRAN, "Đài tự động sơ cấp treo 1 bí tịch (15 EXP/s), hao 5 Đồng/s mỗi quyển."),
        PedestalLevelDef(2, "Đài Treo Thanh Thạch", 1, 60.0, 25.0, 8_000L, MajorRealm.PHAM_TRAN, "Khắc thạch tụ tâm, tăng tốc cày EXP lên 60/s (25 Đồng/s mỗi ô)."),
        PedestalLevelDef(3, "Đài Treo Minh Kình Trận", 1, 250.0, 120.0, 35_000L, MajorRealm.MINH_KINH, "Tụ Minh Kình dẫn ngộ, đạt 250 EXP/s (120 Đồng/s mỗi ô)."),
        PedestalLevelDef(4, "Đài Treo Song Mạch", 2, 1_000.0, 600.0, 120_000L, MajorRealm.MINH_KINH, "Mở khóa ô treo thứ 2, đồng thời lĩnh ngộ 2 bí tịch (1.000 EXP/s)."),
        PedestalLevelDef(5, "Đài Treo Ám Kình Đàn", 2, 4_500.0, 3_000.0, 450_000L, MajorRealm.AM_KINH, "Ám kình thẩm thấu cổ tịch, 4.500 EXP/s mỗi ô."),
        PedestalLevelDef(6, "Đài Treo Tông Sư Các", 2, 20_000.0, 15_000.0, 1_500_000L, MajorRealm.TONG_SU, "Hóa kình diễn đạo, tốc độ lĩnh ngộ 20K EXP/s mỗi ô."),
        PedestalLevelDef(7, "Đài Treo Huyền Ngọc Đài", 2, 85_000.0, 80_000.0, 4_500_000L, MajorRealm.DAI_TONG_SU, "Huyền ngọc tự vận chu thiên, 85K EXP/s mỗi ô."),
        PedestalLevelDef(8, "Đài Treo Tam Tài Đạo Đàn", 3, 350_000.0, 400_000.0, 12_000_000L, MajorRealm.HAU_THIEN, "Mở khóa ô treo thứ 3, tam tài hợp nhất 350K EXP/s mỗi ô."),
        PedestalLevelDef(9, "Đài Treo Cửu Tiêu Trận", 3, 1_000_000.0, 2_000_000.0, 25_000_000L, MajorRealm.HAU_THIEN, "Trận văn Cửu Tiêu vận chuyển 1 Triệu EXP/s mỗi ô."),
        PedestalLevelDef(10, "Đài Treo Thập Tuyệt Tiên Đàn", 3, 2_500_000.0, 10_000_000.0, 50_000_000L, MajorRealm.TIEN_THIEN, "Đỉnh cao Đài Tự Động Treo: 3 ô song hành 2,5 Triệu EXP/s mỗi ô.")
    )

    fun pedestalLevelDef(level: Int): PedestalLevelDef =
        pedestalLevels.find { it.level == level.coerceIn(1, MAX_PEDESTAL_LEVEL) } ?: pedestalLevels.first()

    fun pedestalUpgradeCost(currentLevel: Int): Long {
        if (currentLevel >= MAX_PEDESTAL_LEVEL) return 0L
        return pedestalLevels.find { it.level == currentLevel + 1 }?.upgradeCostCopper ?: 0L
    }

    // ==================== CÔNG PHÁP BẢN MỆNH: CỬU TIÊU THẬP TUYỆT QUYẾT (10 BẬC) ====================
    fun coreMartialDefForTier(tier: Int): MartialArtDef {
        val safeTier = tier.coerceIn(1, MAX_CORE_MARTIAL_TIER)
        val rarity = ItemRarity.fromTier(safeTier)
        val statScale = safeTier * safeTier
        return MartialArtDef(
            id = CORE_MARTIAL_ID,
            name = "Cửu Tiêu Thập Tuyệt Quyết",
            type = MartialType.CONG_PHAP,
            rarity = rarity,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 3.5 * rarity.multiplier,
            statBonus = StatBlock(
                lucDao = 1 + statScale,
                thanPhap = 1 + statScale,
                thePhach = 1 + statScale,
                ngoTinh = 1 + statScale,
                canCo = 2 + statScale
            ),
            hpRegenBonus = 0.03 * safeTier,
            staminaRegenBonus = 0.03 * safeTier,
            maxHpBonus = 30.0 * safeTier * safeTier,
            maxStaminaBonus = 15.0 * safeTier,
            description = "Công pháp bản mệnh xuyên suốt Cửu Tiêu (Bậc $safeTier/10 — ${rarity.displayName}).",
            grade = MartialGrade.fromRarity(rarity),
            isCoreBanMenh = true
        )
    }

    val coreMartialEvolutionReqs: List<CoreMartialEvolutionReq> = listOf(
        CoreMartialEvolutionReq(
            fromTier = 1, toTier = 2,
            requiredMajorRealm = MajorRealm.MINH_KINH, requiredSubRealm = SubRealm.TRONG_1,
            requiredMasteredManualsCount = 1, requiredMinBaseStat = 10.0,
            requiredItemId = "pill_long_huyet", requiredItemCount = 1, copperCost = 5_000L,
            description = "Minh Kình Trọng 1 • 1 Bí Tịch Viên Mãn • Căn Cốt 10+ • 1 Xích Huyết Ngưng Tủy Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 2, toTier = 3,
            requiredMajorRealm = MajorRealm.MINH_KINH, requiredSubRealm = SubRealm.TRONG_5,
            requiredMasteredManualsCount = 2, requiredMinBaseStat = 45.0,
            requiredItemId = "pill_tu_kinh", requiredItemCount = 1, copperCost = 25_000L,
            description = "Minh Kình Trọng 5 • 2 Bí Tịch Viên Mãn • Căn Cốt 45+ • 1 Tụ Kình Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 3, toTier = 4,
            requiredMajorRealm = MajorRealm.AM_KINH, requiredSubRealm = SubRealm.TRONG_1,
            requiredMasteredManualsCount = 3, requiredMinBaseStat = 165.0,
            requiredItemId = "pill_ngung_am_pha_canh", requiredItemCount = 1, copperCost = 90_000L,
            description = "Ám Kình Trọng 1 • 3 Bí Tịch Viên Mãn • Căn Cốt 165+ • 1 Ngưng Ám Phá Cảnh Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 4, toTier = 5,
            requiredMajorRealm = MajorRealm.AM_KINH, requiredSubRealm = SubRealm.TRONG_5,
            requiredMasteredManualsCount = 5, requiredMinBaseStat = 1_485.0,
            requiredItemId = "pill_tay_tuy_kim", requiredItemCount = 1, copperCost = 280_000L,
            description = "Ám Kình Trọng 5 • 5 Bí Tịch Viên Mãn • Căn Cốt 1.485+ • 1 Tẩy Tủy Kim Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 5, toTier = 6,
            requiredMajorRealm = MajorRealm.TONG_SU, requiredSubRealm = SubRealm.TRONG_1,
            requiredMasteredManualsCount = 7, requiredMinBaseStat = 5_445.0,
            requiredItemId = "pill_tong_su_pha_canh", requiredItemCount = 1, copperCost = 850_000L,
            description = "Tông Sư Trọng 1 • 7 Bí Tịch Viên Mãn • Căn Cốt 5.445+ • 1 Long Hổ Phá Cảnh Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 6, toTier = 7,
            requiredMajorRealm = MajorRealm.DAI_TONG_SU, requiredSubRealm = SubRealm.TRONG_1,
            requiredMasteredManualsCount = 9, requiredMinBaseStat = 179_685.0,
            requiredItemId = "pill_thien_dia_tay_tuy", requiredItemCount = 1, copperCost = 2_400_000L,
            description = "Đại Tông Sư Trọng 1 • 9 Bí Tịch Viên Mãn • Căn Cốt 179,7K+ • 1 Thiên Địa Tẩy Tủy Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 7, toTier = 8,
            requiredMajorRealm = MajorRealm.HAU_THIEN, requiredSubRealm = SubRealm.TRONG_1,
            requiredMasteredManualsCount = 12, requiredMinBaseStat = 5_929_605.0,
            requiredItemId = "pill_cuu_tieu_can_cot", requiredItemCount = 1, copperCost = 6_500_000L,
            description = "Hậu Thiên Trọng 1 • 12 Bí Tịch Viên Mãn • Căn Cốt 5,93 Tr+ • 1 Cửu Tiêu Căn Cốt Thần Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 8, toTier = 9,
            requiredMajorRealm = MajorRealm.TIEN_THIEN, requiredSubRealm = SubRealm.TRONG_1,
            requiredMasteredManualsCount = 15, requiredMinBaseStat = 195_676_965.0,
            requiredItemId = "pill_cuu_tieu_can_cot", requiredItemCount = 2, copperCost = 18_000_000L,
            description = "Tiên Thiên Trọng 1 • 15 Bí Tịch Viên Mãn • Căn Cốt 195,7 Tr+ • 2 Cửu Tiêu Căn Cốt Thần Đan"
        ),
        CoreMartialEvolutionReq(
            fromTier = 9, toTier = 10,
            requiredMajorRealm = MajorRealm.TIEN_THIEN, requiredSubRealm = SubRealm.TRONG_9,
            requiredMasteredManualsCount = 18, requiredMinBaseStat = 5_283_278_055.0,
            requiredItemId = "pill_thai_at_chan_khi", requiredItemCount = 3, copperCost = 50_000_000L,
            description = "Tiên Thiên Trọng 9 • 18 Bí Tịch Viên Mãn • Căn Cốt 5,28 Tỷ+ • 3 Thái Ất Quy Chân Đan"
        )
    )

    fun coreMartialEvolutionReqFor(currentTier: Int): CoreMartialEvolutionReq? =
        coreMartialEvolutionReqs.find { it.fromTier == currentTier }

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

    // ==================== CÔNG PHÁP, VÕ KỸ & BÍ THUẬT (10 PHẨM CHẤT) ====================
    // Phân dòng chỉ số theo 10 Phẩm: 1-3 Phẩm (1 dòng), 4-6 Phẩm (2 dòng), 7-9 Phẩm (3 dòng), 10 Phẩm (4-5 dòng)
    val martialArts: List<MartialArtDef> = listOf(
        // Nhất Phẩm (1 dòng chỉ số)
        MartialArtDef(
            id = "vk_bat_doan_cam",
            name = "Bát Đoạn Cẩm",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 2.0,
            statBonus = StatBlock(thePhach = 3),
            hpRegenBonus = 0.02,
            maxHpBonus = 20.0,
            maxStaminaBonus = 10.0,
            description = "Tâm pháp nhập môn Thanh Vân Võ Quán (Nhất Phẩm), điều hòa gân cốt và khai mở tầng Khí Huyết.",
            isSectStarter = true
        ),
        MartialArtDef(
            id = "cp_dan_khi_tho_nap",
            name = "Thổ Nạp Dẫn Khí Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 600L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 3.8,
            statBonus = StatBlock(canCo = 3),
            staminaRegenBonus = 0.02,
            maxHpBonus = 20.0,
            maxStaminaBonus = 15.0,
            description = "Công pháp nhập môn sơ cấp giúp ổn định nhịp thở và tụ Khí Huyết."
        ),
        MartialArtDef(
            id = "cp_tinh_tam_quyet",
            name = "Tĩnh Tâm Tụ Huyết Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_100L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 4.4,
            statBonus = StatBlock(thePhach = 4),
            hpRegenBonus = 0.02,
            maxHpBonus = 30.0,
            maxStaminaBonus = 12.0,
            description = "Tâm pháp Nhất Phẩm giữ tâm tĩnh lặng, tăng lượng Khí Huyết hấp thu mỗi chu thiên."
        ),
        MartialArtDef(
            id = "vk_thiet_quyen_co",
            name = "Thôn Trang Thiết Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 850L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 2.4,
            statBonus = StatBlock(lucDao = 3),
            maxHpBonus = 15.0,
            maxStaminaBonus = 10.0,
            description = "Quyền pháp dân gian đánh chắc từng bộ vị, rèn gân cốt Phàm Nhân."
        ),
        // Nhị Phẩm (1 dòng chỉ số)
        MartialArtDef(
            id = "cp_duong_sinh_quyet",
            name = "Thanh Phong Thổ Nạp Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 2_000L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 5.5,
            statBonus = StatBlock(canCo = 4),
            staminaRegenBonus = 0.03,
            maxHpBonus = 40.0,
            maxStaminaBonus = 20.0,
            description = "Tâm pháp hít thở cơ bản giúp tụ khí huyết và đột phá lên Minh Kình."
        ),
        MartialArtDef(
            id = "cp_xich_huyet_tam_phap",
            name = "Xích Huyết Dưỡng Nguyên Pháp",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 3_200L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 6.2,
            statBonus = StatBlock(thePhach = 7),
            hpRegenBonus = 0.03,
            maxHpBonus = 60.0,
            maxStaminaBonus = 20.0,
            description = "Luyện hóa khí huyết tuần hoàn tứ chi, trợ lực tiến nhập Minh Kình."
        ),
        MartialArtDef(
            id = "vk_thai_to_quyen",
            name = "Thái Tổ Trường Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 3_500L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 3.2,
            statBonus = StatBlock(lucDao = 5),
            maxHpBonus = 30.0,
            maxStaminaBonus = 15.0,
            description = "Quyền pháp cương mãnh lưu truyền rộng rãi, tăng mạnh Lực Đạo và nén huyết."
        ),
        MartialArtDef(
            id = "vk_thanh_phong_cuoc",
            name = "Thanh Phong Liên Hoàn Cước",
            type = MartialType.VO_KY,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 4_100L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 3.5,
            statBonus = StatBlock(thanPhap = 6),
            staminaRegenBonus = 0.02,
            maxHpBonus = 25.0,
            maxStaminaBonus = 25.0,
            description = "Cước pháp linh hoạt nhanh nhẹn, chuyên cường hóa Thân Pháp."
        ),
        // Tam Phẩm (1 dòng chỉ số)
        MartialArtDef(
            id = "cp_cuong_thach_cong",
            name = "Cương Thạch Luyện Kình Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 6_500L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 7.4,
            statBonus = StatBlock(thePhach = 9),
            hpRegenBonus = 0.04,
            maxHpBonus = 90.0,
            maxStaminaBonus = 30.0,
            description = "Công pháp Tam Phẩm chuyên rèn Thể Phách đả thông Minh Kình."
        ),
        MartialArtDef(
            id = "cp_bach_luyen_kinh",
            name = "Bách Luyện Minh Kình Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 8_200L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 8.4,
            statBonus = StatBlock(canCo = 11),
            hpRegenBonus = 0.04,
            staminaRegenBonus = 0.04,
            maxHpBonus = 110.0,
            maxStaminaBonus = 40.0,
            description = "Tôi luyện Căn Cơ và nội tức, tụ Nội Kình nhanh chóng."
        ),
        MartialArtDef(
            id = "vk_toai_thach_chuong",
            name = "Toái Thạch Chưởng",
            type = MartialType.VO_KY,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 7_500L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 4.2,
            statBonus = StatBlock(lucDao = 8),
            maxHpBonus = 50.0,
            maxStaminaBonus = 25.0,
            description = "Chưởng lực phá đá nứt bia, phát huy cực đại Lực Đạo ở Minh Kình."
        ),
        MartialArtDef(
            id = "vk_ho_hinh_quyen",
            name = "Mãnh Hổ Phá Sơn Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 9_500L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 4.8,
            statBonus = StatBlock(lucDao = 10),
            maxHpBonus = 65.0,
            maxStaminaBonus = 30.0,
            description = "Quyền thế như hổ xuống núi, chấn động kình lực ngoại da."
        ),
        // Tứ Phẩm (2 dòng chỉ số)
        MartialArtDef(
            id = "cp_huyen_ngoc_cong",
            name = "Huyền Ngọc Dưỡng Khí Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 15_000L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 10.0,
            statBonus = StatBlock(canCo = 6, ngoTinh = 4),
            hpRegenBonus = 0.06,
            staminaRegenBonus = 0.06,
            maxHpBonus = 160.0,
            maxStaminaBonus = 50.0,
            description = "Công pháp dẫn khí thanh minh, tăng mạnh Căn Cơ & Ngộ Tính tới Ám Kình."
        ),
        MartialArtDef(
            id = "cp_liet_hoa_hoang_kinh",
            name = "Liệt Hỏa Phần Kình Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 26_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 12.2,
            statBonus = StatBlock(lucDao = 10, canCo = 8),
            staminaRegenBonus = 0.08,
            maxHpBonus = 180.0,
            maxStaminaBonus = 55.0,
            description = "Tâm pháp thuần dương rực cháy, thúc đẩy Nội Kình vận chuyển mãnh liệt."
        ),
        MartialArtDef(
            id = "cp_hoang_sa_am_kinh",
            name = "Hoàng Sa Ám Kình Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 32_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 13.5,
            statBonus = StatBlock(thePhach = 11, canCo = 12),
            hpRegenBonus = 0.09,
            staminaRegenBonus = 0.09,
            maxHpBonus = 240.0,
            maxStaminaBonus = 60.0,
            description = "Tâm pháp Tứ Phẩm chuyên luyện Nội Kình ẩn tàng tới Ám Kình Viên Mãn."
        ),
        MartialArtDef(
            id = "vk_thanh_van_kiem",
            name = "Thanh Vân Tam Kiếm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 18_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 5.8,
            statBonus = StatBlock(thanPhap = 8, ngoTinh = 6),
            maxHpBonus = 90.0,
            maxStaminaBonus = 40.0,
            description = "Ba thức kiếm nhanh như mây trôi, mài giũa Thân Pháp và Ngộ Tính."
        ),
        MartialArtDef(
            id = "vk_thiet_bo_sam",
            name = "Thiết Bố Sam",
            type = MartialType.VO_KY,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 22_000L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 4.6,
            statBonus = StatBlock(thePhach = 9, canCo = 4),
            hpRegenBonus = 0.08,
            maxHpBonus = 200.0,
            maxStaminaBonus = 35.0,
            description = "Hoành luyện ngoại công hộ thể, cường hóa Thể Phách & Căn Cơ."
        ),
        MartialArtDef(
            id = "vk_toai_phong_kiem",
            name = "Toái Phong Đoạt Mệnh Kiếm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 34_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 7.4,
            statBonus = StatBlock(lucDao = 11, thanPhap = 11),
            maxHpBonus = 120.0,
            maxStaminaBonus = 50.0,
            description = "Kiếm ảnh phân tách kình phong, phát huy Lực Đạo & Thân Pháp ở Ám Kình."
        ),
        // Ngũ Phẩm (2 dòng chỉ số)
        MartialArtDef(
            id = "cp_bich_hai_trieu_sinh",
            name = "Bích Hải Triều Sinh Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 65_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 19.0,
            statBonus = StatBlock(canCo = 14, ngoTinh = 10),
            hpRegenBonus = 0.14,
            staminaRegenBonus = 0.16,
            maxHpBonus = 320.0,
            maxStaminaBonus = 75.0,
            description = "Nội kình cuồn cuộn như sóng biển, khai mở Căn Cơ & Ngộ Tính tới Tông Sư."
        ),
        MartialArtDef(
            id = "cp_tu_ha_huyen_cong",
            name = "Tử Hà Huyền Chân Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 88_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 23.0,
            statBonus = StatBlock(thePhach = 16, canCo = 19),
            hpRegenBonus = 0.18,
            staminaRegenBonus = 0.18,
            maxHpBonus = 400.0,
            maxStaminaBonus = 85.0,
            description = "Hấp thu tử khí bình minh, luyện Nội Kình chuyển hóa Hóa Kình Tông Sư."
        ),
        MartialArtDef(
            id = "cp_van_kiem_quy_tong",
            name = "Vạn Kiếm Quy Tông Tâm Pháp",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 125_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 27.5,
            statBonus = StatBlock(canCo = 28, ngoTinh = 24),
            hpRegenBonus = 0.20,
            staminaRegenBonus = 0.22,
            maxHpBonus = 480.0,
            maxStaminaBonus = 95.0,
            description = "Tâm pháp Ngũ Phẩm ngưng luyện Hóa Kình sắc bén qua thần thức."
        ),
        MartialArtDef(
            id = "vk_du_van_bo",
            name = "Du Vân Đạp Tuyết Bộ",
            type = MartialType.VO_KY,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 58_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 9.5,
            statBonus = StatBlock(thanPhap = 16, ngoTinh = 7),
            staminaRegenBonus = 0.12,
            maxHpBonus = 180.0,
            maxStaminaBonus = 70.0,
            description = "Thân pháp khinh công thượng thừa, cường hóa Thân Pháp & Ngộ Tính."
        ),
        MartialArtDef(
            id = "vk_huyen_am_chi",
            name = "Huyền Âm Thấu Cốt Chỉ",
            type = MartialType.VO_KY,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 92_000L,
            minRealm = MajorRealm.AM_KINH,
            baseCycleYield = 12.0,
            statBonus = StatBlock(lucDao = 18, ngoTinh = 16),
            maxHpBonus = 220.0,
            maxStaminaBonus = 60.0,
            description = "Chỉ kình âm nhu xuyên giáp, trợ lực ngưng tụ Hóa Kình Tông Sư."
        ),
        MartialArtDef(
            id = "vk_huyen_thiet_thuong",
            name = "Huyền Thiết Bát Quái Thương",
            type = MartialType.VO_KY,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 115_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 14.5,
            statBonus = StatBlock(lucDao = 24, thePhach = 18),
            hpRegenBonus = 0.10,
            maxHpBonus = 300.0,
            maxStaminaBonus = 65.0,
            description = "Thương pháp xoay chuyển bát phương, kết hợp Lực Đạo & Thể Phách."
        ),
        // Lục Phẩm (2 dòng chỉ số)
        MartialArtDef(
            id = "cp_thai_cuc_hoa_kinh",
            name = "Thái Cực Hóa Kình Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 260_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 38.0,
            statBonus = StatBlock(canCo = 42, ngoTinh = 38),
            hpRegenBonus = 0.30,
            staminaRegenBonus = 0.30,
            maxHpBonus = 700.0,
            maxStaminaBonus = 115.0,
            description = "Chuyển cương thành nhu, khai thông Căn Cơ & Ngộ Tính tới Đại Tông Sư."
        ),
        MartialArtDef(
            id = "cp_dia_sat_chan_kinh",
            name = "Địa Sát Hỗn Nguyên Công",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 420_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 48.0,
            statBonus = StatBlock(thePhach = 50, canCo = 42),
            hpRegenBonus = 0.40,
            staminaRegenBonus = 0.35,
            maxHpBonus = 900.0,
            maxStaminaBonus = 130.0,
            description = "Dẫn địa mạch linh khí nhập thể, đặt nền móng Thể Phách cho Đại Tông Sư."
        ),
        MartialArtDef(
            id = "vk_pha_khong_chuong",
            name = "Phá Không Thập Bát Chưởng",
            type = MartialType.VO_KY,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 220_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 18.0,
            statBonus = StatBlock(lucDao = 38, thePhach = 18),
            maxHpBonus = 450.0,
            maxStaminaBonus = 85.0,
            description = "Chưởng phong chấn nát không trung, dồn Lực Đạo & Thể Phách."
        ),
        MartialArtDef(
            id = "vk_thap_phuong_tram",
            name = "Thập Phương Phá Quân Trảm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 380_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 24.0,
            statBonus = StatBlock(lucDao = 44, thanPhap = 32),
            maxHpBonus = 520.0,
            maxStaminaBonus = 95.0,
            description = "Đao khí hoành tảo thiên quân, sắc bén về Lực Đạo & Thân Pháp."
        ),
        // Thất Phẩm (3 dòng chỉ số)
        MartialArtDef(
            id = "cp_thien_canh_dia_sat",
            name = "Thiên Cương Địa Sát Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 580_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 56.0,
            statBonus = StatBlock(lucDao = 45, thePhach = 48, canCo = 38),
            hpRegenBonus = 0.46,
            staminaRegenBonus = 0.42,
            maxHpBonus = 1_400.0,
            maxStaminaBonus = 155.0,
            description = "Hợp nhất thiên cương địa sát, đẩy Lực Đạo, Thể Phách & Căn Cơ lên đỉnh Hậu Thiên."
        ),
        MartialArtDef(
            id = "vk_dia_long_chuan_quyen",
            name = "Địa Long Phiên Thiên Quyền",
            type = MartialType.VO_KY,
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 490_000L,
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 30.0,
            statBonus = StatBlock(lucDao = 36, thePhach = 32, thanPhap = 24),
            hpRegenBonus = 0.25,
            maxHpBonus = 950.0,
            maxStaminaBonus = 120.0,
            description = "Quyền kình chấn động sơn xuyên, chuyên dùng ở cảnh giới Hậu Thiên."
        ),
        // Bát Phẩm (3 dòng chỉ số)
        MartialArtDef(
            id = "cp_thai_co_hon_don",
            name = "Thái Cổ Hỗn Độn Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 920_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 68.0,
            statBonus = StatBlock(canCo = 64, ngoTinh = 58, thePhach = 48),
            hpRegenBonus = 0.62,
            staminaRegenBonus = 0.62,
            maxHpBonus = 2_200.0,
            maxStaminaBonus = 190.0,
            description = "Thần công thượng cổ Bát Phẩm khai mở Căn Cơ, Ngộ Tính & Thể Phách tới Hậu Thiên."
        ),
        MartialArtDef(
            id = "vk_thien_ngoai_phi_tien",
            name = "Thiên Ngoại Thanh Ngọc Kiếm",
            type = MartialType.VO_KY,
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 950_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            baseCycleYield = 40.0,
            statBonus = StatBlock(thanPhap = 58, ngoTinh = 44, lucDao = 38),
            maxHpBonus = 1_500.0,
            maxStaminaBonus = 150.0,
            description = "Nhất kiếm xé mây xanh, chuyên luyện Thân Pháp, Ngộ Tính & Lực Đạo cực hạn."
        ),
        // Cửu Phẩm (3 dòng chỉ số)
        MartialArtDef(
            id = "cp_cuu_tieu_thap_tuyet",
            name = "Cửu Tiêu Thập Tuyệt Chân Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 1_200_000L, // 1 Vàng 200 Bạc
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 82.0,
            statBonus = StatBlock(canCo = 78, ngoTinh = 72, thePhach = 56),
            hpRegenBonus = 0.75,
            staminaRegenBonus = 0.75,
            maxHpBonus = 3_400.0,
            maxStaminaBonus = 230.0,
            description = "Trấn thế kỳ thư Cửu Phẩm tụ Chân Khí Tiên Thiên, tăng mạnh Căn Cơ, Ngộ Tính & Thể Phách."
        ),
        MartialArtDef(
            id = "cp_van_co_thanh_thanh",
            name = "Vạn Cổ Trường Thanh Đạo Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 1_650_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 98.0,
            statBonus = StatBlock(thePhach = 92, canCo = 82, ngoTinh = 68),
            hpRegenBonus = 0.95,
            staminaRegenBonus = 0.95,
            maxHpBonus = 4_200.0,
            maxStaminaBonus = 260.0,
            description = "Đạo quyết Cửu Phẩm bồi dưỡng Thể Phách trường sinh và Chân Khí vô tận."
        ),
        MartialArtDef(
            id = "vk_cuu_tieu_kiem_quyet",
            name = "Cửu Tiêu Vô Cực Kiếm Pháp",
            type = MartialType.VO_KY,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 1_500_000L,
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 52.0,
            statBonus = StatBlock(lucDao = 66, thanPhap = 60, ngoTinh = 46),
            hpRegenBonus = 0.45,
            maxHpBonus = 2_400.0,
            maxStaminaBonus = 185.0,
            description = "Thập thức kiếm ý vô song bậc Cửu Phẩm, hội tụ Lực Đạo, Thân Pháp & Ngộ Tính."
        ),
        // Thập Tuyệt (4–5 dòng chỉ số)
        MartialArtDef(
            id = "vk_thien_loi_cuu_phap",
            name = "Cửu Tiêu Thần Lôi Chỉ",
            type = MartialType.VO_KY,
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 1_850_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 62.0,
            statBonus = StatBlock(lucDao = 68, thanPhap = 62, thePhach = 44, ngoTinh = 36),
            staminaRegenBonus = 0.55,
            maxHpBonus = 4_800.0,
            maxStaminaBonus = 300.0,
            description = "Dẫn cửu thiên thần lôi tụ nơi đầu ngón tay, tuyệt kỹ Thập Tuyệt đỉnh cao Tiên Thiên.",
            libraryFloor = 10
        ),
        // ==================== BÍ THUẬT (1–10 PHẨM) ====================
        MartialArtDef(
            id = "bt_tuc_tinh_phap",
            name = "Tức Tĩnh Quy Nguyên Bí Thuật",
            type = MartialType.BI_THUAT,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 3_800L,
            minRealm = MajorRealm.PHAM_TRAN,
            baseCycleYield = 2.6,
            statBonus = StatBlock(canCo = 5),
            hpRegenBonus = 0.04,
            staminaRegenBonus = 0.04,
            maxHpBonus = 50.0,
            maxStaminaBonus = 25.0,
            description = "Bí thuật điều tức hộ tâm giúp ổn định nhịp thở và hồi phục gân cốt."
        ),
        MartialArtDef(
            id = "bt_huyen_linh_cam_ngoc",
            name = "Huyền Linh Cảm Ngọc Thuật",
            type = MartialType.BI_THUAT,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 24_000L,
            minRealm = MajorRealm.MINH_KINH,
            baseCycleYield = 6.2,
            statBonus = StatBlock(ngoTinh = 9, canCo = 8),
            staminaRegenBonus = 0.09,
            maxHpBonus = 160.0,
            maxStaminaBonus = 60.0,
            description = "Bí thuật cảm ứng linh mạch giúp gia tăng tốc độ lĩnh ngộ võ học."
        ),
        MartialArtDef(
            id = "bt_cuu_chuyen_thoi_huyet",
            name = "Cửu Chuyển Thôi Huyết Bí Pháp",
            type = MartialType.BI_THUAT,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 145_000L,
            minRealm = MajorRealm.TONG_SU,
            baseCycleYield = 18.0,
            statBonus = StatBlock(thePhach = 24, lucDao = 18),
            hpRegenBonus = 0.25,
            maxHpBonus = 750.0,
            maxStaminaBonus = 110.0,
            description = "Bí thuật kích phát tiềm năng khí huyết, đẩy mạnh thể phách trong chiến đấu."
        ),
        MartialArtDef(
            id = "bt_thai_huyen_an_khieu",
            name = "Thái Huyền Ẩn Khiếu Bí Thuật",
            type = MartialType.BI_THUAT,
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 640_000L,
            minRealm = MajorRealm.HAU_THIEN,
            baseCycleYield = 38.0,
            statBonus = StatBlock(thanPhap = 34, ngoTinh = 32, canCo = 28),
            staminaRegenBonus = 0.45,
            maxHpBonus = 1_900.0,
            maxStaminaBonus = 210.0,
            description = "Bí thuật ẩn tàng khí tức đạt cảnh giới Thân Pháp, Ngộ Tính & Căn Cơ quỷ mị."
        ),
        MartialArtDef(
            id = "bt_thap_tuyet_vo_hinh",
            name = "Thập Tuyệt Vô Hình Đạo Thuật",
            type = MartialType.BI_THUAT,
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 2_200_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 85.0,
            statBonus = StatBlock(lucDao = 38, thanPhap = 44, thePhach = 40, ngoTinh = 52, canCo = 52),
            hpRegenBonus = 0.85,
            staminaRegenBonus = 0.85,
            maxHpBonus = 6_000.0,
            maxStaminaBonus = 340.0,
            description = "Bí thuật tối thượng bậc Thập Tuyệt, dung hợp vạn pháp quy nhất.",
            libraryFloor = 10
        ),
        // ==================== TẦNG 10 CẤM ĐỊA: CÔNG PHÁP TU TIÊN NHẬP ĐẠO ====================
        MartialArtDef(
            id = "cp_tu_tien_luyen_khi",
            name = "Thanh Huyền Dẫn Khí Tiên Quyết",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 8_500_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 145.0,
            statBonus = StatBlock(lucDao = 54, thanPhap = 52, thePhach = 64, ngoTinh = 74, canCo = 78),
            hpRegenBonus = 1.25,
            staminaRegenBonus = 1.25,
            maxHpBonus = 8_000.0,
            maxStaminaBonus = 400.0,
            description = "Tiên kinh tầng 10 Cấm Địa: chuyển hóa Chân Khí Tiên Thiên thành Linh Lực Luyện Khí.",
            libraryFloor = 10,
            isTuTienManual = true,
            requiredSubRealm = SubRealm.TRONG_9
        ),
        MartialArtDef(
            id = "cp_tu_tien_truc_co",
            name = "Cửu Tiêu Trúc Cơ Đạo Kinh",
            type = MartialType.CONG_PHAP,
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 18_000_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 210.0,
            statBonus = StatBlock(lucDao = 66, thanPhap = 64, thePhach = 88, ngoTinh = 76, canCo = 90),
            hpRegenBonus = 1.85,
            staminaRegenBonus = 1.65,
            maxHpBonus = 12_000.0,
            maxStaminaBonus = 500.0,
            description = "Truyền thừa Cấm Địa đúc Đạo Cơ bất hủ, đặt nền móng bước vào Trúc Cơ Tiên Đồ.",
            libraryFloor = 10,
            isTuTienManual = true,
            requiredSubRealm = SubRealm.TRONG_10
        ),
        MartialArtDef(
            id = "bt_tu_tien_linh_hai",
            name = "Thái Hư Tụ Linh Đạo Thuật",
            type = MartialType.BI_THUAT,
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 12_000_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            baseCycleYield = 160.0,
            statBonus = StatBlock(thanPhap = 78, thePhach = 62, ngoTinh = 84, canCo = 80),
            hpRegenBonus = 1.40,
            staminaRegenBonus = 1.55,
            maxHpBonus = 9_500.0,
            maxStaminaBonus = 450.0,
            description = "Bí thuật Tu Tiên sơ cấp dẫn thiên địa linh khí tụ về thức hải.",
            libraryFloor = 10,
            isTuTienManual = true,
            requiredSubRealm = SubRealm.TRONG_9
        )
    )

    // ==================== BỘ VÕ HỌC (SET BONUS) ====================
    val martialSets: List<MartialSetDef> = listOf(
        MartialSetDef(
            id = "set_thanh_phong",
            name = "Bộ Thanh Phong Nhập Môn",
            martialArtIds = listOf("vk_bat_doan_cam", "cp_duong_sinh_quyet", "vk_thai_to_quyen"),
            statBonus = StatBlock(lucDao = 2, thePhach = 2, canCo = 2),
            cultivationSpeedBonusPct = 10.0,
            maxHpBonusPct = 10.0,
            totalStatsBonusPct = 5.0,
            effectSummary = "+5% Tổng 5 chỉ số • +10% Tốc độ vận công • +10% Sinh lực tối đa • +2 SM, TC, TT"
        ),
        MartialSetDef(
            id = "set_tho_nap_co",
            name = "Bộ Tĩnh Tâm Thổ Nạp",
            martialArtIds = listOf("cp_dan_khi_tho_nap", "cp_tinh_tam_quyet", "vk_thiet_quyen_co"),
            statBonus = StatBlock(lucDao = 3, thePhach = 4, canCo = 3),
            hpRegenBonus = 0.05,
            cultivationSpeedBonusPct = 10.0,
            maxStaminaBonusPct = 8.0,
            totalStatsBonusPct = 6.0,
            effectSummary = "+6% Tổng 5 chỉ số • +10% Tốc độ vận công • +8% Thể lực tối đa • Hồi Sinh Lực +0.05/s • +3 SM/TT, +4 TC"
        ),
        MartialSetDef(
            id = "set_khai_son_pham",
            name = "Bộ Cương Thạch Khai Sơn",
            martialArtIds = listOf("cp_xich_huyet_tam_phap", "vk_thanh_phong_cuoc", "cp_cuong_thach_cong", "vk_toai_thach_chuong"),
            statBonus = StatBlock(lucDao = 6, thePhach = 6, thanPhap = 4),
            hpRegenBonus = 0.08,
            cultivationSpeedBonusPct = 12.0,
            maxHpBonusPct = 10.0,
            totalStatsBonusPct = 8.0,
            effectSummary = "+8% Tổng 5 chỉ số • +12% Tốc độ vận công • +10% Sinh lực tối đa • Hồi Sinh Lực +0.08/s • +6 SM & TC, +4 TP"
        ),
        MartialSetDef(
            id = "set_thanh_van",
            name = "Bộ Thanh Vân Hoàng Ngọc",
            martialArtIds = listOf("cp_huyen_ngoc_cong", "vk_thiet_bo_sam", "vk_thanh_van_kiem", "cp_hoang_sa_am_kinh"),
            statBonus = StatBlock(thePhach = 6, canCo = 5, ngoTinh = 5),
            staminaRegenBonus = 0.12,
            cultivationSpeedBonusPct = 14.0,
            maxStaminaBonusPct = 12.0,
            totalStatsBonusPct = 11.0,
            effectSummary = "+11% Tổng 5 chỉ số • +14% Tốc độ vận công • +12% Thể lực tối đa • Hồi Thể Lực +0.12/s • +6 TC, +5 TT & NT"
        ),
        MartialSetDef(
            id = "set_liet_hoa_hoang",
            name = "Bộ Liệt Hỏa Toái Phong",
            martialArtIds = listOf("cp_bach_luyen_kinh", "vk_ho_hinh_quyen", "cp_liet_hoa_hoang_kinh", "vk_toai_phong_kiem"),
            statBonus = StatBlock(lucDao = 10, thePhach = 8, thanPhap = 8),
            hpRegenBonus = 0.12,
            cultivationSpeedBonusPct = 15.0,
            maxHpBonusPct = 14.0,
            totalStatsBonusPct = 14.0,
            effectSummary = "+14% Tổng 5 chỉ số • +15% Tốc độ vận công • +14% Sinh lực tối đa • Hồi Sinh Lực +0.12/s • +10 SM, +8 TC & TP"
        ),
        MartialSetDef(
            id = "set_bich_hai",
            name = "Bộ Bích Hải Du Vân",
            martialArtIds = listOf("cp_bich_hai_trieu_sinh", "vk_du_van_bo", "vk_huyen_am_chi"),
            statBonus = StatBlock(thanPhap = 10, canCo = 10, ngoTinh = 8),
            hpRegenBonus = 0.15,
            cultivationSpeedBonusPct = 16.0,
            maxHpBonusPct = 15.0,
            totalStatsBonusPct = 17.0,
            effectSummary = "+17% Tổng 5 chỉ số • +16% Tốc độ vận công • +15% Sinh lực tối đa • Hồi Sinh Lực +0.15/s • +10 TP & TT, +8 NT"
        ),
        MartialSetDef(
            id = "set_tu_ha_huyen",
            name = "Bộ Tử Hà Vạn Kiếm",
            martialArtIds = listOf("cp_tu_ha_huyen_cong", "cp_van_kiem_quy_tong", "vk_huyen_thiet_thuong"),
            statBonus = StatBlock(lucDao = 14, thePhach = 14, canCo = 16, ngoTinh = 12),
            hpRegenBonus = 0.22,
            staminaRegenBonus = 0.22,
            cultivationSpeedBonusPct = 18.0,
            maxStaminaBonusPct = 16.0,
            totalStatsBonusPct = 21.0,
            effectSummary = "+21% Tổng 5 chỉ số • +18% Tốc độ vận công • +16% Thể lực tối đa • Hồi Sinh/Thể Lực +0.22/s • +14 SM/TC, +16 TT"
        ),
        MartialSetDef(
            id = "set_thai_cuc",
            name = "Bộ Thái Cực Địa Sát",
            martialArtIds = listOf("cp_thai_cuc_hoa_kinh", "vk_pha_khong_chuong", "cp_dia_sat_chan_kinh", "vk_thap_phuong_tram"),
            statBonus = StatBlock(lucDao = 18, thePhach = 18, ngoTinh = 14),
            hpRegenBonus = 0.30,
            staminaRegenBonus = 0.30,
            cultivationSpeedBonusPct = 20.0,
            maxHpBonusPct = 20.0,
            totalStatsBonusPct = 25.0,
            effectSummary = "+25% Tổng 5 chỉ số • +20% Tốc độ vận công • +20% Sinh lực tối đa • Hồi Sinh/Thể Lực +0.30/s • +18 SM & TC, +14 NT"
        ),
        MartialSetDef(
            id = "set_thien_cuong_long",
            name = "Bộ Thiên Cương Địa Long",
            martialArtIds = listOf("cp_thien_canh_dia_sat", "vk_dia_long_chuan_quyen", "cp_thai_co_hon_don"),
            statBonus = StatBlock(lucDao = 26, thePhach = 26, canCo = 26, ngoTinh = 22),
            hpRegenBonus = 0.45,
            staminaRegenBonus = 0.45,
            cultivationSpeedBonusPct = 24.0,
            maxHpBonusPct = 22.0,
            totalStatsBonusPct = 30.0,
            effectSummary = "+30% Tổng 5 chỉ số • +24% Tốc độ vận công • +22% Sinh lực tối đa • Hồi Sinh/Thể Lực +0.45/s • +26 SM/TC/TT"
        ),
        MartialSetDef(
            id = "set_cuu_tieu",
            name = "Bộ Cửu Tiêu Thập Tuyệt",
            martialArtIds = listOf("cp_cuu_tieu_thap_tuyet", "cp_van_co_thanh_thanh", "vk_thien_ngoai_phi_tien", "vk_cuu_tieu_kiem_quyet", "vk_thien_loi_cuu_phap"),
            statBonus = StatBlock(lucDao = 36, thePhach = 36, thanPhap = 36, canCo = 36, ngoTinh = 36),
            hpRegenBonus = 0.70,
            staminaRegenBonus = 0.70,
            cultivationSpeedBonusPct = 30.0,
            maxHpBonusPct = 28.0,
            maxStaminaBonusPct = 24.0,
            totalStatsBonusPct = 35.0,
            effectSummary = "+35% Tổng 5 chỉ số • +30% Tốc độ vận công • +28% Sinh lực • +24% Thể lực • +36 Ngũ Đại Căn Cốt"
        )
    )

    // ==================== ĐAN DƯỢC & THUỐC (ĐỦ MỌI CẤP CẢNH GIỚI) ====================
    val consumables: List<ConsumableDef> = listOf(
        // Hồi phục Sinh Lực / Thể Lực các bậc
        ConsumableDef(
            id = "pill_kim_sang",
            name = "Kim Sang Dược",
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 320L,
            hpRestore = 55.0,
            description = "Linh tán trị thương cổ phương, hồi nhanh 55 Sinh Lực.",
            minRealm = MajorRealm.PHAM_TRAN
        ),
        ConsumableDef(
            id = "pill_hoi_luc",
            name = "Hồi Lực Hoàn",
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 380L,
            staminaRestore = 60.0,
            description = "Bổ sung 60 Thể Lực để tiếp tục rèn luyện hoặc hành tẩu.",
            minRealm = MajorRealm.PHAM_TRAN
        ),
        ConsumableDef(
            id = "pill_tieu_hoan_dan",
            name = "Tiểu Hoàn Đan",
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 2_100L,
            hpRestore = 240.0,
            staminaRestore = 140.0,
            description = "Linh đan trị nội thương, hồi +240 Sinh Lực và +140 Thể Lực.",
            minRealm = MajorRealm.MINH_KINH
        ),
        ConsumableDef(
            id = "pill_dai_hoan_dan",
            name = "Đại Hoàn Đan",
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 12_500L,
            hpRestore = 850.0,
            staminaRestore = 320.0,
            description = "Danh dược giang hồ hồi +850 Sinh Lực và +320 Thể Lực tức thời.",
            minRealm = MajorRealm.TONG_SU
        ),
        ConsumableDef(
            id = "pill_sinh_sinh_tao_hoa",
            name = "Sinh Sinh Tạo Hóa Đan",
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 68_000L,
            hpRestore = 2_800.0,
            staminaRestore = 800.0,
            description = "Kỳ đan dưỡng nguyên khí, hồi +2800 Sinh Lực và +800 Thể Lực.",
            minRealm = MajorRealm.HAU_THIEN
        ),

        // Đan Khí Huyết & Phá Cảnh (tăng lượng tu vi ít theo GDD v2.0)
        ConsumableDef(
            id = "pill_khi_huyet_so",
            name = "Tráng Cốt Khí Huyết Đan",
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_800L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 12.0,
            description = "Bổ sung nhẹ +12 Khí Huyết (tối đa 999 cho Phàm Trần).",
            minRealm = MajorRealm.PHAM_TRAN
        ),
        ConsumableDef(
            id = "pill_long_huyet",
            name = "Xích Huyết Ngưng Tủy Đan",
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 7_200L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 35.0,
            hpRestore = 60.0,
            description = "Linh đan Nhị Phẩm bổ sung +35 Khí Huyết và hồi 60 Sinh Lực.",
            minRealm = MajorRealm.PHAM_TRAN
        ),
        ConsumableDef(
            id = "pill_pha_minh_dan",
            name = "Trúc Cơ Phá Kình Đan",
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 14_000L,
            targetResource = RealmResourceType.QI_BLOOD,
            resourceGain = 80.0,
            hpRestore = 100.0,
            staminaRestore = 80.0,
            description = "Linh đan Tam Phẩm bổ trợ +80 Khí Huyết và hồi phục kinh mạch.",
            minRealm = MajorRealm.PHAM_TRAN
        ),

        // Đan Nội Kình & Phá Cảnh (Minh Kình -> Ám Kình -> Tông Sư)
        ConsumableDef(
            id = "pill_tu_kinh",
            name = "Tụ Kình Đan",
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 6_500L,
            targetResource = RealmResourceType.INTERNAL_FORCE,
            resourceGain = 10.0,
            description = "Bồi bổ nhẹ +10 Nội Kình cho võ giả Minh Kình và Ám Kình.",
            minRealm = MajorRealm.MINH_KINH
        ),
        ConsumableDef(
            id = "pill_ngung_am_pha_canh",
            name = "Ngưng Ám Phá Cảnh Đan",
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 22_000L,
            targetResource = RealmResourceType.INTERNAL_FORCE,
            resourceGain = 45.0,
            hpRestore = 250.0,
            staminaRestore = 150.0,
            description = "Phá Cảnh Đan hộ tâm (tăng +45 Nội Kình), điều kiện phá hạn Minh Kình Thập Tuyệt.",
            minRealm = MajorRealm.AM_KINH
        ),

        // Đan Hóa Kình & Phá Cảnh (Tông Sư -> Đại Tông Sư -> Hậu Thiên)
        ConsumableDef(
            id = "pill_hoa_kinh",
            name = "Ngọc Lộ Hóa Kình Đan",
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 35_000L,
            targetResource = RealmResourceType.TRANSFORM_FORCE,
            resourceGain = 45.0,
            description = "Ngưng tụ nhẹ +45 Hóa Kình cho Tông Sư và Đại Tông Sư.",
            minRealm = MajorRealm.TONG_SU
        ),
        ConsumableDef(
            id = "pill_tong_su_pha_canh",
            name = "Long Hổ Phá Cảnh Đan",
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 95_000L,
            targetResource = RealmResourceType.TRANSFORM_FORCE,
            resourceGain = 140.0,
            hpRestore = 600.0,
            staminaRestore = 250.0,
            description = "Phá Cảnh Đan hộ tâm (tăng +140 Hóa Kình), điều kiện phá hạn Tông Sư Thập Tuyệt.",
            minRealm = MajorRealm.DAI_TONG_SU
        ),

        // Đan Chân Khí & Phá Cảnh (Hậu Thiên -> Tiên Thiên)
        ConsumableDef(
            id = "pill_chan_khi",
            name = "Cửu Chuyển Chân Khí Đan",
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 160_000L,
            targetResource = RealmResourceType.TRUE_QI,
            resourceGain = 120.0,
            hpRestore = 800.0,
            staminaRestore = 300.0,
            description = "Kỳ đan chứa thiên địa tinh hoa, bồi bổ nhẹ +120 Chân Khí.",
            minRealm = MajorRealm.HAU_THIEN
        ),
        ConsumableDef(
            id = "pill_thai_at_chan_khi",
            name = "Thái Ất Quy Chân Đan",
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 420_000L,
            targetResource = RealmResourceType.TRUE_QI,
            resourceGain = 400.0,
            hpRestore = 2_200.0,
            staminaRestore = 650.0,
            description = "Thần đan Cửu Phẩm bồi bổ +400 Chân Khí, hộ tâm phá hạn Tiên Thiên Thập Tuyệt.",
            minRealm = MajorRealm.TIEN_THIEN
        ),

        // Đan Tăng Vĩnh Viễn Ngũ Đại Căn Cốt & Ngộ Võ Trà
        ConsumableDef(
            id = "pill_tay_tuy",
            name = "Dịch Cân Tẩy Tủy Tán",
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 3_200L,
            statTemperAll = 1.0,
            statTemperCapPct = 1.5,
            description = "Tăng +1.5% statCap vĩnh viễn Ngũ Đại Căn Cốt (không vượt trần cảnh giới hiện tại).",
            minRealm = MajorRealm.PHAM_TRAN
        ),
        ConsumableDef(
            id = "pill_tay_tuy_kim",
            name = "Tẩy Tủy Kim Đan",
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 18_000L,
            statTemperAll = 3.0,
            statTemperCapPct = 3.0,
            boNguyenQiRestore = 30.0,
            hpRestore = 200.0,
            description = "Tẩy tủy phạt mao, tăng +3.0% statCap vĩnh viễn 5 chỉ số; hỗ trợ Bổ Nguyên Tái Tạo (+30 Khí Huyết nén).",
            minRealm = MajorRealm.AM_KINH
        ),
        ConsumableDef(
            id = "pill_thien_dia_tay_tuy",
            name = "Thiên Địa Tạo Hóa Tẩy Tủy Đan",
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 75_000L,
            statTemperAll = 6.0,
            statTemperCapPct = 5.0,
            boNguyenQiRestore = 60.0,
            hpRestore = 600.0,
            staminaRestore = 250.0,
            description = "Linh đan Lục Phẩm tăng +5.0% statCap vĩnh viễn 5 chỉ số; hỗ trợ Bổ Nguyên Tái Tạo (+60 Khí Huyết nén).",
            minRealm = MajorRealm.DAI_TONG_SU
        ),
        ConsumableDef(
            id = "pill_cuu_tieu_can_cot",
            name = "Cửu Tiêu Căn Cốt Thần Đan",
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 240_000L,
            statTemperAll = 12.0,
            statTemperCapPct = 8.0,
            boNguyenQiRestore = 120.0,
            hpRestore = 1_500.0,
            staminaRestore = 500.0,
            description = "Thần đan Tiên Thiên tăng +8.0% statCap vĩnh viễn 5 chỉ số; hỗ trợ Bổ Nguyên Tái Tạo (+120 Khí Huyết nén).",
            minRealm = MajorRealm.HAU_THIEN
        ),
        ConsumableDef(
            id = "pill_ngo_dao",
            name = "Thanh Tâm Ngộ Võ Trà",
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 9_000L,
            masteryXpBoost = 1_000.0,
            staminaRestore = 40.0,
            description = "Tăng +1.000 EXP thuần thục cho bí tịch đang treo trên Đài Tự Động.",
            minRealm = MajorRealm.MINH_KINH
        ),
        ConsumableDef(
            id = "pill_hon_nguyen_ngo_dao",
            name = "Hỗn Nguyên Ngộ Đạo Đan",
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 85_000L,
            masteryXpBoost = 5_000_000.0,
            staminaRestore = 200.0,
            description = "Tăng +5.000.000 EXP thuần thục cho bí tịch đang treo trên Đài Tự Động.",
            minRealm = MajorRealm.TONG_SU
        ),

        // Thịt Thú Quý (Bổng Lộc Võ Quán Cấp 7–9 & Cửa Hàng cao cấp)
        ConsumableDef(
            id = "meat_ho_cot",
            name = "Thịt Hổ Cốt Quý",
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 9_500L,
            resourceGain = 48.0,
            hpRestore = 320.0,
            staminaRestore = 180.0,
            description = "Thịt linh thú núi cao, bồi bổ Khí Huyết/Kình Lực tùy cảnh giới cùng Sinh & Thể Lực.",
            minRealm = MajorRealm.PHAM_TRAN,
            isPreciousMeat = true
        ),
        ConsumableDef(
            id = "meat_huyen_giao",
            name = "Thịt Huyền Giao Long",
            rarity = ItemRarity.TU_PHAM,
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
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 140_000L,
            resourceGain = 420.0,
            hpRestore = 2_600.0,
            staminaRestore = 820.0,
            description = "Thần thú trân vị trong bổng lộc Phó Quán Chủ, đại bổ nguyên khí và Chân Khí.",
            minRealm = MajorRealm.TONG_SU,
            isPreciousMeat = true
        )
    )

    // ==================== PHÔI & KHOÁNG THẠCH RÈN LUYỆN (THẦN BINH PHỐ) ====================
    val equipmentMaterials: List<EquipmentMaterialDef> = listOf(
        // Khoáng Thạch (Cường Hóa & Dung Hợp)
        EquipmentMaterialDef(
            id = "mat_khoang_tho",
            name = "Huyền Thiết Khoáng Thô",
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 400L,
            minRealm = MajorRealm.PHAM_TRAN,
            minTier = 1,
            maxTier = 3,
            isBlank = false,
            description = "Khoáng thạch sơ cấp dùng cường hóa và dung hợp trang bị Phẩm 1–3."
        ),
        EquipmentMaterialDef(
            id = "mat_tinh_thiet_khoang",
            name = "Bách Luyện Tinh Thiết Khoáng",
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 3_500L,
            minRealm = MajorRealm.AM_KINH,
            minTier = 4,
            maxTier = 6,
            isBlank = false,
            description = "Tinh thiết rèn trăm lần, dùng cường hóa và dung hợp trang bị Phẩm 4–6."
        ),
        EquipmentMaterialDef(
            id = "mat_tu_kim_khoang",
            name = "Tử Kim Linh Khoáng",
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 28_000L,
            minRealm = MajorRealm.HAU_THIEN,
            minTier = 7,
            maxTier = 9,
            isBlank = false,
            description = "Linh khoáng tử kim kết tinh địa mạch, dùng cho trang bị Phẩm 7–9."
        ),
        EquipmentMaterialDef(
            id = "mat_thap_tuyet_than_thach",
            name = "Thập Tuyệt Thần Thạch",
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 180_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            minTier = 10,
            maxTier = 10,
            isBlank = false,
            description = "Thần thạch chí tôn dùng đột phá và cường hóa trang bị Thập Tuyệt Phẩm 10."
        ),
        // Phôi Trang Bị (Dung Hợp Thăng Phẩm)
        EquipmentMaterialDef(
            id = "mat_phoi_pham",
            name = "Phàm Thiết Phôi",
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 1_800L,
            minRealm = MajorRealm.PHAM_TRAN,
            minTier = 2,
            maxTier = 4,
            isBlank = true,
            description = "Phôi nền chuẩn để dung hợp thăng phẩm trang bị lên Phẩm 2–4."
        ),
        EquipmentMaterialDef(
            id = "mat_linh_phoi",
            name = "Tông Sư Linh Phôi",
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 16_000L,
            minRealm = MajorRealm.TONG_SU,
            minTier = 5,
            maxTier = 7,
            isBlank = true,
            description = "Linh phôi khắc trận văn dùng dung hợp trang bị lên Phẩm 5–7."
        ),
        EquipmentMaterialDef(
            id = "mat_tien_phoi",
            name = "Hậu Thiên Tiên Phôi",
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 95_000L,
            minRealm = MajorRealm.HAU_THIEN,
            minTier = 8,
            maxTier = 9,
            isBlank = true,
            description = "Tiên phôi ngưng tụ chân khí dùng dung hợp trang bị lên Phẩm 8–9."
        ),
        EquipmentMaterialDef(
            id = "mat_thap_tuyet_phoi",
            name = "Thập Tuyệt Nguyên Phôi",
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 450_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            minTier = 10,
            maxTier = 10,
            isBlank = true,
            description = "Nguyên phôi Cửu Tiêu dùng dung hợp thăng phẩm tối thượng lên Phẩm 10 Thập Tuyệt."
        )
    )

    // ==================== BỘ TRANG BỊ VÕ LÂM (BỘ MẶC ĐỊNH + CÁC BỘ THẦN BINH PHỐ) ====================
    val equipmentSets: List<EquipmentSetDef> = listOf(
        EquipmentSetDef(
            id = "eq_set_default",
            name = "Bộ Mặc Định (Tiến Hóa 1–10 Phẩm)",
            style = EquipmentSetStyle.DEFAULT,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(lucDao = 1, thePhach = 1),
                    description = "+1 Lực Đạo, +1 Thể Phách"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 25.0,
                    hpRegenBonus = 0.03,
                    description = "+25 Sinh Lực tối đa, +0.03/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 2, thePhach = 2, thanPhap = 2, canCo = 2, ngoTinh = 2),
                    maxStaminaBonus = 20.0,
                    staminaRegenBonus = 0.04,
                    description = "+2 Ngũ Đại Căn Cốt, +20 Thể Lực, +0.04/s Hồi Thể Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 3, thePhach = 3, thanPhap = 3, canCo = 3, ngoTinh = 3),
                    maxHpBonus = 40.0,
                    hpRegenBonus = 0.05,
                    staminaRegenBonus = 0.05,
                    description = "Đủ 7 món: +3 Ngũ Đại Căn Cốt, +40 Sinh Lực, +0.05/s Hồi Sinh/Thể Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_thanh_phong",
            name = "Bộ Thanh Phong (Nhất Phẩm)",
            style = EquipmentSetStyle.TU_LUYEN,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(lucDao = 2, thePhach = 2),
                    description = "+2 Lực Đạo, +2 Thể Phách"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 35.0,
                    hpRegenBonus = 0.04,
                    description = "+35 Sinh Lực tối đa, +0.04/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 4, thePhach = 4, thanPhap = 4, canCo = 4, ngoTinh = 4),
                    maxStaminaBonus = 25.0,
                    staminaRegenBonus = 0.05,
                    description = "+4 Ngũ Đại Căn Cốt, +25 Thể Lực, +0.05/s Hồi Thể Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 3, thePhach = 3, thanPhap = 3, canCo = 3, ngoTinh = 3),
                    maxHpBonus = 30.0,
                    hpRegenBonus = 0.04,
                    description = "Đủ 7 món: +3 Ngũ Đại Căn Cốt, +30 Sinh Lực, +0.04/s Hồi Sinh Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_han_thiet",
            name = "Bộ Hàn Thiết (Nhị Phẩm)",
            style = EquipmentSetStyle.CUONG_MANH,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(lucDao = 6, thanPhap = 6),
                    description = "+6 Lực Đạo, +6 Thân Pháp"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 140.0,
                    hpRegenBonus = 0.12,
                    description = "+140 Sinh Lực tối đa, +0.12/s Hồi Sinh Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 10, thePhach = 10, thanPhap = 10, canCo = 10, ngoTinh = 10),
                    maxStaminaBonus = 80.0,
                    staminaRegenBonus = 0.15,
                    description = "+10 Ngũ Đại Căn Cốt, +80 Thể Lực, +0.15/s Hồi Thể Lực"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 8, thePhach = 8, thanPhap = 8, canCo = 8, ngoTinh = 8),
                    maxHpBonus = 120.0,
                    hpRegenBonus = 0.10,
                    description = "Đủ 7 món: +8 Ngũ Đại Căn Cốt, +120 Sinh Lực, +0.10/s Hồi Sinh Lực"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_liet_hoa",
            name = "Bộ Liệt Hỏa (Tam Phẩm)",
            style = EquipmentSetStyle.CUONG_MANH,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(lucDao = 9, thePhach = 9),
                    statCapBonusPct = 0.5,
                    description = "+9 Lực Đạo, +9 Thể Phách, +0.5% statCap 5 chỉ số"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 200.0,
                    hpRegenBonus = 0.16,
                    statCapBonusPct = 0.5,
                    description = "+200 Sinh Lực tối đa, +0.16/s Hồi Sinh Lực, +0.5% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 13, thePhach = 13, thanPhap = 13, canCo = 13, ngoTinh = 13),
                    maxStaminaBonus = 110.0,
                    staminaRegenBonus = 0.20,
                    statCapBonusPct = 1.0,
                    description = "+13 Ngũ Đại Căn Cốt, +110 Thể Lực, +0.20/s Hồi TL, +1.0% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 10, thePhach = 10, thanPhap = 10, canCo = 10, ngoTinh = 10),
                    maxHpBonus = 180.0,
                    hpRegenBonus = 0.14,
                    statCapBonusPct = 1.0,
                    description = "Đủ 7 món: +10 Ngũ Đại Căn Cốt, +180 Sinh Lực, +0.14/s Hồi SL, +1.0% statCap"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_huyen_am",
            name = "Bộ Huyền Âm (Tứ Phẩm)",
            style = EquipmentSetStyle.THAN_PHAP,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(thanPhap = 10, canCo = 10),
                    statCapBonusPct = 0.8,
                    description = "+10 Thân Pháp, +10 Căn Cơ, +0.8% statCap 5 chỉ số"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 260.0,
                    hpRegenBonus = 0.22,
                    statCapBonusPct = 0.8,
                    description = "+260 Sinh Lực tối đa, +0.22/s Hồi Sinh Lực, +0.8% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 16, thePhach = 16, thanPhap = 16, canCo = 16, ngoTinh = 16),
                    maxStaminaBonus = 140.0,
                    staminaRegenBonus = 0.26,
                    statCapBonusPct = 1.2,
                    description = "+16 Ngũ Đại Căn Cốt, +140 Thể Lực, +0.26/s Hồi TL, +1.2% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 12, thePhach = 12, thanPhap = 12, canCo = 12, ngoTinh = 12),
                    maxHpBonus = 220.0,
                    hpRegenBonus = 0.18,
                    statCapBonusPct = 1.2,
                    description = "Đủ 7 món: +12 Ngũ Đại Căn Cốt, +220 Sinh Lực, +0.18/s Hồi SL, +1.2% statCap"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_cuu_tieu",
            name = "Bộ Lưu Vân (Ngũ Phẩm)",
            style = EquipmentSetStyle.TU_LUYEN,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(canCo = 15, ngoTinh = 15),
                    statCapBonusPct = 1.0,
                    description = "+15 Căn Cơ, +15 Ngộ Tính, +1.0% statCap 5 chỉ số"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 450.0,
                    hpRegenBonus = 0.35,
                    statCapBonusPct = 1.0,
                    description = "+450 Sinh Lực tối đa, +0.35/s Hồi Sinh Lực, +1.0% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 22, thePhach = 22, thanPhap = 22, canCo = 22, ngoTinh = 22),
                    maxStaminaBonus = 200.0,
                    staminaRegenBonus = 0.40,
                    statCapBonusPct = 1.5,
                    description = "+22 Ngũ Đại Căn Cốt, +200 Thể Lực, +0.40/s Hồi TL, +1.5% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 16, thePhach = 16, thanPhap = 16, canCo = 16, ngoTinh = 16),
                    maxHpBonus = 360.0,
                    staminaRegenBonus = 0.25,
                    statCapBonusPct = 2.0,
                    description = "Đủ 7 món: +16 Ngũ Đại Căn Cốt, +360 Sinh Lực, +0.25/s Hồi TL, +2.0% statCap"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_long_tuyen",
            name = "Bộ Long Tuyền (Lục Phẩm)",
            style = EquipmentSetStyle.CUONG_MANH,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(lucDao = 20, thePhach = 20),
                    statCapBonusPct = 1.2,
                    description = "+20 Lực Đạo, +20 Thể Phách, +1.2% statCap 5 chỉ số"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 680.0,
                    hpRegenBonus = 0.48,
                    statCapBonusPct = 1.3,
                    description = "+680 Sinh Lực tối đa, +0.48/s Hồi Sinh Lực, +1.3% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 28, thePhach = 28, thanPhap = 28, canCo = 28, ngoTinh = 28),
                    maxStaminaBonus = 280.0,
                    staminaRegenBonus = 0.52,
                    statCapBonusPct = 2.0,
                    description = "+28 Ngũ Đại Căn Cốt, +280 Thể Lực, +0.52/s Hồi TL, +2.0% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 22, thePhach = 22, thanPhap = 22, canCo = 22, ngoTinh = 22),
                    maxHpBonus = 520.0,
                    hpRegenBonus = 0.35,
                    statCapBonusPct = 2.5,
                    description = "Đủ 7 món: +22 Ngũ Đại Căn Cốt, +520 Sinh Lực, +0.35/s Hồi SL, +2.5% statCap"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_thai_hu",
            name = "Bộ Thái Hư (Thất–Bát Phẩm)",
            style = EquipmentSetStyle.THAN_PHAP,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(canCo = 26, ngoTinh = 26),
                    statCapBonusPct = 1.5,
                    description = "+26 Căn Cơ, +26 Ngộ Tính, +1.5% statCap 5 chỉ số"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 1_050.0,
                    hpRegenBonus = 0.65,
                    statCapBonusPct = 2.0,
                    description = "+1050 Sinh Lực tối đa, +0.65/s Hồi Sinh Lực, +2.0% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 36, thePhach = 36, thanPhap = 36, canCo = 36, ngoTinh = 36),
                    maxStaminaBonus = 360.0,
                    staminaRegenBonus = 0.68,
                    statCapBonusPct = 2.5,
                    description = "+36 Ngũ Đại Căn Cốt, +360 Thể Lực, +0.68/s Hồi TL, +2.5% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 28, thePhach = 28, thanPhap = 28, canCo = 28, ngoTinh = 28),
                    maxHpBonus = 850.0,
                    hpRegenBonus = 0.45,
                    staminaRegenBonus = 0.45,
                    statCapBonusPct = 3.5,
                    description = "Đủ 7 món: +28 Ngũ Đại Căn Cốt, +850 Sinh Lực, +0.45/s Hồi SL/TL, +3.5% statCap"
                )
            )
        ),
        EquipmentSetDef(
            id = "eq_set_tien_thien",
            name = "Bộ Cửu Tiêu Thần Trang (Cửu–Thập Phẩm)",
            style = EquipmentSetStyle.TU_LUYEN,
            tiers = listOf(
                EquipmentSetTier(
                    requiredCount = 2,
                    statBonus = StatBlock(lucDao = 34, canCo = 34),
                    statCapBonusPct = 2.0,
                    description = "+34 Lực Đạo, +34 Căn Cơ, +2.0% statCap 5 chỉ số"
                ),
                EquipmentSetTier(
                    requiredCount = 4,
                    maxHpBonus = 1_600.0,
                    hpRegenBonus = 0.85,
                    statCapBonusPct = 2.5,
                    description = "+1600 Sinh Lực tối đa, +0.85/s Hồi Sinh Lực, +2.5% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 6,
                    statBonus = StatBlock(lucDao = 48, thePhach = 48, thanPhap = 48, canCo = 48, ngoTinh = 48),
                    maxStaminaBonus = 500.0,
                    staminaRegenBonus = 0.90,
                    statCapBonusPct = 3.0,
                    description = "+48 Ngũ Đại Căn Cốt, +500 Thể Lực, +0.90/s Hồi TL, +3.0% statCap"
                ),
                EquipmentSetTier(
                    requiredCount = 7,
                    statBonus = StatBlock(lucDao = 40, thePhach = 40, thanPhap = 40, canCo = 40, ngoTinh = 40),
                    maxHpBonus = 1_400.0,
                    maxStaminaBonus = 360.0,
                    hpRegenBonus = 0.70,
                    staminaRegenBonus = 0.70,
                    statCapBonusPct = 4.5,
                    description = "Đủ 7 món Thần Trang: +40 Ngũ Đại Căn Cốt, +1400 SL, +360 TL, +4.5% statCap"
                )
            )
        )
    )

    // ==================== TRANG BỊ (7 Ô VÕ LÂM — 1-3★: 1 dòng | 4-6★: 2 dòng | 7-9★: 3 dòng | 10★: 4-5 dòng) ====================
    val equipments: List<EquipmentDef> = listOf(
        // --- 0. Bộ Mặc Định (7 món tiến hóa 1 -> 10 Phẩm, khởi đầu 1 Phẩm = 1 dòng) ---
        EquipmentDef(
            id = "eq_default_vu_khi",
            name = "Thanh Phong Thiết Kiếm",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(lucDao = 2),
            description = "Binh khí bản mệnh nhập môn, có thể dung hợp tiến hóa suốt từ 1 đến 10 Phẩm.",
            setId = "eq_set_default",
            style = EquipmentSetStyle.DEFAULT,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.NGO_TINH),
            isDefaultEvolving = true
        ),
        EquipmentDef(
            id = "eq_default_mu",
            name = "Bố Y Quan Mão",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(ngoTinh = 2),
            maxHpBonus = 12.0,
            description = "Khăn mũ vải thô nhập môn, mở rộng thần thức qua từng lần dung hợp.",
            setId = "eq_set_default",
            style = EquipmentSetStyle.DEFAULT,
            statPriority = listOf(RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO),
            isDefaultEvolving = true
        ),
        EquipmentDef(
            id = "eq_default_ao",
            name = "Bố Y Võ Phục",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(thePhach = 2),
            maxHpBonus = 20.0,
            hpRegenBonus = 0.02,
            description = "Võ phục mặc định nhẹ bền, hộ thân qua vạn kiếp tiến hóa.",
            setId = "eq_set_default",
            style = EquipmentSetStyle.DEFAULT,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH),
            isDefaultEvolving = true
        ),
        EquipmentDef(
            id = "eq_default_quan",
            name = "Bố Y Hạ Y",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(thePhach = 2),
            maxStaminaBonus = 12.0,
            description = "Hạ y mặc định giúp vững tấn pháp và lưu thông kinh mạch.",
            setId = "eq_set_default",
            style = EquipmentSetStyle.DEFAULT,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.NGO_TINH),
            isDefaultEvolving = true
        ),
        EquipmentDef(
            id = "eq_default_giay",
            name = "Thảo Biên Lý",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(thanPhap = 2),
            maxStaminaBonus = 12.0,
            staminaRegenBonus = 0.02,
            description = "Giày cỏ sơ khai, dung hợp dần thành thần hài ngự phong.",
            setId = "eq_set_default",
            style = EquipmentSetStyle.DEFAULT,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.LUC_DAO),
            isDefaultEvolving = true
        ),
        EquipmentDef(
            id = "eq_default_gang_tay",
            name = "Ma Bố Hộ Uyển",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(lucDao = 2),
            staminaRegenBonus = 0.02,
            description = "Hộ uyển vải gai rèn quyền kình, tiến hóa tối thượng tới 10 Phẩm.",
            setId = "eq_set_default",
            style = EquipmentSetStyle.DEFAULT,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.CAN_CO),
            isDefaultEvolving = true
        ),
        EquipmentDef(
            id = "eq_default_phu_kien",
            name = "Thanh Ngọc Tín Vật",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 0L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(canCo = 2),
            hpRegenBonus = 0.01,
            staminaRegenBonus = 0.02,
            description = "Ngọc bội gia truyền theo chân tu sĩ từ Phàm Trần lên Tiên Thiên Thập Tuyệt.",
            setId = "eq_set_default",
            style = EquipmentSetStyle.DEFAULT,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO),
            isDefaultEvolving = true
        ),

        // --- 1. Phàm Trần (Bộ Thanh Phong — 1 Phẩm: 1 dòng chỉ số) ---
        EquipmentDef(
            id = "eq_wp_bamboo",
            name = "Thanh Trúc Kiếm",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_500L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(lucDao = 3),
            description = "Kiếm trúc dẻo dai của đệ tử mới nhập môn.",
            setId = "eq_set_thanh_phong",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_hm_cloth",
            name = "Thanh Phong Quan Mão",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_100L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(ngoTinh = 3),
            maxHpBonus = 15.0,
            description = "Khăn vấn đầu vải thanh lam giúp định thần khi tọa thiền.",
            setId = "eq_set_thanh_phong",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_ar_cloth",
            name = "Võ Phục Vải Thô",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_200L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(thePhach = 2),
            maxHpBonus = 25.0,
            hpRegenBonus = 0.02,
            description = "Áo võ thoáng nhẹ, bền chắc khi luyện công.",
            setId = "eq_set_thanh_phong",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_pt_cloth",
            name = "Thanh Phong Hạ Y",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_450L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(thanPhap = 3),
            maxStaminaBonus = 15.0,
            description = "Hạ y vải thanh lam buộc dải lụa gọn gàng, thuận tiện luyện tấn pháp.",
            setId = "eq_set_thanh_phong",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.LUC_DAO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_bt_straw",
            name = "Thanh Sơn Thảo Lý",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_300L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(thanPhap = 2),
            maxStaminaBonus = 15.0,
            staminaRegenBonus = 0.02,
            description = "Thảo hài bện chặt từ cỏ núi Thanh Sơn, vững bước khi gánh thủy làm đồng.",
            setId = "eq_set_thanh_phong",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.NGO_TINH, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_gt_thanh_phong",
            name = "Thanh Phong Hộ Uyển",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 1_250L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(lucDao = 3),
            staminaRegenBonus = 0.02,
            description = "Găng tay vải bện bảo hộ khớp cổ tay khi luyện quyền.",
            setId = "eq_set_thanh_phong",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_ac_wood",
            name = "Trầm Hương Mộc Bội",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.NHAT_PHAM,
            priceCopper = 3_400L,
            minRealm = MajorRealm.PHAM_TRAN,
            statBonus = StatBlock(canCo = 3),
            staminaRegenBonus = 0.03,
            description = "Hương trầm dịu nhẹ giúp tĩnh tâm khi vận hành chu thiên.",
            setId = "eq_set_thanh_phong",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        ),

        // --- 2. Minh Kình (Bộ Hàn Thiết — 2 Phẩm: 1 dòng chỉ số) ---
        EquipmentDef(
            id = "eq_wp_iron",
            name = "Hàn Thiết Trường Đao",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 14_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(lucDao = 9),
            description = "Rèn từ hàn thiết phương bắc, sắc bén nặng tay.",
            setId = "eq_set_han_thiet",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_hm_iron",
            name = "Hàn Thiết Khôi Mão",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 13_500L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(canCo = 8),
            maxHpBonus = 65.0,
            hpRegenBonus = 0.03,
            description = "Mão hộ đầu khảm hàn thiết, giữ thanh tỉnh trước kình phong.",
            setId = "eq_set_han_thiet",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.NGO_TINH, RootStatType.LUC_DAO, RootStatType.THAN_PHAP)
        ),
        EquipmentDef(
            id = "eq_ar_silk",
            name = "Thanh Lam Tằm Giáp",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 16_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(thePhach = 8),
            maxHpBonus = 95.0,
            hpRegenBonus = 0.06,
            description = "Dệt từ tơ tằm băng, nhẹ như lông vũ mà khó đâm thủng.",
            setId = "eq_set_han_thiet",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_pt_iron",
            name = "Huyền Thiết Hộ Thoái",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 13_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(thePhach = 8),
            maxHpBonus = 55.0,
            maxStaminaBonus = 45.0,
            staminaRegenBonus = 0.04,
            description = "Hạ y gia cố giáp nhẹ bảo vệ khớp gối và kinh mạch chân.",
            setId = "eq_set_han_thiet",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_bt_wind",
            name = "Truy Phong Hài",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 12_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(thanPhap = 9),
            maxStaminaBonus = 50.0,
            staminaRegenBonus = 0.07,
            description = "Đế khâu da hươu núi, bước chân nhẹ nhàng bền sức.",
            setId = "eq_set_han_thiet",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_gt_han_thiet",
            name = "Hàn Thiết Quyền Sáo",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 13_800L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(lucDao = 8),
            maxStaminaBonus = 40.0,
            staminaRegenBonus = 0.05,
            description = "Găng tay khảm hàn thiết giúp tập trung kình lực ra quyền phong.",
            setId = "eq_set_han_thiet",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_ac_han_thiet",
            name = "Hàn Thiết Hộ Tâm Ngọc",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.NHI_PHAM,
            priceCopper = 15_500L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(canCo = 9),
            hpRegenBonus = 0.05,
            staminaRegenBonus = 0.06,
            description = "Ngọc bội khảm hàn thiết giúp ổn định Nội Kình ở cảnh giới Minh Kình.",
            setId = "eq_set_han_thiet",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.THAN_PHAP)
        ),

        // --- 3. Minh Kình Đỉnh / Ám Kình Sơ (Bộ Liệt Hỏa — 3 Phẩm: 1 dòng chỉ số) ---
        EquipmentDef(
            id = "eq_wp_liet_hoa",
            name = "Liệt Hỏa Trọng Kiếm",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 32_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(lucDao = 14),
            description = "Thanh kiếm rèn trong lò xích diễm, mỗi nhát chém mang kình lực nóng rực.",
            setId = "eq_set_liet_hoa",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_hm_liet_hoa",
            name = "Xích Viêm Khôi Quán",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 28_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(ngoTinh = 13),
            maxHpBonus = 95.0,
            hpRegenBonus = 0.05,
            description = "Chiến quán đồng đỏ giúp tập trung tinh thần khi đối địch.",
            setId = "eq_set_liet_hoa",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.THAN_PHAP)
        ),
        EquipmentDef(
            id = "eq_ar_liet_hoa",
            name = "Liệt Hỏa Lân Giáp",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 36_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(thePhach = 14),
            maxHpBonus = 140.0,
            hpRegenBonus = 0.09,
            description = "Giáp vảy đồng đỏ bảo hộ lồng ngực trước kình lực đối phương.",
            setId = "eq_set_liet_hoa",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_pt_liet_hoa",
            name = "Xích Đồng Hộ Thoái",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 30_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(thePhach = 13),
            maxHpBonus = 90.0,
            maxStaminaBonus = 65.0,
            staminaRegenBonus = 0.06,
            description = "Hạ y gia cố xích đồng bảo vệ hạ bàn vững vàng.",
            setId = "eq_set_liet_hoa",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_bt_liet_hoa",
            name = "Viêm Long Chiến Ngoa",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 29_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(thanPhap = 13),
            maxStaminaBonus = 70.0,
            staminaRegenBonus = 0.08,
            description = "Chiến ngoa bọc thép nhẹ giúp bứt tốc phát kình.",
            setId = "eq_set_liet_hoa",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_gt_liet_hoa",
            name = "Liệt Hỏa Thiết Thủ",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 31_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(lucDao = 14),
            maxStaminaBonus = 60.0,
            staminaRegenBonus = 0.07,
            description = "Găng tay bọc đồng rèn ngoại công cương mãnh.",
            setId = "eq_set_liet_hoa",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_ac_liet_hoa",
            name = "Xích Dương Ngọc Bội",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 38_000L,
            minRealm = MajorRealm.MINH_KINH,
            statBonus = StatBlock(canCo = 14),
            hpRegenBonus = 0.07,
            staminaRegenBonus = 0.08,
            description = "Hồng ngọc dương tính dưỡng huyết mạch cường tráng.",
            setId = "eq_set_liet_hoa",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.NGO_TINH, RootStatType.THAN_PHAP)
        ),
        EquipmentDef(
            id = "eq_ac_skyjade",
            name = "Thiên Thanh Ngọc Bội",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.TAM_PHAM,
            priceCopper = 52_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(canCo = 16),
            hpRegenBonus = 0.09,
            staminaRegenBonus = 0.11,
            description = "Cổ ngọc màu xanh da trời tỏa hàn khí dưỡng thần.",
            setId = null,
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),

        // --- 4. Ám Kình (Bộ Huyền Âm — 4 Phẩm: 2 dòng chỉ số) ---
        EquipmentDef(
            id = "eq_wp_am_kinh",
            name = "Thanh Sương Đoản Kiếm",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 42_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(lucDao = 14, thanPhap = 11),
            description = "Thân kiếm mảnh lạnh lẽo, dẫn phát Ám Kình xuyên thấu.",
            setId = "eq_set_huyen_am",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH)
        ),
        EquipmentDef(
            id = "eq_hm_am_kinh",
            name = "Huyền Âm Nguyệt Quán",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 38_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(canCo = 12, ngoTinh = 10),
            maxHpBonus = 130.0,
            hpRegenBonus = 0.08,
            description = "Đạo quán hắc ngọc ngưng thần, hỗ trợ kiểm soát kình lực.",
            setId = "eq_set_huyen_am",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_ar_am_kinh",
            name = "Huyền Âm Kình Y",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 48_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(thePhach = 15, thanPhap = 10),
            maxHpBonus = 190.0,
            hpRegenBonus = 0.12,
            description = "Áo dệt gân thú âm hàn, tiêu tán chấn động nội kình.",
            setId = "eq_set_huyen_am",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.LUC_DAO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_pt_am_kinh",
            name = "Huyền Âm Tật Bộ Hạ Y",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 46_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(thanPhap = 12, thePhach = 9),
            maxStaminaBonus = 85.0,
            staminaRegenBonus = 0.09,
            description = "Hạ y huyền thanh khinh linh tựa khói, trợ lực bộ pháp Ám Kình.",
            setId = "eq_set_huyen_am",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_bt_am_kinh",
            name = "Vô Ảnh Vân Lý",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 44_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(thanPhap = 14, ngoTinh = 6),
            maxStaminaBonus = 90.0,
            staminaRegenBonus = 0.11,
            description = "Đế hài khâu tơ mềm êm ái, bước đi vô thanh tựa bóng mây.",
            setId = "eq_set_huyen_am",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_gt_huyen_am",
            name = "Huyền Âm Tơ Thủ Sáo",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 45_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(lucDao = 12, thanPhap = 10),
            maxStaminaBonus = 75.0,
            staminaRegenBonus = 0.10,
            description = "Thủ sáo dệt tơ âm hàn, tăng độ xuyên thấu cho chỉ kình Ám Kình.",
            setId = "eq_set_huyen_am",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH)
        ),
        EquipmentDef(
            id = "eq_ac_am_kinh",
            name = "Huyền Âm Lệnh Bài",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.TU_PHAM,
            priceCopper = 55_000L,
            minRealm = MajorRealm.AM_KINH,
            statBonus = StatBlock(canCo = 14, ngoTinh = 13),
            hpRegenBonus = 0.10,
            staminaRegenBonus = 0.10,
            description = "Ngọc bài tĩnh tâm trợ giúp Ám Kình viên mãn.",
            setId = "eq_set_huyen_am",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),

        // --- 5. Tông Sư (Bộ Lưu Vân — 5 Phẩm: 2 dòng chỉ số) ---
        EquipmentDef(
            id = "eq_wp_jade",
            name = "Bích Tiêu Ngọc Kiếm",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 78_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(lucDao = 22, canCo = 14),
            description = "Thân kiếm trong như xanh ngọc da trời, dẫn kình cực nhạy.",
            setId = "eq_set_cuu_tieu",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THAN_PHAP, RootStatType.THE_PHACH)
        ),
        EquipmentDef(
            id = "eq_hm_luu_van",
            name = "Lưu Vân Thanh Ngọc Quán",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 70_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(canCo = 19, ngoTinh = 17),
            maxHpBonus = 240.0,
            hpRegenBonus = 0.13,
            description = "Mão ngọc xanh dưỡng thần thức của bậc Tông Sư.",
            setId = "eq_set_cuu_tieu",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_ar_luu_van",
            name = "Lưu Vân Bạch Lân Giáp",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 88_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(thePhach = 22, canCo = 16),
            maxHpBonus = 340.0,
            hpRegenBonus = 0.18,
            description = "Nội giáp nhẹ như mây nhưng chống chịu Hóa Kình cực tốt.",
            setId = "eq_set_cuu_tieu",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_pt_cloud",
            name = "Lưu Vân Hộ Tĩnh Quần",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 72_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(thanPhap = 19, thePhach = 15),
            maxHpBonus = 220.0,
            maxStaminaBonus = 110.0,
            staminaRegenBonus = 0.14,
            description = "Dệt từ tơ băng ngàn năm, hạ bàn vững như bàn thạch.",
            setId = "eq_set_cuu_tieu",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_bt_mist",
            name = "Đạp Vụ Ngọc Hài",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 68_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(thanPhap = 20, ngoTinh = 8),
            maxStaminaBonus = 120.0,
            staminaRegenBonus = 0.16,
            description = "Khảm phù văn khinh linh, lướt qua mây mù không tốn sức.",
            setId = "eq_set_cuu_tieu",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_gt_luu_van",
            name = "Lưu Vân Linh Thủ",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 74_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(lucDao = 19, ngoTinh = 15),
            maxHpBonus = 180.0,
            staminaRegenBonus = 0.15,
            description = "Hộ uyển Lưu Vân điều hòa Hóa Kình tại song chưởng Tông Sư.",
            setId = "eq_set_cuu_tieu",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THAN_PHAP, RootStatType.THE_PHACH)
        ),
        EquipmentDef(
            id = "eq_ac_luu_van",
            name = "Lưu Vân Tông Sư Ngọc",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.NGU_PHAM,
            priceCopper = 95_000L,
            minRealm = MajorRealm.TONG_SU,
            statBonus = StatBlock(canCo = 21, ngoTinh = 20),
            hpRegenBonus = 0.15,
            staminaRegenBonus = 0.16,
            description = "Ngọc bội Tông Sư giúp dẫn Hóa Kình chu thiên liên tục.",
            setId = "eq_set_cuu_tieu",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),

        // --- 6. Đại Tông Sư (Bộ Long Tuyền — 6 Phẩm: 2 dòng chỉ số) ---
        EquipmentDef(
            id = "eq_wp_dai_tong_su",
            name = "Long Tuyền Hóa Kình Thương",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 260_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(lucDao = 34, thePhach = 24),
            hpRegenBonus = 0.18,
            description = "Thần thương đúc từ tinh thiết Long Tuyền, phóng xuất Hóa Kình như rồng.",
            setId = "eq_set_long_tuyen",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_hm_cloud",
            name = "Lưu Vân Tử Kim Quán",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 195_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(canCo = 26, ngoTinh = 22),
            maxHpBonus = 360.0,
            hpRegenBonus = 0.16,
            description = "Đạo quán tử kim khắc vân mây, ngưng tụ thần thức cực nhanh.",
            setId = "eq_set_long_tuyen",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.THAN_PHAP)
        ),
        EquipmentDef(
            id = "eq_ar_cloud",
            name = "Lưu Vân Huyền Bào",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 240_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(thePhach = 30, lucDao = 22),
            maxHpBonus = 520.0,
            hpRegenBonus = 0.25,
            description = "Đạo bào cổ dệt văn mây xanh, tự động tụ linh hộ thân.",
            setId = "eq_set_long_tuyen",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_pt_dai_tong_su",
            name = "Long Tuyền Hộ Tĩnh Quần",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 210_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(thanPhap = 28, thePhach = 26),
            maxHpBonus = 400.0,
            maxStaminaBonus = 180.0,
            staminaRegenBonus = 0.22,
            description = "Hạ y dệt chỉ kim tuyến Long Tuyền, vững như núi Thái Sơn.",
            setId = "eq_set_long_tuyen",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_bt_dai_tong_su",
            name = "Long Tuyền Đạp Vân Ngoa",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 198_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(thanPhap = 28, ngoTinh = 14),
            maxStaminaBonus = 200.0,
            staminaRegenBonus = 0.26,
            description = "Chiến ngoa Đại Tông Sư bước đi như rồng lượn mây.",
            setId = "eq_set_long_tuyen",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO)
        ),
        EquipmentDef(
            id = "eq_gt_dai_tong_su",
            name = "Long Tuyền Kim Ti Thủ Sáo",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 225_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(lucDao = 30, thePhach = 24),
            maxHpBonus = 340.0,
            staminaRegenBonus = 0.24,
            description = "Thủ sáo bện sợi kim tuyến, giúp kình lực Đại Tông Sư thu phóng tự tại.",
            setId = "eq_set_long_tuyen",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_ac_dai_tong_su",
            name = "Long Tuyền Phá Cảnh Ấn",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.LUC_PHAM,
            priceCopper = 285_000L,
            minRealm = MajorRealm.DAI_TONG_SU,
            statBonus = StatBlock(canCo = 30, ngoTinh = 28),
            hpRegenBonus = 0.22,
            staminaRegenBonus = 0.24,
            description = "Ấn ngọc cổ giúp Đại Tông Sư cảm ngộ thiên địa trước thềm Hậu Thiên.",
            setId = "eq_set_long_tuyen",
            style = EquipmentSetStyle.CUONG_MANH,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.THAN_PHAP)
        ),

        // --- 7. Hậu Thiên (Bộ Thái Hư — 7–8 Phẩm: 3 dòng chỉ số) ---
        EquipmentDef(
            id = "eq_wp_hau_thien",
            name = "Thái Hư Chân Khí Kiếm",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 520_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(lucDao = 42, thanPhap = 32, canCo = 28),
            hpRegenBonus = 0.28,
            description = "Thần kiếm ngưng tụ Chân Khí Hậu Thiên, kiếm mang dài ba trượng.",
            setId = "eq_set_thai_hu",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH)
        ),
        EquipmentDef(
            id = "eq_hm_hau_thien",
            name = "Thái Hư Linh Ngọc Quán",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 460_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(canCo = 34, ngoTinh = 30, thePhach = 20),
            maxHpBonus = 750.0,
            hpRegenBonus = 0.30,
            description = "Linh quán trấn giữ nê hoàn cung, tăng tốc độ tụ Chân Khí.",
            setId = "eq_set_thai_hu",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_ar_hau_thien",
            name = "Hậu Thiên Hỗn Nguyên Giáp",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 580_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(thePhach = 38, canCo = 28, lucDao = 18),
            maxHpBonus = 1100.0,
            hpRegenBonus = 0.42,
            description = "Bí giáp hộ thể của cường giả Hậu Thiên, vạn pháp khó xâm.",
            setId = "eq_set_thai_hu",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_pt_hau_thien",
            name = "Thái Hư Ngự Khí Quần",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 480_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(thanPhap = 32, thePhach = 28, lucDao = 20),
            maxHpBonus = 720.0,
            maxStaminaBonus = 290.0,
            staminaRegenBonus = 0.34,
            description = "Hạ y dệt linh tơ Hậu Thiên, khuếch tán Chân Khí xuống hai chân.",
            setId = "eq_set_thai_hu",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_bt_hau_thien",
            name = "Thái Hư Bộ Hư Hài",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.THAT_PHAM,
            priceCopper = 450_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(thanPhap = 36, ngoTinh = 22, canCo = 18),
            maxStaminaBonus = 320.0,
            staminaRegenBonus = 0.38,
            description = "Đạp hư không như đi đất bằng, tiêu hao thể lực cực thấp.",
            setId = "eq_set_thai_hu",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_gt_hau_thien",
            name = "Thái Hư Hỗn Nguyên Thủ Sáo",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 540_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(lucDao = 36, thePhach = 28, canCo = 24),
            maxHpBonus = 680.0,
            hpRegenBonus = 0.32,
            staminaRegenBonus = 0.36,
            description = "Găng tay Bát Phẩm khắc trận văn dẫn Chân Khí qua song chưởng.",
            setId = "eq_set_thai_hu",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_ac_nineheavens",
            name = "Cửu Tiêu Linh Ấn",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.BAT_PHAM,
            priceCopper = 880_000L,
            minRealm = MajorRealm.HAU_THIEN,
            statBonus = StatBlock(canCo = 40, ngoTinh = 38, thePhach = 26),
            maxHpBonus = 800.0,
            maxStaminaBonus = 240.0,
            hpRegenBonus = 0.45,
            staminaRegenBonus = 0.45,
            description = "Tín vật thượng cổ Bát Phẩm cộng hưởng thẳng với Chân Khí Hậu Thiên.",
            setId = "eq_set_thai_hu",
            style = EquipmentSetStyle.THAN_PHAP,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        ),

        // --- 8. Tiên Thiên (Bộ Cửu Tiêu Thần Trang — 9 Phẩm: 3 dòng | 10 Phẩm: 4–5 dòng) ---
        EquipmentDef(
            id = "eq_wp_tien_thien",
            name = "Cửu Tiêu Phá Kiếp Thần Kiếm",
            slot = EquipmentSlot.VU_KHI,
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 1_450_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(lucDao = 54, thanPhap = 44, canCo = 40, ngoTinh = 34),
            maxHpBonus = 1200.0,
            hpRegenBonus = 0.65,
            description = "Thần kiếm chí tôn bậc Thập Tuyệt kết tinh thiên lôi và tiên thiên tử khí.",
            setId = "eq_set_tien_thien",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH)
        ),
        EquipmentDef(
            id = "eq_hm_tien_thien",
            name = "Cửu Tiêu Đế Ngọc Quán",
            slot = EquipmentSlot.MU,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 1_150_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(canCo = 48, ngoTinh = 42, thePhach = 26),
            maxHpBonus = 1400.0,
            hpRegenBonus = 0.55,
            description = "Thần quán Cửu Phẩm kết tinh từ ngọc tủy Cửu Tiêu, khai mở linh giác Tiên Thiên.",
            setId = "eq_set_tien_thien",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_ar_tien_thien",
            name = "Thập Tuyệt Tiên Thiên Thần Bào",
            slot = EquipmentSlot.AO,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 1_580_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(thePhach = 56, canCo = 44, lucDao = 32),
            maxHpBonus = 2200.0,
            hpRegenBonus = 0.90,
            description = "Thần bào trấn phái lưu chuyển hào quang Tiên Thiên bất hoại.",
            setId = "eq_set_tien_thien",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THE_PHACH, RootStatType.CAN_CO, RootStatType.LUC_DAO, RootStatType.NGO_TINH, RootStatType.THAN_PHAP)
        ),
        EquipmentDef(
            id = "eq_pt_tien_thien",
            name = "Tiên Thiên Tinh Vân Hộ Thoái",
            slot = EquipmentSlot.QUAN,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 1_050_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(thanPhap = 44, thePhach = 36, lucDao = 28),
            maxHpBonus = 1200.0,
            maxStaminaBonus = 460.0,
            staminaRegenBonus = 0.58,
            description = "Dệt từ sợi tinh quang, thân pháp như điện xẹt giữa trời sao.",
            setId = "eq_set_tien_thien",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.THE_PHACH, RootStatType.LUC_DAO, RootStatType.CAN_CO, RootStatType.NGO_TINH)
        ),
        EquipmentDef(
            id = "eq_bt_tien_thien",
            name = "Lăng Tiêu Ngự Phong Hài",
            slot = EquipmentSlot.GIAY,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 980_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(thanPhap = 50, ngoTinh = 30, canCo = 26),
            maxStaminaBonus = 520.0,
            staminaRegenBonus = 0.65,
            description = "Đạp gió bước trên mây, tốc độ tu hành và di chuyển cực hạn.",
            setId = "eq_set_tien_thien",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH, RootStatType.LUC_DAO)
        ),
        EquipmentDef(
            id = "eq_gt_tien_thien",
            name = "Cửu Tiêu Lôi Đình Hộ Uyển",
            slot = EquipmentSlot.GANG_TAY,
            rarity = ItemRarity.CUU_PHAM,
            priceCopper = 1_280_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(lucDao = 48, thanPhap = 40, ngoTinh = 36),
            maxHpBonus = 1350.0,
            maxStaminaBonus = 440.0,
            hpRegenBonus = 0.60,
            staminaRegenBonus = 0.65,
            description = "Hộ uyển khắc lôi ấn Tiên Thiên, khuếch đại uy lực thần công.",
            setId = "eq_set_tien_thien",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.LUC_DAO, RootStatType.THAN_PHAP, RootStatType.NGO_TINH, RootStatType.CAN_CO, RootStatType.THE_PHACH)
        ),
        EquipmentDef(
            id = "eq_ac_tien_thien",
            name = "Thập Tuyệt Tạo Hóa Ngọc Bội",
            slot = EquipmentSlot.PHU_KIEN,
            rarity = ItemRarity.THAP_TUYET,
            priceCopper = 1_650_000L,
            minRealm = MajorRealm.TIEN_THIEN,
            statBonus = StatBlock(lucDao = 36, thePhach = 36, thanPhap = 36, canCo = 52, ngoTinh = 52),
            maxHpBonus = 1800.0,
            maxStaminaBonus = 600.0,
            hpRegenBonus = 0.85,
            staminaRegenBonus = 0.85,
            description = "Chí bảo Thập Tuyệt chứa đựng nguyên khí tạo hóa vĩnh hằng.",
            setId = "eq_set_tien_thien",
            style = EquipmentSetStyle.TU_LUYEN,
            statPriority = listOf(RootStatType.CAN_CO, RootStatType.NGO_TINH, RootStatType.THE_PHACH, RootStatType.THAN_PHAP, RootStatType.LUC_DAO)
        )
    )

    // ==================== TỬU QUÁN: MÓN ĂN & MỸ TỬU ĐỦ 7 CẢNH GIỚI ====================
    val foods: List<FoodDef> = listOf(
        // 1. Phàm Nhân
        FoodDef("food_tea", "Thanh Khê Lục Trà", 40L, 8.0, 22.0, "Chén trà xuân ấm bụng, giải khát nhanh sau buổi lao dịch.", MajorRealm.PHAM_TRAN),
        FoodDef("food_mantou", "Bạch Ngọc Màn Thầu", 95L, 18.0, 42.0, "Màn thầu bột mạch trắng mềm bổ sung thể lực.", MajorRealm.PHAM_TRAN),
        FoodDef("food_noodle", "Dương Xuân Miến Phủ Thành", 220L, 45.0, 75.0, "Nước dùng thanh ngọt đậm đà, hồi nhanh sinh lực lẫn thể lực.", MajorRealm.PHAM_TRAN, qiBloodGain = 2.0),
        FoodDef("food_rice_wine", "Thanh Khê Mễ Tửu", 420L, 60.0, 95.0, "Rượu gạo ủ chum ấm kinh mạch, trợ thêm chút Khí Huyết.", MajorRealm.PHAM_TRAN, qiBloodGain = 5.0),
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

    // ==================== HẠT GIỐNG & LINH DƯỢC (10 LOẠI TƯƠNG ỨNG ĐẤT 1-10 + TIÊN THẢO TU TIÊN) ====================
    val seeds: List<SeedDef> = listOf(
        // Bậc 1 — Nhất Phẩm
        SeedDef(
            id = "seed_barley",
            name = "Hạt Lúa Mạch Linh",
            cropId = "crop_barley",
            cropName = "Lúa Mạch Vàng",
            requiredSoilLevel = 1,
            rarity = ItemRarity.NHAT_PHAM,
            seedPriceCopper = 30L,
            cropSellCopper = 95L,
            growSeconds = 12.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 3.0,
            isHerb = true,
            hpRestore = 12.0,
            staminaRestore = 18.0,
            satietyRestore = 35.0
        ),
        // Bậc 2 — Nhị Phẩm
        SeedDef(
            id = "seed_blood_grass",
            name = "Hạt Cỏ Huyết Nhung",
            cropId = "crop_blood_grass",
            cropName = "Cỏ Huyết Nhung",
            requiredSoilLevel = 2,
            rarity = ItemRarity.NHI_PHAM,
            seedPriceCopper = 75L,
            cropSellCopper = 190L,
            growSeconds = 20.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 8.0,
            isHerb = true,
            hpRestore = 20.0,
            staminaRestore = 8.0,
            satietyRestore = 14.0
        ),
        // Bậc 3 — Tam Phẩm
        SeedDef(
            id = "seed_thanh_tam",
            name = "Hạt Thanh Tâm Thảo",
            cropId = "crop_thanh_tam",
            cropName = "Thanh Tâm Thảo",
            requiredSoilLevel = 3,
            rarity = ItemRarity.TAM_PHAM,
            seedPriceCopper = 180L,
            cropSellCopper = 460L,
            growSeconds = 28.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 14.0,
            isHerb = true,
            hpRestore = 24.0,
            staminaRestore = 28.0,
            satietyRestore = 18.0
        ),
        // Bậc 4 — Tứ Phẩm
        SeedDef(
            id = "seed_jade_tea",
            name = "Hạt Trà Bích Ngọc",
            cropId = "crop_jade_tea",
            cropName = "Lá Trà Bích Ngọc",
            requiredSoilLevel = 4,
            rarity = ItemRarity.TU_PHAM,
            seedPriceCopper = 420L,
            cropSellCopper = 1_100L,
            growSeconds = 36.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 24.0,
            isHerb = true,
            hpRestore = 32.0,
            staminaRestore = 40.0,
            satietyRestore = 32.0
        ),
        // Bậc 5 — Ngũ Phẩm
        SeedDef(
            id = "seed_ginseng",
            name = "Hạt Nhân Sâm Núi",
            cropId = "crop_ginseng",
            cropName = "Nhân Sâm Mười Năm",
            requiredSoilLevel = 5,
            rarity = ItemRarity.NGU_PHAM,
            seedPriceCopper = 950L,
            cropSellCopper = 2_500L,
            growSeconds = 48.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 40.0,
            isHerb = true,
            hpRestore = 65.0,
            staminaRestore = 25.0,
            satietyRestore = 20.0
        ),
        // Bậc 6 — Lục Phẩm
        SeedDef(
            id = "seed_lingzhi",
            name = "Bào Tử Linh Chi Lam",
            cropId = "crop_lingzhi",
            cropName = "Linh Chi Lam Ngọc",
            requiredSoilLevel = 6,
            rarity = ItemRarity.LUC_PHAM,
            seedPriceCopper = 2_400L,
            cropSellCopper = 6_400L,
            growSeconds = 62.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 68.0,
            isHerb = true,
            hpRestore = 95.0,
            staminaRestore = 45.0,
            satietyRestore = 24.0,
            statBoost = StatBlock(canCo = 1)
        ),
        // Bậc 7 — Thất Phẩm
        SeedDef(
            id = "seed_chu_qua",
            name = "Hạt Xích Diễm Chu Quả",
            cropId = "crop_chu_qua",
            cropName = "Xích Diễm Chu Quả",
            requiredSoilLevel = 7,
            rarity = ItemRarity.THAT_PHAM,
            seedPriceCopper = 6_500L,
            cropSellCopper = 17_500L,
            growSeconds = 80.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 115.0,
            isHerb = true,
            hpRestore = 140.0,
            staminaRestore = 60.0,
            satietyRestore = 35.0,
            statBoost = StatBlock(lucDao = 1)
        ),
        // Bậc 8 — Bát Phẩm
        SeedDef(
            id = "seed_snow_lotus",
            name = "Hạt Tuyết Liên Cổ",
            cropId = "crop_snow_lotus",
            cropName = "Thiên Sơn Tuyết Liên",
            requiredSoilLevel = 8,
            rarity = ItemRarity.BAT_PHAM,
            seedPriceCopper = 18_000L,
            cropSellCopper = 48_000L,
            growSeconds = 100.0,
            yieldMin = 2,
            yieldMax = 3,
            qiBloodEatGain = 185.0,
            isHerb = true,
            hpRestore = 220.0,
            staminaRestore = 90.0,
            satietyRestore = 30.0,
            statBoost = StatBlock(thePhach = 1, canCo = 1)
        ),
        // Bậc 9 — Cửu Phẩm
        SeedDef(
            id = "seed_sky_fruit",
            name = "Hạt Cửu Tiêu Linh Quả",
            cropId = "crop_sky_fruit",
            cropName = "Cửu Tiêu Linh Quả",
            requiredSoilLevel = 9,
            rarity = ItemRarity.CUU_PHAM,
            seedPriceCopper = 52_000L,
            cropSellCopper = 140_000L,
            growSeconds = 130.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 300.0,
            isHerb = true,
            hpRestore = 340.0,
            staminaRestore = 140.0,
            satietyRestore = 45.0,
            statBoost = StatBlock(thanPhap = 1, ngoTinh = 1)
        ),
        // Bậc 10 — Thập Tuyệt
        SeedDef(
            id = "seed_tu_kim_lien",
            name = "Hạt Tử Kim Đạo Liên",
            cropId = "crop_tu_kim_lien",
            cropName = "Tử Kim Đạo Liên",
            requiredSoilLevel = 10,
            rarity = ItemRarity.THAP_TUYET,
            seedPriceCopper = 150_000L,
            cropSellCopper = 420_000L,
            growSeconds = 170.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 520.0,
            isHerb = true,
            satietyRestore = 80.0,
            statBoost = StatBlock(
                lucDao = 2,
                thePhach = 2,
                thanPhap = 2,
                canCo = 2,
                ngoTinh = 2
            ),
            restoreFullVitals = true,
            boNguyenQiRestore = 150.0
        ),
        // Đặc biệt: Tiên Thảo Tu Tiên (chỉ trồng được trên Đại Linh Nhãn sau Cửu Điền Quy Nhất)
        SeedDef(
            id = "seed_tien_thao_tu_tien",
            name = "Hạt Tiên Thảo Tu Tiên",
            cropId = "crop_tien_thao_tu_tien",
            cropName = "Tiên Thảo Tu Tiên",
            requiredSoilLevel = 10,
            rarity = ItemRarity.THAP_TUYET,
            seedPriceCopper = 850_000L,
            cropSellCopper = 2_400_000L,
            growSeconds = 180.0,
            yieldMin = 2,
            yieldMax = 4,
            qiBloodEatGain = 1_500.0,
            isHerb = true,
            satietyRestore = 100.0,
            statBoost = StatBlock(
                lucDao = 5,
                thePhach = 5,
                thanPhap = 5,
                canCo = 5,
                ngoTinh = 5
            ),
            restoreFullVitals = true,
            isImmortalHerb = true,
            boNguyenQiRestore = 300.0
        )
    )

    // ==================== HỆ THỐNG 5 NGHỀ TẠI THÔN (1-1 VỚI NGŨ ĐẠI CĂN CỐT) ====================
    // Chỉ thưởng duy nhất 3 thứ: Tiền công + Điểm Căn Cốt tương ứng + EXP nghề (không rơi vật phẩm/hạt giống/danh vọng)
    val villageJobs: List<VillageJobDef> = listOf(
        VillageJobDef(
            id = "job_luc_dao",
            name = "Đốn Củi Rèn Cánh Tay",
            statType = RootStatType.LUC_DAO,
            durationSeconds = 5.0,
            staminaCost = 8.0,
            rewardCopper = 1L,
            description = "Bổ củi khô và vác gỗ cho lò rèn Thanh Khê, chuyên rèn Lực Đạo và kiếm tiền công.",
            satietyCost = 1.5
        ),
        VillageJobDef(
            id = "job_than_phap",
            name = "Truyền Tin & Tuần Đêm",
            statType = RootStatType.THAN_PHAP,
            durationSeconds = 5.0,
            staminaCost = 8.0,
            rewardCopper = 1L,
            description = "Chạy tin gấp qua đèo núi và tuần đêm quanh thôn, chuyên rèn Thân Pháp.",
            satietyCost = 1.5
        ),
        VillageJobDef(
            id = "job_the_phach",
            name = "Gánh Nước & Đắp Đê",
            statType = RootStatType.THE_PHACH,
            durationSeconds = 6.0,
            staminaCost = 9.0,
            rewardCopper = 1L,
            description = "Gánh nước giếng và khuân đá đắp đê đầu thôn, chuyên rèn Thể Phách bền bỉ.",
            satietyCost = 1.8
        ),
        VillageJobDef(
            id = "job_ngo_tinh",
            name = "Chép Kinh & Biện Dược",
            statType = RootStatType.NGO_TINH,
            durationSeconds = 6.0,
            staminaCost = 8.0,
            rewardCopper = 1L,
            description = "Sao chép cổ tịch và phân loại dược thảo cho thư phòng thôn, chuyên rèn Ngộ Tính.",
            satietyCost = 1.5
        ),
        VillageJobDef(
            id = "job_can_co",
            name = "Thủ Lò & Điều Tức",
            statType = RootStatType.CAN_CO,
            durationSeconds = 7.0,
            staminaCost = 10.0,
            rewardCopper = 1L,
            description = "Giữ lửa đều đặn và cảm nhận linh khí thảo mộc, chuyên bồi dưỡng Căn Cơ.",
            satietyCost = 1.8
        )
    )

    // ==================== KHU SẢN NGHIỆP (10 CẤP CƠ NGHIỆP TIẾN HÓA THEO CẢNH GIỚI) ====================
    val businesses: List<BusinessDef> = listOf(
        BusinessDef(
            id = "biz_tea_stall",
            name = "Thanh Khê Trà Quán",
            priceCopper = 5_000L,
            incomePerMinuteCopper = 900L, // 15 đồng/s
            description = "Cấp 1/10: Trà quán mộc mạc đầu thôn đón khách bộ hành dừng chân.",
            minRealm = MajorRealm.PHAM_TRAN,
            tier = 1
        ),
        BusinessDef(
            id = "biz_rice_mill",
            name = "Thủy Xa Thung Mễ Phường",
            priceCopper = 24_000L,
            incomePerMinuteCopper = 4_200L, // 70 đồng/s
            description = "Cấp 2/10: Phường xay xát thóc lúa bằng guồng nước cho ba thôn lân cận.",
            minRealm = MajorRealm.PHAM_TRAN,
            tier = 2
        ),
        BusinessDef(
            id = "biz_herb_shop",
            name = "Thanh Tâm Dược Đường",
            priceCopper = 95_000L,
            incomePerMinuteCopper = 18_000L, // 300 đồng/s
            description = "Cấp 3/10: Thu mua linh thảo cùng bào chế kim sang dược.",
            minRealm = MajorRealm.MINH_KINH,
            tier = 3
        ),
        BusinessDef(
            id = "biz_forge",
            name = "Hàn Thiết Chú Kiếm Lò",
            priceCopper = 360_000L,
            incomePerMinuteCopper = 75_000L, // 1 Bạc 250 Đồng/s
            description = "Cấp 4/10: Lò đúc binh khí & hộ giáp cho võ giả minh kình qua đường.",
            minRealm = MajorRealm.MINH_KINH,
            tier = 4
        ),
        BusinessDef(
            id = "biz_guild",
            name = "Cửu Tiêu Long Môn Tiêu Cục",
            priceCopper = 2_800_000L, // 2 Vàng 800 Bạc
            incomePerMinuteCopper = 4_800_000L, // 80 Bạc/s (8x)
            description = "Cấp 5/10: Thương hội hộ tiêu liên tỉnh, sinh tài không ngừng.",
            minRealm = MajorRealm.AM_KINH,
            tier = 5
        ),
        BusinessDef(
            id = "biz_jade_mine",
            name = "Bích Ngọc Khoáng Mạch",
            priceCopper = 20_000_000L, // 20 Vàng
            incomePerMinuteCopper = 48_000_000L, // 800 Bạc/s (10x)
            description = "Cấp 6/10: Khai thác linh ngọc & tinh thiết khoáng trong sơn mạch.",
            minRealm = MajorRealm.TONG_SU,
            tier = 6
        ),
        BusinessDef(
            id = "biz_treasure_pavilion",
            name = "Tụ Bảo Hoàng Các",
            priceCopper = 110_000_000L, // 110 Vàng
            incomePerMinuteCopper = 360_000_000L, // 6 Vàng/s (12x)
            description = "Cấp 7/10: Đấu giá thần binh và bảo vật giang hồ quy mô liên châu.",
            minRealm = MajorRealm.DAI_TONG_SU,
            tier = 7
        ),
        BusinessDef(
            id = "biz_sky_bank",
            name = "Cửu Tiêu Thông Bảo Tiền Trang",
            priceCopper = 550_000_000L, // 550 Vàng
            incomePerMinuteCopper = 2_160_000_000L, // 36 Vàng/s (12x)
            description = "Cấp 8/10: Tổng hành dinh tiền trang lưu thông ngân phiếu khắp thiên hạ.",
            minRealm = MajorRealm.HAU_THIEN,
            tier = 8
        ),
        BusinessDef(
            id = "biz_immortal_auction",
            name = "Tiên Thiên Đấu Giá Hội",
            priceCopper = 2_400_000_000L, // 2.400 Vàng
            incomePerMinuteCopper = 18_000_000_000L, // 300 Vàng/s (15x)
            description = "Cấp 9/10: Hội đấu giá bí tịch Thiên Phẩm và thần binh thượng cổ.",
            minRealm = MajorRealm.TIEN_THIEN,
            tier = 9
        ),
        BusinessDef(
            id = "biz_cuu_tieu_thuong_minh",
            name = "Cửu Tiêu Thương Minh Tổng Bộ",
            priceCopper = 12_000_000_000L, // 12.000 Vàng
            incomePerMinuteCopper = 180_000_000_000L, // 3.000 Vàng/s (15x)
            description = "Cấp 10/10: Đỉnh cao thương hội Cửu Tiêu, cung ứng ngân lượng khổng lồ cho Đài Treo Thập Tuyệt.",
            minRealm = MajorRealm.TIEN_THIEN,
            tier = 10
        ),
        BusinessDef(
            id = "biz_vo_quan",
            name = "Thanh Vân Võ Quán",
            priceCopper = 12_000_000L, // 12 Vàng để nâng từ Cấp 1 -> 10
            incomePerMinuteCopper = 1_200_000L, // 20 Bạc/s mỗi cấp
            maxLevel = 10,
            description = "Sáp nhập tự động khi đạt Quán Chủ (Cấp 10 Võ Quán), thu học phí đệ tử hàng khắc.",
            minRealm = MajorRealm.PHAM_TRAN,
            isSectEstate = true,
            tier = 0
        )
    )

    val shopEquipments: List<EquipmentDef>
        get() = equipments.filterNot { it.isDefaultEvolving }

    fun martialArtById(id: String): MartialArtDef? {
        if (id == CORE_MARTIAL_ID) return coreMartialDefForTier(1)
        return martialArts.find { it.id == id }
    }
    fun martialSetById(id: String): MartialSetDef? = martialSets.find { it.id == id }
    fun martialSetForArt(artId: String): MartialSetDef? = martialSets.find { artId in it.martialArtIds }
    fun equipmentById(id: String): EquipmentDef? = equipments.find { it.id == id }
    fun equipmentSetById(id: String): EquipmentSetDef? = equipmentSets.find { it.id == id }
    fun equipmentMaterialById(id: String): EquipmentMaterialDef? = equipmentMaterials.find { it.id == id }

    fun mineralForTier(tier: Int): EquipmentMaterialDef {
        val safeTier = tier.coerceIn(1, MAX_EQUIPMENT_TIER)
        return when {
            safeTier <= 3 -> equipmentMaterialById("mat_khoang_tho")
            safeTier <= 6 -> equipmentMaterialById("mat_tinh_thiet_khoang")
            safeTier <= 9 -> equipmentMaterialById("mat_tu_kim_khoang")
            else -> equipmentMaterialById("mat_thap_tuyet_than_thach")
        } ?: equipmentMaterials.first()
    }

    fun blankForTargetTier(targetTier: Int): EquipmentMaterialDef {
        val safeTier = targetTier.coerceIn(2, MAX_EQUIPMENT_TIER)
        return when {
            safeTier <= 4 -> equipmentMaterialById("mat_phoi_pham")
            safeTier <= 7 -> equipmentMaterialById("mat_linh_phoi")
            safeTier <= 9 -> equipmentMaterialById("mat_tien_phoi")
            else -> equipmentMaterialById("mat_thap_tuyet_phoi")
        } ?: equipmentMaterials.first { it.isBlank }
    }

    fun minRealmForEquipmentTier(targetTier: Int): MajorRealm = when (targetTier.coerceIn(1, MAX_EQUIPMENT_TIER)) {
        1 -> MajorRealm.PHAM_TRAN
        2, 3 -> MajorRealm.MINH_KINH
        4 -> MajorRealm.AM_KINH
        5 -> MajorRealm.TONG_SU
        6 -> MajorRealm.DAI_TONG_SU
        7, 8 -> MajorRealm.HAU_THIEN
        else -> MajorRealm.TIEN_THIEN
    }

    fun consumableById(id: String): ConsumableDef? = consumables.find { it.id == id }
    fun foodById(id: String): FoodDef? = foods.find { it.id == id }
    fun seedById(id: String): SeedDef? = seeds.find { it.id == id }
    fun seedByCropId(cropId: String): SeedDef? = seeds.find { it.cropId == cropId }
    fun seedSellPriceCopper(seed: SeedDef): Long = (seed.seedPriceCopper / 2L).coerceAtLeast(1L)
    fun jobById(id: String): VillageJobDef? = villageJobs.find { it.id == id }
    fun businessById(id: String): BusinessDef? = businesses.find { it.id == id }

    fun businessUpgradeCost(def: BusinessDef, currentLevel: Int): Long {
        if (currentLevel <= 0) return def.priceCopper
        val factor = Math.pow(1.75, currentLevel.toDouble())
        return (def.priceCopper * factor).toLong()
    }

    fun monthlyTuitionCost(realm: MajorRealm): Long = SECT_MONTHLY_TUITION_BASE

    // ==================== 7 KHU VỰC LỊCH LUYỆN & THÍ LUYỆN (TƯƠNG ỨNG 7 ĐẠI CẢNH GIỚI) ====================
    val expeditionAreas: List<ExpeditionAreaDef> = listOf(
        ExpeditionAreaDef(
            id = "exp_thanh_khe",
            name = "Thanh Khê Ngoại Sơn",
            minRealm = MajorRealm.PHAM_TRAN,
            staminaCost = 14.0,
            enemyName = "Hắc Sơn Dã Lang",
            enemyHp = 240.0,
            enemyAtk = 58.0,
            enemyDef = 22.0,
            enemySpd = 18.0,
            enemyAntiCrit = 8.0,
            enemyNgoTinh = 6.0,
            reputationReward = 2,
            drops = listOf(
                ExpeditionDropDef("mat_khoang_tho", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 2, dropChance = 1.0),
                ExpeditionDropDef("mat_phoi_pham", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 1, dropChance = 0.25),
                ExpeditionDropDef("ing_thit_thu", ExpeditionDropKind.RAW_INGREDIENT, minQty = 1, maxQty = 1, dropChance = 0.60),
                ExpeditionDropDef("pill_kim_sang", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.35)
            ),
            description = "Vùng núi ngoại vi Thanh Khê Thôn, yêu thú hung hãn đòi hỏi công pháp viên mãn để săn Huyền Thiết Khoáng Thô."
        ),
        ExpeditionAreaDef(
            id = "exp_hac_phong",
            name = "Hắc Phong Hạp Cốc",
            minRealm = MajorRealm.MINH_KINH,
            staminaCost = 20.0,
            enemyName = "Bạch Ngạch Hổ Yêu",
            enemyHp = 1_650.0,
            enemyAtk = 230.0,
            enemyDef = 115.0,
            enemySpd = 85.0,
            enemyAntiCrit = 45.0,
            enemyNgoTinh = 38.0,
            reputationReward = 5,
            drops = listOf(
                ExpeditionDropDef("mat_khoang_tho", ExpeditionDropKind.MATERIAL, minQty = 2, maxQty = 3, dropChance = 1.0),
                ExpeditionDropDef("mat_phoi_pham", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 1, dropChance = 0.45),
                ExpeditionDropDef("meat_ho_cot", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.40),
                ExpeditionDropDef("pill_tieu_hoan_dan", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.30),
                ExpeditionDropDef("pill_tu_kinh", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.20)
            ),
            description = "Hạp cốc gió đen cuồn cuộn, nơi hổ cốt hung mãnh ẩn cư, rơi nhiều Thịt Hổ Cốt Quý & Tụ Kình Đan."
        ),
        ExpeditionAreaDef(
            id = "exp_u_minh",
            name = "U Minh Cổ Lâm",
            minRealm = MajorRealm.AM_KINH,
            staminaCost = 26.0,
            enemyName = "U Đàm Độc Giao",
            enemyHp = 14_000.0,
            enemyAtk = 4_600.0,
            enemyDef = 2_400.0,
            enemySpd = 1_600.0,
            enemyAntiCrit = 850.0,
            enemyNgoTinh = 700.0,
            reputationReward = 10,
            drops = listOf(
                ExpeditionDropDef("mat_tinh_thiet_khoang", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 2, dropChance = 1.0),
                ExpeditionDropDef("mat_phoi_pham", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 1, dropChance = 0.55),
                ExpeditionDropDef("meat_huyen_giao", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.35),
                ExpeditionDropDef("pill_ngung_am_pha_canh", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.15)
            ),
            description = "Rừng cổ sương mù quanh năm, cung cấp Bách Luyện Tinh Thiết Khoáng & Thịt Huyền Giao Long."
        ),
        ExpeditionAreaDef(
            id = "exp_van_kiem",
            name = "Vạn Kiếm Tàn Tích",
            minRealm = MajorRealm.TONG_SU,
            staminaCost = 32.0,
            enemyName = "Kiếm Mộ Khôi Lỗi",
            enemyHp = 180_000.0,
            enemyAtk = 145_000.0,
            enemyDef = 78_000.0,
            enemySpd = 52_000.0,
            enemyAntiCrit = 28_000.0,
            enemyNgoTinh = 22_000.0,
            reputationReward = 18,
            drops = listOf(
                ExpeditionDropDef("mat_tinh_thiet_khoang", ExpeditionDropKind.MATERIAL, minQty = 2, maxQty = 3, dropChance = 1.0),
                ExpeditionDropDef("mat_linh_phoi", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 1, dropChance = 0.45),
                ExpeditionDropDef("meat_huyen_giao", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.50),
                ExpeditionDropDef("pill_dai_hoan_dan", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.35),
                ExpeditionDropDef("pill_hoa_kinh", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.20)
            ),
            description = "Phế tích cổ kiếm chứa dày đặc kiếm ý, nơi rèn Tông Sư Linh Phôi & Ngọc Lộ Hóa Kình Đan."
        ),
        ExpeditionAreaDef(
            id = "exp_huyen_bang",
            name = "Huyền Băng Thánh Sơn",
            minRealm = MajorRealm.DAI_TONG_SU,
            staminaCost = 38.0,
            enemyName = "Băng Nguyên Linh Viên",
            enemyHp = 2_300_000.0,
            enemyAtk = 4_800_000.0,
            enemyDef = 2_600_000.0,
            enemySpd = 1_800_000.0,
            enemyAntiCrit = 950_000.0,
            enemyNgoTinh = 740_000.0,
            reputationReward = 30,
            drops = listOf(
                ExpeditionDropDef("mat_tinh_thiet_khoang", ExpeditionDropKind.MATERIAL, minQty = 3, maxQty = 4, dropChance = 1.0),
                ExpeditionDropDef("mat_linh_phoi", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 1, dropChance = 0.65),
                ExpeditionDropDef("meat_ky_lan", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.30),
                ExpeditionDropDef("pill_tong_su_pha_canh", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.15),
                ExpeditionDropDef("pill_thien_dia_tay_tuy", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.08)
            ),
            description = "Đỉnh tuyết vạn năm hàn khí thấu xương, thí luyện Đại Tông Sư săn Long Hổ Phá Cảnh Đan & Thiên Địa Tẩy Tủy Đan."
        ),
        ExpeditionAreaDef(
            id = "exp_thai_hu",
            name = "Thái Hư Cổ Chiến Trường",
            minRealm = MajorRealm.HAU_THIEN,
            staminaCost = 45.0,
            enemyName = "Thái Hư Chiến Hồn",
            enemyHp = 35_000_000.0,
            enemyAtk = 160_000_000.0,
            enemyDef = 88_000_000.0,
            enemySpd = 60_000_000.0,
            enemyAntiCrit = 32_000_000.0,
            enemyNgoTinh = 24_000_000.0,
            reputationReward = 50,
            drops = listOf(
                ExpeditionDropDef("mat_tu_kim_khoang", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 2, dropChance = 1.0),
                ExpeditionDropDef("mat_tien_phoi", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 1, dropChance = 0.40),
                ExpeditionDropDef("meat_ky_lan", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.50),
                ExpeditionDropDef("pill_sinh_sinh_tao_hoa", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.35),
                ExpeditionDropDef("pill_chan_khi", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.20)
            ),
            description = "Chiến trường thượng cổ rạn nứt không gian, rơi Tử Kim Linh Khoáng, Hậu Thiên Tiên Phôi & Cửu Chuyển Chân Khí Đan."
        ),
        ExpeditionAreaDef(
            id = "exp_cuu_tieu",
            name = "Cửu Tiêu Thần Khư",
            minRealm = MajorRealm.TIEN_THIEN,
            staminaCost = 55.0,
            enemyName = "Cửu Tiêu Thần Thú",
            enemyHp = 700_000_000.0,
            enemyAtk = 5_400_000_000.0,
            enemyDef = 3_100_000_000.0,
            enemySpd = 2_100_000_000.0,
            enemyAntiCrit = 1_100_000_000.0,
            enemyNgoTinh = 850_000_000.0,
            reputationReward = 90,
            drops = listOf(
                ExpeditionDropDef("mat_thap_tuyet_than_thach", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 2, dropChance = 1.0),
                ExpeditionDropDef("mat_thap_tuyet_phoi", ExpeditionDropKind.MATERIAL, minQty = 1, maxQty = 1, dropChance = 0.35),
                ExpeditionDropDef("meat_ky_lan", ExpeditionDropKind.CONSUMABLE, minQty = 2, maxQty = 2, dropChance = 0.60),
                ExpeditionDropDef("pill_thai_at_chan_khi", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.18),
                ExpeditionDropDef("pill_cuu_tieu_can_cot", ExpeditionDropKind.CONSUMABLE, minQty = 1, maxQty = 1, dropChance = 0.12)
            ),
            description = "Di tích đỉnh cao Cửu Tiêu, nơi bậc Tiên Thiên đoạt Thập Tuyệt Thần Thạch, Thập Tuyệt Nguyên Phôi & Thái Ất Quy Chân Đan."
        )
    )

    fun cookingIngredientById(id: String): CookingIngredientDef? = cookingIngredients.find { it.id == id }
    fun cookingIngredientDisplayName(id: String): String =
        cookingIngredientById(id)?.name
            ?: seedByCropId(id)?.cropName
            ?: consumableById(id)?.name
            ?: id
    fun cookingRecipeById(id: String): CookingRecipeDef? = cookingRecipes.find { it.id == id }
    fun fertilizerById(id: String): FertilizerDef? = fertilizers.find { it.id == id }
    fun libraryFloorDef(floor: Int): LibraryFloorDef =
        libraryFloors.find { it.floor == floor.coerceIn(1, 10) } ?: libraryFloors.first()
    fun manualsOnLibraryFloor(floor: Int): List<MartialArtDef> =
        martialArts.filter { it.libraryFloor == floor && !it.isSectStarter }
    fun sectPatronStipendFor(mode: SectPrivilegeMode): SectPatronStipendDef? =
        sectPatronStipends.find { it.mode == mode }
    fun thapTuyetRequirementFor(majorRealm: MajorRealm): ThapTuyetRequirementDef? =
        thapTuyetRequirements.find { it.majorRealm == majorRealm }
    fun expeditionAreaById(id: String): ExpeditionAreaDef? = expeditionAreas.find { it.id == id }
}
