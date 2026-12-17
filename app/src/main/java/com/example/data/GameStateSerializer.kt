package com.example.data

import com.example.model.ActiveExpedition
import com.example.model.ActiveJob
import com.example.model.CourtyardActivity
import com.example.model.EquipmentSlot
import com.example.model.FarmPlot
import com.example.model.GameCatalog
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.OwnedMartialArt
import com.example.model.ProfessionProgress
import com.example.model.StatBlock
import com.example.model.SubRealm
import com.example.model.defaultFarmPlots
import org.json.JSONArray
import org.json.JSONObject

object GameStateSerializer {

    fun toJson(state: GameState): String {
        val root = JSONObject()
        root.put("version", 10)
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
        root.put("pedestalLevel", state.pedestalLevel)
        root.put("pedestalFundCopper", state.pedestalFundCopper)
        root.put("pedestalHungManualIds", JSONArray(state.pedestalHungManualIds))
        root.put("ownedKhaiMachItemIds", JSONArray(state.ownedKhaiMachItemIds.toList()))
        root.put("hasCompletedKhaiMach", state.hasCompletedKhaiMach)
        root.put("estateLevel", state.estateLevel)
        root.put("ownedEquipmentIds", JSONArray(state.ownedEquipmentIds.toList()))

        val eqSlotObj = JSONObject()
        state.equippedBySlot.forEach { (slot, id) -> eqSlotObj.put(slot.name, id) }
        root.put("equippedBySlot", eqSlotObj)
        root.put("equipmentMaterials", mapIntToJson(state.equipmentMaterials))
        root.put("equipmentEnhanceLevels", mapIntToJson(state.equipmentEnhanceLevels))
        root.put("equipmentTiers", mapIntToJson(state.equipmentTiers))
        root.put("isFarmUnifiedSpiritEye", state.isFarmUnifiedSpiritEye)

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
        root.put("autoJobId", state.autoJobId ?: JSONObject.NULL)

        val profObj = JSONObject()
        state.professions.forEach { (id, prog) ->
            profObj.put(id, JSONObject().apply {
                put("tier", prog.tier)
                put("level", prog.level)
                put("xp", prog.xp)
            })
        }
        root.put("professions", profObj)
        root.put("sectExamElapsedSec", state.sectExamElapsedSec ?: JSONObject.NULL)

        root.put("businessLevels", mapIntToJson(state.businessLevels))
        root.put("pendingBusinessCopper", state.pendingBusinessCopper)
        root.put("totalPlaySeconds", state.totalPlaySeconds)
        root.put("lastUpdatedEpochMs", state.lastUpdatedEpochMs)

        root.put("isAutoRepeatJob", state.isAutoRepeatJob)
        root.put("isAutoRepeatExam", state.isAutoRepeatExam)
        root.put("autoSustainEnabled", state.autoSustainEnabled)
        root.put("suspendedActivityForRest", state.suspendedActivityForRest ?: JSONObject.NULL)
        root.put("cookingSpeedBuffPct", state.cookingSpeedBuffPct)
        root.put("cookingSpeedBuffRemainingSec", state.cookingSpeedBuffRemainingSec)
        root.put("isAutoExpedition", state.isAutoExpedition)
        if (state.activeExpedition != null) {
            root.put("activeExpedition", JSONObject().apply {
                put("areaId", state.activeExpedition.areaId)
                put("elapsedSeconds", state.activeExpedition.elapsedSeconds)
                put("battlesCompleted", state.activeExpedition.battlesCompleted)
                put("battlesWon", state.activeExpedition.battlesWon)
            })
        } else {
            root.put("activeExpedition", JSONObject.NULL)
        }

        return root.toString()
    }

    fun fromJson(json: String): GameState? = runCatching {
        val root = JSONObject(json)
        val rawMajor = root.optString("majorRealm", MajorRealm.PHAM_TRAN.name)
        val major = when (rawMajor) {
            "PHAM_NHAN" -> MajorRealm.PHAM_TRAN
            else -> runCatching { MajorRealm.valueOf(rawMajor) }.getOrDefault(MajorRealm.PHAM_TRAN)
        }
        val rawSub = root.optString("subRealm", SubRealm.TRONG_1.name)
        val sub = when (rawSub) {
            "HA", "SO_KY" -> SubRealm.TRONG_1
            "TRUNG", "TRUNG_KY" -> SubRealm.TRONG_4
            "HAU", "HAU_KY" -> SubRealm.TRONG_7
            "DINH_PHONG", "VIEN_MAN" -> SubRealm.TRONG_9
            "THAP_TUYET" -> SubRealm.TRONG_10
            else -> runCatching { SubRealm.valueOf(rawSub) }.getOrDefault(SubRealm.TRONG_1)
        }

        val statsObj = root.optJSONObject("baseStats")
        val baseStats = if (statsObj != null) {
            StatBlock(
                lucDao = if (statsObj.has("lucDao")) statsObj.optDouble("lucDao", 0.4) else statsObj.optDouble("strength", 0.4),
                thanPhap = if (statsObj.has("thanPhap")) statsObj.optDouble("thanPhap", 0.4) else statsObj.optDouble("agility", 0.4),
                thePhach = if (statsObj.has("thePhach")) statsObj.optDouble("thePhach", 0.4) else statsObj.optDouble("vitality", 0.4),
                ngoTinh = if (statsObj.has("ngoTinh")) statsObj.optDouble("ngoTinh", 0.4) else statsObj.optDouble("comprehension", 0.4),
                canCo = if (statsObj.has("canCo")) statsObj.optDouble("canCo", 0.4) else statsObj.optDouble("spirit", 0.4)
            )
        } else {
            StatBlock(0.4, 0.4, 0.4, 0.4, 0.4)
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

        val isFarmUnifiedSpiritEye = root.optBoolean("isFarmUnifiedSpiritEye", false)
        val plots = mutableListOf<FarmPlot>()
        val plotsArr = root.optJSONArray("plots")
        if (plotsArr != null && plotsArr.length() > 0) {
            for (i in 0 until minOf(plotsArr.length(), GameCatalog.TOTAL_FARM_PLOTS)) {
                val p = plotsArr.getJSONObject(i)
                val seedId = if (p.isNull("plantedSeedId")) null else p.optString("plantedSeedId", "").ifEmpty { null }
                val fertId = if (p.isNull("fertilizerId")) null else p.optString("fertilizerId", "").ifEmpty { null }
                val spiritEye = isFarmUnifiedSpiritEye && i == 0
                val soilLvl = p.optInt("soilLevel", 1).coerceIn(1, GameCatalog.MAX_SOIL_LEVEL)
                plots += FarmPlot(
                    index = i,
                    unlocked = p.optBoolean("unlocked", i == 0),
                    soilLevel = soilLvl,
                    plantedSeedId = if (isFarmUnifiedSpiritEye && i > 0) null else seedId,
                    elapsedSeconds = if (isFarmUnifiedSpiritEye && i > 0) 0.0 else p.optDouble("elapsedSeconds", 0.0),
                    isSpiritEye = spiritEye,
                    waterRemainingSec = p.optDouble("waterRemainingSec", 0.0).coerceAtLeast(0.0),
                    fertilizerId = fertId,
                    fertilizerRemainingSec = p.optDouble("fertilizerRemainingSec", 0.0).coerceAtLeast(0.0)
                )
            }
            for (idx in plots.size until GameCatalog.TOTAL_FARM_PLOTS) {
                plots += FarmPlot(
                    index = idx,
                    unlocked = idx == 0,
                    soilLevel = 1,
                    isSpiritEye = isFarmUnifiedSpiritEye && idx == 0
                )
            }
        } else {
            plots += defaultFarmPlots().map { plot ->
                if (isFarmUnifiedSpiritEye && plot.index == 0) {
                    plot.copy(unlocked = true, soilLevel = GameCatalog.MAX_SOIL_LEVEL, isSpiritEye = true)
                } else plot
            }
        }

        val activeJob = if (!root.isNull("activeJob")) {
            root.optJSONObject("activeJob")?.let { j ->
                val jobId = j.optString("jobId", "")
                if (jobId.isNotEmpty() && GameCatalog.jobById(jobId) != null) {
                    ActiveJob(jobId, j.optDouble("elapsedSeconds", 0.0).coerceAtLeast(0.0))
                } else null
            }
        } else null
        val autoJobId = if (!root.has("autoJobId") || root.isNull("autoJobId")) {
            null
        } else {
            root.optString("autoJobId", "").takeIf { it.isNotEmpty() && GameCatalog.jobById(it) != null }
        }

        val professions = mutableMapOf<String, ProfessionProgress>()
        root.optJSONObject("professions")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val jobId = keys.next()
                if (GameCatalog.jobById(jobId) != null) {
                    val pObj = obj.optJSONObject(jobId)
                    if (pObj != null) {
                        professions[jobId] = ProfessionProgress(
                            tier = pObj.optInt("tier", 1).coerceIn(1, GameCatalog.PROFESSION_MAX_TIER),
                            level = pObj.optInt("level", 1).coerceIn(1, GameCatalog.PROFESSION_MAX_LEVEL),
                            xp = pObj.optDouble("xp", 0.0).coerceAtLeast(0.0)
                        )
                    }
                }
            }
        }
        val sectExamElapsedSec = if (!root.has("sectExamElapsedSec") || root.isNull("sectExamElapsedSec")) {
            null
        } else {
            root.optDouble("sectExamElapsedSec", 0.0).coerceAtLeast(0.0)
        }

        val pedestalLevel = root.optInt("pedestalLevel", 1).coerceIn(1, GameCatalog.MAX_PEDESTAL_LEVEL)
        val pedestalFundCopper = root.optDouble("pedestalFundCopper", 0.0).coerceAtLeast(0.0)
        val maxPedestalSlots = GameCatalog.pedestalLevelDef(pedestalLevel).maxSlots
        val coreMartialTier = root.optInt("coreMartialTier", 1).coerceIn(1, GameCatalog.MAX_CORE_MARTIAL_TIER)
        val coreMartialMasteryXp = root.optDouble("coreMartialMasteryXp", 0.0).coerceAtLeast(0.0)

        val rawHungIds = if (root.has("pedestalHungManualIds")) {
            jsonArrayToStringList(root.optJSONArray("pedestalHungManualIds"))
        } else {
            jsonArrayToStringList(root.optJSONArray("equippedCongPhapIds")) +
                jsonArrayToStringList(root.optJSONArray("equippedVoKyIds")) +
                jsonArrayToStringList(root.optJSONArray("equippedBiThuatIds"))
        }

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
        val isCoreActive = hasCompletedKhaiMach || hasJoinedSect || coreMartialTier > 1 || coreMartialMasteryXp > 0.0
        val migratedHung = rawHungIds
            .distinct()
            .filter { id ->
                if (id == GameCatalog.CORE_MARTIAL_ID) {
                    isCoreActive && !com.example.model.GameFormulas.isMartialMastered(coreMartialMasteryXp)
                } else {
                    val owned = ownedMartial[id]
                    owned != null && GameCatalog.martialArtById(id) != null && !com.example.model.GameFormulas.isMartialMastered(owned.masteryXp)
                }
            }
            .take(maxPedestalSlots)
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
        val suspendedActivityForRest = if (!root.has("suspendedActivityForRest") || root.isNull("suspendedActivityForRest")) {
            null
        } else {
            root.optString("suspendedActivityForRest", "").ifEmpty { null }
        }
        val activeExpedition = if (!root.has("activeExpedition") || root.isNull("activeExpedition")) {
            null
        } else {
            root.optJSONObject("activeExpedition")?.let { exp ->
                val areaId = exp.optString("areaId", "")
                if (areaId.isNotEmpty() && GameCatalog.expeditionAreaById(areaId) != null) {
                    ActiveExpedition(
                        areaId = areaId,
                        elapsedSeconds = exp.optDouble("elapsedSeconds", 0.0).coerceAtLeast(0.0),
                        battlesCompleted = exp.optInt("battlesCompleted", 0).coerceAtLeast(0),
                        battlesWon = exp.optInt("battlesWon", 0).coerceAtLeast(0)
                    )
                } else null
            }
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
            totalCopper = root.optLong("totalCopper", 30L).coerceAtLeast(0L),
            hp = root.optDouble("hp", 100.0).coerceAtLeast(0.0),
            maxHp = root.optDouble("maxHp", major.baseMaxHp).coerceAtLeast(1.0),
            maxStamina = root.optDouble("maxStamina", GameCatalog.STAMINA_MAX).coerceAtLeast(GameCatalog.STAMINA_MAX),
            stamina = root.optDouble("stamina", GameCatalog.STAMINA_MAX).coerceIn(
                0.0,
                root.optDouble("maxStamina", GameCatalog.STAMINA_MAX).coerceAtLeast(GameCatalog.STAMINA_MAX)
            ),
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
            coreMartialTier = coreMartialTier,
            coreMartialMasteryXp = coreMartialMasteryXp,
            pedestalLevel = pedestalLevel,
            pedestalFundCopper = pedestalFundCopper,
            pedestalHungManualIds = migratedHung,
            ownedKhaiMachItemIds = ownedKhaiMach,
            hasCompletedKhaiMach = hasCompletedKhaiMach,
            estateLevel = root.optInt("estateLevel", 1).coerceIn(1, GameCatalog.MAX_ESTATE_LEVEL),
            ownedEquipmentIds = jsonArrayToStringList(root.optJSONArray("ownedEquipmentIds")).toSet() +
                GameState.DEFAULT_STARTER_EQUIPMENT_IDS,
            equippedBySlot = eqBySlot,
            equipmentMaterials = jsonToMapInt(root.optJSONObject("equipmentMaterials")),
            equipmentEnhanceLevels = jsonToMapInt(root.optJSONObject("equipmentEnhanceLevels")),
            equipmentTiers = jsonToMapInt(root.optJSONObject("equipmentTiers")),
            consumables = jsonToMapInt(root.optJSONObject("consumables")),
            foods = jsonToMapInt(root.optJSONObject("foods")),
            rawIngredients = rawIngredients,
            seeds = jsonToMapInt(root.optJSONObject("seeds")),
            crops = jsonToMapInt(root.optJSONObject("crops")),
            plots = plots,
            isFarmUnifiedSpiritEye = isFarmUnifiedSpiritEye,
            activeJob = activeJob,
            autoJobId = autoJobId,
            professions = professions,
            sectExamElapsedSec = sectExamElapsedSec,
            businessLevels = jsonToMapInt(root.optJSONObject("businessLevels")),
            pendingBusinessCopper = root.optDouble("pendingBusinessCopper", 0.0).coerceAtLeast(0.0),
            totalPlaySeconds = root.optDouble("totalPlaySeconds", 0.0).coerceAtLeast(0.0),
            lastUpdatedEpochMs = root.optLong("lastUpdatedEpochMs", System.currentTimeMillis()),
            isAutoRepeatJob = root.optBoolean("isAutoRepeatJob", true),
            isAutoRepeatExam = root.optBoolean("isAutoRepeatExam", true),
            autoSustainEnabled = root.optBoolean("autoSustainEnabled", true),
            suspendedActivityForRest = suspendedActivityForRest,
            cookingSpeedBuffPct = root.optDouble("cookingSpeedBuffPct", 0.0).coerceAtLeast(0.0),
            cookingSpeedBuffRemainingSec = root.optDouble("cookingSpeedBuffRemainingSec", 0.0).coerceAtLeast(0.0),
            isAutoExpedition = root.optBoolean("isAutoExpedition", false),
            activeExpedition = activeExpedition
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
