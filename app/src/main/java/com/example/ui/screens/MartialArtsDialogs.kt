package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MartialArtDef
import com.example.model.MartialSetDef
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.PermanentMasterySummary
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

/**
 * Crisp 0dp angular progress bar with generous vertical padding and explicit lineHeight
 * so Vietnamese diacritics on mastery stages (e.g. "Sơ Nhập", "Tiểu Thành", "Viên Mãn")
 * never get clipped at the top or bottom edge.
 */
@Composable
internal fun MasteryStageProgressBar(
    progress: Float,
    accentColor: Color,
    stageLabel: String,
    valueLabel: String,
    height: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val clamped = progress.coerceIn(0f, 1f)
    val startColor = accentColor.copy(alpha = 0.78f)
    val endColor = accentColor
    val avgLum = (endColor.red * 0.299f + endColor.green * 0.587f + endColor.blue * 0.114f)
    val fillLightText = avgLum < 0.56f
    val trackText = if (jade.isDark) Color(0xFFEAF3F7) else Color(0xFF0F172A)
    val fillText = if (fillLightText) Color(0xFFFFFDF8) else Color(0xFF0F172A)
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.58f),
        offset = Offset(0f, 0.8f),
        blurRadius = 2.2f
    )
    val leftColor = if (clamped > 0.28f) fillText else trackText
    val rightColor = if (clamped > 0.78f) fillText else trackText

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RectangleShape)
            .background(jade.progressTrack, RectangleShape)
            .border(0.9.dp, accentColor.copy(alpha = 0.62f), RectangleShape),
        contentAlignment = Alignment.CenterStart
    ) {
        if (clamped > 0.002f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(startColor, endColor)), RectangleShape)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight(0.30f)
                    .align(Alignment.TopStart)
                    .background(Color.White.copy(alpha = if (fillLightText) 0.15f else 0.28f))
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stageLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    shadow = if (leftColor == Color(0xFFFFFDF8)) textShadow else null
                ),
                color = leftColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.8.sp,
                    lineHeight = 14.sp,
                    fontFeatureSettings = "tnum",
                    shadow = if (rightColor == Color(0xFFFFFDF8)) textShadow else null
                ),
                color = rightColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Draws a subtle sharp vertical scrollbar track & thumb on the right edge of a [LazyColumn]
 * whenever its content exceeds the visible fixed-height viewport.
 */
internal fun Modifier.sharpVerticalScrollbar(
    listState: LazyListState,
    trackColor: Color,
    thumbColor: Color,
    width: Dp = 3.dp
): Modifier = this.drawWithContent {
    drawContent()
    val layoutInfo = listState.layoutInfo
    val totalItems = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo
    if (totalItems <= 0 || visibleItems.isEmpty()) return@drawWithContent

    val canScroll = listState.canScrollForward || listState.canScrollBackward
    if (!canScroll) return@drawWithContent

    val barW = width.toPx()
    val x = size.width - barW
    drawRect(
        color = trackColor,
        topLeft = Offset(x, 0f),
        size = Size(barW, size.height)
    )

    val avgItemFraction = visibleItems.size.toFloat() / totalItems.toFloat()
    val thumbH = (size.height * avgItemFraction).coerceIn(24.dp.toPx(), size.height * 0.85f)
    val firstIdx = listState.firstVisibleItemIndex.toFloat()
    val firstItemSize = visibleItems.first().size.coerceAtLeast(1).toFloat()
    val partial = (listState.firstVisibleItemScrollOffset / firstItemSize).coerceIn(0f, 1f)
    val maxScrollItems = (totalItems - visibleItems.size).coerceAtLeast(1).toFloat()
    val fraction = ((firstIdx + partial) / maxScrollItems).coerceIn(0f, 1f)
    val thumbY = (size.height - thumbH) * fraction

    drawRect(
        color = thumbColor,
        topLeft = Offset(x, thumbY),
        size = Size(barW, thumbH)
    )
}

/**
 * Builds crisp abbreviated permanent mastery stat badges (SM, TC, TP, TT, NT, Hồi HP, Hồi TL...).
 */
internal fun buildPermanentStatBadges(summary: PermanentMasterySummary): List<String> = buildList {
    val s = summary.statBonus
    if (s.strength > 0) add("SM +${s.strength}")
    if (s.vitality > 0) add("TC +${s.vitality}")
    if (s.agility > 0) add("TP +${s.agility}")
    if (s.spirit > 0) add("TT +${s.spirit}")
    if (s.comprehension > 0) add("NT +${s.comprehension}")
    if (summary.hpRegenBonus > 0) add("Hồi HP +${GameFormulas.formatDecimal(summary.hpRegenBonus, 2)}/s")
    if (summary.staminaRegenBonus > 0) add("Hồi TL +${GameFormulas.formatDecimal(summary.staminaRegenBonus, 2)}/s")
    if (summary.cultivationSpeedBonusPct > 0) add("Tốc Tu +${summary.cultivationSpeedBonusPct.roundToInt()}%")
    if (summary.maxHpBonusPct > 0) add("HP +${summary.maxHpBonusPct.roundToInt()}%")
    if (summary.maxStaminaBonusPct > 0) add("TL +${summary.maxStaminaBonusPct.roundToInt()}%")
}

// ==================== POPUP 1: CHỌN TÂM PHÁP / VÕ KỸ CHỦ TU ====================

@Composable
internal fun MartialSelectionPopup(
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

    val listState = rememberLazyListState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            // Fixed scrollable viewport height so the dialog never jumps/expands across manual counts
            val fixedListHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.56f).coerceIn(280.dp, 420.dp)
            } else {
                360.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .background(MaterialTheme.colorScheme.surface, RectangleShape)
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.borderBright.copy(alpha = 0.30f),
                        cornerAccentColor = jade.accentText,
                        outerWidth = 1.3.dp,
                        inset = 4.dp,
                        cornerLength = 10.dp
                    )
                    .padding(16.dp)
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
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 26.sp
                                ),
                                color = jade.accentText
                            )
                            Text(
                                text = "Hiển thị bí tịch đã sở hữu & chưa đạt Viên Mãn (${candidates.size})",
                                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                                color = jade.inkMuted
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        SharpDialogCloseButton(onClick = onDismiss)
                    }

                    HorizontalDivider(color = jade.borderBright.copy(alpha = 0.28f), thickness = 0.9.dp)

                    // Fixed-height body container with vertical scroll
                    if (candidates.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fixedListHeight)
                                .background(jade.progressTrack.copy(alpha = 0.50f), RectangleShape)
                                .border(0.8.dp, jade.borderSubtle, RectangleShape)
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoStories,
                                    contentDescription = null,
                                    tint = jade.inkMuted,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Chưa có ${targetType.displayName} chưa Viên Mãn",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 22.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Hãy ghé Tàng Thư Các (Thanh Khê Thành) để thỉnh thêm bí tịch mới.",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = jade.inkMuted,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                JadeGlowButton(
                                    text = "Đến Tàng Thư Các",
                                    onClick = onGoToShop,
                                    minHeight = 46.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(fixedListHeight)
                                .sharpVerticalScrollbar(
                                    listState = listState,
                                    trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                    thumbColor = jade.accentText.copy(alpha = 0.72f)
                                ),
                            contentPadding = PaddingValues(end = 6.dp, top = 2.dp, bottom = 2.dp),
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
                                            width = if (isEquipped) 1.25.dp else 0.85.dp,
                                            color = if (isEquipped) jade.glowEnd else def.rarity.color.copy(alpha = 0.58f),
                                            shape = RectangleShape
                                        )
                                        .clickable { onSelectManual(def.id) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("pick_manual_${def.id}")
                                ) {
                                    // Clean 2-row card: Row 1 = Name + Rarity Badge (+ Đang tu), Row 2 = Mastery Progress Bar
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = def.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = WuxiaDisplayFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    lineHeight = 19.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(vertical = 1.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                RarityBadge(rarity = def.rarity)
                                                if (isEquipped) {
                                                    Text(
                                                        text = "Đang tu",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.5.sp,
                                                            lineHeight = 14.sp
                                                        ),
                                                        color = jade.accentText,
                                                        modifier = Modifier
                                                            .border(0.8.dp, jade.accentText, RectangleShape)
                                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        MasteryStageProgressBar(
                                            progress = (owned.masteryXp / GameFormulas.MASTERY_MAX_XP)
                                                .toFloat()
                                                .coerceIn(0f, 1f),
                                            accentColor = def.rarity.color,
                                            stageLabel = "${stage.label} (${stage.percentTotal}%)",
                                            valueLabel = "${GameFormulas.formatDecimal(owned.masteryXp, 0)}/1000",
                                            height = 22.dp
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

// ==================== POPUP 2: CHI TIẾT BỘ VÕ HỌC (TRUYỀN THỪA) ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MartialHeritageSetsDialog(
    state: GameState,
    permSummary: PermanentMasterySummary,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val listState = rememberLazyListState()
    val statBadges = remember(permSummary) { buildPermanentStatBadges(permSummary) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            val fixedListHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.60f).coerceIn(300.dp, 470.dp)
            } else {
                400.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .background(MaterialTheme.colorScheme.surface, RectangleShape)
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.borderBright.copy(alpha = 0.30f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.3.dp,
                        inset = 4.dp,
                        cornerLength = 10.dp
                    )
                    .padding(16.dp)
                    .testTag("martial_heritage_dialog")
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
                                text = "Truyền Thừa • Bộ Võ Học",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 26.sp
                                ),
                                color = jade.accentText
                            )
                            Text(
                                text = "${permSummary.completedSetIds.size}/${GameCatalog.martialSets.size} Đủ • ${permSummary.masteredArtIds.size}/${GameCatalog.martialArts.size} Viên Mãn",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    lineHeight = 16.sp
                                ),
                                color = jade.inkMuted
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        SharpDialogCloseButton(onClick = onDismiss)
                    }

                    // Compact wrapped bonus summary header strip if unlocked
                    if (statBadges.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(jade.softSky.copy(alpha = 0.40f), RectangleShape)
                                .border(0.7.dp, jade.borderBright.copy(alpha = 0.35f), RectangleShape)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            statBadges.forEach { badgeText ->
                                CompactStatChip(text = badgeText)
                            }
                        }
                    }

                    HorizontalDivider(color = jade.borderBright.copy(alpha = 0.28f), thickness = 0.9.dp)

                    // Fixed-height scrollable list of all Martial Sets
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(fixedListHeight)
                            .sharpVerticalScrollbar(
                                listState = listState,
                                trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                thumbColor = jade.coinGold.copy(alpha = 0.78f)
                            ),
                        contentPadding = PaddingValues(end = 6.dp, top = 2.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(GameCatalog.martialSets, key = { it.id }) { setDef ->
                            MartialSetCard(
                                setDef = setDef,
                                state = state,
                                permSummary = permSummary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CompactStatChip(
    text: String,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .background(jade.softSky.copy(alpha = 0.65f), RectangleShape)
            .border(0.75.dp, jade.borderBright.copy(alpha = 0.52f), RectangleShape)
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp
            ),
            color = jade.accentText,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun SharpDialogCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.CenterEnd
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(jade.progressTrack.copy(alpha = 0.7f), RectangleShape)
                .border(0.9.dp, jade.borderBright.copy(alpha = 0.65f), RectangleShape),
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
        jade.borderBright.copy(alpha = 0.48f)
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
            .padding(11.dp)
            .testTag("martial_set_${setDef.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${setDef.name} ($masteredCount/$totalCount)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp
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
                                fontSize = 9.5.sp,
                                lineHeight = 14.sp
                            ),
                            color = jade.coinGold
                        )
                    }
                }
            }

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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isCompleted) 1f else 0.65f)
                    .background(
                        if (isCompleted) jade.coinGold.copy(alpha = 0.10f) else jade.progressTrack.copy(alpha = 0.48f),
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
                        lineHeight = 16.sp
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
        isOwned -> 0.84f
        else -> 0.56f
    }
    val sealRed = if (jade.isDark) Color(0xFFEF4444) else Color(0xFFB91C1C)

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
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            lineHeight = 12.sp
                        ),
                        color = def.rarity.color
                    )
                }
                Text(
                    text = def.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = if (isMastered) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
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
                    fontSize = 9.5.sp,
                    lineHeight = 14.sp
                ),
                color = if (isMastered) jade.accentText else jade.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        if (isMastered) {
            Box(
                modifier = Modifier
                    .background(sealRed.copy(alpha = 0.14f), RectangleShape)
                    .border(1.3.dp, sealRed, RectangleShape)
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "VIÊN MÃN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        lineHeight = 13.sp,
                        letterSpacing = 0.4.sp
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
                        fontSize = 9.2.sp,
                        lineHeight = 13.sp
                    ),
                    color = if (isEquipped) jade.accentText else jade.inkMuted
                )
            }
        }
    }
}
