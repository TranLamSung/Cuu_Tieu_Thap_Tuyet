package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MartialArtDef
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.PermanentMasterySummary
import com.example.model.StatBlock
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

private enum class InsightTab(val label: String) {
    BAN_MENH("Bản Mệnh"),
    CONG_PHAP("Công Pháp"),
    VO_KY("Võ Kỹ"),
    BI_THUAT("Bí Thuật")
}

/**
 * Tab 1 [Tàng Kinh] — Hệ Cửu Tiêu Thập Tuyệt (Bản Mệnh + 9 Ô Chủ Tu: 3 Công Pháp, 4 Võ Kỹ, 2 Bí Thuật):
 * - Phần 1: Công Pháp Bản Mệnh (`Cửu Tiêu Thập Tuyệt Quyết` Bậc 1..9) + 9 Ô Chủ Tu
 * - Phần 2: Đài Tham Ngộ (4 tab: Bản Mệnh / Công Pháp / Võ Kỹ / Bí Thuật, tham ngộ từng cuốn 10 tầng)
 * - Phần 3: Truyền Thừa (thẻ tổng thuộc tính vĩnh viễn -> Popup Bộ Võ Học)
 */
@Composable
fun MartialArtsScreen(
    state: GameState,
    stats: ComputedStats,
    onEquipSlot: (String) -> Unit,
    onUnequipArt: (String) -> Unit,
    onUpgradeCoreMartial: () -> Unit,
    onThamNgo: (String) -> Unit,
    onGoToManualShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickingType by remember { mutableStateOf<MartialType?>(null) }
    var showHeritageDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(InsightTab.CONG_PHAP) }
    var focusedArtId by remember { mutableStateOf<String?>(null) }

    val coreActive = remember(state.majorRealm) { GameFormulas.isCoreBanMenhActive(state) }
    val permSummary = stats.permanentMasterySummary
    val totalEquippedCount = state.equippedCongPhapIds.size +
        state.equippedVoKyIds.size +
        state.equippedBiThuatIds.size

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 520.dp
        val isUltraTight = availH < 470.dp
        val isTight = availH < 550.dp

        val outerVertPad = if (isUltraTight) 2.dp else 4.dp
        val sectionGap = if (isUltraTight) 3.dp else if (isTight) 4.dp else 6.dp
        val headerGap = if (isUltraTight) 1.dp else 2.dp
        val slotRowHeight = when {
            isUltraTight -> 28.dp
            isTight -> 31.dp
            else -> 35.dp
        }
        val coreCardHeight = when {
            isUltraTight -> 40.dp
            isTight -> 44.dp
            else -> 48.dp
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = outerVertPad),
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {
            // ==================== PHẦN 1: BẢN MỆNH + 9 Ô VÕ HỌC ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Võ Học Tàng Kinh",
                    trailing = "$totalEquippedCount/9 Ô" + if (coreActive) " + Bản Mệnh" else "",
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))

                // Cửu Tiêu Thập Tuyệt Quyết (Bản Mệnh)
                CoreBanMenhCard(
                    state = state,
                    coreActive = coreActive,
                    isFocused = activeTab == InsightTab.BAN_MENH,
                    height = coreCardHeight,
                    compact = isTight,
                    onClick = {
                        activeTab = InsightTab.BAN_MENH
                        focusedArtId = GameCatalog.CORE_MARTIAL_ID
                    },
                    onUpgrade = onUpgradeCoreMartial
                )

                Spacer(Modifier.height(if (isUltraTight) 2.5.dp else 3.5.dp))

                // 3 Ô Công Pháp
                CompactSlotGroupRow(
                    groupLabel = "Công Pháp",
                    martialType = MartialType.CONG_PHAP,
                    maxSlots = GameCatalog.MAX_CONG_PHAP_SLOTS,
                    equippedIds = state.equippedCongPhapIds,
                    ownedMartialArts = state.ownedMartialArts,
                    focusedArtId = focusedArtId,
                    rowHeight = slotRowHeight,
                    compact = isTight,
                    onSelectFilled = { artId ->
                        activeTab = InsightTab.CONG_PHAP
                        focusedArtId = artId
                    },
                    onUnequip = onUnequipArt,
                    onClickEmpty = {
                        activeTab = InsightTab.CONG_PHAP
                        pickingType = MartialType.CONG_PHAP
                    },
                    modifier = Modifier.testTag("slots_cong_phap")
                )

                Spacer(Modifier.height(if (isUltraTight) 2.dp else 3.dp))

                // 4 Ô Võ Kỹ
                CompactSlotGroupRow(
                    groupLabel = "Võ Kỹ",
                    martialType = MartialType.VO_KY,
                    maxSlots = GameCatalog.MAX_VO_KY_SLOTS,
                    equippedIds = state.equippedVoKyIds,
                    ownedMartialArts = state.ownedMartialArts,
                    focusedArtId = focusedArtId,
                    rowHeight = slotRowHeight,
                    compact = isTight,
                    onSelectFilled = { artId ->
                        activeTab = InsightTab.VO_KY
                        focusedArtId = artId
                    },
                    onUnequip = onUnequipArt,
                    onClickEmpty = {
                        activeTab = InsightTab.VO_KY
                        pickingType = MartialType.VO_KY
                    },
                    modifier = Modifier.testTag("slots_vo_ky")
                )

                Spacer(Modifier.height(if (isUltraTight) 2.dp else 3.dp))

                // 2 Ô Bí Thuật
                CompactSlotGroupRow(
                    groupLabel = "Bí Thuật",
                    martialType = MartialType.BI_THUAT,
                    maxSlots = GameCatalog.MAX_BI_THUAT_SLOTS,
                    equippedIds = state.equippedBiThuatIds,
                    ownedMartialArts = state.ownedMartialArts,
                    focusedArtId = focusedArtId,
                    rowHeight = slotRowHeight,
                    compact = isTight,
                    onSelectFilled = { artId ->
                        activeTab = InsightTab.BI_THUAT
                        focusedArtId = artId
                    },
                    onUnequip = onUnequipArt,
                    onClickEmpty = {
                        activeTab = InsightTab.BI_THUAT
                        pickingType = MartialType.BI_THUAT
                    },
                    modifier = Modifier.testTag("slots_bi_thuat")
                )
            }

            // ==================== PHẦN 2: ĐÀI THAM NGỘ ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Đài Tham Ngộ",
                    trailing = "10 Tầng Thuần Thục",
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                InsightPavilionCard(
                    state = state,
                    stats = stats,
                    coreActive = coreActive,
                    selectedTab = activeTab,
                    focusedArtId = focusedArtId,
                    compact = isTight,
                    ultraCompact = isUltraTight,
                    onSelectTab = { newTab ->
                        activeTab = newTab
                        focusedArtId = when (newTab) {
                            InsightTab.BAN_MENH -> GameCatalog.CORE_MARTIAL_ID
                            InsightTab.CONG_PHAP -> state.equippedCongPhapIds.firstOrNull()
                            InsightTab.VO_KY -> state.equippedVoKyIds.firstOrNull()
                            InsightTab.BI_THUAT -> state.equippedBiThuatIds.firstOrNull()
                        }
                    },
                    onSelectFocusedArt = { focusedArtId = it },
                    onOpenPicker = {
                        val type = when (activeTab) {
                            InsightTab.CONG_PHAP -> MartialType.CONG_PHAP
                            InsightTab.VO_KY -> MartialType.VO_KY
                            InsightTab.BI_THUAT -> MartialType.BI_THUAT
                            InsightTab.BAN_MENH -> MartialType.CONG_PHAP
                        }
                        pickingType = type
                    },
                    onThamNgo = onThamNgo,
                    onGoToManualShop = onGoToManualShop
                )
            }

            // ==================== PHẦN 3: TRUYỀN THỪA ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Truyền Thừa",
                    trailing = "${permSummary.masteredArtIds.size}/${GameCatalog.martialArts.size} Viên Mãn",
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                PermanentAttributesSummaryBar(
                    summary = permSummary,
                    compact = isTight,
                    onClick = { showHeritageDialog = true }
                )
            }
        }
    }

    // Popup chọn bí tịch chủ tu
    pickingType?.let { targetType ->
        MartialSelectionPopup(
            targetType = targetType,
            state = state,
            onSelectManual = { artId ->
                onEquipSlot(artId)
                activeTab = when (targetType) {
                    MartialType.CONG_PHAP -> InsightTab.CONG_PHAP
                    MartialType.VO_KY -> InsightTab.VO_KY
                    MartialType.BI_THUAT -> InsightTab.BI_THUAT
                }
                focusedArtId = artId
                pickingType = null
            },
            onGoToShop = {
                pickingType = null
                onGoToManualShop()
            },
            onDismiss = { pickingType = null }
        )
    }

    // Popup chi tiết danh sách Bộ Võ Học (Truyền Thừa)
    if (showHeritageDialog) {
        MartialHeritageSetsDialog(
            state = state,
            permSummary = permSummary,
            onDismiss = { showHeritageDialog = false }
        )
    }
}

@Composable
private fun CompactMartialSectionHeader(
    title: String,
    trailing: String,
    compact: Boolean
) {
    val jade = JadeTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (compact) 0.5.dp else 1.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(if (compact) 11.dp else 13.dp)
                    .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 12.2.sp else 13.2.sp,
                    lineHeight = 15.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontSize = if (compact) 9.4.sp else 10.sp,
                lineHeight = 13.sp
            ),
            color = jade.accentText,
            maxLines = 1
        )
    }
}

// ==================== PHẦN 1 COMPONENTS ====================

@Composable
private fun CoreBanMenhCard(
    state: GameState,
    coreActive: Boolean,
    isFocused: Boolean,
    height: Dp,
    compact: Boolean,
    onClick: () -> Unit,
    onUpgrade: () -> Unit
) {
    val jade = JadeTheme.colors
    val coreDef = remember(state.coreMartialTier) {
        GameCatalog.coreMartialDefForTier(state.coreMartialTier)
    }
    val stage = GameFormulas.masteryStage(state.coreMartialMasteryXp)
    val upgradeCost = GameCatalog.coreMartialUpgradeCost(state.coreMartialTier)
    val canUpgradeTier = coreActive &&
        state.coreMartialTier < GameCatalog.MAX_CORE_MARTIAL_TIER &&
        state.totalCopper >= upgradeCost
    val accent = if (coreActive) jade.coinGold else jade.inkMuted
    val outerBorder = when {
        coreActive && isFocused -> jade.coinGold
        coreActive -> jade.coinGold.copy(alpha = 0.72f)
        else -> jade.borderSubtle
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.horizontalGradient(
                    if (coreActive) {
                        listOf(jade.cardElevated, jade.cardBottom)
                    } else {
                        listOf(jade.progressTrack.copy(alpha = 0.72f), MaterialTheme.colorScheme.surface)
                    }
                ),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = outerBorder,
                innerColor = outerBorder.copy(alpha = 0.25f),
                cornerAccentColor = accent,
                outerWidth = if (coreActive) 1.15.dp else 0.85.dp,
                inset = 2.dp,
                cornerLength = 5.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag("core_ban_menh_card")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (coreActive) Icons.Filled.AutoAwesome else Icons.Filled.Lock,
                contentDescription = "Cửu Tiêu Thập Tuyệt Quyết",
                tint = accent,
                modifier = Modifier.size(if (compact) 16.dp else 18.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = coreDef.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.4.sp else 12.2.sp,
                            lineHeight = 14.sp
                        ),
                        color = if (coreActive) jade.coinGold else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (coreActive) {
                        Text(
                            text = "Bậc ${state.coreMartialTier}/9",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.8.sp
                            ),
                            color = coreDef.rarity.color,
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = if (coreActive) {
                        "${coreDef.rarity.displayName} • ${stage.label} (${stage.percentTotal}%)"
                    } else {
                        "Mở khóa khi đột phá Minh Kình"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = if (compact) 8.6.sp else 9.2.sp,
                        lineHeight = 12.sp
                    ),
                    color = if (coreActive) jade.accentText else jade.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (coreActive) {
                if (state.coreMartialTier < GameCatalog.MAX_CORE_MARTIAL_TIER) {
                    Surface(
                        color = if (canUpgradeTier) jade.coinGold.copy(alpha = 0.20f) else jade.progressTrack,
                        shape = RectangleShape,
                        border = BorderStroke(
                            0.85.dp,
                            if (canUpgradeTier) jade.coinGold else jade.borderSubtle
                        ),
                        modifier = Modifier
                            .clickable(onClick = onUpgrade)
                            .testTag("upgrade_core_martial_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Upgrade,
                                contentDescription = "Tiến hóa Bản Mệnh",
                                tint = if (canUpgradeTier) jade.coinGold else jade.inkMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = GameFormulas.formatCurrencyCompact(upgradeCost),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = if (canUpgradeTier) jade.coinGold else jade.inkMuted,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Cửu Phẩm Đỉnh",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = jade.coinGold
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSlotGroupRow(
    groupLabel: String,
    martialType: MartialType,
    maxSlots: Int,
    equippedIds: List<String>,
    ownedMartialArts: Map<String, OwnedMartialArt>,
    focusedArtId: String?,
    rowHeight: Dp,
    compact: Boolean,
    onSelectFilled: (String) -> Unit,
    onUnequip: (String) -> Unit,
    onClickEmpty: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Column(
            modifier = Modifier.width(if (compact) 52.dp else 56.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = groupLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 9.sp else 9.6.sp,
                    lineHeight = 12.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = "${equippedIds.size}/$maxSlots",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = 8.4.sp,
                    lineHeight = 11.sp
                ),
                color = jade.accentText,
                maxLines = 1
            )
        }

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (slotIndex in 0 until maxSlots) {
                val artId = equippedIds.getOrNull(slotIndex)
                val def = artId?.let { GameCatalog.martialArtById(it) }
                val owned = artId?.let { ownedMartialArts[it] }
                val hasEquipped = def != null && owned != null
                val isFocused = artId != null && artId == focusedArtId

                CompactMartialCell(
                    def = def,
                    owned = owned,
                    isFocused = isFocused,
                    slotHeight = rowHeight,
                    compact = compact,
                    onClick = {
                        if (hasEquipped && artId != null) {
                            onSelectFilled(artId)
                        } else {
                            onClickEmpty()
                        }
                    },
                    onLongOrEmptyAction = {
                        if (hasEquipped && artId != null) onUnequip(artId) else onClickEmpty()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_${martialType.name.lowercase()}_$slotIndex")
                )
            }
        }
    }
}

@Composable
private fun CompactMartialCell(
    def: MartialArtDef?,
    owned: OwnedMartialArt?,
    isFocused: Boolean,
    slotHeight: Dp,
    compact: Boolean,
    onClick: () -> Unit,
    onLongOrEmptyAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val hasEquipped = def != null && owned != null
    val borderColor = when {
        hasEquipped && isFocused -> def.rarity.color
        hasEquipped -> def.rarity.color.copy(alpha = 0.65f)
        else -> jade.borderBright.copy(alpha = 0.30f)
    }

    Box(
        modifier = modifier
            .height(slotHeight)
            .background(
                if (hasEquipped) jade.cardElevated else jade.progressTrack.copy(alpha = 0.58f),
                RectangleShape
            )
            .border(
                width = if (hasEquipped && isFocused) 1.25.dp else 0.85.dp,
                color = borderColor,
                shape = RectangleShape
            )
            .clickable(onClick = onClick)
    ) {
        if (!hasEquipped) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Chọn bí tịch",
                    tint = jade.inkMuted.copy(alpha = 0.78f),
                    modifier = Modifier.size(13.dp)
                )
            }
        } else {
            val stage = GameFormulas.masteryStage(owned.masteryXp)
            val totalProgress = (owned.masteryXp / GameFormulas.MASTERY_MAX_XP).toFloat().coerceIn(0f, 1f)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(start = 4.dp, end = 2.dp, top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 8.4.sp else 9.sp,
                            lineHeight = 11.sp
                        ),
                        color = def.rarity.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clickable(onClick = onLongOrEmptyAction)
                            .testTag("unequip_${def.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tháo ${def.name}",
                            tint = jade.inkMuted,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(jade.progressTrack, RectangleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(totalProgress)
                            .fillMaxHeight()
                            .background(def.rarity.color, RectangleShape)
                    )
                }
            }
        }
    }
}

// ==================== PHẦN 2: ĐÀI THAM NGỘ ====================

@Composable
private fun InsightPavilionCard(
    state: GameState,
    stats: ComputedStats,
    coreActive: Boolean,
    selectedTab: InsightTab,
    focusedArtId: String?,
    compact: Boolean,
    ultraCompact: Boolean,
    onSelectTab: (InsightTab) -> Unit,
    onSelectFocusedArt: (String) -> Unit,
    onOpenPicker: () -> Unit,
    onThamNgo: (String) -> Unit,
    onGoToManualShop: () -> Unit
) {
    val jade = JadeTheme.colors
    val tabEquippedIds = remember(state, selectedTab) {
        when (selectedTab) {
            InsightTab.BAN_MENH -> if (coreActive) listOf(GameCatalog.CORE_MARTIAL_ID) else emptyList()
            InsightTab.CONG_PHAP -> state.equippedCongPhapIds
            InsightTab.VO_KY -> state.equippedVoKyIds
            InsightTab.BI_THUAT -> state.equippedBiThuatIds
        }
    }

    val activeId = when {
        selectedTab == InsightTab.BAN_MENH -> if (coreActive) GameCatalog.CORE_MARTIAL_ID else null
        focusedArtId != null && focusedArtId in tabEquippedIds -> focusedArtId
        else -> tabEquippedIds.firstOrNull()
    }

    val def: MartialArtDef? = when (activeId) {
        null -> null
        GameCatalog.CORE_MARTIAL_ID -> GameCatalog.coreMartialDefForTier(state.coreMartialTier)
        else -> GameCatalog.martialArtById(activeId)
    }
    val owned: OwnedMartialArt? = when (activeId) {
        null -> null
        GameCatalog.CORE_MARTIAL_ID -> OwnedMartialArt(GameCatalog.CORE_MARTIAL_ID, state.coreMartialMasteryXp)
        else -> state.ownedMartialArts[activeId]
    }
    val innerSpacing = if (ultraCompact) 2.5.dp else if (compact) 3.5.dp else 4.5.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(jade.cardElevated, MaterialTheme.colorScheme.surface)),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.75f),
                innerColor = jade.borderBright.copy(alpha = 0.25f),
                cornerAccentColor = jade.accentText,
                outerWidth = 1.1.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .padding(horizontal = 10.dp, vertical = if (ultraCompact) 4.dp else if (compact) 5.dp else 6.5.dp)
            .testTag("insight_pavilion")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(innerSpacing)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                InsightTab.entries.forEach { tab ->
                    InsightSwitchTab(
                        label = tab.label,
                        selected = selectedTab == tab,
                        compact = compact,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("insight_tab_${tab.name.lowercase()}")
                    )
                }
            }

            if (tabEquippedIds.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabEquippedIds.forEach { id ->
                        val itemDef = GameCatalog.martialArtById(id) ?: return@forEach
                        val isSel = id == activeId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSel) jade.softSky.copy(alpha = 0.75f) else jade.progressTrack.copy(alpha = 0.6f),
                                    RectangleShape
                                )
                                .border(
                                    0.7.dp,
                                    if (isSel) itemDef.rarity.color else jade.borderSubtle,
                                    RectangleShape
                                )
                                .clickable { onSelectFocusedArt(id) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = itemDef.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.8.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSel) itemDef.rarity.color else jade.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (def == null || owned == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(jade.progressTrack.copy(alpha = 0.55f), RectangleShape)
                        .border(0.8.dp, jade.borderSubtle, RectangleShape)
                        .padding(horizontal = 10.dp, vertical = if (compact) 8.dp else 11.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = jade.inkMuted,
                        modifier = Modifier.size(if (compact) 20.dp else 22.dp)
                    )
                    Text(
                        text = if (selectedTab == InsightTab.BAN_MENH) {
                            "Chưa khai mở Cửu Tiêu Thập Tuyệt Quyết"
                        } else {
                            "Chưa gắn ${selectedTab.label} vào ô chủ tu"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (selectedTab == InsightTab.BAN_MENH) {
                            "Cần đột phá cảnh giới Minh Kình để đánh thức Công Pháp Bản Mệnh."
                        } else {
                            "Chọn bí tịch ${selectedTab.label} đã mua để tham ngộ & luyện lên Tầng 10 Viên Mãn."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        ),
                        color = jade.inkMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (selectedTab != InsightTab.BAN_MENH) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            JadeGlowButton(
                                text = "Chọn Bí Tịch",
                                onClick = onOpenPicker,
                                minHeight = 40.dp,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .border(0.9.dp, jade.borderBright, RectangleShape)
                                    .clickable(onClick = onGoToManualShop)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tàng Thư Các",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = jade.accentText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else {
                val stage = GameFormulas.masteryStage(owned.masteryXp)
                val cost = GameCatalog.thamNgoCost(def.rarity)
                val xpPerClick = GameCatalog.THAM_NGO_BASE_XP * (1.0 + stats.total.ngoTinh * 0.015)
                val canAfford = state.totalCopper >= cost

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = def.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 13.5.sp else 14.5.sp,
                                lineHeight = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = def.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = if (compact) 10.4.sp else 11.sp,
                                lineHeight = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    RarityBadge(rarity = def.rarity)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(jade.softSky.copy(alpha = 0.45f), RectangleShape)
                        .border(0.7.dp, jade.borderBright.copy(alpha = 0.35f), RectangleShape)
                        .padding(horizontal = 7.dp, vertical = if (compact) 3.dp else 4.dp)
                ) {
                    Text(
                        text = "Thuộc tính: ${buildStatSummary(def.statBonus, def.baseCycleYield, def.hpRegenBonus, def.staminaRegenBonus)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 9.4.sp else 10.sp,
                            lineHeight = 13.sp
                        ),
                        color = jade.accentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(jade.progressTrack.copy(alpha = 0.65f), RectangleShape)
                        .border(0.7.dp, jade.borderSubtle, RectangleShape)
                        .padding(horizontal = 8.dp, vertical = if (compact) 3.dp else 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mốc kế tiếp:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 10.sp else 10.5.sp,
                            lineHeight = 14.sp
                        ),
                        color = jade.inkMuted
                    )
                    Text(
                        text = if (stage.nextStageLabel != null) {
                            "${stage.label} ➔ ${stage.nextStageLabel}"
                        } else {
                            "Tầng 10 • Thập Tuyệt Viên Mãn"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 10.8.sp else 11.8.sp,
                            lineHeight = 15.sp
                        ),
                        color = if (stage.isMastered) Color(0xFFB91C1C) else jade.accentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                MasteryStageProgressBar(
                    progress = (owned.masteryXp / GameFormulas.MASTERY_MAX_XP).toFloat().coerceIn(0f, 1f),
                    accentColor = def.rarity.color,
                    stageLabel = "${stage.label} (${stage.percentTotal}%)",
                    valueLabel = "${GameFormulas.formatDecimal(owned.masteryXp, 0)} / 1000",
                    height = if (ultraCompact) 15.dp else if (compact) 16.dp else 18.dp
                )

                JadeGlowButton(
                    text = if (stage.isMastered) "Đã Đạt Viên Mãn" else "Tham Ngộ",
                    subtitle = if (stage.isMastered) {
                        "Thuộc tính đã khắc cốt vĩnh viễn"
                    } else {
                        "Chi phí: ${GameFormulas.formatCurrencyCompact(cost)} • +${xpPerClick.roundToInt()} Thuần Thục"
                    },
                    icon = Icons.Filled.AutoAwesome,
                    enabled = !stage.isMastered && canAfford,
                    clickableWhenDimmed = !stage.isMastered,
                    onClick = { onThamNgo(def.id) },
                    minHeight = if (ultraCompact) 42.dp else 46.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tham_ngo_button")
                )
            }
        }
    }
}

@Composable
private fun InsightSwitchTab(
    label: String,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .height(if (compact) 23.dp else 26.dp)
            .background(
                color = if (selected) jade.glowStart.copy(alpha = 0.22f) else jade.progressTrack.copy(alpha = 0.65f),
                shape = RectangleShape
            )
            .border(
                width = if (selected) 1.15.dp else 0.75.dp,
                color = if (selected) jade.glowEnd else jade.borderBright.copy(alpha = 0.30f),
                shape = RectangleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaDisplayFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = if (compact) 10.2.sp else 11.sp,
                lineHeight = 14.sp
            ),
            color = if (selected) jade.accentText else jade.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================== PHẦN 3: THẺ TỔNG TRUYỀN THỪA ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PermanentAttributesSummaryBar(
    summary: PermanentMasterySummary,
    compact: Boolean,
    onClick: () -> Unit
) {
    val jade = JadeTheme.colors
    val hasAnyBonus = summary.masteredArtIds.isNotEmpty() || summary.completedSetIds.isNotEmpty()
    val hasCompletedSet = summary.completedSetIds.isNotEmpty()
    val badges = remember(summary) { buildPermanentStatBadges(summary) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .background(
                if (hasAnyBonus) jade.cardElevated else jade.progressTrack.copy(alpha = 0.60f),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = if (hasAnyBonus) jade.coinGold.copy(alpha = 0.78f) else jade.borderBright.copy(alpha = 0.42f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = if (hasAnyBonus) jade.coinGold else jade.borderBright,
                outerWidth = 1.05.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .semantics {
                contentDescription = "Tổng thuộc tính vĩnh viễn, ${summary.completedSetIds.size} trên ${GameCatalog.martialSets.size} bộ đủ. Chạm để xem chi tiết các bộ võ học."
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = if (compact) 4.dp else 6.dp)
            .testTag("permanent_stats_summary_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 3.dp)
            ) {
                Text(
                    text = "Tổng Thuộc Tính Vĩnh Viễn",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.4.sp else 12.2.sp,
                        lineHeight = 15.sp
                    ),
                    color = if (hasAnyBonus) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!hasAnyBonus || badges.isEmpty()) {
                    Text(
                        text = "Luyện lên Tầng 10 Viên Mãn để khắc cốt thuộc tính.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = if (compact) 10.sp else 10.5.sp,
                            lineHeight = 14.sp
                        ),
                        color = jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.5.dp)
                    ) {
                        badges.forEach { badgeText ->
                            Box(
                                modifier = Modifier
                                    .background(jade.softSky.copy(alpha = 0.65f), RectangleShape)
                                    .border(0.7.dp, jade.borderBright.copy(alpha = 0.50f), RectangleShape)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (compact) 8.4.sp else 9.sp,
                                        lineHeight = 12.sp
                                    ),
                                    color = jade.accentText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    color = if (hasCompletedSet) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(
                        0.85.dp,
                        if (hasCompletedSet) jade.coinGold else jade.borderBright.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = "${summary.completedSetIds.size}/${GameCatalog.martialSets.size} Đủ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp
                        ),
                        color = if (hasCompletedSet) jade.coinGold else jade.accentText,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (hasCompletedSet) jade.coinGold else jade.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

fun buildStatSummary(
    stats: StatBlock,
    cycleYield: Double? = null,
    hpRegen: Double = 0.0,
    stamRegen: Double = 0.0,
    maxHp: Double = 0.0,
    maxStam: Double = 0.0
): String {
    val parts = mutableListOf<String>()
    if (cycleYield != null) parts += "Chu thiên +${GameFormulas.formatDecimal(cycleYield, 1)}"
    if (stats.lucDao > 0) parts += "LĐ +${stats.lucDao}"
    if (stats.thePhach > 0) parts += "TPh +${stats.thePhach}"
    if (stats.thanPhap > 0) parts += "TP +${stats.thanPhap}"
    if (stats.canCo > 0) parts += "CC +${stats.canCo}"
    if (stats.ngoTinh > 0) parts += "NT +${stats.ngoTinh}"
    if (maxHp > 0) parts += "HP +${maxHp.toInt()}"
    if (maxStam > 0) parts += "TL +${maxStam.toInt()}"
    if (hpRegen > 0) parts += "Hồi HP +${GameFormulas.formatDecimal(hpRegen, 2)}/s"
    if (stamRegen > 0) parts += "Hồi TL +${GameFormulas.formatDecimal(stamRegen, 2)}/s"
    return parts.joinToString(" • ")
}
