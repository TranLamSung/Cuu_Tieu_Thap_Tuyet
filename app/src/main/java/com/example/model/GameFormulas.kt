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
     */
    fun calendarInfo(state: GameState): CalendarInfo {
        val totalDays = max(0, floor(state.inGameElapsedDays).toInt())
        val yearsPassed = totalDays / 360
        val remYear = totalDays % 360
        val month = (remYear / 30) + 1
        val day = (remYear % 30) + 1
        return CalendarInfo(
            year = yearsPassed + 1,
            month = month,
            day = day,
            ageYears = state.startingAge + yearsPassed,
            lifespanYears = state.majorRealm.lifespanYears
        )
    }

    /**
     * Active permanent +% bonus to all 5 base stats from compressing Khí Huyết (101..999).
     * While Phàm Nhân: calculated live from current qiBlood above 100.
     * After breaking into Minh Kình+: permanently locked in [GameState.lockedQiBloodBonusPct].
     */
    fun activeQiBloodBonusPercent(state: GameState): Double {
        return if (state.majorRealm == MajorRealm.PHAM_NHAN) {
            val extraPoints = max(0.0, floor(state.qiBlood) - GameCatalog.PHAM_NHAN_BREAKTHROUGH_MIN)
            extraPoints * GameCatalog.QI_BLOOD_BONUS_PCT_PER_POINT
        } else {
            state.lockedQiBloodBonusPct
        }
    }

    /**
     * Exact breakthrough conversion from Phàm Nhân to Minh Kình:
     * 999 Khí Huyết = 1.000 Nội Kình.
     */
    fun convertQiBloodToInternalForce(qiBlood: Double): Double {
        return qiBlood.coerceIn(0.0, GameCatalog.PHAM_NHAN_MAX_QI_BLOOD) /
            GameCatalog.QI_BLOOD_PER_INTERNAL_FORCE
    }

    /**
     * Resource requirement to advance from the given (majorRealm, subRealm) to the next stage.
     */
    fun breakthroughRequirement(major: MajorRealm, sub: SubRealm): Double = when (major) {
        MajorRealm.PHAM_NHAN -> GameCatalog.PHAM_NHAN_BREAKTHROUGH_MIN // 100 (có thể nén tối đa 999)
        MajorRealm.MINH_KINH -> when (sub) {
            SubRealm.SO_KY -> 36.0
            SubRealm.TRUNG_KY -> 88.0
            SubRealm.HAU_KY -> 175.0
            SubRealm.VIEN_MAN -> 320.0
        }
        MajorRealm.AM_KINH -> when (sub) {
            SubRealm.SO_KY -> 520.0
            SubRealm.TRUNG_KY -> 820.0
            SubRealm.HAU_KY -> 1_220.0
            SubRealm.VIEN_MAN -> 1_780.0
        }
        MajorRealm.TONG_SU -> when (sub) {
            SubRealm.SO_KY -> 240.0
            SubRealm.TRUNG_KY -> 510.0
            SubRealm.HAU_KY -> 880.0
            SubRealm.VIEN_MAN -> 1_420.0
        }
        MajorRealm.DAI_TONG_SU -> when (sub) {
            SubRealm.SO_KY -> 2_100.0
            SubRealm.TRUNG_KY -> 3_050.0
            SubRealm.HAU_KY -> 4_250.0
            SubRealm.VIEN_MAN -> 5_650.0
        }
        MajorRealm.HAU_THIEN -> when (sub) {
            SubRealm.SO_KY -> 480.0
            SubRealm.TRUNG_KY -> 1_050.0
            SubRealm.HAU_KY -> 1_880.0
            SubRealm.VIEN_MAN -> 3_050.0
        }
        MajorRealm.TIEN_THIEN -> when (sub) {
            SubRealm.SO_KY -> 4_500.0
            SubRealm.TRUNG_KY -> 6_600.0
            SubRealm.HAU_KY -> 9_400.0
            SubRealm.VIEN_MAN -> 15_000.0
        }
    }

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
                label = "Sơ Nhập",
                levelIndex = 1,
                progressInTier = (clamped / 100.0).toFloat(),
                multiplier = 1.0,
                percentTotal = pct,
                nextStageLabel = "Tiểu Thành",
                nextThresholdXp = 100.0
            )
            clamped < 300.0 -> MasteryStage(
                label = "Tiểu Thành",
                levelIndex = 2,
                progressInTier = ((clamped - 100.0) / 200.0).toFloat(),
                multiplier = 1.25,
                percentTotal = pct,
                nextStageLabel = "Đại Thành",
                nextThresholdXp = 300.0
            )
            clamped < 600.0 -> MasteryStage(
                label = "Đại Thành",
                levelIndex = 3,
                progressInTier = ((clamped - 300.0) / 300.0).toFloat(),
                multiplier = 1.6,
                percentTotal = pct,
                nextStageLabel = "Xuất Thần",
                nextThresholdXp = 600.0
            )
            clamped < MASTERY_MAX_XP -> MasteryStage(
                label = "Xuất Thần",
                levelIndex = 4,
                progressInTier = ((clamped - 600.0) / 400.0).toFloat(),
                multiplier = 2.0,
                percentTotal = pct,
                nextStageLabel = "Viên Mãn",
                nextThresholdXp = MASTERY_MAX_XP
            )
            else -> MasteryStage(
                label = "Viên Mãn",
                levelIndex = 5,
                progressInTier = 1f,
                multiplier = 2.5,
                percentTotal = 100,
                nextStageLabel = null,
                nextThresholdXp = MASTERY_MAX_XP,
                isMastered = true
            )
        }
    }

    /**
     * Aggregates all permanent attribute bonuses from:
     * 1) Owned martial arts that have reached 100% (Viên Mãn) — active even when unequipped.
     * 2) Completed Martial Sets (all manuals in the set are Viên Mãn).
     */
    fun computePermanentMastery(state: GameState): PermanentMasterySummary {
        val masteredIds = mutableSetOf<String>()
        var statSum = StatBlock()
        var hpRegen = 0.0
        var stamRegen = 0.0

        state.ownedMartialArts.forEach { (artId, owned) ->
            if (isMartialMastered(owned.masteryXp)) {
                val def = GameCatalog.martialArtById(artId) ?: return@forEach
                masteredIds += artId
                statSum += def.statBonus
                hpRegen += def.hpRegenBonus
                stamRegen += def.staminaRegenBonus
            }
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
        val cap = state.majorRealm.baseStatCap
        val clampedBase = StatBlock(
            strength = min(state.baseStats.strength, cap),
            vitality = min(state.baseStats.vitality, cap),
            agility = min(state.baseStats.agility, cap),
            spirit = min(state.baseStats.spirit, cap),
            comprehension = min(state.baseStats.comprehension, cap)
        )

        var flatBonus = StatBlock()
        var eqHpBonus = 0.0
        var eqStamBonus = 0.0
        var eqHpRegen = 0.0
        var eqStamRegen = 0.0
        val eqCountBySet = mutableMapOf<String, Int>()

        // Equipped equipment (6 slots)
        state.equippedBySlot.values.forEach { eqId ->
            GameCatalog.equipmentById(eqId)?.let { eq ->
                flatBonus += eq.statBonus
                eqHpBonus += eq.maxHpBonus
                eqStamBonus += eq.maxStaminaBonus
                eqHpRegen += eq.hpRegenBonus
                eqStamRegen += eq.staminaRegenBonus
                eq.setId?.let { setId ->
                    eqCountBySet[setId] = (eqCountBySet[setId] ?: 0) + 1
                }
            }
        }

        // Equipment Set Bonuses (2 / 4 / 6 pieces)
        var eqSetHpRegen = 0.0
        var eqSetStamRegen = 0.0
        val activeEquipmentSets = GameCatalog.equipmentSets.mapNotNull { setDef ->
            val count = eqCountBySet[setDef.id] ?: 0
            if (count <= 0) return@mapNotNull null
            setDef.tiers.forEach { tier ->
                if (count >= tier.requiredCount) {
                    flatBonus += tier.statBonus
                    eqHpBonus += tier.maxHpBonus
                    eqStamBonus += tier.maxStaminaBonus
                    eqSetHpRegen += tier.hpRegenBonus
                    eqSetStamRegen += tier.staminaRegenBonus
                }
            }
            ActiveEquipmentSetInfo(setDef = setDef, equippedCount = count, totalPieces = 6)
        }

        // 1. Permanent bonuses from all Viên Mãn manuals & completed Martial Sets (even when unequipped)
        val permMastery = computePermanentMastery(state)
        flatBonus += permMastery.statBonus

        // 2. Active equipped Công Pháp (1 slot) & Võ Kỹ (1 slot) — skip if already Viên Mãn to avoid double-counting
        var activeMartialHpRegen = 0.0
        var activeMartialStamRegen = 0.0
        val equippedMartialIds = state.equippedCongPhapIds.take(GameCatalog.MAX_CONG_PHAP_SLOTS) +
            state.equippedVoKyIds.take(GameCatalog.MAX_VO_KY_SLOTS)
        equippedMartialIds.forEach { artId ->
            if (artId in permMastery.masteredArtIds) return@forEach
            val def = GameCatalog.martialArtById(artId) ?: return@forEach
            val owned = state.ownedMartialArts[artId] ?: return@forEach
            val stageMult = masteryStage(owned.masteryXp).multiplier
            flatBonus += StatBlock(
                strength = (def.statBonus.strength * (0.8 + 0.2 * stageMult)).roundToInt(),
                vitality = (def.statBonus.vitality * (0.8 + 0.2 * stageMult)).roundToInt(),
                agility = (def.statBonus.agility * (0.8 + 0.2 * stageMult)).roundToInt(),
                spirit = (def.statBonus.spirit * (0.8 + 0.2 * stageMult)).roundToInt(),
                comprehension = (def.statBonus.comprehension * (0.8 + 0.2 * stageMult)).roundToInt()
            )
            activeMartialHpRegen += def.hpRegenBonus
            activeMartialStamRegen += def.staminaRegenBonus
        }

        // Permanent Khí Huyết compression +% bonus applied to 5 base stats
        val qiPct = activeQiBloodBonusPercent(state)
        val pctFactor = qiPct / 100.0
        val qiStatBonus = StatBlock(
            strength = floor(clampedBase.strength * pctFactor).toInt(),
            vitality = floor(clampedBase.vitality * pctFactor).toInt(),
            agility = floor(clampedBase.agility * pctFactor).toInt(),
            spirit = floor(clampedBase.spirit * pctFactor).toInt(),
            comprehension = floor(clampedBase.comprehension * pctFactor).toInt()
        )

        val totalBonus = flatBonus + qiStatBonus
        val total = clampedBase + totalBonus

        val subRealmBonusScale = if (state.majorRealm.hasSubRealms) {
            1.0 + state.subRealm.order * 0.14
        } else 1.0

        val baseMaxHp = (state.majorRealm.baseMaxHp * subRealmBonusScale) + eqHpBonus + (total.vitality - 5).coerceAtLeast(0) * 6.0
        val baseMaxStam = (state.majorRealm.baseMaxStamina * subRealmBonusScale) + eqStamBonus + (total.agility - 5).coerceAtLeast(0) * 3.0
        val maxHp = baseMaxHp * (1.0 + permMastery.maxHpBonusPct / 100.0)
        val maxStamina = baseMaxStam * (1.0 + permMastery.maxStaminaBonusPct / 100.0)

        // Exact baseline 0.09/s + martial/equipment/set breakdowns
        val hpRegenBreakdown = RegenBreakdown(
            base = GameCatalog.BASE_HP_REGEN_PER_SEC,
            fromMartialActive = activeMartialHpRegen,
            fromMartialPermanent = permMastery.hpRegenBonus,
            fromEquipment = eqHpRegen,
            fromEquipmentSet = eqSetHpRegen,
            fromRealm = 0.0
        )
        val staminaRegenBreakdown = RegenBreakdown(
            base = GameCatalog.BASE_STAMINA_REGEN_PER_SEC,
            fromMartialActive = activeMartialStamRegen,
            fromMartialPermanent = permMastery.staminaRegenBonus,
            fromEquipment = eqStamRegen,
            fromEquipmentSet = eqSetStamRegen,
            fromRealm = 0.0
        )
        val hpRegen = hpRegenBreakdown.total
        val staminaRegen = staminaRegenBreakdown.total

        val cycleYield = calculateCycleYield(state, total)
        val cycleStamCost = when (state.majorRealm) {
            MajorRealm.PHAM_NHAN -> 0.0 // Phàm Nhân Rèn Luyện tiêu hao 99 Sinh Lực -> +1 Khí Huyết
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
            hpRegenPerSec = hpRegen,
            staminaRegenPerSec = staminaRegen,
            cycleYieldEstimate = cycleYield,
            cycleStaminaCost = cycleStamCost,
            passiveIncomePerMinCopper = passiveIncome,
            passiveIncomePerSecCopper = passiveIncomePerSec,
            cultivationSpeedBonusPct = permMastery.cultivationSpeedBonusPct,
            maxHpPercentBonus = permMastery.maxHpBonusPct,
            maxStaminaPercentBonus = permMastery.maxStaminaBonusPct,
            permanentMasterySummary = permMastery,
            hpRegenBreakdown = hpRegenBreakdown,
            staminaRegenBreakdown = staminaRegenBreakdown,
            activeEquipmentSets = activeEquipmentSets
        )
    }

    fun voQuanTrainingBuff(state: GameState): Double =
        if (state.hasJoinedSect && state.majorRealm == MajorRealm.PHAM_NHAN) {
            state.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK).toDouble()
        } else {
            0.0
        }

    /**
     * Calculates points earned upon completing one 9-second Chu Thiên cycle.
     */
    fun calculateCycleYield(state: GameState, totalStats: StatBlock): Double {
        if (!state.isQiBloodUnlocked) return 0.0
        // Phàm Nhân Rèn Luyện 9s chuyển hóa 99 Sinh Lực -> +1 Khí Huyết + buff Võ Quán theo cấp bậc
        if (state.majorRealm == MajorRealm.PHAM_NHAN) return 1.0 + voQuanTrainingBuff(state)

        var congPhapPower = 0.0
        state.equippedCongPhapIds.take(GameCatalog.MAX_CONG_PHAP_SLOTS).forEach { id ->
            val def = GameCatalog.martialArtById(id) ?: return@forEach
            val owned = state.ownedMartialArts[id] ?: return@forEach
            val masteryMult = masteryStage(owned.masteryXp).multiplier
            congPhapPower += def.baseCycleYield * def.rarity.multiplier * masteryMult
        }

        var voKyPower = 0.0
        state.equippedVoKyIds.take(GameCatalog.MAX_VO_KY_SLOTS).forEach { id ->
            val def = GameCatalog.martialArtById(id) ?: return@forEach
            val owned = state.ownedMartialArts[id] ?: return@forEach
            val masteryMult = masteryStage(owned.masteryXp).multiplier
            voKyPower += def.baseCycleYield * (0.45 + 0.15 * def.rarity.multiplier) * masteryMult * 0.6
        }

        val rawBase = max(2.0, congPhapPower + voKyPower)

        val mindMultiplier = 1.0 + (totalStats.spirit * 0.013) + (totalStats.comprehension * 0.022)
        val realmScaling = when (state.majorRealm) {
            MajorRealm.PHAM_NHAN -> 1.0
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
     * Highest MajorRealm supported by currently equipped Công Pháp / Võ Kỹ.
     * Falls back to PHAM_NHAN if nothing is equipped.
     */
    fun maxSupportedRealmForEquippedMartial(state: GameState): MajorRealm {
        val equipped = (state.equippedCongPhapIds + state.equippedVoKyIds).distinct()
        return equipped.mapNotNull { GameCatalog.martialArtById(it)?.grade?.maxRealm }
            .maxByOrNull { it.order }
            ?: MajorRealm.PHAM_NHAN
    }

    fun breakthroughPreview(state: GameState): BreakthroughPreview {
        if (state.isPeakPartOne) {
            return BreakthroughPreview(
                canBreakthrough = false,
                isPeakRealm = true,
                currentTitle = state.fullRealmTitle,
                nextTitle = "Cực Cảnh Tiên Thiên",
                requiredAmount = breakthroughRequirement(state.majorRealm, state.subRealm),
                currentAmount = state.trueQi,
                resourceName = RealmResourceType.TRUE_QI.displayName,
                conversionNote = "Bạn đã đạt Tiên Thiên Viên Mãn — đỉnh cao tuyệt đối của Cửu Tiêu Võ Đạo.",
                bonusStatNote = "Tiếp tục tu luyện Chân Khí và hoàn thiện toàn bộ bí tịch Thiên Phẩm."
            )
        }

        val maxSupportedRealm = maxSupportedRealmForEquippedMartial(state)

        if (state.majorRealm == MajorRealm.PHAM_NHAN) {
            val req = GameCatalog.PHAM_NHAN_BREAKTHROUGH_MIN
            val unlocked = state.isQiBloodUnlocked
            val gradeOk = maxSupportedRealm.order >= MajorRealm.MINH_KINH.order
            val converted = convertQiBloodToInternalForce(state.qiBlood)
            val bonusPct = activeQiBloodBonusPercent(state)
            val missingQi = max(0.0, req - if (unlocked) state.qiBlood else 0.0)
            val conditions = listOf(
                BreakthroughCondition(
                    label = "Nhập môn Võ Quán (10 Bạc)",
                    detail = if (state.hasJoinedSect) "Đã nhập môn" else "Đến Địa Đồ → Võ Quán nộp 10 bạc nhập môn",
                    met = state.hasJoinedSect
                ),
                BreakthroughCondition(
                    label = "Tâm pháp / bí tịch đạt Phàm Phẩm Trung trở lên",
                    detail = when {
                        !state.hasLearnedCongPhap -> "Chưa lĩnh ngộ Tâm Pháp"
                        gradeOk -> "Đang gắn bí tịch hỗ trợ tới ${maxSupportedRealm.displayName}"
                        else -> "Bí tịch đang gắn tối đa ${maxSupportedRealm.displayName} — cần đổi bí tịch Phàm Phẩm Trung+"
                    },
                    met = state.hasLearnedCongPhap && gradeOk
                ),
                BreakthroughCondition(
                    label = "Khí Huyết đạt tối thiểu 100",
                    detail = if (unlocked && state.qiBlood >= req) {
                        "Hiện có ${formatDecimal(state.qiBlood, 0)} / 999"
                    } else if (!unlocked) {
                        "Đang khóa — cần hoàn tất nhập môn"
                    } else {
                        "Còn thiếu ${formatDecimal(missingQi, 0)} Khí Huyết"
                    },
                    met = unlocked && state.qiBlood >= req
                )
            )
            return BreakthroughPreview(
                canBreakthrough = unlocked && gradeOk && state.qiBlood >= req,
                isPeakRealm = false,
                currentTitle = "Phàm Nhân",
                nextTitle = "Minh Kình Sơ kỳ",
                requiredAmount = req,
                currentAmount = if (unlocked) state.qiBlood else 0.0,
                resourceName = if (unlocked) "Khí Huyết" else "Đang Khóa",
                conversionNote = if (!unlocked) {
                    "Hãy đến Địa Đồ → Võ Quán nộp 10 bạc nhập môn để khai mở Khí Huyết."
                } else {
                    "Quy đổi: ${formatDecimal(state.qiBlood, 0)} Khí Huyết → ${formatDecimal(converted, 3)} Nội Kình khởi đầu (tỷ lệ 999 = 1 Nội Kình)."
                },
                bonusStatNote = if (state.qiBlood < GameCatalog.PHAM_NHAN_MAX_QI_BLOOD) {
                    "Chốt vĩnh viễn +${formatDecimal(bonusPct, 1)}% cho 5 chỉ số căn cốt. Có thể tiếp tục nén đến 999 Khí Huyết (+89.9%) trước khi đột phá!"
                } else {
                    "CỰC HẠN 999! Chốt vĩnh viễn +${formatDecimal(bonusPct, 1)}% cho 5 chỉ số căn cốt và 1.000 Nội Kình nền tảng!"
                },
                conditions = conditions
            )
        }

        val req = breakthroughRequirement(state.majorRealm, state.subRealm)
        val cur = state.currentResourceAmount
        val nextSub = state.subRealm.next()
        val nextMajor = state.majorRealm.next()
        val targetMajorRealm = if (nextSub != null) state.majorRealm else (nextMajor ?: state.majorRealm)
        val gradeSufficient = maxSupportedRealm.order >= targetMajorRealm.order

        val (nextTitle, conversionNote, statNote) = if (nextSub != null) {
            Triple(
                "${state.majorRealm.displayName} ${nextSub.displayName}",
                "Tiêu hao ${formatDecimal(req, 0)} ${state.activeResourceType.displayName} (giữ lại phần dư).",
                "Tăng +14% Sinh Lực & Thể Lực tối đa, +2 toàn bộ 5 chỉ số cơ bản."
            )
        } else {
            val targetMajor = nextMajor!!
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
                "${targetMajor.displayName} Sơ kỳ",
                note,
                "Mở trần chỉ số cơ bản lên ${targetMajor.baseStatCap}, +4 toàn bộ 5 chỉ số cơ bản."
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
