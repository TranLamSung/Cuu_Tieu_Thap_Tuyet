package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BottomTab
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.MajorRealm
import com.example.model.SubRealm
import com.example.model.TownBuilding
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.BreakthroughDialog
import com.example.ui.components.DebugTestDialog
import com.example.ui.components.FixedGameHeader
import com.example.ui.components.JadeBottomNavBar
import com.example.ui.components.MartialChronicleDialog
import com.example.ui.components.MilestoneSealOverlay
import com.example.ui.components.RenameCharacterDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.ricePaperGrain
import com.example.ui.components.wuxiaInkWashBackdrop
import com.example.ui.screens.ExpeditionDialog
import com.example.ui.screens.FarmScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MartialArtsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TownScreen
import com.example.ui.theme.CuuTieuTheme
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.viewmodel.GameViewModel
import kotlin.math.floor

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemBarStyle(isDark = false)
        setContent {
            val state by gameViewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(state.isDarkMode) {
                applySystemBarStyle(isDark = state.isDarkMode)
            }
            CuuTieuTheme(darkTheme = state.isDarkMode) {
                CuuTieuAppRoot(viewModel = gameViewModel)
            }
        }
    }

    private fun applySystemBarStyle(isDark: Boolean) {
        val style = if (isDark) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    override fun onStart() {
        super.onStart()
        gameViewModel.catchUpOnResume()
    }

    override fun onStop() {
        super.onStop()
        gameViewModel.onAppBackgrounded()
    }
}

@Composable
fun CuuTieuAppRoot(viewModel: GameViewModel) {
    val jade = JadeTheme.colors
    val state by viewModel.state.collectAsStateWithLifecycle()
    val stats by viewModel.computedStats.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeBuilding by viewModel.activeTownBuilding.collectAsStateWithLifecycle()
    val showBreakthrough by viewModel.showBreakthroughDialog.collectAsStateWithLifecycle()
    val showRename by viewModel.showRenameDialog.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsDialog.collectAsStateWithLifecycle()
    val showChronicle by viewModel.showChronicleDialog.collectAsStateWithLifecycle()
    val showDebug by viewModel.showDebugDialog.collectAsStateWithLifecycle()
    val showExpedition by viewModel.showExpeditionDialog.collectAsStateWithLifecycle()
    val lastExpeditionReport by viewModel.lastExpeditionReport.collectAsStateWithLifecycle()
    val updateUiState by viewModel.updateUiState.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()
    val floatingGains by viewModel.floatingGains.collectAsStateWithLifecycle()
    val milestoneCelebration by viewModel.milestoneCelebration.collectAsStateWithLifecycle()

    // Pressing back from secondary bottom tabs returns cleanly to center tab [Tiểu Viện]
    BackHandler(enabled = selectedTab != BottomTab.HOME && activeBuilding == null) {
        viewModel.selectTab(BottomTab.HOME)
    }

    val readyHarvestCount = state.plots.count { plot ->
        plot.unlocked && (!state.isFarmUnifiedSpiritEye || plot.index == 0) && run {
            val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
            seed != null && plot.elapsedSeconds >= seed.growSeconds
        }
    }
    val preview = GameFormulas.breakthroughPreview(state)
    val thapTuyetPreview = if (state.majorRealm != MajorRealm.PHAM_TRAN && state.subRealm == SubRealm.TRONG_9) {
        GameFormulas.thapTuyetBreakthroughPreview(state)
    } else null
    val hasPendingIncome = floor(state.pendingBusinessCopper) >= 1.0

    // Responsive 9:16 mobile-first framing: full edge-to-edge on phones, centered vertical frame on wide screens
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(jade.headerSurface, jade.abyss)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val isWideScreen = maxWidth > 520.dp

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .then(
                    if (isWideScreen) {
                        Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .border(1.dp, jade.borderBright.copy(alpha = 0.25f), JadeCardShape)
                    } else {
                        Modifier.fillMaxWidth()
                    }
                )
                .background(MaterialTheme.colorScheme.background)
                .ricePaperGrain(isDark = jade.isDark)
                .wuxiaInkWashBackdrop(isDark = jade.isDark)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Fixed Sticky Header across all 5 tabs
                FixedGameHeader(
                    state = state,
                    stats = stats,
                    selectedTab = selectedTab,
                    activeBuilding = activeBuilding,
                    onEditNameClick = { viewModel.openRenameDialog(true) },
                    onSettingsClick = { viewModel.openSettingsDialog(true) }
                )

                // Active Tab Scrollable Middle Viewport
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_transition"
                    ) { tab ->
                        when (tab) {
                            BottomTab.MARTIAL -> MartialArtsScreen(
                                state = state,
                                stats = stats,
                                onMountPedestalManual = viewModel::mountManualOnPedestal,
                                onUnmountPedestalManual = viewModel::unmountManualFromPedestal,
                                onDepositPedestalFund = viewModel::depositPedestalFund,
                                onWithdrawPedestalFund = viewModel::withdrawPedestalFund,
                                onUpgradePedestal = viewModel::upgradePedestal,
                                onAwakenCoreMartial = viewModel::joinMartialHall,
                                onUpgradeCoreMartial = viewModel::upgradeCoreMartialArt,
                                onGoToManualShop = {
                                    viewModel.selectTab(BottomTab.TOWN)
                                    viewModel.openTownBuilding(TownBuilding.MANUAL_SHOP)
                                }
                            )

                            BottomTab.STATS -> StatsScreen(
                                state = state,
                                stats = stats,
                                onEquipOrUnequip = viewModel::equipOrUnequipItem,
                                onEnhanceEquipment = viewModel::enhanceEquipment,
                                onFuseEquipment = viewModel::fuseEquipment,
                                onUseBoNguyenTaiTao = viewModel::useBoNguyenTaiTao,
                                onGoToEquipmentShop = {
                                    viewModel.selectTab(BottomTab.TOWN)
                                    viewModel.openTownBuilding(TownBuilding.EQUIPMENT_SHOP)
                                },
                                onOpenExpedition = { viewModel.openExpeditionDialog(true) },
                                onDismantleEquipment = viewModel::dismantleEquipment,
                                onSellEquipment = viewModel::sellEquipment
                            )

                            BottomTab.HOME -> HomeScreen(
                                state = state,
                                stats = stats,
                                floatingGains = floatingGains,
                                onToggleBedRest = viewModel::toggleBedRest,
                                onToggleMeditationMat = viewModel::toggleMeditationMat,
                                onCookRecipe = viewModel::cookRecipe,
                                onGoToMarket = viewModel::jumpToMarket,
                                onBreakthroughClick = { viewModel.openBreakthroughDialog(true) },
                                onUpgradeEstate = viewModel::upgradeEstate,
                                onToggleAutoSustain = viewModel::setAutoSustainEnabled,
                                onUseConsumable = viewModel::useConsumable,
                                onUseConsumableBatch = viewModel::useConsumableBatch,
                                onUseFood = viewModel::useFood
                            )

                            BottomTab.FARM -> FarmScreen(
                                state = state,
                                onUnlockPlot = viewModel::unlockPlot,
                                onUpgradeSoil = viewModel::upgradeSoil,
                                onPlantSeed = viewModel::plantSeed,
                                onQuickPlantAll = viewModel::quickPlantAll,
                                onHarvestPlot = viewModel::harvestPlot,
                                onHarvestAll = viewModel::harvestAllReady,
                                onWaterPlot = viewModel::waterPlot,
                                onWaterAllPlots = viewModel::waterAllPlots,
                                onFertilizePlot = viewModel::fertilizePlot,
                                onUnifyNinePlots = viewModel::unifyNinePlots,
                                onConsumeHerb = viewModel::consumeHerbCrop,
                                onUseConsumable = viewModel::useConsumable,
                                onUseFood = viewModel::useFood,
                                onGoToMarket = viewModel::jumpToMarket
                            )

                            BottomTab.TOWN -> TownScreen(
                                state = state,
                                stats = stats,
                                activeBuilding = activeBuilding,
                                onOpenBuilding = viewModel::openTownBuilding,
                                onGoToHome = { viewModel.selectTab(BottomTab.HOME) },
                                onJoinMartialHall = viewModel::joinMartialHall,
                                onPracticeMartialHall = viewModel::practiceMartialHall,
                                onPayMonthlyTuition = viewModel::payMonthlyTuition,
                                onBuyKhaiMachItem = viewModel::buyKhaiMachItem,
                                onCompleteKhaiMach = viewModel::completeKhaiMach,
                                onBuyMartialArt = viewModel::buyMartialArt,
                                onBuyConsumable = viewModel::buyConsumable,
                                onBuyEquipment = viewModel::buyEquipment,
                                onBuyEquipmentMaterial = viewModel::buyEquipmentMaterial,
                                onBuyFood = viewModel::buyFood,
                                onBuyOrUpgradeBusiness = viewModel::buyOrUpgradeBusiness,
                                onCollectBusinessIncome = viewModel::collectBusinessIncome,
                                onBuySeed = viewModel::buySeed,
                                onSellSeed = viewModel::sellSeed,
                                onSellAllSeeds = viewModel::sellAllSeeds,
                                onSellCrop = viewModel::sellCrop,
                                onSellAllCrops = viewModel::sellAllCrops,
                                onBuyCookingIngredient = viewModel::buyCookingIngredient,
                                onBuyFertilizer = viewModel::buyFertilizer,
                                onStartJob = viewModel::startVillageJob,
                                onToggleAutoJob = viewModel::toggleAutoVillageJob,
                                onEvolveProfession = viewModel::evolveVillageProfession,
                                onToggleAutoExam = viewModel::setAutoRepeatExam,
                                onToggleAutoJobRepeat = viewModel::setAutoRepeatJob,
                                onOpenExpedition = { viewModel.openExpeditionDialog(true) },
                                onSellEquipment = viewModel::sellEquipment,
                                onSellEquipmentMaterial = viewModel::sellEquipmentMaterial,
                                onSellAllEquipmentMaterials = viewModel::sellAllEquipmentMaterials,
                                onSellConsumable = viewModel::sellConsumable,
                                onSellFood = viewModel::sellFood,
                                onSellCookingIngredient = viewModel::sellCookingIngredient,
                                onSellAllCookingIngredients = viewModel::sellAllCookingIngredients,
                                onSellAllFertilizers = viewModel::sellAllFertilizers
                            )
                        }
                    }
                }

                // Fixed 5-Tab Bottom Navigation Bar
                JadeBottomNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = viewModel::selectTab,
                    readyHarvestCount = readyHarvestCount,
                    canBreakthrough = (!state.isPeakPartOne && preview.canBreakthrough) || (thapTuyetPreview?.canBreakthrough == true),
                    hasPendingIncome = hasPendingIncome
                )
            }

            // Floating Vietnamese Toast Banner — top overlay above header, never pushes content
            androidx.compose.animation.AnimatedVisibility(
                visible = toast != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .zIndex(20f)
            ) {
                toast?.let { evt ->
                    val accent = if (evt.isPositive) jade.accentText else jade.statusGold
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                        shape = JadeCardShape,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.70f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.dismissToast() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (evt.isPositive) Icons.Filled.CheckCircle else Icons.Filled.Info,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = evt.message,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        milestoneCelebration?.let { ev ->
            MilestoneSealOverlay(
                badge = ev.badge,
                title = ev.title,
                subtitle = ev.subtitle,
                isUltimate = ev.isUltimate,
                onDismiss = viewModel::dismissMilestoneCelebration,
                modifier = Modifier.zIndex(30f)
            )
        }
    }

    if (showSettings) {
        SettingsDialog(
            isDarkMode = state.isDarkMode,
            autoSustainEnabled = state.autoSustainEnabled,
            updateState = updateUiState,
            onSetDarkMode = viewModel::setDarkMode,
            onSetAutoSustain = viewModel::setAutoSustainEnabled,
            onOpenChronicle = { viewModel.openChronicleDialog(true) },
            onCheckUpdateClick = viewModel::checkForAppUpdate,
            onOpenDebugPanel = { viewModel.openDebugDialog(true) },
            onDismiss = { viewModel.openSettingsDialog(false) }
        )
    }

    if (showDebug) {
        DebugTestDialog(
            state = state,
            onAddCurrency = viewModel::debugAddCurrency,
            onSetCurrencyZero = viewModel::debugSetCurrencyZero,
            onSetCurrency = viewModel::debugSetCurrency,
            onSetContribution = viewModel::debugSetContribution,
            onAddReputation = viewModel::debugAddReputation,
            onSetReputation = viewModel::debugSetReputation,
            onRestoreFullVitals = viewModel::debugRestoreFullVitals,
            onMakeStarving = viewModel::debugMakeStarving,
            onSetSatiety = viewModel::debugSetSatiety,
            onSetHpAndStaminaPercent = viewModel::debugSetHpAndStaminaPercent,
            onAdvanceTime = viewModel::debugAdvanceTime,
            onSetStage1BaseStatsTen = viewModel::debugSetStage1BaseStatsTen,
            onMaxBaseStatsToCurrentCap = viewModel::debugMaxBaseStatsToCurrentCap,
            onSetAllBaseStats = viewModel::debugSetAllBaseStats,
            onSetSingleBaseStat = viewModel::debugSetSingleBaseStat,
            onUnlockKhaiMach = viewModel::debugUnlockKhaiMach,
            onSetPhamTranQiBlood = viewModel::debugSetPhamTranQiBlood,
            onFillCurrentCultivation = viewModel::debugFillCurrentCultivation,
            onSetRealm = viewModel::debugSetRealm,
            onGrantAllItemsPlus10 = viewModel::debugGrantAllItemsPlus10,
            onMasterHungMartialArts = viewModel::debugMasterHungMartialArts,
            onMaxNinePlotsSoilTen = viewModel::debugMaxNinePlotsSoilTen,
            onUnlockUnifiedSpiritEye = viewModel::debugUnlockUnifiedSpiritEye,
            onResetAllData = viewModel::debugResetAllGameData,
            onDismiss = { viewModel.openDebugDialog(false) }
        )
    }

    if (updateUiState.showUpdateDialog) {
        AppUpdateDialog(
            updateState = updateUiState,
            onDownloadAndInstall = viewModel::downloadAndInstallUpdate,
            onBuildManageUnknownSourcesIntent = viewModel::buildManageUnknownSourcesIntent,
            onRetryInstall = viewModel::retryInstallDownloadedApk,
            onDismiss = viewModel::dismissUpdateDialog
        )
    }

    if (showChronicle) {
        MartialChronicleDialog(
            currentRealm = state.majorRealm,
            onDismiss = { viewModel.openChronicleDialog(false) }
        )
    }

    if (showBreakthrough) {
        BreakthroughDialog(
            preview = preview,
            hasJoinedSect = state.isQiBloodUnlocked,
            onGoToMartialHall = viewModel::jumpToMartialHall,
            onDismiss = { viewModel.openBreakthroughDialog(false) },
            onConfirm = { viewModel.confirmBreakthrough(targetThapTuyet = false) },
            thapTuyetPreview = thapTuyetPreview,
            onConfirmThapTuyet = { viewModel.confirmBreakthrough(targetThapTuyet = true) }
        )
    }

    if (showRename) {
        RenameCharacterDialog(
            currentName = state.characterName,
            onDismiss = { viewModel.openRenameDialog(false) },
            onConfirm = viewModel::updateCharacterName
        )
    }

    if (showExpedition) {
        ExpeditionDialog(
            state = state,
            stats = stats,
            lastReport = lastExpeditionReport,
            onStartExpedition = viewModel::startExpedition,
            onStopExpedition = viewModel::stopExpedition,
            onToggleAutoExpedition = viewModel::setAutoExpedition,
            onDismiss = { viewModel.openExpeditionDialog(false) }
        )
    }
}
