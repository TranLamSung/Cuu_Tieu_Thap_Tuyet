package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BusinessDef
import com.example.model.ComputedStats
import com.example.model.EquipmentSetStyle
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.ItemRarity
import com.example.model.KhaiMachItemDef
import com.example.model.MajorRealm
import com.example.model.RealmResourceType
import com.example.model.TownBuilding
import com.example.model.VillageJobDef
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.InlineCurrencyWithIcons
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.RarityItemIconBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.SilverIngotIcon
import com.example.ui.components.WuxiaItemCategory
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.floor

/**
 * Tab 5 [Địa Đồ]:
 * Ancient ink-wash Xuan parchment world map + classical Wuxia building detail views
 * with sticky dropdown filters & status bars.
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
    onToggleAutoJob: (String) -> Unit,
    onEvolveProfession: (String) -> Unit,
    onToggleAutoExam: (Boolean) -> Unit,
    onToggleAutoJobRepeat: (Boolean) -> Unit,
    onOpenExpedition: () -> Unit = {},
    onSellEquipment: (String) -> Unit = {},
    onSellEquipmentMaterial: (String, Int) -> Unit = { _, _ -> },
    onSellAllEquipmentMaterials: () -> Unit = {},
    onSellConsumable: (String, Int) -> Unit = { _, _ -> },
    onSellFood: (String, Int) -> Unit = { _, _ -> },
    onSellCookingIngredient: (String, Int) -> Unit = { _, _ -> },
    onSellAllCookingIngredients: () -> Unit = {},
    onSellAllFertilizers: () -> Unit = {},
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
            onToggleAutoJob = onToggleAutoJob,
            onEvolveProfession = onEvolveProfession,
            onToggleAutoExam = onToggleAutoExam,
            onToggleAutoJobRepeat = onToggleAutoJobRepeat,
            onSellEquipment = onSellEquipment,
            onSellEquipmentMaterial = onSellEquipmentMaterial,
            onSellAllEquipmentMaterials = onSellAllEquipmentMaterials,
            onSellConsumable = onSellConsumable,
            onSellFood = onSellFood,
            onSellCookingIngredient = onSellCookingIngredient,
            onSellAllCookingIngredients = onSellAllCookingIngredients,
            onSellAllFertilizers = onSellAllFertilizers,
            modifier = modifier
        )
        return
    }

    AncientWorldMapView(
        state = state,
        stats = stats,
        onOpenBuilding = { building -> onOpenBuilding(building) },
        onGoToHome = onGoToHome,
        onOpenExpedition = onOpenExpedition,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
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
    onToggleAutoJob: (String) -> Unit,
    onEvolveProfession: (String) -> Unit,
    onToggleAutoExam: (Boolean) -> Unit,
    onToggleAutoJobRepeat: (Boolean) -> Unit,
    onSellEquipment: (String) -> Unit = {},
    onSellEquipmentMaterial: (String, Int) -> Unit = { _, _ -> },
    onSellAllEquipmentMaterials: () -> Unit = {},
    onSellConsumable: (String, Int) -> Unit = { _, _ -> },
    onSellFood: (String, Int) -> Unit = { _, _ -> },
    onSellCookingIngredient: (String, Int) -> Unit = { _, _ -> },
    onSellAllCookingIngredients: () -> Unit = {},
    onSellAllFertilizers: () -> Unit = {},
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
    var marketTab by remember { mutableStateOf(MarketTab.SEEDS) }
    var detailJob by remember { mutableStateOf<VillageJobDef?>(null) }
    var detailBusiness by remember { mutableStateOf<BusinessDef?>(null) }
    var detailKhaiMachItem by remember { mutableStateOf<KhaiMachItemDef?>(null) }

    detailJob?.let { job ->
        JobDetailDialog(
            job = job,
            state = state,
            onDismiss = { detailJob = null }
        )
    }
    detailBusiness?.let { biz ->
        BusinessDetailDialog(
            biz = biz,
            state = state,
            onDismiss = { detailBusiness = null }
        )
    }
    detailKhaiMachItem?.let { kmItem ->
        KhaiMachItemDetailDialog(
            item = kmItem,
            isOwned = kmItem.id in state.ownedKhaiMachItemIds,
            hasCompletedKhaiMach = state.hasCompletedKhaiMach,
            onDismiss = { detailKhaiMachItem = null }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Minimalist Header: Back Arrow Icon ONLY on top-left + Location Name on top-right (hidden for VILLAGE_JOBS)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(jade.headerSurface)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val backShape = RoundedCornerShape(6.dp)
            Surface(
                color = jade.cardElevated,
                shape = backShape,
                border = BorderStroke(0.9.dp, jade.brassGold.copy(alpha = 0.68f)),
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
            if (building != TownBuilding.VILLAGE_JOBS) {
                Text(
                    text = building.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.accentText,
                    textAlign = TextAlign.End
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(jade.brassGold.copy(alpha = 0.42f))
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
            marketTab = marketTab,
            onSelectMarketTab = { marketTab = it },
            onCollectBusinessIncome = onCollectBusinessIncome,
            onToggleAutoJobRepeat = onToggleAutoJobRepeat
        )

        val isJobs = building == TownBuilding.VILLAGE_JOBS
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = if (isJobs) {
                PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            } else {
                PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            },
            verticalArrangement = Arrangement.spacedBy(if (isJobs) 6.dp else 10.dp)
        ) {
            when (building) {
                TownBuilding.MARTIAL_HALL -> {
                    martialHallItems(
                        state = state,
                        onJoinMartialHall = onJoinMartialHall,
                        onPracticeMartialHall = onPracticeMartialHall,
                        onPayMonthlyTuition = onPayMonthlyTuition,
                        onShowKhaiMachDetail = { detailKhaiMachItem = it },
                        onCompleteKhaiMach = onCompleteKhaiMach,
                        onToggleAutoExam = onToggleAutoExam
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
                        onBuyConsumable = onBuyConsumable,
                        onBuyKhaiMachItem = onBuyKhaiMachItem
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
                            val canAfford1 = state.totalCopper >= food.priceCopper
                            val canAfford5 = state.totalCopper >= food.priceCopper * 5
                            val ownedQty = state.foods[food.id] ?: 0
                            val qiNote = if (food.qiBloodGain > 0.0) {
                                when (state.activeResourceType) {
                                    RealmResourceType.INTERNAL_FORCE -> " • +${GameFormulas.formatDecimal(food.qiBloodGain * 0.10, 1)} Nội Kình"
                                    RealmResourceType.TRANSFORM_FORCE -> " • +${GameFormulas.formatDecimal(food.qiBloodGain * 0.06, 1)} Hóa Kình"
                                    RealmResourceType.TRUE_QI -> " • +${GameFormulas.formatDecimal(food.qiBloodGain * 0.04, 1)} Chân Khí"
                                    else -> " • +${GameFormulas.formatCompactInt(food.qiBloodGain)} Khí Huyết"
                                }
                            } else ""
                            JadeCard(contentPadding = PaddingValues(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RarityItemIconBox(
                                        category = WuxiaItemCategory.FOOD,
                                        rarityColor = if (realmOk) jade.staminaStart else jade.inkMuted,
                                        isLocked = !realmOk,
                                        size = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = food.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = WuxiaDisplayFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (realmOk) MaterialTheme.colorScheme.onSurface else jade.inkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (ownedQty > 0) {
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Có: ${GameFormulas.formatCompactInt(ownedQty.toDouble())}",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = WuxiaMonoFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = jade.accentText,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "+${GameFormulas.formatCompactInt(food.hpRestore)} Sinh Lực • +${GameFormulas.formatCompactInt(food.staminaRestore)} Thể Lực" +
                                                (if (food.satietyRestore > 0.0) " • +${GameFormulas.formatCompactInt(food.satietyRestore)} Độ No" else "") +
                                                qiNote,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = jade.staminaEnd
                                        )
                                    }
                                }
                                Spacer(Modifier.height(7.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        val foodPriceColor = if (!realmOk) jade.cinnabar else jade.coinGold
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            InlineCurrencyWithIcons(
                                                totalCopper = food.priceCopper,
                                                textColor = foodPriceColor,
                                                iconSize = 11.5.dp,
                                                fontSize = 11f,
                                                modifier = Modifier.align(Alignment.CenterVertically)
                                            )
                                            if (!realmOk) {
                                                Text(
                                                    text = "• Cần ${food.minRealm.displayName}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = WuxiaMonoFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = foodPriceColor,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                            }
                                        }
                                        InlineCurrencyWithIcons(
                                            totalCopper = food.sellPriceCopper,
                                            textColor = jade.inkMuted,
                                            iconSize = 10.dp,
                                            fontSize = 9.5f,
                                            fontWeight = FontWeight.Normal,
                                            prefix = "Bán: "
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TownBeveledActionButton(
                                            text = "x5",
                                            tone = if (realmOk && canAfford5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                                            enabled = realmOk && canAfford5,
                                            onClick = { onBuyFood(food.id, 5) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                            modifier = Modifier
                                                .width(48.dp)
                                                .height(32.dp)
                                        )
                                        TownBeveledActionButton(
                                            text = if (realmOk) "Mua" else "Khóa",
                                            tone = if (realmOk && canAfford1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                                            enabled = realmOk && canAfford1,
                                            onClick = { onBuyFood(food.id, 1) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                            modifier = Modifier
                                                .width(72.dp)
                                                .height(32.dp)
                                                .testTag("buy_food_${food.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                TownBuilding.ESTATE -> {
                    val visibleBusinesses = GameCatalog.businesses.filter { biz ->
                        !biz.isSectEstate ||
                            (state.businessLevels[biz.id] ?: 0) > 0 ||
                            state.sectRank >= GameCatalog.MAX_SECT_RANK ||
                            state.sectGraduatedToEstate
                    }

                    items(visibleBusinesses, key = { it.id }) { biz ->
                        val lvl = state.businessLevels[biz.id] ?: 0
                        val isMax = lvl >= biz.maxLevel
                        val realmOk = lvl > 0 || state.majorRealm.order >= biz.minRealm.order
                        val cost = GameCatalog.businessUpgradeCost(biz, lvl)
                        val canAfford = realmOk && !isMax && state.totalCopper >= cost

                        JadeCard(
                            highlighted = lvl > 0,
                            borderColor = if (biz.isSectEstate) jade.brassGold.copy(alpha = 0.78f) else null,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RarityItemIconBox(
                                    category = WuxiaItemCategory.ESTATE,
                                    rarityColor = if (biz.isSectEstate || lvl > 0) jade.brassGold else jade.accentText,
                                    isLocked = !realmOk && lvl == 0,
                                    size = 44.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = biz.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = WuxiaDisplayFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (biz.isSectEstate) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            color = jade.cardElevated,
                                            shape = RectangleShape,
                                            border = BorderStroke(0.85.dp, jade.brassGold.copy(alpha = 0.72f)),
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { detailBusiness = biz }
                                                .semantics { contentDescription = "Chi tiết ${biz.name}" }
                                                .testTag("biz_info_${biz.id}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "!",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = WuxiaMonoFamily,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = jade.accentText
                                                )
                                            }
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "Sinh lời:",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontSize = 11.sp
                                            ),
                                            color = jade.statusSuccess
                                        )
                                        if (lvl == 0) {
                                            InlineCurrencyWithIcons(
                                                totalCopper = biz.incomePerSecCopper,
                                                textColor = jade.statusSuccess,
                                                showPerSecSuffix = true
                                            )
                                        } else if (!isMax) {
                                            InlineCurrencyWithIcons(
                                                totalCopper = biz.incomePerSecCopper * lvl,
                                                textColor = jade.statusSuccess,
                                                showPerSecSuffix = true
                                            )
                                            Text(
                                                text = "→",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = WuxiaMonoFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = jade.statusSuccess
                                            )
                                            InlineCurrencyWithIcons(
                                                totalCopper = biz.incomePerSecCopper * (lvl + 1),
                                                textColor = jade.statusSuccess,
                                                showPerSecSuffix = true
                                            )
                                        } else {
                                            InlineCurrencyWithIcons(
                                                totalCopper = biz.incomePerSecCopper * lvl,
                                                textColor = jade.statusSuccess,
                                                showPerSecSuffix = true
                                            )
                                        }
                                    }
                                    if (!isMax) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "Giá:",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = WuxiaMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = jade.coinGold
                                            )
                                            InlineCurrencyWithIcons(
                                                totalCopper = cost,
                                                textColor = jade.coinGold
                                            )
                                            if (lvl == 0 && !realmOk && biz.minRealm.order > 0) {
                                                Text(
                                                    text = "• Cần ${biz.minRealm.displayName}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                    color = jade.cinnabar
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Đã đạt cấp tối đa",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontSize = 11.sp
                                            ),
                                            color = jade.inkMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                                TownBeveledActionButton(
                                    text = when {
                                        isMax -> "Tối đa"
                                        !realmOk -> "Khóa"
                                        lvl == 0 -> "Mua"
                                        else -> "Nâng cấp"
                                    },
                                    tone = when {
                                        !canAfford -> WuxiaBevelTone.STONE
                                        lvl > 0 -> WuxiaBevelTone.BRASS_GOLD
                                        else -> WuxiaBevelTone.PINE_JADE
                                    },
                                    enabled = canAfford,
                                    onClick = { onBuyOrUpgradeBusiness(biz.id) },
                                    fontSize = 11f,
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(34.dp)
                                        .testTag("buy_biz_${biz.id}")
                                )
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
                            val ownedSellableEquipments = state.ownedEquipmentIds.mapNotNull { id ->
                                GameCatalog.equipmentById(id)?.takeIf { !it.isDefaultEvolving }
                            }.sortedWith(compareByDescending<com.example.model.EquipmentDef> { GameFormulas.effectiveEquipmentTier(state, it) }.thenBy { it.slot.ordinal })
                            val ownedMaterials = state.equipmentMaterials.entries.mapNotNull { (matId, qty) ->
                                if (qty <= 0) null else GameCatalog.equipmentMaterialById(matId)?.let { it to qty }
                            }.sortedWith(compareBy<Pair<com.example.model.EquipmentMaterialDef, Int>> { it.first.isBlank }.thenBy { it.first.minTier })
                            val ownedConsumables = state.consumables.entries.mapNotNull { (id, qty) ->
                                if (qty <= 0) null else GameCatalog.consumableById(id)?.let { it to qty }
                            }
                            val ownedFertilizers = state.consumables.entries.mapNotNull { (id, qty) ->
                                if (qty <= 0) null else GameCatalog.fertilizerById(id)?.let { it to qty }
                            }
                            val ownedFoods = state.foods.entries.mapNotNull { (id, qty) ->
                                if (qty <= 0) null else GameCatalog.foodById(id)?.let { it to qty }
                            }
                            val ownedIngredients = state.rawIngredients.entries.mapNotNull { (id, qty) ->
                                if (qty <= 0) null else GameCatalog.cookingIngredientById(id)?.let { it to qty }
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
                                    TownBeveledActionButton(
                                        text = "Bán Tất Cả Nông Sản (+${GameFormulas.formatCurrencyCompact(totalVal)})",
                                        tone = WuxiaBevelTone.BRASS_GOLD,
                                        enabled = true,
                                        onClick = onSellAllCrops,
                                        fontSize = 12f,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_all_crops_button")
                                            .semantics { contentDescription = "Bán Tất Cả Nông Sản (+${GameFormulas.formatCurrencyCompact(totalVal)})" },
                                        customContent = { fg ->
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Bán Tất Cả Nông Sản (",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = fg,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                InlineCurrencyWithIcons(
                                                    totalCopper = totalVal,
                                                    textColor = fg,
                                                    iconSize = 12.dp,
                                                    fontSize = 12f,
                                                    spacedBy = 2.dp,
                                                    prefix = "+",
                                                    suffix = ")",
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                            }
                                        }
                                    )
                                }
                                items(ownedCrops, key = { "crop_${it.first.cropId}" }) { (seed, qty) ->
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = WuxiaItemCategory.SEED,
                                                rarityColor = seed.rarity.color,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${seed.cropName} (x$qty)",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = seed.rarity.color
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = seed.cropSellCopper,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Đơn giá: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    Text(
                                                        text = "•",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.coinGold,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = seed.cropSellCopper * qty,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Tổng: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TownBeveledActionButton(
                                                    text = "Bán 1",
                                                    tone = WuxiaBevelTone.STONE,
                                                    enabled = true,
                                                    onClick = { onSellCrop(seed.cropId, 1) },
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)
                                                )
                                                TownBeveledActionButton(
                                                    text = "Bán hết",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    enabled = true,
                                                    onClick = { onSellCrop(seed.cropId, qty) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                                                )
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
                                    TownBeveledActionButton(
                                        text = "Bán Tất Cả Hạt Giống (+${GameFormulas.formatCurrencyCompact(totalSeedVal)})",
                                        tone = WuxiaBevelTone.PINE_JADE,
                                        enabled = true,
                                        onClick = onSellAllSeeds,
                                        fontSize = 12f,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_all_seeds_button")
                                            .semantics { contentDescription = "Bán Tất Cả Hạt Giống (+${GameFormulas.formatCurrencyCompact(totalSeedVal)})" },
                                        customContent = { fg ->
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Bán Tất Cả Hạt Giống (",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = fg,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                InlineCurrencyWithIcons(
                                                    totalCopper = totalSeedVal,
                                                    textColor = fg,
                                                    iconSize = 12.dp,
                                                    fontSize = 12f,
                                                    spacedBy = 2.dp,
                                                    prefix = "+",
                                                    suffix = ")",
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                            }
                                        }
                                    )
                                }
                                items(ownedSeeds, key = { "sell_seed_${it.first.id}" }) { (seed, qty) ->
                                    val sellPrice = GameCatalog.seedSellPriceCopper(seed)
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = WuxiaItemCategory.SEED,
                                                rarityColor = seed.rarity.color,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${seed.name} (x$qty)",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = seed.rarity.color
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = sellPrice,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Thu mua: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    Text(
                                                        text = "•",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.coinGold,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = sellPrice * qty,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Tổng: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TownBeveledActionButton(
                                                    text = "Bán 1",
                                                    tone = WuxiaBevelTone.STONE,
                                                    enabled = true,
                                                    onClick = { onSellSeed(seed.id, 1) },
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_seed_1_${seed.id}")
                                                )
                                                TownBeveledActionButton(
                                                    text = "Bán hết",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    enabled = true,
                                                    onClick = { onSellSeed(seed.id, qty) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_seed_all_${seed.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (ownedSellableEquipments.isNotEmpty()) {
                                item(key = "hdr_sell_equipments") {
                                    SectionHeader(
                                        title = "Trang Bị Dư Thừa (50%)",
                                        trailing = "${ownedSellableEquipments.size} món"
                                    )
                                }
                                items(ownedSellableEquipments, key = { "sell_eq_${it.id}" }) { eq ->
                                    val isEquipped = state.equippedBySlot[eq.slot] == eq.id
                                    val effRarity = GameFormulas.effectiveEquipmentRarity(state, eq)
                                    val effEnh = GameFormulas.effectiveEquipmentEnhance(state, eq.id)
                                    val dismantlePreview = GameFormulas.dismantleEquipmentPreview(state, eq.id)
                                    val eqCategory = when (eq.slot) {
                                        EquipmentSlot.VU_KHI -> WuxiaItemCategory.SWORD
                                        EquipmentSlot.MU -> WuxiaItemCategory.HELMET
                                        EquipmentSlot.AO -> WuxiaItemCategory.ARMOR
                                        EquipmentSlot.QUAN -> WuxiaItemCategory.PANTS
                                        EquipmentSlot.GANG_TAY -> WuxiaItemCategory.GAUNTLET
                                        EquipmentSlot.GIAY -> WuxiaItemCategory.BOOTS
                                        EquipmentSlot.PHU_KIEN -> WuxiaItemCategory.ACCESSORY
                                    }
                                    JadeCard(
                                        borderColor = effRarity.color.copy(alpha = 0.45f),
                                        contentPadding = PaddingValues(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = eqCategory,
                                                rarityColor = effRarity.color,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = (if (effEnh > 0) "${eq.name} +$effEnh" else eq.name) +
                                                        if (isEquipped) " (Đang mặc)" else "",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = effRarity.color,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = eq.sellPriceCopper,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Thu mua: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    if (dismantlePreview.refundedMaterials.isNotEmpty()) {
                                                        Text(
                                                            text = "• +${dismantlePreview.refundedMaterials.values.sum()} NL cường hóa",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                            color = jade.coinGold,
                                                            modifier = Modifier.align(Alignment.CenterVertically)
                                                        )
                                                    }
                                                }
                                            }
                                            TownBeveledActionButton(
                                                text = "Bán",
                                                tone = WuxiaBevelTone.BRASS_GOLD,
                                                enabled = true,
                                                onClick = { onSellEquipment(eq.id) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.testTag("market_sell_eq_${eq.id}")
                                            )
                                        }
                                    }
                                }
                            }

                            if (ownedMaterials.isNotEmpty()) {
                                val totalMatVal = ownedMaterials.sumOf { (m, q) -> m.sellPriceCopper * q }
                                item(key = "hdr_sell_materials") {
                                    SectionHeader(
                                        title = "Khoáng Thạch & Phôi Rèn (50%)",
                                        trailing = "${ownedMaterials.sumOf { it.second }} cái"
                                    )
                                }
                                item(key = "sell_all_materials_btn") {
                                    TownBeveledActionButton(
                                        text = "Bán Tất Cả Phôi & Khoáng (+${GameFormulas.formatCurrencyCompact(totalMatVal)})",
                                        tone = WuxiaBevelTone.PINE_JADE,
                                        enabled = true,
                                        onClick = onSellAllEquipmentMaterials,
                                        fontSize = 12f,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_all_materials_button")
                                            .semantics { contentDescription = "Bán Tất Cả Phôi & Khoáng (+${GameFormulas.formatCurrencyCompact(totalMatVal)})" },
                                        customContent = { fg ->
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Bán Tất Cả Phôi & Khoáng (",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = fg,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                InlineCurrencyWithIcons(
                                                    totalCopper = totalMatVal,
                                                    textColor = fg,
                                                    iconSize = 12.dp,
                                                    fontSize = 12f,
                                                    spacedBy = 2.dp,
                                                    prefix = "+",
                                                    suffix = ")",
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                            }
                                        }
                                    )
                                }
                                items(ownedMaterials, key = { "sell_mat_${it.first.id}" }) { (mat, qty) ->
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = if (mat.isBlank) WuxiaItemCategory.SWORD else WuxiaItemCategory.ACCESSORY,
                                                rarityColor = mat.rarity.color,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${mat.name} (x$qty) • ${if (mat.isBlank) "Phôi" else "Khoáng"}",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = mat.rarity.color,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = mat.sellPriceCopper,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Đơn giá: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    Text(
                                                        text = "•",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.coinGold,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = mat.sellPriceCopper * qty,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Tổng: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TownBeveledActionButton(
                                                    text = "Bán 1",
                                                    tone = WuxiaBevelTone.STONE,
                                                    enabled = true,
                                                    onClick = { onSellEquipmentMaterial(mat.id, 1) },
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_mat_1_${mat.id}")
                                                )
                                                TownBeveledActionButton(
                                                    text = "Bán hết",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    enabled = true,
                                                    onClick = { onSellEquipmentMaterial(mat.id, qty) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_mat_all_${mat.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (ownedConsumables.isNotEmpty()) {
                                item(key = "hdr_sell_consumables") {
                                    SectionHeader(
                                        title = "Đan Dược & Thịt Thú Quý (50%)",
                                        trailing = "${ownedConsumables.sumOf { it.second }} món"
                                    )
                                }
                                items(ownedConsumables, key = { "sell_cons_${it.first.id}" }) { (cons, qty) ->
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = WuxiaItemCategory.PILL,
                                                rarityColor = cons.rarity.color,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${cons.name} (x$qty)" +
                                                        if (cons.isPreciousMeat) " • Thịt Quý" else "",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = cons.rarity.color,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = cons.sellPriceCopper,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Đơn giá: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    Text(
                                                        text = "•",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.coinGold,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = cons.sellPriceCopper * qty,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Tổng: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TownBeveledActionButton(
                                                    text = "Bán 1",
                                                    tone = WuxiaBevelTone.STONE,
                                                    enabled = true,
                                                    onClick = { onSellConsumable(cons.id, 1) },
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_cons_1_${cons.id}")
                                                )
                                                TownBeveledActionButton(
                                                    text = "Bán hết",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    enabled = true,
                                                    onClick = { onSellConsumable(cons.id, qty) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_cons_all_${cons.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (ownedFoods.isNotEmpty()) {
                                item(key = "hdr_sell_foods") {
                                    SectionHeader(
                                        title = "Thức Ăn & Mỹ Tửu (50%)",
                                        trailing = "${ownedFoods.sumOf { it.second }} món"
                                    )
                                }
                                items(ownedFoods, key = { "sell_food_${it.first.id}" }) { (food, qty) ->
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = WuxiaItemCategory.FOOD,
                                                rarityColor = jade.staminaEnd,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${food.name} (x$qty)",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = food.sellPriceCopper,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Đơn giá: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    Text(
                                                        text = "•",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.coinGold,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = food.sellPriceCopper * qty,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Tổng: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TownBeveledActionButton(
                                                    text = "Bán 1",
                                                    tone = WuxiaBevelTone.STONE,
                                                    enabled = true,
                                                    onClick = { onSellFood(food.id, 1) },
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_food_1_${food.id}")
                                                )
                                                TownBeveledActionButton(
                                                    text = "Bán hết",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    enabled = true,
                                                    onClick = { onSellFood(food.id, qty) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_food_all_${food.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (ownedIngredients.isNotEmpty()) {
                                val totalIngVal = ownedIngredients.sumOf { (ing, q) -> ing.sellPriceCopper * q }
                                item(key = "hdr_sell_ingredients") {
                                    SectionHeader(
                                        title = "Nguyên Liệu Bếp (50%)",
                                        trailing = "${ownedIngredients.sumOf { it.second }} phần"
                                    )
                                }
                                item(key = "sell_all_ingredients_btn") {
                                    TownBeveledActionButton(
                                        text = "Bán Tất Cả Nguyên Liệu Bếp (+${GameFormulas.formatCurrencyCompact(totalIngVal)})",
                                        tone = WuxiaBevelTone.PINE_JADE,
                                        enabled = true,
                                        onClick = onSellAllCookingIngredients,
                                        fontSize = 12f,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_all_ingredients_button")
                                            .semantics { contentDescription = "Bán Tất Cả Nguyên Liệu Bếp (+${GameFormulas.formatCurrencyCompact(totalIngVal)})" },
                                        customContent = { fg ->
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Bán Tất Cả Nguyên Liệu Bếp (",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = fg,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                InlineCurrencyWithIcons(
                                                    totalCopper = totalIngVal,
                                                    textColor = fg,
                                                    iconSize = 12.dp,
                                                    fontSize = 12f,
                                                    spacedBy = 2.dp,
                                                    prefix = "+",
                                                    suffix = ")",
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                            }
                                        }
                                    )
                                }
                                items(ownedIngredients, key = { "sell_ing_${it.first.id}" }) { (ing, qty) ->
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = WuxiaItemCategory.FOOD,
                                                rarityColor = ing.rarity.color,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${ing.name} (x$qty)",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = ing.rarity.color
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = ing.sellPriceCopper,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Đơn giá: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    Text(
                                                        text = "•",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.coinGold,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = ing.sellPriceCopper * qty,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Tổng: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TownBeveledActionButton(
                                                    text = "Bán 1",
                                                    tone = WuxiaBevelTone.STONE,
                                                    enabled = true,
                                                    onClick = { onSellCookingIngredient(ing.id, 1) },
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_ing_1_${ing.id}")
                                                )
                                                TownBeveledActionButton(
                                                    text = "Bán hết",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    enabled = true,
                                                    onClick = { onSellCookingIngredient(ing.id, qty) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_ing_all_${ing.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (ownedFertilizers.isNotEmpty()) {
                                val totalFertVal = ownedFertilizers.sumOf { (f, q) -> f.sellPriceCopper * q }
                                item(key = "hdr_sell_fertilizers") {
                                    SectionHeader(
                                        title = "Phân Bón Linh Điền (50%)",
                                        trailing = "${ownedFertilizers.sumOf { it.second }} túi"
                                    )
                                }
                                item(key = "sell_all_fertilizers_btn") {
                                    TownBeveledActionButton(
                                        text = "Bán Tất Cả Phân Bón (+${GameFormulas.formatCurrencyCompact(totalFertVal)})",
                                        tone = WuxiaBevelTone.PINE_JADE,
                                        enabled = true,
                                        onClick = onSellAllFertilizers,
                                        fontSize = 12f,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sell_all_fertilizers_button")
                                            .semantics { contentDescription = "Bán Tất Cả Phân Bón (+${GameFormulas.formatCurrencyCompact(totalFertVal)})" },
                                        customContent = { fg ->
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Bán Tất Cả Phân Bón (",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = fg,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                InlineCurrencyWithIcons(
                                                    totalCopper = totalFertVal,
                                                    textColor = fg,
                                                    iconSize = 12.dp,
                                                    fontSize = 12f,
                                                    spacedBy = 2.dp,
                                                    prefix = "+",
                                                    suffix = ")",
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                            }
                                        }
                                    )
                                }
                                items(ownedFertilizers, key = { "sell_fert_${it.first.id}" }) { (fert, qty) ->
                                    JadeCard(contentPadding = PaddingValues(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RarityItemIconBox(
                                                category = WuxiaItemCategory.FERTILIZER,
                                                rarityColor = fert.rarity.color,
                                                size = 38.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${fert.name} (x$qty)",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = fert.rarity.color
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = fert.sellPriceCopper,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Đơn giá: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    Text(
                                                        text = "•",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.coinGold,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                    InlineCurrencyWithIcons(
                                                        totalCopper = fert.sellPriceCopper * qty,
                                                        textColor = jade.coinGold,
                                                        iconSize = 11.dp,
                                                        fontSize = 11f,
                                                        fontWeight = FontWeight.Normal,
                                                        prefix = "Tổng: ",
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                TownBeveledActionButton(
                                                    text = "Bán 1",
                                                    tone = WuxiaBevelTone.STONE,
                                                    enabled = true,
                                                    onClick = { onSellConsumable(fert.id, 1) },
                                                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_fert_1_${fert.id}")
                                                )
                                                TownBeveledActionButton(
                                                    text = "Bán hết",
                                                    tone = WuxiaBevelTone.BRASS_GOLD,
                                                    enabled = true,
                                                    onClick = { onSellConsumable(fert.id, qty) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                                    modifier = Modifier.testTag("sell_fert_all_${fert.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (
                                ownedCrops.isEmpty() &&
                                ownedSeeds.isEmpty() &&
                                ownedSellableEquipments.isEmpty() &&
                                ownedMaterials.isEmpty() &&
                                ownedConsumables.isEmpty() &&
                                ownedFoods.isEmpty() &&
                                ownedIngredients.isEmpty() &&
                                ownedFertilizers.isEmpty()
                            ) {
                                item {
                                    JadeCard(contentPadding = PaddingValues(18.dp)) {
                                        Text(
                                            text = "Kho vật phẩm hiện chưa có đồ dư thừa để thanh lý.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = jade.inkMuted
                                        )
                                    }
                                }
                            }
                        }
                        MarketTab.SEEDS -> {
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
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RarityItemIconBox(
                                            category = WuxiaItemCategory.SEED,
                                            rarityColor = seed.rarity.color,
                                            size = 40.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = seed.name,
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontFamily = WuxiaDisplayFamily,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    RarityBadge(seed.rarity)
                                                }
                                                if (ownedQty > 0) {
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "Kho: ${GameFormulas.formatCompactInt(ownedQty.toDouble())}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = jade.accentText,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(3.dp))
                                            val seedDescColor = if (seed.isImmortalHerb) jade.coinGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "Đất cấp ${seed.requiredSoilLevel} • Lớn ${GameFormulas.formatDuration(seed.growSeconds)} • Thu ${seed.yieldMin}-${seed.yieldMax}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                    color = seedDescColor,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                InlineCurrencyWithIcons(
                                                    totalCopper = seed.cropSellCopper,
                                                    textColor = seedDescColor,
                                                    iconSize = 10.5.dp,
                                                    fontSize = 10.5f,
                                                    fontWeight = FontWeight.Normal,
                                                    spacedBy = 2.dp,
                                                    prefix = "(",
                                                    suffix = "/cái)",
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                if (seed.isImmortalHerb) {
                                                    Text(
                                                        text = "• Chỉ Đại Linh Nhãn",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                        color = seedDescColor,
                                                        modifier = Modifier.align(Alignment.CenterVertically)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(7.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        InlineCurrencyWithIcons(
                                            totalCopper = seed.seedPriceCopper,
                                            textColor = jade.coinGold,
                                            iconSize = 12.dp,
                                            fontSize = 11.5f
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TownBeveledActionButton(
                                                text = "Mua x5",
                                                tone = if (can5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                                                enabled = can5,
                                                onClick = { onBuySeed(seed.id, 5) },
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .width(68.dp)
                                                    .height(32.dp)
                                            )
                                            TownBeveledActionButton(
                                                text = "Mua x1",
                                                tone = if (can1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                                                enabled = can1,
                                                onClick = { onBuySeed(seed.id, 1) },
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .width(68.dp)
                                                    .height(32.dp)
                                                    .testTag("buy_seed_${seed.id}")
                                            )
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
                        onToggleAutoJob = onToggleAutoJob,
                        onEvolveProfession = onEvolveProfession,
                        onShowJobDetail = { job -> detailJob = job }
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
    marketTab: MarketTab,
    onSelectMarketTab: (MarketTab) -> Unit,
    onCollectBusinessIncome: () -> Unit,
    onToggleAutoJobRepeat: (Boolean) -> Unit
) {
    val jade = JadeTheme.colors
    val realmOptions: List<Pair<MajorRealm?, String>> =
        listOf(null to "Tất cả Cảnh Giới") + MajorRealm.entries.map { it to it.displayName }

    when (building) {
        TownBuilding.MARTIAL_HALL -> Unit

        TownBuilding.MANUAL_SHOP -> {
            val floorDef = GameCatalog.libraryFloorDef(selectedLibraryFloor)
            val (floorUnlocked, floorReason) = GameFormulas.canUnlockLibraryFloor(state, selectedLibraryFloor)
            val chipShape = RoundedCornerShape(5.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(GameCatalog.libraryFloors, key = { it.floor }) { floor ->
                        val isSelected = selectedLibraryFloor == floor.floor
                        val (unlocked, _) = GameFormulas.canUnlockLibraryFloor(state, floor.floor)
                        val bgColor = when {
                            isSelected && floor.isForbiddenTuTienFloor -> jade.brassGold
                            isSelected -> jade.pineNavSurface
                            else -> jade.cardElevated
                        }
                        val borderColor = when {
                            floor.isForbiddenTuTienFloor -> jade.brassGold
                            isSelected -> jade.brassGold.copy(alpha = 0.85f)
                            unlocked -> jade.borderBright.copy(alpha = 0.42f)
                            else -> jade.inkMuted.copy(alpha = 0.35f)
                        }
                        val textColor = when {
                            isSelected && floor.isForbiddenTuTienFloor -> Color(0xFF2B200E)
                            isSelected -> Color(0xFFFAF6EC)
                            floor.isForbiddenTuTienFloor -> jade.coinGold
                            unlocked -> MaterialTheme.colorScheme.onSurface
                            else -> jade.inkMuted
                        }
                        Surface(
                            color = bgColor,
                            shape = chipShape,
                            border = BorderStroke(if (isSelected) 1.1.dp else 0.8.dp, borderColor),
                            modifier = Modifier
                                .clickable { onSelectLibraryFloor(floor.floor) }
                                .testTag("library_floor_tab_${floor.floor}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (isSelected) textColor else jade.inkMuted,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                Text(
                                    text = if (floor.isForbiddenTuTienFloor) "T10 Cấm Địa" else "Tầng ${floor.floor}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = textColor
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = if (floorUnlocked) jade.cardElevated else jade.cinnabar.copy(alpha = if (jade.isDark) 0.14f else 0.08f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(
                        0.85.dp,
                        if (floorDef.isForbiddenTuTienFloor) jade.brassGold.copy(alpha = 0.70f)
                        else if (floorUnlocked) jade.brassGold.copy(alpha = 0.48f)
                        else jade.cinnabar.copy(alpha = 0.55f)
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
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (floorDef.isForbiddenTuTienFloor) jade.coinGold else jade.accentText
                            )
                            Text(
                                text = "Danh Vọng: ${GameFormulas.formatCompactInt(state.reputation.toDouble())}/${GameFormulas.formatCompactInt(floorDef.requiredReputation.toDouble())}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                color = if (state.reputation >= floorDef.requiredReputation) jade.statusSuccess else jade.cinnabar
                            )
                        }
                        Text(
                            text = if (floorUnlocked) floorDef.description else floorReason,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (floorUnlocked) MaterialTheme.colorScheme.onSurfaceVariant else jade.cinnabar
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
            val tabTrackShape = RoundedCornerShape(6.dp)
            val tabPillShape = RoundedCornerShape(5.dp)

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
                        .clip(tabTrackShape)
                        .background(jade.progressTrack)
                        .border(0.85.dp, jade.brassGold.copy(alpha = 0.45f), tabTrackShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        0 to "Trang Bị",
                        1 to "Phôi & Khoáng"
                    ).forEach { (tabIdx, label) ->
                        val selected = eqCategoryTab == tabIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(tabPillShape)
                                .background(if (selected) jade.pineNavSurface else Color.Transparent)
                                .border(
                                    if (selected) 0.9.dp else 0.dp,
                                    if (selected) jade.brassGold.copy(alpha = 0.78f) else Color.Transparent,
                                    tabPillShape
                                )
                                .clickable { onSelectEqCategoryTab(tabIdx) }
                                .padding(vertical = 8.dp)
                                .testTag("equipment_shop_tab_$tabIdx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) Color(0xFFFAF6EC) else jade.inkMuted,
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

        TownBuilding.INN -> Unit

        TownBuilding.ESTATE -> {
            val pending = floor(state.pendingBusinessCopper).toLong()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Surface(
                    color = if (pending > 0L) jade.brassGold.copy(alpha = if (jade.isDark) 0.22f else 0.16f) else jade.cardElevated,
                    shape = RectangleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .ancientDoubleFrame(
                            outerColor = if (pending > 0L) jade.brassGold else jade.borderBright.copy(alpha = 0.40f),
                            innerColor = jade.brassGold.copy(alpha = 0.22f),
                            cornerAccentColor = if (pending > 0L) jade.brassGold else jade.pineNavSurface,
                            cornerRadius = 0.dp
                        )
                        .clickable(enabled = pending > 0L) { onCollectBusinessIncome() }
                        .testTag("collect_estate_income")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Chờ Thu",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (pending > 0L) jade.coinGold else jade.inkMuted
                            )
                            Text(
                                text = if (pending > 0L) "Chạm thu ngân lượng sản nghiệp" else "Đang tích lũy thu nhập tự động",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = jade.inkMuted,
                                maxLines = 1
                            )
                        }
                        CurrencyAmountIconDisplay(
                            totalCopper = pending,
                            textColor = if (pending > 0L) jade.coinGold else jade.inkMuted,
                            showPerSecSuffix = false
                        )
                    }
                }
            }
            StickyBottomDivider()
        }

        TownBuilding.MARKET -> {
            val sellEqCount = state.ownedEquipmentIds.count { id ->
                GameCatalog.equipmentById(id)?.isDefaultEvolving == false
            }
            val sellCount = state.crops.values.sum() +
                state.seeds.values.sum() +
                sellEqCount +
                state.equipmentMaterials.values.sum() +
                state.consumables.values.sum() +
                state.foods.values.sum() +
                state.rawIngredients.values.sum()
            val tabTrackShape = RectangleShape
            val tabPillShape = RectangleShape

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tabTrackShape)
                        .background(jade.progressTrack)
                        .border(0.85.dp, jade.brassGold.copy(alpha = 0.45f), tabTrackShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf(
                        MarketTab.SEEDS to "Hạt Giống",
                        MarketTab.INGREDIENTS to "Bếp Lửa",
                        MarketTab.FERTILIZERS to "Phân Bón",
                        MarketTab.SELL to "Bán (${GameFormulas.formatCompactInt(sellCount.toDouble())})"
                    ).forEach { (tab, label) ->
                        val selected = marketTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(tabPillShape)
                                .background(if (selected) jade.pineNavSurface else Color.Transparent)
                                .border(
                                    if (selected) 0.9.dp else 0.dp,
                                    if (selected) jade.brassGold.copy(alpha = 0.78f) else Color.Transparent,
                                    tabPillShape
                                )
                                .clickable { onSelectMarketTab(tab) }
                                .padding(vertical = 8.dp)
                                .testTag("market_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) Color(0xFFFAF6EC) else jade.inkMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            StickyBottomDivider()
        }

        TownBuilding.VILLAGE_JOBS -> {
            val activeJob = state.activeJob
            val activeDef = activeJob?.let { GameCatalog.jobById(it.jobId) }
            val isWorking = activeJob != null && activeDef != null
            val prog = if (activeJob != null && activeDef != null) {
                (activeJob.elapsedSeconds / activeDef.durationSeconds).toFloat().coerceIn(0f, 1f)
            } else 0f
            val rem = if (activeJob != null && activeDef != null) {
                (activeDef.durationSeconds - activeJob.elapsedSeconds).coerceAtLeast(0.0)
            } else 0.0

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.headerSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                JadeCard(
                    highlighted = isWorking,
                    borderColor = if (isWorking) jade.brassGold.copy(alpha = 0.85f) else jade.borderBright.copy(alpha = 0.50f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag(
                        if (isWorking) "village_jobs_working_status" else "village_jobs_idle_status"
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkHistory,
                                contentDescription = null,
                                tint = if (isWorking) jade.coinGold else jade.accentText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = if (activeDef != null) "Làm việc: ${activeDef.name}" else "Rảnh",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isWorking) jade.coinGold else jade.accentText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RectangleShape)
                                .background(
                                    if (state.isAutoRepeatJob) jade.pineNavSurface else jade.progressTrack
                                )
                                .border(
                                    0.85.dp,
                                    if (state.isAutoRepeatJob) jade.brassGold.copy(alpha = 0.80f) else jade.borderSubtle,
                                    RectangleShape
                                )
                                .clickable { onToggleAutoJobRepeat(!state.isAutoRepeatJob) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("toggle_auto_repeat_job")
                        ) {
                            Text(
                                text = if (state.isAutoRepeatJob) "Tự Lặp: Bật" else "Tự Lặp: Tắt",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (state.isAutoRepeatJob) Color(0xFFFAF6EC) else jade.inkMuted,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        JobWorkingAnimation(
                            jobId = activeDef?.id,
                            isWorking = isWorking
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    GlowingProgressBar(
                        progress = prog,
                        startColor = if (isWorking) jade.coinGold else jade.glowStart,
                        endColor = if (isWorking) Color(0xFFFDE68A) else jade.glowEnd,
                        height = 14.dp,
                        showShimmer = isWorking,
                        labelRight = if (isWorking) {
                            "Còn ${GameFormulas.formatDecimal(rem, 1)}s"
                        } else {
                            "TL: ${GameFormulas.formatCompactInt(state.stamina)}/${GameFormulas.formatCompactInt(stats.maxStamina)}"
                        },
                        modifier = Modifier.testTag("active_job_progress_bar")
                    )
                }
            }
            StickyBottomDivider()
        }
    }
}

@Composable
private fun JobWorkingAnimation(
    jobId: String?,
    isWorking: Boolean,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val infinite = rememberInfiniteTransition(label = "job_anim")
    val swing by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isWorking) 650 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "job_swing"
    )
    val flow by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isWorking) 900 else 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "job_flow"
    )

    val gold = jade.coinGold
    val accent = jade.accentText
    val water = jade.glowEnd
    val muted = jade.inkMuted

    Canvas(
        modifier = modifier
            .size(width = 48.dp, height = 22.dp)
            .testTag(if (isWorking) "job_anim_${jobId}" else "job_anim_idle")
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        if (!isWorking || jobId == null) {
            val alpha = 0.35f + swing * 0.45f
            val r = 4.5f + swing * 1.5f
            val diamond = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(diamond, color = accent.copy(alpha = alpha))
            drawLine(
                color = muted.copy(alpha = 0.45f),
                start = Offset(w * 0.16f, cy),
                end = Offset(cx - r - 4f, cy),
                strokeWidth = 1.6f,
                cap = StrokeCap.Square
            )
            drawLine(
                color = muted.copy(alpha = 0.45f),
                start = Offset(cx + r + 4f, cy),
                end = Offset(w * 0.84f, cy),
                strokeWidth = 1.6f,
                cap = StrokeCap.Square
            )
            return@Canvas
        }

        when (jobId) {
            "job_luc_dao" -> {
                drawRect(
                    color = Color(0xFFB45309),
                    topLeft = Offset(w * 0.14f, h * 0.68f),
                    size = Size(w * 0.52f, h * 0.24f)
                )
                val angle = -38f + swing * 54f
                rotate(degrees = angle, pivot = Offset(w * 0.78f, h * 0.72f)) {
                    drawLine(
                        color = accent,
                        start = Offset(w * 0.78f, h * 0.72f),
                        end = Offset(w * 0.44f, h * 0.22f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Square
                    )
                    drawRect(
                        color = gold,
                        topLeft = Offset(w * 0.34f, h * 0.14f),
                        size = Size(w * 0.14f, h * 0.24f)
                    )
                }
                if (swing > 0.75f) {
                    drawRect(gold, Offset(w * 0.26f, h * 0.44f), Size(3.5f, 3.5f))
                    drawRect(gold, Offset(w * 0.50f, h * 0.38f), Size(3.5f, 3.5f))
                }
            }

            "job_than_phap" -> {
                val shift = flow * w * 0.45f
                for (i in 0..2) {
                    val y = h * (0.24f + i * 0.26f)
                    val xStart = ((w * 0.1f + i * 11f + shift) % (w * 0.75f))
                    drawLine(
                        color = water.copy(alpha = 0.85f),
                        start = Offset(xStart, y),
                        end = Offset(xStart + 12f, y),
                        strokeWidth = 2.0f,
                        cap = StrokeCap.Square
                    )
                }
                val lanternX = w * (0.55f + swing * 0.22f)
                drawRect(
                    color = gold,
                    topLeft = Offset(lanternX, h * 0.22f),
                    size = Size(7f, 11f)
                )
                drawRect(
                    color = accent,
                    topLeft = Offset(lanternX, h * 0.22f),
                    size = Size(7f, 11f),
                    style = Stroke(1.3f)
                )
            }

            "job_the_phach" -> {
                val tilt = (swing - 0.5f) * 5f
                drawLine(
                    color = gold,
                    start = Offset(w * 0.15f, h * 0.34f + tilt),
                    end = Offset(w * 0.85f, h * 0.34f - tilt),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Square
                )
                drawLine(accent, Offset(w * 0.24f, h * 0.34f + tilt), Offset(w * 0.24f, h * 0.58f + tilt), 1.5f)
                drawLine(accent, Offset(w * 0.76f, h * 0.34f - tilt), Offset(w * 0.76f, h * 0.58f - tilt), 1.5f)
                drawRect(water, Offset(w * 0.16f, h * 0.58f + tilt), Size(w * 0.16f, h * 0.28f))
                drawRect(water, Offset(w * 0.68f, h * 0.58f - tilt), Size(w * 0.16f, h * 0.28f))
            }

            "job_ngo_tinh" -> {
                drawRect(
                    color = accent.copy(alpha = 0.18f),
                    topLeft = Offset(w * 0.14f, h * 0.26f),
                    size = Size(w * 0.72f, h * 0.58f)
                )
                drawRect(
                    color = accent,
                    topLeft = Offset(w * 0.14f, h * 0.26f),
                    size = Size(w * 0.72f, h * 0.58f),
                    style = Stroke(1.4f)
                )
                val inkLen = w * (0.15f + swing * 0.42f)
                drawLine(
                    color = gold,
                    start = Offset(w * 0.24f, h * 0.55f),
                    end = Offset(w * 0.24f + inkLen, h * 0.55f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Square
                )
                val tipX = w * 0.24f + inkLen
                drawLine(
                    color = accent,
                    start = Offset(tipX, h * 0.55f),
                    end = Offset(tipX + 8f, h * 0.12f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Square
                )
            }

            else -> {
                drawRect(
                    color = accent.copy(alpha = 0.25f),
                    topLeft = Offset(w * 0.24f, h * 0.62f),
                    size = Size(w * 0.52f, h * 0.30f)
                )
                drawRect(
                    color = accent,
                    topLeft = Offset(w * 0.24f, h * 0.62f),
                    size = Size(w * 0.52f, h * 0.30f),
                    style = Stroke(1.5f)
                )
                val flameH = h * (0.28f + swing * 0.20f)
                val flame = Path().apply {
                    moveTo(cx, h * 0.62f - flameH)
                    lineTo(cx + 8f, h * 0.62f)
                    lineTo(cx - 8f, h * 0.62f)
                    close()
                }
                drawPath(flame, color = gold)
                val riseY = h * (0.52f - flow * 0.42f)
                drawRect(water.copy(alpha = 1f - flow * 0.7f), Offset(cx - 8f, riseY), Size(3.5f, 3.5f))
                drawRect(gold.copy(alpha = 1f - flow * 0.7f), Offset(cx + 5f, riseY + 2f), Size(3.5f, 3.5f))
            }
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
            .background(jade.brassGold.copy(alpha = 0.35f))
    )
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.martialHallItems(
    state: GameState,
    onJoinMartialHall: () -> Unit,
    onPracticeMartialHall: () -> Unit,
    onPayMonthlyTuition: () -> Unit,
    onShowKhaiMachDetail: (KhaiMachItemDef) -> Unit,
    onCompleteKhaiMach: () -> Unit,
    onToggleAutoExam: (Boolean) -> Unit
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
            borderColor = if (!state.hasJoinedSect) jade.cinnabar.copy(alpha = 0.75f) else jade.brassGold.copy(alpha = 0.80f),
            contentPadding = PaddingValues(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Thanh Vân Võ Quán",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.coinGold
                )
                CinnabarSealStamp(
                    text = if (state.hasJoinedSect) rankDef.title else "Nhập Môn",
                    sealColor = if (state.hasJoinedSect) jade.pineNavSurface else jade.cinnabar
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Truyền thụ Tâm Pháp: Bát Đoạn Cẩm",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                CinnabarSealStamp(text = "Nhất Phẩm", sealColor = jade.cinnabar)
            }
            if (state.hasJoinedSect && state.majorRealm == MajorRealm.PHAM_TRAN) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Buff Rèn Luyện: +${GameFormulas.formatStatValue(GameFormulas.voQuanTrainingBuff(state))} Khí Huyết/lần (theo Cấp ${state.sectRank})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.statusSuccess
                )
            }
            Spacer(Modifier.height(10.dp))

            if (!state.hasJoinedSect) {
                val entryFeeLabel = GameFormulas.formatCurrencyCompact(entryFee)
                val entrySilver = entryFee / 1_000L
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    PrereqStatusRow(
                        label = "Ngũ Đại Căn Cốt 10/10 (thấp nhất: ${GameFormulas.formatStatValue(state.baseStats.minStat())}/${GameFormulas.formatStatValue(GameCatalog.PHAM_TRAN_STAGE1_STAT_CAP)})",
                        met = statsStage1Ok
                    )
                    PrereqStatusRow(
                        label = "Học phí nhập môn: $entryFeeLabel (${GameFormulas.formatCurrencyCompact(state.totalCopper)})",
                        met = feeOk,
                        labelContent = { textColor ->
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Học phí nhập môn:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textColor,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                InlineCurrencyWithIcons(
                                    totalCopper = entryFee,
                                    textColor = textColor,
                                    iconSize = 11.dp,
                                    fontSize = 11f,
                                    fontWeight = FontWeight.Bold,
                                    spacedBy = 2.dp,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                InlineCurrencyWithIcons(
                                    totalCopper = state.totalCopper,
                                    textColor = textColor,
                                    iconSize = 10.5.dp,
                                    fontSize = 11f,
                                    fontWeight = FontWeight.Normal,
                                    spacedBy = 2.dp,
                                    prefix = "(",
                                    suffix = ")",
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                            }
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
                TownBeveledActionButton(
                    text = if (canJoin) "Nộp $entryFeeLabel Nhập Môn" else "Chưa Đủ Điều Kiện Nhập Môn",
                    tone = if (canJoin) WuxiaBevelTone.CINNABAR else WuxiaBevelTone.STONE,
                    enabled = canJoin,
                    onClick = onJoinMartialHall,
                    fontSize = 12f,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_martial_hall_button")
                        .semantics {
                            contentDescription = if (canJoin) "Nộp $entryFeeLabel Nhập Môn" else "Chưa Đủ Điều Kiện Nhập Môn"
                        },
                    customContent = if (canJoin) {
                        { fg ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Nộp $entrySilver",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = fg
                                )
                                SilverIngotIcon(size = 13.dp)
                                Text(
                                    text = "Nhập Môn",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = fg
                                )
                            }
                        }
                    } else null
                )
            } else {
                val rankProgress = GameFormulas.sectRankProgressFraction(state.sectRank, state.sectContribution)
                val labelLeft = "Cấp ${rankDef.rank}/10: ${rankDef.title}"
                val labelRight = if (nextRankDef != null) {
                    "${GameFormulas.formatCompactInt(state.sectContribution)}/${GameFormulas.formatCompactInt(nextRankDef.requiredContribution)}"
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(23.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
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
                        } else {
                            Text(
                                text = "Sẵn sàng khảo hạch thăng cấp Võ Quán (+${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} Cống Hiến)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = jade.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    val hasSilver = state.totalCopper >= GameCatalog.SECT_PRACTICE_COST_COPPER
                    val hasStamina = state.stamina >= GameCatalog.SECT_PRACTICE_STAMINA_COST
                    val canPractice = !state.isDeceased && examElapsed == null && hasSilver && hasStamina
                    val practiceFeeLabel = GameFormulas.formatCurrencyCompact(GameCatalog.SECT_PRACTICE_COST_COPPER)
                    val examBtnDesc = if (examElapsed != null) {
                        "Đang Khảo Hạch Võ Quán..."
                    } else {
                        "Khảo Hạch (${GameCatalog.SECT_EXAM_DURATION_SEC.toInt()}s • -$practiceFeeLabel • -${GameCatalog.SECT_PRACTICE_STAMINA_COST.toInt()} TL → +${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} CH)"
                    }
                    TownBeveledActionButton(
                        text = examBtnDesc,
                        tone = if (canPractice) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = canPractice,
                        onClick = onPracticeMartialHall,
                        fontSize = 11f,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("practice_martial_hall_button")
                            .semantics { contentDescription = examBtnDesc },
                        customContent = if (examElapsed == null) {
                            { fg ->
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Khảo Hạch (${GameCatalog.SECT_EXAM_DURATION_SEC.toInt()}s •",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = fg,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                    InlineCurrencyWithIcons(
                                        totalCopper = GameCatalog.SECT_PRACTICE_COST_COPPER,
                                        textColor = fg,
                                        iconSize = 11.dp,
                                        fontSize = 11f,
                                        spacedBy = 2.dp,
                                        prefix = "-",
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                    Text(
                                        text = "• -${GameCatalog.SECT_PRACTICE_STAMINA_COST.toInt()} TL → +${GameCatalog.SECT_PRACTICE_CONTRIB_GAIN.toInt()} CH)",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = fg,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                }
                            }
                        } else null
                    )
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RectangleShape)
                            .background(
                                if (state.isAutoRepeatExam) jade.pineNavSurface.copy(alpha = 0.14f) else jade.progressTrack
                            )
                            .border(
                                0.85.dp,
                                if (state.isAutoRepeatExam) jade.pineNavSurface.copy(alpha = 0.72f) else jade.borderSubtle,
                                RectangleShape
                            )
                            .clickable { onToggleAutoExam(!state.isAutoRepeatExam) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("toggle_auto_exam"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tự Động Khảo Hạch",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.isAutoRepeatExam) "Bật" else "Tắt",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (state.isAutoRepeatExam) jade.pineNavSurface else jade.inkMuted
                        )
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = jade.statusSuccess.copy(alpha = if (jade.isDark) 0.16f else 0.10f),
                        shape = RoundedCornerShape(6.dp),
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
            borderColor = if (state.hasCompletedKhaiMach) jade.statusSuccess.copy(alpha = 0.72f) else jade.brassGold.copy(alpha = 0.65f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bộ Vật Phẩm Khai Mạch",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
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
                text = "Thu thập đủ 3 bảo vật tại Đan Dược Đường & nhập môn Võ Quán để đả thông kinh mạch, chính thức mở khóa thanh Khí Huyết.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GameCatalog.khaiMachItems.forEach { item ->
                    val isOwned = item.id in state.ownedKhaiMachItemIds || state.hasCompletedKhaiMach
                    val iconCategory = when (item.id) {
                        "km_huyet_mach_thao" -> WuxiaItemCategory.SEED
                        "km_thong_khieu_dan" -> WuxiaItemCategory.PILL
                        else -> WuxiaItemCategory.ACCESSORY
                    }
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                color = if (isOwned) {
                                    jade.statusSuccess.copy(alpha = if (jade.isDark) 0.16f else 0.10f)
                                } else {
                                    jade.cardElevated
                                },
                                shape = RectangleShape
                            )
                            .border(
                                width = if (isOwned) 1.3.dp else 1.dp,
                                color = if (isOwned) jade.statusSuccess else item.rarity.color.copy(alpha = 0.72f),
                                shape = RectangleShape
                            )
                            .clickable { onShowKhaiMachDetail(item) }
                            .semantics { contentDescription = item.name }
                            .testTag("khai_mach_slot_${item.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        RarityItemIconBox(
                            category = iconCategory,
                            rarityColor = if (isOwned) jade.statusSuccess else item.rarity.color,
                            isLocked = !isOwned,
                            size = 38.dp
                        )
                        if (isOwned) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = jade.statusSuccess,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(14.dp)
                            )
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
                        label = "Bát Đoạn Cẩm đạt ${GameFormulas.formatXpValue(GameFormulas.KHAI_MACH_STARTER_XP_REQ)} EXP Thuần Thục (${GameFormulas.formatXpValue(starterXp)} / ${GameFormulas.formatXpValue(GameFormulas.KHAI_MACH_STARTER_XP_REQ)} EXP • ${starterStage.label})",
                        met = starterReady
                    )
                    PrereqStatusRow(
                        label = "Thu thập đủ 3 vật phẩm Khai Mạch ($ownedCount/$totalCount)",
                        met = state.hasFullKhaiMachSet
                    )
                }
                Spacer(Modifier.height(10.dp))
                TownBeveledActionButton(
                    text = "Đả Thông Kinh Mạch (Khai Mạch)",
                    tone = if (canActivate) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                    enabled = canActivate,
                    onClick = onCompleteKhaiMach,
                    fontSize = 12f,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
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
                borderColor = jade.brassGold.copy(alpha = 0.8f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = patronDef.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = jade.coinGold
                    )
                    InlineCurrencyWithIcons(
                        totalCopper = patronDef.monthlyGold * 1_000_000L,
                        textColor = jade.statusSuccess,
                        iconSize = 12.dp,
                        fontSize = 12f,
                        prefix = "+",
                        suffix = "/tháng"
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = patronDef.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    InlineCurrencyWithIcons(
                        totalCopper = patronDef.monthlyGold * 1_000_000L,
                        textColor = jade.accentText,
                        iconSize = 11.dp,
                        fontSize = 11f,
                        fontWeight = FontWeight.Normal,
                        prefix = "• Bổng lộc tháng: +",
                        suffix = if (monthRewardsLabel.isNotBlank()) ", $monthRewardsLabel" else null,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    InlineCurrencyWithIcons(
                        totalCopper = patronDef.yearlyGold * 1_000_000L,
                        textColor = jade.coinGold,
                        iconSize = 11.dp,
                        fontSize = 11f,
                        fontWeight = FontWeight.Normal,
                        prefix = "• Thưởng cuối năm: +",
                        suffix = if (yearRewardsLabel.isNotBlank()) ", $yearRewardsLabel" else null,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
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
            borderColor = if (hasDebt) jade.cinnabar.copy(alpha = 0.85f) else jade.borderBright.copy(alpha = 0.42f),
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.accentText
                )
                val rateColor = if (isStipendRank || state.sectRank >= GameCatalog.MAX_SECT_RANK) jade.statusSuccess else jade.coinGold
                when {
                    state.sectRank >= GameCatalog.MAX_SECT_RANK -> {
                        Text(
                            text = "Sản Nghiệp",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = rateColor
                        )
                    }
                    isStipendRank -> {
                        InlineCurrencyWithIcons(
                            totalCopper = rankDef.monthlyStipendCopper,
                            textColor = rateColor,
                            iconSize = 12.dp,
                            fontSize = 12f,
                            prefix = "+",
                            suffix = " / tháng"
                        )
                    }
                    else -> {
                        InlineCurrencyWithIcons(
                            totalCopper = rankDef.monthlyTuitionCopper,
                            textColor = rateColor,
                            iconSize = 12.dp,
                            fontSize = 12f,
                            suffix = " / tháng"
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                color = jade.softSky,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(0.75.dp, jade.borderBright.copy(alpha = 0.40f)),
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
                    color = jade.cinnabar.copy(alpha = if (jade.isDark) 0.16f else 0.10f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.9.dp, jade.cinnabar.copy(alpha = 0.75f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = jade.cinnabar,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Nợ ${state.tuitionDebtMonths}/${GameCatalog.MAX_TUITION_DEBT_MONTHS} tháng (quá 3 tháng sẽ bị trục xuất)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = jade.cinnabar
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val fee = rankDef.monthlyTuitionCopper
                val canPay = state.totalCopper >= fee
                TownBeveledActionButton(
                    text = "Đóng ${GameFormulas.formatCurrencyCompact(fee)} Trả Nợ",
                    tone = if (canPay) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                    enabled = canPay,
                    onClick = onPayMonthlyTuition,
                    fontSize = 12f,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pay_tuition_button")
                        .semantics { contentDescription = "Đóng ${GameFormulas.formatCurrencyCompact(fee)} Trả Nợ" },
                    customContent = { fg ->
                        InlineCurrencyWithIcons(
                            totalCopper = fee,
                            textColor = fg,
                            iconSize = 12.dp,
                            fontSize = 12f,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            prefix = "Đóng ",
                            suffix = " Trả Nợ"
                        )
                    }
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
                isCurrent -> jade.brassGold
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
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold
                    ),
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
                        else -> "${GameFormulas.formatCompactInt(tier.requiredContribution)} Cống Hiến"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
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
    met: Boolean,
    labelContent: (@Composable (Color) -> Unit)? = null
) {
    val jade = JadeTheme.colors
    val textColor = if (met) jade.statusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (met) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
            contentDescription = null,
            tint = if (met) jade.statusSuccess else jade.cinnabar,
            modifier = Modifier.size(14.dp)
        )
        if (labelContent != null) {
            labelContent(textColor)
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
        }
    }
}

@Composable
private fun CurrencyAmountIconDisplay(
    totalCopper: Long,
    textColor: Color,
    showPerSecSuffix: Boolean = false
) {
    InlineCurrencyWithIcons(
        totalCopper = totalCopper,
        textColor = textColor,
        iconSize = 14.dp,
        fontSize = 20f,
        spacedBy = 5.dp,
        showPerSecSuffix = showPerSecSuffix
    )
}
