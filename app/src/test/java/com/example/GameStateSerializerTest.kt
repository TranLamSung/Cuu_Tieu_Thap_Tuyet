package com.example

import com.example.data.GameStateSerializer
import com.example.model.ActiveExpedition
import com.example.model.CourtyardActivity
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.ProfessionProgress
import com.example.model.SectPrivilegeMode
import com.example.model.StatBlock
import com.example.model.SubRealm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GameStateSerializerTest {

    @Test
    fun gameStateSerializer_migratesLegacyV2AndRoundTripsV5() {
        val legacyV2Json = """
            {
              "version": 2,
              "characterName": "Cố Nhân",
              "majorRealm": "PHAM_NHAN",
              "subRealm": "VIEN_MAN",
              "qiBlood": 250.0,
              "internalForce": 0.0,
              "equippedBySlot": {
                "WEAPON": "eq_wp_bamboo",
                "HELMET": "eq_hm_cloth",
                "ARMOR": "eq_ar_cloth",
                "PANTS": "eq_pt_cloth",
                "BOOTS": "eq_bt_straw",
                "ACCESSORY": "eq_ac_wood"
              },
              "baseStats": {
                "strength": 5,
                "vitality": 6,
                "agility": 7,
                "spirit": 8,
                "comprehension": 9
              }
            }
        """.trimIndent()

        val migrated = GameStateSerializer.fromJson(legacyV2Json)
        assertNotNull(migrated)
        migrated!!
        assertEquals("Cố Nhân", migrated.characterName)
        assertEquals(MajorRealm.PHAM_TRAN, migrated.majorRealm)
        assertEquals(SubRealm.TRONG_9, migrated.subRealm)
        assertEquals(250.0, migrated.cultivationProgress, 0.0001)
        assertEquals(StatBlock(lucDao = 5.0, thanPhap = 7.0, thePhach = 6.0, ngoTinh = 9.0, canCo = 8.0), migrated.baseStats)
        assertFalse(migrated.isDeceased)
        assertEquals("eq_wp_bamboo", migrated.equippedBySlot[EquipmentSlot.VU_KHI])
        assertEquals("eq_hm_cloth", migrated.equippedBySlot[EquipmentSlot.MU])
        assertEquals("eq_ar_cloth", migrated.equippedBySlot[EquipmentSlot.AO])
        assertEquals("eq_pt_cloth", migrated.equippedBySlot[EquipmentSlot.QUAN])
        assertEquals("eq_bt_straw", migrated.equippedBySlot[EquipmentSlot.GIAY])
        assertEquals("eq_ac_wood", migrated.equippedBySlot[EquipmentSlot.PHU_KIEN])
        assertEquals(9, GameCatalog.TOTAL_FARM_PLOTS)
        assertEquals(GameCatalog.TOTAL_FARM_PLOTS, migrated.plots.size)
        assertFalse(migrated.isFarmUnifiedSpiritEye)
        assertEquals(GameState().rawIngredients, migrated.rawIngredients)
        assertEquals(CourtyardActivity.IDLE, migrated.courtyardActivity)

        // Verify additional legacy SubRealm enum migrations
        assertEquals(SubRealm.TRONG_1, GameStateSerializer.fromJson("""{"subRealm":"HA"}""")?.subRealm)
        assertEquals(SubRealm.TRONG_1, GameStateSerializer.fromJson("""{"subRealm":"SO_KY"}""")?.subRealm)
        assertEquals(SubRealm.TRONG_4, GameStateSerializer.fromJson("""{"subRealm":"TRUNG"}""")?.subRealm)
        assertEquals(SubRealm.TRONG_7, GameStateSerializer.fromJson("""{"subRealm":"HAU"}""")?.subRealm)
        assertEquals(SubRealm.TRONG_9, GameStateSerializer.fromJson("""{"subRealm":"DINH_PHONG"}""")?.subRealm)
        assertEquals(SubRealm.TRONG_10, GameStateSerializer.fromJson("""{"subRealm":"THAP_TUYET"}""")?.subRealm)

        val updatedPlots = migrated.plots.mapIndexed { idx, plot ->
            if (idx == 0) {
                plot.copy(
                    waterRemainingSec = 75.0,
                    fertilizerId = "fert_tro_thao_moc",
                    fertilizerRemainingSec = 110.0
                )
            } else plot
        }
        val v6State = migrated.copy(
            isDeceased = true,
            satiety = 42.5,
            majorRealm = MajorRealm.HAU_THIEN,
            subRealm = SubRealm.TRONG_10,
            baseStats = StatBlock(123.4, 567.8, 99.1, 100.5, 42.3),
            hasJoinedSect = true,
            cultivationProgress = 333.0,
            cultivationMax = 420.0,
            nutritionEssence = 74.5,
            compressedQiBloodPeak = 999.0,
            courtyardActivity = CourtyardActivity.RESTING_ON_BED,
            starvingDays = 3,
            starvingElapsedSec = 12.0,
            reputation = 1250,
            monthlyStipendCooldownSec = 28.5,
            yearlyStipendDaysAccumulated = 180.0,
            rawIngredients = mapOf("ing_lua_gao" to 9, "ing_thit_linh_thu" to 2),
            plots = updatedPlots,
            coreMartialTier = 3,
            coreMartialMasteryXp = 450.0,
            ownedMartialArts = mapOf("bt_tuc_tinh_phap" to com.example.model.OwnedMartialArt("bt_tuc_tinh_phap", 50.0)),
            pedestalLevel = 5,
            pedestalFundCopper = 123_456.0,
            pedestalHungManualIds = listOf("bt_tuc_tinh_phap"),
            ownedKhaiMachItemIds = setOf("km_huyet_mach_thao"),
            hasCompletedKhaiMach = true,
            estateLevel = 5,
            equipmentMaterials = mapOf("mat_khoang_tho" to 6, "mat_phoi_pham" to 2),
            equipmentEnhanceLevels = mapOf("eq_default_vu_khi" to 4),
            equipmentTiers = mapOf("eq_default_vu_khi" to 3),
            isFarmUnifiedSpiritEye = true,
            professions = mapOf("job_luc_dao" to ProfessionProgress(tier = 2, level = 4, xp = 120.0)),
            sectExamElapsedSec = 6.5
        )
        val encoded = GameStateSerializer.toJson(v6State)
        val decoded = GameStateSerializer.fromJson(encoded)
        assertNotNull(decoded)
        decoded!!
        assertTrue(decoded.isDeceased)
        assertEquals(42.5, decoded.satiety, 0.0001)
        assertEquals(MajorRealm.HAU_THIEN, decoded.majorRealm)
        assertEquals(SubRealm.TRONG_10, decoded.subRealm)
        assertEquals(123.4, decoded.baseStats.lucDao, 0.0001)
        assertEquals(567.8, decoded.baseStats.thanPhap, 0.0001)
        assertEquals(SectPrivilegeMode.GIAO_DAU, decoded.sectPrivilegeMode)
        assertEquals(333.0, decoded.cultivationProgress, 0.0001)
        assertEquals(420.0, decoded.cultivationMax, 0.0001)
        assertEquals(74.5, decoded.nutritionEssence, 0.0001)
        assertEquals(999.0, decoded.compressedQiBloodPeak, 0.0001)
        assertEquals(CourtyardActivity.RESTING_ON_BED, decoded.courtyardActivity)
        assertEquals(3, decoded.starvingDays)
        assertEquals(12.0, decoded.starvingElapsedSec, 0.0001)
        assertEquals(1250, decoded.reputation)
        assertEquals(28.5, decoded.monthlyStipendCooldownSec, 0.0001)
        assertEquals(180.0, decoded.yearlyStipendDaysAccumulated, 0.0001)
        assertEquals(mapOf("ing_lua_gao" to 9, "ing_thit_linh_thu" to 2), decoded.rawIngredients)
        assertEquals(75.0, decoded.plots[0].waterRemainingSec, 0.0001)
        assertEquals("fert_tro_thao_moc", decoded.plots[0].fertilizerId)
        assertEquals(110.0, decoded.plots[0].fertilizerRemainingSec, 0.0001)
        assertTrue(decoded.plots[0].isWatered)
        assertTrue(decoded.plots[0].isFertilized)
        assertEquals(3, decoded.coreMartialTier)
        assertEquals(450.0, decoded.coreMartialMasteryXp, 0.0001)
        assertEquals(5, decoded.pedestalLevel)
        assertEquals(123_456.0, decoded.pedestalFundCopper, 0.0001)
        assertEquals(listOf("bt_tuc_tinh_phap"), decoded.pedestalHungManualIds)
        assertEquals(setOf("km_huyet_mach_thao"), decoded.ownedKhaiMachItemIds)
        assertTrue(decoded.hasCompletedKhaiMach)
        assertEquals(5, decoded.estateLevel)
        assertEquals(mapOf("mat_khoang_tho" to 6, "mat_phoi_pham" to 2), decoded.equipmentMaterials)
        assertEquals(mapOf("eq_default_vu_khi" to 4), decoded.equipmentEnhanceLevels)
        assertEquals(mapOf("eq_default_vu_khi" to 3), decoded.equipmentTiers)
        assertTrue(decoded.isFarmUnifiedSpiritEye)
        assertEquals(ProfessionProgress(tier = 2, level = 4, xp = 120.0), decoded.professions["job_luc_dao"])
        assertEquals(6.5, decoded.sectExamElapsedSec ?: -1.0, 0.0001)

        // Verify Step 3A catalog cross-references
        assertEquals(10, GameCatalog.libraryFloors.size)
        assertTrue(GameCatalog.libraryFloorDef(10).isForbiddenTuTienFloor)
        assertTrue(GameCatalog.manualsOnLibraryFloor(10).any { it.isTuTienManual })
        assertTrue(GameCatalog.thapTuyetRequirements.all { GameCatalog.consumableById(it.requiredPillId) != null })
        assertTrue(GameCatalog.cookingRecipes.all { r ->
            r.ingredients.keys.all {
                GameCatalog.cookingIngredientById(it) != null ||
                    GameCatalog.seedByCropId(it) != null ||
                    GameCatalog.consumableById(it) != null
            }
        })
        assertEquals(MajorRealm.TONG_SU, GameCatalog.estateLevelDef(10).requiredRealm)
        assertEquals(1_000, GameCatalog.estateLevelDef(10).requiredReputation)
    }

    @Test
    fun gameStateSerializer_migratesLegacyV7NineSlotsToV8PedestalHungManuals() {
        val legacyV7Json = """
            {
              "version": 7,
              "characterName": "Tiêu Phong",
              "pedestalLevel": 8,
              "ownedMartialArts": {
                "cp_duong_sinh_quyet": 10.0,
                "vk_thai_to_quyen": 20.0,
                "bt_tuc_tinh_phap": 30.0
              },
              "equippedCongPhapIds": ["cp_duong_sinh_quyet"],
              "equippedVoKyIds": ["vk_thai_to_quyen"],
              "equippedBiThuatIds": ["bt_tuc_tinh_phap"]
            }
        """.trimIndent()
        val migrated = GameStateSerializer.fromJson(legacyV7Json)
        assertNotNull(migrated)
        migrated!!
        assertEquals(8, migrated.pedestalLevel)
        assertEquals(
            listOf("cp_duong_sinh_quyet", "vk_thai_to_quyen", "bt_tuc_tinh_phap"),
            migrated.pedestalHungManualIds
        )
        // V9/older saves default auto-sustain & auto-loop flags on
        assertTrue(migrated.isAutoRepeatJob)
        assertTrue(migrated.isAutoRepeatExam)
        assertTrue(migrated.autoSustainEnabled)
        assertFalse(migrated.isAutoExpedition)
    }

    @Test
    fun gameStateSerializer_roundTripsV10AutoSustainBuffsAndExpedition() {
        val stateV10 = GameState(
            isAutoRepeatJob = false,
            isAutoRepeatExam = false,
            autoSustainEnabled = true,
            suspendedActivityForRest = "JOB:job_luc_dao",
            cookingSpeedBuffPct = 20.0,
            cookingSpeedBuffRemainingSec = 245.5,
            isAutoExpedition = true,
            activeExpedition = ActiveExpedition(
                areaId = "exp_hac_phong",
                elapsedSeconds = 8.5,
                battlesCompleted = 4,
                battlesWon = 3
            )
        )
        val json = GameStateSerializer.toJson(stateV10)
        val decoded = GameStateSerializer.fromJson(json)
        assertNotNull(decoded)
        decoded!!
        assertFalse(decoded.isAutoRepeatJob)
        assertFalse(decoded.isAutoRepeatExam)
        assertTrue(decoded.autoSustainEnabled)
        assertEquals("JOB:job_luc_dao", decoded.suspendedActivityForRest)
        assertEquals(20.0, decoded.cookingSpeedBuffPct, 0.0001)
        assertEquals(245.5, decoded.cookingSpeedBuffRemainingSec, 0.0001)
        assertTrue(decoded.isAutoExpedition)
        assertNotNull(decoded.activeExpedition)
        assertEquals("exp_hac_phong", decoded.activeExpedition?.areaId)
        assertEquals(8.5, decoded.activeExpedition?.elapsedSeconds ?: 0.0, 0.0001)
        assertEquals(4, decoded.activeExpedition?.battlesCompleted)
        assertEquals(3, decoded.activeExpedition?.battlesWon)
    }
}
