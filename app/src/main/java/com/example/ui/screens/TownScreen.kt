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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.model.RealmResourceType
import com.example.model.TownBuilding
import com.example.ui.components.CopperCoinIcon
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.GoldIngotIcon
import com.example.ui.components.JadeCard
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SilverIngotIcon
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.floor

/**
 * Tab 5 [Địa Đồ]:
 * Single-sheet ancient ink-wash world map with [Thanh Khê Thành] and [Thôn Thanh Khê],
 * plus minimalist 100% angular detail views.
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
    // Thương Thị defaults to Mua Hạt Giống first
    var marketModeSell by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Minimalist Top Bar: compact "Quay Lại" at top-left + concise location title only
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(jade.headerSurface)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = jade.cardElevated,
                shape = RectangleShape,
                border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.65f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onBack)
                    .testTag("town_detail_back")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = jade.accentText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Quay Lại",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = jade.accentText
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = building.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = jade.accentText,
                modifier = Modifier.weight(1f)
            )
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
                                text = "Thanh Vân Võ Quán",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = jade.coinGold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Truyền thụ Bát Đoạn Cẩm, khai mở Khí Huyết và thu học phí tháng đầu tiên khi nhập môn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            if (state.hasJoinedSect) {
                                Surface(
                                    color = jade.statusSuccess.copy(alpha = if (jade.isDark) 0.16f else 0.10f),
                                    shape = RectangleShape,
                                    border = BorderStroke(0.9.dp, jade.statusSuccess.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("martial_hall_joined_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = jade.statusSuccess,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Đã Nhập Môn",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = jade.statusSuccess
                                        )
                                    }
                                }
                            } else {
                                JadeGlowButton(
                                    text = "Nộp 10 bạc nhập môn",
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
                        val hasDebt = state.tuitionDebtMonths > 0
                        JadeCard(
                            highlighted = hasDebt,
                            borderColor = if (hasDebt) jade.statusDanger.copy(alpha = 0.8f) else jade.borderBright.copy(alpha = 0.4f),
                            contentPadding = PaddingValues(15.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Học Phí Hàng Tháng",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = jade.accentText
                                )
                                Text(
                                    text = "3 Bạc / tháng",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.coinGold
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Tự động khấu trừ 3 Bạc khi đến kỳ. Nợ quá ${GameCatalog.MAX_TUITION_DEBT_MONTHS} tháng sẽ bị trục xuất khỏi Võ Quán.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = jade.softSky,
                                shape = RectangleShape,
                                border = BorderStroke(0.75.dp, jade.borderBright.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Phúc lợi đệ tử hàng tháng",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Nhận +3 Khí Huyết Đan",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = jade.statusSuccess
                                    )
                                }
                            }

                            if (state.hasJoinedSect) {
                                Spacer(Modifier.height(10.dp))
                                val prog = (1.0 - state.tuitionCooldownSec / GameCatalog.SECT_MONTH_COOLDOWN_SEC)
                                    .toFloat().coerceIn(0f, 1f)
                                GlowingProgressBar(
                                    progress = prog,
                                    startColor = jade.glowStart,
                                    endColor = jade.glowEnd,
                                    height = 16.dp,
                                    labelLeft = "Kỳ học phí tiếp theo (Đã đóng: ${state.tuitionMonthsPaid})",
                                    labelRight = GameFormulas.formatDuration(state.tuitionCooldownSec)
                                )
                            }

                            if (hasDebt) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = jade.statusDanger.copy(alpha = if (jade.isDark) 0.16f else 0.10f),
                                    shape = RectangleShape,
                                    border = BorderStroke(0.9.dp, jade.statusDanger.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Warning,
                                            contentDescription = null,
                                            tint = jade.statusDanger,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Thiếu tiền học phí • Nợ ${state.tuitionDebtMonths}/${GameCatalog.MAX_TUITION_DEBT_MONTHS} tháng",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = jade.statusDanger
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                JadeGlowButton(
                                    text = "Đóng 3 Bạc Trả Nợ (+3 Khí Huyết Đan)",
                                    enabled = state.totalCopper >= GameCatalog.SECT_MONTHLY_TUITION_BASE,
                                    accentStart = jade.coinGold,
                                    accentEnd = Color(0xFFFDE68A),
                                    onClick = onPayMonthlyTuition,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pay_tuition_button")
                                )
                            }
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
                    val grouped = GameCatalog.foods.groupBy { it.minRealm }
                    grouped.forEach { (realm, dishes) ->
                        item(key = "inn_hdr_${realm.name}") {
                            SectionHeader(
                                title = "Thực Phổ ${realm.displayName}",
                                trailing = if (state.majorRealm.order >= realm.order) "Đã mở" else "Cần ${realm.displayName}"
                            )
                        }
                        items(dishes, key = { it.id }) { food ->
                            val realmOk = state.majorRealm.order >= food.minRealm.order
                            val canAfford = state.totalCopper >= food.priceCopper
                            val qiNote = if (food.qiBloodGain > 0.0) {
                                when (state.activeResourceType) {
                                    RealmResourceType.INTERNAL_FORCE -> " • +${GameFormulas.formatDecimal(food.qiBloodGain * 0.10, 1)} Nội Kình"
                                    RealmResourceType.TRANSFORM_FORCE -> " • +${GameFormulas.formatDecimal(food.qiBloodGain * 0.06, 1)} Hóa Kình"
                                    RealmResourceType.TRUE_QI -> " • +${GameFormulas.formatDecimal(food.qiBloodGain * 0.04, 1)} Chân Khí"
                                    else -> " • +${food.qiBloodGain.toInt()} Khí Huyết"
                                }
                            } else ""
                            JadeCard(contentPadding = PaddingValues(13.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = food.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (realmOk) MaterialTheme.colorScheme.onSurface else jade.inkMuted
                                        )
                                        Text(food.description, style = MaterialTheme.typography.bodySmall, color = jade.inkMuted)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "+${food.hpRestore.toInt()} Sinh Lực • +${food.staminaRestore.toInt()} Thể Lực$qiNote",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = jade.staminaEnd
                                        )
                                        Text(
                                            text = GameFormulas.formatCurrencyCompact(food.priceCopper) +
                                                if (!realmOk) " • Yêu cầu: ${food.minRealm.displayName}" else "",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = if (!realmOk) jade.statusDanger else jade.coinGold
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onBuyFood(food.id) },
                                        enabled = realmOk && canAfford,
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
                                        Text(if (realmOk) "Dùng" else "Khóa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                TownBuilding.ESTATE -> {
                    item {
                        val pending = floor(state.pendingBusinessCopper).toLong()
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Tổng thu nhập",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    CurrencyRatePerSecDisplay(
                                        copperPerSec = stats.passiveIncomePerSecCopper,
                                        textColor = jade.statusSuccess
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Surface(
                                    color = if (pending > 0L) jade.coinGold.copy(alpha = if (jade.isDark) 0.18f else 0.14f) else jade.cardElevated,
                                    shape = RectangleShape,
                                    border = BorderStroke(
                                        1.dp,
                                        if (pending > 0L) jade.coinGold else jade.borderBright.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(enabled = pending > 0L) { onCollectBusinessIncome() }
                                        .testTag("collect_estate_income")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = if (pending > 0L) "Chờ Thu • Chạm nhận" else "Chờ Thu",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (pending > 0L) jade.coinGold else jade.inkMuted
                                        )
                                        Text(
                                            text = GameFormulas.formatCurrencyCompact(pending),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (pending > 0L) jade.coinGold else jade.inkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(GameCatalog.businesses, key = { it.id }) { biz ->
                        val lvl = state.businessLevels[biz.id] ?: 0
                        val isMax = lvl >= biz.maxLevel
                        val realmOk = lvl > 0 || state.majorRealm.order >= biz.minRealm.order
                        val cost = GameCatalog.businessUpgradeCost(biz, lvl)
                        val canAfford = realmOk && !isMax && state.totalCopper >= cost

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
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Giá: ${GameFormulas.formatCurrencyCompact(cost)}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = WuxiaMonoFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = jade.coinGold
                                            )
                                            if (biz.minRealm.order > 0) {
                                                Text(
                                                    text = "Yêu cầu: ${biz.minRealm.displayName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (realmOk) jade.inkMuted else jade.statusDanger
                                                )
                                            }
                                        }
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
                                            !realmOk -> "Khóa"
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
                            listOf(
                                false to "Mua Hạt Giống",
                                true to "Bán Nông Sản (${state.crops.values.sum()})"
                            ).forEach { (isSell, label) ->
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

@Composable
private fun CurrencyRatePerSecDisplay(
    copperPerSec: Long,
    textColor: Color
) {
    val breakdown = GameFormulas.splitCurrency(copperPerSec)
    val style = MaterialTheme.typography.titleLarge.copy(
        fontFamily = WuxiaMonoFamily,
        fontWeight = FontWeight.Bold
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (breakdown.gold > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = "${breakdown.gold}", style = style, color = textColor)
                GoldIngotIcon(size = 14.dp)
            }
        }
        if (breakdown.silver > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = "${breakdown.silver}", style = style, color = textColor)
                SilverIngotIcon(size = 14.dp)
            }
        }
        if (breakdown.copper > 0 || (breakdown.gold == 0L && breakdown.silver == 0L)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = "${breakdown.copper}", style = style, color = textColor)
                CopperCoinIcon(size = 14.dp)
            }
        }
        Text(text = "/s", style = style, color = textColor)
    }
}
