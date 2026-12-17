package com.example.model

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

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

    fun formatCompactGold(gold: Long): String =
        if (gold >= 1_000L) formatCompactInt(gold.toDouble()) else gold.toString()

    fun formatCurrencyCompact(totalCopper: Long): String {
        val b = splitCurrency(totalCopper)
        val parts = mutableListOf<String>()
        if (b.gold > 0) parts += "${formatCompactGold(b.gold)} Vàng"
        if (b.silver > 0) parts += "${b.silver} Bạc"
        if (b.copper > 0 || parts.isEmpty()) parts += "${b.copper} Đồng"
        return parts.joinToString(" ")
    }

    fun formatDecimal(value: Double, decimals: Int = 1): String {
        return String.format(Locale.US, "%.${decimals}f", value)
    }

    private fun formatTrimmed(value: Double, maxDecimals: Int): String {
        val raw = String.format(Locale.US, "%.${maxDecimals}f", value)
        return if (raw.contains('.')) raw.trimEnd('0').trimEnd('.') else raw
    }

    fun formatCompactInt(value: Double): String {
        val safe = max(0.0, value)
        return when {
            safe >= 1_000_000_000.0 -> "${formatTrimmed(safe / 1_000_000_000.0, 2)}Tỷ"
            safe >= 1_000_000.0 -> "${formatTrimmed(safe / 1_000_000.0, 2)}Tr"
            safe >= 1_000.0 -> "${formatTrimmed(safe / 1_000.0, 1)}K"
            else -> formatDecimal(safe, 0)
        }
    }

    fun formatRegenRate(value: Double): String {
        val safe = max(0.0, value)
        return when {
            safe <= 0.0 -> "0"
            safe >= 10_000.0 -> formatStatValue(safe)
            safe >= 0.01 -> formatTrimmed(safe, 2)
            else -> java.math.BigDecimal.valueOf(safe)
                .setScale(10, java.math.RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        }
    }

    fun formatStatValue(value: Double): String = when {
        value >= 1_000_000_000.0 -> "${formatTrimmed(value / 1_000_000_000.0, 2)}Tỷ"
        value >= 1_000_000.0 -> "${formatTrimmed(value / 1_000_000.0, 2)}Tr"
        value >= 10_000.0 -> "${formatTrimmed(value / 1_000.0, 1)}K"
        value > 0.0 && value < 0.1 -> formatDecimal(value, 2)
        else -> formatDecimal(value, 1)
    }

    fun statCapFor(major: MajorRealm, sub: SubRealm): Double {
        val base = RealmRegistry.fromMajorRealm(major).baseStatCap
        return if (major.hasSubRealms) base * sub.capMultiplier else base
    }

    fun satietyDecayPerGameDay(majorRealm: MajorRealm): Double =
        GameCatalog.satietyDecayPerGameDay(majorRealm)

    fun starvationHpDrainPerGameDay(majorRealm: MajorRealm): Double =
        GameCatalog.starvationHpDrainPerGameDay(majorRealm)

    fun formatProfessionStatGain(gain: Double): String = when {
        gain >= 100_000.0 -> formatStatValue(gain)
        kotlin.math.abs(gain * 10.0 - kotlin.math.round(gain * 10.0)) < 0.005 -> formatDecimal(gain, 1)
        else -> formatDecimal(gain, 2)
    }

    fun professionTierMultiplier(tier: Int): Double =
        10.0.pow(tier.coerceIn(1, GameCatalog.PROFESSION_MAX_TIER) - 1)

    fun professionRequiredXp(tier: Int, level: Int): Double {
        val safeLevel = level.coerceIn(1, GameCatalog.PROFESSION_MAX_LEVEL)
        return 5.0 * safeLevel * (safeLevel + 1) * professionTierMultiplier(tier)
    }

    fun professionXpGain(tier: Int, level: Int): Double =
        level.coerceIn(1, GameCatalog.PROFESSION_MAX_LEVEL) * professionTierMultiplier(tier)

    fun professionStatGain(tier: Int, level: Int): Double {
        val safeTier = tier.coerceIn(1, GameCatalog.PROFESSION_MAX_TIER)
        val safeLevel = level.coerceIn(1, GameCatalog.PROFESSION_MAX_LEVEL)
        val tierRealm = MajorRealm.entries.getOrNull(safeTier - 1) ?: MajorRealm.PHAM_TRAN
        val realmPeakCap = statCapFor(tierRealm, SubRealm.TRONG_10)
        return (realmPeakCap / 100.0) * safeLevel
    }

    fun professionRewardCopper(
        job: VillageJobDef,
        tier: Int,
        level: Int,
        totalLucDao: Double = 0.0,
        statCap: Double = 10.0
    ): Long {
        val safeTier = tier.coerceIn(1, GameCatalog.PROFESSION_MAX_TIER)
        val safeLevel = level.coerceIn(1, GameCatalog.PROFESSION_MAX_LEVEL)
        val tierBase = when (safeTier) {
            1 -> 1.0
            2 -> 35.0
            3 -> 1_200.0
            4 -> 25_000.0
            5 -> 300_000.0
            6 -> 4_000_000.0
            else -> 50_000_000.0
        }
        val levelMult = when (safeLevel) {
            1 -> 1.0
            2 -> 2.0
            3 -> 4.0
            4 -> 6.0
            5 -> 9.0
            6 -> 12.0
            7 -> 16.0
            8 -> 20.0
            9 -> 25.0
            else -> 30.0
        }
        val durationBonus = if (safeTier == 1 && safeLevel == 1) 1.0 else (job.durationSeconds / 5.0).coerceAtLeast(1.0)
        val lucDaoRatio = if (statCap > 0.0 && totalLucDao > 0.0) (totalLucDao / statCap).coerceIn(0.0, 1.0) else 0.0
        val lucDaoWageMult = 1.0 + 0.50 * lucDaoRatio
        return (job.rewardCopper.coerceAtLeast(1L) * tierBase * levelMult * durationBonus * lucDaoWageMult).roundToLong()
    }

    fun canEvolveProfession(progress: ProfessionProgress, majorRealm: MajorRealm): Boolean =
        progress.tier < GameCatalog.PROFESSION_MAX_TIER &&
            progress.level >= GameCatalog.PROFESSION_MAX_LEVEL &&
            majorRealm.order >= progress.tier

    fun evolveEligibleProfessions(
        professions: Map<String, ProfessionProgress>,
        majorRealm: MajorRealm
    ): Pair<Map<String, ProfessionProgress>, Int> {
        if (professions.isEmpty()) return professions to 0
        val out = professions.toMutableMap()
        var evolvedCount = 0
        professions.forEach { (id, prog) ->
            var cur = prog
            var evolvedThis = false
            while (canEvolveProfession(cur, majorRealm)) {
                cur = ProfessionProgress(tier = cur.tier + 1, level = 1, xp = 0.0)
                evolvedThis = true
            }
            if (evolvedThis) {
                out[id] = cur
                evolvedCount++
            }
        }
        return out to evolvedCount
    }

    data class ProfessionCompletionResult(
        val nextBaseStats: StatBlock,
        val nextProfessions: Map<String, ProfessionProgress>,
        val earnedCopper: Long,
        val addedStat: Double,
        val xpGain: Double,
        val leveledUp: Boolean,
        val newLevel: Int,
        val evolvedToTier: Int?
    )

    fun applyProfessionCompletion(state: GameState, job: VillageJobDef): ProfessionCompletionResult {
        val curProg = state.professions[job.id] ?: ProfessionProgress()
        val safeTier = curProg.tier.coerceIn(1, GameCatalog.PROFESSION_MAX_TIER)
        val safeLevel = curProg.level.coerceIn(1, GameCatalog.PROFESSION_MAX_LEVEL)

        val stats = computeStats(state)
        val earnedCopper = professionRewardCopper(
            job = job,
            tier = safeTier,
            level = safeLevel,
            totalLucDao = stats.total.lucDao,
            statCap = stats.statCap
        )
        val statCap = stats.statCap
        val rawGain = professionStatGain(safeTier, safeLevel)

        val (nextStats, addedStat) = when (job.statType) {
            RootStatType.LUC_DAO -> {
                val nextVal = min(statCap, max(state.baseStats.lucDao, state.baseStats.lucDao + rawGain))
                state.baseStats.copy(lucDao = nextVal) to (nextVal - state.baseStats.lucDao).coerceAtLeast(0.0)
            }
            RootStatType.THAN_PHAP -> {
                val nextVal = min(statCap, max(state.baseStats.thanPhap, state.baseStats.thanPhap + rawGain))
                state.baseStats.copy(thanPhap = nextVal) to (nextVal - state.baseStats.thanPhap).coerceAtLeast(0.0)
            }
            RootStatType.THE_PHACH -> {
                val nextVal = min(statCap, max(state.baseStats.thePhach, state.baseStats.thePhach + rawGain))
                state.baseStats.copy(thePhach = nextVal) to (nextVal - state.baseStats.thePhach).coerceAtLeast(0.0)
            }
            RootStatType.NGO_TINH -> {
                val nextVal = min(statCap, max(state.baseStats.ngoTinh, state.baseStats.ngoTinh + rawGain))
                state.baseStats.copy(ngoTinh = nextVal) to (nextVal - state.baseStats.ngoTinh).coerceAtLeast(0.0)
            }
            RootStatType.CAN_CO -> {
                val nextVal = min(statCap, max(state.baseStats.canCo, state.baseStats.canCo + rawGain))
                state.baseStats.copy(canCo = nextVal) to (nextVal - state.baseStats.canCo).coerceAtLeast(0.0)
            }
        }

        val xpGain = professionXpGain(safeTier, safeLevel)
        var tier = safeTier
        var level = safeLevel
        var xp = curProg.xp.coerceAtLeast(0.0) + xpGain
        var leveledUp = false

        while (level < GameCatalog.PROFESSION_MAX_LEVEL) {
            val req = professionRequiredXp(tier, level)
            if (xp >= req) {
                xp -= req
                level += 1
                leveledUp = true
            } else {
                break
            }
        }

        if (level >= GameCatalog.PROFESSION_MAX_LEVEL) {
            val maxXpAtLv10 = professionRequiredXp(tier, GameCatalog.PROFESSION_MAX_LEVEL)
            xp = min(xp, maxXpAtLv10)
        }

        var nextProg = ProfessionProgress(tier = tier, level = level, xp = xp)
        var evolvedToTier: Int? = null
        while (canEvolveProfession(nextProg, state.majorRealm)) {
            nextProg = ProfessionProgress(tier = nextProg.tier + 1, level = 1, xp = 0.0)
            evolvedToTier = nextProg.tier
        }

        val nextProfessions = state.professions.toMutableMap().apply {
            this[job.id] = nextProg
        }

        return ProfessionCompletionResult(
            nextBaseStats = nextStats,
            nextProfessions = nextProfessions,
            earnedCopper = earnedCopper,
            addedStat = addedStat,
            xpGain = xpGain,
            leveledUp = leveledUp,
            newLevel = nextProg.level,
            evolvedToTier = evolvedToTier
        )
    }

    fun formatResourceAmount(type: RealmResourceType, amount: Double): String = when (type) {
        RealmResourceType.LOCKED -> "0"
        RealmResourceType.QI_BLOOD -> formatCompactInt(amount)
        else -> when {
            amount >= 10_000.0 -> formatStatValue(amount)
            amount < 10.0 -> formatDecimal(amount, 3)
            else -> formatDecimal(amount, 1)
        }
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

    const val KHAI_MACH_STARTER_XP_REQ: Double = 2_500.0 // Cấp 3 Thuần Thục Bát Đoạn Cẩm

    /**
     * Công pháp nhập môn (Bát Đoạn Cẩm) đã đạt mốc Thuần Thục (2.500 EXP) để mở Khai Mạch chưa.
     */
    fun isStarterManualKhaiMachReady(state: GameState): Boolean {
        val starterXp = state.ownedMartialArts["vk_bat_doan_cam"]?.masteryXp ?: 0.0
        return starterXp >= KHAI_MACH_STARTER_XP_REQ
    }

    /**
     * Điều kiện khai mở thanh Tu Vi (Khí Huyết) Phàm Trần Chặng 2:
     * Đã nhập môn Võ Quán, công pháp nhập môn đạt mốc Thuần Thục (2.500 EXP), và sở hữu đủ Bộ Vật Phẩm Khai Mạch.
     */
    fun canActivateKhaiMach(state: GameState): Boolean =
        !state.isDeceased &&
            state.hasJoinedSect &&
            !state.hasCompletedKhaiMach &&
            isStarterManualKhaiMachReady(state) &&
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
     * Nén Khí Huyết (101..999) chỉ quy đổi sang Nội Kình khi đột phá Minh Kình
     * và ghi nhận mốc Thập Tuyệt; không cộng thêm % vào Ngũ Đại Căn Cốt.
     */
    fun activeQiBloodBonusPercent(state: GameState): Double = 0.0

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
        MajorRealm.PHAM_TRAN -> GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN // 200 (có thể nén tối đa 999)
        MajorRealm.MINH_KINH -> when (sub) {
            SubRealm.TRONG_1 -> 120.0
            SubRealm.TRONG_2 -> 200.0
            SubRealm.TRONG_3 -> 300.0
            SubRealm.TRONG_4 -> 430.0
            SubRealm.TRONG_5 -> 600.0
            SubRealm.TRONG_6 -> 810.0
            SubRealm.TRONG_7 -> 1_040.0
            SubRealm.TRONG_8 -> 1_250.0
            SubRealm.TRONG_9 -> 1_470.0
            SubRealm.TRONG_10 -> 1_760.0
        }
        MajorRealm.AM_KINH -> when (sub) {
            SubRealm.TRONG_1 -> 1_840.0
            SubRealm.TRONG_2 -> 2_360.0
            SubRealm.TRONG_3 -> 2_960.0
            SubRealm.TRONG_4 -> 3_640.0
            SubRealm.TRONG_5 -> 4_440.0
            SubRealm.TRONG_6 -> 5_400.0
            SubRealm.TRONG_7 -> 6_500.0
            SubRealm.TRONG_8 -> 7_100.0
            SubRealm.TRONG_9 -> 7_800.0
            SubRealm.TRONG_10 -> 9_300.0
        }
        MajorRealm.TONG_SU -> when (sub) {
            SubRealm.TRONG_1 -> 880.0
            SubRealm.TRONG_2 -> 1_320.0
            SubRealm.TRONG_3 -> 1_880.0
            SubRealm.TRONG_4 -> 2_520.0
            SubRealm.TRONG_5 -> 3_280.0
            SubRealm.TRONG_6 -> 4_200.0
            SubRealm.TRONG_7 -> 5_300.0
            SubRealm.TRONG_8 -> 5_960.0
            SubRealm.TRONG_9 -> 6_640.0
            SubRealm.TRONG_10 -> 8_000.0
        }
        MajorRealm.DAI_TONG_SU -> when (sub) {
            SubRealm.TRONG_1 -> 8_000.0
            SubRealm.TRONG_2 -> 9_700.0
            SubRealm.TRONG_3 -> 11_600.0
            SubRealm.TRONG_4 -> 13_800.0
            SubRealm.TRONG_5 -> 16_200.0
            SubRealm.TRONG_6 -> 18_800.0
            SubRealm.TRONG_7 -> 21_600.0
            SubRealm.TRONG_8 -> 23_800.0
            SubRealm.TRONG_9 -> 26_000.0
            SubRealm.TRONG_10 -> 30_000.0
        }
        MajorRealm.HAU_THIEN -> when (sub) {
            SubRealm.TRONG_1 -> 1_900.0
            SubRealm.TRONG_2 -> 2_900.0
            SubRealm.TRONG_3 -> 4_100.0
            SubRealm.TRONG_4 -> 5_640.0
            SubRealm.TRONG_5 -> 7_360.0
            SubRealm.TRONG_6 -> 9_500.0
            SubRealm.TRONG_7 -> 12_000.0
            SubRealm.TRONG_8 -> 13_500.0
            SubRealm.TRONG_9 -> 15_000.0
            SubRealm.TRONG_10 -> 18_200.0
        }
        MajorRealm.TIEN_THIEN -> when (sub) {
            SubRealm.TRONG_1 -> 17_600.0
            SubRealm.TRONG_2 -> 21_600.0
            SubRealm.TRONG_3 -> 26_000.0
            SubRealm.TRONG_4 -> 31_200.0
            SubRealm.TRONG_5 -> 37_200.0
            SubRealm.TRONG_6 -> 47_600.0
            SubRealm.TRONG_7 -> 59_600.0
            SubRealm.TRONG_8 -> 73_600.0
            SubRealm.TRONG_9 -> 88_000.0
            SubRealm.TRONG_10 -> 112_000.0
        }
    }

    fun cultivationMaxFor(major: MajorRealm, sub: SubRealm): Double =
        if (major == MajorRealm.PHAM_TRAN) GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
        else breakthroughRequirement(major, sub)

    /**
     * Mastery stage for an owned Bí Tịch (10 cấp thuần thục, lũy tiến x5 từ 100 đến 40.000.000).
     * 40_000_000.0 XP = Cấp 10 Viên Mãn -> permanently engraves full attributes & contributes to Set Bonus.
     */
    val MASTERY_STAGE_THRESHOLDS: DoubleArray = doubleArrayOf(
        100.0,
        500.0,
        2_500.0,
        12_500.0,
        62_500.0,
        312_500.0,
        1_562_500.0,
        7_812_500.0,
        40_000_000.0
    )
    const val MASTERY_MAX_XP: Double = 40_000_000.0

    fun isMartialMastered(xp: Double): Boolean = xp >= MASTERY_MAX_XP

    fun formatXpValue(xp: Double): String {
        val safe = max(0.0, xp)
        return when {
            safe >= 1_000_000_000.0 -> "${formatTrimmed(safe / 1_000_000_000.0, if (safe >= 10_000_000_000.0) 1 else 2)}Tỷ"
            safe >= 1_000_000.0 -> "${formatTrimmed(safe / 1_000_000.0, if (safe >= 10_000_000.0) 1 else 2)}Tr"
            safe >= 1_000.0 -> "${formatTrimmed(safe / 1_000.0, if (safe >= 10_000.0) 1 else 2)}K"
            else -> formatDecimal(safe, 0)
        }
    }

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
        if (clamped >= MASTERY_MAX_XP) {
            return MasteryStage(
                label = "Cấp 10 • Viên Mãn",
                levelIndex = 10,
                progressInTier = 1f,
                multiplier = 2.5,
                percentTotal = 100,
                nextStageLabel = null,
                nextThresholdXp = MASTERY_MAX_XP,
                isMastered = true
            )
        }
        var tierIdx = 0
        for (i in MASTERY_STAGE_THRESHOLDS.indices) {
            if (clamped < MASTERY_STAGE_THRESHOLDS[i]) {
                tierIdx = i
                break
            }
        }
        val prevThreshold = if (tierIdx == 0) 0.0 else MASTERY_STAGE_THRESHOLDS[tierIdx - 1]
        val nextThreshold = MASTERY_STAGE_THRESHOLDS[tierIdx]
        val span = (nextThreshold - prevThreshold).coerceAtLeast(1.0)
        val progress = ((clamped - prevThreshold) / span).toFloat().coerceIn(0f, 1f)
        val levelIndex = tierIdx + 1
        val nextStageLabel = if (levelIndex < 9) "Cấp ${levelIndex + 1}" else "Cấp 10 • Viên Mãn"
        val tierCount = MASTERY_STAGE_THRESHOLDS.size.toFloat()
        val pct = floor(((tierIdx + progress) / tierCount) * 100f).toInt().coerceIn(0, 99)
        return MasteryStage(
            label = "Cấp $levelIndex",
            levelIndex = levelIndex,
            progressInTier = progress,
            multiplier = 1.0 + (levelIndex - 1) * 0.15,
            percentTotal = pct,
            nextStageLabel = nextStageLabel,
            nextThresholdXp = nextThreshold,
            isMastered = false
        )
    }

    fun pedestalMaxSlotsFor(pedestalLevel: Int): Int =
        GameCatalog.pedestalLevelDef(pedestalLevel).maxSlots

    fun normalizedHungManualIds(state: GameState): List<String> {
        val maxSlots = pedestalMaxSlotsFor(state.pedestalLevel)
        return state.pedestalHungManualIds
            .distinct()
            .filter { id ->
                if (id == GameCatalog.CORE_MARTIAL_ID) {
                    isCoreBanMenhActive(state) && !isMartialMastered(state.coreMartialMasteryXp)
                } else {
                    val owned = state.ownedMartialArts[id]
                    owned != null && GameCatalog.martialArtById(id) != null && !isMartialMastered(owned.masteryXp)
                }
            }
            .take(maxSlots)
    }

    fun pedestalUpgradeCheck(state: GameState): Pair<Boolean, String> {
        if (state.pedestalLevel >= GameCatalog.MAX_PEDESTAL_LEVEL) {
            return false to "Đài Tự Động Treo đã đạt cấp tối đa ${GameCatalog.MAX_PEDESTAL_LEVEL}."
        }
        val nextDef = GameCatalog.pedestalLevelDef(state.pedestalLevel + 1)
        if (state.majorRealm.order < nextDef.requiredRealm.order) {
            return false to "Cần đạt cảnh giới ${nextDef.requiredRealm.displayName} để nâng cấp ${nextDef.name}."
        }
        if (state.totalCopper < nextDef.upgradeCostCopper) {
            return false to "Cần ${formatCurrencyCompact(nextDef.upgradeCostCopper)} để nâng cấp ${nextDef.name}."
        }
        return true to "Đủ điều kiện nâng cấp lên ${nextDef.name}."
    }

    fun pedestalExpPerSecForManual(
        pedestalLevel: Int,
        rarity: ItemRarity,
        totalStats: StatBlock
    ): Double {
        val def = GameCatalog.pedestalLevelDef(pedestalLevel)
        val mindFactor = 1.0 + ln(1.0 + max(0.0, totalStats.ngoTinh)) * 0.25
        return (def.expPerSec * mindFactor) / rarity.masteryXpScale
    }

    fun advancePedestal(
        state: GameState,
        effectiveActivitySec: Double,
        totalStats: StatBlock
    ): PedestalTickResult {
        val cleanHung = normalizedHungManualIds(state)
        if (cleanHung.isEmpty() || effectiveActivitySec <= 0.0) {
            val synced = if (cleanHung != state.pedestalHungManualIds) {
                state.copy(pedestalHungManualIds = cleanHung)
            } else state
            return PedestalTickResult(nextState = synced)
        }

        val def = GameCatalog.pedestalLevelDef(state.pedestalLevel)
        val initialCostPerSec = cleanHung.size * def.costPerSecCopper
        if (state.pedestalFundCopper <= 0.0 && initialCostPerSec > 0.0) {
            val synced = if (cleanHung != state.pedestalHungManualIds) {
                state.copy(pedestalHungManualIds = cleanHung)
            } else state
            return PedestalTickResult(nextState = synced, ranOutOfFund = false)
        }

        val beforePerm = computePermanentMastery(state)
        val updatedOwned = state.ownedMartialArts.toMutableMap()
        var nextCoreXp = state.coreMartialMasteryXp
        var gainedXpTotal = 0.0
        var spentCopperTotal = 0.0
        var remFund = state.pedestalFundCopper
        var remActivity = effectiveActivitySec
        val activeHung = cleanHung.toMutableList()
        val newlyMasteredIds = mutableListOf<String>()
        val newlyMasteredNames = mutableListOf<String>()
        var ranOutOfFund = false
        var guard = 0

        while (remActivity > 1e-9 && activeHung.isNotEmpty() && guard < 12) {
            guard++
            val costPerSecTotal = activeHung.size * def.costPerSecCopper
            if (costPerSecTotal > 0.0 && remFund <= 0.0) {
                ranOutOfFund = true
                break
            }

            // Tìm thời điểm bí tịch gần Viên Mãn nhất trong các ô đang treo
            var earliestCompletionSec = remActivity
            activeHung.forEach { artId ->
                if (artId == GameCatalog.CORE_MARTIAL_ID) {
                    val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
                    val rate = pedestalExpPerSecForManual(state.pedestalLevel, coreDef.rarity, totalStats)
                    if (rate > 0.0) {
                        val needed = ((MASTERY_MAX_XP - nextCoreXp).coerceAtLeast(0.0)) / rate
                        if (needed < earliestCompletionSec) earliestCompletionSec = needed
                    }
                } else {
                    val existing = updatedOwned[artId] ?: return@forEach
                    val artDef = GameCatalog.martialArtById(artId) ?: return@forEach
                    val rate = pedestalExpPerSecForManual(state.pedestalLevel, artDef.rarity, totalStats)
                    if (rate > 0.0) {
                        val needed = ((MASTERY_MAX_XP - existing.masteryXp).coerceAtLeast(0.0)) / rate
                        if (needed < earliestCompletionSec) earliestCompletionSec = needed
                    }
                }
            }

            val windowSec = min(remActivity, earliestCompletionSec.coerceAtLeast(0.0))
            val insufficientForWindow = costPerSecTotal > 0.0 &&
                remFund + 1e-6 < costPerSecTotal * windowSec
            val stepSec = when {
                costPerSecTotal <= 0.0 -> windowSec
                insufficientForWindow && remActivity >= 1.0 ->
                    floor(remFund / costPerSecTotal).coerceAtMost(windowSec)
                insufficientForWindow -> 0.0
                else -> windowSec
            }

            if (stepSec > 0.0) {
                val masteredThisStep = mutableSetOf<String>()
                activeHung.forEach { artId ->
                    if (artId == GameCatalog.CORE_MARTIAL_ID) {
                        val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
                        val rate = pedestalExpPerSecForManual(state.pedestalLevel, coreDef.rarity, totalStats)
                        val prevXp = nextCoreXp
                        val newXp = min(MASTERY_MAX_XP, prevXp + rate * stepSec)
                        gainedXpTotal += (newXp - prevXp).coerceAtLeast(0.0)
                        nextCoreXp = newXp
                        if (!isMartialMastered(prevXp) && isMartialMastered(newXp)) {
                            newlyMasteredIds += artId
                            newlyMasteredNames += coreDef.name
                            masteredThisStep += artId
                        }
                    } else {
                        val existing = updatedOwned[artId] ?: return@forEach
                        val artDef = GameCatalog.martialArtById(artId) ?: return@forEach
                        val rate = pedestalExpPerSecForManual(state.pedestalLevel, artDef.rarity, totalStats)
                        val prevXp = existing.masteryXp
                        val newXp = min(MASTERY_MAX_XP, prevXp + rate * stepSec)
                        gainedXpTotal += (newXp - prevXp).coerceAtLeast(0.0)
                        updatedOwned[artId] = existing.copy(masteryXp = newXp)
                        if (!isMartialMastered(prevXp) && isMartialMastered(newXp)) {
                            newlyMasteredIds += artId
                            newlyMasteredNames += artDef.name
                            masteredThisStep += artId
                        }
                    }
                }
                val spent = costPerSecTotal * stepSec
                spentCopperTotal += spent
                remFund = (remFund - spent).let { if (it < 1e-6) 0.0 else it }
                remActivity = (remActivity - stepSec).coerceAtLeast(0.0)
                if (masteredThisStep.isNotEmpty()) {
                    activeHung.removeAll(masteredThisStep)
                }
            }

            if (insufficientForWindow || (costPerSecTotal > 0.0 && remFund <= 0.0 && activeHung.isNotEmpty())) {
                ranOutOfFund = true
                break
            }
            if (stepSec <= 0.0) break
        }

        val refundedCopper = if (ranOutOfFund && remFund > 0.0) {
            floor(remFund * 0.5).toLong()
        } else 0L
        val remainingFund = if (ranOutOfFund) 0.0 else remFund
        val remainingHung = if (ranOutOfFund) {
            emptyList()
        } else {
            activeHung.toList()
        }
        val nextState = state.copy(
            totalCopper = state.totalCopper + refundedCopper,
            ownedMartialArts = updatedOwned,
            coreMartialMasteryXp = nextCoreXp,
            pedestalFundCopper = remainingFund,
            pedestalHungManualIds = remainingHung
        )

        val afterPerm = computePermanentMastery(nextState)
        val newSets = (afterPerm.completedSetIds - beforePerm.completedSetIds)
            .mapNotNull { GameCatalog.martialSetById(it)?.name }

        return PedestalTickResult(
            nextState = nextState,
            spentCopper = spentCopperTotal,
            gainedXpTotal = gainedXpTotal,
            newlyMasteredNames = newlyMasteredNames,
            newlyCompletedSetNames = newSets,
            ranOutOfFund = ranOutOfFund,
            refundedCopper = refundedCopper
        )
    }

    /**
     * Tháo 1 bí tịch khỏi Đài Tự Động Treo và hoàn trả 50% phần quỹ Đồng chưa tiêu thụ của ô đó.
     */
    fun unmountPedestalManual(state: GameState, artId: String): PedestalUnmountResult {
        val cleanHung = normalizedHungManualIds(state)
        if (artId !in cleanHung) {
            return PedestalUnmountResult(nextState = state, wasMounted = false)
        }
        val name = if (artId == GameCatalog.CORE_MARTIAL_ID) {
            "Cửu Tiêu Thập Tuyệt Quyết"
        } else {
            GameCatalog.martialArtById(artId)?.name ?: "Bí tịch"
        }
        val slotShare = if (state.pedestalFundCopper > 0.0) {
            state.pedestalFundCopper / cleanHung.size.toDouble()
        } else 0.0
        val refundedCopper = floor(slotShare * 0.5).toLong()
        val remainingFund = (state.pedestalFundCopper - slotShare).let { if (it < 1e-6) 0.0 else it }
        val nextState = state.copy(
            totalCopper = state.totalCopper + refundedCopper,
            pedestalFundCopper = remainingFund,
            pedestalHungManualIds = cleanHung - artId
        )
        return PedestalUnmountResult(
            nextState = nextState,
            unmountedName = name,
            refundedCopper = refundedCopper,
            wasMounted = true
        )
    }

    fun coreMartialUpgradePreview(state: GameState): CoreMartialUpgradePreview {
        if (state.coreMartialTier >= GameCatalog.MAX_CORE_MARTIAL_TIER) {
            return CoreMartialUpgradePreview(
                canUpgrade = false,
                isMaxTier = true,
                currentTier = state.coreMartialTier,
                nextTier = state.coreMartialTier,
                requiredItemName = "",
                requiredItemCount = 0,
                ownedItemCount = 0,
                copperCost = 0L
            )
        }
        val req = GameCatalog.coreMartialEvolutionReqFor(state.coreMartialTier)
            ?: return CoreMartialUpgradePreview(
                canUpgrade = false,
                isMaxTier = true,
                currentTier = state.coreMartialTier,
                nextTier = state.coreMartialTier,
                requiredItemName = "",
                requiredItemCount = 0,
                ownedItemCount = 0,
                copperCost = 0L
            )
        val permMasteredCount = computePermanentMastery(state).masteredArtIds.size
        val minStat = state.baseStats.minStat()
        val ownedItemCount = state.consumables[req.requiredItemId] ?: 0
        val itemName = GameCatalog.consumableById(req.requiredItemId)?.name ?: req.requiredItemId

        val realmMet = state.majorRealm.order > req.requiredMajorRealm.order ||
            (state.majorRealm == req.requiredMajorRealm && state.subRealm.order >= req.requiredSubRealm.order)
        val manualsMet = permMasteredCount >= req.requiredMasteredManualsCount
        val statMet = minStat >= req.requiredMinBaseStat
        val resourceMet = ownedItemCount >= req.requiredItemCount && state.totalCopper >= req.copperCost

        val reqRealmText = if (req.requiredMajorRealm.hasSubRealms) {
            "${req.requiredMajorRealm.displayName} ${req.requiredSubRealm.displayName}"
        } else {
            req.requiredMajorRealm.displayName
        }
        val conditions = listOf(
            BreakthroughCondition(
                label = "Cảnh giới đạt $reqRealmText trở lên",
                detail = "Hiện tại: ${state.fullRealmTitle}",
                met = realmMet
            ),
            BreakthroughCondition(
                label = "Bí Tịch Viên Mãn (Cấp 10): ${req.requiredMasteredManualsCount} môn",
                detail = "Hiện có: $permMasteredCount / ${req.requiredMasteredManualsCount} môn Viên Mãn",
                met = manualsMet
            ),
            BreakthroughCondition(
                label = "Ngũ Đại Căn Cốt tối thiểu ${formatStatValue(req.requiredMinBaseStat)}",
                detail = "Thấp nhất hiện tại: ${formatStatValue(minStat)} / ${formatStatValue(req.requiredMinBaseStat)}",
                met = statMet
            ),
            BreakthroughCondition(
                label = "Tài nguyên: ${req.requiredItemCount}x $itemName & ${formatCurrencyCompact(req.copperCost)}",
                detail = "Trong túi: $ownedItemCount/${req.requiredItemCount} • Ngân lượng: ${formatCurrencyCompact(state.totalCopper)}",
                met = resourceMet
            )
        )

        return CoreMartialUpgradePreview(
            canUpgrade = conditions.all { it.met },
            isMaxTier = false,
            currentTier = state.coreMartialTier,
            nextTier = req.toTier,
            requiredItemName = itemName,
            requiredItemCount = req.requiredItemCount,
            ownedItemCount = ownedItemCount,
            copperCost = req.copperCost,
            conditions = conditions
        )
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
        var maxHpSum = 0.0
        var maxStamSum = 0.0

        state.ownedMartialArts.forEach { (artId, owned) ->
            if (artId == GameCatalog.CORE_MARTIAL_ID) return@forEach
            if (isMartialMastered(owned.masteryXp)) {
                val def = GameCatalog.martialArtById(artId) ?: return@forEach
                masteredIds += artId
                statSum += def.statBonus
                hpRegen += def.hpRegenBonus
                stamRegen += def.staminaRegenBonus
                maxHpSum += def.maxHpBonus
                maxStamSum += def.maxStaminaBonus
            }
        }

        if (isCoreBanMenhActive(state) && isMartialMastered(state.coreMartialMasteryXp)) {
            val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
            masteredIds += GameCatalog.CORE_MARTIAL_ID
            statSum += coreDef.statBonus
            hpRegen += coreDef.hpRegenBonus
            stamRegen += coreDef.staminaRegenBonus
            maxHpSum += coreDef.maxHpBonus
            maxStamSum += coreDef.maxStaminaBonus
        }

        val completedSets = mutableSetOf<String>()
        var speedPct = 0.0
        var maxHpPct = 0.0
        var maxStamPct = 0.0
        var totalStatsPct = 0.0

        GameCatalog.martialSets.forEach { set ->
            if (set.martialArtIds.isNotEmpty() && set.martialArtIds.all { it in masteredIds }) {
                completedSets += set.id
                statSum += set.statBonus
                hpRegen += set.hpRegenBonus
                stamRegen += set.staminaRegenBonus
                speedPct += set.cultivationSpeedBonusPct
                maxHpPct += set.maxHpBonusPct
                maxStamPct += set.maxStaminaBonusPct
                totalStatsPct += set.totalStatsBonusPct
            }
        }

        return PermanentMasterySummary(
            masteredArtIds = masteredIds,
            completedSetIds = completedSets,
            statBonus = statSum,
            hpRegenBonus = hpRegen,
            staminaRegenBonus = stamRegen,
            maxHpBonus = maxHpSum,
            maxStaminaBonus = maxStamSum,
            cultivationSpeedBonusPct = speedPct,
            maxHpBonusPct = maxHpPct,
            maxStaminaBonusPct = maxStamPct,
            totalStatsBonusPct = totalStatsPct
        )
    }

    fun statLineCount(stats: StatBlock): Int {
        var count = 0
        if (stats.lucDao > 0.0) count++
        if (stats.thanPhap > 0.0) count++
        if (stats.thePhach > 0.0) count++
        if (stats.ngoTinh > 0.0) count++
        if (stats.canCo > 0.0) count++
        return count
    }

    fun requiredStatLinesForTier(
        tier: Int,
        slot: EquipmentSlot,
        isDefaultEvolving: Boolean = false
    ): Int = when (tier.coerceIn(1, GameCatalog.MAX_EQUIPMENT_TIER)) {
        in 1..3 -> 1
        in 4..6 -> 2
        in 7..9 -> 3
        else -> if (slot == EquipmentSlot.PHU_KIEN || isDefaultEvolving) 5 else 4
    }

    fun effectiveEquipmentTier(state: GameState, eq: EquipmentDef): Int {
        val stored = state.equipmentTiers[eq.id] ?: eq.rarity.tier
        return stored.coerceIn(eq.rarity.tier, GameCatalog.MAX_EQUIPMENT_TIER)
    }

    fun effectiveEquipmentEnhance(state: GameState, eqId: String): Int =
        (state.equipmentEnhanceLevels[eqId] ?: 0).coerceIn(0, GameCatalog.MAX_EQUIPMENT_ENHANCE)

    fun effectiveEquipmentRarity(state: GameState, eq: EquipmentDef): ItemRarity =
        ItemRarity.fromTier(effectiveEquipmentTier(state, eq))

    fun effectiveEquipmentStatBonus(
        eq: EquipmentDef,
        tier: Int = eq.rarity.tier,
        enhanceLevel: Int = 0
    ): StatBlock {
        val safeTier = tier.coerceIn(eq.rarity.tier, GameCatalog.MAX_EQUIPMENT_TIER)
        val safeEnhance = enhanceLevel.coerceIn(0, GameCatalog.MAX_EQUIPMENT_ENHANCE)
        val reqLines = requiredStatLinesForTier(safeTier, eq.slot, eq.isDefaultEvolving)
        if (safeTier == eq.rarity.tier && safeEnhance == 0 && statLineCount(eq.statBonus) == reqLines) {
            return eq.statBonus
        }

        val primaryBase = maxOf(
            eq.statBonus.lucDao,
            eq.statBonus.thanPhap,
            eq.statBonus.thePhach,
            eq.statBonus.ngoTinh,
            eq.statBonus.canCo,
            1.0
        )
        val tierRatio = ItemRarity.fromTier(safeTier).multiplier / eq.rarity.multiplier.coerceAtLeast(1.0)
        val enhanceMult = 1.0 + safeEnhance * 0.12
        val scaledPrimary = (primaryBase * tierRatio * enhanceMult).roundToInt().toDouble().coerceAtLeast(1.0)

        val orderedPriority = buildList {
            eq.statPriority.forEach { if (it !in this) add(it) }
            RootStatType.entries.forEach { if (it !in this) add(it) }
        }
        val ratios = doubleArrayOf(1.0, 0.72, 0.55, 0.42, 0.35)
        var lucDao = 0.0
        var thanPhap = 0.0
        var thePhach = 0.0
        var ngoTinh = 0.0
        var canCo = 0.0

        for (i in 0 until reqLines.coerceIn(1, 5)) {
            val amount = if (i == 0) scaledPrimary else (scaledPrimary * ratios[i]).roundToInt().toDouble().coerceAtLeast(1.0)
            when (orderedPriority[i]) {
                RootStatType.LUC_DAO -> lucDao = amount
                RootStatType.THAN_PHAP -> thanPhap = amount
                RootStatType.THE_PHACH -> thePhach = amount
                RootStatType.NGO_TINH -> ngoTinh = amount
                RootStatType.CAN_CO -> canCo = amount
            }
        }
        return StatBlock(
            lucDao = lucDao,
            thanPhap = thanPhap,
            thePhach = thePhach,
            ngoTinh = ngoTinh,
            canCo = canCo
        )
    }

    /**
     * Anti-inflation % of current realm's statCap granted by Phẩm 3+ equipment (including fused Phẩm 1–2 items).
     */
    fun effectiveEquipmentStatCapPct(
        eq: EquipmentDef,
        tier: Int = eq.rarity.tier,
        enhanceLevel: Int = 0
    ): StatBlock {
        val safeTier = tier.coerceIn(eq.rarity.tier, GameCatalog.MAX_EQUIPMENT_TIER)
        if (safeTier < 3) return StatBlock()
        val safeEnhance = enhanceLevel.coerceIn(0, GameCatalog.MAX_EQUIPMENT_ENHANCE)
        val reqLines = requiredStatLinesForTier(safeTier, eq.slot, eq.isDefaultEvolving)
        val primaryCapPct = (safeTier - 2) * 0.25 * (1.0 + safeEnhance * 0.12)
        val orderedPriority = buildList {
            eq.statPriority.forEach { if (it !in this) add(it) }
            RootStatType.entries.forEach { if (it !in this) add(it) }
        }
        val ratios = doubleArrayOf(1.0, 0.72, 0.55, 0.42, 0.35)
        var lucDao = 0.0
        var thanPhap = 0.0
        var thePhach = 0.0
        var ngoTinh = 0.0
        var canCo = 0.0

        for (i in 0 until reqLines.coerceIn(1, 5)) {
            val pct = primaryCapPct * ratios[i]
            when (orderedPriority[i]) {
                RootStatType.LUC_DAO -> lucDao = pct
                RootStatType.THAN_PHAP -> thanPhap = pct
                RootStatType.THE_PHACH -> thePhach = pct
                RootStatType.NGO_TINH -> ngoTinh = pct
                RootStatType.CAN_CO -> canCo = pct
            }
        }
        return StatBlock(
            lucDao = lucDao,
            thanPhap = thanPhap,
            thePhach = thePhach,
            ngoTinh = ngoTinh,
            canCo = canCo
        )
    }

    private fun equipmentVitalScale(eq: EquipmentDef, tier: Int, enhanceLevel: Int): Double {
        val safeTier = tier.coerceIn(eq.rarity.tier, GameCatalog.MAX_EQUIPMENT_TIER)
        val safeEnhance = enhanceLevel.coerceIn(0, GameCatalog.MAX_EQUIPMENT_ENHANCE)
        val tierRatio = ItemRarity.fromTier(safeTier).multiplier / eq.rarity.multiplier.coerceAtLeast(1.0)
        return tierRatio * (1.0 + safeEnhance * 0.10)
    }

    fun effectiveEquipmentMaxHpBonus(eq: EquipmentDef, tier: Int, enhanceLevel: Int): Double =
        eq.maxHpBonus * equipmentVitalScale(eq, tier, enhanceLevel)

    fun effectiveEquipmentMaxStaminaBonus(eq: EquipmentDef, tier: Int, enhanceLevel: Int): Double =
        eq.maxStaminaBonus * equipmentVitalScale(eq, tier, enhanceLevel)

    fun effectiveEquipmentHpRegenBonus(eq: EquipmentDef, tier: Int, enhanceLevel: Int): Double =
        eq.hpRegenBonus * equipmentVitalScale(eq, tier, enhanceLevel)

    fun effectiveEquipmentStaminaRegenBonus(eq: EquipmentDef, tier: Int, enhanceLevel: Int): Double =
        eq.staminaRegenBonus * equipmentVitalScale(eq, tier, enhanceLevel)

    fun enhanceEquipmentPreview(state: GameState, eqId: String): EquipmentEnhancePreview {
        val eq = GameCatalog.equipmentById(eqId) ?: return EquipmentEnhancePreview(
            canEnhance = false,
            isMaxEnhance = false,
            currentEnhance = 0,
            nextEnhance = 1,
            tier = 1,
            requiredMaterialDef = null,
            requiredMaterialCount = 0,
            ownedMaterialCount = 0,
            copperCost = 0L,
            reason = "Không tìm thấy trang bị."
        )
        val tier = effectiveEquipmentTier(state, eq)
        val cur = effectiveEquipmentEnhance(state, eqId)
        if (cur >= GameCatalog.MAX_EQUIPMENT_ENHANCE) {
            return EquipmentEnhancePreview(
                canEnhance = false,
                isMaxEnhance = true,
                currentEnhance = cur,
                nextEnhance = cur,
                tier = tier,
                requiredMaterialDef = null,
                requiredMaterialCount = 0,
                ownedMaterialCount = 0,
                copperCost = 0L,
                reason = "Đã đạt cường hóa tối đa +${GameCatalog.MAX_EQUIPMENT_ENHANCE}."
            )
        }
        val next = cur + 1
        val mat = GameCatalog.mineralForTier(tier)
        val reqCount = 1 + (next - 1) / 3
        val owned = state.equipmentMaterials[mat.id] ?: 0
        val cost = mat.priceCopper * reqCount * 2L
        val ownedEq = eqId in state.ownedEquipmentIds
        val reason = when {
            !ownedEq -> "Chưa sở hữu trang bị."
            owned < reqCount -> "Thiếu ${reqCount - owned}x ${mat.name}."
            state.totalCopper < cost -> "Cần ${formatCurrencyCompact(cost)}."
            else -> "Sẵn sàng cường hóa +$next."
        }
        return EquipmentEnhancePreview(
            canEnhance = ownedEq && owned >= reqCount && state.totalCopper >= cost,
            isMaxEnhance = false,
            currentEnhance = cur,
            nextEnhance = next,
            tier = tier,
            requiredMaterialDef = mat,
            requiredMaterialCount = reqCount,
            ownedMaterialCount = owned,
            copperCost = cost,
            reason = reason
        )
    }

    fun fuseEquipmentPreview(state: GameState, eqId: String): EquipmentFusePreview {
        val eq = GameCatalog.equipmentById(eqId) ?: return EquipmentFusePreview(
            canFuse = false,
            isMaxTier = false,
            currentTier = 1,
            nextTier = 1,
            requiredBlankDef = null,
            requiredBlankCount = 0,
            ownedBlankCount = 0,
            requiredMineralDef = null,
            requiredMineralCount = 0,
            ownedMineralCount = 0,
            requiredRealm = MajorRealm.PHAM_TRAN,
            copperCost = 0L,
            reason = "Không tìm thấy trang bị."
        )
        val curTier = effectiveEquipmentTier(state, eq)
        if (curTier >= GameCatalog.MAX_EQUIPMENT_TIER) {
            return EquipmentFusePreview(
                canFuse = false,
                isMaxTier = true,
                currentTier = curTier,
                nextTier = curTier,
                requiredBlankDef = null,
                requiredBlankCount = 0,
                ownedBlankCount = 0,
                requiredMineralDef = null,
                requiredMineralCount = 0,
                ownedMineralCount = 0,
                requiredRealm = MajorRealm.TIEN_THIEN,
                copperCost = 0L,
                reason = "Đã đạt Thập Tuyệt (10 Phẩm) tối thượng."
            )
        }
        val nextTier = curTier + 1
        val blankDef = GameCatalog.blankForTargetTier(nextTier)
        val mineralDef = GameCatalog.mineralForTier(nextTier)
        val reqBlank = 1
        val reqMineral = 1 + (nextTier / 3)
        val ownedBlank = state.equipmentMaterials[blankDef.id] ?: 0
        val ownedMineral = state.equipmentMaterials[mineralDef.id] ?: 0
        val reqRealm = GameCatalog.minRealmForEquipmentTier(nextTier)
        val cost = (blankDef.priceCopper + mineralDef.priceCopper * reqMineral) * 2L
        val ownedEq = eqId in state.ownedEquipmentIds
        val realmMet = state.majorRealm.order >= reqRealm.order
        val reason = when {
            !ownedEq -> "Chưa sở hữu trang bị."
            !realmMet -> "Cần cảnh giới ${reqRealm.displayName}."
            ownedBlank < reqBlank -> "Thiếu ${blankDef.name}."
            ownedMineral < reqMineral -> "Thiếu ${reqMineral - ownedMineral}x ${mineralDef.name}."
            state.totalCopper < cost -> "Cần ${formatCurrencyCompact(cost)}."
            else -> "Sẵn sàng dung hợp lên ${ItemRarity.fromTier(nextTier).displayName}."
        }
        return EquipmentFusePreview(
            canFuse = ownedEq && realmMet && ownedBlank >= reqBlank && ownedMineral >= reqMineral && state.totalCopper >= cost,
            isMaxTier = false,
            currentTier = curTier,
            nextTier = nextTier,
            requiredBlankDef = blankDef,
            requiredBlankCount = reqBlank,
            ownedBlankCount = ownedBlank,
            requiredMineralDef = mineralDef,
            requiredMineralCount = reqMineral,
            ownedMineralCount = ownedMineral,
            requiredRealm = reqRealm,
            copperCost = cost,
            reason = reason
        )
    }

    fun resalePriceCopper(priceCopper: Long): Long = floor(priceCopper.coerceAtLeast(0L) * 0.5).toLong()

    /**
     * Phân Giải Trang Bị đã Cường Hóa / Dung Hợp: hoàn trả 60% tổng Khoáng Thạch và Phôi đã tiêu hao.
     */
    fun dismantleEquipmentPreview(state: GameState, eqId: String): EquipmentDismantlePreview {
        val eq = GameCatalog.equipmentById(eqId) ?: return EquipmentDismantlePreview(
            canDismantle = false,
            isUpgraded = false,
            currentTier = 1,
            currentEnhance = 0,
            consumedMaterials = emptyMap(),
            refundedMaterials = emptyMap(),
            reason = "Không tìm thấy trang bị."
        )
        val ownedEq = eqId in state.ownedEquipmentIds
        val curTier = effectiveEquipmentTier(state, eq)
        val curEnhance = effectiveEquipmentEnhance(state, eqId)
        val isUpgraded = curTier > eq.rarity.tier || curEnhance > 0
        if (!ownedEq || !isUpgraded) {
            return EquipmentDismantlePreview(
                canDismantle = false,
                isUpgraded = false,
                currentTier = curTier,
                currentEnhance = curEnhance,
                consumedMaterials = emptyMap(),
                refundedMaterials = emptyMap(),
                reason = if (!ownedEq) "Chưa sở hữu trang bị." else "Trang bị chưa cường hóa hoặc dung hợp."
            )
        }

        val consumed = linkedMapOf<String, Int>()
        for (targetTier in (eq.rarity.tier + 1)..curTier) {
            val blank = GameCatalog.blankForTargetTier(targetTier)
            val mineral = GameCatalog.mineralForTier(targetTier)
            consumed[blank.id] = (consumed[blank.id] ?: 0) + 1
            consumed[mineral.id] = (consumed[mineral.id] ?: 0) + (1 + targetTier / 3)
        }
        if (curEnhance > 0) {
            val enhMineral = GameCatalog.mineralForTier(curTier)
            var totalEnhMineral = 0
            for (enh in 1..curEnhance) {
                totalEnhMineral += 1 + (enh - 1) / 3
            }
            consumed[enhMineral.id] = (consumed[enhMineral.id] ?: 0) + totalEnhMineral
        }

        val refunded = linkedMapOf<String, Int>()
        consumed.forEach { (matId, qty) ->
            val back = floor(qty * 0.6).toInt()
            if (back > 0) refunded[matId] = back
        }

        val canDismantle = refunded.isNotEmpty()
        val reason = if (canDismantle) {
            "Hoàn trả 60% Khoáng Thạch & Phôi đã tiêu hao."
        } else {
            "Cần tiêu hao tối thiểu 2 nguyên liệu cùng loại để hoàn 60% khi Phân Giải."
        }

        return EquipmentDismantlePreview(
            canDismantle = canDismantle,
            isUpgraded = true,
            currentTier = curTier,
            currentEnhance = curEnhance,
            consumedMaterials = consumed,
            refundedMaterials = refunded,
            reason = reason
        )
    }

    fun computeStats(state: GameState): ComputedStats {
        val realmDef = RealmRegistry.fromMajorRealm(state.majorRealm)
        val cap = statCapFor(state.majorRealm, state.subRealm)
        val clampedBase = StatBlock(
            lucDao = min(state.baseStats.lucDao, cap),
            thanPhap = min(state.baseStats.thanPhap, cap),
            thePhach = min(state.baseStats.thePhach, cap),
            ngoTinh = min(state.baseStats.ngoTinh, cap),
            canCo = min(state.baseStats.canCo, cap)
        )

        var flatBonus = StatBlock()
        var eqStatCapBonus = StatBlock()
        var eqHpBonus = 0.0
        var eqStamBonus = 0.0
        var eqHpRegen = 0.0
        var eqStamRegen = 0.0
        val eqCountBySet = mutableMapOf<String, Int>()

        // Equipped equipment (7 slots — scaled by effective Tier + Cường Hóa + % statCap from Phẩm 3+)
        state.equippedBySlot.values.forEach { eqId ->
            GameCatalog.equipmentById(eqId)?.let { eq ->
                val tier = effectiveEquipmentTier(state, eq)
                val enh = effectiveEquipmentEnhance(state, eq.id)
                flatBonus += effectiveEquipmentStatBonus(eq, tier, enh)
                val capPct = effectiveEquipmentStatCapPct(eq, tier, enh)
                eqStatCapBonus += StatBlock(
                    lucDao = cap * capPct.lucDao / 100.0,
                    thanPhap = cap * capPct.thanPhap / 100.0,
                    thePhach = cap * capPct.thePhach / 100.0,
                    ngoTinh = cap * capPct.ngoTinh / 100.0,
                    canCo = cap * capPct.canCo / 100.0
                )
                eqHpBonus += effectiveEquipmentMaxHpBonus(eq, tier, enh)
                eqStamBonus += effectiveEquipmentMaxStaminaBonus(eq, tier, enh)
                eqHpRegen += effectiveEquipmentHpRegenBonus(eq, tier, enh)
                eqStamRegen += effectiveEquipmentStaminaRegenBonus(eq, tier, enh)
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
                    if (tier.statCapBonusPct > 0.0) {
                        val tierCapAmt = cap * (tier.statCapBonusPct / 100.0)
                        eqStatCapBonus += StatBlock(
                            lucDao = tierCapAmt,
                            thanPhap = tierCapAmt,
                            thePhach = tierCapAmt,
                            ngoTinh = tierCapAmt,
                            canCo = tierCapAmt
                        )
                    }
                    eqHpBonus += tier.maxHpBonus
                    eqStamBonus += tier.maxStaminaBonus
                    eqSetHpRegen += tier.hpRegenBonus
                    eqSetStamRegen += tier.staminaRegenBonus
                }
            }
            ActiveEquipmentSetInfo(setDef = setDef, equippedCount = count, totalPieces = 7)
        }

        // 1. Permanent bonuses from all Viên Mãn manuals & completed Martial Sets (even when unequipped)
        val permMastery = computePermanentMastery(state)
        flatBonus += permMastery.statBonus

        // 2. Active manuals currently hung on Đài Tự Động Treo — unmastered manuals only give 1%..9% (levelIndex * 0.01) until Viên Mãn
        var activeMartialHpRegen = 0.0
        var activeMartialStamRegen = 0.0
        var activeMartialMaxHp = 0.0
        var activeMartialMaxStam = 0.0
        val hungManualIds = normalizedHungManualIds(state)
        hungManualIds.forEach { artId ->
            if (artId == GameCatalog.CORE_MARTIAL_ID) return@forEach
            if (artId in permMastery.masteredArtIds) return@forEach
            val def = GameCatalog.martialArtById(artId) ?: return@forEach
            val owned = state.ownedMartialArts[artId] ?: return@forEach
            val stage = masteryStage(owned.masteryXp)
            val unmasteredScale = stage.levelIndex * 0.01
            flatBonus += StatBlock(
                lucDao = def.statBonus.lucDao * unmasteredScale,
                thanPhap = def.statBonus.thanPhap * unmasteredScale,
                thePhach = def.statBonus.thePhach * unmasteredScale,
                ngoTinh = def.statBonus.ngoTinh * unmasteredScale,
                canCo = def.statBonus.canCo * unmasteredScale
            )
            activeMartialHpRegen += def.hpRegenBonus * unmasteredScale
            activeMartialStamRegen += def.staminaRegenBonus * unmasteredScale
            activeMartialMaxHp += def.maxHpBonus * unmasteredScale
            activeMartialMaxStam += def.maxStaminaBonus * unmasteredScale
        }

        // Active Bản Mệnh Cửu Tiêu Thập Tuyệt Quyết (if active and not yet Viên Mãn)
        if (isCoreBanMenhActive(state) && GameCatalog.CORE_MARTIAL_ID !in permMastery.masteredArtIds) {
            val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
            val stage = masteryStage(state.coreMartialMasteryXp)
            val unmasteredScale = stage.levelIndex * 0.01
            flatBonus += StatBlock(
                lucDao = coreDef.statBonus.lucDao * unmasteredScale,
                thanPhap = coreDef.statBonus.thanPhap * unmasteredScale,
                thePhach = coreDef.statBonus.thePhach * unmasteredScale,
                ngoTinh = coreDef.statBonus.ngoTinh * unmasteredScale,
                canCo = coreDef.statBonus.canCo * unmasteredScale
            )
            activeMartialHpRegen += coreDef.hpRegenBonus * unmasteredScale
            activeMartialStamRegen += coreDef.staminaRegenBonus * unmasteredScale
            activeMartialMaxHp += coreDef.maxHpBonus * unmasteredScale
            activeMartialMaxStam += coreDef.maxStaminaBonus * unmasteredScale
        }

        // Permanent Khí Huyết compression +% bonus applied to 5 base stats
        val qiPct = activeQiBloodBonusPercent(state)
        val pctFactor = qiPct / 100.0
        val qiStatBonus = StatBlock(
            lucDao = clampedBase.lucDao * pctFactor,
            thanPhap = clampedBase.thanPhap * pctFactor,
            thePhach = clampedBase.thePhach * pctFactor,
            ngoTinh = clampedBase.ngoTinh * pctFactor,
            canCo = clampedBase.canCo * pctFactor
        )

        val preSetTotal = clampedBase + flatBonus + eqStatCapBonus + qiStatBonus
        val setTotalPct = permMastery.totalStatsBonusPct
        val totalFactor = 1.0 + setTotalPct / 100.0
        val total = StatBlock(
            lucDao = preSetTotal.lucDao * totalFactor,
            thanPhap = preSetTotal.thanPhap * totalFactor,
            thePhach = preSetTotal.thePhach * totalFactor,
            ngoTinh = preSetTotal.ngoTinh * totalFactor,
            canCo = preSetTotal.canCo * totalFactor
        )
        val totalBonus = StatBlock(
            lucDao = total.lucDao - clampedBase.lucDao,
            thanPhap = total.thanPhap - clampedBase.thanPhap,
            thePhach = total.thePhach - clampedBase.thePhach,
            ngoTinh = total.ngoTinh - clampedBase.ngoTinh,
            canCo = total.canCo - clampedBase.canCo
        )

        val subRealmBonusScale = if (realmDef.hasSubRealms) {
            1.0 + state.subRealm.order * 0.08
        } else 1.0

        val lucDaoCapRatio = if (cap > 0.0) (total.lucDao / cap).coerceIn(0.0, 1.0) else 0.0
        val thanPhapCapRatio = if (cap > 0.0) (total.thanPhap / cap).coerceIn(0.0, 1.0) else 0.0
        val thePhachCapRatio = if (cap > 0.0) (total.thePhach / cap).coerceIn(0.0, 1.0) else 0.0

        val jobWageBonusPct = 50.0 * lucDaoCapRatio
        val breakthroughDiscountPct = if (state.majorRealm == MajorRealm.PHAM_TRAN) 0.0 else 20.0 * lucDaoCapRatio
        val baseBtReq = breakthroughRequirement(state.majorRealm, state.subRealm)
        val effectiveBtReq = if (state.majorRealm == MajorRealm.PHAM_TRAN) {
            GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN
        } else {
            max(1.0, baseBtReq * (1.0 - breakthroughDiscountPct / 100.0))
        }

        val thePhachMaxHpPct = 80.0 * thePhachCapRatio
        val cycleStamDiscountPct = 25.0 * thePhachCapRatio
        val chuThienDurationSec = (GameCatalog.CHU_THIEN_DURATION_SEC * (1.0 - 0.5 * thanPhapCapRatio))
            .coerceAtLeast(GameCatalog.CHU_THIEN_DURATION_SEC * 0.5)

        val baseMaxHp = (realmDef.baseMaxHp * subRealmBonusScale) + eqHpBonus + permMastery.maxHpBonus + activeMartialMaxHp + (total.thePhach - 1.0).coerceAtLeast(0.0) * 6.0
        val thapTuyetHpScale = if (state.subRealm == SubRealm.TRONG_10) 1.20 else 1.0
        val maxHp = baseMaxHp * (1.0 + (permMastery.maxHpBonusPct + thePhachMaxHpPct) / 100.0) * thapTuyetHpScale
        // Thể Lực gốc 100, chỉ tăng giới hạn & tốc độ hồi qua Công Pháp / Trang Bị / Tiểu Viện
        val baseMaxStamina = GameCatalog.STAMINA_MAX + eqStamBonus + permMastery.maxStaminaBonus + activeMartialMaxStam
        val maxStamina = baseMaxStamina * (1.0 + permMastery.maxStaminaBonusPct / 100.0)
        val maxSatiety = GameCatalog.SATIETY_MAX

        val estate = GameCatalog.estateLevelDef(state.estateLevel)
        val satietyDecayMult = (1.0 - estate.satietyDecayReductionPct / 100.0).coerceIn(0.2, 1.0)

        val hpRegenBreakdown = RegenBreakdown(
            base = GameCatalog.BASE_HP_REGEN_PER_SEC,
            fromMartialActive = activeMartialHpRegen,
            fromMartialPermanent = permMastery.hpRegenBonus,
            fromEquipment = eqHpRegen,
            fromEquipmentSet = eqSetHpRegen,
            fromRealm = 0.0,
            fromEstate = estate.hpRegenBonus
        )
        val staminaRegenBreakdown = RegenBreakdown(
            base = GameCatalog.BASE_STAMINA_REGEN_PER_SEC,
            fromMartialActive = activeMartialStamRegen,
            fromMartialPermanent = permMastery.staminaRegenBonus,
            fromEquipment = eqStamRegen,
            fromEquipmentSet = eqSetStamRegen,
            fromRealm = 0.0,
            fromEstate = estate.staminaRegenBonus
        )
        val hpRegen = hpRegenBreakdown.total
        val staminaRegen = staminaRegenBreakdown.total

        val cycleYield = calculateCycleYield(state, total)
        val baseCycleStamCost = when (state.majorRealm) {
            MajorRealm.PHAM_TRAN -> if (state.courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT) 6.0 else 0.0
            MajorRealm.MINH_KINH -> 8.0
            MajorRealm.AM_KINH -> 11.0
            MajorRealm.TONG_SU -> 15.0
            MajorRealm.DAI_TONG_SU -> 20.0
            MajorRealm.HAU_THIEN -> 25.0
            MajorRealm.TIEN_THIEN -> 32.0
        }
        val cycleStamCost = baseCycleStamCost * (1.0 - cycleStamDiscountPct / 100.0)

        val passiveIncome = state.businessLevels.entries.sumOf { (bizId, level) ->
            val def = GameCatalog.businessById(bizId) ?: return@sumOf 0L
            def.incomePerMinuteCopper * level
        }
        val passiveIncomePerSec = passiveIncome / 60L

        val pedestalDef = GameCatalog.pedestalLevelDef(state.pedestalLevel)
        val pedestalRateBase = pedestalExpPerSecForManual(state.pedestalLevel, ItemRarity.NHAT_PHAM, total)
        val cookingSpeedPct = if (state.cookingSpeedBuffRemainingSec > 0.0) state.cookingSpeedBuffPct else 0.0
        val combatStats = computeCombatStats(total, maxHp, permMastery.masteredArtIds.size)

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
            cultivationSpeedBonusPct = permMastery.cultivationSpeedBonusPct + estate.cultivationSpeedBonusPct + cookingSpeedPct,
            maxHpPercentBonus = permMastery.maxHpBonusPct,
            maxStaminaPercentBonus = permMastery.maxStaminaBonusPct,
            satietyDecayMultiplier = satietyDecayMult,
            estateLevel = estate.level,
            coreMartialTier = state.coreMartialTier,
            pedestalMaxSlots = pedestalDef.maxSlots,
            pedestalExpPerSec = pedestalRateBase,
            pedestalCostPerSec = pedestalDef.costPerSecCopper,
            permanentMasterySummary = permMastery,
            hpRegenBreakdown = hpRegenBreakdown,
            staminaRegenBreakdown = staminaRegenBreakdown,
            activeEquipmentSets = activeEquipmentSets,
            equipmentStatCapBonus = eqStatCapBonus,
            martialSetTotalStatsBonusPct = setTotalPct,
            chuThienDurationSec = chuThienDurationSec,
            effectiveBreakthroughReq = effectiveBtReq,
            breakthroughDiscountPct = breakthroughDiscountPct,
            cycleStaminaDiscountPct = cycleStamDiscountPct,
            jobWageBonusPct = jobWageBonusPct,
            thePhachMaxHpPercentBonus = thePhachMaxHpPct,
            combatStats = combatStats
        )
    }

    fun effectiveBreakthroughRequirement(
        state: GameState,
        stats: ComputedStats = computeStats(state)
    ): Double = stats.effectiveBreakthroughReq

    data class SatietyTickResult(
        val nextSatiety: Double,
        val nextHp: Double,
        val nextStarvingDays: Int,
        val nextStarvingElapsedSec: Double
    )

    /**
     * Tính tổng thời gian hiệu lực tương đương khi tích phân Độ No giảm dần qua các ngưỡng:
     * >= 30%: 1.0x | [20%, 30%): 0.30x (-70%) | [10%, 20%): 0.15x (-85%)
     * | [5%, 10%): 0.10x (-90%) | < 5%: 0.01x (-99%).
     */
    fun effectiveActivitySeconds(
        satiety: Double,
        majorRealm: MajorRealm,
        satietyDecayMultiplier: Double,
        elapsedSec: Double
    ): Double {
        val decayPerSec = (satietyDecayPerGameDay(majorRealm) * satietyDecayMultiplier) /
            GameCatalog.REAL_SECONDS_PER_GAME_DAY
        return effectiveActivitySecondsForInterval(satiety, decayPerSec, elapsedSec)
    }

    fun effectiveActivitySecondsForInterval(
        startSatiety: Double,
        decayPerSec: Double,
        elapsedSec: Double
    ): Double {
        if (elapsedSec <= 0.0) return 0.0
        if (decayPerSec <= 0.0) {
            return elapsedSec * GameCatalog.satietySpeedMultiplier(startSatiety)
        }
        val bands = listOf(
            GameCatalog.SATIETY_SLOW_THRESHOLD to 1.0,
            GameCatalog.SATIETY_TIER_20_THRESHOLD to GameCatalog.SATIETY_LOW_SPEED_MULTIPLIER,
            GameCatalog.SATIETY_TIER_10_THRESHOLD to GameCatalog.SATIETY_TIER_20_MULTIPLIER,
            GameCatalog.SATIETY_TIER_5_THRESHOLD to GameCatalog.SATIETY_TIER_10_MULTIPLIER
        )

        var remaining = elapsedSec
        var curSat = startSatiety.coerceIn(0.0, GameCatalog.SATIETY_MAX)
        var weighted = 0.0

        for ((floorThreshold, mult) in bands) {
            if (remaining <= 0.0) break
            if (curSat > floorThreshold) {
                val timeInBand = min(remaining, (curSat - floorThreshold) / decayPerSec)
                weighted += timeInBand * mult
                remaining -= timeInBand
                curSat -= timeInBand * decayPerSec
            }
        }
        if (remaining > 0.0) {
            weighted += remaining * GameCatalog.STARVATION_RECOVERY_MULTIPLIER
        }
        return weighted
    }

    /**
     * Giảm Độ No theo ngày trong game (từ 100 xuống 0 sau 7 ngày game ở tốc độ nền);
     * khi Độ No == 0 sẽ tích lũy ngày đói và rút Sinh Lực theo từng ngày game (giữ tối thiểu 1.0 HP).
     */
    fun advanceSatietyAndStarvation(
        satiety: Double,
        hp: Double,
        starvingDays: Int,
        starvingElapsedSec: Double,
        elapsedSec: Double,
        satietyDecayMultiplier: Double,
        majorRealm: MajorRealm = MajorRealm.PHAM_TRAN
    ): SatietyTickResult {
        if (elapsedSec <= 0.0) {
            return SatietyTickResult(satiety, hp, starvingDays, starvingElapsedSec)
        }
        val decayPerSec = (satietyDecayPerGameDay(majorRealm) * satietyDecayMultiplier) /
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
        if (starvedSec > 0.0 && hp > 1.0) {
            val drainDays = starvedSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY
            val drain = drainDays * starvationHpDrainPerGameDay(majorRealm)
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
     * Hệ số hiệu suất theo Độ No:
     * - Dưới 5% (và 0%): -99% (0.01x)
     * - Dưới 10%: -90% (0.10x)
     * - Dưới 20%: -85% (0.15x)
     * - Dưới 30%: -70% (0.30x)
     * - Từ 30% trở lên: Bình thường (1.0x)
     */
    fun effectiveRecoveryMultiplier(state: GameState): Double =
        GameCatalog.satietySpeedMultiplier(state.satiety)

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

    fun canUnifyNinePlots(state: GameState): Boolean =
        !state.isFarmUnifiedSpiritEye &&
            state.majorRealm == MajorRealm.TIEN_THIEN &&
            state.subRealm == SubRealm.TRONG_10 &&
            state.plots.size >= GameCatalog.TOTAL_FARM_PLOTS &&
            state.plots.take(GameCatalog.TOTAL_FARM_PLOTS).all {
                it.unlocked && it.soilLevel >= GameCatalog.MAX_SOIL_LEVEL
            }

    fun effectivePlotSpeedMultiplier(plot: FarmPlot, isUnifiedSpiritEye: Boolean = false): Double {
        val soilMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel)
        val spiritMult = if (isUnifiedSpiritEye || plot.isSpiritEye) GameCatalog.UNIFIED_SPIRIT_EYE_SPEED_MULTIPLIER else 1.0
        val waterMult = if (plot.isWatered) 1.0 + GameCatalog.WATER_GROW_SPEED_BONUS_PCT / 100.0 else 1.0
        val fertPct = if (plot.isFertilized) {
            GameCatalog.fertilizerById(plot.fertilizerId!!)?.speedBonusPct ?: 0.0
        } else 0.0
        val fertMult = 1.0 + fertPct / 100.0
        return soilMult * spiritMult * waterMult * fertMult
    }

    fun effectivePlotHarvestYieldBonus(plot: FarmPlot, isUnifiedSpiritEye: Boolean = false): Int {
        val soilBonus = GameCatalog.soilYieldBonus(plot.soilLevel)
        val fertBonus = if (plot.isFertilized) {
            GameCatalog.fertilizerById(plot.fertilizerId!!)?.yieldBonus ?: 0
        } else 0
        return soilBonus + fertBonus
    }

    fun calculateFarmHarvestQty(
        seed: SeedDef,
        plot: FarmPlot,
        isUnifiedSpiritEye: Boolean = false,
        rng: kotlin.random.Random = kotlin.random.Random
    ): Int {
        val baseQty = rng.nextInt(seed.yieldMin, seed.yieldMax + 1)
        val bonus = effectivePlotHarvestYieldBonus(plot, isUnifiedSpiritEye)
        val rawTotal = baseQty + bonus
        return if (isUnifiedSpiritEye || plot.isSpiritEye) {
            rawTotal * GameCatalog.UNIFIED_SPIRIT_EYE_YIELD_MULTIPLIER
        } else {
            rawTotal
        }
    }

    fun voQuanTrainingBuff(state: GameState): Double =
        if (state.hasJoinedSect && state.majorRealm == MajorRealm.PHAM_TRAN) {
            0.4 * state.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK)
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

        val hungSet = normalizedHungManualIds(state).toSet()
        val candidateIds = (hungSet + state.ownedMartialArts.filterValues { isMartialMastered(it.masteryXp) }.keys)
            .filterNot { it == GameCatalog.CORE_MARTIAL_ID }

        var congPhapPower = candidateIds.mapNotNull { id ->
            val def = GameCatalog.martialArtById(id) ?: return@mapNotNull null
            if (def.type != MartialType.CONG_PHAP) return@mapNotNull null
            val xp = state.ownedMartialArts[id]?.masteryXp ?: 0.0
            def.baseCycleYield * def.rarity.multiplier * masteryStage(xp).multiplier
        }.sortedDescending().take(3).sum()

        if (isCoreBanMenhActive(state)) {
            val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
            val coreMult = masteryStage(state.coreMartialMasteryXp).multiplier
            congPhapPower += coreDef.baseCycleYield * coreDef.rarity.multiplier * coreMult
        }

        val voKyPower = candidateIds.mapNotNull { id ->
            val def = GameCatalog.martialArtById(id) ?: return@mapNotNull null
            if (def.type != MartialType.VO_KY) return@mapNotNull null
            val xp = state.ownedMartialArts[id]?.masteryXp ?: 0.0
            def.baseCycleYield * (0.45 + 0.15 * def.rarity.multiplier) * masteryStage(xp).multiplier * 0.6
        }.sortedDescending().take(4).sum()

        val biThuatPower = candidateIds.mapNotNull { id ->
            val def = GameCatalog.martialArtById(id) ?: return@mapNotNull null
            if (def.type != MartialType.BI_THUAT) return@mapNotNull null
            val xp = state.ownedMartialArts[id]?.masteryXp ?: 0.0
            def.baseCycleYield * (0.50 + 0.12 * def.rarity.multiplier) * masteryStage(xp).multiplier * 0.55
        }.sortedDescending().take(2).sum()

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
     * Highest MajorRealm supported by owned Công Pháp / Võ Kỹ / Bí Thuật / Bản Mệnh.
     * Falls back to PHAM_TRAN if nothing is owned.
     */
    fun maxSupportedRealmForMartial(state: GameState): MajorRealm {
        val maxOwned = state.ownedMartialArts.keys
            .mapNotNull { GameCatalog.martialArtById(it)?.grade?.maxRealm }
            .maxByOrNull { it.order }
            ?: MajorRealm.PHAM_TRAN
        val coreMax = if (isCoreBanMenhActive(state)) {
            GameCatalog.coreMartialDefForTier(state.coreMartialTier).grade.maxRealm
        } else {
            MajorRealm.PHAM_TRAN
        }
        return if (coreMax.order > maxOwned.order) coreMax else maxOwned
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

    data class AutoEatOutcome(
        val consumed: Boolean,
        val nextFoods: Map<String, Int>,
        val nextCrops: Map<String, Int>,
        val nextConsumables: Map<String, Int>,
        val nextHp: Double,
        val nextStamina: Double,
        val nextSatiety: Double,
        val nextCultivationProgress: Double,
        val nextCompressedPeak: Double,
        val itemName: String = ""
    )

    fun tryAutoEatCheapestFood(
        foods: Map<String, Int>,
        crops: Map<String, Int>,
        consumables: Map<String, Int>,
        hp: Double,
        maxHp: Double,
        stamina: Double,
        maxStamina: Double,
        satiety: Double,
        maxSatiety: Double,
        cultivationProgress: Double,
        compressedQiBloodPeak: Double,
        isQiBloodUnlocked: Boolean,
        activeResourceType: RealmResourceType
    ): AutoEatOutcome {
        data class AutoFoodCandidate(
            val kind: Int, // 0=food, 1=crop, 2=consumable
            val id: String,
            val name: String,
            val price: Long,
            val hpRestore: Double,
            val staminaRestore: Double,
            val satietyRestore: Double,
            val qiGain: Double
        )
        val candidates = mutableListOf<AutoFoodCandidate>()
        foods.forEach { (id, qty) ->
            if (qty > 0) {
                val f = GameCatalog.foodById(id)
                if (f != null) {
                    val satGain = effectiveFoodSatietyRestore(f)
                    if (satGain > 0.0) {
                        candidates += AutoFoodCandidate(0, id, f.name, f.priceCopper, f.hpRestore, f.staminaRestore, satGain, f.qiBloodGain)
                    }
                }
            }
        }
        crops.forEach { (id, qty) ->
            if (qty > 0) {
                val s = GameCatalog.seedByCropId(id)
                if (s != null && !s.isImmortalHerb) {
                    val satGain = effectiveSeedSatietyRestore(s)
                    if (satGain > 0.0) {
                        candidates += AutoFoodCandidate(1, id, s.cropName, s.cropSellCopper, s.hpRestore, s.staminaRestore, satGain, s.qiBloodEatGain)
                    }
                }
            }
        }
        consumables.forEach { (id, qty) ->
            if (qty > 0) {
                val c = GameCatalog.consumableById(id)
                if (c != null && (c.satietyRestore > 0.0 || c.isPreciousMeat) &&
                    c.statTemperAll <= 0.0 && c.statTemperCapPct <= 0.0 && c.boNguyenQiRestore <= 0.0
                ) {
                    val satGain = if (c.satietyRestore > 0.0) c.satietyRestore else 45.0
                    candidates += AutoFoodCandidate(2, id, c.name, c.priceCopper, c.hpRestore, c.staminaRestore, satGain, if (c.isPreciousMeat) c.resourceGain else 0.0)
                }
            }
        }
        val best = candidates.minByOrNull { it.price } ?: return AutoEatOutcome(
            consumed = false,
            nextFoods = foods,
            nextCrops = crops,
            nextConsumables = consumables,
            nextHp = hp,
            nextStamina = stamina,
            nextSatiety = satiety,
            nextCultivationProgress = cultivationProgress,
            nextCompressedPeak = compressedQiBloodPeak
        )

        var nextFoods = foods
        var nextCrops = crops
        var nextConsumables = consumables
        when (best.kind) {
            0 -> nextFoods = foods.toMutableMap().apply {
                val rem = (this[best.id] ?: 0) - 1
                if (rem <= 0) remove(best.id) else this[best.id] = rem
            }
            1 -> nextCrops = crops.toMutableMap().apply {
                val rem = (this[best.id] ?: 0) - 1
                if (rem <= 0) remove(best.id) else this[best.id] = rem
            }
            else -> nextConsumables = consumables.toMutableMap().apply {
                val rem = (this[best.id] ?: 0) - 1
                if (rem <= 0) remove(best.id) else this[best.id] = rem
            }
        }

        val nextHp = min(maxHp, hp + best.hpRestore)
        val nextStam = min(maxStamina, stamina + best.staminaRestore)
        val nextSat = min(maxSatiety, satiety + best.satietyRestore)
        var nextCult = cultivationProgress
        var nextPeak = compressedQiBloodPeak
        if (best.qiGain > 0.0 && isQiBloodUnlocked) {
            when (activeResourceType) {
                RealmResourceType.QI_BLOOD -> {
                    nextCult = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, nextCult + best.qiGain)
                    nextPeak = max(nextPeak, nextCult)
                }
                RealmResourceType.INTERNAL_FORCE -> nextCult += best.qiGain * 0.12
                RealmResourceType.TRANSFORM_FORCE -> nextCult += best.qiGain * 0.06
                RealmResourceType.TRUE_QI -> nextCult += best.qiGain * 0.04
                RealmResourceType.LOCKED -> Unit
            }
        }
        return AutoEatOutcome(
            consumed = true,
            nextFoods = nextFoods,
            nextCrops = nextCrops,
            nextConsumables = nextConsumables,
            nextHp = nextHp,
            nextStamina = nextStam,
            nextSatiety = nextSat,
            nextCultivationProgress = nextCult,
            nextCompressedPeak = nextPeak,
            itemName = best.name
        )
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

        val maxSupportedRealm = maxSupportedRealmForMartial(state)

        if (state.majorRealm == MajorRealm.PHAM_TRAN) {
            val req = GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN
            val unlocked = state.isQiBloodUnlocked
            val gradeOk = maxSupportedRealm.order >= MajorRealm.MINH_KINH.order
            val curQi = if (unlocked) state.cultivationProgress else 0.0
            val converted = convertQiBloodToInternalForce(curQi)
            val missingQi = max(0.0, req - curQi)
            val feeLabel = formatCurrencyCompact(GameCatalog.SECT_ENTRY_FEE_COPPER)
            val conditions = listOf(
                BreakthroughCondition(
                    label = "Nhập môn Võ Quán ($feeLabel)",
                    detail = if (state.hasJoinedSect) "Đã nhập môn" else "Đến Địa Đồ → Võ Quán nộp $feeLabel nhập môn",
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
                        gradeOk -> "Đang sở hữu bí tịch / Bản Mệnh hỗ trợ tới ${maxSupportedRealm.displayName}"
                        else -> "Bí tịch hiện tại tối đa ${maxSupportedRealm.displayName} — cần thỉnh bí tịch Nhị Phẩm+"
                    },
                    met = state.hasLearnedCongPhap && gradeOk
                ),
                BreakthroughCondition(
                    label = "Khí Huyết đạt tối thiểu ${req.toInt()}",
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
                    "Hãy nhập môn Võ Quán ($feeLabel) và thu thập đủ Bộ Vật Phẩm Khai Mạch để mở khóa Khí Huyết."
                } else {
                    "Quy đổi: ${formatDecimal(curQi, 0)} Khí Huyết → ${formatDecimal(converted, 3)} Nội Kình khởi đầu (tỷ lệ 999 = 1 Nội Kình)."
                },
                bonusStatNote = if (curQi < GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
                    "Nén Khí Huyết chỉ quy đổi sang Nội Kình khởi đầu (không cộng 5 chỉ số căn cốt). Có thể tiếp tục nén đến 999 Khí Huyết (1.000 Nội Kình & mốc Thập Tuyệt)!"
                } else {
                    "CỰC HẠN 999! Quy đổi tròn 1.000 Nội Kình khởi đầu và đạt mốc Khí Huyết tối đa cho Thập Tuyệt!"
                },
                conditions = conditions,
                requiresQiBloodWarning = unlocked && gradeOk && curQi >= req && curQi < GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
            )
        }

        val statsNow = computeStats(state)
        val req = statsNow.effectiveBreakthroughReq
        val discountSuffix = if (statsNow.breakthroughDiscountPct >= 0.1) {
            " (đã giảm ${formatDecimal(statsNow.breakthroughDiscountPct, 1)}% nhờ Lực Đạo)"
        } else ""
        val cur = state.currentResourceAmount
        val nextSub = state.subRealm.next(includeHidden = false)
        val nextMajor = state.majorRealm.next()
        val targetMajorRealm = if (nextSub != null) state.majorRealm else (nextMajor ?: state.majorRealm)
        val gradeSufficient = maxSupportedRealm.order >= targetMajorRealm.order

        val (nextTitle, conversionNote, statNote) = if (nextSub != null) {
            Triple(
                "${state.majorRealm.displayName} ${nextSub.displayName}",
                "Tiêu hao ${formatCompactInt(req)} ${state.activeResourceType.displayName}$discountSuffix (giữ lại phần dư).",
                "Mở trần căn cốt lên ${formatStatValue(statCapFor(state.majorRealm, nextSub))} • +8% Sinh Mệnh tối đa • +2.0 toàn bộ 5 căn cốt."
            )
        } else {
            val targetMajor = nextMajor!!
            val targetDef = RealmRegistry.fromMajorRealm(targetMajor)
            val note = when {
                state.majorRealm.resourceType == targetMajor.resourceType ->
                    "Tiêu hao ${formatCompactInt(req)} ${state.activeResourceType.displayName}, giữ lại phần dư sang ${targetMajor.displayName}."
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
                "${targetDef.displayName} ${SubRealm.TRONG_1.displayName}",
                note,
                "Mở trần căn cốt lên ${formatStatValue(statCapFor(targetMajor, SubRealm.TRONG_1))} • Thọ nguyên lên ${targetDef.lifespanYears} tuổi • +4.0 toàn bộ 5 chỉ số."
            )
        }

        val missing = max(0.0, req - cur)
        val conditions = listOf(
            BreakthroughCondition(
                label = "${state.activeResourceType.displayName} đạt ${formatCompactInt(req)}",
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
                    "Bí tịch đang có hỗ trợ tối đa cảnh giới ${maxSupportedRealm.displayName}"
                } else {
                    "Bí tịch hiện tại tối đa ${maxSupportedRealm.displayName} — hãy thỉnh bí tịch hoặc tiến hóa Bản Mệnh cao hơn"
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
     * Kiểm tra bộ điều kiện kích hoạt cực hạn THẬP TRỌNG (THẬP TUYỆT) tại Cửu Trọng (Hậu Kỳ) mỗi đại cảnh giới.
     */
    fun thapTuyetBreakthroughPreview(state: GameState): BreakthroughPreview {
        val reqDef = GameCatalog.thapTuyetRequirementFor(state.majorRealm)
        if (state.isDeceased || state.majorRealm == MajorRealm.PHAM_TRAN || state.subRealm != SubRealm.TRONG_9 || reqDef == null) {
            return BreakthroughPreview(
                canBreakthrough = false,
                isPeakRealm = state.subRealm == SubRealm.TRONG_10,
                currentTitle = state.fullRealmTitle,
                nextTitle = "${state.majorRealm.displayName} ${SubRealm.TRONG_10.displayName}",
                requiredAmount = breakthroughRequirement(state.majorRealm, state.subRealm),
                currentAmount = state.cultivationProgress,
                resourceName = state.activeResourceType.displayName,
                conversionNote = "Chỉ có thể đột phá Thập Trọng (Thập Tuyệt) khi đang ở Cửu Trọng của đại cảnh giới.",
                bonusStatNote = "Mở khóa cực hạn Thập Trọng để bứt phá toàn diện."
            )
        }

        val statsNow = computeStats(state)
        val reqCult = statsNow.effectiveBreakthroughReq
        val curCult = state.currentResourceAmount
        val minStat = state.baseStats.minStat()
        val permMasteredCount = computePermanentMastery(state).masteredArtIds.size
        val maxGradeTier = maxSupportedRealmForMartial(state).order
        val pillOwned = state.consumables[reqDef.requiredPillId] ?: 0
        val pillName = GameCatalog.consumableById(reqDef.requiredPillId)?.name ?: reqDef.requiredPillId
        val bestCompressedQi = max(state.compressedQiBloodPeak, if (state.majorRealm == MajorRealm.PHAM_TRAN) state.cultivationProgress else 0.0)
        val reqMinLabel = formatStatValue(reqDef.requiredMinBaseStat)

        val conditions = listOf(
            BreakthroughCondition(
                label = "${state.activeResourceType.displayName} đạt ${formatCompactInt(reqCult)}",
                detail = "Hiện có ${formatResourceAmount(state.activeResourceType, curCult)}",
                met = curCult >= reqCult
            ),
            BreakthroughCondition(
                label = "Ngũ Đại Căn Cốt tối thiểu $reqMinLabel",
                detail = "Chỉ số thấp nhất hiện tại: ${formatStatValue(minStat)} / $reqMinLabel",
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
            nextTitle = "${state.majorRealm.displayName} ${SubRealm.TRONG_10.displayName}",
            requiredAmount = reqCult,
            currentAmount = curCult,
            resourceName = state.activeResourceType.displayName,
            conversionNote = "Tiêu hao ${formatCompactInt(reqCult)} ${state.activeResourceType.displayName} và ${reqDef.requiredPillCount}x $pillName để phá vỡ Cửu Cực - Thập Tuyệt.",
            bonusStatNote = "Mở trần Thập Trọng (${formatStatValue(statCapFor(state.majorRealm, SubRealm.TRONG_10))}), +${formatStatValue(reqDef.bonusStatReward)} toàn bộ Ngũ Đại Căn Cốt & +20% Sinh Mệnh!",
            conditions = conditions
        )
    }

    /**
     * Thực hiện đột phá chuẩn (tiểu cảnh giới / đại cảnh giới hoặc cực hạn TRONG_10).
     * Trả về null nếu chưa đủ điều kiện.
     */
    fun executeBreakthrough(state: GameState, targetThapTuyet: Boolean = false): Pair<GameState, String>? {
        if (state.isDeceased) return null

        // Nhánh đột phá Cửu Cực - Thập Tuyệt (Thập Trọng) tại Cửu Trọng
        if (targetThapTuyet && state.subRealm == SubRealm.TRONG_9 && state.majorRealm != MajorRealm.PHAM_TRAN) {
            val ttPreview = thapTuyetBreakthroughPreview(state)
            if (!ttPreview.canBreakthrough) return null
            val reqDef = GameCatalog.thapTuyetRequirementFor(state.majorRealm) ?: return null
            val reqCult = ttPreview.requiredAmount
            val newCap = statCapFor(state.majorRealm, SubRealm.TRONG_10)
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
                subRealm = SubRealm.TRONG_10,
                cultivationProgress = (state.cultivationProgress - reqCult).coerceAtLeast(0.0),
                baseStats = boostedStats,
                consumables = updatedConsumables,
                reputation = state.reputation + 150
            )
            val stats = computeStats(nextState)
            val finalized = nextState.copy(
                cultivationMax = stats.effectiveBreakthroughReq,
                maxHp = stats.maxHp,
                hp = stats.maxHp,
                stamina = stats.maxStamina
            )
            return finalized to "Chấn động thiên hạ! Đột phá thành công ${finalized.fullRealmTitle}!"
        }

        val preview = breakthroughPreview(state)
        if (!preview.canBreakthrough || preview.isPeakRealm) return null

        // Phàm Trần -> Minh Kình Nhất Trọng
        if (state.majorRealm == MajorRealm.PHAM_TRAN) {
            val convertedInternal = convertQiBloodToInternalForce(state.cultivationProgress)
            val peakCompressed = max(state.compressedQiBloodPeak, state.cultivationProgress)
            val (evolvedProfs, _) = evolveEligibleProfessions(state.professions, MajorRealm.MINH_KINH)
            val nextState = state.copy(
                majorRealm = MajorRealm.MINH_KINH,
                subRealm = SubRealm.TRONG_1,
                cultivationProgress = convertedInternal,
                lockedQiBloodBonusPct = 0.0,
                compressedQiBloodPeak = peakCompressed,
                nutritionEssence = 0.0,
                professions = evolvedProfs,
                reputation = state.reputation + 50
            )
            val stats = computeStats(nextState)
            val finalized = nextState.copy(
                cultivationMax = stats.effectiveBreakthroughReq,
                maxHp = stats.maxHp,
                hp = stats.maxHp,
                stamina = stats.maxStamina
            )
            return finalized to "Thoát thai hoán cốt bước vào ${finalized.fullRealmTitle}!"
        }

        val req = preview.requiredAmount
        val nextSub = state.subRealm.next(includeHidden = false)
        if (nextSub != null) {
            val cap = statCapFor(state.majorRealm, nextSub)
            val boosted = StatBlock(
                lucDao = min(cap, state.baseStats.lucDao + 2.0),
                thanPhap = min(cap, state.baseStats.thanPhap + 2.0),
                thePhach = min(cap, state.baseStats.thePhach + 2.0),
                ngoTinh = min(cap, state.baseStats.ngoTinh + 2.0),
                canCo = min(cap, state.baseStats.canCo + 2.0)
            )
            val nextState = state.copy(
                subRealm = nextSub,
                cultivationProgress = (state.cultivationProgress - req).coerceAtLeast(0.0),
                baseStats = boosted,
                reputation = state.reputation + 20
            )
            val stats = computeStats(nextState)
            val finalized = nextState.copy(
                cultivationMax = stats.effectiveBreakthroughReq,
                maxHp = stats.maxHp,
                hp = stats.maxHp,
                stamina = stats.maxStamina
            )
            return finalized to "Đột phá thành công ${finalized.fullRealmTitle}!"
        }

        val nextMajor = state.majorRealm.next() ?: return null
        val cap = statCapFor(nextMajor, SubRealm.TRONG_1)
        val bonusPerStat = if (state.subRealm == SubRealm.TRONG_10) 6.0 else 4.0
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
        val (evolvedProfs, _) = evolveEligibleProfessions(state.professions, nextMajor)
        val nextState = state.copy(
            majorRealm = nextMajor,
            subRealm = SubRealm.TRONG_1,
            cultivationProgress = remainder,
            baseStats = boosted,
            professions = evolvedProfs,
            reputation = state.reputation + if (state.subRealm == SubRealm.TRONG_10) 120 else 80,
            tuitionDebtMonths = if (nextMajor.order >= MajorRealm.HAU_THIEN.order) 0 else state.tuitionDebtMonths
        )
        val stats = computeStats(nextState)
        val finalized = nextState.copy(
            cultivationMax = stats.effectiveBreakthroughReq,
            maxHp = stats.maxHp,
            hp = stats.maxHp,
            stamina = stats.maxStamina
        )
        return finalized to "Phá cảnh thành công! Bước vào Đại Cảnh Giới ${finalized.fullRealmTitle}!"
    }

    fun formatStatWithBonus(base: Double, bonus: Double): String =
        "${formatStatValue(base)} (+${formatStatValue(bonus)})"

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

    // ==================== TẨY TỦY (% STATCAP) & BỔ NGUYÊN TÁI TẠO ====================

    fun effectiveConsumableStatTemperGain(def: ConsumableDef, statCap: Double): Double {
        return if (def.statTemperCapPct > 0.0) {
            max(0.5, statCap * def.statTemperCapPct / 100.0)
        } else {
            def.statTemperAll
        }
    }

    fun boNguyenTaiTaoGainPoints(itemId: String): Double {
        val pill = GameCatalog.consumableById(itemId)
        if (pill != null && pill.boNguyenQiRestore > 0.0) return pill.boNguyenQiRestore
        val cropSeed = GameCatalog.seedByCropId(itemId)
        if (cropSeed != null && cropSeed.boNguyenQiRestore > 0.0) return cropSeed.boNguyenQiRestore
        return 0.0
    }

    fun canUseBoNguyenTaiTao(state: GameState): Boolean {
        return !state.isDeceased &&
            state.majorRealm.order >= MajorRealm.MINH_KINH.order &&
            state.compressedQiBloodPeak < GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
    }

    data class BoNguyenResult(
        val nextState: GameState,
        val usedQty: Int,
        val gainedQiPoints: Double,
        val newPeak: Double,
        val newLockedPct: Double
    )

    fun applyBoNguyenTaiTao(
        state: GameState,
        itemId: String,
        requestedQty: Int = 1
    ): BoNguyenResult? {
        if (!canUseBoNguyenTaiTao(state) || requestedQty <= 0) return null
        val gainPerUnit = boNguyenTaiTaoGainPoints(itemId)
        if (gainPerUnit <= 0.0) return null

        val isConsumable = GameCatalog.consumableById(itemId) != null
        val owned = if (isConsumable) (state.consumables[itemId] ?: 0) else (state.crops[itemId] ?: 0)
        if (owned <= 0) return null

        val effectivePeak = state.compressedQiBloodPeak.coerceIn(0.0, GameCatalog.PHAM_TRAN_MAX_QI_BLOOD)
        val missing = (GameCatalog.PHAM_TRAN_MAX_QI_BLOOD - effectivePeak).coerceAtLeast(0.0)
        if (missing <= 1e-6) {
            val fixedState = state.copy(
                compressedQiBloodPeak = GameCatalog.PHAM_TRAN_MAX_QI_BLOOD,
                lockedQiBloodBonusPct = 0.0
            )
            return BoNguyenResult(
                nextState = fixedState,
                usedQty = 0,
                gainedQiPoints = 0.0,
                newPeak = GameCatalog.PHAM_TRAN_MAX_QI_BLOOD,
                newLockedPct = 0.0
            )
        }

        val neededUnits = ceil(missing / gainPerUnit).toInt().coerceAtLeast(1)
        val usedQty = minOf(owned, requestedQty, neededUnits)
        val newPeak = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, effectivePeak + usedQty * gainPerUnit)
        val gainedPoints = (newPeak - effectivePeak).coerceAtLeast(0.0)

        val nextConsumables = if (isConsumable) {
            state.consumables.toMutableMap().apply {
                val left = (this[itemId] ?: 0) - usedQty
                if (left > 0) this[itemId] = left else remove(itemId)
            }
        } else {
            state.consumables
        }
        val nextCrops = if (!isConsumable) {
            state.crops.toMutableMap().apply {
                val left = (this[itemId] ?: 0) - usedQty
                if (left > 0) this[itemId] = left else remove(itemId)
            }
        } else {
            state.crops
        }

        val nextState = state.copy(
            consumables = nextConsumables,
            crops = nextCrops,
            compressedQiBloodPeak = newPeak,
            lockedQiBloodBonusPct = 0.0
        )
        return BoNguyenResult(
            nextState = nextState,
            usedQty = usedQty,
            gainedQiPoints = gainedPoints,
            newPeak = newPeak,
            newLockedPct = 0.0
        )
    }

    // ==================== HỆ THỐNG CHIẾN ĐẤU & LỊCH LUYỆN (MỤC 2.10) ====================

    fun playerDodgeChance(thanPhap: Double, enemySpd: Double): Double {
        val safeSpd = max(0.0, thanPhap)
        val safeEnemySpd = max(0.0, enemySpd)
        val denom = safeSpd + safeEnemySpd * 1.5
        if (denom <= 0.0) return 0.0
        return min(0.45, (safeSpd / denom) * 0.55)
    }

    fun playerCritChance(ngoTinh: Double, enemyAntiCrit: Double): Double {
        val safeNgo = max(0.0, ngoTinh)
        val safeAnti = max(0.0, enemyAntiCrit)
        val denom = safeNgo + safeAnti * 1.8
        val scale = if (denom <= 0.0) 0.0 else (safeNgo / denom) * 0.45
        return min(0.50, 0.05 + scale)
    }

    fun critDamageTakenMultiplier(playerCanCo: Double, enemyNgoTinh: Double): Double {
        val safeCanCo = max(0.0, playerCanCo)
        val safeEnemyNgo = max(0.0, enemyNgoTinh)
        val denom = safeCanCo + safeEnemyNgo * 2.0
        val reduction = if (denom <= 0.0) 0.0 else min(0.35, (safeCanCo / denom) * 0.35)
        return max(1.15, 1.75 - reduction)
    }

    fun computeCombatStats(
        total: StatBlock,
        maxHp: Double,
        masteredManualCount: Int = 0
    ): CombatStats {
        val atk = if (masteredManualCount <= 0) {
            0.0
        } else {
            val masteryMultiplier = 1.0 + 0.15 * (masteredManualCount - 1).coerceAtMost(10)
            (total.lucDao * 2.5 + total.ngoTinh * 0.5) * masteryMultiplier
        }
        return CombatStats(
            atk = atk,
            def = total.thePhach * 1.8 + total.canCo * 0.6,
            maxHp = maxHp,
            spd = total.thanPhap,
            dodgeVsEqualPct = playerDodgeChance(total.thanPhap, total.thanPhap) * 100.0,
            critVsZeroAntiCritPct = playerCritChance(total.ngoTinh, 0.0) * 100.0,
            antiCritScore = total.canCo
        )
    }

    data class ExpeditionBattleResult(
        val won: Boolean,
        val roundsUsed: Int,
        val hpLost: Double,
        val remainingPlayerHp: Double,
        val reputationGained: Int,
        val droppedMaterials: Map<String, Int>,
        val droppedConsumables: Map<String, Int>,
        val droppedRawIngredients: Map<String, Int>
    )

    fun simulateExpeditionBattle(
        playerCombat: CombatStats,
        playerCurrentHp: Double,
        playerNgoTinh: Double,
        playerCanCo: Double,
        area: ExpeditionAreaDef,
        rng: kotlin.random.Random = kotlin.random.Random
    ): ExpeditionBattleResult {
        var curPlayerHp = max(1.0, playerCurrentHp)
        var curEnemyHp = area.enemyHp
        var roundsUsed = 0

        val playerDodge = playerDodgeChance(playerCombat.spd, area.enemySpd)
        val enemyDodge = if (area.enemySpd + playerCombat.spd * 1.5 > 0.0) {
            min(0.25, (area.enemySpd / (area.enemySpd + playerCombat.spd * 1.5)) * 0.30)
        } else 0.0
        val playerCrit = playerCritChance(playerNgoTinh, area.enemyAntiCrit)
        val enemyCrit = if (area.enemyNgoTinh > 0.0) {
            min(0.25, 0.05 + (area.enemyNgoTinh / (area.enemyNgoTinh + max(0.0, playerCanCo) * 1.8)) * 0.20)
        } else 0.0
        val enemyCritDmgMult = critDamageTakenMultiplier(playerCanCo, area.enemyNgoTinh)

        fun executePlayerStrike() {
            if (playerCombat.atk <= 0.0) return
            if (rng.nextDouble() < enemyDodge) return
            val baseDmg = max(1.0, playerCombat.atk - area.enemyDef * 0.55)
            val isCrit = rng.nextDouble() < playerCrit
            val finalDmg = if (isCrit) baseDmg * 1.75 else baseDmg
            curEnemyHp -= finalDmg
        }

        fun executeEnemyStrike() {
            if (rng.nextDouble() < playerDodge) return
            val baseDmg = max(1.0, area.enemyAtk - playerCombat.def * 0.55)
            val isCrit = rng.nextDouble() < enemyCrit
            val finalDmg = if (isCrit) baseDmg * enemyCritDmgMult else baseDmg
            curPlayerHp -= finalDmg
        }

        val playerFirst = playerCombat.spd >= area.enemySpd
        for (round in 1..8) {
            roundsUsed = round
            if (playerFirst) {
                executePlayerStrike()
                if (curEnemyHp <= 0.0) break
                executeEnemyStrike()
                if (curPlayerHp <= 0.0) break
            } else {
                executeEnemyStrike()
                if (curPlayerHp <= 0.0) break
                executePlayerStrike()
                if (curEnemyHp <= 0.0) break
            }
        }

        val won = curEnemyHp <= 0.0 && curPlayerHp > 0.0
        val remainingHp = curPlayerHp.coerceAtLeast(1.0)
        val hpLost = (max(1.0, playerCurrentHp) - remainingHp).coerceAtLeast(0.0)

        if (!won) {
            return ExpeditionBattleResult(
                won = false,
                roundsUsed = roundsUsed,
                hpLost = hpLost,
                remainingPlayerHp = remainingHp,
                reputationGained = 0,
                droppedMaterials = emptyMap(),
                droppedConsumables = emptyMap(),
                droppedRawIngredients = emptyMap()
            )
        }

        val matDrops = mutableMapOf<String, Int>()
        val consDrops = mutableMapOf<String, Int>()
        val ingDrops = mutableMapOf<String, Int>()
        area.drops.forEach { drop ->
            if (drop.dropChance >= 1.0 || rng.nextDouble() <= drop.dropChance) {
                val qty = if (drop.minQty >= drop.maxQty) {
                    drop.minQty.coerceAtLeast(1)
                } else {
                    rng.nextInt(drop.minQty, drop.maxQty + 1)
                }
                when (drop.itemKind) {
                    ExpeditionDropKind.MATERIAL -> matDrops[drop.itemId] = (matDrops[drop.itemId] ?: 0) + qty
                    ExpeditionDropKind.CONSUMABLE -> consDrops[drop.itemId] = (consDrops[drop.itemId] ?: 0) + qty
                    ExpeditionDropKind.RAW_INGREDIENT -> ingDrops[drop.itemId] = (ingDrops[drop.itemId] ?: 0) + qty
                }
            }
        }

        return ExpeditionBattleResult(
            won = true,
            roundsUsed = roundsUsed,
            hpLost = hpLost,
            remainingPlayerHp = remainingHp,
            reputationGained = area.reputationReward,
            droppedMaterials = matDrops,
            droppedConsumables = consDrops,
            droppedRawIngredients = ingDrops
        )
    }

    val EXPEDITION_HEALING_PILL_IDS: List<String> = listOf(
        "pill_kim_sang",
        "pill_tieu_hoan_dan",
        "pill_dai_hoan_dan",
        "pill_sinh_sinh_tao_hoa"
    )

    fun canUnlockExpeditionArea(state: GameState, area: ExpeditionAreaDef): Boolean =
        state.majorRealm.order >= area.minRealm.order

    fun expeditionDropItemName(kind: ExpeditionDropKind, itemId: String): String = when (kind) {
        ExpeditionDropKind.MATERIAL -> GameCatalog.equipmentMaterialById(itemId)?.name ?: itemId
        ExpeditionDropKind.CONSUMABLE -> GameCatalog.consumableById(itemId)?.name ?: itemId
        ExpeditionDropKind.RAW_INGREDIENT -> GameCatalog.cookingIngredientDisplayName(itemId)
    }

    data class ExpeditionAutoHealResult(
        val nextConsumables: Map<String, Int>,
        val nextHp: Double,
        val nextStamina: Double,
        val healedWithPillName: String? = null
    )

    fun tryAutoHealForExpedition(
        consumables: Map<String, Int>,
        currentHp: Double,
        maxHp: Double,
        currentStamina: Double,
        maxStamina: Double
    ): ExpeditionAutoHealResult {
        val candidate = EXPEDITION_HEALING_PILL_IDS
            .mapNotNull { id ->
                val qty = consumables[id] ?: 0
                val def = if (qty > 0) GameCatalog.consumableById(id) else null
                if (def != null && def.hpRestore > 0.0) def else null
            }
            .minByOrNull { it.priceCopper }
            ?: return ExpeditionAutoHealResult(consumables, currentHp, currentStamina, null)

        val nextMap = consumables.toMutableMap().apply {
            val rem = (this[candidate.id] ?: 0) - 1
            if (rem <= 0) remove(candidate.id) else this[candidate.id] = rem
        }
        return ExpeditionAutoHealResult(
            nextConsumables = nextMap,
            nextHp = min(maxHp, currentHp + candidate.hpRestore),
            nextStamina = min(maxStamina, currentStamina + candidate.staminaRestore),
            healedWithPillName = candidate.name
        )
    }

    data class ExpeditionReport(
        val areaId: String,
        val areaName: String,
        val enemyName: String,
        val won: Boolean,
        val hpLost: Double,
        val reputationGained: Int,
        val dropLabels: List<String>,
        val autoHealedPill: String? = null,
        val timestampMs: Long = System.currentTimeMillis()
    )

    data class ExpeditionStepOutcome(
        val nextState: GameState,
        val battleReport: ExpeditionReport? = null,
        val toastMessage: String? = null,
        val toastPositive: Boolean = true
    )

    private fun mergeDropCounts(
        base: Map<String, Int>,
        added: Map<String, Int>
    ): Map<String, Int> {
        if (added.isEmpty()) return base
        val next = base.toMutableMap()
        added.forEach { (id, qty) ->
            if (qty > 0) {
                next[id] = (next[id] ?: 0) + qty
            }
        }
        return next
    }

    fun stepExpeditionTick(
        state: GameState,
        dt: Double,
        stats: ComputedStats,
        rng: kotlin.random.Random = kotlin.random.Random
    ): ExpeditionStepOutcome {
        val exp = state.activeExpedition ?: return ExpeditionStepOutcome(state)
        val area = GameCatalog.expeditionAreaById(exp.areaId)
            ?: return ExpeditionStepOutcome(
                nextState = state.copy(
                    activeExpedition = null,
                    isAutoExpedition = false,
                    suspendedActivityForRest = if (state.suspendedActivityForRest?.startsWith("EXPEDITION:") == true) null else state.suspendedActivityForRest
                )
            )

        if (!canUnlockExpeditionArea(state, area)) {
            return ExpeditionStepOutcome(
                nextState = state.copy(
                    activeExpedition = null,
                    isAutoExpedition = false,
                    courtyardActivity = if (state.suspendedActivityForRest?.startsWith("EXPEDITION:") == true) CourtyardActivity.IDLE else state.courtyardActivity,
                    suspendedActivityForRest = if (state.suspendedActivityForRest?.startsWith("EXPEDITION:") == true) null else state.suspendedActivityForRest
                ),
                toastMessage = "Cần đạt cảnh giới ${area.minRealm.displayName} cho ${area.name}.",
                toastPositive = false
            )
        }

        val isRestingForExpedition = state.courtyardActivity == CourtyardActivity.RESTING_ON_BED &&
            state.suspendedActivityForRest == "EXPEDITION:${area.id}"

        if (isRestingForExpedition) {
            if (!state.autoSustainEnabled) {
                return ExpeditionStepOutcome(
                    nextState = state.copy(
                        activeExpedition = null,
                        isAutoExpedition = false,
                        courtyardActivity = CourtyardActivity.IDLE,
                        suspendedActivityForRest = null
                    ),
                    toastMessage = "Đã ngừng Lịch Luyện ${area.name} vì tắt Tự Động Nghỉ Ngơi.",
                    toastPositive = false
                )
            }
            val hpReady = state.hp >= stats.maxHp * GameCatalog.EXPEDITION_RESUME_HP_THRESHOLD
            val stamReady = state.stamina >= GameCatalog.AUTO_REST_RESUME_STAMINA && state.stamina >= area.staminaCost
            return if (hpReady && stamReady) {
                ExpeditionStepOutcome(
                    nextState = state.copy(
                        courtyardActivity = CourtyardActivity.IDLE,
                        suspendedActivityForRest = null,
                        activeExpedition = exp.copy(elapsedSeconds = 0.0)
                    ),
                    toastMessage = "Sinh Lực & Thể Lực đã hồi! Tiếp tục Lịch Luyện ${area.name}.",
                    toastPositive = true
                )
            } else {
                ExpeditionStepOutcome(state)
            }
        }

        val activityMult = effectiveRecoveryMultiplier(state)
        val nextElapsed = exp.elapsedSeconds + dt * activityMult
        if (nextElapsed < GameCatalog.EXPEDITION_DURATION_SEC) {
            return ExpeditionStepOutcome(
                nextState = state.copy(
                    activeExpedition = exp.copy(elapsedSeconds = nextElapsed)
                )
            )
        }

        // Đủ 15s: kiểm tra Thể Lực trước khi giao chiến
        if (state.stamina < area.staminaCost) {
            return if (state.isAutoExpedition && state.autoSustainEnabled) {
                ExpeditionStepOutcome(
                    nextState = state.copy(
                        courtyardActivity = CourtyardActivity.RESTING_ON_BED,
                        isCultivating = false,
                        cycleElapsedSec = 0.0,
                        suspendedActivityForRest = "EXPEDITION:${area.id}",
                        activeExpedition = exp.copy(elapsedSeconds = 0.0)
                    ),
                    toastMessage = "Thiếu Thể Lực cho ${area.name} — tự động về Giường nghỉ đến 90% TL & 80% HP.",
                    toastPositive = false
                )
            } else {
                ExpeditionStepOutcome(
                    nextState = state.copy(
                        activeExpedition = null,
                        isAutoExpedition = false
                    ),
                    toastMessage = "Thể Lực không đủ (${formatCompactInt(area.staminaCost)} TL) để tiếp tục ${area.name}.",
                    toastPositive = false
                )
            }
        }

        var nextStamina = (state.stamina - area.staminaCost).coerceAtLeast(0.0)
        val battle = simulateExpeditionBattle(
            playerCombat = stats.combatStats,
            playerCurrentHp = state.hp,
            playerNgoTinh = stats.total.ngoTinh,
            playerCanCo = stats.total.canCo,
            area = area,
            rng = rng
        )
        var nextHp = battle.remainingPlayerHp
        var nextReputation = state.reputation
        var nextMaterials = state.equipmentMaterials
        var nextConsumables = state.consumables
        var nextIngredients = state.rawIngredients
        val dropLabels = mutableListOf<String>()

        if (battle.won) {
            nextReputation += battle.reputationGained
            nextMaterials = mergeDropCounts(nextMaterials, battle.droppedMaterials)
            nextConsumables = mergeDropCounts(nextConsumables, battle.droppedConsumables)
            nextIngredients = mergeDropCounts(nextIngredients, battle.droppedRawIngredients)
            battle.droppedMaterials.forEach { (id, qty) ->
                dropLabels += "${expeditionDropItemName(ExpeditionDropKind.MATERIAL, id)} x$qty"
            }
            battle.droppedConsumables.forEach { (id, qty) ->
                dropLabels += "${expeditionDropItemName(ExpeditionDropKind.CONSUMABLE, id)} x$qty"
            }
            battle.droppedRawIngredients.forEach { (id, qty) ->
                dropLabels += "${expeditionDropItemName(ExpeditionDropKind.RAW_INGREDIENT, id)} x$qty"
            }
        }

        var healedPillName: String? = null
        if (state.autoSustainEnabled && nextHp < stats.maxHp * GameCatalog.EXPEDITION_HEAL_HP_THRESHOLD) {
            val healRes = tryAutoHealForExpedition(
                consumables = nextConsumables,
                currentHp = nextHp,
                maxHp = stats.maxHp,
                currentStamina = nextStamina,
                maxStamina = stats.maxStamina
            )
            nextConsumables = healRes.nextConsumables
            nextHp = healRes.nextHp
            nextStamina = healRes.nextStamina
            healedPillName = healRes.healedWithPillName
        }

        val updatedExp = exp.copy(
            elapsedSeconds = 0.0,
            battlesCompleted = exp.battlesCompleted + 1,
            battlesWon = exp.battlesWon + (if (battle.won) 1 else 0)
        )
        val report = ExpeditionReport(
            areaId = area.id,
            areaName = area.name,
            enemyName = area.enemyName,
            won = battle.won,
            hpLost = battle.hpLost,
            reputationGained = battle.reputationGained,
            dropLabels = dropLabels,
            autoHealedPill = healedPillName
        )

        val updatedBase = state.copy(
            hp = nextHp,
            stamina = nextStamina,
            reputation = nextReputation,
            equipmentMaterials = nextMaterials,
            consumables = nextConsumables,
            rawIngredients = nextIngredients
        )

        if (!state.isAutoExpedition) {
            val summary = if (battle.won) {
                val lootStr = if (dropLabels.isNotEmpty()) " • Nhặt: ${dropLabels.joinToString(", ")}" else ""
                "Thắng ${area.enemyName} tại ${area.name}: +${battle.reputationGained} DV$lootStr"
            } else {
                "Bất phân thắng bại trước ${area.enemyName} tại ${area.name} (-${formatCompactInt(battle.hpLost)} HP)."
            }
            return ExpeditionStepOutcome(
                nextState = updatedBase.copy(activeExpedition = null),
                battleReport = report,
                toastMessage = summary,
                toastPositive = battle.won
            )
        }

        val needsRetreat = nextHp <= stats.maxHp * GameCatalog.EXPEDITION_LOW_HP_STOP_THRESHOLD ||
            nextStamina < area.staminaCost

        if (needsRetreat) {
            return if (state.autoSustainEnabled) {
                ExpeditionStepOutcome(
                    nextState = updatedBase.copy(
                        courtyardActivity = CourtyardActivity.RESTING_ON_BED,
                        isCultivating = false,
                        cycleElapsedSec = 0.0,
                        suspendedActivityForRest = "EXPEDITION:${area.id}",
                        activeExpedition = updatedExp
                    ),
                    battleReport = report,
                    toastMessage = "Sinh Lực/Thể Lực thấp — tạm dừng ${area.name}, về Giường nghỉ tới 90% TL & 80% HP.",
                    toastPositive = false
                )
            } else {
                ExpeditionStepOutcome(
                    nextState = updatedBase.copy(
                        activeExpedition = null,
                        isAutoExpedition = false
                    ),
                    battleReport = report,
                    toastMessage = "Ngừng Lịch Luyện ${area.name}: Sinh Lực hoặc Thể Lực không đủ.",
                    toastPositive = false
                )
            }
        }

        val autoMsg = if (healedPillName != null) {
            "Tự dùng $healedPillName khi HP thấp • Tiếp tục Lịch Luyện ${area.name}."
        } else null
        return ExpeditionStepOutcome(
            nextState = updatedBase.copy(activeExpedition = updatedExp),
            battleReport = report,
            toastMessage = autoMsg,
            toastPositive = true
        )
    }

    fun applyOfflineExpedition(
        state: GameState,
        effectiveEfficiencySec: Double,
        bedHpPerSec: Double,
        bedStamPerSec: Double,
        stats: ComputedStats,
        rng: kotlin.random.Random = kotlin.random.Random
    ): GameState {
        val startExp = state.activeExpedition ?: return state
        val area = GameCatalog.expeditionAreaById(startExp.areaId)
            ?: return state.copy(
                activeExpedition = null,
                isAutoExpedition = false,
                suspendedActivityForRest = if (state.suspendedActivityForRest?.startsWith("EXPEDITION:") == true) null else state.suspendedActivityForRest
            )
        if (!canUnlockExpeditionArea(state, area) || effectiveEfficiencySec <= 0.0) return state

        var curHp = state.hp.coerceIn(1.0, stats.maxHp)
        var curStam = state.stamina.coerceIn(0.0, stats.maxStamina)
        var curRep = state.reputation
        var curMats = state.equipmentMaterials
        var curCons = state.consumables
        var curIngs = state.rawIngredients
        var curExp: ActiveExpedition? = startExp
        var curAuto = state.isAutoExpedition
        var curActivity = state.courtyardActivity
        var curSuspended = state.suspendedActivityForRest
        var remSec = effectiveEfficiencySec
        var guard = 0
        val passiveHpPerSec = stats.hpRegenPerSec.coerceAtLeast(0.0)
        val passiveStamPerSec = stats.staminaRegenPerSec.coerceAtLeast(0.0)

        while (remSec > 0.0 && curExp != null && guard < 100_000) {
            guard++
            if (curActivity == CourtyardActivity.RESTING_ON_BED && curSuspended == "EXPEDITION:${area.id}") {
                if (!state.autoSustainEnabled) {
                    curExp = null
                    curAuto = false
                    curActivity = CourtyardActivity.IDLE
                    curSuspended = null
                    break
                }
                val targetHp = stats.maxHp * GameCatalog.EXPEDITION_RESUME_HP_THRESHOLD
                val targetStam = maxOf(GameCatalog.AUTO_REST_RESUME_STAMINA, area.staminaCost)
                val waitHp = if (curHp < targetHp && bedHpPerSec > 0.0) (targetHp - curHp) / bedHpPerSec else 0.0
                val waitStam = if (curStam < targetStam && bedStamPerSec > 0.0) (targetStam - curStam) / bedStamPerSec else 0.0
                val waitSec = maxOf(waitHp, waitStam)
                if (waitSec <= 0.0) {
                    curActivity = CourtyardActivity.IDLE
                    curSuspended = null
                    curExp = curExp.copy(elapsedSeconds = 0.0)
                } else if (remSec < waitSec) {
                    curHp = min(stats.maxHp, curHp + bedHpPerSec * remSec)
                    curStam = min(stats.maxStamina, curStam + bedStamPerSec * remSec)
                    remSec = 0.0
                    break
                } else {
                    remSec -= waitSec
                    curHp = min(stats.maxHp, curHp + bedHpPerSec * waitSec)
                    curStam = min(stats.maxStamina, curStam + bedStamPerSec * waitSec)
                    curActivity = CourtyardActivity.IDLE
                    curSuspended = null
                    curExp = curExp.copy(elapsedSeconds = 0.0)
                }
                continue
            }

            val neededSec = (GameCatalog.EXPEDITION_DURATION_SEC - curExp.elapsedSeconds).coerceAtLeast(0.0)
            if (remSec < neededSec) {
                curHp = min(stats.maxHp, curHp + passiveHpPerSec * remSec)
                curStam = min(stats.maxStamina, curStam + passiveStamPerSec * remSec)
                curExp = curExp.copy(elapsedSeconds = curExp.elapsedSeconds + remSec)
                remSec = 0.0
                break
            }

            remSec -= neededSec
            curHp = min(stats.maxHp, curHp + passiveHpPerSec * neededSec)
            curStam = min(stats.maxStamina, curStam + passiveStamPerSec * neededSec)

            if (curStam < area.staminaCost) {
                if (curAuto && state.autoSustainEnabled) {
                    curActivity = CourtyardActivity.RESTING_ON_BED
                    curSuspended = "EXPEDITION:${area.id}"
                    curExp = curExp.copy(elapsedSeconds = 0.0)
                    continue
                } else {
                    curExp = null
                    curAuto = false
                    break
                }
            }

            curStam = (curStam - area.staminaCost).coerceAtLeast(0.0)
            val battle = simulateExpeditionBattle(
                playerCombat = stats.combatStats,
                playerCurrentHp = curHp,
                playerNgoTinh = stats.total.ngoTinh,
                playerCanCo = stats.total.canCo,
                area = area,
                rng = rng
            )
            curHp = battle.remainingPlayerHp
            if (battle.won) {
                curRep += battle.reputationGained
                curMats = mergeDropCounts(curMats, battle.droppedMaterials)
                curCons = mergeDropCounts(curCons, battle.droppedConsumables)
                curIngs = mergeDropCounts(curIngs, battle.droppedRawIngredients)
            }
            if (state.autoSustainEnabled && curHp < stats.maxHp * GameCatalog.EXPEDITION_HEAL_HP_THRESHOLD) {
                val healRes = tryAutoHealForExpedition(
                    consumables = curCons,
                    currentHp = curHp,
                    maxHp = stats.maxHp,
                    currentStamina = curStam,
                    maxStamina = stats.maxStamina
                )
                curCons = healRes.nextConsumables
                curHp = healRes.nextHp
                curStam = healRes.nextStamina
            }

            val updatedExp = curExp.copy(
                elapsedSeconds = 0.0,
                battlesCompleted = curExp.battlesCompleted + 1,
                battlesWon = curExp.battlesWon + (if (battle.won) 1 else 0)
            )
            if (!curAuto) {
                curExp = null
                break
            }

            val needsRetreat = curHp <= stats.maxHp * GameCatalog.EXPEDITION_LOW_HP_STOP_THRESHOLD ||
                curStam < area.staminaCost
            if (needsRetreat) {
                if (state.autoSustainEnabled) {
                    curActivity = CourtyardActivity.RESTING_ON_BED
                    curSuspended = "EXPEDITION:${area.id}"
                    curExp = updatedExp
                } else {
                    curExp = null
                    curAuto = false
                    break
                }
            } else {
                curExp = updatedExp
            }
        }

        return state.copy(
            hp = curHp,
            stamina = curStam,
            reputation = curRep,
            equipmentMaterials = curMats,
            consumables = curCons,
            rawIngredients = curIngs,
            activeExpedition = curExp,
            isAutoExpedition = curAuto,
            courtyardActivity = curActivity,
            suspendedActivityForRest = curSuspended
        )
    }
}
