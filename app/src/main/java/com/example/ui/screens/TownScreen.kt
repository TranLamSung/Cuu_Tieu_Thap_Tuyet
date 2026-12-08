package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameRepository
import com.example.model.ComputedStats
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameSnapshotInfo
import com.example.model.GameState
import com.example.model.MartialType
import com.example.model.TownBuilding
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.SaveJsonBackupDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatSaveTime
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.floor

/**
 * Tab 5 [Phường Thị]:
 * 7 distinct buildings & shops + Save/Load local storage panel.
 */
@Composable
fun TownScreen(
    state: GameState,
    stats: ComputedStats,
    activeBuilding: TownBuilding?,
    saveSnapshots: List<GameSnapshotInfo>,
    onOpenBuilding: (TownBuilding?) -> Unit,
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
    onSaveGame: () -> Unit,
    onLoadGame: () -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onResetGame: () -> Unit,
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

    val jade = JadeTheme.colors
    var showResetConfirm by remember { mutableStateOf(false) }
    var showJsonDialog by remember { mutableStateOf(false) }
    val manualSnap = saveSnapshots.find { it.slotKey == GameRepository.SLOT_MANUAL }
    val autoSnap = saveSnapshots.find { it.slotKey == GameRepository.SLOT_AUTOSAVE }
    val pendingCopper = floor(state.pendingBusinessCopper).toLong()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Atmospheric night town banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(0.dp))
                    .border(0.9.dp, jade.borderBright.copy(alpha = 0.45f), RoundedCornerShape(0.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_town_banner_1796657521665),
                    contentDescription = stringResource(R.string.cd_town_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF0B1F2A).copy(alpha = 0.88f),
                                    Color(0xFF0B1F2A).copy(alpha = 0.30f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = "Thanh Vân Phường Thị",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFBAE6FD)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Thất đại công trình • Võ quán • Thương thị • Sản nghiệp",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFEBF6FA)
                    )
                }
            }
        }

        // Quick passive business income collection strip if > 0
        if (pendingCopper > 0L) {
            item {
                JadeGlowButton(
                    text = "Thu Lợi Nhuận Sản Nghiệp (+${GameFormulas.formatCurrencyCompact(pendingCopper)})",
                    icon = Icons.Filled.Payments,
                    accentStart = jade.coinGold,
                    accentEnd = Color(0xFFFDE68A),
                    onClick = onCollectBusinessIncome,
                    minHeight = 46.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("town_quick_collect_income")
                )
            }
        }

        item {
            SectionHeader(title = "Cửa Tiệm & Công Trình", trailing = "8 khu vực")
        }

        // 8 distinct town buildings
        items(TownBuilding.entries, key = { it.name }) { building ->
            val icon = buildingIcon(building)
            val tint = buildingTint(building)
            val statusTag = when (building) {
                TownBuilding.MARTIAL_HALL -> if (!state.hasJoinedSect) "10 Bạc" else if (state.tuitionCooldownSec <= 0.0) "Lĩnh tháng!" else "Đã nhập môn"
                TownBuilding.ESTATE -> if (stats.passiveIncomePerSecCopper > 0) "+${GameFormulas.formatCurrencyCompact(stats.passiveIncomePerSecCopper)}/s" else building.badge
                TownBuilding.MARKET -> if (state.crops.isNotEmpty()) "${state.crops.values.sum()} bán" else building.badge
                TownBuilding.VILLAGE_JOBS -> if (state.activeJob != null) "Đang làm!" else building.badge
                else -> building.badge
            }
            val highlight = (building == TownBuilding.MARTIAL_HALL && (!state.hasJoinedSect || state.tuitionCooldownSec <= 0.0)) ||
                (building == TownBuilding.VILLAGE_JOBS && state.activeJob != null)

            JadeCard(
                highlighted = highlight,
                borderColor = if (highlight) jade.coinGold.copy(alpha = 0.72f) else jade.borderBright.copy(alpha = 0.36f),
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp),
                onClick = { onOpenBuilding(building) },
                modifier = Modifier.testTag(building.testTag)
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
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(0.dp))
                                .background(tint.copy(alpha = 0.16f))
                                .border(0.8.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(0.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = building.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = building.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = jade.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = tint.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(0.dp),
                            border = BorderStroke(0.7.dp, tint.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = statusTag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                color = tint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = jade.inkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Local Save / Load Panel (LocalStorage equivalent backed by Room SQLite)
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(title = "Lưu / Tải Game (Bộ Nhớ Máy)", trailing = "Tự động lưu 15s")
            JadeCard(contentPadding = PaddingValues(13.dp)) {
                Text(
                    text = if (manualSnap != null) {
                        "Bản lưu thủ công: ${manualSnap.characterName} • ${manualSnap.realmLabel} (${formatSaveTime(manualSnap.savedAtMillis)})"
                    } else {
                        "Chưa có bản lưu thủ công. Bấm Lưu Game để tạo điểm lưu riêng."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (autoSnap != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Tự động lưu gần nhất: ${formatSaveTime(autoSnap.savedAtMillis)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                        color = jade.inkMuted
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSaveGame,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_game_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lưu Game", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    OutlinedButton(
                        onClick = onLoadGame,
                        enabled = manualSnap != null,
                        border = BorderStroke(0.9.dp, if (manualSnap != null) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("load_game_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, tint = if (manualSnap != null) jade.accentText else jade.inkMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tải Game", color = if (manualSnap != null) jade.accentText else jade.inkMuted, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showJsonDialog = true },
                        border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.4f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Code, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Xuất / Nhập Mã", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
                    }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        border = BorderStroke(0.8.dp, jade.statusDanger.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_game_button")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = jade.statusDanger, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Chơi Mới", color = jade.statusDanger, fontSize = 11.5.sp)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(0.dp),
            title = { Text("Khởi Tạo Hành Trình Mới?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Tiến độ hiện tại sẽ đặt lại về Phàm Nhân với 100 Đồng (bản lưu thủ công vẫn được giữ nếu bạn đã bấm Lưu Game).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetGame()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = jade.statusDanger)
                ) {
                    Text("Chơi Mới", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Hủy", color = jade.accentText)
                }
            }
        )
    }

    if (showJsonDialog) {
        SaveJsonBackupDialog(
            initialExport = onExportJson(),
            onDismiss = { showJsonDialog = false },
            onImport = { raw ->
                if (onImportJson(raw)) showJsonDialog = false
            }
        )
    }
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
                            Spacer(Modifier.height(10.dp))
                            JadeGlowButton(
                                text = "Thu Toàn Bộ Lợi Nhuận",
                                enabled = pending > 0L,
                                accentStart = jade.coinGold,
                                accentEnd = Color(0xFFFDE68A),
                                onClick = onCollectBusinessIncome,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("collect_estate_income")
                            )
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
                                .clip(RoundedCornerShape(0.dp))
                                .background(jade.progressTrack)
                                .border(0.8.dp, jade.borderBright.copy(alpha = 0.35f), RoundedCornerShape(0.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(true to "Bán Nông Sản (${state.crops.values.sum()})", false to "Mua Hạt Giống").forEach { (isSell, label) ->
                                val selected = marketModeSell == isSell
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(0.dp))
                                        .background(if (selected) jade.glowStart.copy(alpha = 0.25f) else Color.Transparent)
                                        .border(if (selected) 0.9.dp else 0.dp, if (selected) jade.borderBright else Color.Transparent, RoundedCornerShape(0.dp))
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
                                                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                                border = BorderStroke(0.8.dp, jade.borderBright)
                                            ) {
                                                Text("Bán 1", color = jade.accentText, fontSize = 11.5.sp)
                                            }
                                            Button(
                                                onClick = { onSellCrop(seed.cropId, qty) },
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
                                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                            border = BorderStroke(0.8.dp, if (can5) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f))
                                        ) {
                                            Text("Mua x5", color = if (can5) jade.accentText else jade.inkMuted, fontSize = 11.5.sp)
                                        }
                                        Button(
                                            onClick = { onBuySeed(seed.id, 1) },
                                            enabled = can1,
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

private fun buildingIcon(building: TownBuilding): ImageVector = when (building) {
    TownBuilding.MARTIAL_HALL -> Icons.Filled.AccountBalance
    TownBuilding.MANUAL_SHOP -> Icons.Filled.AutoStories
    TownBuilding.ALCHEMY_SHOP -> Icons.Filled.Medication
    TownBuilding.EQUIPMENT_SHOP -> Icons.Filled.Hardware
    TownBuilding.INN -> Icons.Filled.Restaurant
    TownBuilding.ESTATE -> Icons.Filled.Business
    TownBuilding.MARKET -> Icons.Filled.Storefront
    TownBuilding.VILLAGE_JOBS -> Icons.Filled.WorkHistory
}

@Composable
private fun buildingTint(building: TownBuilding): Color {
    val jade = JadeTheme.colors
    return when (building) {
        TownBuilding.MARTIAL_HALL -> jade.coinGold
        TownBuilding.MANUAL_SHOP -> jade.accentText
        TownBuilding.ALCHEMY_SHOP -> Color(0xFF9333EA)
        TownBuilding.EQUIPMENT_SHOP -> Color(0xFF0284C7)
        TownBuilding.INN -> jade.staminaStart
        TownBuilding.ESTATE -> Color(0xFFD97706)
        TownBuilding.MARKET -> jade.statusSuccess
        TownBuilding.VILLAGE_JOBS -> Color(0xFF0EA5E9)
    }
}
