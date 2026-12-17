package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.model.BottomTab
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.ItemRarity
import com.example.model.MajorRealm
import com.example.model.RootStatType
import com.example.ui.components.DebugTestDialog
import com.example.ui.components.FixedGameHeader
import com.example.ui.components.MartialChronicleDialog
import com.example.ui.components.MilestoneSealOverlay
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MartialArtsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.CuuTieuTheme
import com.example.ui.theme.RarityBatPham
import com.example.ui.theme.RarityCuuPham
import com.example.ui.theme.RarityLucPham
import com.example.ui.theme.RarityNguPham
import com.example.ui.theme.RarityThapTuyet
import com.example.ui.theme.RarityThapTuyetGold
import com.example.ui.theme.RarityThatPham
import com.example.update.AppUpdateUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class UiUpgradeRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rarityPalette_splitsTiers5To10AndDefinesHuyetKim() {
        assertEquals(Color(0xFFD69E2E), RarityNguPham)
        assertEquals(Color(0xFFDD6B20), RarityLucPham)
        assertEquals(Color(0xFFC05621), RarityThatPham)
        assertEquals(Color(0xFFB83B2A), RarityBatPham)
        assertEquals(Color(0xFF822727), RarityCuuPham)
        assertEquals(Color(0xFFC53030), RarityThapTuyet)
        assertEquals(Color(0xFFF6E05E), RarityThapTuyetGold)

        assertNotEquals(RarityNguPham, RarityLucPham)
        assertNotEquals(RarityLucPham, RarityThatPham)
        assertNotEquals(RarityThatPham, RarityBatPham)
        assertNotEquals(RarityBatPham, RarityCuuPham)
        assertNotEquals(RarityCuuPham, RarityThapTuyet)
        assertTrue(ItemRarity.THAP_TUYET.isUltimate)
    }

    @Test
    fun fixedGameHeader_rendersCompactTwoTierElements() {
        val state = GameState.newGame().copy(
            characterName = "Thanh Vân Tử",
            totalCopper = 1_050_200L
        )
        val stats = GameFormulas.computeStats(state)

        composeRule.setContent {
            CuuTieuTheme {
                FixedGameHeader(
                    state = state,
                    stats = stats,
                    selectedTab = BottomTab.HOME,
                    activeBuilding = null,
                    onEditNameClick = {},
                    onSettingsClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("character_name_button").assertIsDisplayed()
        composeRule.onNodeWithTag("header_realm_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("header_calendar_row").assertIsDisplayed()
        composeRule.onNodeWithTag("header_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("header_currency_row").assertIsDisplayed()
        composeRule.onNodeWithTag("header_passive_income_sec").assertIsDisplayed()
        composeRule.onNodeWithTag("header_hp_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("header_stamina_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("header_satiety_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("header_resource_bar").assertIsDisplayed()
    }

    @Test
    fun autoPedestalCard_goldDepositRequiresTwoTapConfirmation() {
        val state = GameState.newGame().copy(totalCopper = 2_000_000L)
        val stats = GameFormulas.computeStats(state)
        val deposits = mutableListOf<Long>()

        composeRule.setContent {
            CuuTieuTheme {
                Box(modifier = Modifier.size(390.dp, 620.dp)) {
                    MartialArtsScreen(
                        state = state,
                        stats = stats,
                        onMountPedestalManual = { _, _ -> },
                        onUnmountPedestalManual = {},
                        onDepositPedestalFund = { deposits += it },
                        onWithdrawPedestalFund = {},
                        onUpgradePedestal = {},
                        onAwakenCoreMartial = {},
                        onUpgradeCoreMartial = {},
                        onGoToManualShop = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("pedestal_currency_selector").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("deposit_pedestal_amount").assertIsDisplayed().performClick()

        // First tap only arms confirmation — Gold must not be spent yet
        assertTrue(deposits.isEmpty())
        composeRule.onNodeWithText("Xác nhận").assertIsDisplayed()

        // Second tap confirms and deposits 1 Gold (1,000,000 copper)
        composeRule.onNodeWithTag("deposit_pedestal_amount").performClick()
        assertEquals(listOf(1_000_000L), deposits)
    }

    @Test
    fun statsScreen_showsDiscoverabilityInfoIconsAndOpensSourceDialogs() {
        val state = GameState.newGame()
        val stats = GameFormulas.computeStats(state)

        composeRule.setContent {
            CuuTieuTheme {
                Box(modifier = Modifier.size(390.dp, 620.dp)) {
                    StatsScreen(
                        state = state,
                        stats = stats,
                        onEquipOrUnequip = {},
                        onEnhanceEquipment = {},
                        onFuseEquipment = {},
                        onUseBoNguyenTaiTao = { _, _ -> },
                        onGoToEquipmentShop = {},
                        onOpenExpedition = {}
                    )
                }
            }
        }

        RootStatType.entries.forEach { statType ->
            composeRule.onNodeWithTag(
                "stat_info_icon_${statType.name.lowercase()}",
                useUnmergedTree = true
            ).assertExists()
        }
        composeRule.onNodeWithTag("consumables_bag_button").assertDoesNotExist()
        composeRule.onNodeWithTag("stat_row_luc_dao").performClick()
        composeRule.onNodeWithTag("stat_source_dialog").assertIsDisplayed()
    }

    @Test
    fun homeScreen_showsBagButtonAndOpensConsumablesDialog() {
        val state = GameState.newGame()
        val stats = GameFormulas.computeStats(state)

        composeRule.setContent {
            CuuTieuTheme {
                Box(modifier = Modifier.size(390.dp, 620.dp)) {
                    HomeScreen(
                        state = state,
                        stats = stats,
                        floatingGains = emptyList(),
                        onToggleBedRest = {},
                        onToggleMeditationMat = {},
                        onCookRecipe = {},
                        onGoToMarket = {},
                        onBreakthroughClick = {},
                        onUpgradeEstate = {},
                        onToggleAutoSustain = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("consumables_bag_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("consumables_bag_dialog").assertIsDisplayed()
    }

    @Test
    fun milestoneSealOverlay_displaysAndDismissesOnTap() {
        var dismissed = false

        composeRule.setContent {
            CuuTieuTheme {
                MilestoneSealOverlay(
                    badge = "ĐỘT PHÁ THẬP TUYỆT",
                    title = "Hậu Thiên Thập Trọng",
                    subtitle = "Vượt giới hạn cửu cực, thành tựu Thập Tuyệt!",
                    isUltimate = true,
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithTag("milestone_seal_overlay").assertIsDisplayed()
        composeRule.onNodeWithText("ĐỘT PHÁ THẬP TUYỆT").assertIsDisplayed()
        composeRule.onNodeWithText("Hậu Thiên Thập Trọng").assertIsDisplayed()
        composeRule.onNodeWithText("THẬP TUYỆT").assertIsDisplayed()

        composeRule.onNodeWithTag("milestone_seal_overlay").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun settingsDialog_rendersCleanlyWithUnifiedShape() {
        composeRule.setContent {
            CuuTieuTheme {
                SettingsDialog(
                    isDarkMode = false,
                    autoSustainEnabled = true,
                    updateState = AppUpdateUiState(installedStampDisplay = "test"),
                    onSetDarkMode = {},
                    onSetAutoSustain = {},
                    onOpenChronicle = {},
                    onCheckUpdateClick = {},
                    onOpenDebugPanel = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("settings_dialog").assertIsDisplayed()
    }

    @Test
    fun chronicleDialog_rendersCleanlyWithUnifiedShape() {
        composeRule.setContent {
            CuuTieuTheme {
                MartialChronicleDialog(
                    currentRealm = MajorRealm.PHAM_TRAN,
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("chronicle_dialog").assertIsDisplayed()
    }

    @Test
    fun debugTestDialog_rendersCleanlyWithUnifiedShape() {
        val state = GameState.newGame()
        composeRule.setContent {
            CuuTieuTheme {
                DebugTestDialog(
                    state = state,
                    onAddCurrency = {},
                    onSetCurrencyZero = {},
                    onSetCurrency = {},
                    onSetContribution = {},
                    onAddReputation = {},
                    onSetReputation = {},
                    onRestoreFullVitals = {},
                    onMakeStarving = {},
                    onSetSatiety = {},
                    onSetHpAndStaminaPercent = {},
                    onAdvanceTime = { _, _ -> },
                    onSetStage1BaseStatsTen = {},
                    onMaxBaseStatsToCurrentCap = {},
                    onSetAllBaseStats = {},
                    onSetSingleBaseStat = { _, _ -> },
                    onUnlockKhaiMach = {},
                    onSetPhamTranQiBlood = {},
                    onFillCurrentCultivation = {},
                    onSetRealm = { _, _ -> },
                    onGrantAllItemsPlus10 = {},
                    onMasterHungMartialArts = {},
                    onMaxNinePlotsSoilTen = {},
                    onUnlockUnifiedSpiritEye = {},
                    onResetAllData = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("debug_test_dialog").assertIsDisplayed()
    }
}
