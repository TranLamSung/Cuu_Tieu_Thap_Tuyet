package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import com.example.model.ActiveExpedition
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.StatBlock
import com.example.ui.screens.ExpeditionDialog
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TownScreen
import com.example.ui.theme.CuuTieuTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExpeditionFlowRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun expeditionTrigger_fromMapMarker_invokesOpenCallback() {
        val state = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            baseStats = StatBlock(20.0, 20.0, 20.0, 20.0, 20.0)
        )
        val stats = GameFormulas.computeStats(state)
        var openCount = 0

        composeRule.setContent {
            CuuTieuTheme(darkTheme = false) {
                TownScreen(
                    state = state,
                    stats = stats,
                    activeBuilding = null,
                    onOpenBuilding = {},
                    onGoToHome = {},
                    onJoinMartialHall = {},
                    onPracticeMartialHall = {},
                    onPayMonthlyTuition = {},
                    onBuyKhaiMachItem = {},
                    onCompleteKhaiMach = {},
                    onBuyMartialArt = {},
                    onBuyConsumable = { _, _ -> },
                    onBuyEquipment = {},
                    onBuyEquipmentMaterial = { _, _ -> },
                    onBuyFood = { _, _ -> },
                    onBuyOrUpgradeBusiness = {},
                    onCollectBusinessIncome = {},
                    onBuySeed = { _, _ -> },
                    onSellSeed = { _, _ -> },
                    onSellAllSeeds = {},
                    onSellCrop = { _, _ -> },
                    onSellAllCrops = {},
                    onBuyCookingIngredient = { _, _ -> },
                    onBuyFertilizer = { _, _ -> },
                    onStartJob = {},
                    onToggleAutoJob = {},
                    onEvolveProfession = {},
                    onToggleAutoExam = {},
                    onToggleAutoJobRepeat = {},
                    onOpenExpedition = { openCount++ }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("map_marker_expedition").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, openCount)
    }

    @Test
    fun expeditionTrigger_fromStatsScreen_invokesOpenCallback() {
        val state = GameState(
            majorRealm = MajorRealm.MINH_KINH,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            baseStats = StatBlock(20.0, 20.0, 20.0, 20.0, 20.0)
        )
        val stats = GameFormulas.computeStats(state)
        var openCount = 0

        composeRule.setContent {
            CuuTieuTheme(darkTheme = false) {
                StatsScreen(
                    state = state,
                    stats = stats,
                    onEquipOrUnequip = {},
                    onEnhanceEquipment = {},
                    onFuseEquipment = {},
                    onUseConsumable = {},
                    onUseConsumableBatch = { _, _ -> },
                    onUseBoNguyenTaiTao = { _, _ -> },
                    onUseFood = {},
                    onGoToEquipmentShop = {},
                    onOpenExpedition = { openCount++ }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_expedition_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, openCount)
    }

    @Test
    fun expeditionDialog_displaysCombatStatsAllSevenAreasAndControlsWithoutCloseButton() {
        val state = GameState(
            majorRealm = MajorRealm.TONG_SU,
            hasJoinedSect = true,
            hasCompletedKhaiMach = true,
            reputation = 42,
            hp = 500.0,
            stamina = 100.0,
            baseStats = StatBlock(50.0, 50.0, 50.0, 50.0, 50.0),
            isAutoExpedition = true,
            activeExpedition = ActiveExpedition(
                areaId = "exp_thanh_khe",
                elapsedSeconds = 6.0,
                battlesCompleted = 3,
                battlesWon = 3
            )
        )
        val stats = GameFormulas.computeStats(state)
        val report = GameFormulas.ExpeditionReport(
            areaId = "exp_thanh_khe",
            areaName = "Thanh Khê Ngoại Sơn",
            enemyName = "Hắc Sơn Dã Lang",
            won = true,
            hpLost = 12.0,
            reputationGained = 2,
            dropLabels = listOf("Huyền Thiết Khoáng Thô x2")
        )
        var startedArea: Pair<String, Boolean>? = null
        var stopped = false
        var toggledAuto: Boolean? = null
        var dismissed = false

        composeRule.setContent {
            CuuTieuTheme(darkTheme = false) {
                ExpeditionDialog(
                    state = state,
                    stats = stats,
                    lastReport = report,
                    onStartExpedition = { id, auto -> startedArea = id to auto },
                    onStopExpedition = { stopped = true },
                    onToggleAutoExpedition = { toggledAuto = it },
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expedition_combat_stats_card").assertIsDisplayed()
        composeRule.onNodeWithTag("expedition_reputation_badge").assertIsDisplayed()

        composeRule.onNodeWithTag("expedition_areas_list")
            .performScrollToNode(hasTestTag("expedition_active_card"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expedition_active_card").assertIsDisplayed()

        // Toggle auto & stop expedition buttons work
        composeRule.onNodeWithTag("expedition_auto_toggle").performClick()
        composeRule.waitForIdle()
        assertEquals(false, toggledAuto)

        composeRule.onNodeWithTag("expedition_stop_button").performClick()
        composeRule.waitForIdle()
        assertTrue(stopped)

        composeRule.onNodeWithTag("expedition_areas_list")
            .performScrollToNode(hasTestTag("expedition_last_report_card"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expedition_last_report_card").assertIsDisplayed()

        // No redundant Close / X button inside popup
        composeRule.onNodeWithText("Đóng").assertDoesNotExist()
        composeRule.onNodeWithText("X").assertDoesNotExist()

        // All 7 areas exist in LazyColumn and area 1 auto button works
        composeRule.onNodeWithTag("expedition_areas_list")
            .performScrollToNode(hasTestTag("expedition_area_exp_thanh_khe"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expedition_btn_auto_exp_thanh_khe").performClick()
        composeRule.waitForIdle()
        assertEquals("exp_thanh_khe" to true, startedArea)

        GameCatalog.expeditionAreas.forEach { area ->
            composeRule.onNodeWithTag("expedition_areas_list")
                .performScrollToNode(hasTestTag("expedition_area_${area.id}"))
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("expedition_area_${area.id}").assertIsDisplayed()
        }

        // Tapping outside scrim (top-left corner outside dialog card) dismisses popup
        composeRule.onNodeWithTag("expedition_dialog_scrim")
            .performTouchInput { click(androidx.compose.ui.geometry.Offset(4f, 4f)) }
        composeRule.waitForIdle()
        assertTrue(dismissed)
    }
}
