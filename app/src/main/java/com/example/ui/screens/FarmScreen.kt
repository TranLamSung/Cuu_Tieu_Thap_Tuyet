package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.FarmPlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Tab 4 [Linh Điền]:
 * - Thanh tiêu đề tối giản với thống kê ô đã mở & 1 nút duy nhất [Kho Điền Viên] mở Popup Kho
 * - Lưới 9 ô ruộng vuông vức (3x3) với 4 trạng thái màu sắc & viền phân cấp 1..10 cấp đất
 * - Ấn ô chín: thu hoạch ngay; ấn ô khóa/trống/đang trồng: mở Popup Chi Tiết Ô Ruộng
 */
@Composable
fun FarmScreen(
    state: GameState,
    onUnlockPlot: (Int) -> Unit,
    onUpgradeSoil: (Int) -> Unit,
    onPlantSeed: (Int, String) -> Unit,
    onHarvestPlot: (Int) -> Unit,
    onHarvestAll: () -> Unit,
    onConsumeHerb: (String) -> Unit,
    onSellCrop: (String, Int) -> Unit,
    onSellAllCrops: () -> Unit,
    onGoToMarket: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var showWarehouseDialog by remember { mutableStateOf(false) }
    var activePlotIndex by remember { mutableStateOf<Int?>(null) }

    val unlockedCount = state.plots.count { it.unlocked }
    val totalPlots = state.plots.size
    val readyCount = state.plots.count { plot ->
        val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
        seed != null && plot.elapsedSeconds >= seed.growSeconds
    }
    val totalWarehouseItems = state.seeds.values.sum() + state.crops.values.sum()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Bar: Trái "Linh Điền (X/9 ô)", Phải 1 nút duy nhất "Kho Điền Viên"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
                )
                Text(
                    text = "Linh Điền",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(0.7.dp, jade.borderSubtle)
                ) {
                    Text(
                        text = "$unlockedCount/$totalPlots ô",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = jade.accentText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Surface(
                color = jade.cardElevated,
                shape = RectangleShape,
                border = BorderStroke(1.dp, jade.coinGold.copy(alpha = 0.78f)),
                modifier = Modifier
                    .clickable { showWarehouseDialog = true }
                    .testTag("farm_warehouse_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Inventory2,
                        contentDescription = "Kho Điền Viên",
                        tint = jade.coinGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Kho Điền Viên ($totalWarehouseItems)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        ),
                        color = jade.coinGold,
                        maxLines = 1
                    )
                }
            }
        }

        // Lưới 9 Ô Ruộng (3 cột x 3 hàng)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("farm_grid_3x3"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.plots.chunked(3).forEach { rowPlots ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPlots.forEach { plot ->
                        FarmGridCell(
                            plot = plot,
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
                                .aspectRatio(0.92f)
                        )
                    }
                    repeat(3 - rowPlots.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (readyCount >= 2) {
            JadeGlowButton(
                text = "Thu Hoạch Tất Cả ($readyCount ô chín)",
                icon = Icons.Filled.CheckCircle,
                accentStart = jade.staminaStart,
                accentEnd = jade.staminaEnd,
                onClick = onHarvestAll,
                minHeight = 44.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("harvest_all_button")
            )
        }

        // Chú thích nhanh cấp độ viền đất 1-10
        Surface(
            color = jade.progressTrack,
            shape = RectangleShape,
            border = BorderStroke(0.8.dp, jade.borderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoilTierLegendDot(color = Color(0xFF64748B), label = "Cấp 1–3: Phàm thổ")
                SoilTierLegendDot(color = Color(0xFF0D9488), label = "Cấp 4–6: Linh thổ")
                SoilTierLegendDot(color = Color(0xFFEAB308), label = "Cấp 7–10: Kim điền")
            }
        }

        Spacer(Modifier.height(4.dp))
    }

    // Popup Chi Tiết Ô Ruộng
    activePlotIndex?.let { idx ->
        val livePlot = state.plots.getOrNull(idx)
        if (livePlot != null) {
            PlotDetailDialog(
                plot = livePlot,
                state = state,
                onUnlock = { onUnlockPlot(livePlot.index) },
                onUpgradeSoil = { onUpgradeSoil(livePlot.index) },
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

    // Popup Kho Điền Viên
    if (showWarehouseDialog) {
        FarmWarehouseDialog(
            state = state,
            onConsumeHerb = onConsumeHerb,
            onSellCrop = onSellCrop,
            onSellAllCrops = onSellAllCrops,
            onGoToMarket = {
                showWarehouseDialog = false
                onGoToMarket()
            },
            onDismiss = { showWarehouseDialog = false }
        )
    }
}

@Composable
private fun SoilTierLegendDot(color: Color, label: String) {
    val jade = JadeTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = jade.inkMuted,
            maxLines = 1
        )
    }
}

private data class SoilBorderStyle(
    val outerColor: Color,
    val innerColor: Color,
    val cornerAccent: Color,
    val width: Dp,
    val useGoldFrame: Boolean
)

@Composable
private fun soilBorderStyle(soilLevel: Int, unlocked: Boolean): SoilBorderStyle {
    val jade = JadeTheme.colors
    if (!unlocked) {
        val muted = jade.inkMuted.copy(alpha = 0.40f)
        return SoilBorderStyle(muted, muted.copy(alpha = 0.15f), muted, 1.dp, false)
    }
    return when (soilLevel) {
        in 1..3 -> {
            val c = if (jade.isDark) Color(0xFF64748B) else Color(0xFF788596)
            SoilBorderStyle(c, c.copy(alpha = 0.25f), c, 1.1.dp, false)
        }
        in 4..6 -> {
            val c = if (jade.isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
            SoilBorderStyle(c, c.copy(alpha = 0.35f), c, 1.7.dp, false)
        }
        7 -> {
            val c = Color(0xFFD97706)
            SoilBorderStyle(c, c.copy(alpha = 0.42f), Color(0xFFFBBF24), 2.0.dp, true)
        }
        8 -> {
            val c = Color(0xFFEAB308)
            SoilBorderStyle(c, c.copy(alpha = 0.50f), Color(0xFFFDE047), 2.3.dp, true)
        }
        9 -> {
            val c = Color(0xFFF59E0B)
            SoilBorderStyle(c, Color(0xFFFDE047).copy(alpha = 0.55f), Color(0xFFFEF08A), 2.6.dp, true)
        }
        else -> { // Level 10 supreme gold
            val c = Color(0xFFFACC15)
            SoilBorderStyle(c, Color(0xFFFFF3B0).copy(alpha = 0.72f), Color(0xFFFFFDF0), 3.0.dp, true)
        }
    }
}

@Composable
private fun FarmGridCell(
    plot: FarmPlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val planted = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
    val isReady = plot.unlocked && planted != null && plot.elapsedSeconds >= planted.growSeconds
    val isGrowing = plot.unlocked && planted != null && !isReady
    val borderStyle = soilBorderStyle(plot.soilLevel, plot.unlocked)

    // 4 trạng thái nền rõ ràng theo yêu cầu
    val cellBg = when {
        !plot.unlocked -> if (jade.isDark) Color(0xFF1A222D) else Color(0xFFDCE2E8) // Khóa: xám nhạt/tối mờ
        isReady -> if (jade.isDark) Color(0xFF065F46) else Color(0xFF15803D)        // Đã chín: xanh đậm nổi bật
        isGrowing -> if (jade.isDark) Color(0xFF1E4D3B) else Color(0xFFECFDF5)      // Đang trồng: xanh nhạt
        else -> if (jade.isDark) Color(0xFF133628) else Color(0xFFBBF7D0)           // Đất trống: xanh lá cơ bản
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
        else -> if (jade.isDark) Color(0xFF6EE7B7) else Color(0xFF166534)
    }

    Box(
        modifier = modifier
            .clip(RectangleShape)
            .background(cellBg)
            .then(
                if (borderStyle.useGoldFrame) {
                    Modifier.ancientDoubleFrame(
                        outerColor = borderStyle.outerColor,
                        innerColor = borderStyle.innerColor,
                        cornerAccentColor = borderStyle.cornerAccent,
                        outerWidth = borderStyle.width,
                        inset = 2.6.dp,
                        cornerLength = if (plot.soilLevel >= 9) 8.dp else 6.dp
                    )
                } else {
                    Modifier.border(borderStyle.width, borderStyle.outerColor, RectangleShape)
                }
            )
            .clickable(onClick = onClick)
            .padding(7.dp)
            .testTag("farm_plot_${plot.index}")
    ) {
        // Hàng trên: Số ô + Cấp đất (hoặc icon khóa)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ô ${plot.index + 1}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp
                ),
                color = titleColor.copy(alpha = 0.85f)
            )
            if (plot.unlocked) {
                Surface(
                    color = if (isReady) Color.Black.copy(alpha = 0.25f) else borderStyle.outerColor.copy(alpha = 0.18f),
                    shape = RectangleShape,
                    border = BorderStroke(0.6.dp, borderStyle.outerColor.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "C${plot.soilLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = if (borderStyle.useGoldFrame) borderStyle.cornerAccent else if (isReady) Color.White else titleColor,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }

        // Nội dung trung tâm & đáy theo trạng thái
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
                        contentDescription = "Ô ${plot.index + 1} đang khóa",
                        tint = jade.inkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = GameFormulas.formatCurrencyCompact(cost),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = jade.coinGold,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }

            isReady && planted != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Thu hoạch ${planted.cropName}",
                        tint = Color(0xFFFEF08A),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = planted.cropName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = titleColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = Color(0xFFFACC15),
                    shape = RectangleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Text(
                        text = "Thu hoạch",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = Color(0xFF142117),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            isGrowing && planted != null -> {
                val prog = (plot.elapsedSeconds / planted.growSeconds).toFloat().coerceIn(0f, 1f)
                val speedMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel)
                val remRealSec = ((planted.growSeconds - plot.elapsedSeconds) / speedMult).coerceAtLeast(0.0)
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (planted.isHerb) Icons.Filled.Spa else Icons.Filled.Eco,
                        contentDescription = planted.cropName,
                        tint = planted.rarity.color,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = planted.cropName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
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
                            fontSize = 9.5.sp
                        ),
                        color = subColor
                    )
                    GlowingProgressBar(
                        progress = prog,
                        startColor = jade.glowStart,
                        endColor = jade.statusSuccess,
                        height = 5.dp
                    )
                }
            }

            else -> {
                // Đất trống đã mở
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Gieo hạt",
                        tint = subColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "+ Gieo hạt",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = subColor,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "Cấp ${plot.soilLevel}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = 9.sp
                    ),
                    color = subColor.copy(alpha = 0.85f),
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun PlotDetailDialog(
    plot: FarmPlot,
    state: GameState,
    onUnlock: () -> Unit,
    onUpgradeSoil: () -> Unit,
    onPlantSeed: (String) -> Unit,
    onHarvest: () -> Unit,
    onGoToMarket: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val planted = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
    val isReady = plot.unlocked && planted != null && plot.elapsedSeconds >= planted.growSeconds
    val speedPct = GameCatalog.soilSpeedBonusPercent(plot.soilLevel)
    val yieldBonus = GameCatalog.soilYieldBonus(plot.soilLevel)
    val upgradeCost = GameCatalog.soilUpgradeCost(plot.soilLevel)
    val canUpgrade = plot.unlocked && plot.soilLevel < GameCatalog.MAX_SOIL_LEVEL && state.totalCopper >= upgradeCost

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RectangleShape,
            modifier = Modifier
                .fillMaxWidth()
                .ancientDoubleFrame(
                    outerColor = jade.borderBright,
                    innerColor = jade.borderBright.copy(alpha = 0.35f),
                    cornerAccentColor = jade.coinGold,
                    outerWidth = 1.2.dp,
                    inset = 3.dp,
                    cornerLength = 8.dp
                )
                .testTag("plot_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tiêu đề Popup
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (plot.unlocked) "Ô Ruộng ${plot.index + 1} • Cấp ${plot.soilLevel}/${GameCatalog.MAX_SOIL_LEVEL}" else "Ô Ruộng ${plot.index + 1} (Chưa Khai Hoang)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = jade.inkMuted, modifier = Modifier.size(18.dp))
                    }
                }

                if (!plot.unlocked) {
                    val cost = GameCatalog.plotUnlockCosts.getOrNull(plot.index) ?: 0L
                    val canUnlock = state.totalCopper >= cost
                    Surface(
                        color = jade.progressTrack,
                        shape = RectangleShape,
                        border = BorderStroke(0.8.dp, jade.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Mảnh đất hoang cần khai phá để canh tác linh thảo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Chi phí khai hoang: ${GameFormulas.formatCurrencyCompact(cost)}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (canUnlock) jade.coinGold else jade.statusDanger
                            )
                        }
                    }

                    Button(
                        onClick = onUnlock,
                        enabled = canUnlock,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_unlock_plot_${plot.index}")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Khai Hoang", fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Thông tin chỉ số cấp đất + nút Nâng Cấp Đất
                    Surface(
                        color = jade.progressTrack,
                        shape = RectangleShape,
                        border = BorderStroke(0.8.dp, soilBorderStyle(plot.soilLevel, true).outerColor.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Linh khí đất: Cấp ${plot.soilLevel}/${GameCatalog.MAX_SOIL_LEVEL}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (plot.soilLevel >= GameCatalog.MAX_SOIL_LEVEL) {
                                    Text(
                                        text = "TỐI ĐA",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = jade.coinGold
                                    )
                                }
                            }
                            Text(
                                text = "Tốc độ mọc: +$speedPct% • Thưởng sản lượng: +$yieldBonus",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                color = jade.statusSuccess
                            )

                            if (plot.soilLevel < GameCatalog.MAX_SOIL_LEVEL) {
                                Button(
                                    onClick = onUpgradeSoil,
                                    enabled = canUpgrade,
                                    shape = RectangleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = jade.coinGold,
                                        contentColor = Color(0xFF1E1B18),
                                        disabledContainerColor = jade.cardElevated,
                                        disabledContentColor = jade.inkMuted
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("upgrade_soil_${plot.index}")
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Nâng Cấp Đất → Cấp ${plot.soilLevel + 1} (${GameFormulas.formatCurrencyCompact(upgradeCost)})",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Khu vực hành động chính: Đang trồng / Đã chín / Chọn hạt giống để gieo
                    if (planted != null) {
                        val prog = (plot.elapsedSeconds / planted.growSeconds).toFloat().coerceIn(0f, 1f)
                        val speedMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel)
                        val remRealSec = ((planted.growSeconds - plot.elapsedSeconds) / speedMult).coerceAtLeast(0.0)
                        Surface(
                            color = jade.cardElevated,
                            shape = RectangleShape,
                            border = BorderStroke(0.9.dp, planted.rarity.color.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = planted.cropName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = planted.rarity.color
                                    )
                                    RarityBadge(planted.rarity)
                                }
                                GlowingProgressBar(
                                    progress = prog,
                                    startColor = if (isReady) jade.staminaStart else jade.glowStart,
                                    endColor = if (isReady) jade.staminaEnd else jade.glowEnd,
                                    height = 16.dp,
                                    showShimmer = isReady,
                                    labelLeft = if (isReady) "Đã chín!" else "Đang sinh trưởng",
                                    labelRight = if (isReady) "100%" else GameFormulas.formatDuration(remRealSec)
                                )
                                if (isReady) {
                                    Button(
                                        onClick = onHarvest,
                                        shape = RectangleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = jade.statusSuccess,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("harvest_plot_${plot.index}")
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Thu Hoạch Ngay", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        val availableSeeds = GameCatalog.seeds.mapNotNull { seed ->
                            val qty = state.seeds[seed.id] ?: 0
                            if (qty > 0) seed to qty else null
                        }
                        Text(
                            text = "Chọn Hạt Giống Để Gieo:",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (availableSeeds.isEmpty()) {
                            Text(
                                text = "Kho không còn hạt giống nào. Ghé Thương Thị tại Phường Thị để mua thêm.",
                                style = MaterialTheme.typography.bodySmall,
                                color = jade.inkMuted
                            )
                            OutlinedButton(
                                onClick = onGoToMarket,
                                shape = RectangleShape,
                                border = BorderStroke(0.9.dp, jade.borderBright),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Đến Thương Thị", color = jade.accentText, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                availableSeeds.forEach { (seed, qty) ->
                                    val canPlant = plot.soilLevel >= seed.requiredSoilLevel
                                    Surface(
                                        color = jade.progressTrack,
                                        shape = RectangleShape,
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (canPlant) seed.rarity.color.copy(alpha = 0.65f) else jade.inkMuted.copy(alpha = 0.3f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = canPlant) { onPlantSeed(seed.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${seed.name} (x$qty)",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (canPlant) seed.rarity.color else jade.inkMuted
                                                )
                                                Text(
                                                    text = if (canPlant) {
                                                        val effSec = seed.growSeconds / GameCatalog.soilSpeedMultiplier(plot.soilLevel)
                                                        "Đất C${seed.requiredSoilLevel} • ${GameFormulas.formatDuration(effSec)} • Thu ${seed.yieldMin + yieldBonus}-${seed.yieldMax + yieldBonus}"
                                                    } else {
                                                        "Yêu cầu Đất cấp ${seed.requiredSoilLevel}!"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                    color = if (canPlant) MaterialTheme.colorScheme.onSurfaceVariant else jade.statusDanger
                                                )
                                            }
                                            if (canPlant) {
                                                Text(
                                                    text = "Gieo Hạt",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = jade.accentText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RectangleShape,
                    border = BorderStroke(0.9.dp, jade.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đóng", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun FarmWarehouseDialog(
    state: GameState,
    onConsumeHerb: (String) -> Unit,
    onSellCrop: (String, Int) -> Unit,
    onSellAllCrops: () -> Unit,
    onGoToMarket: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val ownedSeeds = state.seeds.entries.mapNotNull { (id, qty) ->
        if (qty <= 0) null else GameCatalog.seedById(id)?.let { it to qty }
    }
    val ownedCrops = state.crops.entries.mapNotNull { (cropId, qty) ->
        if (qty <= 0) null else GameCatalog.seedByCropId(cropId)?.let { it to qty }
    }
    val totalCropVal = ownedCrops.sumOf { (s, q) -> s.cropSellCopper * q }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RectangleShape,
            modifier = Modifier
                .fillMaxWidth()
                .ancientDoubleFrame(
                    outerColor = jade.coinGold.copy(alpha = 0.85f),
                    innerColor = jade.borderBright.copy(alpha = 0.35f),
                    cornerAccentColor = jade.coinGold,
                    outerWidth = 1.2.dp,
                    inset = 3.dp,
                    cornerLength = 9.dp
                )
                .testTag("farm_warehouse_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(Icons.Filled.Inventory2, contentDescription = null, tint = jade.coinGold, modifier = Modifier.size(19.dp))
                        Text(
                            text = "Kho Điền Viên",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = jade.coinGold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = jade.inkMuted, modifier = Modifier.size(18.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Nông Sản & Dược Liệu thu hoạch được
                    SectionHeader(
                        title = "Nông Sản & Dược Liệu",
                        trailing = "${state.crops.values.sum()} món"
                    )
                    if (ownedCrops.isEmpty()) {
                        JadeCard(contentPadding = PaddingValues(12.dp)) {
                            Text(
                                text = "Chưa có nông sản nào. Gieo hạt và thu hoạch từ 9 ô ruộng!",
                                style = MaterialTheme.typography.bodySmall,
                                color = jade.inkMuted
                            )
                        }
                    } else {
                        Button(
                            onClick = onSellAllCrops,
                            shape = RectangleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = jade.coinGold,
                                contentColor = Color(0xFF1E1B18)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("warehouse_sell_all_button")
                        ) {
                            Text(
                                text = "Bán Nhanh Tất Cả (+${GameFormulas.formatCurrencyCompact(totalCropVal)})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        ownedCrops.forEach { (seed, qty) ->
                            JadeCard(contentPadding = PaddingValues(10.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "${seed.cropName} (x$qty)",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            RarityBadge(seed.rarity)
                                        }
                                        Text(
                                            text = "${GameFormulas.formatCurrencyCompact(seed.cropSellCopper)}/cái",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = jade.coinGold
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (seed.isHerb) {
                                            OutlinedButton(
                                                onClick = { onConsumeHerb(seed.cropId) },
                                                shape = RectangleShape,
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                border = BorderStroke(0.8.dp, jade.statusSuccess),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "Dùng (+${seed.qiBloodEatGain.toInt()} KH)",
                                                    color = jade.statusSuccess,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { onSellCrop(seed.cropId, 1) },
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            border = BorderStroke(0.8.dp, jade.borderBright)
                                        ) {
                                            Text("Bán 1", color = jade.accentText, fontSize = 11.sp)
                                        }
                                        Button(
                                            onClick = { onSellCrop(seed.cropId, qty) },
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = jade.glowStart,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        ) {
                                            Text("Bán hết", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = jade.borderSubtle, thickness = 0.8.dp)

                    // Hạt Giống Trong Kho
                    SectionHeader(
                        title = "Hạt Giống Trong Kho",
                        trailing = "${state.seeds.values.sum()} hạt"
                    )
                    if (ownedSeeds.isEmpty()) {
                        JadeCard(contentPadding = PaddingValues(12.dp), onClick = onGoToMarket) {
                            Text(
                                text = "Chưa còn hạt giống nào. Chạm để sang Thương Thị mua thêm.",
                                style = MaterialTheme.typography.bodySmall,
                                color = jade.inkMuted
                            )
                        }
                    } else {
                        ownedSeeds.forEach { (seed, qty) ->
                            JadeCard(contentPadding = PaddingValues(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(seed.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                            RarityBadge(seed.rarity)
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Đất C${seed.requiredSoilLevel} • ${GameFormulas.formatDuration(seed.growSeconds)} • Bán ${GameFormulas.formatCurrencyCompact(seed.cropSellCopper)}/cái",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = jade.inkMuted
                                        )
                                    }
                                    Text(
                                        text = "x$qty",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = jade.accentText
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RectangleShape,
                    border = BorderStroke(0.9.dp, jade.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đóng", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
