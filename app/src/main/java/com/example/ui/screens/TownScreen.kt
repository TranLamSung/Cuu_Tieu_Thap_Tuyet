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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkHistory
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComputedStats
import com.example.model.EquipmentSetStyle
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.RealmResourceType
import com.example.model.SectPrivilegeMode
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
 * Ancient ink-wash world map + 100% angular minimalist detail views with sticky dropdown filters & status bars.
 */
@Composable
fun TownScreen(
    state: GameState,
    stats: ComputedStats,
    activeBuilding: TownBuilding?,
    onOpenBuilding: (TownBuilding?) -> Unit,
    onGoToHome: () -> Unit,
    onJoinMartialHall: () -> Unit,
    onPracticeMartialHall: () -> Unit,
    onPayMonthlyTuition: () -> Unit,
    onBuyKhaiMachItem: (String) -> Unit,
    onCompleteKhaiMach: () -> Unit,
    onBuyMartialArt: (String) -> Unit,
    onBuyConsumable: (String, Int) -> Unit,
    onBuyEquipment: (String) -> Unit,
    onBuyEquipmentMaterial: (String, Int) -> Unit,
    onBuyFood: (String, Int) -> Unit,
    onBuyOrUpgradeBusiness: (String) -> Unit,
    onCollectBusinessIncome: () -> Unit,
    onBuySeed: (String, Int) -> Unit,
    onSellSeed: (String, Int) -> Unit,
    onSellAllSeeds: () -> Unit,
    onSellCrop: (String, Int) -> Unit,
    onSellAllCrops: () -> Unit,
    onBuyCookingIngredient: (String, Int) -> Unit,
    onBuyFertilizer: (String, Int) -> Unit,
    onStartJob: (String) -> Unit,
    onEvolveProfession: (String) -> Unit,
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
            onPracticeMartialHall = onPracticeMartialHall,
            onPayMonthlyTuition = onPayMonthlyTuition,
            onBuyKhaiMachItem = onBuyKhaiMachItem,
            onCompleteKhaiMach = onCompleteKhaiMach,
            onBuyMartialArt = onBuyMartialArt,
            onBuyConsumable = onBuyConsumable,
            onBuyEquipment = onBuyEquipment,
            onBuyEquipmentMaterial = onBuyEquipmentMaterial,
            onBuyFood = onBuyFood,
            onBuyOrUpgradeBusiness = onBuyOrUpgradeBusiness,
            onCollectBusinessIncome = onCollectBusinessIncome,
            onBuySeed = onBuySeed,
            onSellSeed = onSellSeed,
            onSellAllSeeds = onSellAllSeeds,
            onSellCrop = onSellCrop,
            onSellAllCrops = onSellAllCrops,
            onBuyCookingIngredient = onBuyCookingIngredient,
            onBuyFertilizer = onBuyFertilizer,
            onStartJob = onStartJob,
            onEvolveProfession = onEvolveProfession,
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
    onPracticeMartialHall: () -> Unit,
    onPayMonthlyTuition: () -> Unit,
    onBuyKhaiMachItem: (String) -> Unit,
    onCompleteKhaiMach: () -> Unit,
    onBuyMartialArt: (String) -> Unit,
    onBuyConsumable: (String, Int) -> Unit,
    onBuyEquipment: (String) -> Unit,
    onBuyEquipmentMaterial: (String, Int) -> Unit,
    onBuyFood: (String, Int) -> Unit,
    onBuyOrUpgradeBusiness: (String) -> Unit,
    onCollectBusinessIncome: () -> Unit,
    onBuySeed: (String, Int) -> Unit,
    onSellSeed: (String, Int) -> Unit,
    onSellAllSeeds: () -> Unit,
    onSellCrop: (String, Int) -> Unit,
    onSellAllCrops: () -> Unit,
    onBuyCookingIngredient: (String, Int) -> Unit,
    onBuyFertilizer: (String, Int) -> Unit,
    onStartJob: (String) -> Unit,
    onEvolveProfession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var selectedLibraryFloor by remember { mutableIntStateOf(1) }
    var manualFilter by remember { mutableStateOf(ManualShopFilter.ALL) }
    var alchemyRealmFilter by remember { mutableStateOf<MajorRealm?>(null) }
    var eqCategoryTab by remember { mutableIntStateOf(0) } // 0 = Trang Bị, 1 = Phôi & Khoáng
    var eqSlotFilter by remember { mutableStateOf<EquipmentSlot?>(null) }
    var eqRealmFilter by remember { mutableStateOf<MajorRealm?>(null) }
    var eqStyleFilter by remember { mutableStateOf<EquipmentSetStyle?>(null) }
    var innRealmFilter by remember { mutableStateOf<MajorRealm?>(null) }
    var estateFilter by remember { mutableStateOf(EstateRealmFilter.ALL) }
    var marketTab by remember { mutableStateOf(MarketTab.SEEDS) }
    var marketSeedFilter by remember { mutableStateOf(MarketSeedFilter.ALL) }

    Column(modifier = modifier.fillMaxSize()) {
        // Minimalist Header: Back Arrow Icon ONLY on top-left + Location Name ONLY on top-right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(jade.headerSurface)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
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
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = jade.accentText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = building.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = jade.accentText,
                textAlign = TextAlign.End
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(jade.borderBright.copy(alpha = 0.4f))
        )

        // Sticky Filter / Summary / Status Bar pinned ABOVE LazyColumn
        StickyBuildingControlsBar(
            building = building,
            state = state,
            stats = stats,
            selectedLibraryFloor = selectedLibraryFloor,
            onSelectLibraryFloor = { selectedLibraryFloor = it },
            manualFilter = manualFilter,
            onSelectManualFilter = { manualFilter = it },
            alchemyRealmFilter = alchemyRealmFilter,
            onSelectAlchemyRealm = { alchemyRealmFilter = it },
            eqCategoryTab = eqCategoryTab,
            onSelectEqCategoryTab = { eqCategoryTab = it },
            eqSlotFilter = eqSlotFilter,
            onSelectEqSlot = { eqSlotFilter = it },
            eqRealmFilter = eqRealmFilter,
            onSelectEqRealm = { eqRealmFilter = it },
            eqStyleFilter = eqStyleFilter,
            onSelectEqStyle = { eqStyleFilter = it },
            innRealmFilter = innRealmFilter,
            onSelectInnRealm = { innRealmFilter = it },
            estateFilter = estateFilter,
            onSelectEstateFilter = { estateFilter = it },
            marketTab = marketTab,
            onSelectMarketTab = { marketTab = it },
            marketSeedFilter = marketSeedFilter,
            onSelectMarketSeedFilter = { marketSeedFilter = it },
            onCollectBusinessIncome = onCollectBusinessIncome
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (building) {
                TownBuilding.MARTIAL_HALL -> {
                    martialHallItems(
                        state = state,
                        onJoinMartialHall = onJoinMartialHall,
                        onPracticeMartialHall = onPracticeMartialHall,
                        onPayMonthlyTuition = onPayMonthlyTuition,
                        onBuyKhaiMachItem = onBuyKhaiMachItem,
                        onCompleteKhaiMach = onCompleteKhaiMach
                    )
                }

                TownBuilding.MANUAL_SHOP -> {
                    manualShopItems(
                        state = state,
                        selectedFloor = selectedLibraryFloor,
                        filter = manualFilter,
                        onBuyMartialArt = onBuyMartialArt
                    )
                }

                TownBuilding.ALCHEMY_SHOP -> {
                    alchemyShopItems(
                        state = state,
                        realmFilter = alchemyRealmFilter,
                        onBuyConsumable = onBuyConsumable
                    )
                }

                TownBuilding.EQUIPMENT_SHOP -> {
                    if (eqCategoryTab == 0) {
                        equipmentShopItems(
                            state = state,
                            slotFilter = eqSlotFilter,
                            realmFilter = eqRealmFilter,
                            styleFilter = eqStyleFilter,
                            onBuyEquipment = onBuyEquipment
                        )
                    } else {
                        equipmentMaterialShopItems(
                            state = state,
                            onBuyEquipmentMaterial = onBuyEquipmentMaterial
                        )
                    }
                }

                TownBuilding.INN -> {
                    val grouped = GameCatalog.foods
                        .filter { innRealmFilter == null || it.minRealm == innRealmFilter }
                        .groupBy { it.minRealm }
                    grouped.forEach { (realm, dishes) ->
                        item(key = "inn_hdr_${realm.name}") {
                            SectionHeader(
                                title = "Thực Phổ ${realm.displayName}",
                                trailing = if (state.majorRealm.order >= realm.order) "Đã mở" else "Cần ${realm.displayName}"
                            )
                        }
                        items(dishes, key = { it.id }) { food ->
                            val realmOk = state.majorRealm.order >= food.minRealm.order
                            val canAfford1 = state.totalCopper >= food.priceCopper
                            val canAfford5 = state.totalCopper >= food.priceCopper * 5
                            val ownedQty = state.foods[food.id] ?: 0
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
                                    Text(
                                        text = food.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (realmOk) MaterialTheme.colorScheme.onSurface else jade.inkMuted
                                    )
                                    if (ownedQty > 0) {
                                        Text(
                                            text = "Có: $ownedQty",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = jade.accentText
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "+${food.hpRestore.toInt()} Sinh Lực • +${food.staminaRestore.toInt()} Thể Lực" +
                                        (if (food.satietyRestore > 0.0) " • +${food.satietyRestore.toInt()} Độ No" else "") +
                                        qiNote,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = jade.staminaEnd
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = GameFormulas.formatCurrencyCompact(food.priceCopper) +
                                            if (!realmOk) " • Cần ${food.minRealm.displayName}" else "",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (!realmOk) jade.statusDanger else jade.coinGold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onBuyFood(food.id, 5) },
                                            enabled = realmOk && canAfford5,
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                            border = BorderStroke(
                                                0.8.dp,
                                                if (realmOk && canAfford5) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f)
                                            )
                                        ) {
                                            Text(
                                                text = "x5",
                                                color = if (realmOk && canAfford5) jade.accentText else jade.inkMuted,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        Button(
                                            onClick = { onBuyFood(food.id, 1) },
                                            enabled = realmOk && canAfford1,
                                            shape = RectangleShape,
                                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = jade.glowStart,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                                disabledContainerColor = jade.cardElevated,
                                                disabledContentColor = jade.inkMuted
                                            ),
                                            modifier = Modifier.testTag("buy_food_${food.id}")
                                        ) {
                                            Text(if (realmOk) "Mua" else "Khóa", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                TownBuilding.ESTATE -> {
                    val visibleBusinesses = GameCatalog.businesses
                        .filter { biz ->
                            !biz.isSectEstate ||
                                (state.businessLevels[biz.id] ?: 0) > 0 ||
                                state.sectRank >= GameCatalog.MAX_SECT_RANK ||
                                state.sectGraduatedToEstate
                        }
                        .filter { biz ->
                            when {
                                estateFilter.ownedOnly -> (state.businessLevels[biz.id] ?: 0) > 0
                                estateFilter.realm != null -> biz.minRealm == estateFilter.realm
                                else -> true
                            }
                        }

                    items(visibleBusinesses, key = { it.id }) { biz ->
                        val lvl = state.businessLevels[biz.id] ?: 0
                        val isMax = lvl >= biz.maxLevel
                        val realmOk = lvl > 0 || state.majorRealm.order >= biz.minRealm.order
                        val cost = GameCatalog.businessUpgradeCost(biz, lvl)
                        val canAfford = realmOk && !isMax && state.totalCopper >= cost

                        JadeCard(
                            highlighted = lvl > 0,
                            borderColor = if (biz.isSectEstate) jade.coinGold.copy(alpha = 0.7f) else null,
                            contentPadding = PaddingValues(13.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val tierPrefix = when {
                                        biz.isSectEstate -> "Tông Môn • "
                                        biz.tier > 0 -> "Cấp ${biz.tier}/10 • "
                                        else -> ""
                                    }
                                    Text(
                                        text = tierPrefix + if (lvl > 0) "${biz.name} (Cấp $lvl/${biz.maxLevel})" else biz.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (biz.isSectEstate) jade.coinGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (biz.description.isNotBlank()) {
                                        Text(
                                            text = biz.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = jade.inkMuted
                                        )
                                    }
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
                    when (marketTab) {
                        MarketTab.INGREDIENTS -> {
                            marketIngredientsItems(
                                state = state,
                                onBuyCookingIngredient = onBuyCookingIngredient
                            )
                        }
                        MarketTab.FERTILIZERS -> {
                            marketFertilizersItems(
                                state = state,
                                onBuyFertilizer = onBuyFertilizer
                            )
                        }
                        MarketTab.SELL -> {
                            val ownedCrops = state.crops.entries.mapNotNull { (cropId, qty) ->
                                if (qty <= 0) null else GameCatalog.seedByCropId(cropId)?.let { it to qty }
                            }
                            val ownedSeeds = state.seeds.entries.mapNotNull { (seedId, qty) ->
                                if (qty <= 0) null else GameCatalog.seedById(seedId)?.let { it to qty }
                            }
                            if (ownedCrops.isNotEmpty()) {
                                val totalVal = ownedCrops.sumOf { (s, q) -> s.cropSellCopper * q }
                                item(key = "hdr_sell_crops") {
                                    SectionHeader(
                                        title = "Nông Sản Thu Hoạch",
                                        trailing = "${ownedCrops.sumOf { it.second }} món"
                                    )
                                }
                                item(key = "sell_all_crops_btn") {
                                    JadeGlowButton(
                                        text = "Bán Tất Cả Nông Sản (+${GameFormulas.formatCurrencyCompact(totalVal)})",
                                        accentStart = jade.coinGold,
                                        accentEnd = Color(0xFFFDE68A),
                                        onClick = onSellAllCrops,
                                        minHeight = 46.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_all_crops_button")
                                    )
                                }
                                items(ownedCrops, key = { "crop_${it.first.cropId}" }) { (seed, qty) ->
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
                            }

                            if (ownedSeeds.isNotEmpty()) {
                                val totalSeedVal = ownedSeeds.sumOf { (s, q) -> GameCatalog.seedSellPriceCopper(s) * q }
                                item(key = "hdr_sell_seeds") {
                                    SectionHeader(
                                        title = "Hạt Giống Dư Thừa",
                                        trailing = "${ownedSeeds.sumOf { it.second }} hạt"
                                    )
                                }
                                item(key = "sell_all_seeds_btn") {
                                    JadeGlowButton(
                                        text = "Bán Tất Cả Hạt Giống (+${GameFormulas.formatCurrencyCompact(totalSeedVal)})",
                                        accentStart = jade.glowStart,
                                        accentEnd = jade.glowEnd,
                                        onClick = onSellAllSeeds,
                                        minHeight = 46.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_all_seeds_button")
                                    )
                                }
                                items(ownedSeeds, key = { "sell_seed_${it.first.id}" }) { (seed, qty) ->
                                    val sellPrice = GameCatalog.seedSellPriceCopper(seed)
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${seed.name} (x$qty)", style = MaterialTheme.typography.titleSmall, color = seed.rarity.color)
                                                Text(
                                                    text = "Thu mua: ${GameFormulas.formatCurrencyCompact(sellPrice)} • Tổng: ${GameFormulas.formatCurrencyCompact(sellPrice * qty)}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                    color = jade.coinGold
                                                )
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                OutlinedButton(
                                                    onClick = { onSellSeed(seed.id, 1) },
                                                    shape = RectangleShape,
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                                    border = BorderStroke(0.8.dp, jade.borderBright),
                                                    modifier = Modifier.testTag("sell_seed_1_${seed.id}")
                                                ) {
                                                    Text("Bán 1", color = jade.accentText, fontSize = 11.5.sp)
                                                }
                                                Button(
                                                    onClick = { onSellSeed(seed.id, qty) },
                                                    shape = RectangleShape,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = jade.coinGold, contentColor = MaterialTheme.colorScheme.onPrimary),
                                                    modifier = Modifier.testTag("sell_seed_all_${seed.id}")
                                                ) {
                                                    Text("Bán hết", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (ownedCrops.isEmpty() && ownedSeeds.isEmpty()) {
                                item {
                                    JadeCard(contentPadding = PaddingValues(18.dp)) {
                                        Text(
                                            text = "Kho Linh Điền chưa có nông sản hay hạt giống để bán.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = jade.inkMuted
                                        )
                                    }
                                }
                            }
                        }
                        MarketTab.SEEDS -> {
                            val filteredSeeds = GameCatalog.seeds.filter { seed ->
                                when (marketSeedFilter) {
                                    MarketSeedFilter.ALL -> true
                                    MarketSeedFilter.SOIL_1_3 -> seed.requiredSoilLevel in 1..3
                                    MarketSeedFilter.SOIL_4_5 -> seed.requiredSoilLevel in 4..5
                                    MarketSeedFilter.SOIL_6_7 -> seed.requiredSoilLevel in 6..7
                                    MarketSeedFilter.SOIL_8 -> seed.requiredSoilLevel == 8
                                    MarketSeedFilter.SOIL_9_10 -> seed.requiredSoilLevel in 9..10
                                }
                            }
                            items(filteredSeeds, key = { it.id }) { seed ->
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
                                        text = "Đất cấp ${seed.requiredSoilLevel} • Lớn ${GameFormulas.formatDuration(seed.growSeconds)} • Thu ${seed.yieldMin}-${seed.yieldMax} (${GameFormulas.formatCurrencyCompact(seed.cropSellCopper)}/cái)" +
                                            if (seed.isImmortalHerb) " • Chỉ Đại Linh Nhãn" else "",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = if (seed.isImmortalHerb) jade.coinGold else MaterialTheme.colorScheme.onSurfaceVariant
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
                }

                TownBuilding.VILLAGE_JOBS -> {
                    villageJobItems(
                        state = state,
                        onStartJob = onStartJob,
                        onEvolveProfession = onEvolveProfession
                    )
                }
            }
            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun StickyBuildingControlsBar(
    building: TownBuilding,
    state: GameState,
    stats: ComputedStats,
    selectedLibraryFloor: Int,
    onSelectLibraryFloor: (Int) -> Unit,
    manualFilter: ManualShopFilter,
    onSelectManualFilter: (ManualShopFilter) -> Unit,
    alchemyRealmFilter: MajorRealm?,
    onSelectAlchemyRealm: (MajorRealm?) -> Unit,
    eqCategoryTab: Int,
    onSelectEqCategoryTab: (Int) -> Unit,
    eqSlotFilter: EquipmentSlot?,
    onSelectEqSlot: (EquipmentSlot?) -> Unit,
    eqRealmFilter: MajorRealm?,
    onSelectEqRealm: (MajorRealm?) -> Unit,
    eqStyleFilter: EquipmentSetStyle?,
    onSelectEqStyle: (EquipmentSetStyle?) -> Unit,
    innRealmFilter: MajorRealm?,
    onSelectInnRealm: (MajorRealm?) -> Unit,
    estateFilter: EstateRealmFilter,
    onSelectEstateFilter: (EstateRealmFilter) -> Unit,
    marketTab: MarketTab,
    onSelectMarketTab: (MarketTab) -> Unit,
    marketSeedFilter: MarketSeedFilter,
    onSelectMarketSeedFilter: (MarketSeedFilter) -> Unit,
    onCollectBusinessIncome: () -> Unit
) {
    val jade = JadeTheme.colors
    val realmOptions: List<Pair<MajorRealm?, String>> =
        listOf(null to "Tất cả Cảnh Giới") + MajorRealm.entries.map { it to it.displayName }

    when (building) {
        TownBuilding.MARTIAL_HALL -> Unit

        TownBuilding.MANUAL_SHOP -> {
            val floorDef = GameCatalog.libraryFloorDef(selectedLibraryFloor)
            val (floorUnlocked, floorReason) = GameFormulas.canUnlockLibraryFloor(state, selectedLibraryFloor)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(GameCatalog.libraryFloors, key = { it.floor }) { floor ->
                        val isSelected = selectedLibraryFloor == floor.floor
                        val (unlocked, _) = GameFormulas.canUnlockLibraryFloor(state, floor.floor)
                        val activeBorder = when {
                            floor.isForbiddenTuTienFloor -> jade.coinGold
                            isSelected -> jade.borderBright
                            unlocked -> jade.borderBright.copy(alpha = 0.45f)
                            else -> jade.inkMuted.copy(alpha = 0.35f)
                        }
                        Surface(
                            color = when {
                                isSelected && floor.isForbiddenTuTienFloor -> jade.coinGold.copy(alpha = 0.22f)
                                isSelected -> jade.glowStart.copy(alpha = 0.24f)
                                else -> jade.cardElevated
                            },
                            shape = RectangleShape,
                            border = BorderStroke(if (isSelected) 1.1.dp else 0.75.dp, activeBorder),
                            modifier = Modifier
                                .clickable { onSelectLibraryFloor(floor.floor) }
                                .testTag("library_floor_tab_${floor.floor}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = jade.inkMuted,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                Text(
                                    text = if (floor.isForbiddenTuTienFloor) "T10 Cấm Địa" else "Tầng ${floor.floor}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = when {
                                        floor.isForbiddenTuTienFloor -> jade.coinGold
                                        isSelected -> jade.accentText
                                        unlocked -> MaterialTheme.colorScheme.onSurface
                                        else -> jade.inkMuted
                                    }
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = if (floorUnlocked) jade.cardElevated else jade.statusDanger.copy(alpha = if (jade.isDark) 0.14f else 0.08f),
                    shape = RectangleShape,
                    border = BorderStroke(
                        0.8.dp,
                        if (floorDef.isForbiddenTuTienFloor) jade.coinGold.copy(alpha = 0.65f)
                        else if (floorUnlocked) jade.borderBright.copy(alpha = 0.45f)
                        else jade.statusDanger.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = floorDef.name,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (floorDef.isForbiddenTuTienFloor) jade.coinGold else jade.accentText
                            )
                            Text(
                                text = "Danh Vọng: ${state.reputation}/${floorDef.requiredReputation}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                color = if (state.reputation >= floorDef.requiredReputation) jade.statusSuccess else jade.statusDanger
                            )
                        }
                        Text(
                            text = if (floorUnlocked) floorDef.description else floorReason,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (floorUnlocked) MaterialTheme.colorScheme.onSurfaceVariant else jade.statusDanger
                        )
                    }
                }

                AncientDropdownSelector(
                    prefix = "Lọc",
                    selectedLabel = manualFilter.label,
                    options = ManualShopFilter.entries.map { it to it.label },
                    onSelect = onSelectManualFilter,
                    testTag = "manual_shop_dropdown"
                )
            }
            StickyBottomDivider()
        }

        TownBuilding.ALCHEMY_SHOP -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                AncientDropdownSelector(
                    prefix = "Cảnh Giới",
                    selectedLabel = alchemyRealmFilter?.displayName ?: "Tất cả Cảnh Giới",
                    options = realmOptions,
                    onSelect = onSelectAlchemyRealm,
                    testTag = "alchemy_shop_dropdown"
                )
            }
            StickyBottomDivider()
        }

        TownBuilding.EQUIPMENT_SHOP -> {
            val slotOptions: List<Pair<EquipmentSlot?, String>> =
                listOf(null to "Tất cả Vị Trí") + EquipmentSlot.entries.map { it to it.displayName }
            val styleOptions: List<Pair<EquipmentSetStyle?, String>> =
                listOf(null to "Tất cả Hệ Phái") + listOf(
                    EquipmentSetStyle.CUONG_MANH,
                    EquipmentSetStyle.THAN_PHAP,
                    EquipmentSetStyle.TU_LUYEN
                ).map { it to it.displayName }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RectangleShape)
                        .background(jade.progressTrack)
                        .border(0.8.dp, jade.borderBright.copy(alpha = 0.35f), RectangleShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf(
                        0 to "Trang Bị",
                        1 to "Phôi & Khoáng"
                    ).forEach { (tabIdx, label) ->
                        val selected = eqCategoryTab == tabIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RectangleShape)
                                .background(if (selected) jade.glowStart.copy(alpha = 0.25f) else Color.Transparent)
                                .border(if (selected) 0.9.dp else 0.dp, if (selected) jade.borderBright else Color.Transparent, RectangleShape)
                                .clickable { onSelectEqCategoryTab(tabIdx) }
                                .padding(vertical = 8.dp)
                                .testTag("equipment_shop_tab_$tabIdx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                color = if (selected) jade.accentText else jade.inkMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (eqCategoryTab == 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AncientDropdownSelector(
                            prefix = "Loại",
                            selectedLabel = eqSlotFilter?.displayName ?: "Tất cả Vị Trí",
                            options = slotOptions,
                            onSelect = onSelectEqSlot,
                            testTag = "equipment_slot_dropdown",
                            modifier = Modifier.weight(1f)
                        )
                        AncientDropdownSelector(
                            prefix = "Cảnh",
                            selectedLabel = eqRealmFilter?.displayName ?: "Tất cả Cảnh Giới",
                            options = realmOptions,
                            onSelect = onSelectEqRealm,
                            testTag = "equipment_realm_dropdown",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    AncientDropdownSelector(
                        prefix = "Hệ Phái",
                        selectedLabel = eqStyleFilter?.displayName ?: "Tất cả Hệ Phái",
                        options = styleOptions,
                        onSelect = onSelectEqStyle,
                        testTag = "equipment_style_dropdown"
                    )
                }
            }
            StickyBottomDivider()
        }

        TownBuilding.INN -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                AncientDropdownSelector(
                    prefix = "Thực Phổ",
                    selectedLabel = innRealmFilter?.displayName ?: "Tất cả Cảnh Giới",
                    options = realmOptions,
                    onSelect = onSelectInnRealm,
                    testTag = "inn_realm_dropdown"
                )
            }
            StickyBottomDivider()
        }

        TownBuilding.ESTATE -> {
            val pending = floor(state.pendingBusinessCopper).toLong()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JadeCard(
                    highlighted = pending > 0L,
                    borderColor = jade.coinGold.copy(alpha = 0.7f),
                    contentPadding = PaddingValues(12.dp)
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
                            CurrencyAmountIconDisplay(
                                totalCopper = stats.passiveIncomePerSecCopper,
                                textColor = jade.statusSuccess,
                                showPerSecSuffix = true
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
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Chờ Thu",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (pending > 0L) jade.coinGold else jade.inkMuted
                                )
                                Spacer(Modifier.height(3.dp))
                                CurrencyAmountIconDisplay(
                                    totalCopper = pending,
                                    textColor = if (pending > 0L) jade.coinGold else jade.inkMuted,
                                    showPerSecSuffix = false
                                )
                            }
                        }
                    }
                }

                AncientDropdownSelector(
                    prefix = "Phân Loại",
                    selectedLabel = estateFilter.label,
                    options = EstateRealmFilter.entries.map { it to it.label },
                    onSelect = onSelectEstateFilter,
                    testTag = "estate_filter_dropdown"
                )
            }
            StickyBottomDivider()
        }

        TownBuilding.MARKET -> {
            val sellCount = state.crops.values.sum() + state.seeds.values.sum()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RectangleShape)
                        .background(jade.progressTrack)
                        .border(0.8.dp, jade.borderBright.copy(alpha = 0.35f), RectangleShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf(
                        MarketTab.SEEDS to "Hạt Giống",
                        MarketTab.INGREDIENTS to "Bếp Lửa",
                        MarketTab.FERTILIZERS to "Phân Bón",
                        MarketTab.SELL to "Bán ($sellCount)"
                    ).forEach { (tab, label) ->
                        val selected = marketTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RectangleShape)
                                .background(if (selected) jade.glowStart.copy(alpha = 0.25f) else Color.Transparent)
                                .border(if (selected) 0.9.dp else 0.dp, if (selected) jade.borderBright else Color.Transparent, RectangleShape)
                                .clickable { onSelectMarketTab(tab) }
                                .padding(vertical = 8.dp)
                                .testTag("market_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                color = if (selected) jade.accentText else jade.inkMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (marketTab == MarketTab.SEEDS) {
                    AncientDropdownSelector(
                        prefix = "Cấp Đất",
                        selectedLabel = marketSeedFilter.label,
                        options = MarketSeedFilter.entries.map { it to it.label },
                        onSelect = onSelectMarketSeedFilter,
                        testTag = "market_seed_dropdown"
                    )
                }
            }
            StickyBottomDivider()
        }

        TownBuilding.VILLAGE_JOBS -> {
            val activeDef = state.activeJob?.let { GameCatalog.jobById(it.jobId) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                if (state.activeJob != null && activeDef != null) {
                    val prog = (state.activeJob.elapsedSeconds / activeDef.durationSeconds).toFloat().coerceIn(0f, 1f)
                    val rem = (activeDef.durationSeconds - state.activeJob.elapsedSeconds).coerceAtLeast(0.0)
                    val profProg = state.professions[activeDef.id] ?: com.example.model.ProfessionProgress()
                    val wage = GameFormulas.professionRewardCopper(activeDef, profProg.tier, profProg.level)
                    JadeCard(
                        highlighted = true,
                        borderColor = jade.coinGold.copy(alpha = 0.8f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.WorkHistory,
                                    contentDescription = null,
                                    tint = jade.coinGold,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "Đang Làm: ${activeDef.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = jade.coinGold
                                )
                            }
                            Text(
                                text = "+${GameFormulas.formatCurrencyCompact(wage)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.statusSuccess
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        GlowingProgressBar(
                            progress = prog,
                            startColor = jade.coinGold,
                            endColor = Color(0xFFFDE68A),
                            height = 15.dp,
                            showShimmer = true,
                            labelLeft = "Đang Làm",
                            labelRight = "Còn ${GameFormulas.formatDecimal(rem, 1)}s",
                            modifier = Modifier.testTag("active_job_progress_bar")
                        )
                    }
                } else {
                    Surface(
                        color = jade.cardElevated,
                        shape = RectangleShape,
                        border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("village_jobs_idle_status")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Trạng thái: Đang Rảnh",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = jade.accentText
                            )
                            Text(
                                text = "Thể Lực: ${state.stamina.toInt()}/${stats.maxStamina.toInt()}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily),
                                color = jade.staminaEnd
                            )
                        }
                    }
                }
            }
            StickyBottomDivider()
        }
    }
}

@Composable
private fun StickyBottomDivider() {
    val jade = JadeTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(0.8.dp)
            .background(jade.borderBright.copy(alpha = 0.35f))
    )
}

private fun androidx.compose.foundation.lazy.LazyListScope.martialHallItems(
    state: GameState,
    onJoinMartialHall: () -> Unit,
    onPracticeMartialHall: () -> Unit,
    onPayMonthlyTuition: () -> Unit,
    onBuyKhaiMachItem: (String) -> Unit,
    onCompleteKhaiMach: () -> Unit
) {
    item {
        val jade = JadeTheme.colors
        val entryFee = GameCatalog.SECT_ENTRY_FEE_COPPER
        val statsStage1Ok = GameFormulas.hasAllBaseStatsStage1Max(state)
        val feeOk = state.totalCopper >= entryFee
        val canJoin = GameFormulas.canJoinMartialHall(state)
        val rankDef = GameCatalog.sectRankDef(state.sectRank)
        val nextRankDef = GameCatalog.nextSectRankDef(state.sectRank)

        JadeCard(
            highlighted = !state.hasJoinedSect || state.sectRank >= GameCatalog.MAX_SECT_RANK,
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
                text = "Truyền thụ Tâm Pháp: Bát Đoạn Cẩm (Nhất Phẩm)",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (state.hasJoinedSect && state.majorRealm == MajorRealm.PHAM_TRAN) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Buff Rèn Luyện: +${GameFormulas.formatDecimal(GameFormulas.voQuanTrainingBuff(state), 1)} Khí Huyết/lần (theo Cấp ${state.sectRank})",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                    color = jade.statusSuccess
                )
            }
            Spacer(Modifier.height(10.dp))

            if (!state.hasJoinedSect) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    PrereqStatusRow(
                        label = "Ngũ Đại Căn Cốt 10/10 (thấp nhất: ${GameFormulas.formatStatValue(state.baseStats.minStat())}/${GameFormulas.formatStatValue(GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP)})",
                        met = statsStage1Ok
                    )
                    PrereqStatusRow(
                        label = "Học phí nhập môn: 10 Bạc (${GameFormulas.formatCurrencyCompact(state.totalCopper)})",
                        met = feeOk
                    )
                }
                Spacer(Modifier.height(10.dp))
                JadeGlowButton(
                    text = if (canJoin) "Nộp 10 Bạc Nhập Môn" else "Chưa Đủ Điều Kiện Nhập Môn",
                    enabled = canJoin,
                    accentStart = jade.coinGold,
                    accentEnd = Color(0xFFFDE68A),
                    onClick = onJoinMartialHall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_martial_hall_button")
                )
            } else {
                val rankProgress = GameFormulas.sectRankProgressFraction(state.sectRank, state.sectContribution)
                val labelLeft = "Cấp ${rankDef.rank}/10: ${rankDef.title}"
                val labelRight = if (nextRankDef != null) {
                    "${state.sectContribution.toInt()}/${nextRankDef.requiredContribution.toInt()}"
                } else {
                    "Quán Chủ"
                }
                GlowingProgressBar(
                    progress = rankProgress,
                    startColor = jade.coinGold,
                    endColor = Color(0xFFFDE68A),
                    height = 18.dp,
                    labelLeft = labelLeft,
                    labelRight = labelRight,
                    modifier = Modifier.testTag("martial_hall_rank_progress")
                )

                if (state.sectRank < GameCatalog.MAX_SECT_RANK) {
                    Spacer(Modifier.height(10.dp))
                    val examElapsed = state.sectExamElapsedSec
                    if (examElapsed != null) {
                        val examProg = (examElapsed / GameCatalog.SECT_EXAM_DURATION_SEC).toFloat().coerceIn(0f, 1f)
                        val rem = (GameCatalog.SECT_EXAM_DURATION_SEC - examElapsed).coerceAtLeast(0.0)
                        GlowingProgressBar(
                            progress = examProg,
                            startColor = jade.glowStart,
                            endColor = jade.glowEnd,
                            height = 15.dp,
                            showShimmer = true,
                            labelLeft = "Đang Khảo Hạch (+${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} Cống Hiến)",
                            labelRight = "Còn ${GameFormulas.formatDecimal(rem, 1)}s",
                            modifier = Modifier.testTag("martial_hall_exam_progress")
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    val hasSilver = state.totalCopper >= GameCatalog.SECT_PRACTICE_COST_COPPER
                    val hasStamina = state.stamina >= GameCatalog.SECT_PRACTICE_STAMINA_COST
                    val canPractice = !state.isDeceased && examElapsed == null && hasSilver && hasStamina
                    Button(
                        onClick = onPracticeMartialHall,
                        enabled = canPractice,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        border = if (canPractice) null else BorderStroke(0.8.dp, jade.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("practice_martial_hall_button")
                    ) {
                        Text(
                            text = if (examElapsed != null) {
                                "Đang Khảo Hạch Võ Quán..."
                            } else {
                                "Khảo Hạch (${GameCatalog.SECT_EXAM_DURATION_SEC.toInt()}s • -9 Bạc • -${GameCatalog.SECT_PRACTICE_STAMINA_COST.toInt()} TL → +${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} CH)"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = jade.statusSuccess.copy(alpha = if (jade.isDark) 0.16f else 0.10f),
                        shape = RectangleShape,
                        border = BorderStroke(0.9.dp, jade.statusSuccess.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("martial_hall_joined_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = jade.statusSuccess,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Đã sáp nhập thành Sản Nghiệp Cấp ${state.businessLevels["biz_vo_quan"] ?: 1} tại Sản Nghiệp",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = jade.statusSuccess
                            )
                        }
                    }
                }
            }
        }
    }

    // ==================== BỘ VẬT PHẨM KHAI MẠCH (MỞ KHÓA KHÍ HUYẾT) ====================
    item(key = "khai_mach_card") {
        val jade = JadeTheme.colors
        val ownedCount = state.ownedKhaiMachItemIds.size
        val totalCount = GameCatalog.khaiMachItems.size

        JadeCard(
            highlighted = state.hasJoinedSect && !state.hasCompletedKhaiMach,
            borderColor = if (state.hasCompletedKhaiMach) jade.statusSuccess.copy(alpha = 0.7f) else jade.borderBright.copy(alpha = 0.65f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bộ Vật Phẩm Khai Mạch",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (state.hasCompletedKhaiMach) jade.statusSuccess else jade.accentText
                )
                Text(
                    text = if (state.hasCompletedKhaiMach) "Đã Khai Mạch" else "$ownedCount/$totalCount món",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (state.hasCompletedKhaiMach) jade.statusSuccess else jade.coinGold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Thu thập đủ 3 bảo vật & nhập môn Võ Quán để đả thông kinh mạch, chính thức mở khóa thanh Khí Huyết.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                GameCatalog.khaiMachItems.forEach { item ->
                    val isOwned = item.id in state.ownedKhaiMachItemIds
                    val canBuy = !isOwned && !state.hasCompletedKhaiMach && state.totalCopper >= item.priceCopper
                    Surface(
                        color = jade.progressTrack.copy(alpha = 0.7f),
                        shape = RectangleShape,
                        border = BorderStroke(
                            0.8.dp,
                            if (isOwned) jade.statusSuccess.copy(alpha = 0.6f) else item.rarity.color.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isOwned) jade.statusSuccess else item.rarity.color
                                    )
                                    RarityBadge(item.rarity)
                                }
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = jade.inkMuted
                                )
                                Text(
                                    text = "Giá: ${GameFormulas.formatCurrencyCompact(item.priceCopper)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.coinGold
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (isOwned || state.hasCompletedKhaiMach) {
                                Text(
                                    text = "Đã có",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = jade.statusSuccess
                                )
                            } else {
                                Button(
                                    onClick = { onBuyKhaiMachItem(item.id) },
                                    enabled = canBuy,
                                    shape = RectangleShape,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = jade.glowStart,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        disabledContainerColor = jade.cardElevated,
                                        disabledContentColor = jade.inkMuted
                                    ),
                                    modifier = Modifier.testTag("buy_khai_mach_${item.id}")
                                ) {
                                    Text("Mua", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            if (!state.hasCompletedKhaiMach) {
                Spacer(Modifier.height(10.dp))
                val starterXp = state.ownedMartialArts["vk_bat_doan_cam"]?.masteryXp ?: 0.0
                val starterStage = GameFormulas.masteryStage(starterXp)
                val starterReady = GameFormulas.isStarterManualKhaiMachReady(state)
                val canActivate = GameFormulas.canActivateKhaiMach(state)

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    PrereqStatusRow(
                        label = "Đã nhập môn Thanh Vân Võ Quán",
                        met = state.hasJoinedSect
                    )
                    PrereqStatusRow(
                        label = "Bát Đoạn Cẩm đạt Cấp 2 Thuần Thục (${GameFormulas.formatXpValue(starterXp)} / 1.000 EXP • ${starterStage.label})",
                        met = starterReady
                    )
                    PrereqStatusRow(
                        label = "Thu thập đủ 3 vật phẩm Khai Mạch ($ownedCount/$totalCount)",
                        met = state.hasFullKhaiMachSet
                    )
                }
                Spacer(Modifier.height(10.dp))
                JadeGlowButton(
                    text = "Đả Thông Kinh Mạch (Khai Mạch)",
                    enabled = canActivate,
                    accentStart = jade.coinGold,
                    accentEnd = Color(0xFFFDE68A),
                    onClick = onCompleteKhaiMach,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complete_khai_mach_button")
                )
            }
        }
    }

    item {
        val jade = JadeTheme.colors
        val patronDef = GameCatalog.sectPatronStipendFor(state.sectPrivilegeMode)
        val rankDef = GameCatalog.sectRankDef(state.sectRank)
        val hasDebt = state.tuitionDebtMonths > 0
        val isTuitionRank = state.sectRank in 1..6
        val isStipendRank = state.sectRank in 7..9

        if (patronDef != null) {
            val monthRewardsLabel = patronDef.monthlyRewards.entries.joinToString(", ") { (id, q) ->
                "${q}x ${GameCatalog.consumableById(id)?.name ?: id}"
            }
            val yearRewardsLabel = patronDef.yearlyRewards.entries.joinToString(", ") { (id, q) ->
                "${q}x ${GameCatalog.consumableById(id)?.name ?: id}"
            }
            JadeCard(
                highlighted = true,
                borderColor = jade.coinGold.copy(alpha = 0.8f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = patronDef.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = jade.coinGold
                    )
                    Text(
                        text = "+${patronDef.monthlyGold} Vàng/tháng",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = jade.statusSuccess
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = patronDef.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "• Bổng lộc tháng: +${patronDef.monthlyGold} Vàng" +
                        if (monthRewardsLabel.isNotBlank()) ", $monthRewardsLabel" else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                    color = jade.accentText
                )
                Text(
                    text = "• Thưởng cuối năm: +${patronDef.yearlyGold} Vàng" +
                        if (yearRewardsLabel.isNotBlank()) ", $yearRewardsLabel" else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                    color = jade.coinGold
                )
                Spacer(Modifier.height(10.dp))
                val monthProg = (1.0 - state.monthlyStipendCooldownSec / GameCatalog.SECT_MONTH_COOLDOWN_SEC)
                    .toFloat().coerceIn(0f, 1f)
                GlowingProgressBar(
                    progress = monthProg,
                    startColor = jade.statusSuccess,
                    endColor = jade.glowEnd,
                    height = 16.dp,
                    labelLeft = "Kỳ bổng lộc tháng",
                    labelRight = GameFormulas.formatDuration(state.monthlyStipendCooldownSec)
                )
                Spacer(Modifier.height(6.dp))
                val yearProg = (state.yearlyStipendDaysAccumulated / GameCatalog.DAYS_PER_YEAR.toDouble())
                    .toFloat().coerceIn(0f, 1f)
                GlowingProgressBar(
                    progress = yearProg,
                    startColor = jade.coinGold,
                    endColor = Color(0xFFFDE68A),
                    height = 14.dp,
                    labelLeft = "Chu kỳ thưởng năm",
                    labelRight = "${state.yearlyStipendDaysAccumulated.toInt()}/${GameCatalog.DAYS_PER_YEAR} ngày"
                )
            }
            return@item
        }

        JadeCard(
            highlighted = hasDebt,
            borderColor = if (hasDebt) jade.statusDanger.copy(alpha = 0.8f) else jade.borderBright.copy(alpha = 0.4f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        state.sectRank >= GameCatalog.MAX_SECT_RANK -> "Chưởng Quản Võ Quán"
                        isStipendRank -> "Bổng Lộc Hàng Tháng"
                        else -> "Học Phí Hàng Tháng"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = jade.accentText
                )
                Text(
                    text = when {
                        state.sectRank >= GameCatalog.MAX_SECT_RANK -> "Sản Nghiệp"
                        isStipendRank -> "+${GameFormulas.formatCurrencyCompact(rankDef.monthlyStipendCopper)} / tháng"
                        else -> "${GameFormulas.formatCurrencyCompact(rankDef.monthlyTuitionCopper)} / tháng"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isStipendRank || state.sectRank >= GameCatalog.MAX_SECT_RANK) jade.statusSuccess else jade.coinGold
                )
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                color = jade.softSky,
                shape = RectangleShape,
                border = BorderStroke(0.75.dp, jade.borderBright.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = rankDef.summaryNote,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            if (state.hasJoinedSect && state.sectRank < GameCatalog.MAX_SECT_RANK) {
                Spacer(Modifier.height(10.dp))
                val prog = (1.0 - state.tuitionCooldownSec / GameCatalog.SECT_MONTH_COOLDOWN_SEC)
                    .toFloat().coerceIn(0f, 1f)
                GlowingProgressBar(
                    progress = prog,
                    startColor = if (isStipendRank) jade.statusSuccess else jade.glowStart,
                    endColor = jade.glowEnd,
                    height = 16.dp,
                    labelLeft = if (isStipendRank) "Kỳ bổng lộc tiếp theo" else "Kỳ học phí (Đã đóng: ${state.tuitionMonthsPaid})",
                    labelRight = GameFormulas.formatDuration(state.tuitionCooldownSec)
                )
            }

            if (hasDebt && isTuitionRank) {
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
                            text = "Nợ ${state.tuitionDebtMonths}/${GameCatalog.MAX_TUITION_DEBT_MONTHS} tháng (quá 3 tháng sẽ bị trục xuất)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = jade.statusDanger
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val fee = rankDef.monthlyTuitionCopper
                JadeGlowButton(
                    text = "Đóng ${GameFormulas.formatCurrencyCompact(fee)} Trả Nợ",
                    enabled = state.totalCopper >= fee,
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

    item {
        SectionHeader(
            title = "Hệ Thống 10 Cấp Bậc",
            trailing = "Ký Danh ➔ Quán Chủ"
        )
    }

    items(GameCatalog.sectRanks, key = { it.rank }) { tier ->
        val jade = JadeTheme.colors
        val isCurrent = state.hasJoinedSect && state.sectRank == tier.rank
        val isPassed = state.hasJoinedSect && state.sectRank > tier.rank
        JadeCard(
            highlighted = isCurrent,
            borderColor = when {
                isCurrent -> jade.coinGold
                isPassed -> jade.statusSuccess.copy(alpha = 0.55f)
                else -> null
            },
            contentPadding = PaddingValues(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cấp ${tier.rank}: ${tier.title}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = when {
                        isCurrent -> jade.coinGold
                        isPassed -> jade.statusSuccess
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = when {
                        isCurrent -> "Hiện tại"
                        isPassed -> "Đã đạt"
                        else -> "${tier.requiredContribution.toInt()} Cống Hiến"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                    color = when {
                        isCurrent -> jade.coinGold
                        isPassed -> jade.statusSuccess
                        else -> jade.inkMuted
                    }
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = tier.summaryNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrereqStatusRow(
    label: String,
    met: Boolean
) {
    val jade = JadeTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (met) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
            contentDescription = null,
            tint = if (met) jade.statusSuccess else jade.statusDanger,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (met) jade.statusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CurrencyAmountIconDisplay(
    totalCopper: Long,
    textColor: Color,
    showPerSecSuffix: Boolean = false
) {
    val breakdown = GameFormulas.splitCurrency(totalCopper)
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
        if (showPerSecSuffix) {
            Text(text = "/s", style = style, color = textColor)
        }
    }
}
