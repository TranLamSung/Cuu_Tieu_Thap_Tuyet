package com.example.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GameRepository
import com.example.data.GameStateSerializer
import com.example.model.ActiveJob
import com.example.model.AutoCultivatePack
import com.example.model.BottomTab
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameSnapshotInfo
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.RealmResourceType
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
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class FloatingGain(
    val id: Long,
    val text: String,
    val resourceType: RealmResourceType
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(
        AppDatabase.getInstance(application).gameSaveDao()
    )

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    val computedStats: StateFlow<ComputedStats> = _state
        .map { GameFormulas.computeStats(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GameFormulas.computeStats(GameState())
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

    private val _showAutoCultivateDialog = MutableStateFlow(false)
    val showAutoCultivateDialog: StateFlow<Boolean> = _showAutoCultivateDialog.asStateFlow()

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

    private var eventSeq = 0L
    private var autoSaveAccumulatorSec = 0.0
    private var autoSeclusionCooldownSec = 0.0

    init {
        viewModelScope.launch {
            val loaded = repository.loadGame(GameRepository.SLOT_AUTOSAVE, applyOfflineProgress = true)
            if (loaded != null) {
                val (restoredState, offlineSec) = loaded
                _state.value = restoredState
                if (offlineSec >= 15.0) {
                    emitToast(
                        "Đã tiếp tục tu luyện (${GameFormulas.formatDuration(offlineSec)} ngoại tuyến).",
                        isPositive = true
                    )
                }
            }
            startGameLoop()
        }
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            var lastRealtime = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(100L)
                val now = SystemClock.elapsedRealtime()
                val dt = ((now - lastRealtime) / 1000.0).coerceIn(0.0, 1.0)
                lastRealtime = now
                if (dt > 0.0) {
                    advanceTick(dt)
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
        var stopAutoReason: String? = null
        var tuitionToast: Pair<String, Boolean>? = null

        _state.update { current ->
            val stats = GameFormulas.computeStats(current)

            var hp = min(stats.maxHp, current.hp + stats.hpRegenPerSec * dt)
            var stamina = min(stats.maxStamina, current.stamina + stats.staminaRegenPerSec * dt)
            var totalCopper = current.totalCopper
            var qiBlood = current.qiBlood
            var internalForce = current.internalForce
            var transformForce = current.transformForce
            var trueQi = current.trueQi
            var baseStats = current.baseStats
            var ownedMartial = current.ownedMartialArts
            var isCultivating = current.isCultivating
            var autoCultivate = current.autoCultivate
            var autoRemaining = current.autoCultivateRemainingSec
            var cycleElapsed = current.cycleElapsedSec
            var totalCycles = current.totalCyclesCompleted
            var hasJoinedSect = current.hasJoinedSect
            var sectRank = current.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK)
            var sectContribution = current.sectContribution
            var sectGraduatedToEstate = current.sectGraduatedToEstate
            var businessLevels = current.businessLevels
            var tuitionMonthsPaid = current.tuitionMonthsPaid
            var tuitionCd = if (hasJoinedSect && sectRank < GameCatalog.MAX_SECT_RANK) (current.tuitionCooldownSec - dt) else 0.0
            var tuitionDebtMonths = current.tuitionDebtMonths
            var consumables = current.consumables
            var seeds = current.seeds
            val nextGameDays = current.inGameElapsedDays + (dt / GameCatalog.REAL_SECONDS_PER_GAME_DAY)

            // 0b. Monthly Võ Quán cycle: Ranks 1..6 escalating tuition, Ranks 7..9 Bổng Lộc, Rank 10 -> Sản Nghiệp
            if (hasJoinedSect && sectRank < GameCatalog.MAX_SECT_RANK && tuitionCd <= 0.0) {
                tuitionCd = GameCatalog.SECT_MONTH_COOLDOWN_SEC
                val rankDef = GameCatalog.sectRankDef(sectRank)
                if (sectRank in 7..9) {
                    tuitionMonthsPaid += 1
                    tuitionDebtMonths = 0
                    totalCopper += rankDef.monthlyStipendCopper
                    val nextMap = consumables.toMutableMap()
                    rankDef.rewardConsumableIds.forEach { (id, qty) ->
                        nextMap[id] = (nextMap[id] ?: 0) + qty
                    }
                    consumables = nextMap
                    sectContribution += GameCatalog.SECT_CAREER_CONTRIB_PER_MONTH
                    val newRank = GameFormulas.calculateSectRankForContribution(sectContribution)
                    if (newRank > sectRank) {
                        sectRank = newRank
                        if (sectRank >= GameCatalog.MAX_SECT_RANK) {
                            sectGraduatedToEstate = true
                            val nextBiz = businessLevels.toMutableMap()
                            nextBiz["biz_vo_quan"] = max(1, nextBiz["biz_vo_quan"] ?: 0)
                            businessLevels = nextBiz
                            tuitionCd = 0.0
                            tuitionToast = "Tấn thăng Quán Chủ! Thanh Vân Võ Quán đã sáp nhập thành Sản Nghiệp Cấp 1!" to true
                        } else {
                            tuitionToast = "Nhận bổng lộc & tấn thăng ${GameCatalog.sectRankDef(sectRank).title}!" to true
                        }
                    } else {
                        tuitionToast = "Bổng lộc ${rankDef.title}: +${GameFormulas.formatCurrencyCompact(rankDef.monthlyStipendCopper)} & đan dược, thịt quý!" to true
                    }
                } else {
                    val monthlyFee = rankDef.monthlyTuitionCopper
                    if (totalCopper >= monthlyFee) {
                        totalCopper -= monthlyFee
                        tuitionMonthsPaid += 1
                        tuitionDebtMonths = 0
                        val nextMap = consumables.toMutableMap()
                        rankDef.rewardConsumableIds.forEach { (id, qty) ->
                            nextMap[id] = (nextMap[id] ?: 0) + qty
                        }
                        consumables = nextMap
                        sectContribution += GameCatalog.SECT_CAREER_CONTRIB_PER_MONTH
                        val newRank = GameFormulas.calculateSectRankForContribution(sectContribution)
                        if (newRank > sectRank) {
                            sectRank = newRank
                            if (sectRank >= GameCatalog.MAX_SECT_RANK) {
                                sectGraduatedToEstate = true
                                val nextBiz = businessLevels.toMutableMap()
                                nextBiz["biz_vo_quan"] = max(1, nextBiz["biz_vo_quan"] ?: 0)
                                businessLevels = nextBiz
                                tuitionCd = 0.0
                                tuitionToast = "Tấn thăng Quán Chủ! Thanh Vân Võ Quán đã sáp nhập thành Sản Nghiệp Cấp 1!" to true
                            } else {
                                tuitionToast = "Đóng học phí & tấn thăng ${GameCatalog.sectRankDef(sectRank).title}!" to true
                            }
                        } else {
                            tuitionToast = "Đóng học phí ${GameFormulas.formatCurrencyCompact(monthlyFee)} (${rankDef.title}) • Nhận phúc lợi!" to true
                        }
                    } else {
                        tuitionDebtMonths += 1
                        if (tuitionDebtMonths > GameCatalog.MAX_TUITION_DEBT_MONTHS) {
                            hasJoinedSect = false
                            sectRank = 1
                            sectContribution = 0.0
                            tuitionDebtMonths = 0
                            tuitionCd = 0.0
                            isCultivating = false
                            autoCultivate = false
                            tuitionToast = "Nợ học phí quá 3 tháng! Bạn đã bị trục xuất khỏi Võ Quán." to false
                        } else {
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

            // 0. Count down paid Auto-Cultivation duration when active
            if (autoCultivate) {
                autoRemaining = (autoRemaining - dt).coerceAtLeast(0.0)
                if (autoRemaining <= 0.0) {
                    autoCultivate = false
                    stopAutoReason = "Đã hết thời gian Tự Động vận công."
                }
            }

            // 1. Chu Thiên 9-second cultivation timer (accelerated by Set Bonus cultivation speed)
            if (isCultivating) {
                val speedMult = 1.0 + (stats.cultivationSpeedBonusPct / 100.0)
                cycleElapsed += dt * speedMult
                if (cycleElapsed >= GameCatalog.CHU_THIEN_DURATION_SEC) {
                    cycleElapsed = 0.0
                    totalCycles += 1
                    if (current.majorRealm == MajorRealm.PHAM_NHAN) {
                        if (hp >= 99.0) {
                            hp = (hp - 99.0).coerceAtLeast(0.0)
                            val before = qiBlood
                            qiBlood = min(GameCatalog.PHAM_NHAN_MAX_QI_BLOOD, qiBlood + 1.0)
                            val delta = qiBlood - before
                            cycleCompletedGain = "+${GameFormulas.formatDecimal(delta, 0)} Khí Huyết  -99 Sinh Lực" to RealmResourceType.QI_BLOOD
                        } else {
                            stopAutoReason = "Sinh Lực không đủ 99 để hoàn tất Rèn Luyện."
                        }
                    } else {
                        val gain = stats.cycleYieldEstimate
                        val staminaCostStr = GameFormulas.formatDecimal(stats.cycleStaminaCost, 0)
                        when (current.activeResourceType) {
                            RealmResourceType.INTERNAL_FORCE -> {
                                internalForce += gain
                                cycleCompletedGain = "+${GameFormulas.formatDecimal(gain, 2)} Nội Kình  -$staminaCostStr Thể Lực" to RealmResourceType.INTERNAL_FORCE
                            }
                            RealmResourceType.TRANSFORM_FORCE -> {
                                transformForce += gain
                                cycleCompletedGain = "+${GameFormulas.formatDecimal(gain, 1)} Hóa Kình  -$staminaCostStr Thể Lực" to RealmResourceType.TRANSFORM_FORCE
                            }
                            RealmResourceType.TRUE_QI -> {
                                trueQi += gain
                                cycleCompletedGain = "+${GameFormulas.formatDecimal(gain, 1)} Chân Khí  -$staminaCostStr Thể Lực" to RealmResourceType.TRUE_QI
                            }
                            else -> Unit
                        }
                    }

                    // Mastery XP gain for equipped Tâm Pháp & Võ Kỹ
                    val equippedIds = (current.equippedCongPhapIds.take(GameCatalog.MAX_CONG_PHAP_SLOTS) +
                        current.equippedVoKyIds.take(GameCatalog.MAX_VO_KY_SLOTS)).distinct()
                    if (equippedIds.isNotEmpty()) {
                        val updatedMap = ownedMartial.toMutableMap()
                        val mindFactor = 1.0 + stats.total.comprehension * 0.02
                        equippedIds.forEach { artId ->
                            val existing = updatedMap[artId] ?: return@forEach
                            if (GameFormulas.isMartialMastered(existing.masteryXp)) return@forEach
                            val def = GameCatalog.martialArtById(artId) ?: return@forEach
                            val xpGain = (12.0 * mindFactor) / def.rarity.masteryXpScale
                            val nextXp = min(GameFormulas.MASTERY_MAX_XP, existing.masteryXp + xpGain)
                            updatedMap[artId] = existing.copy(masteryXp = nextXp)
                            if (GameFormulas.isMartialMastered(nextXp)) {
                                jobCompletedText = "${def.name} đã đạt Viên Mãn! Chỉ số khắc cốt vĩnh viễn."
                            }
                        }
                        ownedMartial = updatedMap
                    }

                    if (hasJoinedSect && sectRank < GameCatalog.MAX_SECT_RANK) {
                        sectContribution += GameCatalog.SECT_CAREER_CONTRIB_PER_CYCLE
                        val newRank = GameFormulas.calculateSectRankForContribution(sectContribution)
                        if (newRank > sectRank) {
                            sectRank = newRank
                            if (sectRank >= GameCatalog.MAX_SECT_RANK) {
                                sectGraduatedToEstate = true
                                val nextBiz = businessLevels.toMutableMap()
                                nextBiz["biz_vo_quan"] = max(1, nextBiz["biz_vo_quan"] ?: 0)
                                businessLevels = nextBiz
                                tuitionCd = 0.0
                                tuitionDebtMonths = 0
                                tuitionToast = "Tấn thăng Quán Chủ! Thanh Vân Võ Quán đã sáp nhập thành Sản Nghiệp Cấp 1!" to true
                            } else {
                                tuitionToast = "Đệ tử tấn thăng ${GameCatalog.sectRankDef(sectRank).title} (Cấp $sectRank/10)!" to true
                            }
                        }
                    }

                    isCultivating = false
                }
            }

            // 1b. Paid Auto-Seclusion (Bế Quan Rèn Luyện: -99 Sinh Lực -> +1 Khí Huyết)
            if (autoSeclusionCooldownSec > 0.0) {
                autoSeclusionCooldownSec = (autoSeclusionCooldownSec - dt).coerceAtLeast(0.0)
            }
            if (autoCultivate && autoRemaining > 0.0 && current.isQiBloodUnlocked && autoSeclusionCooldownSec <= 0.0) {
                val maxSupported = GameFormulas.maxSupportedRealmForEquippedMartial(current)
                val hitPhamMax = current.majorRealm == MajorRealm.PHAM_NHAN &&
                    qiBlood >= GameCatalog.PHAM_NHAN_MAX_QI_BLOOD
                if (current.majorRealm.order > maxSupported.order) {
                    autoCultivate = false
                    stopAutoReason = "Bí tịch đang gắn tối đa ${maxSupported.displayName}! Hãy đổi Công Pháp / Võ Kỹ phẩm cấp cao hơn."
                } else if (hitPhamMax) {
                    autoCultivate = false
                    stopAutoReason = "Khí Huyết đạt cực hạn 999! Hãy bấm Đột Phá lên Minh Kình."
                } else if (hp >= 99.0) {
                    hp = (hp - 99.0).coerceAtLeast(0.0)
                    when (current.activeResourceType) {
                        RealmResourceType.QI_BLOOD -> {
                            qiBlood = min(GameCatalog.PHAM_NHAN_MAX_QI_BLOOD, qiBlood + 1.0)
                            cycleCompletedGain = "+1 Khí Huyết  -99 Sinh Lực" to RealmResourceType.QI_BLOOD
                        }
                        RealmResourceType.INTERNAL_FORCE -> {
                            internalForce += 1.0
                            cycleCompletedGain = "+1 Nội Kình  -99 Sinh Lực" to RealmResourceType.INTERNAL_FORCE
                        }
                        RealmResourceType.TRANSFORM_FORCE -> {
                            transformForce += 1.0
                            cycleCompletedGain = "+1 Hóa Kình  -99 Sinh Lực" to RealmResourceType.TRANSFORM_FORCE
                        }
                        RealmResourceType.TRUE_QI -> {
                            trueQi += 1.0
                            cycleCompletedGain = "+1 Chân Khí  -99 Sinh Lực" to RealmResourceType.TRUE_QI
                        }
                        RealmResourceType.LOCKED -> Unit
                    }
                    autoSeclusionCooldownSec = 1.0
                }
            }

            // 2. Farm plots crop growth
            val updatedPlots = current.plots.map { plot ->
                val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
                if (seed != null && plot.elapsedSeconds < seed.growSeconds) {
                    val speedBonus = GameCatalog.soilSpeedMultiplier(plot.soilLevel)
                    plot.copy(elapsedSeconds = min(seed.growSeconds, plot.elapsedSeconds + dt * speedBonus))
                } else plot
            }

            // 3. Village odd job progress
            var activeJob = current.activeJob
            if (activeJob != null) {
                val jobDef = GameCatalog.jobById(activeJob.jobId)
                if (jobDef == null) {
                    activeJob = null
                } else {
                    val nextElapsed = activeJob.elapsedSeconds + dt
                    if (nextElapsed >= jobDef.durationSeconds) {
                        totalCopper += jobDef.rewardCopper
                        val extraLootParts = mutableListOf<String>()
                        val cId = jobDef.rewardConsumableId
                        if (cId != null && jobDef.rewardConsumableQty > 0) {
                            val nextMap = consumables.toMutableMap()
                            nextMap[cId] = (nextMap[cId] ?: 0) + jobDef.rewardConsumableQty
                            consumables = nextMap
                            GameCatalog.consumableById(cId)?.let { cDef ->
                                extraLootParts += "+${jobDef.rewardConsumableQty} ${cDef.name}"
                            }
                        }
                        val sId = jobDef.rewardSeedId
                        if (sId != null && jobDef.rewardSeedQty > 0) {
                            val nextSeedMap = seeds.toMutableMap()
                            nextSeedMap[sId] = (nextSeedMap[sId] ?: 0) + jobDef.rewardSeedQty
                            seeds = nextSeedMap
                            GameCatalog.seedById(sId)?.let { sDef ->
                                extraLootParts += "+${jobDef.rewardSeedQty} ${sDef.name}"
                            }
                        }
                        var bonusNote = if (extraLootParts.isNotEmpty()) {
                            " • ${extraLootParts.joinToString(" • ")}"
                        } else ""
                        if (Random.nextDouble() < jobDef.temperChance) {
                            val cap = current.majorRealm.baseStatCap
                            val tempered = temperStatByLabel(baseStats, jobDef.statFocus, cap)
                            if (tempered != baseStats) {
                                baseStats = tempered
                                bonusNote += " • +1 ${jobDef.statFocus}"
                            }
                        }
                        jobCompletedText = "Hoàn thành ${jobDef.name}: +${GameFormulas.formatCurrencyCompact(jobDef.rewardCopper)}$bonusNote"
                        activeJob = null
                    } else {
                        activeJob = activeJob.copy(elapsedSeconds = nextElapsed)
                    }
                }
            }

            // 4. Passive business income
            val passiveGain = stats.passiveIncomePerSecCopper * dt
            val pendingBiz = current.pendingBusinessCopper + passiveGain

            current.copy(
                inGameElapsedDays = nextGameDays,
                hp = hp,
                stamina = stamina,
                totalCopper = totalCopper,
                qiBlood = qiBlood,
                internalForce = internalForce,
                transformForce = transformForce,
                trueQi = trueQi,
                baseStats = baseStats,
                ownedMartialArts = ownedMartial,
                isCultivating = isCultivating,
                autoCultivate = autoCultivate,
                autoCultivateRemainingSec = autoRemaining,
                cycleElapsedSec = cycleElapsed,
                totalCyclesCompleted = totalCycles,
                hasJoinedSect = hasJoinedSect,
                sectRank = sectRank,
                sectContribution = sectContribution,
                sectGraduatedToEstate = sectGraduatedToEstate,
                tuitionMonthsPaid = tuitionMonthsPaid,
                tuitionCooldownSec = tuitionCd.coerceAtLeast(0.0),
                tuitionDebtMonths = tuitionDebtMonths,
                consumables = consumables,
                seeds = seeds,
                plots = updatedPlots,
                activeJob = activeJob,
                businessLevels = businessLevels,
                pendingBusinessCopper = pendingBiz,
                totalPlaySeconds = current.totalPlaySeconds + dt,
                lastUpdatedEpochMs = System.currentTimeMillis()
            )
        }

        cycleCompletedGain?.let { (text, type) -> emitFloatingGain(text, type) }
        jobCompletedText?.let { emitToast(it, isPositive = true) }
        stopAutoReason?.let { emitToast(it, isPositive = false) }
        tuitionToast?.let { (msg, positive) -> emitToast(msg, isPositive = positive) }
    }

    private fun temperStatByLabel(stats: StatBlock, label: String, cap: Int): StatBlock = when (label) {
        "Sức Mạnh" -> stats.copy(strength = min(cap, stats.strength + 1))
        "Thể Chất" -> stats.copy(vitality = min(cap, stats.vitality + 1))
        "Thân Pháp" -> stats.copy(agility = min(cap, stats.agility + 1))
        "Tinh Thần" -> stats.copy(spirit = min(cap, stats.spirit + 1))
        "Ngộ Tính" -> stats.copy(comprehension = min(cap, stats.comprehension + 1))
        else -> stats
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

    fun openAutoCultivateDialog(show: Boolean) {
        _showAutoCultivateDialog.value = show
    }

    fun setDarkMode(dark: Boolean) {
        if (_state.value.isDarkMode == dark) return
        _state.update { it.copy(isDarkMode = dark) }
        triggerAutoSave()
        emitToast(if (dark) "Đã chuyển sang giao diện Tối (Dạ Ngọc)." else "Đã chuyển sang giao diện Sáng (Thủy Mặc).")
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

    // ==================== CULTIVATION, AUTO (GOLD), & BREAKTHROUGH ====================
    fun startCultivating() {
        val current = _state.value
        if (!current.isQiBloodUnlocked) {
            emitToast("Chưa nhập môn! Đến Địa Đồ → Võ Quán nộp 10 Bạc để khai mở Khí Huyết.", isPositive = false)
            return
        }
        val maxSupported = GameFormulas.maxSupportedRealmForEquippedMartial(current)
        if (current.majorRealm.order > maxSupported.order) {
            emitToast(
                "Bí tịch đang gắn tối đa cảnh giới ${maxSupported.displayName}! Hãy đổi Công Pháp / Võ Kỹ phẩm cấp cao hơn.",
                isPositive = false
            )
            return
        }
        if (current.isCultivating) {
            emitToast("Đang hành chu thiên, chờ hoàn tất 9.0 giây.", isPositive = true)
            return
        }
        if (current.majorRealm == MajorRealm.PHAM_NHAN &&
            current.qiBlood >= GameCatalog.PHAM_NHAN_MAX_QI_BLOOD
        ) {
            emitToast("Khí Huyết đạt cực hạn 999! Hãy bấm Đột Phá lên Minh Kình.", isPositive = true)
            return
        }
        if (current.majorRealm == MajorRealm.PHAM_NHAN) {
            if (current.hp < 99.0) {
                emitToast(
                    "Cần tối thiểu 99 Sinh Lực để Rèn Luyện! Hãy nghỉ ngơi hoặc dùng đan dược.",
                    isPositive = false
                )
                return
            }
            _state.update {
                it.copy(
                    isCultivating = true,
                    cycleElapsedSec = 0.0
                )
            }
            return
        }
        val stats = GameFormulas.computeStats(current)
        if (current.stamina < stats.cycleStaminaCost) {
            emitToast(
                "Cần ${GameFormulas.formatDecimal(stats.cycleStaminaCost, 0)} Thể Lực. Ghé Tửu Quán hoặc dùng Hồi Lực Hoàn.",
                isPositive = false
            )
            return
        }
        _state.update {
            it.copy(
                stamina = (it.stamina - stats.cycleStaminaCost).coerceAtLeast(0.0),
                isCultivating = true,
                cycleElapsedSec = 0.0
            )
        }
    }

    /**
     * Tapping [Tự Động]:
     * - If remaining time > 0: toggles active/paused preserving remaining seconds.
     * - If remaining time == 0: opens the Gold purchase popup (1 Vàng = 60 giây).
     */
    fun onAutoCultivateClick() {
        val current = _state.value
        if (!current.isQiBloodUnlocked) {
            emitToast("Cần nhập môn Võ Quán (10 Bạc) trước khi treo máy Tự Động.", isPositive = false)
            return
        }
        if (current.autoCultivateRemainingSec <= 0.0) {
            _showAutoCultivateDialog.value = true
            return
        }
        val next = !current.autoCultivate
        _state.update { it.copy(autoCultivate = next) }
        emitToast(
            if (next) "Đã bật Tự Động (còn ${GameFormulas.formatDuration(current.autoCultivateRemainingSec)})."
            else "Đã tạm dừng Tự Động (bảo lưu ${GameFormulas.formatDuration(current.autoCultivateRemainingSec)})."
        )
    }

    fun performSeclusionTraining() {
        val current = _state.value
        if (!current.isQiBloodUnlocked) {
            emitToast("Chưa nhập môn! Đến Địa Đồ → Võ Quán nộp 10 Bạc để khai mở Khí Huyết.", isPositive = false)
            return
        }
        val maxSupported = GameFormulas.maxSupportedRealmForEquippedMartial(current)
        if (current.majorRealm.order > maxSupported.order) {
            emitToast(
                "Bí tịch đang gắn tối đa cảnh giới ${maxSupported.displayName}! Hãy đổi Công Pháp / Võ Kỹ phẩm cấp cao hơn.",
                isPositive = false
            )
            return
        }
        if (current.majorRealm == MajorRealm.PHAM_NHAN &&
            current.qiBlood >= GameCatalog.PHAM_NHAN_MAX_QI_BLOOD
        ) {
            emitToast("Khí Huyết đạt cực hạn 999! Hãy bấm Đột Phá lên Minh Kình.", isPositive = true)
            return
        }
        if (current.hp < 99.0) {
            emitToast("Cần tối thiểu 99 Sinh Lực để Bế Quan rèn luyện!", isPositive = false)
            return
        }

        var gainText = "+1 Khí Huyết  -99 Sinh Lực"
        val resType = current.activeResourceType
        _state.update { s ->
            val nextHp = (s.hp - 99.0).coerceAtLeast(0.0)
            when (s.activeResourceType) {
                RealmResourceType.QI_BLOOD -> {
                    gainText = "+1 Khí Huyết  -99 Sinh Lực"
                    s.copy(
                        hp = nextHp,
                        qiBlood = min(GameCatalog.PHAM_NHAN_MAX_QI_BLOOD, s.qiBlood + 1.0)
                    )
                }
                RealmResourceType.INTERNAL_FORCE -> {
                    gainText = "+1 Nội Kình  -99 Sinh Lực"
                    s.copy(hp = nextHp, internalForce = s.internalForce + 1.0)
                }
                RealmResourceType.TRANSFORM_FORCE -> {
                    gainText = "+1 Hóa Kình  -99 Sinh Lực"
                    s.copy(hp = nextHp, transformForce = s.transformForce + 1.0)
                }
                RealmResourceType.TRUE_QI -> {
                    gainText = "+1 Chân Khí  -99 Sinh Lực"
                    s.copy(hp = nextHp, trueQi = s.trueQi + 1.0)
                }
                RealmResourceType.LOCKED -> s
            }
        }
        emitFloatingGain(gainText, resType)
        emitToast("Bế quan rèn luyện thành công ($gainText)!", isPositive = true)
        triggerAutoSave()
    }

    fun buyAutoCultivatePack(pack: AutoCultivatePack) {
        val current = _state.value
        if (!current.isQiBloodUnlocked) {
            emitToast("Cần nhập môn Võ Quán trước khi mua thời gian Tự Động.", isPositive = false)
            return
        }
        if (current.totalCopper < pack.copperCost) {
            emitToast("Không đủ ${pack.goldCost} Vàng để kích hoạt gói ${pack.label}.", isPositive = false)
            return
        }
        autoSeclusionCooldownSec = 0.0
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - pack.copperCost,
                autoCultivateRemainingSec = s.autoCultivateRemainingSec + pack.durationSec,
                autoCultivate = true
            )
        }
        _showAutoCultivateDialog.value = false
        emitToast("Đã dùng ${pack.goldCost} Vàng: +${pack.durationSec.toInt()}s Tự Động bế quan!")
        triggerAutoSave()
    }

    fun openBreakthroughDialog(show: Boolean) {
        _showBreakthroughDialog.value = show
    }

    fun confirmBreakthrough() {
        val current = _state.value
        val preview = GameFormulas.breakthroughPreview(current)
        if (!preview.canBreakthrough) {
            emitToast("Chưa đủ điều kiện để đột phá.", isPositive = false)
            return
        }

        _state.update { s ->
            val updated = if (s.majorRealm == MajorRealm.PHAM_NHAN) {
                val lockedPct = GameFormulas.activeQiBloodBonusPercent(s)
                val convertedInternal = GameFormulas.convertQiBloodToInternalForce(s.qiBlood)
                val cap = MajorRealm.MINH_KINH.baseStatCap
                s.copy(
                    majorRealm = MajorRealm.MINH_KINH,
                    subRealm = SubRealm.SO_KY,
                    qiBlood = 0.0,
                    lockedQiBloodBonusPct = lockedPct,
                    internalForce = convertedInternal,
                    isCultivating = false,
                    cycleElapsedSec = 0.0,
                    baseStats = addAllStatsCapped(s.baseStats, 2, cap)
                )
            } else {
                val req = GameFormulas.breakthroughRequirement(s.majorRealm, s.subRealm)
                val nextSub = s.subRealm.next()
                if (nextSub != null) {
                    val cap = s.majorRealm.baseStatCap
                    subtractCurrentResource(s, req).copy(
                        subRealm = nextSub,
                        isCultivating = false,
                        cycleElapsedSec = 0.0,
                        baseStats = addAllStatsCapped(s.baseStats, 2, cap)
                    )
                } else {
                    val nextMajor = s.majorRealm.next() ?: s.majorRealm
                    val cap = nextMajor.baseStatCap
                    val transitioned = when {
                        s.majorRealm.resourceType == nextMajor.resourceType ->
                            subtractCurrentResource(s, req)
                        nextMajor.resourceType == RealmResourceType.TRANSFORM_FORCE ->
                            s.copy(
                                internalForce = 0.0,
                                transformForce = s.internalForce / 100.0
                            )
                        else ->
                            s.copy(
                                transformForce = 0.0,
                                trueQi = s.transformForce / 100.0
                            )
                    }
                    transitioned.copy(
                        majorRealm = nextMajor,
                        subRealm = SubRealm.SO_KY,
                        isCultivating = false,
                        cycleElapsedSec = 0.0,
                        baseStats = addAllStatsCapped(s.baseStats, 4, cap)
                    )
                }
            }
            val newComputed = GameFormulas.computeStats(updated)
            updated.copy(hp = newComputed.maxHp, stamina = newComputed.maxStamina)
        }

        _showBreakthroughDialog.value = false
        emitToast("Đột phá thành công! Đạt cảnh giới ${_state.value.fullRealmTitle}!", isPositive = true)
        triggerAutoSave()
    }

    private fun subtractCurrentResource(s: GameState, req: Double): GameState = when (s.activeResourceType) {
        RealmResourceType.INTERNAL_FORCE -> s.copy(internalForce = (s.internalForce - req).coerceAtLeast(0.0))
        RealmResourceType.TRANSFORM_FORCE -> s.copy(transformForce = (s.transformForce - req).coerceAtLeast(0.0))
        RealmResourceType.TRUE_QI -> s.copy(trueQi = (s.trueQi - req).coerceAtLeast(0.0))
        else -> s
    }

    private fun addAllStatsCapped(b: StatBlock, delta: Int, cap: Int): StatBlock = StatBlock(
        strength = min(cap, b.strength + delta),
        vitality = min(cap, b.vitality + delta),
        agility = min(cap, b.agility + delta),
        spirit = min(cap, b.spirit + delta),
        comprehension = min(cap, b.comprehension + delta)
    )

    // ==================== MARTIAL ARTS (TAB 1 - TÀNG KINH) ====================
    fun equipMartialSlot(artId: String) {
        val def = GameCatalog.martialArtById(artId) ?: return
        val current = _state.value
        val owned = current.ownedMartialArts[artId] ?: return
        if (GameFormulas.isMartialMastered(owned.masteryXp)) {
            emitToast("${def.name} đã đạt Viên Mãn, thuộc tính đã cộng vĩnh viễn!", isPositive = true)
            return
        }
        if (def.type == MartialType.CONG_PHAP) {
            _state.update { it.copy(equippedCongPhapIds = listOf(artId)) }
            emitToast("Đã gắn Tâm Pháp Chủ Tu: ${def.name}.")
        } else {
            _state.update { it.copy(equippedVoKyIds = listOf(artId)) }
            emitToast("Đã gắn Võ Kỹ Chủ Tu: ${def.name}.")
        }
    }

    fun unequipMartialSlot(type: MartialType) {
        val current = _state.value
        if (type == MartialType.CONG_PHAP) {
            val id = current.equippedCongPhapIds.firstOrNull() ?: return
            val name = GameCatalog.martialArtById(id)?.name ?: "Tâm Pháp"
            _state.update { it.copy(equippedCongPhapIds = emptyList()) }
            emitToast("Đã tháo $name.")
        } else {
            val id = current.equippedVoKyIds.firstOrNull() ?: return
            val name = GameCatalog.martialArtById(id)?.name ?: "Võ Kỹ"
            _state.update { it.copy(equippedVoKyIds = emptyList()) }
            emitToast("Đã tháo $name.")
        }
    }

    fun toggleEquipMartialArt(artId: String) {
        val def = GameCatalog.martialArtById(artId) ?: return
        val current = _state.value
        if (!current.ownedMartialArts.containsKey(artId)) return

        if (def.type == MartialType.CONG_PHAP) {
            if (artId in current.equippedCongPhapIds) {
                unequipMartialSlot(MartialType.CONG_PHAP)
            } else {
                equipMartialSlot(artId)
            }
        } else {
            if (artId in current.equippedVoKyIds) {
                unequipMartialSlot(MartialType.VO_KY)
            } else {
                equipMartialSlot(artId)
            }
        }
    }

    fun thamNgoMartialArt(artId: String) {
        val def = GameCatalog.martialArtById(artId) ?: return
        val current = _state.value
        val owned = current.ownedMartialArts[artId] ?: return
        if (GameFormulas.isMartialMastered(owned.masteryXp)) {
            emitToast("${def.name} đã đạt Viên Mãn (100%)!", isPositive = true)
            return
        }
        val cost = GameCatalog.thamNgoCost(def.rarity)
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để Tham Ngộ ${def.name}.", isPositive = false)
            return
        }

        val beforePerm = GameFormulas.computePermanentMastery(current)
        val stats = GameFormulas.computeStats(current)
        val xpGain = GameCatalog.THAM_NGO_BASE_XP * (1.0 + stats.total.comprehension * 0.015)
        val nextXp = min(GameFormulas.MASTERY_MAX_XP, owned.masteryXp + xpGain)

        var unlockedSetName: String? = null
        _state.update { s ->
            val updatedMap = s.ownedMartialArts.toMutableMap()
            updatedMap[artId] = owned.copy(masteryXp = nextXp)
            val updatedState = s.copy(
                totalCopper = s.totalCopper - cost,
                ownedMartialArts = updatedMap
            )
            val afterPerm = GameFormulas.computePermanentMastery(updatedState)
            val newlyCompletedSetId = (afterPerm.completedSetIds - beforePerm.completedSetIds).firstOrNull()
            unlockedSetName = newlyCompletedSetId?.let { GameCatalog.martialSetById(it)?.name }
            updatedState
        }

        val toastMsg = when {
            unlockedSetName != null ->
                "${def.name} đạt Viên Mãn! Kích hoạt Cộng Hưởng [$unlockedSetName]!"
            GameFormulas.isMartialMastered(nextXp) ->
                "${def.name} đã đạt Viên Mãn (100%)! Thuộc tính cộng vĩnh viễn."
            else ->
                "Tham Ngộ ${def.name}: +${GameFormulas.formatDecimal(xpGain, 0)} Thuần Thục"
        }
        emitToast(toastMsg, isPositive = true)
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

    // ==================== CONSUMABLES ====================
    fun useConsumable(consumableId: String) {
        val def = GameCatalog.consumableById(consumableId) ?: return
        val current = _state.value
        val count = current.consumables[consumableId] ?: 0
        if (count <= 0) return

        if (def.isPreciousMeat) {
            if (!current.isQiBloodUnlocked && current.hp >= GameFormulas.computeStats(current).maxHp - 0.1 &&
                current.stamina >= GameFormulas.computeStats(current).maxStamina - 0.1
            ) {
                emitToast("Sinh Lực và Thể Lực đã đầy!", isPositive = false)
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
                current.qiBlood >= GameCatalog.PHAM_NHAN_MAX_QI_BLOOD
            ) {
                emitToast("Khí Huyết đã đạt cực hạn 999!", isPositive = false)
                return
            }
        }

        if (def.statTemperAll > 0) {
            val cap = current.majorRealm.baseStatCap
            val b = current.baseStats
            if (b.strength >= cap && b.vitality >= cap && b.agility >= cap &&
                b.spirit >= cap && b.comprehension >= cap
            ) {
                emitToast("5 chỉ số căn cốt đã chạm trần $cap của cảnh giới ${current.majorRealm.displayName}!", isPositive = false)
                return
            }
        }

        if (def.masteryXpBoost > 0 &&
            (current.equippedCongPhapIds.isEmpty() && current.equippedVoKyIds.isEmpty())
        ) {
            emitToast("Hãy gắn ít nhất 1 Công Pháp hoặc Võ Kỹ trước khi dùng trà ngộ võ.", isPositive = false)
            return
        }

        _state.update { s ->
            val stats = GameFormulas.computeStats(s)
            val nextConsumables = s.consumables.toMutableMap().apply {
                val rem = (this[consumableId] ?: 0) - 1
                if (rem <= 0) remove(consumableId) else this[consumableId] = rem
            }
            var qi = s.qiBlood
            var internal = s.internalForce
            var transform = s.transformForce
            var tq = s.trueQi
            if (def.isPreciousMeat && s.isQiBloodUnlocked && def.resourceGain > 0.0) {
                when (s.activeResourceType) {
                    RealmResourceType.QI_BLOOD -> qi = min(GameCatalog.PHAM_NHAN_MAX_QI_BLOOD, qi + def.resourceGain)
                    RealmResourceType.INTERNAL_FORCE -> internal += def.resourceGain * 0.30
                    RealmResourceType.TRANSFORM_FORCE -> transform += def.resourceGain * 0.25
                    RealmResourceType.TRUE_QI -> tq += def.resourceGain * 0.20
                    RealmResourceType.LOCKED -> Unit
                }
            } else {
                when (def.targetResource) {
                    RealmResourceType.QI_BLOOD -> qi = min(GameCatalog.PHAM_NHAN_MAX_QI_BLOOD, qi + def.resourceGain)
                    RealmResourceType.INTERNAL_FORCE -> internal += def.resourceGain
                    RealmResourceType.TRANSFORM_FORCE -> transform += def.resourceGain
                    RealmResourceType.TRUE_QI -> tq += def.resourceGain
                    else -> Unit
                }
            }
            val nextBase = if (def.statTemperAll > 0) {
                addAllStatsCapped(s.baseStats, def.statTemperAll, s.majorRealm.baseStatCap)
            } else s.baseStats

            val nextMartial = if (def.masteryXpBoost > 0) {
                val map = s.ownedMartialArts.toMutableMap()
                (s.equippedCongPhapIds + s.equippedVoKyIds).forEach { id ->
                    map[id]?.let { owned ->
                        map[id] = owned.copy(masteryXp = min(1000.0, owned.masteryXp + def.masteryXpBoost))
                    }
                }
                map
            } else s.ownedMartialArts

            s.copy(
                consumables = nextConsumables,
                hp = min(stats.maxHp, s.hp + def.hpRestore),
                stamina = min(stats.maxStamina, s.stamina + def.staminaRestore),
                qiBlood = qi,
                internalForce = internal,
                transformForce = transform,
                trueQi = tq,
                baseStats = nextBase,
                ownedMartialArts = nextMartial
            )
        }
        emitToast("Đã dùng ${def.name}!")
    }

    // ==================== FARM (TAB 4 - LINH ĐIỀN) ====================
    fun unlockPlot(index: Int) {
        val cost = GameCatalog.plotUnlockCosts.getOrNull(index) ?: return
        val current = _state.value
        val plot = current.plots.getOrNull(index) ?: return
        if (plot.unlocked) return
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để khai hoang Mẫu ${index + 1}.", isPositive = false)
            return
        }
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - cost,
                plots = s.plots.map { if (it.index == index) it.copy(unlocked = true) else it }
            )
        }
        emitToast("Đã khai hoang Mẫu ruộng ${index + 1}!")
    }

    fun upgradeSoil(index: Int) {
        val current = _state.value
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
        emitToast("Mẫu ${index + 1} đã đạt Đất cấp ${plot.soilLevel + 1}!")
    }

    fun plantSeed(plotIndex: Int, seedId: String) {
        val seed = GameCatalog.seedById(seedId) ?: return
        val current = _state.value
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
        emitToast("Đã gieo ${seed.name} vào Mẫu ${plotIndex + 1}.")
    }

    fun harvestPlot(plotIndex: Int) {
        val current = _state.value
        val plot = current.plots.getOrNull(plotIndex) ?: return
        val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) } ?: return
        if (plot.elapsedSeconds < seed.growSeconds) return

        val bonusYield = GameCatalog.soilYieldBonus(plot.soilLevel)
        val qty = Random.nextInt(seed.yieldMin, seed.yieldMax + 1) + bonusYield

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
        emitToast("Thu hoạch +$qty ${seed.cropName} vào Kho Điền Viên!")
    }

    fun quickPlantAll() {
        val current = _state.value
        val emptyUnlocked = current.plots.filter { it.unlocked && it.plantedSeedId == null }
        if (emptyUnlocked.isEmpty()) {
            emitToast("Không có ô đất trống nào để gieo hạt.", isPositive = false)
            return
        }
        val remainingSeeds = current.seeds.toMutableMap()
        val seedsDesc = GameCatalog.seeds.sortedByDescending { it.requiredSoilLevel }
        var plantedCount = 0
        val updatedPlots = current.plots.map { plot ->
            if (!plot.unlocked || plot.plantedSeedId != null) return@map plot
            val bestSeed = seedsDesc.firstOrNull { seed ->
                plot.soilLevel >= seed.requiredSoilLevel && (remainingSeeds[seed.id] ?: 0) > 0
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
            val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
            if (seed != null && plot.elapsedSeconds >= seed.growSeconds) {
                val bonus = GameCatalog.soilYieldBonus(plot.soilLevel)
                val qty = Random.nextInt(seed.yieldMin, seed.yieldMax + 1) + bonus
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
        val qty = current.crops[cropId] ?: 0
        if (qty <= 0) return

        val hasVitals = seed.restoreFullVitals || seed.hpRestore > 0.0 || seed.staminaRestore > 0.0
        val hasStatBoost = seed.statBoost.strength > 0 || seed.statBoost.vitality > 0 ||
            seed.statBoost.agility > 0 || seed.statBoost.spirit > 0 || seed.statBoost.comprehension > 0
        val qiUnlocked = current.isQiBloodUnlocked

        if (!qiUnlocked && !hasVitals && !hasStatBoost) {
            emitToast("Chưa nhập môn Võ Quán nên chưa thể hấp thu Khí Huyết từ dược liệu.", isPositive = false)
            return
        }

        _state.update { s ->
            val cap = s.majorRealm.baseStatCap
            val nextBase = if (hasStatBoost) {
                StatBlock(
                    strength = min(cap, s.baseStats.strength + seed.statBoost.strength),
                    vitality = min(cap, s.baseStats.vitality + seed.statBoost.vitality),
                    agility = min(cap, s.baseStats.agility + seed.statBoost.agility),
                    spirit = min(cap, s.baseStats.spirit + seed.statBoost.spirit),
                    comprehension = min(cap, s.baseStats.comprehension + seed.statBoost.comprehension)
                )
            } else s.baseStats

            val tempState = s.copy(baseStats = nextBase)
            val stats = GameFormulas.computeStats(tempState)
            val nextCrops = s.crops.toMutableMap().apply {
                val rem = (this[cropId] ?: 0) - 1
                if (rem <= 0) remove(cropId) else this[cropId] = rem
            }

            val nextQi = if (s.majorRealm == MajorRealm.PHAM_NHAN && s.isQiBloodUnlocked) {
                min(GameCatalog.PHAM_NHAN_MAX_QI_BLOOD, s.qiBlood + seed.qiBloodEatGain)
            } else s.qiBlood
            val nextInternal = if (s.activeResourceType == RealmResourceType.INTERNAL_FORCE) {
                s.internalForce + seed.qiBloodEatGain * 0.12
            } else s.internalForce
            val nextTransform = if (s.activeResourceType == RealmResourceType.TRANSFORM_FORCE) {
                s.transformForce + seed.qiBloodEatGain * 0.06
            } else s.transformForce
            val nextTrueQi = if (s.activeResourceType == RealmResourceType.TRUE_QI) {
                s.trueQi + seed.qiBloodEatGain * 0.04
            } else s.trueQi

            val nextHp = if (seed.restoreFullVitals) stats.maxHp else min(stats.maxHp, s.hp + seed.hpRestore)
            val nextStam = if (seed.restoreFullVitals) stats.maxStamina else min(stats.maxStamina, s.stamina + seed.staminaRestore)

            tempState.copy(
                crops = nextCrops,
                qiBlood = nextQi,
                internalForce = nextInternal,
                transformForce = nextTransform,
                trueQi = nextTrueQi,
                hp = nextHp,
                stamina = nextStam
            )
        }

        val effects = mutableListOf<String>()
        if (seed.restoreFullVitals) {
            effects += "hồi đầy Sinh/Thể Lực"
        } else {
            if (seed.hpRestore > 0.0) effects += "+${seed.hpRestore.toInt()} Sinh Lực"
            if (seed.staminaRestore > 0.0) effects += "+${seed.staminaRestore.toInt()} Thể Lực"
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
        if (current.activeJob != null) {
            emitToast("Đang làm việc khác, hãy chờ hoàn tất!", isPositive = false)
            return
        }
        if (current.majorRealm.order < def.minRealm.order) {
            emitToast("Cần cảnh giới ${def.minRealm.displayName} để nhận việc này.", isPositive = false)
            return
        }
        if (current.stamina < def.staminaCost) {
            emitToast("Không đủ ${GameFormulas.formatDecimal(def.staminaCost, 0)} Thể Lực! Ghé Tửu Quán để bồi bổ.", isPositive = false)
            return
        }
        _state.update {
            it.copy(
                stamina = (it.stamina - def.staminaCost).coerceAtLeast(0.0),
                activeJob = ActiveJob(jobId = jobId, elapsedSeconds = 0.0)
            )
        }
    }

    // ==================== TOWN (TAB 5 - PHƯỜNG THỊ) ====================
    fun joinMartialHall() {
        val current = _state.value
        if (current.hasJoinedSect) return
        val fee = GameCatalog.SECT_ENTRY_FEE_COPPER
        if (current.totalCopper < fee) {
            emitToast("Cần đủ 10 Bạc để nộp lễ nhập môn Võ Quán.", isPositive = false)
            return
        }
        val starterId = "vk_bat_doan_cam"
        _state.update { s ->
            val owned = s.ownedMartialArts.toMutableMap()
            if (!owned.containsKey(starterId)) {
                owned[starterId] = OwnedMartialArt(starterId, 0.0)
            }
            val eqVoKy = if (starterId !in s.equippedVoKyIds && s.equippedVoKyIds.size < GameCatalog.MAX_VO_KY_SLOTS) {
                s.equippedVoKyIds + starterId
            } else s.equippedVoKyIds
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
                equippedVoKyIds = eqVoKy
            )
        }
        emitToast("Đã Nhập Môn Ký Danh Đệ Tử! Truyền thụ Bát Đoạn Cẩm & +3 Khí Huyết Đan!", isPositive = true)
        triggerAutoSave()
    }

    fun practiceMartialHall() {
        val current = _state.value
        if (!current.hasJoinedSect) {
            emitToast("Cần nhập môn Võ Quán trước.", isPositive = false)
            return
        }
        if (current.sectRank >= GameCatalog.MAX_SECT_RANK) {
            emitToast("Bạn đã đạt Quán Chủ! Thanh Vân Võ Quán đang sinh lời tại Sản Nghiệp.", isPositive = true)
            return
        }
        val cost = GameCatalog.SECT_PRACTICE_STAMINA_COST
        if (current.stamina < cost) {
            emitToast("Cần ${cost.toInt()} Thể Lực để khảo hạch Võ Quán.", isPositive = false)
            return
        }
        var promotedRank: Int? = null
        _state.update { s ->
            val nextContrib = s.sectContribution + GameCatalog.SECT_PRACTICE_CONTRIB_GAIN
            val nextRank = GameFormulas.calculateSectRankForContribution(nextContrib).coerceAtLeast(s.sectRank)
            if (nextRank > s.sectRank) promotedRank = nextRank
            val reachedTen = nextRank >= GameCatalog.MAX_SECT_RANK
            val nextBiz = if (reachedTen) {
                s.businessLevels.toMutableMap().apply {
                    this["biz_vo_quan"] = max(1, this["biz_vo_quan"] ?: 0)
                }
            } else s.businessLevels
            s.copy(
                stamina = (s.stamina - cost).coerceAtLeast(0.0),
                sectContribution = nextContrib,
                sectRank = nextRank,
                sectGraduatedToEstate = s.sectGraduatedToEstate || reachedTen,
                tuitionCooldownSec = if (reachedTen) 0.0 else s.tuitionCooldownSec,
                tuitionDebtMonths = if (reachedTen) 0 else s.tuitionDebtMonths,
                businessLevels = nextBiz
            )
        }
        val p = promotedRank
        if (p != null) {
            if (p >= GameCatalog.MAX_SECT_RANK) {
                emitToast("Tấn thăng Quán Chủ! Thanh Vân Võ Quán đã sáp nhập thành Sản Nghiệp Cấp 1!", isPositive = true)
            } else {
                emitToast("Khảo hạch xuất sắc! Tấn thăng ${GameCatalog.sectRankDef(p).title} (Cấp $p/10)!", isPositive = true)
            }
        } else {
            emitToast("Khảo hạch Võ Quán: +${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} Cống Hiến.", isPositive = true)
        }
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
            emitToast("Thiếu tiền học phí (cần ${GameFormulas.formatCurrencyCompact(fee)}).", isPositive = false)
            return
        }
        _state.update { s ->
            val nextConsumables = s.consumables.toMutableMap().apply {
                rankDef.rewardConsumableIds.forEach { (id, qty) ->
                    this[id] = (this[id] ?: 0) + qty
                }
            }
            val nextContrib = s.sectContribution + GameCatalog.SECT_CAREER_CONTRIB_PER_MONTH
            val nextRank = GameFormulas.calculateSectRankForContribution(nextContrib).coerceAtLeast(s.sectRank)
            val reachedTen = nextRank >= GameCatalog.MAX_SECT_RANK
            val nextBiz = if (reachedTen) {
                s.businessLevels.toMutableMap().apply {
                    this["biz_vo_quan"] = max(1, this["biz_vo_quan"] ?: 0)
                }
            } else s.businessLevels
            s.copy(
                totalCopper = s.totalCopper - fee,
                tuitionMonthsPaid = s.tuitionMonthsPaid + 1,
                tuitionDebtMonths = (s.tuitionDebtMonths - 1).coerceAtLeast(0),
                consumables = nextConsumables,
                sectContribution = nextContrib,
                sectRank = nextRank,
                sectGraduatedToEstate = s.sectGraduatedToEstate || reachedTen,
                businessLevels = nextBiz
            )
        }
        emitToast("Đã đóng ${GameFormulas.formatCurrencyCompact(fee)} học phí • Nhận phúc lợi ${rankDef.title}!", isPositive = true)
        triggerAutoSave()
    }

    fun buyMartialArt(artId: String) {
        val def = GameCatalog.martialArtById(artId) ?: return
        val current = _state.value
        if (current.ownedMartialArts.containsKey(artId)) {
            emitToast("Bạn đã sở hữu ${def.name}.", isPositive = false)
            return
        }
        if (current.majorRealm.order < def.minRealm.order) {
            emitToast("Cần cảnh giới ${def.minRealm.displayName} để lĩnh hội ${def.name}.", isPositive = false)
            return
        }
        if (current.totalCopper < def.priceCopper) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(def.priceCopper)}.", isPositive = false)
            return
        }
        _state.update { s ->
            val owned = s.ownedMartialArts + (artId to OwnedMartialArt(artId, 0.0))
            val eqCp = if (def.type == MartialType.CONG_PHAP && s.equippedCongPhapIds.size < GameCatalog.MAX_CONG_PHAP_SLOTS) {
                s.equippedCongPhapIds + artId
            } else s.equippedCongPhapIds
            val eqVk = if (def.type == MartialType.VO_KY && s.equippedVoKyIds.size < GameCatalog.MAX_VO_KY_SLOTS) {
                s.equippedVoKyIds + artId
            } else s.equippedVoKyIds
            s.copy(
                totalCopper = s.totalCopper - def.priceCopper,
                ownedMartialArts = owned,
                equippedCongPhapIds = eqCp,
                equippedVoKyIds = eqVk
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
        if (equipmentId in current.ownedEquipmentIds) return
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

    fun buyAndEatFood(foodId: String) {
        val def = GameCatalog.foodById(foodId) ?: return
        val current = _state.value
        if (current.majorRealm.order < def.minRealm.order) {
            emitToast("Món ${def.name} yêu cầu cảnh giới ${def.minRealm.displayName}.", isPositive = false)
            return
        }
        if (current.totalCopper < def.priceCopper) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(def.priceCopper)}.", isPositive = false)
            return
        }
        val stats = GameFormulas.computeStats(current)
        val vitalsFull = current.hp >= stats.maxHp - 0.1 && current.stamina >= stats.maxStamina - 0.1
        val canGainCultivation = def.qiBloodGain > 0.0 && current.isQiBloodUnlocked &&
            !(current.majorRealm == MajorRealm.PHAM_NHAN && current.qiBlood >= GameCatalog.PHAM_NHAN_MAX_QI_BLOOD)
        if (vitalsFull && !canGainCultivation) {
            emitToast("Sinh Lực và Thể Lực đã đầy!", isPositive = false)
            return
        }
        _state.update { s ->
            val nextQi = if (s.majorRealm == MajorRealm.PHAM_NHAN && s.isQiBloodUnlocked) {
                min(GameCatalog.PHAM_NHAN_MAX_QI_BLOOD, s.qiBlood + def.qiBloodGain)
            } else s.qiBlood
            val nextInternal = if (s.activeResourceType == RealmResourceType.INTERNAL_FORCE) {
                s.internalForce + def.qiBloodGain * 0.10
            } else s.internalForce
            val nextTransform = if (s.activeResourceType == RealmResourceType.TRANSFORM_FORCE) {
                s.transformForce + def.qiBloodGain * 0.06
            } else s.transformForce
            val nextTrueQi = if (s.activeResourceType == RealmResourceType.TRUE_QI) {
                s.trueQi + def.qiBloodGain * 0.04
            } else s.trueQi

            s.copy(
                totalCopper = s.totalCopper - def.priceCopper,
                hp = min(stats.maxHp, s.hp + def.hpRestore),
                stamina = min(stats.maxStamina, s.stamina + def.staminaRestore),
                qiBlood = nextQi,
                internalForce = nextInternal,
                transformForce = nextTransform,
                trueQi = nextTrueQi
            )
        }
        val extraNote = if (def.qiBloodGain > 0.0 && current.isQiBloodUnlocked) {
            when (current.activeResourceType) {
                RealmResourceType.QI_BLOOD -> ", +${GameFormulas.formatDecimal(def.qiBloodGain, 0)} Khí Huyết"
                RealmResourceType.INTERNAL_FORCE -> ", +${GameFormulas.formatDecimal(def.qiBloodGain * 0.10, 1)} Nội Kình"
                RealmResourceType.TRANSFORM_FORCE -> ", +${GameFormulas.formatDecimal(def.qiBloodGain * 0.06, 1)} Hóa Kình"
                RealmResourceType.TRUE_QI -> ", +${GameFormulas.formatDecimal(def.qiBloodGain * 0.04, 1)} Chân Khí"
                RealmResourceType.LOCKED -> ""
            }
        } else ""
        emitToast("Thưởng thức ${def.name}: +${def.hpRestore.toInt()} Sinh Lực, +${def.staminaRestore.toInt()} Thể Lực$extraNote.")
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
            val fresh = GameState(isDarkMode = keepDark)
            _state.value = fresh
            repository.saveGame(GameRepository.SLOT_AUTOSAVE, fresh)
            _activeTownBuilding.value = null
            _selectedTab.value = BottomTab.HOME
            _showSettingsDialog.value = false
            emitToast("Đã khởi tạo lại hành trình mới với 100 Đồng!")
        }
    }

    // ==================== TOAST & FLOATING GAINS ====================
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
