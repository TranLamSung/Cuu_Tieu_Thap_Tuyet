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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MartialArtDef
import com.example.model.MartialType
import com.example.model.OwnedMartialArt
import com.example.model.StatBlock
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Tab 1 [Võ Học]:
 * - Top half: Active equipped Công Pháp (2 slots) & Võ Kỹ (3 slots)
 * - Bottom half: Owned library of purchased Công Pháp / Võ Kỹ with Phẩm chất & Độ thuần thục bar
 */
@Composable
fun MartialArtsScreen(
    state: GameState,
    onToggleEquip: (String) -> Unit,
    onGoToManualShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var filterType by remember { mutableStateOf<MartialType?>(null) }

    val ownedPairs = remember(state.ownedMartialArts, filterType) {
        state.ownedMartialArts.values
            .mapNotNull { owned ->
                val def = GameCatalog.martialArtById(owned.id) ?: return@mapNotNull null
                if (filterType != null && def.type != filterType) return@mapNotNull null
                def to owned
            }
            .sortedWith(
                compareByDescending<Pair<MartialArtDef, OwnedMartialArt>> { it.first.rarity.ordinal }
                    .thenBy { it.first.type.ordinal }
            )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // TOP HALF: Equipped Công Pháp Slots
        item {
            SectionHeader(
                title = "Công Pháp Đang Kích Hoạt",
                trailing = "${state.equippedCongPhapIds.size}/${GameCatalog.MAX_CONG_PHAP_SLOTS} ô"
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (slotIndex in 0 until GameCatalog.MAX_CONG_PHAP_SLOTS) {
                    val artId = state.equippedCongPhapIds.getOrNull(slotIndex)
                    val label = if (slotIndex == 0) "Chính Công (100%)" else "Phụ Công (55%)"
                    ActiveMartialSlotCard(
                        slotLabel = label,
                        artId = artId,
                        owned = artId?.let { state.ownedMartialArts[it] },
                        isCongPhap = true,
                        onUnequip = { if (artId != null) onToggleEquip(artId) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // TOP HALF: Equipped Võ Kỹ Slots
        item {
            Spacer(Modifier.height(2.dp))
            SectionHeader(
                title = "Võ Kỹ Đang Kích Hoạt",
                trailing = "${state.equippedVoKyIds.size}/${GameCatalog.MAX_VO_KY_SLOTS} ô"
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (slotIndex in 0 until GameCatalog.MAX_VO_KY_SLOTS) {
                    val artId = state.equippedVoKyIds.getOrNull(slotIndex)
                    ActiveMartialSlotCard(
                        slotLabel = "Ô Võ Kỹ ${slotIndex + 1}",
                        artId = artId,
                        owned = artId?.let { state.ownedMartialArts[it] },
                        isCongPhap = false,
                        onUnequip = { if (artId != null) onToggleEquip(artId) },
                        compactRow = true
                    )
                }
            }
        }

        // Divider + BOTTOM HALF: Owned Martial Library
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(
                title = "Tàng Kinh Các (Đã Sở Hữu)",
                trailing = "${state.ownedMartialArts.size} cuốn"
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                val chipColors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = jade.glowStart.copy(alpha = 0.24f),
                    selectedLabelColor = jade.accentText,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilterChip(
                    selected = filterType == null,
                    onClick = { filterType = null },
                    label = { Text("Tất cả") },
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filterType == null,
                        borderColor = jade.borderBright.copy(alpha = 0.3f),
                        selectedBorderColor = jade.glowEnd
                    )
                )
                FilterChip(
                    selected = filterType == MartialType.CONG_PHAP,
                    onClick = { filterType = MartialType.CONG_PHAP },
                    label = { Text("Công Pháp") },
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filterType == MartialType.CONG_PHAP,
                        borderColor = jade.borderBright.copy(alpha = 0.3f),
                        selectedBorderColor = jade.glowEnd
                    )
                )
                FilterChip(
                    selected = filterType == MartialType.VO_KY,
                    onClick = { filterType = MartialType.VO_KY },
                    label = { Text("Võ Kỹ") },
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = filterType == MartialType.VO_KY,
                        borderColor = jade.borderBright.copy(alpha = 0.3f),
                        selectedBorderColor = jade.glowEnd
                    )
                )
            }
        }

        if (ownedPairs.isEmpty()) {
            item {
                JadeCard(
                    contentPadding = PaddingValues(20.dp),
                    onClick = onGoToManualShop
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoStories,
                            contentDescription = null,
                            tint = jade.inkMuted,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "Chưa có bí tịch võ học nào",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Nhập môn Võ Quán (10 Bạc) để nhận Bát Đoạn Cẩm, hoặc ghé Tàng Thư Các tại Phường Thị.",
                            style = MaterialTheme.typography.bodySmall,
                            color = jade.inkMuted
                        )
                        OutlinedButton(
                            onClick = onGoToManualShop,
                            border = BorderStroke(0.9.dp, jade.borderBright),
                            modifier = Modifier.testTag("empty_go_manual_shop")
                        ) {
                            Text("Đến Tàng Thư Các", color = jade.accentText)
                        }
                    }
                }
            }
        } else {
            items(ownedPairs, key = { it.first.id }) { (def, owned) ->
                val isEquipped = def.id in state.equippedCongPhapIds || def.id in state.equippedVoKyIds
                OwnedMartialBookCard(
                    def = def,
                    owned = owned,
                    isEquipped = isEquipped,
                    onToggleEquip = { onToggleEquip(def.id) }
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ActiveMartialSlotCard(
    slotLabel: String,
    artId: String?,
    owned: OwnedMartialArt?,
    isCongPhap: Boolean,
    onUnequip: () -> Unit,
    modifier: Modifier = Modifier,
    compactRow: Boolean = false
) {
    val jade = JadeTheme.colors
    val def = artId?.let { GameCatalog.martialArtById(it) }

    if (def == null || owned == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(jade.progressTrack.copy(alpha = 0.85f))
                .border(0.9.dp, jade.borderBright.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = if (compactRow) 12.dp else 18.dp),
            contentAlignment = if (compactRow) Alignment.CenterStart else Alignment.Center
        ) {
            if (compactRow) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AddCircleOutline,
                        contentDescription = null,
                        tint = jade.inkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$slotLabel • Trống (chọn bên dưới để gắn)",
                        style = MaterialTheme.typography.bodySmall,
                        color = jade.inkMuted
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = jade.inkMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = slotLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = jade.inkMuted
                    )
                    Text(
                        text = "Ô trống",
                        style = MaterialTheme.typography.bodySmall,
                        color = jade.inkMuted.copy(alpha = 0.75f)
                    )
                }
            }
        }
        return
    }

    val stage = GameFormulas.masteryStage(owned.masteryXp)
    JadeCard(
        highlighted = true,
        borderColor = def.rarity.color.copy(alpha = 0.72f),
        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 9.dp),
        modifier = modifier
    ) {
        if (compactRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FlashOn,
                        contentDescription = null,
                        tint = def.rarity.color,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = def.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${def.rarity.displayName} • ${stage.label} (${stage.percentTotal}%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = def.rarity.color
                        )
                    }
                }
                IconButton(
                    onClick = onUnequip,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Tháo ${def.name}",
                        tint = jade.inkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slotLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = jade.accentText,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Tháo ${def.name}",
                    tint = jade.inkMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(onClick = onUnequip)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = def.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            RarityBadge(rarity = def.rarity)
            Spacer(Modifier.height(6.dp))
            GlowingProgressBar(
                progress = stage.progressInTier,
                startColor = def.rarity.color.copy(alpha = 0.7f),
                endColor = def.rarity.color,
                height = 10.dp,
                labelLeft = stage.label,
                labelRight = "x${GameFormulas.formatDecimal(stage.multiplier, 2)}"
            )
        }
    }
}

@Composable
private fun OwnedMartialBookCard(
    def: MartialArtDef,
    owned: OwnedMartialArt,
    isEquipped: Boolean,
    onToggleEquip: () -> Unit
) {
    val jade = JadeTheme.colors
    val stage = GameFormulas.masteryStage(owned.masteryXp)
    JadeCard(
        highlighted = isEquipped,
        borderColor = if (isEquipped) jade.glowEnd.copy(alpha = 0.85f) else def.rarity.color.copy(alpha = 0.42f),
        contentPadding = PaddingValues(13.dp),
        modifier = Modifier.testTag("owned_art_${def.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RarityBadge(rarity = def.rarity)
                    Surface(
                        color = jade.cardElevated,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = def.type.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = def.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.width(8.dp))
            if (isEquipped) {
                OutlinedButton(
                    onClick = onToggleEquip,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, jade.borderBright),
                    modifier = Modifier.testTag("toggle_equip_${def.id}")
                ) {
                    Text("Tháo", color = jade.accentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onToggleEquip,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = jade.glowStart,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("toggle_equip_${def.id}")
                ) {
                    Text("Gắn", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = def.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(6.dp))
        Text(
            text = buildStatSummary(def.statBonus, def.baseCycleYield, def.hpRegenBonus, def.staminaRegenBonus),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
            color = jade.accentText
        )

        Spacer(Modifier.height(8.dp))
        GlowingProgressBar(
            progress = (owned.masteryXp / 1000.0).toFloat().coerceIn(0f, 1f),
            startColor = def.rarity.color.copy(alpha = 0.72f),
            endColor = def.rarity.color,
            height = 14.dp,
            labelLeft = "Thuần thục: ${stage.label} (x${GameFormulas.formatDecimal(stage.multiplier, 2)})",
            labelRight = "${GameFormulas.formatDecimal(owned.masteryXp, 0)} / 1000"
        )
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
