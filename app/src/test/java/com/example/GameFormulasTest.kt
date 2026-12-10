package com.example

import com.example.data.GameRepository
import com.example.model.ActiveJob
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.MartialGrade
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.RealmDefinition
import com.example.model.RealmRegistry
import com.example.model.RealmResourceType
import com.example.model.RealmSystemCategory
import com.example.model.StatBlock
import com.example.model.SubRealm
import com.example.model.defaultFarmPlots
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameFormulasTest {

    @Test
    fun currencyBase1000_autoConvertsExact() {
        // 999đ + 2đ = 1 bạc 1đ
        val sum = GameFormulas.splitCurrency(999L + 2L)
        assertEquals(0L, sum.gold)
        assertEquals(1L, sum.silver)
        assertEquals(1L, sum.copper)
        assertEquals("1 Bạc 1 Đồng", GameFormulas.formatCurrencyCompact(1_001L))

        // 1,000 bạc = 1 vàng
        val oneGold = GameFormulas.splitCurrency(1_000_000L)
        assertEquals(1L, oneGold.gold)
        assertEquals(0L, oneGold.silver)
        assertEquals(0L, oneGold.copper)

        val mixed = GameFormulas.splitCurrency(2_345_678L)
        assertEquals(2L, mixed.gold)
        assertEquals(345L, mixed.silver)
        assertEquals(678L, mixed.copper)
    }

    @Test
    fun starterState_matchesSpecification() {
        val state = GameState()
        assertEquals(100L, state.totalCopper)
        assertEquals(MajorRealm.PHAM_TRAN, state.majorRealm)
        assertEquals(SubRealm.HA, state.subRealm)
        assertEquals(StatBlock(1, 1, 1, 1, 1), state.baseStats)
        assertEquals(100.0, state.hp, 0.0001)
        assertEquals(100.0, state.stamina, 0.0001)
        assertEquals(100.0, state.satiety, 0.0001)
        assertEquals(0.0, state.cultivationProgress, 0.0001)
        assertEquals(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, state.cultivationMax, 0.0001)
        assertFalse(state.isDeceased)
        assertFalse(state.isQiBloodUnlocked)
        assertEquals(RealmResourceType.LOCKED, state.activeResourceType)

        val stats = GameFormulas.computeStats(state)
        assertEquals(0.09, stats.hpRegenPerSec, 0.0001)
        assertEquals(0.09, stats.staminaRegenPerSec, 0.0001)
        assertEquals(100.0, stats.maxStamina, 0.0001)
        assertEquals(100.0, stats.maxSatiety, 0.0001)
        assertEquals(10, stats.statCap)
    }

    @Test
    fun qiBloodCompressionAndConversion_isAccurate() {
        val stateAt100 = GameState(
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            cultivationProgress = 100.0
        )
        assertTrue(stateAt100.isQiBloodUnlocked)
        assertEquals(RealmResourceType.QI_BLOOD, stateAt100.activeResourceType)
        assertEquals(0.0, GameFormulas.activeQiBloodBonusPercent(stateAt100), 0.0001)

        val stateAt999 = stateAt100.copy(cultivationProgress = 999.0)
        assertEquals(89.9, GameFormulas.activeQiBloodBonusPercent(stateAt999), 0.0001)
        assertEquals(1.0, GameFormulas.convertQiBloodToInternalForce(999.0), 0.00001)
        assertEquals(100.0 / 999.0, GameFormulas.convertQiBloodToInternalForce(100.0), 0.00001)
    }

    @Test
    fun phamTranBaseStats_clampedAt10WithBonusFormat() {
        val state = GameState(
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            equippedCongPhapIds = listOf("vk_bat_doan_cam"),
            baseStats = StatBlock(15, 14, 13, 12, 11),
            cultivationProgress = 999.0 // +89.9% -> floor(10 * 0.899) = +8 to all 5 base stats
        )
        val computed = GameFormulas.computeStats(state)
        assertEquals(10, computed.base.lucDao)
        assertEquals(10, computed.base.thePhach)
        assertEquals(10, computed.base.thanPhap)
        assertEquals(10, computed.base.ngoTinh)
        assertEquals(10, computed.base.canCo)
        assertTrue(computed.totalBonus.lucDao >= 9) // +8 from QiBlood + 1 from Bát Đoạn Cẩm
        assertEquals(
            "10 (+${computed.totalBonus.lucDao})",
            GameFormulas.formatStatWithBonus(computed.base.lucDao, computed.totalBonus.lucDao)
        )
    }

    @Test
    fun sevenRealmsAndRealmRegistry_mapToExpectedResourcesLifespansAndCaps() {
        assertEquals(7, MajorRealm.entries.size)
        assertEquals(7, RealmRegistry.voDaoRealms.size)

        assertEquals(RealmResourceType.QI_BLOOD, MajorRealm.PHAM_TRAN.resourceType)
        assertEquals(RealmResourceType.INTERNAL_FORCE, MajorRealm.MINH_KINH.resourceType)
        assertEquals(RealmResourceType.INTERNAL_FORCE, MajorRealm.AM_KINH.resourceType)
        assertEquals(RealmResourceType.TRANSFORM_FORCE, MajorRealm.TONG_SU.resourceType)
        assertEquals(RealmResourceType.TRANSFORM_FORCE, MajorRealm.DAI_TONG_SU.resourceType)
        assertEquals(RealmResourceType.TRUE_QI, MajorRealm.HAU_THIEN.resourceType)
        assertEquals(RealmResourceType.TRUE_QI, MajorRealm.TIEN_THIEN.resourceType)

        assertEquals(80, MajorRealm.PHAM_TRAN.lifespanYears)
        assertEquals(90, MajorRealm.MINH_KINH.lifespanYears)
        assertEquals(105, MajorRealm.AM_KINH.lifespanYears)
        assertEquals(125, MajorRealm.TONG_SU.lifespanYears)
        assertEquals(150, MajorRealm.DAI_TONG_SU.lifespanYears)
        assertEquals(200, MajorRealm.HAU_THIEN.lifespanYears)
        assertEquals(300, MajorRealm.TIEN_THIEN.lifespanYears)

        assertEquals(10, MajorRealm.PHAM_TRAN.baseStatCap)
        assertEquals(20, MajorRealm.MINH_KINH.baseStatCap)
        assertEquals(30, MajorRealm.AM_KINH.baseStatCap)
        assertEquals(40, MajorRealm.TONG_SU.baseStatCap)
        assertEquals(50, MajorRealm.DAI_TONG_SU.baseStatCap)
        assertEquals(60, MajorRealm.HAU_THIEN.baseStatCap)
        assertEquals(70, MajorRealm.TIEN_THIEN.baseStatCap)

        // SubRealms: HA -> TRUNG -> HAU -> DINH_PHONG -> (hidden) THAP_TUYET
        assertEquals(SubRealm.TRUNG, SubRealm.HA.next())
        assertEquals(SubRealm.HAU, SubRealm.TRUNG.next())
        assertEquals(SubRealm.DINH_PHONG, SubRealm.HAU.next())
        assertEquals(null, SubRealm.DINH_PHONG.next(includeHidden = false))
        assertEquals(SubRealm.THAP_TUYET, SubRealm.DINH_PHONG.next(includeHidden = true))
        assertTrue(SubRealm.THAP_TUYET.isHiddenExtreme)

        // RealmRegistry chaining extensibility
        val tienThienDef = RealmRegistry.byId("TIEN_THIEN")
        assertNotNull(tienThienDef)
        assertEquals("MINH_KINH", RealmRegistry.nextRealm("PHAM_TRAN")?.id)
        try {
            RealmRegistry.registerTuTienRealms(
                listOf(
                    RealmDefinition(
                        id = "LUYEN_KHI",
                        category = RealmSystemCategory.TU_TIEN,
                        order = 7,
                        displayName = "Luyện Khí",
                        resourceType = RealmResourceType.TRUE_QI,
                        baseStatCap = 100,
                        lifespanYears = 450,
                        baseMaxHp = 10_000.0,
                        baseMaxStamina = 100.0,
                        hasSubRealms = true,
                        shortLore = "Bước vào Tu Tiên Giới."
                    )
                )
            )
            assertEquals("LUYEN_KHI", RealmRegistry.nextRealm("TIEN_THIEN")?.id)
        } finally {
            RealmRegistry.registerTuTienRealms(emptyList())
        }

        assertEquals(9.0, GameCatalog.CHU_THIEN_DURATION_SEC, 0.0001)
        assertEquals(24.0, GameCatalog.REAL_SECONDS_PER_GAME_DAY, 0.0001)
    }

    @Test
    fun calendarLifespanAndPassiveIncomePerSec_areAccurate() {
        val fresh = GameState()
        assertFalse(fresh.isDarkMode) // Default Sáng (Thủy Mặc)
        val cal0 = GameFormulas.calendarInfo(fresh)
        assertEquals(1, cal0.year)
        assertEquals(1, cal0.month)
        assertEquals(1, cal0.day)
        assertEquals(16, cal0.ageYears)
        assertEquals(80, cal0.lifespanYears)

        // 360 days later -> Year 2, Month 2, Day 6, Age 17; Minh Kình lifespan = 90
        val later = fresh.copy(inGameElapsedDays = 360.0 + 35.0, majorRealm = MajorRealm.MINH_KINH)
        val calLater = GameFormulas.calendarInfo(later)
        assertEquals(2, calLater.year)
        assertEquals(2, calLater.month)
        assertEquals(6, calLater.day)
        assertEquals(17, calLater.ageYears)
        assertEquals(90, calLater.lifespanYears)

        // Lifespan clamp in PHAM_TRAN (max = (80 - 16) * 360 = 23,040 days)
        val atMaxLife = fresh.copy(inGameElapsedDays = 30_000.0)
        val calCapped = GameFormulas.calendarInfo(atMaxLife)
        assertEquals(80, calCapped.ageYears)
        assertEquals(80, calCapped.lifespanYears)
        assertTrue(GameFormulas.hasExhaustedLifespan(atMaxLife))

        // Exact integer passive income per second
        val withBiz = fresh.copy(businessLevels = mapOf("biz_tea_stall" to 2, "biz_guild" to 1))
        val computed = GameFormulas.computeStats(withBiz)
        assertEquals(2 * 15L + 10_000L, computed.passiveIncomePerSecCopper)

        // 1 Gold = 60s auto-cultivation pack
        val firstPack = GameCatalog.autoCultivatePacks.first()
        assertEquals(1_000_000L, firstPack.copperCost)
        assertEquals(60.0, firstPack.durationSec, 0.0001)

        // Unjoined Phàm Trần lists 4 unmet breakthrough conditions (incl. Khai Mạch)
        val preview = GameFormulas.breakthroughPreview(fresh)
        assertFalse(preview.canBreakthrough)
        assertEquals(4, preview.conditions.size)
        assertTrue(preview.conditions.none { it.met })
    }

    @Test
    fun vienManPermanentStatsAndSetBonus_applyEvenWhenUnequippedAndNoDoubleCount() {
        // Bát Đoạn Cẩm mastered (1000 XP) while UNEQUIPPED -> +1 Lực Đạo, +2 Thể Phách, +0.02/s HP regen permanently
        val unequippedMastered = GameState(
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 1000.0)),
            equippedCongPhapIds = emptyList(),
            equippedVoKyIds = emptyList()
        )
        val statsUnequipped = GameFormulas.computeStats(unequippedMastered)
        assertEquals(1, statsUnequipped.totalBonus.lucDao)
        assertEquals(2, statsUnequipped.totalBonus.thePhach)
        // Base 0.09 + 0.02 martial permanent + (total.thePhach(3) - 1) * 0.004 (= 0.008)
        assertEquals(0.09 + 0.02 + 0.008, statsUnequipped.hpRegenPerSec, 0.0001)
        assertTrue("vk_bat_doan_cam" in statsUnequipped.permanentMasterySummary.masteredArtIds)

        // Same mastered manual still equipped -> must NOT double-count stats
        val stillEquippedMastered = unequippedMastered.copy(equippedCongPhapIds = listOf("vk_bat_doan_cam"))
        val statsEquipped = GameFormulas.computeStats(stillEquippedMastered)
        assertEquals(statsUnequipped.totalBonus, statsEquipped.totalBonus)
        assertEquals(statsUnequipped.hpRegenPerSec, statsEquipped.hpRegenPerSec, 0.0001)

        // Complete entire Bộ Thanh Phong Nhập Môn (3 manuals all at 1000 XP) -> activates Set Bonus
        val fullSetState = GameState(
            ownedMartialArts = mapOf(
                "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 1000.0),
                "cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet", 1000.0),
                "vk_thai_to_quyen" to OwnedMartialArt("vk_thai_to_quyen", 1000.0)
            )
        )
        val setStats = GameFormulas.computeStats(fullSetState)
        assertTrue("set_thanh_phong" in setStats.permanentMasterySummary.completedSetIds)
        assertEquals(10.0, setStats.cultivationSpeedBonusPct, 0.0001)
        assertEquals(10.0, setStats.maxHpPercentBonus, 0.0001)
        // Individual Viên Mãn (LĐ:1+0+3=4, TP:2+2+0=4, TPh:2, CC:2) + Set Bonus (LĐ:+2, TP:+2, CC:+2)
        assertEquals(6, setStats.totalBonus.lucDao)
        assertEquals(6, setStats.totalBonus.thePhach)
        assertEquals(2, setStats.totalBonus.thanPhap)
        assertEquals(4, setStats.totalBonus.canCo)
    }

    @Test
    fun equipmentSetBonuses2467AndRegenBreakdown_areAccurate() {
        // 2 pieces of Bộ Thanh Phong: eq_wp_bamboo (+2 LĐ, +1 TP) + eq_hm_cloth (+2 CC, +1 NT, +15 HP)
        // 2-piece set bonus: +2 LĐ, +2 TPh
        val twoPieces = GameState(
            equippedBySlot = mapOf(
                EquipmentSlot.VU_KHI to "eq_wp_bamboo",
                EquipmentSlot.MU to "eq_hm_cloth"
            )
        )
        val stats2 = GameFormulas.computeStats(twoPieces)
        assertEquals(1, stats2.activeEquipmentSets.size)
        assertEquals(2, stats2.activeEquipmentSets.first().equippedCount)
        assertEquals(4, stats2.totalBonus.lucDao) // 2 + 2
        assertEquals(2, stats2.totalBonus.thePhach) // 0 + 2
        assertEquals(1, stats2.totalBonus.thanPhap)
        assertEquals(2, stats2.totalBonus.canCo)
        assertEquals(1, stats2.totalBonus.ngoTinh)
        assertEquals(0.0, stats2.hpRegenBreakdown.fromEquipmentSet, 0.0001)

        // 4 pieces: add eq_ar_cloth (+2 TPh, +25 HP, +0.02/s HP regen) + eq_pt_cloth (+1 TPh, +2 TP, +15 Stam)
        // 4-piece set bonus: +35 maxHP, +0.04/s HP regen
        val fourPieces = twoPieces.copy(
            equippedBySlot = twoPieces.equippedBySlot + mapOf(
                EquipmentSlot.AO to "eq_ar_cloth",
                EquipmentSlot.QUAN to "eq_pt_cloth"
            )
        )
        val stats4 = GameFormulas.computeStats(fourPieces)
        assertEquals(4, stats4.activeEquipmentSets.first().equippedCount)
        assertEquals(0.09, stats4.hpRegenBreakdown.base, 0.0001)
        assertEquals(0.02, stats4.hpRegenBreakdown.fromEquipment, 0.0001)
        assertEquals(0.04, stats4.hpRegenBreakdown.fromEquipmentSet, 0.0001)
        // total.thePhach = base(1) + bonus(5) = 6 -> fromRealm = 5 * 0.004 = 0.02
        assertEquals(0.02, stats4.hpRegenBreakdown.fromRealm, 0.0001)
        assertEquals(0.09 + 0.02 + 0.04 + 0.02, stats4.hpRegenPerSec, 0.0001)
        assertEquals(stats4.hpRegenBreakdown.total, stats4.hpRegenPerSec, 0.0001)

        // 6 pieces: add eq_bt_straw (+2 TP, +15 Stam, +0.02/s Stam) + eq_ac_wood (+2 CC, +2 NT, +0.03/s Stam)
        // 6-piece set bonus: +4 all 5 stats, +25 Stam, +0.05/s Stam regen
        val sixPieces = fourPieces.copy(
            equippedBySlot = fourPieces.equippedBySlot + mapOf(
                EquipmentSlot.GIAY to "eq_bt_straw",
                EquipmentSlot.PHU_KIEN to "eq_ac_wood"
            )
        )
        val stats6 = GameFormulas.computeStats(sixPieces)
        assertEquals(6, stats6.activeEquipmentSets.first().equippedCount)
        assertEquals(8, stats6.totalBonus.lucDao)
        assertEquals(9, stats6.totalBonus.thePhach)
        assertEquals(9, stats6.totalBonus.thanPhap)
        assertEquals(8, stats6.totalBonus.canCo)
        assertEquals(7, stats6.totalBonus.ngoTinh)
        assertEquals(0.09, stats6.staminaRegenBreakdown.base, 0.0001)
        assertEquals(0.05, stats6.staminaRegenBreakdown.fromEquipment, 0.0001)
        assertEquals(0.05, stats6.staminaRegenBreakdown.fromEquipmentSet, 0.0001)
        // total.thanPhap = base(1) + bonus(9) = 10 -> fromRealm = 9 * 0.005 = 0.045
        assertEquals(0.045, stats6.staminaRegenBreakdown.fromRealm, 0.0001)
        assertEquals(0.09 + 0.05 + 0.05 + 0.045, stats6.staminaRegenPerSec, 0.0001)
        assertEquals(stats6.staminaRegenBreakdown.total, stats6.staminaRegenPerSec, 0.0001)

        // 7 pieces: add eq_gt_thanh_phong (+2 LĐ, +1 TPh, +0.02/s Stam)
        // 7-piece set bonus: +3 all 5 stats, +30 maxHP, +0.04/s HP regen
        val sevenPieces = sixPieces.copy(
            equippedBySlot = sixPieces.equippedBySlot + (EquipmentSlot.GANG_TAY to "eq_gt_thanh_phong")
        )
        val stats7 = GameFormulas.computeStats(sevenPieces)
        assertEquals(7, stats7.activeEquipmentSets.first().equippedCount)
        assertEquals(13, stats7.totalBonus.lucDao)
        assertEquals(13, stats7.totalBonus.thePhach)
        assertEquals(12, stats7.totalBonus.thanPhap)
        assertEquals(11, stats7.totalBonus.canCo)
        assertEquals(10, stats7.totalBonus.ngoTinh)
    }

    @Test
    fun farmTenPlotsInclSpiritEyeAndTenSoilLevels_areAccurate() {
        val fresh = GameState()
        assertEquals(10, fresh.plots.size)
        assertEquals(2, fresh.plots.count { it.unlocked })
        assertEquals(10, GameCatalog.plotUnlockCosts.size)
        assertEquals(10, GameCatalog.MAX_SOIL_LEVEL)

        val spiritPlot = fresh.plots[GameCatalog.SPIRIT_EYE_PLOT_INDEX]
        assertTrue(spiritPlot.isSpiritEye)
        assertEquals(3, spiritPlot.soilLevel)
        assertFalse(spiritPlot.unlocked)

        for (lvl in 1..9) {
            assertTrue(GameCatalog.soilUpgradeCost(lvl) > 0L)
        }
        assertEquals(0L, GameCatalog.soilUpgradeCost(10))

        assertEquals(1.0, GameCatalog.soilSpeedMultiplier(1), 0.0001)
        assertEquals(0, GameCatalog.soilYieldBonus(3))
        assertEquals(1, GameCatalog.soilYieldBonus(4))
        assertEquals(2, GameCatalog.soilYieldBonus(7))
        assertEquals(3, GameCatalog.soilYieldBonus(10))
        assertEquals(2.35, GameCatalog.soilSpeedMultiplier(10), 0.0001)
        assertEquals(135, GameCatalog.soilSpeedBonusPercent(10))

        val defaults = defaultFarmPlots()
        assertEquals(10, defaults.size)
        assertTrue(defaults[0].unlocked && defaults[1].unlocked)
        assertFalse(defaults[2].unlocked)
        assertFalse(defaults[8].unlocked)
        assertTrue(defaults[9].isSpiritEye)
        assertEquals(1, defaults[0].soilLevel)
    }

    @Test
    fun martialGradeCapAndExpandedTownCatalog_workCorrectly() {
        // Nhất Phẩm (Bát Đoạn Cẩm) supports up to Phàm Trần -> blocks breaking through to Minh Kình
        val nhatPhamState = GameState(
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            sectRank = 1,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            equippedCongPhapIds = listOf("vk_bat_doan_cam"),
            cultivationProgress = 150.0
        )
        assertEquals(MartialType.CONG_PHAP, GameCatalog.martialArtById("vk_bat_doan_cam")?.type)
        assertEquals(MajorRealm.PHAM_TRAN, GameFormulas.maxSupportedRealmForEquippedMartial(nhatPhamState))
        assertFalse(GameFormulas.breakthroughPreview(nhatPhamState).canBreakthrough)

        // Switching to Nhị Phẩm unlocks Minh Kình breakthrough
        val nhiPhamState = nhatPhamState.copy(
            ownedMartialArts = nhatPhamState.ownedMartialArts + ("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet")),
            equippedCongPhapIds = listOf("cp_duong_sinh_quyet")
        )
        assertEquals(MajorRealm.MINH_KINH, GameFormulas.maxSupportedRealmForEquippedMartial(nhiPhamState))
        assertTrue(GameFormulas.breakthroughPreview(nhiPhamState).canBreakthrough)

        // Minh Kình Đỉnh Phong requires Tam Phẩm+ to break into Ám Kình (with core tier 1 < 3)
        val minhKinhBlocked = nhiPhamState.copy(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.DINH_PHONG,
            coreMartialTier = 1,
            cultivationProgress = 500.0
        )
        assertFalse(GameFormulas.breakthroughPreview(minhKinhBlocked).canBreakthrough)

        val amKinhReady = minhKinhBlocked.copy(
            ownedMartialArts = minhKinhBlocked.ownedMartialArts + ("cp_hoang_sa_am_kinh" to OwnedMartialArt("cp_hoang_sa_am_kinh")),
            equippedCongPhapIds = listOf("cp_hoang_sa_am_kinh")
        )
        assertEquals(MajorRealm.AM_KINH, GameFormulas.maxSupportedRealmForEquippedMartial(amKinhReady))
        assertTrue(GameFormulas.breakthroughPreview(amKinhReady).canBreakthrough)

        // Monthly tuition & expanded catalogs sanity check
        assertEquals(3_000L, GameCatalog.SECT_MONTHLY_TUITION_BASE)
        assertEquals(9_000L, GameCatalog.SECT_PRACTICE_COST_COPPER)
        assertEquals(3, GameCatalog.MAX_TUITION_DEBT_MONTHS)
        assertTrue(GameCatalog.businesses.size >= 10)
        assertEquals(MajorRealm.entries.size, GameCatalog.foods.map { it.minRealm }.toSet().size)
        assertEquals(MajorRealm.entries.size, GameCatalog.equipments.map { it.minRealm }.toSet().size)
        assertEquals(MajorRealm.entries.size, GameCatalog.villageJobs.map { it.minRealm }.toSet().size)

        // All 10 MartialGrades & all 3 MartialTypes exist
        assertEquals(MartialGrade.entries.size, GameCatalog.martialArts.map { it.grade }.toSet().size)
        assertEquals(MartialType.entries.toSet(), GameCatalog.martialArts.map { it.type }.toSet())
        GameCatalog.martialSets.forEach { set ->
            assertTrue(set.martialArtIds.all { GameCatalog.martialArtById(it) != null })
        }

        // All 7 equipment sets have all 7 equipment slots covered
        assertEquals(7, GameCatalog.equipmentSets.size)
        GameCatalog.equipmentSets.forEach { setDef ->
            val slots = GameCatalog.equipments.filter { it.setId == setDef.id }.map { it.slot }.toSet()
            assertEquals(EquipmentSlot.entries.size, slots.size)
        }

        // All 10 soil levels have seeds & all villageJob bonus IDs exist in GameCatalog
        assertEquals((1..10).toSet(), GameCatalog.seeds.map { it.requiredSoilLevel }.toSet())
        GameCatalog.seeds.forEach { seed ->
            val sell = GameCatalog.seedSellPriceCopper(seed)
            assertTrue(sell in 1L until seed.seedPriceCopper)
        }
        GameCatalog.villageJobs.forEach { job ->
            job.rewardConsumableId?.let { assertNotNull(GameCatalog.consumableById(it)) }
            job.rewardSeedId?.let { assertNotNull(GameCatalog.seedById(it)) }
        }

        // Dynamic primary cultivation action labels & Phàm Trần Rèn Luyện costs + Võ Quán buff
        assertEquals("Rèn Luyện", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.PHAM_TRAN))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.MINH_KINH))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.AM_KINH))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.TONG_SU))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.DAI_TONG_SU))
        assertEquals("Chu Thiên", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.HAU_THIEN))
        assertEquals("Chu Thiên", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.TIEN_THIEN))

        val phamStats = GameFormulas.computeStats(nhatPhamState)
        assertEquals(0.0, phamStats.cycleStaminaCost, 0.0001)
        assertEquals(2.0, phamStats.cycleYieldEstimate, 0.0001) // 1.0 base + 1.0 Võ Quán Cấp 1 buff
        val rank5Stats = GameFormulas.computeStats(nhatPhamState.copy(sectRank = 5))
        assertEquals(6.0, rank5Stats.cycleYieldEstimate, 0.0001) // 1.0 base + 5.0 Võ Quán Cấp 5 buff
        val unjoinedOrExpelledStats = GameFormulas.computeStats(nhatPhamState.copy(hasJoinedSect = false))
        assertEquals(1.0, unjoinedOrExpelledStats.cycleYieldEstimate, 0.0001)
    }

    @Test
    fun voQuanTenRanksAndManualSpecialization_areAccurate() {
        assertEquals(10, GameCatalog.sectRanks.size)
        assertEquals("Ký Danh Đệ Tử", GameCatalog.sectRankDef(1).title)
        assertEquals("Quán Chủ", GameCatalog.sectRankDef(10).title)

        for (rank in 1..5) {
            val cur = GameCatalog.sectRankDef(rank).monthlyTuitionCopper
            val next = GameCatalog.sectRankDef(rank + 1).monthlyTuitionCopper
            assertTrue(cur > 0L)
            assertTrue(next > cur)
        }
        assertTrue(GameCatalog.sectRankDef(6).monthlyTuitionCopper > 0L)

        for (rank in 7..9) {
            val tier = GameCatalog.sectRankDef(rank)
            assertEquals(0L, tier.monthlyTuitionCopper)
            assertTrue(tier.monthlyStipendCopper > 0L)
            assertTrue(tier.rewardConsumableIds.any { (id, _) -> GameCatalog.consumableById(id)?.isPreciousMeat == true })
            assertTrue(tier.rewardConsumableIds.all { (id, _) -> GameCatalog.consumableById(id) != null })
        }

        assertEquals(1, GameFormulas.calculateSectRankForContribution(0.0))
        assertEquals(2, GameFormulas.calculateSectRankForContribution(60.0))
        assertEquals(10, GameFormulas.calculateSectRankForContribution(2_600.0))
        assertTrue(GameCatalog.businessById("biz_vo_quan")?.isSectEstate == true)

        GameCatalog.martialArts.forEach { art ->
            val sb = art.statBonus
            val nonZeroStats = listOf(sb.lucDao, sb.thanPhap, sb.thePhach, sb.ngoTinh, sb.canCo).count { it > 0 }
            assertTrue("Manual ${art.id} has $nonZeroStats stats", nonZeroStats in 1..2)
        }
    }

    @Test
    fun offlineCatchup_advancesAgeFarmIncomeSatietyAndStopsAtLifespanCap() {
        val firstJob = GameCatalog.villageJobs.first()
        val firstSeed = GameCatalog.seeds.first()
        val basePlots = defaultFarmPlots().toMutableList()
        basePlots[0] = basePlots[0].copy(plantedSeedId = firstSeed.id, elapsedSeconds = 0.0)

        val startMs = 1_000_000L
        val state = GameState(
            totalCopper = 500L,
            satiety = 100.0,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            isCultivating = true,
            cycleElapsedSec = 0.0,
            hp = 150.0,
            maxHp = 150.0,
            plots = basePlots,
            activeJob = ActiveJob(jobId = firstJob.id, elapsedSeconds = 0.0),
            businessLevels = mapOf("biz_tea_stall" to 1),
            lastUpdatedEpochMs = startMs
        )

        // Advance 240 seconds = 10 in-game days
        val (caughtUp, effectiveSec) = GameRepository.applyOfflineCatchup(state, startMs + 240_000L)
        assertEquals(240.0, effectiveSec, 0.0001)
        assertEquals(10.0, caughtUp.inGameElapsedDays, 0.0001)
        assertFalse(caughtUp.isDeceased)
        // Satiety decays 10/day -> 100 - 10 * 10 = 0
        assertEquals(0.0, caughtUp.satiety, 0.0001)
        // Farm plot advanced up to growSeconds
        assertEquals(minOf(firstSeed.growSeconds, 240.0), caughtUp.plots[0].elapsedSeconds, 0.0001)
        // Pending business income: biz_tea_stall = 15/sec * 240 = 3600 copper
        assertEquals(15.0 * 240.0, caughtUp.pendingBusinessCopper, 0.1)
        // 1 cycle completed offline (since effectiveSec = 240s >= 9s)
        assertEquals(1, caughtUp.totalCyclesCompleted)
        assertTrue(caughtUp.cultivationProgress > 0.0)
        // Job completed if 240s >= durationSeconds
        if (240.0 >= firstJob.durationSeconds) {
            assertEquals(null, caughtUp.activeJob)
            assertEquals(500L + firstJob.rewardCopper, caughtUp.totalCopper)
        }

        // Approaching lifespan cap (only 5 game days left = 120s)
        val maxDays = GameFormulas.maxLifespanElapsedDays(state)
        val nearDeath = state.copy(
            inGameElapsedDays = maxDays - 5.0,
            pendingBusinessCopper = 0.0,
            lastUpdatedEpochMs = startMs
        )
        val (deceasedState, usedDeathSec) = GameRepository.applyOfflineCatchup(nearDeath, startMs + 600_000L)
        assertTrue(deceasedState.isDeceased)
        assertFalse(deceasedState.isCultivating)
        assertFalse(deceasedState.autoCultivate)
        assertEquals(null, deceasedState.activeJob)
        assertEquals(120.0, usedDeathSec, 0.001)
        assertEquals(maxDays, deceasedState.inGameElapsedDays, 0.0001)
        assertEquals(80, GameFormulas.calendarInfo(deceasedState).ageYears)
    }

    @Test
    fun banMenhNineSlotsTenTierMasteryKhaiMachAndTenLevelEstate_workCorrectly() {
        // 1. Khai Mạch gating
        val joinedOnly = GameState(hasJoinedSect = true, hasCompletedKhaiMach = false)
        assertFalse(joinedOnly.isQiBloodUnlocked)
        assertEquals(RealmResourceType.LOCKED, joinedOnly.activeResourceType)
        val unlocked = joinedOnly.copy(hasCompletedKhaiMach = true)
        assertTrue(unlocked.isQiBloodUnlocked)
        assertEquals(RealmResourceType.QI_BLOOD, unlocked.activeResourceType)

        // 2. 10-tier mastery (Tầng 1..9 + Tầng 10 Viên Mãn)
        assertEquals("Tầng 1", GameFormulas.masteryStage(0.0).label)
        assertEquals("Tầng 9", GameFormulas.masteryStage(850.0).label)
        val mastered = GameFormulas.masteryStage(1000.0)
        assertTrue(mastered.isMastered)
        assertEquals("Tầng 10 • Viên Mãn", mastered.label)

        // 3. Cửu Tiêu Thập Tuyệt Quyết & 9 slots (3 + 4 + 2)
        assertEquals(3, GameCatalog.MAX_CONG_PHAP_SLOTS)
        assertEquals(4, GameCatalog.MAX_VO_KY_SLOTS)
        assertEquals(2, GameCatalog.MAX_BI_THUAT_SLOTS)
        val coreTier1 = GameCatalog.coreMartialDefForTier(1)
        val coreTier9 = GameCatalog.coreMartialDefForTier(9)
        assertTrue(coreTier9.baseCycleYield > coreTier1.baseCycleYield)

        val minhKinhCore = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            coreMartialTier = 4,
            equippedBiThuatIds = listOf("bt_tuc_tinh_phap", "bt_huyen_linh_cam_ngoc"),
            ownedMartialArts = mapOf(
                "bt_tuc_tinh_phap" to OwnedMartialArt("bt_tuc_tinh_phap", 100.0),
                "bt_huyen_linh_cam_ngoc" to OwnedMartialArt("bt_huyen_linh_cam_ngoc", 200.0)
            )
        )
        assertTrue(GameFormulas.isCoreBanMenhActive(minhKinhCore))
        assertEquals(MajorRealm.AM_KINH, GameFormulas.maxSupportedRealmForEquippedMartial(minhKinhCore))
        assertEquals(
            MajorRealm.TIEN_THIEN,
            GameFormulas.maxSupportedRealmForEquippedMartial(minhKinhCore.copy(coreMartialTier = 9))
        )

        // 4. Tiểu Viện 10 cấp
        assertEquals(10, GameCatalog.estateLevels.size)
        val estate1 = GameCatalog.estateLevelDef(1)
        val estate10 = GameCatalog.estateLevelDef(10)
        assertEquals("Lều Tranh", estate1.tierGroup)
        assertEquals("Cửu Tiêu Trạch Viện", estate10.tierGroup)
        val statsEstate10 = GameFormulas.computeStats(GameState(estateLevel = 10))
        assertEquals(estate10.hpRegenBonus, statsEstate10.hpRegenBreakdown.fromEstate, 0.0001)
        assertEquals(estate10.staminaRegenBonus, statsEstate10.staminaRegenBreakdown.fromEstate, 0.0001)
        assertEquals(0.50, statsEstate10.satietyDecayMultiplier, 0.0001)
    }

    @Test
    fun phamTranTwoStages_andNutritionEssenceConversion_workAccurately() {
        // Stage 1: Ngũ Đại Căn Cốt 10/10 + 10 Bạc required to join Võ Quán
        val lowStats = GameState(
            baseStats = StatBlock(10, 10, 9, 10, 10),
            totalCopper = 50_000L
        )
        assertFalse(GameFormulas.hasAllBaseStatsStage1Max(lowStats))
        assertFalse(GameFormulas.canJoinMartialHall(lowStats))

        val lackingSilver = lowStats.copy(baseStats = StatBlock(10, 10, 10, 10, 10), totalCopper = 9_999L)
        assertTrue(GameFormulas.hasAllBaseStatsStage1Max(lackingSilver))
        assertFalse(GameFormulas.canJoinMartialHall(lackingSilver))

        val readyToJoin = lackingSilver.copy(totalCopper = GameCatalog.SECT_ENTRY_FEE_COPPER)
        assertTrue(GameFormulas.canJoinMartialHall(readyToJoin))

        // Stage 1 -> Stage 2 Khai Mạch requires starter manual mastered (1000 XP) + full Khai Mạch set
        val joinedNotMastered = readyToJoin.copy(
            hasJoinedSect = true,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 950.0)),
            ownedKhaiMachItemIds = GameCatalog.khaiMachItems.map { it.id }.toSet()
        )
        assertFalse(GameFormulas.isStarterManualMastered(joinedNotMastered))
        assertFalse(GameFormulas.canActivateKhaiMach(joinedNotMastered))

        val readyForKhaiMach = joinedNotMastered.copy(
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 1000.0))
        )
        assertTrue(GameFormulas.isStarterManualMastered(readyForKhaiMach))
        assertTrue(GameFormulas.canActivateKhaiMach(readyForKhaiMach))

        // Stage 2: 99 nutritionEssence = 1 Khí Huyết, capped at 999
        val conv1 = GameFormulas.applyNutritionEssence(
            currentQiBlood = 0.0,
            currentEssence = 50.0,
            addedEssence = 148.0, // total 198 = 2 * 99
            currentCompressedPeak = 0.0
        )
        assertEquals(2.0, conv1.nextQiBlood, 0.0001)
        assertEquals(0.0, conv1.remainingEssence, 0.0001)
        assertEquals(2, conv1.gainedQiBlood)
        assertEquals(2.0, conv1.nextCompressedPeak, 0.0001)

        val convRemainder = GameFormulas.applyNutritionEssence(
            currentQiBlood = 998.0,
            currentEssence = 40.0,
            addedEssence = 250.0, // only room for +1 (reaches 999 cap, clears leftover essence)
            currentCompressedPeak = 998.0
        )
        assertEquals(999.0, convRemainder.nextQiBlood, 0.0001)
        assertEquals(0.0, convRemainder.remainingEssence, 0.0001)
        assertEquals(1, convRemainder.gainedQiBlood)
        assertEquals(999.0, convRemainder.nextCompressedPeak, 0.0001)
    }

    @Test
    fun satietyStarvation_courtyardBedAndMat_estateAndLibraryGates_workAccurately() {
        // Satiety decay + starvation HP drain after >1 starving day (floored at HP >= 1.0)
        val fedTick = GameFormulas.advanceSatietyAndStarvation(
            satiety = 20.0,
            hp = 100.0,
            starvingDays = 0,
            starvingElapsedSec = 0.0,
            elapsedSec = GameCatalog.REAL_SECONDS_PER_GAME_DAY, // 10/day decay -> 10 remaining
            satietyDecayMultiplier = 1.0
        )
        assertEquals(10.0, fedTick.nextSatiety, 0.0001)
        assertEquals(0, fedTick.nextStarvingDays)
        assertEquals(100.0, fedTick.nextHp, 0.0001)

        // Start starving at 0 satiety for 3 full game days -> drains HP after day 1
        val starveTick = GameFormulas.advanceSatietyAndStarvation(
            satiety = 0.0,
            hp = 50.0,
            starvingDays = 0,
            starvingElapsedSec = 0.0,
            elapsedSec = GameCatalog.REAL_SECONDS_PER_GAME_DAY * 3.0,
            satietyDecayMultiplier = 1.0
        )
        assertEquals(0.0, starveTick.nextSatiety, 0.0001)
        assertEquals(3, starveTick.nextStarvingDays)
        assertEquals(50.0 - 3.0 * GameCatalog.STARVATION_HP_DRAIN_PER_GAME_DAY, starveTick.nextHp, 0.0001)

        // Floor HP at 1.0 during extreme starvation
        val extremeStarve = GameFormulas.advanceSatietyAndStarvation(
            satiety = 0.0,
            hp = 5.0,
            starvingDays = 5,
            starvingElapsedSec = 0.0,
            elapsedSec = GameCatalog.REAL_SECONDS_PER_GAME_DAY * 10.0,
            satietyDecayMultiplier = 1.0
        )
        assertEquals(1.0, extremeStarve.nextHp, 0.0001)

        // Bed rest vs Starvation multiplier (-80% when satiety == 0)
        val restingState = GameState(
            estateLevel = 5,
            satiety = 80.0,
            courtyardActivity = com.example.model.CourtyardActivity.RESTING_ON_BED
        )
        val stats5 = GameFormulas.computeStats(restingState)
        assertEquals(1.0, GameFormulas.effectiveRecoveryMultiplier(restingState), 0.0001)
        assertEquals(
            GameCatalog.BED_REST_HP_BASE_MULT + 4 * GameCatalog.BED_REST_HP_PER_ESTATE_LVL,
            GameFormulas.bedRestHpMultiplier(5),
            0.0001
        )
        assertTrue(
            GameFormulas.effectiveActivityHpRegenPerSec(restingState, stats5) >
                GameFormulas.effectiveActivityHpRegenPerSec(restingState.copy(satiety = 0.0), stats5) * 4.9
        )

        // Estate Level 10 gate: Tông Sư + 1,000 Danh Vọng + 20,000,000 Đồng
        val estate9Blocked = GameState(
            estateLevel = 9,
            majorRealm = MajorRealm.AM_KINH,
            reputation = 500,
            totalCopper = 30_000_000L
        )
        assertFalse(GameFormulas.estateUpgradeCheck(estate9Blocked).first)
        val estate9Ready = estate9Blocked.copy(majorRealm = MajorRealm.TONG_SU, reputation = 1_000)
        assertTrue(GameFormulas.estateUpgradeCheck(estate9Ready).first)

        // Library Floor 10 Forbidden Zone gate: Tiên Thiên Đỉnh Phong + 2,400 Danh Vọng
        assertFalse(GameFormulas.canUnlockLibraryFloor(estate9Ready, 10).first)
        val tienThienPeak = estate9Ready.copy(
            majorRealm = MajorRealm.TIEN_THIEN,
            subRealm = SubRealm.DINH_PHONG,
            reputation = 2_400
        )
        assertTrue(GameFormulas.canUnlockLibraryFloor(tienThienPeak, 10).first)
    }

    @Test
    fun thapTuyetBreakthrough_andMajorRealmTransition_workAccurately() {
        val baseMinhKinh = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.DINH_PHONG,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            cultivationProgress = 500.0,
            baseStats = StatBlock(20, 20, 20, 20, 20),
            coreMartialTier = 2,
            compressedQiBloodPeak = 150.0,
            ownedMartialArts = mapOf(
                "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 1000.0),
                "cp_cuong_thach_cong" to OwnedMartialArt("cp_cuong_thach_cong", 1000.0)
            ),
            equippedCongPhapIds = listOf("cp_cuong_thach_cong"),
            consumables = mapOf("pill_ngung_am_pha_canh" to 1)
        )

        // Without pill -> cannot break into Thập Tuyệt
        val missingPill = baseMinhKinh.copy(consumables = emptyMap())
        assertFalse(GameFormulas.thapTuyetBreakthroughPreview(missingPill).canBreakthrough)
        assertEquals(null, GameFormulas.executeBreakthrough(missingPill, targetThapTuyet = true))

        // With all conditions met -> breaks into Minh Kình Thập Tuyệt (+4 stats & +20% maxHp, consumes 1 pill)
        val ttPreview = GameFormulas.thapTuyetBreakthroughPreview(baseMinhKinh)
        assertTrue(ttPreview.canBreakthrough)
        assertEquals("Minh Kình Thập Tuyệt", ttPreview.nextTitle)

        val ttResult = GameFormulas.executeBreakthrough(baseMinhKinh, targetThapTuyet = true)
        assertNotNull(ttResult)
        val ttState = ttResult!!.first
        assertEquals(SubRealm.THAP_TUYET, ttState.subRealm)
        assertEquals(24, ttState.baseStats.lucDao)
        assertEquals(0, ttState.consumables["pill_ngung_am_pha_canh"] ?: 0)
        assertEquals(24, GameFormulas.computeStats(ttState).statCap)

        // Breaking from THAP_TUYET -> next major realm Ám Kình Hạ grants +6 stats (instead of +4)
        val readyForAmKinh = ttState.copy(
            cultivationProgress = GameFormulas.breakthroughRequirement(MajorRealm.MINH_KINH, SubRealm.THAP_TUYET),
            ownedMartialArts = ttState.ownedMartialArts + ("cp_hoang_sa_am_kinh" to OwnedMartialArt("cp_hoang_sa_am_kinh", 0.0)),
            equippedCongPhapIds = listOf("cp_hoang_sa_am_kinh")
        )
        val amKinhResult = GameFormulas.executeBreakthrough(readyForAmKinh, targetThapTuyet = false)
        assertNotNull(amKinhResult)
        val amKinhState = amKinhResult!!.first
        assertEquals(MajorRealm.AM_KINH, amKinhState.majorRealm)
        assertEquals(SubRealm.HA, amKinhState.subRealm)
        assertEquals(30, amKinhState.baseStats.lucDao)
    }

    @Test
    fun offlineCatchup_bedRest_meditation_tenPlotsCare_andPatronStipends_areAccurate() {
        val startMs = 10_000_000L
        val plots = defaultFarmPlots().toMutableList()
        val seed = GameCatalog.seeds.maxBy { it.growSeconds }
        // Plot 0: watered (60s left, +25%) + fertilized (fert_tro_thao_moc: 120s left, +30% speed, +1 yield)
        // Over 90s offline: first 60s at 1.25 * 1.30 = 1.625x; next 30s at 1.30x -> 60*1.625 + 30*1.30 = 136.5s
        plots[0] = plots[0].copy(
            plantedSeedId = seed.id,
            elapsedSeconds = 0.0,
            waterRemainingSec = 60.0,
            fertilizerId = "fert_tro_thao_moc",
            fertilizerRemainingSec = 120.0
        )
        // Plot 9 (Linh Nhãn, soil 3 -> 1.3x * 2.0x = 2.6x, extra yield = SPIRIT_EYE_EXTRA_YIELD = 2)
        plots[9] = plots[9].copy(
            unlocked = true,
            plantedSeedId = seed.id,
            elapsedSeconds = 0.0
        )
        assertEquals(1, GameFormulas.effectivePlotHarvestYieldBonus(plots[0]))
        assertEquals(GameCatalog.SPIRIT_EYE_EXTRA_YIELD, GameFormulas.effectivePlotHarvestYieldBonus(plots[9]))

        // Case A: Chặng 2 Phàm Trần meditating on Bồ Đoàn
        val phamMatState = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            sectRank = 2,
            stamina = 100.0,
            satiety = 100.0,
            courtyardActivity = com.example.model.CourtyardActivity.MEDITATING_ON_MAT,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 1000.0)),
            equippedCongPhapIds = listOf("vk_bat_doan_cam"),
            plots = plots,
            lastUpdatedEpochMs = startMs
        )
        val (afterMat, _) = GameRepository.applyOfflineCatchup(phamMatState, startMs + 90_000L)
        assertTrue(afterMat.totalCyclesCompleted >= 5)
        assertTrue(afterMat.cultivationProgress > 0.0)
        // Plot 0 piecewise: 60s*(1.25*1.30) + 30s*(1.30) = 97.5 + 39.0 = 136.5s
        assertEquals(minOf(seed.growSeconds, 136.5), afterMat.plots[0].elapsedSeconds, 0.05)
        assertEquals(0.0, afterMat.plots[0].waterRemainingSec, 0.001)
        assertEquals(30.0, afterMat.plots[0].fertilizerRemainingSec, 0.001)
        // Plot 9 Spirit Eye -> 2.6x speed for 90s = 234.0 (clamped at seed.growSeconds)
        assertEquals(minOf(seed.growSeconds, 90.0 * 2.6), afterMat.plots[9].elapsedSeconds, 0.05)

        // Case B: Giáo Đầu Hậu Thiên offline for 1 in-game year (360 days = 8,640 real sec) receives monthly & yearly stipends
        val hauThienGiaoDau = GameState(
            majorRealm = MajorRealm.HAU_THIEN,
            hasJoinedSect = true,
            totalCopper = 0L,
            satiety = 100.0,
            courtyardActivity = com.example.model.CourtyardActivity.RESTING_ON_BED,
            hp = 100.0,
            stamina = 10.0,
            monthlyStipendCooldownSec = 30.0,
            yearlyStipendDaysAccumulated = 0.0,
            lastUpdatedEpochMs = startMs
        )
        val oneGameYearMs = (GameCatalog.DAYS_PER_YEAR * GameCatalog.REAL_SECONDS_PER_GAME_DAY * 1000.0).toLong()
        val (afterYear, _) = GameRepository.applyOfflineCatchup(hauThienGiaoDau, startMs + oneGameYearMs)
        // Should claim at least yearly Gold (25 Gold = 25,000,000) + multiple monthly Gold stipends (2 Gold each)
        assertTrue(afterYear.totalCopper >= 27_000_000L)
        assertTrue((afterYear.consumables["pill_cuu_tieu_can_cot"] ?: 0) >= 1)
        assertTrue((afterYear.consumables["pill_chan_khi"] ?: 0) >= 2)
    }
}
