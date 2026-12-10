package com.example.data

import com.example.model.ActiveJob
import com.example.model.CourtyardActivity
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
        root.put("version", 5)
        root.put("characterName", state.characterName)
        root.put("isDarkMode", state.isDarkMode)
        root.put("inGameElapsedDays", state.inGameElapsedDays)
        root.put("startingAge", state.startingAge)
        root.put("isDeceased", state.isDeceased)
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
        root.put("maxHp", state.maxHp)
        root.put("stamina", state.stamina)
        root.put("maxStamina", state.maxStamina)
        root.put("satiety", state.satiety)
        root.put("maxSatiety", state.maxSatiety)
        root.put("cultivationProgress", state.cultivationProgress)
        root.put("cultivationMax", state.cultivationMax)
        root.put("lockedQiBloodBonusPct", state.lockedQiBloodBonusPct)
        root.put("nutritionEssence", state.nutritionEssence)
        root.put("compressedQiBloodPeak", state.compressedQiBloodPeak)

        val stats = JSONObject().apply {
            put("lucDao", state.baseStats.lucDao)
            put("thanPhap", state.baseStats.thanPhap)
            put("thePhach", state.baseStats.thePhach)
            put("ngoTinh", state.baseStats.ngoTinh)
            put("canCo", state.baseStats.canCo)
        }
        root.put("baseStats", stats)

        root.put("isCultivating", state.isCultivating)
        root.put("courtyardActivity", state.courtyardActivity.name)
        root.put("autoCultivate", state.autoCultivate)
        root.put("autoCultivateRemainingSec", state.autoCultivateRemainingSec)
        root.put("cycleElapsedSec", state.cycleElapsedSec)
        root.put("totalCyclesCompleted", state.totalCyclesCompleted)
        root.put("starvingDays", state.starvingDays)
        root.put("starvingElapsedSec", state.starvingElapsedSec)
        root.put("reputation", state.reputation)
        root.put("monthlyStipendCooldownSec", state.monthlyStipendCooldownSec)
        root.put("yearlyStipendDaysAccumulated", state.yearlyStipendDaysAccumulated)

        val martialObj = JSONObject()
        state.ownedMartialArts.forEach { (id, owned) ->
            martialObj.put(id, owned.masteryXp)
        }
        root.put("ownedMartialArts", martialObj)
        root.put("coreMartialTier", state.coreMartialTier)
        root.put("coreMartialMasteryXp", state.coreMartialMasteryXp)
        root.put("equippedCongPhapIds", JSONArray(state.equippedCongPhapIds))
        root.put("equippedVoKyIds", JSONArray(state.equippedVoKyIds))
        root.put("equippedBiThuatIds", JSONArray(state.equippedBiThuatIds))
        root.put("ownedKhaiMachItemIds", JSONArray(state.ownedKhaiMachItemIds.toList()))
        root.put("hasCompletedKhaiMach", state.hasCompletedKhaiMach)
        root.put("estateLevel", state.estateLevel)
        root.put("ownedEquipmentIds", JSONArray(state.ownedEquipmentIds.toList()))

        val eqSlotObj = JSONObject()
        state.equippedBySlot.forEach { (slot, id) -> eqSlotObj.put(slot.name, id) }
        root.put("equippedBySlot", eqSlotObj)

        root.put("consumables", mapIntToJson(state.consumables))
        root.put("foods", mapIntToJson(state.foods))
        root.put("rawIngredients", mapIntToJson(state.rawIngredients))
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
                put("isSpiritEye", plot.isSpiritEye)
                put("waterRemainingSec", plot.waterRemainingSec)
                put("fertilizerId", plot.fertilizerId ?: JSONObject.NULL)
                put("fertilizerRemainingSec", plot.fertilizerRemainingSec)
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
        val rawMajor = root.optString("majorRealm", MajorRealm.PHAM_TRAN.name)
        val major = when (rawMajor) {
            "PHAM_NHAN" -> MajorRealm.PHAM_TRAN
            else -> runCatching { MajorRealm.valueOf(rawMajor) }.getOrDefault(MajorRealm.PHAM_TRAN)
        }
        val rawSub = root.optString("subRealm", SubRealm.HA.name)
        val sub = when (rawSub) {
            "SO_KY" -> SubRealm.HA
            "TRUNG_KY" -> SubRealm.TRUNG
            "HAU_KY" -> SubRealm.HAU
            "VIEN_MAN" -> SubRealm.DINH_PHONG
            else -> runCatching { SubRealm.valueOf(rawSub) }.getOrDefault(SubRealm.HA)
        }

        val statsObj = root.optJSONObject("baseStats")
        val baseStats = if (statsObj != null) {
            StatBlock(
                lucDao = if (statsObj.has("lucDao")) statsObj.optInt("lucDao", 1) else statsObj.optInt("strength", 1),
                thanPhap = if (statsObj.has("thanPhap")) statsObj.optInt("thanPhap", 1) else statsObj.optInt("agility", 1),
                thePhach = if (statsObj.has("thePhach")) statsObj.optInt("thePhach", 1) else statsObj.optInt("vitality", 1),
                ngoTinh = if (statsObj.has("ngoTinh")) statsObj.optInt("ngoTinh", 1) else statsObj.optInt("comprehension", 1),
                canCo = if (statsObj.has("canCo")) statsObj.optInt("canCo", 1) else statsObj.optInt("spirit", 1)
            )
        } else {
            StatBlock(1, 1, 1, 1, 1)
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
                val mappedSlot = when (slotName) {
                    "WEAPON" -> EquipmentSlot.VU_KHI
                    "HELMET" -> EquipmentSlot.MU
                    "ARMOR" -> EquipmentSlot.AO
                    "PANTS" -> EquipmentSlot.QUAN
                    "BOOTS" -> EquipmentSlot.GIAY
                    "ACCESSORY" -> EquipmentSlot.PHU_KIEN
                    else -> runCatching { EquipmentSlot.valueOf(slotName) }.getOrNull()
                }
                mappedSlot?.let { slot ->
                    val eqId = obj.optString(slotName, "")
                    if (eqId.isNotEmpty()) eqBySlot[slot] = eqId
                }
            }
        }

        val plots = mutableListOf<FarmPlot>()
        val plotsArr = root.optJSONArray("plots")
        if (plotsArr != null && plotsArr.length() > 0) {
            for (i in 0 until minOf(plotsArr.length(), GameCatalog.TOTAL_FARM_PLOTS)) {
                val p = plotsArr.getJSONObject(i)
                val idx = p.optInt("index", i)
                val seedId = if (p.isNull("plantedSeedId")) null else p.optString("plantedSeedId", "").ifEmpty { null }
                val fertId = if (p.isNull("fertilizerId")) null else p.optString("fertilizerId", "").ifEmpty { null }
                val spiritEye = p.optBoolean("isSpiritEye", idx == GameCatalog.SPIRIT_EYE_PLOT_INDEX) ||
                    idx == GameCatalog.SPIRIT_EYE_PLOT_INDEX
                val soilLvl = p.optInt("soilLevel", if (spiritEye) 3 else 1).coerceIn(1, GameCatalog.MAX_SOIL_LEVEL)
                plots += FarmPlot(
                    index = idx,
                    unlocked = p.optBoolean("unlocked", i < 2),
                    soilLevel = if (spiritEye) maxOf(3, soilLvl) else soilLvl,
                    plantedSeedId = seedId,
                    elapsedSeconds = p.optDouble("elapsedSeconds", 0.0),
                    isSpiritEye = spiritEye,
                    waterRemainingSec = p.optDouble("waterRemainingSec", 0.0).coerceAtLeast(0.0),
                    fertilizerId = fertId,
                    fertilizerRemainingSec = p.optDouble("fertilizerRemainingSec", 0.0).coerceAtLeast(0.0)
                )
            }
            for (idx in plots.size until GameCatalog.TOTAL_FARM_PLOTS) {
                val spiritEye = idx == GameCatalog.SPIRIT_EYE_PLOT_INDEX
                plots += FarmPlot(
                    index = idx,
                    unlocked = idx < 2,
                    soilLevel = if (spiritEye) 3 else 1,
                    isSpiritEye = spiritEye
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

        val cultivationProgress = if (root.has("cultivationProgress")) {
            root.optDouble("cultivationProgress", 0.0).coerceAtLeast(0.0)
        } else {
            when (major.resourceType) {
                com.example.model.RealmResourceType.QI_BLOOD -> root.optDouble("qiBlood", 0.0)
                com.example.model.RealmResourceType.INTERNAL_FORCE -> root.optDouble("internalForce", 0.0)
                com.example.model.RealmResourceType.TRANSFORM_FORCE -> root.optDouble("transformForce", 0.0)
                com.example.model.RealmResourceType.TRUE_QI -> root.optDouble("trueQi", 0.0)
                com.example.model.RealmResourceType.LOCKED -> 0.0
            }.coerceAtLeast(0.0)
        }
        val defaultCultMax = com.example.model.GameFormulas.cultivationMaxFor(major, sub)

        val hasJoinedSect = root.optBoolean("hasJoinedSect", false)
        val hasCompletedKhaiMach = if (root.has("hasCompletedKhaiMach")) {
            root.optBoolean("hasCompletedKhaiMach", false)
        } else {
            major != MajorRealm.PHAM_TRAN || hasJoinedSect || ownedMartial.isNotEmpty() || cultivationProgress > 0.0
        }
        val equippedBiThuat = jsonArrayToStringList(root.optJSONArray("equippedBiThuatIds"))
            .take(GameCatalog.MAX_BI_THUAT_SLOTS)
        val ownedKhaiMach = jsonArrayToStringList(root.optJSONArray("ownedKhaiMachItemIds")).toSet()
        val isCultivating = root.optBoolean("isCultivating", false)
        val rawActivity = root.optString("courtyardActivity", "")
        val courtyardActivity = if (rawActivity.isNotEmpty()) {
            runCatching { CourtyardActivity.valueOf(rawActivity) }
                .getOrDefault(if (isCultivating) CourtyardActivity.MEDITATING_ON_MAT else CourtyardActivity.IDLE)
        } else {
            if (isCultivating) CourtyardActivity.MEDITATING_ON_MAT else CourtyardActivity.IDLE
        }
        val rawIngredients = if (root.has("rawIngredients")) {
            jsonToMapInt(root.optJSONObject("rawIngredients"))
        } else {
            GameState().rawIngredients
        }

        GameState(
            characterName = root.optString("characterName", "Lâm Thanh Vân").ifBlank { "Lâm Thanh Vân" },
            isDarkMode = root.optBoolean("isDarkMode", false),
            inGameElapsedDays = root.optDouble("inGameElapsedDays", 0.0).coerceAtLeast(0.0),
            startingAge = root.optInt("startingAge", 16).coerceAtLeast(10),
            isDeceased = root.optBoolean("isDeceased", false),
            majorRealm = major,
            subRealm = sub,
            hasJoinedSect = hasJoinedSect,
            sectRank = root.optInt("sectRank", 1).coerceIn(1, 10),
            sectContribution = root.optDouble("sectContribution", 0.0).coerceAtLeast(0.0),
            sectGraduatedToEstate = root.optBoolean("sectGraduatedToEstate", false),
            tuitionMonthsPaid = root.optInt("tuitionMonthsPaid", 0),
            tuitionCooldownSec = root.optDouble("tuitionCooldownSec", 0.0).coerceAtLeast(0.0),
            tuitionDebtMonths = root.optInt("tuitionDebtMonths", 0).coerceAtLeast(0),
            totalCopper = root.optLong("totalCopper", 100L).coerceAtLeast(0L),
            hp = root.optDouble("hp", 100.0).coerceAtLeast(0.0),
            maxHp = root.optDouble("maxHp", major.baseMaxHp).coerceAtLeast(1.0),
            stamina = root.optDouble("stamina", GameCatalog.STAMINA_MAX).coerceIn(0.0, GameCatalog.STAMINA_MAX),
            maxStamina = root.optDouble("maxStamina", GameCatalog.STAMINA_MAX).coerceAtLeast(1.0),
            satiety = root.optDouble("satiety", GameCatalog.SATIETY_MAX).coerceIn(0.0, GameCatalog.SATIETY_MAX),
            maxSatiety = root.optDouble("maxSatiety", GameCatalog.SATIETY_MAX).coerceAtLeast(1.0),
            cultivationProgress = cultivationProgress,
            cultivationMax = root.optDouble("cultivationMax", defaultCultMax).coerceAtLeast(1.0),
            lockedQiBloodBonusPct = root.optDouble("lockedQiBloodBonusPct", 0.0).coerceAtLeast(0.0),
            nutritionEssence = root.optDouble("nutritionEssence", 0.0).coerceAtLeast(0.0),
            compressedQiBloodPeak = root.optDouble("compressedQiBloodPeak", 0.0).coerceAtLeast(0.0),
            baseStats = baseStats,
            isCultivating = isCultivating,
            courtyardActivity = courtyardActivity,
            autoCultivate = root.optBoolean("autoCultivate", false),
            autoCultivateRemainingSec = root.optDouble("autoCultivateRemainingSec", 0.0).coerceAtLeast(0.0),
            cycleElapsedSec = root.optDouble("cycleElapsedSec", 0.0).coerceAtLeast(0.0),
            totalCyclesCompleted = root.optInt("totalCyclesCompleted", 0),
            starvingDays = root.optInt("starvingDays", 0).coerceAtLeast(0),
            starvingElapsedSec = root.optDouble("starvingElapsedSec", 0.0).coerceAtLeast(0.0),
            reputation = root.optInt("reputation", 0).coerceAtLeast(0),
            monthlyStipendCooldownSec = root.optDouble("monthlyStipendCooldownSec", GameCatalog.SECT_MONTH_COOLDOWN_SEC).coerceAtLeast(0.0),
            yearlyStipendDaysAccumulated = root.optDouble("yearlyStipendDaysAccumulated", 0.0).coerceAtLeast(0.0),
            ownedMartialArts = ownedMartial,
            coreMartialTier = root.optInt("coreMartialTier", 1).coerceIn(1, GameCatalog.MAX_CORE_MARTIAL_TIER),
            coreMartialMasteryXp = root.optDouble("coreMartialMasteryXp", 0.0).coerceAtLeast(0.0),
            equippedCongPhapIds = migratedCongPhap.take(GameCatalog.MAX_CONG_PHAP_SLOTS),
            equippedVoKyIds = migratedVoKy.take(GameCatalog.MAX_VO_KY_SLOTS),
            equippedBiThuatIds = equippedBiThuat,
            ownedKhaiMachItemIds = ownedKhaiMach,
            hasCompletedKhaiMach = hasCompletedKhaiMach,
            estateLevel = root.optInt("estateLevel", 1).coerceIn(1, GameCatalog.MAX_ESTATE_LEVEL),
            ownedEquipmentIds = jsonArrayToStringList(root.optJSONArray("ownedEquipmentIds")).toSet(),
            equippedBySlot = eqBySlot,
            consumables = jsonToMapInt(root.optJSONObject("consumables")),
            foods = jsonToMapInt(root.optJSONObject("foods")),
            rawIngredients = rawIngredients,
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
