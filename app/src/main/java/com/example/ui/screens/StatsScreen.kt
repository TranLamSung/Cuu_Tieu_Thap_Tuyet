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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ActiveEquipmentSetInfo
import com.example.model.ComputedStats
import com.example.model.EquipmentDef
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.RegenBreakdown
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily

private enum class RegenPopupKind {
    HP,
    STAMINA
}

/**
 * Tab 2 [Căn Cốt]:
 * - Khu vực Ngũ Đại Căn Cốt tối giản 1 dòng mỗi chỉ số + nút & Popup "Võ Đạo Chí"
 * - Khu vực Hồi Phục 1 dòng/thẻ + Popup chi tiết nguồn hồi phục
 * - Hệ thống Trang Bị 6 ô (Vũ Khí, Mũ, Áo, Quần, Hài, Ngọc Bội) + Kích Hoạt Bộ Trang Bị (2/4/6 món)
 * - Túi Đan Dược sử dụng nhanh
 */
@Composable
fun StatsScreen(
    state: GameState,
    stats: ComputedStats,
    onEquipOrUnequip: (String) -> Unit,
    onUseConsumable: (String) -> Unit,
    onGoToEquipmentShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var pickingSlot by remember { mutableStateOf<EquipmentSlot?>(null) }
    var showVoDaoChi by remember { mutableStateOf(false) }
    var regenPopupKind by remember { mutableStateOf<RegenPopupKind?>(null) }

    val statRows = listOf(
        StatRowData(
            name = "Sức Mạnh",
            hint = "Tăng uy lực ngoại công & quyền cước thực chiến.",
            base = stats.base.strength,
            bonus = stats.totalBonus.strength,
            icon = Icons.Filled.FitnessCenter,
            color = Color(0xFFFB7185)
        ),
        StatRowData(
            name = "Thể Chất",
            hint = "Tăng Sinh Lực tối đa (+6 HP/điểm) & sức bền gân cốt.",
            base = stats.base.vitality,
            bonus = stats.totalBonus.vitality,
            icon = Icons.Filled.Shield,
            color = Color(0xFF34D399)
        ),
        StatRowData(
            name = "Thân Pháp",
            hint = "Tăng Thể Lực tối đa (+3 TL/điểm) & độ linh hoạt né tránh.",
            base = stats.base.agility,
            bonus = stats.totalBonus.agility,
            icon = Icons.AutoMirrored.Filled.DirectionsRun,
            color = Color(0xFF38BDF8)
        ),
        StatRowData(
            name = "Tinh Thần",
            hint = "Tăng hiệu suất vận công chu thiên (+1.5% mỗi điểm).",
            base = stats.base.spirit,
            bonus = stats.totalBonus.spirit,
            icon = Icons.Filled.Psychology,
            color = Color(0xFFC084FC)
        ),
        StatRowData(
            name = "Ngộ Tính",
            hint = "Tăng tốc lĩnh ngộ bí tịch & hiệu suất chu thiên (+2.5%/điểm).",
            base = stats.base.comprehension,
            bonus = stats.totalBonus.comprehension,
            icon = Icons.Filled.Lightbulb,
            color = Color(0xFFFBBF24)
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Ngũ Đại Căn Cốt (Tối giản + nút Võ Đạo Chí)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(16.dp)
                            .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Ngũ Đại Căn Cốt",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (state.majorRealm == MajorRealm.PHAM_NHAN) {
                            "Khóa trần: 10"
                        } else {
                            "Trần ${state.majorRealm.displayName}: ${stats.statCap}"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily),
                        color = jade.accentText
                    )
                    Surface(
                        color = jade.cardElevated,
                        shape = RectangleShape,
                        border = BorderStroke(0.9.dp, jade.coinGold.copy(alpha = 0.72f)),
                        modifier = Modifier
                            .clickable { showVoDaoChi = true }
                            .testTag("vo_dao_chi_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Võ Đạo Chí",
                                tint = jade.coinGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Võ Đạo Chí",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = jade.coinGold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            JadeCard(
                highlighted = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    statRows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = row.icon,
                                contentDescription = "${row.name}: ${row.hint}",
                                tint = row.color,
                                modifier = Modifier.size(18.dp)
                            )
                            GlowingProgressBar(
                                progress = (row.base.toFloat() / stats.statCap.toFloat()).coerceIn(0f, 1f),
                                startColor = row.color.copy(alpha = 0.65f),
                                endColor = row.color,
                                height = 8.dp,
                                accessibleLabel = "${row.name} ${row.base}/${stats.statCap}",
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = GameFormulas.formatStatWithBonus(row.base, row.bonus),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = jade.accentText,
                                maxLines = 1,
                                modifier = Modifier.testTag("stat_value_${row.name}")
                            )
                        }
                    }
                }
            }
        }

        // 2. Khu vực Hồi Phục (1 dòng/thẻ + bấm để mở Popup Nguồn Hồi Phục)
        item {
            SectionHeader(title = "Hồi Phục", trailing = "Chạm xem nguồn")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JadeCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("regen_hp_card"),
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 11.dp),
                    onClick = { regenPopupKind = RegenPopupKind.HP }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Hồi Sinh Lực",
                            tint = jade.hpEnd,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Hồi Sinh Lực: ${GameFormulas.formatDecimal(stats.hpRegenPerSec, 2)}/s",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = jade.hpEnd,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                JadeCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("regen_stamina_card"),
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 11.dp),
                    onClick = { regenPopupKind = RegenPopupKind.STAMINA }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Hồi Thể Lực",
                            tint = jade.staminaEnd,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Hồi Thể Lực: ${GameFormulas.formatDecimal(stats.staminaRegenPerSec, 2)}/s",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = jade.staminaEnd,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3. Hệ Thống Trang Bị Võ Lâm (6 Ô: 2 cột x 3 hàng) & Kích Hoạt Bộ Trang Bị
        item {
            SectionHeader(
                title = "Trang Bị Võ Lâm",
                trailing = "${state.equippedBySlot.size}/6 ô"
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val slots = EquipmentSlot.entries
                slots.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { slot ->
                            EquipmentSlotCard(
                                slot = slot,
                                equipped = state.equippedBySlot[slot]?.let { GameCatalog.equipmentById(it) },
                                ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == slot },
                                onClick = { pickingSlot = slot },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            EquipmentSetActivationPanel(
                activeSets = stats.activeEquipmentSets,
                modifier = Modifier.testTag("equipment_set_panel")
            )
        }

        // 4. Túi Đan Dược dùng nhanh
        val ownedPills = state.consumables.entries
            .mapNotNull { (id, qty) ->
                if (qty <= 0) null else GameCatalog.consumableById(id)?.let { it to qty }
            }
        if (ownedPills.isNotEmpty()) {
            item {
                Spacer(Modifier.height(2.dp))
                SectionHeader(title = "Túi Đan Dược", trailing = "${ownedPills.sumOf { it.second }} viên")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ownedPills.forEach { (pill, qty) ->
                        JadeCard(contentPadding = PaddingValues(11.dp)) {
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
                                        imageVector = Icons.Filled.Medication,
                                        contentDescription = null,
                                        tint = pill.rarity.color,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "${pill.name} (x$qty)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = pill.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = jade.inkMuted,
                                            maxLines = 2
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { onUseConsumable(pill.id) },
                                    shape = RectangleShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = jade.glowStart,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text("Dùng", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    // Popup 1: Chọn Trang Bị theo Ô
    pickingSlot?.let { slot ->
        EquipmentPickerDialog(
            slot = slot,
            ownedEquipmentIds = state.ownedEquipmentIds,
            activeId = state.equippedBySlot[slot],
            onEquipOrUnequip = { eqId ->
                onEquipOrUnequip(eqId)
                pickingSlot = null
            },
            onGoToEquipmentShop = {
                pickingSlot = null
                onGoToEquipmentShop()
            },
            onDismiss = { pickingSlot = null }
        )
    }

    // Popup 2: Võ Đạo Chí (Cẩm nang cơ chế)
    if (showVoDaoChi) {
        VoDaoChiDialog(
            state = state,
            stats = stats,
            statRows = statRows,
            onDismiss = { showVoDaoChi = false }
        )
    }

    // Popup 3: Chi tiết Nguồn Hồi Phục
    regenPopupKind?.let { kind ->
        RegenSourceDialog(
            kind = kind,
            breakdown = if (kind == RegenPopupKind.HP) stats.hpRegenBreakdown else stats.staminaRegenBreakdown,
            onDismiss = { regenPopupKind = null }
        )
    }
}

private data class StatRowData(
    val name: String,
    val hint: String,
    val base: Int,
    val bonus: Int,
    val icon: ImageVector,
    val color: Color
)

@Composable
private fun EquipmentSlotCard(
    slot: EquipmentSlot,
    equipped: EquipmentDef?,
    ownedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val slotIcon = when (slot) {
        EquipmentSlot.WEAPON -> Icons.Filled.Hardware
        EquipmentSlot.HELMET -> Icons.Filled.Security
        EquipmentSlot.ARMOR -> Icons.Filled.Checkroom
        EquipmentSlot.PANTS -> Icons.Filled.Layers
        EquipmentSlot.BOOTS -> Icons.Filled.Hiking
        EquipmentSlot.ACCESSORY -> Icons.Filled.Spa
    }
    val setName = equipped?.setId?.let { GameCatalog.equipmentSetById(it)?.name }

    JadeCard(
        highlighted = equipped != null,
        borderColor = equipped?.rarity?.color?.copy(alpha = 0.72f),
        contentPadding = PaddingValues(10.dp),
        onClick = onClick,
        modifier = modifier.testTag("equip_slot_${slot.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = slotIcon,
                    contentDescription = slot.displayName,
                    tint = equipped?.rarity?.color ?: jade.inkMuted,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = slot.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (ownedCount > 0) {
                Text(
                    text = "Có $ownedCount",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 10.sp),
                    color = jade.accentText
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        if (equipped == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RectangleShape)
                    .background(jade.progressTrack)
                    .border(0.7.dp, jade.borderBright.copy(alpha = 0.22f), RectangleShape)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (ownedCount > 0) "Chạm để mặc" else "Trống",
                    style = MaterialTheme.typography.bodySmall,
                    color = jade.inkMuted
                )
            }
        } else {
            Text(
                text = equipped.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                RarityBadge(rarity = equipped.rarity)
                if (setName != null) {
                    Text(
                        text = setName.removePrefix("Bộ "),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = jade.coinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = buildStatSummary(
                    stats = equipped.statBonus,
                    hpRegen = equipped.hpRegenBonus,
                    stamRegen = equipped.staminaRegenBonus,
                    maxHp = equipped.maxHpBonus,
                    maxStam = equipped.maxStaminaBonus
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = 9.5.sp
                ),
                color = jade.accentText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EquipmentSetActivationPanel(
    activeSets: List<ActiveEquipmentSetInfo>,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val hasUnlockedTier = activeSets.any { info ->
        info.setDef.tiers.any { info.equippedCount >= it.requiredCount }
    }

    JadeCard(
        highlighted = hasUnlockedTier,
        borderColor = if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.7f) else null,
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kích Hoạt Bộ Trang Bị",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (hasUnlockedTier) jade.coinGold else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (activeSets.isEmpty()) "Chưa kích hoạt" else "${activeSets.size} bộ đang mặc",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                color = if (hasUnlockedTier) jade.statusSuccess else jade.inkMuted
            )
        }

        Spacer(Modifier.height(6.dp))

        if (activeSets.isEmpty()) {
            Text(
                text = "Mặc từ 2 / 4 / 6 món cùng Bộ (Thanh Phong, Hàn Thiết, Lưu Vân Cửu Tiêu) để kích hoạt chỉ số cộng hưởng.",
                style = MaterialTheme.typography.bodySmall,
                color = jade.inkMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeSets.forEach { info ->
                    Surface(
                        color = jade.progressTrack,
                        shape = RectangleShape,
                        border = BorderStroke(
                            0.8.dp,
                            if (info.equippedCount >= 2) jade.coinGold.copy(alpha = 0.55f) else jade.borderSubtle
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = info.setDef.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (info.equippedCount >= 2) jade.coinGold else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${info.equippedCount}/${info.totalPieces} món",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (info.equippedCount >= 2) jade.statusSuccess else jade.inkMuted
                                )
                            }

                            info.setDef.tiers.forEach { tier ->
                                val unlocked = info.equippedCount >= tier.requiredCount
                                val rowAlpha = if (unlocked) 1f else 0.52f
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = (if (unlocked) jade.statusSuccess else jade.inkMuted).copy(alpha = rowAlpha),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "[${tier.requiredCount} món]",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = (if (unlocked) jade.coinGold else jade.inkMuted).copy(alpha = rowAlpha)
                                    )
                                    Text(
                                        text = tier.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = (if (unlocked) MaterialTheme.colorScheme.onSurface else jade.inkMuted).copy(alpha = rowAlpha),
                                        modifier = Modifier.weight(1f)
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

@Composable
private fun EquipmentPickerDialog(
    slot: EquipmentSlot,
    ownedEquipmentIds: Set<String>,
    activeId: String?,
    onEquipOrUnequip: (String) -> Unit,
    onGoToEquipmentShop: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val ownedForSlot = remember(ownedEquipmentIds, slot) {
        ownedEquipmentIds
            .mapNotNull { GameCatalog.equipmentById(it) }
            .filter { it.slot == slot }
            .sortedByDescending { it.rarity.ordinal }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RectangleShape,
            modifier = Modifier
                .fillMaxWidth()
                .ancientDoubleFrame(
                    outerColor = jade.borderBright,
                    innerColor = jade.borderBright.copy(alpha = 0.35f),
                    cornerAccentColor = jade.coinGold,
                    outerWidth = 1.2.dp,
                    inset = 3.dp,
                    cornerLength = 8.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chọn ${slot.displayName} (${slot.classicalName})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Đóng",
                            tint = jade.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (ownedForSlot.isEmpty()) {
                    Text(
                        text = "Bạn chưa sở hữu ${slot.displayName.lowercase()} nào. Ghé Thần Binh Phố tại Phường Thị để thỉnh trang bị.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onGoToEquipmentShop,
                        shape = RectangleShape,
                        border = BorderStroke(0.9.dp, jade.borderBright),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Đến Thần Binh Phố", color = jade.accentText, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ownedForSlot.forEach { eq ->
                            val isEq = eq.id == activeId
                            val setLabel = eq.setId?.let { GameCatalog.equipmentSetById(it)?.name }
                            Surface(
                                color = if (isEq) jade.cardElevated else jade.progressTrack,
                                shape = RectangleShape,
                                border = BorderStroke(
                                    0.9.dp,
                                    if (isEq) jade.glowEnd else eq.rarity.color.copy(alpha = 0.50f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEquipOrUnequip(eq.id) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = eq.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = eq.rarity.color,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isEq) "Đang mặc (Chạm tháo)" else "Trang bị",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isEq) jade.accentText else jade.statusSuccess
                                        )
                                    }
                                    if (setLabel != null) {
                                        Text(
                                            text = "Thuộc $setLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = jade.coinGold
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = buildStatSummary(
                                            stats = eq.statBonus,
                                            hpRegen = eq.hpRegenBonus,
                                            stamRegen = eq.staminaRegenBonus,
                                            maxHp = eq.maxHpBonus,
                                            maxStam = eq.maxStaminaBonus
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RectangleShape,
                    border = BorderStroke(0.9.dp, jade.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đóng", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun VoDaoChiDialog(
    state: GameState,
    stats: ComputedStats,
    statRows: List<StatRowData>,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val isLockedBonus = state.majorRealm != MajorRealm.PHAM_NHAN

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RectangleShape,
            modifier = Modifier
                .fillMaxWidth()
                .ancientDoubleFrame(
                    outerColor = jade.coinGold.copy(alpha = 0.82f),
                    innerColor = jade.borderBright.copy(alpha = 0.36f),
                    cornerAccentColor = jade.coinGold,
                    outerWidth = 1.2.dp,
                    inset = 3.dp,
                    cornerLength = 9.dp
                )
                .testTag("vo_dao_chi_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = jade.coinGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Võ Đạo Chí — Cẩm Nang Tu Hành",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = jade.coinGold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Đóng Võ Đạo Chí",
                            tint = jade.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Ngũ Đại Căn Cốt
                    VoDaoSectionBox(title = "1. Ý Nghĩa Ngũ Đại Căn Cốt") {
                        statRows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = row.icon,
                                    contentDescription = row.name,
                                    tint = row.color,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${row.name}: ${GameFormulas.formatStatWithBonus(row.base, row.bonus)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = row.hint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = jade.inkMuted
                                    )
                                }
                            }
                        }
                    }

                    // 2. Quy tắc Khóa trần căn cốt theo Cảnh Giới
                    VoDaoSectionBox(title = "2. Quy Tắc Khóa Trần Theo Cảnh Giới") {
                        Text(
                            text = "Mỗi đại cảnh giới giới hạn chỉ số gốc tối đa (hiển thị dạng Gốc (+Cộng Thêm)). Các phần cộng thêm từ Trang Bị, Bí Tịch Viên Mãn & Khí Huyết không bị khóa trần.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        MajorRealm.entries.forEach { realm ->
                            val isCurrent = realm == state.majorRealm
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isCurrent) jade.cardElevated else Color.Transparent)
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isCurrent) "▶ ${realm.displayName}" else realm.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isCurrent) jade.coinGold else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Trần ${realm.baseStatCap}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isCurrent) jade.coinGold else jade.accentText
                                )
                            }
                        }
                    }

                    // 3. Thưởng Nén Khí Huyết (101–999)
                    VoDaoSectionBox(title = "3. Thưởng Nén Khí Huyết (101–999)") {
                        Text(
                            text = "Tại cảnh giới Phàm Nhân, từ mốc 101 Khí Huyết trở lên, mỗi 1 điểm cộng thêm +0.1% vào 5 chỉ số gốc (tối đa +89.9% ở mức 999) và quy đổi 999 Khí Huyết = 1.000 Nội Kình khi đột phá Minh Kình.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(jade.cardElevated)
                                .border(0.8.dp, jade.coinGold.copy(alpha = 0.55f), RectangleShape)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isLockedBonus) "Thưởng hiện tại (Đã chốt):" else "Thưởng hiện tại (Phàm Nhân):",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "+${GameFormulas.formatDecimal(stats.qiBloodPercentBonus, 1)}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.coinGold
                            )
                        }
                    }

                    // 4. Quy tắc Bộ Trang Bị Võ Lâm
                    VoDaoSectionBox(title = "4. Quy Tắc Kích Hoạt Bộ Trang Bị") {
                        Text(
                            text = "Nhân vật mang được 6 món (Vũ Khí, Mũ, Áo, Quần, Hài, Ngọc Bội). Khi mặc đủ 2 / 4 / 6 món thuộc cùng một Bộ (Bộ Thanh Phong, Bộ Hàn Thiết, Bộ Lưu Vân Cửu Tiêu), hệ thống tự động mở khóa chỉ số cộng hưởng tương ứng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = jade.glowStart,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đã Hiểu", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VoDaoSectionBox(
    title: String,
    content: @Composable () -> Unit
) {
    val jade = JadeTheme.colors
    Surface(
        color = jade.progressTrack,
        shape = RectangleShape,
        border = BorderStroke(0.8.dp, jade.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = jade.accentText
            )
            content()
        }
    }
}

@Composable
private fun RegenSourceDialog(
    kind: RegenPopupKind,
    breakdown: RegenBreakdown,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val isHp = kind == RegenPopupKind.HP
    val title = if (isHp) "Nguồn Hồi Sinh Lực" else "Nguồn Hồi Thể Lực"
    val accent = if (isHp) jade.hpEnd else jade.staminaEnd

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RectangleShape,
            modifier = Modifier
                .fillMaxWidth()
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isHp) Icons.Filled.Favorite else Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Đóng",
                            tint = jade.inkMuted,
                            modifier = Modifier.size(17.dp)
                        )
                    }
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
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accent
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RectangleShape,
                    border = BorderStroke(0.9.dp, jade.borderBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đóng", color = jade.accentText, fontWeight = FontWeight.Bold)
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
            style = MaterialTheme.typography.bodySmall,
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
