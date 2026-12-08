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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ComputedStats
import com.example.model.EquipmentDef
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Tab 2 [Chỉ Số]:
 * - 5 Base stats (Sức Mạnh, Thể Chất, Thân Pháp, Tinh Thần, Ngộ Tính) with Phàm Nhân cap at 10,
 *   displayed in "10 (+X)" format.
 * - HP / Stamina regeneration details (0.09/s base + bonus)
 * - Permanent Khí Huyết +% bonus readout
 * - 4 Equipment slots with interactive swap/unequip picker
 * - Quick-use owned Đan Dược bag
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

    val statRows = listOf(
        StatRowData("Sức Mạnh", "Tăng uy lực ngoại công & quyền cước", stats.base.strength, stats.totalBonus.strength, Icons.Filled.FitnessCenter, Color(0xFFFB7185)),
        StatRowData("Thể Chất", "Tăng Sinh Lực tối đa & độ bền gân cốt", stats.base.vitality, stats.totalBonus.vitality, Icons.Filled.Shield, Color(0xFF34D399)),
        StatRowData("Thân Pháp", "Tăng Thể Lực tối đa & độ linh hoạt", stats.base.agility, stats.totalBonus.agility, Icons.Filled.DirectionsRun, Color(0xFF38BDF8)),
        StatRowData("Tinh Thần", "Tăng hiệu suất vận công chu thiên (+1.5%/đ)", stats.base.spirit, stats.totalBonus.spirit, Icons.Filled.Psychology, Color(0xFFC084FC)),
        StatRowData("Ngộ Tính", "Tăng tốc lĩnh ngộ thuần thục & chu thiên (+2.5%/đ)", stats.base.comprehension, stats.totalBonus.comprehension, Icons.Filled.Lightbulb, Color(0xFFFBBF24))
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 5 Core Base Stats Card
        item {
            SectionHeader(
                title = "Ngũ Đại Căn Cốt",
                trailing = if (state.majorRealm == MajorRealm.PHAM_NHAN) {
                    "Khóa trần: 10"
                } else {
                    "Trần ${state.majorRealm.displayName}: ${stats.statCap}"
                }
            )
            JadeCard(
                highlighted = true,
                contentPadding = PaddingValues(13.dp)
            ) {
                if (state.majorRealm == MajorRealm.PHAM_NHAN) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(jade.progressTrack)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = jade.coinGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Phàm Nhân khóa trần gốc ở mức 10. Chỉ số cộng thêm hiển thị dạng \"10 (+X)\" từ Trang bị, Võ học & thưởng +% Khí Huyết.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    statRows.forEach { row ->
                        val isAtCap = row.base >= stats.statCap
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                        imageVector = row.icon,
                                        contentDescription = null,
                                        tint = row.color,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = row.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isAtCap) {
                                                Spacer(Modifier.width(5.dp))
                                                Text(
                                                    text = "TRẦN",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = jade.coinGold,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(jade.coinGold.copy(alpha = 0.16f))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = row.hint,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = jade.inkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = GameFormulas.formatStatWithBonus(row.base, row.bonus),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.accentText,
                                    modifier = Modifier.testTag("stat_value_${row.name}")
                                )
                            }
                            GlowingProgressBar(
                                progress = (row.base.toFloat() / stats.statCap.toFloat()).coerceIn(0f, 1f),
                                startColor = row.color.copy(alpha = 0.65f),
                                endColor = row.color,
                                height = 6.dp
                            )
                        }
                    }
                }
            }
        }

        // Regeneration & Permanent Khí Huyết Bonus Grid
        item {
            SectionHeader(title = "Hồi Phục & Nền Tảng Khí Huyết")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JadeCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = jade.hpEnd, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hồi Sinh Lực", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${GameFormulas.formatDecimal(stats.hpRegenPerSec, 2)} / s",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                        color = jade.hpEnd
                    )
                    Text(
                        text = "Gốc 0.09/s • +${GameFormulas.formatDecimal(stats.hpRegenPerSec - 0.09, 2)}/s",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 9.5.sp),
                        color = jade.inkMuted
                    )
                }

                JadeCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = jade.staminaEnd, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hồi Thể Lực", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${GameFormulas.formatDecimal(stats.staminaRegenPerSec, 2)} / s",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                        color = jade.staminaEnd
                    )
                    Text(
                        text = "Gốc 0.09/s • +${GameFormulas.formatDecimal(stats.staminaRegenPerSec - 0.09, 2)}/s",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 9.5.sp),
                        color = jade.inkMuted
                    )
                }
            }
        }

        item {
            val isLockedBonus = state.majorRealm != MajorRealm.PHAM_NHAN
            val bonusPct = stats.qiBloodPercentBonus
            JadeCard(
                highlighted = bonusPct > 0.0,
                borderColor = jade.coinGold.copy(alpha = 0.55f),
                contentPadding = PaddingValues(13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLockedBonus) "Thưởng Khí Huyết Vĩnh Viễn (Đã Chốt)" else "Thưởng Nén Khí Huyết (101–999)",
                            style = MaterialTheme.typography.titleSmall,
                            color = jade.coinGold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isLockedBonus) {
                                "Kế thừa vĩnh viễn từ nền tảng Phàm Nhân, cộng trực tiếp vào 5 chỉ số cơ bản."
                            } else {
                                "Mỗi điểm Khí Huyết từ 101 đến 999 cộng +0.1% (tối đa +89.9% ở 999) và quy đổi 999 = 1 Nội Kình."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "+${GameFormulas.formatDecimal(bonusPct, 1)}%",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = jade.coinGold,
                        modifier = Modifier.testTag("qiblood_bonus_percent")
                    )
                }
            }
        }

        // 4 Equipment Slots
        item {
            SectionHeader(
                title = "Ô Trang Bị",
                trailing = "${state.equippedBySlot.size}/4 ô"
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val slots = EquipmentSlot.entries
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EquipmentSlotCard(
                        slot = slots[0],
                        equipped = state.equippedBySlot[slots[0]]?.let { GameCatalog.equipmentById(it) },
                        ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == slots[0] },
                        onClick = { pickingSlot = slots[0] },
                        modifier = Modifier.weight(1f)
                    )
                    EquipmentSlotCard(
                        slot = slots[1],
                        equipped = state.equippedBySlot[slots[1]]?.let { GameCatalog.equipmentById(it) },
                        ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == slots[1] },
                        onClick = { pickingSlot = slots[1] },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EquipmentSlotCard(
                        slot = slots[2],
                        equipped = state.equippedBySlot[slots[2]]?.let { GameCatalog.equipmentById(it) },
                        ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == slots[2] },
                        onClick = { pickingSlot = slots[2] },
                        modifier = Modifier.weight(1f)
                    )
                    EquipmentSlotCard(
                        slot = slots[3],
                        equipped = state.equippedBySlot[slots[3]]?.let { GameCatalog.equipmentById(it) },
                        ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == slots[3] },
                        onClick = { pickingSlot = slots[3] },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Owned Consumables Quick-Use Pouch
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

    // Slot picker dialog
    pickingSlot?.let { slot ->
        val ownedForSlot = state.ownedEquipmentIds
            .mapNotNull { GameCatalog.equipmentById(it) }
            .filter { it.slot == slot }
            .sortedByDescending { it.rarity.ordinal }
        val activeId = state.equippedBySlot[slot]

        AlertDialog(
            onDismissRequest = { pickingSlot = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "Chọn ${slot.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                if (ownedForSlot.isEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Bạn chưa sở hữu ${slot.displayName.lowercase()} nào. Ghé Thần Binh Phố tại Phường Thị để mua.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                pickingSlot = null
                                onGoToEquipmentShop()
                            },
                            border = BorderStroke(0.9.dp, jade.borderBright)
                        ) {
                            Text("Đến Thần Binh Phố", color = jade.accentText)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ownedForSlot.forEach { eq ->
                            val isEq = eq.id == activeId
                            Surface(
                                color = if (isEq) jade.cardElevated else jade.progressTrack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    0.9.dp,
                                    if (isEq) jade.glowEnd else eq.rarity.color.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onEquipOrUnequip(eq.id)
                                        pickingSlot = null
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = eq.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = eq.rarity.color
                                        )
                                        Text(
                                            text = if (isEq) "Đang mặc (Chạm tháo)" else "Trang bị",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isEq) jade.accentText else jade.statusSuccess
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
            },
            confirmButton = {
                TextButton(onClick = { pickingSlot = null }) {
                    Text("Đóng", color = jade.accentText)
                }
            }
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
        EquipmentSlot.ARMOR -> Icons.Filled.Checkroom
        EquipmentSlot.ACCESSORY -> Icons.Filled.Spa
        EquipmentSlot.BOOTS -> Icons.Filled.Hiking
    }

    JadeCard(
        highlighted = equipped != null,
        borderColor = equipped?.rarity?.color?.copy(alpha = 0.72f),
        contentPadding = PaddingValues(11.dp),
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
                    contentDescription = null,
                    tint = equipped?.rarity?.color ?: jade.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = slot.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (ownedCount > 0) {
                Text(
                    text = "Có $ownedCount",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                    color = jade.accentText
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        if (equipped == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(jade.progressTrack)
                    .border(0.7.dp, jade.borderBright.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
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
            RarityBadge(rarity = equipped.rarity)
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
