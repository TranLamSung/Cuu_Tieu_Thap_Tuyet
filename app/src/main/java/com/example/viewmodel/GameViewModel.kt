package com.example.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GameRepository
import com.example.data.GameStateSerializer
import com.example.data.OfflineCatchupReport
import com.example.model.ActiveExpedition
import com.example.model.ActiveJob
import com.example.model.BottomTab
import com.example.model.ComputedStats
import com.example.model.CourtyardActivity
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameSnapshotInfo
import com.example.model.GameState
import com.example.model.ItemRarity
import com.example.model.MajorRealm
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.ProfessionProgress
import com.example.model.RealmResourceType
import com.example.model.RootStatType
import com.example.model.StatBlock
import com.example.model.SubRealm
import com.example.model.ToastEvent
import com.example.model.TownBuilding
import com.example.update.AppUpdateManager
import com.example.update.AppUpdateStatus
import com.example.update.AppUpdateUiState
import com.example.update.UpdateCheckResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class FloatingGain(
    val id: Long,
    val text: String,
    val resourceType: RealmResourceType
)

data class MilestoneCelebrationEvent(
    val id: Long,
    val badge: String,
    val title: String,
    val subtitle: String,
    val isUltimate: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(
        AppDatabase.getInstance(application).gameSaveDao()
    )

    private val _state = MutableStateFlow(GameState.newGame())
    val state: StateFlow<GameState> = _state.asStateFlow()

    val computedStats: StateFlow<ComputedStats> = _state
        .map { GameFormulas.computeStats(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GameFormulas.computeStats(_state.value)
        )

    val saveSnapshots: StateFlow<List<GameSnapshotInfo>> = repository.saveSnapshots
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _selectedTab = MutableStateFlow(BottomTab.HOME)
    val selectedTab: StateFlow<BottomTab> = _selectedTab.asStateFlow()

    private val _activeTownBuilding = MutableStateFlow<TownBuilding?>(null)
    val activeTownBuilding: StateFlow<TownBuilding?> = _activeTownBuilding.asStateFlow()

    private val _showBreakthroughDialog = MutableStateFlow(false)
    val showBreakthroughDialog: StateFlow<Boolean> = _showBreakthroughDialog.asStateFlow()

    private val _showRenameDialog = MutableStateFlow(false)
    val showRenameDialog: StateFlow<Boolean> = _showRenameDialog.asStateFlow()

    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _showChronicleDialog = MutableStateFlow(false)
    val showChronicleDialog: StateFlow<Boolean> = _showChronicleDialog.asStateFlow()

    private val _showDebugDialog = MutableStateFlow(false)
    val showDebugDialog: StateFlow<Boolean> = _showDebugDialog.asStateFlow()

    private val _showExpeditionDialog = MutableStateFlow(false)
    val showExpeditionDialog: StateFlow<Boolean> = _showExpeditionDialog.asStateFlow()

    private val _lastExpeditionReport = MutableStateFlow<GameFormulas.ExpeditionReport?>(null)
    val lastExpeditionReport: StateFlow<GameFormulas.ExpeditionReport?> = _lastExpeditionReport.asStateFlow()

    private val appUpdateManager = AppUpdateManager(application.applicationContext)

    private val _updateUiState = MutableStateFlow(
        AppUpdateUiState(
            installedStampDisplay = appUpdateManager.getInstalledStampDisplay()
        )
    )
    val updateUiState: StateFlow<AppUpdateUiState> = _updateUiState.asStateFlow()

    private val _toast = MutableStateFlow<ToastEvent?>(null)
    val toast: StateFlow<ToastEvent?> = _toast.asStateFlow()

    private val _floatingGains = MutableStateFlow<List<FloatingGain>>(emptyList())
    val floatingGains: StateFlow<List<FloatingGain>> = _floatingGains.asStateFlow()

    private val _milestoneCelebration = MutableStateFlow<MilestoneCelebrationEvent?>(null)
    val milestoneCelebration: StateFlow<MilestoneCelebrationEvent?> = _milestoneCelebration.asStateFlow()

    private var eventSeq = 0L
    private var autoSaveAccumulatorSec = 0.0
    private var initialLoadCompleted = false
    private var lastForegroundActiveEpochMs = System.currentTimeMillis()
    private var loopLastRealtimeMs = SystemClock.elapsedRealtime()

    init {
        viewModelScope.launch {
            val report = repository.loadGameWithReport(GameRepository.SLOT_AUTOSAVE, applyOfflineProgress = true)
            if (report != null) {
                _state.value = report.state
                lastForegroundActiveEpochMs = report.state.lastUpdatedEpochMs
                if (report.elapsedSeconds >= 15.0) {
                    emitToast(formatOfflineSummaryToast(report), isPositive = true)
                }
            }
            initialLoadCompleted = true
            loopLastRealtimeMs = SystemClock.elapsedRealtime()
            startGameLoop()
        }
    }

    private fun formatOfflineSummaryToast(report: OfflineCatchupReport): String {
        val parts = mutableListOf<String>()
        if (report.cultGain >= 0.5) parts += "+${GameFormulas.formatXpValue(report.cultGain)} Tu Vi"
        val totalCopperGain = report.jobCopper + floor(report.bizCopper).toLong()
        if (totalCopperGain > 0L) parts += "+${GameFormulas.formatCurrencyCompact(totalCopperGain)}"
        if (report.pedestalXp >= 1.0) parts += "+${GameFormulas.formatXpValue(report.pedestalXp)} EXP Bí Tịch"
        if (report.examsCompleted > 0) parts += "${report.examsCompleted}x Khảo Hạch"
        if (report.battlesWon > 0) parts += "${report.battlesWon} trận Lịch Luyện"
        if (report.autoAteCount > 0) parts += "Tự ăn ${report.autoAteCount} món"
        val detail = if (parts.isNotEmpty()) " (${parts.joinToString(" • ")})" else ""
        return "Đã tiếp tục tu luyện (${GameFormulas.formatDuration(report.elapsedSeconds)} ngoại tuyến)$detail."
    }

    fun onAppBackgrounded() {
        val nowMs = System.currentTimeMillis()
        lastForegroundActiveEpochMs = nowMs
        _state.update { it.copy(lastUpdatedEpochMs = nowMs) }
        triggerAutoSave()
    }

    fun catchUpOnResume() {
        if (!initialLoadCompleted) return
        val nowMs = System.currentTimeMillis()
        val current = _state.value
        val anchorMs = maxOf(current.lastUpdatedEpochMs, lastForegroundActiveEpochMs)
        if (nowMs - anchorMs < 2_000L) {
            lastForegroundActiveEpochMs = nowMs
            loopLastRealtimeMs = SystemClock.elapsedRealtime()
            return
        }
        val report = GameRepository.applyOfflineCatchupWithReport(
            parsed = current.copy(lastUpdatedEpochMs = anchorMs),
            nowEpochMs = nowMs
        )
        _state.value = report.state
        lastForegroundActiveEpochMs = nowMs
        loopLastRealtimeMs = SystemClock.elapsedRealtime()
        if (report.elapsedSeconds >= 15.0) {
            emitToast(formatOfflineSummaryToast(report), isPositive = true)
        }
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            loopLastRealtimeMs = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(100L)
                val now = SystemClock.elapsedRealtime()
                val dt = ((now - loopLastRealtimeMs) / 1000.0).coerceIn(0.0, 1.0)
                loopLastRealtimeMs = now
                if (dt > 0.0) {
                    advanceTick(dt)
                    lastForegroundActiveEpochMs = System.currentTimeMillis()
                    autoSaveAccumulatorSec += dt
                    if (autoSaveAccumulatorSec >= 15.0) {
                        autoSaveAccumulatorSec = 0.0
                        repository.saveGame(GameRepository.SLOT_AUTOSAVE, _state.value)
                    }
                }
            }
        }
    }

    private fun advanceTick(dt: Double) {
        var cycleCompletedGain: Pair<String, RealmResourceType>? = null
        var jobCompletedText: String? = null
        var stopActivityReason: String? = null
        var tuitionToast: Pair<String, Boolean>? = null
        var sectExamToast: Pair<String, Boolean>? = null
        var pedestalToast: Pair<String, Boolean>? = null
        var expeditionToast: Pair<String, Boolean>? = null
        var expeditionReport: GameFormulas.ExpeditionReport? = null
        var deceasedToast: String? = null

        _state.update { current ->
            if (current.isDeceased || GameFormulas.hasExhaustedLifespan(current)) {
                if (!current.isDeceased) {
                    deceasedToast = "Thọ nguyên đã cạn — Nhân vật đã Tọa Hóa."
                    return@update current.copy(
                        isDeceased = true,
                        isCultivating = false,
                        courtyardActivity = CourtyardActivity.IDLE,
                        autoCultivate = false,
                        activeJob = null,
                        autoJobId = null,
                        sectExamElapsedSec = null,
                        suspendedActivityForRest = null,
                        activeExpedition = null,
                        isAutoExpedition = false,
                        lastUpdatedEpochMs = System.currentTimeMillis()
                    )
                }
                return@update current
            }

            val stats = GameFormulas.computeStats(current)
            val maxLifeDays = GameFormulas.maxLifespanElapsedDays(current)
            val nextGameDays = min(
                maxLifeDays,
                current.inGameElapsedDays + (dt / GameCatalog.REAL_SECONDS_PER_GAME_DAY)
            )
            val daysDelta = (nextGameDays - current.inGameElapsedDays).coerceAtLeast(0.0)
            val reachedLifespan = nextGameDays >= maxLifeDays && maxLifeDays > 0.0

            // 1. Độ No theo ngày, trạng thái đói & hồi phục theo hoạt động (Giường Nghỉ / Bồ Đoàn)
            val satietyTick = GameFormulas.advanceSatietyAndStarvation(
                satiety = current.satiety,
                hp = current.hp,
                starvingDays = current.starvingDays,
                starvingElapsedSec = current.starvingElapsedSec,
                elapsedSec = dt,
                satietyDecayMultiplier = stats.satietyDecayMultiplier,
                majorRealm = current.majorRealm
            )
            val effHpRegen = GameFormulas.effectiveActivityHpRegenPerSec(current, stats)
            val effStamRegen = GameFormulas.effectiveActivityStaminaRegenPerSec(current, stats)
            var hp = min(stats.maxHp, satietyTick.nextHp + effHpRegen * dt)
            var stamina = min(stats.maxStamina, current.stamina + effStamRegen * dt)
            var satiety = satietyTick.nextSatiety
            var starvingDays = satietyTick.nextStarvingDays
            var starvingElapsedSec = satietyTick.nextStarvingElapsedSec

            val nextCookBuffRem = (current.cookingSpeedBuffRemainingSec - dt).coerceAtLeast(0.0)
            val nextCookBuffPct = if (nextCookBuffRem > 0.0) current.cookingSpeedBuffPct else 0.0

            var totalCopper = current.totalCopper
            var cultProgress = current.cultivationProgress
            var nutritionEssence = current.nutritionEssence
            var compressedPeak = current.compressedQiBloodPeak
            var reputation = current.reputation
            var baseStats = current.baseStats
            var ownedMartial = current.ownedMartialArts
            var coreMasteryXp = current.coreMartialMasteryXp
            var courtyardActivity = current.courtyardActivity
            var isCultivating = current.isCultivating || (courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT && current.hasJoinedSect)
            var cycleElapsed = current.cycleElapsedSec
            var totalCycles = current.totalCyclesCompleted
            var suspendedForRest = current.suspendedActivityForRest
            var hasJoinedSect = current.hasJoinedSect
            var sectRank = current.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK)
            var sectContribution = current.sectContribution
            var sectGraduatedToEstate = current.sectGraduatedToEstate
            var businessLevels = current.businessLevels
            var tuitionMonthsPaid = current.tuitionMonthsPaid
            var tuitionCd = if (hasJoinedSect && current.majorRealm.order < MajorRealm.HAU_THIEN.order && sectRank < GameCatalog.MAX_SECT_RANK) {
                (current.tuitionCooldownSec - dt)
            } else 0.0
            var tuitionDebtMonths = if (current.majorRealm.order >= MajorRealm.HAU_THIEN.order) 0 else current.tuitionDebtMonths
            var monthlyStipendCd = current.monthlyStipendCooldownSec
            var yearlyStipendDays = current.yearlyStipendDaysAccumulated
            var consumables = current.consumables
            var foods = current.foods
            var crops = current.crops
            var seeds = current.seeds
            var professions = current.professions
            var sectExamElapsed = current.sectExamElapsedSec

            // 1b. Auto-Sustain: Tự động ăn món rẻ nhất trong túi khi Độ No < 30%
            if (current.autoSustainEnabled && satiety < GameCatalog.AUTO_SUSTAIN_SATIETY_THRESHOLD) {
                val eat = GameFormulas.tryAutoEatCheapestFood(
                    foods = foods,
                    crops = crops,
                    consumables = consumables,
                    hp = hp,
                    maxHp = stats.maxHp,
                    stamina = stamina,
                    maxStamina = stats.maxStamina,
                    satiety = satiety,
                    maxSatiety = stats.maxSatiety,
                    cultivationProgress = cultProgress,
                    compressedQiBloodPeak = compressedPeak,
                    isQiBloodUnlocked = current.isQiBloodUnlocked,
                    activeResourceType = current.activeResourceType
                )
                if (eat.consumed) {
                    foods = eat.nextFoods
                    crops = eat.nextCrops
                    consumables = eat.nextConsumables
                    hp = eat.nextHp
                    stamina = eat.nextStamina
                    satiety = eat.nextSatiety
                    cultProgress = eat.nextCultivationProgress
                    compressedPeak = eat.nextCompressedPeak
                    if (satiety > 0.0) {
                        starvingDays = 0
                        starvingElapsedSec = 0.0
                    }
                }
            }

            // 2. Chế độ Võ Quán: Giáo Đầu / Khách Khanh (Hậu Thiên+) vs Học Phí Phàm Trần
            if (hasJoinedSect && current.majorRealm.order >= MajorRealm.HAU_THIEN.order) {
                val stipendDef = GameCatalog.sectPatronStipendFor(current.sectPrivilegeMode)
                if (stipendDef != null) {
                    monthlyStipendCd -= dt
                    if (monthlyStipendCd <= 0.0) {
                        monthlyStipendCd = GameCatalog.SECT_MONTH_COOLDOWN_SEC
                        totalCopper += stipendDef.monthlyGold * 1_000_000L
                        val nextMap = consumables.toMutableMap()
                        stipendDef.monthlyRewards.forEach { (id, qty) ->
                            nextMap[id] = (nextMap[id] ?: 0) + qty
                        }
                        consumables = nextMap
                        tuitionToast = "Bổng lộc ${stipendDef.title}: +${stipendDef.monthlyGold} Vàng & đan dược quý!" to true
                    }
                    yearlyStipendDays += daysDelta
                    if (yearlyStipendDays >= GameCatalog.DAYS_PER_YEAR) {
                        yearlyStipendDays -= GameCatalog.DAYS_PER_YEAR
                        totalCopper += stipendDef.yearlyGold * 1_000_000L
                        val nextMap = consumables.toMutableMap()
                        stipendDef.yearlyRewards.forEach { (id, qty) ->
                            nextMap[id] = (nextMap[id] ?: 0) + qty
                        }
                        consumables = nextMap
                        tuitionToast = "Đại lễ thường niên ${stipendDef.title}: +${stipendDef.yearlyGold} Vàng!" to true
                    }
                }
            } else if (hasJoinedSect && sectRank < GameCatalog.MAX_SECT_RANK && tuitionCd <= 0.0) {
                tuitionCd = GameCatalog.SECT_MONTH_COOLDOWN_SEC
                val rankDef = GameCatalog.sectRankDef(sectRank)
                if (sectRank in 7..9) {
                    tuitionMonthsPaid += 1
                    totalCopper += rankDef.monthlyStipendCopper
                    val nextMap = consumables.toMutableMap()
                    rankDef.rewardConsumableIds.forEach { (id, qty) ->
                        nextMap[id] = (nextMap[id] ?: 0) + qty
                    }
                    consumables = nextMap
                    tuitionToast = "Bổng lộc ${rankDef.title}: +${GameFormulas.formatCurrencyCompact(rankDef.monthlyStipendCopper)} & đan dược, thịt quý!" to true
                } else {
                    val monthlyFee = rankDef.monthlyTuitionCopper
                    if (totalCopper >= monthlyFee) {
                        totalCopper -= monthlyFee
                        tuitionMonthsPaid += 1
                        val nextMap = consumables.toMutableMap()
                        rankDef.rewardConsumableIds.forEach { (id, qty) ->
                            nextMap[id] = (nextMap[id] ?: 0) + qty
                        }
                        consumables = nextMap
                        val debtNote = if (tuitionDebtMonths > 0) {
                            " • Còn nợ cũ $tuitionDebtMonths/${GameCatalog.MAX_TUITION_DEBT_MONTHS} tháng"
                        } else {
                            " • Nhận phúc lợi!"
                        }
                        tuitionToast = "Đóng học phí ${GameFormulas.formatCurrencyCompact(monthlyFee)} (${rankDef.title})$debtNote" to true
                    } else {
                        if (tuitionDebtMonths >= GameCatalog.MAX_TUITION_DEBT_MONTHS) {
                            hasJoinedSect = false
                            sectRank = 1
                            sectContribution = 0.0
                            sectGraduatedToEstate = false
                            tuitionMonthsPaid = 0
                            tuitionDebtMonths = 0
                            tuitionCd = 0.0
                            isCultivating = false
                            courtyardActivity = CourtyardActivity.IDLE
                            tuitionToast = "Nợ học phí quá 3 tháng! Bạn đã bị trục xuất khỏi Võ Quán." to false
                        } else {
                            tuitionDebtMonths += 1
                            tuitionToast = "Thiếu học phí (${GameFormulas.formatCurrencyCompact(monthlyFee)}) • Nợ $tuitionDebtMonths/${GameCatalog.MAX_TUITION_DEBT_MONTHS} tháng" to false
                        }
                    }
                }
            } else if (hasJoinedSect && sectRank >= GameCatalog.MAX_SECT_RANK && !sectGraduatedToEstate) {
                sectGraduatedToEstate = true
                val nextBiz = businessLevels.toMutableMap()
                nextBiz["biz_vo_quan"] = max(1, nextBiz["biz_vo_quan"] ?: 0)
                businessLevels = nextBiz
            }

            // 3. Bồ Đoàn Hành Công & Chu Thiên 9 giây (giảm 80% tốc độ nếu đang đói)
            val isOnMat = courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT && hasJoinedSect
            if (isCultivating) {
                val maxSupported = GameFormulas.maxSupportedRealmForMartial(current)
                val isPhamTranQiCompression = current.majorRealm == MajorRealm.PHAM_TRAN && current.hasCompletedKhaiMach
                if (current.majorRealm.order > maxSupported.order) {
                    isCultivating = false
                    courtyardActivity = CourtyardActivity.IDLE
                    cycleElapsed = 0.0
                    stopActivityReason = "Sở hữu bí tịch / Bản Mệnh tối đa ${maxSupported.displayName}! Hãy thỉnh bí tịch phẩm cấp cao hơn."
                } else if (isPhamTranQiCompression && cultProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
                    isCultivating = false
                    courtyardActivity = CourtyardActivity.IDLE
                    cycleElapsed = 0.0
                    stopActivityReason = "Khí Huyết đã đạt cực hạn 999/999! Hãy Đột Phá sang Minh Kình."
                } else {
                    val speedMult = GameFormulas.effectiveCultivationSpeedMultiplier(current, stats)
                    cycleElapsed += dt * speedMult
                    if (cycleElapsed >= stats.chuThienDurationSec) {
                        cycleElapsed = 0.0
                        val stamCost = stats.cycleStaminaCost
                        val hpCost = if (isPhamTranQiCompression) GameCatalog.QI_BLOOD_CYCLE_HP_COST else 0.0
                        val hasEnoughStam = stamina >= stamCost
                        val hasEnoughHp = hp >= hpCost
                        if (!hasEnoughStam || !hasEnoughHp) {
                            isCultivating = false
                            cycleElapsed = 0.0
                            if (current.autoSustainEnabled && isOnMat) {
                                courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                suspendedForRest = "MAT"
                            } else {
                                courtyardActivity = CourtyardActivity.IDLE
                                stopActivityReason = if (!hasEnoughHp) {
                                    "Sinh Mệnh không đủ (${hpCost.toInt()} HP) để nén Khí Huyết."
                                } else {
                                    "Thể Lực không đủ (${GameFormulas.formatDecimal(stamCost, 0)} TL) để hoàn tất Chu Thiên."
                                }
                            }
                        } else {
                            stamina = (stamina - stamCost).coerceAtLeast(0.0)
                            if (hpCost > 0.0) {
                                hp = (hp - hpCost).coerceAtLeast(0.0)
                            }
                            totalCycles += 1

                            if (current.majorRealm == MajorRealm.PHAM_TRAN) {
                                if (current.hasCompletedKhaiMach) {
                                    val rawYield = stats.cycleYieldEstimate
                                    val room = (GameCatalog.PHAM_TRAN_MAX_QI_BLOOD - cultProgress).coerceAtLeast(0.0)
                                    val actualGain = min(rawYield, room)
                                    cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + rawYield)
                                    compressedPeak = maxOf(compressedPeak, cultProgress)
                                    val gainStr = if (kotlin.math.abs(actualGain - kotlin.math.round(actualGain)) < 0.005) {
                                        actualGain.roundToInt().toString()
                                    } else {
                                        GameFormulas.formatDecimal(actualGain, 1)
                                    }
                                    cycleCompletedGain = "+$gainStr Khí Huyết  -${hpCost.toInt()} Máu" to RealmResourceType.QI_BLOOD
                                } else {
                                    cycleCompletedGain = "+Thuần Thục Bát Đoạn Cẩm" to RealmResourceType.LOCKED
                                }
                            } else {
                                val gain = stats.cycleYieldEstimate
                                val staminaCostStr = GameFormulas.formatDecimal(stamCost, 0)
                                cultProgress += gain
                                when (current.activeResourceType) {
                                    RealmResourceType.INTERNAL_FORCE -> {
                                        cycleCompletedGain = "+${GameFormulas.formatDecimal(gain, 2)} Nội Kình  -$staminaCostStr Thể Lực" to RealmResourceType.INTERNAL_FORCE
                                    }
                                    RealmResourceType.TRANSFORM_FORCE -> {
                                        cycleCompletedGain = "+${GameFormulas.formatDecimal(gain, 1)} Hóa Kình  -$staminaCostStr Thể Lực" to RealmResourceType.TRANSFORM_FORCE
                                    }
                                    RealmResourceType.TRUE_QI -> {
                                        cycleCompletedGain = "+${GameFormulas.formatDecimal(gain, 1)} Chân Khí  -$staminaCostStr Thể Lực" to RealmResourceType.TRUE_QI
                                    }
                                    else -> Unit
                                }
                            }

                            if (isOnMat) {
                                if (isPhamTranQiCompression && cultProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
                                    isCultivating = false
                                    courtyardActivity = CourtyardActivity.IDLE
                                    stopActivityReason = "Khí Huyết đã đạt cực hạn 999/999! Hãy Đột Phá sang Minh Kình."
                                } else if (stamina < stamCost || hp < hpCost) {
                                    isCultivating = false
                                    if (current.autoSustainEnabled) {
                                        courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                        suspendedForRest = "MAT"
                                    } else {
                                        courtyardActivity = CourtyardActivity.IDLE
                                        stopActivityReason = if (hp < hpCost) {
                                            "Sinh Mệnh dưới ${hpCost.toInt()} HP — hãy nghỉ trên Giường hoặc dùng Bếp Lửa."
                                        } else {
                                            "Thể Lực đã cạn — hãy nghỉ trên Giường hoặc dùng Bếp Lửa."
                                        }
                                    }
                                } else {
                                    isCultivating = true
                                }
                            } else {
                                isCultivating = false
                            }
                        }
                    }
                }
            }

            // 4. Sinh trưởng 9 ô Linh Điền / Đại Linh Nhãn + đếm ngược nước tưới & phân bón
            val updatedPlots = current.plots.map { plot ->
                val nextWater = (plot.waterRemainingSec - dt).coerceAtLeast(0.0)
                val nextFert = (plot.fertilizerRemainingSec - dt).coerceAtLeast(0.0)
                val nextFertId = if (nextFert > 0.0) plot.fertilizerId else null
                val isActivePlot = !current.isFarmUnifiedSpiritEye || plot.index == 0
                val seed = if (isActivePlot) plot.plantedSeedId?.let { GameCatalog.seedById(it) } else null
                if (seed != null && plot.elapsedSeconds < seed.growSeconds) {
                    val speedBonus = GameFormulas.effectivePlotSpeedMultiplier(plot, current.isFarmUnifiedSpiritEye)
                    val activityMult = GameFormulas.effectiveRecoveryMultiplier(current)
                    plot.copy(
                        elapsedSeconds = min(seed.growSeconds, plot.elapsedSeconds + dt * speedBonus * activityMult),
                        waterRemainingSec = nextWater,
                        fertilizerId = nextFertId,
                        fertilizerRemainingSec = nextFert
                    )
                } else {
                    plot.copy(
                        waterRemainingSec = nextWater,
                        fertilizerId = nextFertId,
                        fertilizerRemainingSec = nextFert
                    )
                }
            }

            // 5. Hệ thống 5 Nghề tại Thôn (chỉ thưởng Tiền công + Điểm Căn Cốt + EXP nghề)
            var activeJob = current.activeJob
            var autoJobId = current.autoJobId
            if (activeJob != null) {
                val jobDef = GameCatalog.jobById(activeJob.jobId)
                if (jobDef == null) {
                    activeJob = null
                } else {
                    val activityMult = GameFormulas.effectiveRecoveryMultiplier(current)
                    val nextElapsed = activeJob.elapsedSeconds + dt * activityMult
                    if (nextElapsed >= jobDef.durationSeconds) {
                        val completion = GameFormulas.applyProfessionCompletion(
                            current.copy(baseStats = baseStats, professions = professions),
                            jobDef
                        )
                        totalCopper += completion.earnedCopper
                        baseStats = completion.nextBaseStats
                        professions = completion.nextProfessions
                        val xpText = GameFormulas.formatXpValue(completion.xpGain)
                        val statPart = if (completion.addedStat > 0.0) {
                            " • +${GameFormulas.formatProfessionStatGain(completion.addedStat)} ${jobDef.statType.displayName}"
                        } else ""
                        val milestonePart = when {
                            completion.evolvedToTier != null ->
                                " • Tiến hóa Bậc ${completion.evolvedToTier}/${GameCatalog.PROFESSION_MAX_TIER}!"
                            completion.leveledUp ->
                                " • Thăng Cấp ${completion.newLevel}/${GameCatalog.PROFESSION_MAX_LEVEL}!"
                            else -> ""
                        }
                        jobCompletedText = "${jobDef.name}: +${GameFormulas.formatCurrencyCompact(completion.earnedCopper)}$statPart • +$xpText EXP nghề$milestonePart"
                        activeJob = null
                        val updatedProg = professions[jobDef.id] ?: ProfessionProgress()
                        if (autoJobId == jobDef.id &&
                            updatedProg.level >= GameCatalog.PROFESSION_MAX_LEVEL &&
                            updatedProg.tier < GameCatalog.PROFESSION_MAX_TIER &&
                            current.majorRealm.order < updatedProg.tier
                        ) {
                            autoJobId = null
                        }
                    } else {
                        activeJob = activeJob.copy(elapsedSeconds = nextElapsed)
                    }
                }
            }
            if (activeJob == null && autoJobId != null && !reachedLifespan) {
                val autoDef = GameCatalog.jobById(autoJobId)
                if (autoDef == null) {
                    autoJobId = null
                } else {
                    val prog = professions[autoDef.id] ?: ProfessionProgress()
                    val isTierLocked = prog.level >= GameCatalog.PROFESSION_MAX_LEVEL &&
                        prog.tier < GameCatalog.PROFESSION_MAX_TIER &&
                        current.majorRealm.order < prog.tier
                    if (isTierLocked) {
                        autoJobId = null
                        if (suspendedForRest?.startsWith("JOB:") == true) suspendedForRest = null
                    } else if (stamina >= autoDef.staminaCost &&
                        !(courtyardActivity == CourtyardActivity.RESTING_ON_BED && suspendedForRest?.startsWith("JOB:") == true)
                    ) {
                        stamina = (stamina - autoDef.staminaCost).coerceAtLeast(0.0)
                        satiety = (satiety - autoDef.satietyCost).coerceAtLeast(0.0)
                        activeJob = ActiveJob(jobId = autoDef.id, elapsedSeconds = 0.0)
                    } else if (current.autoSustainEnabled &&
                        stamina < autoDef.staminaCost &&
                        courtyardActivity != CourtyardActivity.RESTING_ON_BED
                    ) {
                        courtyardActivity = CourtyardActivity.RESTING_ON_BED
                        isCultivating = false
                        cycleElapsed = 0.0
                        suspendedForRest = "JOB:${autoDef.id}"
                    }
                }
            }

            // 5b. Khảo Hạch Thanh Vân Võ Quán (tự động lặp khi bật Auto-Exam)
            if (sectExamElapsed != null) {
                if (!hasJoinedSect || sectRank >= GameCatalog.MAX_SECT_RANK) {
                    sectExamElapsed = null
                } else {
                    val activityMult = GameFormulas.effectiveRecoveryMultiplier(current)
                    val nextExamElapsed = sectExamElapsed + dt * activityMult
                    if (nextExamElapsed >= GameCatalog.SECT_EXAM_DURATION_SEC) {
                        sectContribution += GameCatalog.SECT_PRACTICE_CONTRIB_GAIN
                        val nextRank = GameFormulas.calculateSectRankForContribution(sectContribution)
                            .coerceAtLeast(sectRank)
                        val promoted = if (nextRank > sectRank) nextRank else null
                        sectRank = nextRank
                        if (sectRank >= GameCatalog.MAX_SECT_RANK) {
                            sectGraduatedToEstate = true
                            tuitionCd = 0.0
                            tuitionDebtMonths = 0
                            businessLevels = businessLevels.toMutableMap().apply {
                                this["biz_vo_quan"] = max(1, this["biz_vo_quan"] ?: 0)
                            }
                        }
                        sectExamElapsed = null
                        sectExamToast = when {
                            promoted != null && promoted >= GameCatalog.MAX_SECT_RANK ->
                                "Tấn thăng Quán Chủ! Thanh Vân Võ Quán đã sáp nhập thành Sản Nghiệp Cấp 1!" to true
                            promoted != null ->
                                "Khảo hạch xuất sắc! Tấn thăng ${GameCatalog.sectRankDef(promoted).title} (Cấp $promoted/10)!" to true
                            else ->
                                "Hoàn tất Khảo Hạch Võ Quán: +${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} Cống Hiến." to true
                        }
                        if (current.isAutoRepeatExam &&
                            sectRank < GameCatalog.MAX_SECT_RANK &&
                            totalCopper >= GameCatalog.SECT_PRACTICE_COST_COPPER
                        ) {
                            if (stamina >= GameCatalog.SECT_PRACTICE_STAMINA_COST) {
                                totalCopper -= GameCatalog.SECT_PRACTICE_COST_COPPER
                                stamina = (stamina - GameCatalog.SECT_PRACTICE_STAMINA_COST).coerceAtLeast(0.0)
                                sectExamElapsed = 0.0
                            } else if (current.autoSustainEnabled) {
                                courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                isCultivating = false
                                cycleElapsed = 0.0
                                suspendedForRest = "EXAM"
                            }
                        }
                    } else {
                        sectExamElapsed = nextExamElapsed
                    }
                }
            }

            // 5b-2. Tự động rời Giường Nghỉ khi Thể Lực hồi >= 90% (riêng Lịch Luyện kiểm tra cả HP >= 80% ở bước 7)
            if (courtyardActivity == CourtyardActivity.RESTING_ON_BED &&
                current.autoSustainEnabled &&
                suspendedForRest != null &&
                !suspendedForRest.startsWith("EXPEDITION:") &&
                stamina >= GameCatalog.AUTO_REST_RESUME_STAMINA &&
                !reachedLifespan
            ) {
                when {
                    suspendedForRest == "MAT" -> {
                        val needsQiCompressionHp = current.majorRealm == MajorRealm.PHAM_TRAN && current.hasCompletedKhaiMach
                        if (needsQiCompressionHp && cultProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
                            suspendedForRest = null
                            courtyardActivity = CourtyardActivity.IDLE
                        } else if (!needsQiCompressionHp || hp >= GameCatalog.QI_BLOOD_CYCLE_HP_COST) {
                            suspendedForRest = null
                            val maxSupported = GameFormulas.maxSupportedRealmForMartial(current)
                            if (hasJoinedSect && current.majorRealm.order <= maxSupported.order) {
                                courtyardActivity = CourtyardActivity.MEDITATING_ON_MAT
                                isCultivating = true
                                cycleElapsed = 0.0
                            } else {
                                courtyardActivity = CourtyardActivity.IDLE
                            }
                        }
                    }
                    suspendedForRest.startsWith("JOB:") -> {
                        val resumeJobId = suspendedForRest.removePrefix("JOB:")
                        suspendedForRest = null
                        courtyardActivity = CourtyardActivity.IDLE
                        val jobDef = GameCatalog.jobById(resumeJobId)
                        if (jobDef != null && current.isAutoRepeatJob && activeJob == null && stamina >= jobDef.staminaCost) {
                            autoJobId = jobDef.id
                            stamina = (stamina - jobDef.staminaCost).coerceAtLeast(0.0)
                            satiety = (satiety - jobDef.satietyCost).coerceAtLeast(0.0)
                            activeJob = ActiveJob(jobId = jobDef.id, elapsedSeconds = 0.0)
                        }
                    }
                    suspendedForRest == "EXAM" -> {
                        suspendedForRest = null
                        courtyardActivity = CourtyardActivity.IDLE
                        if (current.isAutoRepeatExam &&
                            hasJoinedSect &&
                            sectRank < GameCatalog.MAX_SECT_RANK &&
                            sectExamElapsed == null &&
                            totalCopper >= GameCatalog.SECT_PRACTICE_COST_COPPER &&
                            stamina >= GameCatalog.SECT_PRACTICE_STAMINA_COST
                        ) {
                            totalCopper -= GameCatalog.SECT_PRACTICE_COST_COPPER
                            stamina = (stamina - GameCatalog.SECT_PRACTICE_STAMINA_COST).coerceAtLeast(0.0)
                            sectExamElapsed = 0.0
                        }
                    }
                }
            }

            // 5c. Đài Tự Động Treo (trừ Đồng từ Quỹ Đài & cộng EXP thuần thục)
            val effectivePedestalSec = GameFormulas.effectiveActivitySeconds(
                satiety = current.satiety,
                majorRealm = current.majorRealm,
                satietyDecayMultiplier = stats.satietyDecayMultiplier,
                elapsedSec = dt
            )
            val pedestalTick = GameFormulas.advancePedestal(
                state = current.copy(
                    ownedMartialArts = ownedMartial,
                    coreMartialMasteryXp = coreMasteryXp
                ),
                effectiveActivitySec = effectivePedestalSec,
                totalStats = stats.total
            )
            ownedMartial = pedestalTick.nextState.ownedMartialArts
            coreMasteryXp = pedestalTick.nextState.coreMartialMasteryXp
            val pedestalFundCopper = pedestalTick.nextState.pedestalFundCopper
            val pedestalHungManualIds = pedestalTick.nextState.pedestalHungManualIds
            totalCopper += pedestalTick.refundedCopper
            if (pedestalTick.newlyCompletedSetNames.isNotEmpty()) {
                pedestalToast = "Viên Mãn bí tịch! Kích hoạt Cộng Hưởng [${pedestalTick.newlyCompletedSetNames.first()}]!" to true
            } else if (pedestalTick.newlyMasteredNames.isNotEmpty()) {
                pedestalToast = "${pedestalTick.newlyMasteredNames.first()} đạt Cấp 10 Viên Mãn! Đã tự tháo khỏi Đài." to true
            } else if (pedestalTick.ranOutOfFund) {
                val refundPart = if (pedestalTick.refundedCopper > 0L) {
                    " Hoàn trả 50% quỹ dư (+${GameFormulas.formatCurrencyCompact(pedestalTick.refundedCopper)})."
                } else ""
                pedestalToast = "Quỹ Đài Tự Động Treo đã cạn Đồng, tạm dừng treo!$refundPart" to false
            }

            // 6. Thu nhập thụ động Sản Nghiệp
            val passiveGain = stats.passiveIncomePerSecCopper * dt
            val pendingBiz = current.pendingBusinessCopper + passiveGain

            // 7. Lịch Luyện & Thí Luyện (15s/trận, tự dùng đan hồi máu < 35% HP, tự nghỉ <= 15% HP hoặc thiếu TL)
            var equipmentMaterials = current.equipmentMaterials
            var rawIngredients = current.rawIngredients
            var activeExpedition = current.activeExpedition
            var isAutoExpedition = current.isAutoExpedition
            if (!reachedLifespan && activeExpedition != null) {
                val expInput = current.copy(
                    hp = hp,
                    stamina = stamina,
                    satiety = satiety,
                    reputation = reputation,
                    consumables = consumables,
                    equipmentMaterials = equipmentMaterials,
                    rawIngredients = rawIngredients,
                    courtyardActivity = courtyardActivity,
                    isCultivating = isCultivating,
                    cycleElapsedSec = cycleElapsed,
                    suspendedActivityForRest = suspendedForRest,
                    activeExpedition = activeExpedition,
                    isAutoExpedition = isAutoExpedition
                )
                val expOutcome = GameFormulas.stepExpeditionTick(
                    state = expInput,
                    dt = dt,
                    stats = stats
                )
                val expOut = expOutcome.nextState
                hp = expOut.hp
                stamina = expOut.stamina
                reputation = expOut.reputation
                consumables = expOut.consumables
                equipmentMaterials = expOut.equipmentMaterials
                rawIngredients = expOut.rawIngredients
                courtyardActivity = expOut.courtyardActivity
                isCultivating = expOut.isCultivating
                cycleElapsed = expOut.cycleElapsedSec
                suspendedForRest = expOut.suspendedActivityForRest
                activeExpedition = expOut.activeExpedition
                isAutoExpedition = expOut.isAutoExpedition
                expOutcome.battleReport?.let { expeditionReport = it }
                expOutcome.toastMessage?.let { msg -> expeditionToast = msg to expOutcome.toastPositive }
            }

            if (reachedLifespan) {
                isCultivating = false
                courtyardActivity = CourtyardActivity.IDLE
                activeJob = null
                autoJobId = null
                sectExamElapsed = null
                suspendedForRest = null
                activeExpedition = null
                isAutoExpedition = false
                deceasedToast = "Thọ nguyên đã cạn — Nhân vật đã Tọa Hóa."
            }

            current.copy(
                inGameElapsedDays = nextGameDays,
                isDeceased = reachedLifespan,
                hp = hp,
                maxHp = stats.maxHp,
                stamina = stamina,
                maxStamina = stats.maxStamina,
                satiety = satiety,
                maxSatiety = stats.maxSatiety,
                starvingDays = starvingDays,
                starvingElapsedSec = starvingElapsedSec,
                totalCopper = totalCopper,
                cultivationProgress = cultProgress,
                cultivationMax = stats.effectiveBreakthroughReq,
                nutritionEssence = nutritionEssence,
                compressedQiBloodPeak = compressedPeak,
                reputation = reputation,
                baseStats = baseStats,
                ownedMartialArts = ownedMartial,
                coreMartialMasteryXp = coreMasteryXp,
                pedestalFundCopper = pedestalFundCopper,
                pedestalHungManualIds = pedestalHungManualIds,
                isCultivating = isCultivating,
                courtyardActivity = courtyardActivity,
                autoCultivate = false,
                autoCultivateRemainingSec = 0.0,
                cycleElapsedSec = cycleElapsed,
                totalCyclesCompleted = totalCycles,
                suspendedActivityForRest = suspendedForRest,
                cookingSpeedBuffPct = nextCookBuffPct,
                cookingSpeedBuffRemainingSec = nextCookBuffRem,
                hasJoinedSect = hasJoinedSect,
                sectRank = sectRank,
                sectContribution = sectContribution,
                sectGraduatedToEstate = sectGraduatedToEstate,
                tuitionMonthsPaid = tuitionMonthsPaid,
                tuitionCooldownSec = tuitionCd.coerceAtLeast(0.0),
                tuitionDebtMonths = tuitionDebtMonths,
                monthlyStipendCooldownSec = monthlyStipendCd.coerceAtLeast(0.0),
                yearlyStipendDaysAccumulated = yearlyStipendDays.coerceAtLeast(0.0),
                consumables = consumables,
                foods = foods,
                crops = crops,
                seeds = seeds,
                equipmentMaterials = equipmentMaterials,
                rawIngredients = rawIngredients,
                plots = updatedPlots,
                activeJob = activeJob,
                autoJobId = autoJobId,
                professions = professions,
                sectExamElapsedSec = sectExamElapsed,
                isAutoExpedition = isAutoExpedition,
                activeExpedition = activeExpedition,
                businessLevels = businessLevels,
                pendingBusinessCopper = pendingBiz,
                totalPlaySeconds = current.totalPlaySeconds + dt,
                lastUpdatedEpochMs = System.currentTimeMillis()
            )
        }

        expeditionReport?.let { _lastExpeditionReport.value = it }
        cycleCompletedGain?.let { (text, type) -> emitFloatingGain(text, type) }
        jobCompletedText?.let { emitToast(it, isPositive = true) }
        expeditionToast?.let { (msg, positive) -> emitToast(msg, isPositive = positive) }
        stopActivityReason?.let { emitToast(it, isPositive = false) }
        tuitionToast?.let { (msg, positive) -> emitToast(msg, isPositive = positive) }
        sectExamToast?.let { (msg, positive) -> emitToast(msg, isPositive = positive) }
        pedestalToast?.let { (msg, positive) -> emitToast(msg, isPositive = positive) }
        deceasedToast?.let { emitToast(it, isPositive = false) }
    }

    // ==================== NAVIGATION & DIALOGS ====================
    fun selectTab(tab: BottomTab) {
        _selectedTab.value = tab
        if (tab != BottomTab.TOWN) {
            _activeTownBuilding.value = null
        }
    }

    fun openTownBuilding(building: TownBuilding?) {
        _activeTownBuilding.value = building
    }

    fun jumpToMartialHall() {
        _showBreakthroughDialog.value = false
        _selectedTab.value = BottomTab.TOWN
        _activeTownBuilding.value = TownBuilding.MARTIAL_HALL
    }

    fun jumpToMarket() {
        _selectedTab.value = BottomTab.TOWN
        _activeTownBuilding.value = TownBuilding.MARKET
    }

    fun openSettingsDialog(show: Boolean) {
        _showSettingsDialog.value = show
    }

    fun openChronicleDialog(show: Boolean) {
        _showChronicleDialog.value = show
    }

    fun openDebugDialog(show: Boolean) {
        _showDebugDialog.value = show
    }

    fun openExpeditionDialog(show: Boolean) {
        _showExpeditionDialog.value = show
    }

    fun startExpedition(areaId: String, autoLoop: Boolean) {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val area = GameCatalog.expeditionAreaById(areaId) ?: return
        if (!GameFormulas.canUnlockExpeditionArea(current, area)) {
            emitToast("Cần đạt cảnh giới ${area.minRealm.displayName} để tiến vào ${area.name}.", isPositive = false)
            return
        }
        if (current.stamina < area.staminaCost) {
            if (autoLoop && current.autoSustainEnabled) {
                _state.update { s ->
                    s.copy(
                        courtyardActivity = CourtyardActivity.RESTING_ON_BED,
                        isCultivating = false,
                        cycleElapsedSec = 0.0,
                        suspendedActivityForRest = "EXPEDITION:${area.id}",
                        isAutoExpedition = true,
                        activeExpedition = ActiveExpedition(areaId = area.id, elapsedSeconds = 0.0)
                    )
                }
                emitToast(
                    "Thể Lực chưa đủ (${GameFormulas.formatDecimal(area.staminaCost, 0)} TL) — đang nghỉ Giường, tự xuất chiến ${area.name} khi đủ 90% TL & 80% HP.",
                    isPositive = true
                )
                triggerAutoSave()
            } else {
                emitToast(
                    "Cần ${GameFormulas.formatDecimal(area.staminaCost, 0)} Thể Lực để thí luyện ${area.name}.",
                    isPositive = false
                )
            }
            return
        }

        _state.update { s ->
            s.copy(
                courtyardActivity = CourtyardActivity.IDLE,
                isCultivating = false,
                cycleElapsedSec = 0.0,
                suspendedActivityForRest = null,
                isAutoExpedition = autoLoop,
                activeExpedition = ActiveExpedition(areaId = area.id, elapsedSeconds = 0.0)
            )
        }
        val modeLabel = if (autoLoop) "Tự Động Lịch Luyện" else "Thí Luyện 1 Trận"
        emitToast("Xuất phát $modeLabel tại ${area.name} (${GameCatalog.EXPEDITION_DURATION_SEC.toInt()}s/trận).", isPositive = true)
        triggerAutoSave()
    }

    fun stopExpedition() {
        val current = _state.value
        if (current.activeExpedition == null && !current.isAutoExpedition) return
        _state.update { s ->
            val wasWaitingBed = s.suspendedActivityForRest?.startsWith("EXPEDITION:") == true
            s.copy(
                activeExpedition = null,
                isAutoExpedition = false,
                courtyardActivity = if (wasWaitingBed) CourtyardActivity.IDLE else s.courtyardActivity,
                suspendedActivityForRest = if (wasWaitingBed) null else s.suspendedActivityForRest
            )
        }
        emitToast("Đã thu binh ngừng Lịch Luyện.")
        triggerAutoSave()
    }

    fun setAutoExpedition(enabled: Boolean) {
        if (_state.value.isAutoExpedition == enabled) return
        _state.update { s ->
            val wasWaitingBed = !enabled && s.suspendedActivityForRest?.startsWith("EXPEDITION:") == true
            s.copy(
                isAutoExpedition = enabled,
                courtyardActivity = if (wasWaitingBed) CourtyardActivity.IDLE else s.courtyardActivity,
                suspendedActivityForRest = if (wasWaitingBed) null else s.suspendedActivityForRest
            )
        }
        emitToast(
            if (enabled) "Đã bật Tự Động Lặp Lịch Luyện 15s." else "Đã tắt Tự Động Lặp Lịch Luyện.",
            isPositive = enabled
        )
        triggerAutoSave()
    }

    fun setDarkMode(dark: Boolean) {
        if (_state.value.isDarkMode == dark) return
        _state.update { it.copy(isDarkMode = dark) }
        triggerAutoSave()
        emitToast(if (dark) "Đã chuyển sang giao diện Tối (Dạ Ngọc)." else "Đã chuyển sang giao diện Sáng (Thủy Mặc).")
    }

    fun setAutoSustainEnabled(enabled: Boolean) {
        if (_state.value.autoSustainEnabled == enabled) return
        _state.update { s ->
            val clearExpWait = !enabled && s.suspendedActivityForRest?.startsWith("EXPEDITION:") == true
            s.copy(
                autoSustainEnabled = enabled,
                courtyardActivity = if (clearExpWait) CourtyardActivity.IDLE else s.courtyardActivity,
                suspendedActivityForRest = if (enabled) s.suspendedActivityForRest else null,
                activeExpedition = if (clearExpWait) null else s.activeExpedition,
                isAutoExpedition = if (clearExpWait) false else s.isAutoExpedition
            )
        }
        triggerAutoSave()
        emitToast(
            if (enabled) "Đã bật Tự Động Ăn Uống & Nghỉ Ngơi." else "Đã tắt Tự Động Ăn Uống & Nghỉ Ngơi.",
            isPositive = enabled
        )
    }

    fun setAutoRepeatJob(enabled: Boolean) {
        if (_state.value.isAutoRepeatJob == enabled) return
        _state.update { s ->
            s.copy(
                isAutoRepeatJob = enabled,
                autoJobId = if (enabled) s.autoJobId else null,
                suspendedActivityForRest = if (!enabled && s.suspendedActivityForRest?.startsWith("JOB:") == true) null else s.suspendedActivityForRest
            )
        }
        triggerAutoSave()
        emitToast(
            if (enabled) "Đã bật Tự Lặp Nghề Làm Thuê." else "Đã tắt Tự Lặp Nghề Làm Thuê.",
            isPositive = enabled
        )
    }

    fun setAutoRepeatExam(enabled: Boolean) {
        if (_state.value.isAutoRepeatExam == enabled) return
        _state.update { s ->
            s.copy(
                isAutoRepeatExam = enabled,
                suspendedActivityForRest = if (!enabled && s.suspendedActivityForRest == "EXAM") null else s.suspendedActivityForRest
            )
        }
        triggerAutoSave()
        emitToast(
            if (enabled) "Đã bật Tự Động Khảo Hạch Võ Quán." else "Đã tắt Tự Động Khảo Hạch Võ Quán.",
            isPositive = enabled
        )
    }

    // ==================== GITHUB RELEASE AUTO-UPDATE ====================
    fun checkForAppUpdate() {
        val currentStatus = _updateUiState.value.status
        when (currentStatus) {
            is AppUpdateStatus.Checking -> return
            is AppUpdateStatus.Downloading,
            is AppUpdateStatus.ReadyToInstall -> {
                _updateUiState.update { it.copy(showUpdateDialog = true) }
                return
            }
            else -> Unit
        }

        _updateUiState.update {
            it.copy(
                status = AppUpdateStatus.Checking,
                installedStampDisplay = appUpdateManager.getInstalledStampDisplay()
            )
        }

        viewModelScope.launch {
            when (val result = appUpdateManager.checkLatestRelease()) {
                is UpdateCheckResult.UpToDate -> {
                    _updateUiState.update {
                        it.copy(
                            status = AppUpdateStatus.UpToDate(
                                checkedAtMillis = System.currentTimeMillis(),
                                releaseInfo = result.releaseInfo
                            ),
                            installedStampDisplay = appUpdateManager.getInstalledStampDisplay()
                        )
                    }
                    emitToast("Đang ở phiên bản mới nhất", isPositive = true)
                }

                is UpdateCheckResult.UpdateAvailable -> {
                    _updateUiState.update {
                        it.copy(
                            status = AppUpdateStatus.UpdateAvailable(result.releaseInfo),
                            showUpdateDialog = true,
                            installedStampDisplay = appUpdateManager.getInstalledStampDisplay()
                        )
                    }
                }

                is UpdateCheckResult.Error -> {
                    _updateUiState.update {
                        it.copy(status = AppUpdateStatus.Error(result.message))
                    }
                    emitToast(result.message, isPositive = false)
                }
            }
        }
    }

    fun downloadAndInstallUpdate() {
        val releaseInfo = when (val st = _updateUiState.value.status) {
            is AppUpdateStatus.UpdateAvailable -> st.releaseInfo
            is AppUpdateStatus.ReadyToInstall -> st.releaseInfo
            is AppUpdateStatus.Error -> st.releaseInfo ?: return
            is AppUpdateStatus.Downloading -> return
            else -> return
        }

        _updateUiState.update {
            it.copy(
                status = AppUpdateStatus.Downloading(
                    releaseInfo = releaseInfo,
                    downloadedBytes = 0L,
                    totalBytes = releaseInfo.apkSizeBytes,
                    progress = 0f
                ),
                showUpdateDialog = true
            )
        }

        viewModelScope.launch {
            val downloadResult = appUpdateManager.downloadApk(releaseInfo) { downloaded, total, progress ->
                _updateUiState.update {
                    it.copy(
                        status = AppUpdateStatus.Downloading(
                            releaseInfo = releaseInfo,
                            downloadedBytes = downloaded,
                            totalBytes = total,
                            progress = progress
                        )
                    )
                }
            }

            downloadResult.fold(
                onSuccess = { apkFile ->
                    if (appUpdateManager.canRequestPackageInstalls()) {
                        val launchRes = appUpdateManager.launchApkInstaller(apkFile, releaseInfo)
                        launchRes.fold(
                            onSuccess = {
                                _updateUiState.update {
                                    it.copy(
                                        status = AppUpdateStatus.ReadyToInstall(
                                            releaseInfo = releaseInfo,
                                            apkFile = apkFile,
                                            needsUnknownSourcePermission = false
                                        )
                                    )
                                }
                            },
                            onFailure = { err ->
                                val msg = err.localizedMessage ?: "Không thể mở trình cài đặt APK."
                                _updateUiState.update {
                                    it.copy(status = AppUpdateStatus.Error(msg, releaseInfo))
                                }
                                emitToast(msg, isPositive = false)
                            }
                        )
                    } else {
                        _updateUiState.update {
                            it.copy(
                                status = AppUpdateStatus.ReadyToInstall(
                                    releaseInfo = releaseInfo,
                                    apkFile = apkFile,
                                    needsUnknownSourcePermission = true
                                )
                            )
                        }
                    }
                },
                onFailure = { err ->
                    val msg = err.localizedMessage ?: "Tải xuống bản cập nhật thất bại."
                    _updateUiState.update {
                        it.copy(status = AppUpdateStatus.Error(msg, releaseInfo))
                    }
                    emitToast(msg, isPositive = false)
                }
            )
        }
    }

    fun buildManageUnknownSourcesIntent() = appUpdateManager.buildManageUnknownAppSourcesIntent()

    fun retryInstallDownloadedApk() {
        val ready = _updateUiState.value.status as? AppUpdateStatus.ReadyToInstall ?: return
        if (!appUpdateManager.canRequestPackageInstalls()) {
            _updateUiState.update {
                it.copy(status = ready.copy(needsUnknownSourcePermission = true))
            }
            emitToast("Vui lòng cho phép cài đặt ứng dụng không xác định để tiếp tục.", isPositive = false)
            return
        }
        val res = appUpdateManager.launchApkInstaller(ready.apkFile, ready.releaseInfo)
        res.fold(
            onSuccess = {
                _updateUiState.update {
                    it.copy(status = ready.copy(needsUnknownSourcePermission = false))
                }
            },
            onFailure = { err ->
                val msg = err.localizedMessage ?: "Không thể mở trình cài đặt APK."
                _updateUiState.update {
                    it.copy(status = AppUpdateStatus.Error(msg, ready.releaseInfo))
                }
                emitToast(msg, isPositive = false)
            }
        )
    }

    fun openUpdateDialog() {
        _updateUiState.update { it.copy(showUpdateDialog = true) }
    }

    fun dismissUpdateDialog() {
        _updateUiState.update { it.copy(showUpdateDialog = false) }
    }

    // ==================== CHARACTER NAME ====================
    fun openRenameDialog(show: Boolean) {
        _showRenameDialog.value = show
    }

    fun updateCharacterName(newName: String) {
        val cleaned = newName.trim().take(20)
        if (cleaned.isNotEmpty()) {
            _state.update { it.copy(characterName = cleaned) }
            emitToast("Đã đổi danh xưng thành $cleaned.")
        }
        _showRenameDialog.value = false
    }

    // ==================== COURTYARD ACTIVITIES, KITCHEN & BREAKTHROUGH ====================
    fun toggleBedRest() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa, hãy khởi đầu hành trình mới.", isPositive = false)
            return
        }
        val turningOff = current.courtyardActivity == CourtyardActivity.RESTING_ON_BED
        _state.update { s ->
            s.copy(
                courtyardActivity = if (turningOff) CourtyardActivity.IDLE else CourtyardActivity.RESTING_ON_BED,
                isCultivating = false,
                cycleElapsedSec = 0.0,
                suspendedActivityForRest = null,
                activeExpedition = if (!turningOff && s.suspendedActivityForRest?.startsWith("EXPEDITION:") != true) null else if (turningOff && s.suspendedActivityForRest?.startsWith("EXPEDITION:") == true) null else s.activeExpedition,
                isAutoExpedition = if (!turningOff || s.suspendedActivityForRest?.startsWith("EXPEDITION:") == true) false else s.isAutoExpedition
            )
        }
        if (turningOff) {
            emitToast("Đã rời Giường Nghỉ Ngơi.")
        } else {
            val mult = GameFormulas.bedRestHpMultiplier(current.estateLevel)
            emitToast("Đang nghỉ trên Giường (Hồi Sinh Lực/Thể Lực x${GameFormulas.formatDecimal(mult, 2)}).", isPositive = true)
        }
        triggerAutoSave()
    }

    fun toggleMeditationMat() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa, hãy khởi đầu hành trình mới.", isPositive = false)
            return
        }
        if (!current.hasJoinedSect) {
            emitToast("Chưa nhập môn Võ Quán! Rèn Ngũ Đại Căn Cốt 10/10 rồi đến Võ Quán nộp ${GameFormulas.formatCurrencyCompact(GameCatalog.SECT_ENTRY_FEE_COPPER)}.", isPositive = false)
            return
        }
        val turningOff = current.courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT
        if (turningOff) {
            _state.update { s ->
                s.copy(
                    courtyardActivity = CourtyardActivity.IDLE,
                    isCultivating = false,
                    cycleElapsedSec = 0.0,
                    suspendedActivityForRest = null
                )
            }
            emitToast("Đã ngừng Hành Công trên Bồ Đoàn.")
            triggerAutoSave()
            return
        }
        val maxSupported = GameFormulas.maxSupportedRealmForMartial(current)
        if (current.majorRealm.order > maxSupported.order) {
            emitToast("Công pháp hiện có tối đa ${maxSupported.displayName}! Hãy lĩnh ngộ bí tịch hoặc tiến hóa Bản Mệnh cao hơn.", isPositive = false)
            return
        }
        val stats = GameFormulas.computeStats(current)
        val isPhamTranQiCompression = current.majorRealm == MajorRealm.PHAM_TRAN && current.hasCompletedKhaiMach
        if (isPhamTranQiCompression && current.cultivationProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
            emitToast("Khí Huyết đã đạt cực hạn 999/999! Hãy Đột Phá sang Minh Kình.", isPositive = false)
            return
        }
        if (isPhamTranQiCompression && current.hp < GameCatalog.QI_BLOOD_CYCLE_HP_COST) {
            emitToast("Cần ${GameCatalog.QI_BLOOD_CYCLE_HP_COST.toInt()} Sinh Mệnh để nén Khí Huyết! Hãy nghỉ trên Giường hoặc dùng Bếp Lửa.", isPositive = false)
            return
        }
        if (current.stamina < stats.cycleStaminaCost) {
            emitToast("Cần ${GameFormulas.formatDecimal(stats.cycleStaminaCost, 0)} Thể Lực! Hãy dùng Bếp Lửa hoặc Giường Nghỉ.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                courtyardActivity = CourtyardActivity.MEDITATING_ON_MAT,
                isCultivating = true,
                cycleElapsedSec = 0.0,
                suspendedActivityForRest = null,
                activeExpedition = null,
                isAutoExpedition = false
            )
        }
        val hint = when {
            current.majorRealm == MajorRealm.PHAM_TRAN && !current.hasCompletedKhaiMach ->
                "Đang tọa thiền Bồ Đoàn: treo Bát Đoạn Cẩm lên Đài hướng tới ${GameFormulas.formatXpValue(GameFormulas.KHAI_MACH_STARTER_XP_REQ)} EXP Thuần Thục!"
            isPhamTranQiCompression ->
                "Bắt đầu nén Khí Huyết (-99 Máu → +${GameFormulas.formatDecimal(stats.cycleYieldEstimate, 1)} Khí Huyết / ${GameFormulas.formatDecimal(stats.chuThienDurationSec, 1)}s)."
            else ->
                "Bắt đầu Hành Công trên Bồ Đoàn (${GameFormulas.formatDecimal(stats.chuThienDurationSec, 1)}s/Chu Thiên)."
        }
        emitToast(hint, isPositive = true)
        triggerAutoSave()
    }

    fun startCultivating() = toggleMeditationMat()

    fun buyCookingIngredient(ingredientId: String, qty: Int = 1) {
        val def = GameCatalog.cookingIngredientById(ingredientId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val safeQty = qty.coerceAtLeast(1)
        val cost = def.priceCopper * safeQty
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để mua ${safeQty}x ${def.name}.", isPositive = false)
            return
        }
        _state.update { s ->
            val nextIng = s.rawIngredients.toMutableMap()
            nextIng[ingredientId] = (nextIng[ingredientId] ?: 0) + safeQty
            s.copy(totalCopper = s.totalCopper - cost, rawIngredients = nextIng)
        }
        emitToast("Đã mua ${safeQty}x ${def.name}.")
    }

    private fun availableIngredientCount(state: GameState, ingId: String): Int =
        (state.rawIngredients[ingId] ?: 0) +
            (state.crops[ingId] ?: 0) +
            (state.consumables[ingId] ?: 0)

    fun cookRecipe(recipeId: String) {
        val recipe = GameCatalog.cookingRecipeById(recipeId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.majorRealm.order < recipe.minRealm.order) {
            emitToast("${recipe.name} yêu cầu cảnh giới ${recipe.minRealm.displayName}.", isPositive = false)
            return
        }
        if (current.estateLevel < recipe.minEstateLevel) {
            emitToast("${recipe.name} yêu cầu Tiểu Viện Cấp ${recipe.minEstateLevel}.", isPositive = false)
            return
        }
        val missing = recipe.ingredients.entries.firstOrNull { (ingId, reqQty) ->
            availableIngredientCount(current, ingId) < reqQty
        }
        if (missing != null) {
            val ingName = GameCatalog.cookingIngredientDisplayName(missing.key)
            emitToast("Thiếu nguyên liệu: cần ${missing.value}x $ingName.", isPositive = false)
            return
        }

        var essenceGained = 0
        var qiGained = 0
        var directCultGain = 0.0
        _state.update { s ->
            val stats = GameFormulas.computeStats(s)
            val nextRaw = s.rawIngredients.toMutableMap()
            val nextCrops = s.crops.toMutableMap()
            val nextConsumables = s.consumables.toMutableMap()

            recipe.ingredients.forEach { (ingId, reqQty) ->
                var remToTake = reqQty
                val rawOwned = nextRaw[ingId] ?: 0
                if (rawOwned > 0 && remToTake > 0) {
                    val take = min(rawOwned, remToTake)
                    if (rawOwned - take <= 0) nextRaw.remove(ingId) else nextRaw[ingId] = rawOwned - take
                    remToTake -= take
                }
                val cropOwned = nextCrops[ingId] ?: 0
                if (cropOwned > 0 && remToTake > 0) {
                    val take = min(cropOwned, remToTake)
                    if (cropOwned - take <= 0) nextCrops.remove(ingId) else nextCrops[ingId] = cropOwned - take
                    remToTake -= take
                }
                val consOwned = nextConsumables[ingId] ?: 0
                if (consOwned > 0 && remToTake > 0) {
                    val take = min(consOwned, remToTake)
                    if (consOwned - take <= 0) nextConsumables.remove(ingId) else nextConsumables[ingId] = consOwned - take
                    remToTake -= take
                }
            }

            val nextHp = min(stats.maxHp, s.hp + recipe.hpRestore)
            val nextStam = min(stats.maxStamina, s.stamina + recipe.staminaRestore)
            val nextSat = min(stats.maxSatiety, s.satiety + recipe.satietyRestore)

            var nextCult = s.cultivationProgress
            var nextEssence = s.nutritionEssence
            var nextPeak = s.compressedQiBloodPeak
            if (s.majorRealm == MajorRealm.PHAM_TRAN && s.isQiBloodUnlocked && recipe.nutritionEssenceGain > 0.0) {
                val conv = GameFormulas.applyNutritionEssence(
                    currentQiBlood = nextCult,
                    currentEssence = nextEssence,
                    addedEssence = recipe.nutritionEssenceGain,
                    currentCompressedPeak = nextPeak
                )
                nextCult = conv.nextQiBlood
                nextEssence = conv.remainingEssence
                nextPeak = conv.nextCompressedPeak
                qiGained = conv.gainedQiBlood
                essenceGained = recipe.nutritionEssenceGain.toInt()
            }

            val mappedCultGain = recipe.cultivationGainByResource[s.activeResourceType] ?: 0.0
            if (mappedCultGain > 0.0 && s.isQiBloodUnlocked) {
                directCultGain = mappedCultGain
                if (s.activeResourceType == RealmResourceType.QI_BLOOD) {
                    val before = nextCult
                    nextCult = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, nextCult + mappedCultGain)
                    qiGained += (nextCult - before).toInt()
                    nextPeak = max(nextPeak, nextCult)
                } else {
                    nextCult += mappedCultGain
                }
            }

            val nextCookBuffPct: Double
            val nextCookBuffRem: Double
            if (recipe.cultivationSpeedBuffPct > 0.0 && recipe.cultivationSpeedBuffDurationSec > 0.0) {
                val activeRem = if (s.cookingSpeedBuffRemainingSec > 0.0) s.cookingSpeedBuffRemainingSec else 0.0
                val activePct = if (activeRem > 0.0) s.cookingSpeedBuffPct else 0.0
                nextCookBuffPct = max(activePct, recipe.cultivationSpeedBuffPct)
                nextCookBuffRem = min(GameCatalog.COOKING_SPEED_BUFF_MAX_SEC, activeRem + recipe.cultivationSpeedBuffDurationSec)
            } else {
                nextCookBuffPct = s.cookingSpeedBuffPct
                nextCookBuffRem = s.cookingSpeedBuffRemainingSec
            }

            s.copy(
                rawIngredients = nextRaw,
                crops = nextCrops,
                consumables = nextConsumables,
                hp = nextHp,
                stamina = nextStam,
                satiety = nextSat,
                starvingDays = if (nextSat > 0.0) 0 else s.starvingDays,
                starvingElapsedSec = if (nextSat > 0.0) 0.0 else s.starvingElapsedSec,
                cultivationProgress = nextCult,
                nutritionEssence = nextEssence,
                compressedQiBloodPeak = nextPeak,
                cookingSpeedBuffPct = nextCookBuffPct,
                cookingSpeedBuffRemainingSec = nextCookBuffRem
            )
        }
        val parts = mutableListOf<String>()
        if (recipe.satietyRestore > 0.0) parts += "+${recipe.satietyRestore.toInt()} Độ No"
        if (recipe.hpRestore > 0.0) parts += "+${recipe.hpRestore.toInt()} HP"
        if (recipe.staminaRestore > 0.0) parts += "+${recipe.staminaRestore.toInt()} TL"
        if (directCultGain > 0.0 && _state.value.activeResourceType != RealmResourceType.QI_BLOOD) {
            val resName = _state.value.activeResourceType.displayName
            parts += "+${GameFormulas.formatResourceAmount(_state.value.activeResourceType, directCultGain)} $resName"
            emitFloatingGain("+${GameFormulas.formatResourceAmount(_state.value.activeResourceType, directCultGain)} $resName", _state.value.activeResourceType)
        } else if (qiGained > 0) {
            parts += "+$qiGained Khí Huyết"
            emitFloatingGain("+$qiGained Khí Huyết", RealmResourceType.QI_BLOOD)
        } else if (essenceGained > 0) {
            parts += "+$essenceGained Tinh Chất"
        }
        if (recipe.cultivationSpeedBuffPct > 0.0) {
            parts += "+${recipe.cultivationSpeedBuffPct.toInt()}% Tốc Tu (${recipe.cultivationSpeedBuffDurationSec.toInt()}s)"
        }
        emitToast("Nấu ${recipe.name}: ${parts.joinToString(" • ")}!", isPositive = true)
        triggerAutoSave()
    }

    fun openBreakthroughDialog(show: Boolean) {
        _showBreakthroughDialog.value = show
    }

    fun confirmBreakthrough(targetThapTuyet: Boolean = false) {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa, không thể đột phá.", isPositive = false)
            return
        }
        val result = GameFormulas.executeBreakthrough(current, targetThapTuyet = targetThapTuyet)
        if (result == null) {
            val msg = if (targetThapTuyet) {
                "Chưa hội đủ 6 điều kiện Cửu Cực - Thập Tuyệt!"
            } else {
                "Chưa đủ điều kiện để đột phá."
            }
            emitToast(msg, isPositive = false)
            return
        }
        val (finalized, message) = result
        _state.update {
            finalized.copy(
                isCultivating = false,
                courtyardActivity = CourtyardActivity.IDLE,
                cycleElapsedSec = 0.0,
                suspendedActivityForRest = null,
                activeExpedition = null,
                isAutoExpedition = false
            )
        }
        _showBreakthroughDialog.value = false
        val isUltimateMilestone = targetThapTuyet || finalized.subRealm == SubRealm.TRONG_10
        emitMilestoneCelebration(
            badge = if (isUltimateMilestone) "ĐỘT PHÁ THẬP TUYỆT" else "ĐỘT PHÁ CẢNH GIỚI",
            title = finalized.fullRealmTitle,
            subtitle = message,
            isUltimate = isUltimateMilestone
        )
        triggerAutoSave()
    }

    private fun addAllStatsCapped(b: StatBlock, delta: Double, cap: Double): StatBlock = StatBlock(
        lucDao = min(cap, b.lucDao + delta),
        thanPhap = min(cap, b.thanPhap + delta),
        thePhach = min(cap, b.thePhach + delta),
        ngoTinh = min(cap, b.ngoTinh + delta),
        canCo = min(cap, b.canCo + delta)
    )

    // ==================== MARTIAL ARTS (TAB 1 - TÀNG KINH & ĐÀI TỰ ĐỘNG TREO) ====================
    fun mountManualOnPedestal(artId: String, replaceSlotIndex: Int? = null) {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }

        val manualName: String
        if (artId == GameCatalog.CORE_MARTIAL_ID) {
            if (!GameFormulas.isCoreBanMenhActive(current)) {
                emitToast("Cần nhập môn Võ Quán để thức tỉnh Cửu Tiêu Thập Tuyệt Quyết.", isPositive = false)
                return
            }
            if (GameFormulas.isMartialMastered(current.coreMartialMasteryXp)) {
                emitToast("Cửu Tiêu Thập Tuyệt Quyết đã đạt Cấp 10 Viên Mãn!", isPositive = true)
                return
            }
            manualName = GameCatalog.coreMartialDefForTier(current.coreMartialTier).name
        } else {
            val def = GameCatalog.martialArtById(artId) ?: return
            val owned = current.ownedMartialArts[artId] ?: return
            if (GameFormulas.isMartialMastered(owned.masteryXp)) {
                emitToast("${def.name} đã đạt Cấp 10 Viên Mãn, thuộc tính đã khắc cốt vĩnh viễn!", isPositive = true)
                return
            }
            manualName = def.name
        }

        val cleanHung = GameFormulas.normalizedHungManualIds(current)
        val maxSlots = GameFormulas.pedestalMaxSlotsFor(current.pedestalLevel)
        if (artId in cleanHung) {
            emitToast("$manualName đang treo trên Đài rồi.")
            return
        }

        val nextHung = when {
            replaceSlotIndex != null && replaceSlotIndex in cleanHung.indices ->
                cleanHung.toMutableList().apply { this[replaceSlotIndex] = artId }.toList()
            cleanHung.size < maxSlots -> cleanHung + artId
            else -> cleanHung.dropLast(1) + artId
        }

        _state.update { it.copy(pedestalHungManualIds = nextHung) }
        emitToast("Đã treo $manualName lên Đài (${nextHung.size}/$maxSlots ô).", isPositive = true)
        triggerAutoSave()
    }

    fun unmountManualFromPedestal(artId: String) {
        val current = _state.value
        val result = GameFormulas.unmountPedestalManual(current, artId)
        if (!result.wasMounted) return
        _state.update { result.nextState }
        val refundSuffix = if (result.refundedCopper > 0L) {
            " (+hoàn 50% quỹ dư: ${GameFormulas.formatCurrencyCompact(result.refundedCopper)})"
        } else ""
        emitToast("Đã tháo ${result.unmountedName} khỏi Đài Treo$refundSuffix.")
        triggerAutoSave()
    }

    fun depositPedestalFund(amountCopper: Long) {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (amountCopper <= 0L) return
        if (current.totalCopper < amountCopper) {
            emitToast("Không đủ ${GameFormulas.formatCurrencyCompact(amountCopper)} để nạp quỹ Đài.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - amountCopper,
                pedestalFundCopper = s.pedestalFundCopper + amountCopper
            )
        }
        emitToast("Đã nạp +${GameFormulas.formatCurrencyCompact(amountCopper)} vào quỹ Đài Treo.", isPositive = true)
        triggerAutoSave()
    }

    
fun withdrawPedestalFund(amountCopper: Long) {
    val current = _state.value

    if (current.isDeceased) {
        emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
        return
    }

    if (amountCopper <= 0L) return

    val wholeCopper = floor(current.pedestalFundCopper).toLong()

    if (wholeCopper < amountCopper) {
        emitToast(
            "Quỹ Đài không đủ ${GameFormulas.formatCurrencyCompact(amountCopper)} để rút.",
            isPositive = false
        )
        return
    }

    _state.update { s ->
        s.copy(
            totalCopper = s.totalCopper + amountCopper,
            pedestalFundCopper = (s.pedestalFundCopper - amountCopper)
                .coerceAtLeast(0.0)
        )
    }

    emitToast(
        "Đã rút ${GameFormulas.formatCurrencyCompact(amountCopper)} từ quỹ Đài Treo.",
        isPositive = true
    )

    triggerAutoSave()
}


    fun upgradePedestal() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val (ok, reason) = GameFormulas.pedestalUpgradeCheck(current)
        if (!ok) {
            emitToast(reason, isPositive = false)
            return
        }
        val nextLevel = current.pedestalLevel + 1
        val nextDef = GameCatalog.pedestalLevelDef(nextLevel)
        val prevSlots = GameFormulas.pedestalMaxSlotsFor(current.pedestalLevel)
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - nextDef.upgradeCostCopper,
                pedestalLevel = nextLevel
            )
        }
        val slotNote = if (nextDef.maxSlots > prevSlots) " • Mở khóa Ô treo thứ ${nextDef.maxSlots}!" else ""
        emitToast("Nâng cấp ${nextDef.name} (Cấp $nextLevel/${GameCatalog.MAX_PEDESTAL_LEVEL})$slotNote", isPositive = true)
        triggerAutoSave()
    }

    fun upgradeCoreMartialArt() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (!GameFormulas.isCoreBanMenhActive(current)) {
            emitToast("Cần nhập môn Võ Quán để thức tỉnh Cửu Tiêu Thập Tuyệt Quyết.", isPositive = false)
            return
        }
        val preview = GameFormulas.coreMartialUpgradePreview(current)
        if (preview.isMaxTier) {
            emitToast("Cửu Tiêu Thập Tuyệt Quyết đã tiến hóa tới Thập Tuyệt (Bậc 10/10) tối thượng!", isPositive = true)
            return
        }
        if (!preview.canUpgrade) {
            val firstUnmet = preview.conditions.firstOrNull { !it.met }
            emitToast(firstUnmet?.let { "Chưa đủ điều kiện: ${it.label}" } ?: "Chưa đủ điều kiện tiến hóa.", isPositive = false)
            return
        }
        val req = GameCatalog.coreMartialEvolutionReqFor(current.coreMartialTier) ?: return
        val nextRarity = ItemRarity.fromTier(req.toTier)
        _state.update { s ->
            val nextCons = s.consumables.toMutableMap().apply {
                val left = (this[req.requiredItemId] ?: 0) - req.requiredItemCount
                if (left > 0) this[req.requiredItemId] = left else remove(req.requiredItemId)
            }
            s.copy(
                totalCopper = s.totalCopper - req.copperCost,
                consumables = nextCons,
                coreMartialTier = req.toTier
            )
        }
        if (req.toTier >= GameCatalog.MAX_CORE_MARTIAL_TIER) {
            emitMilestoneCelebration(
                badge = "THỨC TỈNH THẬP TUYỆT",
                title = "Cửu Tiêu Thập Tuyệt Quyết",
                subtitle = "Tiến hóa tới ${nextRarity.displayName} (Bậc ${req.toTier}/${GameCatalog.MAX_CORE_MARTIAL_TIER}) tối thượng!",
                isUltimate = true
            )
        } else {
            emitToast("Cửu Tiêu Thập Tuyệt Quyết tiến hóa lên ${nextRarity.displayName} (Bậc ${req.toTier}/${GameCatalog.MAX_CORE_MARTIAL_TIER})!", isPositive = true)
        }
        triggerAutoSave()
    }

    // ==================== KHAI MẠCH & TIỂU VIỆN 10 CẤP ====================
    fun buyKhaiMachItem(itemId: String) {
        val item = GameCatalog.khaiMachItemById(itemId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (itemId in current.ownedKhaiMachItemIds) {
            emitToast("Đã có ${item.name} trong hành trang Khai Mạch.")
            return
        }
        if (current.totalCopper < item.priceCopper) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(item.priceCopper)} để mua ${item.name}.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - item.priceCopper,
                ownedKhaiMachItemIds = s.ownedKhaiMachItemIds + itemId
            )
        }
        emitToast("Đã thu thập ${item.name} (${_state.value.ownedKhaiMachItemIds.size}/${GameCatalog.khaiMachItems.size})!", isPositive = true)
        triggerAutoSave()
    }

    fun completeKhaiMach() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.hasCompletedKhaiMach) {
            emitToast("Bạn đã đả thông Kinh Mạch trước đó.")
            return
        }
        if (!current.hasJoinedSect) {
            emitToast("Cần nhập môn Thanh Vân Võ Quán (${GameFormulas.formatCurrencyCompact(GameCatalog.SECT_ENTRY_FEE_COPPER)}) trước khi Khai Mạch.", isPositive = false)
            return
        }
        if (!GameFormulas.isStarterManualKhaiMachReady(current)) {
            emitToast("Cần luyện Bát Đoạn Cẩm đạt ${GameFormulas.formatXpValue(GameFormulas.KHAI_MACH_STARTER_XP_REQ)} EXP Thuần Thục trước khi kích hoạt Khai Mạch.", isPositive = false)
            return
        }
        if (!current.hasFullKhaiMachSet) {
            emitToast(
                "Cần thu thập đủ ${GameCatalog.khaiMachItems.size} vật phẩm Khai Mạch (${current.ownedKhaiMachItemIds.size}/${GameCatalog.khaiMachItems.size}).",
                isPositive = false
            )
            return
        }
        if (!GameFormulas.canActivateKhaiMach(current)) {
            emitToast("Chưa đủ điều kiện Khai Mạch.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                hasCompletedKhaiMach = true,
                ownedKhaiMachItemIds = emptySet()
            )
        }
        emitToast("Khai Mạch thành công! Tiêu hao Bộ Vật Phẩm Khai Mạch và mở khóa Khí Huyết!", isPositive = true)
        triggerAutoSave()
    }

    fun upgradeEstate() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val (canUpgrade, reason) = GameFormulas.estateUpgradeCheck(current)
        if (!canUpgrade) {
            emitToast(reason, isPositive = current.estateLevel >= GameCatalog.MAX_ESTATE_LEVEL)
            return
        }
        val cost = GameCatalog.estateUpgradeCost(current.estateLevel)
        val nextLevel = current.estateLevel + 1
        val nextDef = GameCatalog.estateLevelDef(nextLevel)
        _state.update { s ->
            val nextStats = GameFormulas.computeStats(s.copy(estateLevel = nextLevel))
            s.copy(
                totalCopper = s.totalCopper - cost,
                estateLevel = nextLevel,
                maxHp = nextStats.maxHp,
                maxStamina = nextStats.maxStamina
            )
        }
        emitToast("Nâng cấp Tiểu Viện Cấp $nextLevel: ${nextDef.name}!", isPositive = true)
        triggerAutoSave()
    }

    // ==================== EQUIPMENT (TAB 2 - CĂN CỐT) ====================
    fun equipOrUnequipItem(equipmentId: String) {
        val def = GameCatalog.equipmentById(equipmentId) ?: return
        val current = _state.value
        if (equipmentId !in current.ownedEquipmentIds) return
        val currentlyEquipped = current.equippedBySlot[def.slot]
        if (currentlyEquipped == equipmentId) {
            _state.update { it.copy(equippedBySlot = it.equippedBySlot - def.slot) }
            emitToast("Đã tháo ${def.name}.")
        } else {
            _state.update { it.copy(equippedBySlot = it.equippedBySlot + (def.slot to equipmentId)) }
            emitToast("Đã trang bị ${def.name}.")
        }
    }

    fun enhanceEquipment(equipmentId: String) {
        val def = GameCatalog.equipmentById(equipmentId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val preview = GameFormulas.enhanceEquipmentPreview(current, equipmentId)
        if (!preview.canEnhance) {
            emitToast(preview.reason, isPositive = false)
            return
        }
        val mat = preview.requiredMaterialDef ?: return
        _state.update { s ->
            val nextMats = s.equipmentMaterials.toMutableMap().apply {
                val rem = (this[mat.id] ?: 0) - preview.requiredMaterialCount
                if (rem <= 0) remove(mat.id) else this[mat.id] = rem
            }
            val nextEnhance = s.equipmentEnhanceLevels + (equipmentId to preview.nextEnhance)
            val tempState = s.copy(
                totalCopper = s.totalCopper - preview.copperCost,
                equipmentMaterials = nextMats,
                equipmentEnhanceLevels = nextEnhance
            )
            val stats = GameFormulas.computeStats(tempState)
            tempState.copy(
                maxHp = stats.maxHp,
                hp = min(stats.maxHp, tempState.hp),
                maxStamina = stats.maxStamina,
                stamina = min(stats.maxStamina, tempState.stamina)
            )
        }
        emitToast("Cường hóa ${def.name} lên +${preview.nextEnhance}!", isPositive = true)
        triggerAutoSave()
    }

    fun fuseEquipment(equipmentId: String) {
        val def = GameCatalog.equipmentById(equipmentId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val preview = GameFormulas.fuseEquipmentPreview(current, equipmentId)
        if (!preview.canFuse) {
            emitToast(preview.reason, isPositive = false)
            return
        }
        val blankDef = preview.requiredBlankDef ?: return
        val mineralDef = preview.requiredMineralDef ?: return
        _state.update { s ->
            val nextMats = s.equipmentMaterials.toMutableMap().apply {
                val remBlank = (this[blankDef.id] ?: 0) - preview.requiredBlankCount
                if (remBlank <= 0) remove(blankDef.id) else this[blankDef.id] = remBlank
                val remMineral = (this[mineralDef.id] ?: 0) - preview.requiredMineralCount
                if (remMineral <= 0) remove(mineralDef.id) else this[mineralDef.id] = remMineral
            }
            val nextTiers = s.equipmentTiers + (equipmentId to preview.nextTier)
            val tempState = s.copy(
                totalCopper = s.totalCopper - preview.copperCost,
                equipmentMaterials = nextMats,
                equipmentTiers = nextTiers
            )
            val stats = GameFormulas.computeStats(tempState)
            tempState.copy(
                maxHp = stats.maxHp,
                hp = min(stats.maxHp, tempState.hp),
                maxStamina = stats.maxStamina,
                stamina = min(stats.maxStamina, tempState.stamina)
            )
        }
        val nextRarity = ItemRarity.fromTier(preview.nextTier)
        emitToast("Dung hợp ${def.name} đạt ${nextRarity.displayName} (${preview.nextTier} Phẩm)!", isPositive = true)
        triggerAutoSave()
    }

    fun dismantleEquipment(equipmentId: String) {
        val def = GameCatalog.equipmentById(equipmentId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val preview = GameFormulas.dismantleEquipmentPreview(current, equipmentId)
        if (!preview.canDismantle) {
            emitToast(preview.reason, isPositive = false)
            return
        }
        _state.update { s ->
            val nextMats = s.equipmentMaterials.toMutableMap()
            preview.refundedMaterials.forEach { (matId, qty) ->
                nextMats[matId] = (nextMats[matId] ?: 0) + qty
            }
            val tempState = s.copy(
                equipmentMaterials = nextMats,
                equipmentEnhanceLevels = s.equipmentEnhanceLevels - equipmentId,
                equipmentTiers = s.equipmentTiers - equipmentId
            )
            val stats = GameFormulas.computeStats(tempState)
            tempState.copy(
                maxHp = stats.maxHp,
                hp = min(stats.maxHp, tempState.hp),
                maxStamina = stats.maxStamina,
                stamina = min(stats.maxStamina, tempState.stamina)
            )
        }
        val refundedSummary = preview.refundedMaterials.entries.joinToString(", ") { (matId, qty) ->
            val matName = GameCatalog.equipmentMaterialById(matId)?.name ?: matId
            "+${qty}x $matName"
        }
        emitToast("Phân giải ${def.name}: hoàn $refundedSummary!", isPositive = true)
        triggerAutoSave()
    }

    fun sellEquipment(equipmentId: String) {
        val def = GameCatalog.equipmentById(equipmentId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (equipmentId !in current.ownedEquipmentIds) return
        if (def.isDefaultEvolving) {
            emitToast("Không thể bán trang bị bản mệnh mặc định!", isPositive = false)
            return
        }
        val earnedCopper = def.sellPriceCopper
        val dismantlePreview = GameFormulas.dismantleEquipmentPreview(current, equipmentId)
        _state.update { s ->
            val nextMats = s.equipmentMaterials.toMutableMap()
            dismantlePreview.refundedMaterials.forEach { (matId, qty) ->
                nextMats[matId] = (nextMats[matId] ?: 0) + qty
            }
            val tempState = s.copy(
                totalCopper = s.totalCopper + earnedCopper,
                ownedEquipmentIds = s.ownedEquipmentIds - equipmentId,
                equippedBySlot = s.equippedBySlot.filterValues { it != equipmentId },
                equipmentEnhanceLevels = s.equipmentEnhanceLevels - equipmentId,
                equipmentTiers = s.equipmentTiers - equipmentId,
                equipmentMaterials = nextMats
            )
            val stats = GameFormulas.computeStats(tempState)
            tempState.copy(
                maxHp = stats.maxHp,
                hp = min(stats.maxHp, tempState.hp),
                maxStamina = stats.maxStamina,
                stamina = min(stats.maxStamina, tempState.stamina)
            )
        }
        val extraMats = if (dismantlePreview.refundedMaterials.isNotEmpty()) {
            " & hoàn ${dismantlePreview.refundedMaterials.values.sum()} NL cường hóa"
        } else ""
        emitToast("Đã bán ${def.name}: +${GameFormulas.formatCurrencyCompact(earnedCopper)}$extraMats.", isPositive = true)
        triggerAutoSave()
    }

    // ==================== CONSUMABLES ====================
    fun useConsumable(consumableId: String) = useConsumableBatch(consumableId, 1)

    fun useConsumableBatch(consumableId: String, requestedQty: Int) {
        if (GameCatalog.fertilizerById(consumableId) != null) {
            emitToast("Phân bón dùng trực tiếp cho từng ô đất tại Linh Điền!", isPositive = false)
            return
        }
        val def = GameCatalog.consumableById(consumableId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val count = current.consumables[consumableId] ?: 0
        if (count <= 0 || requestedQty <= 0) return

        val currentStats = GameFormulas.computeStats(current)
        if (def.isPreciousMeat) {
            if (!current.isQiBloodUnlocked &&
                current.hp >= currentStats.maxHp - 0.1 &&
                current.stamina >= currentStats.maxStamina - 0.1 &&
                current.satiety >= currentStats.maxSatiety - 0.1
            ) {
                emitToast("Sinh Mệnh, Thể Lực và Độ No đã đầy!", isPositive = false)
                return
            }
        } else if (def.targetResource != null) {
            if (!current.isQiBloodUnlocked && def.targetResource == RealmResourceType.QI_BLOOD) {
                emitToast("Chưa mở khóa Khí Huyết! Hãy nhập môn Võ Quán trước.", isPositive = false)
                return
            }
            if (current.activeResourceType != def.targetResource) {
                emitToast(
                    "${def.name} chỉ dùng khi đang tích lũy ${def.targetResource.displayName}.",
                    isPositive = false
                )
                return
            }
            if (def.targetResource == RealmResourceType.QI_BLOOD &&
                current.cultivationProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
            ) {
                emitToast("Khí Huyết đã đạt cực hạn 999!", isPositive = false)
                return
            }
        }

        val cap = GameFormulas.statCapFor(current.majorRealm, current.subRealm)
        val statGainPerUnit = GameFormulas.effectiveConsumableStatTemperGain(def, cap)
        if (statGainPerUnit > 0.0) {
            val b = current.baseStats
            if (b.lucDao >= cap && b.thanPhap >= cap && b.thePhach >= cap &&
                b.ngoTinh >= cap && b.canCo >= cap
            ) {
                emitToast("5 chỉ số căn cốt đã chạm trần ${GameFormulas.formatStatValue(cap)} của cảnh giới ${current.fullRealmTitle}!", isPositive = false)
                return
            }
        }

        val hungIds = GameFormulas.normalizedHungManualIds(current)
        val canBoostCore = GameFormulas.isCoreBanMenhActive(current) &&
            !GameFormulas.isMartialMastered(current.coreMartialMasteryXp)
        if (def.masteryXpBoost > 0 && hungIds.isEmpty() && !canBoostCore) {
            emitToast("Hãy treo ít nhất 1 bí tịch lên Đài Tự Động Treo trước khi dùng trà ngộ đạo.", isPositive = false)
            return
        }

        var maxUseful = count
        if (statGainPerUnit > 0.0) {
            val b = current.baseStats
            val maxMissing = listOf(
                cap - b.lucDao,
                cap - b.thanPhap,
                cap - b.thePhach,
                cap - b.ngoTinh,
                cap - b.canCo
            ).maxOf { it.coerceAtLeast(0.0) }
            maxUseful = min(maxUseful, ceil(maxMissing / statGainPerUnit).toInt().coerceAtLeast(1))
        }
        if (def.targetResource == RealmResourceType.QI_BLOOD && def.resourceGain > 0.0) {
            val room = (GameCatalog.PHAM_TRAN_MAX_QI_BLOOD - current.cultivationProgress).coerceAtLeast(0.0)
            maxUseful = min(maxUseful, ceil(room / def.resourceGain).toInt().coerceAtLeast(1))
        }
        if (def.masteryXpBoost > 0.0) {
            val maxHungMissing = hungIds.filterNot { it == GameCatalog.CORE_MARTIAL_ID }
                .mapNotNull { id -> current.ownedMartialArts[id]?.masteryXp }
                .maxOfOrNull { (GameFormulas.MASTERY_MAX_XP - it).coerceAtLeast(0.0) } ?: 0.0
            val coreMissing = if (canBoostCore) {
                (GameFormulas.MASTERY_MAX_XP - current.coreMartialMasteryXp).coerceAtLeast(0.0)
            } else 0.0
            val topMissing = max(maxHungMissing, coreMissing)
            if (topMissing > 0.0) {
                maxUseful = min(maxUseful, ceil(topMissing / def.masteryXpBoost).toInt().coerceAtLeast(1))
            }
        }

        val useQty = minOf(count, requestedQty, maxUseful).coerceAtLeast(1)

        _state.update { s ->
            val stats = GameFormulas.computeStats(s)
            val sCap = GameFormulas.statCapFor(s.majorRealm, s.subRealm)
            val gainPerUnit = GameFormulas.effectiveConsumableStatTemperGain(def, sCap)
            val nextConsumables = s.consumables.toMutableMap().apply {
                val rem = (this[consumableId] ?: 0) - useQty
                if (rem <= 0) remove(consumableId) else this[consumableId] = rem
            }
            var cult = s.cultivationProgress
            if (def.isPreciousMeat && s.isQiBloodUnlocked && def.resourceGain > 0.0) {
                val totalGain = def.resourceGain * useQty
                cult = when (s.activeResourceType) {
                    RealmResourceType.QI_BLOOD -> min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cult + totalGain)
                    RealmResourceType.INTERNAL_FORCE -> cult + totalGain * 0.30
                    RealmResourceType.TRANSFORM_FORCE -> cult + totalGain * 0.25
                    RealmResourceType.TRUE_QI -> cult + totalGain * 0.20
                    RealmResourceType.LOCKED -> cult
                }
            } else {
                val totalGain = def.resourceGain * useQty
                cult = when (def.targetResource) {
                    RealmResourceType.QI_BLOOD -> min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cult + totalGain)
                    RealmResourceType.INTERNAL_FORCE,
                    RealmResourceType.TRANSFORM_FORCE,
                    RealmResourceType.TRUE_QI -> cult + totalGain
                    else -> cult
                }
            }
            val nextBase = if (gainPerUnit > 0.0) {
                addAllStatsCapped(s.baseStats, gainPerUnit * useQty, sCap)
            } else s.baseStats

            val activeHung = GameFormulas.normalizedHungManualIds(s)
            val xpTotal = def.masteryXpBoost * useQty
            val nextMartial = if (xpTotal > 0.0) {
                val map = s.ownedMartialArts.toMutableMap()
                activeHung.filterNot { it == GameCatalog.CORE_MARTIAL_ID }.forEach { id ->
                    map[id]?.let { owned ->
                        map[id] = owned.copy(masteryXp = min(GameFormulas.MASTERY_MAX_XP, owned.masteryXp + xpTotal))
                    }
                }
                map
            } else s.ownedMartialArts

            val nextCoreXp = if (xpTotal > 0.0 && GameFormulas.isCoreBanMenhActive(s)) {
                min(GameFormulas.MASTERY_MAX_XP, s.coreMartialMasteryXp + xpTotal)
            } else s.coreMartialMasteryXp

            val satietyGain = if (def.satietyRestore > 0.0) def.satietyRestore * useQty
            else if (def.isPreciousMeat) 45.0 * useQty else 0.0
            val nextSatiety = min(stats.maxSatiety, s.satiety + satietyGain)
            val nextPeak = if (s.majorRealm == MajorRealm.PHAM_TRAN) {
                max(s.compressedQiBloodPeak, cult)
            } else s.compressedQiBloodPeak

            val tempState = s.copy(
                consumables = nextConsumables,
                hp = min(stats.maxHp, s.hp + def.hpRestore * useQty),
                stamina = min(stats.maxStamina, s.stamina + def.staminaRestore * useQty),
                satiety = nextSatiety,
                starvingDays = if (nextSatiety > 0.0) 0 else s.starvingDays,
                starvingElapsedSec = if (nextSatiety > 0.0) 0.0 else s.starvingElapsedSec,
                cultivationProgress = cult,
                compressedQiBloodPeak = nextPeak,
                baseStats = nextBase,
                ownedMartialArts = nextMartial,
                coreMartialMasteryXp = nextCoreXp
            )
            tempState.copy(pedestalHungManualIds = GameFormulas.normalizedHungManualIds(tempState))
        }
        val qtyPrefix = if (useQty > 1) "${useQty}x " else ""
        emitToast("Đã dùng $qtyPrefix${def.name}!")
        triggerAutoSave()
    }

    fun useBoNguyenTaiTao(itemId: String, requestedQty: Int = 1) {
        val current = _state.value
        val result = GameFormulas.applyBoNguyenTaiTao(current, itemId, requestedQty)
        if (result == null) {
            emitToast("Không thể Bổ Nguyên Tái Tạo lúc này (cần từ Minh Kình & chưa đạt mốc 999).", isPositive = false)
            return
        }
        if (result.usedQty <= 0) {
            _state.update { result.nextState }
            emitToast("Khí Huyết Phàm Trần đã đạt cực hạn 999/999!", isPositive = true)
            return
        }
        _state.update { result.nextState }
        val itemName = GameCatalog.consumableById(itemId)?.name
            ?: GameCatalog.seedByCropId(itemId)?.cropName
            ?: itemId
        emitToast(
            "Bổ Nguyên (${result.usedQty}x $itemName): +${GameFormulas.formatDecimal(result.gainedQiPoints, 0)} Khí Huyết nền (${result.newPeak.toInt()}/999)!",
            isPositive = true
        )
        triggerAutoSave()
    }

    // ==================== FARM (TAB 4 - LINH ĐIỀN 9 Ô & CỬU ĐIỀN QUY NHẤT) ====================
    fun unlockPlot(index: Int) {
        val current = _state.value
        if (current.isFarmUnifiedSpiritEye) {
            emitToast("9 ô Linh Điền đã hợp nhất thành Đại Linh Nhãn Duy Nhất.", isPositive = false)
            return
        }
        val cost = GameCatalog.plotUnlockCosts.getOrNull(index) ?: return
        val plot = current.plots.getOrNull(index) ?: return
        if (plot.unlocked) return
        val plotLabel = "Ô ${index + 1}"
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để khai hoang $plotLabel.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - cost,
                plots = s.plots.map { if (it.index == index) it.copy(unlocked = true) else it }
            )
        }
        emitToast("Đã khai hoang $plotLabel!")
    }

    fun upgradeSoil(index: Int) {
        val current = _state.value
        if (current.isFarmUnifiedSpiritEye && index != 0) return
        val plot = current.plots.getOrNull(index) ?: return
        if (!plot.unlocked || plot.soilLevel >= GameCatalog.MAX_SOIL_LEVEL) return
        val cost = GameCatalog.soilUpgradeCost(plot.soilLevel)
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để nâng cấp đất.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - cost,
                plots = s.plots.map { if (it.index == index) it.copy(soilLevel = it.soilLevel + 1) else it }
            )
        }
        val label = if (current.isFarmUnifiedSpiritEye && index == 0) "Đại Linh Nhãn" else "Ô ${index + 1}"
        emitToast("$label đã đạt Đất cấp ${plot.soilLevel + 1}!")
    }

    fun unifyNinePlots() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.isFarmUnifiedSpiritEye) {
            emitToast("Linh Điền đã hợp nhất thành Đại Linh Nhãn Duy Nhất.")
            return
        }
        if (!GameFormulas.canUnifyNinePlots(current)) {
            val allSoilTen = current.plots.take(GameCatalog.TOTAL_FARM_PLOTS).all {
                it.unlocked && it.soilLevel >= GameCatalog.MAX_SOIL_LEVEL
            }
            val msg = if (!allSoilTen) {
                "Cần khai hoang đủ 9 ô và nâng toàn bộ lên Đất Cấp 10!"
            } else {
                "Cần đạt Tiên Thiên Thập Trọng Đỉnh Phong để Cửu Điền Quy Nhất!"
            }
            emitToast(msg, isPositive = false)
            return
        }
        _state.update { s ->
            val refundedSeeds = s.seeds.toMutableMap()
            s.plots.filter { it.index > 0 }.forEach { plot ->
                val seedId = plot.plantedSeedId
                if (seedId != null) {
                    refundedSeeds[seedId] = (refundedSeeds[seedId] ?: 0) + 1
                }
            }
            val unifiedPlots = s.plots.map { plot ->
                if (plot.index == 0) {
                    plot.copy(
                        unlocked = true,
                        soilLevel = GameCatalog.MAX_SOIL_LEVEL,
                        isSpiritEye = true
                    )
                } else {
                    plot.copy(
                        plantedSeedId = null,
                        elapsedSeconds = 0.0,
                        isSpiritEye = false,
                        waterRemainingSec = 0.0,
                        fertilizerId = null,
                        fertilizerRemainingSec = 0.0
                    )
                }
            }
            s.copy(
                isFarmUnifiedSpiritEye = true,
                seeds = refundedSeeds,
                plots = unifiedPlots
            )
        }
        emitToast("Cửu Điền Quy Nhất thành công! Hợp nhất thành Đại Linh Nhãn (x3.0 tốc độ • x9 sản lượng)!", isPositive = true)
        triggerAutoSave()
    }

    fun plantSeed(plotIndex: Int, seedId: String) {
        val seed = GameCatalog.seedById(seedId) ?: return
        val current = _state.value
        if (current.isFarmUnifiedSpiritEye && plotIndex != 0) {
            emitToast("Linh Điền đã quy nhất — hãy trồng tại Đại Linh Nhãn.", isPositive = false)
            return
        }
        if (seed.isImmortalHerb && !current.isFarmUnifiedSpiritEye) {
            emitToast("${seed.name} cần hoàn tất Cửu Điền Quy Nhất (Đại Linh Nhãn) mới có thể trồng!", isPositive = false)
            return
        }
        val plot = current.plots.getOrNull(plotIndex) ?: return
        if (!plot.unlocked || plot.plantedSeedId != null) return
        if (plot.soilLevel < seed.requiredSoilLevel) {
            emitToast("${seed.name} cần Đất cấp ${seed.requiredSoilLevel} trở lên.", isPositive = false)
            return
        }
        val ownedQty = current.seeds[seedId] ?: 0
        if (ownedQty <= 0) {
            emitToast("Hết ${seed.name}. Hãy mua thêm tại Thương Thị.", isPositive = false)
            return
        }
        _state.update { s ->
            val nextSeeds = s.seeds.toMutableMap().apply {
                val rem = (this[seedId] ?: 0) - 1
                if (rem <= 0) remove(seedId) else this[seedId] = rem
            }
            s.copy(
                seeds = nextSeeds,
                plots = s.plots.map {
                    if (it.index == plotIndex) it.copy(plantedSeedId = seedId, elapsedSeconds = 0.0) else it
                }
            )
        }
        val label = if (current.isFarmUnifiedSpiritEye && plotIndex == 0) "Đại Linh Nhãn" else "Ô ${plotIndex + 1}"
        emitToast("Đã gieo ${seed.name} vào $label.")
    }

    fun waterPlot(plotIndex: Int) {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.isFarmUnifiedSpiritEye && plotIndex != 0) return
        val plot = current.plots.getOrNull(plotIndex) ?: return
        if (!plot.unlocked) {
            emitToast("Ô đất chưa khai hoang.", isPositive = false)
            return
        }
        if (current.stamina < GameCatalog.WATER_STAMINA_COST) {
            emitToast("Cần ${GameCatalog.WATER_STAMINA_COST.toInt()} Thể Lực để tưới nước.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                stamina = (s.stamina - GameCatalog.WATER_STAMINA_COST).coerceAtLeast(0.0),
                plots = s.plots.map {
                    if (it.index == plotIndex) it.copy(waterRemainingSec = GameCatalog.WATER_DURATION_SEC) else it
                }
            )
        }
        val label = if (current.isFarmUnifiedSpiritEye || plot.isSpiritEye) "Đại Linh Nhãn" else "Ô ${plotIndex + 1}"
        emitToast("Đã tưới nước $label (+${GameCatalog.WATER_GROW_SPEED_BONUS_PCT.toInt()}% tốc độ trong 2p)!")
        triggerAutoSave()
    }

    fun waterAllPlots() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val targets = current.plots.filter {
            it.unlocked &&
                (!current.isFarmUnifiedSpiritEye || it.index == 0) &&
                it.waterRemainingSec < GameCatalog.WATER_DURATION_SEC * 0.5
        }
        if (targets.isEmpty()) {
            emitToast("Tất cả ô đất đang hoạt động đều đủ ẩm!", isPositive = true)
            return
        }
        var availStamina = current.stamina
        var wateredCount = 0
        val targetIndices = mutableSetOf<Int>()
        for (p in targets) {
            if (availStamina < GameCatalog.WATER_STAMINA_COST) break
            availStamina -= GameCatalog.WATER_STAMINA_COST
            targetIndices += p.index
            wateredCount++
        }
        if (wateredCount == 0) {
            emitToast("Không đủ ${GameCatalog.WATER_STAMINA_COST.toInt()} Thể Lực để tưới nước!", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                stamina = availStamina.coerceAtLeast(0.0),
                plots = s.plots.map {
                    if (it.index in targetIndices) it.copy(waterRemainingSec = GameCatalog.WATER_DURATION_SEC) else it
                }
            )
        }
        val msg = if (current.isFarmUnifiedSpiritEye) "Đã tưới nước cho Đại Linh Nhãn!" else "Đã tưới nước cho $wateredCount ô Linh Điền!"
        emitToast(msg, isPositive = true)
        triggerAutoSave()
    }

    fun fertilizePlot(plotIndex: Int, fertId: String) {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.isFarmUnifiedSpiritEye && plotIndex != 0) return
        val plot = current.plots.getOrNull(plotIndex) ?: return
        if (!plot.unlocked) return
        val fert = GameCatalog.fertilizerById(fertId) ?: return
        if (current.majorRealm.order < fert.minRealm.order) {
            emitToast("Cần cảnh giới ${fert.minRealm.displayName} để dùng ${fert.name}.", isPositive = false)
            return
        }
        val owned = current.consumables[fertId] ?: 0
        if (owned <= 0) {
            emitToast("Đã hết ${fert.name}. Hãy mua thêm tại Thương Thị.", isPositive = false)
            return
        }
        _state.update { s ->
            val nextConsumables = s.consumables.toMutableMap().apply {
                val rem = (this[fertId] ?: 0) - 1
                if (rem <= 0) remove(fertId) else this[fertId] = rem
            }
            s.copy(
                consumables = nextConsumables,
                plots = s.plots.map {
                    if (it.index == plotIndex) {
                        it.copy(fertilizerId = fertId, fertilizerRemainingSec = fert.durationSec)
                    } else it
                }
            )
        }
        val label = if (current.isFarmUnifiedSpiritEye || plot.isSpiritEye) "Đại Linh Nhãn" else "Ô ${plotIndex + 1}"
        emitToast("Bón ${fert.name} cho $label (+${fert.speedBonusPct.toInt()}% tốc độ, +${fert.yieldBonus} sản lượng)!", isPositive = true)
        triggerAutoSave()
    }

    fun buyFertilizer(fertId: String, qty: Int = 1) {
        val fert = GameCatalog.fertilizerById(fertId) ?: return
        val current = _state.value
        if (current.majorRealm.order < fert.minRealm.order) {
            emitToast("Cần cảnh giới ${fert.minRealm.displayName} để mua ${fert.name}.", isPositive = false)
            return
        }
        val cost = fert.priceCopper * qty
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val map = s.consumables.toMutableMap()
            map[fertId] = (map[fertId] ?: 0) + qty
            s.copy(totalCopper = s.totalCopper - cost, consumables = map)
        }
        emitToast("Đã mua ${qty}x ${fert.name} vào Kho Điền Viên!", isPositive = true)
        triggerAutoSave()
    }

    fun harvestPlot(plotIndex: Int) {
        val current = _state.value
        if (current.isFarmUnifiedSpiritEye && plotIndex != 0) return
        val plot = current.plots.getOrNull(plotIndex) ?: return
        val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) } ?: return
        if (plot.elapsedSeconds < seed.growSeconds) return

        val qty = GameFormulas.calculateFarmHarvestQty(seed, plot, current.isFarmUnifiedSpiritEye)

        _state.update { s ->
            val nextCrops = s.crops.toMutableMap().apply {
                this[seed.cropId] = (this[seed.cropId] ?: 0) + qty
            }
            s.copy(
                crops = nextCrops,
                plots = s.plots.map {
                    if (it.index == plotIndex) it.copy(plantedSeedId = null, elapsedSeconds = 0.0) else it
                }
            )
        }
        val spiritSuffix = if (current.isFarmUnifiedSpiritEye || plot.isSpiritEye) {
            " (Đại Linh Nhãn x${GameCatalog.UNIFIED_SPIRIT_EYE_YIELD_MULTIPLIER})"
        } else ""
        emitToast("Thu hoạch +$qty ${seed.cropName}$spiritSuffix vào Kho Điền Viên!")
    }

    fun quickPlantAll() {
        val current = _state.value
        val emptyUnlocked = current.plots.filter {
            it.unlocked && it.plantedSeedId == null && (!current.isFarmUnifiedSpiritEye || it.index == 0)
        }
        if (emptyUnlocked.isEmpty()) {
            emitToast("Không có ô đất trống nào để gieo hạt.", isPositive = false)
            return
        }
        val remainingSeeds = current.seeds.toMutableMap()
        val seedsDesc = GameCatalog.seeds.sortedByDescending { it.requiredSoilLevel }
        var plantedCount = 0
        val updatedPlots = current.plots.map { plot ->
            if (!plot.unlocked || plot.plantedSeedId != null || (current.isFarmUnifiedSpiritEye && plot.index != 0)) {
                return@map plot
            }
            val bestSeed = seedsDesc.firstOrNull { seed ->
                (!seed.isImmortalHerb || current.isFarmUnifiedSpiritEye) &&
                    plot.soilLevel >= seed.requiredSoilLevel &&
                    (remainingSeeds[seed.id] ?: 0) > 0
            } ?: return@map plot
            val rem = (remainingSeeds[bestSeed.id] ?: 0) - 1
            if (rem <= 0) remainingSeeds.remove(bestSeed.id) else remainingSeeds[bestSeed.id] = rem
            plantedCount++
            plot.copy(plantedSeedId = bestSeed.id, elapsedSeconds = 0.0)
        }
        if (plantedCount == 0) {
            emitToast("Không có hạt giống phù hợp cấp đất hiện tại. Ghé Thương Thị mua thêm.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(seeds = remainingSeeds, plots = updatedPlots)
        }
        emitToast("Đã gieo nhanh $plantedCount ô linh điền!")
    }

    fun harvestAllReady() {
        val current = _state.value
        var harvestedPlots = 0
        var totalItems = 0
        val addedCrops = mutableMapOf<String, Int>()
        val updatedPlots = current.plots.map { plot ->
            val isActive = !current.isFarmUnifiedSpiritEye || plot.index == 0
            val seed = if (isActive) plot.plantedSeedId?.let { GameCatalog.seedById(it) } else null
            if (seed != null && plot.elapsedSeconds >= seed.growSeconds) {
                val qty = GameFormulas.calculateFarmHarvestQty(seed, plot, current.isFarmUnifiedSpiritEye)
                addedCrops[seed.cropId] = (addedCrops[seed.cropId] ?: 0) + qty
                harvestedPlots++
                totalItems += qty
                plot.copy(plantedSeedId = null, elapsedSeconds = 0.0)
            } else plot
        }
        if (harvestedPlots == 0) {
            emitToast("Chưa có linh thảo nào chín để thu hoạch.", isPositive = false)
            return
        }
        _state.update { s ->
            val nextCrops = s.crops.toMutableMap()
            addedCrops.forEach { (id, q) -> nextCrops[id] = (nextCrops[id] ?: 0) + q }
            s.copy(crops = nextCrops, plots = updatedPlots)
        }
        emitToast("Đã thu hoạch $harvestedPlots ô (+$totalItems linh dược)!")
    }

    fun consumeHerbCrop(cropId: String) {
        val seed = GameCatalog.seedByCropId(cropId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val qty = current.crops[cropId] ?: 0
        if (qty <= 0) return

        val hasVitals = seed.restoreFullVitals || seed.hpRestore > 0.0 || seed.staminaRestore > 0.0
        val hasStatBoost = seed.statBoost.lucDao > 0.0 || seed.statBoost.thanPhap > 0.0 ||
            seed.statBoost.thePhach > 0.0 || seed.statBoost.ngoTinh > 0.0 || seed.statBoost.canCo > 0.0
        val qiUnlocked = current.isQiBloodUnlocked

        if (!qiUnlocked && !hasVitals && !hasStatBoost) {
            emitToast("Chưa nhập môn Võ Quán nên chưa thể hấp thu Khí Huyết từ dược liệu.", isPositive = false)
            return
        }

        val satGain = GameFormulas.effectiveSeedSatietyRestore(seed)
        _state.update { s ->
            val cap = GameFormulas.statCapFor(s.majorRealm, s.subRealm)
            val nextBase = if (hasStatBoost) {
                StatBlock(
                    lucDao = min(cap, s.baseStats.lucDao + seed.statBoost.lucDao),
                    thanPhap = min(cap, s.baseStats.thanPhap + seed.statBoost.thanPhap),
                    thePhach = min(cap, s.baseStats.thePhach + seed.statBoost.thePhach),
                    ngoTinh = min(cap, s.baseStats.ngoTinh + seed.statBoost.ngoTinh),
                    canCo = min(cap, s.baseStats.canCo + seed.statBoost.canCo)
                )
            } else s.baseStats

            val tempState = s.copy(baseStats = nextBase)
            val stats = GameFormulas.computeStats(tempState)
            val nextCrops = s.crops.toMutableMap().apply {
                val rem = (this[cropId] ?: 0) - 1
                if (rem <= 0) remove(cropId) else this[cropId] = rem
            }

            val nextCult = when (s.activeResourceType) {
                RealmResourceType.QI_BLOOD -> min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, s.cultivationProgress + seed.qiBloodEatGain)
                RealmResourceType.INTERNAL_FORCE -> s.cultivationProgress + seed.qiBloodEatGain * 0.12
                RealmResourceType.TRANSFORM_FORCE -> s.cultivationProgress + seed.qiBloodEatGain * 0.06
                RealmResourceType.TRUE_QI -> s.cultivationProgress + seed.qiBloodEatGain * 0.04
                RealmResourceType.LOCKED -> s.cultivationProgress
            }

            val nextHp = if (seed.restoreFullVitals) stats.maxHp else min(stats.maxHp, s.hp + seed.hpRestore)
            val nextStam = if (seed.restoreFullVitals) stats.maxStamina else min(stats.maxStamina, s.stamina + seed.staminaRestore)
            val nextSatiety = if (seed.restoreFullVitals) stats.maxSatiety else min(stats.maxSatiety, s.satiety + satGain)
            val nextPeak = if (s.majorRealm == MajorRealm.PHAM_TRAN) {
                kotlin.math.max(s.compressedQiBloodPeak, nextCult)
            } else s.compressedQiBloodPeak

            tempState.copy(
                crops = nextCrops,
                cultivationProgress = nextCult,
                compressedQiBloodPeak = nextPeak,
                hp = nextHp,
                maxHp = stats.maxHp,
                stamina = nextStam,
                maxStamina = stats.maxStamina,
                satiety = nextSatiety,
                maxSatiety = stats.maxSatiety,
                starvingDays = if (nextSatiety > 0.0) 0 else s.starvingDays,
                starvingElapsedSec = if (nextSatiety > 0.0) 0.0 else s.starvingElapsedSec
            )
        }

        val effects = mutableListOf<String>()
        if (seed.restoreFullVitals) {
            effects += "hồi đầy Sinh Mệnh/Thể Lực/Độ No"
        } else {
            if (seed.hpRestore > 0.0) effects += "+${seed.hpRestore.toInt()} Sinh Mệnh"
            if (seed.staminaRestore > 0.0) effects += "+${seed.staminaRestore.toInt()} Thể Lực"
            if (satGain > 0.0) effects += "+${satGain.toInt()} Độ No"
        }
        if (seed.qiBloodEatGain > 0.0 && qiUnlocked) {
            effects += when (current.activeResourceType) {
                RealmResourceType.QI_BLOOD -> "+${GameFormulas.formatDecimal(seed.qiBloodEatGain, 0)} Khí Huyết"
                RealmResourceType.INTERNAL_FORCE -> "+${GameFormulas.formatDecimal(seed.qiBloodEatGain * 0.12, 1)} Nội Kình"
                RealmResourceType.TRANSFORM_FORCE -> "+${GameFormulas.formatDecimal(seed.qiBloodEatGain * 0.06, 1)} Hóa Kình"
                RealmResourceType.TRUE_QI -> "+${GameFormulas.formatDecimal(seed.qiBloodEatGain * 0.04, 1)} Chân Khí"
                RealmResourceType.LOCKED -> ""
            }
        }
        if (hasStatBoost) effects += "tăng căn cốt"
        emitToast("Dùng 1 ${seed.cropName}: ${effects.filter { it.isNotBlank() }.joinToString(", ")}!")
    }

    fun startVillageJob(jobId: String) {
        val def = GameCatalog.jobById(jobId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.activeJob != null) {
            emitToast("Đang làm nghề khác, hãy chờ hoàn tất!", isPositive = false)
            return
        }
        if (current.stamina < def.staminaCost) {
            emitToast("Không đủ ${GameFormulas.formatDecimal(def.staminaCost, 0)} Thể Lực! Ghé Tửu Quán để bồi bổ.", isPositive = false)
            return
        }
        _state.update {
            it.copy(
                stamina = (it.stamina - def.staminaCost).coerceAtLeast(0.0),
                satiety = (it.satiety - def.satietyCost).coerceAtLeast(0.0),
                activeJob = ActiveJob(jobId = jobId, elapsedSeconds = 0.0),
                autoJobId = if (it.isAutoRepeatJob) jobId else it.autoJobId,
                suspendedActivityForRest = null
            )
        }
    }

    fun toggleAutoVillageJob(jobId: String) {
        val def = GameCatalog.jobById(jobId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val turningOff = current.autoJobId == jobId
        if (turningOff) {
            _state.update {
                it.copy(
                    autoJobId = null,
                    suspendedActivityForRest = if (it.suspendedActivityForRest == "JOB:$jobId") null else it.suspendedActivityForRest
                )
            }
            emitToast("Đã tắt tự động làm ${def.name}.")
            return
        }
        var startedImmediately = false
        _state.update { s ->
            if (s.activeJob == null && s.stamina >= def.staminaCost) {
                startedImmediately = true
                s.copy(
                    stamina = (s.stamina - def.staminaCost).coerceAtLeast(0.0),
                    satiety = (s.satiety - def.satietyCost).coerceAtLeast(0.0),
                    activeJob = ActiveJob(jobId = jobId, elapsedSeconds = 0.0),
                    autoJobId = jobId,
                    suspendedActivityForRest = null
                )
            } else {
                s.copy(
                    autoJobId = jobId,
                    suspendedActivityForRest = null
                )
            }
        }
        val msg = when {
            startedImmediately -> "Đã bật tự động làm ${def.name}."
            current.activeJob != null -> "Đã bật tự động ${def.name} (chờ xong việc hiện tại)."
            else -> "Đã bật tự động ${def.name} (chờ đủ Thể Lực)."
        }
        emitToast(msg, isPositive = true)
    }

    fun evolveVillageProfession(jobId: String) {
        val def = GameCatalog.jobById(jobId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val prog = current.professions[jobId] ?: ProfessionProgress()
        if (!GameFormulas.canEvolveProfession(prog, current.majorRealm)) {
            emitToast("Cần đạt Cấp 10 nghề và đột phá Đại Cảnh Giới mới để tiến hóa!", isPositive = false)
            return
        }
        var evolvedTier = prog.tier
        _state.update { s ->
            val (nextProfs, _) = GameFormulas.evolveEligibleProfessions(
                mapOf(jobId to (s.professions[jobId] ?: ProfessionProgress())),
                s.majorRealm
            )
            val updated = nextProfs[jobId] ?: prog
            evolvedTier = updated.tier
            s.copy(professions = s.professions + (jobId to updated))
        }
        emitToast("${def.name} đã tiến hóa lên Bậc $evolvedTier/${GameCatalog.PROFESSION_MAX_TIER}!", isPositive = true)
        triggerAutoSave()
    }

    // ==================== TOWN (TAB 5 - PHƯỜNG THỊ) ====================
    fun joinMartialHall() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.hasJoinedSect) return
        if (!GameFormulas.hasAllBaseStatsStage1Max(current)) {
            emitToast("Cần rèn đủ Ngũ Đại Căn Cốt 10/10 ở Thôn trước khi nhập môn Võ Quán!", isPositive = false)
            return
        }
        val fee = GameCatalog.SECT_ENTRY_FEE_COPPER
        if (current.totalCopper < fee) {
            emitToast("Cần đủ ${GameFormulas.formatCurrencyCompact(fee)} để nộp lễ nhập môn Võ Quán.", isPositive = false)
            return
        }
        val starterId = "vk_bat_doan_cam"
        _state.update { s ->
            val owned = s.ownedMartialArts.toMutableMap()
            if (!owned.containsKey(starterId)) {
                owned[starterId] = OwnedMartialArt(starterId, 0.0)
            }
            val cleanHung = GameFormulas.normalizedHungManualIds(s)
            val maxSlots = GameFormulas.pedestalMaxSlotsFor(s.pedestalLevel)
            val starterOwned = owned[starterId]
            val nextHung = if (
                starterOwned != null &&
                !GameFormulas.isMartialMastered(starterOwned.masteryXp) &&
                starterId !in cleanHung &&
                cleanHung.size < maxSlots
            ) {
                cleanHung + starterId
            } else cleanHung
            val nextConsumables = s.consumables.toMutableMap().apply {
                this["pill_khi_huyet_so"] = (this["pill_khi_huyet_so"] ?: 0) + 3
            }

            s.copy(
                totalCopper = s.totalCopper - fee,
                hasJoinedSect = true,
                sectRank = 1,
                sectContribution = 0.0,
                sectGraduatedToEstate = false,
                tuitionMonthsPaid = s.tuitionMonthsPaid + 1,
                tuitionCooldownSec = GameCatalog.SECT_MONTH_COOLDOWN_SEC,
                tuitionDebtMonths = 0,
                consumables = nextConsumables,
                ownedMartialArts = owned,
                pedestalHungManualIds = nextHung
            )
        }
        val khNote = if (_state.value.hasCompletedKhaiMach) "" else " • Thu thập Bộ Vật Phẩm Khai Mạch để mở Khí Huyết!"
        emitMilestoneCelebration(
            badge = "THỨC TỈNH TUYỆT HỌC",
            title = "Cửu Tiêu Thập Tuyệt Quyết",
            subtitle = "Nhập môn Thanh Vân Võ Quán • Bát Đoạn Cẩm & +3 Khí Huyết Đan$khNote",
            isUltimate = true
        )
        triggerAutoSave()
    }

    fun practiceMartialHall() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (!current.hasJoinedSect) {
            emitToast("Cần nhập môn Võ Quán trước.", isPositive = false)
            return
        }
        if (current.sectRank >= GameCatalog.MAX_SECT_RANK) {
            emitToast("Bạn đã đạt Quán Chủ! Thanh Vân Võ Quán đang sinh lời tại Sản Nghiệp.", isPositive = true)
            return
        }
        if (current.isDoingSectExam) {
            emitToast("Đang trong quá trình Khảo Hạch Võ Quán, vui lòng chờ hoàn tất!", isPositive = false)
            return
        }
        val copperCost = GameCatalog.SECT_PRACTICE_COST_COPPER
        if (current.totalCopper < copperCost) {
            emitToast("Không đủ ${GameFormulas.formatCurrencyCompact(copperCost)} để khảo hạch Võ Quán!", isPositive = false)
            return
        }
        val staminaCost = GameCatalog.SECT_PRACTICE_STAMINA_COST
        if (current.stamina < staminaCost) {
            emitToast("Cần ${staminaCost.toInt()} Thể Lực để khảo hạch Võ Quán.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - copperCost,
                stamina = (s.stamina - staminaCost).coerceAtLeast(0.0),
                sectExamElapsedSec = 0.0
            )
        }
        emitToast(
            "Bắt đầu Khảo Hạch Võ Quán (${GameCatalog.SECT_EXAM_DURATION_SEC.toInt()}s) • -${GameFormulas.formatCurrencyCompact(copperCost)} • -${staminaCost.toInt()} TL.",
            isPositive = true
        )
        triggerAutoSave()
    }

    fun payMonthlyTuition() {
        val current = _state.value
        if (!current.hasJoinedSect) {
            emitToast("Cần nhập môn Võ Quán trước.", isPositive = false)
            return
        }
        val rankDef = GameCatalog.sectRankDef(current.sectRank)
        if (current.sectRank >= 7 || rankDef.monthlyTuitionCopper <= 0L) {
            emitToast("${rankDef.title} được miễn học phí và nhận bổng lộc mỗi tháng!", isPositive = true)
            return
        }
        if (current.tuitionDebtMonths <= 0) {
            emitToast("Học phí ${GameFormulas.formatCurrencyCompact(rankDef.monthlyTuitionCopper)}/tháng sẽ tự động khấu trừ khi hết kỳ.", isPositive = true)
            return
        }
        val fee = rankDef.monthlyTuitionCopper
        if (current.totalCopper < fee) {
            emitToast("Thiếu tiền trả nợ học phí (cần ${GameFormulas.formatCurrencyCompact(fee)}).", isPositive = false)
            return
        }
        _state.update { s ->
            val nextConsumables = s.consumables.toMutableMap().apply {
                rankDef.rewardConsumableIds.forEach { (id, qty) ->
                    this[id] = (this[id] ?: 0) + qty
                }
            }
            s.copy(
                totalCopper = s.totalCopper - fee,
                tuitionMonthsPaid = s.tuitionMonthsPaid + 1,
                tuitionDebtMonths = (s.tuitionDebtMonths - 1).coerceAtLeast(0),
                consumables = nextConsumables
            )
        }
        emitToast("Đã đóng ${GameFormulas.formatCurrencyCompact(fee)} trả 1 kỳ nợ học phí • Nhận phúc lợi ${rankDef.title}!", isPositive = true)
        triggerAutoSave()
    }

    fun buyMartialArt(artId: String) {
        val def = GameCatalog.martialArtById(artId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.ownedMartialArts.containsKey(artId)) {
            emitToast("Bạn đã sở hữu ${def.name}.", isPositive = false)
            return
        }
        val (floorUnlocked, floorReason) = GameFormulas.canUnlockLibraryFloor(current, def.libraryFloor)
        if (!floorUnlocked) {
            emitToast(floorReason, isPositive = false)
            return
        }
        if (current.majorRealm.order < def.minRealm.order) {
            emitToast("Cần cảnh giới ${def.minRealm.displayName} để lĩnh hội ${def.name}.", isPositive = false)
            return
        }
        val reqSub = def.requiredSubRealm
        if (reqSub != null && current.majorRealm == def.minRealm && current.subRealm.order < reqSub.order) {
            emitToast("Cần đạt ${def.minRealm.displayName} ${reqSub.displayName} để thỉnh ${def.name}.", isPositive = false)
            return
        }
        if (current.totalCopper < def.priceCopper) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(def.priceCopper)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val owned = s.ownedMartialArts + (artId to OwnedMartialArt(artId, 0.0))
            val cleanHung = GameFormulas.normalizedHungManualIds(s)
            val maxSlots = GameFormulas.pedestalMaxSlotsFor(s.pedestalLevel)
            val nextHung = if (artId !in cleanHung && cleanHung.size < maxSlots) {
                cleanHung + artId
            } else cleanHung
            s.copy(
                totalCopper = s.totalCopper - def.priceCopper,
                ownedMartialArts = owned,
                pedestalHungManualIds = nextHung
            )
        }
        emitToast("Đã thỉnh ${def.name}! Xem tại tab Tàng Kinh.")
    }

    fun buyConsumable(consumableId: String, qty: Int = 1) {
        val def = GameCatalog.consumableById(consumableId) ?: return
        val cost = def.priceCopper * qty
        if (_state.value.totalCopper < cost) {
            emitToast("Không đủ tiền (${GameFormulas.formatCurrencyCompact(cost)}).", isPositive = false)
            return
        }
        _state.update { s ->
            val map = s.consumables.toMutableMap()
            map[consumableId] = (map[consumableId] ?: 0) + qty
            s.copy(totalCopper = s.totalCopper - cost, consumables = map)
        }
        emitToast("Đã mua ${qty}x ${def.name}.")
    }

    fun buyEquipment(equipmentId: String) {
        val def = GameCatalog.equipmentById(equipmentId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (equipmentId in current.ownedEquipmentIds) {
            emitToast("Bạn đã sở hữu ${def.name}.")
            return
        }
        if (current.majorRealm.order < def.minRealm.order) {
            emitToast("Cần cảnh giới ${def.minRealm.displayName} để sử dụng ${def.name}.", isPositive = false)
            return
        }
        if (current.totalCopper < def.priceCopper) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(def.priceCopper)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val autoEquip = if (!s.equippedBySlot.containsKey(def.slot)) {
                s.equippedBySlot + (def.slot to equipmentId)
            } else s.equippedBySlot
            s.copy(
                totalCopper = s.totalCopper - def.priceCopper,
                ownedEquipmentIds = s.ownedEquipmentIds + equipmentId,
                equippedBySlot = autoEquip
            )
        }
        emitToast("Đã mua ${def.name}!")
    }

    fun buyEquipmentMaterial(materialId: String, qty: Int = 1) {
        val mat = GameCatalog.equipmentMaterialById(materialId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.majorRealm.order < mat.minRealm.order) {
            emitToast("Cần cảnh giới ${mat.minRealm.displayName} để mua ${mat.name}.", isPositive = false)
            return
        }
        val safeQty = qty.coerceAtLeast(1)
        val cost = mat.priceCopper * safeQty
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val nextMats = s.equipmentMaterials.toMutableMap()
            nextMats[materialId] = (nextMats[materialId] ?: 0) + safeQty
            s.copy(totalCopper = s.totalCopper - cost, equipmentMaterials = nextMats)
        }
        emitToast("Đã mua ${safeQty}x ${mat.name} vào Túi Luyện Khí!", isPositive = true)
        triggerAutoSave()
    }

    fun buyFood(foodId: String, qty: Int = 1) {
        val def = GameCatalog.foodById(foodId) ?: return
        val current = _state.value
        if (current.majorRealm.order < def.minRealm.order) {
            emitToast("Món ${def.name} yêu cầu cảnh giới ${def.minRealm.displayName}.", isPositive = false)
            return
        }
        val cost = def.priceCopper * qty
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val map = s.foods.toMutableMap()
            map[foodId] = (map[foodId] ?: 0) + qty
            s.copy(totalCopper = s.totalCopper - cost, foods = map)
        }
        emitToast("Đã mua ${qty}x ${def.name} vào Hành Trang.")
    }

    fun useFood(foodId: String) {
        val def = GameCatalog.foodById(foodId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val count = current.foods[foodId] ?: 0
        if (count <= 0) return

        val stats = GameFormulas.computeStats(current)
        val satGain = GameFormulas.effectiveFoodSatietyRestore(def)
        val vitalsFull = current.hp >= stats.maxHp - 0.1 &&
            current.stamina >= stats.maxStamina - 0.1 &&
            current.satiety >= stats.maxSatiety - 0.1
        val canGainCultivation = def.qiBloodGain > 0.0 && current.isQiBloodUnlocked &&
            !(current.majorRealm == MajorRealm.PHAM_TRAN && current.cultivationProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD)
        if (vitalsFull && !canGainCultivation) {
            emitToast("Sinh Mệnh, Thể Lực và Độ No đã đầy!", isPositive = false)
            return
        }
        _state.update { s ->
            val nextFoods = s.foods.toMutableMap().apply {
                val rem = (this[foodId] ?: 0) - 1
                if (rem <= 0) remove(foodId) else this[foodId] = rem
            }
            val nextCult = when (s.activeResourceType) {
                RealmResourceType.QI_BLOOD -> min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, s.cultivationProgress + def.qiBloodGain)
                RealmResourceType.INTERNAL_FORCE -> s.cultivationProgress + def.qiBloodGain * 0.10
                RealmResourceType.TRANSFORM_FORCE -> s.cultivationProgress + def.qiBloodGain * 0.06
                RealmResourceType.TRUE_QI -> s.cultivationProgress + def.qiBloodGain * 0.04
                RealmResourceType.LOCKED -> s.cultivationProgress
            }

            val nextSatiety = min(stats.maxSatiety, s.satiety + satGain)
            val nextPeak = if (s.majorRealm == MajorRealm.PHAM_TRAN) {
                kotlin.math.max(s.compressedQiBloodPeak, nextCult)
            } else s.compressedQiBloodPeak

            s.copy(
                foods = nextFoods,
                hp = min(stats.maxHp, s.hp + def.hpRestore),
                stamina = min(stats.maxStamina, s.stamina + def.staminaRestore),
                satiety = nextSatiety,
                starvingDays = if (nextSatiety > 0.0) 0 else s.starvingDays,
                starvingElapsedSec = if (nextSatiety > 0.0) 0.0 else s.starvingElapsedSec,
                cultivationProgress = nextCult,
                compressedQiBloodPeak = nextPeak
            )
        }
        val extraNote = if (def.qiBloodGain > 0.0 && current.isQiBloodUnlocked) {
            when (current.activeResourceType) {
                RealmResourceType.QI_BLOOD -> ", +${GameFormulas.formatCompactInt(def.qiBloodGain)} Khí Huyết"
                RealmResourceType.INTERNAL_FORCE -> ", +${GameFormulas.formatResourceAmount(RealmResourceType.INTERNAL_FORCE, def.qiBloodGain * 0.10)} Nội Kình"
                RealmResourceType.TRANSFORM_FORCE -> ", +${GameFormulas.formatResourceAmount(RealmResourceType.TRANSFORM_FORCE, def.qiBloodGain * 0.06)} Hóa Kình"
                RealmResourceType.TRUE_QI -> ", +${GameFormulas.formatResourceAmount(RealmResourceType.TRUE_QI, def.qiBloodGain * 0.04)} Chân Khí"
                RealmResourceType.LOCKED -> ""
            }
        } else ""
        emitToast("Thưởng thức ${def.name}: +${GameFormulas.formatCompactInt(def.hpRestore)} Sinh Mệnh, +${satGain.toInt()} Độ No$extraNote.")
    }

    fun buyOrUpgradeBusiness(businessId: String) {
        val def = GameCatalog.businessById(businessId) ?: return
        val current = _state.value
        val curLvl = current.businessLevels[businessId] ?: 0
        if (def.isSectEstate && curLvl == 0) {
            emitToast("Đạt Quán Chủ (Cấp 10 Võ Quán) để tự động sáp nhập ${def.name}.", isPositive = false)
            return
        }
        if (curLvl == 0 && current.majorRealm.order < def.minRealm.order) {
            emitToast("Cần cảnh giới ${def.minRealm.displayName} để mở ${def.name}.", isPositive = false)
            return
        }
        if (curLvl >= def.maxLevel) {
            emitToast("${def.name} đã đạt cấp tối đa (${def.maxLevel}).", isPositive = false)
            return
        }
        val cost = GameCatalog.businessUpgradeCost(def, curLvl)
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val map = s.businessLevels.toMutableMap()
            map[businessId] = curLvl + 1
            s.copy(totalCopper = s.totalCopper - cost, businessLevels = map)
        }
        val action = if (curLvl == 0) "Đã mua" else "Nâng lên cấp ${curLvl + 1}"
        emitToast("$action ${def.name}!")
    }

    fun collectBusinessIncome() {
        val wholeCopper = floor(_state.value.pendingBusinessCopper).toLong()
        if (wholeCopper <= 0L) {
            emitToast("Chưa có lợi nhuận để thu.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper + wholeCopper,
                pendingBusinessCopper = (s.pendingBusinessCopper - wholeCopper).coerceAtLeast(0.0)
            )
        }
        emitToast("Đã thu +${GameFormulas.formatCurrencyCompact(wholeCopper)} từ Sản Nghiệp!")
    }

    fun buySeed(seedId: String, qty: Int = 1) {
        val seed = GameCatalog.seedById(seedId) ?: return
        val cost = seed.seedPriceCopper * qty
        if (_state.value.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val map = s.seeds.toMutableMap()
            map[seedId] = (map[seedId] ?: 0) + qty
            s.copy(totalCopper = s.totalCopper - cost, seeds = map)
        }
        emitToast("Đã mua ${qty}x ${seed.name}.")
    }

    fun sellSeed(seedId: String, qty: Int = 1) {
        val seed = GameCatalog.seedById(seedId) ?: return
        val owned = _state.value.seeds[seedId] ?: 0
        val actual = min(owned, qty)
        if (actual <= 0) return
        val unitSell = GameCatalog.seedSellPriceCopper(seed)
        val earned = unitSell * actual
        _state.update { s ->
            val map = s.seeds.toMutableMap()
            val rem = owned - actual
            if (rem <= 0) map.remove(seedId) else map[seedId] = rem
            s.copy(totalCopper = s.totalCopper + earned, seeds = map)
        }
        emitToast("Bán ${actual}x ${seed.name}: +${GameFormulas.formatCurrencyCompact(earned)}.")
    }

    fun sellAllSeeds() {
        val current = _state.value
        if (current.seeds.isEmpty()) return
        var totalEarned = 0L
        var totalCount = 0
        current.seeds.forEach { (seedId, qty) ->
            val seed = GameCatalog.seedById(seedId)
            if (seed != null && qty > 0) {
                totalEarned += GameCatalog.seedSellPriceCopper(seed) * qty
                totalCount += qty
            }
        }
        if (totalCount == 0) return
        _state.update { s ->
            s.copy(totalCopper = s.totalCopper + totalEarned, seeds = emptyMap())
        }
        emitToast("Bán toàn bộ $totalCount hạt giống: +${GameFormulas.formatCurrencyCompact(totalEarned)}!")
    }

    fun sellCrop(cropId: String, qty: Int = 1) {
        val seed = GameCatalog.seedByCropId(cropId) ?: return
        val owned = _state.value.crops[cropId] ?: 0
        val actual = min(owned, qty)
        if (actual <= 0) return
        val earned = seed.cropSellCopper * actual
        _state.update { s ->
            val map = s.crops.toMutableMap()
            val rem = owned - actual
            if (rem <= 0) map.remove(cropId) else map[cropId] = rem
            s.copy(totalCopper = s.totalCopper + earned, crops = map)
        }
        emitToast("Bán ${actual}x ${seed.cropName}: +${GameFormulas.formatCurrencyCompact(earned)}.")
    }

    fun sellAllCrops() {
        val current = _state.value
        if (current.crops.isEmpty()) return
        var totalEarned = 0L
        var totalCount = 0
        current.crops.forEach { (cropId, qty) ->
            val seed = GameCatalog.seedByCropId(cropId)
            if (seed != null && qty > 0) {
                totalEarned += seed.cropSellCopper * qty
                totalCount += qty
            }
        }
        if (totalCount == 0) return
        _state.update { s ->
            s.copy(totalCopper = s.totalCopper + totalEarned, crops = emptyMap())
        }
        emitToast("Bán toàn bộ $totalCount nông sản: +${GameFormulas.formatCurrencyCompact(totalEarned)}!")
    }

    fun sellEquipmentMaterial(materialId: String, qty: Int = 1) {
        val mat = GameCatalog.equipmentMaterialById(materialId) ?: return
        val owned = _state.value.equipmentMaterials[materialId] ?: 0
        val actual = min(owned, qty.coerceAtLeast(1))
        if (actual <= 0) return
        val earned = mat.sellPriceCopper * actual
        _state.update { s ->
            val map = s.equipmentMaterials.toMutableMap()
            val rem = owned - actual
            if (rem <= 0) map.remove(materialId) else map[materialId] = rem
            s.copy(totalCopper = s.totalCopper + earned, equipmentMaterials = map)
        }
        emitToast("Bán ${actual}x ${mat.name}: +${GameFormulas.formatCurrencyCompact(earned)}.", isPositive = true)
        triggerAutoSave()
    }

    fun sellAllEquipmentMaterials() {
        val current = _state.value
        if (current.equipmentMaterials.isEmpty()) return
        var totalEarned = 0L
        var totalCount = 0
        current.equipmentMaterials.forEach { (matId, qty) ->
            val mat = GameCatalog.equipmentMaterialById(matId)
            if (mat != null && qty > 0) {
                totalEarned += mat.sellPriceCopper * qty
                totalCount += qty
            }
        }
        if (totalCount == 0) return
        _state.update { s ->
            s.copy(totalCopper = s.totalCopper + totalEarned, equipmentMaterials = emptyMap())
        }
        emitToast("Bán toàn bộ $totalCount khoáng & phôi: +${GameFormulas.formatCurrencyCompact(totalEarned)}!", isPositive = true)
        triggerAutoSave()
    }

    fun sellConsumable(consumableId: String, qty: Int = 1) {
        val cons = GameCatalog.consumableById(consumableId)
        val fert = if (cons == null) GameCatalog.fertilizerById(consumableId) else null
        val itemName = cons?.name ?: fert?.name ?: return
        val unitSell = cons?.sellPriceCopper ?: fert?.sellPriceCopper ?: return
        val owned = _state.value.consumables[consumableId] ?: 0
        val actual = min(owned, qty.coerceAtLeast(1))
        if (actual <= 0) return
        val earned = unitSell * actual
        _state.update { s ->
            val map = s.consumables.toMutableMap()
            val rem = owned - actual
            if (rem <= 0) map.remove(consumableId) else map[consumableId] = rem
            s.copy(totalCopper = s.totalCopper + earned, consumables = map)
        }
        emitToast("Bán ${actual}x $itemName: +${GameFormulas.formatCurrencyCompact(earned)}.", isPositive = true)
        triggerAutoSave()
    }

    fun sellAllFertilizers() {
        val current = _state.value
        var totalEarned = 0L
        var totalCount = 0
        val remaining = current.consumables.toMutableMap()
        current.consumables.forEach { (id, qty) ->
            val fert = GameCatalog.fertilizerById(id)
            if (fert != null && qty > 0) {
                totalEarned += fert.sellPriceCopper * qty
                totalCount += qty
                remaining.remove(id)
            }
        }
        if (totalCount == 0) return
        _state.update { s ->
            s.copy(totalCopper = s.totalCopper + totalEarned, consumables = remaining)
        }
        emitToast("Bán toàn bộ $totalCount phân bón: +${GameFormulas.formatCurrencyCompact(totalEarned)}!", isPositive = true)
        triggerAutoSave()
    }

    fun sellFood(foodId: String, qty: Int = 1) {
        val food = GameCatalog.foodById(foodId) ?: return
        val owned = _state.value.foods[foodId] ?: 0
        val actual = min(owned, qty.coerceAtLeast(1))
        if (actual <= 0) return
        val earned = food.sellPriceCopper * actual
        _state.update { s ->
            val map = s.foods.toMutableMap()
            val rem = owned - actual
            if (rem <= 0) map.remove(foodId) else map[foodId] = rem
            s.copy(totalCopper = s.totalCopper + earned, foods = map)
        }
        emitToast("Bán ${actual}x ${food.name}: +${GameFormulas.formatCurrencyCompact(earned)}.", isPositive = true)
        triggerAutoSave()
    }

    fun sellCookingIngredient(ingId: String, qty: Int = 1) {
        val ing = GameCatalog.cookingIngredientById(ingId) ?: return
        val owned = _state.value.rawIngredients[ingId] ?: 0
        val actual = min(owned, qty.coerceAtLeast(1))
        if (actual <= 0) return
        val earned = ing.sellPriceCopper * actual
        _state.update { s ->
            val map = s.rawIngredients.toMutableMap()
            val rem = owned - actual
            if (rem <= 0) map.remove(ingId) else map[ingId] = rem
            s.copy(totalCopper = s.totalCopper + earned, rawIngredients = map)
        }
        emitToast("Bán ${actual}x ${ing.name}: +${GameFormulas.formatCurrencyCompact(earned)}.", isPositive = true)
        triggerAutoSave()
    }

    fun sellAllCookingIngredients() {
        val current = _state.value
        if (current.rawIngredients.isEmpty()) return
        var totalEarned = 0L
        var totalCount = 0
        current.rawIngredients.forEach { (ingId, qty) ->
            val ing = GameCatalog.cookingIngredientById(ingId)
            if (ing != null && qty > 0) {
                totalEarned += ing.sellPriceCopper * qty
                totalCount += qty
            }
        }
        if (totalCount == 0) return
        _state.update { s ->
            s.copy(totalCopper = s.totalCopper + totalEarned, rawIngredients = emptyMap())
        }
        emitToast("Bán toàn bộ $totalCount nguyên liệu bếp: +${GameFormulas.formatCurrencyCompact(totalEarned)}!", isPositive = true)
        triggerAutoSave()
    }

    // ==================== SAVE / LOAD (LOCAL STORAGE VIA ROOM) ====================
    fun triggerAutoSave() {
        viewModelScope.launch {
            repository.saveGame(GameRepository.SLOT_AUTOSAVE, _state.value)
        }
    }

    fun saveManualGame() {
        viewModelScope.launch {
            val snap = _state.value
            repository.saveGame(GameRepository.SLOT_MANUAL, snap)
            repository.saveGame(GameRepository.SLOT_AUTOSAVE, snap)
            emitToast("Đã lưu dữ liệu thành công vào bộ nhớ máy!", isPositive = true)
        }
    }

    fun loadManualGame() {
        viewModelScope.launch {
            val loaded = repository.loadGame(GameRepository.SLOT_MANUAL, applyOfflineProgress = false)
            if (loaded == null) {
                emitToast("Chưa có bản lưu thủ công nào.", isPositive = false)
            } else {
                _state.value = loaded.first
                repository.saveGame(GameRepository.SLOT_AUTOSAVE, loaded.first)
                emitToast("Đã tải bản lưu (${loaded.first.fullRealmTitle})!", isPositive = true)
            }
        }
    }

    fun exportSaveJson(): String = GameStateSerializer.toJson(_state.value)

    fun importSaveJson(raw: String): Boolean {
        val parsed = GameStateSerializer.fromJson(raw.trim())
        if (parsed == null) {
            emitToast("Mã lưu không hợp lệ, vui lòng kiểm tra lại.", isPositive = false)
            return false
        }
        _state.value = parsed.copy(lastUpdatedEpochMs = System.currentTimeMillis())
        triggerAutoSave()
        emitToast("Đã khôi phục dữ liệu (${parsed.characterName} - ${parsed.fullRealmTitle})!")
        return true
    }

    fun resetNewGame() {
        viewModelScope.launch {
            val keepDark = _state.value.isDarkMode
            val fresh = GameState.newGame(isDarkMode = keepDark)
            _state.value = fresh
            repository.saveGame(GameRepository.SLOT_AUTOSAVE, fresh)
            _activeTownBuilding.value = null
            _selectedTab.value = BottomTab.HOME
            _showSettingsDialog.value = false
            _showExpeditionDialog.value = false
            _lastExpeditionReport.value = null
            emitToast("Đã khởi tạo lại hành trình mới với 30 Đồng!")
        }
    }

    // ==================== DEBUG / TEST PANEL ACTIONS ====================
    fun debugAddCurrency(copperDelta: Long) {
        _state.update { s ->
            s.copy(totalCopper = (s.totalCopper + copperDelta).coerceAtLeast(0L))
        }
        emitToast("[Test] Đã cộng ${GameFormulas.formatCurrencyCompact(copperDelta)}.", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetCurrencyZero() {
        _state.update { s ->
            s.copy(totalCopper = 0L)
        }
        emitToast("[Test] Đã đặt Tiền = 0 Đồng.", isPositive = false)
        triggerAutoSave()
    }

    fun debugAddReputation(delta: Int) {
        _state.update { s ->
            s.copy(reputation = (s.reputation + delta).coerceAtLeast(0))
        }
        emitToast("[Test] Đã cộng +${GameFormulas.formatCompactInt(delta.toDouble())} Danh Vọng (Tổng: ${GameFormulas.formatCompactInt(_state.value.reputation.toDouble())}).", isPositive = true)
        triggerAutoSave()
    }

    fun debugRestoreFullVitals() {
        _state.update { s ->
            val stats = GameFormulas.computeStats(s)
            s.copy(
                isDeceased = false,
                hp = stats.maxHp,
                maxHp = stats.maxHp,
                stamina = stats.maxStamina,
                maxStamina = stats.maxStamina,
                satiety = stats.maxSatiety,
                maxSatiety = stats.maxSatiety,
                starvingDays = 0,
                starvingElapsedSec = 0.0
            )
        }
        emitToast("[Test] Đã hồi đầy Sinh Lực, Thể Lực & Độ No!", isPositive = true)
        triggerAutoSave()
    }

    fun debugMakeStarving() {
        _state.update { s ->
            s.copy(
                satiety = 0.0,
                starvingDays = max(1, s.starvingDays),
                starvingElapsedSec = 0.0
            )
        }
        emitToast("[Test] Đã đặt Độ No = 0 (Kích hoạt trạng thái Đói -99% tốc độ & rút Sinh Lực)!", isPositive = false)
        triggerAutoSave()
    }

    fun debugAdvanceTime(realSeconds: Double, label: String) {
        val current = _state.value
        if (current.isDeceased || GameFormulas.hasExhaustedLifespan(current)) {
            emitToast("[Test] Nhân vật đã Tọa Hóa, không thể tua thêm thời gian.", isPositive = false)
            return
        }
        if (realSeconds <= 0.0) return

        var reachedLifespan = false
        var tuitionNote: String? = null
        var completedJobNote: String? = null

        _state.update { s ->
            val stats = GameFormulas.computeStats(s)
            val maxDays = GameFormulas.maxLifespanElapsedDays(s)
            val remainingDays = (maxDays - s.inGameElapsedDays).coerceAtLeast(0.0)
            val maxRemainingSec = remainingDays * GameCatalog.REAL_SECONDS_PER_GAME_DAY
            val effectiveSec = min(realSeconds, maxRemainingSec)
            val daysDelta = effectiveSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY
            val nextElapsedDays = min(maxDays, s.inGameElapsedDays + daysDelta)
            val reachedCap = nextElapsedDays >= maxDays && maxDays > 0.0
            reachedLifespan = reachedCap

            // 1. Tiêu hao Độ No (100 -> 0 trong 5 ngày; <30% -70%, <20% -85%, <10% -90%, <5% -99%)
            val effectiveEfficiencySec = GameFormulas.effectiveActivitySeconds(
                satiety = s.satiety,
                majorRealm = s.majorRealm,
                satietyDecayMultiplier = stats.satietyDecayMultiplier,
                elapsedSec = effectiveSec
            )

            val satietyTick = GameFormulas.advanceSatietyAndStarvation(
                satiety = s.satiety,
                hp = s.hp,
                starvingDays = s.starvingDays,
                starvingElapsedSec = s.starvingElapsedSec,
                elapsedSec = effectiveSec,
                satietyDecayMultiplier = stats.satietyDecayMultiplier,
                majorRealm = s.majorRealm
            )

            // 2. Hồi Sinh Lực & Thể Lực
            val isBed = s.courtyardActivity == CourtyardActivity.RESTING_ON_BED
            val bedHpMult = if (isBed) GameFormulas.bedRestHpMultiplier(s.estateLevel) else 1.0
            val bedStamMult = if (isBed) GameFormulas.bedRestStaminaMultiplier(s.estateLevel) else 1.0
            var newHp = min(stats.maxHp, satietyTick.nextHp + stats.hpRegenPerSec * bedHpMult * effectiveEfficiencySec)
            var newStam = min(stats.maxStamina, s.stamina + stats.staminaRegenPerSec * bedStamMult * effectiveEfficiencySec)

            // 2b. Buff nấu ăn giảm dần theo thời gian tua nhanh
            val activeCookPct = if (s.cookingSpeedBuffRemainingSec > 0.0) s.cookingSpeedBuffPct else 0.0
            val weightedCookPct = if (s.cookingSpeedBuffRemainingSec > 0.0 && s.cookingSpeedBuffPct > 0.0 && effectiveSec > 0.0) {
                s.cookingSpeedBuffPct * min(effectiveSec, s.cookingSpeedBuffRemainingSec) / effectiveSec
            } else 0.0
            val nextCookBuffRem = (s.cookingSpeedBuffRemainingSec - effectiveSec).coerceAtLeast(0.0)
            val nextCookBuffPct = if (nextCookBuffRem > 0.0) s.cookingSpeedBuffPct else 0.0
            val effectiveCultSpeedPct = (stats.cultivationSpeedBonusPct - activeCookPct + weightedCookPct).coerceAtLeast(0.0)

            // 3. Hành công Bồ Đoàn nếu đang bật
            var cultProgress = s.cultivationProgress
            var nutritionEssence = s.nutritionEssence
            var compressedPeak = s.compressedQiBloodPeak
            var isCultivating = s.isCultivating
            var courtyardActivity = s.courtyardActivity
            var cycleElapsed = s.cycleElapsedSec
            var totalCycles = s.totalCyclesCompleted
            var ownedMartial = s.ownedMartialArts
            var coreMasteryXp = s.coreMartialMasteryXp

            if (courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT && s.hasJoinedSect) {
                val maxSupported = GameFormulas.maxSupportedRealmForMartial(s)
                if (s.majorRealm.order <= maxSupported.order) {
                    val speedMult = 1.0 + (effectiveCultSpeedPct / 100.0)
                    val totalCycleTime = cycleElapsed + effectiveEfficiencySec * speedMult
                    val cycleSec = stats.chuThienDurationSec
                    val possibleCycles = floor(totalCycleTime / cycleSec).toInt()
                    val remCycleTime = totalCycleTime - possibleCycles * cycleSec
                    if (possibleCycles > 0) {
                        val stamCost = stats.cycleStaminaCost
                        val maxByStam = if (stamCost > 0.0) floor(newStam / stamCost).toInt() else possibleCycles
                        if (s.majorRealm == MajorRealm.PHAM_TRAN) {
                            if (s.hasCompletedKhaiMach) {
                                val yieldPerCycle = stats.cycleYieldEstimate.coerceAtLeast(1.0)
                                val room = (GameCatalog.PHAM_TRAN_MAX_QI_BLOOD - cultProgress).coerceAtLeast(0.0)
                                val maxByRoom = if (room > 0.0) ceil(room / yieldPerCycle).toInt() else 0
                                val maxByHp = floor(newHp / GameCatalog.QI_BLOOD_CYCLE_HP_COST).toInt()
                                val execCycles = minOf(possibleCycles, maxByStam, maxByHp, maxByRoom).coerceAtLeast(0)
                                if (execCycles > 0) {
                                    newStam = (newStam - execCycles * stamCost).coerceAtLeast(0.0)
                                    newHp = (newHp - execCycles * GameCatalog.QI_BLOOD_CYCLE_HP_COST).coerceAtLeast(0.0)
                                    totalCycles += execCycles
                                    cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + execCycles * yieldPerCycle)
                                    compressedPeak = maxOf(compressedPeak, cultProgress)
                                }
                                cycleElapsed = if (execCycles < possibleCycles) 0.0 else remCycleTime
                            } else {
                                val execCycles = min(possibleCycles, maxByStam).coerceAtLeast(0)
                                if (execCycles > 0) {
                                    newStam = (newStam - execCycles * stamCost).coerceAtLeast(0.0)
                                    totalCycles += execCycles
                                }
                                cycleElapsed = if (execCycles < possibleCycles) 0.0 else remCycleTime
                            }
                        } else {
                            val execCycles = min(possibleCycles, maxByStam).coerceAtLeast(0)
                            if (execCycles > 0) {
                                newStam = (newStam - execCycles * stamCost).coerceAtLeast(0.0)
                                totalCycles += execCycles
                                cultProgress += execCycles * stats.cycleYieldEstimate
                            }
                            cycleElapsed = if (execCycles < possibleCycles) 0.0 else remCycleTime
                        }
                    } else {
                        cycleElapsed = totalCycleTime
                    }
                }
            }

            // 4. Sinh trưởng 9 ô Linh Điền / Đại Linh Nhãn
            val newPlots = s.plots.map { plot ->
                val isActivePlot = !s.isFarmUnifiedSpiritEye || plot.index == 0
                val seed = if (isActivePlot) plot.plantedSeedId?.let { GameCatalog.seedById(it) } else null
                val nextWater = (plot.waterRemainingSec - effectiveSec).coerceAtLeast(0.0)
                val nextFert = (plot.fertilizerRemainingSec - effectiveSec).coerceAtLeast(0.0)
                val nextFertId = if (nextFert > 0.0) plot.fertilizerId else null

                if (seed != null) {
                    val baseMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel) *
                        if (s.isFarmUnifiedSpiritEye || plot.isSpiritEye) {
                            GameCatalog.UNIFIED_SPIRIT_EYE_SPEED_MULTIPLIER
                        } else 1.0
                    val waterActiveSec = min(effectiveSec, plot.waterRemainingSec.coerceAtLeast(0.0))
                    val fertActiveSec = if (plot.fertilizerId != null) min(effectiveSec, plot.fertilizerRemainingSec.coerceAtLeast(0.0)) else 0.0
                    val waterBonusFactor = GameCatalog.WATER_GROW_SPEED_BONUS_PCT / 100.0
                    val fertBonusFactor = (plot.fertilizerId?.let { GameCatalog.fertilizerById(it)?.speedBonusPct } ?: 0.0) / 100.0
                    val t1 = min(waterActiveSec, fertActiveSec)
                    val t2 = max(waterActiveSec, fertActiveSec)
                    val multBoth = (1.0 + waterBonusFactor) * (1.0 + fertBonusFactor)
                    val multMid = if (waterActiveSec >= fertActiveSec) (1.0 + waterBonusFactor) else (1.0 + fertBonusFactor)
                    val effectiveGrowSec = baseMult * (t1 * multBoth + (t2 - t1) * multMid + (effectiveSec - t2))

                    plot.copy(
                        elapsedSeconds = min(seed.growSeconds, plot.elapsedSeconds + effectiveGrowSec),
                        waterRemainingSec = nextWater,
                        fertilizerId = nextFertId,
                        fertilizerRemainingSec = nextFert
                    )
                } else {
                    plot.copy(
                        waterRemainingSec = nextWater,
                        fertilizerId = nextFertId,
                        fertilizerRemainingSec = nextFert
                    )
                }
            }

            // 5. Thu nhập Sản Nghiệp
            val bizGain = (stats.passiveIncomePerMinCopper / 60.0) * effectiveSec

            // 6. Kỳ Võ Quán (Học phí / Bổng lộc / Giáo Đầu - Khách Khanh)
            var nextCopper = s.totalCopper
            var nextConsumables = s.consumables.toMutableMap()
            var hasJoinedSect = s.hasJoinedSect
            var sectRank = s.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK)
            var sectContribution = s.sectContribution
            var sectGraduatedToEstate = s.sectGraduatedToEstate
            var tuitionMonthsPaid = s.tuitionMonthsPaid
            var tuitionCd = s.tuitionCooldownSec
            var tuitionDebtMonths = s.tuitionDebtMonths
            var monthlyStipendCd = s.monthlyStipendCooldownSec
            var yearlyStipendDays = s.yearlyStipendDaysAccumulated

            if (hasJoinedSect && s.majorRealm.order >= MajorRealm.HAU_THIEN.order) {
                tuitionDebtMonths = 0
                tuitionCd = 0.0
                val stipendDef = GameCatalog.sectPatronStipendFor(s.sectPrivilegeMode)
                if (stipendDef != null) {
                    val monthsClaimed: Int
                    if (effectiveSec >= monthlyStipendCd) {
                        val afterFirst = effectiveSec - monthlyStipendCd
                        monthsClaimed = 1 + floor(afterFirst / GameCatalog.SECT_MONTH_COOLDOWN_SEC).toInt()
                        val rem = afterFirst % GameCatalog.SECT_MONTH_COOLDOWN_SEC
                        monthlyStipendCd = (GameCatalog.SECT_MONTH_COOLDOWN_SEC - rem).coerceIn(0.0, GameCatalog.SECT_MONTH_COOLDOWN_SEC)
                    } else {
                        monthsClaimed = 0
                        monthlyStipendCd = (monthlyStipendCd - effectiveSec).coerceAtLeast(0.0)
                    }
                    if (monthsClaimed > 0) {
                        nextCopper += monthsClaimed * stipendDef.monthlyGold * 1_000_000L
                        stipendDef.monthlyRewards.forEach { (id, qty) ->
                            nextConsumables[id] = (nextConsumables[id] ?: 0) + qty * monthsClaimed
                        }
                        tuitionNote = "Nhận ${monthsClaimed}x bổng lộc tháng ${stipendDef.title}"
                    }
                    val totalDays = yearlyStipendDays + daysDelta
                    val yearsClaimed = floor(totalDays / GameCatalog.DAYS_PER_YEAR).toInt()
                    yearlyStipendDays = totalDays - yearsClaimed * GameCatalog.DAYS_PER_YEAR
                    if (yearsClaimed > 0) {
                        nextCopper += yearsClaimed * stipendDef.yearlyGold * 1_000_000L
                        stipendDef.yearlyRewards.forEach { (id, qty) ->
                            nextConsumables[id] = (nextConsumables[id] ?: 0) + qty * yearsClaimed
                        }
                        tuitionNote = "Nhận đại lễ năm ${stipendDef.title} (+${yearsClaimed * stipendDef.yearlyGold} Vàng)"
                    }
                }
            } else if (hasJoinedSect && sectRank < GameCatalog.MAX_SECT_RANK) {
                var cd = tuitionCd - effectiveSec
                var cyclesProcessed = 0
                var expelled = false
                while (cd <= 0.0 && hasJoinedSect && sectRank < GameCatalog.MAX_SECT_RANK) {
                    cd += GameCatalog.SECT_MONTH_COOLDOWN_SEC
                    cyclesProcessed++
                    val rankDef = GameCatalog.sectRankDef(sectRank)
                    if (sectRank in 7..9) {
                        tuitionMonthsPaid += 1
                        nextCopper += rankDef.monthlyStipendCopper
                        rankDef.rewardConsumableIds.forEach { (id, qty) ->
                            nextConsumables[id] = (nextConsumables[id] ?: 0) + qty
                        }
                    } else {
                        val monthlyFee = rankDef.monthlyTuitionCopper
                        if (nextCopper >= monthlyFee) {
                            nextCopper -= monthlyFee
                            tuitionMonthsPaid += 1
                            rankDef.rewardConsumableIds.forEach { (id, qty) ->
                                nextConsumables[id] = (nextConsumables[id] ?: 0) + qty
                            }
                        } else if (tuitionDebtMonths >= GameCatalog.MAX_TUITION_DEBT_MONTHS) {
                            hasJoinedSect = false
                            sectRank = 1
                            sectContribution = 0.0
                            sectGraduatedToEstate = false
                            tuitionMonthsPaid = 0
                            tuitionDebtMonths = 0
                            cd = 0.0
                            isCultivating = false
                            courtyardActivity = CourtyardActivity.IDLE
                            expelled = true
                            break
                        } else {
                            tuitionDebtMonths += 1
                        }
                    }
                }
                tuitionCd = cd.coerceIn(0.0, GameCatalog.SECT_MONTH_COOLDOWN_SEC)
                if (expelled) {
                    tuitionNote = "Nợ quá 3 tháng — Đã bị trục xuất khỏi Võ Quán!"
                } else if (cyclesProcessed > 0) {
                    tuitionNote = if (tuitionDebtMonths > 0) {
                        "Qua $cyclesProcessed kỳ Võ Quán (Nợ $tuitionDebtMonths/${GameCatalog.MAX_TUITION_DEBT_MONTHS} tháng)"
                    } else {
                        "Qua $cyclesProcessed kỳ Võ Quán"
                    }
                }
            }

            // 7. Nghề tại Thôn đang chạy (chỉ thưởng Tiền công + Căn Cốt + EXP nghề)
            var nextBaseStats = s.baseStats
            var nextProfessions = s.professions
            var nextActiveJob = s.activeJob
            var nextAutoJobId = s.autoJobId
            if (nextActiveJob != null) {
                val jobDef = GameCatalog.jobById(nextActiveJob.jobId)
                if (jobDef == null) {
                    nextActiveJob = null
                } else {
                    val elapsedJob = nextActiveJob.elapsedSeconds + effectiveEfficiencySec
                    if (elapsedJob >= jobDef.durationSeconds) {
                        val completion = GameFormulas.applyProfessionCompletion(
                            s.copy(baseStats = nextBaseStats, professions = nextProfessions),
                            jobDef
                        )
                        nextCopper += completion.earnedCopper
                        nextBaseStats = completion.nextBaseStats
                        nextProfessions = completion.nextProfessions
                        completedJobNote = "Xong nghề ${jobDef.name}"
                        nextActiveJob = null
                    } else {
                        nextActiveJob = nextActiveJob.copy(elapsedSeconds = elapsedJob)
                    }
                }
            }

            // 8. Khảo Hạch Võ Quán đang chạy
            var nextSectExamElapsed = s.sectExamElapsedSec
            if (nextSectExamElapsed != null) {
                if (!hasJoinedSect || sectRank >= GameCatalog.MAX_SECT_RANK) {
                    nextSectExamElapsed = null
                } else {
                    val elapsedExam = nextSectExamElapsed + effectiveEfficiencySec
                    if (elapsedExam >= GameCatalog.SECT_EXAM_DURATION_SEC) {
                        sectContribution += GameCatalog.SECT_PRACTICE_CONTRIB_GAIN
                        sectRank = GameFormulas.calculateSectRankForContribution(sectContribution)
                            .coerceAtLeast(sectRank)
                        if (sectRank >= GameCatalog.MAX_SECT_RANK) {
                            sectGraduatedToEstate = true
                            tuitionCd = 0.0
                            tuitionDebtMonths = 0
                        }
                        nextSectExamElapsed = null
                    } else {
                        nextSectExamElapsed = elapsedExam
                    }
                }
            }
            val nextBizLevels = if (sectRank >= GameCatalog.MAX_SECT_RANK && (s.businessLevels["biz_vo_quan"] ?: 0) <= 0) {
                s.businessLevels.toMutableMap().apply { this["biz_vo_quan"] = 1 }
            } else s.businessLevels

            // 9. Đài Tự Động Treo trong thời gian tua nhanh
            val pedestalTick = GameFormulas.advancePedestal(
                state = s.copy(
                    ownedMartialArts = ownedMartial,
                    coreMartialMasteryXp = coreMasteryXp
                ),
                effectiveActivitySec = effectiveEfficiencySec,
                totalStats = stats.total
            )
            ownedMartial = pedestalTick.nextState.ownedMartialArts
            coreMasteryXp = pedestalTick.nextState.coreMartialMasteryXp
            val nextPedestalFund = pedestalTick.nextState.pedestalFundCopper
            val nextPedestalHung = pedestalTick.nextState.pedestalHungManualIds
            nextCopper += pedestalTick.refundedCopper

            // 10. Lịch Luyện & Thí Luyện trong thời gian tua nhanh
            var finalHpDebug = newHp
            var finalStamDebug = newStam
            var finalRepDebug = s.reputation
            var finalMatsDebug = s.equipmentMaterials
            var finalIngsDebug = s.rawIngredients
            var finalActiveExpDebug = s.activeExpedition
            var finalAutoExpDebug = s.isAutoExpedition
            var finalSuspendedDebug = s.suspendedActivityForRest
            if (!reachedCap && (finalActiveExpDebug != null || finalSuspendedDebug?.startsWith("EXPEDITION:") == true)) {
                val bedHpPerSec = (stats.hpRegenPerSec * GameFormulas.bedRestHpMultiplier(s.estateLevel)).coerceAtLeast(0.05)
                val bedStamPerSec = (stats.staminaRegenPerSec * GameFormulas.bedRestStaminaMultiplier(s.estateLevel)).coerceAtLeast(0.05)
                val expSeed = s.copy(
                    hp = if (courtyardActivity == CourtyardActivity.RESTING_ON_BED && finalSuspendedDebug?.startsWith("EXPEDITION:") == true) s.hp else finalHpDebug,
                    stamina = if (courtyardActivity == CourtyardActivity.RESTING_ON_BED && finalSuspendedDebug?.startsWith("EXPEDITION:") == true) s.stamina else finalStamDebug,
                    reputation = finalRepDebug,
                    equipmentMaterials = finalMatsDebug,
                    consumables = nextConsumables,
                    rawIngredients = finalIngsDebug,
                    activeExpedition = finalActiveExpDebug,
                    isAutoExpedition = finalAutoExpDebug,
                    courtyardActivity = courtyardActivity,
                    suspendedActivityForRest = finalSuspendedDebug
                )
                val expOut = GameFormulas.applyOfflineExpedition(
                    state = expSeed,
                    effectiveEfficiencySec = effectiveEfficiencySec,
                    bedHpPerSec = bedHpPerSec,
                    bedStamPerSec = bedStamPerSec,
                    stats = stats
                )
                finalHpDebug = expOut.hp
                finalStamDebug = expOut.stamina
                finalRepDebug = expOut.reputation
                finalMatsDebug = expOut.equipmentMaterials
                nextConsumables = expOut.consumables.toMutableMap()
                finalIngsDebug = expOut.rawIngredients
                finalActiveExpDebug = expOut.activeExpedition
                finalAutoExpDebug = expOut.isAutoExpedition
                courtyardActivity = expOut.courtyardActivity
                finalSuspendedDebug = expOut.suspendedActivityForRest
            }

            if (reachedCap) {
                isCultivating = false
                courtyardActivity = CourtyardActivity.IDLE
                nextActiveJob = null
                nextAutoJobId = null
                nextSectExamElapsed = null
                finalSuspendedDebug = null
                finalActiveExpDebug = null
                finalAutoExpDebug = false
            }

            s.copy(
                inGameElapsedDays = nextElapsedDays,
                isDeceased = reachedCap,
                hp = finalHpDebug,
                maxHp = stats.maxHp,
                stamina = finalStamDebug,
                maxStamina = stats.maxStamina,
                satiety = satietyTick.nextSatiety,
                maxSatiety = stats.maxSatiety,
                starvingDays = satietyTick.nextStarvingDays,
                starvingElapsedSec = satietyTick.nextStarvingElapsedSec,
                totalCopper = nextCopper,
                cultivationProgress = cultProgress,
                nutritionEssence = nutritionEssence,
                compressedQiBloodPeak = compressedPeak,
                reputation = finalRepDebug,
                baseStats = nextBaseStats,
                ownedMartialArts = ownedMartial,
                coreMartialMasteryXp = coreMasteryXp,
                pedestalFundCopper = nextPedestalFund,
                pedestalHungManualIds = nextPedestalHung,
                isCultivating = isCultivating,
                courtyardActivity = courtyardActivity,
                cycleElapsedSec = cycleElapsed,
                totalCyclesCompleted = totalCycles,
                suspendedActivityForRest = finalSuspendedDebug,
                hasJoinedSect = hasJoinedSect,
                sectRank = sectRank,
                sectContribution = sectContribution,
                sectGraduatedToEstate = sectGraduatedToEstate,
                tuitionMonthsPaid = tuitionMonthsPaid,
                tuitionCooldownSec = tuitionCd,
                tuitionDebtMonths = tuitionDebtMonths,
                monthlyStipendCooldownSec = monthlyStipendCd,
                yearlyStipendDaysAccumulated = yearlyStipendDays,
                consumables = nextConsumables,
                equipmentMaterials = finalMatsDebug,
                rawIngredients = finalIngsDebug,
                plots = newPlots,
                activeJob = nextActiveJob,
                autoJobId = nextAutoJobId,
                professions = nextProfessions,
                sectExamElapsedSec = nextSectExamElapsed,
                isAutoExpedition = finalAutoExpDebug,
                activeExpedition = finalActiveExpDebug,
                cookingSpeedBuffPct = nextCookBuffPct,
                cookingSpeedBuffRemainingSec = nextCookBuffRem,
                businessLevels = nextBizLevels,
                pendingBusinessCopper = s.pendingBusinessCopper + bizGain,
                lastUpdatedEpochMs = System.currentTimeMillis()
            )
        }

        val extras = listOfNotNull(tuitionNote, completedJobNote).joinToString(" • ")
        val suffix = if (extras.isNotEmpty()) " ($extras)" else ""
        if (reachedLifespan) {
            emitToast("[Test] Tua $label: Thọ nguyên đã cạn — Nhân vật Tọa Hóa!", isPositive = false)
        } else {
            emitToast("[Test] Đã tua nhanh $label$suffix.", isPositive = true)
        }
        triggerAutoSave()
    }

    fun debugSetStage1BaseStatsTen() {
        _state.update { s ->
            val cap = max(GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP, GameFormulas.computeStats(s).statCap)
            val nextBase = StatBlock(
                lucDao = max(s.baseStats.lucDao, GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP).coerceAtMost(cap),
                thanPhap = max(s.baseStats.thanPhap, GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP).coerceAtMost(cap),
                thePhach = max(s.baseStats.thePhach, GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP).coerceAtMost(cap),
                ngoTinh = max(s.baseStats.ngoTinh, GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP).coerceAtMost(cap),
                canCo = max(s.baseStats.canCo, GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP).coerceAtMost(cap)
            )
            val nextState = s.copy(baseStats = nextBase)
            val nextStats = GameFormulas.computeStats(nextState)
            nextState.copy(maxHp = nextStats.maxHp, hp = min(nextStats.maxHp, s.hp + 54.0))
        }
        emitToast("[Test] Ngũ Đại Căn Cốt đã đạt tối thiểu 10/10!", isPositive = true)
        triggerAutoSave()
    }

    fun debugMaxBaseStatsToCurrentCap() {
        _state.update { s ->
            val cap = GameFormulas.computeStats(s).statCap
            val nextState = s.copy(
                baseStats = StatBlock(
                    lucDao = cap,
                    thanPhap = cap,
                    thePhach = cap,
                    ngoTinh = cap,
                    canCo = cap
                )
            )
            val nextStats = GameFormulas.computeStats(nextState)
            nextState.copy(
                maxHp = nextStats.maxHp,
                hp = nextStats.maxHp,
                maxStamina = nextStats.maxStamina,
                stamina = nextStats.maxStamina
            )
        }
        val cap = GameFormulas.computeStats(_state.value).statCap
        emitToast("[Test] Đã đẩy Ngũ Đại Căn Cốt lên trần ${GameFormulas.formatStatValue(cap)}!", isPositive = true)
        triggerAutoSave()
    }

    fun debugUnlockKhaiMach() {
        _state.update { s ->
            val starterId = "vk_bat_doan_cam"
            val owned = s.ownedMartialArts.toMutableMap()
            owned[starterId] = OwnedMartialArt(starterId, GameFormulas.MASTERY_MAX_XP)
            s.copy(
                hasJoinedSect = true,
                hasCompletedKhaiMach = true,
                ownedKhaiMachItemIds = emptySet(),
                ownedMartialArts = owned,
                pedestalHungManualIds = s.pedestalHungManualIds - starterId,
                cultivationMax = GameFormulas.cultivationMaxFor(s.majorRealm, s.subRealm)
            )
        }
        emitToast("[Test] Đã mở khóa Khai Mạch & thanh Tu Vi!", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetPhamTranQiBlood(targetAmount: Double) {
        val current = _state.value
        if (current.majorRealm != MajorRealm.PHAM_TRAN) {
            emitToast("[Test] Nén Khí Huyết chỉ áp dụng khi đang ở Phàm Trần.", isPositive = false)
            return
        }
        val clamped = targetAmount.coerceIn(0.0, GameCatalog.PHAM_TRAN_MAX_QI_BLOOD)
        _state.update { s ->
            val starterId = "vk_bat_doan_cam"
            val owned = s.ownedMartialArts.toMutableMap()
            if (!owned.containsKey(starterId) || !GameFormulas.isMartialMastered(owned[starterId]?.masteryXp ?: 0.0)) {
                owned[starterId] = OwnedMartialArt(starterId, GameFormulas.MASTERY_MAX_XP)
            }
            s.copy(
                hasJoinedSect = true,
                hasCompletedKhaiMach = true,
                ownedKhaiMachItemIds = emptySet(),
                ownedMartialArts = owned,
                cultivationProgress = clamped,
                cultivationMax = GameCatalog.PHAM_TRAN_MAX_QI_BLOOD,
                nutritionEssence = 0.0,
                compressedQiBloodPeak = max(s.compressedQiBloodPeak, clamped)
            )
        }
        emitToast("[Test] Đã đặt Khí Huyết Phàm Trần = ${clamped.toInt()}/999!", isPositive = true)
        triggerAutoSave()
    }

    fun debugFillCurrentCultivation() {
        _state.update { s ->
            val starterId = "vk_bat_doan_cam"
            val owned = s.ownedMartialArts.toMutableMap()
            if (!s.hasCompletedKhaiMach && s.majorRealm == MajorRealm.PHAM_TRAN) {
                owned[starterId] = OwnedMartialArt(starterId, GameFormulas.MASTERY_MAX_XP)
            }
            val targetMax = GameFormulas.cultivationMaxFor(s.majorRealm, s.subRealm)
            val nextCult = max(s.cultivationProgress, targetMax)
            val nextPeak = if (s.majorRealm == MajorRealm.PHAM_TRAN) max(s.compressedQiBloodPeak, nextCult) else s.compressedQiBloodPeak
            s.copy(
                hasJoinedSect = true,
                hasCompletedKhaiMach = true,
                ownedMartialArts = owned,
                cultivationProgress = nextCult,
                cultivationMax = targetMax,
                nutritionEssence = 0.0,
                compressedQiBloodPeak = nextPeak
            )
        }
        val st = _state.value
        emitToast(
            "[Test] Đã làm đầy thanh ${st.activeResourceType.displayName} (${GameFormulas.formatResourceAmount(st.activeResourceType, st.cultivationProgress)})!",
            isPositive = true
        )
        triggerAutoSave()
    }

    fun debugSetRealm(targetMajor: MajorRealm, targetSub: SubRealm) {
        val effectiveSub = if (targetMajor == MajorRealm.PHAM_TRAN) SubRealm.TRONG_1 else targetSub
        _state.update { s ->
            val starterId = "vk_bat_doan_cam"
            val owned = s.ownedMartialArts.toMutableMap()
            val joined = s.hasJoinedSect || targetMajor != MajorRealm.PHAM_TRAN
            val khaiMach = s.hasCompletedKhaiMach || targetMajor != MajorRealm.PHAM_TRAN
            if (joined && !owned.containsKey(starterId)) {
                owned[starterId] = OwnedMartialArt(starterId, if (khaiMach) GameFormulas.MASTERY_MAX_XP else 0.0)
            }
            val newCap = GameFormulas.statCapFor(targetMajor, effectiveSub)
            val clampedStats = StatBlock(
                lucDao = min(s.baseStats.lucDao, newCap),
                thanPhap = min(s.baseStats.thanPhap, newCap),
                thePhach = min(s.baseStats.thePhach, newCap),
                ngoTinh = min(s.baseStats.ngoTinh, newCap),
                canCo = min(s.baseStats.canCo, newCap)
            )
            val newCultMax = GameFormulas.cultivationMaxFor(targetMajor, effectiveSub)
            val tempForLife = s.copy(majorRealm = targetMajor, subRealm = effectiveSub)
            val maxLifeDays = GameFormulas.maxLifespanElapsedDays(tempForLife)
            val safeElapsedDays = if (s.inGameElapsedDays >= maxLifeDays) {
                (maxLifeDays - 30.0).coerceAtLeast(0.0)
            } else s.inGameElapsedDays

            val nextState = s.copy(
                majorRealm = targetMajor,
                subRealm = effectiveSub,
                isDeceased = false,
                inGameElapsedDays = safeElapsedDays,
                hasJoinedSect = joined,
                hasCompletedKhaiMach = khaiMach,
                ownedMartialArts = owned,
                baseStats = clampedStats,
                cultivationProgress = 0.0,
                cultivationMax = newCultMax,
                nutritionEssence = 0.0,
                isCultivating = false,
                courtyardActivity = CourtyardActivity.IDLE,
                cycleElapsedSec = 0.0,
                tuitionDebtMonths = if (targetMajor.order >= MajorRealm.HAU_THIEN.order) 0 else s.tuitionDebtMonths
            )
            val stats = GameFormulas.computeStats(nextState)
            nextState.copy(
                maxHp = stats.maxHp,
                hp = stats.maxHp,
                maxStamina = stats.maxStamina,
                stamina = stats.maxStamina,
                maxSatiety = stats.maxSatiety,
                satiety = stats.maxSatiety
            )
        }
        emitToast("[Test] Đã chuyển cảnh giới sang ${_state.value.fullRealmTitle}!", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetCurrency(targetCopper: Long) {
        val safe = targetCopper.coerceAtLeast(0L)
        _state.update { it.copy(totalCopper = safe) }
        emitToast("[Test] Đã đặt Ngân lượng = ${GameFormulas.formatCurrencyCompact(safe)}.", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetContribution(targetContribution: Double) {
        val safe = targetContribution.coerceAtLeast(0.0)
        _state.update { s ->
            val nextRank = GameFormulas.calculateSectRankForContribution(safe)
            val graduated = nextRank >= GameCatalog.MAX_SECT_RANK
            val nextBiz = if (graduated && (s.businessLevels["biz_vo_quan"] ?: 0) <= 0) {
                s.businessLevels + ("biz_vo_quan" to 1)
            } else s.businessLevels
            s.copy(
                hasJoinedSect = true,
                sectContribution = safe,
                sectRank = nextRank,
                sectGraduatedToEstate = graduated,
                businessLevels = nextBiz
            )
        }
        emitToast("[Test] Đã đặt Cống Hiến = ${GameFormulas.formatCompactInt(safe)} (Cấp ${_state.value.sectRank}/10).", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetReputation(targetReputation: Int) {
        val safe = targetReputation.coerceAtLeast(0)
        _state.update { it.copy(reputation = safe) }
        emitToast("[Test] Đã đặt Danh Vọng = ${GameFormulas.formatCompactInt(safe.toDouble())}.", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetAllBaseStats(value: Double) {
        _state.update { s ->
            val cap = GameFormulas.statCapFor(s.majorRealm, s.subRealm)
            val v = value.coerceIn(0.0, cap)
            val nextState = s.copy(baseStats = StatBlock(v, v, v, v, v))
            val stats = GameFormulas.computeStats(nextState)
            nextState.copy(
                maxHp = stats.maxHp,
                hp = min(stats.maxHp, nextState.hp),
                maxStamina = stats.maxStamina,
                stamina = min(stats.maxStamina, nextState.stamina)
            )
        }
        emitToast("[Test] Đã đặt 5 căn cốt = ${GameFormulas.formatStatValue(_state.value.baseStats.lucDao)}!", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetSingleBaseStat(type: RootStatType, value: Double) {
        _state.update { s ->
            val cap = GameFormulas.statCapFor(s.majorRealm, s.subRealm)
            val v = value.coerceIn(0.0, cap)
            val nextBase = when (type) {
                RootStatType.LUC_DAO -> s.baseStats.copy(lucDao = v)
                RootStatType.THAN_PHAP -> s.baseStats.copy(thanPhap = v)
                RootStatType.THE_PHACH -> s.baseStats.copy(thePhach = v)
                RootStatType.NGO_TINH -> s.baseStats.copy(ngoTinh = v)
                RootStatType.CAN_CO -> s.baseStats.copy(canCo = v)
            }
            val nextState = s.copy(baseStats = nextBase)
            val stats = GameFormulas.computeStats(nextState)
            nextState.copy(
                maxHp = stats.maxHp,
                hp = min(stats.maxHp, nextState.hp),
                maxStamina = stats.maxStamina,
                stamina = min(stats.maxStamina, nextState.stamina)
            )
        }
        emitToast("[Test] Đã đặt ${type.displayName} = ${GameFormulas.formatStatValue(value)}.", isPositive = true)
        triggerAutoSave()
    }

    fun debugSetSatiety(value: Double) {
        _state.update { s ->
            val nextSat = value.coerceIn(0.0, GameCatalog.SATIETY_MAX)
            s.copy(
                satiety = nextSat,
                starvingDays = if (nextSat <= 0.0) max(1, s.starvingDays) else 0,
                starvingElapsedSec = 0.0
            )
        }
        emitToast("[Test] Đã đặt Độ No = ${GameFormulas.formatDecimal(_state.value.satiety, 0)}%.", isPositive = _state.value.satiety > 0.0)
        triggerAutoSave()
    }

    fun debugSetHpAndStaminaPercent(percent: Int) {
        val ratio = percent.coerceIn(1, 100) / 100.0
        _state.update { s ->
            val stats = GameFormulas.computeStats(s)
            s.copy(
                isDeceased = false,
                maxHp = stats.maxHp,
                hp = (stats.maxHp * ratio).coerceAtLeast(1.0),
                maxStamina = stats.maxStamina,
                stamina = stats.maxStamina * ratio
            )
        }
        emitToast("[Test] Đã đặt Sinh Lực & Thể Lực = $percent%.", isPositive = true)
        triggerAutoSave()
    }

    fun debugMaxNinePlotsSoilTen() {
        _state.update { s ->
            s.copy(
                isFarmUnifiedSpiritEye = false,
                plots = s.plots.map {
                    it.copy(unlocked = true, soilLevel = GameCatalog.MAX_SOIL_LEVEL, isSpiritEye = false)
                }
            )
        }
        emitToast("[Test] Đã mở cả 9 ô Linh Điền lên Đất Cấp 10!", isPositive = true)
        triggerAutoSave()
    }

    fun debugUnlockUnifiedSpiritEye() {
        _state.update { s ->
            val nextSeeds = s.seeds.toMutableMap()
            nextSeeds["seed_tien_thao_tu_tien"] = (nextSeeds["seed_tien_thao_tu_tien"] ?: 0) + 5
            val unifiedPlots = s.plots.map { plot ->
                if (plot.index == 0) {
                    plot.copy(unlocked = true, soilLevel = GameCatalog.MAX_SOIL_LEVEL, isSpiritEye = true)
                } else {
                    plot.copy(
                        unlocked = true,
                        soilLevel = GameCatalog.MAX_SOIL_LEVEL,
                        plantedSeedId = null,
                        elapsedSeconds = 0.0,
                        isSpiritEye = false
                    )
                }
            }
            s.copy(
                majorRealm = MajorRealm.TIEN_THIEN,
                subRealm = SubRealm.TRONG_10,
                hasJoinedSect = true,
                hasCompletedKhaiMach = true,
                isDeceased = false,
                isFarmUnifiedSpiritEye = true,
                seeds = nextSeeds,
                plots = unifiedPlots
            )
        }
        emitToast("[Test] Đã kích hoạt Cửu Điền Quy Nhất (Đại Linh Nhãn) & +5 Hạt Tiên Thảo Tu Tiên!", isPositive = true)
        triggerAutoSave()
    }

    fun debugGrantAllItemsPlus10() {
        _state.update { s ->
            val nextIngredients = s.rawIngredients.toMutableMap()
            GameCatalog.cookingIngredients.forEach { ing ->
                nextIngredients[ing.id] = (nextIngredients[ing.id] ?: 0) + 10
            }

            val nextConsumables = s.consumables.toMutableMap()
            GameCatalog.consumables.forEach { cons ->
                nextConsumables[cons.id] = (nextConsumables[cons.id] ?: 0) + 10
            }
            GameCatalog.fertilizers.forEach { fert ->
                nextConsumables[fert.id] = (nextConsumables[fert.id] ?: 0) + 10
            }

            val nextMaterials = s.equipmentMaterials.toMutableMap()
            GameCatalog.equipmentMaterials.forEach { mat ->
                nextMaterials[mat.id] = (nextMaterials[mat.id] ?: 0) + 10
            }

            val nextSeeds = s.seeds.toMutableMap()
            GameCatalog.seeds.forEach { seed ->
                nextSeeds[seed.id] = (nextSeeds[seed.id] ?: 0) + 10
            }

            val nextKhaiMach = if (s.hasCompletedKhaiMach) {
                s.ownedKhaiMachItemIds
            } else {
                s.ownedKhaiMachItemIds + GameCatalog.khaiMachItems.map { it.id }
            }

            s.copy(
                rawIngredients = nextIngredients,
                consumables = nextConsumables,
                equipmentMaterials = nextMaterials,
                seeds = nextSeeds,
                ownedKhaiMachItemIds = nextKhaiMach
            )
        }
        emitToast("[Test] Đã thêm +10 Nguyên Liệu, Khoáng/Phôi, Hạt Giống, Phân Bón, Đan Dược & Khai Mạch!", isPositive = true)
        triggerAutoSave()
    }

    fun debugMasterHungMartialArts() {
        val current = _state.value
        val hungIds = GameFormulas.normalizedHungManualIds(current)
        val hasUnmasteredCore = GameFormulas.isCoreBanMenhActive(current) &&
            !GameFormulas.isMartialMastered(current.coreMartialMasteryXp)
        if (hungIds.isEmpty() && !hasUnmasteredCore) {
            emitToast("[Test] Chưa có bí tịch nào đang treo trên Đài để nâng Viên Mãn.", isPositive = false)
            return
        }

        _state.update { s ->
            val updatedOwned = s.ownedMartialArts.toMutableMap()
            hungIds.filterNot { it == GameCatalog.CORE_MARTIAL_ID }.forEach { id ->
                val existing = updatedOwned[id] ?: OwnedMartialArt(id, 0.0)
                updatedOwned[id] = existing.copy(masteryXp = GameFormulas.MASTERY_MAX_XP)
            }
            val nextCoreXp = if (hasUnmasteredCore || GameCatalog.CORE_MARTIAL_ID in hungIds) {
                GameFormulas.MASTERY_MAX_XP
            } else s.coreMartialMasteryXp
            s.copy(
                ownedMartialArts = updatedOwned,
                coreMartialMasteryXp = nextCoreXp,
                pedestalHungManualIds = emptyList()
            )
        }
        val masteredIds = (hungIds + if (hasUnmasteredCore) listOf(GameCatalog.CORE_MARTIAL_ID) else emptyList()).distinct()
        emitToast("[Test] Đã đẩy ${masteredIds.size} bí tịch đang treo lên Cấp 10 Viên Mãn!", isPositive = true)
        triggerAutoSave()
    }

    fun debugResetAllGameData() {
        viewModelScope.launch {
            val keepDark = _state.value.isDarkMode
            repository.clearAll()
            val fresh = GameState.newGame(isDarkMode = keepDark)
            _state.value = fresh
            repository.saveGame(GameRepository.SLOT_AUTOSAVE, fresh)
            _activeTownBuilding.value = null
            _selectedTab.value = BottomTab.HOME
            _showDebugDialog.value = false
            _showSettingsDialog.value = false
            _showExpeditionDialog.value = false
            _lastExpeditionReport.value = null
            _milestoneCelebration.value = null
            emitToast("[Test] Đã xóa toàn bộ dữ liệu lưu và khôi phục trạng thái ban đầu!", isPositive = true)
        }
    }

    // ==================== TOAST, MILESTONE OVERLAY & FLOATING GAINS ====================
    fun dismissMilestoneCelebration() {
        _milestoneCelebration.value = null
    }

    private fun emitMilestoneCelebration(
        badge: String,
        title: String,
        subtitle: String,
        isUltimate: Boolean
    ) {
        _milestoneCelebration.value = MilestoneCelebrationEvent(
            id = ++eventSeq,
            badge = badge,
            title = title,
            subtitle = subtitle,
            isUltimate = isUltimate
        )
    }

    fun dismissToast() {
        _toast.value = null
    }

    private fun emitToast(message: String, isPositive: Boolean = true) {
        val id = ++eventSeq
        _toast.value = ToastEvent(id = id, message = message, isPositive = isPositive)
        viewModelScope.launch {
            delay(2_800L)
            if (_toast.value?.id == id) {
                _toast.value = null
            }
        }
    }

    private fun emitFloatingGain(text: String, type: RealmResourceType) {
        val id = ++eventSeq
        val item = FloatingGain(id = id, text = text, resourceType = type)
        _floatingGains.update { (it + item).takeLast(4) }
        viewModelScope.launch {
            delay(2_100L)
            _floatingGains.update { list -> list.filterNot { it.id == id } }
        }
    }
}
