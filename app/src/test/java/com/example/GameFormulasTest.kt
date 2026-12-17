package com.example

import com.example.data.GameRepository
import com.example.model.ActiveExpedition
import com.example.model.ActiveJob
import com.example.model.CourtyardActivity
import com.example.model.EquipmentSlot
import com.example.model.ExpeditionDropKind
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.ItemRarity
import com.example.model.MajorRealm
import com.example.model.MartialGrade
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.ProfessionProgress
import com.example.model.RealmDefinition
import com.example.model.RealmRegistry
import com.example.model.RealmResourceType
import com.example.model.RealmSystemCategory
import com.example.model.RootStatType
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

        assertEquals("100Tr", GameFormulas.formatCompactGold(100_000_000L))
        assertEquals("100Tr Vàng", GameFormulas.formatCurrencyCompact(100_000_000L * 1_000_000L))
        assertEquals("0.0000000001", GameFormulas.formatRegenRate(0.0000000001))
    }

    @Test
    fun starterState_matchesSpecification() {
        val state = GameState()
        assertEquals(30L, state.totalCopper)
        assertTrue(state.seeds.isEmpty())
        assertEquals(MajorRealm.PHAM_TRAN, state.majorRealm)
        assertEquals(SubRealm.TRONG_1, state.subRealm)
        assertEquals(StatBlock(0.4, 0.4, 0.4, 0.4, 0.4), state.baseStats)
        assertEquals(100.0, state.hp, 0.0001)
        assertEquals(100.0, state.stamina, 0.0001)
        assertEquals(100.0, state.satiety, 0.0001)
        assertEquals(0.0, state.cultivationProgress, 0.0001)
        assertEquals(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, state.cultivationMax, 0.0001)
        assertFalse(state.isDeceased)
        assertFalse(state.isQiBloodUnlocked)
        assertEquals(RealmResourceType.LOCKED, state.activeResourceType)

        val stats = GameFormulas.computeStats(state)
        assertEquals(GameCatalog.BASE_HP_REGEN_PER_SEC, stats.hpRegenPerSec, 1e-12)
        assertEquals(GameCatalog.BASE_STAMINA_REGEN_PER_SEC, stats.staminaRegenPerSec, 1e-12)
        assertEquals(0.0, stats.combatStats.atk, 0.0001)
        assertEquals(100.0, stats.maxStamina, 0.0001)
        assertEquals(100.0, stats.maxSatiety, 0.0001)
        assertEquals(10.0, stats.statCap, 0.0001)

        // New Game random starter stats fall strictly in [0.2, 0.6]
        repeat(20) { idx ->
            val fresh = GameState.newGame(rng = kotlin.random.Random(idx))
            val b = fresh.baseStats
            listOf(b.lucDao, b.thanPhap, b.thePhach, b.ngoTinh, b.canCo).forEach { v ->
                assertTrue("Starter stat $v out of [0.2, 0.6]", v in 0.2..0.6)
            }
        }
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
        // Nén Khí Huyết chỉ quy đổi Nội Kình, không cộng % vào Ngũ Đại Căn Cốt
        assertEquals(0.0, GameFormulas.activeQiBloodBonusPercent(stateAt999), 0.0001)
        assertEquals(1.0, GameFormulas.convertQiBloodToInternalForce(999.0), 0.00001)
        assertEquals(100.0 / 999.0, GameFormulas.convertQiBloodToInternalForce(100.0), 0.00001)
    }

    @Test
    fun phamTranBaseStats_clampedAt10WithBonusFormat() {
        val state = GameState(
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            pedestalHungManualIds = listOf("vk_bat_doan_cam"),
            baseStats = StatBlock(15.0, 14.0, 13.0, 12.0, 11.0),
            cultivationProgress = 999.0
        )
        val computed = GameFormulas.computeStats(state)
        assertEquals(10.0, computed.base.lucDao, 0.0001)
        assertEquals(10.0, computed.base.thePhach, 0.0001)
        assertEquals(10.0, computed.base.thanPhap, 0.0001)
        assertEquals(10.0, computed.base.ngoTinh, 0.0001)
        assertEquals(10.0, computed.base.canCo, 0.0001)
        assertEquals(0.0, computed.qiBloodPercentBonus, 0.0001)
        assertTrue(computed.totalBonus.lucDao > 0.0) // Only from Bản Mệnh Bậc 1 (not QiBlood)
        assertTrue(computed.totalBonus.thePhach > computed.totalBonus.lucDao) // +Bát Đoạn Cẩm hung on pedestal
        assertEquals(
            "10.0 (+${GameFormulas.formatStatValue(computed.totalBonus.lucDao)})",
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

        // Exact GDD v2.0 exponential caps (10 Trọng: 1x..16.5x, Trọng 1 next realm = 2x Trọng 10 prev realm)
        assertEquals(10.0, GameFormulas.statCapFor(MajorRealm.PHAM_TRAN, SubRealm.TRONG_1), 0.0001)
        assertEquals(10.0, GameFormulas.statCapFor(MajorRealm.MINH_KINH, SubRealm.TRONG_1), 0.0001)
        assertEquals(165.0, GameFormulas.statCapFor(MajorRealm.MINH_KINH, SubRealm.TRONG_10), 0.0001)
        assertEquals(330.0, GameFormulas.statCapFor(MajorRealm.AM_KINH, SubRealm.TRONG_1), 0.0001)
        assertEquals(5_445.0, GameFormulas.statCapFor(MajorRealm.AM_KINH, SubRealm.TRONG_10), 0.0001)
        assertEquals(10_890.0, GameFormulas.statCapFor(MajorRealm.TONG_SU, SubRealm.TRONG_1), 0.0001)
        assertEquals(179_685.0, GameFormulas.statCapFor(MajorRealm.TONG_SU, SubRealm.TRONG_10), 0.0001)
        assertEquals(359_370.0, GameFormulas.statCapFor(MajorRealm.DAI_TONG_SU, SubRealm.TRONG_1), 0.0001)
        assertEquals(5_929_605.0, GameFormulas.statCapFor(MajorRealm.DAI_TONG_SU, SubRealm.TRONG_10), 0.0001)
        assertEquals(11_859_210.0, GameFormulas.statCapFor(MajorRealm.HAU_THIEN, SubRealm.TRONG_1), 0.0001)
        assertEquals(195_676_965.0, GameFormulas.statCapFor(MajorRealm.HAU_THIEN, SubRealm.TRONG_10), 0.0001)
        assertEquals(391_353_930.0, GameFormulas.statCapFor(MajorRealm.TIEN_THIEN, SubRealm.TRONG_1), 0.0001)
        assertEquals(6_457_339_845.0, GameFormulas.statCapFor(MajorRealm.TIEN_THIEN, SubRealm.TRONG_10), 0.0001)

        // SubRealms: TRONG_1 -> ... -> TRONG_9 -> (hidden) TRONG_10
        assertEquals(SubRealm.TRONG_2, SubRealm.TRONG_1.next())
        assertEquals(SubRealm.TRONG_7, SubRealm.TRONG_6.next())
        assertTrue(SubRealm.TRONG_7.isCuuCuc)
        assertTrue(SubRealm.TRONG_8.isCuuCuc)
        assertTrue(SubRealm.TRONG_9.isCuuCuc)
        assertEquals(null, SubRealm.TRONG_9.next(includeHidden = false))
        assertEquals(SubRealm.TRONG_10, SubRealm.TRONG_9.next(includeHidden = true))
        assertTrue(SubRealm.TRONG_10.isHiddenExtreme)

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
                        baseStatCap = 100.0,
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
        assertEquals(2 * 15L + 80_000L, computed.passiveIncomePerSecCopper)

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
        // Bát Đoạn Cẩm mastered (MASTERY_MAX_XP = 100B) while NOT hung -> +3 Thể Phách, +0.02/s HP regen permanently
        val unequippedMastered = GameState(
            baseStats = StatBlock(1.0, 1.0, 1.0, 1.0, 1.0),
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP)),
            pedestalHungManualIds = emptyList()
        )
        val statsUnequipped = GameFormulas.computeStats(unequippedMastered)
        assertEquals(0.0, statsUnequipped.totalBonus.lucDao, 0.0001)
        assertEquals(3.0, statsUnequipped.totalBonus.thePhach, 0.0001)
        // Base 0.0000000001 + 0.02 martial permanent (fromRealm is 0.0)
        assertEquals(GameCatalog.BASE_HP_REGEN_PER_SEC + 0.02, statsUnequipped.hpRegenPerSec, 1e-12)
        assertTrue("vk_bat_doan_cam" in statsUnequipped.permanentMasterySummary.masteredArtIds)

        // Same mastered manual also present in pedestalHungManualIds -> normalized out & must NOT double-count stats
        val stillEquippedMastered = unequippedMastered.copy(pedestalHungManualIds = listOf("vk_bat_doan_cam"))
        val statsEquipped = GameFormulas.computeStats(stillEquippedMastered)
        assertEquals(statsUnequipped.totalBonus, statsEquipped.totalBonus)
        assertEquals(statsUnequipped.hpRegenPerSec, statsEquipped.hpRegenPerSec, 0.0001)

        // Complete entire Bộ Thanh Phong Nhập Môn (3 manuals all at MASTERY_MAX_XP) -> activates Set Bonus
        val fullSetState = GameState(
            baseStats = StatBlock(1.0, 1.0, 1.0, 1.0, 1.0),
            ownedMartialArts = mapOf(
                "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP),
                "cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet", GameFormulas.MASTERY_MAX_XP),
                "vk_thai_to_quyen" to OwnedMartialArt("vk_thai_to_quyen", GameFormulas.MASTERY_MAX_XP)
            )
        )
        val setStats = GameFormulas.computeStats(fullSetState)
        assertTrue("set_thanh_phong" in setStats.permanentMasterySummary.completedSetIds)
        assertEquals(5.0, setStats.martialSetTotalStatsBonusPct, 0.0001)
        assertEquals(10.0, setStats.cultivationSpeedBonusPct, 0.0001)
        assertEquals(10.0, setStats.maxHpPercentBonus, 0.0001)
        // Pre-set: (LĐ=8, TPh=6, TP=1, CC=7, NT=1) * 1.05 -> bonus over base 1.0
        assertEquals(7.4, setStats.totalBonus.lucDao, 0.0001)
        assertEquals(5.3, setStats.totalBonus.thePhach, 0.0001)
        assertEquals(0.05, setStats.totalBonus.thanPhap, 0.0001)
        assertEquals(6.35, setStats.totalBonus.canCo, 0.0001)
        assertEquals(0.05, setStats.totalBonus.ngoTinh, 0.0001)
    }

    @Test
    fun equipmentSetBonuses2467AndRegenBreakdown_areAccurate() {
        // 2 pieces of Bộ Thanh Phong: eq_wp_bamboo (+3 LĐ) + eq_hm_cloth (+3 NT, +15 HP)
        // 2-piece set bonus: +2 LĐ, +2 TPh
        val twoPieces = GameState(
            baseStats = StatBlock(1.0, 1.0, 1.0, 1.0, 1.0),
            equippedBySlot = mapOf(
                EquipmentSlot.VU_KHI to "eq_wp_bamboo",
                EquipmentSlot.MU to "eq_hm_cloth"
            )
        )
        val stats2 = GameFormulas.computeStats(twoPieces)
        assertEquals(1, stats2.activeEquipmentSets.size)
        assertEquals(2, stats2.activeEquipmentSets.first().equippedCount)
        assertEquals(5.0, stats2.totalBonus.lucDao, 0.0001) // 3 + 2
        assertEquals(2.0, stats2.totalBonus.thePhach, 0.0001) // 0 + 2
        assertEquals(0.0, stats2.totalBonus.thanPhap, 0.0001)
        assertEquals(0.0, stats2.totalBonus.canCo, 0.0001)
        assertEquals(3.0, stats2.totalBonus.ngoTinh, 0.0001)
        assertEquals(0.0, stats2.hpRegenBreakdown.fromEquipmentSet, 0.0001)

        // 4 pieces: add eq_ar_cloth (+2 TPh, +25 HP, +0.02/s HP regen) + eq_pt_cloth (+3 TP, +15 Stam)
        // 4-piece set bonus: +35 maxHP, +0.04/s HP regen
        val fourPieces = twoPieces.copy(
            equippedBySlot = twoPieces.equippedBySlot + mapOf(
                EquipmentSlot.AO to "eq_ar_cloth",
                EquipmentSlot.QUAN to "eq_pt_cloth"
            )
        )
        val stats4 = GameFormulas.computeStats(fourPieces)
        assertEquals(4, stats4.activeEquipmentSets.first().equippedCount)
        assertEquals(GameCatalog.BASE_HP_REGEN_PER_SEC, stats4.hpRegenBreakdown.base, 1e-12)
        assertEquals(0.02, stats4.hpRegenBreakdown.fromEquipment, 0.0001)
        assertEquals(0.04, stats4.hpRegenBreakdown.fromEquipmentSet, 0.0001)
        assertEquals(0.0, stats4.hpRegenBreakdown.fromRealm, 0.0001)
        assertEquals(GameCatalog.BASE_HP_REGEN_PER_SEC + 0.02 + 0.04, stats4.hpRegenPerSec, 1e-12)
        assertEquals(stats4.hpRegenBreakdown.total, stats4.hpRegenPerSec, 1e-12)

        // 6 pieces: add eq_bt_straw (+2 TP, +15 Stam, +0.02/s Stam) + eq_ac_wood (+3 CC, +0.03/s Stam)
        // 6-piece set bonus: +4 all 5 stats, +25 Stam, +0.05/s Stam regen
        val sixPieces = fourPieces.copy(
            equippedBySlot = fourPieces.equippedBySlot + mapOf(
                EquipmentSlot.GIAY to "eq_bt_straw",
                EquipmentSlot.PHU_KIEN to "eq_ac_wood"
            )
        )
        val stats6 = GameFormulas.computeStats(sixPieces)
        assertEquals(6, stats6.activeEquipmentSets.first().equippedCount)
        assertEquals(9.0, stats6.totalBonus.lucDao, 0.0001)
        assertEquals(8.0, stats6.totalBonus.thePhach, 0.0001)
        assertEquals(9.0, stats6.totalBonus.thanPhap, 0.0001)
        assertEquals(7.0, stats6.totalBonus.canCo, 0.0001)
        assertEquals(7.0, stats6.totalBonus.ngoTinh, 0.0001)
        assertEquals(GameCatalog.BASE_STAMINA_REGEN_PER_SEC, stats6.staminaRegenBreakdown.base, 1e-12)
        assertEquals(0.05, stats6.staminaRegenBreakdown.fromEquipment, 0.0001)
        assertEquals(0.05, stats6.staminaRegenBreakdown.fromEquipmentSet, 0.0001)
        assertEquals(0.0, stats6.staminaRegenBreakdown.fromRealm, 0.0001)
        assertEquals(GameCatalog.BASE_STAMINA_REGEN_PER_SEC + 0.05 + 0.05, stats6.staminaRegenPerSec, 1e-12)
        assertEquals(stats6.staminaRegenBreakdown.total, stats6.staminaRegenPerSec, 1e-12)

        // 7 pieces: add eq_gt_thanh_phong (+3 LĐ, +0.02/s Stam)
        // 7-piece set bonus: +3 all 5 stats, +30 maxHP, +0.04/s HP regen
        val sevenPieces = sixPieces.copy(
            equippedBySlot = sixPieces.equippedBySlot + (EquipmentSlot.GANG_TAY to "eq_gt_thanh_phong")
        )
        val stats7 = GameFormulas.computeStats(sevenPieces)
        assertEquals(7, stats7.activeEquipmentSets.first().equippedCount)
        assertEquals(15.0, stats7.totalBonus.lucDao, 0.0001)
        assertEquals(11.0, stats7.totalBonus.thePhach, 0.0001)
        assertEquals(12.0, stats7.totalBonus.thanPhap, 0.0001)
        assertEquals(10.0, stats7.totalBonus.canCo, 0.0001)
        assertEquals(10.0, stats7.totalBonus.ngoTinh, 0.0001)
    }

    @Test
    fun farmNinePlotsAndUnifiedSpiritEyeRitual_areAccurate() {
        val fresh = GameState()
        assertEquals(9, fresh.plots.size)
        assertEquals(9, GameCatalog.TOTAL_FARM_PLOTS)
        assertEquals(1, fresh.plots.count { it.unlocked })
        assertEquals(9, GameCatalog.plotUnlockCosts.size)
        assertTrue(GameCatalog.plotUnlockCosts[1] > 0L)
        assertEquals(10, GameCatalog.MAX_SOIL_LEVEL)
        assertFalse(fresh.isFarmUnifiedSpiritEye)
        assertFalse(GameFormulas.canUnifyNinePlots(fresh))

        for (lvl in 1..9) {
            assertTrue(GameCatalog.soilUpgradeCost(lvl) > 0L)
        }
        assertEquals(0L, GameCatalog.soilUpgradeCost(10))

        assertEquals(1.0, GameCatalog.soilSpeedMultiplier(1), 0.0001)
        assertEquals(0, GameCatalog.soilYieldBonus(3))
        assertEquals(1, GameCatalog.soilYieldBonus(4))
        assertEquals(2, GameCatalog.soilYieldBonus(7))
        assertEquals(3, GameCatalog.soilYieldBonus(10))
        assertEquals(2.35, GameFormulas.effectivePlotSpeedMultiplier(fresh.plots[0].copy(soilLevel = 10)), 0.0001)
        assertEquals(135, GameCatalog.soilSpeedBonusPercent(10))

        val defaults = defaultFarmPlots()
        assertEquals(9, defaults.size)
        assertTrue(defaults[0].unlocked)
        assertFalse(defaults[1].unlocked)
        assertFalse(defaults[2].unlocked)
        assertFalse(defaults[8].unlocked)
        assertEquals(1, defaults[0].soilLevel)

        // All 9 plots soil 10 + Tiên Thiên Trọng 10 unlocks Cửu Điền Quy Nhất
        val allSoil10 = defaults.map { it.copy(unlocked = true, soilLevel = 10) }
        val notPeakYet = fresh.copy(
            majorRealm = MajorRealm.TIEN_THIEN,
            subRealm = SubRealm.TRONG_9,
            plots = allSoil10
        )
        assertFalse(GameFormulas.canUnifyNinePlots(notPeakYet))

        val readyToUnify = notPeakYet.copy(subRealm = SubRealm.TRONG_10)
        assertTrue(GameFormulas.canUnifyNinePlots(readyToUnify))

        val unifiedSpeed = GameFormulas.effectivePlotSpeedMultiplier(allSoil10[0], isUnifiedSpiritEye = true)
        assertEquals(2.35 * GameCatalog.UNIFIED_SPIRIT_EYE_SPEED_MULTIPLIER, unifiedSpeed, 0.0001)

        val immortalSeed = GameCatalog.seedById("seed_tien_thao_tu_tien")!!
        assertTrue(immortalSeed.isImmortalHerb)
        val yieldUnified = GameFormulas.calculateFarmHarvestQty(
            seed = immortalSeed,
            plot = allSoil10[0],
            isUnifiedSpiritEye = true,
            rng = kotlin.random.Random(1)
        )
        assertTrue(yieldUnified >= (immortalSeed.yieldMin + 3) * GameCatalog.UNIFIED_SPIRIT_EYE_YIELD_MULTIPLIER)
    }

    @Test
    fun martialGradeCapAndExpandedTownCatalog_workCorrectly() {
        // Nhất Phẩm (Bát Đoạn Cẩm) supports up to Phàm Trần -> blocks breaking through to Minh Kình
        val nhatPhamState = GameState(
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            sectRank = 1,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            pedestalHungManualIds = listOf("vk_bat_doan_cam"),
            cultivationProgress = 250.0
        )
        assertEquals(MartialType.CONG_PHAP, GameCatalog.martialArtById("vk_bat_doan_cam")?.type)
        assertEquals(MajorRealm.PHAM_TRAN, GameFormulas.maxSupportedRealmForMartial(nhatPhamState))
        assertFalse(GameFormulas.breakthroughPreview(nhatPhamState).canBreakthrough)

        // Acquiring Nhị Phẩm unlocks Minh Kình breakthrough
        val nhiPhamState = nhatPhamState.copy(
            ownedMartialArts = nhatPhamState.ownedMartialArts + ("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet"))
        )
        assertEquals(MajorRealm.MINH_KINH, GameFormulas.maxSupportedRealmForMartial(nhiPhamState))
        assertTrue(GameFormulas.breakthroughPreview(nhiPhamState).canBreakthrough)

        // Minh Kình Cửu Trọng requires Tam Phẩm+ to break into Ám Kình (with core tier 1 < 3)
        val minhKinhBlocked = nhiPhamState.copy(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.TRONG_9,
            coreMartialTier = 1,
            cultivationProgress = 15_000.0
        )
        assertFalse(GameFormulas.breakthroughPreview(minhKinhBlocked).canBreakthrough)

        val amKinhReady = minhKinhBlocked.copy(
            ownedMartialArts = minhKinhBlocked.ownedMartialArts + ("cp_hoang_sa_am_kinh" to OwnedMartialArt("cp_hoang_sa_am_kinh"))
        )
        assertEquals(MajorRealm.AM_KINH, GameFormulas.maxSupportedRealmForMartial(amKinhReady))
        assertTrue(GameFormulas.breakthroughPreview(amKinhReady).canBreakthrough)

        // Monthly tuition & expanded catalogs sanity check
        assertEquals(10_000L, GameCatalog.SECT_MONTHLY_TUITION_BASE)
        assertEquals(25_000L, GameCatalog.SECT_PRACTICE_COST_COPPER)
        assertEquals(3, GameCatalog.MAX_TUITION_DEBT_MONTHS)
        assertTrue(GameCatalog.businesses.size >= 10)
        assertEquals(MajorRealm.entries.size, GameCatalog.foods.map { it.minRealm }.toSet().size)
        assertEquals(MajorRealm.entries.size, GameCatalog.equipments.map { it.minRealm }.toSet().size)
        assertEquals(5, GameCatalog.villageJobs.size)
        assertEquals(RootStatType.entries.toSet(), GameCatalog.villageJobs.map { it.statType }.toSet())

        // All 10 MartialGrades & all 3 MartialTypes exist
        assertEquals(MartialGrade.entries.size, GameCatalog.martialArts.map { it.grade }.toSet().size)
        assertEquals(MartialType.entries.toSet(), GameCatalog.martialArts.map { it.type }.toSet())
        GameCatalog.martialSets.forEach { set ->
            assertTrue(set.martialArtIds.all { GameCatalog.martialArtById(it) != null })
        }

        // All 9 equipment sets (1 starter evolving + 8 shop sets) have all 7 equipment slots covered
        assertEquals(9, GameCatalog.equipmentSets.size)
        GameCatalog.equipmentSets.forEach { setDef ->
            val slots = GameCatalog.equipments.filter { it.setId == setDef.id }.map { it.slot }.toSet()
            assertEquals(EquipmentSlot.entries.size, slots.size)
        }

        // All 10 soil levels have seeds & Martial Hall 90s cycle constants
        assertEquals((1..10).toSet(), GameCatalog.seeds.map { it.requiredSoilLevel }.toSet())
        GameCatalog.seeds.forEach { seed ->
            val sell = GameCatalog.seedSellPriceCopper(seed)
            assertTrue(sell in 1L until seed.seedPriceCopper)
        }
        assertEquals(90.0, GameCatalog.SECT_MONTH_COOLDOWN_SEC, 0.0001)
        assertEquals(10.0, GameCatalog.SECT_EXAM_DURATION_SEC, 0.0001)
        assertEquals(10.0, GameCatalog.SECT_PRACTICE_CONTRIB_GAIN, 0.0001)

        // Dynamic primary cultivation action labels & Phàm Trần Rèn Luyện costs + Võ Quán buff (0.4 * rank)
        assertEquals("Rèn Luyện", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.PHAM_TRAN))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.MINH_KINH))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.AM_KINH))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.TONG_SU))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.DAI_TONG_SU))
        assertEquals("Chu Thiên", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.HAU_THIEN))
        assertEquals("Chu Thiên", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.TIEN_THIEN))

        val phamStats = GameFormulas.computeStats(nhatPhamState)
        assertEquals(0.0, phamStats.cycleStaminaCost, 0.0001)
        assertEquals(1.4, phamStats.cycleYieldEstimate, 0.0001) // 1.0 base + 0.4 Võ Quán Cấp 1 buff
        val rank5Stats = GameFormulas.computeStats(nhatPhamState.copy(sectRank = 5))
        assertEquals(3.0, rank5Stats.cycleYieldEstimate, 0.0001) // 1.0 base + 2.0 Võ Quán Cấp 5 buff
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
            val nonZeroStats = listOf(sb.lucDao, sb.thanPhap, sb.thePhach, sb.ngoTinh, sb.canCo).count { it > 0.0 }
            val expectedRange = when (art.rarity.tier) {
                in 1..3 -> 1..1
                in 4..6 -> 2..2
                in 7..9 -> 3..3
                else -> 4..5
            }
            assertTrue(
                "Manual ${art.id} (${art.rarity.displayName}) has $nonZeroStats stats, expected $expectedRange",
                nonZeroStats in expectedRange
            )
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

        // Advance 48 seconds -> offline aging is 15% speed: (48 / 24) * 0.15 = 0.3 game days
        val (caughtUp, effectiveSec) = GameRepository.applyOfflineCatchup(state, startMs + 48_000L)
        assertEquals(48.0, effectiveSec, 0.0001)
        assertEquals(0.3, caughtUp.inGameElapsedDays, 0.0001)
        assertFalse(caughtUp.isDeceased)
        // Satiety decays 100/3 per game day across 2 real-day-equivalents -> 100 - 2 * (100/3) = 33.33 (>= 30% -> 1.0x speed)
        assertEquals(100.0 - 2.0 * GameCatalog.SATIETY_DECAY_PER_GAME_DAY, caughtUp.satiety, 0.0001)
        // Farm plot advanced up to growSeconds
        assertEquals(minOf(firstSeed.growSeconds, 48.0), caughtUp.plots[0].elapsedSeconds, 0.0001)
        // Pending business income: biz_tea_stall = 15/sec * 48 = 720 copper
        assertEquals(15.0 * 48.0, caughtUp.pendingBusinessCopper, 0.1)
        // 1 cycle completed offline (since effectiveSec = 48s >= 9s)
        assertEquals(1, caughtUp.totalCyclesCompleted)
        assertTrue(caughtUp.cultivationProgress > 0.0)
        // Job completed: grants wage + corresponding root stat + profession XP (NO rep/consumables/seeds)
        if (48.0 >= firstJob.durationSeconds) {
            assertEquals(null, caughtUp.activeJob)
            assertEquals(500L + 1L, caughtUp.totalCopper)
            assertEquals(state.baseStats.lucDao + 0.1, caughtUp.baseStats.lucDao, 0.0001)
            assertEquals(1.0, caughtUp.professions[firstJob.id]?.xp ?: 0.0, 0.0001)
            assertEquals(state.reputation, caughtUp.reputation)
            assertEquals(state.consumables, caughtUp.consumables)
            assertEquals(state.seeds, caughtUp.seeds)
        }

        // Approaching lifespan cap: offline aging NEVER kills and stops >= 1.0 year (360 days) before death
        val maxDays = GameFormulas.maxLifespanElapsedDays(state)
        val bufferTargetDays = maxDays - GameCatalog.OFFLINE_MIN_LIFESPAN_BUFFER_DAYS
        val nearCap = state.copy(
            inGameElapsedDays = bufferTargetDays - 1.0,
            pendingBusinessCopper = 0.0,
            lastUpdatedEpochMs = startMs
        )
        val (cappedState, _) = GameRepository.applyOfflineCatchup(nearCap, startMs + 600_000L)
        assertFalse(cappedState.isDeceased)
        assertEquals(bufferTargetDays, cappedState.inGameElapsedDays, 0.0001)

        // Even if player logged out with < 1.0 year remaining, offline catchup never advances age past start or causes death
        val alreadyUnderYear = state.copy(
            inGameElapsedDays = maxDays - 5.0,
            pendingBusinessCopper = 0.0,
            lastUpdatedEpochMs = startMs
        )
        val (safeState, _) = GameRepository.applyOfflineCatchup(alreadyUnderYear, startMs + 600_000L)
        assertFalse(safeState.isDeceased)
        assertEquals(maxDays - 5.0, safeState.inGameElapsedDays, 0.0001)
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

        // 2. 10-level x5 mastery (Cấp 1..9 + Cấp 10 Viên Mãn at 40M EXP)
        assertEquals("Cấp 1", GameFormulas.masteryStage(0.0).label)
        assertEquals("Cấp 2", GameFormulas.masteryStage(100.0).label)
        assertEquals("Cấp 3", GameFormulas.masteryStage(500.0).label)
        assertEquals("Cấp 8", GameFormulas.masteryStage(1_562_500.0).label)
        assertEquals("Cấp 9", GameFormulas.masteryStage(7_812_500.0).label)
        val mastered = GameFormulas.masteryStage(GameFormulas.MASTERY_MAX_XP)
        assertTrue(mastered.isMastered)
        assertEquals("Cấp 10 • Viên Mãn", mastered.label)

        // 3. Cửu Tiêu Thập Tuyệt Quyết 10 tiers & Đài Tự Động Treo slots (1..3=1, 4..7=2, 8..10=3)
        assertEquals(10, GameCatalog.MAX_CORE_MARTIAL_TIER)
        assertEquals(10, GameCatalog.pedestalLevels.size)
        for (lvl in 1..3) assertEquals(1, GameFormulas.pedestalMaxSlotsFor(lvl))
        for (lvl in 4..7) assertEquals(2, GameFormulas.pedestalMaxSlotsFor(lvl))
        for (lvl in 8..10) assertEquals(3, GameFormulas.pedestalMaxSlotsFor(lvl))

        val coreTier1 = GameCatalog.coreMartialDefForTier(1)
        val coreTier10 = GameCatalog.coreMartialDefForTier(10)
        assertTrue(coreTier10.baseCycleYield > coreTier1.baseCycleYield)

        val minhKinhCore = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            coreMartialTier = 4,
            pedestalLevel = 4,
            pedestalHungManualIds = listOf("bt_tuc_tinh_phap", "bt_huyen_linh_cam_ngoc"),
            ownedMartialArts = mapOf(
                "bt_tuc_tinh_phap" to OwnedMartialArt("bt_tuc_tinh_phap", 100.0),
                "bt_huyen_linh_cam_ngoc" to OwnedMartialArt("bt_huyen_linh_cam_ngoc", 200.0)
            )
        )
        assertTrue(GameFormulas.isCoreBanMenhActive(minhKinhCore))
        assertEquals(MajorRealm.AM_KINH, GameFormulas.maxSupportedRealmForMartial(minhKinhCore))
        assertEquals(
            MajorRealm.TIEN_THIEN,
            GameFormulas.maxSupportedRealmForMartial(minhKinhCore.copy(coreMartialTier = 9))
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
            baseStats = StatBlock(10.0, 10.0, 9.5, 10.0, 10.0),
            totalCopper = 50_000L
        )
        assertFalse(GameFormulas.hasAllBaseStatsStage1Max(lowStats))
        assertFalse(GameFormulas.canJoinMartialHall(lowStats))

        val lackingSilver = lowStats.copy(
            baseStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0),
            totalCopper = GameCatalog.SECT_ENTRY_FEE_COPPER - 1L
        )
        assertTrue(GameFormulas.hasAllBaseStatsStage1Max(lackingSilver))
        assertFalse(GameFormulas.canJoinMartialHall(lackingSilver))

        val readyToJoin = lackingSilver.copy(totalCopper = GameCatalog.SECT_ENTRY_FEE_COPPER)
        assertTrue(GameFormulas.canJoinMartialHall(readyToJoin))

        // Stage 1 -> Stage 2 Khai Mạch requires starter manual Cấp 4 Thuần Thục (2,500 XP) + full Khai Mạch set
        val joinedNotReady = readyToJoin.copy(
            hasJoinedSect = true,
            ownedMartialArts = mapOf(
                "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.KHAI_MACH_STARTER_XP_REQ - 50.0)
            ),
            ownedKhaiMachItemIds = GameCatalog.khaiMachItems.map { it.id }.toSet()
        )
        assertFalse(GameFormulas.isStarterManualKhaiMachReady(joinedNotReady))
        assertFalse(GameFormulas.canActivateKhaiMach(joinedNotReady))

        val readyForKhaiMach = joinedNotReady.copy(
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.KHAI_MACH_STARTER_XP_REQ))
        )
        assertTrue(GameFormulas.isStarterManualKhaiMachReady(readyForKhaiMach))
        assertTrue(GameFormulas.canActivateKhaiMach(readyForKhaiMach))

        // Stage 2: 120 nutritionEssence = 1 Khí Huyết, capped at 999
        val conv1 = GameFormulas.applyNutritionEssence(
            currentQiBlood = 0.0,
            currentEssence = 50.0,
            addedEssence = 190.0, // total 240 = 2 * 120
            currentCompressedPeak = 0.0
        )
        assertEquals(2.0, conv1.nextQiBlood, 0.0001)
        assertEquals(0.0, conv1.remainingEssence, 0.0001)
        assertEquals(2, conv1.gainedQiBlood)
        assertEquals(2.0, conv1.nextCompressedPeak, 0.0001)

        val convRemainder = GameFormulas.applyNutritionEssence(
            currentQiBlood = 998.0,
            currentEssence = 40.0,
            addedEssence = 300.0, // only room for +1 (reaches 999 cap, clears leftover essence)
            currentCompressedPeak = 998.0
        )
        assertEquals(999.0, convRemainder.nextQiBlood, 0.0001)
        assertEquals(0.0, convRemainder.remainingEssence, 0.0001)
        assertEquals(1, convRemainder.gainedQiBlood)
        assertEquals(999.0, convRemainder.nextCompressedPeak, 0.0001)
    }

    @Test
    fun satietyStarvation_courtyardBedAndMat_estateAndLibraryGates_workAccurately() {
        // Initial newGame stats: HP = 100, Stamina = 100, Satiety = 100
        val freshGame = GameState.newGame(rng = kotlin.random.Random(1))
        assertEquals(100.0, freshGame.hp, 0.0001)
        assertEquals(100.0, freshGame.maxHp, 0.0001)
        assertEquals(100.0, freshGame.stamina, 0.0001)
        assertEquals(100.0, freshGame.maxStamina, 0.0001)
        assertEquals(100.0, freshGame.satiety, 0.0001)

        // Satiety decays linearly from 100 -> 0 in SATIETY_DAYS_TO_ZERO (3) game days across all realms
        val fedOneDay = GameFormulas.advanceSatietyAndStarvation(
            satiety = 100.0,
            hp = 100.0,
            starvingDays = 0,
            starvingElapsedSec = 0.0,
            elapsedSec = GameCatalog.REAL_SECONDS_PER_GAME_DAY,
            satietyDecayMultiplier = 1.0,
            majorRealm = MajorRealm.PHAM_TRAN
        )
        assertEquals(100.0 - GameCatalog.SATIETY_DECAY_PER_GAME_DAY, fedOneDay.nextSatiety, 0.0001)
        assertEquals(0, fedOneDay.nextStarvingDays)
        assertEquals(100.0, fedOneDay.nextHp, 0.0001)

        val fullDaysDrain = GameFormulas.advanceSatietyAndStarvation(
            satiety = 100.0,
            hp = 5000.0,
            starvingDays = 0,
            starvingElapsedSec = 0.0,
            elapsedSec = GameCatalog.REAL_SECONDS_PER_GAME_DAY * GameCatalog.SATIETY_DAYS_TO_ZERO,
            satietyDecayMultiplier = 1.0,
            majorRealm = MajorRealm.TIEN_THIEN
        )
        assertEquals(0.0, fullDaysDrain.nextSatiety, 0.0001)

        // Start starving at 0 satiety for 3 full game days -> drains HP daily
        val starveTick = GameFormulas.advanceSatietyAndStarvation(
            satiety = 0.0,
            hp = 500.0,
            starvingDays = 0,
            starvingElapsedSec = 0.0,
            elapsedSec = GameCatalog.REAL_SECONDS_PER_GAME_DAY * 3.0,
            satietyDecayMultiplier = 1.0,
            majorRealm = MajorRealm.PHAM_TRAN
        )
        assertEquals(0.0, starveTick.nextSatiety, 0.0001)
        assertEquals(3, starveTick.nextStarvingDays)
        assertEquals(500.0 - 3.0 * GameFormulas.starvationHpDrainPerGameDay(MajorRealm.PHAM_TRAN), starveTick.nextHp, 0.0001)

        // Floor HP at 1.0 during extreme starvation
        val extremeStarve = GameFormulas.advanceSatietyAndStarvation(
            satiety = 0.0,
            hp = 5.0,
            starvingDays = 5,
            starvingElapsedSec = 0.0,
            elapsedSec = GameCatalog.REAL_SECONDS_PER_GAME_DAY * 10.0,
            satietyDecayMultiplier = 1.0,
            majorRealm = MajorRealm.PHAM_TRAN
        )
        assertEquals(1.0, extremeStarve.nextHp, 0.0001)

        // Satiety thresholds: >= 30% -> 1.0x | < 30% -> 0.30x (-70%) | < 20% -> 0.15x (-85%) | < 10% -> 0.10x (-90%) | < 5% -> 0.01x (-99%)
        val fullState = GameState(
            estateLevel = 5,
            satiety = 30.0,
            courtyardActivity = com.example.model.CourtyardActivity.RESTING_ON_BED
        )
        val tier30State = fullState.copy(satiety = 25.0)
        val tier20State = fullState.copy(satiety = 15.0)
        val tier10State = fullState.copy(satiety = 7.0)
        val tier5State = fullState.copy(satiety = 3.0)
        val starvingState = fullState.copy(satiety = 0.0)
        val stats5 = GameFormulas.computeStats(fullState)
        assertEquals(1.0, GameFormulas.effectiveRecoveryMultiplier(fullState), 0.0001)
        assertEquals(0.30, GameFormulas.effectiveRecoveryMultiplier(tier30State), 0.0001)
        assertEquals(0.15, GameFormulas.effectiveRecoveryMultiplier(tier20State), 0.0001)
        assertEquals(0.10, GameFormulas.effectiveRecoveryMultiplier(tier10State), 0.0001)
        assertEquals(0.01, GameFormulas.effectiveRecoveryMultiplier(tier5State), 0.0001)
        assertEquals(0.01, GameFormulas.effectiveRecoveryMultiplier(starvingState), 0.0001)
        assertEquals(
            GameCatalog.BED_REST_HP_BASE_MULT + 4 * GameCatalog.BED_REST_HP_PER_ESTATE_LVL,
            GameFormulas.bedRestHpMultiplier(5),
            0.0001
        )
        assertEquals(
            GameFormulas.effectiveActivityHpRegenPerSec(fullState, stats5) * 0.01,
            GameFormulas.effectiveActivityHpRegenPerSec(starvingState, stats5),
            0.0001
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

        // Library Floor 10 Forbidden Zone gate: Tiên Thiên Cửu Trọng + 2,400 Danh Vọng
        assertFalse(GameFormulas.canUnlockLibraryFloor(estate9Ready, 10).first)
        val tienThienPeak = estate9Ready.copy(
            majorRealm = MajorRealm.TIEN_THIEN,
            subRealm = SubRealm.TRONG_9,
            reputation = 2_400
        )
        assertTrue(GameFormulas.canUnlockLibraryFloor(tienThienPeak, 10).first)
    }

    @Test
    fun thapTuyetBreakthrough_andMajorRealmTransition_workAccurately() {
        val baseMinhKinh = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.TRONG_9,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            cultivationProgress = GameFormulas.breakthroughRequirement(MajorRealm.MINH_KINH, SubRealm.TRONG_9),
            baseStats = StatBlock(135.0, 135.0, 135.0, 135.0, 135.0),
            coreMartialTier = 2,
            compressedQiBloodPeak = 180.0,
            ownedMartialArts = mapOf(
                "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP),
                "cp_cuong_thach_cong" to OwnedMartialArt("cp_cuong_thach_cong", GameFormulas.MASTERY_MAX_XP)
            ),
            consumables = mapOf("pill_ngung_am_pha_canh" to 1)
        )

        // Without pill -> cannot break into Thập Trọng (Thập Tuyệt)
        val missingPill = baseMinhKinh.copy(consumables = emptyMap())
        assertFalse(GameFormulas.thapTuyetBreakthroughPreview(missingPill).canBreakthrough)
        assertEquals(null, GameFormulas.executeBreakthrough(missingPill, targetThapTuyet = true))

        // With all conditions met -> breaks into Minh Kình Thập Trọng (+30 stats -> 165.0 cap, consumes 1 pill)
        val ttPreview = GameFormulas.thapTuyetBreakthroughPreview(baseMinhKinh)
        assertTrue(ttPreview.canBreakthrough)
        assertEquals("Minh Kình Thập Trọng", ttPreview.nextTitle)

        val ttResult = GameFormulas.executeBreakthrough(baseMinhKinh, targetThapTuyet = true)
        assertNotNull(ttResult)
        val ttState = ttResult!!.first
        assertEquals(SubRealm.TRONG_10, ttState.subRealm)
        assertEquals(165.0, ttState.baseStats.lucDao, 0.0001)
        assertEquals(0, ttState.consumables["pill_ngung_am_pha_canh"] ?: 0)
        assertEquals(165.0, GameFormulas.computeStats(ttState).statCap, 0.0001)

        // Breaking from TRONG_10 -> next major realm Ám Kình Nhất Trọng grants +6.0 stats (cap 330.0)
        val readyForAmKinh = ttState.copy(
            cultivationProgress = GameFormulas.breakthroughRequirement(MajorRealm.MINH_KINH, SubRealm.TRONG_10),
            ownedMartialArts = ttState.ownedMartialArts + ("cp_hoang_sa_am_kinh" to OwnedMartialArt("cp_hoang_sa_am_kinh", 0.0))
        )
        val amKinhResult = GameFormulas.executeBreakthrough(readyForAmKinh, targetThapTuyet = false)
        assertNotNull(amKinhResult)
        val amKinhState = amKinhResult!!.first
        assertEquals(MajorRealm.AM_KINH, amKinhState.majorRealm)
        assertEquals(SubRealm.TRONG_1, amKinhState.subRealm)
        assertEquals(171.0, amKinhState.baseStats.lucDao, 0.0001)
        assertEquals(330.0, GameFormulas.computeStats(amKinhState).statCap, 0.0001)
    }

    @Test
    fun offlineCatchup_bedRest_meditation_ninePlotsCare_andPatronStipends_areAccurate() {
        val startMs = 10_000_000L
        val plots = defaultFarmPlots().toMutableList()
        val seed = GameCatalog.seeds.first { !it.isImmortalHerb }
        // Plot 0: watered (60s left, +25%) + fertilized (fert_tro_thao_moc: 120s left, +30% speed, +1 yield)
        // Over 90s offline: first 60s at 1.25 * 1.30 = 1.625x; next 30s at 1.30x -> 60*1.625 + 30*1.30 = 136.5s
        plots[0] = plots[0].copy(
            plantedSeedId = seed.id,
            elapsedSeconds = 0.0,
            waterRemainingSec = 60.0,
            fertilizerId = "fert_tro_thao_moc",
            fertilizerRemainingSec = 120.0
        )
        // Plot 8: unlocked soil 10 -> 2.35x speed, +3 yield bonus
        plots[8] = plots[8].copy(
            unlocked = true,
            soilLevel = 10,
            plantedSeedId = seed.id,
            elapsedSeconds = 0.0
        )
        assertEquals(1, GameFormulas.effectivePlotHarvestYieldBonus(plots[0]))
        assertEquals(3, GameFormulas.effectivePlotHarvestYieldBonus(plots[8]))

        // Case A: Chặng 2 Phàm Trần meditating on Bồ Đoàn
        val phamMatState = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            sectRank = 2,
            estateLevel = 10,
            stamina = 100.0,
            satiety = 100.0,
            courtyardActivity = com.example.model.CourtyardActivity.MEDITATING_ON_MAT,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP)),
            plots = plots,
            lastUpdatedEpochMs = startMs
        )
        val (afterMat, _) = GameRepository.applyOfflineCatchup(phamMatState, startMs + 90_000L)
        assertTrue(afterMat.totalCyclesCompleted >= 1)
        assertTrue(afterMat.cultivationProgress > 0.0)
        // Plot 0 piecewise: 60s*(1.25*1.30) + 30s*(1.30) = 97.5 + 39.0 = 136.5s
        assertEquals(minOf(seed.growSeconds, 136.5), afterMat.plots[0].elapsedSeconds, 0.05)
        assertEquals(0.0, afterMat.plots[0].waterRemainingSec, 0.001)
        assertEquals(30.0, afterMat.plots[0].fertilizerRemainingSec, 0.001)
        // Plot 8 soil 10 -> 2.35x speed for 90s
        assertEquals(minOf(seed.growSeconds, 90.0 * 2.35), afterMat.plots[8].elapsedSeconds, 0.05)

        // Case B: Giáo Đầu Hậu Thiên offline for 1 in-game calendar year at 15% offline aging (57,600s real) receives monthly & yearly stipends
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
        val oneGameYearMs = (GameCatalog.DAYS_PER_YEAR / GameCatalog.OFFLINE_AGE_SPEED_MULTIPLIER * GameCatalog.REAL_SECONDS_PER_GAME_DAY * 1000.0).toLong()
        val (afterYear, _) = GameRepository.applyOfflineCatchup(hauThienGiaoDau, startMs + oneGameYearMs)
        // Should claim at least yearly Gold (25 Gold = 25,000,000) + multiple monthly Gold stipends (2 Gold each)
        assertTrue(afterYear.totalCopper >= 27_000_000L)
        assertTrue((afterYear.consumables["pill_cuu_tieu_can_cot"] ?: 0) >= 1)
        assertTrue((afterYear.consumables["pill_chan_khi"] ?: 0) >= 2)
    }

    @Test
    fun fiveProfessions_tierScaleEvolutionAndRewards_followGddV2() {
        val lucDaoJob = GameCatalog.jobById("job_luc_dao")!!
        for (lvl in 1..10) {
            assertEquals(5.0 * lvl * (lvl + 1), GameFormulas.professionRequiredXp(1, lvl), 0.0001)
            assertEquals(0.1 * lvl, GameFormulas.professionStatGain(1, lvl), 0.0001)
            assertEquals(50.0 * lvl * (lvl + 1), GameFormulas.professionRequiredXp(2, lvl), 0.0001)
            assertEquals(1.65 * lvl, GameFormulas.professionStatGain(2, lvl), 0.0001)
            assertEquals(1.0 * lvl, GameFormulas.professionXpGain(1, lvl), 0.0001)
            assertEquals(10.0 * lvl, GameFormulas.professionXpGain(2, lvl), 0.0001)
        }

        // Verify exact 270 turns from Level 1 -> Level 10 in a single tier
        var simState = GameState(baseStats = StatBlock(0.4, 0.4, 0.4, 0.4, 0.4), totalCopper = 0L)
        repeat(270) {
            val res = GameFormulas.applyProfessionCompletion(simState, lucDaoJob)
            simState = simState.copy(baseStats = res.nextBaseStats, professions = res.nextProfessions)
        }
        assertEquals(1, simState.professions[lucDaoJob.id]?.tier)
        assertEquals(10, simState.professions[lucDaoJob.id]?.level)
        assertEquals(0.0, simState.professions[lucDaoJob.id]?.xp ?: -1.0, 0.0001)

        // Lv 1 completion at Phàm Trần: +0.1 Lực Đạo, +1 EXP, +1 Đồng
        val baseState = GameState(
            baseStats = StatBlock(0.4, 0.4, 0.4, 0.4, 0.4),
            totalCopper = 100L
        )
        val res1 = GameFormulas.applyProfessionCompletion(baseState, lucDaoJob)
        assertEquals(1L, res1.earnedCopper)
        assertEquals(0.5, res1.nextBaseStats.lucDao, 0.0001)
        assertEquals(1, res1.nextProfessions[lucDaoJob.id]?.tier)
        assertEquals(1, res1.nextProfessions[lucDaoJob.id]?.level)
        assertEquals(1.0, res1.nextProfessions[lucDaoJob.id]?.xp ?: 0.0, 0.0001)

        // Reaching Lv 10 at PHAM_TRAN cannot evolve yet until MINH_KINH breakthrough
        val lv10Pham = baseState.copy(
            majorRealm = MajorRealm.PHAM_TRAN,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            cultivationProgress = 250.0,
            ownedMartialArts = mapOf("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet")),
            professions = mapOf(lucDaoJob.id to ProfessionProgress(tier = 1, level = 10, xp = 545.0))
        )
        assertFalse(GameFormulas.canEvolveProfession(lv10Pham.professions[lucDaoJob.id]!!, MajorRealm.PHAM_TRAN))
        val lv10Res = GameFormulas.applyProfessionCompletion(lv10Pham, lucDaoJob)
        assertEquals(1, lv10Res.nextProfessions[lucDaoJob.id]?.tier)
        assertEquals(10, lv10Res.nextProfessions[lucDaoJob.id]?.level)
        assertEquals(550.0, lv10Res.nextProfessions[lucDaoJob.id]?.xp ?: 0.0, 0.0001)

        // Breakthrough PHAM_TRAN -> MINH_KINH auto-evolves Lv 10 Tier 1 to Tier 2 Lv 1 (x10 scale)
        val btResult = GameFormulas.executeBreakthrough(lv10Pham)!!
        val evolvedProg = btResult.first.professions[lucDaoJob.id]!!
        assertEquals(MajorRealm.MINH_KINH, btResult.first.majorRealm)
        assertEquals(2, evolvedProg.tier)
        assertEquals(1, evolvedProg.level)
        assertEquals(0.0, evolvedProg.xp, 0.0001)

        val tier2Res = GameFormulas.applyProfessionCompletion(btResult.first, lucDaoJob)
        assertEquals(10.0, tier2Res.xpGain, 0.0001)
        assertEquals(1.65, tier2Res.addedStat, 0.0001)
        assertTrue(tier2Res.earnedCopper > GameFormulas.professionRewardCopper(lucDaoJob, 1, 10))
    }

    @Test
    fun martialHallTimedExamOffline_andLightCultivationPills_matchGddV2() {
        val startMs = 20_000_000L
        val state = GameState(
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            satiety = 100.0,
            baseStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0),
            sectContribution = 55.0,
            sectRank = 1,
            sectExamElapsedSec = 0.0,
            lastUpdatedEpochMs = startMs
        )

        // Advance 5s (< 10s exam duration) -> still in progress
        val (midState, _) = GameRepository.applyOfflineCatchup(state, startMs + 5_000L)
        assertEquals(5.0, midState.sectExamElapsedSec ?: -1.0, 0.01)
        assertEquals(55.0, midState.sectContribution, 0.0001)

        // Advance another 6s -> completes exam, grants ONLY +10 Contribution (no root stat change), promotes to rank 2
        val (doneState, _) = GameRepository.applyOfflineCatchup(midState, startMs + 11_000L)
        assertEquals(null, doneState.sectExamElapsedSec)
        assertEquals(65.0, doneState.sectContribution, 0.0001)
        assertEquals(2, doneState.sectRank)
        assertEquals(state.baseStats, doneState.baseStats)

        // Light cultivation pill yields
        assertEquals(12.0, GameCatalog.consumableById("pill_khi_huyet_so")?.resourceGain ?: 0.0, 0.0001)
        assertEquals(10.0, GameCatalog.consumableById("pill_tu_kinh")?.resourceGain ?: 0.0, 0.0001)
        assertEquals(45.0, GameCatalog.consumableById("pill_hoa_kinh")?.resourceGain ?: 0.0, 0.0001)
        assertEquals(120.0, GameCatalog.consumableById("pill_chan_khi")?.resourceGain ?: 0.0, 0.0001)
    }

    @Test
    fun pedestalAutoHanging_tenTierX5Mastery_refund50Pct_andBanMenhFourConditions_matchSpec() {
        // 1. x5 exponential thresholds: 100 -> 500 -> ... -> 7,812,500 -> 40,000,000 Viên Mãn
        assertEquals(9, GameFormulas.MASTERY_STAGE_THRESHOLDS.size)
        assertEquals(100.0, GameFormulas.MASTERY_STAGE_THRESHOLDS.first(), 0.0001)
        assertEquals(40_000_000.0, GameFormulas.MASTERY_STAGE_THRESHOLDS.last(), 0.0001)
        assertEquals(0.5f, GameFormulas.masteryStage(50.0).progressInTier, 0.001f)
        assertEquals("40Tr", GameFormulas.formatXpValue(40_000_000.0))
        assertEquals(15.0, GameCatalog.pedestalLevelDef(1).expPerSec, 0.0001)
        assertEquals(5.0, GameCatalog.pedestalLevelDef(1).costPerSecCopper, 0.0001)
        assertEquals(2_500_000.0, GameCatalog.pedestalLevelDef(10).expPerSec, 0.0001)

        // 2. Đài Tự Động Treo deducts copper per hung manual & grants XP; unmounts on Viên Mãn
        val pedState = GameState(
            pedestalLevel = 1, // 1 slot, 15 EXP/s base, 5 Đồng/s
            pedestalFundCopper = 50.0, // exact 10s
            baseStats = StatBlock(1.0, 1.0, 1.0, 0.0, 1.0), // ngoTinh=0 -> mindFactor = 1.0
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 0.0)),
            pedestalHungManualIds = listOf("vk_bat_doan_cam")
        )
        val total1 = GameFormulas.computeStats(pedState).total
        val res10s = GameFormulas.advancePedestal(pedState, effectiveActivitySec = 10.0, totalStats = total1)
        assertEquals(50.0, res10s.spentCopper, 0.0001)
        assertEquals(0.0, res10s.nextState.pedestalFundCopper, 0.0001)
        assertTrue(res10s.ranOutOfFund)
        assertTrue(res10s.nextState.pedestalHungManualIds.isEmpty())
        assertTrue(res10s.gainedXpTotal >= 150.0)
        assertEquals(res10s.gainedXpTotal, res10s.nextState.ownedMartialArts["vk_bat_doan_cam"]?.masteryXp ?: 0.0, 0.0001)

        // 2b. Partial unconsumed cycle fund refunds 50% into totalCopper when stopping due to insufficient fund
        val partialFundState = pedState.copy(
            totalCopper = 1_000L,
            pedestalFundCopper = 24.0 // 4 full cycles (20 Đồng) + 4 Đồng leftover < 5 Đồng/s cycle
        )
        val partialRes = GameFormulas.advancePedestal(partialFundState, effectiveActivitySec = 10.0, totalStats = total1)
        assertTrue(partialRes.ranOutOfFund)
        assertTrue(partialRes.nextState.pedestalHungManualIds.isEmpty())
        assertEquals(20.0, partialRes.spentCopper, 0.0001)
        assertEquals(0.0, partialRes.nextState.pedestalFundCopper, 0.0001)
        assertEquals(2L, partialRes.refundedCopper) // floor(4 * 0.5) = 2
        assertEquals(1_002L, partialRes.nextState.totalCopper)

        // 2c. Unmounting manual from Pedestal refunds 50% of its unconsumed fund share
        val unmountSingle = GameFormulas.unmountPedestalManual(
            state = pedState.copy(totalCopper = 500L, pedestalFundCopper = 100.0),
            artId = "vk_bat_doan_cam"
        )
        assertTrue(unmountSingle.wasMounted)
        assertEquals(50L, unmountSingle.refundedCopper)
        assertEquals(550L, unmountSingle.nextState.totalCopper)
        assertEquals(0.0, unmountSingle.nextState.pedestalFundCopper, 0.0001)
        assertTrue(unmountSingle.nextState.pedestalHungManualIds.isEmpty())

        // When hung manual reaches MASTERY_MAX_XP -> auto-unmounts & fires newlyMasteredNames
        val nearMasterState = GameState(
            pedestalLevel = 10,
            pedestalFundCopper = 1_000_000_000.0,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP - 10.0)),
            pedestalHungManualIds = listOf("vk_bat_doan_cam")
        )
        val masterTick = GameFormulas.advancePedestal(nearMasterState, effectiveActivitySec = 10.0, totalStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0))
        assertEquals(GameFormulas.MASTERY_MAX_XP, masterTick.nextState.ownedMartialArts["vk_bat_doan_cam"]?.masteryXp ?: 0.0, 0.0001)
        assertTrue(masterTick.nextState.pedestalHungManualIds.isEmpty())
        assertTrue("Bát Đoạn Cẩm" in masterTick.newlyMasteredNames)
        assertFalse(masterTick.ranOutOfFund)

        // 3. Bản Mệnh 10-tier evolution: requires ALL 4 conditions simultaneously
        val baseEvoReady = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.TRONG_1,
            coreMartialTier = 1,
            baseStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0),
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP)),
            consumables = mapOf("pill_long_huyet" to 1),
            totalCopper = 5_000L
        )
        val okPreview = GameFormulas.coreMartialUpgradePreview(baseEvoReady)
        assertTrue(okPreview.canUpgrade)
        assertEquals(2, okPreview.nextTier)
        assertEquals(4, okPreview.conditions.size)

        // Block by each of the 4 conditions individually
        assertFalse(GameFormulas.coreMartialUpgradePreview(baseEvoReady.copy(majorRealm = MajorRealm.PHAM_TRAN)).canUpgrade)
        assertFalse(GameFormulas.coreMartialUpgradePreview(baseEvoReady.copy(ownedMartialArts = emptyMap())).canUpgrade)
        assertFalse(GameFormulas.coreMartialUpgradePreview(baseEvoReady.copy(baseStats = StatBlock(9.9, 10.0, 10.0, 10.0, 10.0))).canUpgrade)
        assertFalse(GameFormulas.coreMartialUpgradePreview(baseEvoReady.copy(consumables = emptyMap())).canUpgrade)
        assertFalse(GameFormulas.coreMartialUpgradePreview(baseEvoReady.copy(totalCopper = 4_999L)).canUpgrade)
    }

    @Test
    fun equipmentStatLines_enhanceAndFuseDefaultSet_andTenTierBusinesses_matchGddV2() {
        // 1. Stat line standard on all catalog equipment items:
        // 1-3 Phẩm -> 1 dòng; 4-6 Phẩm -> 2 dòng; 7-9 Phẩm -> 3 dòng; 10 Phẩm -> 4 (hoặc 5 với Phụ Kiện / Bộ Mặc Định)
        GameCatalog.equipments.forEach { eq ->
            val lines = GameFormulas.statLineCount(eq.statBonus)
            val expected = GameFormulas.requiredStatLinesForTier(eq.rarity.tier, eq.slot, eq.isDefaultEvolving)
            assertEquals("Equipment ${eq.id} tier ${eq.rarity.tier} expected $expected lines", expected, lines)
        }

        // 2. Starter evolving set Bộ Mặc Định: 7 pieces owned at start, can enhance +1..+10 and fuse 1..10 Phẩm
        val starter = GameState()
        val defaultItems = GameCatalog.equipments.filter { it.isDefaultEvolving }
        assertEquals(7, defaultItems.size)
        assertTrue(defaultItems.all { it.id in starter.ownedEquipmentIds })

        val vkDefault = GameCatalog.equipmentById("eq_default_vu_khi")!!
        val accDefault = GameCatalog.equipmentById("eq_default_phu_kien")!!
        assertEquals(1, GameFormulas.statLineCount(GameFormulas.effectiveEquipmentStatBonus(vkDefault, tier = 1, enhanceLevel = 0)))
        assertEquals(2, GameFormulas.statLineCount(GameFormulas.effectiveEquipmentStatBonus(vkDefault, tier = 4, enhanceLevel = 0)))
        assertEquals(3, GameFormulas.statLineCount(GameFormulas.effectiveEquipmentStatBonus(vkDefault, tier = 8, enhanceLevel = 0)))
        assertEquals(5, GameFormulas.statLineCount(GameFormulas.effectiveEquipmentStatBonus(vkDefault, tier = 10, enhanceLevel = 10)))
        assertEquals(5, GameFormulas.statLineCount(GameFormulas.effectiveEquipmentStatBonus(accDefault, tier = 10, enhanceLevel = 10)))

        // Non-default 10 Phẩm weapon stays 4 lines; accessory reaches 5 lines
        val normal10Weapon = GameCatalog.equipmentById("eq_wp_tien_thien")!!
        val normal10Acc = GameCatalog.equipmentById("eq_ac_tien_thien")!!
        assertEquals(4, GameFormulas.requiredStatLinesForTier(10, normal10Weapon.slot, normal10Weapon.isDefaultEvolving))
        assertEquals(5, GameFormulas.requiredStatLinesForTier(10, normal10Acc.slot, normal10Acc.isDefaultEvolving))

        // Enhance preview +1 requires mat_khoang_tho at Tier 1
        val enhBlocked = GameFormulas.enhanceEquipmentPreview(starter, vkDefault.id)
        assertFalse(enhBlocked.canEnhance)
        assertEquals("mat_khoang_tho", enhBlocked.requiredMaterialDef?.id)

        val enhReady = GameFormulas.enhanceEquipmentPreview(
            starter.copy(
                totalCopper = 100_000L,
                equipmentMaterials = mapOf("mat_khoang_tho" to 5)
            ),
            vkDefault.id
        )
        assertTrue(enhReady.canEnhance)
        assertEquals(1, enhReady.nextEnhance)

        // Fuse preview 1 -> 2 Phẩm requires MINH_KINH + mat_phoi_pham + mat_khoang_tho
        val fuseBlockedRealm = GameFormulas.fuseEquipmentPreview(
            starter.copy(
                totalCopper = 100_000L,
                equipmentMaterials = mapOf("mat_phoi_pham" to 2, "mat_khoang_tho" to 3)
            ),
            vkDefault.id
        )
        assertFalse(fuseBlockedRealm.canFuse)

        val fuseReady = GameFormulas.fuseEquipmentPreview(
            starter.copy(
                majorRealm = MajorRealm.MINH_KINH,
                totalCopper = 100_000L,
                equipmentMaterials = mapOf("mat_phoi_pham" to 2, "mat_khoang_tho" to 3)
            ),
            vkDefault.id
        )
        assertTrue(fuseReady.canFuse)
        assertEquals(2, fuseReady.nextTier)
        assertEquals(ItemRarity.fromTier(10), ItemRarity.THAP_TUYET)

        // 3. Sản Nghiệp 10 cấp (tier 1..10) + Võ Quán
        val regularBiz = GameCatalog.businesses.filter { !it.isSectEstate }
        assertEquals((1..10).toSet(), regularBiz.map { it.tier }.toSet())
        assertTrue(regularBiz.zipWithNext().all { (a, b) -> b.incomePerSecCopper > a.incomePerSecCopper })
    }

    @Test
    fun antiInflation_equipmentStatCap_martialSetPct_andTayTuyPercent_scaleProperly() {
        val vkDefault = GameCatalog.equipmentById("eq_default_vu_khi")!!
        // Tier 1 & Tier 2 give 0% statCap bonus
        assertEquals(0.0, GameFormulas.effectiveEquipmentStatCapPct(vkDefault, tier = 2, enhanceLevel = 10).lucDao, 0.0001)
        // Tier 10 +10: (10 - 2) * 0.25 * (1 + 1.2) = 4.40% primary cap
        val tier10CapPct = GameFormulas.effectiveEquipmentStatCapPct(vkDefault, tier = 10, enhanceLevel = 10)
        assertEquals(4.40, tier10CapPct.lucDao, 0.0001)
        assertEquals(4.40 * 0.35, tier10CapPct.ngoTinh, 0.0001)

        // At Ám Kình Trọng 1 (cap = 330.0), wearing 2 pieces of Bộ Liệt Hỏa (+0.25% each + 0.5% set tier) scales with cap
        val amKinhState = GameState(
            majorRealm = MajorRealm.AM_KINH,
            subRealm = SubRealm.TRONG_1,
            baseStats = StatBlock(100.0, 100.0, 100.0, 100.0, 100.0),
            equippedBySlot = mapOf(
                EquipmentSlot.VU_KHI to "eq_wp_liet_hoa",
                EquipmentSlot.AO to "eq_ar_liet_hoa"
            )
        )
        val computedAm = GameFormulas.computeStats(amKinhState)
        assertEquals(330.0, computedAm.statCap, 0.0001)
        // +0.25% LĐ from sword (0.825) + +0.25% TPh from armor (0.825) + +0.5% all 5 stats from 2-piece set (1.65 each)
        assertEquals(0.825 + 1.65, computedAm.equipmentStatCapBonus.lucDao, 0.0001)
        assertEquals(0.825 + 1.65, computedAm.equipmentStatCapBonus.thePhach, 0.0001)
        assertEquals(1.65, computedAm.equipmentStatCapBonus.ngoTinh, 0.0001)

        // Tẩy Tủy pills scale with statCap%
        val dichCan = GameCatalog.consumableById("pill_tay_tuy")!!
        val cuuTieuPill = GameCatalog.consumableById("pill_cuu_tieu_can_cot")!!
        assertEquals(1.5, dichCan.statTemperCapPct, 0.0001)
        assertEquals(8.0, cuuTieuPill.statTemperCapPct, 0.0001)
        assertEquals(4.95, GameFormulas.effectiveConsumableStatTemperGain(dichCan, 330.0), 0.0001)
        assertEquals(80_000.0, GameFormulas.effectiveConsumableStatTemperGain(cuuTieuPill, 1_000_000.0), 0.0001)

        // Martial set bonus percentages increase progressively +5% .. +35%
        assertEquals(5.0, GameCatalog.martialSetById("set_thanh_phong")?.totalStatsBonusPct ?: 0.0, 0.0001)
        assertEquals(35.0, GameCatalog.martialSetById("set_cuu_tieu")?.totalStatsBonusPct ?: 0.0, 0.0001)
    }

    @Test
    fun boNguyenTaiTao_andPhamTranBreakthroughWarning_workAccurately() {
        // Phàm Trần at 200 Khí Huyết (< 999) can break through but triggers requiresQiBloodWarning
        val phamStateLowQi = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            cultivationProgress = 200.0,
            ownedMartialArts = mapOf("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet"))
        )
        val lowPreview = GameFormulas.breakthroughPreview(phamStateLowQi)
        assertTrue(lowPreview.canBreakthrough)
        assertTrue(lowPreview.requiresQiBloodWarning)

        val peakPreview = GameFormulas.breakthroughPreview(phamStateLowQi.copy(cultivationProgress = 999.0))
        assertTrue(peakPreview.canBreakthrough)
        assertFalse(peakPreview.requiresQiBloodWarning)

        // Cannot use Bổ Nguyên Tái Tạo in PHAM_TRAN
        assertFalse(GameFormulas.canUseBoNguyenTaiTao(phamStateLowQi))
        assertEquals(null, GameFormulas.applyBoNguyenTaiTao(phamStateLowQi, "pill_tay_tuy_kim"))

        // After breaking through early at 200 Khí Huyết, Bổ Nguyên Tái Tạo restores compressedQiBloodPeak toward 999 (0% stat bonus)
        val brokenMinhKinh = GameFormulas.executeBreakthrough(phamStateLowQi)!!.first
        assertEquals(0.0, brokenMinhKinh.lockedQiBloodBonusPct, 0.0001)
        assertEquals(200.0, brokenMinhKinh.compressedQiBloodPeak, 0.0001)
        assertEquals(200.0 / 999.0, brokenMinhKinh.cultivationProgress, 0.0001)
        assertTrue(GameFormulas.canUseBoNguyenTaiTao(brokenMinhKinh))

        val withItems = brokenMinhKinh.copy(
            consumables = mapOf("pill_cuu_tieu_can_cot" to 10),
            crops = mapOf("crop_tien_thao_tu_tien" to 3)
        )
        // Asking for 10x Cửu Tiêu Căn Cốt Thần Đan (+120 each): missing is 799 -> ceil(799/120) = 7 used, stops cleanly at 999
        val res = GameFormulas.applyBoNguyenTaiTao(withItems, "pill_cuu_tieu_can_cot", requestedQty = 10)
        assertNotNull(res)
        res!!
        assertEquals(7, res.usedQty)
        assertEquals(999.0, res.newPeak, 0.0001)
        assertEquals(0.0, res.newLockedPct, 0.0001)
        assertEquals(3, res.nextState.consumables["pill_cuu_tieu_can_cot"])
        assertFalse(GameFormulas.canUseBoNguyenTaiTao(res.nextState))

        // Crop item (Tiên Thảo Tu Tiên: +300) also works in Bổ Nguyên Tái Tạo
        val cropRes = GameFormulas.applyBoNguyenTaiTao(withItems, "crop_tien_thao_tu_tien", requestedQty = 2)
        assertNotNull(cropRes)
        cropRes!!
        assertEquals(2, cropRes.usedQty)
        assertEquals(800.0, cropRes.newPeak, 0.0001)
        assertEquals(0.0, cropRes.newLockedPct, 0.0001)
        assertEquals(1, cropRes.nextState.crops["crop_tien_thao_tu_tien"])
    }

    @Test
    fun rebalancedProfessionTier4To7_andHighTierCookingRecipes_andFloor9_10Sync() {
        val lucDaoJob = GameCatalog.jobById("job_luc_dao")!!
        assertEquals(25_000L, GameFormulas.professionRewardCopper(lucDaoJob, 4, 1))
        assertEquals(300_000L, GameFormulas.professionRewardCopper(lucDaoJob, 5, 1))
        assertEquals(4_000_000L, GameFormulas.professionRewardCopper(lucDaoJob, 6, 1))
        assertEquals(50_000_000L, GameFormulas.professionRewardCopper(lucDaoJob, 7, 1))

        // Library Floor 9 & 10 sync
        assertEquals(setOf(ItemRarity.CUU_PHAM), GameCatalog.libraryFloorDef(9).allowedRarities)
        assertEquals(10, GameCatalog.martialArtById("vk_thien_loi_cuu_phap")?.libraryFloor)
        assertEquals(10, GameCatalog.martialArtById("bt_thap_tuyet_vo_hinh")?.libraryFloor)

        // 4 high-tier cooking recipes exist with multi-source ingredients, cultivation gains, and speed buffs
        val highRecipes = listOf(
            "recipe_sam_ho_canh",
            "recipe_linh_chi_giao_thang",
            "recipe_chu_qua_tuyet_lien",
            "recipe_cuu_tieu_ky_lan_yen"
        )
        highRecipes.forEach { id ->
            val recipe = GameCatalog.cookingRecipeById(id)
            assertNotNull(recipe)
            recipe!!
            assertTrue(recipe.cultivationSpeedBuffPct > 0.0)
            assertTrue(recipe.cultivationSpeedBuffDurationSec > 0.0)
            assertTrue(recipe.cultivationGainByResource.isNotEmpty())
        }

        // Cooking speed buff applies only when remainingSec > 0
        val buffed = GameFormulas.computeStats(
            GameState(cookingSpeedBuffPct = 25.0, cookingSpeedBuffRemainingSec = 120.0)
        )
        val unbuffed = GameFormulas.computeStats(
            GameState(cookingSpeedBuffPct = 25.0, cookingSpeedBuffRemainingSec = 0.0)
        )
        assertEquals(25.0, buffed.cultivationSpeedBonusPct - unbuffed.cultivationSpeedBonusPct, 0.0001)
    }

    @Test
    fun combatStatsConversion_andSevenExpeditionAreas_workAccurately() {
        assertEquals(7, GameCatalog.expeditionAreas.size)
        assertEquals(MajorRealm.entries.toSet(), GameCatalog.expeditionAreas.map { it.minRealm }.toSet())

        val zeroManualCombat = GameFormulas.computeCombatStats(
            total = StatBlock(lucDao = 100.0, thanPhap = 80.0, thePhach = 60.0, ngoTinh = 40.0, canCo = 50.0),
            maxHp = 1_200.0,
            masteredManualCount = 0
        )
        assertEquals(0.0, zeroManualCombat.atk, 0.0001)

        val combat = GameFormulas.computeCombatStats(
            total = StatBlock(lucDao = 100.0, thanPhap = 80.0, thePhach = 60.0, ngoTinh = 40.0, canCo = 50.0),
            maxHp = 1_200.0,
            masteredManualCount = 1
        )
        assertEquals(100.0 * 2.5 + 40.0 * 0.5, combat.atk, 0.0001)
        assertEquals(60.0 * 1.8 + 50.0 * 0.6, combat.def, 0.0001)
        assertEquals(80.0, combat.spd, 0.0001)
        assertEquals(22.0, combat.dodgeVsEqualPct, 0.0001)
        assertEquals(50.0, combat.critVsZeroAntiCritPct, 0.0001)
        assertEquals(50.0, combat.antiCritScore, 0.0001)

        // Strong Phàm Trần warrior with mastered manuals clears Thanh Khê Ngoại Sơn and receives loot + reputation
        val area1 = GameCatalog.expeditionAreaById("exp_thanh_khe")!!
        val unmasteredStats = GameFormulas.computeStats(
            GameState(
                hasJoinedSect = true,
                hasCompletedKhaiMach = true,
                baseStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0),
                cultivationProgress = 999.0
            )
        )
        assertFalse(
            GameFormulas.simulateExpeditionBattle(
                playerCombat = unmasteredStats.combatStats,
                playerCurrentHp = unmasteredStats.maxHp,
                playerNgoTinh = unmasteredStats.total.ngoTinh,
                playerCanCo = unmasteredStats.total.canCo,
                area = area1,
                rng = kotlin.random.Random(42)
            ).won
        )

        val strongStats = GameFormulas.computeStats(
            GameState(
                hasJoinedSect = true,
                hasCompletedKhaiMach = true,
                baseStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0),
                ownedMartialArts = mapOf(
                    "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP),
                    "vk_thai_to_quyen" to OwnedMartialArt("vk_thai_to_quyen", GameFormulas.MASTERY_MAX_XP),
                    "cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet", GameFormulas.MASTERY_MAX_XP)
                ),
                equippedBySlot = mapOf(
                    EquipmentSlot.VU_KHI to "eq_wp_bamboo",
                    EquipmentSlot.AO to "eq_ar_cloth"
                ),
                cultivationProgress = 999.0
            )
        )
        val battle = GameFormulas.simulateExpeditionBattle(
            playerCombat = strongStats.combatStats,
            playerCurrentHp = strongStats.maxHp,
            playerNgoTinh = strongStats.total.ngoTinh,
            playerCanCo = strongStats.total.canCo,
            area = area1,
            rng = kotlin.random.Random(42)
        )
        assertTrue(battle.won)
        assertEquals(area1.reputationReward, battle.reputationGained)
        assertTrue((battle.droppedMaterials["mat_khoang_tho"] ?: 0) in 1..2)
        assertTrue(battle.remainingPlayerHp >= 1.0)
    }

    @Test
    fun offlineSustainLoop_autoRepeatJobAndTuitionDebtCap_workAccurately() {
        val startMs = 50_000_000L

        // 1. Offline satiety locks at floor 1.0 (never drops to 0.0 or drains HP)
        val hungryMeditator = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            satiety = 20.0,
            hp = 200.0,
            stamina = 120.0,
            courtyardActivity = com.example.model.CourtyardActivity.MEDITATING_ON_MAT,
            ownedMartialArts = mapOf("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet", GameFormulas.MASTERY_MAX_XP)),
            lastUpdatedEpochMs = startMs
        )
        // Advance 3,600s -> without floor this would hit 0 satiety and starve; with floor it stops at 1.0 & completes closed-loop mat cycles (slowed by hunger tiers)
        val (afterLongMat, _) = GameRepository.applyOfflineCatchup(hungryMeditator, startMs + 3_600_000L)
        assertEquals(1.0, afterLongMat.satiety, 0.0001)
        assertEquals(0, afterLongMat.starvingDays)
        assertTrue(afterLongMat.hp >= 200.0)
        assertTrue(afterLongMat.totalCyclesCompleted >= 2)
        assertTrue(afterLongMat.cultivationProgress > 0.0)

        // 2. Auto-Repeat Village Job offline simulates closed loop (Job <-> Bed Rest) and stops when Lv 10 tier-locked
        val firstJob = GameCatalog.villageJobs.first()
        val nearLv10Job = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            stamina = 100.0,
            satiety = 100.0,
            totalCopper = 0L,
            autoJobId = firstJob.id,
            activeJob = ActiveJob(jobId = firstJob.id, elapsedSeconds = 0.0),
            professions = mapOf(firstJob.id to ProfessionProgress(tier = 1, level = 9, xp = 490.0)),
            lastUpdatedEpochMs = startMs
        )
        // Lv 9 req XP = 5 * 9 * 10 = 450? Wait: xp = 490 in level 10 or let's use level 9 req: 450 -> remaining to Lv 10?
        // Actually in level 10, threshold = 550; let's verify Lv 10 at 540 XP reaches 550 XP and tier-locks after 1 turn!
        val nearTierLock = nearLv10Job.copy(
            professions = mapOf(firstJob.id to ProfessionProgress(tier = 1, level = 10, xp = 540.0))
        )
        val (afterJobOffline, _) = GameRepository.applyOfflineCatchup(nearTierLock, startMs + 300_000L)
        assertEquals(1, afterJobOffline.professions[firstJob.id]?.tier)
        assertEquals(10, afterJobOffline.professions[firstJob.id]?.level)
        assertEquals(550.0, afterJobOffline.professions[firstJob.id]?.xp ?: 0.0, 0.0001)
        assertEquals(null, afterJobOffline.autoJobId)
        assertEquals(null, afterJobOffline.activeJob)
        assertTrue(afterJobOffline.totalCopper > 0L)

        // 3. Offline Võ Quán tuition cycles sync every 90s, cap debt at 2 months, and NEVER expel offline
        val poorDisciple = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            sectRank = 2,
            totalCopper = 0L,
            tuitionCooldownSec = 90.0,
            tuitionDebtMonths = 0,
            lastUpdatedEpochMs = startMs
        )
        val (afterTenMonthsOffline, _) = GameRepository.applyOfflineCatchup(poorDisciple, startMs + 900_000L)
        assertTrue(afterTenMonthsOffline.hasJoinedSect)
        assertEquals(2, afterTenMonthsOffline.tuitionDebtMonths)
    }

    @Test
    fun expeditionLoop_capsDropCatalogAutoHealAutoRestResumeAndOffline_workAccurately() {
        // 1. Verify Dodge <= 0.45, Crit <= 0.50, CritDamageTaken in [1.15..1.75]
        assertEquals(0.45, GameFormulas.playerDodgeChance(thanPhap = 1_000_000.0, enemySpd = 10.0), 0.0001)
        assertEquals(0.50, GameFormulas.playerCritChance(ngoTinh = 1_000_000.0, enemyAntiCrit = 10.0), 0.0001)
        assertTrue(GameFormulas.critDamageTakenMultiplier(playerCanCo = 1_000_000.0, enemyNgoTinh = 10.0) >= 1.15)
        assertTrue(GameFormulas.critDamageTakenMultiplier(playerCanCo = 0.0, enemyNgoTinh = 100.0) <= 1.75)

        // 2. Verify every drop item across all 7 areas resolves cleanly to an existing catalog definition
        GameCatalog.expeditionAreas.forEach { area ->
            assertTrue(area.drops.isNotEmpty())
            assertTrue(area.reputationReward > 0)
            area.drops.forEach { drop ->
                val resolved = when (drop.itemKind) {
                    ExpeditionDropKind.MATERIAL -> GameCatalog.equipmentMaterialById(drop.itemId)?.name
                    ExpeditionDropKind.CONSUMABLE -> GameCatalog.consumableById(drop.itemId)?.name
                    ExpeditionDropKind.RAW_INGREDIENT -> GameCatalog.cookingIngredientById(drop.itemId)?.name
                }
                assertNotNull("Unresolved expedition drop ${drop.itemId} in ${area.id}", resolved)
            }
        }

        // 3. Single 15s battle step executes combat, grants reputation + drops, and clears activeExpedition
        val fighter = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            baseStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0),
            ownedMartialArts = mapOf(
                "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP),
                "vk_thai_to_quyen" to OwnedMartialArt("vk_thai_to_quyen", GameFormulas.MASTERY_MAX_XP),
                "cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet", GameFormulas.MASTERY_MAX_XP)
            ),
            equippedBySlot = mapOf(
                EquipmentSlot.VU_KHI to "eq_wp_bamboo",
                EquipmentSlot.AO to "eq_ar_cloth"
            ),
            cultivationProgress = 999.0,
            hp = 400.0,
            stamina = 100.0,
            satiety = 100.0,
            isAutoExpedition = false,
            activeExpedition = ActiveExpedition(areaId = "exp_thanh_khe", elapsedSeconds = 14.5)
        )
        val fighterStats = GameFormulas.computeStats(fighter)
        val singleStep = GameFormulas.stepExpeditionTick(
            state = fighter,
            dt = 0.6,
            stats = fighterStats,
            rng = kotlin.random.Random(7)
        )
        assertEquals(null, singleStep.nextState.activeExpedition)
        assertNotNull(singleStep.battleReport)
        assertTrue(singleStep.battleReport!!.won)
        assertTrue(singleStep.nextState.reputation >= 2)
        assertTrue((singleStep.nextState.equipmentMaterials["mat_khoang_tho"] ?: 0) >= 1)
        assertTrue(singleStep.nextState.stamina < 100.0)

        // 4. Auto-heal picks cheapest healing pill (< 35% HP)
        val healResult = GameFormulas.tryAutoHealForExpedition(
            consumables = mapOf("pill_tieu_hoan_dan" to 2, "pill_kim_sang" to 1),
            currentHp = 20.0,
            maxHp = 200.0,
            currentStamina = 50.0,
            maxStamina = 100.0
        )
        assertEquals("Kim Sang Dược", healResult.healedWithPillName)
        assertEquals(null, healResult.nextConsumables["pill_kim_sang"])
        assertEquals(2, healResult.nextConsumables["pill_tieu_hoan_dan"])
        assertEquals(75.0, healResult.nextHp, 0.0001)

        // 5. Low HP (<= 15%) or insufficient stamina with autoSustain pauses expedition to RESTING_ON_BED,
        //    and does NOT resume until BOTH stamina >= 90 AND hp >= 80% maxHp
        val weakState = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            hp = 10.0,
            stamina = 3.0, // below exp_thanh_khe staminaCost (14.0)
            satiety = 100.0,
            autoSustainEnabled = true,
            isAutoExpedition = true,
            activeExpedition = ActiveExpedition(areaId = "exp_thanh_khe", elapsedSeconds = 14.9)
        )
        val weakStats = GameFormulas.computeStats(weakState)
        val retreatOutcome = GameFormulas.stepExpeditionTick(weakState, dt = 0.2, stats = weakStats)
        assertEquals(CourtyardActivity.RESTING_ON_BED, retreatOutcome.nextState.courtyardActivity)
        assertEquals("EXPEDITION:exp_thanh_khe", retreatOutcome.nextState.suspendedActivityForRest)

        // Stamina >= 90 but HP < 80% -> MUST keep resting!
        val halfRecovered = retreatOutcome.nextState.copy(
            stamina = 95.0,
            hp = weakStats.maxHp * 0.50
        )
        val stillResting = GameFormulas.stepExpeditionTick(halfRecovered, dt = 1.0, stats = weakStats)
        assertEquals(CourtyardActivity.RESTING_ON_BED, stillResting.nextState.courtyardActivity)
        assertEquals("EXPEDITION:exp_thanh_khe", stillResting.nextState.suspendedActivityForRest)

        // Stamina >= 90 AND HP >= 80% -> wakes up and resumes!
        val fullyRecovered = retreatOutcome.nextState.copy(
            stamina = 95.0,
            hp = weakStats.maxHp * 0.85
        )
        val resumed = GameFormulas.stepExpeditionTick(fullyRecovered, dt = 1.0, stats = weakStats)
        assertEquals(CourtyardActivity.IDLE, resumed.nextState.courtyardActivity)
        assertEquals(null, resumed.nextState.suspendedActivityForRest)
        assertNotNull(resumed.nextState.activeExpedition)

        // 6. Offline catchup advances auto-expedition battles & accumulates reputation + materials
        val startMs = 90_000_000L
        val offlineRunner = fighter.copy(
            stamina = 100.0,
            isAutoExpedition = true,
            activeExpedition = ActiveExpedition(areaId = "exp_thanh_khe", elapsedSeconds = 0.0),
            lastUpdatedEpochMs = startMs
        )
        val (afterOfflineExp, _) = GameRepository.applyOfflineCatchup(offlineRunner, startMs + 90_000L)
        assertTrue(afterOfflineExp.reputation >= 4)
        assertTrue((afterOfflineExp.equipmentMaterials["mat_khoang_tho"] ?: 0) >= 2)
    }

    @Test
    fun fiveRootStatsRolesAndAntiInflation_matchSpec() {
        val minhCap = GameFormulas.statCapFor(MajorRealm.MINH_KINH, SubRealm.TRONG_1) // 330.0
        val job = GameCatalog.jobById("job_luc_dao")!!

        // 1. Lực Đạo at 100% cap -> +50% job wage & -20% breakthrough Tu Vi requirement
        val zeroCapState = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.TRONG_1,
            baseStats = StatBlock(0.0, 0.0, 0.0, 0.0, 0.0)
        )
        val fullCapState = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.TRONG_1,
            baseStats = StatBlock(minhCap, minhCap, minhCap, minhCap, minhCap)
        )
        val zeroStats = GameFormulas.computeStats(zeroCapState)
        val fullStats = GameFormulas.computeStats(fullCapState)

        assertEquals(0.0, zeroStats.jobWageBonusPct, 0.0001)
        assertEquals(50.0, fullStats.jobWageBonusPct, 0.0001)
        val baseWage = GameFormulas.professionRewardCopper(job, 2, 1, totalLucDao = 0.0, statCap = minhCap)
        val tier2FullCap = fullCapState.copy(professions = mapOf(job.id to ProfessionProgress(tier = 2, level = 1)))
        val boostedWage = GameFormulas.applyProfessionCompletion(tier2FullCap, job).earnedCopper
        assertEquals(53L, boostedWage)

        assertEquals(120.0, zeroStats.effectiveBreakthroughReq, 0.0001)
        assertEquals(20.0, fullStats.breakthroughDiscountPct, 0.0001)
        assertEquals(120.0 * 0.80, fullStats.effectiveBreakthroughReq, 0.0001)
        val btPreview = GameFormulas.breakthroughPreview(
            fullCapState.copy(
                cultivationProgress = 97.0,
                ownedMartialArts = mapOf("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet"))
            )
        )
        assertTrue(btPreview.canBreakthrough) // 97.0 >= 96.0 (discounted from 120.0)

        // 2. Thể Phách at 100% cap -> +80% baseMaxHp & -25% Chu Thiên stamina cost
        assertEquals(0.0, zeroStats.thePhachMaxHpPercentBonus, 0.0001)
        assertEquals(80.0, fullStats.thePhachMaxHpPercentBonus, 0.0001)
        val expectedBaseMaxHpFull = MajorRealm.MINH_KINH.baseMaxHp + (minhCap - 1.0) * 6.0
        assertEquals(expectedBaseMaxHpFull * 1.80, fullStats.maxHp, 0.01)

        assertEquals(8.0, zeroStats.cycleStaminaCost, 0.0001)
        assertEquals(25.0, fullStats.cycleStaminaDiscountPct, 0.0001)
        assertEquals(8.0 * 0.75, fullStats.cycleStaminaCost, 0.0001)

        // 3. Thân Pháp -> Chu Thiên duration scales linearly from 9.0s down to 4.5s
        val halfThanPhap = GameFormulas.computeStats(
            zeroCapState.copy(baseStats = StatBlock(thanPhap = minhCap * 0.5))
        )
        assertEquals(9.0, zeroStats.chuThienDurationSec, 0.0001)
        assertEquals(6.75, halfThanPhap.chuThienDurationSec, 0.0001)
        assertEquals(4.5, fullStats.chuThienDurationSec, 0.0001)
        assertEquals(GameCatalog.BASE_STAMINA_REGEN_PER_SEC, fullStats.staminaRegenPerSec, 1e-12)
        val withManualStamRegen = GameFormulas.computeStats(
            fullCapState.copy(
                ownedMartialArts = mapOf("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet", GameFormulas.MASTERY_MAX_XP))
            )
        )
        assertTrue(withManualStamRegen.staminaRegenPerSec > zeroStats.staminaRegenPerSec)

        // 4. 33x Anti-inflation: Tier 3+ Equipment & Đan Tẩy Tủy scale with statCap
        val tienThienCap = GameFormulas.statCapFor(MajorRealm.TIEN_THIEN, SubRealm.TRONG_1)
        val pillTam = GameCatalog.consumableById("pill_cuu_tieu_can_cot")!!
        assertEquals(tienThienCap * 0.08, GameFormulas.effectiveConsumableStatTemperGain(pillTam, tienThienCap), 0.01)
    }

    @Test
    fun step3EconomyResaleDismantleAndBusinessIncome_matchSpec() {
        // 1. 50% resale price across all 8 categories (and 0L for default evolving equipment)
        GameCatalog.equipments.forEach { eq ->
            val expected = if (eq.isDefaultEvolving) 0L else kotlin.math.floor(eq.priceCopper * 0.5).toLong()
            assertEquals("Sell price mismatch for equipment ${eq.id}", expected, eq.sellPriceCopper)
            if (!eq.isDefaultEvolving) assertTrue(eq.sellPriceCopper > 0L)
        }
        assertTrue(GameCatalog.equipmentMaterials.any { it.isBlank })
        assertTrue(GameCatalog.equipmentMaterials.any { !it.isBlank })
        GameCatalog.equipmentMaterials.forEach { mat ->
            assertEquals(kotlin.math.floor(mat.priceCopper * 0.5).toLong(), mat.sellPriceCopper)
            assertTrue(mat.sellPriceCopper > 0L)
        }
        assertTrue(GameCatalog.consumables.any { it.isPreciousMeat })
        assertTrue(GameCatalog.consumables.any { !it.isPreciousMeat })
        GameCatalog.consumables.forEach { c ->
            assertEquals(kotlin.math.floor(c.priceCopper * 0.5).toLong(), c.sellPriceCopper)
            assertTrue(c.sellPriceCopper > 0L)
        }
        GameCatalog.foods.forEach { f ->
            assertEquals(kotlin.math.floor(f.priceCopper * 0.5).toLong(), f.sellPriceCopper)
            assertTrue(f.sellPriceCopper > 0L)
        }
        GameCatalog.cookingIngredients.forEach { ing ->
            assertEquals(kotlin.math.floor(ing.priceCopper * 0.5).toLong(), ing.sellPriceCopper)
            assertTrue(ing.sellPriceCopper > 0L)
        }
        GameCatalog.fertilizers.forEach { fert ->
            assertEquals(kotlin.math.floor(fert.priceCopper * 0.5).toLong(), fert.sellPriceCopper)
            assertTrue(fert.sellPriceCopper > 0L)
        }

        // 2. Equipment Dismantle returns 60% of consumed minerals and blanks
        val testEq = GameCatalog.equipments.first { !it.isDefaultEvolving && it.rarity.tier == 1 }
        val unupgradedState = GameState(ownedEquipmentIds = setOf(testEq.id))
        val unupgradedPreview = GameFormulas.dismantleEquipmentPreview(unupgradedState, testEq.id)
        assertFalse(unupgradedPreview.canDismantle)
        assertFalse(unupgradedPreview.isUpgraded)

        // +1 only costs 1 mineral -> floor(1 * 0.6) = 0 -> cannot dismantle yet
        val plus1State = unupgradedState.copy(equipmentEnhanceLevels = mapOf(testEq.id to 1))
        val plus1Preview = GameFormulas.dismantleEquipmentPreview(plus1State, testEq.id)
        assertTrue(plus1Preview.isUpgraded)
        assertFalse(plus1Preview.canDismantle)

        // Fused from tier 1 -> tier 3 (tier 2: 1 blank2 + 1 min2, tier 3: 1 blank3 + 2 min3)
        // plus enhanced +4 at tier 3 (1+1+1+2 = 5 min3 -> total min3 = 7 -> 60% = 4)
        val fusedEnhancedState = unupgradedState.copy(
            equipmentTiers = mapOf(testEq.id to 3),
            equipmentEnhanceLevels = mapOf(testEq.id to 4)
        )
        val preview = GameFormulas.dismantleEquipmentPreview(fusedEnhancedState, testEq.id)
        assertTrue(preview.canDismantle)
        assertEquals(3, preview.currentTier)
        assertEquals(4, preview.currentEnhance)
        val min3Id = GameCatalog.mineralForTier(3).id
        val blank3Id = GameCatalog.blankForTargetTier(3).id
        // Tier 2 fusion (1) + Tier 3 fusion (2) + Enhance +1..+4 (1+1+1+2 = 5) = 8 mat_khoang_tho -> 60% = 4
        assertEquals(8, preview.consumedMaterials[min3Id])
        assertEquals(4, preview.refundedMaterials[min3Id]) // floor(8 * 0.6) = 4
        // Tier 2 fusion (1) + Tier 3 fusion (1) = 2 mat_phoi_pham -> 60% = 1
        assertEquals(2, preview.consumedMaterials[blank3Id])
        assertEquals(1, preview.refundedMaterials[blank3Id]) // floor(2 * 0.6) = 1

        // 3. Job tierBase (4..7) & Businesses Tiers 5..10 income rebalance
        val job = GameCatalog.villageJobs.first() // durationSeconds == 5.0 -> durationBonus = 1.0
        assertEquals(25_000L, GameFormulas.professionRewardCopper(job, tier = 4, level = 1))
        assertEquals(300_000L, GameFormulas.professionRewardCopper(job, tier = 5, level = 1))
        assertEquals(4_000_000L, GameFormulas.professionRewardCopper(job, tier = 6, level = 1))
        assertEquals(50_000_000L, GameFormulas.professionRewardCopper(job, tier = 7, level = 1))

        assertEquals(4_800_000L, GameCatalog.businessById("biz_guild")?.incomePerMinuteCopper)
        assertEquals(180_000_000_000L, GameCatalog.businessById("biz_cuu_tieu_thuong_minh")?.incomePerMinuteCopper)
    }

    @Test
    fun step4OfflineOverhaulAndMultiSlotPedestal_workAccurately() {
        val nowMs = 1_800_000_000_000L

        // 1. Offline Auto-Eat consumes food automatically & floors satiety >= 1.0
        val eatSeed = GameState(
            autoSustainEnabled = true,
            satiety = 20.0,
            foods = mapOf("food_tea" to 10),
            lastUpdatedEpochMs = nowMs - 3_600_000L
        )
        val eatReport = GameRepository.applyOfflineCatchupWithReport(eatSeed, nowMs)
        assertTrue(eatReport.autoAteCount >= 1)
        assertTrue((eatReport.state.foods["food_tea"] ?: 0) < 10)
        assertTrue(eatReport.state.satiety >= 1.0)

        // 2. Unlimited MEDITATING_ON_MAT offline (> 200 cycles even with autoSustainEnabled = false)
        val matBase = GameState(
            majorRealm = MajorRealm.TONG_SU,
            subRealm = SubRealm.TRONG_1,
            hasJoinedSect = true,
            coreMartialTier = 5,
            coreMartialMasteryXp = GameFormulas.MASTERY_MAX_XP,
            estateLevel = 6,
            courtyardActivity = CourtyardActivity.MEDITATING_ON_MAT,
            isCultivating = true,
            autoSustainEnabled = false,
            satiety = 100.0,
            ownedMartialArts = mapOf(
                "vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", masteryXp = GameFormulas.MASTERY_MAX_XP),
                "cp_tu_tien_truc_co" to OwnedMartialArt("cp_tu_tien_truc_co", masteryXp = GameFormulas.MASTERY_MAX_XP),
                "bt_tu_tien_linh_hai" to OwnedMartialArt("bt_tu_tien_linh_hai", masteryXp = GameFormulas.MASTERY_MAX_XP),
                "cp_tu_tien_luyen_khi" to OwnedMartialArt("cp_tu_tien_luyen_khi", masteryXp = GameFormulas.MASTERY_MAX_XP),
                "bt_thap_tuyet_vo_hinh" to OwnedMartialArt("bt_thap_tuyet_vo_hinh", masteryXp = GameFormulas.MASTERY_MAX_XP)
            ),
            baseStats = StatBlock(lucDao = 5_000.0, thePhach = 5_000.0, thanPhap = 5_000.0, ngoTinh = 5_000.0, canCo = 5_000.0),
            lastUpdatedEpochMs = nowMs - 200_000_000L // ~2.3 ngày đủ để > 200 Chu Thiên dù bị giảm tốc vì đói
        )
        val matComp = GameFormulas.computeStats(matBase)
        val matReport = GameRepository.applyOfflineCatchupWithReport(
            matBase.copy(stamina = matComp.maxStamina, hp = matComp.maxHp),
            nowMs
        )
        assertTrue("Expected > 200 offline mat cycles, got ${matReport.state.totalCyclesCompleted}",
            matReport.state.totalCyclesCompleted > 200)
        assertTrue(matReport.cultGain > 0.0)

        // 3. Offline isAutoRepeatExam closed-loop completes multiple exams & rests if needed
        val examBase = GameState(
            hasJoinedSect = true,
            sectRank = 1,
            estateLevel = 5,
            isAutoRepeatExam = true,
            autoSustainEnabled = true,
            totalCopper = 5_000_000L,
            satiety = 100.0,
            stamina = 100.0,
            foods = mapOf("food_tea" to 20),
            lastUpdatedEpochMs = nowMs - 1_800_000L // 30 phút
        )
        val examReport = GameRepository.applyOfflineCatchupWithReport(examBase, nowMs)
        assertTrue("Expected >= 5 exams, got ${examReport.examsCompleted}", examReport.examsCompleted >= 5)
        assertTrue(examReport.state.sectContribution > 0)

        // 4. Multi-slot advancePedestal unmounts mastered manual mid-way and drops cost to 1 slot
        val pedSeed = GameState(
            pedestalLevel = 4, // 2 slots, 1000 EXP/s, 600 Đ/s/slot
            pedestalFundCopper = 100_000.0,
            pedestalHungManualIds = listOf("cp_dan_khi_tho_nap", "cp_tinh_tam_quyet"),
            ownedMartialArts = mapOf(
                "cp_dan_khi_tho_nap" to OwnedMartialArt("cp_dan_khi_tho_nap", masteryXp = GameFormulas.MASTERY_MAX_XP - 5_000.0),
                "cp_tinh_tam_quyet" to OwnedMartialArt("cp_tinh_tam_quyet", masteryXp = 0.0)
            )
        )
        val pedRes = GameFormulas.advancePedestal(pedSeed, effectiveActivitySec = 20.0, totalStats = StatBlock())
        assertEquals(listOf("Thổ Nạp Dẫn Khí Quyết"), pedRes.newlyMasteredNames)
        assertEquals(listOf("cp_tinh_tam_quyet"), pedRes.nextState.pedestalHungManualIds)
        assertEquals(GameFormulas.MASTERY_MAX_XP, pedRes.nextState.ownedMartialArts["cp_dan_khi_tho_nap"]?.masteryXp ?: 0.0, 0.01)
        assertEquals(20_000.0, pedRes.nextState.ownedMartialArts["cp_tinh_tam_quyet"]?.masteryXp ?: 0.0, 0.01)
        // 5s * 2 slots * 600 + 15s * 1 slot * 600 = 15,000 Đ spent -> 85,000 Đ remaining
        assertEquals(15_000.0, pedRes.spentCopper, 0.1)
        assertEquals(85_000.0, pedRes.nextState.pedestalFundCopper, 0.1)

        // 5. Long-duration applyOfflineExpedition breaks old 500-battle cap
        val expSeed = GameState(
            majorRealm = MajorRealm.TONG_SU,
            coreMartialTier = 5,
            baseStats = StatBlock(lucDao = 5_000.0, thePhach = 5_000.0, thanPhap = 5_000.0, ngoTinh = 5_000.0, canCo = 5_000.0),
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", GameFormulas.MASTERY_MAX_XP)),
            isAutoExpedition = true,
            autoSustainEnabled = true,
            activeExpedition = ActiveExpedition(areaId = "exp_thanh_khe")
        )
        val expComp = GameFormulas.computeStats(expSeed)
        val expAfter = GameFormulas.applyOfflineExpedition(
            state = expSeed.copy(hp = expComp.maxHp, stamina = expComp.maxStamina),
            effectiveEfficiencySec = 10_000.0,
            bedHpPerSec = 100.0,
            bedStamPerSec = 50.0,
            stats = expComp,
            rng = kotlin.random.Random(42)
        )
        val battlesDone = expAfter.activeExpedition?.battlesCompleted ?: 0
        val battlesWon = expAfter.activeExpedition?.battlesWon ?: 0
        assertTrue("Expected > 500 offline expedition battles, got $battlesDone", battlesDone > 500)
        assertTrue("Expected > 500 offline expedition wins, got $battlesWon", battlesWon > 500)
    }

    @Test
    fun chuThienPhamTran99HpAndNoExtraStats_worksAccurately() {
        val nowMs = 2_000_000_000L
        // 1. Phàm Trần MEDITATING_ON_MAT consumes 99 HP per cycle -> +Khí Huyết; stops without going negative when HP < 99 (autoSustain=false)
        val lowHpMat = GameState(
            majorRealm = MajorRealm.PHAM_TRAN,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            sectRank = 1,
            baseStats = StatBlock(10.0, 10.0, 10.0, 10.0, 10.0),
            hp = 120.0,
            stamina = 100.0,
            satiety = 100.0,
            courtyardActivity = com.example.model.CourtyardActivity.MEDITATING_ON_MAT,
            isCultivating = true,
            autoSustainEnabled = false,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            lastUpdatedEpochMs = nowMs - 30_000L // 30s -> max 1 cycle possible from 120 HP (99 HP cost -> ~21 HP left)
        )
        val lowHpReport = GameRepository.applyOfflineCatchupWithReport(lowHpMat, nowMs)
        assertEquals(1, lowHpReport.state.totalCyclesCompleted)
        assertEquals(1.4, lowHpReport.state.cultivationProgress, 0.0001) // 1.0 base + 0.4 Võ Quán Cấp 1
        assertTrue(lowHpReport.state.hp in 0.0..40.0)
        assertEquals(com.example.model.CourtyardActivity.IDLE, lowHpReport.state.courtyardActivity)

        // 2. With 0 HP < 99 HP and autoSustain=false, 0 cycles run over short interval
        val emptyHpMat = lowHpMat.copy(hp = 50.0, lastUpdatedEpochMs = nowMs - 12_000L)
        val emptyHpReport = GameRepository.applyOfflineCatchupWithReport(emptyHpMat, nowMs)
        assertEquals(0, emptyHpReport.state.totalCyclesCompleted)
        assertEquals(0.0, emptyHpReport.state.cultivationProgress, 0.0001)

        // 3. Compressing Khí Huyết to 999 does NOT change the 5 root stats in PHAM_TRAN or MINH_KINH
        val base10NoQi = GameFormulas.computeStats(lowHpMat.copy(cultivationProgress = 0.0))
        val base10MaxQi = GameFormulas.computeStats(lowHpMat.copy(cultivationProgress = 999.0))
        assertEquals(base10NoQi.total.lucDao, base10MaxQi.total.lucDao, 0.0001)
        assertEquals(base10NoQi.total.thanPhap, base10MaxQi.total.thanPhap, 0.0001)
        assertEquals(base10NoQi.total.thePhach, base10MaxQi.total.thePhach, 0.0001)
        assertEquals(base10NoQi.total.ngoTinh, base10MaxQi.total.ngoTinh, 0.0001)
        assertEquals(base10NoQi.total.canCo, base10MaxQi.total.canCo, 0.0001)
    }
}


