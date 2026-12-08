package com.example.data

import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameSnapshotInfo
import com.example.model.GameState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.min

class GameRepository(private val dao: GameSaveDao) {

    companion object {
        const val SLOT_AUTOSAVE = "autosave"
        const val SLOT_MANUAL = "manual_1"
        private const val MAX_OFFLINE_CATCHUP_SEC = 3600.0 * 8 // tối đa 8 giờ hồi/thu nhập ngoại tuyến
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
        if (!applyOfflineProgress) return parsed.copy(lastUpdatedEpochMs = System.currentTimeMillis()) to 0.0

        val now = System.currentTimeMillis()
        val elapsedSec = ((now - parsed.lastUpdatedEpochMs) / 1000.0)
            .coerceIn(0.0, MAX_OFFLINE_CATCHUP_SEC)

        if (elapsedSec < 2.0) return parsed.copy(lastUpdatedEpochMs = now) to 0.0

        val computed = GameFormulas.computeStats(parsed)
        val newHp = min(computed.maxHp, parsed.hp + computed.hpRegenPerSec * elapsedSec)
        val newStam = min(computed.maxStamina, parsed.stamina + computed.staminaRegenPerSec * elapsedSec)
        val newTuitionCd = (parsed.tuitionCooldownSec - elapsedSec).coerceAtLeast(0.0)
        val newPlots = parsed.plots.map { plot ->
            val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
            if (seed != null) {
                val speedMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel)
                plot.copy(elapsedSeconds = min(seed.growSeconds, plot.elapsedSeconds + elapsedSec * speedMult))
            } else plot
        }
        val offlineBizCopper = (computed.passiveIncomePerMinCopper / 60.0) * elapsedSec

        val caughtUp = parsed.copy(
            hp = newHp,
            stamina = newStam,
            tuitionCooldownSec = newTuitionCd,
            plots = newPlots,
            pendingBusinessCopper = parsed.pendingBusinessCopper + offlineBizCopper,
            lastUpdatedEpochMs = now
        )
        return caughtUp to elapsedSec
    }

    suspend fun clearAll() {
        dao.clearAllSaves()
    }
}
