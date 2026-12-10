package com.example

import com.example.data.GameStateSerializer
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.MajorRealm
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
    fun gameStateSerializer_migratesLegacyV2AndRoundTripsV4() {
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

        val v4State = migrated.copy(
            isDeceased = true,
            satiety = 42.5,
            majorRealm = MajorRealm.MINH_KINH,
            subRealm = SubRealm.THAP_TUYET,
            cultivationProgress = 333.0,
            cultivationMax = 420.0,
            coreMartialTier = 3,
            coreMartialMasteryXp = 450.0,
            equippedBiThuatIds = listOf("bt_tuc_tinh_phap"),
            ownedKhaiMachItemIds = setOf("km_huyet_mach_thao"),
            hasCompletedKhaiMach = true,
            estateLevel = 5
        )
        val encoded = GameStateSerializer.toJson(v4State)
        val decoded = GameStateSerializer.fromJson(encoded)
        assertNotNull(decoded)
        decoded!!
        assertTrue(decoded.isDeceased)
        assertEquals(42.5, decoded.satiety, 0.0001)
        assertEquals(MajorRealm.MINH_KINH, decoded.majorRealm)
        assertEquals(SubRealm.THAP_TUYET, decoded.subRealm)
        assertEquals(333.0, decoded.cultivationProgress, 0.0001)
        assertEquals(420.0, decoded.cultivationMax, 0.0001)
        assertEquals(3, decoded.coreMartialTier)
        assertEquals(450.0, decoded.coreMartialMasteryXp, 0.0001)
        assertEquals(listOf("bt_tuc_tinh_phap"), decoded.equippedBiThuatIds)
        assertEquals(setOf("km_huyet_mach_thao"), decoded.ownedKhaiMachItemIds)
        assertTrue(decoded.hasCompletedKhaiMach)
        assertEquals(5, decoded.estateLevel)
    }
}
