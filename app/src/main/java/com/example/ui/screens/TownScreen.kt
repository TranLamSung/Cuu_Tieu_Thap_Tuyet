package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComputedStats
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MartialType
import com.example.model.TownBuilding
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.floor

/**
 * Tab 5 [Địa Đồ]:
 * Single-sheet ancient ink-wash world map with [Thanh Khê Thành] (7 buildings)
 * and [Thôn Thanh Khê] (Tiểu Viện & Làm Thuê Thôn), plus sharp square detail views.
 */
@Composable
fun TownScreen(
    state: GameState,
    stats: ComputedStats,
    activeBuilding: TownBuilding?,
    onOpenBuilding: (TownBuilding?) -> Unit,
    onGoToHome: () -> Unit,
    onJoinMartialHall: () -> Unit,
    onPayMonthlyTuition: () -> Unit,
    onBuyMartialArt: (String) -> Unit,
    onBuyConsumable: (String, Int) -> Unit,
    onUseConsumable: (String) -> Unit,
    onBuyEquipment: (String) -> Unit,
    onBuyFood: (String) -> Unit,
    onBuyOrUpgradeBusiness: (String) -> Unit,
    onCollectBusinessIncome: () -> Unit,
    onBuySeed: (String, Int) -> Unit,
    onSellCrop: (String, Int) -> Unit,
    onSellAllCrops: () -> Unit,
    onStartJob: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeBuilding != null) {
        BackHandler { onOpenBuilding(null) }
        TownBuildingDetailScreen(
            building = activeBuilding,
            state = state,
            stats = stats,
            onBack = { onOpenBuilding(null) },
            onJoinMartialHall = onJoinMartialHall,
            onPayMonthlyTuition = onPayMonthlyTuition,
            onBuyMartialArt = onBuyMartialArt,
            onBuyConsumable = onBuyConsumable,
            onUseConsumable = onUseConsumable,
            onBuyEquipment = onBuyEquipment,
            onBuyFood = onBuyFood,
            onBuyOrUpgradeBusiness = onBuyOrUpgradeBusiness,
            onCollectBusinessIncome = onCollectBusinessIncome,
            onBuySeed = onBuySeed,
            onSellCrop = onSellCrop,
            onSellAllCrops = onSellAllCrops,
            onStartJob = onStartJob,
            modifier = modifier
        )
        return
    }

    AncientWorldMapView(
        state = state,
        stats = stats,
        onOpenBuilding = { building -> onOpenBuilding(building) },
        onGoToHome = onGoToHome,
        modifier = modifier
    )
}

@Composable
private fun TownBuildingDetailScreen(
    building: TownBuilding,
    state: GameState,
    stats: ComputedStats,
    onBack: () -> Unit,
    onJoinMartialHall: () -> Unit,
    onPayMonthlyTuition: () -> Unit,
    onBuyMartialArt: (String) -> Unit,
    onBuyConsumable: (String, Int) -> Unit,
    onUseConsumable: (String) -> Unit,
    onBuyEquipment: (String) -> Unit,
    onBuyFood: (String) -> Unit,
    onBuyOrUpgradeBusiness: (String) -> Unit,
    onCollectBusinessIncome: () -> Unit,
    onBuySeed: (String, Int) -> Unit,
    onSellCrop: (String, Int) -> Unit,
    onSellAllCrops: () -> Unit,
    onStartJob: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var martialFilter by remember { mutableStateOf<MartialType?>(null) }
    var eqFilter by remember { mutableStateOf<EquipmentSlot?>(null) }
    var marketModeSell by remember { mutableStateOf(true) }

    Column(modifier = modifier.fillMaxSize()) {
        // Detail Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(jade.headerSurface)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("town_detail_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = jade.accentText
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = building.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = jade.accentText
                )
                Text(
                    text = building.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = jade.inkMuted
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(jade.borderBright.copy(alpha = 0.4f))
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (building) {
                TownBuilding.MARTIAL_HALL -> {
                    item {
                        val entryFee = GameCatalog.SECT_ENTRY_FEE_COPPER
                        val canJoin = !state.hasJoinedSect && state.totalCopper >= entryFee
                        JadeCard(
                            highlighted = !state.hasJoinedSect,
                            borderColor = jade.coinGold.copy(alpha = 0.75f),
                            contentPadding = PaddingValues(15.dp)
                        ) {
                            Text(
                                text = "Thanh Vân Võ Quán — Lễ Nhập Môn",
                                style = MaterialTheme.typography.titleMedium,
                                color = jade.coinGold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Nộp 10 Bạc (10.000 Đồng) bái sư nhập môn, lập tức truyền thụ võ kỹ Bát Đoạn Cẩm (Phàm Phẩm) và khai mở thanh Khí Huyết ở mức 100.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(10.dp))
                            if (state.hasJoinedSect) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = jade.statusSuccess, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Đã nhập môn đệ tử chính thức • Khí Huyết đã mở khóa",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = jade.statusSuccess
                                    )
                                }
                            } else {
                                JadeGlowButton(
                                    text = "Nộp 10 Bạc Nhập Môn",
                                    subtitle = if (canJoin) "Đủ bạc — Khai mở Khí Huyết" else "Hiện có ${GameFormulas.formatCurrencyCompact(state.totalCopper)}",
                                    enabled = canJoin,
                                    accentStart = jade.coinGold,
                                    accentEnd = Color(0xFFFDE68A),
                                    onClick = onJoinMartialHall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("join_martial_hall_button")
                                )
                            }
                        }
                    }

                    item {
                        val tuition = GameCatalog.monthlyTuitionCost(state.majorRealm)
                        val cdReady = state.tuitionCooldownSec <= 0.0
                        val canPay = state.hasJoinedSect && cdReady && state.totalCopper >= tuition
                        JadeCard(contentPadding = PaddingValues(15.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Học Phí Tháng (Lĩnh Tài Nguyên)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = jade.accentText
                                )
                                Text(
                                    text = "Đã đóng: ${state.tuitionMonthsPaid} tháng",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = jade.inkMuted
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Mỗi kỳ (60 giây = 1 tháng) nộp học phí để võ sư chỉ điểm: nhận ngay lượng lớn ${if (state.hasJoinedSect) state.activeResourceType.displayName else "Khí Huyết"}, 1 linh đan cùng cảnh giới và +25 thuần thục cho tất cả võ học đang gắn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            if (!cdReady) {
                                val prog = (1.0 - state.tuitionCooldownSec / GameCatalog.SECT_MONTH_COOLDOWN_SEC).toFloat().coerceIn(0f, 1f)
                                GlowingProgressBar(
                                    progress = prog,
                                    startColor = jade.glowStart,
                                    endColor = jade.glowEnd,
                                    height = 16.dp,
                                    labelLeft = "Kỳ học tháng tiếp theo",
                                    labelRight = GameFormulas.formatDuration(state.tuitionCooldownSec)
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            JadeGlowButton(
                                text = if (cdReady) "Đóng ${GameFormulas.formatCurrencyCompact(tuition)} Lĩnh Tài Nguyên" else "Chưa tới kỳ mới",
                                enabled = canPay,
                                onClick = onPayMonthlyTuition,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pay_tuition_button")
                            )
                        }
                    }
                }

                TownBuilding.MANUAL_SHOP -> {
                    manualShopItems(
                        state = state,
                        filterType = martialFilter,
                        onSelectFilter = { martialFilter = it },
                        onBuyMartialArt = onBuyMartialArt
                    )
                }

                TownBuilding.ALCHEMY_SHOP -> {
                    alchemyShopItems(
                        state = state,
                        onBuyConsumable = onBuyConsumable,
                        onUseConsumable = onUseConsumable
                    )
                }

                TownBuilding.EQUIPMENT_SHOP -> {
                    equipmentShopItems(
                        state = state,
                        slotFilter = eqFilter,
                        onSelectSlot = { eqFilter = it },
                        onBuyEquipment = onBuyEquipment
                    )
                }

                TownBuilding.INN -> {
                    items(GameCatalog.foods, key = { it.id }) { food ->
                        val canAfford = state.totalCopper >= food.priceCopper
                        JadeCard(contentPadding = PaddingValues(13.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(food.description, style = MaterialTheme.typography.bodySmall, color = jade.inkMuted)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "+${food.hpRestore.toInt()} Sinh Lực • +${food.staminaRestore.toInt()} Thể Lực • ${GameFormulas.formatCurrencyCompact(food.priceCopper)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = jade.staminaEnd
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { onBuyFood(food.id) },
                                    enabled = canAfford,
                                    shape = RectangleShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = jade.glowStart,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        disabledContainerColor = jade.cardElevated,
                                        disabledContentColor = jade.inkMuted
                                    ),
                                    modifier = Modifier.testTag("eat_${food.id}")
                                ) {
                                    Text("Dùng", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                TownBuilding.ESTATE -> {
                    // Quick-collect button moved from outside map straight to top of Sản Nghiệp
                    item {
                        val pending = floor(state.pendingBusinessCopper).toLong()
                        if (pending > 0L) {
                            JadeGlowButton(
                                text = "Thu Lợi Nhuận Sản Nghiệp (+${GameFormulas.formatCurrencyCompact(pending)})",
                                icon = Icons.Filled.Payments,
                                accentStart = jade.coinGold,
                                accentEnd = Color(0xFFFDE68A),
                                onClick = onCollectBusinessIncome,
                                minHeight = 48.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("town_quick_collect_income")
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        JadeCard(
                            highlighted = pending > 0L,
                            borderColor = jade.coinGold.copy(alpha = 0.7f),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Tổng thu nhập thụ động", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "+${GameFormulas.formatCurrencyCompact(stats.passiveIncomePerSecCopper)} / giây",
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = WuxiaMonoFamily),
                                        color = jade.statusSuccess
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Chờ thu", style = MaterialTheme.typography.labelSmall, color = jade.inkMuted)
                                    Text(
                                        text = GameFormulas.formatCurrencyCompact(pending),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                                        color = jade.coinGold
                                    )
                                }
                            }
                            if (pending <= 0L) {
                                Spacer(Modifier.height(10.dp))
                                JadeGlowButton(
                                    text = "Thu Lợi Nhuận Sản Nghiệp",
                                    icon = Icons.Filled.Payments,
                                    enabled = false,
                                    accentStart = jade.coinGold,
                                    accentEnd = Color(0xFFFDE68A),
                                    onClick = onCollectBusinessIncome,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("collect_estate_income")
                                )
                            }
                        }
                    }

                    items(GameCatalog.businesses, key = { it.id }) { biz ->
                        val lvl = state.businessLevels[biz.id] ?: 0
                        val isMax = lvl >= biz.maxLevel
                        val cost = GameCatalog.businessUpgradeCost(biz, lvl)
                        val canAfford = !isMax && state.totalCopper >= cost

                        JadeCard(
                            highlighted = lvl > 0,
                            contentPadding = PaddingValues(13.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lvl > 0) "${biz.name} (Cấp $lvl/${biz.maxLevel})" else biz.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(biz.description, style = MaterialTheme.typography.bodySmall, color = jade.inkMuted)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Sinh lời: +${GameFormulas.formatCurrencyCompact(biz.incomePerSecCopper)}/s mỗi cấp" +
                                            if (lvl > 0) " (Hiện: +${GameFormulas.formatCurrencyCompact(biz.incomePerSecCopper * lvl)}/s)" else "",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = jade.statusSuccess
                                    )
                                    if (!isMax) {
                                        Text(
                                            text = "Giá: ${GameFormulas.formatCurrencyCompact(cost)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                                            color = jade.coinGold
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { onBuyOrUpgradeBusiness(biz.id) },
                                    enabled = canAfford,
                                    shape = RectangleShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = jade.glowStart,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        disabledContainerColor = jade.cardElevated,
                                        disabledContentColor = jade.inkMuted
                                    ),
                                    modifier = Modifier.testTag("buy_biz_${biz.id}")
                                ) {
                                    Text(
                                        text = when {
                                            isMax -> "Tối đa"
                                            lvl == 0 -> "Mua"
                                            else -> "Nâng cấp"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                TownBuilding.MARKET -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RectangleShape)
                                .background(jade.progressTrack)
                                .border(0.8.dp, jade.borderBright.copy(alpha = 0.35f), RectangleShape)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(true to "Bán Nông Sản (${state.crops.values.sum()})", false to "Mua Hạt Giống").forEach { (isSell, label) ->
                                val selected = marketModeSell == isSell
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RectangleShape)
                                        .background(if (selected) jade.glowStart.copy(alpha = 0.25f) else Color.Transparent)
                                        .border(if (selected) 0.9.dp else 0.dp, if (selected) jade.borderBright else Color.Transparent, RectangleShape)
                                        .clickable { marketModeSell = isSell }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                        color = if (selected) jade.accentText else jade.inkMuted
                                    )
                                }
                            }
                        }
                    }

                    if (marketModeSell) {
                        val ownedCrops = state.crops.entries.mapNotNull { (cropId, qty) ->
                            if (qty <= 0) null else GameCatalog.seedByCropId(cropId)?.let { it to qty }
                        }
                        if (ownedCrops.isNotEmpty()) {
                            val totalVal = ownedCrops.sumOf { (s, q) -> s.cropSellCopper * q }
                            item {
                                JadeGlowButton(
                                    text = "Bán Tất Cả (+${GameFormulas.formatCurrencyCompact(totalVal)})",
                                    accentStart = jade.coinGold,
                                    accentEnd = Color(0xFFFDE68A),
                                    onClick = onSellAllCrops,
                                    minHeight = 46.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sell_all_crops_button")
                                )
                            }
                            items(ownedCrops, key = { it.first.cropId }) { (seed, qty) ->
                                JadeCard(contentPadding = PaddingValues(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${seed.cropName} (x$qty)", style = MaterialTheme.typography.titleSmall, color = seed.rarity.color)
                                            Text(
                                                text = "Đơn giá: ${GameFormulas.formatCurrencyCompact(seed.cropSellCopper)} • Tổng: ${GameFormulas.formatCurrencyCompact(seed.cropSellCopper * qty)}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                color = jade.coinGold
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(
                                                onClick = { onSellCrop(seed.cropId, 1) },
                                                shape = RectangleShape,
                                                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                                border = BorderStroke(0.8.dp, jade.borderBright)
                                            ) {
                                                Text("Bán 1", color = jade.accentText, fontSize = 11.5.sp)
                                            }
                                            Button(
                                                onClick = { onSellCrop(seed.cropId, qty) },
                                                shape = RectangleShape,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = jade.coinGold, contentColor = MaterialTheme.colorScheme.onPrimary)
                                            ) {
                                                Text("Bán hết", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                JadeCard(contentPadding = PaddingValues(18.dp)) {
                                    Text(
                                        text = "Kho Linh Điền chưa có nông sản để bán. Hãy gieo hạt và thu hoạch tại tab Linh Điền!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = jade.inkMuted
                                    )
                                }
                            }
                        }
                    } else {
                        items(GameCatalog.seeds, key = { it.id }) { seed ->
                            val ownedQty = state.seeds[seed.id] ?: 0
                            val can1 = state.totalCopper >= seed.seedPriceCopper
                            val can5 = state.totalCopper >= seed.seedPriceCopper * 5
                            JadeCard(
                                borderColor = seed.rarity.color.copy(alpha = 0.42f),
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(seed.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        RarityBadge(seed.rarity)
                                    }
                                    if (ownedQty > 0) {
                                        Text("Kho: $ownedQty", style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily), color = jade.accentText)
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "Đất cấp ${seed.requiredSoilLevel} • Lớn ${GameFormulas.formatDuration(seed.growSeconds)} • Thu ${seed.yieldMin}-${seed.yieldMax} (${GameFormulas.formatCurrencyCompact(seed.cropSellCopper)}/cái)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = GameFormulas.formatCurrencyCompact(seed.seedPriceCopper),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                                        color = jade.coinGold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onBuySeed(seed.id, 5) },
                                            enabled = can5,
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                            border = BorderStroke(0.8.dp, if (can5) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f))
                                        ) {
                                            Text("Mua x5", color = if (can5) jade.accentText else jade.inkMuted, fontSize = 11.5.sp)
                                        }
                                        Button(
                                            onClick = { onBuySeed(seed.id, 1) },
                                            enabled = can1,
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = jade.glowStart,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                                disabledContainerColor = jade.cardElevated,
                                                disabledContentColor = jade.inkMuted
                                            ),
                                            modifier = Modifier.testTag("buy_seed_${seed.id}")
                                        ) {
                                            Text("Mua x1", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                TownBuilding.VILLAGE_JOBS -> {
                    villageJobItems(
                        state = state,
                        onStartJob = onStartJob
                    )
                }
            }
            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}
