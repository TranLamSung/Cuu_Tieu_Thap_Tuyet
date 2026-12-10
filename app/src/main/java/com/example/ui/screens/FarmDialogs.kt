package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.FarmPlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.SeedDef
import com.example.ui.components.CopperCoinIcon
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.GoldIngotIcon
import com.example.ui.components.RarityBadge
import com.example.ui.components.SilverIngotIcon
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily

internal data class SoilTierVisual(
    val outerColor: Color,
    val cornerAccent: Color,
    val borderWidth: Dp,
    val tierName: String,
    val isGold: Boolean = false,
    val isPurpleGold: Boolean = false
)

/**
 * 4-tier thick border styling by soil level (1–10):
 * - Cấp 1–3: Xanh lá nhạt
 * - Cấp 4–6: Xanh lá đậm
 * - Cấp 7–9: Vàng kim (Gold)
 * - Cấp 10: Tử kim (Tím kết hợp Hoàng kim)
 */
@Composable
internal fun soilTierVisual(soilLevel: Int, unlocked: Boolean): SoilTierVisual {
    val jade = JadeTheme.colors
    if (!unlocked) {
        val muted = jade.inkMuted.copy(alpha = 0.42f)
        return SoilTierVisual(
            outerColor = muted,
            cornerAccent = muted,
            borderWidth = 1.6.dp,
            tierName = "Chưa khai hoang"
        )
    }
    return when (soilLevel) {
        in 1..3 -> {
            val lightGreen = if (jade.isDark) Color(0xFF86EFAC) else Color(0xFF4ADE80)
            SoilTierVisual(
                outerColor = lightGreen,
                cornerAccent = lightGreen,
                borderWidth = 2.0.dp,
                tierName = "Xanh lá nhạt"
            )
        }
        in 4..6 -> {
            val darkGreen = if (jade.isDark) Color(0xFF059669) else Color(0xFF15803D)
            SoilTierVisual(
                outerColor = darkGreen,
                cornerAccent = if (jade.isDark) Color(0xFF34D399) else Color(0xFF166534),
                borderWidth = 2.2.dp,
                tierName = "Xanh lá đậm"
            )
        }
        in 7..9 -> {
            val gold = Color(0xFFEAB308)
            SoilTierVisual(
                outerColor = if (jade.isDark) gold else Color(0xFFD97706),
                cornerAccent = Color(0xFFFDE047),
                borderWidth = 2.5.dp,
                tierName = "Vàng kim",
                isGold = true
            )
        }
        else -> {
            SoilTierVisual(
                outerColor = Color(0xFF9333EA),
                cornerAccent = Color(0xFFFACC15),
                borderWidth = 2.6.dp,
                tierName = "Tử kim tối thượng",
                isPurpleGold = true
            )
        }
    }
}

internal fun purpleGoldBorderBrush(): Brush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF7E22CE),
        Color(0xFFFACC15),
        Color(0xFFA855F7),
        Color(0xFFFDE047),
        Color(0xFF6B21A8)
    )
)

internal fun buildSeedEffectSummary(seed: SeedDef): String {
    val parts = mutableListOf<String>()
    if (seed.restoreFullVitals) {
        parts += "Hồi đầy HP & TL"
    } else {
        if (seed.hpRestore > 0.0) parts += "HP +${seed.hpRestore.toInt()}"
        if (seed.staminaRestore > 0.0) parts += "TL +${seed.staminaRestore.toInt()}"
    }
    if (seed.satietyRestore > 0.0) {
        parts += "Độ No +${seed.satietyRestore.toInt()}"
    }
    if (seed.qiBloodEatGain > 0.0) {
        parts += "Tu vi +${GameFormulas.formatDecimal(seed.qiBloodEatGain, 0)}"
    }
    val sb = seed.statBoost
    if (sb.lucDao > 0.0 && sb.lucDao == sb.thePhach && sb.lucDao == sb.thanPhap &&
        sb.lucDao == sb.canCo && sb.lucDao == sb.ngoTinh
    ) {
        parts += "Ngũ căn +${GameFormulas.formatStatValue(sb.lucDao)}"
    } else {
        if (sb.lucDao > 0.0) parts += "LĐ +${GameFormulas.formatStatValue(sb.lucDao)}"
        if (sb.thePhach > 0.0) parts += "TPh +${GameFormulas.formatStatValue(sb.thePhach)}"
        if (sb.thanPhap > 0.0) parts += "TP +${GameFormulas.formatStatValue(sb.thanPhap)}"
        if (sb.canCo > 0.0) parts += "CC +${GameFormulas.formatStatValue(sb.canCo)}"
        if (sb.ngoTinh > 0.0) parts += "NT +${GameFormulas.formatStatValue(sb.ngoTinh)}"
    }
    return parts.joinToString(" • ")
}

/**
 * Compact inline currency row using real Gold / Silver / Copper ingot vector icons (1.000-base).
 */
@Composable
internal fun CompactCurrencyCostRow(
    copper: Long,
    textColor: Color,
    iconSize: Dp = 12.dp,
    fontSize: TextUnit = 11.5.sp
) {
    val gold = copper / 1_000_000L
    val silver = (copper % 1_000_000L) / 1_000L
    val remCopper = copper % 1_000L

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (gold > 0L) {
            Text(
                text = gold.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                maxLines = 1
            )
            GoldIngotIcon(size = iconSize)
        }
        if (silver > 0L) {
            Text(
                text = silver.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                maxLines = 1
            )
            SilverIngotIcon(size = iconSize)
        }
        if (remCopper > 0L || (gold == 0L && silver == 0L)) {
            Text(
                text = remCopper.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    fontFeatureSettings = "tnum"
                ),
                color = textColor,
                maxLines = 1
            )
            CopperCoinIcon(size = iconSize)
        }
    }
}

// ==================== POPUP 1: CHI TIẾT Ô ĐẤT (KHÔNG NÚT ĐÓNG / X, CHẠM NGOÀI TỰ ĐÓNG) ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlotDetailDialog(
    plot: FarmPlot,
    state: GameState,
    onUnlock: () -> Unit,
    onUpgradeSoil: () -> Unit,
    onWater: () -> Unit,
    onFertilize: (String) -> Unit,
    onPlantSeed: (String) -> Unit,
    onHarvest: () -> Unit,
    onGoToMarket: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val isUnified = state.isFarmUnifiedSpiritEye && plot.index == 0
    val planted = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
    val isReady = plot.unlocked && planted != null && plot.elapsedSeconds >= planted.growSeconds
    val speedPct = GameCatalog.soilSpeedBonusPercent(plot.soilLevel)
    val yieldBonus = GameCatalog.soilYieldBonus(plot.soilLevel)
    val totalYieldBonus = GameFormulas.effectivePlotHarvestYieldBonus(plot, isUnified)
    val effectiveSpeedMult = GameFormulas.effectivePlotSpeedMultiplier(plot, isUnified)
    val nextLevel = (plot.soilLevel + 1).coerceAtMost(GameCatalog.MAX_SOIL_LEVEL)
    val upgradeCost = GameCatalog.soilUpgradeCost(plot.soilLevel)
    val canUpgrade = plot.unlocked && plot.soilLevel < GameCatalog.MAX_SOIL_LEVEL && state.totalCopper >= upgradeCost
    val tierVisual = soilTierVisual(plot.soilLevel, plot.unlocked)
    val ownedFertilizers = remember(state.consumables) {
        GameCatalog.fertilizers.mapNotNull { fert ->
            val qty = state.consumables[fert.id] ?: 0
            if (qty > 0) fert to qty else null
        }
    }

    var showUpgradePreview by remember(plot.index, plot.soilLevel) { mutableStateOf(false) }
    val seedListState = rememberLazyListState()

    val availableSeeds = remember(state.seeds, plot.soilLevel, isUnified) {
        GameCatalog.seeds
            .mapNotNull { seed ->
                val qty = state.seeds[seed.id] ?: 0
                if (qty > 0) seed to qty else null
            }
            .sortedWith(
                compareByDescending<Pair<SeedDef, Int>> {
                    plot.soilLevel >= it.first.requiredSoilLevel && (!it.first.isImmortalHerb || isUnified)
                }
                    .thenBy { it.first.requiredSoilLevel }
            )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        // Clicking anywhere on the dark area outside the popup card dismisses it
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            val listViewportHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.48f).coerceIn(220.dp, 400.dp)
            } else {
                310.dp
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // absorb inside touches so they don't dismiss
                    )
                    .then(
                        if (tierVisual.isPurpleGold) {
                            Modifier.border(2.2.dp, purpleGoldBorderBrush(), RectangleShape)
                        } else {
                            Modifier.ancientDoubleFrame(
                                outerColor = if (plot.unlocked) tierVisual.outerColor else jade.borderBright,
                                innerColor = jade.borderBright.copy(alpha = 0.30f),
                                cornerAccentColor = if (tierVisual.isGold) tierVisual.cornerAccent else jade.coinGold,
                                outerWidth = 1.4.dp,
                                inset = 3.dp,
                                cornerLength = 9.dp
                            )
                        }
                    )
                    .testTag("plot_detail_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header 2 đầu: Trái = "Mẫu Đất X", Phải = "Cấp Y" (hoặc "Đang Khóa")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUnified) "Đại Linh Nhãn Duy Nhất" else "Mẫu Đất ${plot.index + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isUnified) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (plot.unlocked) "Cấp ${plot.soilLevel}" else "Đang Khóa",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (plot.unlocked) {
                                if (tierVisual.isPurpleGold) Color(0xFFC084FC) else tierVisual.outerColor
                            } else {
                                jade.inkMuted
                            },
                            maxLines = 1
                        )
                    }

                    if (isUnified) {
                        Text(
                            text = "Cửu Điền Quy Nhất: x3 Tốc độ • x9 Sản lượng • Trồng Tiên Thảo Tu Tiên",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = 10.sp
                            ),
                            color = jade.coinGold
                        )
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
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Mảnh linh điền hoang sơ cần khai phá để gieo trồng 10 bậc linh thảo — linh quả.",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Chi phí khai hoang:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = jade.inkMuted
                                    )
                                    CompactCurrencyCostRow(
                                        copper = cost,
                                        textColor = if (canUnlock) jade.coinGold else jade.statusDanger,
                                        iconSize = 13.dp,
                                        fontSize = 12.sp
                                    )
                                }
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
                                .height(46.dp)
                                .testTag("dialog_unlock_plot_${plot.index}")
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Khai Hoang Mẫu Đất", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // Khối thông số đất (ĐÃ XÓA dòng lặp "Linh khí đất: Cấp X/10") + nút nâng cấp tinh gọn & icon "!"
                        Surface(
                            color = jade.progressTrack,
                            shape = RectangleShape,
                            border = BorderStroke(0.9.dp, tierVisual.outerColor.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                if (plot.soilLevel < GameCatalog.MAX_SOIL_LEVEL) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Nút Nâng Cấp tinh gọn: "Cấp 2 (3 [Icon Bạc]) ↑"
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
                                                .weight(1f)
                                                .height(40.dp)
                                                .testTag("upgrade_soil_${plot.index}")
                                        ) {
                                            val btnTextColor = if (canUpgrade) Color(0xFF1E1B18) else jade.inkMuted
                                            Text(
                                                text = "Cấp $nextLevel (",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                ),
                                                color = btnTextColor,
                                                maxLines = 1
                                            )
                                            CompactCurrencyCostRow(
                                                copper = upgradeCost,
                                                textColor = btnTextColor,
                                                iconSize = 12.dp,
                                                fontSize = 11.5.sp
                                            )
                                            Text(
                                                text = ")",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                ),
                                                color = btnTextColor,
                                                maxLines = 1
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Filled.ArrowUpward,
                                                contentDescription = "Nâng lên cấp $nextLevel",
                                                tint = btnTextColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }

                                        // Icon dấu chấm than "!" xem trước quyền lợi nâng cấp
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(
                                                    if (showUpgradePreview) jade.coinGold.copy(alpha = 0.22f) else jade.cardElevated,
                                                    RectangleShape
                                                )
                                                .border(
                                                    width = if (showUpgradePreview) 1.2.dp else 0.9.dp,
                                                    color = if (showUpgradePreview) jade.coinGold else jade.borderBright,
                                                    shape = RectangleShape
                                                )
                                                .semantics {
                                                    contentDescription = "Xem trước quyền lợi nâng lên đất cấp $nextLevel"
                                                }
                                                .clickable(role = Role.Button) {
                                                    showUpgradePreview = !showUpgradePreview
                                                }
                                                .testTag("soil_upgrade_info_${plot.index}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PriorityHigh,
                                                contentDescription = null,
                                                tint = jade.coinGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // Tooltip xem trước quyền lợi cấp tiếp theo (tối giản 2 dòng)
                                    AnimatedVisibility(visible = showUpgradePreview) {
                                        val nextSpeed = GameCatalog.soilSpeedBonusPercent(nextLevel)
                                        val nextYield = GameCatalog.soilYieldBonus(nextLevel)

                                        Surface(
                                            color = jade.cardElevated,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.9.dp, jade.coinGold.copy(alpha = 0.72f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("soil_upgrade_tooltip")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(9.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = if (nextYield > yieldBonus) {
                                                        "Thưởng sản lượng: +$yieldBonus → +$nextYield"
                                                    } else {
                                                        "Thưởng sản lượng: +$nextYield"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = WuxiaMonoFamily,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp,
                                                        lineHeight = 15.sp
                                                    ),
                                                    color = jade.statusSuccess
                                                )
                                                Text(
                                                    text = "Tốc độ sinh trưởng: +$speedPct% → $nextSpeed%",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = WuxiaMonoFamily,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp,
                                                        lineHeight = 15.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Đã đạt cảnh giới Tử Kim tối thượng — mở khóa toàn bộ 10 loại linh thảo.",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            lineHeight = 14.5.sp
                                        ),
                                        color = jade.coinGold
                                    )
                                }

                                // Tưới nước & Bón phân trực tiếp cho ô đất này
                                HorizontalDivider(color = jade.borderSubtle, thickness = 0.6.dp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val activeFert = plot.fertilizerId?.takeIf { plot.isFertilized }?.let { GameCatalog.fertilizerById(it) }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = if (plot.isWatered) {
                                                "Độ ẩm: Đã tưới (${GameFormulas.formatDuration(plot.waterRemainingSec)}, +25% tốc độ)"
                                            } else {
                                                "Độ ẩm: Chưa tưới (+25% tốc độ khi tưới)"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 10.sp),
                                            color = if (plot.isWatered) Color(0xFF0284C7) else jade.inkMuted
                                        )
                                        Text(
                                            text = if (activeFert != null) {
                                                "Phân bón: ${activeFert.name} (${GameFormulas.formatDuration(plot.fertilizerRemainingSec)})"
                                            } else {
                                                "Phân bón: Chưa bón"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 10.sp),
                                            color = if (activeFert != null) jade.coinGold else jade.inkMuted
                                        )
                                    }
                                    val canWaterThis = !state.isDeceased && state.stamina >= GameCatalog.WATER_STAMINA_COST
                                    Button(
                                        onClick = onWater,
                                        enabled = canWaterThis,
                                        shape = RectangleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF0284C7),
                                            contentColor = Color.White,
                                            disabledContainerColor = jade.cardElevated,
                                            disabledContentColor = jade.inkMuted
                                        ),
                                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .height(34.dp)
                                            .testTag("water_plot_${plot.index}")
                                    ) {
                                        Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tưới (-2 TL)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }

                                if (ownedFertilizers.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ownedFertilizers.forEach { (fert, qty) ->
                                            val canUseFert = !state.isDeceased && state.majorRealm.order >= fert.minRealm.order
                                            OutlinedButton(
                                                onClick = { onFertilize(fert.id) },
                                                enabled = canUseFert,
                                                shape = RectangleShape,
                                                border = BorderStroke(0.8.dp, if (canUseFert) fert.rarity.color else jade.borderSubtle),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier
                                                    .height(28.dp)
                                                    .testTag("fertilize_plot_${plot.index}_${fert.id}")
                                            ) {
                                                Icon(Icons.Filled.Science, contentDescription = null, tint = fert.rarity.color, modifier = Modifier.size(12.dp))
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = "Bón ${fert.name} ($qty)",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = if (canUseFert) fert.rarity.color else jade.inkMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Đang trồng / Đã chín / Danh sách chọn hạt giống có chiều cao cố định + thanh cuộn
                        if (planted != null) {
                            val prog = (plot.elapsedSeconds / planted.growSeconds).toFloat().coerceIn(0f, 1f)
                            val remRealSec = ((planted.growSeconds - plot.elapsedSeconds) / effectiveSpeedMult).coerceAtLeast(0.0)
                            Surface(
                                color = jade.cardElevated,
                                shape = RectangleShape,
                                border = BorderStroke(1.dp, planted.rarity.color.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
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
                                            Icon(
                                                imageVector = Icons.Filled.Spa,
                                                contentDescription = null,
                                                tint = planted.rarity.color,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = planted.cropName,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = planted.rarity.color,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        RarityBadge(planted.rarity)
                                    }
                                    val yieldMult = if (isUnified) GameCatalog.UNIFIED_SPIRIT_EYE_YIELD_MULTIPLIER else 1
                                    val minOut = (planted.yieldMin + totalYieldBonus) * yieldMult
                                    val maxOut = (planted.yieldMax + totalYieldBonus) * yieldMult
                                    Text(
                                        text = "Dược lực: ${buildSeedEffectSummary(planted)} • Dự thu $minOut–$maxOut" +
                                            if (isUnified) " (x$yieldMult)" else "",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    GlowingProgressBar(
                                        progress = prog,
                                        startColor = if (isReady) jade.staminaStart else jade.glowStart,
                                        endColor = if (isReady) jade.staminaEnd else jade.glowEnd,
                                        height = 18.dp,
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
                                                .height(44.dp)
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Chọn Hạt Giống Để Gieo",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${availableSeeds.sumOf { it.second }} hạt",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontSize = 10.sp
                                    ),
                                    color = jade.accentText
                                )
                            }

                            // Vùng danh sách chiều cao cố định có thanh cuộn dọc
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(listViewportHeight)
                                    .border(0.8.dp, jade.borderSubtle, RectangleShape)
                                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f), RectangleShape)
                            ) {
                                if (availableSeeds.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Eco,
                                            contentDescription = null,
                                            tint = jade.inkMuted,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "Kho hiện không còn hạt giống nào.",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Hãy ghé Thương Thị (Thanh Khê Thành) để mua thêm 10 loại hạt giống linh thảo.",
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                            color = jade.inkMuted
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        OutlinedButton(
                                            onClick = onGoToMarket,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.95.dp, jade.borderBright),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Đến Thương Thị", color = jade.accentText, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        state = seedListState,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .sharpVerticalScrollbar(
                                                listState = seedListState,
                                                trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                                thumbColor = jade.borderBright.copy(alpha = 0.85f),
                                                width = 3.dp
                                            ),
                                        contentPadding = PaddingValues(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        items(availableSeeds, key = { it.first.id }) { (seed, qty) ->
                                            val needsUnified = seed.isImmortalHerb && !isUnified
                                            val canPlant = plot.soilLevel >= seed.requiredSoilLevel && !needsUnified
                                            val effSec = seed.growSeconds / effectiveSpeedMult
                                            val yieldMult = if (isUnified) GameCatalog.UNIFIED_SPIRIT_EYE_YIELD_MULTIPLIER else 1
                                            val minOut = (seed.yieldMin + totalYieldBonus) * yieldMult
                                            val maxOut = (seed.yieldMax + totalYieldBonus) * yieldMult
                                            Surface(
                                                color = if (canPlant) jade.cardElevated else jade.progressTrack.copy(alpha = 0.55f),
                                                shape = RectangleShape,
                                                border = BorderStroke(
                                                    width = if (canPlant) 0.95.dp else 0.7.dp,
                                                    color = if (canPlant) seed.rarity.color.copy(alpha = 0.72f) else jade.inkMuted.copy(alpha = 0.30f)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable(enabled = canPlant) { onPlantSeed(seed.id) }
                                                    .testTag("pick_seed_${seed.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Text(
                                                                text = "${seed.name} (x$qty)",
                                                                style = MaterialTheme.typography.titleSmall.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 12.5.sp
                                                                ),
                                                                color = if (canPlant) seed.rarity.color else jade.inkMuted,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            RarityBadge(seed.rarity)
                                                        }
                                                        Text(
                                                            text = buildSeedEffectSummary(seed),
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 9.8.sp,
                                                                lineHeight = 13.5.sp
                                                            ),
                                                            color = if (canPlant) jade.accentText else jade.inkMuted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = when {
                                                                needsUnified -> "Cần Cửu Điền Quy Nhất (Đại Linh Nhãn)"
                                                                canPlant -> "Đất C${seed.requiredSoilLevel} • ${GameFormulas.formatDuration(effSec)} • Thu $minOut–$maxOut"
                                                                else -> "Yêu cầu Đất Cấp ${seed.requiredSoilLevel} (hiện Cấp ${plot.soilLevel})"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = WuxiaMonoFamily,
                                                                fontSize = 9.5.sp,
                                                                lineHeight = 13.sp
                                                            ),
                                                            color = if (canPlant) MaterialTheme.colorScheme.onSurfaceVariant else jade.statusDanger,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                    Surface(
                                                        color = if (canPlant) jade.glowStart.copy(alpha = 0.18f) else jade.progressTrack,
                                                        shape = RectangleShape,
                                                        border = BorderStroke(
                                                            0.85.dp,
                                                            if (canPlant) jade.glowEnd else jade.borderSubtle
                                                        )
                                                    ) {
                                                        Text(
                                                            text = if (canPlant) "Gieo" else "Khóa",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.5.sp
                                                            ),
                                                            color = if (canPlant) jade.accentText else jade.inkMuted,
                                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== POPUP 2: KHO LINH DƯỢC & HÀNH TRANG ĐA TAB ====================

private enum class WarehouseTab(val label: String) {
    ALL("Tất cả"),
    CROPS("Dược Thảo"),
    FOODS("Lương Thực"),
    PILLS("Đan Dược"),
    SEEDS("Hạt & Phân"),
    MANUALS("Bí Tịch")
}

@Composable
internal fun FarmWarehouseDialog(
    state: GameState,
    onConsumeHerb: (String) -> Unit,
    onUseConsumable: (String) -> Unit,
    onUseFood: (String) -> Unit,
    onGoToMarket: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    var activeTab by remember { mutableStateOf(WarehouseTab.CROPS) }
    val listState = rememberLazyListState()

    val ownedCrops = remember(state.crops) {
        GameCatalog.seeds.mapNotNull { seed ->
            val qty = state.crops[seed.cropId] ?: 0
            if (qty > 0) seed to qty else null
        }
    }
    val ownedFoods = remember(state.foods) {
        GameCatalog.foods.mapNotNull { food ->
            val qty = state.foods[food.id] ?: 0
            if (qty > 0) food to qty else null
        }
    }
    val ownedIngredients = remember(state.rawIngredients) {
        GameCatalog.cookingIngredients.mapNotNull { ing ->
            val qty = state.rawIngredients[ing.id] ?: 0
            if (qty > 0) ing to qty else null
        }
    }
    val ownedPills = remember(state.consumables) {
        GameCatalog.consumables.mapNotNull { cons ->
            val qty = state.consumables[cons.id] ?: 0
            if (qty > 0) cons to qty else null
        }
    }
    val ownedFertilizers = remember(state.consumables) {
        GameCatalog.fertilizers.mapNotNull { fert ->
            val qty = state.consumables[fert.id] ?: 0
            if (qty > 0) fert to qty else null
        }
    }
    val ownedSeeds = remember(state.seeds) {
        GameCatalog.seeds.mapNotNull { seed ->
            val qty = state.seeds[seed.id] ?: 0
            if (qty > 0) seed to qty else null
        }
    }
    val ownedManuals = remember(state.ownedMartialArts) {
        state.ownedMartialArts.keys.mapNotNull { id ->
            val def = GameCatalog.martialArtById(id)
            val owned = state.ownedMartialArts[id]
            if (def != null && owned != null) def to owned else null
        }
    }

    val totalCrops = remember(ownedCrops) { ownedCrops.sumOf { it.second } }
    val totalFoods = remember(ownedFoods, ownedIngredients) {
        ownedFoods.sumOf { it.second } + ownedIngredients.sumOf { it.second }
    }
    val totalPills = remember(ownedPills) { ownedPills.sumOf { it.second } }
    val totalSeedsAndFert = remember(ownedSeeds, ownedFertilizers, state.ownedKhaiMachItemIds) {
        ownedSeeds.sumOf { it.second } + ownedFertilizers.sumOf { it.second } + state.ownedKhaiMachItemIds.size
    }
    val totalAll = totalCrops + totalFoods + totalPills + totalSeedsAndFert + ownedManuals.size

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            val listViewportHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.58f).coerceIn(260.dp, 460.dp)
            } else {
                360.dp
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.coinGold.copy(alpha = 0.85f),
                        innerColor = jade.borderBright.copy(alpha = 0.35f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.25.dp,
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = null,
                                tint = jade.coinGold,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = "Kho & Hành Trang",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.coinGold
                            )
                        }
                        Text(
                            text = "$totalAll món",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = 10.sp
                            ),
                            color = jade.inkMuted
                        )
                    }

                    // 6 tab cuộn ngang
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(WarehouseTab.entries) { tab ->
                            val count = when (tab) {
                                WarehouseTab.ALL -> totalAll
                                WarehouseTab.CROPS -> totalCrops
                                WarehouseTab.FOODS -> totalFoods
                                WarehouseTab.PILLS -> totalPills
                                WarehouseTab.SEEDS -> totalSeedsAndFert
                                WarehouseTab.MANUALS -> ownedManuals.size
                            }
                            val tag = when (tab) {
                                WarehouseTab.CROPS -> "warehouse_tab_crops"
                                WarehouseTab.SEEDS -> "warehouse_tab_seeds"
                                else -> "warehouse_tab_${tab.name.lowercase()}"
                            }
                            WarehouseSwitchTab(
                                label = "${tab.label} ($count)",
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                modifier = Modifier
                                    .padding(horizontal = 0.dp)
                                    .testTag(tag)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(listViewportHeight)
                            .border(0.8.dp, jade.borderSubtle, RectangleShape)
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f), RectangleShape)
                    ) {
                        val showCrops = activeTab == WarehouseTab.ALL || activeTab == WarehouseTab.CROPS
                        val showFoods = activeTab == WarehouseTab.ALL || activeTab == WarehouseTab.FOODS
                        val showPills = activeTab == WarehouseTab.ALL || activeTab == WarehouseTab.PILLS
                        val showSeeds = activeTab == WarehouseTab.ALL || activeTab == WarehouseTab.SEEDS
                        val showManuals = activeTab == WarehouseTab.ALL || activeTab == WarehouseTab.MANUALS

                        val hasAnyVisible = (showCrops && ownedCrops.isNotEmpty()) ||
                            (showFoods && (ownedFoods.isNotEmpty() || ownedIngredients.isNotEmpty())) ||
                            (showPills && ownedPills.isNotEmpty()) ||
                            (showSeeds && (ownedSeeds.isNotEmpty() || ownedFertilizers.isNotEmpty() || state.ownedKhaiMachItemIds.isNotEmpty())) ||
                            (showManuals && ownedManuals.isNotEmpty())

                        if (!hasAnyVisible) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = when (activeTab) {
                                        WarehouseTab.FOODS -> Icons.Filled.Restaurant
                                        WarehouseTab.PILLS -> Icons.Filled.Medication
                                        WarehouseTab.MANUALS -> Icons.Filled.MenuBook
                                        else -> Icons.Filled.Spa
                                    },
                                    contentDescription = null,
                                    tint = jade.inkMuted,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Chưa có vật phẩm trong mục ${activeTab.label}.",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Thu hoạch Linh Điền hoặc ghé Thương Thị / Đan Dược Đường / Tửu Quán để bổ sung.",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                    color = jade.inkMuted
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onGoToMarket,
                                    shape = RectangleShape,
                                    border = BorderStroke(0.95.dp, jade.borderBright)
                                ) {
                                    Text("Đến Thương Thị", color = jade.accentText, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .sharpVerticalScrollbar(
                                        listState = listState,
                                        trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                        thumbColor = jade.coinGold.copy(alpha = 0.85f),
                                        width = 3.dp
                                    ),
                                contentPadding = PaddingValues(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (showCrops) {
                                    items(ownedCrops, key = { "crop_${it.first.cropId}" }) { (seed, qty) ->
                                        Surface(
                                            color = jade.cardElevated,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.9.dp, seed.rarity.color.copy(alpha = 0.62f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                        Text(
                                                            text = "${seed.cropName} (x$qty)",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                                                            color = seed.rarity.color,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        RarityBadge(seed.rarity)
                                                    }
                                                    Text(
                                                        text = buildSeedEffectSummary(seed),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 10.sp),
                                                        color = jade.statusSuccess,
                                                        maxLines = 2
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Button(
                                                    onClick = { onConsumeHerb(seed.cropId) },
                                                    shape = RectangleShape,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = jade.glowStart, contentColor = jade.onGlowText),
                                                    modifier = Modifier
                                                        .height(34.dp)
                                                        .testTag("use_crop_${seed.cropId}")
                                                ) {
                                                    Text("Sử Dụng", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (showFoods) {
                                    items(ownedFoods, key = { "food_${it.first.id}" }) { (food, qty) ->
                                        val sat = GameFormulas.effectiveFoodSatietyRestore(food)
                                        Surface(
                                            color = jade.cardElevated,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.9.dp, Color(0xFFD97706).copy(alpha = 0.6f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        text = "${food.name} (x$qty)",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                                                        color = Color(0xFFD97706)
                                                    )
                                                    Text(
                                                        text = "HP +${food.hpRestore.toInt()} • TL +${food.staminaRestore.toInt()} • No +${sat.toInt()}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 10.sp),
                                                        color = jade.statusSuccess
                                                    )
                                                }
                                                Button(
                                                    onClick = { onUseFood(food.id) },
                                                    shape = RectangleShape,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706), contentColor = Color.White),
                                                    modifier = Modifier
                                                        .height(34.dp)
                                                        .testTag("warehouse_use_food_${food.id}")
                                                ) {
                                                    Text("Dùng", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }

                                    items(ownedIngredients, key = { "ing_${it.first.id}" }) { (ing, qty) ->
                                        Surface(
                                            color = jade.progressTrack,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.8.dp, ing.rarity.color.copy(alpha = 0.5f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${ing.name} (x$qty)",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                                        color = ing.rarity.color
                                                    )
                                                    Text(
                                                        text = "Nguyên liệu Bếp Lửa Tiểu Viện",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = jade.inkMuted
                                                    )
                                                }
                                                RarityBadge(ing.rarity)
                                            }
                                        }
                                    }
                                }

                                if (showPills) {
                                    items(ownedPills, key = { "pill_${it.first.id}" }) { (cons, qty) ->
                                        Surface(
                                            color = jade.cardElevated,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.9.dp, cons.rarity.color.copy(alpha = 0.65f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                        Text(
                                                            text = "${cons.name} (x$qty)",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                                                            color = cons.rarity.color,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        RarityBadge(cons.rarity)
                                                    }
                                                    Text(
                                                        text = cons.description,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Button(
                                                    onClick = { onUseConsumable(cons.id) },
                                                    shape = RectangleShape,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = jade.glowStart, contentColor = jade.onGlowText),
                                                    modifier = Modifier
                                                        .height(34.dp)
                                                        .testTag("warehouse_use_pill_${cons.id}")
                                                ) {
                                                    Text("Sử Dụng", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (showSeeds) {
                                    items(ownedFertilizers, key = { "fert_${it.first.id}" }) { (fert, qty) ->
                                        Surface(
                                            color = jade.cardElevated,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.85.dp, fert.rarity.color.copy(alpha = 0.65f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(
                                                        text = "${fert.name} (x$qty)",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.2.sp),
                                                        color = fert.rarity.color
                                                    )
                                                    RarityBadge(fert.rarity)
                                                }
                                                Text(
                                                    text = "+${fert.speedBonusPct.toInt()}% tốc độ, +${fert.yieldBonus} sản lượng (${GameFormulas.formatDuration(fert.durationSec)}) • Chạm vào ô đất để bón",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 9.8.sp),
                                                    color = jade.statusSuccess
                                                )
                                            }
                                        }
                                    }

                                    items(ownedSeeds, key = { "seed_${it.first.id}" }) { (seed, qty) ->
                                        Surface(
                                            color = jade.progressTrack,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.8.dp, seed.rarity.color.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = "${seed.name} (x$qty)",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.2.sp),
                                                            color = seed.rarity.color,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        RarityBadge(seed.rarity)
                                                    }
                                                    Text(
                                                        text = "Đất C${seed.requiredSoilLevel}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                                        color = jade.coinGold
                                                    )
                                                }
                                                Text(
                                                    text = "Mọc ${GameFormulas.formatDuration(seed.growSeconds)} • Thu ${seed.yieldMin}–${seed.yieldMax} ${seed.cropName}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 9.5.sp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    items(state.ownedKhaiMachItemIds.toList(), key = { "km_$it" }) { kmId ->
                                        val km = GameCatalog.khaiMachItemById(kmId)
                                        if (km != null) {
                                            Surface(
                                                color = jade.cardElevated,
                                                shape = RectangleShape,
                                                border = BorderStroke(0.8.dp, km.rarity.color.copy(alpha = 0.6f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                    Text(
                                                        text = "${km.name} (Vật phẩm Khai Mạch)",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                                        color = km.rarity.color
                                                    )
                                                    Text(text = km.description, style = MaterialTheme.typography.labelSmall, color = jade.inkMuted)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (showManuals) {
                                    items(ownedManuals, key = { "manual_${it.first.id}" }) { (def, owned) ->
                                        val stage = GameFormulas.masteryStage(owned.masteryXp)
                                        Surface(
                                            color = jade.progressTrack,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.8.dp, def.rarity.color.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${def.name} (${def.type.displayName})",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.2.sp),
                                                        color = def.rarity.color
                                                    )
                                                    Text(
                                                        text = "${stage.label} (${stage.percentTotal}%) • Cảnh giới tối đa: ${def.grade.maxRealm.displayName}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 9.8.sp),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                RarityBadge(def.rarity)
                                            }
                                        }
                                    }
                                }

                                item {
                                    HorizontalDivider(color = jade.borderSubtle, thickness = 0.7.dp, modifier = Modifier.padding(vertical = 2.dp))
                                    OutlinedButton(
                                        onClick = onGoToMarket,
                                        shape = RectangleShape,
                                        border = BorderStroke(0.85.dp, jade.borderBright),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Đến Thương Thị mua Hạt Giống, Nguyên Liệu & Phân Bón",
                                            color = jade.accentText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarehouseSwitchTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .height(31.dp)
            .background(
                color = if (selected) jade.coinGold.copy(alpha = 0.18f) else jade.progressTrack.copy(alpha = 0.65f),
                shape = RectangleShape
            )
            .border(
                width = if (selected) 1.15.dp else 0.8.dp,
                color = if (selected) jade.coinGold else jade.borderBright.copy(alpha = 0.32f),
                shape = RectangleShape
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaDisplayFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            ),
            color = if (selected) jade.coinGold else jade.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
