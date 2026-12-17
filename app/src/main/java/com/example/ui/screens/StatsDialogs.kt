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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ActiveEquipmentSetInfo
import com.example.model.ComputedStats
import com.example.model.ConsumableDef
import com.example.model.EquipmentDef
import com.example.model.EquipmentSetDef
import com.example.model.EquipmentSlot
import com.example.model.FoodDef
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.ItemRarity
import com.example.model.RegenBreakdown
import com.example.model.StatBlock
import com.example.ui.components.InlineCurrencyWithIcons
import com.example.ui.components.RarityItemIconBox
import com.example.ui.components.WuxiaItemCategory
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.ricePaperGrain
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.min

internal enum class StatType {
    LUC_DAO,
    THAN_PHAP,
    THE_PHACH,
    NGO_TINH,
    CAN_CO
}

internal enum class RegenPopupKind {
    HP,
    STAMINA
}

internal data class StatRowData(
    val type: StatType,
    val name: String,
    val hint: String,
    val base: Double,
    val bonus: Double,
    val icon: ImageVector,
    val color: Color
)

internal data class StatSourceBreakdown(
    val base: Double,
    val rawBase: Double,
    val statCap: Double,
    val fromMartialActive: Double,
    val fromMartialPermanent: Double,
    val fromEquipment: Double,
    val fromEquipmentSet: Double,
    val fromQiBlood: Double,
    val qiBloodPercentBonus: Double,
    val fromMartialSetTotalBonus: Double = 0.0,
    val martialSetTotalBonusPct: Double = 0.0
) {
    val totalBonus: Double
        get() = fromMartialActive + fromMartialPermanent + fromEquipment + fromEquipmentSet + fromQiBlood + fromMartialSetTotalBonus

    val total: Double
        get() = base + totalBonus
}

private fun StatBlock.valueOf(type: StatType): Double = when (type) {
    StatType.LUC_DAO -> lucDao
    StatType.THAN_PHAP -> thanPhap
    StatType.THE_PHACH -> thePhach
    StatType.NGO_TINH -> ngoTinh
    StatType.CAN_CO -> canCo
}

private fun EquipmentSlot.toWuxiaCategory(): WuxiaItemCategory = when (this) {
    EquipmentSlot.MU -> WuxiaItemCategory.HELMET
    EquipmentSlot.AO -> WuxiaItemCategory.ARMOR
    EquipmentSlot.QUAN -> WuxiaItemCategory.PANTS
    EquipmentSlot.GIAY -> WuxiaItemCategory.BOOTS
    EquipmentSlot.GANG_TAY -> WuxiaItemCategory.GAUNTLET
    EquipmentSlot.VU_KHI -> WuxiaItemCategory.SWORD
    EquipmentSlot.PHU_KIEN -> WuxiaItemCategory.ACCESSORY
}

/**
 * Mirrors [GameFormulas.computeStats] line-for-line so every stat breakdown popup sums accurately
 * to `stats.total.<stat>`.
 */
internal fun computeStatSourceBreakdown(
    state: GameState,
    stats: ComputedStats,
    statType: StatType
): StatSourceBreakdown {
    val cap = stats.statCap
    val rawBase = state.baseStats.valueOf(statType)
    val clampedBase = min(rawBase, cap)

    var fromEquipment = 0.0
    val eqCountBySet = mutableMapOf<String, Int>()
    state.equippedBySlot.values.forEach { eqId ->
        GameCatalog.equipmentById(eqId)?.let { eq ->
            val tier = GameFormulas.effectiveEquipmentTier(state, eq)
            val enh = GameFormulas.effectiveEquipmentEnhance(state, eq.id)
            fromEquipment += GameFormulas.effectiveEquipmentStatBonus(eq, tier, enh).valueOf(statType)
            val eqCapPct = GameFormulas.effectiveEquipmentStatCapPct(eq, tier, enh).valueOf(statType)
            fromEquipment += cap * (eqCapPct / 100.0)
            eq.setId?.let { setId ->
                eqCountBySet[setId] = (eqCountBySet[setId] ?: 0) + 1
            }
        }
    }

    var fromEquipmentSet = 0.0
    GameCatalog.equipmentSets.forEach { setDef ->
        val count = eqCountBySet[setDef.id] ?: 0
        if (count > 0) {
            setDef.tiers.forEach { tier ->
                if (count >= tier.requiredCount) {
                    fromEquipmentSet += tier.statBonus.valueOf(statType)
                    if (tier.statCapBonusPct > 0.0) {
                        fromEquipmentSet += cap * (tier.statCapBonusPct / 100.0)
                    }
                }
            }
        }
    }

    val permMastery = stats.permanentMasterySummary
    val fromMartialPermanent = permMastery.statBonus.valueOf(statType)

    var fromMartialActive = 0.0
    val hungMartialIds = GameFormulas.normalizedHungManualIds(state)
    hungMartialIds.forEach { artId ->
        if (artId == GameCatalog.CORE_MARTIAL_ID) return@forEach
        if (artId in permMastery.masteredArtIds) return@forEach
        val def = GameCatalog.martialArtById(artId) ?: return@forEach
        val owned = state.ownedMartialArts[artId] ?: return@forEach
        val unmasteredScale = GameFormulas.masteryStage(owned.masteryXp).levelIndex * 0.01
        fromMartialActive += def.statBonus.valueOf(statType) * unmasteredScale
    }
    if (GameFormulas.isCoreBanMenhActive(state) && GameCatalog.CORE_MARTIAL_ID !in permMastery.masteredArtIds) {
        val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
        val coreScale = GameFormulas.masteryStage(state.coreMartialMasteryXp).levelIndex * 0.01
        fromMartialActive += coreDef.statBonus.valueOf(statType) * coreScale
    }

    val qiPct = stats.qiBloodPercentBonus
    val fromQiBlood = clampedBase * (qiPct / 100.0)
    val preSetTotal = clampedBase + fromMartialActive + fromMartialPermanent + fromEquipment + fromEquipmentSet + fromQiBlood
    val setTotalPct = stats.martialSetTotalStatsBonusPct
    val fromMartialSetTotalBonus = preSetTotal * (setTotalPct / 100.0)

    return StatSourceBreakdown(
        base = clampedBase,
        rawBase = rawBase,
        statCap = cap,
        fromMartialActive = fromMartialActive,
        fromMartialPermanent = fromMartialPermanent,
        fromEquipment = fromEquipment,
        fromEquipmentSet = fromEquipmentSet,
        fromQiBlood = fromQiBlood,
        qiBloodPercentBonus = qiPct,
        fromMartialSetTotalBonus = fromMartialSetTotalBonus,
        martialSetTotalBonusPct = setTotalPct
    )
}

/**
 * Aggregates all currently unlocked 2/4/6/7 equipment set tier bonuses into concise abbreviated chips.
 */
internal fun buildActiveEquipmentSetBadges(activeSets: List<ActiveEquipmentSetInfo>): List<String> {
    var statSum = StatBlock()
    var maxHp = 0.0
    var maxStam = 0.0
    var hpRegen = 0.0
    var stamRegen = 0.0

    activeSets.forEach { info ->
        info.setDef.tiers.forEach { tier ->
            if (info.equippedCount >= tier.requiredCount) {
                statSum += tier.statBonus
                maxHp += tier.maxHpBonus
                maxStam += tier.maxStaminaBonus
                hpRegen += tier.hpRegenBonus
                stamRegen += tier.staminaRegenBonus
            }
        }
    }

    val badges = mutableListOf<String>()
    if (statSum.lucDao > 0.0) badges += "LĐ +${GameFormulas.formatStatValue(statSum.lucDao)}"
    if (statSum.thePhach > 0.0) badges += "TPh +${GameFormulas.formatStatValue(statSum.thePhach)}"
    if (statSum.thanPhap > 0.0) badges += "TP +${GameFormulas.formatStatValue(statSum.thanPhap)}"
    if (statSum.canCo > 0.0) badges += "CC +${GameFormulas.formatStatValue(statSum.canCo)}"
    if (statSum.ngoTinh > 0.0) badges += "NT +${GameFormulas.formatStatValue(statSum.ngoTinh)}"
    if (maxHp > 0.0) badges += "HP +${GameFormulas.formatCompactInt(maxHp)}"
    if (maxStam > 0.0) badges += "TL +${GameFormulas.formatCompactInt(maxStam)}"
    if (hpRegen > 0.0) badges += "Hồi HP +${GameFormulas.formatRegenRate(hpRegen)}/s"
    if (stamRegen > 0.0) badges += "Hồi TL +${GameFormulas.formatRegenRate(stamRegen)}/s"
    return badges
}

// ==================== POPUP 1: NGUỒN CHỈ SỐ CĂN CỐT ====================

@Composable
internal fun StatSourceDialog(
    row: StatRowData,
    breakdown: StatSourceBreakdown,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val qiPctLabel = if (breakdown.qiBloodPercentBonus > 0.0) {
        "Từ Nén Khí Huyết (+${GameFormulas.formatDecimal(breakdown.qiBloodPercentBonus, 1)}%)"
    } else {
        "Từ Nén Khí Huyết"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = row.color.copy(alpha = 0.85f),
                        innerColor = row.color.copy(alpha = 0.25f),
                        cornerAccentColor = row.color,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = 8.dp
                    )
                    .testTag("stat_source_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(row.color.copy(alpha = 0.14f))
                                    .border(0.8.dp, row.color.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = row.icon,
                                    contentDescription = null,
                                    tint = row.color,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = "Nguồn ${row.name}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    Text(
                        text = row.hint,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.8.sp, lineHeight = 16.sp),
                        color = jade.inkMuted
                    )

                    Surface(
                        color = jade.cardElevated,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.85.dp, jade.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatSourceRow(
                                label = "Chỉ số gốc (Trần ${GameFormulas.formatStatValue(breakdown.statCap)})",
                                value = breakdown.base,
                                isPrefixPlus = false,
                                accent = MaterialTheme.colorScheme.onSurface
                            )
                            StatSourceRow(
                                label = "Từ Võ Học đang tu",
                                value = breakdown.fromMartialActive,
                                isPrefixPlus = true,
                                accent = jade.accentText
                            )
                            StatSourceRow(
                                label = "Từ Bí Tịch Viên Mãn & Bộ",
                                value = breakdown.fromMartialPermanent,
                                isPrefixPlus = true,
                                accent = jade.coinGold
                            )
                            StatSourceRow(
                                label = "Từ Trang Bị",
                                value = breakdown.fromEquipment,
                                isPrefixPlus = true,
                                accent = jade.accentText
                            )
                            StatSourceRow(
                                label = "Từ Bộ Trang Bị",
                                value = breakdown.fromEquipmentSet,
                                isPrefixPlus = true,
                                accent = jade.coinGold
                            )
                            if (breakdown.fromQiBlood > 0.0) {
                                StatSourceRow(
                                    label = qiPctLabel,
                                    value = breakdown.fromQiBlood,
                                    isPrefixPlus = true,
                                    accent = jade.coinGold
                                )
                            }
                            if (breakdown.martialSetTotalBonusPct > 0.0) {
                                StatSourceRow(
                                    label = "Cộng hưởng Bộ Võ Học (+${GameFormulas.formatDecimal(breakdown.martialSetTotalBonusPct, 0)}%)",
                                    value = breakdown.fromMartialSetTotalBonus,
                                    isPrefixPlus = true,
                                    accent = jade.coinGold
                                )
                            }
                            HorizontalDivider(color = jade.borderSubtle, thickness = 0.8.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tổng cộng",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (breakdown.totalBonus > 0.0) {
                                        "${GameFormulas.formatStatValue(breakdown.total)}  (${GameFormulas.formatStatValue(breakdown.base)} +${GameFormulas.formatStatValue(breakdown.totalBonus)})"
                                    } else {
                                        GameFormulas.formatStatValue(breakdown.total)
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = row.color
                                )
                            }
                        }
                    }

                    if (breakdown.rawBase > breakdown.statCap) {
                        Text(
                            text = "* Gốc tích lũy ${GameFormulas.formatStatValue(breakdown.rawBase)} đang bị khóa ở trần ${GameFormulas.formatStatValue(breakdown.statCap)}. Đột phá để giải phong.",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.2.sp, lineHeight = 14.sp),
                            color = jade.coinGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatSourceRow(
    label: String,
    value: Double,
    isPrefixPlus: Boolean,
    accent: Color
) {
    val jade = JadeTheme.colors
    val formatted = GameFormulas.formatStatValue(value)
    val valueText = if (isPrefixPlus) "+$formatted" else formatted
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = if (value > 0.0 || !isPrefixPlus) accent else jade.inkMuted
        )
    }
}

// ==================== POPUP 2: NGUỒN HỒI PHỤC ====================

@Composable
internal fun RegenSourceDialog(
    kind: RegenPopupKind,
    breakdown: RegenBreakdown,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val isHp = kind == RegenPopupKind.HP
    val title = if (isHp) "Nguồn Hồi Sinh Lực" else "Nguồn Hồi Thể Lực"
    val accent = if (isHp) jade.hpEnd else jade.staminaEnd

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = accent.copy(alpha = 0.85f),
                        innerColor = accent.copy(alpha = 0.25f),
                        cornerAccentColor = accent,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = 8.dp
                    )
                    .testTag("regen_source_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(accent.copy(alpha = 0.14f))
                                    .border(0.8.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isHp) Icons.Filled.Favorite else Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    Surface(
                        color = jade.cardElevated,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.85.dp, jade.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RegenSourceRow("Chỉ số gốc", breakdown.base, isPrefixPlus = false, accent = MaterialTheme.colorScheme.onSurface)
                            RegenSourceRow("Từ Võ Học đang tu", breakdown.fromMartialActive, isPrefixPlus = true, accent = jade.accentText)
                            RegenSourceRow("Từ Bí Tịch Viên Mãn & Bộ", breakdown.fromMartialPermanent, isPrefixPlus = true, accent = jade.coinGold)
                            RegenSourceRow("Từ Trang Bị", breakdown.fromEquipment, isPrefixPlus = true, accent = jade.accentText)
                            RegenSourceRow("Từ Bộ Trang Bị", breakdown.fromEquipmentSet, isPrefixPlus = true, accent = jade.coinGold)
                            RegenSourceRow("Từ Tiểu Viện", breakdown.fromEstate, isPrefixPlus = true, accent = jade.coinGold)
                            RegenSourceRow("Từ Cảnh Giới", breakdown.fromRealm, isPrefixPlus = true, accent = jade.inkMuted)
                            HorizontalDivider(color = jade.borderSubtle, thickness = 0.8.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tổng cộng",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${GameFormulas.formatRegenRate(breakdown.total)}/s",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegenSourceRow(
    label: String,
    value: Double,
    isPrefixPlus: Boolean,
    accent: Color
) {
    val jade = JadeTheme.colors
    val formatted = GameFormulas.formatRegenRate(value)
    val valueText = if (isPrefixPlus) "+$formatted/s" else "$formatted/s"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = if (value > 0.0 || !isPrefixPlus) accent else jade.inkMuted
        )
    }
}

// ==================== POPUP 3: DANH SÁCH BỘ TRANG BỊ VÕ LÂM ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EquipmentSetsCatalogDialog(
    state: GameState,
    activeSets: List<ActiveEquipmentSetInfo>,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val equippedIds = remember(state.equippedBySlot) { state.equippedBySlot.values.toSet() }
    val activeBadges = remember(activeSets) { buildActiveEquipmentSetBadges(activeSets) }
    val unlockedSetCount = remember(activeSets) {
        activeSets.count { info -> info.setDef.tiers.any { info.equippedCount >= it.requiredCount } }
    }
    val piecesBySet = remember {
        GameCatalog.equipmentSets.associate { setDef ->
            setDef.id to GameCatalog.equipments
                .filter { it.setId == setDef.id }
                .sortedBy { it.slot.ordinal }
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
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val listViewportHeight = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.65f).coerceIn(280.dp, 490.dp)
            } else {
                390.dp
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.90f),
                        innerColor = jade.borderBright.copy(alpha = 0.30f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.25.dp,
                        inset = 3.dp,
                        cornerLength = 9.dp,
                        cornerRadius = 8.dp
                    )
                    .testTag("equipment_sets_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(jade.coinGold.copy(alpha = 0.14f))
                                    .border(0.8.dp, jade.coinGold.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = jade.coinGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Kích Hoạt Bộ Trang Bị",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$unlockedSetCount/${GameCatalog.equipmentSets.size} bộ đang kích hoạt cộng hưởng",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontSize = 10.sp
                                    ),
                                    color = jade.inkMuted
                                )
                            }
                        }
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    // Active total badges
                    if (activeBadges.isNotEmpty()) {
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.85.dp, jade.coinGold.copy(alpha = 0.50f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                activeBadges.forEach { badge ->
                                    CompactStatChip(text = badge)
                                }
                            }
                        }
                    }

                    // Fixed-height scrollable list of all equipment sets
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(listViewportHeight)
                            .clip(RoundedCornerShape(6.dp))
                            .border(0.8.dp, jade.borderSubtle, RoundedCornerShape(6.dp))
                            .background(jade.cardBottom.copy(alpha = 0.65f))
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .sharpVerticalScrollbar(
                                    listState = listState,
                                    trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                    thumbColor = jade.coinGold.copy(alpha = 0.8f),
                                    width = 3.dp
                                ),
                            contentPadding = PaddingValues(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(GameCatalog.equipmentSets, key = { it.id }) { setDef ->
                                val pieces = piecesBySet[setDef.id].orEmpty()
                                val equippedCount = pieces.count { it.id in equippedIds }
                                EquipmentSetCatalogCard(
                                    setDef = setDef,
                                    state = state,
                                    pieces = pieces,
                                    equippedIds = equippedIds,
                                    ownedIds = state.ownedEquipmentIds,
                                    equippedCount = equippedCount
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentSetCatalogCard(
    setDef: EquipmentSetDef,
    state: GameState,
    pieces: List<EquipmentDef>,
    equippedIds: Set<String>,
    ownedIds: Set<String>,
    equippedCount: Int
) {
    val jade = JadeTheme.colors
    val hasUnlockedTier = setDef.tiers.any { equippedCount >= it.requiredCount }
    val totalPieces = pieces.size.coerceAtLeast(7)
    val setRarityColor = pieces
        .maxOfOrNull { GameFormulas.effectiveEquipmentTier(state, it) }
        ?.let { ItemRarity.fromTier(it).color }
        ?: jade.accentText

    Surface(
        color = if (hasUnlockedTier) jade.cardElevated else MaterialTheme.colorScheme.surface,
        shape = JadeCardShape,
        border = BorderStroke(
            width = if (hasUnlockedTier) 1.1.dp else 0.85.dp,
            color = if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.82f) else jade.borderSubtle
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = setDef.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (hasUnlockedTier) jade.coinGold else setRarityColor,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack)
                        .border(
                            0.8.dp,
                            if (hasUnlockedTier) jade.coinGold else jade.borderSubtle,
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$equippedCount/$totalPieces món",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = if (hasUnlockedTier) jade.coinGold else jade.inkMuted
                    )
                }
            }

            // 7 member pieces (2 columns)
            if (pieces.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    pieces.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            pair.forEach { piece ->
                                val isEq = piece.id in equippedIds
                                val isOwned = piece.id in ownedIds
                                val effRarity = GameFormulas.effectiveEquipmentRarity(state, piece)
                                val effEnh = GameFormulas.effectiveEquipmentEnhance(state, piece.id)
                                val cellShape = RoundedCornerShape(5.dp)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(cellShape)
                                        .background(
                                            when {
                                                isEq -> jade.softSky.copy(alpha = 0.68f)
                                                isOwned -> jade.progressTrack.copy(alpha = 0.85f)
                                                else -> jade.progressTrack.copy(alpha = 0.42f)
                                            }
                                        )
                                        .border(
                                            width = if (isEq) 0.9.dp else 0.6.dp,
                                            color = when {
                                                isEq -> jade.statusSuccess
                                                isOwned -> effRarity.color.copy(alpha = 0.65f)
                                                else -> jade.borderSubtle
                                            },
                                            shape = cellShape
                                        )
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isEq) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = when {
                                                isEq -> jade.statusSuccess
                                                isOwned -> effRarity.color
                                                else -> jade.inkMuted.copy(alpha = 0.55f)
                                            },
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isOwned && effEnh > 0) "${piece.name} +$effEnh" else piece.name,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isEq) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 10.sp,
                                                    lineHeight = 13.sp
                                                ),
                                                color = when {
                                                    isEq -> MaterialTheme.colorScheme.onSurface
                                                    isOwned -> effRarity.color
                                                    else -> jade.inkMuted.copy(alpha = 0.72f)
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val pieceTierTag = if (isOwned) effRarity.displayName else piece.rarity.displayName
                                            Text(
                                                text = "${piece.slot.displayName} • $pieceTierTag • " + when {
                                                    isEq -> "Đang mặc"
                                                    isOwned -> "Đã có"
                                                    else -> "Chưa có"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 8.4.sp,
                                                    lineHeight = 11.5.sp
                                                ),
                                                color = when {
                                                    isEq -> jade.statusSuccess
                                                    isOwned -> jade.accentText
                                                    else -> jade.inkMuted.copy(alpha = 0.62f)
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            HorizontalDivider(color = jade.borderSubtle, thickness = 0.7.dp)

            // 2 / 4 / 6 / 7 resonance tiers
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                setDef.tiers.forEach { tier ->
                    val unlocked = equippedCount >= tier.requiredCount
                    val alpha = if (unlocked) 1f else 0.58f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = (if (unlocked) jade.statusSuccess else jade.inkMuted).copy(alpha = alpha),
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(13.dp)
                        )
                        Text(
                            text = "[${tier.requiredCount} món]",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            ),
                            color = (if (unlocked) jade.coinGold else jade.inkMuted).copy(alpha = alpha)
                        )
                        Text(
                            text = tier.description,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                lineHeight = 14.5.sp
                            ),
                            color = (if (unlocked) MaterialTheme.colorScheme.onSurface else jade.inkMuted).copy(alpha = alpha),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// ==================== POPUP 4: CHỌN TRANG BỊ THEO Ô ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EquipmentPickerDialog(
    slot: EquipmentSlot,
    state: GameState,
    ownedEquipmentIds: Set<String>,
    activeId: String?,
    onEquipOrUnequip: (String) -> Unit,
    onEnhanceEquipment: (String) -> Unit,
    onFuseEquipment: (String) -> Unit,
    onDismantleEquipment: (String) -> Unit = {},
    onSellEquipment: (String) -> Unit = {},
    onGoToEquipmentShop: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val ownedForSlot = remember(ownedEquipmentIds, slot, state.equipmentTiers, state.equipmentEnhanceLevels) {
        ownedEquipmentIds
            .mapNotNull { GameCatalog.equipmentById(it) }
            .filter { it.slot == slot }
            .sortedWith(
                compareByDescending<EquipmentDef> { GameFormulas.effectiveEquipmentTier(state, it) }
                    .thenByDescending { GameFormulas.effectiveEquipmentEnhance(state, it.id) }
            )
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
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val listMaxH = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.62f).coerceIn(240.dp, 460.dp)
            } else {
                360.dp
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.brassGold,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = 8.dp
                    )
                    .testTag("equipment_picker_dialog")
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
                        Text(
                            text = "Chọn ${slot.displayName} (${slot.classicalName})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    if (ownedForSlot.isEmpty()) {
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.85.dp, jade.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Bạn chưa sở hữu ${slot.displayName.lowercase()} nào. Hãy ghé Thần Binh Phố (Thanh Khê Thành) để thỉnh thêm trang bị.",
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        WuxiaBeveledButton(
                            text = "Đến Thần Binh Phố",
                            tone = WuxiaBevelTone.PINE_JADE,
                            fontSize = 11.5f,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            onClick = onGoToEquipmentShop,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = listMaxH)
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sharpVerticalScrollbar(
                                        listState = listState,
                                        trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                        thumbColor = jade.borderBright.copy(alpha = 0.8f),
                                        width = 3.dp
                                    ),
                                contentPadding = PaddingValues(end = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(ownedForSlot, key = { it.id }) { eq ->
                                    val isEq = eq.id == activeId
                                    val setLabel = eq.setId?.let { GameCatalog.equipmentSetById(it)?.name }
                                    val effTier = GameFormulas.effectiveEquipmentTier(state, eq)
                                    val effEnh = GameFormulas.effectiveEquipmentEnhance(state, eq.id)
                                    val effRarity = GameFormulas.effectiveEquipmentRarity(state, eq)
                                    val effStat = GameFormulas.effectiveEquipmentStatBonus(eq, effTier, effEnh)
                                    val effMaxHp = GameFormulas.effectiveEquipmentMaxHpBonus(eq, effTier, effEnh)
                                    val effMaxStam = GameFormulas.effectiveEquipmentMaxStaminaBonus(eq, effTier, effEnh)
                                    val effHpRegen = GameFormulas.effectiveEquipmentHpRegenBonus(eq, effTier, effEnh)
                                    val effStamRegen = GameFormulas.effectiveEquipmentStaminaRegenBonus(eq, effTier, effEnh)
                                    val enhPreview = GameFormulas.enhanceEquipmentPreview(state, eq.id)
                                    val fusePreview = GameFormulas.fuseEquipmentPreview(state, eq.id)
                                    val dismantlePreview = GameFormulas.dismantleEquipmentPreview(state, eq.id)

                                    Surface(
                                        color = if (isEq) jade.cardElevated else jade.cardBottom,
                                        shape = JadeCardShape,
                                        border = BorderStroke(
                                            if (isEq) 1.15.dp else 0.9.dp,
                                            if (isEq) jade.accentText else effRarity.color.copy(alpha = 0.58f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                                            ) {
                                                RarityItemIconBox(
                                                    category = slot.toWuxiaCategory(),
                                                    rarityColor = effRarity.color,
                                                    size = 44.dp
                                                )

                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        Text(
                                                            text = if (effEnh > 0) "${eq.name} +$effEnh" else eq.name,
                                                            style = MaterialTheme.typography.titleSmall.copy(
                                                                fontFamily = WuxiaDisplayFamily,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = effRarity.color,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        CinnabarSealStamp(
                                                            text = effRarity.displayName,
                                                            sealColor = if (effRarity == ItemRarity.NHAT_PHAM) {
                                                                jade.cinnabar
                                                            } else {
                                                                effRarity.color
                                                            }
                                                        )
                                                    }
                                                    if (setLabel != null) {
                                                        Text(
                                                            text = "Thuộc $setLabel • ${eq.style.displayName}",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                            color = jade.coinGold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        text = buildStatSummary(
                                                            stats = effStat,
                                                            hpRegen = effHpRegen,
                                                            stamRegen = effStamRegen,
                                                            maxHp = effMaxHp,
                                                            maxStam = effMaxStam
                                                        ),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = WuxiaMonoFamily,
                                                            fontSize = 9.6.sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                WuxiaBeveledButton(
                                                    text = if (isEq) "Tháo" else "Mặc",
                                                    tone = if (isEq) WuxiaBevelTone.CINNABAR else WuxiaBevelTone.PINE_JADE,
                                                    fontSize = 10.5f,
                                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                    onClick = { onEquipOrUnequip(eq.id) },
                                                    modifier = Modifier
                                                        .width(72.dp)
                                                        .height(34.dp)
                                                )
                                            }

                                            Spacer(Modifier.height(8.dp))
                                            HorizontalDivider(color = jade.borderSubtle, thickness = 0.65.dp)
                                            Spacer(Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                val enhLabel = if (enhPreview.isMaxEnhance) {
                                                    "Cường Hóa (Tối đa +${GameCatalog.MAX_EQUIPMENT_ENHANCE})"
                                                } else {
                                                    "Cường Hóa +${enhPreview.nextEnhance}"
                                                }
                                                val enhDetailColor = if (enhPreview.canEnhance) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else jade.inkMuted

                                                val subShape = RoundedCornerShape(6.dp)
                                                Surface(
                                                    color = if (enhPreview.canEnhance) {
                                                        jade.accentText.copy(alpha = 0.12f)
                                                    } else {
                                                        jade.progressTrack.copy(alpha = 0.72f)
                                                    },
                                                    shape = subShape,
                                                    border = BorderStroke(
                                                        0.85.dp,
                                                        if (enhPreview.canEnhance) jade.accentText else jade.borderSubtle
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .alpha(if (enhPreview.canEnhance) 1f else 0.80f)
                                                        .clip(subShape)
                                                        .clickable { onEnhanceEquipment(eq.id) }
                                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                                        .testTag("enhance_eq_${eq.id}")
                                                ) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = enhLabel,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp
                                                            ),
                                                            color = if (enhPreview.canEnhance) jade.accentText else jade.inkMuted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (enhPreview.isMaxEnhance) {
                                                            Text(
                                                                text = "Đã đạt đỉnh",
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontFamily = WuxiaMonoFamily,
                                                                    fontSize = 8.6.sp,
                                                                    lineHeight = 11.sp
                                                                ),
                                                                color = enhDetailColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        } else {
                                                            val matName = enhPreview.requiredMaterialDef?.name ?: "Khoáng"
                                                            FlowRow(
                                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                                verticalArrangement = Arrangement.spacedBy(1.dp)
                                                            ) {
                                                                Text(
                                                                    text = "${enhPreview.ownedMaterialCount}/${enhPreview.requiredMaterialCount} $matName •",
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontFamily = WuxiaMonoFamily,
                                                                        fontSize = 8.6.sp,
                                                                        lineHeight = 11.sp
                                                                    ),
                                                                    color = enhDetailColor,
                                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                                )
                                                                InlineCurrencyWithIcons(
                                                                    totalCopper = enhPreview.copperCost,
                                                                    textColor = enhDetailColor,
                                                                    iconSize = 9.5.dp,
                                                                    fontSize = 8.6f,
                                                                    fontWeight = FontWeight.Normal,
                                                                    spacedBy = 2.dp,
                                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                val fuseLabel = if (fusePreview.isMaxTier) {
                                                    "Thập Tuyệt (10P)"
                                                } else {
                                                    "Dung Hợp ${fusePreview.nextTier}P"
                                                }
                                                val fuseDetailColor = if (fusePreview.canFuse) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else jade.inkMuted

                                                Surface(
                                                    color = if (fusePreview.canFuse) {
                                                        jade.coinGold.copy(alpha = 0.14f)
                                                    } else {
                                                        jade.progressTrack.copy(alpha = 0.72f)
                                                    },
                                                    shape = subShape,
                                                    border = BorderStroke(
                                                        0.85.dp,
                                                        if (fusePreview.canFuse) jade.coinGold else jade.borderSubtle
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .alpha(if (fusePreview.canFuse) 1f else 0.80f)
                                                        .clip(subShape)
                                                        .clickable { onFuseEquipment(eq.id) }
                                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                                        .testTag("fuse_eq_${eq.id}")
                                                ) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = fuseLabel,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp
                                                            ),
                                                            color = if (fusePreview.canFuse) jade.coinGold else jade.inkMuted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (fusePreview.isMaxTier || state.majorRealm.order < fusePreview.requiredRealm.order) {
                                                            Text(
                                                                text = if (fusePreview.isMaxTier) "Phẩm chất tối thượng" else "Cần ${fusePreview.requiredRealm.displayName}",
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontFamily = WuxiaMonoFamily,
                                                                    fontSize = 8.6.sp,
                                                                    lineHeight = 11.sp
                                                                ),
                                                                color = fuseDetailColor,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        } else {
                                                            val blankName = fusePreview.requiredBlankDef?.name ?: "Phôi"
                                                            val minName = fusePreview.requiredMineralDef?.name ?: "Khoáng"
                                                            FlowRow(
                                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                                verticalArrangement = Arrangement.spacedBy(1.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Phôi ${fusePreview.ownedBlankCount}/${fusePreview.requiredBlankCount} ($blankName) • Khoáng ${fusePreview.ownedMineralCount}/${fusePreview.requiredMineralCount} ($minName) •",
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontFamily = WuxiaMonoFamily,
                                                                        fontSize = 8.6.sp,
                                                                        lineHeight = 11.sp
                                                                    ),
                                                                    color = fuseDetailColor,
                                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                                )
                                                                InlineCurrencyWithIcons(
                                                                    totalCopper = fusePreview.copperCost,
                                                                    textColor = fuseDetailColor,
                                                                    iconSize = 9.5.dp,
                                                                    fontSize = 8.6f,
                                                                    fontWeight = FontWeight.Normal,
                                                                    spacedBy = 2.dp,
                                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            if (dismantlePreview.isUpgraded || !eq.isDefaultEvolving) {
                                                Spacer(Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    if (dismantlePreview.isUpgraded) {
                                                        val refundText = if (dismantlePreview.refundedMaterials.isNotEmpty()) {
                                                            dismantlePreview.refundedMaterials.entries.joinToString(", ") { (matId, q) ->
                                                                val mName = GameCatalog.equipmentMaterialById(matId)?.name ?: matId
                                                                "+${q}x $mName"
                                                            }
                                                        } else {
                                                            dismantlePreview.reason
                                                        }
                                                        Surface(
                                                            color = if (dismantlePreview.canDismantle) {
                                                                jade.brassGold.copy(alpha = 0.14f)
                                                            } else {
                                                                jade.progressTrack.copy(alpha = 0.72f)
                                                            },
                                                            shape = RectangleShape,
                                                            border = BorderStroke(
                                                                0.85.dp,
                                                                if (dismantlePreview.canDismantle) jade.brassGold else jade.borderSubtle
                                                            ),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .heightIn(min = 48.dp)
                                                                .alpha(if (dismantlePreview.canDismantle) 1f else 0.78f)
                                                                .clickable { onDismantleEquipment(eq.id) }
                                                                .testTag("dismantle_eq_${eq.id}")
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Phân Giải (Hoàn 60% NL)",
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = 10.sp
                                                                    ),
                                                                    color = if (dismantlePreview.canDismantle) jade.coinGold else jade.inkMuted,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    text = refundText,
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontFamily = WuxiaMonoFamily,
                                                                        fontSize = 8.5.sp,
                                                                        lineHeight = 11.sp
                                                                    ),
                                                                    color = if (dismantlePreview.canDismantle) {
                                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                                    } else jade.inkMuted,
                                                                    maxLines = 2,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                    }
                                                    if (!eq.isDefaultEvolving) {
                                                        val hasRefundMats = dismantlePreview.refundedMaterials.isNotEmpty()
                                                        Surface(
                                                            color = jade.cinnabar.copy(alpha = if (jade.isDark) 0.16f else 0.09f),
                                                            shape = RectangleShape,
                                                            border = BorderStroke(0.85.dp, jade.cinnabar.copy(alpha = 0.70f)),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .heightIn(min = 48.dp)
                                                                .clickable { onSellEquipment(eq.id) }
                                                                .testTag("sell_eq_${eq.id}")
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Bán Trang Bị (50%)",
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = 10.sp
                                                                    ),
                                                                    color = jade.cinnabar,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                InlineCurrencyWithIcons(
                                                                    totalCopper = eq.sellPriceCopper,
                                                                    textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    iconSize = 9.5.dp,
                                                                    fontSize = 8.5f,
                                                                    fontWeight = FontWeight.Normal,
                                                                    spacedBy = 2.dp,
                                                                    prefix = if (hasRefundMats) "+" else "Thu về ",
                                                                    suffix = if (hasRefundMats) " & 60% NL" else null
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
    }
}

// ==================== POPUP 5: HÀNH TRANG (ĐAN DƯỢC & THỰC PHẨM) ====================

@Composable
internal fun ConsumablesBagDialog(
    state: GameState,
    ownedPills: List<Pair<ConsumableDef, Int>>,
    ownedFoods: List<Pair<FoodDef, Int>>,
    onUseConsumable: (String) -> Unit,
    onUseConsumableBatch: (String, Int) -> Unit,
    onUseFood: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val listState = rememberLazyListState()
    val totalCount = ownedPills.sumOf { it.second } + ownedFoods.sumOf { it.second }
    val currentStatCap = GameFormulas.statCapFor(state.majorRealm, state.subRealm)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.90f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("consumables_bag_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val iconShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(iconShape)
                                .background(jade.brassGold.copy(alpha = 0.18f))
                                .border(0.8.dp, jade.brassGold.copy(alpha = 0.55f), iconShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = null,
                                tint = jade.coinGold,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = "Hành Trang ($totalCount)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (ownedPills.isEmpty() && ownedFoods.isEmpty()) {
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, jade.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Hành trang hiện đang trống. Hãy ghé Tửu Lâu hoặc Dược Đường tại Thanh Khê Thành để mua lương thực và đan dược.",
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                color = jade.inkMuted,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 350.dp)
                                .sharpVerticalScrollbar(
                                    listState = listState,
                                    trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                    thumbColor = jade.borderBright.copy(alpha = 0.8f),
                                    width = 3.dp
                                ),
                            contentPadding = PaddingValues(end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ownedPills, key = { "pill_${it.first.id}" }) { (pill, qty) ->
                                val statTemperGain = GameFormulas.effectiveConsumableStatTemperGain(pill, currentStatCap)
                                Surface(
                                    color = jade.cardElevated,
                                    shape = JadeCardShape,
                                    border = BorderStroke(0.85.dp, pill.rarity.color.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                                        ) {
                                            RarityItemIconBox(
                                                category = WuxiaItemCategory.PILL,
                                                rarityColor = pill.rarity.color,
                                                size = 40.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${pill.name} (x$qty)",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = pill.rarity.color,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (pill.statTemperCapPct > 0.0) {
                                                        "+${GameFormulas.formatStatValue(statTemperGain)} 5 chỉ số (${pill.statTemperCapPct}% trần) • ${pill.description}"
                                                    } else {
                                                        pill.description
                                                    },
                                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                                                    color = jade.inkMuted,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                InlineCurrencyWithIcons(
                                                    totalCopper = pill.sellPriceCopper,
                                                    textColor = jade.inkMuted,
                                                    iconSize = 10.5.dp,
                                                    fontSize = 10.5f,
                                                    fontWeight = FontWeight.Medium,
                                                    prefix = "Giá bán: "
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (qty >= 10) {
                                                WuxiaBeveledButton(
                                                    text = "x10",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    fontSize = 10.5f,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    onClick = { onUseConsumableBatch(pill.id, 10) },
                                                    modifier = Modifier
                                                        .padding(end = 6.dp)
                                                        .testTag("bag_use10_pill_${pill.id}")
                                                )
                                            }
                                            if (qty > 1) {
                                                WuxiaBeveledButton(
                                                    text = "Tối đa",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    fontSize = 10.5f,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    onClick = { onUseConsumableBatch(pill.id, qty) },
                                                    modifier = Modifier
                                                        .padding(end = 6.dp)
                                                        .testTag("bag_usemax_pill_${pill.id}")
                                                )
                                            }
                                            WuxiaBeveledButton(
                                                text = "Dùng",
                                                tone = WuxiaBevelTone.PINE_JADE,
                                                fontSize = 11f,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                onClick = { onUseConsumable(pill.id) },
                                                modifier = Modifier.testTag("bag_use_pill_${pill.id}")
                                            )
                                        }
                                    }
                                }
                            }

                            items(ownedFoods, key = { "food_${it.first.id}" }) { (food, qty) ->
                                val sat = GameFormulas.effectiveFoodSatietyRestore(food)
                                val statsLine = buildList {
                                    if (food.hpRestore > 0.0) add("+${GameFormulas.formatCompactInt(food.hpRestore)} Sinh Mệnh")
                                    if (food.staminaRestore > 0.0) add("+${GameFormulas.formatCompactInt(food.staminaRestore)} Thể Lực")
                                    if (sat > 0.0) add("+${GameFormulas.formatCompactInt(sat)} Độ No")
                                    if (food.qiBloodGain > 0.0) add("+${GameFormulas.formatCompactInt(food.qiBloodGain)} Khí Huyết")
                                }.joinToString(" • ")
                                Surface(
                                    color = jade.cardElevated,
                                    shape = JadeCardShape,
                                    border = BorderStroke(0.85.dp, jade.staminaEnd.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        RarityItemIconBox(
                                            category = WuxiaItemCategory.FOOD,
                                            rarityColor = jade.staminaEnd,
                                            size = 40.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${food.name} (x$qty)",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = WuxiaDisplayFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = jade.staminaEnd,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (statsLine.isNotEmpty()) {
                                                Text(
                                                    text = statsLine,
                                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                                                    color = jade.inkMuted,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            InlineCurrencyWithIcons(
                                                totalCopper = food.sellPriceCopper,
                                                textColor = jade.inkMuted,
                                                iconSize = 10.5.dp,
                                                fontSize = 10.5f,
                                                fontWeight = FontWeight.Medium,
                                                prefix = "Giá bán: "
                                            )
                                        }
                                        WuxiaBeveledButton(
                                            text = "Dùng",
                                            tone = WuxiaBevelTone.PINE_JADE,
                                            fontSize = 11f,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            onClick = { onUseFood(food.id) },
                                            modifier = Modifier.testTag("bag_use_food_${food.id}")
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

// ==================== POPUP 6: BỔ NGUYÊN TÁI TẠO ====================

@Composable
internal fun BoNguyenTaiTaoDialog(
    state: GameState,
    onUseBoNguyen: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val listState = rememberLazyListState()

    val boNguyenItems = remember(state.consumables, state.crops) {
        buildList {
            state.consumables.entries.forEach { (id, qty) ->
                if (qty > 0) {
                    val def = GameCatalog.consumableById(id)
                    val pts = GameFormulas.boNguyenTaiTaoGainPoints(id)
                    if (def != null && pts > 0.0) {
                        add(Triple(id, "${def.name} (x$qty)", pts to qty))
                    }
                }
            }
            state.crops.entries.forEach { (id, qty) ->
                if (qty > 0) {
                    val seed = GameCatalog.seedByCropId(id)
                    val pts = GameFormulas.boNguyenTaiTaoGainPoints(id)
                    if (seed != null && pts > 0.0) {
                        add(Triple(id, "${seed.cropName} (x$qty)", pts to qty))
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.90f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("bo_nguyen_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Bổ Nguyên Tái Tạo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        color = jade.cardElevated,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.85.dp, jade.brassGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Nền tảng Khí Huyết Phàm Trần: ${state.compressedQiBloodPeak.toInt()}/999",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.coinGold
                            )
                            Text(
                                text = "Dùng kỳ trân dị thảo hoặc Huyết Đan để bồi đắp mốc Khí Huyết nền tảng lên tối đa 999 (điều kiện Thập Tuyệt cảnh giới cao).",
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                                color = jade.inkMuted
                            )
                        }
                    }

                    if (!GameFormulas.canUseBoNguyenTaiTao(state)) {
                        Surface(
                            color = jade.statusSuccess.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.85.dp, jade.statusSuccess.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Căn cơ Khí Huyết đã đạt viên mãn 999/999!",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = jade.statusSuccess,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else if (boNguyenItems.isEmpty()) {
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, jade.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Chưa có linh đan hoặc linh thảo bổ nguyên trong túi. Có thể mua Huyết Khí Đan / Tinh Huyết Yêu Thú tại Đan Dược Đường hoặc thu hoạch Huyết Thảo ở Linh Điền.",
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                color = jade.inkMuted,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp)
                                .sharpVerticalScrollbar(
                                    listState = listState,
                                    trackColor = jade.borderSubtle.copy(alpha = 0.45f),
                                    thumbColor = jade.borderBright.copy(alpha = 0.8f),
                                    width = 3.dp
                                ),
                            contentPadding = PaddingValues(end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(boNguyenItems, key = { it.first }) { (id, label, ptsQty) ->
                                val (pts, qty) = ptsQty
                                Surface(
                                    color = jade.cardElevated,
                                    shape = JadeCardShape,
                                    border = BorderStroke(0.85.dp, jade.borderBright.copy(alpha = 0.50f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = WuxiaDisplayFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "+${pts.toInt()} Khí Huyết nền/món",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                color = jade.statusSuccess
                                            )
                                        }
                                        WuxiaBeveledButton(
                                            text = "x1",
                                            tone = WuxiaBevelTone.PINE_JADE,
                                            fontSize = 10.5f,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            onClick = { onUseBoNguyen(id, 1) },
                                            modifier = Modifier.testTag("bo_nguyen_1_$id")
                                        )
                                        if (qty > 1) {
                                            WuxiaBeveledButton(
                                                text = "Tối đa",
                                                tone = WuxiaBevelTone.BRASS_GOLD,
                                                fontSize = 10.5f,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                onClick = { onUseBoNguyen(id, qty) },
                                                modifier = Modifier.testTag("bo_nguyen_max_$id")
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
