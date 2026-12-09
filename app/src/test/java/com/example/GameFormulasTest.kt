package com.example

import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.OwnedMartialArt
import com.example.model.RealmResourceType
import com.example.model.StatBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertEquals(MajorRealm.PHAM_NHAN, state.majorRealm)
        assertFalse(state.isQiBloodUnlocked)
        assertEquals(RealmResourceType.LOCKED, state.activeResourceType)

        val stats = GameFormulas.computeStats(state)
        assertEquals(0.09, stats.hpRegenPerSec, 0.0001)
        assertEquals(0.09, stats.staminaRegenPerSec, 0.0001)
        assertEquals(10, stats.statCap)
    }

    @Test
    fun qiBloodCompressionAndConversion_isAccurate() {
        val stateAt100 = GameState(
            hasJoinedSect = true,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            qiBlood = 100.0
        )
        assertTrue(stateAt100.isQiBloodUnlocked)
        assertEquals(RealmResourceType.QI_BLOOD, stateAt100.activeResourceType)
        assertEquals(0.0, GameFormulas.activeQiBloodBonusPercent(stateAt100), 0.0001)

        val stateAt999 = stateAt100.copy(qiBlood = 999.0)
        assertEquals(89.9, GameFormulas.activeQiBloodBonusPercent(stateAt999), 0.0001)
        assertEquals(1.0, GameFormulas.convertQiBloodToInternalForce(999.0), 0.00001)
        assertEquals(100.0 / 999.0, GameFormulas.convertQiBloodToInternalForce(100.0), 0.00001)
    }

    @Test
    fun phamNhanBaseStats_clampedAt10WithBonusFormat() {
        val state = GameState(
            hasJoinedSect = true,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            equippedCongPhapIds = listOf("vk_bat_doan_cam"),
            baseStats = StatBlock(15, 14, 13, 12, 11),
            qiBlood = 999.0 // +89.9% -> floor(10 * 0.899) = +8 to all base stats
        )
        val computed = GameFormulas.computeStats(state)
        assertEquals(10, computed.base.strength)
        assertEquals(10, computed.base.vitality)
        assertTrue(computed.totalBonus.strength >= 9) // +8 from QiBlood + 1 from Bát Đoạn Cẩm
        assertEquals("10 (+${computed.totalBonus.strength})", GameFormulas.formatStatWithBonus(computed.base.strength, computed.totalBonus.strength))
    }

    @Test
    fun sevenRealms_mapToExpectedResources() {
        assertEquals(7, MajorRealm.entries.size)
        assertEquals(RealmResourceType.QI_BLOOD, MajorRealm.PHAM_NHAN.resourceType)
        assertEquals(RealmResourceType.INTERNAL_FORCE, MajorRealm.MINH_KINH.resourceType)
        assertEquals(RealmResourceType.INTERNAL_FORCE, MajorRealm.AM_KINH.resourceType)
        assertEquals(RealmResourceType.TRANSFORM_FORCE, MajorRealm.TONG_SU.resourceType)
        assertEquals(RealmResourceType.TRANSFORM_FORCE, MajorRealm.DAI_TONG_SU.resourceType)
        assertEquals(RealmResourceType.TRUE_QI, MajorRealm.HAU_THIEN.resourceType)
        assertEquals(RealmResourceType.TRUE_QI, MajorRealm.TIEN_THIEN.resourceType)
        assertEquals(9.0, GameCatalog.CHU_THIEN_DURATION_SEC, 0.0001)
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

        // 360 days later -> Year 2, Month 1, Day 1, Age 17
        val later = fresh.copy(inGameElapsedDays = 360.0 + 35.0, majorRealm = MajorRealm.MINH_KINH)
        val calLater = GameFormulas.calendarInfo(later)
        assertEquals(2, calLater.year)
        assertEquals(2, calLater.month)
        assertEquals(6, calLater.day)
        assertEquals(17, calLater.ageYears)
        assertEquals(100, calLater.lifespanYears)

        // Exact integer passive income per second
        val withBiz = fresh.copy(businessLevels = mapOf("biz_tea_stall" to 2, "biz_guild" to 1))
        val computed = GameFormulas.computeStats(withBiz)
        assertEquals(2 * 15L + 10_000L, computed.passiveIncomePerSecCopper)

        // 1 Gold = 60s auto-cultivation pack
        val firstPack = GameCatalog.autoCultivatePacks.first()
        assertEquals(1_000_000L, firstPack.copperCost)
        assertEquals(60.0, firstPack.durationSec, 0.0001)

        // Unjoined Phàm Nhân lists unmet breakthrough conditions
        val preview = GameFormulas.breakthroughPreview(fresh)
        assertFalse(preview.canBreakthrough)
        assertEquals(3, preview.conditions.size)
        assertTrue(preview.conditions.none { it.met })
    }

    @Test
    fun vienManPermanentStatsAndSetBonus_applyEvenWhenUnequippedAndNoDoubleCount() {
        // Bát Đoạn Cẩm mastered (1000 XP) while UNEQUIPPED -> +1 SM, +2 TC, +0.02/s HP regen permanently
        val unequippedMastered = GameState(
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam", 1000.0)),
            equippedCongPhapIds = emptyList(),
            equippedVoKyIds = emptyList()
        )
        val statsUnequipped = GameFormulas.computeStats(unequippedMastered)
        assertEquals(1, statsUnequipped.totalBonus.strength)
        assertEquals(2, statsUnequipped.totalBonus.vitality)
        assertEquals(0.09 + 0.02, statsUnequipped.hpRegenPerSec, 0.0001)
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
        // Individual Viên Mãn (SM: 1+0+3=4, TC: 2+2+0=4, TP: 2, TT: 2) + Set Bonus (SM:+2, TC:+2, TT:+2)
        assertEquals(6, setStats.totalBonus.strength)
        assertEquals(6, setStats.totalBonus.vitality)
        assertEquals(2, setStats.totalBonus.agility)
        assertEquals(4, setStats.totalBonus.spirit)
    }

    @Test
    fun equipmentSetBonuses246AndRegenBreakdown_areAccurate() {
        // 2 pieces of Bộ Thanh Phong: eq_wp_bamboo (+2 SM, +1 TP) + eq_hm_cloth (+2 TT, +1 NT, +15 HP)
        // 2-piece set bonus: +2 SM, +2 TC
        val twoPieces = GameState(
            equippedBySlot = mapOf(
                com.example.model.EquipmentSlot.WEAPON to "eq_wp_bamboo",
                com.example.model.EquipmentSlot.HELMET to "eq_hm_cloth"
            )
        )
        val stats2 = GameFormulas.computeStats(twoPieces)
        assertEquals(1, stats2.activeEquipmentSets.size)
        assertEquals(2, stats2.activeEquipmentSets.first().equippedCount)
        assertEquals(4, stats2.totalBonus.strength) // 2 + 2
        assertEquals(2, stats2.totalBonus.vitality) // 0 + 2
        assertEquals(1, stats2.totalBonus.agility)
        assertEquals(2, stats2.totalBonus.spirit)
        assertEquals(1, stats2.totalBonus.comprehension)
        assertEquals(0.0, stats2.hpRegenBreakdown.fromEquipmentSet, 0.0001)

        // 4 pieces: add eq_ar_cloth (+2 TC, +25 HP, +0.02/s HP regen) + eq_pt_cloth (+1 TC, +2 TP, +15 Stam)
        // 4-piece set bonus: +35 maxHP, +0.04/s HP regen
        val fourPieces = twoPieces.copy(
            equippedBySlot = twoPieces.equippedBySlot + mapOf(
                com.example.model.EquipmentSlot.ARMOR to "eq_ar_cloth",
                com.example.model.EquipmentSlot.PANTS to "eq_pt_cloth"
            )
        )
        val stats4 = GameFormulas.computeStats(fourPieces)
        assertEquals(4, stats4.activeEquipmentSets.first().equippedCount)
        assertEquals(0.09, stats4.hpRegenBreakdown.base, 0.0001)
        assertEquals(0.02, stats4.hpRegenBreakdown.fromEquipment, 0.0001)
        assertEquals(0.04, stats4.hpRegenBreakdown.fromEquipmentSet, 0.0001)
        assertEquals(0.09 + 0.02 + 0.04, stats4.hpRegenPerSec, 0.0001)
        assertEquals(stats4.hpRegenBreakdown.total, stats4.hpRegenPerSec, 0.0001)

        // 6 pieces: add eq_bt_straw (+2 TP, +15 Stam, +0.02/s Stam) + eq_ac_wood (+2 TT, +2 NT, +0.03/s Stam)
        // 6-piece set bonus: +4 all stats, +25 Stam, +0.05/s Stam regen
        val sixPieces = fourPieces.copy(
            equippedBySlot = fourPieces.equippedBySlot + mapOf(
                com.example.model.EquipmentSlot.BOOTS to "eq_bt_straw",
                com.example.model.EquipmentSlot.ACCESSORY to "eq_ac_wood"
            )
        )
        val stats6 = GameFormulas.computeStats(sixPieces)
        assertEquals(6, stats6.activeEquipmentSets.first().equippedCount)
        // Base items: SM 2, TC 3, TP 5, TT 4, NT 3 + Set 2 (+2 SM,+2 TC) + Set 6 (+4 all)
        assertEquals(8, stats6.totalBonus.strength)
        assertEquals(9, stats6.totalBonus.vitality)
        assertEquals(9, stats6.totalBonus.agility)
        assertEquals(8, stats6.totalBonus.spirit)
        assertEquals(7, stats6.totalBonus.comprehension)
        assertEquals(0.09, stats6.staminaRegenBreakdown.base, 0.0001)
        assertEquals(0.05, stats6.staminaRegenBreakdown.fromEquipment, 0.0001)
        assertEquals(0.05, stats6.staminaRegenBreakdown.fromEquipmentSet, 0.0001)
        assertEquals(0.09 + 0.05 + 0.05, stats6.staminaRegenPerSec, 0.0001)
        assertEquals(stats6.staminaRegenBreakdown.total, stats6.staminaRegenPerSec, 0.0001)
    }

    @Test
    fun farmNinePlotsAndTenSoilLevels_areAccurate() {
        val fresh = GameState()
        assertEquals(9, fresh.plots.size)
        assertEquals(2, fresh.plots.count { it.unlocked })
        assertEquals(9, GameCatalog.plotUnlockCosts.size)
        assertEquals(10, GameCatalog.MAX_SOIL_LEVEL)

        // All soil upgrades 1..9 have positive costs; level 10 has 0 cost
        for (lvl in 1..9) {
            assertTrue(GameCatalog.soilUpgradeCost(lvl) > 0L)
        }
        assertEquals(0L, GameCatalog.soilUpgradeCost(10))

        // Speed & yield bonuses across soil tiers
        assertEquals(1.0, GameCatalog.soilSpeedMultiplier(1), 0.0001)
        assertEquals(0, GameCatalog.soilYieldBonus(3))
        assertEquals(1, GameCatalog.soilYieldBonus(4))
        assertEquals(2, GameCatalog.soilYieldBonus(7))
        assertEquals(3, GameCatalog.soilYieldBonus(10))
        assertEquals(2.35, GameCatalog.soilSpeedMultiplier(10), 0.0001)
        assertEquals(135, GameCatalog.soilSpeedBonusPercent(10))

        // Default farm plots list matches 9 slots with first 2 unlocked at level 1
        val defaults = com.example.model.defaultFarmPlots()
        assertEquals(9, defaults.size)
        assertTrue(defaults[0].unlocked && defaults[1].unlocked)
        assertFalse(defaults[2].unlocked)
        assertFalse(defaults[8].unlocked)
        assertEquals(1, defaults[0].soilLevel)
    }

    @Test
    fun martialGradeCapAndExpandedTownCatalog_workCorrectly() {
        // Phàm Phẩm Hạ (Bát Đoạn Cẩm - Tâm Pháp) supports up to Phàm Nhân -> blocks breaking through to Minh Kình
        val phamHaState = GameState(
            hasJoinedSect = true,
            sectRank = 1,
            ownedMartialArts = mapOf("vk_bat_doan_cam" to OwnedMartialArt("vk_bat_doan_cam")),
            equippedCongPhapIds = listOf("vk_bat_doan_cam"),
            qiBlood = 150.0
        )
        assertEquals(com.example.model.MartialType.CONG_PHAP, GameCatalog.martialArtById("vk_bat_doan_cam")?.type)
        assertEquals(MajorRealm.PHAM_NHAN, GameFormulas.maxSupportedRealmForEquippedMartial(phamHaState))
        assertFalse(GameFormulas.breakthroughPreview(phamHaState).canBreakthrough)

        // Switching/adding Phàm Phẩm Trung (Thanh Phong Thổ Nạp Quyết) unlocks Minh Kình breakthrough
        val phamTrungState = phamHaState.copy(
            ownedMartialArts = phamHaState.ownedMartialArts + ("cp_duong_sinh_quyet" to OwnedMartialArt("cp_duong_sinh_quyet")),
            equippedCongPhapIds = listOf("cp_duong_sinh_quyet")
        )
        assertEquals(MajorRealm.MINH_KINH, GameFormulas.maxSupportedRealmForEquippedMartial(phamTrungState))
        assertTrue(GameFormulas.breakthroughPreview(phamTrungState).canBreakthrough)

        // Minh Kình Viên mãn requires Hoàng Phẩm+ to break into Ám Kình
        val minhKinhBlocked = phamTrungState.copy(
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = com.example.model.SubRealm.VIEN_MAN,
            internalForce = 500.0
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
        assertTrue(GameCatalog.foods.map { it.minRealm }.toSet().size == MajorRealm.entries.size)
        assertTrue(GameCatalog.equipments.map { it.minRealm }.toSet().size == MajorRealm.entries.size)
        assertTrue(GameCatalog.villageJobs.map { it.minRealm }.toSet().size == MajorRealm.entries.size)

        // All 7 MartialGrades and both Công Pháp & Võ Kỹ exist across grades
        assertEquals(com.example.model.MartialGrade.entries.size, GameCatalog.martialArts.map { it.grade }.toSet().size)
        GameCatalog.martialSets.forEach { set ->
            assertTrue(set.martialArtIds.all { GameCatalog.martialArtById(it) != null })
        }

        // All 7 equipment sets have all 6 equipment slots covered
        assertEquals(7, GameCatalog.equipmentSets.size)
        GameCatalog.equipmentSets.forEach { setDef ->
            val slots = GameCatalog.equipments.filter { it.setId == setDef.id }.map { it.slot }.toSet()
            assertEquals(com.example.model.EquipmentSlot.entries.size, slots.size)
        }

        // All 10 soil levels have seeds & all villageJob bonus IDs exist in GameCatalog
        assertEquals((1..10).toSet(), GameCatalog.seeds.map { it.requiredSoilLevel }.toSet())
        GameCatalog.seeds.forEach { seed ->
            val sell = GameCatalog.seedSellPriceCopper(seed)
            assertTrue(sell in 1L until seed.seedPriceCopper)
        }
        GameCatalog.villageJobs.forEach { job ->
            job.rewardConsumableId?.let { assertTrue(GameCatalog.consumableById(it) != null) }
            job.rewardSeedId?.let { assertTrue(GameCatalog.seedById(it) != null) }
        }

        // Dynamic primary cultivation action labels & Phàm Nhân Rèn Luyện costs + Võ Quán buff
        assertEquals("Rèn Luyện", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.PHAM_NHAN))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.MINH_KINH))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.AM_KINH))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.TONG_SU))
        assertEquals("Vận Kình", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.DAI_TONG_SU))
        assertEquals("Chu Thiên", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.HAU_THIEN))
        assertEquals("Chu Thiên", com.example.ui.components.primaryCultivationActionLabel(MajorRealm.TIEN_THIEN))

        val phamStats = GameFormulas.computeStats(phamHaState)
        assertEquals(0.0, phamStats.cycleStaminaCost, 0.0001)
        assertEquals(2.0, phamStats.cycleYieldEstimate, 0.0001) // 1.0 base + 1.0 Võ Quán Cấp 1 buff
        val rank5Stats = GameFormulas.computeStats(phamHaState.copy(sectRank = 5))
        assertEquals(6.0, rank5Stats.cycleYieldEstimate, 0.0001) // 1.0 base + 5.0 Võ Quán Cấp 5 buff
        val unjoinedOrExpelledStats = GameFormulas.computeStats(phamHaState.copy(hasJoinedSect = false))
        assertEquals(1.0, unjoinedOrExpelledStats.cycleYieldEstimate, 0.0001) // 0 buff when unjoined/expelled
    }

    @Test
    fun voQuanTenRanksAndManualSpecialization_areAccurate() {
        assertEquals(10, GameCatalog.sectRanks.size)
        assertEquals("Ký Danh Đệ Tử", GameCatalog.sectRankDef(1).title)
        assertEquals("Quán Chủ", GameCatalog.sectRankDef(10).title)

        // Ranks 1..6 pay strictly escalating monthly tuition
        for (rank in 1..5) {
            val cur = GameCatalog.sectRankDef(rank).monthlyTuitionCopper
            val next = GameCatalog.sectRankDef(rank + 1).monthlyTuitionCopper
            assertTrue(cur > 0L)
            assertTrue(next > cur)
        }
        assertTrue(GameCatalog.sectRankDef(6).monthlyTuitionCopper > 0L)

        // Ranks 7..9 pay 0 tuition and grant silver stipend + elixirs & precious beast meat
        for (rank in 7..9) {
            val tier = GameCatalog.sectRankDef(rank)
            assertEquals(0L, tier.monthlyTuitionCopper)
            assertTrue(tier.monthlyStipendCopper > 0L)
            assertTrue(tier.rewardConsumableIds.any { (id, _) -> GameCatalog.consumableById(id)?.isPreciousMeat == true })
            assertTrue(tier.rewardConsumableIds.all { (id, _) -> GameCatalog.consumableById(id) != null })
        }

        // Rank calculation and Võ Quán estate linkage
        assertEquals(1, GameFormulas.calculateSectRankForContribution(0.0))
        assertEquals(2, GameFormulas.calculateSectRankForContribution(60.0))
        assertEquals(10, GameFormulas.calculateSectRankForContribution(2_600.0))
        assertTrue(GameCatalog.businessById("biz_vo_quan")?.isSectEstate == true)

        // All martial arts boost 1-2 specialized stats (max 2 non-zero stats per manual)
        GameCatalog.martialArts.forEach { art ->
            val sb = art.statBonus
            val nonZeroStats = listOf(sb.strength, sb.vitality, sb.agility, sb.spirit, sb.comprehension).count { it > 0 }
            assertTrue("Manual ${art.id} has $nonZeroStats stats", nonZeroStats in 1..2)
        }
    }
}
