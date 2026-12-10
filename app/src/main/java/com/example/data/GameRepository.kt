package com.example.data

import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameSnapshotInfo
import com.example.model.GameState
import com.example.model.MajorRealm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

class GameRepository(private val dao: GameSaveDao) {

    companion object {
        const val SLOT_AUTOSAVE = "autosave"
        const val SLOT_MANUAL = "manual_1"
        const val MAX_OFFLINE_CATCHUP_SEC = 3600.0 * 24.0 * 7.0 // tối đa 7 ngày ngoại tuyến

        fun applyOfflineCatchup(parsed: GameState, nowEpochMs: Long): Pair<GameState, Double> {
            if (parsed.isDeceased || GameFormulas.hasExhaustedLifespan(parsed)) {
                return parsed.copy(
                    isDeceased = true,
                    isCultivating = false,
                    autoCultivate = false,
                    activeJob = null,
                    lastUpdatedEpochMs = nowEpochMs
                ) to 0.0
            }

            val rawElapsedSec = ((nowEpochMs - parsed.lastUpdatedEpochMs) / 1000.0)
                .coerceIn(0.0, MAX_OFFLINE_CATCHUP_SEC)

            if (rawElapsedSec < 2.0) {
                return parsed.copy(lastUpdatedEpochMs = nowEpochMs) to 0.0
            }

            val maxDays = GameFormulas.maxLifespanElapsedDays(parsed)
            val remainingDays = (maxDays - parsed.inGameElapsedDays).coerceAtLeast(0.0)
            val maxRemainingLifeSec = remainingDays * GameCatalog.REAL_SECONDS_PER_GAME_DAY
            val effectiveSec = min(rawElapsedSec, maxRemainingLifeSec)
            val nextElapsedDays = min(maxDays, parsed.inGameElapsedDays + effectiveSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY)
            val reachedLifespanCap = nextElapsedDays >= maxDays && maxDays > 0.0

            val computed = GameFormulas.computeStats(parsed)
            val daysDelta = effectiveSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY
            var newHp = min(computed.maxHp, parsed.hp + computed.hpRegenPerSec * effectiveSec)
            val newStam = min(computed.maxStamina, parsed.stamina + computed.staminaRegenPerSec * effectiveSec)
            val newSatiety = (parsed.satiety - daysDelta * GameCatalog.SATIETY_DECAY_PER_GAME_DAY * computed.satietyDecayMultiplier)
                .coerceIn(0.0, GameCatalog.SATIETY_MAX)
            val newTuitionCd = (parsed.tuitionCooldownSec - effectiveSec).coerceAtLeast(0.0)

            var cultProgress = parsed.cultivationProgress
            var isCultivating = parsed.isCultivating
            var cycleElapsed = parsed.cycleElapsedSec
            var totalCycles = parsed.totalCyclesCompleted
            var ownedMartial = parsed.ownedMartialArts
            var coreMasteryXp = parsed.coreMartialMasteryXp
            var autoCultivate = parsed.autoCultivate
            var autoRemaining = parsed.autoCultivateRemainingSec

            // Tiến độ Hành công / Tu luyện ngoại tuyến
            if (parsed.isQiBloodUnlocked) {
                if (isCultivating) {
                    val speedMult = 1.0 + (computed.cultivationSpeedBonusPct / 100.0)
                    val totalCycleTime = cycleElapsed + effectiveSec * speedMult
                    if (totalCycleTime >= GameCatalog.CHU_THIEN_DURATION_SEC) {
                        var didCycle = false
                        if (parsed.majorRealm == MajorRealm.PHAM_TRAN) {
                            if (newHp >= 99.0) {
                                newHp = (newHp - 99.0).coerceAtLeast(0.0)
                                cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + computed.cycleYieldEstimate)
                                didCycle = true
                            }
                        } else {
                            cultProgress += computed.cycleYieldEstimate
                            didCycle = true
                        }
                        if (didCycle) {
                            totalCycles += 1
                            val mindFactor = 1.0 + computed.total.ngoTinh * 0.02
                            val equippedIds = (parsed.equippedCongPhapIds.take(GameCatalog.MAX_CONG_PHAP_SLOTS) +
                                parsed.equippedVoKyIds.take(GameCatalog.MAX_VO_KY_SLOTS) +
                                parsed.equippedBiThuatIds.take(GameCatalog.MAX_BI_THUAT_SLOTS)).distinct()
                            if (equippedIds.isNotEmpty()) {
                                val updatedMap = ownedMartial.toMutableMap()
                                equippedIds.forEach { artId ->
                                    val existing = updatedMap[artId] ?: return@forEach
                                    if (GameFormulas.isMartialMastered(existing.masteryXp)) return@forEach
                                    val def = GameCatalog.martialArtById(artId) ?: return@forEach
                                    val xpGain = (12.0 * mindFactor) / def.rarity.masteryXpScale
                                    updatedMap[artId] = existing.copy(
                                        masteryXp = min(GameFormulas.MASTERY_MAX_XP, existing.masteryXp + xpGain)
                                    )
                                }
                                ownedMartial = updatedMap
                            }
                            if (GameFormulas.isCoreBanMenhActive(parsed) && !GameFormulas.isMartialMastered(coreMasteryXp)) {
                                val coreDef = GameCatalog.coreMartialDefForTier(parsed.coreMartialTier)
                                val xpGain = (12.0 * mindFactor) / coreDef.rarity.masteryXpScale
                                coreMasteryXp = min(GameFormulas.MASTERY_MAX_XP, coreMasteryXp + xpGain)
                            }
                        }
                        isCultivating = false
                        cycleElapsed = 0.0
                    } else {
                        cycleElapsed = totalCycleTime
                    }
                }

                if (autoCultivate && autoRemaining > 0.0) {
                    val maxSupported = GameFormulas.maxSupportedRealmForEquippedMartial(parsed)
                    if (parsed.majorRealm.order <= maxSupported.order) {
                        val usedAutoSec = min(effectiveSec, autoRemaining)
                        autoRemaining = (autoRemaining - usedAutoSec).coerceAtLeast(0.0)
                        if (autoRemaining <= 0.0) autoCultivate = false

                        val possibleByTime = floor(usedAutoSec).toInt()
                        val possibleByHp = floor(newHp / 99.0).toInt()
                        val execTicks = min(possibleByTime, possibleByHp)
                        if (execTicks > 0) {
                            if (parsed.majorRealm == MajorRealm.PHAM_TRAN) {
                                val gainPerTick = 1.0 + GameFormulas.voQuanTrainingBuff(parsed)
                                val room = (GameCatalog.PHAM_TRAN_MAX_QI_BLOOD - cultProgress).coerceAtLeast(0.0)
                                val neededTicks = if (gainPerTick > 0.0) ceil(room / gainPerTick).toInt() else 0
                                val actualTicks = min(execTicks, neededTicks)
                                newHp = (newHp - actualTicks * 99.0).coerceAtLeast(0.0)
                                cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + actualTicks * gainPerTick)
                                if (cultProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) autoCultivate = false
                            } else {
                                newHp = (newHp - execTicks * 99.0).coerceAtLeast(0.0)
                                cultProgress += execTicks * 1.0
                            }
                        }
                    } else {
                        autoCultivate = false
                    }
                }
            }

            // Sinh trưởng Linh Điền (Linh Nhãn tăng tốc x2)
            val newPlots = parsed.plots.map { plot ->
                val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
                if (seed != null) {
                    val spiritMult = if (plot.isSpiritEye) GameCatalog.SPIRIT_EYE_SPEED_MULTIPLIER else 1.0
                    val speedMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel) * spiritMult
                    plot.copy(elapsedSeconds = min(seed.growSeconds, plot.elapsedSeconds + effectiveSec * speedMult))
                } else plot
            }

            // Thu nhập thụ động Sản Nghiệp
            val offlineBizCopper = (computed.passiveIncomePerMinCopper / 60.0) * effectiveSec

            // Hoàn tất công việc đang làm dở nếu đủ thời gian ngoại tuyến
            var nextCopper = parsed.totalCopper
            var nextConsumables = parsed.consumables
            var nextSeeds = parsed.seeds
            var nextActiveJob = parsed.activeJob
            if (nextActiveJob != null) {
                val jobDef = GameCatalog.jobById(nextActiveJob.jobId)
                if (jobDef == null) {
                    nextActiveJob = null
                } else {
                    val elapsedJob = nextActiveJob.elapsedSeconds + effectiveSec
                    if (elapsedJob >= jobDef.durationSeconds) {
                        nextCopper += jobDef.rewardCopper
                        val cId = jobDef.rewardConsumableId
                        if (cId != null && jobDef.rewardConsumableQty > 0) {
                            nextConsumables = nextConsumables.toMutableMap().apply {
                                this[cId] = (this[cId] ?: 0) + jobDef.rewardConsumableQty
                            }
                        }
                        val sId = jobDef.rewardSeedId
                        if (sId != null && jobDef.rewardSeedQty > 0) {
                            nextSeeds = nextSeeds.toMutableMap().apply {
                                this[sId] = (this[sId] ?: 0) + jobDef.rewardSeedQty
                            }
                        }
                        nextActiveJob = null
                    } else {
                        nextActiveJob = nextActiveJob.copy(elapsedSeconds = elapsedJob)
                    }
                }
            }

            val caughtUp = parsed.copy(
                inGameElapsedDays = nextElapsedDays,
                isDeceased = reachedLifespanCap,
                totalCopper = nextCopper,
                hp = newHp,
                maxHp = computed.maxHp,
                stamina = newStam,
                maxStamina = computed.maxStamina,
                satiety = newSatiety,
                maxSatiety = computed.maxSatiety,
                cultivationProgress = cultProgress,
                cultivationMax = GameFormulas.cultivationMaxFor(parsed.majorRealm, parsed.subRealm),
                tuitionCooldownSec = newTuitionCd,
                ownedMartialArts = ownedMartial,
                coreMartialMasteryXp = coreMasteryXp,
                isCultivating = if (reachedLifespanCap) false else isCultivating,
                autoCultivate = if (reachedLifespanCap) false else autoCultivate,
                autoCultivateRemainingSec = autoRemaining,
                cycleElapsedSec = cycleElapsed,
                totalCyclesCompleted = totalCycles,
                consumables = nextConsumables,
                seeds = nextSeeds,
                plots = newPlots,
                activeJob = if (reachedLifespanCap) null else nextActiveJob,
                pendingBusinessCopper = parsed.pendingBusinessCopper + offlineBizCopper,
                lastUpdatedEpochMs = nowEpochMs
            )
            return caughtUp to effectiveSec
        }
    }

    val saveSnapshots: Flow<List<GameSnapshotInfo>> = dao.observeAllSaves().map { list ->
        list.map {
            GameSnapshotInfo(
                slotKey = it.slotKey,
                characterName = it.characterName,
                realmLabel = it.realmLabel,
                totalCopper = it.totalCopper,
                savedAtMillis = it.savedAtMillis
            )
        }
    }

    suspend fun saveGame(slotKey: String, state: GameState): Long {
        val now = System.currentTimeMillis()
        val stamped = state.copy(lastUpdatedEpochMs = now)
        val entity = GameSaveEntity(
            slotKey = slotKey,
            characterName = stamped.characterName,
            realmLabel = stamped.fullRealmTitle,
            totalCopper = stamped.totalCopper,
            payloadJson = GameStateSerializer.toJson(stamped),
            savedAtMillis = now
        )
        dao.upsertSave(entity)
        return now
    }

    suspend fun loadGame(slotKey: String, applyOfflineProgress: Boolean): Pair<GameState, Double>? {
        val entity = dao.getSaveBySlot(slotKey) ?: return null
        val parsed = GameStateSerializer.fromJson(entity.payloadJson) ?: return null
        val now = System.currentTimeMillis()
        if (!applyOfflineProgress) return parsed.copy(lastUpdatedEpochMs = now) to 0.0
        return applyOfflineCatchup(parsed, now)
    }

    suspend fun clearAll() {
        dao.clearAllSaves()
    }
}

