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
import com.example.model.ItemRarity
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
        var deceasedToast: String? = null

        _state.update { current ->
            if (current.isDeceased || GameFormulas.hasExhaustedLifespan(current)) {
                if (!current.isDeceased) {
                    deceasedToast = "Thọ nguyên đã cạn — Nhân vật đã Tọa Hóa."
                    return@update current.copy(
                        isDeceased = true,
                        isCultivating = false,
                        autoCultivate = false,
                        activeJob = null,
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

            var hp = min(stats.maxHp, current.hp + stats.hpRegenPerSec * dt)
            val stamina = min(stats.maxStamina, current.stamina + stats.staminaRegenPerSec * dt)
            val satiety = (current.satiety - daysDelta * GameCatalog.SATIETY_DECAY_PER_GAME_DAY * stats.satietyDecayMultiplier)
                .coerceIn(0.0, stats.maxSatiety)
            var totalCopper = current.totalCopper
            var cultProgress = current.cultivationProgress
            var baseStats = current.baseStats
            var ownedMartial = current.ownedMartialArts
            var coreMasteryXp = current.coreMartialMasteryXp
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

            // 0b. Monthly Võ Quán cycle: Ranks 1..6 escalating tuition, Ranks 7..9 Bổng Lộc
            if (hasJoinedSect && sectRank < GameCatalog.MAX_SECT_RANK && tuitionCd <= 0.0) {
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
                            autoCultivate = false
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
                    if (current.majorRealm == MajorRealm.PHAM_TRAN) {
                        if (hp >= 99.0) {
                            hp = (hp - 99.0).coerceAtLeast(0.0)
                            val gain = stats.cycleYieldEstimate
                            val before = cultProgress
                            cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + gain)
                            val delta = cultProgress - before
                            cycleCompletedGain = "+${GameFormulas.formatDecimal(delta, 0)} Khí Huyết  -99 Sinh Mệnh" to RealmResourceType.QI_BLOOD
                        } else {
                            stopAutoReason = "Sinh Mệnh không đủ 99 để hoàn tất Rèn Luyện."
                        }
                    } else {
                        val gain = stats.cycleYieldEstimate
                        val staminaCostStr = GameFormulas.formatDecimal(stats.cycleStaminaCost, 0)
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

                    // Mastery XP gain for equipped Công Pháp (3), Võ Kỹ (4), Bí Thuật (2) & Bản Mệnh
                    val equippedIds = (
                        current.equippedCongPhapIds.take(GameCatalog.MAX_CONG_PHAP_SLOTS) +
                            current.equippedVoKyIds.take(GameCatalog.MAX_VO_KY_SLOTS) +
                            current.equippedBiThuatIds.take(GameCatalog.MAX_BI_THUAT_SLOTS)
                        ).distinct()
                    val mindFactor = 1.0 + stats.total.ngoTinh * 0.02
                    if (equippedIds.isNotEmpty()) {
                        val updatedMap = ownedMartial.toMutableMap()
                        equippedIds.forEach { artId ->
                            val existing = updatedMap[artId] ?: return@forEach
                            if (GameFormulas.isMartialMastered(existing.masteryXp)) return@forEach
                            val def = GameCatalog.martialArtById(artId) ?: return@forEach
                            val xpGain = (12.0 * mindFactor) / def.rarity.masteryXpScale
                            val nextXp = min(GameFormulas.MASTERY_MAX_XP, existing.masteryXp + xpGain)
                            updatedMap[artId] = existing.copy(masteryXp = nextXp)
                            if (GameFormulas.isMartialMastered(nextXp)) {
                                jobCompletedText = "${def.name} đã đạt Tầng 10 Viên Mãn! Chỉ số khắc cốt vĩnh viễn."
                            }
                        }
                        ownedMartial = updatedMap
                    }

                    if (GameFormulas.isCoreBanMenhActive(current) && !GameFormulas.isMartialMastered(coreMasteryXp)) {
                        val coreDef = GameCatalog.coreMartialDefForTier(current.coreMartialTier)
                        val coreGain = (12.0 * mindFactor) / coreDef.rarity.masteryXpScale
                        val nextCoreXp = min(GameFormulas.MASTERY_MAX_XP, coreMasteryXp + coreGain)
                        coreMasteryXp = nextCoreXp
                        if (GameFormulas.isMartialMastered(nextCoreXp)) {
                            jobCompletedText = "${coreDef.name} đã đạt Tầng 10 Viên Mãn!"
                        }
                    }

                    isCultivating = false
                }
            }

            // 1b. Paid Auto-Seclusion
            if (autoSeclusionCooldownSec > 0.0) {
                autoSeclusionCooldownSec = (autoSeclusionCooldownSec - dt).coerceAtLeast(0.0)
            }
            if (autoCultivate && autoRemaining > 0.0 && current.isQiBloodUnlocked && autoSeclusionCooldownSec <= 0.0) {
                val maxSupported = GameFormulas.maxSupportedRealmForEquippedMartial(current)
                val hitPhamMax = current.majorRealm == MajorRealm.PHAM_TRAN &&
                    cultProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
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
                            val gain = 1.0 + GameFormulas.voQuanTrainingBuff(current)
                            val before = cultProgress
                            cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + gain)
                            val delta = cultProgress - before
                            cycleCompletedGain = "+${GameFormulas.formatDecimal(delta, 0)} Khí Huyết  -99 Sinh Mệnh" to RealmResourceType.QI_BLOOD
                        }
                        RealmResourceType.INTERNAL_FORCE -> {
                            cultProgress += 1.0
                            cycleCompletedGain = "+1 Nội Kình  -99 Sinh Mệnh" to RealmResourceType.INTERNAL_FORCE
                        }
                        RealmResourceType.TRANSFORM_FORCE -> {
                            cultProgress += 1.0
                            cycleCompletedGain = "+1 Hóa Kình  -99 Sinh Mệnh" to RealmResourceType.TRANSFORM_FORCE
                        }
                        RealmResourceType.TRUE_QI -> {
                            cultProgress += 1.0
                            cycleCompletedGain = "+1 Chân Khí  -99 Sinh Mệnh" to RealmResourceType.TRUE_QI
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
                    val spiritMult = if (plot.isSpiritEye) GameCatalog.SPIRIT_EYE_SPEED_MULTIPLIER else 1.0
                    val speedBonus = GameCatalog.soilSpeedMultiplier(plot.soilLevel) * spiritMult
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
                            val cap = current.realmDefinition.baseStatCap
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

            if (reachedLifespan) {
                isCultivating = false
                autoCultivate = false
                activeJob = null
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
                totalCopper = totalCopper,
                cultivationProgress = cultProgress,
                cultivationMax = GameFormulas.cultivationMaxFor(current.majorRealm, current.subRealm),
                baseStats = baseStats,
                ownedMartialArts = ownedMartial,
                coreMartialMasteryXp = coreMasteryXp,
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
        deceasedToast?.let { emitToast(it, isPositive = false) }
    }

    private fun temperStatByLabel(stats: StatBlock, label: String, cap: Int): StatBlock = when (label) {
        "Lực Đạo", "Sức Mạnh" -> stats.copy(lucDao = min(cap, stats.lucDao + 1))
        "Thân Pháp" -> stats.copy(thanPhap = min(cap, stats.thanPhap + 1))
        "Thể Phách", "Thể Chất" -> stats.copy(thePhach = min(cap, stats.thePhach + 1))
        "Ngộ Tính" -> stats.copy(ngoTinh = min(cap, stats.ngoTinh + 1))
        "Căn Cơ", "Tinh Thần" -> stats.copy(canCo = min(cap, stats.canCo + 1))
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
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa, hãy khởi đầu hành trình mới.", isPositive = false)
            return
        }
        if (!current.isQiBloodUnlocked) {
            val msg = if (!current.hasJoinedSect) {
                "Chưa nhập môn! Đến Địa Đồ → Võ Quán nộp 10 Bạc và hoàn tất Khai Mạch."
            } else {
                "Chưa đả thông Kinh Mạch! Đến Võ Quán hoàn tất Bộ Vật Phẩm Khai Mạch để mở Khí Huyết."
            }
            emitToast(msg, isPositive = false)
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
        if (current.majorRealm == MajorRealm.PHAM_TRAN &&
            current.cultivationProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
        ) {
            emitToast("Khí Huyết đạt cực hạn 999! Hãy bấm Đột Phá lên Minh Kình.", isPositive = true)
            return
        }
        if (current.majorRealm == MajorRealm.PHAM_TRAN) {
            if (current.hp < 99.0) {
                emitToast(
                    "Cần tối thiểu 99 Sinh Mệnh để Rèn Luyện! Hãy nghỉ ngơi hoặc dùng đan dược.",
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
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa, không thể Tự Động tu luyện.", isPositive = false)
            return
        }
        if (!current.isQiBloodUnlocked) {
            val msg = if (!current.hasJoinedSect) {
                "Cần nhập môn Võ Quán & hoàn tất Khai Mạch trước khi treo máy Tự Động."
            } else {
                "Cần hoàn tất Bộ Vật Phẩm Khai Mạch tại Võ Quán trước khi Tự Động."
            }
            emitToast(msg, isPositive = false)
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
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (!current.isQiBloodUnlocked) {
            val msg = if (!current.hasJoinedSect) {
                "Chưa nhập môn! Đến Địa Đồ → Võ Quán nộp 10 Bạc và hoàn tất Khai Mạch."
            } else {
                "Chưa đả thông Kinh Mạch! Đến Võ Quán hoàn tất Bộ Vật Phẩm Khai Mạch."
            }
            emitToast(msg, isPositive = false)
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
        if (current.majorRealm == MajorRealm.PHAM_TRAN &&
            current.cultivationProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
        ) {
            emitToast("Khí Huyết đạt cực hạn 999! Hãy bấm Đột Phá lên Minh Kình.", isPositive = true)
            return
        }
        if (current.hp < 99.0) {
            emitToast("Cần tối thiểu 99 Sinh Mệnh để Bế Quan rèn luyện!", isPositive = false)
            return
        }

        var gainText = "+1 Khí Huyết  -99 Sinh Mệnh"
        val resType = current.activeResourceType
        _state.update { s ->
            val nextHp = (s.hp - 99.0).coerceAtLeast(0.0)
            when (s.activeResourceType) {
                RealmResourceType.QI_BLOOD -> {
                    val gain = 1.0 + GameFormulas.voQuanTrainingBuff(s)
                    val nextQi = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, s.cultivationProgress + gain)
                    val delta = (nextQi - s.cultivationProgress).coerceAtLeast(0.0)
                    gainText = "+${GameFormulas.formatDecimal(delta, 0)} Khí Huyết  -99 Sinh Mệnh"
                    s.copy(
                        hp = nextHp,
                        cultivationProgress = nextQi
                    )
                }
                RealmResourceType.INTERNAL_FORCE -> {
                    gainText = "+1 Nội Kình  -99 Sinh Mệnh"
                    s.copy(hp = nextHp, cultivationProgress = s.cultivationProgress + 1.0)
                }
                RealmResourceType.TRANSFORM_FORCE -> {
                    gainText = "+1 Hóa Kình  -99 Sinh Mệnh"
                    s.copy(hp = nextHp, cultivationProgress = s.cultivationProgress + 1.0)
                }
                RealmResourceType.TRUE_QI -> {
                    gainText = "+1 Chân Khí  -99 Sinh Mệnh"
                    s.copy(hp = nextHp, cultivationProgress = s.cultivationProgress + 1.0)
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
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (!current.isQiBloodUnlocked) {
            emitToast("Cần nhập môn Võ Quán & hoàn tất Khai Mạch trước khi mua Tự Động.", isPositive = false)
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
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa, không thể đột phá.", isPositive = false)
            return
        }
        val preview = GameFormulas.breakthroughPreview(current)
        if (!preview.canBreakthrough) {
            emitToast("Chưa đủ điều kiện để đột phá.", isPositive = false)
            return
        }

        _state.update { s ->
            val updated = if (s.majorRealm == MajorRealm.PHAM_TRAN) {
                val lockedPct = GameFormulas.activeQiBloodBonusPercent(s)
                val convertedInternal = GameFormulas.convertQiBloodToInternalForce(s.cultivationProgress)
                val cap = MajorRealm.MINH_KINH.baseStatCap
                s.copy(
                    majorRealm = MajorRealm.MINH_KINH,
                    subRealm = SubRealm.HA,
                    cultivationProgress = convertedInternal,
                    cultivationMax = GameFormulas.cultivationMaxFor(MajorRealm.MINH_KINH, SubRealm.HA),
                    lockedQiBloodBonusPct = lockedPct,
                    isCultivating = false,
                    cycleElapsedSec = 0.0,
                    baseStats = addAllStatsCapped(s.baseStats, 2, cap)
                )
            } else {
                val req = GameFormulas.breakthroughRequirement(s.majorRealm, s.subRealm)
                val nextSub = s.subRealm.next(includeHidden = false)
                if (nextSub != null) {
                    val cap = s.majorRealm.baseStatCap
                    s.copy(
                        subRealm = nextSub,
                        cultivationProgress = (s.cultivationProgress - req).coerceAtLeast(0.0),
                        cultivationMax = GameFormulas.cultivationMaxFor(s.majorRealm, nextSub),
                        isCultivating = false,
                        cycleElapsedSec = 0.0,
                        baseStats = addAllStatsCapped(s.baseStats, 2, cap)
                    )
                } else {
                    val nextMajor = s.majorRealm.next() ?: s.majorRealm
                    val cap = nextMajor.baseStatCap
                    val transitionedProgress = if (s.majorRealm.resourceType == nextMajor.resourceType) {
                        (s.cultivationProgress - req).coerceAtLeast(0.0)
                    } else {
                        s.cultivationProgress / 100.0
                    }
                    s.copy(
                        majorRealm = nextMajor,
                        subRealm = SubRealm.HA,
                        cultivationProgress = transitionedProgress,
                        cultivationMax = GameFormulas.cultivationMaxFor(nextMajor, SubRealm.HA),
                        isCultivating = false,
                        cycleElapsedSec = 0.0,
                        baseStats = addAllStatsCapped(s.baseStats, 4, cap)
                    )
                }
            }
            val newComputed = GameFormulas.computeStats(updated)
            updated.copy(
                hp = newComputed.maxHp,
                maxHp = newComputed.maxHp,
                stamina = newComputed.maxStamina,
                maxStamina = newComputed.maxStamina,
                maxSatiety = newComputed.maxSatiety
            )
        }

        _showBreakthroughDialog.value = false
        emitToast("Đột phá thành công! Đạt cảnh giới ${_state.value.fullRealmTitle}!", isPositive = true)
        triggerAutoSave()
    }

    private fun addAllStatsCapped(b: StatBlock, delta: Int, cap: Int): StatBlock = StatBlock(
        lucDao = min(cap, b.lucDao + delta),
        thanPhap = min(cap, b.thanPhap + delta),
        thePhach = min(cap, b.thePhach + delta),
        ngoTinh = min(cap, b.ngoTinh + delta),
        canCo = min(cap, b.canCo + delta)
    )

    // ==================== MARTIAL ARTS (TAB 1 - TÀNG KINH) ====================
    fun equipMartialSlot(artId: String) {
        if (artId == GameCatalog.CORE_MARTIAL_ID) {
            emitToast("Cửu Tiêu Thập Tuyệt Quyết luôn vận hành tại vị trí Bản Mệnh trung tâm.")
            return
        }
        val def = GameCatalog.martialArtById(artId) ?: return
        val current = _state.value
        val owned = current.ownedMartialArts[artId] ?: return
        if (GameFormulas.isMartialMastered(owned.masteryXp)) {
            emitToast("${def.name} đã đạt Viên Mãn, thuộc tính đã cộng vĩnh viễn!", isPositive = true)
            return
        }
        when (def.type) {
            MartialType.CONG_PHAP -> {
                if (artId in current.equippedCongPhapIds) {
                    emitToast("${def.name} đã được gắn rồi.")
                    return
                }
                val next = if (current.equippedCongPhapIds.size < GameCatalog.MAX_CONG_PHAP_SLOTS) {
                    current.equippedCongPhapIds + artId
                } else {
                    current.equippedCongPhapIds.dropLast(1) + artId
                }
                _state.update { it.copy(equippedCongPhapIds = next) }
                emitToast("Đã gắn Công Pháp (${next.size}/${GameCatalog.MAX_CONG_PHAP_SLOTS}): ${def.name}.")
            }
            MartialType.VO_KY -> {
                if (artId in current.equippedVoKyIds) {
                    emitToast("${def.name} đã được gắn rồi.")
                    return
                }
                val next = if (current.equippedVoKyIds.size < GameCatalog.MAX_VO_KY_SLOTS) {
                    current.equippedVoKyIds + artId
                } else {
                    current.equippedVoKyIds.dropLast(1) + artId
                }
                _state.update { it.copy(equippedVoKyIds = next) }
                emitToast("Đã gắn Võ Kỹ (${next.size}/${GameCatalog.MAX_VO_KY_SLOTS}): ${def.name}.")
            }
            MartialType.BI_THUAT -> {
                if (artId in current.equippedBiThuatIds) {
                    emitToast("${def.name} đã được gắn rồi.")
                    return
                }
                val next = if (current.equippedBiThuatIds.size < GameCatalog.MAX_BI_THUAT_SLOTS) {
                    current.equippedBiThuatIds + artId
                } else {
                    current.equippedBiThuatIds.dropLast(1) + artId
                }
                _state.update { it.copy(equippedBiThuatIds = next) }
                emitToast("Đã gắn Bí Thuật (${next.size}/${GameCatalog.MAX_BI_THUAT_SLOTS}): ${def.name}.")
            }
        }
        triggerAutoSave()
    }

    fun unequipMartialArt(artId: String) {
        val current = _state.value
        val name = GameCatalog.martialArtById(artId)?.name ?: "Bí tịch"
        when {
            artId in current.equippedCongPhapIds -> {
                _state.update { it.copy(equippedCongPhapIds = it.equippedCongPhapIds - artId) }
                emitToast("Đã tháo $name.")
            }
            artId in current.equippedVoKyIds -> {
                _state.update { it.copy(equippedVoKyIds = it.equippedVoKyIds - artId) }
                emitToast("Đã tháo $name.")
            }
            artId in current.equippedBiThuatIds -> {
                _state.update { it.copy(equippedBiThuatIds = it.equippedBiThuatIds - artId) }
                emitToast("Đã tháo $name.")
            }
        }
    }

    fun unequipMartialSlot(type: MartialType) {
        val current = _state.value
        when (type) {
            MartialType.CONG_PHAP -> {
                val id = current.equippedCongPhapIds.lastOrNull() ?: return
                unequipMartialArt(id)
            }
            MartialType.VO_KY -> {
                val id = current.equippedVoKyIds.lastOrNull() ?: return
                unequipMartialArt(id)
            }
            MartialType.BI_THUAT -> {
                val id = current.equippedBiThuatIds.lastOrNull() ?: return
                unequipMartialArt(id)
            }
        }
    }

    fun toggleEquipMartialArt(artId: String) {
        val def = GameCatalog.martialArtById(artId) ?: return
        val current = _state.value
        if (!current.ownedMartialArts.containsKey(artId)) return
        val equipped = artId in current.equippedCongPhapIds ||
            artId in current.equippedVoKyIds ||
            artId in current.equippedBiThuatIds
        if (equipped) {
            unequipMartialArt(artId)
        } else {
            equipMartialSlot(artId)
        }
    }

    fun thamNgoMartialArt(artId: String) {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }

        if (artId == GameCatalog.CORE_MARTIAL_ID) {
            if (!GameFormulas.isCoreBanMenhActive(current)) {
                emitToast("Hãy hoàn tất nhập môn Võ Quán để kích hoạt Cửu Tiêu Thập Tuyệt Quyết.", isPositive = false)
                return
            }
            if (GameFormulas.isMartialMastered(current.coreMartialMasteryXp)) {
                emitToast("Cửu Tiêu Thập Tuyệt Quyết đã đạt Tầng 10 Viên Mãn!", isPositive = true)
                return
            }
            val coreDef = GameCatalog.coreMartialDefForTier(current.coreMartialTier)
            val cost = GameCatalog.thamNgoCost(coreDef.rarity)
            if (current.totalCopper < cost) {
                emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để Tham Ngộ ${coreDef.name}.", isPositive = false)
                return
            }
            val stats = GameFormulas.computeStats(current)
            val xpGain = GameCatalog.THAM_NGO_BASE_XP * (1.0 + stats.total.ngoTinh * 0.015)
            val nextXp = min(GameFormulas.MASTERY_MAX_XP, current.coreMartialMasteryXp + xpGain)
            _state.update { s ->
                s.copy(
                    totalCopper = s.totalCopper - cost,
                    coreMartialMasteryXp = nextXp
                )
            }
            emitToast(
                if (GameFormulas.isMartialMastered(nextXp)) {
                    "${coreDef.name} đã đạt Tầng 10 Viên Mãn!"
                } else {
                    "Tham Ngộ ${coreDef.name}: +${GameFormulas.formatDecimal(xpGain, 0)} Thuần Thục"
                },
                isPositive = true
            )
            triggerAutoSave()
            return
        }

        val def = GameCatalog.martialArtById(artId) ?: return
        val owned = current.ownedMartialArts[artId] ?: return
        if (GameFormulas.isMartialMastered(owned.masteryXp)) {
            emitToast("${def.name} đã đạt Tầng 10 Viên Mãn (100%)!", isPositive = true)
            return
        }
        val cost = GameCatalog.thamNgoCost(def.rarity)
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để Tham Ngộ ${def.name}.", isPositive = false)
            return
        }

        val beforePerm = GameFormulas.computePermanentMastery(current)
        val stats = GameFormulas.computeStats(current)
        val xpGain = GameCatalog.THAM_NGO_BASE_XP * (1.0 + stats.total.ngoTinh * 0.015)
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
                "${def.name} đã đạt Tầng 10 Viên Mãn (100%)! Thuộc tính cộng vĩnh viễn."
            else ->
                "Tham Ngộ ${def.name}: +${GameFormulas.formatDecimal(xpGain, 0)} Thuần Thục"
        }
        emitToast(toastMsg, isPositive = true)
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
        if (current.coreMartialTier >= GameCatalog.MAX_CORE_MARTIAL_TIER) {
            emitToast("Cửu Tiêu Thập Tuyệt Quyết đã tiến hóa tới Cửu Phẩm tối thượng!", isPositive = true)
            return
        }
        val nextTier = current.coreMartialTier + 1
        val reqRealm = when (nextTier) {
            2 -> MajorRealm.PHAM_TRAN
            3, 4 -> MajorRealm.MINH_KINH
            5 -> MajorRealm.AM_KINH
            6 -> MajorRealm.TONG_SU
            7 -> MajorRealm.DAI_TONG_SU
            else -> MajorRealm.HAU_THIEN
        }
        if (current.majorRealm.order < reqRealm.order) {
            emitToast("Cần cảnh giới ${reqRealm.displayName} để tiến hóa Bản Mệnh lên bậc $nextTier.", isPositive = false)
            return
        }
        val cost = GameCatalog.coreMartialUpgradeCost(current.coreMartialTier)
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để tiến hóa Cửu Tiêu Thập Tuyệt Quyết.", isPositive = false)
            return
        }
        val nextRarity = ItemRarity.fromTier(nextTier)
        _state.update { s ->
            s.copy(
                totalCopper = s.totalCopper - cost,
                coreMartialTier = nextTier
            )
        }
        emitToast("Cửu Tiêu Thập Tuyệt Quyết tiến hóa lên ${nextRarity.displayName} (Bậc $nextTier/9)!", isPositive = true)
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
            emitToast("Cần nhập môn Thanh Vân Võ Quán (10 Bạc) trước khi Khai Mạch.", isPositive = false)
            return
        }
        if (!current.hasFullKhaiMachSet) {
            emitToast(
                "Cần thu thập đủ ${GameCatalog.khaiMachItems.size} vật phẩm Khai Mạch (${current.ownedKhaiMachItemIds.size}/${GameCatalog.khaiMachItems.size}).",
                isPositive = false
            )
            return
        }
        _state.update { s ->
            s.copy(hasCompletedKhaiMach = true)
        }
        emitToast("Khai Mạch thành công! Đã mở khóa tầng Khí Huyết và Công Pháp Bản Mệnh!", isPositive = true)
        triggerAutoSave()
    }

    fun upgradeEstate() {
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        if (current.estateLevel >= GameCatalog.MAX_ESTATE_LEVEL) {
            emitToast("Tiểu Viện đã đạt cảnh giới tối thượng Cửu Tiêu Trạch Viện (Cấp 10)!", isPositive = true)
            return
        }
        val cost = GameCatalog.estateUpgradeCost(current.estateLevel)
        if (current.totalCopper < cost) {
            emitToast("Cần ${GameFormulas.formatCurrencyCompact(cost)} để nâng cấp Tiểu Viện.", isPositive = false)
            return
        }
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

    // ==================== CONSUMABLES ====================
    fun useConsumable(consumableId: String) {
        val def = GameCatalog.consumableById(consumableId) ?: return
        val current = _state.value
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val count = current.consumables[consumableId] ?: 0
        if (count <= 0) return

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

        if (def.statTemperAll > 0) {
            val cap = current.realmDefinition.baseStatCap
            val b = current.baseStats
            if (b.lucDao >= cap && b.thanPhap >= cap && b.thePhach >= cap &&
                b.ngoTinh >= cap && b.canCo >= cap
            ) {
                emitToast("5 chỉ số căn cốt đã chạm trần $cap của cảnh giới ${current.majorRealm.displayName}!", isPositive = false)
                return
            }
        }

        if (def.masteryXpBoost > 0 &&
            current.equippedCongPhapIds.isEmpty() &&
            current.equippedVoKyIds.isEmpty() &&
            current.equippedBiThuatIds.isEmpty() &&
            !GameFormulas.isCoreBanMenhActive(current)
        ) {
            emitToast("Hãy gắn ít nhất 1 Công Pháp, Võ Kỹ hoặc Bí Thuật trước khi dùng trà ngộ võ.", isPositive = false)
            return
        }

        _state.update { s ->
            val stats = GameFormulas.computeStats(s)
            val nextConsumables = s.consumables.toMutableMap().apply {
                val rem = (this[consumableId] ?: 0) - 1
                if (rem <= 0) remove(consumableId) else this[consumableId] = rem
            }
            var cult = s.cultivationProgress
            if (def.isPreciousMeat && s.isQiBloodUnlocked && def.resourceGain > 0.0) {
                cult = when (s.activeResourceType) {
                    RealmResourceType.QI_BLOOD -> min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cult + def.resourceGain)
                    RealmResourceType.INTERNAL_FORCE -> cult + def.resourceGain * 0.30
                    RealmResourceType.TRANSFORM_FORCE -> cult + def.resourceGain * 0.25
                    RealmResourceType.TRUE_QI -> cult + def.resourceGain * 0.20
                    RealmResourceType.LOCKED -> cult
                }
            } else {
                cult = when (def.targetResource) {
                    RealmResourceType.QI_BLOOD -> min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cult + def.resourceGain)
                    RealmResourceType.INTERNAL_FORCE,
                    RealmResourceType.TRANSFORM_FORCE,
                    RealmResourceType.TRUE_QI -> cult + def.resourceGain
                    else -> cult
                }
            }
            val nextBase = if (def.statTemperAll > 0) {
                addAllStatsCapped(s.baseStats, def.statTemperAll, s.realmDefinition.baseStatCap)
            } else s.baseStats

            val nextMartial = if (def.masteryXpBoost > 0) {
                val map = s.ownedMartialArts.toMutableMap()
                (s.equippedCongPhapIds + s.equippedVoKyIds + s.equippedBiThuatIds).forEach { id ->
                    map[id]?.let { owned ->
                        map[id] = owned.copy(masteryXp = min(GameFormulas.MASTERY_MAX_XP, owned.masteryXp + def.masteryXpBoost))
                    }
                }
                map
            } else s.ownedMartialArts

            val nextCoreXp = if (def.masteryXpBoost > 0 && GameFormulas.isCoreBanMenhActive(s)) {
                min(GameFormulas.MASTERY_MAX_XP, s.coreMartialMasteryXp + def.masteryXpBoost)
            } else s.coreMartialMasteryXp

            val satietyGain = if (def.satietyRestore > 0.0) def.satietyRestore
            else if (def.isPreciousMeat) 45.0 else 0.0

            s.copy(
                consumables = nextConsumables,
                hp = min(stats.maxHp, s.hp + def.hpRestore),
                stamina = min(stats.maxStamina, s.stamina + def.staminaRestore),
                satiety = min(stats.maxSatiety, s.satiety + satietyGain),
                cultivationProgress = cult,
                baseStats = nextBase,
                ownedMartialArts = nextMartial,
                coreMartialMasteryXp = nextCoreXp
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
        val plotLabel = if (plot.isSpiritEye) "Linh Nhãn Trung Tâm" else "Mẫu ${index + 1}"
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

        val bonusYield = GameCatalog.soilYieldBonus(plot.soilLevel) +
            if (plot.isSpiritEye) GameCatalog.SPIRIT_EYE_EXTRA_YIELD else 0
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
        val spiritSuffix = if (plot.isSpiritEye) " (Linh Nhãn +${GameCatalog.SPIRIT_EYE_EXTRA_YIELD})" else ""
        emitToast("Thu hoạch +$qty ${seed.cropName}$spiritSuffix vào Kho Điền Viên!")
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
                val bonus = GameCatalog.soilYieldBonus(plot.soilLevel) +
                    if (plot.isSpiritEye) GameCatalog.SPIRIT_EYE_EXTRA_YIELD else 0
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
        if (current.isDeceased) {
            emitToast("Nhân vật đã Tọa Hóa.", isPositive = false)
            return
        }
        val qty = current.crops[cropId] ?: 0
        if (qty <= 0) return

        val hasVitals = seed.restoreFullVitals || seed.hpRestore > 0.0 || seed.staminaRestore > 0.0
        val hasStatBoost = seed.statBoost.lucDao > 0 || seed.statBoost.thanPhap > 0 ||
            seed.statBoost.thePhach > 0 || seed.statBoost.ngoTinh > 0 || seed.statBoost.canCo > 0
        val qiUnlocked = current.isQiBloodUnlocked

        if (!qiUnlocked && !hasVitals && !hasStatBoost) {
            emitToast("Chưa nhập môn Võ Quán nên chưa thể hấp thu Khí Huyết từ dược liệu.", isPositive = false)
            return
        }

        val satGain = GameFormulas.effectiveSeedSatietyRestore(seed)
        _state.update { s ->
            val cap = s.realmDefinition.baseStatCap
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

            tempState.copy(
                crops = nextCrops,
                cultivationProgress = nextCult,
                hp = nextHp,
                maxHp = stats.maxHp,
                stamina = nextStam,
                maxStamina = stats.maxStamina,
                satiety = nextSatiety,
                maxSatiety = stats.maxSatiety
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
            val eqCongPhap = if (starterId !in s.equippedCongPhapIds && s.equippedCongPhapIds.size < GameCatalog.MAX_CONG_PHAP_SLOTS) {
                s.equippedCongPhapIds + starterId
            } else s.equippedCongPhapIds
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
                equippedCongPhapIds = eqCongPhap
            )
        }
        val khNote = if (_state.value.hasCompletedKhaiMach) "" else " • Hãy thu thập Bộ Vật Phẩm Khai Mạch để mở khóa Khí Huyết!"
        emitToast("Đã Nhập Môn Ký Danh Đệ Tử! Truyền thụ Bát Đoạn Cẩm & +3 Khí Huyết Đan$khNote", isPositive = true)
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
        val copperCost = GameCatalog.SECT_PRACTICE_COST_COPPER
        if (current.totalCopper < copperCost) {
            emitToast("Không đủ 9 Bạc để khảo hạch Võ Quán!", isPositive = false)
            return
        }
        val staminaCost = GameCatalog.SECT_PRACTICE_STAMINA_COST
        if (current.stamina < staminaCost) {
            emitToast("Cần ${staminaCost.toInt()} Thể Lực để khảo hạch Võ Quán.", isPositive = false)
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
                totalCopper = s.totalCopper - copperCost,
                stamina = (s.stamina - staminaCost).coerceAtLeast(0.0),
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
            emitToast("Khảo hạch Võ Quán (-9 Bạc): +${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} Cống Hiến.", isPositive = true)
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
            val eqBt = if (def.type == MartialType.BI_THUAT && s.equippedBiThuatIds.size < GameCatalog.MAX_BI_THUAT_SLOTS) {
                s.equippedBiThuatIds + artId
            } else s.equippedBiThuatIds
            s.copy(
                totalCopper = s.totalCopper - def.priceCopper,
                ownedMartialArts = owned,
                equippedCongPhapIds = eqCp,
                equippedVoKyIds = eqVk,
                equippedBiThuatIds = eqBt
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

            s.copy(
                foods = nextFoods,
                hp = min(stats.maxHp, s.hp + def.hpRestore),
                stamina = min(stats.maxStamina, s.stamina + def.staminaRestore),
                satiety = min(stats.maxSatiety, s.satiety + satGain),
                cultivationProgress = nextCult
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
        emitToast("Thưởng thức ${def.name}: +${def.hpRestore.toInt()} Sinh Mệnh, +${satGain.toInt()} Độ No$extraNote.")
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
