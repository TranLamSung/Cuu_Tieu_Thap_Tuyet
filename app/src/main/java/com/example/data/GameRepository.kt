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
                    courtyardActivity = com.example.model.CourtyardActivity.IDLE,
                    autoCultivate = false,
                    activeJob = null,
                    sectExamElapsedSec = null,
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
            val daysDelta = effectiveSec / GameCatalog.REAL_SECONDS_PER_GAME_DAY
            val nextElapsedDays = min(maxDays, parsed.inGameElapsedDays + daysDelta)
            val reachedLifespanCap = nextElapsedDays >= maxDays && maxDays > 0.0

            val computed = GameFormulas.computeStats(parsed)

            // 1. Tiêu hao Độ No theo ngày (giảm dần theo cảnh giới), <85% làm chậm 25%, 0% giảm 99% tốc độ
            val effectiveEfficiencySec = GameFormulas.effectiveActivitySeconds(
                satiety = parsed.satiety,
                majorRealm = parsed.majorRealm,
                satietyDecayMultiplier = computed.satietyDecayMultiplier,
                elapsedSec = effectiveSec
            )

            val satietyTick = GameFormulas.advanceSatietyAndStarvation(
                satiety = parsed.satiety,
                hp = parsed.hp,
                starvingDays = parsed.starvingDays,
                starvingElapsedSec = parsed.starvingElapsedSec,
                elapsedSec = effectiveSec,
                satietyDecayMultiplier = computed.satietyDecayMultiplier,
                majorRealm = parsed.majorRealm
            )
            val newSatiety = satietyTick.nextSatiety

            // 2. Hồi phục Sinh Lực & Thể Lực (tăng tốc khi Giường Nghỉ Ngơi theo cấp Tiểu Viện, làm chậm theo Độ No)
            val isRestingOnBed = parsed.courtyardActivity == com.example.model.CourtyardActivity.RESTING_ON_BED
            val bedHpMult = if (isRestingOnBed) GameFormulas.bedRestHpMultiplier(parsed.estateLevel) else 1.0
            val bedStamMult = if (isRestingOnBed) GameFormulas.bedRestStaminaMultiplier(parsed.estateLevel) else 1.0

            var newHp = min(computed.maxHp, satietyTick.nextHp + computed.hpRegenPerSec * bedHpMult * effectiveEfficiencySec)
            var newStam = min(computed.maxStamina, parsed.stamina + computed.staminaRegenPerSec * bedStamMult * effectiveEfficiencySec)
            val newTuitionCd = if (parsed.majorRealm.order >= MajorRealm.HAU_THIEN.order) {
                0.0
            } else {
                (parsed.tuitionCooldownSec - effectiveSec).coerceAtLeast(0.0)
            }

            var cultProgress = parsed.cultivationProgress
            var nutritionEssence = parsed.nutritionEssence
            var compressedPeak = parsed.compressedQiBloodPeak
            var isCultivating = parsed.isCultivating
            var courtyardActivity = parsed.courtyardActivity
            var cycleElapsed = parsed.cycleElapsedSec
            var totalCycles = parsed.totalCyclesCompleted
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

            // 3. Tiến độ Bồ Đoàn Hành Công / Tu luyện ngoại tuyến
            val speedMult = 1.0 + (computed.cultivationSpeedBonusPct / 100.0)
            if (courtyardActivity == com.example.model.CourtyardActivity.MEDITATING_ON_MAT && parsed.hasJoinedSect) {
                val totalCycleTime = cycleElapsed + effectiveEfficiencySec * speedMult
                val possibleCycles = floor(totalCycleTime / GameCatalog.CHU_THIEN_DURATION_SEC).toInt()
                val remCycleTime = totalCycleTime - possibleCycles * GameCatalog.CHU_THIEN_DURATION_SEC

                if (possibleCycles > 0) {
                    val stamCost = computed.cycleStaminaCost
                    val maxCyclesByStam = if (stamCost > 0.0) floor(newStam / stamCost).toInt() else possibleCycles
                    val execCycles = min(possibleCycles, maxCyclesByStam).coerceAtLeast(0)

                    if (execCycles > 0) {
                        newStam = (newStam - execCycles * stamCost).coerceAtLeast(0.0)
                        totalCycles += execCycles

                        if (parsed.majorRealm == MajorRealm.PHAM_TRAN) {
                            if (parsed.hasCompletedKhaiMach) {
                                // Chặng 2 Phàm Trần: Bồ Đoàn chuyển hóa tinh chất (tối thiểu 1 Khí Huyết/chu thiên + tinh chất tích lũy 99:1)
                                val essenceGain = execCycles * (49.5 + GameFormulas.voQuanTrainingBuff(parsed) * 20.0)
                                val conv = GameFormulas.applyNutritionEssence(
                                    currentQiBlood = cultProgress,
                                    currentEssence = nutritionEssence,
                                    addedEssence = essenceGain,
                                    currentCompressedPeak = compressedPeak
                                )
                                cultProgress = conv.nextQiBlood
                                nutritionEssence = conv.remainingEssence
                                compressedPeak = conv.nextCompressedPeak
                            }
                        } else {
                            cultProgress += execCycles * computed.cycleYieldEstimate
                        }
                    }
                    cycleElapsed = if (execCycles < possibleCycles) 0.0 else remCycleTime
                } else {
                    cycleElapsed = totalCycleTime
                }
            } else if (parsed.isQiBloodUnlocked) {
                if (isCultivating) {
                    val totalCycleTime = cycleElapsed + effectiveEfficiencySec * speedMult
                    if (totalCycleTime >= GameCatalog.CHU_THIEN_DURATION_SEC) {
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

                    // Tính tích phân theo từng khoảng thời gian giao nhau giữa nước và phân bón
                    val t1 = min(waterActiveSec, fertActiveSec)
                    val t2 = maxOf(waterActiveSec, fertActiveSec)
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

            // 5. Thu nhập thụ động Sản Nghiệp & Bổng lộc Giáo Đầu / Khách Khanh (từ Hậu Thiên trở đi)
            val offlineBizCopper = (computed.passiveIncomePerMinCopper / 60.0) * effectiveSec

            var nextCopper = parsed.totalCopper
            var nextConsumables = parsed.consumables.toMutableMap()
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

            // 6. Hoàn tất nghề đang làm dở tại Thôn (chỉ thưởng Tiền công + Căn Cốt + EXP nghề)
            var nextBaseStats = parsed.baseStats
            var nextProfessions = parsed.professions
            var nextActiveJob = parsed.activeJob
            var nextAutoJobId = parsed.autoJobId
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
                        nextBaseStats = completion.nextBaseStats
                        nextProfessions = completion.nextProfessions
                        nextActiveJob = null
                    } else {
                        nextActiveJob = nextActiveJob.copy(elapsedSeconds = elapsedJob)
                    }
                }
            }

            // 7. Hoàn tất Khảo Hạch Võ Quán đang chạy ngoại tuyến
            var nextSectRank = parsed.sectRank.coerceIn(1, GameCatalog.MAX_SECT_RANK)
            var nextSectContribution = parsed.sectContribution
            var nextSectGraduated = parsed.sectGraduatedToEstate
            var nextBusinessLevels = parsed.businessLevels
            var nextTuitionCdFinal = newTuitionCd
            var nextTuitionDebtMonths = if (parsed.majorRealm.order >= MajorRealm.HAU_THIEN.order) 0 else parsed.tuitionDebtMonths
            var nextSectExamElapsed = parsed.sectExamElapsedSec
            if (nextSectExamElapsed != null) {
                if (!parsed.hasJoinedSect || nextSectRank >= GameCatalog.MAX_SECT_RANK) {
                    nextSectExamElapsed = null
                } else {
                    val elapsedExam = nextSectExamElapsed + effectiveEfficiencySec
                    if (elapsedExam >= GameCatalog.SECT_EXAM_DURATION_SEC) {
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
                    } else {
                        nextSectExamElapsed = elapsedExam
                    }
                }
            }

            if (reachedLifespanCap) {
                isCultivating = false
                courtyardActivity = com.example.model.CourtyardActivity.IDLE
                autoCultivate = false
                nextActiveJob = null
                nextAutoJobId = null
                nextSectExamElapsed = null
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
                starvingDays = satietyTick.nextStarvingDays,
                starvingElapsedSec = satietyTick.nextStarvingElapsedSec,
                cultivationProgress = cultProgress,
                cultivationMax = GameFormulas.cultivationMaxFor(parsed.majorRealm, parsed.subRealm),
                nutritionEssence = nutritionEssence,
                compressedQiBloodPeak = compressedPeak,
                baseStats = nextBaseStats,
                sectRank = nextSectRank,
                sectContribution = nextSectContribution,
                sectGraduatedToEstate = nextSectGraduated,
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
                consumables = nextConsumables,
                plots = newPlots,
                activeJob = nextActiveJob,
                autoJobId = nextAutoJobId,
                professions = nextProfessions,
                sectExamElapsedSec = nextSectExamElapsed,
                businessLevels = nextBusinessLevels,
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

