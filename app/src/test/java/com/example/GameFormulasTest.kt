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
            equippedVoKyIds = listOf("vk_bat_doan_cam"),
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
        val stillEquippedMastered = unequippedMastered.copy(equippedVoKyIds = listOf("vk_bat_doan_cam"))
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
}
