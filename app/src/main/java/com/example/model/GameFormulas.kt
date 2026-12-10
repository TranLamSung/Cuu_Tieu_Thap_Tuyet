package com.example.model

import java.util.Locale
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object GameFormulas {
    private const val COPPER_PER_SILVER = 1_000L
    private const val SILVER_PER_GOLD = 1_000L
    private const val COPPER_PER_GOLD = COPPER_PER_SILVER * SILVER_PER_GOLD // 1,000,000

    /**
     * Exact base-1000 currency conversion:
     * 1,000 đồng = 1 bạc; 1,000 bạc = 1 vàng.
     * Example: 999đ + 2đ = 1,001đ -> 0 vàng, 1 bạc, 1 đồng.
     */
    fun splitCurrency(totalCopper: Long): CurrencyBreakdown {
        val safe = max(0L, totalCopper)
        val gold = safe / COPPER_PER_GOLD
        val remAfterGold = safe % COPPER_PER_GOLD
        val silver = remAfterGold / COPPER_PER_SILVER
        val copper = remAfterGold % COPPER_PER_SILVER
        return CurrencyBreakdown(gold = gold, silver = silver, copper = copper)
    }

    fun formatCurrencyCompact(totalCopper: Long): String {
        val b = splitCurrency(totalCopper)
        val parts = mutableListOf<String>()
        if (b.gold > 0) parts += "${b.gold} Vàng"
        if (b.silver > 0) parts += "${b.silver} Bạc"
        if (b.copper > 0 || parts.isEmpty()) parts += "${b.copper} Đồng"
        return parts.joinToString(" ")
    }

    fun formatDecimal(value: Double, decimals: Int = 1): String {
        return String.format(Locale.US, "%.${decimals}f", value)
    }

    fun formatResourceAmount(type: RealmResourceType, amount: Double): String = when (type) {
        RealmResourceType.LOCKED -> "0"
        RealmResourceType.QI_BLOOD -> formatDecimal(amount, 0)
        else -> if (amount < 10.0) formatDecimal(amount, 3) else formatDecimal(amount, 1)
    }

    /**
     * Classical calendar derived from elapsed in-game days (30 days/month, 12 months/year).
     * Automatically caps at current realm lifespanYears.
     */
    fun maxLifespanElapsedDays(state: GameState): Double {
        val realmDef = RealmRegistry.fromMajorRealm(state.majorRealm)
        val yearsAllowed = (realmDef.lifespanYears - state.startingAge).coerceAtLeast(0)
        return (yearsAllowed * GameCatalog.DAYS_PER_YEAR).toDouble()
    }

    fun hasExhaustedLifespan(state: GameState): Boolean {
        return state.isDeceased || state.inGameElapsedDays >= maxLifespanElapsedDays(state)
    }

    fun calendarInfo(state: GameState): CalendarInfo {
        val realmDef = RealmRegistry.fromMajorRealm(state.majorRealm)
        val maxDays = maxLifespanElapsedDays(state)
        val clampedDays = min(max(0.0, state.inGameElapsedDays), maxDays)
        val totalDays = max(0, floor(clampedDays).toInt())
        val yearsPassed = totalDays / GameCatalog.DAYS_PER_YEAR
        val remYear = totalDays % GameCatalog.DAYS_PER_YEAR
        val month = (remYear / GameCatalog.DAYS_PER_MONTH) + 1
        val day = (remYear % GameCatalog.DAYS_PER_MONTH) + 1
        return CalendarInfo(
            year = yearsPassed + 1,
            month = month,
            day = day,
            ageYears = min(realmDef.lifespanYears, state.startingAge + yearsPassed),
            lifespanYears = realmDef.lifespanYears
        )
    }

    /**
     * Chặng 1 Phàm Nhân: kiểm tra Ngũ Đại Căn Cốt đã đạt 10/10 hết chưa.
     */
    fun hasAllBaseStatsStage1Max(state: GameState): Boolean =
        state.baseStats.minStat() >= GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP

    /**
     * Điều kiện nhập môn Nhất Cấp Võ Quán: Ngũ Đại Căn Cốt 10/10 & đủ 10 Bạc.
     */
    fun canJoinMartialHall(state: GameState): Boolean =
        !state.isDeceased &&
            !state.hasJoinedSect &&
            hasAllBaseStatsStage1Max(state) &&
            state.totalCopper >= GameCatalog.SECT_ENTRY_FEE_COPPER

    /**
     * Công pháp nhập môn (Bát Đoạn Cẩm) đã đạt thành thục (Tầng 10 Viên Mãn) chưa.
     */
    fun isStarterManualMastered(state: GameState): Boolean {
        val starterXp = state.ownedMartialArts["vk_bat_doan_cam"]?.masteryXp ?: 0.0
        return isMartialMastered(starterXp)
    }

    /**
     * Điều kiện khai mở thanh Tu Vi (Khí Huyết) Phàm Trần Chặng 2:
     * Đã nhập môn Võ Quán, công pháp nhập môn thành thục, và sở hữu đủ Bộ Vật Phẩm Khai Mạch.
     */
    fun canActivateKhaiMach(state: GameState): Boolean =
        !state.isDeceased &&
            state.hasJoinedSect &&
            !state.hasCompletedKhaiMach &&
            isStarterManualMastered(state) &&
            state.hasFullKhaiMachSet

    data class QiBloodEssenceResult(
        val nextQiBlood: Double,
        val remainingEssence: Double,
        val gainedQiBlood: Int,
        val nextCompressedPeak: Double
    )

    /**
     * Chặng 2 Phàm Trần: quy đổi tinh chất dinh dưỡng/tu luyện theo tỷ lệ 99 tinh chất = 1 Khí Huyết.
     * Trần tối đa khi nén là 999 Khí Huyết.
     */
    fun applyNutritionEssence(
        currentQiBlood: Double,
        currentEssence: Double,
        addedEssence: Double,
        currentCompressedPeak: Double = currentQiBlood
    ): QiBloodEssenceResult {
        val safeQi = currentQiBlood.coerceIn(0.0, GameCatalog.PHAM_TRAN_MAX_QI_BLOOD)
        val totalEssence = max(0.0, currentEssence) + max(0.0, addedEssence)
        val rawConvertible = floor(totalEssence / GameCatalog.ESSENCE_PER_QI_BLOOD).toInt()
        val room = max(0, floor(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD - safeQi).toInt())
        val gained = min(rawConvertible, room)
        val usedEssence = gained * GameCatalog.ESSENCE_PER_QI_BLOOD
        val nextQi = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, safeQi + gained)
        val remEssence = (totalEssence - usedEssence).coerceAtLeast(0.0)
        return QiBloodEssenceResult(
            nextQiBlood = nextQi,
            remainingEssence = if (nextQi >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) 0.0 else remEssence,
            gainedQiBlood = gained,
            nextCompressedPeak = max(currentCompressedPeak, nextQi)
        )
    }

    /**
     * Active permanent +% bonus to all 5 base stats from compressing Khí Huyết (101..999).
     * While Phàm Trần: calculated live from current cultivationProgress above 100.
     * After breaking into Minh Kình+: permanently locked in [GameState.lockedQiBloodBonusPct].
     */
    fun activeQiBloodBonusPercent(state: GameState): Double {
        return if (state.majorRealm == MajorRealm.PHAM_TRAN) {
            val extraPoints = max(0.0, floor(state.cultivationProgress) - GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN)
            extraPoints * GameCatalog.QI_BLOOD_BONUS_PCT_PER_POINT
        } else {
            state.lockedQiBloodBonusPct
        }
    }

    /**
     * Exact breakthrough conversion from Phàm Trần to Minh Kình:
     * 999 Khí Huyết = 1.000 Nội Kình.
     */
    fun convertQiBloodToInternalForce(qiBlood: Double): Double {
        return qiBlood.coerceIn(0.0, GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) /
            GameCatalog.QI_BLOOD_PER_INTERNAL_FORCE
    }

    /**
     * Resource requirement to advance from the given (majorRealm, subRealm) to the next stage.
     */
    fun breakthroughRequirement(major: MajorRealm, sub: SubRealm): Double = when (major) {
        MajorRealm.PHAM_TRAN -> GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN // 100 (có thể nén tối đa 999)
        MajorRealm.MINH_KINH -> when (sub) {
            SubRealm.HA -> 36.0
            SubRealm.TRUNG -> 88.0
            SubRealm.HAU -> 175.0
            SubRealm.DINH_PHONG -> 320.0
            SubRealm.THAP_TUYET -> 420.0
        }
        MajorRealm.AM_KINH -> when (sub) {
            SubRealm.HA -> 520.0
            SubRealm.TRUNG -> 820.0
            SubRealm.HAU -> 1_220.0
            SubRealm.DINH_PHONG -> 1_780.0
            SubRealm.THAP_TUYET -> 2_100.0
        }
        MajorRealm.TONG_SU -> when (sub) {
            SubRealm.HA -> 240.0
            SubRealm.TRUNG -> 510.0
            SubRealm.HAU -> 880.0
            SubRealm.DINH_PHONG -> 1_420.0
            SubRealm.THAP_TUYET -> 1_750.0
        }
        MajorRealm.DAI_TONG_SU -> when (sub) {
            SubRealm.HA -> 2_100.0
            SubRealm.TRUNG -> 3_050.0
            SubRealm.HAU -> 4_250.0
            SubRealm.DINH_PHONG -> 5_650.0
            SubRealm.THAP_TUYET -> 6_800.0
        }
        MajorRealm.HAU_THIEN -> when (sub) {
            SubRealm.HA -> 480.0
            SubRealm.TRUNG -> 1_050.0
            SubRealm.HAU -> 1_880.0
            SubRealm.DINH_PHONG -> 3_050.0
            SubRealm.THAP_TUYET -> 3_800.0
        }
        MajorRealm.TIEN_THIEN -> when (sub) {
            SubRealm.HA -> 4_500.0
            SubRealm.TRUNG -> 6_600.0
            SubRealm.HAU -> 9_400.0
            SubRealm.DINH_PHONG -> 15_000.0
            SubRealm.THAP_TUYET -> 22_000.0
        }
    }

    fun cultivationMaxFor(major: MajorRealm, sub: SubRealm): Double =
        if (major == MajorRealm.PHAM_TRAN) GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
        else breakthroughRequirement(major, sub)

    /**
     * Mastery stage for an owned Công Pháp / Võ Kỹ (0..1000 XP).
     * 1000 XP (100%) = Viên Mãn -> permanently unlocks full attributes & contributes to Set Bonus.
     */
    const val MASTERY_MAX_XP: Double = 1000.0

    fun isMartialMastered(xp: Double): Boolean = xp >= MASTERY_MAX_XP

    data class MasteryStage(
        val label: String,
        val levelIndex: Int,
        val progressInTier: Float,
        val multiplier: Double,
        val percentTotal: Int,
        val nextStageLabel: String? = null,
        val nextThresholdXp: Double = MASTERY_MAX_XP,
        val isMastered: Boolean = false
    )

    fun masteryStage(xp: Double): MasteryStage {
        val clamped = xp.coerceIn(0.0, MASTERY_MAX_XP)
        val isMastered = clamped >= MASTERY_MAX_XP
        val pct = if (isMastered) 100 else floor(clamped / 10.0).toInt().coerceIn(0, 99)
        return when {
            clamped < 100.0 -> MasteryStage(
                label = "Tầng 1",
                levelIndex = 1,
                progressInTier = (clamped / 100.0).toFloat(),
                multiplier = 1.0,
                percentTotal = pct,
                nextStageLabel = "Tầng 2",
                nextThresholdXp = 100.0
            )
            clamped < 200.0 -> MasteryStage(
                label = "Tầng 2",
                levelIndex = 2,
                progressInTier = ((clamped - 100.0) / 100.0).toFloat(),
                multiplier = 1.15,
                percentTotal = pct,
                nextStageLabel = "Tầng 3",
                nextThresholdXp = 200.0
            )
            clamped < 300.0 -> MasteryStage(
                label = "Tầng 3",
                levelIndex = 3,
                progressInTier = ((clamped - 200.0) / 100.0).toFloat(),
                multiplier = 1.30,
                percentTotal = pct,
                nextStageLabel = "Tầng 4",
                nextThresholdXp = 300.0
            )
            clamped < 400.0 -> MasteryStage(
                label = "Tầng 4",
                levelIndex = 4,
                progressInTier = ((clamped - 300.0) / 100.0).toFloat(),
                multiplier = 1.45,
                percentTotal = pct,
                nextStageLabel = "Tầng 5",
                nextThresholdXp = 400.0
            )
            clamped < 500.0 -> MasteryStage(
                label = "Tầng 5",
                levelIndex = 5,
                progressInTier = ((clamped - 400.0) / 100.0).toFloat(),
                multiplier = 1.60,
                percentTotal = pct,
                nextStageLabel = "Tầng 6",
                nextThresholdXp = 500.0
            )
            clamped < 600.0 -> MasteryStage(
                label = "Tầng 6",
                levelIndex = 6,
                progressInTier = ((clamped - 500.0) / 100.0).toFloat(),
                multiplier = 1.75,
                percentTotal = pct,
                nextStageLabel = "Tầng 7",
                nextThresholdXp = 600.0
            )
            clamped < 700.0 -> MasteryStage(
                label = "Tầng 7",
                levelIndex = 7,
                progressInTier = ((clamped - 600.0) / 100.0).toFloat(),
                multiplier = 1.90,
                percentTotal = pct,
                nextStageLabel = "Tầng 8",
                nextThresholdXp = 700.0
            )
            clamped < 850.0 -> MasteryStage(
                label = "Tầng 8",
                levelIndex = 8,
                progressInTier = ((clamped - 700.0) / 150.0).toFloat(),
                multiplier = 2.10,
                percentTotal = pct,
                nextStageLabel = "Tầng 9",
                nextThresholdXp = 850.0
            )
            clamped < MASTERY_MAX_XP -> MasteryStage(
                label = "Tầng 9",
                levelIndex = 9,
                progressInTier = ((clamped - 850.0) / 150.0).toFloat(),
                multiplier = 2.30,
                percentTotal = pct,
                nextStageLabel = "Tầng 10 • Viên Mãn",
                nextThresholdXp = MASTERY_MAX_XP
            )
            else -> MasteryStage(
                label = "Tầng 10 • Viên Mãn",
                levelIndex = 10,
                progressInTier = 1f,
                multiplier = 2.5,
                percentTotal = 100,
                nextStageLabel = null,
                nextThresholdXp = MASTERY_MAX_XP,
                isMastered = true
            )
        }
    }

    fun isCoreBanMenhActive(state: GameState): Boolean =
        state.hasCompletedKhaiMach ||
            state.hasJoinedSect ||
            state.coreMartialTier > 1 ||
            state.coreMartialMasteryXp > 0.0

    /**
     * Aggregates all permanent attribute bonuses from:
     * 1) Owned martial arts (and Bản Mệnh core manual) that have reached Tầng 10 (Viên Mãn) — active even when unequipped.
     * 2) Completed Martial Sets (all manuals in the set are Viên Mãn).
     */
    fun computePermanentMastery(state: GameState): PermanentMasterySummary {
        val masteredIds = mutableSetOf<String>()
        var statSum = StatBlock()
        var hpRegen = 0.0
        var stamRegen = 0.0

        state.ownedMartialArts.forEach { (artId, owned) ->
            if (artId == GameCatalog.CORE_MARTIAL_ID) return@forEach
            if (isMartialMastered(owned.masteryXp)) {
                val def = GameCatalog.martialArtById(artId) ?: return@forEach
                masteredIds += artId
                statSum += def.statBonus
                hpRegen += def.hpRegenBonus
                stamRegen += def.staminaRegenBonus
            }
        }

        if (isCoreBanMenhActive(state) && isMartialMastered(state.coreMartialMasteryXp)) {
            val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
            masteredIds += GameCatalog.CORE_MARTIAL_ID
            statSum += coreDef.statBonus
            hpRegen += coreDef.hpRegenBonus
            stamRegen += coreDef.staminaRegenBonus
        }

        val completedSets = mutableSetOf<String>()
        var speedPct = 0.0
        var maxHpPct = 0.0
        var maxStamPct = 0.0

        GameCatalog.martialSets.forEach { set ->
            if (set.martialArtIds.isNotEmpty() && set.martialArtIds.all { it in masteredIds }) {
                completedSets += set.id
                statSum += set.statBonus
                hpRegen += set.hpRegenBonus
                stamRegen += set.staminaRegenBonus
                speedPct += set.cultivationSpeedBonusPct
                maxHpPct += set.maxHpBonusPct
                maxStamPct += set.maxStaminaBonusPct
            }
        }

        return PermanentMasterySummary(
            masteredArtIds = masteredIds,
            completedSetIds = completedSets,
            statBonus = statSum,
            hpRegenBonus = hpRegen,
            staminaRegenBonus = stamRegen,
            cultivationSpeedBonusPct = speedPct,
            maxHpBonusPct = maxHpPct,
            maxStaminaBonusPct = maxStamPct
        )
    }

    fun computeStats(state: GameState): ComputedStats {
        val realmDef = RealmRegistry.fromMajorRealm(state.majorRealm)
        val thapTuyetBonusCap = if (state.subRealm == SubRealm.THAP_TUYET) {
            GameCatalog.thapTuyetRequirementFor(state.majorRealm)?.bonusStatReward ?: 0
        } else 0
        val cap = realmDef.baseStatCap + thapTuyetBonusCap
        val clampedBase = StatBlock(
            lucDao = min(state.baseStats.lucDao, cap),
            thanPhap = min(state.baseStats.thanPhap, cap),
            thePhach = min(state.baseStats.thePhach, cap),
            ngoTinh = min(state.baseStats.ngoTinh, cap),
            canCo = min(state.baseStats.canCo, cap)
        )

        var flatBonus = StatBlock()
        var eqHpBonus = 0.0
        var eqHpRegen = 0.0
        var eqStamRegen = 0.0
        val eqCountBySet = mutableMapOf<String, Int>()

        // Equipped equipment (7 slots)
        state.equippedBySlot.values.forEach { eqId ->
            GameCatalog.equipmentById(eqId)?.let { eq ->
                flatBonus += eq.statBonus
                eqHpBonus += eq.maxHpBonus
                eqHpRegen += eq.hpRegenBonus
                eqStamRegen += eq.staminaRegenBonus
                eq.setId?.let { setId ->
                    eqCountBySet[setId] = (eqCountBySet[setId] ?: 0) + 1
                }
            }
        }

        // Equipment Set Bonuses (2 / 4 / 6 / 7 pieces)
        var eqSetHpRegen = 0.0
        var eqSetStamRegen = 0.0
        val activeEquipmentSets = GameCatalog.equipmentSets.mapNotNull { setDef ->
            val count = eqCountBySet[setDef.id] ?: 0
            if (count <= 0) return@mapNotNull null
            setDef.tiers.forEach { tier ->
                if (count >= tier.requiredCount) {
                    flatBonus += tier.statBonus
                    eqHpBonus += tier.maxHpBonus
                    eqSetHpRegen += tier.hpRegenBonus
                    eqSetStamRegen += tier.staminaRegenBonus
                }
            }
            ActiveEquipmentSetInfo(setDef = setDef, equippedCount = count, totalPieces = 7)
        }

        // 1. Permanent bonuses from all Viên Mãn manuals & completed Martial Sets (even when unequipped)
        val permMastery = computePermanentMastery(state)
        flatBonus += permMastery.statBonus

        // 2. Active equipped Công Pháp (3), Võ Kỹ (4), Bí Thuật (2) — skip if already Viên Mãn
        var activeMartialHpRegen = 0.0
        var activeMartialStamRegen = 0.0
        val equippedMartialIds = state.equippedCongPhapIds.take(GameCatalog.MAX_CONG_PHAP_SLOTS) +
            state.equippedVoKyIds.take(GameCatalog.MAX_VO_KY_SLOTS) +
            state.equippedBiThuatIds.take(GameCatalog.MAX_BI_THUAT_SLOTS)
        equippedMartialIds.forEach { artId ->
            if (artId in permMastery.masteredArtIds) return@forEach
            val def = GameCatalog.martialArtById(artId) ?: return@forEach
            val owned = state.ownedMartialArts[artId] ?: return@forEach
            val stageMult = masteryStage(owned.masteryXp).multiplier
            flatBonus += StatBlock(
                lucDao = (def.statBonus.lucDao * (0.8 + 0.2 * stageMult)).roundToInt(),
                thanPhap = (def.statBonus.thanPhap * (0.8 + 0.2 * stageMult)).roundToInt(),
                thePhach = (def.statBonus.thePhach * (0.8 + 0.2 * stageMult)).roundToInt(),
                ngoTinh = (def.statBonus.ngoTinh * (0.8 + 0.2 * stageMult)).roundToInt(),
                canCo = (def.statBonus.canCo * (0.8 + 0.2 * stageMult)).roundToInt()
            )
            activeMartialHpRegen += def.hpRegenBonus
            activeMartialStamRegen += def.staminaRegenBonus
        }

        // Active Bản Mệnh Cửu Tiêu Thập Tuyệt Quyết (if active and not yet Viên Mãn)
        if (isCoreBanMenhActive(state) && GameCatalog.CORE_MARTIAL_ID !in permMastery.masteredArtIds) {
            val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
            val stageMult = masteryStage(state.coreMartialMasteryXp).multiplier
            flatBonus += StatBlock(
                lucDao = (coreDef.statBonus.lucDao * (0.8 + 0.2 * stageMult)).roundToInt(),
                thanPhap = (coreDef.statBonus.thanPhap * (0.8 + 0.2 * stageMult)).roundToInt(),
                thePhach = (coreDef.statBonus.thePhach * (0.8 + 0.2 * stageMult)).roundToInt(),
                ngoTinh = (coreDef.statBonus.ngoTinh * (0.8 + 0.2 * stageMult)).roundToInt(),
                canCo = (coreDef.statBonus.canCo * (0.8 + 0.2 * stageMult)).roundToInt()
            )
            activeMartialHpRegen += coreDef.hpRegenBonus
            activeMartialStamRegen += coreDef.staminaRegenBonus
        }

        // Permanent Khí Huyết compression +% bonus applied to 5 base stats
        val qiPct = activeQiBloodBonusPercent(state)
        val pctFactor = qiPct / 100.0
        val qiStatBonus = StatBlock(
            lucDao = floor(clampedBase.lucDao * pctFactor).toInt(),
            thanPhap = floor(clampedBase.thanPhap * pctFactor).toInt(),
            thePhach = floor(clampedBase.thePhach * pctFactor).toInt(),
            ngoTinh = floor(clampedBase.ngoTinh * pctFactor).toInt(),
            canCo = floor(clampedBase.canCo * pctFactor).toInt()
        )

        val totalBonus = flatBonus + qiStatBonus
        val total = clampedBase + totalBonus

        val subRealmBonusScale = if (realmDef.hasSubRealms) {
            1.0 + state.subRealm.order * 0.14
        } else 1.0

        val baseMaxHp = (realmDef.baseMaxHp * subRealmBonusScale) + eqHpBonus + (total.thePhach - 1).coerceAtLeast(0) * 6.0
        val thapTuyetHpScale = if (state.subRealm == SubRealm.THAP_TUYET) 1.20 else 1.0
        val maxHp = baseMaxHp * (1.0 + permMastery.maxHpBonusPct / 100.0) * thapTuyetHpScale
        // Thể Lực (0..100) và Độ No (0..100) chuẩn hóa theo đặc tả 4 thanh chỉ số độc lập
        val maxStamina = GameCatalog.STAMINA_MAX
        val maxSatiety = GameCatalog.SATIETY_MAX

        val estate = GameCatalog.estateLevelDef(state.estateLevel)
        val satietyDecayMult = (1.0 - estate.satietyDecayReductionPct / 100.0).coerceIn(0.2, 1.0)

        val hpRegenBreakdown = RegenBreakdown(
            base = GameCatalog.BASE_HP_REGEN_PER_SEC,
            fromMartialActive = activeMartialHpRegen,
            fromMartialPermanent = permMastery.hpRegenBonus,
            fromEquipment = eqHpRegen,
            fromEquipmentSet = eqSetHpRegen,
            fromRealm = (total.thePhach - 1).coerceAtLeast(0) * 0.004,
            fromEstate = estate.hpRegenBonus
        )
        val staminaRegenBreakdown = RegenBreakdown(
            base = GameCatalog.BASE_STAMINA_REGEN_PER_SEC,
            fromMartialActive = activeMartialStamRegen,
            fromMartialPermanent = permMastery.staminaRegenBonus,
            fromEquipment = eqStamRegen,
            fromEquipmentSet = eqSetStamRegen,
            fromRealm = (total.thanPhap - 1).coerceAtLeast(0) * 0.005,
            fromEstate = estate.staminaRegenBonus
        )
        val hpRegen = hpRegenBreakdown.total
        val staminaRegen = staminaRegenBreakdown.total

        val cycleYield = calculateCycleYield(state, total)
        val cycleStamCost = when (state.majorRealm) {
            MajorRealm.PHAM_TRAN -> if (state.courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT) 4.0 else 0.0
            MajorRealm.MINH_KINH -> 5.0
            MajorRealm.AM_KINH -> 7.0
            MajorRealm.TONG_SU -> 9.0
            MajorRealm.DAI_TONG_SU -> 12.0
            MajorRealm.HAU_THIEN -> 15.0
            MajorRealm.TIEN_THIEN -> 18.0
        }

        val passiveIncome = state.businessLevels.entries.sumOf { (bizId, level) ->
            val def = GameCatalog.businessById(bizId) ?: return@sumOf 0L
            def.incomePerMinuteCopper * level
        }
        val passiveIncomePerSec = passiveIncome / 60L

        return ComputedStats(
            base = clampedBase,
            flatBonus = flatBonus,
            qiBloodPercentBonus = qiPct,
            totalBonus = totalBonus,
            total = total,
            statCap = cap,
            maxHp = maxHp,
            maxStamina = maxStamina,
            maxSatiety = maxSatiety,
            hpRegenPerSec = hpRegen,
            staminaRegenPerSec = staminaRegen,
            cycleYieldEstimate = cycleYield,
            cycleStaminaCost = cycleStamCost,
            passiveIncomePerMinCopper = passiveIncome,
            passiveIncomePerSecCopper = passiveIncomePerSec,
            cultivationSpeedBonusPct = permMastery.cultivationSpeedBonusPct + estate.cultivationSpeedBonusPct,
            maxHpPercentBonus = permMastery.maxHpBonusPct,
            maxStaminaPercentBonus = permMastery.maxStaminaBonusPct,
            satietyDecayMultiplier = satietyDecayMult,
            estateLevel = estate.level,
            coreMartialTier = state.coreMartialTier,
            permanentMasterySummary = permMastery,
            hpRegenBreakdown = hpRegenBreakdown,
            staminaRegenBreakdown = staminaRegenBreakdown,
            activeEquipmentSets = activeEquipmentSets
        )
    }

    data class SatietyTickResult(
        val nextSatiety: Double,
        val nextHp: Double,
        val nextStarvingDays: Int,
        val nextStarvingElapsedSec: Double
    )

    /**
     * Giảm Độ No theo ngày trong game; khi Độ No == 0 sẽ tích lũy ngày đói
     * và rút nhẹ Sinh Mệnh nếu để đói kéo dài.
     */
    fun advanceSatietyAndStarvation(
        satiety: Double,
        hp: Double,
        starvingDays: Int,
        starvingElapsedSec: Double,
        elapsedSec: Double,
        satietyDecayMultiplier: Double
    ): SatietyTickResult {
        if (elapsedSec <= 0.0) {
            return SatietyTickResult(satiety, hp, starvingDays, starvingElapsedSec)
        }
        val decayPerSec = (GameCatalog.SATIETY_DECAY_PER_GAME_DAY * satietyDecayMultiplier) /
            GameCatalog.REAL_SECONDS_PER_GAME_DAY
        val totalDecay = decayPerSec * elapsedSec

        val nextSatiety = (satiety - totalDecay).coerceIn(0.0, GameCatalog.SATIETY_MAX)
        if (nextSatiety > 0.0) {
            return SatietyTickResult(
                nextSatiety = nextSatiety,
                nextHp = hp,
                nextStarvingDays = 0,
                nextStarvingElapsedSec = 0.0
            )
        }

        val timeToReachZero = if (satiety > 0.0 && decayPerSec > 0.0) min(elapsedSec, satiety / decayPerSec) else 0.0
        val starvedSec = (elapsedSec - timeToReachZero).coerceAtLeast(0.0)
        val accumulatedStarveSec = starvingElapsedSec + starvedSec
        val gainedStarveDays = floor(accumulatedStarveSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY).toInt()
        val remStarveSec = accumulatedStarveSec - gainedStarveDays * GameCatalog.REAL_SECONDS_PER_GAME_DAY
        val nextStarveDays = starvingDays + gainedStarveDays

        var nextHp = hp
        if (nextStarveDays > GameCatalog.STARVATION_DRAIN_AFTER_DAYS && starvedSec > 0.0) {
            val drainDays = starvedSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY
            val drain = drainDays * GameCatalog.STARVATION_HP_DRAIN_PER_GAME_DAY
            nextHp = max(1.0, hp - drain)
        }

        return SatietyTickResult(
            nextSatiety = 0.0,
            nextHp = nextHp,
            nextStarvingDays = nextStarveDays,
            nextStarvingElapsedSec = remStarveSec
        )
    }

    /**
     * Hệ số hiệu suất khi đói (satiety == 0 -> giảm 80% tốc độ hồi phục & hành công).
     */
    fun effectiveRecoveryMultiplier(state: GameState): Double =
        if (state.isStarving) GameCatalog.STARVATION_RECOVERY_MULTIPLIER else 1.0

    fun bedRestHpMultiplier(estateLevel: Int): Double =
        GameCatalog.BED_REST_HP_BASE_MULT + (estateLevel.coerceIn(1, GameCatalog.MAX_ESTATE_LEVEL) - 1) * GameCatalog.BED_REST_HP_PER_ESTATE_LVL

    fun bedRestStaminaMultiplier(estateLevel: Int): Double =
        GameCatalog.BED_REST_STAMINA_BASE_MULT + (estateLevel.coerceIn(1, GameCatalog.MAX_ESTATE_LEVEL) - 1) * GameCatalog.BED_REST_STAMINA_PER_ESTATE_LVL

    fun effectiveActivityHpRegenPerSec(state: GameState, stats: ComputedStats): Double {
        val bedMult = if (state.courtyardActivity == CourtyardActivity.RESTING_ON_BED) {
            bedRestHpMultiplier(state.estateLevel)
        } else 1.0
        return stats.hpRegenPerSec * bedMult * effectiveRecoveryMultiplier(state)
    }

    fun effectiveActivityStaminaRegenPerSec(state: GameState, stats: ComputedStats): Double {
        val bedMult = if (state.courtyardActivity == CourtyardActivity.RESTING_ON_BED) {
            bedRestStaminaMultiplier(state.estateLevel)
        } else 1.0
        return stats.staminaRegenPerSec * bedMult * effectiveRecoveryMultiplier(state)
    }

    fun effectiveCultivationSpeedMultiplier(state: GameState, stats: ComputedStats): Double =
        (1.0 + stats.cultivationSpeedBonusPct / 100.0) * effectiveRecoveryMultiplier(state)

    fun estateUpgradeCheck(state: GameState): Pair<Boolean, String> {
        if (state.estateLevel >= GameCatalog.MAX_ESTATE_LEVEL) {
            return false to "Tiểu Viện đã đạt cấp tối đa ${GameCatalog.MAX_ESTATE_LEVEL}."
        }
        val nextDef = GameCatalog.estateLevelDef(state.estateLevel + 1)
        if (state.majorRealm.order < nextDef.requiredRealm.order) {
            return false to "Cần đạt cảnh giới ${nextDef.requiredRealm.displayName} để nâng cấp ${nextDef.name}."
        }
        if (state.reputation < nextDef.requiredReputation) {
            return false to "Cần ${nextDef.requiredReputation} Danh Vọng để nâng cấp ${nextDef.name}."
        }
        if (state.totalCopper < nextDef.upgradeCostCopper) {
            return false to "Cần ${formatCurrencyCompact(nextDef.upgradeCostCopper)} để nâng cấp ${nextDef.name}."
        }
        return true to "Đủ điều kiện nâng cấp lên ${nextDef.name}."
    }

    fun canUnlockLibraryFloor(state: GameState, floor: Int): Pair<Boolean, String> {
        val def = GameCatalog.libraryFloorDef(floor)
        if (state.majorRealm.order < def.minRealm.order) {
            return false to "Cần đạt cảnh giới ${def.minRealm.displayName} để mở ${def.name}."
        }
        val reqSub = def.minSubRealm
        if (reqSub != null && state.majorRealm == def.minRealm && state.subRealm.order < reqSub.order) {
            return false to "Cần đạt ${def.minRealm.displayName} ${reqSub.displayName} (hoặc Thập Tuyệt)."
        }
        if (state.reputation < def.requiredReputation) {
            return false to "Cần tối thiểu ${def.requiredReputation} Danh Vọng để mở ${def.name}."
        }
        return true to "Đã mở khóa ${def.name}."
    }

    fun effectivePlotSpeedMultiplier(plot: FarmPlot): Double {
        val soilMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel)
        val spiritMult = if (plot.isSpiritEye) GameCatalog.SPIRIT_EYE_SPEED_MULTIPLIER else 1.0
        val waterMult = if (plot.isWatered) 1.0 + GameCatalog.WATER_GROW_SPEED_BONUS_PCT / 100.0 else 1.0
        val fertPct = if (plot.isFertilized) {
            GameCatalog.fertilizerById(plot.fertilizerId!!)?.speedBonusPct ?: 0.0
        } else 0.0
        val fertMult = 1.0 + fertPct / 100.0
        return soilMult * spiritMult * waterMult * fertMult
    }

    fun effectivePlotHarvestYieldBonus(plot: FarmPlot): Int {
        val soilBonus = GameCatalog.soilYieldBonus(plot.soilLevel)
        val spiritBonus = if (plot.isSpiritEye) GameCatalog.SPIRIT_EYE_EXTRA_YIELD else 0
        val fertBonus = if (plot.isFertilized) {
            GameCatalog.fertilizerById(plot.fertilizerId!!)?.yieldBonus ?: 0
        } else 0
        return soilBonus + spiritBonus + fertBonus
    }

    fun voQuanTrainingBuff(state: GameState): Double =
        if (state.hasJoinedSect && state.majorRealm == MajorRealm.PHAM_TRAN) {
            state.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK).toDouble()
        } else {
            0.0
        }

    /**
     * Calculates points earned upon completing one 9-second Chu Thiên cycle.
     */
    fun calculateCycleYield(state: GameState, totalStats: StatBlock): Double {
        if (!state.isQiBloodUnlocked) return 0.0
        // Phàm Trần Rèn Luyện 9s -> +1 Khí Huyết + buff Võ Quán theo cấp bậc
        if (state.majorRealm == MajorRealm.PHAM_TRAN) return 1.0 + voQuanTrainingBuff(state)

        var congPhapPower = 0.0
        state.equippedCongPhapIds.take(GameCatalog.MAX_CONG_PHAP_SLOTS).forEach { id ->
            val def = GameCatalog.martialArtById(id) ?: return@forEach
            val owned = state.ownedMartialArts[id] ?: return@forEach
            val masteryMult = masteryStage(owned.masteryXp).multiplier
            congPhapPower += def.baseCycleYield * def.rarity.multiplier * masteryMult
        }

        if (isCoreBanMenhActive(state)) {
            val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
            val coreMult = masteryStage(state.coreMartialMasteryXp).multiplier
            congPhapPower += coreDef.baseCycleYield * coreDef.rarity.multiplier * coreMult
        }

        var voKyPower = 0.0
        state.equippedVoKyIds.take(GameCatalog.MAX_VO_KY_SLOTS).forEach { id ->
            val def = GameCatalog.martialArtById(id) ?: return@forEach
            val owned = state.ownedMartialArts[id] ?: return@forEach
            val masteryMult = masteryStage(owned.masteryXp).multiplier
            voKyPower += def.baseCycleYield * (0.45 + 0.15 * def.rarity.multiplier) * masteryMult * 0.6
        }

        var biThuatPower = 0.0
        state.equippedBiThuatIds.take(GameCatalog.MAX_BI_THUAT_SLOTS).forEach { id ->
            val def = GameCatalog.martialArtById(id) ?: return@forEach
            val owned = state.ownedMartialArts[id] ?: return@forEach
            val masteryMult = masteryStage(owned.masteryXp).multiplier
            biThuatPower += def.baseCycleYield * (0.50 + 0.12 * def.rarity.multiplier) * masteryMult * 0.55
        }

        val rawBase = max(2.0, congPhapPower + voKyPower + biThuatPower)

        val mindMultiplier = 1.0 + (totalStats.canCo * 0.013) + (totalStats.ngoTinh * 0.022)
        val realmScaling = when (state.majorRealm) {
            MajorRealm.PHAM_TRAN -> 1.0
            MajorRealm.MINH_KINH -> 0.80
            MajorRealm.AM_KINH -> 1.12
            MajorRealm.TONG_SU -> 0.76
            MajorRealm.DAI_TONG_SU -> 1.02
            MajorRealm.HAU_THIEN -> 0.80
            MajorRealm.TIEN_THIEN -> 1.06
        }

        return (rawBase * mindMultiplier * realmScaling).coerceAtLeast(1.0)
    }

    /**
     * Highest MajorRealm supported by currently equipped Công Pháp / Võ Kỹ / Bí Thuật / Bản Mệnh.
     * Falls back to PHAM_TRAN if nothing is equipped.
     */
    fun maxSupportedRealmForEquippedMartial(state: GameState): MajorRealm {
        val equipped = (state.equippedCongPhapIds + state.equippedVoKyIds + state.equippedBiThuatIds).distinct()
        val maxRegular = equipped.mapNotNull { GameCatalog.martialArtById(it)?.grade?.maxRealm }
            .maxByOrNull { it.order }
            ?: MajorRealm.PHAM_TRAN
        val coreMax = if (isCoreBanMenhActive(state)) {
            GameCatalog.coreMartialDefForTier(state.coreMartialTier).grade.maxRealm
        } else {
            MajorRealm.PHAM_TRAN
        }
        return if (coreMax.order > maxRegular.order) coreMax else maxRegular
    }

    fun effectiveFoodSatietyRestore(food: FoodDef): Double {
        if (food.satietyRestore > 0.0) return food.satietyRestore
        return (food.staminaRestore * 0.55).coerceIn(15.0, 100.0)
    }

    fun effectiveSeedSatietyRestore(seed: SeedDef): Double {
        if (seed.satietyRestore > 0.0) return seed.satietyRestore
        if (seed.restoreFullVitals) return GameCatalog.SATIETY_MAX
        return (seed.staminaRestore * 0.45).coerceIn(8.0, 80.0)
    }

    fun breakthroughPreview(state: GameState): BreakthroughPreview {
        if (state.isDeceased) {
            return BreakthroughPreview(
                canBreakthrough = false,
                isPeakRealm = false,
                currentTitle = state.fullRealmTitle,
                nextTitle = "Đã Tọa Hóa",
                requiredAmount = breakthroughRequirement(state.majorRealm, state.subRealm),
                currentAmount = state.cultivationProgress,
                resourceName = state.activeResourceType.displayName,
                conversionNote = "Thọ nguyên đã cạn, thân xác đã Tọa Hóa.",
                bonusStatNote = "Không thể tiếp tục tu luyện hoặc đột phá."
            )
        }

        if (state.isPeakPartOne) {
            return BreakthroughPreview(
                canBreakthrough = false,
                isPeakRealm = true,
                currentTitle = state.fullRealmTitle,
                nextTitle = "Cực Cảnh Tiên Thiên",
                requiredAmount = breakthroughRequirement(state.majorRealm, state.subRealm),
                currentAmount = state.cultivationProgress,
                resourceName = RealmResourceType.TRUE_QI.displayName,
                conversionNote = "Bạn đã đạt Tiên Thiên ${state.subRealm.displayName} — đỉnh cao tuyệt đối của Võ Đạo Giới.",
                bonusStatNote = "Tiếp tục tu luyện Chân Khí và hoàn thiện toàn bộ bí tịch Cửu Phẩm & Thập Tuyệt."
            )
        }

        val maxSupportedRealm = maxSupportedRealmForEquippedMartial(state)

        if (state.majorRealm == MajorRealm.PHAM_TRAN) {
            val req = GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN
            val unlocked = state.isQiBloodUnlocked
            val gradeOk = maxSupportedRealm.order >= MajorRealm.MINH_KINH.order
            val curQi = if (unlocked) state.cultivationProgress else 0.0
            val converted = convertQiBloodToInternalForce(curQi)
            val bonusPct = activeQiBloodBonusPercent(state)
            val missingQi = max(0.0, req - curQi)
            val conditions = listOf(
                BreakthroughCondition(
                    label = "Nhập môn Võ Quán (10 Bạc)",
                    detail = if (state.hasJoinedSect) "Đã nhập môn" else "Đến Địa Đồ → Võ Quán nộp 10 bạc nhập môn",
                    met = state.hasJoinedSect
                ),
                BreakthroughCondition(
                    label = "Hoàn tất Bộ Vật Phẩm Khai Mạch",
                    detail = if (state.hasCompletedKhaiMach) {
                        "Đã đả thông kinh mạch"
                    } else {
                        "${state.ownedKhaiMachItemIds.size}/${GameCatalog.khaiMachItems.size} vật phẩm — Đả thông ở Võ Quán"
                    },
                    met = state.hasCompletedKhaiMach
                ),
                BreakthroughCondition(
                    label = "Tâm pháp / bí tịch đạt Nhị Phẩm trở lên",
                    detail = when {
                        !state.hasLearnedCongPhap -> "Chưa lĩnh ngộ Tâm Pháp"
                        gradeOk -> "Đang gắn bí tịch hỗ trợ tới ${maxSupportedRealm.displayName}"
                        else -> "Bí tịch đang gắn tối đa ${maxSupportedRealm.displayName} — cần đổi bí tịch Nhị Phẩm+"
                    },
                    met = state.hasLearnedCongPhap && gradeOk
                ),
                BreakthroughCondition(
                    label = "Khí Huyết đạt tối thiểu 100",
                    detail = if (unlocked && curQi >= req) {
                        "Hiện có ${formatDecimal(curQi, 0)} / 999"
                    } else if (!unlocked) {
                        "Đang khóa — cần hoàn tất nhập môn & Khai Mạch"
                    } else {
                        "Còn thiếu ${formatDecimal(missingQi, 0)} Khí Huyết"
                    },
                    met = unlocked && curQi >= req
                )
            )
            return BreakthroughPreview(
                canBreakthrough = unlocked && gradeOk && curQi >= req,
                isPeakRealm = false,
                currentTitle = "Phàm Trần",
                nextTitle = "Minh Kình Hạ",
                requiredAmount = req,
                currentAmount = curQi,
                resourceName = if (unlocked) "Khí Huyết" else "Đang Khóa",
                conversionNote = if (!unlocked) {
                    "Hãy nhập môn Võ Quán (10 Bạc) và thu thập đủ Bộ Vật Phẩm Khai Mạch để mở khóa Khí Huyết."
                } else {
                    "Quy đổi: ${formatDecimal(curQi, 0)} Khí Huyết → ${formatDecimal(converted, 3)} Nội Kình khởi đầu (tỷ lệ 999 = 1 Nội Kình)."
                },
                bonusStatNote = if (curQi < GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
                    "Chốt vĩnh viễn +${formatDecimal(bonusPct, 1)}% cho 5 chỉ số căn cốt. Có thể tiếp tục nén đến 999 Khí Huyết (+89.9%) trước khi đột phá!"
                } else {
                    "CỰC HẠN 999! Chốt vĩnh viễn +${formatDecimal(bonusPct, 1)}% cho 5 chỉ số căn cốt và 1.000 Nội Kình nền tảng!"
                },
                conditions = conditions
            )
        }

        val req = breakthroughRequirement(state.majorRealm, state.subRealm)
        val cur = state.currentResourceAmount
        val nextSub = state.subRealm.next(includeHidden = false)
        val nextMajor = state.majorRealm.next()
        val targetMajorRealm = if (nextSub != null) state.majorRealm else (nextMajor ?: state.majorRealm)
        val gradeSufficient = maxSupportedRealm.order >= targetMajorRealm.order

        val (nextTitle, conversionNote, statNote) = if (nextSub != null) {
            Triple(
                "${state.majorRealm.displayName} ${nextSub.displayName}",
                "Tiêu hao ${formatDecimal(req, 0)} ${state.activeResourceType.displayName} (giữ lại phần dư).",
                "Tăng +14% Sinh Mệnh tối đa, +2 toàn bộ 5 chỉ số căn cốt."
            )
        } else {
            val targetMajor = nextMajor!!
            val targetDef = RealmRegistry.fromMajorRealm(targetMajor)
            val note = when {
                state.majorRealm.resourceType == targetMajor.resourceType ->
                    "Tiêu hao ${formatDecimal(req, 0)} ${state.activeResourceType.displayName}, giữ lại phần dư sang ${targetMajor.displayName}."
                targetMajor.resourceType == RealmResourceType.TRANSFORM_FORCE -> {
                    val foundation = (cur / 100.0)
                    "Luyện Nội Kình hóa Hóa Kình: quy đổi nền tảng ${formatDecimal(foundation, 2)} Hóa Kình khởi đầu."
                }
                else -> {
                    val foundation = (cur / 100.0)
                    "Luyện Hóa Kình hóa Chân Khí: quy đổi nền tảng ${formatDecimal(foundation, 2)} Chân Khí khởi đầu."
                }
            }
            Triple(
                "${targetDef.displayName} ${SubRealm.HA.displayName}",
                note,
                "Mở trần căn cốt lên ${targetDef.baseStatCap} • Thọ nguyên lên ${targetDef.lifespanYears} tuổi • +4 toàn bộ 5 chỉ số."
            )
        }

        val missing = max(0.0, req - cur)
        val conditions = listOf(
            BreakthroughCondition(
                label = "${state.activeResourceType.displayName} đạt ${formatDecimal(req, 0)}",
                detail = if (cur >= req) {
                    "Hiện có ${formatResourceAmount(state.activeResourceType, cur)} (Đủ điều kiện)"
                } else {
                    "Hiện có ${formatResourceAmount(state.activeResourceType, cur)} • Còn thiếu ${formatResourceAmount(state.activeResourceType, missing)}"
                },
                met = cur >= req
            ),
            BreakthroughCondition(
                label = "Phẩm cấp bí tịch hỗ trợ ${targetMajorRealm.displayName}",
                detail = if (gradeSufficient) {
                    "Bí tịch đang gắn hỗ trợ tối đa cảnh giới ${maxSupportedRealm.displayName}"
                } else {
                    "Bí tịch đang gắn tối đa ${maxSupportedRealm.displayName} — hãy thỉnh & trang bị Công Pháp / Võ Kỹ phẩm cấp cao hơn"
                },
                met = gradeSufficient
            )
        )

        return BreakthroughPreview(
            canBreakthrough = cur >= req && gradeSufficient,
            isPeakRealm = false,
            currentTitle = state.fullRealmTitle,
            nextTitle = nextTitle,
            requiredAmount = req,
            currentAmount = cur,
            resourceName = state.activeResourceType.displayName,
            conversionNote = conversionNote,
            bonusStatNote = statNote,
            conditions = conditions
        )
    }

    /**
     * Kiểm tra bộ điều kiện kích hoạt cực hạn THẬP TUYỆT tại Đỉnh Phong mỗi đại cảnh giới.
     */
    fun thapTuyetBreakthroughPreview(state: GameState): BreakthroughPreview {
        val reqDef = GameCatalog.thapTuyetRequirementFor(state.majorRealm)
        if (state.isDeceased || state.majorRealm == MajorRealm.PHAM_TRAN || state.subRealm != SubRealm.DINH_PHONG || reqDef == null) {
            return BreakthroughPreview(
                canBreakthrough = false,
                isPeakRealm = state.subRealm == SubRealm.THAP_TUYET,
                currentTitle = state.fullRealmTitle,
                nextTitle = "${state.majorRealm.displayName} ${SubRealm.THAP_TUYET.displayName}",
                requiredAmount = breakthroughRequirement(state.majorRealm, state.subRealm),
                currentAmount = state.cultivationProgress,
                resourceName = state.activeResourceType.displayName,
                conversionNote = "Chỉ có thể đột phá Thập Tuyệt khi đang ở trạng thái Đỉnh Phong của đại cảnh giới.",
                bonusStatNote = "Mở khóa cực hạn Thập Tuyệt để bứt phá toàn diện."
            )
        }

        val reqCult = breakthroughRequirement(state.majorRealm, SubRealm.DINH_PHONG)
        val curCult = state.currentResourceAmount
        val minStat = state.baseStats.minStat()
        val permMasteredCount = computePermanentMastery(state).masteredArtIds.size
        val maxGradeTier = maxSupportedRealmForEquippedMartial(state).order
        val pillOwned = state.consumables[reqDef.requiredPillId] ?: 0
        val pillName = GameCatalog.consumableById(reqDef.requiredPillId)?.name ?: reqDef.requiredPillId
        val bestCompressedQi = max(state.compressedQiBloodPeak, if (state.majorRealm == MajorRealm.PHAM_TRAN) state.cultivationProgress else 0.0)

        val conditions = listOf(
            BreakthroughCondition(
                label = "${state.activeResourceType.displayName} đạt ${formatDecimal(reqCult, 0)}",
                detail = "Hiện có ${formatResourceAmount(state.activeResourceType, curCult)}",
                met = curCult >= reqCult
            ),
            BreakthroughCondition(
                label = "Ngũ Đại Căn Cốt tối thiểu ${reqDef.requiredMinBaseStat}",
                detail = "Chỉ số thấp nhất hiện tại: $minStat / ${reqDef.requiredMinBaseStat}",
                met = minStat >= reqDef.requiredMinBaseStat
            ),
            BreakthroughCondition(
                label = "Bí tịch Viên Mãn (${reqDef.requiredMasteredManualsCount} môn) & phẩm ${reqDef.requiredManualGrade.displayName}+",
                detail = "Hiện có $permMasteredCount môn Viên Mãn",
                met = permMasteredCount >= reqDef.requiredMasteredManualsCount &&
                    maxGradeTier >= reqDef.requiredManualGrade.maxRealm.order
            ),
            BreakthroughCondition(
                label = "Cửu Tiêu Thập Tuyệt Quyết Bậc ${reqDef.requiredCoreMartialTier}+",
                detail = "Bậc hiện tại: ${state.coreMartialTier} / ${reqDef.requiredCoreMartialTier}",
                met = state.coreMartialTier >= reqDef.requiredCoreMartialTier
            ),
            BreakthroughCondition(
                label = "Đan dược hộ tâm: ${reqDef.requiredPillCount}x $pillName",
                detail = "Trong túi: $pillOwned / ${reqDef.requiredPillCount}",
                met = pillOwned >= reqDef.requiredPillCount
            ),
            BreakthroughCondition(
                label = "Nén Khí Huyết Phàm Trần >= ${reqDef.requiredKhaiMachCompressedQi.toInt()}",
                detail = "Mốc nén cao nhất: ${bestCompressedQi.toInt()} / ${reqDef.requiredKhaiMachCompressedQi.toInt()}",
                met = bestCompressedQi >= reqDef.requiredKhaiMachCompressedQi
            )
        )

        return BreakthroughPreview(
            canBreakthrough = conditions.all { it.met },
            isPeakRealm = false,
            currentTitle = state.fullRealmTitle,
            nextTitle = "${state.majorRealm.displayName} ${SubRealm.THAP_TUYET.displayName}",
            requiredAmount = reqCult,
            currentAmount = curCult,
            resourceName = state.activeResourceType.displayName,
            conversionNote = "Tiêu hao ${formatDecimal(reqCult, 0)} ${state.activeResourceType.displayName} và ${reqDef.requiredPillCount}x $pillName để phá vỡ Cửu Cực - Thập Tuyệt.",
            bonusStatNote = "Thưởng cực hạn Thập Tuyệt: +${reqDef.bonusStatReward} toàn bộ Ngũ Đại Căn Cốt & +20% Sinh Mệnh tối đa!",
            conditions = conditions
        )
    }

    /**
     * Thực hiện đột phá chuẩn (tiểu cảnh giới / đại cảnh giới hoặc cực hạn THAP_TUYET).
     * Trả về null nếu chưa đủ điều kiện.
     */
    fun executeBreakthrough(state: GameState, targetThapTuyet: Boolean = false): Pair<GameState, String>? {
        if (state.isDeceased) return null

        // Nhánh đột phá Cửu Cực - Thập Tuyệt tại Đỉnh Phong
        if (targetThapTuyet && state.subRealm == SubRealm.DINH_PHONG && state.majorRealm != MajorRealm.PHAM_TRAN) {
            val ttPreview = thapTuyetBreakthroughPreview(state)
            if (!ttPreview.canBreakthrough) return null
            val reqDef = GameCatalog.thapTuyetRequirementFor(state.majorRealm) ?: return null
            val reqCult = breakthroughRequirement(state.majorRealm, SubRealm.DINH_PHONG)
            val newCap = RealmRegistry.fromMajorRealm(state.majorRealm).baseStatCap + reqDef.bonusStatReward
            val updatedConsumables = state.consumables.toMutableMap().apply {
                val left = (this[reqDef.requiredPillId] ?: 0) - reqDef.requiredPillCount
                if (left > 0) this[reqDef.requiredPillId] = left else remove(reqDef.requiredPillId)
            }
            val boostedStats = StatBlock(
                lucDao = min(newCap, state.baseStats.lucDao + reqDef.bonusStatReward),
                thanPhap = min(newCap, state.baseStats.thanPhap + reqDef.bonusStatReward),
                thePhach = min(newCap, state.baseStats.thePhach + reqDef.bonusStatReward),
                ngoTinh = min(newCap, state.baseStats.ngoTinh + reqDef.bonusStatReward),
                canCo = min(newCap, state.baseStats.canCo + reqDef.bonusStatReward)
            )
            val nextState = state.copy(
                subRealm = SubRealm.THAP_TUYET,
                cultivationProgress = (state.cultivationProgress - reqCult).coerceAtLeast(0.0),
                cultivationMax = cultivationMaxFor(state.majorRealm, SubRealm.THAP_TUYET),
                baseStats = boostedStats,
                consumables = updatedConsumables,
                reputation = state.reputation + 150
            )
            val stats = computeStats(nextState)
            val finalized = nextState.copy(
                maxHp = stats.maxHp,
                hp = stats.maxHp,
                stamina = stats.maxStamina
            )
            return finalized to "Chấn động thiên hạ! Đột phá thành công ${finalized.fullRealmTitle}!"
        }

        val preview = breakthroughPreview(state)
        if (!preview.canBreakthrough || preview.isPeakRealm) return null

        // Phàm Trần -> Minh Kình Hạ
        if (state.majorRealm == MajorRealm.PHAM_TRAN) {
            val lockedPct = activeQiBloodBonusPercent(state)
            val convertedInternal = convertQiBloodToInternalForce(state.cultivationProgress)
            val peakCompressed = max(state.compressedQiBloodPeak, state.cultivationProgress)
            val nextState = state.copy(
                majorRealm = MajorRealm.MINH_KINH,
                subRealm = SubRealm.HA,
                cultivationProgress = convertedInternal,
                cultivationMax = cultivationMaxFor(MajorRealm.MINH_KINH, SubRealm.HA),
                lockedQiBloodBonusPct = lockedPct,
                compressedQiBloodPeak = peakCompressed,
                nutritionEssence = 0.0,
                reputation = state.reputation + 50
            )
            val stats = computeStats(nextState)
            val finalized = nextState.copy(maxHp = stats.maxHp, hp = stats.maxHp, stamina = stats.maxStamina)
            return finalized to "Thoát thai hoán cốt bước vào ${finalized.fullRealmTitle}!"
        }

        val req = breakthroughRequirement(state.majorRealm, state.subRealm)
        val nextSub = state.subRealm.next(includeHidden = false)
        if (nextSub != null) {
            val cap = RealmRegistry.fromMajorRealm(state.majorRealm).baseStatCap
            val boosted = StatBlock(
                lucDao = min(cap, state.baseStats.lucDao + 2),
                thanPhap = min(cap, state.baseStats.thanPhap + 2),
                thePhach = min(cap, state.baseStats.thePhach + 2),
                ngoTinh = min(cap, state.baseStats.ngoTinh + 2),
                canCo = min(cap, state.baseStats.canCo + 2)
            )
            val nextState = state.copy(
                subRealm = nextSub,
                cultivationProgress = (state.cultivationProgress - req).coerceAtLeast(0.0),
                cultivationMax = cultivationMaxFor(state.majorRealm, nextSub),
                baseStats = boosted,
                reputation = state.reputation + 20
            )
            val stats = computeStats(nextState)
            val finalized = nextState.copy(maxHp = stats.maxHp, hp = stats.maxHp, stamina = stats.maxStamina)
            return finalized to "Đột phá thành công ${finalized.fullRealmTitle}!"
        }

        val nextMajor = state.majorRealm.next() ?: return null
        val cap = RealmRegistry.fromMajorRealm(nextMajor).baseStatCap
        val bonusPerStat = if (state.subRealm == SubRealm.THAP_TUYET) 6 else 4
        val boosted = StatBlock(
            lucDao = min(cap, state.baseStats.lucDao + bonusPerStat),
            thanPhap = min(cap, state.baseStats.thanPhap + bonusPerStat),
            thePhach = min(cap, state.baseStats.thePhach + bonusPerStat),
            ngoTinh = min(cap, state.baseStats.ngoTinh + bonusPerStat),
            canCo = min(cap, state.baseStats.canCo + bonusPerStat)
        )
        val remainder = if (state.majorRealm.resourceType == nextMajor.resourceType) {
            (state.cultivationProgress - req).coerceAtLeast(0.0)
        } else {
            state.cultivationProgress / 100.0
        }
        val nextState = state.copy(
            majorRealm = nextMajor,
            subRealm = SubRealm.HA,
            cultivationProgress = remainder,
            cultivationMax = cultivationMaxFor(nextMajor, SubRealm.HA),
            baseStats = boosted,
            reputation = state.reputation + if (state.subRealm == SubRealm.THAP_TUYET) 120 else 80,
            tuitionDebtMonths = if (nextMajor.order >= MajorRealm.HAU_THIEN.order) 0 else state.tuitionDebtMonths
        )
        val stats = computeStats(nextState)
        val finalized = nextState.copy(maxHp = stats.maxHp, hp = stats.maxHp, stamina = stats.maxStamina)
        return finalized to "Phá cảnh thành công! Bước vào Đại Cảnh Giới ${finalized.fullRealmTitle}!"
    }

    fun formatStatWithBonus(base: Int, bonus: Int): String = "$base (+$bonus)"

    fun formatDuration(seconds: Double): String {
        val total = max(0, seconds.roundToInt())
        val m = total / 60
        val s = total % 60
        return if (m > 0) "${m}p ${s}s" else "${s}s"
    }

    fun calculateSectRankForContribution(contribution: Double): Int {
        return GameCatalog.sectRanks
            .lastOrNull { contribution >= it.requiredContribution }
            ?.rank
            ?: 1
    }

    fun sectRankProgressFraction(rank: Int, contribution: Double): Float {
        if (rank >= GameCatalog.MAX_SECT_RANK) return 1f
        val cur = GameCatalog.sectRankDef(rank)
        val next = GameCatalog.nextSectRankDef(rank) ?: return 1f
        val span = (next.requiredContribution - cur.requiredContribution).coerceAtLeast(1.0)
        return ((contribution - cur.requiredContribution) / span).toFloat().coerceIn(0f, 1f)
    }
}
