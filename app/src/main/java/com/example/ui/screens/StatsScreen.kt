package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.model.ActiveEquipmentSetInfo
import com.example.model.ComputedStats
import com.example.model.EquipmentDef
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Tab 2 [Căn Cốt] — Cổ phong vuông vức (0.dp / RectangleShape), vừa khít 100% khung hình chính (không cuộn dọc):
 * - Ngũ Đại Căn Cốt: hiển thị rõ khóa trần theo từng Đại Cảnh Giới (Quy luật 9–10: Phàm Trần 10 → Tiên Thiên 70), chạm mở Popup nguồn chỉ số.
 * - Hồi Phục: 2 thẻ 1 dòng (Sinh Lực / Thể Lực), chạm mở Popup nguồn hồi phục.
 * - Trang Bị Võ Lâm (7 ô): Mũ, Áo, Quần, Giày, Găng Tay, Vũ Khí, Phụ Kiện bố trí xung quanh hình nhân vật trung tâm, hiện rõ 10 bậc phẩm chất.
 * - Kích Hoạt Bộ Trang Bị: 1 thẻ tổng duy nhất đồng bộ bố cục Truyền Thừa, chạm mở Popup toàn bộ danh sách Bộ.
 */
@Composable
fun StatsScreen(
    state: GameState,
    stats: ComputedStats,
    onEquipOrUnequip: (String) -> Unit,
    onEnhanceEquipment: (String) -> Unit,
    onFuseEquipment: (String) -> Unit,
    onUseConsumable: (String) -> Unit,
    onUseFood: (String) -> Unit,
    onGoToEquipmentShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var pickingSlot by remember { mutableStateOf<EquipmentSlot?>(null) }
    var selectedStat by remember { mutableStateOf<StatRowData?>(null) }
    var regenPopupKind by remember { mutableStateOf<RegenPopupKind?>(null) }
    var showEquipmentSetsDialog by remember { mutableStateOf(false) }
    var showConsumablesDialog by remember { mutableStateOf(false) }

    val statRows = remember(stats) {
        listOf(
            StatRowData(
                type = StatType.LUC_DAO,
                name = "Lực Đạo",
                hint = "Tăng uy lực ngoại công & lực công phá thực chiến.",
                base = stats.base.lucDao,
                bonus = stats.totalBonus.lucDao,
                icon = Icons.Filled.FitnessCenter,
                color = Color(0xFFFB7185)
            ),
            StatRowData(
                type = StatType.THAN_PHAP,
                name = "Thân Pháp",
                hint = "Tăng tốc độ hồi Thể Lực (+0.005/s mỗi điểm) & độ linh hoạt né tránh.",
                base = stats.base.thanPhap,
                bonus = stats.totalBonus.thanPhap,
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                color = Color(0xFF38BDF8)
            ),
            StatRowData(
                type = StatType.THE_PHACH,
                name = "Thể Phách",
                hint = "Tăng Sinh Mệnh tối đa (+6/điểm) & hồi Sinh Mệnh (+0.004/s mỗi điểm).",
                base = stats.base.thePhach,
                bonus = stats.totalBonus.thePhach,
                icon = Icons.Filled.Shield,
                color = Color(0xFF34D399)
            ),
            StatRowData(
                type = StatType.NGO_TINH,
                name = "Ngộ Tính",
                hint = "Tăng tốc lĩnh ngộ bí tịch (+1.5%/điểm) & hiệu suất tu luyện (+2.2%/điểm).",
                base = stats.base.ngoTinh,
                bonus = stats.totalBonus.ngoTinh,
                icon = Icons.Filled.Lightbulb,
                color = Color(0xFFFBBF24)
            ),
            StatRowData(
                type = StatType.CAN_CO,
                name = "Căn Cơ",
                hint = "Tăng hiệu suất vận kình chu thiên (+1.3%/điểm) & nền tảng võ đạo.",
                base = stats.base.canCo,
                bonus = stats.totalBonus.canCo,
                icon = Icons.Filled.Psychology,
                color = Color(0xFFC084FC)
            )
        )
    }

    val ownedPills = remember(state.consumables) {
        state.consumables.entries.mapNotNull { (id, qty) ->
            if (qty <= 0) null else GameCatalog.consumableById(id)?.let { it to qty }
        }
    }
    val ownedFoods = remember(state.foods) {
        state.foods.entries.mapNotNull { (id, qty) ->
            if (qty <= 0) null else GameCatalog.foodById(id)?.let { it to qty }
        }
    }
    val totalBagCount = remember(ownedPills, ownedFoods) {
        ownedPills.sumOf { it.second } + ownedFoods.sumOf { it.second }
    }

    val capStr = GameFormulas.formatStatValue(stats.statCap)
    val capLabel = if (state.majorRealm == MajorRealm.PHAM_TRAN) {
        "Khóa trần: $capStr"
    } else {
        "Trần ${state.majorRealm.displayName} (${state.subRealm.shortLabel}): $capStr"
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 500.dp
        val isUltraTight = availH < 450.dp
        val isTight = availH < 520.dp
        val isTall = availH >= 565.dp

        val outerVertPad = 2.dp
        val sectionGap = 2.dp
        val headerGap = 0.dp
        val statRowHeight = when {
            isUltraTight -> 18.dp
            isTight -> 20.dp
            isTall -> 24.dp
            else -> 22.dp
        }
        val regenCardHeight = when {
            isUltraTight -> 26.dp
            isTight -> 29.dp
            else -> 32.dp
        }
        val paperDollHeight = when {
            isUltraTight -> 144.dp
            isTight -> 164.dp
            isTall -> 196.dp
            else -> 176.dp
        }
        val equipSlotGap = if (isUltraTight) 3.dp else 4.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = outerVertPad),
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {
            // ==================== 1. NGŨ ĐẠI CĂN CỐT ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactStatsSectionHeader(
                    title = "Ngũ Đại Căn Cốt",
                    trailingText = capLabel,
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(jade.cardElevated, MaterialTheme.colorScheme.surface)),
                            RectangleShape
                        )
                        .ancientDoubleFrame(
                            outerColor = jade.borderBright,
                            innerColor = jade.borderBright.copy(alpha = 0.28f),
                            cornerAccentColor = jade.coinGold,
                            outerWidth = 1.1.dp,
                            inset = 2.5.dp,
                            cornerLength = 6.dp
                        )
                        .padding(
                            horizontal = 9.dp,
                            vertical = if (isUltraTight) 4.dp else if (isTight) 5.dp else 7.dp
                        )
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(if (isUltraTight) 2.dp else 3.dp)
                    ) {
                        statRows.forEach { row ->
                            val valueText = GameFormulas.formatStatWithBonus(row.base, row.bonus)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(statRowHeight)
                                    .semantics {
                                        contentDescription = "${row.name} $valueText. Chạm để xem nguồn chỉ số."
                                    }
                                    .clickable(role = Role.Button) { selectedStat = row }
                                    .padding(horizontal = 2.dp)
                                    .testTag("stat_row_${row.type.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = row.icon,
                                    contentDescription = null,
                                    tint = row.color,
                                    modifier = Modifier.size(if (isUltraTight) 14.dp else 15.dp)
                                )
                                Text(
                                    text = row.name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (isUltraTight) 10.sp else 10.6.sp,
                                        lineHeight = 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(61.dp)
                                )
                                GlowingProgressBar(
                                    progress = if (stats.statCap > 0.0) (row.base / stats.statCap).toFloat().coerceIn(0f, 1f) else 0f,
                                    startColor = row.color.copy(alpha = 0.65f),
                                    endColor = row.color,
                                    height = if (isUltraTight) 6.dp else 7.dp,
                                    accessibleLabel = "${row.name} ${GameFormulas.formatStatValue(row.base)}/${GameFormulas.formatStatValue(stats.statCap)}",
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = valueText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (isUltraTight) 10.8.sp else 11.4.sp,
                                        lineHeight = 14.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = jade.accentText,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("stat_value_${row.name}")
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = jade.inkMuted.copy(alpha = 0.72f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ==================== 2. HỒI PHỤC ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactStatsSectionHeader(
                    title = "Hồi Phục",
                    trailingText = null,
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactRegenCard(
                        icon = Icons.Filled.Favorite,
                        label = "Hồi Sinh Lực: ${GameFormulas.formatDecimal(stats.hpRegenPerSec, 2)}/s",
                        accent = jade.hpEnd,
                        height = regenCardHeight,
                        compact = isUltraTight,
                        onClick = { regenPopupKind = RegenPopupKind.HP },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("regen_hp_card")
                    )
                    CompactRegenCard(
                        icon = Icons.Filled.Bolt,
                        label = "Hồi Thể Lực: ${GameFormulas.formatDecimal(stats.staminaRegenPerSec, 2)}/s",
                        accent = jade.staminaEnd,
                        height = regenCardHeight,
                        compact = isUltraTight,
                        onClick = { regenPopupKind = RegenPopupKind.STAMINA },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("regen_stamina_card")
                    )
                }
            }

            // ==================== 3. TRANG BỊ VÕ LÂM (7 Ô) ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactStatsSectionHeader(
                    title = "Trang Bị Võ Lâm",
                    trailingText = "${state.equippedBySlot.size}/7 ô",
                    compact = isTight,
                    actionSlot = if (totalBagCount > 0) {
                        {
                            Surface(
                                color = jade.cardElevated,
                                shape = RectangleShape,
                                border = BorderStroke(0.85.dp, jade.coinGold.copy(alpha = 0.72f)),
                                modifier = Modifier
                                    .clickable(role = Role.Button) { showConsumablesDialog = true }
                                    .testTag("consumables_bag_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Medication,
                                        contentDescription = "Mở Hành Trang",
                                        tint = jade.coinGold,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Túi ($totalBagCount)",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp,
                                            lineHeight = 13.sp
                                        ),
                                        color = jade.coinGold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else null
                )
                Spacer(Modifier.height(headerGap))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(paperDollHeight),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Cột Trái: Mũ • Áo • Quần
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(equipSlotGap)
                    ) {
                        listOf(EquipmentSlot.MU, EquipmentSlot.AO, EquipmentSlot.QUAN).forEach { slot ->
                            EquipmentSlotCard(
                                slot = slot,
                                state = state,
                                equipped = state.equippedBySlot[slot]?.let { GameCatalog.equipmentById(it) },
                                ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == slot },
                                compact = isUltraTight || isTight,
                                onClick = { pickingSlot = slot },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }
                    }

                    // Cột Giữa: Hình Nhân Vật Trung Tâm + Phụ Kiện bên dưới
                    Column(
                        modifier = Modifier
                            .weight(1.04f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(equipSlotGap)
                    ) {
                        CultivatorPaperDollCard(
                            state = state,
                            activeSetCount = stats.activeEquipmentSets.count { info ->
                                info.setDef.tiers.any { info.equippedCount >= it.requiredCount }
                            },
                            compact = isUltraTight || isTight,
                            modifier = Modifier
                                .weight(2f)
                                .fillMaxWidth()
                        )
                        EquipmentSlotCard(
                            slot = EquipmentSlot.PHU_KIEN,
                            state = state,
                            equipped = state.equippedBySlot[EquipmentSlot.PHU_KIEN]?.let { GameCatalog.equipmentById(it) },
                            ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == EquipmentSlot.PHU_KIEN },
                            compact = isUltraTight || isTight,
                            onClick = { pickingSlot = EquipmentSlot.PHU_KIEN },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }

                    // Cột Phải: Vũ Khí • Găng Tay • Giày
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(equipSlotGap)
                    ) {
                        listOf(EquipmentSlot.VU_KHI, EquipmentSlot.GANG_TAY, EquipmentSlot.GIAY).forEach { slot ->
                            EquipmentSlotCard(
                                slot = slot,
                                state = state,
                                equipped = state.equippedBySlot[slot]?.let { GameCatalog.equipmentById(it) },
                                ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == slot },
                                compact = isUltraTight || isTight,
                                onClick = { pickingSlot = slot },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // ==================== 4. KÍCH HOẠT BỘ TRANG BỊ (1 THẺ TỔNG DUY NHẤT) ====================
            EquipmentSetSummaryBar(
                activeSets = stats.activeEquipmentSets,
                compact = isTight,
                onClick = { showEquipmentSetsDialog = true },
                modifier = Modifier.testTag("equipment_set_panel")
            )
        }
    }

    // Popup 1: Nguồn chi tiết từng chỉ số Ngũ Đại Căn Cốt
    selectedStat?.let { row ->
        val breakdown = remember(state, stats, row.type) {
            computeStatSourceBreakdown(state = state, stats = stats, statType = row.type)
        }
        StatSourceDialog(
            row = row,
            breakdown = breakdown,
            onDismiss = { selectedStat = null }
        )
    }

    // Popup 2: Nguồn Hồi Phục (Sinh Lực / Thể Lực)
    regenPopupKind?.let { kind ->
        RegenSourceDialog(
            kind = kind,
            breakdown = if (kind == RegenPopupKind.HP) stats.hpRegenBreakdown else stats.staminaRegenBreakdown,
            onDismiss = { regenPopupKind = null }
        )
    }

    // Popup 3: Chọn Trang Bị theo Ô
    pickingSlot?.let { slot ->
        EquipmentPickerDialog(
            slot = slot,
            state = state,
            ownedEquipmentIds = state.ownedEquipmentIds,
            activeId = state.equippedBySlot[slot],
            onEquipOrUnequip = { eqId ->
                onEquipOrUnequip(eqId)
                pickingSlot = null
            },
            onEnhanceEquipment = onEnhanceEquipment,
            onFuseEquipment = onFuseEquipment,
            onGoToEquipmentShop = {
                pickingSlot = null
                onGoToEquipmentShop()
            },
            onDismiss = { pickingSlot = null }
        )
    }

    // Popup 4: Danh sách toàn bộ Bộ Trang Bị Võ Lâm (cố định chiều cao + thanh cuộn)
    if (showEquipmentSetsDialog) {
        EquipmentSetsCatalogDialog(
            state = state,
            activeSets = stats.activeEquipmentSets,
            onDismiss = { showEquipmentSetsDialog = false }
        )
    }

    // Popup 5: Hành Trang dùng đan dược & thực phẩm đã mua
    if (showConsumablesDialog) {
        ConsumablesBagDialog(
            ownedPills = ownedPills,
            ownedFoods = ownedFoods,
            onUseConsumable = onUseConsumable,
            onUseFood = onUseFood,
            onDismiss = { showConsumablesDialog = false }
        )
    }
}

@Composable
private fun CompactStatsSectionHeader(
    title: String,
    trailingText: String?,
    compact: Boolean,
    actionSlot: (@Composable () -> Unit)? = null
) {
    val jade = JadeTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(if (compact) 12.dp else 14.dp)
                    .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 12.5.sp else 13.5.sp,
                    lineHeight = 16.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }

        if (trailingText != null || actionSlot != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                actionSlot?.invoke()
                if (trailingText != null) {
                    Text(
                        text = trailingText,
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
        }
    }
}

@Composable
private fun CompactRegenCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    height: Dp,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .height(height)
            .background(MaterialTheme.colorScheme.surface, RectangleShape)
            .border(0.9.dp, jade.borderBright.copy(alpha = 0.45f), RectangleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(if (compact) 13.dp else 14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 10.5.sp,
                    lineHeight = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CultivatorPaperDollCard(
    state: GameState,
    activeSetCount: Int,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val auraColor = when {
        activeSetCount > 0 -> jade.coinGold
        state.equippedBySlot.isNotEmpty() -> jade.glowEnd
        else -> jade.borderBright.copy(alpha = 0.65f)
    }

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom)),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = auraColor.copy(alpha = 0.85f),
                innerColor = jade.borderBright.copy(alpha = 0.28f),
                cornerAccentColor = jade.coinGold,
                outerWidth = 1.05.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .padding(horizontal = 6.dp, vertical = if (compact) 4.dp else 6.dp)
            .testTag("cultivator_paper_doll")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = state.characterName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 9.2.sp else 10.sp,
                    lineHeight = 12.sp
                ),
                color = jade.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val h = size.height
                    val w = size.width
                    val inkColor = auraColor.copy(alpha = 0.88f)
                    val fillColor = auraColor.copy(alpha = 0.14f)

                    // Khung bát quái vuông cổ phong phía sau nhân vật
                    val frameSize = minOf(w * 0.72f, h * 0.72f)
                    drawRect(
                        color = auraColor.copy(alpha = 0.18f),
                        topLeft = Offset(cx - frameSize / 2f, h * 0.5f - frameSize / 2f),
                        size = Size(frameSize, frameSize),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Bóng người võ giả cổ phong (Đầu / Đạo bào / Tay áo / Đan điền)
                    val headR = (h * 0.11f).coerceIn(5.dp.toPx(), 11.dp.toPx())
                    drawCircle(
                        color = fillColor,
                        radius = headR,
                        center = Offset(cx, h * 0.22f)
                    )
                    drawCircle(
                        color = inkColor,
                        radius = headR,
                        center = Offset(cx, h * 0.22f),
                        style = Stroke(width = 1.3.dp.toPx())
                    )

                    val bodyPath = Path().apply {
                        moveTo(cx - w * 0.22f, h * 0.40f)
                        lineTo(cx + w * 0.22f, h * 0.40f)
                        lineTo(cx + w * 0.30f, h * 0.70f)
                        lineTo(cx + w * 0.18f, h * 0.70f)
                        lineTo(cx + w * 0.21f, h * 0.90f)
                        lineTo(cx - w * 0.21f, h * 0.90f)
                        lineTo(cx - w * 0.18f, h * 0.70f)
                        lineTo(cx - w * 0.30f, h * 0.70f)
                        close()
                    }
                    drawPath(bodyPath, color = fillColor)
                    drawPath(bodyPath, color = inkColor, style = Stroke(width = 1.3.dp.toPx()))

                    // Đai lưng & ấn đan điền
                    drawLine(
                        color = jade.coinGold.copy(alpha = 0.85f),
                        start = Offset(cx - w * 0.17f, h * 0.62f),
                        end = Offset(cx + w * 0.17f, h * 0.62f),
                        strokeWidth = 1.3.dp.toPx()
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.progressTrack.copy(alpha = 0.72f), RectangleShape)
                    .border(0.6.dp, auraColor.copy(alpha = 0.45f), RectangleShape)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.majorRealm.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 8.sp else 8.8.sp,
                        lineHeight = 11.sp
                    ),
                    color = auraColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EquipmentSlotCard(
    slot: EquipmentSlot,
    state: GameState,
    equipped: EquipmentDef?,
    ownedCount: Int,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val slotIcon = when (slot) {
        EquipmentSlot.MU -> Icons.Filled.Security
        EquipmentSlot.AO -> Icons.Filled.Checkroom
        EquipmentSlot.QUAN -> Icons.Filled.Layers
        EquipmentSlot.GIAY -> Icons.Filled.Hiking
        EquipmentSlot.GANG_TAY -> Icons.Filled.PanTool
        EquipmentSlot.VU_KHI -> Icons.Filled.Hardware
        EquipmentSlot.PHU_KIEN -> Icons.Filled.Spa
    }
    val effTier = equipped?.let { GameFormulas.effectiveEquipmentTier(state, it) } ?: 1
    val effEnh = equipped?.let { GameFormulas.effectiveEquipmentEnhance(state, it.id) } ?: 0
    val effRarity = equipped?.let { GameFormulas.effectiveEquipmentRarity(state, it) }
    val effStats = equipped?.let { GameFormulas.effectiveEquipmentStatBonus(it, effTier, effEnh) }
    val effHpRegen = equipped?.let { GameFormulas.effectiveEquipmentHpRegenBonus(it, effTier, effEnh) } ?: 0.0
    val effStamRegen = equipped?.let { GameFormulas.effectiveEquipmentStaminaRegenBonus(it, effTier, effEnh) } ?: 0.0
    val effMaxHp = equipped?.let { GameFormulas.effectiveEquipmentMaxHpBonus(it, effTier, effEnh) } ?: 0.0
    val effMaxStam = equipped?.let { GameFormulas.effectiveEquipmentMaxStaminaBonus(it, effTier, effEnh) } ?: 0.0
    val borderColor = effRarity?.color?.copy(alpha = 0.78f) ?: jade.borderBright.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .background(
                if (equipped != null) jade.cardElevated else MaterialTheme.colorScheme.surface,
                RectangleShape
            )
            .border(if (equipped != null) 1.dp else 0.85.dp, borderColor, RectangleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = if (compact) 2.5.dp else 3.5.dp)
            .testTag("equip_slot_${slot.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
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
                        imageVector = slotIcon,
                        contentDescription = slot.displayName,
                        tint = effRarity?.color ?: jade.inkMuted,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = slot.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compact) 8.6.sp else 9.2.sp,
                            lineHeight = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (effRarity != null) {
                    Text(
                        text = if (effEnh > 0) "${effRarity.displayName} +$effEnh" else effRarity.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 7.5.sp else 8.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = effRarity.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (ownedCount > 0) {
                    Text(
                        text = "Có $ownedCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 7.8.sp else 8.2.sp,
                            lineHeight = 10.sp
                        ),
                        color = jade.accentText,
                        maxLines = 1
                    )
                }
            }

            if (equipped == null || effStats == null || effRarity == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 2.dp)
                        .background(jade.progressTrack.copy(alpha = 0.72f), RectangleShape)
                        .border(0.6.dp, jade.borderBright.copy(alpha = 0.22f), RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (ownedCount > 0) "Chạm mặc" else "Trống",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 8.5.sp else 9.2.sp,
                            lineHeight = 11.sp
                        ),
                        color = jade.inkMuted,
                        maxLines = 1
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = equipped.name,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 9.4.sp else 10.sp,
                            lineHeight = 12.sp
                        ),
                        color = effRarity.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildStatSummary(
                            stats = effStats,
                            hpRegen = effHpRegen,
                            stamRegen = effStamRegen,
                            maxHp = effMaxHp,
                            maxStam = effMaxStam
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 7.8.sp else 8.3.sp,
                            lineHeight = 10.sp
                        ),
                        color = jade.accentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Single compact clickable summary card synced directly with `PermanentAttributesSummaryBar`
 * on Tab Tàng Kinh (abbreviated `FlowRow` chips + vertically centered right progress badge + chevron).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EquipmentSetSummaryBar(
    activeSets: List<ActiveEquipmentSetInfo>,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val unlockedSetCount = remember(activeSets) {
        activeSets.count { info -> info.setDef.tiers.any { info.equippedCount >= it.requiredCount } }
    }
    val hasUnlockedTier = unlockedSetCount > 0
    val badges = remember(activeSets) { buildActiveEquipmentSetBadges(activeSets) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (hasUnlockedTier) jade.cardElevated else jade.progressTrack.copy(alpha = 0.60f),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.78f) else jade.borderBright.copy(alpha = 0.42f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = if (hasUnlockedTier) jade.coinGold else jade.borderBright,
                outerWidth = 1.05.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .semantics {
                contentDescription = "Kích hoạt bộ trang bị, $unlockedSetCount trên ${GameCatalog.equipmentSets.size} bộ kích hoạt. Chạm để xem chi tiết."
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = if (compact) 5.5.dp else 7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.5.dp else 3.5.dp)
            ) {
                Text(
                    text = "Kích Hoạt Bộ Trang Bị",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.8.sp else 12.6.sp,
                        lineHeight = 15.sp
                    ),
                    color = if (hasUnlockedTier) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (!hasUnlockedTier || badges.isEmpty()) {
                    val wearingHint = activeSets.firstOrNull()?.let {
                        "Đang mặc ${it.equippedCount}/7 ${it.setDef.name.removePrefix("Bộ ")}. Chạm xem chi tiết."
                    } ?: "Mặc 2 / 4 / 6 / 7 món cùng bộ. Chạm xem chi tiết."
                    Text(
                        text = wearingHint,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = if (compact) 10.sp else 10.6.sp,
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
                                    .padding(horizontal = 4.5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (compact) 8.4.sp else 9.sp,
                                        lineHeight = 12.5.sp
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

            // Right progress badge vertically centered across the entire card
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    color = if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(
                        0.85.dp,
                        if (hasUnlockedTier) jade.coinGold else jade.borderBright.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = "$unlockedSetCount/${GameCatalog.equipmentSets.size} Bộ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp
                        ),
                        color = if (hasUnlockedTier) jade.coinGold else jade.accentText,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (hasUnlockedTier) jade.coinGold else jade.inkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
