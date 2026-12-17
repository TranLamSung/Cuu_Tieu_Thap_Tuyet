package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.ItemRarity
import com.example.model.MartialArtDef
import com.example.model.MartialSetDef
import com.example.model.MartialType
import com.example.model.PermanentMasterySummary
import com.example.ui.components.InlineCurrencyWithIcons
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.OpenScriptureBookIcon
import com.example.ui.components.RarityBadge
import com.example.ui.components.RarityItemIconBox
import com.example.ui.components.RichCurrencyText
import com.example.ui.components.SilverIngotIcon
import com.example.ui.components.WuxiaItemCategory
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.ricePaperGrain
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

/**
 * Rounded ink-wash progress bar with crisp typography and tabular numerals (`tnum`).
 */
@Composable
internal fun MasteryStageProgressBar(
    progress: Float,
    accentColor: Color,
    stageLabel: String,
    valueLabel: String,
    height: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val clamped = progress.coerceIn(0f, 1f)
    val startColor = accentColor.copy(alpha = 0.80f)
    val endColor = accentColor
    val avgLum = (endColor.red * 0.299f + endColor.green * 0.587f + endColor.blue * 0.114f)
    val fillLightText = avgLum < 0.56f
    val trackText = if (jade.isDark) Color(0xFFEAF3F7) else Color(0xFF222629)
    val fillText = if (fillLightText) Color(0xFFFFFDF8) else Color(0xFF222629)
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.55f),
        offset = Offset(0f, 0.8f),
        blurRadius = 2.2f
    )
    val leftColor = if (clamped > 0.28f) fillText else trackText
    val rightColor = if (clamped > 0.78f) fillText else trackText
    val barShape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(barShape)
            .background(jade.progressTrack)
            .border(0.85.dp, accentColor.copy(alpha = 0.55f), barShape),
        contentAlignment = Alignment.CenterStart
    ) {
        if (clamped > 0.002f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(barShape)
                    .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight(0.32f)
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
                    fontSize = 9.5.sp,
                    lineHeight = 13.sp,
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
                    fontSize = 9.2.sp,
                    lineHeight = 13.sp,
                    fontFeatureSettings = "tnum",
                    shadow = if (rightColor == Color(0xFFFFFDF8)) textShadow else null
                ),
                color = rightColor,
                maxLines = 1
            )
        }
    }
}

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
    val cr = CornerRadius(barW * 0.5f, barW * 0.5f)
    drawRoundRect(
        color = trackColor,
        topLeft = Offset(x, 0f),
        size = Size(barW, size.height),
        cornerRadius = cr
    )

    val avgItemFraction = visibleItems.size.toFloat() / totalItems.toFloat()
    val thumbH = (size.height * avgItemFraction).coerceIn(24.dp.toPx(), size.height * 0.85f)
    val firstIdx = listState.firstVisibleItemIndex.toFloat()
    val firstItemSize = visibleItems.first().size.coerceAtLeast(1).toFloat()
    val partial = (listState.firstVisibleItemScrollOffset / firstItemSize).coerceIn(0f, 1f)
    val maxScrollItems = (totalItems - visibleItems.size).coerceAtLeast(1).toFloat()
    val fraction = ((firstIdx + partial) / maxScrollItems).coerceIn(0f, 1f)
    val thumbY = (size.height - thumbH) * fraction

    drawRoundRect(
        color = thumbColor,
        topLeft = Offset(x, thumbY),
        size = Size(barW, thumbH),
        cornerRadius = cr
    )
}

internal fun buildPermanentStatBadges(summary: PermanentMasterySummary): List<String> = buildList {
    val s = summary.statBonus
    if (s.lucDao > 0.0) add("LĐ +${GameFormulas.formatStatValue(s.lucDao)}")
    if (s.thePhach > 0.0) add("TPh +${GameFormulas.formatStatValue(s.thePhach)}")
    if (s.thanPhap > 0.0) add("TP +${GameFormulas.formatStatValue(s.thanPhap)}")
    if (s.canCo > 0.0) add("CC +${GameFormulas.formatStatValue(s.canCo)}")
    if (s.ngoTinh > 0.0) add("NT +${GameFormulas.formatStatValue(s.ngoTinh)}")
    if (summary.hpRegenBonus > 0) add("Hồi HP +${GameFormulas.formatRegenRate(summary.hpRegenBonus)}/s")
    if (summary.staminaRegenBonus > 0) add("Hồi TL +${GameFormulas.formatRegenRate(summary.staminaRegenBonus)}/s")
    if (summary.cultivationSpeedBonusPct > 0) add("Tốc Tu +${GameFormulas.formatCompactInt(summary.cultivationSpeedBonusPct)}%")
    if (summary.maxHpBonusPct > 0) add("HP +${GameFormulas.formatCompactInt(summary.maxHpBonusPct)}%")
    if (summary.maxStaminaBonusPct > 0) add("TL +${GameFormulas.formatCompactInt(summary.maxStaminaBonusPct)}%")
}

@Composable
internal fun CompactStatChip(
    text: String,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(jade.softSky.copy(alpha = 0.72f))
            .border(0.75.dp, jade.accentText.copy(alpha = 0.40f), shape)
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontFeatureSettings = "tnum"
            ),
            color = jade.accentText,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun DialogCloseXButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(shape)
            .background(jade.progressTrack.copy(alpha = 0.72f))
            .border(0.8.dp, jade.borderBright.copy(alpha = 0.42f), shape)
            .clickable(onClick = onClick)
            .testTag("dialog_close_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Đóng cửa sổ",
            tint = jade.inkMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

// ==================== POPUP 1: CHI TIẾT & TIẾN HÓA CÔNG PHÁP BẢN MỆNH ====================

@Composable
internal fun CoreBanMenhEvolutionDialog(
    state: GameState,
    coreActive: Boolean,
    onAwakenCoreMartial: () -> Unit = {},
    onUpgradeCoreMartial: () -> Unit,
    onMountToPedestal: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val coreDef = remember(state.coreMartialTier) {
        GameCatalog.coreMartialDefForTier(state.coreMartialTier)
    }
    val stage = remember(state.coreMartialMasteryXp) {
        GameFormulas.masteryStage(state.coreMartialMasteryXp)
    }
    val preview = remember(
        state.majorRealm,
        state.subRealm,
        state.coreMartialTier,
        state.ownedMartialArts,
        state.coreMartialMasteryXp,
        state.baseStats,
        state.consumables,
        state.totalCopper
    ) {
        GameFormulas.coreMartialUpgradePreview(state)
    }
    val isHung = GameCatalog.CORE_MARTIAL_ID in GameFormulas.normalizedHungManualIds(state)
    val baseStatsMax10 = remember(state.baseStats) { GameFormulas.hasAllBaseStatsStage1Max(state) }
    val hasEntrySilver = state.totalCopper >= GameCatalog.SECT_ENTRY_FEE_COPPER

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
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxDialogH = if (maxHeight != Dp.Infinity) (maxHeight * 0.85f) else 540.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .heightIn(max = maxDialogH)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .background(MaterialTheme.colorScheme.background)
                    .ricePaperGrain(isDark = jade.isDark)
                    .ancientDoubleFrame(
                        outerColor = if (coreActive) jade.coinGold else jade.borderBright,
                        innerColor = jade.brassGold.copy(alpha = 0.28f),
                        cornerAccentColor = jade.brassGold,
                        outerWidth = 1.3.dp,
                        inset = 4.dp,
                        cornerLength = 10.dp,
                        cornerRadius = 8.dp
                    )
                    .padding(16.dp)
                    .testTag("core_ban_menh_dialog")
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header + Red Seal + Close ✕
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = coreDef.name,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    ),
                                    color = if (coreActive) jade.coinGold else MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                CinnabarSealStamp(
                                    text = coreDef.rarity.displayName,
                                    sealColor = if (coreActive && coreDef.rarity.tier > 1) coreDef.rarity.color else jade.cinnabar
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Công Pháp Bản Mệnh • Bậc ${state.coreMartialTier}/${GameCatalog.MAX_CORE_MARTIAL_TIER}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = jade.inkMuted
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    // Detailed Stat Breakdown Grid (Bảng chỉ số chi tiết)
                    val statItems = listOf(
                        "Chu Thiên" to "+${GameFormulas.formatStatValue(coreDef.baseCycleYield)}",
                        "Lực Đạo" to "+${GameFormulas.formatStatValue(coreDef.statBonus.lucDao)}",
                        "Thể Phách" to "+${GameFormulas.formatStatValue(coreDef.statBonus.thePhach)}",
                        "Thân Pháp" to "+${GameFormulas.formatStatValue(coreDef.statBonus.thanPhap)}",
                        "Căn Cốt" to "+${GameFormulas.formatStatValue(coreDef.statBonus.canCo)}",
                        "Ngộ Tính" to "+${GameFormulas.formatStatValue(coreDef.statBonus.ngoTinh)}"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(jade.cardElevated)
                            .border(0.85.dp, jade.borderBright.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                            .padding(9.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Thuộc Tính Công Pháp",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = jade.accentText
                        )
                        statItems.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { (label, valText) ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(jade.softSky.copy(alpha = 0.50f))
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.8.sp),
                                            color = jade.inkMuted,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = valText,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = jade.accentText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Experience Bar: Cấp 1 0/100
                    MasteryStageProgressBar(
                        progress = stage.progressInTier,
                        accentColor = coreDef.rarity.color,
                        stageLabel = stage.label,
                        valueLabel = "${GameFormulas.formatXpValue(state.coreMartialMasteryXp)} / ${GameFormulas.formatXpValue(stage.nextThresholdXp)}",
                        height = 20.dp
                    )

                    if (coreActive && !stage.isMastered && !isHung) {
                        WuxiaBeveledButton(
                            text = "Treo Công Pháp Bản Mệnh lên Đài Tự Động",
                            tone = WuxiaBevelTone.PINE_JADE,
                            contentPadding = PaddingValues(vertical = 9.dp, horizontal = 12.dp),
                            onClick = onMountToPedestal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mount_core_to_pedestal_btn")
                        )
                    }

                    HorizontalDivider(color = jade.borderBright.copy(alpha = 0.25f), thickness = 0.9.dp)

                    if (!coreActive) {
                        Text(
                            text = "Điều Kiện Nhập Môn & Thức Tỉnh",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val entryFeeLabel = GameFormulas.formatCurrencyCompact(GameCatalog.SECT_ENTRY_FEE_COPPER)
                        val entrySilver = GameCatalog.SECT_ENTRY_FEE_COPPER / 1_000L
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AwakenConditionRow(
                                met = baseStatsMax10,
                                label = "Ngũ Đại Căn Cốt đạt 10/10 tại Thôn",
                                detail = if (baseStatsMax10) "Đã viên mãn sơ kỳ Căn Cốt" else "Rèn đủ 5 chỉ số cơ bản lên 10 ở Làm Thuê Thôn"
                            )
                            AwakenConditionRow(
                                met = hasEntrySilver,
                                label = "Lệ phí Nhập Môn Thanh Vân Võ Quán: $entryFeeLabel",
                                detail = if (hasEntrySilver) "Đủ ngân lượng hành trang" else "Hiện tại chưa đủ $entryFeeLabel"
                            )
                        }
                        WuxiaBeveledButton(
                            text = "Thức Tỉnh Công Pháp ($entryFeeLabel)",
                            tone = WuxiaBevelTone.CINNABAR,
                            fontSize = 12f,
                            contentPadding = PaddingValues(vertical = 11.dp, horizontal = 12.dp),
                            onClick = {
                                onAwakenCoreMartial()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_awaken_core_martial_button")
                                .semantics { contentDescription = "Thức Tỉnh Công Pháp ($entryFeeLabel)" },
                            customContent = { tint ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Thức Tỉnh Công Pháp ($entrySilver",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = tint,
                                        maxLines = 1
                                    )
                                    SilverIngotIcon(size = 13.dp)
                                    Text(
                                        text = ")",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = tint,
                                        maxLines = 1
                                    )
                                }
                            }
                        )
                    } else if (preview.isMaxTier) {
                        Text(
                            text = "Cửu Tiêu Thập Tuyệt Quyết đã tiến hóa tới Thập Tuyệt (Bậc 10/10) — đỉnh cao tuyệt đối!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = jade.coinGold
                        )
                    } else {
                        val nextRarity = ItemRarity.fromTier(preview.nextTier)
                        val nextCoreDef = GameCatalog.coreMartialDefForTier(preview.nextTier)
                        Text(
                            text = "Tiến hóa Bậc ${preview.nextTier}/10 (${nextRarity.displayName})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = nextRarity.color
                        )
                        Text(
                            text = "Thuộc tính sau tiến hóa: ${buildStatSummary(nextCoreDef.statBonus, nextCoreDef.baseCycleYield, nextCoreDef.hpRegenBonus, nextCoreDef.staminaRegenBonus)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = jade.inkMuted
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            preview.conditions.forEach { cond ->
                                AwakenConditionRow(
                                    met = cond.met,
                                    label = cond.label,
                                    detail = cond.detail
                                )
                            }
                        }

                        JadeGlowButton(
                            text = "Tiến Hóa Bậc ${preview.nextTier}/10",
                            subtitleContent = {
                                InlineCurrencyWithIcons(
                                    totalCopper = preview.copperCost,
                                    textColor = if (preview.canUpgrade) jade.onGlowText else jade.inkMuted,
                                    iconSize = 11.dp,
                                    fontSize = 10.5f,
                                    fontWeight = FontWeight.SemiBold,
                                    spacedBy = 2.5.dp,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    prefix = "Tiêu hao ${preview.requiredItemCount}x ${preview.requiredItemName} & "
                                )
                            },
                            icon = Icons.Filled.AutoAwesome,
                            enabled = preview.canUpgrade,
                            clickableWhenDimmed = true,
                            accentStart = jade.coinGold,
                            accentEnd = Color(0xFFE6CE93),
                            onClick = onUpgradeCoreMartial,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_core_evolution_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AwakenConditionRow(
    met: Boolean,
    label: String,
    detail: String
) {
    val jade = JadeTheme.colors
    val rowShape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(
                if (met) jade.statusSuccess.copy(alpha = 0.11f)
                else jade.progressTrack.copy(alpha = 0.65f)
            )
            .border(
                0.8.dp,
                if (met) jade.statusSuccess.copy(alpha = 0.60f) else jade.borderSubtle,
                rowShape
            )
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (met) Icons.Filled.CheckCircle else Icons.Filled.Close,
            contentDescription = null,
            tint = if (met) jade.statusSuccess else jade.statusDanger,
            modifier = Modifier.size(16.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            RichCurrencyText(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                iconSize = 11.5.dp
            )
            RichCurrencyText(
                text = detail,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                color = if (met) jade.statusSuccess else jade.inkMuted,
                iconSize = 10.5.dp
            )
        }
    }
}

// ==================== POPUP 2: NÂNG CẤP ĐÀI TỰ ĐỘNG TREO ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PedestalUpgradeDialog(
    state: GameState,
    onUpgradePedestal: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val listState = rememberLazyListState()
    val upgradeCheck = remember(state.pedestalLevel, state.majorRealm, state.totalCopper) {
        GameFormulas.pedestalUpgradeCheck(state)
    }
    val nextDef = if (state.pedestalLevel < GameCatalog.MAX_PEDESTAL_LEVEL) {
        GameCatalog.pedestalLevelDef(state.pedestalLevel + 1)
    } else null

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
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val listHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.48f).coerceIn(220.dp, 360.dp)
            } else 300.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .background(MaterialTheme.colorScheme.background)
                    .ricePaperGrain(isDark = jade.isDark)
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.brassGold.copy(alpha = 0.28f),
                        cornerAccentColor = jade.brassGold,
                        outerWidth = 1.3.dp,
                        inset = 4.dp,
                        cornerLength = 10.dp,
                        cornerRadius = 8.dp
                    )
                    .padding(16.dp)
                    .testTag("pedestal_upgrade_dialog")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Đài Tự Động Treo (10 Cấp)",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = jade.accentText
                            )
                            Text(
                                text = "Cấp 1–3: 1 Ô • Cấp 4–7: 2 Ô • Cấp 8–10: 3 Ô",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                color = jade.inkMuted
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    HorizontalDivider(color = jade.borderBright.copy(alpha = 0.25f), thickness = 0.9.dp)

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(listHeight)
                            .sharpVerticalScrollbar(
                                listState = listState,
                                trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                thumbColor = jade.accentText.copy(alpha = 0.72f)
                            ),
                        contentPadding = PaddingValues(end = 6.dp, top = 2.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(GameCatalog.pedestalLevels, key = { it.level }) { lvlDef ->
                            val isCurrent = lvlDef.level == state.pedestalLevel
                            val isUnlocked = lvlDef.level <= state.pedestalLevel
                            val isNext = lvlDef.level == state.pedestalLevel + 1
                            val itemShape = RoundedCornerShape(6.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(itemShape)
                                    .background(
                                        when {
                                            isCurrent -> jade.cardElevated
                                            isNext -> jade.softSky.copy(alpha = 0.55f)
                                            else -> jade.progressTrack.copy(alpha = 0.48f)
                                        }
                                    )
                                    .border(
                                        width = if (isCurrent || isNext) 1.1.dp else 0.75.dp,
                                        color = when {
                                            isCurrent -> jade.coinGold
                                            isNext -> jade.accentText
                                            else -> jade.borderSubtle
                                        },
                                        shape = itemShape
                                    )
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Cấp ${lvlDef.level}: ${lvlDef.name}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isCurrent) jade.coinGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${lvlDef.maxSlots} Ô • +${GameFormulas.formatXpValue(lvlDef.expPerSec)} EXP/s •",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontSize = 9.6.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = jade.accentText,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                        InlineCurrencyWithIcons(
                                            totalCopper = lvlDef.costPerSecCopper.toLong(),
                                            textColor = jade.accentText,
                                            iconSize = 10.dp,
                                            fontSize = 9.6f,
                                            fontWeight = FontWeight.Normal,
                                            spacedBy = 2.dp,
                                            prefix = "-",
                                            suffix = "/s/ô",
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                    }
                                    if (lvlDef.level > 1) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Yêu cầu: ${lvlDef.requiredRealm.displayName} •",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                color = jade.inkMuted,
                                                modifier = Modifier.align(Alignment.CenterVertically)
                                            )
                                            InlineCurrencyWithIcons(
                                                totalCopper = lvlDef.upgradeCostCopper,
                                                textColor = jade.inkMuted,
                                                iconSize = 10.dp,
                                                fontSize = 9.5f,
                                                fontWeight = FontWeight.Normal,
                                                spacedBy = 2.dp,
                                                modifier = Modifier.align(Alignment.CenterVertically)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isCurrent -> "Hiện tại"
                                        isUnlocked -> "Đã qua"
                                        isNext -> "Kế tiếp"
                                        else -> "Khóa"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.2.sp
                                    ),
                                    color = when {
                                        isCurrent -> jade.coinGold
                                        isNext -> jade.accentText
                                        isUnlocked -> jade.statusSuccess
                                        else -> jade.inkMuted
                                    }
                                )
                            }
                        }
                    }

                    if (nextDef != null) {
                        val subColor = if (upgradeCheck.first) jade.onGlowText else jade.inkMuted
                        JadeGlowButton(
                            text = "Nâng lên Cấp ${nextDef.level} (${nextDef.maxSlots} Ô)",
                            subtitleContent = {
                                if (upgradeCheck.first) {
                                    InlineCurrencyWithIcons(
                                        totalCopper = nextDef.upgradeCostCopper,
                                        textColor = subColor,
                                        iconSize = 11.dp,
                                        fontSize = 10.5f,
                                        fontWeight = FontWeight.SemiBold,
                                        spacedBy = 2.5.dp,
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        prefix = "Chi phí: "
                                    )
                                } else {
                                    RichCurrencyText(
                                        text = upgradeCheck.second,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = subColor,
                                        iconSize = 10.5.dp,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    )
                                }
                            },
                            enabled = upgradeCheck.first,
                            clickableWhenDimmed = true,
                            onClick = onUpgradePedestal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_upgrade_pedestal_button")
                        )
                    } else {
                        Text(
                            text = "Đài Tự Động Treo đã đạt cảnh giới tối thượng Cấp 10!",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = jade.coinGold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// ==================== POPUP 3: CHỌN BÍ TỊCH TREO LÊN ĐÀI ====================

private data class PedestalManualCandidate(
    val def: MartialArtDef,
    val xp: Double,
    val isCore: Boolean
)

@Composable
internal fun PedestalManualPickerPopup(
    slotIndex: Int,
    state: GameState,
    stats: ComputedStats,
    hungIds: List<String>,
    onSelectManual: (String) -> Unit,
    onUnmountManual: (String) -> Unit,
    onGoToShop: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val currentSlotArtId = hungIds.getOrNull(slotIndex)
    val hungSet = hungIds.toSet()

    val candidates = remember(
        state.ownedMartialArts,
        state.coreMartialMasteryXp,
        state.coreMartialTier,
        state.hasCompletedKhaiMach,
        state.hasJoinedSect,
        hungSet
    ) {
        buildList {
            if (GameFormulas.isCoreBanMenhActive(state) && !GameFormulas.isMartialMastered(state.coreMartialMasteryXp)) {
                add(
                    PedestalManualCandidate(
                        def = GameCatalog.coreMartialDefForTier(state.coreMartialTier),
                        xp = state.coreMartialMasteryXp,
                        isCore = true
                    )
                )
            }
            state.ownedMartialArts.values
                .sortedWith(
                    compareByDescending<com.example.model.OwnedMartialArt> { it.id == currentSlotArtId }
                        .thenByDescending { it.id in hungSet }
                        .thenByDescending { GameCatalog.martialArtById(it.id)?.rarity?.tier ?: 0 }
                        .thenByDescending { it.masteryXp }
                )
                .forEach { owned ->
                    val def = GameCatalog.martialArtById(owned.id) ?: return@forEach
                    if (GameFormulas.isMartialMastered(owned.masteryXp)) return@forEach
                    add(PedestalManualCandidate(def = def, xp = owned.masteryXp, isCore = false))
                }
        }
    }

    val listState = rememberLazyListState()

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
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val listHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.56f).coerceIn(200.dp, 380.dp)
            } else 280.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .background(MaterialTheme.colorScheme.background)
                    .ricePaperGrain(isDark = jade.isDark)
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.brassGold.copy(alpha = 0.28f),
                        cornerAccentColor = jade.accentText,
                        outerWidth = 1.3.dp,
                        inset = 4.dp,
                        cornerLength = 10.dp,
                        cornerRadius = 8.dp
                    )
                    .padding(16.dp)
                    .testTag("pedestal_picker_dialog")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chọn Bí Tịch Treo • Ô ${slotIndex + 1}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = jade.accentText
                            )
                            Text(
                                text = "Chạm bí tịch chưa Viên Mãn để treo tự động luyện (${candidates.size} khả dụng)",
                                style = MaterialTheme.typography.labelSmall,
                                color = jade.inkMuted
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    HorizontalDivider(color = jade.borderBright.copy(alpha = 0.25f), thickness = 0.9.dp)

                    if (candidates.isEmpty()) {
                        val emptyShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .clip(emptyShape)
                                .background(jade.cardElevated)
                                .border(0.85.dp, jade.borderSubtle, emptyShape)
                                .padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OpenScriptureBookIcon(
                                    tint = jade.accentText,
                                    pageTint = jade.softSky,
                                    size = 42.dp
                                )
                                Text(
                                    text = "Chưa có bí tịch chưa Viên Mãn để treo",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Ghé Tàng Thư Các (Thanh Khê Thành) để thỉnh bí tịch mới.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = jade.inkMuted,
                                    textAlign = TextAlign.Center
                                )
                                WuxiaBeveledButton(
                                    text = "Đến Tàng Thư Các",
                                    tone = WuxiaBevelTone.PINE_JADE,
                                    fontSize = 12f,
                                    contentPadding = PaddingValues(vertical = 11.dp, horizontal = 14.dp),
                                    onClick = onGoToShop,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = listHeight)
                                .sharpVerticalScrollbar(
                                    listState = listState,
                                    trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                    thumbColor = jade.accentText.copy(alpha = 0.72f)
                                ),
                            contentPadding = PaddingValues(end = 6.dp, top = 2.dp, bottom = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(candidates, key = { it.def.id }) { candidate ->
                                val isHere = candidate.def.id == currentSlotArtId
                                val isOtherSlot = !isHere && candidate.def.id in hungSet
                                val stage = GameFormulas.masteryStage(candidate.xp)
                                val rate = GameFormulas.pedestalExpPerSecForManual(
                                    state.pedestalLevel,
                                    candidate.def.rarity,
                                    stats.total
                                )
                                val cardShape = RoundedCornerShape(7.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(cardShape)
                                        .background(if (isHere) jade.cardElevated else jade.cardBottom)
                                        .border(
                                            width = if (isHere) 1.25.dp else 0.85.dp,
                                            color = if (isHere) jade.accentText else candidate.def.rarity.color.copy(alpha = 0.55f),
                                            shape = cardShape
                                        )
                                        .clickable(enabled = !isOtherSlot) {
                                            if (isHere) onUnmountManual(candidate.def.id)
                                            else onSelectManual(candidate.def.id)
                                        }
                                        .padding(10.dp)
                                        .testTag("pick_manual_${candidate.def.id}"),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RarityItemIconBox(
                                        category = WuxiaItemCategory.MANUAL,
                                        rarityColor = candidate.def.rarity.color,
                                        size = 44.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = candidate.def.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = WuxiaDisplayFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            RarityBadge(rarity = candidate.def.rarity)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${candidate.def.type.displayName} • +${GameFormulas.formatXpValue(rate)} EXP/s",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = WuxiaMonoFamily,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = jade.accentText
                                            )
                                            Text(
                                                text = when {
                                                    isHere -> "Đang treo • Chạm tháo"
                                                    isOtherSlot -> "Đang treo ô khác"
                                                    else -> "Chạm để treo"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = when {
                                                    isHere -> jade.coinGold
                                                    isOtherSlot -> jade.inkMuted
                                                    else -> jade.statusSuccess
                                                }
                                            )
                                        }
                                        MasteryStageProgressBar(
                                            progress = stage.progressInTier,
                                            accentColor = candidate.def.rarity.color,
                                            stageLabel = "${stage.label}/10",
                                            valueLabel = "${GameFormulas.formatXpValue(candidate.xp)} / ${GameFormulas.formatXpValue(stage.nextThresholdXp)}",
                                            height = 17.dp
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

// ==================== POPUP 4: KHO BÍ TỊCH ĐÃ SỞ HỮU ====================

private enum class LibraryFilter(val label: String) {
    ALL("Tất cả"),
    CONG_PHAP("Công Pháp"),
    VO_KY("Võ Kỹ"),
    BI_THUAT("Bí Thuật"),
    MASTERED("Viên Mãn")
}

@Composable
internal fun OwnedManualsLibraryPopup(
    state: GameState,
    hungIds: List<String>,
    onMountManual: (String) -> Unit,
    onUnmountManual: (String) -> Unit,
    onGoToShop: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    var filter by remember { mutableStateOf(LibraryFilter.ALL) }
    val hungSet = hungIds.toSet()
    val listState = rememberLazyListState()

    val entries = remember(state.ownedMartialArts, filter) {
        state.ownedMartialArts.values
            .mapNotNull { owned ->
                val def = GameCatalog.martialArtById(owned.id) ?: return@mapNotNull null
                def to owned.masteryXp
            }
            .filter { (def, xp) ->
                when (filter) {
                    LibraryFilter.ALL -> true
                    LibraryFilter.CONG_PHAP -> def.type == MartialType.CONG_PHAP
                    LibraryFilter.VO_KY -> def.type == MartialType.VO_KY
                    LibraryFilter.BI_THUAT -> def.type == MartialType.BI_THUAT
                    LibraryFilter.MASTERED -> GameFormulas.isMartialMastered(xp)
                }
            }
            .sortedWith(
                compareByDescending<Pair<MartialArtDef, Double>> { it.first.id in hungSet }
                    .thenByDescending { GameFormulas.isMartialMastered(it.second) }
                    .thenByDescending { it.first.rarity.tier }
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            val listHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.56f).coerceIn(240.dp, 430.dp)
            } else 340.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .background(MaterialTheme.colorScheme.background)
                    .ricePaperGrain(isDark = jade.isDark)
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.brassGold.copy(alpha = 0.28f),
                        cornerAccentColor = jade.accentText,
                        outerWidth = 1.3.dp,
                        inset = 4.dp,
                        cornerLength = 10.dp,
                        cornerRadius = 8.dp
                    )
                    .padding(16.dp)
                    .testTag("owned_library_dialog")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kho Bí Tịch (${state.ownedMartialArts.size})",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = jade.accentText
                            )
                            Text(
                                text = "Cấp 10 Viên Mãn khắc cốt vĩnh viễn",
                                style = MaterialTheme.typography.labelSmall,
                                color = jade.inkMuted
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WuxiaBeveledButton(
                                text = "Tàng Thư Các",
                                tone = WuxiaBevelTone.PINE_JADE,
                                fontSize = 9.8f,
                                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                                onClick = onGoToShop
                            )
                            DialogCloseXButton(onClick = onDismiss)
                        }
                    }

                    // 5 Filter Pill Tabs — Active Tab uses Pine-Jade (#1E4D45)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LibraryFilter.entries.forEach { tab ->
                            val selected = filter == tab
                            val tabShape = RoundedCornerShape(5.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .clip(tabShape)
                                    .background(if (selected) jade.accentText else jade.progressTrack)
                                    .border(
                                        0.8.dp,
                                        if (selected) jade.accentText else jade.borderSubtle,
                                        tabShape
                                    )
                                    .clickable { filter = tab },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 9.2.sp
                                    ),
                                    color = if (selected) {
                                        if (jade.isDark) jade.onGlowText else Color(0xFFFAF6EC)
                                    } else {
                                        jade.inkMuted
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = jade.borderBright.copy(alpha = 0.25f), thickness = 0.9.dp)

                    if (entries.isEmpty()) {
                        val emptyShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(emptyShape)
                                .background(jade.cardElevated)
                                .border(0.85.dp, jade.borderSubtle, emptyShape)
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OpenScriptureBookIcon(
                                    tint = jade.inkMuted,
                                    pageTint = jade.progressTrack,
                                    size = 34.dp
                                )
                                Text(
                                    text = "Không có bí tịch nào khớp bộ lọc.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = jade.inkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = listHeight)
                                .sharpVerticalScrollbar(
                                    listState = listState,
                                    trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                    thumbColor = jade.accentText.copy(alpha = 0.72f)
                                ),
                            contentPadding = PaddingValues(end = 6.dp, top = 2.dp, bottom = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(entries, key = { it.first.id }) { (def, xp) ->
                                val mastered = GameFormulas.isMartialMastered(xp)
                                val isHung = def.id in hungSet
                                val stage = GameFormulas.masteryStage(xp)
                                val cardShape = RoundedCornerShape(7.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(cardShape)
                                        .background(jade.cardElevated)
                                        .border(
                                            0.95.dp,
                                            if (mastered) jade.coinGold else def.rarity.color.copy(alpha = 0.55f),
                                            cardShape
                                        )
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RarityItemIconBox(
                                        category = WuxiaItemCategory.MANUAL,
                                        rarityColor = def.rarity.color,
                                        size = 44.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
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
                                                Text(
                                                    text = "${def.type.displayName} • ${buildStatSummary(def.statBonus, null, def.hpRegenBonus, def.staminaRegenBonus)}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = WuxiaMonoFamily,
                                                        fontSize = 9.2.sp,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = jade.accentText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            RarityBadge(rarity = def.rarity)
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            MasteryStageProgressBar(
                                                progress = stage.progressInTier,
                                                accentColor = def.rarity.color,
                                                stageLabel = stage.label,
                                                valueLabel = "${GameFormulas.formatXpValue(xp)} / ${GameFormulas.formatXpValue(stage.nextThresholdXp)}",
                                                height = 17.dp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (!mastered) {
                                                WuxiaBeveledButton(
                                                    text = if (isHung) "Tháo" else "Treo Đài",
                                                    tone = if (isHung) WuxiaBevelTone.STONE else WuxiaBevelTone.PINE_JADE,
                                                    fontSize = 9.2f,
                                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                    onClick = {
                                                        if (isHung) onUnmountManual(def.id) else onMountManual(def.id)
                                                    },
                                                    modifier = Modifier
                                                        .width(76.dp)
                                                        .height(32.dp)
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

// ==================== POPUP 5: CHI TIẾT BỘ VÕ HỌC (TRUYỀN THỪA) ====================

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
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            val fixedListHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.62f).coerceIn(280.dp, 460.dp)
            } else 380.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .background(MaterialTheme.colorScheme.background)
                    .ricePaperGrain(isDark = jade.isDark)
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.brassGold.copy(alpha = 0.28f),
                        cornerAccentColor = jade.brassGold,
                        outerWidth = 1.3.dp,
                        inset = 4.dp,
                        cornerLength = 10.dp,
                        cornerRadius = 8.dp
                    )
                    .padding(16.dp)
                    .testTag("martial_heritage_dialog")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Truyền Thừa • Bộ Võ Học",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    lineHeight = 24.sp
                                ),
                                color = jade.accentText
                            )
                            Text(
                                text = "${permSummary.completedSetIds.size}/${GameCatalog.martialSets.size} Bộ Đủ • ${permSummary.masteredArtIds.size}/${GameCatalog.martialArts.size} Viên Mãn",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    lineHeight = 16.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = jade.inkMuted
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    if (statBadges.isNotEmpty()) {
                        val chipsShape = RoundedCornerShape(6.dp)
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(chipsShape)
                                .background(jade.softSky.copy(alpha = 0.45f))
                                .border(0.75.dp, jade.borderBright.copy(alpha = 0.35f), chipsShape)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            statBadges.forEach { badgeText ->
                                CompactStatChip(text = badgeText)
                            }
                        }
                    }

                    HorizontalDivider(color = jade.borderBright.copy(alpha = 0.25f), thickness = 0.9.dp)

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
private fun MartialSetCard(
    setDef: MartialSetDef,
    state: GameState,
    permSummary: PermanentMasterySummary
) {
    val jade = JadeTheme.colors
    val hungSet = remember(state.pedestalLevel, state.pedestalHungManualIds, state.ownedMartialArts) {
        GameFormulas.normalizedHungManualIds(state).toSet()
    }
    val totalCount = setDef.martialArtIds.size
    val masteredCount = setDef.martialArtIds.count { it in permSummary.masteredArtIds }
    val isCompleted = setDef.id in permSummary.completedSetIds

    val frameColor = if (isCompleted) jade.coinGold else jade.borderBright.copy(alpha = 0.52f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(JadeCardShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (isCompleted) jade.cardElevated else MaterialTheme.colorScheme.surface,
                        jade.cardBottom
                    )
                )
            )
            .ancientDoubleFrame(
                outerColor = frameColor,
                innerColor = frameColor.copy(alpha = 0.25f),
                cornerAccentColor = if (isCompleted) jade.coinGold else jade.brassGold,
                outerWidth = if (isCompleted) 1.25.dp else 0.9.dp,
                inset = 3.dp,
                cornerLength = 6.dp,
                cornerRadius = 8.dp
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
                    CinnabarSealStamp(text = "Nguyên Bộ", sealColor = jade.coinGold)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                setDef.martialArtIds.forEach { artId ->
                    val def = GameCatalog.martialArtById(artId) ?: return@forEach
                    val owned = state.ownedMartialArts[artId]
                    val isMastered = owned != null && GameFormulas.isMartialMastered(owned.masteryXp)
                    val isHung = artId in hungSet
                    val stageLabel = owned?.let { GameFormulas.masteryStage(it.masteryXp).label } ?: ""

                    MartialSetMemberRow(
                        def = def,
                        isOwned = owned != null,
                        isMastered = isMastered,
                        isHung = isHung,
                        stageLabel = stageLabel
                    )
                }
            }

            HorizontalDivider(
                color = if (isCompleted) jade.coinGold.copy(alpha = 0.45f) else jade.borderSubtle,
                thickness = 0.8.dp
            )

            val effectShape = RoundedCornerShape(5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(effectShape)
                    .background(
                        if (isCompleted) jade.coinGold.copy(alpha = 0.14f)
                        else jade.softSky.copy(alpha = 0.55f)
                    )
                    .border(
                        0.8.dp,
                        if (isCompleted) jade.coinGold.copy(alpha = 0.65f) else jade.accentText.copy(alpha = 0.28f),
                        effectShape
                    )
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hiệu ứng Nguyên Bộ: ${setDef.effectSummary}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    ),
                    color = if (isCompleted) jade.coinGold else jade.accentText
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
    isHung: Boolean,
    stageLabel: String
) {
    val jade = JadeTheme.colors
    val rowAlpha = when {
        isMastered -> 1f
        isOwned -> 0.88f
        else -> 0.70f
    }
    val rowShape = RoundedCornerShape(6.dp)
    val badgeShape = RoundedCornerShape(4.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clip(rowShape)
            .background(
                if (isMastered) jade.softSky.copy(alpha = 0.48f) else jade.progressTrack.copy(alpha = 0.50f)
            )
            .border(
                width = 0.8.dp,
                color = if (isMastered) def.rarity.color.copy(alpha = 0.65f) else jade.borderSubtle,
                shape = rowShape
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
                        .clip(badgeShape)
                        .background(def.rarity.color.copy(alpha = 0.10f))
                        .border(0.7.dp, def.rarity.color.copy(alpha = 0.65f), badgeShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = def.type.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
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
                        fontWeight = if (isMastered) FontWeight.Bold else FontWeight.SemiBold,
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
                    lineHeight = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = if (isMastered) jade.accentText else jade.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        if (isMastered) {
            CinnabarSealStamp(text = "VIÊN MÃN", sealColor = jade.cinnabar)
        } else {
            val statusLabel = when {
                isHung -> "Đang treo • $stageLabel"
                isOwned -> "Đã có • $stageLabel"
                else -> "Chưa đạt"
            }
            Box(
                modifier = Modifier
                    .clip(badgeShape)
                    .border(
                        0.75.dp,
                        if (isHung) jade.accentText.copy(alpha = 0.70f) else jade.inkMuted.copy(alpha = 0.45f),
                        badgeShape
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
                    color = if (isHung) jade.accentText else jade.inkMuted
                )
            }
        }
    }
}
