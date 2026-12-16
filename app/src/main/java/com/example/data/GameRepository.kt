package com.example.data

import com.example.model.ActiveJob
import com.example.model.CourtyardActivity
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameSnapshotInfo
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.ProfessionProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

data class OfflineCatchupReport(
    val state: GameState,
    val elapsedSeconds: Double,
    val autoAteCount: Int = 0,
    val cultGain: Double = 0.0,
    val jobCopper: Long = 0L,
    val bizCopper: Double = 0.0,
    val pedestalXp: Double = 0.0,
    val masteredNames: List<String> = emptyList(),
    val examsCompleted: Int = 0,
    val battlesWon: Int = 0
)

class GameRepository(private val dao: GameSaveDao) {

    companion object {
        const val SLOT_AUTOSAVE = "autosave"
        const val SLOT_MANUAL = "manual_1"
        const val MAX_OFFLINE_CATCHUP_SEC = 3600.0 * 24.0 * 7.0 // tối đa 7 ngày ngoại tuyến

        fun applyOfflineCatchup(parsed: GameState, nowEpochMs: Long): Pair<GameState, Double> {
            val report = applyOfflineCatchupWithReport(parsed, nowEpochMs)
            return report.state to report.elapsedSeconds
        }

        fun applyOfflineCatchupWithReport(parsed: GameState, nowEpochMs: Long): OfflineCatchupReport {
            if (parsed.isDeceased || GameFormulas.hasExhaustedLifespan(parsed)) {
                return OfflineCatchupReport(
                    state = parsed.copy(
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
                        lastUpdatedEpochMs = nowEpochMs
                    ),
                    elapsedSeconds = 0.0
                )
            }

            val rawElapsedSec = ((nowEpochMs - parsed.lastUpdatedEpochMs) / 1000.0)
                .coerceIn(0.0, MAX_OFFLINE_CATCHUP_SEC)

            if (rawElapsedSec < 2.0) {
                return OfflineCatchupReport(
                    state = parsed.copy(lastUpdatedEpochMs = nowEpochMs),
                    elapsedSeconds = 0.0
                )
            }

            // 0. Tuổi thọ offline chỉ trôi 15% tốc độ & khóa dừng trước ngưỡng Tọa Hóa tối thiểu 1.0 năm
            val maxDays = GameFormulas.maxLifespanElapsedDays(parsed)
            val effectiveSec = rawElapsedSec
            val rawOfflineAgeDays = (effectiveSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY) * GameCatalog.OFFLINE_AGE_SPEED_MULTIPLIER
            val safeOfflineCapDays = maxOf(parsed.inGameElapsedDays, maxDays - GameCatalog.OFFLINE_MIN_LIFESPAN_BUFFER_DAYS)
            val nextElapsedDays = min(safeOfflineCapDays, parsed.inGameElapsedDays + rawOfflineAgeDays)
            val daysDelta = (nextElapsedDays - parsed.inGameElapsedDays).coerceAtLeast(0.0)

            val computed = GameFormulas.computeStats(parsed)

            // 1. Tiêu hao Độ No + Tự động ăn uống (Auto-Sustain) khi offline:
            //    Khóa sàn tối thiểu 1.0, bỏ phạt đói 0.01x và không trừ HP khi offline
            var nextFoods = parsed.foods
            var nextCrops = parsed.crops
            var nextConsumables = parsed.consumables.toMutableMap()
            var newHp = parsed.hp
            var newStam = parsed.stamina
            var newSatiety = parsed.satiety
            var cultProgress = parsed.cultivationProgress
            var compressedPeak = parsed.compressedQiBloodPeak
            var autoAteCount = 0

            val decayPerDay = GameFormulas.satietyDecayPerGameDay(parsed.majorRealm) * computed.satietyDecayMultiplier
            val decayPerSec = decayPerDay / GameCatalog.REAL_SECONDS_PER_GAME_DAY
            var effectiveEfficiencySec = 0.0

            if (decayPerSec <= 0.0) {
                if (parsed.autoSustainEnabled && newSatiety < GameCatalog.AUTO_SUSTAIN_SATIETY_THRESHOLD) {
                    val eat = GameFormulas.tryAutoEatCheapestFood(
                        foods = nextFoods,
                        crops = nextCrops,
                        consumables = nextConsumables,
                        hp = newHp,
                        maxHp = computed.maxHp,
                        stamina = newStam,
                        maxStamina = computed.maxStamina,
                        satiety = newSatiety,
                        maxSatiety = computed.maxSatiety,
                        cultivationProgress = cultProgress,
                        compressedQiBloodPeak = compressedPeak,
                        isQiBloodUnlocked = parsed.isQiBloodUnlocked,
                        activeResourceType = parsed.activeResourceType
                    )
                    if (eat.consumed) {
                        autoAteCount++
                        nextFoods = eat.nextFoods
                        nextCrops = eat.nextCrops
                        nextConsumables = eat.nextConsumables.toMutableMap()
                        newHp = eat.nextHp
                        newStam = eat.nextStamina
                        newSatiety = eat.nextSatiety
                        cultProgress = eat.nextCultivationProgress
                        compressedPeak = eat.nextCompressedPeak
                    }
                }
                if (parsed.satiety > 0.0) {
                    newSatiety = maxOf(1.0, newSatiety)
                }
                effectiveEfficiencySec = effectiveSec * GameCatalog.satietySpeedMultiplier(newSatiety)
            } else {
                var remSatSec = effectiveSec
                var eatGuard = 0
                while (remSatSec > 1e-9 && eatGuard < 5_000) {
                    eatGuard++
                    if (parsed.autoSustainEnabled && newSatiety < GameCatalog.AUTO_SUSTAIN_SATIETY_THRESHOLD) {
                        val eat = GameFormulas.tryAutoEatCheapestFood(
                            foods = nextFoods,
                            crops = nextCrops,
                            consumables = nextConsumables,
                            hp = newHp,
                            maxHp = computed.maxHp,
                            stamina = newStam,
                            maxStamina = computed.maxStamina,
                            satiety = newSatiety,
                            maxSatiety = computed.maxSatiety,
                            cultivationProgress = cultProgress,
                            compressedQiBloodPeak = compressedPeak,
                            isQiBloodUnlocked = parsed.isQiBloodUnlocked,
                            activeResourceType = parsed.activeResourceType
                        )
                        if (eat.consumed) {
                            autoAteCount++
                            nextFoods = eat.nextFoods
                            nextCrops = eat.nextCrops
                            nextConsumables = eat.nextConsumables.toMutableMap()
                            newHp = eat.nextHp
                            newStam = eat.nextStamina
                            newSatiety = eat.nextSatiety
                            cultProgress = eat.nextCultivationProgress
                            compressedPeak = eat.nextCompressedPeak
                            continue
                        }
                    }

                    val nextStopSat = if (parsed.autoSustainEnabled && newSatiety > GameCatalog.AUTO_SUSTAIN_SATIETY_THRESHOLD) {
                        GameCatalog.AUTO_SUSTAIN_SATIETY_THRESHOLD - 0.001
                    } else {
                        0.0
                    }
                    val secUntilStop = ((newSatiety - nextStopSat) / decayPerSec).coerceAtLeast(0.0)
                    val stepSec = min(remSatSec, secUntilStop)
                    if (stepSec <= 1e-9) {
                        effectiveEfficiencySec += GameFormulas.effectiveActivitySecondsForInterval(
                            startSatiety = newSatiety,
                            decayPerSec = decayPerSec,
                            elapsedSec = remSatSec
                        )
                        newSatiety = if (parsed.satiety <= 0.0) 0.0 else maxOf(1.0, newSatiety - decayPerSec * remSatSec)
                        remSatSec = 0.0
                        break
                    }
                    effectiveEfficiencySec += GameFormulas.effectiveActivitySecondsForInterval(
                        startSatiety = newSatiety,
                        decayPerSec = decayPerSec,
                        elapsedSec = stepSec
                    )
                    newSatiety = if (parsed.satiety <= 0.0) 0.0 else maxOf(1.0, newSatiety - decayPerSec * stepSec)
                    remSatSec -= stepSec
                }
                if (remSatSec > 0.0) {
                    effectiveEfficiencySec += GameFormulas.effectiveActivitySecondsForInterval(
                        startSatiety = newSatiety,
                        decayPerSec = decayPerSec,
                        elapsedSec = remSatSec
                    )
                    newSatiety = if (parsed.satiety <= 0.0) 0.0 else maxOf(1.0, newSatiety - decayPerSec * remSatSec)
                }
            }

            // Cooking speed buff weighted average & decay across offline duration
            val activeCookPct = if (parsed.cookingSpeedBuffRemainingSec > 0.0) parsed.cookingSpeedBuffPct else 0.0
            val weightedCookPct = if (parsed.cookingSpeedBuffRemainingSec > 0.0 && parsed.cookingSpeedBuffPct > 0.0 && effectiveSec > 0.0) {
                parsed.cookingSpeedBuffPct * min(effectiveSec, parsed.cookingSpeedBuffRemainingSec) / effectiveSec
            } else 0.0
            val nextCookBuffRem = (parsed.cookingSpeedBuffRemainingSec - effectiveSec).coerceAtLeast(0.0)
            val nextCookBuffPct = if (nextCookBuffRem > 0.0) parsed.cookingSpeedBuffPct else 0.0
            val effectiveCultSpeedBonusPct = (computed.cultivationSpeedBonusPct - activeCookPct + weightedCookPct).coerceAtLeast(0.0)
            val speedMult = 1.0 + (effectiveCultSpeedBonusPct / 100.0)

            var nutritionEssence = parsed.nutritionEssence
            var isCultivating = parsed.isCultivating
            var courtyardActivity = parsed.courtyardActivity
            var cycleElapsed = parsed.cycleElapsedSec
            var totalCycles = parsed.totalCyclesCompleted
            var nextSuspended = parsed.suspendedActivityForRest

            val isClosedLoopMat = (courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT ||
                (courtyardActivity == CourtyardActivity.RESTING_ON_BED && parsed.autoSustainEnabled && nextSuspended == "MAT")) &&
                parsed.hasJoinedSect &&
                parsed.majorRealm.order <= GameFormulas.maxSupportedRealmForMartial(parsed).order
            val loopJobId = parsed.autoJobId ?: nextSuspended?.takeIf { it.startsWith("JOB:") }?.removePrefix("JOB:")
            val isExamLoop = parsed.hasJoinedSect &&
                parsed.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK) < GameCatalog.MAX_SECT_RANK &&
                (parsed.isAutoRepeatExam || nextSuspended == "EXAM")
            val hasOfflineExpedition = parsed.activeExpedition != null || nextSuspended?.startsWith("EXPEDITION:") == true
            val managesOwnStamina = isClosedLoopMat || loopJobId != null || isExamLoop || hasOfflineExpedition

            // 2. Hồi phục Sinh Lực & Thể Lực (không cộng trùng với vòng lặp Lịch Luyện hoặc vòng lặp tự quản Thể Lực)
            val isRestingOnBed = courtyardActivity == CourtyardActivity.RESTING_ON_BED
            val bedHpMult = if (isRestingOnBed) GameFormulas.bedRestHpMultiplier(parsed.estateLevel) else 1.0
            val bedStamMult = if (isRestingOnBed) GameFormulas.bedRestStaminaMultiplier(parsed.estateLevel) else 1.0

            val hpBeforeRegen = newHp
            val stamBeforeRegen = newStam
            if (!hasOfflineExpedition) {
                newHp = min(computed.maxHp, newHp + computed.hpRegenPerSec * bedHpMult * effectiveEfficiencySec)
            }
            if (!managesOwnStamina) {
                newStam = min(computed.maxStamina, newStam + computed.staminaRegenPerSec * bedStamMult * effectiveEfficiencySec)
            }

            // 2b. Đài Tự Động Treo (hỗ trợ multi-slot tự động tháo khi Viên Mãn giữa chừng & hoàn quỹ 50%)
            val pedestalTick = GameFormulas.advancePedestal(
                state = parsed,
                effectiveActivitySec = effectiveEfficiencySec,
                totalStats = computed.total
            )
            val ownedMartial = pedestalTick.nextState.ownedMartialArts
            val coreMasteryXp = pedestalTick.nextState.coreMartialMasteryXp
            val nextPedestalFund = pedestalTick.nextState.pedestalFundCopper
            val nextPedestalHung = pedestalTick.nextState.pedestalHungManualIds
            var autoCultivate = parsed.autoCultivate
            var autoRemaining = parsed.autoCultivateRemainingSec

            val bedStamPerSec = (computed.staminaRegenPerSec * GameFormulas.bedRestStaminaMultiplier(parsed.estateLevel)).coerceAtLeast(0.05)

            // 3. Tiến độ Bồ Đoàn Hành Công / Chu kỳ Luân Phiên (Bồ Đoàn <-> Giường Nghỉ) khi Offline
            fun executeOfflineMatCycles(count: Int) {
                if (count <= 0) return
                totalCycles += count
                if (parsed.majorRealm != MajorRealm.PHAM_TRAN) {
                    cultProgress += count * computed.cycleYieldEstimate
                }
            }

            if (isClosedLoopMat && parsed.majorRealm == MajorRealm.PHAM_TRAN && parsed.hasCompletedKhaiMach) {
                var simHp = hpBeforeRegen
                var simStam = stamBeforeRegen
                var remTime = effectiveEfficiencySec
                val passiveHpPerSec = computed.hpRegenPerSec
                val bedHpPerSec = (computed.hpRegenPerSec * bedHpMult).coerceAtLeast(0.01)
                val passiveStamPerSec = computed.staminaRegenPerSec
                val baseCycleSec = computed.chuThienDurationSec
                val stamCost = computed.cycleStaminaCost.coerceAtLeast(0.0)
                val hpCost = GameCatalog.QI_BLOOD_CYCLE_HP_COST
                val yieldPerCycle = computed.cycleYieldEstimate.coerceAtLeast(1.0)

                if (computed.maxHp < hpCost || cultProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
                    courtyardActivity = CourtyardActivity.IDLE
                    isCultivating = false
                    nextSuspended = null
                    cycleElapsed = 0.0
                    simHp = min(computed.maxHp, simHp + passiveHpPerSec * remTime)
                    simStam = min(computed.maxStamina, simStam + passiveStamPerSec * remTime)
                } else {
                    var guard = 0
                    while (remTime > 1e-6 && cultProgress < GameCatalog.PHAM_TRAN_MAX_QI_BLOOD && guard < 1200) {
                        guard++
                        if (courtyardActivity == CourtyardActivity.RESTING_ON_BED) {
                            val waitStam = maxOf(0.0, GameCatalog.AUTO_REST_RESUME_STAMINA - simStam) / bedStamPerSec
                            val waitHp = maxOf(0.0, hpCost - simHp) / bedHpPerSec
                            val waitSec = maxOf(waitStam, waitHp)
                            if (remTime < waitSec) {
                                simStam = min(computed.maxStamina, simStam + bedStamPerSec * remTime)
                                simHp = min(computed.maxHp, simHp + bedHpPerSec * remTime)
                                remTime = 0.0
                                isCultivating = false
                                nextSuspended = "MAT"
                            } else {
                                simStam = min(computed.maxStamina, simStam + bedStamPerSec * waitSec)
                                simHp = min(computed.maxHp, simHp + bedHpPerSec * waitSec)
                                remTime -= waitSec
                                courtyardActivity = CourtyardActivity.MEDITATING_ON_MAT
                                isCultivating = true
                                cycleElapsed = 0.0
                                nextSuspended = null
                            }
                        } else if (courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT) {
                            val stepRemSec = ((baseCycleSec - cycleElapsed).coerceAtLeast(0.0) / speedMult).coerceAtLeast(0.01)
                            if (remTime < stepRemSec) {
                                simStam = min(computed.maxStamina, simStam + passiveStamPerSec * remTime)
                                simHp = min(computed.maxHp, simHp + passiveHpPerSec * remTime)
                                cycleElapsed += remTime * speedMult
                                remTime = 0.0
                            } else {
                                val stamAfter = min(computed.maxStamina, simStam + passiveStamPerSec * stepRemSec)
                                val hpAfter = min(computed.maxHp, simHp + passiveHpPerSec * stepRemSec)
                                remTime -= stepRemSec
                                cycleElapsed = 0.0
                                if (stamAfter >= stamCost && hpAfter >= hpCost) {
                                    simStam = (stamAfter - stamCost).coerceAtLeast(0.0)
                                    simHp = (hpAfter - hpCost).coerceAtLeast(0.0)
                                    totalCycles += 1
                                    cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + yieldPerCycle)
                                    compressedPeak = maxOf(compressedPeak, cultProgress)
                                    if (cultProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD) {
                                        courtyardActivity = CourtyardActivity.IDLE
                                        isCultivating = false
                                        nextSuspended = null
                                    }
                                } else {
                                    simStam = stamAfter
                                    simHp = hpAfter
                                    if (parsed.autoSustainEnabled) {
                                        courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                        isCultivating = false
                                        nextSuspended = "MAT"
                                    } else {
                                        courtyardActivity = CourtyardActivity.IDLE
                                        isCultivating = false
                                        nextSuspended = null
                                        break
                                    }
                                }
                            }
                        } else {
                            break
                        }
                    }
                    if (remTime > 0.0 && courtyardActivity == CourtyardActivity.IDLE) {
                        simStam = min(computed.maxStamina, simStam + passiveStamPerSec * remTime)
                        simHp = min(computed.maxHp, simHp + passiveHpPerSec * remTime)
                    }
                }
                newHp = simHp.coerceIn(0.0, computed.maxHp)
                newStam = simStam.coerceIn(0.0, computed.maxStamina)
            } else if (isClosedLoopMat) {
                var simStam = stamBeforeRegen
                var remTime = effectiveEfficiencySec
                val passiveStamPerSec = computed.staminaRegenPerSec
                val baseCycleSec = computed.chuThienDurationSec
                val matCycleSec = (baseCycleSec / speedMult).coerceAtLeast(0.01)
                val stamCost = computed.cycleStaminaCost.coerceAtLeast(0.0)

                if (courtyardActivity == CourtyardActivity.RESTING_ON_BED) {
                    val waitSec = maxOf(0.0, GameCatalog.AUTO_REST_RESUME_STAMINA - simStam) / bedStamPerSec
                    if (remTime < waitSec) {
                        simStam = min(computed.maxStamina, simStam + bedStamPerSec * remTime)
                        remTime = 0.0
                        courtyardActivity = CourtyardActivity.RESTING_ON_BED
                        isCultivating = false
                        nextSuspended = "MAT"
                    } else {
                        simStam = min(computed.maxStamina, maxOf(simStam, GameCatalog.AUTO_REST_RESUME_STAMINA))
                        remTime -= waitSec
                        courtyardActivity = CourtyardActivity.MEDITATING_ON_MAT
                        isCultivating = true
                        cycleElapsed = 0.0
                        nextSuspended = null
                    }
                }

                if (courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT && remTime > 0.0) {
                    // 3a. Hoàn thành chu kỳ đang chạy dở (nếu có cycleElapsed > 0)
                    if (cycleElapsed > 0.0) {
                        val stepRemSec = ((baseCycleSec - cycleElapsed).coerceAtLeast(0.0) / speedMult)
                        if (remTime < stepRemSec) {
                            simStam = min(computed.maxStamina, simStam + passiveStamPerSec * remTime)
                            cycleElapsed += remTime * speedMult
                            remTime = 0.0
                        } else {
                            val stamAfterPartial = min(computed.maxStamina, simStam + passiveStamPerSec * stepRemSec)
                            if (stamAfterPartial >= stamCost) {
                                simStam = (stamAfterPartial - stamCost).coerceAtLeast(0.0)
                                executeOfflineMatCycles(1)
                                remTime -= stepRemSec
                                cycleElapsed = 0.0
                            } else {
                                // Không đủ thể lực hoàn tất chu kỳ dở -> nghỉ hoặc dừng
                                cycleElapsed = 0.0
                                if (parsed.autoSustainEnabled) {
                                    courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                    isCultivating = false
                                    nextSuspended = "MAT"
                                } else {
                                    courtyardActivity = CourtyardActivity.IDLE
                                    isCultivating = false
                                    remTime = 0.0
                                }
                            }
                        }
                    }

                    // 3b. Chạy pha liên hoàn theo toán học O(1) (không giới hạn 200 vòng)
                    if (remTime > 0.0 && courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT) {
                        val passivePerCycle = passiveStamPerSec * matCycleSec
                        val netCycleCost = stamCost - passivePerCycle
                        val maxTimeCycles = floor(remTime / matCycleSec).toInt().coerceAtLeast(0)

                        if (netCycleCost <= 0.0) {
                            // Hồi thể lực đủ bù chi phí mỗi Chu Thiên -> chạy liên tục vô hạn không cần nghỉ
                            if (maxTimeCycles > 0) {
                                executeOfflineMatCycles(maxTimeCycles)
                                remTime -= maxTimeCycles * matCycleSec
                                simStam = min(computed.maxStamina, simStam + (-netCycleCost) * maxTimeCycles)
                            }
                            if (remTime > 0.0) {
                                simStam = min(computed.maxStamina, simStam + passiveStamPerSec * remTime)
                                cycleElapsed = min(baseCycleSec - 0.01, remTime * speedMult)
                                remTime = 0.0
                            }
                        } else {
                            val firstCycleStam = min(computed.maxStamina, simStam + passivePerCycle)
                            val affordCycles = if (firstCycleStam < stamCost) {
                                0
                            } else {
                                1 + floor((firstCycleStam - stamCost) / netCycleCost).toInt().coerceAtLeast(0)
                            }
                            val burstCycles = min(maxTimeCycles, affordCycles)
                            if (burstCycles > 0) {
                                executeOfflineMatCycles(burstCycles)
                                remTime -= burstCycles * matCycleSec
                                // Sau chu kỳ đầu có thể bị kẹp trần maxStamina, tính chính xác phần giảm còn lại
                                simStam = ((firstCycleStam - stamCost) - (burstCycles - 1) * netCycleCost)
                                    .coerceIn(0.0, computed.maxStamina)
                            }

                            if (remTime > 0.0) {
                                val canStayForNextCycle = min(computed.maxStamina, simStam + passivePerCycle) >= stamCost
                                if (remTime < matCycleSec && canStayForNextCycle) {
                                    simStam = min(computed.maxStamina, simStam + passiveStamPerSec * remTime)
                                    cycleElapsed = min(baseCycleSec - 0.01, remTime * speedMult)
                                    remTime = 0.0
                                } else if (parsed.autoSustainEnabled) {
                                    val wakeSec = maxOf(0.0, GameCatalog.AUTO_REST_RESUME_STAMINA - simStam) / bedStamPerSec
                                    if (remTime < wakeSec) {
                                        simStam = min(computed.maxStamina, simStam + bedStamPerSec * remTime)
                                        courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                        isCultivating = false
                                        nextSuspended = "MAT"
                                        cycleElapsed = 0.0
                                        remTime = 0.0
                                    } else {
                                        remTime -= wakeSec
                                        simStam = min(computed.maxStamina, maxOf(simStam, GameCatalog.AUTO_REST_RESUME_STAMINA))
                                        val closedPeriod = matCycleSec + (netCycleCost / bedStamPerSec)
                                        val closedCycles = floor(remTime / closedPeriod).toInt().coerceAtLeast(0)
                                        if (closedCycles > 0) {
                                            executeOfflineMatCycles(closedCycles)
                                            remTime -= closedCycles * closedPeriod
                                        }
                                        var tailGuard = 0
                                        while (remTime >= matCycleSec && tailGuard < 200) {
                                            tailGuard++
                                            val stamAfter = min(computed.maxStamina, simStam + passivePerCycle)
                                            if (stamAfter >= stamCost) {
                                                simStam = (stamAfter - stamCost).coerceAtLeast(0.0)
                                                executeOfflineMatCycles(1)
                                                remTime -= matCycleSec
                                            } else {
                                                break
                                            }
                                        }
                                        if (remTime > 0.0) {
                                            val tailCanFinish = min(computed.maxStamina, simStam + passivePerCycle) >= stamCost
                                            if (remTime < matCycleSec && tailCanFinish) {
                                                simStam = min(computed.maxStamina, simStam + passiveStamPerSec * remTime)
                                                cycleElapsed = min(baseCycleSec - 0.01, remTime * speedMult)
                                                courtyardActivity = CourtyardActivity.MEDITATING_ON_MAT
                                                isCultivating = true
                                                nextSuspended = null
                                            } else {
                                                simStam = min(computed.maxStamina, simStam + bedStamPerSec * remTime)
                                                courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                                isCultivating = false
                                                nextSuspended = "MAT"
                                                cycleElapsed = 0.0
                                            }
                                        }
                                    }
                                } else {
                                    isCultivating = false
                                    courtyardActivity = CourtyardActivity.IDLE
                                    cycleElapsed = 0.0
                                    remTime = 0.0
                                }
                            }
                        }
                    }

                    // Nếu vừa bị chuyển sang Giường ở 3a khi còn dư thời gian -> mô phỏng phần Giường + chu kỳ kín còn lại
                    if (courtyardActivity == CourtyardActivity.RESTING_ON_BED && remTime > 0.0 && parsed.autoSustainEnabled) {
                        val wakeSec = maxOf(0.0, GameCatalog.AUTO_REST_RESUME_STAMINA - simStam) / bedStamPerSec
                        if (remTime < wakeSec) {
                            simStam = min(computed.maxStamina, simStam + bedStamPerSec * remTime)
                        } else {
                            remTime -= wakeSec
                            simStam = min(computed.maxStamina, maxOf(simStam, GameCatalog.AUTO_REST_RESUME_STAMINA))
                            val netCycleCost = maxOf(0.0, stamCost - passiveStamPerSec * matCycleSec)
                            val closedPeriod = matCycleSec + (if (netCycleCost > 0.0) netCycleCost / bedStamPerSec else 0.0)
                            val closedCycles = floor(remTime / closedPeriod).toInt().coerceAtLeast(0)
                            if (closedCycles > 0) {
                                executeOfflineMatCycles(closedCycles)
                                remTime -= closedCycles * closedPeriod
                            }
                            courtyardActivity = CourtyardActivity.MEDITATING_ON_MAT
                            isCultivating = true
                            nextSuspended = null
                            cycleElapsed = min(baseCycleSec - 0.01, remTime * speedMult)
                        }
                    }
                }
                newStam = simStam.coerceIn(0.0, computed.maxStamina)
            } else if (courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT && parsed.hasJoinedSect) {
                isCultivating = false
                courtyardActivity = CourtyardActivity.IDLE
                cycleElapsed = 0.0
            } else if (parsed.isQiBloodUnlocked) {
                if (isCultivating) {
                    val totalCycleTime = cycleElapsed + effectiveEfficiencySec * speedMult
                    if (totalCycleTime >= computed.chuThienDurationSec) {
                        var didCycle = false
                        if (parsed.majorRealm == MajorRealm.PHAM_TRAN) {
                            if (newHp >= 99.0) {
                                newHp = (newHp - 99.0).coerceAtLeast(0.0)
                                cultProgress = min(GameCatalog.PHAM_TRAN_MAX_QI_BLOOD, cultProgress + computed.cycleYieldEstimate)
                                compressedPeak = maxOf(compressedPeak, cultProgress)
                                didCycle = true
                            }
                        } else {
                            cultProgress += computed.cycleYieldEstimate
                            didCycle = true
                        }
                        if (didCycle) {
                            totalCycles += 1
                        }
                        isCultivating = false
                        cycleElapsed = 0.0
                    } else {
                        cycleElapsed = totalCycleTime
                    }
                }

                if (autoCultivate && autoRemaining > 0.0) {
                    val maxSupported = GameFormulas.maxSupportedRealmForMartial(parsed)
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
                                compressedPeak = maxOf(compressedPeak, cultProgress)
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

            // 4. Sinh trưởng 9 ô Linh Điền / Đại Linh Nhãn (tính chính xác thời gian hiệu lực tưới nước & phân bón)
            val newPlots = parsed.plots.map { plot ->
                val isActivePlot = !parsed.isFarmUnifiedSpiritEye || plot.index == 0
                val seed = if (isActivePlot) plot.plantedSeedId?.let { GameCatalog.seedById(it) } else null
                val nextWater = (plot.waterRemainingSec - effectiveSec).coerceAtLeast(0.0)
                val nextFert = (plot.fertilizerRemainingSec - effectiveSec).coerceAtLeast(0.0)
                val nextFertId = if (nextFert > 0.0) plot.fertilizerId else null

                if (seed != null) {
                    val baseMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel) *
                        if (parsed.isFarmUnifiedSpiritEye || plot.isSpiritEye) {
                            GameCatalog.UNIFIED_SPIRIT_EYE_SPEED_MULTIPLIER
                        } else 1.0
                    val waterActiveSec = min(effectiveSec, plot.waterRemainingSec.coerceAtLeast(0.0))
                    val fertActiveSec = if (plot.fertilizerId != null) min(effectiveSec, plot.fertilizerRemainingSec.coerceAtLeast(0.0)) else 0.0
                    val waterBonusFactor = GameCatalog.WATER_GROW_SPEED_BONUS_PCT / 100.0
                    val fertBonusFactor = (plot.fertilizerId?.let { GameCatalog.fertilizerById(it)?.speedBonusPct } ?: 0.0) / 100.0

                    val t1 = min(waterActiveSec, fertActiveSec)
                    val t2 = maxOf(waterActiveSec, fertActiveSec)
                    val multBoth = (1.0 + waterBonusFactor) * (1.0 + fertBonusFactor)
                    val multMid = if (waterActiveSec >= fertActiveSec) (1.0 + waterBonusFactor) else (1.0 + fertBonusFactor)
                    val effGrowRatio = if (effectiveSec > 0.0) (effectiveEfficiencySec / effectiveSec).coerceIn(0.0, 1.0) else 1.0
                    val effectiveGrowSec = baseMult * (t1 * multBoth + (t2 - t1) * multMid + (effectiveSec - t2)) * effGrowRatio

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

            // 5. Thu nhập thụ động Sản Nghiệp & Bổng lộc Giáo Đầu / Khách Khanh (từ Hậu Thiên trở đi)
            val offlineBizCopper = (computed.passiveIncomePerMinCopper / 60.0) * effectiveSec

            var nextCopper = parsed.totalCopper + pedestalTick.refundedCopper
            var nextMonthlyStipendCd = parsed.monthlyStipendCooldownSec
            var nextYearlyStipendDays = parsed.yearlyStipendDaysAccumulated

            if (parsed.hasJoinedSect && parsed.majorRealm.order >= MajorRealm.HAU_THIEN.order) {
                val stipendDef = GameCatalog.sectPatronStipendFor(parsed.sectPrivilegeMode)
                if (stipendDef != null) {
                    val monthsClaimed: Int
                    if (effectiveSec >= parsed.monthlyStipendCooldownSec) {
                        val afterFirst = effectiveSec - parsed.monthlyStipendCooldownSec
                        monthsClaimed = 1 + floor(afterFirst / GameCatalog.SECT_MONTH_COOLDOWN_SEC).toInt()
                        val rem = afterFirst % GameCatalog.SECT_MONTH_COOLDOWN_SEC
                        nextMonthlyStipendCd = (GameCatalog.SECT_MONTH_COOLDOWN_SEC - rem).coerceIn(0.0, GameCatalog.SECT_MONTH_COOLDOWN_SEC)
                    } else {
                        monthsClaimed = 0
                        nextMonthlyStipendCd = (parsed.monthlyStipendCooldownSec - effectiveSec).coerceAtLeast(0.0)
                    }
                    if (monthsClaimed > 0) {
                        nextCopper += monthsClaimed * stipendDef.monthlyGold * 1_000_000L
                        stipendDef.monthlyRewards.forEach { (id, qty) ->
                            nextConsumables[id] = (nextConsumables[id] ?: 0) + qty * monthsClaimed
                        }
                    }

                    val totalDays = parsed.yearlyStipendDaysAccumulated + daysDelta
                    val yearsClaimed = floor(totalDays / GameCatalog.DAYS_PER_YEAR).toInt()
                    nextYearlyStipendDays = totalDays - yearsClaimed * GameCatalog.DAYS_PER_YEAR
                    if (yearsClaimed > 0) {
                        nextCopper += yearsClaimed * stipendDef.yearlyGold * 1_000_000L
                        stipendDef.yearlyRewards.forEach { (id, qty) ->
                            nextConsumables[id] = (nextConsumables[id] ?: 0) + qty * yearsClaimed
                        }
                    }
                }
            }

            // 6. Nghề tại Thôn: hoàn tất lượt đang chạy hoặc tự động lặp kèm Giường Nghỉ khi bật Auto
            var nextBaseStats = parsed.baseStats
            var nextProfessions = parsed.professions
            var nextActiveJob = parsed.activeJob
            var nextAutoJobId = parsed.autoJobId
            var jobEarnedCopper = 0L

            fun isJobTierLocked(jobId: String, profs: Map<String, ProfessionProgress>): Boolean {
                val p = profs[jobId] ?: ProfessionProgress()
                return p.level >= GameCatalog.PROFESSION_MAX_LEVEL &&
                    p.tier < GameCatalog.PROFESSION_MAX_TIER &&
                    parsed.majorRealm.order < p.tier
            }

            if (loopJobId == null) {
                if (nextActiveJob != null) {
                    val jobDef = GameCatalog.jobById(nextActiveJob.jobId)
                    if (jobDef == null) {
                        nextActiveJob = null
                    } else {
                        val elapsedJob = nextActiveJob.elapsedSeconds + effectiveEfficiencySec
                        if (elapsedJob >= jobDef.durationSeconds) {
                            val completion = GameFormulas.applyProfessionCompletion(
                                parsed.copy(baseStats = nextBaseStats, professions = nextProfessions),
                                jobDef
                            )
                            nextCopper += completion.earnedCopper
                            jobEarnedCopper += completion.earnedCopper
                            nextBaseStats = completion.nextBaseStats
                            nextProfessions = completion.nextProfessions
                            nextActiveJob = null
                        } else {
                            nextActiveJob = nextActiveJob.copy(elapsedSeconds = elapsedJob)
                        }
                    }
                }
            } else {
                var remJobTime = effectiveEfficiencySec
                if (nextActiveJob != null) {
                    val curJobDef = GameCatalog.jobById(nextActiveJob.jobId)
                    if (curJobDef == null) {
                        nextActiveJob = null
                    } else {
                        val needed = (curJobDef.durationSeconds - nextActiveJob.elapsedSeconds).coerceAtLeast(0.0)
                        if (remJobTime >= needed) {
                            remJobTime -= needed
                            val completion = GameFormulas.applyProfessionCompletion(
                                parsed.copy(baseStats = nextBaseStats, professions = nextProfessions),
                                curJobDef
                            )
                            nextCopper += completion.earnedCopper
                            jobEarnedCopper += completion.earnedCopper
                            nextBaseStats = completion.nextBaseStats
                            nextProfessions = completion.nextProfessions
                            nextActiveJob = null
                            if (isJobTierLocked(loopJobId, nextProfessions)) {
                                nextAutoJobId = null
                                if (nextSuspended?.startsWith("JOB:") == true) nextSuspended = null
                                remJobTime = 0.0
                            }
                        } else {
                            nextActiveJob = nextActiveJob.copy(elapsedSeconds = nextActiveJob.elapsedSeconds + remJobTime)
                            remJobTime = 0.0
                        }
                    }
                }

                val repeatDef = GameCatalog.jobById(loopJobId)
                if (repeatDef == null) {
                    nextAutoJobId = null
                    if (nextSuspended?.startsWith("JOB:") == true) nextSuspended = null
                } else {
                    var jobLoopGuard = 0
                    while (remJobTime > 0.0 && nextActiveJob == null && !isJobTierLocked(loopJobId, nextProfessions) && jobLoopGuard < 150_000) {
                        jobLoopGuard++
                        if (courtyardActivity == CourtyardActivity.RESTING_ON_BED && nextSuspended?.startsWith("JOB:") == true) {
                            val targetStam = maxOf(GameCatalog.AUTO_REST_RESUME_STAMINA, repeatDef.staminaCost)
                            val waitSec = maxOf(0.0, targetStam - newStam) / bedStamPerSec
                            if (remJobTime < waitSec) {
                                newStam = min(computed.maxStamina, newStam + bedStamPerSec * remJobTime)
                                remJobTime = 0.0
                                break
                            }
                            remJobTime -= waitSec
                            newStam = min(computed.maxStamina, maxOf(newStam, targetStam))
                            courtyardActivity = CourtyardActivity.IDLE
                            nextSuspended = null
                            nextAutoJobId = repeatDef.id
                        }

                        if (newStam < repeatDef.staminaCost) {
                            if (parsed.autoSustainEnabled) {
                                val targetStam = maxOf(GameCatalog.AUTO_REST_RESUME_STAMINA, repeatDef.staminaCost)
                                val waitSec = maxOf(0.0, targetStam - newStam) / bedStamPerSec
                                if (remJobTime < waitSec) {
                                    newStam = min(computed.maxStamina, newStam + bedStamPerSec * remJobTime)
                                    courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                    isCultivating = false
                                    nextSuspended = "JOB:${repeatDef.id}"
                                    remJobTime = 0.0
                                    break
                                }
                                remJobTime -= waitSec
                                newStam = min(computed.maxStamina, maxOf(newStam, targetStam))
                            } else {
                                break
                            }
                        }

                        newStam = (newStam - repeatDef.staminaCost).coerceAtLeast(0.0)
                        newSatiety = maxOf(1.0, newSatiety - repeatDef.satietyCost)
                        if (parsed.autoSustainEnabled && newSatiety < GameCatalog.AUTO_SUSTAIN_SATIETY_THRESHOLD) {
                            val eat = GameFormulas.tryAutoEatCheapestFood(
                                foods = nextFoods,
                                crops = nextCrops,
                                consumables = nextConsumables,
                                hp = newHp,
                                maxHp = computed.maxHp,
                                stamina = newStam,
                                maxStamina = computed.maxStamina,
                                satiety = newSatiety,
                                maxSatiety = computed.maxSatiety,
                                cultivationProgress = cultProgress,
                                compressedQiBloodPeak = compressedPeak,
                                isQiBloodUnlocked = parsed.isQiBloodUnlocked,
                                activeResourceType = parsed.activeResourceType
                            )
                            if (eat.consumed) {
                                autoAteCount++
                                nextFoods = eat.nextFoods
                                nextCrops = eat.nextCrops
                                nextConsumables = eat.nextConsumables.toMutableMap()
                                newHp = eat.nextHp
                                newStam = eat.nextStamina
                                newSatiety = eat.nextSatiety
                                cultProgress = eat.nextCultivationProgress
                                compressedPeak = eat.nextCompressedPeak
                            }
                        }

                        if (remJobTime >= repeatDef.durationSeconds) {
                            remJobTime -= repeatDef.durationSeconds
                            val completion = GameFormulas.applyProfessionCompletion(
                                parsed.copy(baseStats = nextBaseStats, professions = nextProfessions),
                                repeatDef
                            )
                            nextCopper += completion.earnedCopper
                            jobEarnedCopper += completion.earnedCopper
                            nextBaseStats = completion.nextBaseStats
                            nextProfessions = completion.nextProfessions
                            if (isJobTierLocked(repeatDef.id, nextProfessions)) {
                                nextAutoJobId = null
                                if (nextSuspended?.startsWith("JOB:") == true) nextSuspended = null
                                break
                            }
                        } else {
                            nextActiveJob = ActiveJob(jobId = repeatDef.id, elapsedSeconds = remJobTime)
                            remJobTime = 0.0
                        }
                    }
                }
            }

            // 7. Hoàn tất Khảo Hạch Võ Quán (hỗ trợ cả Auto-Repeat Exam <-> Giường Nghỉ) & Đồng bộ Học Phí / Bổng Lộc 90s
            var nextSectRank = parsed.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK)
            var nextSectContribution = parsed.sectContribution
            var nextSectGraduated = parsed.sectGraduatedToEstate
            var nextBusinessLevels = parsed.businessLevels
            var nextTuitionMonthsPaid = parsed.tuitionMonthsPaid
            var nextTuitionCdFinal = if (parsed.majorRealm.order >= MajorRealm.HAU_THIEN.order) 0.0 else parsed.tuitionCooldownSec
            var nextTuitionDebtMonths = if (parsed.majorRealm.order >= MajorRealm.HAU_THIEN.order) 0 else parsed.tuitionDebtMonths
            var nextSectExamElapsed = parsed.sectExamElapsedSec
            var examsCompleted = 0

            fun completeOneExam() {
                examsCompleted++
                nextSectContribution += GameCatalog.SECT_PRACTICE_CONTRIB_GAIN
                nextSectRank = GameFormulas.calculateSectRankForContribution(nextSectContribution)
                    .coerceAtLeast(nextSectRank)
                if (nextSectRank >= GameCatalog.MAX_SECT_RANK) {
                    nextSectGraduated = true
                    nextTuitionCdFinal = 0.0
                    nextTuitionDebtMonths = 0
                    nextBusinessLevels = nextBusinessLevels.toMutableMap().apply {
                        this["biz_vo_quan"] = maxOf(1, this["biz_vo_quan"] ?: 0)
                    }
                }
                nextSectExamElapsed = null
            }

            // 7a. Tính sẵn các kỳ bổng lộc / học phí 90s trước khi chạy vòng lặp Exam (hoặc song song nếu là rank 1..9)
            if (parsed.hasJoinedSect && parsed.majorRealm.order < MajorRealm.HAU_THIEN.order && nextSectRank < GameCatalog.MAX_SECT_RANK) {
                var cd = nextTuitionCdFinal - effectiveSec
                while (cd <= 0.0 && nextSectRank < GameCatalog.MAX_SECT_RANK) {
                    cd += GameCatalog.SECT_MONTH_COOLDOWN_SEC
                    val rankDef = GameCatalog.sectRankDef(nextSectRank)
                    if (nextSectRank in 7..9) {
                        nextTuitionMonthsPaid += 1
                        nextCopper += rankDef.monthlyStipendCopper
                        rankDef.rewardConsumableIds.forEach { (id, qty) ->
                            nextConsumables[id] = (nextConsumables[id] ?: 0) + qty
                        }
                    } else {
                        val monthlyFee = rankDef.monthlyTuitionCopper
                        if (nextCopper >= monthlyFee) {
                            nextCopper -= monthlyFee
                            nextTuitionMonthsPaid += 1
                            rankDef.rewardConsumableIds.forEach { (id, qty) ->
                                nextConsumables[id] = (nextConsumables[id] ?: 0) + qty
                            }
                        } else {
                            nextTuitionDebtMonths = min(GameCatalog.MAX_OFFLINE_TUITION_DEBT_MONTHS, nextTuitionDebtMonths + 1)
                        }
                    }
                }
                nextTuitionCdFinal = cd.coerceIn(0.0, GameCatalog.SECT_MONTH_COOLDOWN_SEC)
            }

            if (!isExamLoop) {
                val curExamElapsed = nextSectExamElapsed
                if (curExamElapsed != null) {
                    if (!parsed.hasJoinedSect || nextSectRank >= GameCatalog.MAX_SECT_RANK) {
                        nextSectExamElapsed = null
                    } else {
                        val elapsedExam = curExamElapsed + effectiveEfficiencySec
                        if (elapsedExam >= GameCatalog.SECT_EXAM_DURATION_SEC) {
                            completeOneExam()
                        } else {
                            nextSectExamElapsed = elapsedExam
                        }
                    }
                }
            } else {
                var remExamTime = effectiveEfficiencySec
                val curExamElapsed = nextSectExamElapsed
                if (curExamElapsed != null) {
                    val needed = (GameCatalog.SECT_EXAM_DURATION_SEC - curExamElapsed).coerceAtLeast(0.0)
                    if (remExamTime >= needed) {
                        remExamTime -= needed
                        completeOneExam()
                    } else {
                        nextSectExamElapsed = curExamElapsed + remExamTime
                        remExamTime = 0.0
                    }
                }

                var examGuard = 0
                while (remExamTime > 0.0 &&
                    nextSectExamElapsed == null &&
                    parsed.hasJoinedSect &&
                    nextSectRank < GameCatalog.MAX_SECT_RANK &&
                    nextCopper >= GameCatalog.SECT_PRACTICE_COST_COPPER &&
                    examGuard < 50_000
                ) {
                    examGuard++
                    if (courtyardActivity == CourtyardActivity.RESTING_ON_BED && nextSuspended == "EXAM") {
                        val targetStam = maxOf(GameCatalog.AUTO_REST_RESUME_STAMINA, GameCatalog.SECT_PRACTICE_STAMINA_COST)
                        val waitSec = maxOf(0.0, targetStam - newStam) / bedStamPerSec
                        if (remExamTime < waitSec) {
                            newStam = min(computed.maxStamina, newStam + bedStamPerSec * remExamTime)
                            remExamTime = 0.0
                            break
                        }
                        remExamTime -= waitSec
                        newStam = min(computed.maxStamina, maxOf(newStam, targetStam))
                        courtyardActivity = CourtyardActivity.IDLE
                        nextSuspended = null
                    }

                    if (newStam < GameCatalog.SECT_PRACTICE_STAMINA_COST) {
                        if (parsed.autoSustainEnabled) {
                            val targetStam = maxOf(GameCatalog.AUTO_REST_RESUME_STAMINA, GameCatalog.SECT_PRACTICE_STAMINA_COST)
                            val waitSec = maxOf(0.0, targetStam - newStam) / bedStamPerSec
                            if (remExamTime < waitSec) {
                                newStam = min(computed.maxStamina, newStam + bedStamPerSec * remExamTime)
                                courtyardActivity = CourtyardActivity.RESTING_ON_BED
                                isCultivating = false
                                nextSuspended = "EXAM"
                                remExamTime = 0.0
                                break
                            }
                            remExamTime -= waitSec
                            newStam = min(computed.maxStamina, maxOf(newStam, targetStam))
                        } else {
                            break
                        }
                    }

                    nextCopper -= GameCatalog.SECT_PRACTICE_COST_COPPER
                    newStam = (newStam - GameCatalog.SECT_PRACTICE_STAMINA_COST).coerceAtLeast(0.0)
                    if (remExamTime >= GameCatalog.SECT_EXAM_DURATION_SEC) {
                        remExamTime -= GameCatalog.SECT_EXAM_DURATION_SEC
                        completeOneExam()
                    } else {
                        nextSectExamElapsed = remExamTime
                        remExamTime = 0.0
                    }
                }
            }

            // 8. Lịch Luyện & Thí Luyện offline (dùng hpBeforeRegen & stamBeforeRegen để không cộng trùng hồi phục)
            var finalHp = newHp
            var finalStam = newStam
            var finalReputation = parsed.reputation
            var finalMaterials = parsed.equipmentMaterials
            var finalRawIngredients = parsed.rawIngredients
            var finalActiveExpedition = parsed.activeExpedition
            var finalIsAutoExpedition = parsed.isAutoExpedition
            var battlesWon = 0

            if (hasOfflineExpedition) {
                val startWon = parsed.activeExpedition?.battlesWon ?: 0
                val bedHpPerSec = (computed.hpRegenPerSec * GameFormulas.bedRestHpMultiplier(parsed.estateLevel)).coerceAtLeast(0.05)
                val expSeedState = parsed.copy(
                    hp = hpBeforeRegen,
                    stamina = stamBeforeRegen,
                    reputation = finalReputation,
                    equipmentMaterials = finalMaterials,
                    consumables = nextConsumables,
                    rawIngredients = finalRawIngredients,
                    activeExpedition = finalActiveExpedition,
                    isAutoExpedition = finalIsAutoExpedition,
                    courtyardActivity = courtyardActivity,
                    suspendedActivityForRest = nextSuspended
                )
                val expResult = GameFormulas.applyOfflineExpedition(
                    state = expSeedState,
                    effectiveEfficiencySec = effectiveEfficiencySec,
                    bedHpPerSec = bedHpPerSec,
                    bedStamPerSec = bedStamPerSec,
                    stats = computed
                )
                finalHp = expResult.hp
                finalStam = expResult.stamina
                finalReputation = expResult.reputation
                finalMaterials = expResult.equipmentMaterials
                nextConsumables = expResult.consumables.toMutableMap()
                finalRawIngredients = expResult.rawIngredients
                finalActiveExpedition = expResult.activeExpedition
                finalIsAutoExpedition = expResult.isAutoExpedition
                courtyardActivity = expResult.courtyardActivity
                nextSuspended = expResult.suspendedActivityForRest
                battlesWon = ((finalActiveExpedition?.battlesWon ?: startWon) - startWon).coerceAtLeast(
                    if (parsed.activeExpedition != null && finalActiveExpedition == null && finalReputation > parsed.reputation) 1 else 0
                )
            }

            // Tính lại chỉ số cuối (phòng trường hợp Căn Cốt hoặc Bí Tịch Viên Mãn tăng trong lúc offline)
            val preFinal = parsed.copy(
                inGameElapsedDays = nextElapsedDays,
                isDeceased = false,
                totalCopper = nextCopper,
                satiety = newSatiety,
                starvingDays = 0,
                starvingElapsedSec = 0.0,
                cultivationProgress = cultProgress,
                nutritionEssence = nutritionEssence,
                compressedQiBloodPeak = compressedPeak,
                reputation = finalReputation,
                baseStats = nextBaseStats,
                sectRank = nextSectRank,
                sectContribution = nextSectContribution,
                sectGraduatedToEstate = nextSectGraduated,
                tuitionMonthsPaid = nextTuitionMonthsPaid,
                tuitionCooldownSec = nextTuitionCdFinal,
                tuitionDebtMonths = nextTuitionDebtMonths,
                monthlyStipendCooldownSec = nextMonthlyStipendCd,
                yearlyStipendDaysAccumulated = nextYearlyStipendDays,
                ownedMartialArts = ownedMartial,
                coreMartialMasteryXp = coreMasteryXp,
                pedestalFundCopper = nextPedestalFund,
                pedestalHungManualIds = nextPedestalHung,
                isCultivating = isCultivating,
                courtyardActivity = courtyardActivity,
                autoCultivate = autoCultivate,
                autoCultivateRemainingSec = autoRemaining,
                cycleElapsedSec = cycleElapsed,
                totalCyclesCompleted = totalCycles,
                suspendedActivityForRest = nextSuspended,
                cookingSpeedBuffPct = nextCookBuffPct,
                cookingSpeedBuffRemainingSec = nextCookBuffRem,
                consumables = nextConsumables,
                foods = nextFoods,
                crops = nextCrops,
                equipmentMaterials = finalMaterials,
                rawIngredients = finalRawIngredients,
                plots = newPlots,
                activeJob = nextActiveJob,
                autoJobId = nextAutoJobId,
                professions = nextProfessions,
                sectExamElapsedSec = nextSectExamElapsed,
                isAutoExpedition = finalIsAutoExpedition,
                activeExpedition = finalActiveExpedition,
                businessLevels = nextBusinessLevels,
                pendingBusinessCopper = parsed.pendingBusinessCopper + offlineBizCopper,
                lastUpdatedEpochMs = nowEpochMs
            )
            val endComputed = GameFormulas.computeStats(preFinal)
            val caughtUp = preFinal.copy(
                hp = finalHp.coerceIn(1.0, endComputed.maxHp),
                maxHp = endComputed.maxHp,
                stamina = finalStam.coerceIn(0.0, endComputed.maxStamina),
                maxStamina = endComputed.maxStamina,
                maxSatiety = endComputed.maxSatiety,
                cultivationMax = endComputed.effectiveBreakthroughReq
            )

            return OfflineCatchupReport(
                state = caughtUp,
                elapsedSeconds = effectiveSec,
                autoAteCount = autoAteCount,
                cultGain = (cultProgress - parsed.cultivationProgress).coerceAtLeast(0.0),
                jobCopper = jobEarnedCopper,
                bizCopper = offlineBizCopper,
                pedestalXp = pedestalTick.gainedXpTotal,
                masteredNames = pedestalTick.newlyMasteredNames,
                examsCompleted = examsCompleted,
                battlesWon = battlesWon
            )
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

    suspend fun loadGameWithReport(slotKey: String, applyOfflineProgress: Boolean): OfflineCatchupReport? {
        val entity = dao.getSaveBySlot(slotKey) ?: return null
        val parsed = GameStateSerializer.fromJson(entity.payloadJson) ?: return null
        val now = System.currentTimeMillis()
        if (!applyOfflineProgress) {
            return OfflineCatchupReport(
                state = parsed.copy(lastUpdatedEpochMs = now),
                elapsedSeconds = 0.0
            )
        }
        return applyOfflineCatchupWithReport(parsed, now)
    }

    suspend fun clearAll() {
        dao.clearAllSaves()
    }
}
