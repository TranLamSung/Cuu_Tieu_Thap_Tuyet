package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MartialArtDef
import com.example.model.MartialSetDef
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.PermanentMasterySummary
import com.example.model.StatBlock
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

/**
 * Tab 1 [Tàng Kinh] — Cổ phong vuông vức (không bo tròn):
 * - Phần 1: Võ Học Đang Tu Luyện (2 ô ngang 50%-50%: Tâm Pháp Chủ Tu & Võ Kỹ Chủ Tu + Popup chọn bí tịch)
 * - Phần 2: Đài Tham Ngộ (chuyển tab Tâm Pháp / Võ Kỹ, mốc đột phá tiếp theo, nút Tham Ngộ)
 * - Phần 3: Truyền Thừa & Bí Tịch Viên Mãn (Thanh tổng hợp thuộc tính vĩnh viễn + Danh sách Bộ Võ Học)
 */
@Composable
fun MartialArtsScreen(
    state: GameState,
    stats: ComputedStats,
    onEquipSlot: (String) -> Unit,
    onUnequipSlot: (MartialType) -> Unit,
    onThamNgo: (String) -> Unit,
    onGoToManualShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var pickingType by remember { mutableStateOf<MartialType?>(null) }
    var activeInsightTab by remember { mutableStateOf(MartialType.CONG_PHAP) }

    val activeCongPhapId = state.equippedCongPhapIds.firstOrNull()
    val activeVoKyId = state.equippedVoKyIds.firstOrNull()
    val permSummary = stats.permanentMasterySummary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ==================== PHẦN 1: VÕ HỌC ĐANG TU LUYỆN (50% - 50%) ====================
        item {
            SectionHeader(
                title = "Võ Học Đang Tu Luyện",
                trailing = "2 Ô Chủ Tu"
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ActiveCultivationSquareSlot(
                    slotTitle = "Tâm Pháp Chủ Tu",
                    martialType = MartialType.CONG_PHAP,
                    artId = activeCongPhapId,
                    owned = activeCongPhapId?.let { state.ownedMartialArts[it] },
                    isFocused = activeInsightTab == MartialType.CONG_PHAP,
                    onClickSlot = {
                        activeInsightTab = MartialType.CONG_PHAP
                        pickingType = MartialType.CONG_PHAP
                    },
                    onUnequip = { onUnequipSlot(MartialType.CONG_PHAP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_tam_phap")
                )

                ActiveCultivationSquareSlot(
                    slotTitle = "Võ Kỹ Chủ Tu",
                    martialType = MartialType.VO_KY,
                    artId = activeVoKyId,
                    owned = activeVoKyId?.let { state.ownedMartialArts[it] },
                    isFocused = activeInsightTab == MartialType.VO_KY,
                    onClickSlot = {
                        activeInsightTab = MartialType.VO_KY
                        pickingType = MartialType.VO_KY
                    },
                    onUnequip = { onUnequipSlot(MartialType.VO_KY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("slot_vo_ky")
                )
            }
        }

        // ==================== PHẦN 2: ĐÀI THAM NGỘ ====================
        item {
            SectionHeader(
                title = "Đài Tham Ngộ",
                trailing = "Lĩnh Ngộ Thuần Thục"
            )
            Spacer(Modifier.height(4.dp))
            InsightPavilionCard(
                state = state,
                stats = stats,
                selectedTab = activeInsightTab,
                onSelectTab = { activeInsightTab = it },
                onOpenPicker = { pickingType = activeInsightTab },
                onThamNgo = onThamNgo,
                onGoToManualShop = onGoToManualShop
            )
        }

        // ==================== PHẦN 3: TRUYỀN THỪA & BÍ TỊCH VIÊN MÃN ====================
        item {
            SectionHeader(
                title = "Truyền Thừa & Bí Tịch Viên Mãn",
                trailing = "${permSummary.masteredArtIds.size}/${GameCatalog.martialArts.size} Viên Mãn"
            )
            Spacer(Modifier.height(4.dp))
            PermanentAttributesSummaryBar(summary = permSummary)
        }

        items(GameCatalog.martialSets, key = { it.id }) { setDef ->
            MartialSetCard(
                setDef = setDef,
                state = state,
                permSummary = permSummary
            )
        }

        item { Spacer(Modifier.height(10.dp)) }
    }

    // ==================== POPUP CHỌN BÍ TỊCH (KHUNG VUÔNG CỔ ĐIỂN) ====================
    pickingType?.let { targetType ->
        MartialSelectionPopup(
            targetType = targetType,
            state = state,
            onSelectManual = { artId ->
                onEquipSlot(artId)
                activeInsightTab = targetType
                pickingType = null
            },
            onGoToShop = {
                pickingType = null
                onGoToManualShop()
            },
            onDismiss = { pickingType = null }
        )
    }
}

// ==================== PHẦN 1 COMPONENTS ====================

@Composable
private fun ActiveCultivationSquareSlot(
    slotTitle: String,
    martialType: MartialType,
    artId: String?,
    owned: OwnedMartialArt?,
    isFocused: Boolean,
    onClickSlot: () -> Unit,
    onUnequip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val def = artId?.let { GameCatalog.martialArtById(it) }
    val hasEquipped = def != null && owned != null

    val outerBorder = when {
        hasEquipped && isFocused -> def.rarity.color
        hasEquipped -> def.rarity.color.copy(alpha = 0.65f)
        isFocused -> jade.borderBright
        else -> jade.borderBright.copy(alpha = 0.35f)
    }

    val bgBrush = if (hasEquipped) {
        Brush.verticalGradient(listOf(jade.cardElevated, MaterialTheme.colorScheme.surface))
    } else {
        Brush.verticalGradient(listOf(jade.progressTrack.copy(alpha = 0.72f), MaterialTheme.colorScheme.surface))
    }

    Box(
        modifier = modifier
            .height(144.dp)
            .background(bgBrush, RectangleShape)
            .ancientDoubleFrame(
                outerColor = outerBorder,
                innerColor = outerBorder.copy(alpha = 0.28f),
                cornerAccentColor = if (hasEquipped) def.rarity.color else jade.accentText,
                outerWidth = if (hasEquipped) 1.2.dp else 0.9.dp,
                inset = 3.dp,
                cornerLength = 7.dp
            )
            .clickable(onClick = onClickSlot)
    ) {
        if (!hasEquipped) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = slotTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.accentText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .border(1.dp, jade.borderBright.copy(alpha = 0.55f), RectangleShape)
                        .background(jade.softSky.copy(alpha = 0.45f), RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Chọn $slotTitle",
                        tint = jade.accentText,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                val unmasteredCount = stateCountHint(martialType)
                Text(
                    text = unmasteredCount,
                    style = MaterialTheme.typography.labelSmall,
                    color = jade.inkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        } else {
            val stage = GameFormulas.masteryStage(owned.masteryXp)
            val totalProgress = (owned.masteryXp / GameFormulas.MASTERY_MAX_XP).toFloat().coerceIn(0f, 1f)

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top bar: Slot title + small [×] button at top-right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 9.dp, end = 6.dp, top = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = slotTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp
                        ),
                        color = jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(jade.progressTrack.copy(alpha = 0.85f), RectangleShape)
                            .border(0.8.dp, jade.borderBright.copy(alpha = 0.55f), RectangleShape)
                            .clickable(onClick = onUnequip)
                            .testTag("unequip_${martialType.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tháo ${def.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                // Middle: Rarity + Auto-wrapping Name + Mastery Stage
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    RarityBadge(rarity = def.rarity)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 16.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${stage.label} • ${stage.percentTotal}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = if (stage.isMastered) Color(0xFFB91C1C) else def.rarity.color,
                        maxLines = 1
                    )
                }

                // Bottom edge: Thin progress barflush along the bottom border
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(jade.progressTrack, RectangleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(totalProgress)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(def.rarity.color.copy(alpha = 0.72f), def.rarity.color)
                                ),
                                RectangleShape
                            )
                    )
                }
            }
        }
    }
}

private fun stateCountHint(type: MartialType): String =
    if (type == MartialType.CONG_PHAP) "Chạm chọn Tâm Pháp" else "Chạm chọn Võ Kỹ"

@Composable
private fun MartialSelectionPopup(
    targetType: MartialType,
    state: GameState,
    onSelectManual: (String) -> Unit,
    onGoToShop: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val currentEquippedId = if (targetType == MartialType.CONG_PHAP) {
        state.equippedCongPhapIds.firstOrNull()
    } else {
        state.equippedVoKyIds.firstOrNull()
    }

    // Only owned manuals of matching type that are NOT yet 100% (chưa Viên Mãn)
    val candidates = remember(state.ownedMartialArts, targetType) {
        state.ownedMartialArts.values
            .mapNotNull { owned ->
                val def = GameCatalog.martialArtById(owned.id) ?: return@mapNotNull null
                if (def.type != targetType) return@mapNotNull null
                if (GameFormulas.isMartialMastered(owned.masteryXp)) return@mapNotNull null
                def to owned
            }
            .sortedWith(
                compareByDescending<Pair<MartialArtDef, OwnedMartialArt>> { it.first.rarity.ordinal }
                    .thenByDescending { it.second.masteryXp }
            )
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RectangleShape)
                .ancientDoubleFrame(
                    outerColor = jade.borderBright,
                    innerColor = jade.borderBright.copy(alpha = 0.30f),
                    cornerAccentColor = jade.accentText,
                    outerWidth = 1.3.dp,
                    inset = 4.dp,
                    cornerLength = 9.dp
                )
                .padding(14.dp)
                .testTag("martial_picker_dialog")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (targetType == MartialType.CONG_PHAP) {
                                "Chọn Tâm Pháp Chủ Tu"
                            } else {
                                "Chọn Võ Kỹ Chủ Tu"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = jade.accentText
                        )
                        Text(
                            text = "Chỉ hiển thị bí tịch đã sở hữu & chưa đạt Viên Mãn (100%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = jade.inkMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .border(0.9.dp, jade.borderBright.copy(alpha = 0.55f), RectangleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Đóng",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                HorizontalDivider(color = jade.borderBright.copy(alpha = 0.25f), thickness = 0.8.dp)

                if (candidates.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(jade.progressTrack.copy(alpha = 0.55f), RectangleShape)
                            .border(0.8.dp, jade.borderSubtle, RectangleShape)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoStories,
                            contentDescription = null,
                            tint = jade.inkMuted,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "Không có ${targetType.displayName} chưa Viên Mãn",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Hãy ghé Tàng Thư Các tại Phường Thị để thỉnh thêm bí tịch mới.",
                            style = MaterialTheme.typography.bodySmall,
                            color = jade.inkMuted,
                            textAlign = TextAlign.Center
                        )
                        JadeGlowButton(
                            text = "Đến Tàng Thư Các",
                            onClick = onGoToShop,
                            minHeight = 42.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(candidates, key = { it.first.id }) { (def, owned) ->
                            val stage = GameFormulas.masteryStage(owned.masteryXp)
                            val isEquipped = def.id == currentEquippedId
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isEquipped) jade.cardElevated else jade.cardBottom,
                                        RectangleShape
                                    )
                                    .border(
                                        width = if (isEquipped) 1.2.dp else 0.8.dp,
                                        color = if (isEquipped) jade.glowEnd else def.rarity.color.copy(alpha = 0.55f),
                                        shape = RectangleShape
                                    )
                                    .clickable { onSelectManual(def.id) }
                                    .padding(10.dp)
                                    .testTag("pick_manual_${def.id}")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                            RarityBadge(rarity = def.rarity)
                                            Text(
                                                text = def.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = WuxiaDisplayFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (isEquipped) {
                                            Text(
                                                text = "Đang tu",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.5.sp
                                                ),
                                                color = jade.accentText,
                                                modifier = Modifier
                                                    .border(0.8.dp, jade.accentText, RectangleShape)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = buildStatSummary(
                                            stats = def.statBonus,
                                            cycleYield = def.baseCycleYield,
                                            hpRegen = def.hpRegenBonus,
                                            stamRegen = def.staminaRegenBonus
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = jade.accentText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    GlowingProgressBar(
                                        progress = (owned.masteryXp / GameFormulas.MASTERY_MAX_XP).toFloat().coerceIn(0f, 1f),
                                        startColor = def.rarity.color.copy(alpha = 0.7f),
                                        endColor = def.rarity.color,
                                        height = 11.dp,
                                        labelLeft = "${stage.label} (${stage.percentTotal}%)",
                                        labelRight = "${GameFormulas.formatDecimal(owned.masteryXp, 0)}/1000"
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

// ==================== PHẦN 2: ĐÀI THAM NGỘ ====================

@Composable
private fun InsightPavilionCard(
    state: GameState,
    stats: ComputedStats,
    selectedTab: MartialType,
    onSelectTab: (MartialType) -> Unit,
    onOpenPicker: () -> Unit,
    onThamNgo: (String) -> Unit,
    onGoToManualShop: () -> Unit
) {
    val jade = JadeTheme.colors
    val equippedId = if (selectedTab == MartialType.CONG_PHAP) {
        state.equippedCongPhapIds.firstOrNull()
    } else {
        state.equippedVoKyIds.firstOrNull()
    }
    val def = equippedId?.let { GameCatalog.martialArtById(it) }
    val owned = equippedId?.let { state.ownedMartialArts[it] }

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
                inset = 3.dp,
                cornerLength = 7.dp
            )
            .padding(12.dp)
            .testTag("insight_pavilion")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Quick Switch Tabs: Tâm Pháp | Võ Kỹ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InsightSwitchTab(
                    label = "Tâm Pháp",
                    selected = selectedTab == MartialType.CONG_PHAP,
                    onClick = { onSelectTab(MartialType.CONG_PHAP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("insight_tab_tam_phap")
                )
                InsightSwitchTab(
                    label = "Võ Kỹ",
                    selected = selectedTab == MartialType.VO_KY,
                    onClick = { onSelectTab(MartialType.VO_KY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("insight_tab_vo_ky")
                )
            }

            if (def == null || owned == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(jade.progressTrack.copy(alpha = 0.55f), RectangleShape)
                        .border(0.8.dp, jade.borderSubtle, RectangleShape)
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = jade.inkMuted,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "Chưa gắn ${selectedTab.displayName} Chủ Tu",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = WuxiaDisplayFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Hãy chọn một cuốn ${selectedTab.displayName} để tham ngộ, đẩy nhanh đột phá cảnh giới thuần thục.",
                        style = MaterialTheme.typography.bodySmall,
                        color = jade.inkMuted,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JadeGlowButton(
                            text = "Chọn Bí Tịch",
                            onClick = onOpenPicker,
                            minHeight = 42.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                                .border(0.9.dp, jade.borderBright, RectangleShape)
                                .clickable(onClick = onGoToManualShop)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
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
            } else {
                val stage = GameFormulas.masteryStage(owned.masteryXp)
                val cost = GameCatalog.thamNgoCost(def.rarity)
                val xpPerClick = GameCatalog.THAM_NGO_BASE_XP * (1.0 + stats.total.comprehension * 0.015)
                val canAfford = state.totalCopper >= cost

                // Manual detail header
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
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = def.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    RarityBadge(rarity = def.rarity)
                }

                // Permanent unlock preview line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(jade.softSky.copy(alpha = 0.45f), RectangleShape)
                        .border(0.7.dp, jade.borderBright.copy(alpha = 0.35f), RectangleShape)
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Thuộc tính: ${buildStatSummary(def.statBonus, def.baseCycleYield, def.hpRegenBonus, def.staminaRegenBonus)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                        color = jade.accentText
                    )
                }

                // Next breakthrough milestone row: e.g. Sơ Nhập ➔ Tiểu Thành
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(jade.progressTrack.copy(alpha = 0.65f), RectangleShape)
                        .border(0.7.dp, jade.borderSubtle, RectangleShape)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mốc kế tiếp:",
                        style = MaterialTheme.typography.labelMedium,
                        color = jade.inkMuted
                    )
                    Text(
                        text = if (stage.nextStageLabel != null) {
                            "${stage.label} ➔ ${stage.nextStageLabel}"
                        } else {
                            "Viên Mãn (100%)"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (stage.isMastered) Color(0xFFB91C1C) else jade.accentText
                    )
                }

                GlowingProgressBar(
                    progress = (owned.masteryXp / GameFormulas.MASTERY_MAX_XP).toFloat().coerceIn(0f, 1f),
                    startColor = def.rarity.color.copy(alpha = 0.72f),
                    endColor = def.rarity.color,
                    height = 15.dp,
                    labelLeft = "${stage.label} (${stage.percentTotal}%)",
                    labelRight = "${GameFormulas.formatDecimal(owned.masteryXp, 0)} / 1000"
                )

                // Sharp square Tham Ngộ action button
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
                    minHeight = 48.dp,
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .height(36.dp)
            .background(
                color = if (selected) jade.glowStart.copy(alpha = 0.22f) else jade.progressTrack.copy(alpha = 0.65f),
                shape = RectangleShape
            )
            .border(
                width = if (selected) 1.2.dp else 0.8.dp,
                color = if (selected) jade.glowEnd else jade.borderBright.copy(alpha = 0.30f),
                shape = RectangleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = WuxiaDisplayFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) jade.accentText else jade.inkMuted,
            maxLines = 1
        )
    }
}

// ==================== PHẦN 3: TRUYỀN THỪA & BỘ VÕ HỌC ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PermanentAttributesSummaryBar(summary: PermanentMasterySummary) {
    val jade = JadeTheme.colors
    val hasAnyBonus = summary.masteredArtIds.isNotEmpty() || summary.completedSetIds.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (hasAnyBonus) jade.cardElevated else jade.progressTrack.copy(alpha = 0.60f),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = if (hasAnyBonus) jade.coinGold.copy(alpha = 0.78f) else jade.borderBright.copy(alpha = 0.35f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = if (hasAnyBonus) jade.coinGold else jade.borderBright,
                outerWidth = 1.0.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .padding(horizontal = 11.dp, vertical = 10.dp)
            .testTag("permanent_stats_summary_bar")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tổng Thuộc Tính Vĩnh Viễn",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (hasAnyBonus) jade.coinGold else MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = if (summary.completedSetIds.isNotEmpty()) {
                        jade.coinGold.copy(alpha = 0.16f)
                    } else jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(
                        0.8.dp,
                        if (summary.completedSetIds.isNotEmpty()) jade.coinGold else jade.borderSubtle
                    )
                ) {
                    Text(
                        text = "${summary.completedSetIds.size}/${GameCatalog.martialSets.size} Bộ Đủ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (summary.completedSetIds.isNotEmpty()) jade.coinGold else jade.inkMuted,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (!hasAnyBonus) {
                Text(
                    text = "Chưa có bí tịch Viên Mãn. Luyện đạt 100% một bí tịch để khắc cốt thuộc tính vĩnh viễn.",
                    style = MaterialTheme.typography.bodySmall,
                    color = jade.inkMuted
                )
            } else {
                val badges = buildList {
                    val s = summary.statBonus
                    if (s.strength > 0) add("Sức Mạnh +${s.strength}")
                    if (s.vitality > 0) add("Thể Chất +${s.vitality}")
                    if (s.agility > 0) add("Thân Pháp +${s.agility}")
                    if (s.spirit > 0) add("Tinh Thần +${s.spirit}")
                    if (s.comprehension > 0) add("Ngộ Tính +${s.comprehension}")
                    if (summary.hpRegenBonus > 0) add("Hồi HP +${GameFormulas.formatDecimal(summary.hpRegenBonus, 2)}/s")
                    if (summary.staminaRegenBonus > 0) add("Hồi TL +${GameFormulas.formatDecimal(summary.staminaRegenBonus, 2)}/s")
                    if (summary.cultivationSpeedBonusPct > 0) add("Tốc độ vận công +${summary.cultivationSpeedBonusPct.roundToInt()}%")
                    if (summary.maxHpBonusPct > 0) add("Sinh lực tối đa +${summary.maxHpBonusPct.roundToInt()}%")
                    if (summary.maxStaminaBonusPct > 0) add("Thể lực tối đa +${summary.maxStaminaBonusPct.roundToInt()}%")
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    badges.forEach { badgeText ->
                        Box(
                            modifier = Modifier
                                .background(jade.softSky.copy(alpha = 0.60f), RectangleShape)
                                .border(0.7.dp, jade.borderBright.copy(alpha = 0.50f), RectangleShape)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = jade.accentText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MartialSetCard(
    setDef: MartialSetDef,
    state: GameState,
    permSummary: PermanentMasterySummary
) {
    val jade = JadeTheme.colors
    val totalCount = setDef.martialArtIds.size
    val masteredCount = setDef.martialArtIds.count { it in permSummary.masteredArtIds }
    val isCompleted = setDef.id in permSummary.completedSetIds

    val frameColor = if (isCompleted) {
        jade.coinGold
    } else {
        jade.borderBright.copy(alpha = 0.45f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (isCompleted) jade.cardElevated else MaterialTheme.colorScheme.surface,
                        jade.cardBottom
                    )
                ),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = frameColor,
                innerColor = frameColor.copy(alpha = 0.25f),
                cornerAccentColor = if (isCompleted) jade.coinGold else jade.borderBright,
                outerWidth = if (isCompleted) 1.25.dp else 0.9.dp,
                inset = 3.dp,
                cornerLength = 6.dp
            )
            .padding(12.dp)
            .testTag("martial_set_${setDef.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Set Title + Progress (e.g. Bộ Thanh Phong Nhập Môn (1/3 Viên Mãn))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${setDef.name} ($masteredCount/$totalCount Viên Mãn)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = if (isCompleted) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (isCompleted) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(jade.coinGold.copy(alpha = 0.16f), RectangleShape)
                            .border(0.9.dp, jade.coinGold, RectangleShape)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Nguyên Bộ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            ),
                            color = jade.coinGold
                        )
                    }
                }
            }

            // Mini list of manuals inside this set
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                setDef.martialArtIds.forEach { artId ->
                    val def = GameCatalog.martialArtById(artId) ?: return@forEach
                    val owned = state.ownedMartialArts[artId]
                    val isMastered = owned != null && GameFormulas.isMartialMastered(owned.masteryXp)
                    val isEquipped = artId in state.equippedCongPhapIds || artId in state.equippedVoKyIds
                    val pct = owned?.let { GameFormulas.masteryStage(it.masteryXp).percentTotal } ?: 0

                    MartialSetMemberRow(
                        def = def,
                        isOwned = owned != null,
                        isMastered = isMastered,
                        isEquipped = isEquipped,
                        progressPct = pct
                    )
                }
            }

            HorizontalDivider(
                color = if (isCompleted) jade.coinGold.copy(alpha = 0.45f) else jade.borderSubtle,
                thickness = 0.8.dp
            )

            // Bottom Set Effect line (bright when 100% completed, dimmed otherwise)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isCompleted) 1f else 0.58f)
                    .background(
                        if (isCompleted) jade.coinGold.copy(alpha = 0.10f) else jade.progressTrack.copy(alpha = 0.45f),
                        RectangleShape
                    )
                    .border(
                        0.7.dp,
                        if (isCompleted) jade.coinGold.copy(alpha = 0.65f) else jade.borderSubtle,
                        RectangleShape
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hiệu ứng Nguyên Bộ: ${setDef.effectSummary}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Medium,
                        lineHeight = 15.sp
                    ),
                    color = if (isCompleted) jade.coinGold else jade.inkMuted
                )
            }
        }
    }
}

@Composable
private fun MartialSetMemberRow(
    def: MartialArtDef,
    isOwned: Boolean,
    isMastered: Boolean,
    isEquipped: Boolean,
    progressPct: Int
) {
    val jade = JadeTheme.colors
    val rowAlpha = when {
        isMastered -> 1f
        isOwned -> 0.78f
        else -> 0.50f
    }
    val sealRed = Color(0xFFB91C1C)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .background(
                if (isMastered) jade.softSky.copy(alpha = 0.42f) else jade.progressTrack.copy(alpha = 0.45f),
                RectangleShape
            )
            .border(
                width = 0.8.dp,
                color = if (isMastered) def.rarity.color.copy(alpha = 0.65f) else jade.borderSubtle,
                shape = RectangleShape
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .border(0.7.dp, def.rarity.color.copy(alpha = 0.7f), RectangleShape)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (def.type == MartialType.CONG_PHAP) "Tâm Pháp" else "Võ Kỹ",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = def.rarity.color
                    )
                }
                Text(
                    text = def.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = if (isMastered) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = buildStatSummary(
                    stats = def.statBonus,
                    cycleYield = null,
                    hpRegen = def.hpRegenBonus,
                    stamRegen = def.staminaRegenBonus
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = 9.5.sp
                ),
                color = if (isMastered) jade.accentText else jade.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        if (isMastered) {
            // Dấu triện vuông đỏ chữ "Viên Mãn"
            Box(
                modifier = Modifier
                    .background(sealRed.copy(alpha = 0.12f), RectangleShape)
                    .border(1.4.dp, sealRed, RectangleShape)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Viên Mãn",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = sealRed
                )
            }
        } else {
            val statusLabel = when {
                isEquipped -> "Đang tu • $progressPct%"
                isOwned -> "Đã có • $progressPct%"
                else -> "Chưa đạt"
            }
            Box(
                modifier = Modifier
                    .border(
                        0.7.dp,
                        if (isEquipped) jade.accentText.copy(alpha = 0.7f) else jade.inkMuted.copy(alpha = 0.5f),
                        RectangleShape
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = 9.5.sp
                    ),
                    color = if (isEquipped) jade.accentText else jade.inkMuted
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
    if (stats.strength > 0) parts += "SM +${stats.strength}"
    if (stats.vitality > 0) parts += "TC +${stats.vitality}"
    if (stats.agility > 0) parts += "TP +${stats.agility}"
    if (stats.spirit > 0) parts += "TT +${stats.spirit}"
    if (stats.comprehension > 0) parts += "NT +${stats.comprehension}"
    if (maxHp > 0) parts += "HP +${maxHp.toInt()}"
    if (maxStam > 0) parts += "TL +${maxStam.toInt()}"
    if (hpRegen > 0) parts += "Hồi HP +${GameFormulas.formatDecimal(hpRegen, 2)}/s"
    if (stamRegen > 0) parts += "Hồi TL +${GameFormulas.formatDecimal(stamRegen, 2)}/s"
    return parts.joinToString(" • ")
}
