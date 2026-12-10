package com.example

import com.example.data.GameStateSerializer
import com.example.model.CourtyardActivity
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameState
import com.example.model.MajorRealm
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
        assertEquals(SubRealm.DINH_PHONG, migrated.subRealm)
        assertEquals(250.0, migrated.cultivationProgress, 0.0001)
        assertEquals(StatBlock(lucDao = 5, thanPhap = 7, thePhach = 6, ngoTinh = 9, canCo = 8), migrated.baseStats)
        assertFalse(migrated.isDeceased)
        assertEquals("eq_wp_bamboo", migrated.equippedBySlot[EquipmentSlot.VU_KHI])
        assertEquals("eq_hm_cloth", migrated.equippedBySlot[EquipmentSlot.MU])
        assertEquals("eq_ar_cloth", migrated.equippedBySlot[EquipmentSlot.AO])
        assertEquals("eq_pt_cloth", migrated.equippedBySlot[EquipmentSlot.QUAN])
        assertEquals("eq_bt_straw", migrated.equippedBySlot[EquipmentSlot.GIAY])
        assertEquals("eq_ac_wood", migrated.equippedBySlot[EquipmentSlot.PHU_KIEN])
        assertEquals(GameCatalog.TOTAL_FARM_PLOTS, migrated.plots.size)
        assertTrue(migrated.plots[GameCatalog.SPIRIT_EYE_PLOT_INDEX].isSpiritEye)
        assertEquals(GameState().rawIngredients, migrated.rawIngredients)
        assertEquals(CourtyardActivity.IDLE, migrated.courtyardActivity)

        val updatedPlots = migrated.plots.mapIndexed { idx, plot ->
            if (idx == 0) {
                plot.copy(
                    waterRemainingSec = 75.0,
                    fertilizerId = "fert_tro_thao_moc",
                    fertilizerRemainingSec = 110.0
                )
            } else plot
        }
        val v5State = migrated.copy(
            isDeceased = true,
            satiety = 42.5,
            majorRealm = MajorRealm.HAU_THIEN,
            subRealm = SubRealm.THAP_TUYET,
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
            equippedBiThuatIds = listOf("bt_tuc_tinh_phap"),
            ownedKhaiMachItemIds = setOf("km_huyet_mach_thao"),
            hasCompletedKhaiMach = true,
            estateLevel = 5
        )
        val encoded = GameStateSerializer.toJson(v5State)
        val decoded = GameStateSerializer.fromJson(encoded)
        assertNotNull(decoded)
        decoded!!
        assertTrue(decoded.isDeceased)
        assertEquals(42.5, decoded.satiety, 0.0001)
        assertEquals(MajorRealm.HAU_THIEN, decoded.majorRealm)
        assertEquals(SubRealm.THAP_TUYET, decoded.subRealm)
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
        assertEquals(listOf("bt_tuc_tinh_phap"), decoded.equippedBiThuatIds)
        assertEquals(setOf("km_huyet_mach_thao"), decoded.ownedKhaiMachItemIds)
        assertTrue(decoded.hasCompletedKhaiMach)
        assertEquals(5, decoded.estateLevel)

        // Verify Step 3A catalog cross-references
        assertEquals(10, GameCatalog.libraryFloors.size)
        assertTrue(GameCatalog.libraryFloorDef(10).isForbiddenTuTienFloor)
        assertTrue(GameCatalog.manualsOnLibraryFloor(10).any { it.isTuTienManual })
        assertTrue(GameCatalog.thapTuyetRequirements.all { GameCatalog.consumableById(it.requiredPillId) != null })
        assertTrue(GameCatalog.cookingRecipes.all { r -> r.ingredients.keys.all { GameCatalog.cookingIngredientById(it) != null } })
        assertEquals(MajorRealm.TONG_SU, GameCatalog.estateLevelDef(10).requiredRealm)
        assertEquals(1_000, GameCatalog.estateLevelDef(10).requiredReputation)
    }
}
