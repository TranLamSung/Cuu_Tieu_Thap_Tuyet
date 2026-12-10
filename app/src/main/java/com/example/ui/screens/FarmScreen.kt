package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.model.FarmPlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Tab 4 [Linh Điền] — Cổ phong vuông vức (0.dp / RectangleShape), vừa khít 100% khung hình chính (không cuộn dọc):
 * - Lưới 9 ô vuông Mẫu Đất (3×3) + Ô 10 Linh Nhãn Trung Tâm với chỉ báo Tưới Nước / Bón Phân.
 * - 3 nút cố định ngang hàng: [Tưới Nước] & [Gieo Hạt] & [Thu Hoạch].
 * - 1 thẻ tổng [Kho Linh Dược & Hành Trang] mở Popup 6 tab đầy đủ vật phẩm & nút Sử Dụng.
 */
@Composable
fun FarmScreen(
    state: GameState,
    onUnlockPlot: (Int) -> Unit,
    onUpgradeSoil: (Int) -> Unit,
    onPlantSeed: (Int, String) -> Unit,
    onQuickPlantAll: () -> Unit,
    onHarvestPlot: (Int) -> Unit,
    onHarvestAll: () -> Unit,
    onWaterPlot: (Int) -> Unit,
    onWaterAllPlots: () -> Unit,
    onFertilizePlot: (Int, String) -> Unit,
    onUnifyNinePlots: () -> Unit,
    onConsumeHerb: (String) -> Unit,
    onUseConsumable: (String) -> Unit,
    onUseFood: (String) -> Unit,
    onGoToMarket: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var showWarehouseDialog by remember { mutableStateOf(false) }
    var activePlotIndex by remember { mutableStateOf<Int?>(null) }

    val activePlots = remember(state.plots, state.isFarmUnifiedSpiritEye) {
        if (state.isFarmUnifiedSpiritEye) {
            listOfNotNull(state.plots.firstOrNull())
        } else {
            state.plots.take(GameCatalog.TOTAL_FARM_PLOTS)
        }
    }
    val readyCount = remember(activePlots) {
        activePlots.count { plot ->
            val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
            plot.unlocked && seed != null && plot.elapsedSeconds >= seed.growSeconds
        }
    }
    val emptyUnlockedPlots = remember(activePlots) {
        activePlots.filter { it.unlocked && it.plantedSeedId == null }
    }
    val canQuickPlant = remember(emptyUnlockedPlots, state.seeds, state.isFarmUnifiedSpiritEye) {
        emptyUnlockedPlots.any { plot ->
            GameCatalog.seeds.any { seed ->
                plot.soilLevel >= seed.requiredSoilLevel &&
                    (!seed.isImmortalHerb || state.isFarmUnifiedSpiritEye) &&
                    (state.seeds[seed.id] ?: 0) > 0
            }
        }
    }
    val needWaterCount = remember(activePlots) {
        activePlots.count { it.unlocked && it.waterRemainingSec < GameCatalog.WATER_DURATION_SEC * 0.5 }
    }
    val canWaterAny = needWaterCount > 0 && state.stamina >= GameCatalog.WATER_STAMINA_COST && !state.isDeceased
    val canUnify = remember(state.plots, state.majorRealm, state.subRealm, state.isFarmUnifiedSpiritEye) {
        GameFormulas.canUnifyNinePlots(state)
    }
    val soil10Count = remember(state.plots) {
        state.plots.take(GameCatalog.TOTAL_FARM_PLOTS).count { it.unlocked && it.soilLevel >= GameCatalog.MAX_SOIL_LEVEL }
    }
    val totalSeeds = remember(state.seeds) { state.seeds.values.sum() }
    val totalCrops = remember(state.crops) { state.crops.values.sum() }
    val totalConsumables = remember(state.consumables) { state.consumables.values.sum() }
    val totalFoodsAndIngs = remember(state.foods, state.rawIngredients) {
        state.foods.values.sum() + state.rawIngredients.values.sum()
    }
    val totalWarehouseItems = totalSeeds + totalCrops + totalConsumables + totalFoodsAndIngs + state.ownedMartialArts.size

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 500.dp
        val availW = if (maxWidth != Dp.Infinity) maxWidth else 360.dp
        val isUltraTight = availH < 450.dp
        val isTight = availH < 520.dp

        val outerHorizPad = 12.dp
        val outerVertPad = if (isUltraTight) 2.dp else if (isTight) 4.dp else 6.dp
        val sectionGap = if (isUltraTight) 4.dp else if (isTight) 6.dp else 7.dp
        val headerHeight = if (isUltraTight) 17.dp else 19.dp
        val unifyBarHeight = if (isUltraTight) 40.dp else 44.dp
        val actionBtnHeight = if (isUltraTight) 36.dp else if (isTight) 40.dp else 44.dp
        val warehouseBarHeight = if (isUltraTight) 42.dp else 46.dp
        val gridGap = if (isUltraTight) 4.dp else 6.dp

        val regularPlots = state.plots.take(GameCatalog.TOTAL_FARM_PLOTS)
        val unifiedPlot = state.plots.firstOrNull()

        val chromeHeight = (outerVertPad * 2) + (sectionGap * 4) + headerHeight +
            (if (!state.isFarmUnifiedSpiritEye) unifyBarHeight + sectionGap else 0.dp) +
            actionBtnHeight + warehouseBarHeight
        val maxGridH = (availH - chromeHeight).coerceAtLeast(144.dp)
        val maxGridW = (availW - outerHorizPad * 2).coerceAtLeast(144.dp)
        val gridSide = min(maxGridW, maxGridH)
        val cellSize = ((gridSide - gridGap * 2) / 3f).coerceAtLeast(44.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = outerHorizPad, vertical = outerVertPad),
            verticalArrangement = Arrangement.spacedBy(sectionGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Header Bar gọn đồng bộ Tab Căn Cốt
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(if (isTight) 12.dp else 14.dp)
                            .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (state.isFarmUnifiedSpiritEye) "Linh Điền • Đại Linh Nhãn" else "Linh Điền (9 Ô)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isTight) 13.sp else 14.sp,
                            lineHeight = 16.sp
                        ),
                        color = if (state.isFarmUnifiedSpiritEye) jade.coinGold else MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                }
            }

            if (state.isFarmUnifiedSpiritEye && unifiedPlot != null) {
                // 2A. Đại Linh Nhãn Duy Nhất (sau nghi thức Cửu Điền Quy Nhất)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("unified_spirit_eye_card")
                ) {
                    UnifiedSpiritEyePlotCard(
                        plot = unifiedPlot,
                        compact = isUltraTight,
                        onClick = {
                            val planted = unifiedPlot.plantedSeedId?.let { GameCatalog.seedById(it) }
                            val isReady = unifiedPlot.unlocked && planted != null && unifiedPlot.elapsedSeconds >= planted.growSeconds
                            if (isReady) {
                                onHarvestPlot(unifiedPlot.index)
                            } else {
                                activePlotIndex = unifiedPlot.index
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("farm_plot_0")
                    )
                }
            } else {
                // 2B. Lưới 9 Ô Vuông Mẫu Đất (3×3)
                Column(
                    modifier = Modifier
                        .width(gridSide)
                        .height(gridSide)
                        .testTag("farm_grid_3x3"),
                    verticalArrangement = Arrangement.spacedBy(gridGap)
                ) {
                    regularPlots.chunked(3).forEach { rowPlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gridGap)
                        ) {
                            rowPlots.forEach { plot ->
                                FarmGridCell(
                                    plot = plot,
                                    compact = cellSize < 88.dp,
                                    onClick = {
                                        val planted = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
                                        val isReady = plot.unlocked && planted != null && plot.elapsedSeconds >= planted.growSeconds
                                        if (isReady) {
                                            onHarvestPlot(plot.index)
                                        } else {
                                            activePlotIndex = plot.index
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(cellSize)
                                )
                            }
                            repeat(3 - rowPlots.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Nghi thức Cửu Điền Quy Nhất (9 ô đất Cấp 10 + Tiên Thiên Thập Trọng Đỉnh Phong)
                UnifyNinePlotsBar(
                    soil10Count = soil10Count,
                    canUnify = canUnify,
                    height = unifyBarHeight,
                    compact = isUltraTight,
                    onClick = onUnifyNinePlots,
                    modifier = Modifier.testTag("unify_nine_plots_button")
                )
            }

            // 3. Cố định 3 Button vuông vức ngang hàng: [Tưới Nước] & [Gieo Hạt] & [Thu Hoạch]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onWaterAllPlots,
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canWaterAny) Color(0xFF0284C7) else jade.progressTrack,
                        contentColor = if (canWaterAny) Color.White else jade.inkMuted
                    ),
                    border = BorderStroke(
                        width = if (canWaterAny) 1.dp else 0.85.dp,
                        color = if (canWaterAny) Color(0xFF38BDF8) else jade.borderSubtle
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(actionBtnHeight)
                        .testTag("water_all_plots_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (needWaterCount > 0) "Tưới ($needWaterCount)" else "Đủ Ẩm",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isUltraTight) 10.sp else 11.sp,
                            lineHeight = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onQuickPlantAll,
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canQuickPlant) jade.glowStart else jade.progressTrack,
                        contentColor = if (canQuickPlant) jade.onGlowText else jade.inkMuted
                    ),
                    border = BorderStroke(
                        width = if (canQuickPlant) 1.dp else 0.85.dp,
                        color = if (canQuickPlant) jade.glowEnd else jade.borderSubtle
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(actionBtnHeight)
                        .testTag("quick_plant_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Gieo Nhanh",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isUltraTight) 10.sp else 11.sp,
                            lineHeight = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onHarvestAll,
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (readyCount > 0) jade.coinGold else jade.progressTrack,
                        contentColor = if (readyCount > 0) Color(0xFF1E1B18) else jade.inkMuted
                    ),
                    border = BorderStroke(
                        width = if (readyCount > 0) 1.dp else 0.85.dp,
                        color = if (readyCount > 0) jade.coinGold else jade.borderSubtle
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1.05f)
                        .height(actionBtnHeight)
                        .testTag("harvest_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (readyCount > 0) "Thu ($readyCount)" else "Thu Hoạch",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isUltraTight) 10.sp else 11.sp,
                            lineHeight = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 4. Thẻ Kho Linh Dược & Hành Trang gọn gàng bên dưới
            FarmWarehouseSummaryCard(
                totalCrops = totalCrops,
                totalSeeds = totalSeeds,
                totalItems = totalWarehouseItems,
                height = warehouseBarHeight,
                compact = isUltraTight,
                onClick = { showWarehouseDialog = true },
                modifier = Modifier.testTag("farm_warehouse_button")
            )
        }
    }

    // Popup Chi Tiết Ô Đất (tự đóng khi chạm vùng tối bên ngoài)
    activePlotIndex?.let { idx ->
        val livePlot = state.plots.getOrNull(idx)
        if (livePlot != null) {
            PlotDetailDialog(
                plot = livePlot,
                state = state,
                onUnlock = { onUnlockPlot(livePlot.index) },
                onUpgradeSoil = { onUpgradeSoil(livePlot.index) },
                onWater = { onWaterPlot(livePlot.index) },
                onFertilize = { fertId -> onFertilizePlot(livePlot.index, fertId) },
                onPlantSeed = { seedId ->
                    onPlantSeed(livePlot.index, seedId)
                    activePlotIndex = null
                },
                onHarvest = {
                    onHarvestPlot(livePlot.index)
                    activePlotIndex = null
                },
                onGoToMarket = {
                    activePlotIndex = null
                    onGoToMarket()
                },
                onDismiss = { activePlotIndex = null }
            )
        }
    }

    // Popup Kho Hành Trang Đa Tab
    if (showWarehouseDialog) {
        FarmWarehouseDialog(
            state = state,
            onConsumeHerb = onConsumeHerb,
            onUseConsumable = onUseConsumable,
            onUseFood = onUseFood,
            onGoToMarket = {
                showWarehouseDialog = false
                onGoToMarket()
            },
            onDismiss = { showWarehouseDialog = false }
        )
    }
}

@Composable
private fun FarmGridCell(
    plot: FarmPlot,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val planted = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
    val isReady = plot.unlocked && planted != null && plot.elapsedSeconds >= planted.growSeconds
    val isGrowing = plot.unlocked && planted != null && !isReady
    val tier = soilTierVisual(plot.soilLevel, plot.unlocked)

    // Nền tương phản rõ với 4 tầng viền đất (Xanh nhạt / Xanh đậm / Vàng kim / Tử kim)
    val cellBg = when {
        !plot.unlocked -> if (jade.isDark) Color(0xFF1A222D) else Color(0xFFE2E6EC)
        isReady -> if (jade.isDark) Color(0xFF065F46) else Color(0xFF166534)
        isGrowing -> if (jade.isDark) Color(0xFF163228) else Color(0xFFF3FBF6)
        else -> if (jade.isDark) Color(0xFF11261E) else Color(0xFFE7F6EC)
    }

    val titleColor = when {
        !plot.unlocked -> jade.inkMuted
        isReady -> Color(0xFFF8FAFC)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subColor = when {
        !plot.unlocked -> jade.coinGold
        isReady -> Color(0xFFD1FAE5)
        isGrowing -> if (jade.isDark) Color(0xFFA7F3D0) else Color(0xFF047857)
        else -> if (jade.isDark) Color(0xFF86EFAC) else Color(0xFF166534)
    }

    val borderModifier = when {
        tier.isPurpleGold -> Modifier
            .border(tier.borderWidth, purpleGoldBorderBrush(), RectangleShape)
            .padding(1.5.dp)
            .border(0.75.dp, Color(0xFFFDE047).copy(alpha = 0.72f), RectangleShape)
        tier.isGold -> Modifier.ancientDoubleFrame(
            outerColor = tier.outerColor,
            innerColor = tier.cornerAccent.copy(alpha = 0.45f),
            cornerAccentColor = tier.cornerAccent,
            outerWidth = tier.borderWidth,
            inset = 2.8.dp,
            cornerLength = if (plot.soilLevel >= 9) 7.dp else 5.5.dp
        )
        else -> Modifier.border(tier.borderWidth, tier.outerColor, RectangleShape)
    }

    val cellDescription = when {
        !plot.unlocked -> "Mẫu đất ${plot.index + 1} đang khóa"
        isReady && planted != null -> "Mẫu đất ${plot.index + 1} cấp ${plot.soilLevel}, ${planted.cropName} đã chín, chạm để thu hoạch"
        isGrowing && planted != null -> "Mẫu đất ${plot.index + 1} cấp ${plot.soilLevel}, đang trồng ${planted.cropName}"
        else -> "Mẫu đất ${plot.index + 1} cấp ${plot.soilLevel} trống, chạm để gieo hạt"
    }

    Box(
        modifier = modifier
            .clip(RectangleShape)
            .background(cellBg)
            .then(borderModifier)
            .semantics { contentDescription = cellDescription }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(if (compact) 5.dp else 7.dp)
            .testTag("farm_plot_${plot.index}")
    ) {
        // Mặt ô sạch hoàn toàn (KHÔNG nhãn "Ô1", "C1", "Cấp 1")
        when {
            !plot.unlocked -> {
                val cost = GameCatalog.plotUnlockCosts.getOrNull(plot.index) ?: 0L
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = jade.inkMuted,
                        modifier = Modifier.size(if (compact) 18.dp else 21.dp)
                    )
                    Text(
                        text = GameFormulas.formatCurrencyCompact(cost),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 8.5.sp else 9.2.sp,
                            lineHeight = 12.sp
                        ),
                        color = jade.coinGold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            isReady && planted != null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = if (compact) 12.dp else 15.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFFFEF08A),
                        modifier = Modifier.size(if (compact) 18.dp else 21.dp)
                    )
                    Text(
                        text = planted.cropName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 9.sp else 10.sp,
                            lineHeight = 12.5.sp
                        ),
                        color = titleColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color(0xFFFACC15), RectangleShape)
                        .padding(vertical = 1.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Thu hoạch",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 8.2.sp else 9.sp,
                            lineHeight = 11.5.sp
                        ),
                        color = Color(0xFF142117),
                        maxLines = 1
                    )
                }
            }

            isGrowing && planted != null -> {
                val prog = (plot.elapsedSeconds / planted.growSeconds).toFloat().coerceIn(0f, 1f)
                val speedMult = GameFormulas.effectivePlotSpeedMultiplier(plot)
                val remRealSec = ((planted.growSeconds - plot.elapsedSeconds) / speedMult).coerceAtLeast(0.0)
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = if (compact) 13.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Spa,
                        contentDescription = null,
                        tint = planted.rarity.color,
                        modifier = Modifier.size(if (compact) 17.dp else 20.dp)
                    )
                    Text(
                        text = planted.cropName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compact) 8.8.sp else 9.8.sp,
                            lineHeight = 12.5.sp
                        ),
                        color = titleColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = GameFormulas.formatDuration(remRealSec),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 8.4.sp else 9.2.sp,
                            lineHeight = 11.5.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = subColor,
                        maxLines = 1
                    )
                    GlowingProgressBar(
                        progress = prog,
                        startColor = jade.glowStart,
                        endColor = jade.statusSuccess,
                        height = 4.5.dp
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = subColor,
                        modifier = Modifier.size(if (compact) 20.dp else 24.dp)
                    )
                    Text(
                        text = "Gieo hạt",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 9.sp else 10.sp,
                            lineHeight = 13.sp
                        ),
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Micro water & fertilizer corner indicators on unlocked grid cells
        if (plot.unlocked && (plot.isWatered || plot.isFertilized)) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (plot.isWatered) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = "Đã tưới nước",
                        tint = Color(0xFF0EA5E9),
                        modifier = Modifier.size(if (compact) 10.dp else 11.dp)
                    )
                }
                if (plot.isFertilized) {
                    Icon(
                        imageVector = Icons.Filled.Science,
                        contentDescription = "Đã bón phân",
                        tint = jade.coinGold,
                        modifier = Modifier.size(if (compact) 10.dp else 11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmWarehouseSummaryCard(
    totalCrops: Int,
    totalSeeds: Int,
    totalItems: Int,
    height: Dp,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val hasCrops = totalCrops > 0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                if (totalItems > 0) jade.cardElevated else jade.progressTrack.copy(alpha = 0.65f),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = if (hasCrops) jade.coinGold.copy(alpha = 0.80f) else jade.borderBright.copy(alpha = 0.48f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = if (hasCrops) jade.coinGold else jade.borderBright,
                outerWidth = 1.05.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .semantics {
                contentDescription = "Kho Linh Dược, $totalCrops linh dược và $totalSeeds hạt giống. Chạm để mở kho và sử dụng."
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Inventory2,
                contentDescription = null,
                tint = if (hasCrops) jade.coinGold else jade.accentText,
                modifier = Modifier.size(if (compact) 17.dp else 19.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Kho Linh Dược",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.8.sp else 12.6.sp,
                        lineHeight = 15.sp
                    ),
                    color = if (hasCrops) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$totalCrops linh dược • $totalSeeds hạt giống",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = if (compact) 9.4.sp else 10.sp,
                        lineHeight = 13.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = jade.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    color = if (hasCrops) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(
                        0.85.dp,
                        if (hasCrops) jade.coinGold else jade.borderBright.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = "$totalItems món",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (hasCrops) jade.coinGold else jade.accentText,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (hasCrops) jade.coinGold else jade.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun UnifyNinePlotsBar(
    soil10Count: Int,
    canUnify: Boolean,
    height: Dp,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                if (canUnify) jade.coinGold.copy(alpha = if (jade.isDark) 0.22f else 0.14f) else jade.progressTrack.copy(alpha = 0.72f),
                RectangleShape
            )
            .then(
                if (canUnify) {
                    Modifier.ancientDoubleFrame(
                        outerColor = jade.coinGold,
                        innerColor = jade.coinGold.copy(alpha = 0.35f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.15.dp,
                        inset = 2.dp,
                        cornerLength = 6.dp
                    )
                } else {
                    Modifier.border(0.85.dp, jade.borderBright.copy(alpha = 0.38f), RectangleShape)
                }
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Cửu Điền Quy Nhất",
                tint = if (canUnify) jade.coinGold else jade.inkMuted,
                modifier = Modifier.size(if (compact) 15.dp else 17.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Cửu Điền Quy Nhất",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 10.8.sp else 11.6.sp,
                        lineHeight = 14.sp
                    ),
                    color = if (canUnify) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$soil10Count/9 Ô Đất Cấp 10 • Cần Tiên Thiên 10 Trọng",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = if (compact) 8.4.sp else 9.sp,
                        lineHeight = 11.5.sp
                    ),
                    color = if (canUnify) jade.statusSuccess else jade.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = if (canUnify) jade.coinGold else jade.cardElevated,
                shape = RectangleShape,
                border = BorderStroke(0.8.dp, if (canUnify) jade.coinGold else jade.borderSubtle)
            ) {
                Text(
                    text = if (canUnify) "Hợp Nhất" else "Chưa Đủ",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = if (canUnify) Color(0xFF1E1B18) else jade.inkMuted,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun UnifiedSpiritEyePlotCard(
    plot: FarmPlot,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val planted = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
    val isReady = plot.unlocked && planted != null && plot.elapsedSeconds >= planted.growSeconds
    val isGrowing = plot.unlocked && planted != null && !isReady
    val yieldBonus = GameFormulas.effectivePlotHarvestYieldBonus(plot, isUnifiedSpiritEye = true)
    val speedMult = GameFormulas.effectivePlotSpeedMultiplier(plot, isUnifiedSpiritEye = true)
    val yieldMult = GameCatalog.UNIFIED_SPIRIT_EYE_YIELD_MULTIPLIER

    Box(
        modifier = modifier
            .background(
                if (isReady) Color(0xFF1E3A2F) else jade.cardElevated,
                RectangleShape
            )
            .border(2.2.dp, purpleGoldBorderBrush(), RectangleShape)
            .padding(2.dp)
            .border(0.85.dp, Color(0xFFFDE047).copy(alpha = 0.72f), RectangleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 14.dp)
    ) {
        if (plot.isWatered || plot.isFertilized) {
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (plot.isWatered) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = "Đã tưới nước",
                        tint = Color(0xFF0EA5E9),
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (plot.isFertilized) {
                    Icon(
                        imageVector = Icons.Filled.Science,
                        contentDescription = "Đã bón phân",
                        tint = jade.coinGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = if (isReady) Icons.Filled.CheckCircle else Icons.Filled.AutoAwesome,
                    contentDescription = "Đại Linh Nhãn Duy Nhất",
                    tint = if (isReady) jade.statusSuccess else jade.coinGold,
                    modifier = Modifier.size(if (compact) 26.dp else 32.dp)
                )
                Text(
                    text = "Đại Linh Nhãn Duy Nhất",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.coinGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "x3.0 Tốc Độ • x9 Sản Lượng • Trồng Tiên Thảo Tu Tiên",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = jade.accentText,
                    textAlign = TextAlign.Center
                )
            }

            when {
                isReady && planted != null -> {
                    val minOut = (planted.yieldMin + yieldBonus) * yieldMult
                    val maxOut = (planted.yieldMax + yieldBonus) * yieldMult
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${planted.cropName} đã chín viên mãn! ($minOut–$maxOut)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFEF08A),
                            textAlign = TextAlign.Center
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFACC15), RectangleShape)
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Chạm Thu Hoạch Ngay",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF142117)
                            )
                        }
                    }
                }

                isGrowing && planted != null -> {
                    val prog = (plot.elapsedSeconds / planted.growSeconds).toFloat().coerceIn(0f, 1f)
                    val rem = ((planted.growSeconds - plot.elapsedSeconds) / speedMult).coerceAtLeast(0.0)
                    val minOut = (planted.yieldMin + yieldBonus) * yieldMult
                    val maxOut = (planted.yieldMax + yieldBonus) * yieldMult
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "${planted.cropName} (Dự thu $minOut–$maxOut)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = planted.rarity.color,
                            textAlign = TextAlign.Center
                        )
                        GlowingProgressBar(
                            progress = prog,
                            startColor = jade.coinGold,
                            endColor = jade.statusSuccess,
                            height = 14.dp,
                            showShimmer = true,
                            labelLeft = "Tốc độ x${GameFormulas.formatDecimal(speedMult, 1)}",
                            labelRight = GameFormulas.formatDuration(rem)
                        )
                    }
                }

                else -> {
                    Surface(
                        color = jade.progressTrack.copy(alpha = 0.78f),
                        shape = RectangleShape,
                        border = BorderStroke(0.9.dp, jade.coinGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Linh Nhãn Đang Trống",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = jade.coinGold
                            )
                            Text(
                                text = "Chạm để gieo Tiên Thảo Tu Tiên hoặc các linh dược cấp 1–10",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

