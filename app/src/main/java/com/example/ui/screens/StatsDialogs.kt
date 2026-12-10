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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.model.RegenBreakdown
import com.example.model.StatBlock
import com.example.ui.components.RarityBadge
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt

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
    val qiBloodPercentBonus: Double
) {
    val totalBonus: Double
        get() = fromMartialActive + fromMartialPermanent + fromEquipment + fromEquipmentSet + fromQiBlood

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
        val stageMult = GameFormulas.masteryStage(owned.masteryXp).multiplier
        fromMartialActive += def.statBonus.valueOf(statType) * (0.8 + 0.2 * stageMult)
    }
    if (GameFormulas.isCoreBanMenhActive(state) && GameCatalog.CORE_MARTIAL_ID !in permMastery.masteredArtIds) {
        val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
        val coreMult = GameFormulas.masteryStage(state.coreMartialMasteryXp).multiplier
        fromMartialActive += coreDef.statBonus.valueOf(statType) * (0.8 + 0.2 * coreMult)
    }

    val qiPct = stats.qiBloodPercentBonus
    val fromQiBlood = clampedBase * (qiPct / 100.0)

    return StatSourceBreakdown(
        base = clampedBase,
        rawBase = rawBase,
        statCap = cap,
        fromMartialActive = fromMartialActive,
        fromMartialPermanent = fromMartialPermanent,
        fromEquipment = fromEquipment,
        fromEquipmentSet = fromEquipmentSet,
        fromQiBlood = fromQiBlood,
        qiBloodPercentBonus = qiPct
    )
}

/**
 * Aggregates all currently unlocked 2/4/6 equipment set tier bonuses into concise abbreviated chips
 * (matching `buildPermanentStatBadges` from Tab Tàng Kinh).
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
    if (maxHp > 0.0) badges += "HP +${maxHp.toInt()}"
    if (maxStam > 0.0) badges += "TL +${maxStam.toInt()}"
    if (hpRegen > 0.0) badges += "Hồi HP +${GameFormulas.formatDecimal(hpRegen, 2)}/s"
    if (stamRegen > 0.0) badges += "Hồi TL +${GameFormulas.formatDecimal(stamRegen, 2)}/s"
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
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = row.color.copy(alpha = 0.85f),
                        innerColor = row.color.copy(alpha = 0.30f),
                        cornerAccentColor = row.color,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp
                    )
                    .testTag("stat_source_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = row.icon,
                            contentDescription = null,
                            tint = row.color,
                            modifier = Modifier.size(18.dp)
                        )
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

                    Text(
                        text = row.hint,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                        color = jade.inkMuted
                    )

                    Surface(
                        color = jade.progressTrack,
                        shape = RectangleShape,
                        border = BorderStroke(0.8.dp, jade.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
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
                            StatSourceRow(
                                label = qiPctLabel,
                                value = breakdown.fromQiBlood,
                                isPrefixPlus = true,
                                accent = jade.coinGold
                            )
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
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 14.sp),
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
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = accent.copy(alpha = 0.85f),
                        innerColor = accent.copy(alpha = 0.30f),
                        cornerAccentColor = accent,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp
                    )
                    .testTag("regen_source_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (isHp) Icons.Filled.Favorite else Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        color = jade.progressTrack,
                        shape = RectangleShape,
                        border = BorderStroke(0.8.dp, jade.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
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
                                    text = "${GameFormulas.formatDecimal(breakdown.total, 2)}/s",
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
    val formatted = GameFormulas.formatDecimal(value, 2)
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
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = jade.coinGold,
                            modifier = Modifier.size(19.dp)
                        )
                        Column {
                            Text(
                                text = "Kích Hoạt Bộ Trang Bị",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.coinGold,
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

                    // Active total badges
                    if (activeBadges.isNotEmpty()) {
                        Surface(
                            color = jade.cardElevated,
                            shape = RectangleShape,
                            border = BorderStroke(0.8.dp, jade.coinGold.copy(alpha = 0.50f)),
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
                            .border(0.8.dp, jade.borderSubtle, RectangleShape)
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f), RectangleShape)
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
        ?.let { com.example.model.ItemRarity.fromTier(it).color }
        ?: jade.accentText

    Surface(
        color = if (hasUnlockedTier) jade.cardElevated else MaterialTheme.colorScheme.surface,
        shape = RectangleShape,
        border = BorderStroke(
            width = if (hasUnlockedTier) 1.1.dp else 0.8.dp,
            color = if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.78f) else jade.borderSubtle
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
                Surface(
                    color = if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(
                        0.8.dp,
                        if (hasUnlockedTier) jade.coinGold else jade.borderSubtle
                    )
                ) {
                    Text(
                        text = "$equippedCount/$totalPieces món",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = if (hasUnlockedTier) jade.coinGold else jade.inkMuted,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            color = when {
                                                isEq -> jade.softSky.copy(alpha = 0.65f)
                                                isOwned -> jade.progressTrack.copy(alpha = 0.85f)
                                                else -> jade.progressTrack.copy(alpha = 0.42f)
                                            },
                                            shape = RectangleShape
                                        )
                                        .border(
                                            width = if (isEq) 0.9.dp else 0.6.dp,
                                            color = when {
                                                isEq -> jade.statusSuccess
                                                isOwned -> effRarity.color.copy(alpha = 0.65f)
                                                else -> jade.borderSubtle
                                            },
                                            shape = RectangleShape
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
                                                    else -> jade.inkMuted.copy(alpha = 0.7f)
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
                                                    else -> jade.inkMuted.copy(alpha = 0.6f)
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

            // 2 / 4 / 6 resonance tiers
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                setDef.tiers.forEach { tier ->
                    val unlocked = equippedCount >= tier.requiredCount
                    val alpha = if (unlocked) 1f else 0.55f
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

@Composable
internal fun EquipmentPickerDialog(
    slot: EquipmentSlot,
    state: GameState,
    ownedEquipmentIds: Set<String>,
    activeId: String?,
    onEquipOrUnequip: (String) -> Unit,
    onEnhanceEquipment: (String) -> Unit,
    onFuseEquipment: (String) -> Unit,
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
                color = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.borderBright.copy(alpha = 0.35f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp
                    )
                    .testTag("equipment_picker_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Chọn ${slot.displayName} (${slot.classicalName})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (ownedForSlot.isEmpty()) {
                        Surface(
                            color = jade.progressTrack.copy(alpha = 0.65f),
                            shape = RectangleShape,
                            border = BorderStroke(0.8.dp, jade.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Bạn chưa sở hữu ${slot.displayName.lowercase()} nào. Hãy ghé Thần Binh Phố (Thanh Khê Thành) để thỉnh thêm trang bị.",
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = onGoToEquipmentShop,
                            shape = RectangleShape,
                            border = BorderStroke(0.9.dp, jade.borderBright),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Đến Thần Binh Phố", color = jade.accentText, fontWeight = FontWeight.Bold)
                        }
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

                                    Surface(
                                        color = if (isEq) jade.cardElevated else jade.progressTrack,
                                        shape = RectangleShape,
                                        border = BorderStroke(
                                            0.9.dp,
                                            if (isEq) jade.glowEnd else effRarity.color.copy(alpha = 0.55f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onEquipOrUnequip(eq.id) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = if (effEnh > 0) "${eq.name} +$effEnh" else eq.name,
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = effRarity.color,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    RarityBadge(rarity = effRarity)
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isEq) "Tháo" else "Mặc",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        color = if (isEq) jade.coinGold else jade.statusSuccess
                                                    )
                                                }
                                                if (setLabel != null) {
                                                    Text(
                                                        text = "Thuộc $setLabel • ${eq.style.displayName}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = jade.coinGold
                                                    )
                                                }
                                                Spacer(Modifier.height(3.dp))
                                                Text(
                                                    text = buildStatSummary(
                                                        stats = effStat,
                                                        hpRegen = effHpRegen,
                                                        stamRegen = effStamRegen,
                                                        maxHp = effMaxHp,
                                                        maxStam = effMaxStam
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Spacer(Modifier.height(7.dp))
                                            HorizontalDivider(color = jade.borderSubtle, thickness = 0.6.dp)
                                            Spacer(Modifier.height(7.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                val enhLabel = if (enhPreview.isMaxEnhance) {
                                                    "Cường Hóa (Tối đa +${GameCatalog.MAX_EQUIPMENT_ENHANCE})"
                                                } else {
                                                    "Cường Hóa +${enhPreview.nextEnhance}"
                                                }
                                                val enhDetail = if (enhPreview.isMaxEnhance) {
                                                    "Đã đạt đỉnh"
                                                } else {
                                                    val matName = enhPreview.requiredMaterialDef?.name ?: "Khoáng"
                                                    "${enhPreview.ownedMaterialCount}/${enhPreview.requiredMaterialCount} $matName • ${GameFormulas.formatCurrencyCompact(enhPreview.copperCost)}"
                                                }

                                                Surface(
                                                    color = if (enhPreview.canEnhance) jade.glowStart.copy(alpha = 0.16f) else jade.progressTrack.copy(alpha = 0.7f),
                                                    shape = RectangleShape,
                                                    border = BorderStroke(
                                                        0.85.dp,
                                                        if (enhPreview.canEnhance) jade.glowEnd else jade.borderSubtle
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable(enabled = enhPreview.canEnhance) {
                                                            onEnhanceEquipment(eq.id)
                                                        }
                                                        .padding(horizontal = 7.dp, vertical = 6.dp)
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
                                                        Text(
                                                            text = enhDetail,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = WuxiaMonoFamily,
                                                                fontSize = 8.6.sp,
                                                                lineHeight = 11.sp
                                                            ),
                                                            color = if (enhPreview.canEnhance) MaterialTheme.colorScheme.onSurfaceVariant else jade.inkMuted,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }

                                                val fuseLabel = if (fusePreview.isMaxTier) {
                                                    "Thập Tuyệt (10P)"
                                                } else {
                                                    "Dung Hợp ${fusePreview.nextTier}P"
                                                }
                                                val fuseDetail = if (fusePreview.isMaxTier) {
                                                    "Phẩm chất tối thượng"
                                                } else {
                                                    val blankName = fusePreview.requiredBlankDef?.name ?: "Phôi"
                                                    val minName = fusePreview.requiredMineralDef?.name ?: "Khoáng"
                                                    if (state.majorRealm.order < fusePreview.requiredRealm.order) {
                                                        "Cần ${fusePreview.requiredRealm.displayName}"
                                                    } else {
                                                        "Phôi ${fusePreview.ownedBlankCount}/${fusePreview.requiredBlankCount} ($blankName) • Khoáng ${fusePreview.ownedMineralCount}/${fusePreview.requiredMineralCount} ($minName) • ${GameFormulas.formatCurrencyCompact(fusePreview.copperCost)}"
                                                    }
                                                }

                                                Surface(
                                                    color = if (fusePreview.canFuse) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack.copy(alpha = 0.7f),
                                                    shape = RectangleShape,
                                                    border = BorderStroke(
                                                        0.85.dp,
                                                        if (fusePreview.canFuse) jade.coinGold else jade.borderSubtle
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable(enabled = fusePreview.canFuse) {
                                                            onFuseEquipment(eq.id)
                                                        }
                                                        .padding(horizontal = 7.dp, vertical = 6.dp)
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
                                                        Text(
                                                            text = fuseDetail,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = WuxiaMonoFamily,
                                                                fontSize = 8.6.sp,
                                                                lineHeight = 11.sp
                                                            ),
                                                            color = if (fusePreview.canFuse) MaterialTheme.colorScheme.onSurfaceVariant else jade.inkMuted,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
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

// ==================== POPUP 5: HÀNH TRANG (ĐAN DƯỢC & THỰC PHẨM) ====================

@Composable
internal fun ConsumablesBagDialog(
    ownedPills: List<Pair<ConsumableDef, Int>>,
    ownedFoods: List<Pair<FoodDef, Int>>,
    onUseConsumable: (String) -> Unit,
    onUseFood: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val listState = rememberLazyListState()
    val totalCount = ownedPills.sumOf { it.second } + ownedFoods.sumOf { it.second }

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
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.borderBright.copy(alpha = 0.35f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp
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
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Medication,
                            contentDescription = null,
                            tint = jade.accentText,
                            modifier = Modifier.size(18.dp)
                        )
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
                        Text(
                            text = "Hành trang hiện đang trống.",
                            style = MaterialTheme.typography.bodySmall,
                            color = jade.inkMuted
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 340.dp)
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
                                Surface(
                                    color = jade.progressTrack,
                                    shape = RectangleShape,
                                    border = BorderStroke(0.8.dp, pill.rarity.color.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${pill.name} (x$qty)",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = pill.rarity.color,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = pill.description,
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                                                color = jade.inkMuted,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { onUseConsumable(pill.id) },
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = jade.glowStart,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag("bag_use_pill_${pill.id}")
                                        ) {
                                            Text("Dùng", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            items(ownedFoods, key = { "food_${it.first.id}" }) { (food, qty) ->
                                val sat = GameFormulas.effectiveFoodSatietyRestore(food)
                                val statsLine = buildList {
                                    if (food.hpRestore > 0.0) add("+${food.hpRestore.toInt()} Sinh Mệnh")
                                    if (food.staminaRestore > 0.0) add("+${food.staminaRestore.toInt()} Thể Lực")
                                    if (sat > 0.0) add("+${sat.toInt()} Độ No")
                                    if (food.qiBloodGain > 0.0) add("+${food.qiBloodGain.toInt()} Khí Huyết")
                                }.joinToString(" • ")
                                Surface(
                                    color = jade.progressTrack,
                                    shape = RectangleShape,
                                    border = BorderStroke(0.8.dp, jade.staminaEnd.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${food.name} (x$qty)",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = jade.staminaEnd,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = statsLine,
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                                                color = jade.inkMuted,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { onUseFood(food.id) },
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = jade.glowStart,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag("bag_use_food_${food.id}")
                                        ) {
                                            Text("Dùng", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
