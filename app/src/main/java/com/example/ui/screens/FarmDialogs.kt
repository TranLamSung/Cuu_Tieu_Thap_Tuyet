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
import androidx.compose.material.icons.filled.Spa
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
    if (seed.qiBloodEatGain > 0.0) {
        parts += "Tu vi +${GameFormulas.formatDecimal(seed.qiBloodEatGain, 0)}"
    }
    val sb = seed.statBoost
    if (sb.strength > 0 && sb.strength == sb.vitality && sb.strength == sb.agility &&
        sb.strength == sb.spirit && sb.strength == sb.comprehension
    ) {
        parts += "Ngũ căn +${sb.strength}"
    } else {
        if (sb.strength > 0) parts += "SM +${sb.strength}"
        if (sb.vitality > 0) parts += "TC +${sb.vitality}"
        if (sb.agility > 0) parts += "TP +${sb.agility}"
        if (sb.spirit > 0) parts += "TT +${sb.spirit}"
        if (sb.comprehension > 0) parts += "NT +${sb.comprehension}"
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

@Composable
internal fun PlotDetailDialog(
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
    val nextLevel = (plot.soilLevel + 1).coerceAtMost(GameCatalog.MAX_SOIL_LEVEL)
    val upgradeCost = GameCatalog.soilUpgradeCost(plot.soilLevel)
    val canUpgrade = plot.unlocked && plot.soilLevel < GameCatalog.MAX_SOIL_LEVEL && state.totalCopper >= upgradeCost
    val tierVisual = soilTierVisual(plot.soilLevel, plot.unlocked)

    var showUpgradePreview by remember(plot.index, plot.soilLevel) { mutableStateOf(false) }
    val seedListState = rememberLazyListState()

    val availableSeeds = remember(state.seeds, plot.soilLevel) {
        GameCatalog.seeds
            .mapNotNull { seed ->
                val qty = state.seeds[seed.id] ?: 0
                if (qty > 0) seed to qty else null
            }
            .sortedWith(
                compareByDescending<Pair<SeedDef, Int>> { plot.soilLevel >= it.first.requiredSoilLevel }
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
                    // Header (tối giản — KHÔNG nút X)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (plot.unlocked) {
                                "Mẫu Đất ${plot.index + 1} • Cấp ${plot.soilLevel}/${GameCatalog.MAX_SOIL_LEVEL}"
                            } else {
                                "Mẫu Đất ${plot.index + 1} (Đang Khóa)"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (plot.unlocked) {
                            Surface(
                                color = tierVisual.outerColor.copy(alpha = 0.16f),
                                shape = RectangleShape,
                                border = BorderStroke(0.9.dp, tierVisual.outerColor)
                            ) {
                                Text(
                                    text = if (plot.soilLevel >= GameCatalog.MAX_SOIL_LEVEL) "TỬ KIM" else tierVisual.tierName.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        lineHeight = 13.sp
                                    ),
                                    color = if (tierVisual.isPurpleGold) Color(0xFFC084FC) else tierVisual.outerColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Tốc độ mọc: +$speedPct%  •  Sản lượng: +$yieldBonus",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        ),
                                        color = jade.statusSuccess
                                    )
                                }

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

                                    // Tooltip xem trước quyền lợi cấp tiếp theo
                                    AnimatedVisibility(visible = showUpgradePreview) {
                                        val nextSpeed = GameCatalog.soilSpeedBonusPercent(nextLevel)
                                        val nextYield = GameCatalog.soilYieldBonus(nextLevel)
                                        val unlockedSeed = GameCatalog.seedUnlockedAtSoilLevel(nextLevel)
                                        val nextTier = soilTierVisual(nextLevel, unlocked = true)
                                        val tierChanged = nextTier.tierName != tierVisual.tierName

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
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = "Quyền lợi khi lên Đất Cấp $nextLevel:",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = jade.coinGold
                                                )
                                                Text(
                                                    text = "• Tốc độ sinh trưởng: +$speedPct% ➔ +$nextSpeed% (+15%)",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.5.sp,
                                                        lineHeight = 14.5.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (nextYield > yieldBonus) {
                                                        "• Thưởng sản lượng: +$yieldBonus ➔ +$nextYield linh dược/ô"
                                                    } else {
                                                        "• Thưởng sản lượng: giữ +$yieldBonus (tăng tiếp ở mốc C4 / C7 / C10)"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.5.sp,
                                                        lineHeight = 14.5.sp
                                                    ),
                                                    color = if (nextYield > yieldBonus) jade.statusSuccess else jade.inkMuted
                                                )
                                                if (unlockedSeed != null) {
                                                    Text(
                                                        text = "• Mở khóa hạt giống: ${unlockedSeed.name} (${unlockedSeed.rarity.displayName}) — ${buildSeedEffectSummary(unlockedSeed)}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 10.5.sp,
                                                            lineHeight = 14.5.sp
                                                        ),
                                                        color = unlockedSeed.rarity.color
                                                    )
                                                }
                                                if (tierChanged) {
                                                    Text(
                                                        text = "• Đột phá sắc đất: chuyển viền ${nextTier.tierName}!",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.5.sp,
                                                            lineHeight = 14.5.sp
                                                        ),
                                                        color = jade.coinGold
                                                    )
                                                }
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
                            }
                        }

                        // Đang trồng / Đã chín / Danh sách chọn hạt giống có chiều cao cố định + thanh cuộn
                        if (planted != null) {
                            val prog = (plot.elapsedSeconds / planted.growSeconds).toFloat().coerceIn(0f, 1f)
                            val speedMult = GameCatalog.soilSpeedMultiplier(plot.soilLevel)
                            val remRealSec = ((planted.growSeconds - plot.elapsedSeconds) / speedMult).coerceAtLeast(0.0)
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
                                    Text(
                                        text = "Dược lực: ${buildSeedEffectSummary(planted)} • Dự thu ${planted.yieldMin + yieldBonus}–${planted.yieldMax + yieldBonus}",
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
                                            val canPlant = plot.soilLevel >= seed.requiredSoilLevel
                                            val effSec = seed.growSeconds / GameCatalog.soilSpeedMultiplier(plot.soilLevel)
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
                                                            text = if (canPlant) {
                                                                "Đất C${seed.requiredSoilLevel} • ${GameFormulas.formatDuration(effSec)} • Thu ${seed.yieldMin + yieldBonus}–${seed.yieldMax + yieldBonus}"
                                                            } else {
                                                                "Yêu cầu Đất Cấp ${seed.requiredSoilLevel} (hiện Cấp ${plot.soilLevel})"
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

// ==================== POPUP 2: KHO LINH DƯỢC (LỚN, CÓ SCROLL, KHÔNG BÁN NHANH, CHẠM NGOÀI TỰ ĐÓNG) ====================

private enum class WarehouseTab {
    CROPS,
    SEEDS
}

@Composable
internal fun FarmWarehouseDialog(
    state: GameState,
    onConsumeHerb: (String) -> Unit,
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
    val ownedSeeds = remember(state.seeds) {
        GameCatalog.seeds.mapNotNull { seed ->
            val qty = state.seeds[seed.id] ?: 0
            if (qty > 0) seed to qty else null
        }
    }
    val totalCrops = remember(ownedCrops) { ownedCrops.sumOf { it.second } }
    val totalSeeds = remember(ownedSeeds) { ownedSeeds.sumOf { it.second } }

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
                (maxHeight * 0.60f).coerceIn(270.dp, 470.dp)
            } else {
                370.dp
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
                    // Header (tối giản — chạm vùng tối bên ngoài để đóng)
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
                                text = "Kho Linh Dược",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.coinGold
                            )
                        }
                        Text(
                            text = "${totalCrops + totalSeeds} vật phẩm",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = 10.sp
                            ),
                            color = jade.inkMuted
                        )
                    }

                    // 2 tab vuông vức: Linh Dược (Sử dụng) | Hạt Giống
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WarehouseSwitchTab(
                            label = "Linh Dược ($totalCrops)",
                            selected = activeTab == WarehouseTab.CROPS,
                            onClick = { activeTab = WarehouseTab.CROPS },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("warehouse_tab_crops")
                        )
                        WarehouseSwitchTab(
                            label = "Hạt Giống ($totalSeeds)",
                            selected = activeTab == WarehouseTab.SEEDS,
                            onClick = { activeTab = WarehouseTab.SEEDS },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("warehouse_tab_seeds")
                        )
                    }

                    // Danh sách chiều cao cố định có thanh cuộn dọc
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(listViewportHeight)
                            .border(0.8.dp, jade.borderSubtle, RectangleShape)
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f), RectangleShape)
                    ) {
                        when (activeTab) {
                            WarehouseTab.CROPS -> {
                                if (ownedCrops.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Spa,
                                            contentDescription = null,
                                            tint = jade.inkMuted,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "Chưa có linh thảo / linh quả nào.",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Thu hoạch trên Linh Điền để cất giữ và dùng trực tiếp bồi bổ tu vi, hồi phục hoặc tăng căn cốt.",
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                            color = jade.inkMuted
                                        )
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
                                        items(ownedCrops, key = { it.first.cropId }) { (seed, qty) ->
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
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(2.5.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Text(
                                                                text = "${seed.cropName} (x$qty)",
                                                                style = MaterialTheme.typography.titleSmall.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 12.5.sp
                                                                ),
                                                                color = seed.rarity.color,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            RarityBadge(seed.rarity)
                                                        }
                                                        Text(
                                                            text = buildSeedEffectSummary(seed),
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = WuxiaMonoFamily,
                                                                fontSize = 10.sp,
                                                                lineHeight = 14.sp
                                                            ),
                                                            color = jade.statusSuccess,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                    Button(
                                                        onClick = { onConsumeHerb(seed.cropId) },
                                                        shape = RectangleShape,
                                                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = jade.glowStart,
                                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                                        ),
                                                        modifier = Modifier
                                                            .height(36.dp)
                                                            .testTag("use_crop_${seed.cropId}")
                                                    ) {
                                                        Text("Sử Dụng", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            WarehouseTab.SEEDS -> {
                                if (ownedSeeds.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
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
                                            text = "Kho hạt giống hiện đang trống.",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Ghé Thương Thị (Thanh Khê Thành) để mua 10 loại hạt giống theo cấp đất 1–10.",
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
                                        state = listState,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .sharpVerticalScrollbar(
                                                listState = listState,
                                                trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                                thumbColor = jade.borderBright.copy(alpha = 0.85f),
                                                width = 3.dp
                                            ),
                                        contentPadding = PaddingValues(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        items(ownedSeeds, key = { it.first.id }) { (seed, qty) ->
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
                                                                style = MaterialTheme.typography.titleSmall.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 12.2.sp
                                                                ),
                                                                color = seed.rarity.color,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            RarityBadge(seed.rarity)
                                                        }
                                                        Text(
                                                            text = "Đất C${seed.requiredSoilLevel}",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = WuxiaMonoFamily,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp
                                                            ),
                                                            color = jade.coinGold
                                                        )
                                                    }
                                                    Text(
                                                        text = "Mọc ${GameFormulas.formatDuration(seed.growSeconds)} • Thu ${seed.yieldMin}–${seed.yieldMax} ${seed.cropName}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = WuxiaMonoFamily,
                                                            fontSize = 9.5.sp,
                                                            lineHeight = 13.5.sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = buildSeedEffectSummary(seed),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 9.8.sp,
                                                            lineHeight = 13.5.sp
                                                        ),
                                                        color = jade.accentText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                        item {
                                            HorizontalDivider(
                                                color = jade.borderSubtle,
                                                thickness = 0.7.dp,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            )
                                            OutlinedButton(
                                                onClick = onGoToMarket,
                                                shape = RectangleShape,
                                                border = BorderStroke(0.85.dp, jade.borderBright),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Mua thêm hạt tại Thương Thị",
                                                    color = jade.accentText,
                                                    fontSize = 11.5.sp,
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
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaDisplayFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp
            ),
            color = if (selected) jade.coinGold else jade.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
