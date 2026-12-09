package com.example.data

import com.example.model.ActiveJob
import com.example.model.EquipmentSlot
import com.example.model.FarmPlot
import com.example.model.GameCatalog
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.OwnedMartialArt
import com.example.model.StatBlock
import com.example.model.SubRealm
import com.example.model.defaultFarmPlots
import org.json.JSONArray
import org.json.JSONObject

object GameStateSerializer {

    fun toJson(state: GameState): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("characterName", state.characterName)
        root.put("isDarkMode", state.isDarkMode)
        root.put("inGameElapsedDays", state.inGameElapsedDays)
        root.put("startingAge", state.startingAge)
        root.put("majorRealm", state.majorRealm.name)
        root.put("subRealm", state.subRealm.name)
        root.put("hasJoinedSect", state.hasJoinedSect)
        root.put("sectRank", state.sectRank)
        root.put("sectContribution", state.sectContribution)
        root.put("sectGraduatedToEstate", state.sectGraduatedToEstate)
        root.put("tuitionMonthsPaid", state.tuitionMonthsPaid)
        root.put("tuitionCooldownSec", state.tuitionCooldownSec)
        root.put("tuitionDebtMonths", state.tuitionDebtMonths)
        root.put("totalCopper", state.totalCopper)
        root.put("hp", state.hp)
        root.put("stamina", state.stamina)
        root.put("qiBlood", state.qiBlood)
        root.put("lockedQiBloodBonusPct", state.lockedQiBloodBonusPct)
        root.put("internalForce", state.internalForce)
        root.put("transformForce", state.transformForce)
        root.put("trueQi", state.trueQi)

        val stats = JSONObject().apply {
            put("strength", state.baseStats.strength)
            put("vitality", state.baseStats.vitality)
            put("agility", state.baseStats.agility)
            put("spirit", state.baseStats.spirit)
            put("comprehension", state.baseStats.comprehension)
        }
        root.put("baseStats", stats)

        root.put("isCultivating", state.isCultivating)
        root.put("autoCultivate", state.autoCultivate)
        root.put("autoCultivateRemainingSec", state.autoCultivateRemainingSec)
        root.put("cycleElapsedSec", state.cycleElapsedSec)
        root.put("totalCyclesCompleted", state.totalCyclesCompleted)

        val martialObj = JSONObject()
        state.ownedMartialArts.forEach { (id, owned) ->
            martialObj.put(id, owned.masteryXp)
        }
        root.put("ownedMartialArts", martialObj)
        root.put("equippedCongPhapIds", JSONArray(state.equippedCongPhapIds))
        root.put("equippedVoKyIds", JSONArray(state.equippedVoKyIds))
        root.put("ownedEquipmentIds", JSONArray(state.ownedEquipmentIds.toList()))

        val eqSlotObj = JSONObject()
        state.equippedBySlot.forEach { (slot, id) -> eqSlotObj.put(slot.name, id) }
        root.put("equippedBySlot", eqSlotObj)

        root.put("consumables", mapIntToJson(state.consumables))
        root.put("foods", mapIntToJson(state.foods))
        root.put("seeds", mapIntToJson(state.seeds))
        root.put("crops", mapIntToJson(state.crops))

        val plotsArr = JSONArray()
        state.plots.forEach { plot ->
            plotsArr.put(JSONObject().apply {
                put("index", plot.index)
                put("unlocked", plot.unlocked)
                put("soilLevel", plot.soilLevel)
                put("plantedSeedId", plot.plantedSeedId ?: JSONObject.NULL)
                put("elapsedSeconds", plot.elapsedSeconds)
            })
        }
        root.put("plots", plotsArr)

        if (state.activeJob != null) {
            root.put("activeJob", JSONObject().apply {
                put("jobId", state.activeJob.jobId)
                put("elapsedSeconds", state.activeJob.elapsedSeconds)
            })
        } else {
            root.put("activeJob", JSONObject.NULL)
        }

        root.put("businessLevels", mapIntToJson(state.businessLevels))
        root.put("pendingBusinessCopper", state.pendingBusinessCopper)
        root.put("totalPlaySeconds", state.totalPlaySeconds)
        root.put("lastUpdatedEpochMs", state.lastUpdatedEpochMs)

        return root.toString()
    }

    fun fromJson(json: String): GameState? = runCatching {
        val root = JSONObject(json)
        val major = runCatching { MajorRealm.valueOf(root.getString("majorRealm")) }
            .getOrDefault(MajorRealm.PHAM_NHAN)
        val sub = runCatching { SubRealm.valueOf(root.getString("subRealm")) }
            .getOrDefault(SubRealm.SO_KY)

        val statsObj = root.optJSONObject("baseStats")
        val baseStats = if (statsObj != null) {
            StatBlock(
                strength = statsObj.optInt("strength", 5),
                vitality = statsObj.optInt("vitality", 5),
                agility = statsObj.optInt("agility", 5),
                spirit = statsObj.optInt("spirit", 5),
                comprehension = statsObj.optInt("comprehension", 5)
            )
        } else {
            StatBlock(5, 5, 5, 5, 5)
        }

        val ownedMartial = mutableMapOf<String, OwnedMartialArt>()
        root.optJSONObject("ownedMartialArts")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                ownedMartial[id] = OwnedMartialArt(id = id, masteryXp = obj.optDouble(id, 0.0))
            }
        }

        val eqBySlot = mutableMapOf<EquipmentSlot, String>()
        root.optJSONObject("equippedBySlot")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val slotName = keys.next()
                runCatching { EquipmentSlot.valueOf(slotName) }.getOrNull()?.let { slot ->
                    val eqId = obj.optString(slotName, "")
                    if (eqId.isNotEmpty()) eqBySlot[slot] = eqId
                }
            }
        }

        val plots = mutableListOf<FarmPlot>()
        val plotsArr = root.optJSONArray("plots")
        if (plotsArr != null && plotsArr.length() > 0) {
            for (i in 0 until plotsArr.length()) {
                val p = plotsArr.getJSONObject(i)
                val seedId = if (p.isNull("plantedSeedId")) null else p.optString("plantedSeedId", "").ifEmpty { null }
                plots += FarmPlot(
                    index = p.optInt("index", i),
                    unlocked = p.optBoolean("unlocked", i < 2),
                    soilLevel = p.optInt("soilLevel", 1).coerceIn(1, GameCatalog.MAX_SOIL_LEVEL),
                    plantedSeedId = seedId,
                    elapsedSeconds = p.optDouble("elapsedSeconds", 0.0)
                )
            }
            for (idx in plots.size until GameCatalog.TOTAL_FARM_PLOTS) {
                plots += FarmPlot(
                    index = idx,
                    unlocked = idx < 2,
                    soilLevel = 1
                )
            }
        } else {
            plots += defaultFarmPlots()
        }

        val activeJob = if (!root.isNull("activeJob")) {
            root.optJSONObject("activeJob")?.let { j ->
                val jobId = j.optString("jobId", "")
                if (jobId.isNotEmpty()) ActiveJob(jobId, j.optDouble("elapsedSeconds", 0.0)) else null
            }
        } else null

        val rawEquippedCongPhap = jsonArrayToStringList(root.optJSONArray("equippedCongPhapIds"))
        val rawEquippedVoKy = jsonArrayToStringList(root.optJSONArray("equippedVoKyIds"))
        val migratedCongPhap = if ("vk_bat_doan_cam" in rawEquippedVoKy && rawEquippedCongPhap.isEmpty()) {
            listOf("vk_bat_doan_cam")
        } else {
            rawEquippedCongPhap
        }
        val migratedVoKy = rawEquippedVoKy.filterNot { it == "vk_bat_doan_cam" }

        GameState(
            characterName = root.optString("characterName", "Lâm Thanh Vân").ifBlank { "Lâm Thanh Vân" },
            isDarkMode = root.optBoolean("isDarkMode", false),
            inGameElapsedDays = root.optDouble("inGameElapsedDays", 0.0).coerceAtLeast(0.0),
            startingAge = root.optInt("startingAge", 16).coerceAtLeast(10),
            majorRealm = major,
            subRealm = sub,
            hasJoinedSect = root.optBoolean("hasJoinedSect", false),
            sectRank = root.optInt("sectRank", 1).coerceIn(1, 10),
            sectContribution = root.optDouble("sectContribution", 0.0).coerceAtLeast(0.0),
            sectGraduatedToEstate = root.optBoolean("sectGraduatedToEstate", false),
            tuitionMonthsPaid = root.optInt("tuitionMonthsPaid", 0),
            tuitionCooldownSec = root.optDouble("tuitionCooldownSec", 0.0).coerceAtLeast(0.0),
            tuitionDebtMonths = root.optInt("tuitionDebtMonths", 0).coerceAtLeast(0),
            totalCopper = root.optLong("totalCopper", 100L).coerceAtLeast(0L),
            hp = root.optDouble("hp", 100.0).coerceAtLeast(0.0),
            stamina = root.optDouble("stamina", 100.0).coerceAtLeast(0.0),
            qiBlood = root.optDouble("qiBlood", 0.0).coerceAtLeast(0.0),
            lockedQiBloodBonusPct = root.optDouble("lockedQiBloodBonusPct", 0.0).coerceAtLeast(0.0),
            internalForce = root.optDouble("internalForce", 0.0).coerceAtLeast(0.0),
            transformForce = root.optDouble("transformForce", 0.0).coerceAtLeast(0.0),
            trueQi = root.optDouble("trueQi", 0.0).coerceAtLeast(0.0),
            baseStats = baseStats,
            isCultivating = root.optBoolean("isCultivating", false),
            autoCultivate = root.optBoolean("autoCultivate", false),
            autoCultivateRemainingSec = root.optDouble("autoCultivateRemainingSec", 0.0).coerceAtLeast(0.0),
            cycleElapsedSec = root.optDouble("cycleElapsedSec", 0.0).coerceAtLeast(0.0),
            totalCyclesCompleted = root.optInt("totalCyclesCompleted", 0),
            ownedMartialArts = ownedMartial,
            equippedCongPhapIds = migratedCongPhap,
            equippedVoKyIds = migratedVoKy,
            ownedEquipmentIds = jsonArrayToStringList(root.optJSONArray("ownedEquipmentIds")).toSet(),
            equippedBySlot = eqBySlot,
            consumables = jsonToMapInt(root.optJSONObject("consumables")),
            foods = jsonToMapInt(root.optJSONObject("foods")),
            seeds = jsonToMapInt(root.optJSONObject("seeds")),
            crops = jsonToMapInt(root.optJSONObject("crops")),
            plots = plots,
            activeJob = activeJob,
            businessLevels = jsonToMapInt(root.optJSONObject("businessLevels")),
            pendingBusinessCopper = root.optDouble("pendingBusinessCopper", 0.0).coerceAtLeast(0.0),
            totalPlaySeconds = root.optDouble("totalPlaySeconds", 0.0).coerceAtLeast(0.0),
            lastUpdatedEpochMs = root.optLong("lastUpdatedEpochMs", System.currentTimeMillis())
        )
    }.getOrNull()

    private fun mapIntToJson(map: Map<String, Int>): JSONObject {
        val obj = JSONObject()
        map.forEach { (k, v) -> if (v > 0) obj.put(k, v) }
        return obj
    }

    private fun jsonToMapInt(obj: JSONObject?): Map<String, Int> {
        if (obj == null) return emptyMap()
        val out = mutableMapOf<String, Int>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optInt(k, 0)
            if (v > 0) out[k] = v
        }
        return out
    }

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "")
            if (s.isNotEmpty()) list += s
        }
        return list
    }
}
