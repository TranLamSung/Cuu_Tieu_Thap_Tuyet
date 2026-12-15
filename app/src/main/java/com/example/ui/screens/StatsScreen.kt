package com.example.ui.screens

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.example.ui.components.EquipmentSlotSilhouetteIcon
import com.example.ui.components.InkWashCultivatorSilhouette
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.thapTuyetShimmer
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.RarityThapTuyet
import com.example.ui.theme.RarityThapTuyetGold
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Tab 2 [Căn Cốt] — Thủy Mặc Cổ Phong & Giấy Tuyên Chỉ (vừa khít 1 màn hình, không cuộn dọc):
 * - Ngũ Đại Căn Cốt: thanh tiến trình bo tròn mượt + chỉ số gốc (+cộng thêm) + nút [>] xem nguồn chỉ số.
 * - Hồi Phục: 2 thẻ giấy dó nâng nổi hiển thị Hồi Sinh Lực & Hồi Thể Lực (chạm xem nguồn).
 * - Trang Bị Võ Lâm (7 ô): Bố cục 3 cột quanh kiếm khách thủy mặc đứng trên trận đồ Bát Quái, nút Túi Đồ & chấm báo đỏ.
 * - Kích Hoạt Bộ Trang Bị: Thẻ tổng hợp chân trang với nút ấn triện số bộ kích hoạt.
 */
@Composable
fun StatsScreen(
    state: GameState,
    stats: ComputedStats,
    onEquipOrUnequip: (String) -> Unit,
    onEnhanceEquipment: (String) -> Unit,
    onFuseEquipment: (String) -> Unit,
    onUseConsumable: (String) -> Unit,
    onUseConsumableBatch: (String, Int) -> Unit,
    onUseBoNguyenTaiTao: (String, Int) -> Unit,
    onUseFood: (String) -> Unit,
    onGoToEquipmentShop: () -> Unit,
    onOpenExpedition: () -> Unit = {},
    onDismantleEquipment: (String) -> Unit = {},
    onSellEquipment: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var pickingSlot by remember { mutableStateOf<EquipmentSlot?>(null) }
    var selectedStat by remember { mutableStateOf<StatRowData?>(null) }
    var regenPopupKind by remember { mutableStateOf<RegenPopupKind?>(null) }
    var showEquipmentSetsDialog by remember { mutableStateOf(false) }
    var showConsumablesDialog by remember { mutableStateOf(false) }
    var showBoNguyenDialog by remember { mutableStateOf(false) }

    val statRows = remember(stats) {
        listOf(
            StatRowData(
                type = StatType.LUC_DAO,
                name = "Lực Đạo",
                hint = "Tăng tiền công Làm Thuê (+${GameFormulas.formatDecimal(stats.jobWageBonusPct, 1)}% / tối đa +50%) • Giảm Tu Vi đột phá (-${GameFormulas.formatDecimal(stats.breakthroughDiscountPct, 1)}% / tối đa -20%) • Tăng ngoại công.",
                base = stats.base.lucDao,
                bonus = stats.totalBonus.lucDao,
                icon = Icons.Filled.FitnessCenter,
                color = Color(0xFFD65344)
            ),
            StatRowData(
                type = StatType.THAN_PHAP,
                name = "Thân Pháp",
                hint = "Rút ngắn 1 Chu Thiên xuống ${GameFormulas.formatDecimal(stats.chuThienDurationSec, 1)}s (9.0s → tối thiểu 4.5s) • Tăng hồi Thể Lực (+0.005/s mỗi điểm) & né tránh.",
                base = stats.base.thanPhap,
                bonus = stats.totalBonus.thanPhap,
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                color = Color(0xFF3996C8)
            ),
            StatRowData(
                type = StatType.THE_PHACH,
                name = "Thể Phách",
                hint = "Tăng MaxHP (+${GameFormulas.formatDecimal(stats.thePhachMaxHpPercentBonus, 1)}% baseMaxHp, +6/điểm) • Giảm hao Thể Lực Chu Thiên (-${GameFormulas.formatDecimal(stats.cycleStaminaDiscountPct, 1)}% / tối đa -25%) • Hồi Sinh Mệnh.",
                base = stats.base.thePhach,
                bonus = stats.totalBonus.thePhach,
                icon = Icons.Filled.Shield,
                color = Color(0xFF3A9B74)
            ),
            StatRowData(
                type = StatType.NGO_TINH,
                name = "Ngộ Tính",
                hint = "Khuếch đại sản lượng Tu Vi Chu Thiên (+2.2%/điểm) & tốc độ EXP Đài Treo.",
                base = stats.base.ngoTinh,
                bonus = stats.totalBonus.ngoTinh,
                icon = Icons.Filled.Lightbulb,
                color = Color(0xFFD89D32)
            ),
            StatRowData(
                type = StatType.CAN_CO,
                name = "Căn Cơ",
                hint = "Khuếch đại sản lượng Tu Vi Chu Thiên (+1.3%/điểm) & nền tảng võ đạo.",
                base = stats.base.canCo,
                bonus = stats.totalBonus.canCo,
                icon = Icons.Filled.Psychology,
                color = Color(0xFF9C69C8)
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

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 540.dp
        val isUltraTight = availH < 465.dp
        val isTight = availH < 535.dp

        val outerVertPad = if (isUltraTight) 3.dp else 5.dp
        val sectionGap = if (isUltraTight) 4.dp else if (isTight) 5.dp else 7.dp
        val headerGap = if (isUltraTight) 2.dp else 3.dp
        val statRowHeight = when {
            isUltraTight -> 18.dp
            isTight -> 21.dp
            else -> 24.dp
        }
        val regenCardHeight = when {
            isUltraTight -> 28.dp
            isTight -> 31.dp
            else -> 35.dp
        }
        val equipSlotGap = if (isUltraTight) 4.dp else 5.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .padding(horizontal = 12.dp, vertical = outerVertPad),
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {
            // ==================== 1. NGŨ ĐẠI CĂN CỐT ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                StatsWuxiaSectionHeader(
                    title = "Ngũ Đại Căn Cốt",
                    compact = isTight,
                    trailingContent = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (jade.isDark) jade.progressTrack else Color(0xFFF2EBDC))
                                .border(
                                    0.85.dp,
                                    jade.brassGold.copy(alpha = 0.65f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = capLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = if (isTight) 9.4.sp else 10.sp,
                                    lineHeight = 13.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (jade.isDark) jade.accentText else Color(0xFF6B532C),
                                maxLines = 1
                            )
                        }
                    }
                )
                Spacer(Modifier.height(headerGap))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.5.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.06f))
                        .clip(JadeCardShape)
                        .background(
                            Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
                        )
                        .ancientDoubleFrame(
                            outerColor = jade.borderBright.copy(alpha = 0.72f),
                            innerColor = jade.borderBright.copy(alpha = 0.20f),
                            cornerAccentColor = jade.brassGold,
                            outerWidth = 1.05.dp,
                            inset = 2.5.dp,
                            cornerLength = 6.dp,
                            cornerRadius = 8.dp
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = if (isUltraTight) 4.5.dp else if (isTight) 6.dp else 7.5.dp
                        )
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(if (isUltraTight) 2.5.dp else 4.dp)
                    ) {
                        statRows.forEach { row ->
                            val valueText = GameFormulas.formatStatWithBonus(row.base, row.bonus)
                            val rawRatio = if (stats.statCap > 0.0) {
                                (row.base / stats.statCap).toFloat().coerceIn(0f, 1f)
                            } else 0f
                            val visibleRatio = if (row.base > 0.0) rawRatio.coerceAtLeast(0.08f) else 0f

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(statRowHeight)
                                    .clip(RoundedCornerShape(4.dp))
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
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isUltraTight) 10.5.sp else 11.2.sp,
                                        lineHeight = 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(64.dp)
                                )
                                StatPillBar(
                                    progress = visibleRatio,
                                    color = row.color,
                                    height = if (isUltraTight) 6.5.dp else 7.5.dp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        ) {
                                            append(GameFormulas.formatStatValue(row.base))
                                        }
                                        if (row.bonus > 0.0) {
                                            withStyle(
                                                SpanStyle(
                                                    fontWeight = FontWeight.Normal,
                                                    color = jade.inkMuted
                                                )
                                            ) {
                                                append(" (+${GameFormulas.formatStatValue(row.bonus)})")
                                            }
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontSize = if (isUltraTight) 10.5.sp else 11.2.sp,
                                        lineHeight = 14.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.testTag("stat_value_${row.name}")
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = jade.inkMuted.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .size(12.dp)
                                        .testTag("stat_info_icon_${row.type.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // ==================== 2. HỒI PHỤC ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                StatsWuxiaSectionHeader(
                    title = "Hồi Phục",
                    compact = isTight,
                    trailingContent = {
                        val isBattling = state.activeExpedition != null
                        Box(
                            modifier = Modifier
                                .clip(RectangleShape)
                                .background(if (isBattling) jade.cinnabar else jade.pineNavSurface)
                                .border(
                                    0.85.dp,
                                    if (isBattling) jade.cinnabar else jade.brassGold.copy(alpha = 0.85f),
                                    RectangleShape
                                )
                                .clickable(onClick = onOpenExpedition)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .semantics {
                                    contentDescription = "Mở Lịch Luyện và Thí Luyện"
                                }
                                .testTag("open_expedition_button")
                        ) {
                            Text(
                                text = if (isBattling) "Đang Thí Luyện ›" else "Thí Luyện & Chiến Lực ›",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isTight) 8.8.sp else 9.4.sp
                                ),
                                color = Color(0xFFFAF6EC),
                                maxLines = 1
                            )
                        }
                    }
                )
                Spacer(Modifier.height(headerGap))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ParchmentRegenCard(
                        icon = Icons.Filled.Favorite,
                        title = "Hồi Sinh Lực: ",
                        valueText = "${GameFormulas.formatDecimal(stats.hpRegenPerSec, 2)}/s",
                        accent = jade.hpEnd,
                        height = regenCardHeight,
                        compact = isUltraTight,
                        onClick = { regenPopupKind = RegenPopupKind.HP },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("regen_hp_card")
                    )
                    ParchmentRegenCard(
                        icon = Icons.Filled.Bolt,
                        title = "Hồi Thể Lực: ",
                        valueText = "${GameFormulas.formatDecimal(stats.staminaRegenPerSec, 2)}/s",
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                StatsWuxiaSectionHeader(
                    title = "Trang Bị Võ Lâm",
                    compact = isTight,
                    trailingContent = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (GameFormulas.canUseBoNguyenTaiTao(state)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RectangleShape)
                                        .background(jade.pineNavSurface)
                                        .border(0.85.dp, jade.brassGold.copy(alpha = 0.85f), RectangleShape)
                                        .clickable { showBoNguyenDialog = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("bo_nguyen_button")
                                ) {
                                    Text(
                                        text = "Bổ Nguyên",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (isTight) 9.0.sp else 9.6.sp
                                        ),
                                        color = Color(0xFFFAF6EC),
                                        maxLines = 1
                                    )
                                }
                            }
                    Box(contentAlignment = Alignment.TopEnd) {
                                WuxiaBeveledButton(
                                    text = "Túi ($totalBagCount) • ${state.equippedBySlot.size}/7 ô",
                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                    leadingIcon = { iconTint ->
                                        Icon(
                                            imageVector = Icons.Filled.Inventory2,
                                            contentDescription = "Mở Hành Trang",
                                            tint = iconTint,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    },
                                    fontSize = if (isTight) 9.4f else 10f,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    onClick = { showConsumablesDialog = true },
                                    modifier = Modifier.testTag("consumables_bag_button")
                                )
                                if (totalBagCount > 0) {
                                    NotificationDot(
                                        color = jade.cinnabar,
                                        modifier = Modifier.offset(x = 2.dp, y = (-2).dp)
                                    )
                                }
                            }        
                        }
                    }
                )
                Spacer(Modifier.height(if (isUltraTight) 3.dp else 4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Cột Trái: Mũ • Áo • Quần
                    Column(
                        modifier = Modifier
                            .weight(0.86f)
                            .fillMaxHeight(),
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

                    // Cột Giữa: Kiếm Khách Thủy Mặc (2.05 phần) + [Phụ Kiện | Túi Đồ] (1 phần)
                    Column(
                        modifier = Modifier
                            .weight(1.52f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(equipSlotGap)
                    ) {
                        CultivatorPaperDollCard(
                            state = state,
                            activeSetCount = stats.activeEquipmentSets.count { info ->
                                info.setDef.tiers.any { info.equippedCount >= it.requiredCount }
                            },
                            compact = isUltraTight || isTight,
                            modifier = Modifier
                                .weight(2.05f)
                                .fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EquipmentSlotCard(
                                slot = EquipmentSlot.PHU_KIEN,
                                state = state,
                                equipped = state.equippedBySlot[EquipmentSlot.PHU_KIEN]?.let { GameCatalog.equipmentById(it) },
                                ownedCount = state.ownedEquipmentIds.count { GameCatalog.equipmentById(it)?.slot == EquipmentSlot.PHU_KIEN },
                                compact = isUltraTight || isTight,
                                onClick = { pickingSlot = EquipmentSlot.PHU_KIEN },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {                                
                                Box(contentAlignment = Alignment.TopEnd) {
                                    WuxiaBeveledButton(
                                        text = "Túi Đồ ($totalBagCount)",
                                        tone = WuxiaBevelTone.BRASS_GOLD,
                                        fontSize = if (isUltraTight) 9.6f else if (isTight) 10.2f else 11f,
                                        contentPadding = PaddingValues(
                                            horizontal = if (isUltraTight) 6.dp else 8.dp,
                                            vertical = if (isUltraTight) 6.dp else 8.dp
                                        ),
                                        onClick = { showConsumablesDialog = true },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (totalBagCount > 0) {
                                        NotificationDot(
                                            color = jade.cinnabar,
                                            modifier = Modifier.offset(x = 2.dp, y = (-2).dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Cột Phải: Vũ Khí • Găng Tay • Giày
                    Column(
                        modifier = Modifier
                            .weight(0.86f)
                            .fillMaxHeight(),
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

            // ==================== 4. KÍCH HOẠT BỘ TRANG BỊ ====================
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
            onDismantleEquipment = onDismantleEquipment,
            onSellEquipment = onSellEquipment,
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
            state = state,
            ownedPills = ownedPills,
            ownedFoods = ownedFoods,
            onUseConsumable = onUseConsumable,
            onUseConsumableBatch = onUseConsumableBatch,
            onUseFood = onUseFood,
            onDismiss = { showConsumablesDialog = false }
        )
    }

    // Popup 6: Bổ Nguyên Tái Tạo (bù Khí Huyết Phàm Trần từ Minh Kình+)
    if (showBoNguyenDialog) {
        BoNguyenTaiTaoDialog(
            state = state,
            onUseBoNguyen = onUseBoNguyenTaiTao,
            onDismiss = { showBoNguyenDialog = false }
        )
    }
}

@Composable
private fun StatsWuxiaSectionHeader(
    title: String,
    compact: Boolean,
    trailingContent: (@Composable () -> Unit)? = null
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
                    .width(3.dp)
                    .height(if (compact) 12.dp else 14.dp)
                    .background(jade.accentText, RoundedCornerShape(1.dp))
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = WuxiaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 12.5.sp else 13.6.sp,
                    lineHeight = 16.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
        trailingContent?.invoke()
    }
}

@Composable
private fun StatPillBar(
    progress: Float,
    color: Color,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(if (jade.isDark) jade.progressTrack else Color(0xFFE6DFD0))
            .border(0.6.dp, jade.borderSubtle.copy(alpha = 0.55f), shape)
    ) {
        if (progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.92f), color.copy(alpha = 0.68f))
                        )
                    )
            )
        }
    }
}

@Composable
private fun NotificationDot(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, Color(0xFFFFFBF2), CircleShape)
    )
}

@Composable
private fun ParchmentRegenCard(
    icon: ImageVector,
    title: String,
    valueText: String,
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
            .shadow(1.2.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.05f))
            .clip(JadeCardShape)
            .background(jade.cardElevated)
            .ancientDoubleFrame(
                outerColor = jade.brassGold.copy(alpha = 0.55f),
                innerColor = jade.borderBright.copy(alpha = 0.16f),
                cornerAccentColor = jade.brassGold,
                outerWidth = 0.95.dp,
                inset = 2.dp,
                cornerLength = 4.dp,
                drawInnerLine = false,
                cornerRadius = 8.dp
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$title$valueText",
                tint = accent,
                modifier = Modifier.size(if (compact) 13.dp else 14.5.dp)
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    ) {
                        append(title)
                    }
                    withStyle(
                        SpanStyle(
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(valueText)
                    }
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = if (compact) 9.8.sp else 10.6.sp,
                    lineHeight = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = jade.inkMuted.copy(alpha = 0.85f),
                modifier = Modifier.size(12.dp)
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
    val hasActiveAura = activeSetCount > 0 || state.equippedBySlot.isNotEmpty()
    val auraColor = when {
        activeSetCount > 0 -> jade.coinGold
        state.equippedBySlot.isNotEmpty() -> jade.accentText
        else -> jade.borderBright.copy(alpha = 0.72f)
    }

    Box(
        modifier = modifier
            .shadow(2.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.07f))
            .clip(JadeCardShape)
            .background(
                Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
            )
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.80f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = if (activeSetCount > 0) jade.coinGold else jade.accentText,
                outerWidth = 1.1.dp,
                inset = 2.5.dp,
                cornerLength = 7.dp,
                cornerRadius = 8.dp
            )
            .padding(horizontal = 6.dp, vertical = if (compact) 5.dp else 7.dp)
            .testTag("cultivator_paper_doll")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = state.characterName,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = WuxiaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 12.2.sp,
                    lineHeight = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                InkWashCultivatorSilhouette(
                    inkPrimary = if (jade.isDark) Color(0xFFDCEBF0) else Color(0xFF272624),
                    inkSecondary = if (jade.isDark) Color(0xFF8AA8B3) else Color(0xFF6B665D),
                    formationTint = if (activeSetCount > 0) jade.coinGold else jade.inkMuted,
                    auraColor = auraColor,
                    hasActiveAura = hasActiveAura,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Pine-Jade Realm Seal Ribbon at bottom center
            val sealShape = RoundedCornerShape(4.dp)
            Row(
                modifier = Modifier
                    .clip(sealShape)
                    .background(jade.pineNavSurface)
                    .border(0.85.dp, jade.brassGold.copy(alpha = 0.85f), sealShape)
                    .padding(horizontal = 10.dp, vertical = if (compact) 2.5.dp else 3.5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallGoldDiamond(color = jade.brassGold)
                Text(
                    text = state.majorRealm.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 9.4.sp else 10.2.sp,
                        lineHeight = 13.sp
                    ),
                    color = Color(0xFFFAF6EC),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SmallGoldDiamond(color = jade.brassGold)
            }
        }
    }
}

@Composable
private fun SmallGoldDiamond(color: Color) {
    Canvas(modifier = Modifier.size(5.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.5f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.5f)
            close()
        }
        drawPath(p, color = color)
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
    val effTier = equipped?.let { GameFormulas.effectiveEquipmentTier(state, it) } ?: 1
    val effEnh = equipped?.let { GameFormulas.effectiveEquipmentEnhance(state, it.id) } ?: 0
    val effRarity = equipped?.let { GameFormulas.effectiveEquipmentRarity(state, it) }
    val effStats = equipped?.let { GameFormulas.effectiveEquipmentStatBonus(it, effTier, effEnh) }
    val effHpRegen = equipped?.let { GameFormulas.effectiveEquipmentHpRegenBonus(it, effTier, effEnh) } ?: 0.0
    val effStamRegen = equipped?.let { GameFormulas.effectiveEquipmentStaminaRegenBonus(it, effTier, effEnh) } ?: 0.0
    val effMaxHp = equipped?.let { GameFormulas.effectiveEquipmentMaxHpBonus(it, effTier, effEnh) } ?: 0.0
    val effMaxStam = equipped?.let { GameFormulas.effectiveEquipmentMaxStaminaBonus(it, effTier, effEnh) } ?: 0.0

    val isSlotUltimate = equipped != null && effRarity?.isUltimate == true
    val outerColor = when {
        isSlotUltimate -> RarityThapTuyet
        effRarity != null -> effRarity.color.copy(alpha = 0.85f)
        else -> jade.brassGold.copy(alpha = 0.55f)
    }
    val cornerColor = when {
        isSlotUltimate -> RarityThapTuyetGold
        effRarity != null -> effRarity.color
        else -> jade.brassGold
    }

    Box(modifier = modifier.testTag("equip_slot_${slot.name.lowercase()}")) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(1.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.05f))
                .clip(JadeCardShape)
                .background(
                    if (equipped != null) jade.cardElevated else jade.cardBottom
                )
                .ancientDoubleFrame(
                    outerColor = outerColor,
                    innerColor = if (isSlotUltimate) RarityThapTuyetGold.copy(alpha = 0.35f) else jade.borderBright.copy(alpha = 0.18f),
                    cornerAccentColor = cornerColor,
                    outerWidth = if (isSlotUltimate) 1.2.dp else if (equipped != null) 1.05.dp else 0.85.dp,
                    inset = 2.dp,
                    cornerLength = 4.dp,
                    drawInnerLine = false,
                    cornerRadius = JadeCardCornerRadius
                )
                .thapTuyetShimmer(enabled = isSlotUltimate, cornerRadius = JadeCardCornerRadius)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 4.dp, vertical = if (compact) 3.dp else 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (equipped == null || effStats == null || effRarity == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 28.dp else 33.dp)
                            .clip(CircleShape)
                            .background(if (jade.isDark) jade.progressTrack.copy(alpha = 0.55f) else Color(0xFFEBE4D4)),
                        contentAlignment = Alignment.Center
                    ) {
                        EquipmentSlotSilhouetteIcon(
                            slot = slot,
                            tint = if (jade.isDark) jade.inkMuted else Color(0xFF7B7467),
                            fillTint = if (jade.isDark) jade.inkMuted.copy(alpha = 0.25f) else Color(0xFF9C9383).copy(alpha = 0.35f),
                            size = if (compact) 20.dp else 24.dp
                        )
                    }
                    Spacer(Modifier.height(if (compact) 1.5.dp else 2.5.dp))
                    Text(
                        text = slot.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 9.8.sp else 10.6.sp,
                            lineHeight = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (ownedCount > 0) "Chạm mặc" else "Trống",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 7.8.sp else 8.4.sp,
                            lineHeight = 10.sp
                        ),
                        color = if (ownedCount > 0) jade.accentText else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = slot.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 7.8.sp else 8.4.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 10.sp
                            ),
                            color = jade.inkMuted,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(effRarity.color.copy(alpha = 0.14f))
                                .border(0.6.dp, effRarity.color.copy(alpha = 0.65f), RoundedCornerShape(3.dp))
                                .padding(horizontal = 3.dp, vertical = 0.5.dp)
                        ) {
                            Text(
                                text = if (effEnh > 0) "+$effEnh" else effRarity.displayName.take(2),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 7.4.sp,
                                    lineHeight = 9.sp
                                ),
                                color = effRarity.color,
                                maxLines = 1
                            )
                        }
                    }

                    EquipmentSlotSilhouetteIcon(
                        slot = slot,
                        tint = effRarity.color,
                        fillTint = effRarity.color.copy(alpha = 0.22f),
                        size = if (compact) 18.dp else 21.dp
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = equipped.name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 8.6.sp else 9.2.sp,
                                lineHeight = 11.sp
                            ),
                            color = effRarity.color,
                            textAlign = TextAlign.Center,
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
                                fontSize = if (compact) 7.2.sp else 7.8.sp,
                                lineHeight = 9.5.sp
                            ),
                            color = jade.accentText,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Red "!" indicator badge at top-right corner when slot is empty & owned items exist
        if (equipped == null && ownedCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(jade.cinnabar)
                    .border(1.dp, Color(0xFFFFFBF2), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "!",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        lineHeight = 9.sp
                    ),
                    color = Color(0xFFFFFBF2)
                )
            }
        }
    }
}

/**
 * Thẻ tổng hợp Kích Hoạt Bộ Trang Bị ở chân màn hình Căn Cốt.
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
            .shadow(1.5.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.06f))
            .clip(JadeCardShape)
            .background(
                if (hasUnlockedTier) jade.cardElevated else jade.cardBottom
            )
            .ancientDoubleFrame(
                outerColor = if (hasUnlockedTier) jade.coinGold.copy(alpha = 0.80f) else jade.brassGold.copy(alpha = 0.62f),
                innerColor = jade.borderBright.copy(alpha = 0.18f),
                cornerAccentColor = if (hasUnlockedTier) jade.coinGold else jade.brassGold,
                outerWidth = 1.05.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp,
                cornerRadius = 8.dp
            )
            .semantics {
                contentDescription = "Kích hoạt bộ trang bị, $unlockedSetCount trên ${GameCatalog.equipmentSets.size} bộ kích hoạt. Chạm để xem chi tiết."
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 3.dp)
            ) {
                Text(
                    text = "Kích Hoạt Bộ Trang Bị",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 13.sp,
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
                            fontSize = if (compact) 9.8.sp else 10.5.sp,
                            lineHeight = 13.5.sp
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
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(jade.softSky.copy(alpha = 0.72f))
                                    .border(0.7.dp, jade.accentText.copy(alpha = 0.42f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 4.5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (compact) 8.4.sp else 9.sp,
                                        lineHeight = 12.sp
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

            Box(contentAlignment = Alignment.TopEnd) {
                WuxiaBeveledButton(
                    text = "$unlockedSetCount/${GameCatalog.equipmentSets.size} Bộ ›",
                    tone = if (hasUnlockedTier) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.CINNABAR,
                    fontSize = if (compact) 9.8f else 10.4f,
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                    onClick = onClick
                )
                if (activeSets.any { it.equippedCount > 0 }) {
                    NotificationDot(
                        color = if (hasUnlockedTier) jade.cinnabar else jade.brassGold,
                        modifier = Modifier.offset(x = 2.dp, y = (-2).dp)
                    )
                }
            }
        }
    }
}
