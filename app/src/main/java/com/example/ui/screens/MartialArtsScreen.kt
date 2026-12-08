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

/**
 * Tab 1 [Tàng Kinh] — Cổ phong vuông vức (không bo tròn), bố cục vừa khít 100% khung hình chính (không cuộn dọc):
 * - Phần 1: Võ Học Đang Tu Luyện (2 ô ngang 50%-50%: Tâm Pháp Chủ Tu & Võ Kỹ Chủ Tu + Popup chọn bí tịch)
 * - Phần 2: Đài Tham Ngộ (chuyển tab Tâm Pháp / Võ Kỹ, mốc đột phá tiếp theo, nút Tham Ngộ)
 * - Phần 3: Truyền Thừa (1 thẻ tổng duy nhất, bấm mở Popup danh sách Bộ Võ Học có thanh cuộn)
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
    var pickingType by remember { mutableStateOf<MartialType?>(null) }
    var showHeritageDialog by remember { mutableStateOf(false) }
    var activeInsightTab by remember { mutableStateOf(MartialType.CONG_PHAP) }

    val activeCongPhapId = state.equippedCongPhapIds.firstOrNull()
    val activeVoKyId = state.equippedVoKyIds.firstOrNull()
    val permSummary = stats.permanentMasterySummary

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 520.dp
        val isTight = availH < 485.dp
        val isTall = availH >= 545.dp

        val outerVertPad = when {
            isTight -> 4.dp
            isTall -> 8.dp
            else -> 6.dp
        }
        val sectionGap = when {
            isTight -> 4.dp
            isTall -> 9.dp
            else -> 6.dp
        }
        val headerGap = if (isTight) 2.dp else 3.dp
        val slotHeight = when {
            isTight -> 92.dp
            isTall -> 114.dp
            else -> 102.dp
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = outerVertPad),
            verticalArrangement = if (isTall) {
                Arrangement.SpaceBetween
            } else {
                Arrangement.spacedBy(sectionGap)
            }
        ) {
            // ==================== PHẦN 1: VÕ HỌC ĐANG TU LUYỆN (50% - 50%) ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Võ Học Đang Tu Luyện",
                    trailing = "2 Ô Chủ Tu",
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActiveCultivationSquareSlot(
                        slotTitle = "Tâm Pháp Chủ Tu",
                        martialType = MartialType.CONG_PHAP,
                        artId = activeCongPhapId,
                        owned = activeCongPhapId?.let { state.ownedMartialArts[it] },
                        isFocused = activeInsightTab == MartialType.CONG_PHAP,
                        slotHeight = slotHeight,
                        compact = isTight,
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
                        slotHeight = slotHeight,
                        compact = isTight,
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
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Đài Tham Ngộ",
                    trailing = "Lĩnh Ngộ Thuần Thục",
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                InsightPavilionCard(
                    state = state,
                    stats = stats,
                    selectedTab = activeInsightTab,
                    compact = isTight,
                    onSelectTab = { activeInsightTab = it },
                    onOpenPicker = { pickingType = activeInsightTab },
                    onThamNgo = onThamNgo,
                    onGoToManualShop = onGoToManualShop
                )
            }

            // ==================== PHẦN 3: TRUYỀN THỪA (THẺ TỔNG DUY NHẤT) ====================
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
            .padding(vertical = if (compact) 1.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(if (compact) 13.dp else 14.dp)
                    .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 13.sp else 14.sp,
                    lineHeight = 17.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontSize = if (compact) 9.8.sp else 10.5.sp,
                lineHeight = 14.sp
            ),
            color = jade.accentText,
            maxLines = 1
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
    slotHeight: Dp,
    compact: Boolean,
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
            .height(slotHeight)
            .background(bgBrush, RectangleShape)
            .ancientDoubleFrame(
                outerColor = outerBorder,
                innerColor = outerBorder.copy(alpha = 0.28f),
                cornerAccentColor = if (hasEquipped) def.rarity.color else jade.accentText,
                outerWidth = if (hasEquipped) 1.2.dp else 0.9.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .clickable(onClick = onClickSlot)
    ) {
        if (!hasEquipped) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = slotTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.5.sp else 12.sp,
                        lineHeight = 15.sp
                    ),
                    color = jade.accentText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(if (compact) 4.dp else 6.dp))
                Box(
                    modifier = Modifier
                        .size(if (compact) 22.dp else 25.dp)
                        .border(1.dp, jade.borderBright.copy(alpha = 0.55f), RectangleShape)
                        .background(jade.softSky.copy(alpha = 0.45f), RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Chọn $slotTitle",
                        tint = jade.accentText,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(Modifier.height(if (compact) 3.dp else 5.dp))
                Text(
                    text = stateCountHint(martialType),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        lineHeight = 13.sp
                    ),
                    color = jade.inkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                        .padding(start = 8.dp, end = 5.dp, top = if (compact) 4.dp else 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = slotTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            lineHeight = 13.sp
                        ),
                        color = jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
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
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 8.dp, vertical = 1.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    RarityBadge(rarity = def.rarity)
                    Spacer(Modifier.height(if (compact) 2.dp else 3.dp))
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 12.sp else 12.8.sp,
                            lineHeight = if (compact) 15.sp else 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(if (compact) 1.dp else 2.dp))
                    Text(
                        text = "${stage.label} • ${stage.percentTotal}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            lineHeight = 14.sp
                        ),
                        color = if (stage.isMastered) Color(0xFFB91C1C) else def.rarity.color,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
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

// ==================== PHẦN 2: ĐÀI THAM NGỘ ====================

@Composable
private fun InsightPavilionCard(
    state: GameState,
    stats: ComputedStats,
    selectedTab: MartialType,
    compact: Boolean,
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
    val innerSpacing = if (compact) 5.dp else 7.dp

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
            .padding(horizontal = 10.dp, vertical = if (compact) 7.dp else 9.dp)
            .testTag("insight_pavilion")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(innerSpacing)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InsightSwitchTab(
                    label = "Tâm Pháp",
                    selected = selectedTab == MartialType.CONG_PHAP,
                    compact = compact,
                    onClick = { onSelectTab(MartialType.CONG_PHAP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("insight_tab_tam_phap")
                )
                InsightSwitchTab(
                    label = "Võ Kỹ",
                    selected = selectedTab == MartialType.VO_KY,
                    compact = compact,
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
                        .padding(horizontal = 12.dp, vertical = if (compact) 10.dp else 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = jade.inkMuted,
                        modifier = Modifier.size(if (compact) 22.dp else 24.dp)
                    )
                    Text(
                        text = "Chưa gắn ${selectedTab.displayName} Chủ Tu",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Chọn một cuốn ${selectedTab.displayName} để tham ngộ, đẩy nhanh đột phá thuần thục.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        ),
                        color = jade.inkMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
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
            } else {
                val stage = GameFormulas.masteryStage(owned.masteryXp)
                val cost = GameCatalog.thamNgoCost(def.rarity)
                val xpPerClick = GameCatalog.THAM_NGO_BASE_XP * (1.0 + stats.total.comprehension * 0.015)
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
                                fontSize = if (compact) 14.sp else 15.sp,
                                lineHeight = 19.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = def.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = if (compact) 10.8.sp else 11.5.sp,
                                lineHeight = 15.sp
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
                        .padding(horizontal = 8.dp, vertical = if (compact) 3.5.dp else 4.5.dp)
                ) {
                    Text(
                        text = "Thuộc tính: ${buildStatSummary(def.statBonus, def.baseCycleYield, def.hpRegenBonus, def.staminaRegenBonus)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 9.8.sp else 10.2.sp,
                            lineHeight = 14.sp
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
                        .padding(horizontal = 8.dp, vertical = if (compact) 4.dp else 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mốc kế tiếp:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 10.5.sp else 11.sp,
                            lineHeight = 15.sp
                        ),
                        color = jade.inkMuted
                    )
                    Text(
                        text = if (stage.nextStageLabel != null) {
                            "${stage.label} ➔ ${stage.nextStageLabel}"
                        } else {
                            "Viên Mãn (100%)"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.5.sp else 12.5.sp,
                            lineHeight = 16.sp
                        ),
                        color = if (stage.isMastered) Color(0xFFB91C1C) else jade.accentText
                    )
                }

                MasteryStageProgressBar(
                    progress = (owned.masteryXp / GameFormulas.MASTERY_MAX_XP).toFloat().coerceIn(0f, 1f),
                    accentColor = def.rarity.color,
                    stageLabel = "${stage.label} (${stage.percentTotal}%)",
                    valueLabel = "${GameFormulas.formatDecimal(owned.masteryXp, 0)} / 1000",
                    height = if (compact) 19.dp else 20.dp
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
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .height(if (compact) 28.dp else 31.dp)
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
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaDisplayFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = if (compact) 12.sp else 12.5.sp,
                lineHeight = 16.sp
            ),
            color = if (selected) jade.accentText else jade.inkMuted,
            maxLines = 1
        )
    }
}

// ==================== PHẦN 3: THẺ TỔNG TRUYỀN THỪA (BẤM MỞ POPUP) ====================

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
            .padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 8.dp)
            .testTag("permanent_stats_summary_bar")
    ) {
        // Outer Row centers the right progress badge vertically across the ENTIRE card
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp)
            ) {
                Text(
                    text = "Tổng Thuộc Tính Vĩnh Viễn",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 12.8.sp,
                        lineHeight = 16.sp
                    ),
                    color = if (hasAnyBonus) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!hasAnyBonus || badges.isEmpty()) {
                    Text(
                        text = "Chưa có bí tịch Viên Mãn. Chạm để xem Bộ Võ Học.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = if (compact) 10.5.sp else 11.sp,
                            lineHeight = 14.5.sp
                        ),
                        color = jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        badges.forEach { badgeText ->
                            Box(
                                modifier = Modifier
                                    .background(jade.softSky.copy(alpha = 0.65f), RectangleShape)
                                    .border(0.7.dp, jade.borderBright.copy(alpha = 0.50f), RectangleShape)
                                    .padding(horizontal = 5.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (compact) 8.8.sp else 9.3.sp,
                                        lineHeight = 13.sp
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

            // Vertically centered right badge + chevron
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
