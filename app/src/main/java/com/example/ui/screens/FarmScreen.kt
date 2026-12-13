package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.components.pressScale
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily

private val InkWaterBlue = Color(0xFF1D6A8A)
private val InkWaterBlueTop = Color(0xFF2882A6)
private val InkWaterBlueBevel = Color(0xFF11465C)

/**
 * Tab 4 [Linh Điền] — Thủy mặc cổ phong / Giấy tuyên chỉ (#F5F1E6):
 * - Header "Linh Điền (9 Ô)" + thanh dọc xanh tùng.
 * - Lưới 9 ô vuông Mẫu Đất (3×3) có hồi văn 4 góc + Ô Đại Linh Nhãn khi quy nhất.
 * - Banner "Cửu Điền Quy Nhất" với tiêu đề Chu Sa / trạng thái.
 * - 3 nút thao tác nhanh đồng khối nổi: [Tưới] • [Gieo Nhanh] • [Thu Hoạch].
 * - Thanh [Kho Linh Dược] ngay trên Bottom Nav.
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
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 540.dp
        val availW = if (maxWidth != Dp.Infinity) maxWidth else 360.dp
        val isUltraTight = availH < 450.dp
        val isTight = availH < 525.dp

        val outerHorizPad = 12.dp
        val outerVertPad = if (isUltraTight) 3.dp else if (isTight) 5.dp else 7.dp
        val sectionGap = if (isUltraTight) 5.dp else if (isTight) 7.dp else 9.dp
        val headerHeight = if (isUltraTight) 18.dp else 21.dp
        val unifyBarHeight = if (isUltraTight) 42.dp else if (isTight) 46.dp else 50.dp
        val actionBtnHeight = if (isUltraTight) 38.dp else if (isTight) 42.dp else 46.dp
        val warehouseBarHeight = if (isUltraTight) 44.dp else if (isTight) 48.dp else 52.dp
        val gridGap = if (isUltraTight) 5.dp else 7.dp

        val regularPlots = state.plots.take(GameCatalog.TOTAL_FARM_PLOTS)
        val unifiedPlot = state.plots.firstOrNull()

        val chromeHeight = (outerVertPad * 2) + (sectionGap * 4) + headerHeight +
            (if (!state.isFarmUnifiedSpiritEye) unifyBarHeight + sectionGap else 0.dp) +
            actionBtnHeight + warehouseBarHeight
        val maxGridH = (availH - chromeHeight).coerceAtLeast(150.dp)
        val maxGridW = (availW - outerHorizPad * 2).coerceAtLeast(150.dp)
        val gridSide = min(maxGridW, maxGridH)
        val cellSize = ((gridSide - gridGap * 2) / 3f).coerceAtLeast(46.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = outerHorizPad, vertical = outerVertPad),
            verticalArrangement = Arrangement.spacedBy(sectionGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Tiêu đề "Linh Điền (9 Ô)" với thanh dọc xanh tùng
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
                            .width(3.dp)
                            .height(if (isTight) 12.dp else 14.dp)
                            .background(jade.pineNavSurface, RoundedCornerShape(1.dp))
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (state.isFarmUnifiedSpiritEye) "Linh Điền • Đại Linh Nhãn" else "Linh Điền (9 Ô)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isTight) 13.sp else 14.5.sp,
                            lineHeight = 17.sp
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
                // 2B. Lưới 9 Ô Linh Điền (3×3)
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

                // 3. Banner Cửu Điền Quy Nhất
                UnifyNinePlotsBar(
                    soil10Count = soil10Count,
                    canUnify = canUnify,
                    height = unifyBarHeight,
                    compact = isUltraTight,
                    onClick = onUnifyNinePlots,
                    modifier = Modifier.testTag("unify_nine_plots_button")
                )
            }

            // 4. Hàng 3 Nút Thao Tác Nhanh (Viền hồi văn 4 góc + 3D bevel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                FarmQuickActionButton(
                    text = if (needWaterCount > 0) "Tưới ($needWaterCount)" else "Đủ Ẩm",
                    tone = when {
                        canWaterAny -> FarmActionTone.WATER_BLUE
                        needWaterCount == 0 -> FarmActionTone.WATER_CALM
                        else -> FarmActionTone.STONE_DISABLED
                    },
                    compact = isUltraTight,
                    onClick = onWaterAllPlots,
                    icon = { tint ->
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(if (isUltraTight) 13.dp else 15.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(0.95f)
                        .height(actionBtnHeight)
                        .testTag("water_all_plots_button")
                )

                FarmQuickActionButton(
                    text = "Gieo Nhanh",
                    tone = if (canQuickPlant) FarmActionTone.PINE_JADE else FarmActionTone.PINE_SOFT,
                    compact = isUltraTight,
                    onClick = onQuickPlantAll,
                    icon = { tint ->
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(if (isUltraTight) 13.dp else 15.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(actionBtnHeight)
                        .testTag("quick_plant_all_button")
                )

                FarmQuickActionButton(
                    text = if (readyCount > 0) "Thu ($readyCount)" else "Thu Hoạch",
                    tone = if (readyCount > 0) FarmActionTone.BRASS_GOLD else FarmActionTone.LIGHT_GOLD,
                    compact = isUltraTight,
                    onClick = onHarvestAll,
                    icon = { tint ->
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(if (isUltraTight) 13.dp else 15.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1.05f)
                        .height(actionBtnHeight)
                        .testTag("harvest_all_button")
                )
            }

            // 5. Thanh Kho Linh Dược ngay trên Bottom Nav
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

    // Popup Chi Tiết Ô Đất (Đóng bằng nút ✕ hoặc chạm vùng tối bên ngoài)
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

private enum class FarmActionTone {
    WATER_BLUE,
    WATER_CALM,
    PINE_JADE,
    PINE_SOFT,
    BRASS_GOLD,
    LIGHT_GOLD,
    STONE_DISABLED
}

private data class FarmActionVisual(
    val bgBrush: Brush,
    val borderColor: Color,
    val cornerColor: Color,
    val bevelColor: Color,
    val textColor: Color,
    val alpha: Float = 1f
)

@Composable
private fun FarmQuickActionButton(
    text: String,
    tone: FarmActionTone,
    compact: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val interactionSource = remember { MutableInteractionSource() }

    val visual = when (tone) {
        FarmActionTone.WATER_BLUE -> FarmActionVisual(
            bgBrush = Brush.verticalGradient(listOf(InkWaterBlueTop, InkWaterBlue)),
            borderColor = Color(0xFF72B8D4).copy(alpha = 0.65f),
            cornerColor = Color(0xFFAADCF0),
            bevelColor = InkWaterBlueBevel,
            textColor = Color(0xFFFAF8F2)
        )
        FarmActionTone.WATER_CALM -> FarmActionVisual(
            bgBrush = if (jade.isDark) {
                Brush.verticalGradient(listOf(Color(0xFF1A3A47), Color(0xFF132C37)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFE3EEF2), Color(0xFFD0E3EA)))
            },
            borderColor = InkWaterBlue.copy(alpha = 0.50f),
            cornerColor = InkWaterBlue,
            bevelColor = InkWaterBlue.copy(alpha = 0.42f),
            textColor = if (jade.isDark) Color(0xFFBDE3F0) else InkWaterBlue
        )
        FarmActionTone.PINE_JADE -> FarmActionVisual(
            bgBrush = Brush.verticalGradient(listOf(Color(0xFF286459), Color(0xFF1E4D45))),
            borderColor = jade.brassGold.copy(alpha = 0.72f),
            cornerColor = jade.brassGold,
            bevelColor = Color(0xFF102E29),
            textColor = Color(0xFFFAF6EC)
        )
        FarmActionTone.PINE_SOFT -> FarmActionVisual(
            bgBrush = if (jade.isDark) {
                Brush.verticalGradient(listOf(Color(0xFF1B3530), Color(0xFF142925)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFE7EFEA), Color(0xFFD6E3DC)))
            },
            borderColor = jade.pineNavSurface.copy(alpha = 0.48f),
            cornerColor = jade.pineNavSurface,
            bevelColor = jade.pineNavSurface.copy(alpha = 0.45f),
            textColor = if (jade.isDark) Color(0xFFB5D6CB) else jade.pineNavSurface,
            alpha = 0.90f
        )
        FarmActionTone.BRASS_GOLD -> FarmActionVisual(
            bgBrush = Brush.verticalGradient(listOf(Color(0xFFECD69B), Color(0xFFC5A059))),
            borderColor = Color(0xFF8B6A2B),
            cornerColor = Color(0xFF7D5D22),
            bevelColor = Color(0xFF7D5D22),
            textColor = Color(0xFF2B200E)
        )
        FarmActionTone.LIGHT_GOLD -> FarmActionVisual(
            bgBrush = if (jade.isDark) {
                Brush.verticalGradient(listOf(Color(0xFF2A281E), Color(0xFF1E1D15)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFF6EED9), Color(0xFFE9DBB6)))
            },
            borderColor = jade.brassGold.copy(alpha = 0.72f),
            cornerColor = Color(0xFF8B6A2B),
            bevelColor = jade.brassGold.copy(alpha = 0.65f),
            textColor = if (jade.isDark) Color(0xFFF2DCA4) else Color(0xFF5A4116)
        )
        FarmActionTone.STONE_DISABLED -> FarmActionVisual(
            bgBrush = if (jade.isDark) {
                Brush.verticalGradient(listOf(jade.progressTrack, jade.cardBottom))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFECE6D6), Color(0xFFDDD4BE)))
            },
            borderColor = jade.borderBright.copy(alpha = 0.42f),
            cornerColor = jade.inkMuted,
            bevelColor = Color(0xFFA79C84),
            textColor = jade.inkMuted,
            alpha = 0.84f
        )
    }

    val shape = JadeCardShape
    Box(
        modifier = modifier
            .pressScale(interactionSource, enabled = true)
            .alpha(visual.alpha)
            .shadow(
                elevation = 2.dp,
                shape = shape,
                ambientColor = jade.cardShadow.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(visual.bgBrush)
            .drawBehind {
                val lipH = 2.dp.toPx()
                drawRect(
                    color = visual.bevelColor,
                    topLeft = Offset(0f, size.height - lipH),
                    size = Size(size.width, lipH)
                )
            }
            .ancientDoubleFrame(
                outerColor = visual.borderColor,
                innerColor = visual.cornerColor.copy(alpha = 0.22f),
                cornerAccentColor = visual.cornerColor,
                outerWidth = 1.dp,
                inset = 2.2.dp,
                cornerLength = 5.5.dp,
                drawInnerLine = false,
                cornerRadius = 8.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = visual.textColor),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icon(visual.textColor)
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 11.2.sp,
                    lineHeight = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = visual.textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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

    // Warm Xuan ink-wash colors contrasting cleanly between Locked / Unlocked Empty / Growing / Ready
    val cellBgBrush = when {
        !plot.unlocked -> if (jade.isDark) {
            Brush.verticalGradient(listOf(Color(0xFF16252F), Color(0xFF101C24)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFECE5D3), Color(0xFFE2D9C2)))
        }
        isReady -> if (jade.isDark) {
            Brush.verticalGradient(listOf(Color(0xFF1A4F45), Color(0xFF123932)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFF265D53), Color(0xFF1E4D45)))
        }
        isGrowing -> if (jade.isDark) {
            Brush.verticalGradient(listOf(Color(0xFF19362C), Color(0xFF122821)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFF6FAF2), Color(0xFFE8F1E4)))
        }
        else -> if (jade.isDark) {
            Brush.verticalGradient(listOf(Color(0xFF152D27), Color(0xFF10231E)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFF1F5EC), Color(0xFFE5EDE1)))
        }
    }

    val titleColor = when {
        !plot.unlocked -> jade.inkMuted
        isReady -> Color(0xFFFAF6EC)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subColor = when {
        !plot.unlocked -> jade.coinGold
        isReady -> Color(0xFFEAD39C)
        isGrowing -> if (jade.isDark) Color(0xFF7FD1DC) else jade.pineNavSurface
        else -> if (jade.isDark) Color(0xFF7CE0C3) else jade.pineNavSurface
    }

    val useDashedFrame = plot.unlocked && !isReady && !isGrowing && plot.soilLevel <= 3
    val shape = JadeCardShape
    val borderModifier = when {
        useDashedFrame -> Modifier.dashedAncientCellFrame(
            dashColor = if (jade.isDark) Color(0xFF4FB3BF) else jade.pineNavSurface,
            cornerColor = if (jade.isDark) Color(0xFF4FB3BF) else jade.pineNavSurface,
            cornerRadius = 8.dp
        )
        tier.isPurpleGold -> Modifier
            .border(tier.borderWidth, purpleGoldBorderBrush(), shape)
            .padding(1.5.dp)
            .border(0.75.dp, Color(0xFFFDE047).copy(alpha = 0.72f), shape)
        tier.isGold || isReady -> Modifier.ancientDoubleFrame(
            outerColor = if (isReady) jade.brassGold else tier.outerColor,
            innerColor = if (isReady) jade.brassGold.copy(alpha = 0.35f) else tier.cornerAccent.copy(alpha = 0.40f),
            cornerAccentColor = if (isReady) jade.brassGold else tier.cornerAccent,
            outerWidth = if (isReady) 1.35.dp else tier.borderWidth,
            inset = 2.6.dp,
            cornerLength = if (plot.soilLevel >= 9) 7.dp else 5.5.dp,
            cornerRadius = 8.dp
        )
        !plot.unlocked -> Modifier.ancientDoubleFrame(
            outerColor = jade.borderBright.copy(alpha = 0.42f),
            innerColor = jade.brassGold.copy(alpha = 0.16f),
            cornerAccentColor = jade.brassGold.copy(alpha = 0.62f),
            outerWidth = 1.dp,
            inset = 2.4.dp,
            cornerLength = 5.5.dp,
            drawInnerLine = false,
            cornerRadius = 8.dp
        )
        else -> Modifier.ancientDoubleFrame(
            outerColor = if (plot.soilLevel <= 3) jade.pineNavSurface.copy(alpha = 0.78f) else tier.outerColor,
            innerColor = tier.outerColor.copy(alpha = 0.20f),
            cornerAccentColor = if (plot.soilLevel <= 3) jade.pineNavSurface else tier.cornerAccent,
            outerWidth = 1.15.dp,
            inset = 2.5.dp,
            cornerLength = 5.5.dp,
            drawInnerLine = false,
            cornerRadius = 8.dp
        )
    }

    val cellDescription = when {
        !plot.unlocked -> "Mẫu đất ${plot.index + 1} đang khóa"
        isReady && planted != null -> "Mẫu đất ${plot.index + 1} cấp ${plot.soilLevel}, ${planted.cropName} đã chín, chạm để thu hoạch"
        isGrowing && planted != null -> "Mẫu đất ${plot.index + 1} cấp ${plot.soilLevel}, đang trồng ${planted.cropName}"
        else -> "Mẫu đất ${plot.index + 1} cấp ${plot.soilLevel} trống, chạm để gieo hạt"
    }

    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressScale(interactionSource)
            .shadow(
                elevation = if (plot.unlocked) 1.8.dp else 0.8.dp,
                shape = shape,
                ambientColor = jade.cardShadow.copy(alpha = 0.10f)
            )
            .clip(shape)
            .background(cellBgBrush)
            .then(borderModifier)
            .semantics { contentDescription = cellDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = subColor),
                role = Role.Button,
                onClick = onClick
            )
            .padding(if (compact) 5.dp else 7.dp)
            .testTag("farm_plot_${plot.index}")
    ) {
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
                        tint = jade.brassGold.copy(alpha = 0.88f),
                        modifier = Modifier.size(if (compact) 17.dp else 20.dp)
                    )
                    Text(
                        text = GameFormulas.formatCurrencyCompact(cost),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 8.4.sp else 9.3.sp,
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
                        .padding(bottom = if (compact) 13.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFFF6E08D),
                        modifier = Modifier.size(if (compact) 18.dp else 20.dp)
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
                        .clip(RoundedCornerShape(3.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFECD69B), Color(0xFFC5A059))))
                        .padding(vertical = 1.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Thu hoạch",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 8.sp else 8.8.sp,
                            lineHeight = 11.sp
                        ),
                        color = Color(0xFF2B200E),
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
                        .padding(bottom = if (compact) 14.dp else 17.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Spa,
                        contentDescription = null,
                        tint = planted.rarity.color,
                        modifier = Modifier.size(if (compact) 17.dp else 19.dp)
                    )
                    Text(
                        text = planted.cropName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compact) 8.8.sp else 9.8.sp,
                            lineHeight = 12.sp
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
                            fontSize = if (compact) 8.3.sp else 9.sp,
                            lineHeight = 11.sp,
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
                        modifier = Modifier.size(if (compact) 20.dp else 23.dp)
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

        // Corner status micro-badges: watered droplet / dry cue when growing / fertilizer flask
        if (plot.unlocked) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (plot.isWatered) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = "Đã tưới nước",
                        tint = InkWaterBlue,
                        modifier = Modifier.size(if (compact) 10.dp else 11.dp)
                    )
                } else if (isGrowing) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = "Chưa tưới nước",
                        tint = InkWaterBlue.copy(alpha = 0.35f),
                        modifier = Modifier.size(if (compact) 9.5.dp else 10.5.dp)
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

private fun Modifier.dashedAncientCellFrame(
    dashColor: Color,
    cornerColor: Color,
    cornerRadius: Dp = 8.dp
): Modifier = this.drawWithContent {
    drawContent()
    val strokePx = 1.25.dp.toPx()
    val half = strokePx / 2f
    val rPx = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.35f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.2.dp.toPx()), 0f)
    drawRoundRect(
        color = dashColor.copy(alpha = 0.78f),
        topLeft = Offset(half, half),
        size = Size((size.width - strokePx).coerceAtLeast(0f), (size.height - strokePx).coerceAtLeast(0f)),
        cornerRadius = CornerRadius(rPx, rPx),
        style = Stroke(width = strokePx, pathEffect = dash)
    )

    // Stepped ancient meander accent brackets at all 4 corners
    val cl = 6.dp.toPx().coerceAtMost(size.minDimension * 0.22f)
    val hook = cl * 0.40f
    val pad = 3.5.dp.toPx()
    val cw = 1.15.dp.toPx()
    val mc = cornerColor.copy(alpha = 0.80f)
    fun drawCorner(ox: Float, oy: Float, dx: Float, dy: Float) {
        val p = Path().apply {
            moveTo(ox + dx * cl, oy)
            lineTo(ox, oy)
            lineTo(ox, oy + dy * cl)
            lineTo(ox + dx * hook, oy + dy * cl)
            lineTo(ox + dx * hook, oy + dy * hook)
            lineTo(ox + dx * cl, oy + dy * hook)
        }
        drawPath(p, color = mc, style = Stroke(width = cw, cap = StrokeCap.Square, join = StrokeJoin.Miter))
    }
    drawCorner(pad, pad, 1f, 1f)
    drawCorner(size.width - pad, pad, -1f, 1f)
    drawCorner(pad, size.height - pad, 1f, -1f)
    drawCorner(size.width - pad, size.height - pad, -1f, -1f)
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
    val shape = JadeCardShape
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pressScale(interactionSource)
            .shadow(
                elevation = if (canUnify) 3.dp else 1.5.dp,
                shape = shape,
                ambientColor = jade.cardShadow.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(
                if (canUnify) {
                    Brush.verticalGradient(listOf(jade.cardElevated, jade.brassGold.copy(alpha = 0.20f)))
                } else {
                    Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
                }
            )
            .ancientDoubleFrame(
                outerColor = if (canUnify) jade.brassGold else jade.borderBright.copy(alpha = 0.45f),
                innerColor = jade.borderBright.copy(alpha = 0.20f),
                cornerAccentColor = if (canUnify) jade.brassGold else jade.brassGold.copy(alpha = 0.72f),
                outerWidth = if (canUnify) 1.2.dp else 1.dp,
                inset = 2.4.dp,
                cornerLength = 6.dp,
                drawInnerLine = false,
                cornerRadius = 8.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = jade.brassGold),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 26.dp else 30.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(jade.brassGold.copy(alpha = if (jade.isDark) 0.18f else 0.14f))
                    .border(0.8.dp, jade.brassGold.copy(alpha = 0.55f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Cửu Điền Quy Nhất",
                    tint = if (canUnify) jade.coinGold else jade.brassGold,
                    modifier = Modifier.size(if (compact) 15.dp else 17.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Cửu Điền Quy Nhất",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.5.sp else 12.5.sp,
                        lineHeight = 15.sp
                    ),
                    color = if (canUnify) jade.coinGold else jade.cinnabar,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$soil10Count/9 Ô Đất Cấp 10 • Cần Tiên Thiên 10 Trọng",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = if (compact) 8.6.sp else 9.3.sp,
                        lineHeight = 12.sp
                    ),
                    color = if (canUnify) jade.statusSuccess else jade.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = if (canUnify) jade.brassGold else jade.progressTrack,
                shape = RoundedCornerShape(5.dp),
                border = BorderStroke(
                    width = 0.85.dp,
                    color = if (canUnify) Color(0xFF8B6A2B) else jade.borderBright.copy(alpha = 0.45f)
                )
            ) {
                Text(
                    text = if (canUnify) "Hợp Nhất" else "Chưa Đủ",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = if (canUnify) Color(0xFF2B200E) else jade.inkMuted,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                )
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
    val shape = JadeCardShape
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pressScale(interactionSource)
            .shadow(
                elevation = 2.dp,
                shape = shape,
                ambientColor = jade.cardShadow.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(jade.cardElevated, jade.cardBottom)
                )
            )
            .ancientDoubleFrame(
                outerColor = jade.brassGold.copy(alpha = if (hasCrops) 0.90f else 0.72f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = jade.brassGold,
                outerWidth = 1.1.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp,
                drawInnerLine = false,
                cornerRadius = 8.dp
            )
            .semantics {
                contentDescription = "Kho Linh Dược, $totalCrops linh dược và $totalSeeds hạt giống. Chạm để mở kho và sử dụng."
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = jade.brassGold),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 28.dp else 32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(jade.brassGold.copy(alpha = if (jade.isDark) 0.18f else 0.14f))
                    .border(0.85.dp, jade.brassGold.copy(alpha = 0.60f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Inventory2,
                    contentDescription = null,
                    tint = if (hasCrops) jade.coinGold else jade.brassGold,
                    modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Kho Linh Dược",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 13.sp,
                        lineHeight = 16.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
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
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFECD69B), Color(0xFFC5A059))))
                    .border(0.85.dp, Color(0xFF8B6A2B).copy(alpha = 0.78f), RoundedCornerShape(5.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "$totalItems món",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.8.sp,
                            lineHeight = 13.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color(0xFF2B200E),
                        maxLines = 1,
                        softWrap = false
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF2B200E),
                        modifier = Modifier.size(14.dp)
                    )
                }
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
    val shape = JadeCardShape

    Box(
        modifier = modifier
            .shadow(3.dp, shape, ambientColor = jade.cardShadow.copy(alpha = 0.16f))
            .clip(shape)
            .background(
                if (isReady) {
                    Brush.verticalGradient(listOf(Color(0xFF23564B), Color(0xFF193E36)))
                } else {
                    Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
                }
            )
            .border(2.dp, purpleGoldBorderBrush(), shape)
            .padding(2.dp)
            .border(0.85.dp, Color(0xFFFDE047).copy(alpha = 0.72f), shape)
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
                        tint = InkWaterBlue,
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
                    tint = if (isReady) Color(0xFFF6E08D) else jade.coinGold,
                    modifier = Modifier.size(if (compact) 26.dp else 32.dp)
                )
                Text(
                    text = "Đại Linh Nhãn Duy Nhất",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isReady) Color(0xFFFAF6EC) else jade.coinGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "x3.0 Tốc Độ • x9 Sản Lượng • Trồng Tiên Thảo Tu Tiên",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = if (isReady) Color(0xFFEAD39C) else jade.accentText,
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
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFFECD69B), Color(0xFFC5A059))))
                                .border(0.9.dp, Color(0xFF8B6A2B), RoundedCornerShape(6.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Chạm Thu Hoạch Ngay",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF2B200E)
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
                        shape = RoundedCornerShape(6.dp),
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
