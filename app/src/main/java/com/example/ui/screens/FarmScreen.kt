package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkHistory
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FarmPlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily

private enum class FarmSubTab(val label: String, val tag: String) {
    PLOTS("Mẫu Ruộng", "farm_tab_plots"),
    WAREHOUSE("Kho Điền Viên", "farm_tab_warehouse"),
    JOBS("Làm Thuê Thôn", "farm_tab_jobs")
}

/**
 * Tab 4 [Điền Viên]:
 * - Mẫu ruộng (soil levels 1..5 upgradeable, tiered seeds, real-time growth bar & harvest)
 * - Kho Điền Viên (seeds, crops, medicinal herbs)
 * - Bảng thông báo làm thuê tại thôn (earn copper while waiting for crops)
 */
@Composable
fun FarmScreen(
    state: GameState,
    onUnlockPlot: (Int) -> Unit,
    onUpgradeSoil: (Int) -> Unit,
    onPlantSeed: (Int, String) -> Unit,
    onHarvestPlot: (Int) -> Unit,
    onHarvestAll: () -> Unit,
    onConsumeHerb: (String) -> Unit,
    onStartJob: (String) -> Unit,
    onGoToMarket: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var subTab by remember { mutableStateOf(FarmSubTab.PLOTS) }
    var plantingPlotIndex by remember { mutableStateOf<Int?>(null) }

    val readyCount = state.plots.count { plot ->
        val seed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
        seed != null && plot.elapsedSeconds >= seed.growSeconds
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Atmospheric rural banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(0.9.dp, jade.borderBright.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_farm_banner_1796657520492),
                    contentDescription = stringResource(R.string.cd_farm_banner),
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
                                    Color(0xFF0B1F2A).copy(alpha = 0.36f)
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
                        text = "Linh Điền Thanh Khê",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFBAE6FD)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Canh tác linh thảo • Tích góp tiền đồng • Rèn gân cốt",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFEBF6FA)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val unlocked = state.plots.count { it.unlocked }
                        Text(
                            text = "Ruộng: $unlocked/6",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = Color(0xFF6EE7B7)
                        )
                        Text(
                            text = "• Hạt: ${state.seeds.values.sum()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = Color(0xFF7DD3FC)
                        )
                        Text(
                            text = "• Nông sản: ${state.crops.values.sum()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = Color(0xFFFDE047)
                        )
                    }
                }
            }
        }

        // Segmented sub-tab selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(jade.progressTrack)
                    .border(0.8.dp, jade.borderBright.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FarmSubTab.entries.forEach { tab ->
                    val selected = tab == subTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) jade.glowStart.copy(alpha = 0.25f) else Color.Transparent
                            )
                            .border(
                                width = if (selected) 0.9.dp else 0.dp,
                                color = if (selected) jade.glowEnd else Color.Transparent,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { subTab = tab }
                            .padding(vertical = 9.dp)
                            .testTag(tab.tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tab == FarmSubTab.PLOTS && readyCount > 0) "${tab.label} ($readyCount)" else tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = if (selected) jade.glowEnd else jade.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (subTab) {
            FarmSubTab.PLOTS -> {
                if (readyCount > 0) {
                    item {
                        JadeGlowButton(
                            text = "Thu Hoạch Tất Cả ($readyCount mẫu chín)",
                            icon = Icons.Filled.CheckCircle,
                            accentStart = jade.staminaStart,
                            accentEnd = jade.staminaEnd,
                            onClick = onHarvestAll,
                            minHeight = 46.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("harvest_all_button")
                        )
                    }
                }
                items(state.plots, key = { it.index }) { plot ->
                    FarmPlotCard(
                        plot = plot,
                        totalCopper = state.totalCopper,
                        onUnlock = { onUnlockPlot(plot.index) },
                        onUpgradeSoil = { onUpgradeSoil(plot.index) },
                        onPlantClick = { plantingPlotIndex = plot.index },
                        onHarvest = { onHarvestPlot(plot.index) }
                    )
                }
                item {
                    OutlinedButton(
                        onClick = onGoToMarket,
                        border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("farm_go_market_button")
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = jade.accentText, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Đến Thương Thị (Mua hạt / Bán nông sản)", color = jade.accentText)
                    }
                }
            }

            FarmSubTab.WAREHOUSE -> {
                item {
                    SectionHeader(
                        title = "Hạt Giống Trong Kho",
                        trailing = "${state.seeds.values.sum()} hạt"
                    )
                }
                val ownedSeeds = state.seeds.entries.mapNotNull { (id, qty) ->
                    if (qty <= 0) null else GameCatalog.seedById(id)?.let { it to qty }
                }
                if (ownedSeeds.isEmpty()) {
                    item {
                        JadeCard(contentPadding = PaddingValues(14.dp), onClick = onGoToMarket) {
                            Text(
                                text = "Chưa còn hạt giống nào. Chạm để sang Thương Thị mua thêm.",
                                style = MaterialTheme.typography.bodySmall,
                                color = jade.inkMuted
                            )
                        }
                    }
                } else {
                    items(ownedSeeds, key = { it.first.id }) { (seed, qty) ->
                        JadeCard(contentPadding = PaddingValues(11.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(seed.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        RarityBadge(seed.rarity)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Cần Đất cấp ${seed.requiredSoilLevel} • Lớn trong ${GameFormulas.formatDuration(seed.growSeconds)} • Bán ${GameFormulas.formatCurrencyCompact(seed.cropSellCopper)}/cái",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = jade.inkMuted
                                    )
                                }
                                Text(
                                    text = "x$qty",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                                    color = jade.accentText
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    SectionHeader(
                        title = "Nông Sản & Dược Liệu",
                        trailing = "${state.crops.values.sum()} món"
                    )
                }
                val ownedCrops = state.crops.entries.mapNotNull { (cropId, qty) ->
                    if (qty <= 0) null else GameCatalog.seedByCropId(cropId)?.let { it to qty }
                }
                if (ownedCrops.isEmpty()) {
                    item {
                        JadeCard(contentPadding = PaddingValues(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Inventory2, contentDescription = null, tint = jade.inkMuted, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Kho nông sản đang trống. Gieo hạt và thu hoạch từ Mẫu Ruộng!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = jade.inkMuted
                                )
                            }
                        }
                    }
                } else {
                    items(ownedCrops, key = { it.first.cropId }) { (seed, qty) ->
                        JadeCard(contentPadding = PaddingValues(11.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("${seed.cropName} (x$qty)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        RarityBadge(seed.rarity)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    val herbNote = if (seed.isHerb) " • Dùng: +${seed.qiBloodEatGain.toInt()} Khí Huyết" else ""
                                    Text(
                                        text = "Giá chợ: ${GameFormulas.formatCurrencyCompact(seed.cropSellCopper)}/cái$herbNote",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = jade.coinGold
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (seed.isHerb) {
                                        OutlinedButton(
                                            onClick = { onConsumeHerb(seed.cropId) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            border = BorderStroke(0.8.dp, jade.statusSuccess)
                                        ) {
                                            Text("Dùng", color = jade.statusSuccess, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Button(
                                        onClick = onGoToMarket,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = jade.glowStart,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Text("Ra Chợ", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FarmSubTab.JOBS -> {
                // Active job progress banner
                state.activeJob?.let { active ->
                    val def = GameCatalog.jobById(active.jobId)
                    if (def != null) {
                        item {
                            val prog = (active.elapsedSeconds / def.durationSeconds).toFloat().coerceIn(0f, 1f)
                            val rem = (def.durationSeconds - active.elapsedSeconds).coerceAtLeast(0.0)
                            JadeCard(
                                highlighted = true,
                                borderColor = jade.coinGold.copy(alpha = 0.8f),
                                contentPadding = PaddingValues(13.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.WorkHistory, contentDescription = null, tint = jade.coinGold, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Đang làm: ${def.name}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = jade.coinGold
                                        )
                                    }
                                    Text(
                                        text = "+${GameFormulas.formatCurrencyCompact(def.rewardCopper)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                                        color = jade.statusSuccess
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                GlowingProgressBar(
                                    progress = prog,
                                    startColor = jade.coinGold,
                                    endColor = Color(0xFFFDE68A),
                                    height = 16.dp,
                                    showShimmer = true,
                                    labelLeft = "Tự nhận thưởng khi xong",
                                    labelRight = "Còn ${GameFormulas.formatDecimal(rem, 1)}s",
                                    modifier = Modifier.testTag("active_job_progress_bar")
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Bảng Thông Báo Làm Thuê",
                        trailing = "Kiếm tiền đồng"
                    )
                }

                items(GameCatalog.villageJobs, key = { it.id }) { job ->
                    val lockedRealm = state.majorRealm.order < job.minRealm.order
                    val isBusy = state.activeJob != null
                    val enoughStam = state.stamina >= job.staminaCost
                    JadeCard(
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier.testTag("job_card_${job.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = job.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (lockedRealm) jade.inkMuted else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = job.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = jade.inkMuted
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Thù lao: ${GameFormulas.formatCurrencyCompact(job.rewardCopper)} • ${job.durationSeconds.toInt()}s • -${job.staminaCost.toInt()} TL • Rèn ${job.statFocus}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = jade.coinGold
                                )
                                if (lockedRealm) {
                                    Text(
                                        text = "Yêu cầu: ${job.minRealm.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = jade.statusDanger
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onStartJob(job.id) },
                                enabled = !lockedRealm && !isBusy && enoughStam,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = jade.glowStart,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = jade.cardElevated,
                                    disabledContentColor = jade.inkMuted
                                ),
                                modifier = Modifier.testTag("start_job_${job.id}")
                            ) {
                                Text(
                                    text = when {
                                        lockedRealm -> "Khóa"
                                        state.activeJob?.jobId == job.id -> "Đang làm"
                                        else -> "Nhận"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }

    // Seed Picker Dialog for empty plot
    plantingPlotIndex?.let { idx ->
        val plot = state.plots.getOrNull(idx)
        if (plot != null) {
            val availableSeeds = GameCatalog.seeds.mapNotNull { seed ->
                val qty = state.seeds[seed.id] ?: 0
                if (qty > 0) seed to qty else null
            }
            AlertDialog(
                onDismissRequest = { plantingPlotIndex = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                title = {
                    Text(
                        text = "Gieo Hạt — Mẫu ${idx + 1} (Đất cấp ${plot.soilLevel})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                text = {
                    if (availableSeeds.isEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Kho không còn hạt giống. Hãy ghé Thương Thị để mua hạt giống mới.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    plantingPlotIndex = null
                                    onGoToMarket()
                                },
                                border = BorderStroke(0.9.dp, jade.borderBright)
                            ) {
                                Text("Đến Thương Thị", color = jade.accentText)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            availableSeeds.forEach { (seed, qty) ->
                                val canPlant = plot.soilLevel >= seed.requiredSoilLevel
                                Surface(
                                    color = jade.progressTrack,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (canPlant) seed.rarity.color.copy(alpha = 0.65f) else jade.inkMuted.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = canPlant) {
                                            onPlantSeed(idx, seed.id)
                                            plantingPlotIndex = null
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${seed.name} (x$qty)",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (canPlant) seed.rarity.color else jade.inkMuted
                                            )
                                            Text(
                                                text = if (canPlant) {
                                                    "Đất cấp ${seed.requiredSoilLevel} • ${GameFormulas.formatDuration(seed.growSeconds)} • Thu ${seed.yieldMin}-${seed.yieldMax}"
                                                } else {
                                                    "Cần nâng đất lên cấp ${seed.requiredSoilLevel}!"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                color = if (canPlant) MaterialTheme.colorScheme.onSurfaceVariant else jade.statusDanger
                                            )
                                        }
                                        if (canPlant) {
                                            Text("Gieo", style = MaterialTheme.typography.labelMedium, color = jade.accentText, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { plantingPlotIndex = null }) {
                        Text("Đóng", color = jade.accentText)
                    }
                }
            )
        }
    }
}

@Composable
private fun FarmPlotCard(
    plot: FarmPlot,
    totalCopper: Long,
    onUnlock: () -> Unit,
    onUpgradeSoil: () -> Unit,
    onPlantClick: () -> Unit,
    onHarvest: () -> Unit
) {
    val jade = JadeTheme.colors
    if (!plot.unlocked) {
        val cost = GameCatalog.plotUnlockCosts.getOrNull(plot.index) ?: 0L
        val canAfford = totalCopper >= cost
        JadeCard(
            borderColor = jade.inkMuted.copy(alpha = 0.3f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = jade.inkMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Mẫu Ruộng ${plot.index + 1} (Chưa khai hoang)", style = MaterialTheme.typography.titleSmall, color = jade.inkMuted)
                        Text(
                            text = "Chi phí: ${GameFormulas.formatCurrencyCompact(cost)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = jade.coinGold
                        )
                    }
                }
                OutlinedButton(
                    onClick = onUnlock,
                    enabled = canAfford,
                    border = BorderStroke(0.9.dp, if (canAfford) jade.borderBright else jade.inkMuted.copy(alpha = 0.35f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Khai hoang", fontSize = 12.sp, color = if (canAfford) jade.accentText else jade.inkMuted)
                }
            }
        }
        return
    }

    val plantedSeed = plot.plantedSeedId?.let { GameCatalog.seedById(it) }
    val isReady = plantedSeed != null && plot.elapsedSeconds >= plantedSeed.growSeconds
    val upgradeCost = GameCatalog.soilUpgradeCost(plot.soilLevel)
    val canUpgrade = plot.soilLevel < GameCatalog.MAX_SOIL_LEVEL && totalCopper >= upgradeCost

    JadeCard(
        highlighted = isReady,
        borderColor = if (isReady) jade.statusSuccess else jade.borderBright.copy(alpha = 0.42f),
        contentPadding = PaddingValues(13.dp),
        modifier = Modifier.testTag("farm_plot_${plot.index}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Eco,
                    contentDescription = null,
                    tint = if (isReady) jade.statusSuccess else jade.accentText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Mẫu ${plot.index + 1}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = jade.glowStart.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.7.dp, jade.borderBright.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "Đất cấp ${plot.soilLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                        color = jade.accentText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (plot.soilLevel < GameCatalog.MAX_SOIL_LEVEL) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (canUpgrade) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack)
                        .border(0.7.dp, if (canUpgrade) jade.coinGold else jade.inkMuted.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .clickable(enabled = canUpgrade, onClick = onUpgradeSoil)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = "Nâng cấp đất",
                        tint = if (canUpgrade) jade.coinGold else jade.inkMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "Nâng (${GameFormulas.formatCurrencyCompact(upgradeCost)})",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 9.5.sp),
                        color = if (canUpgrade) jade.coinGold else jade.inkMuted
                    )
                }
            } else {
                Text(
                    text = "Cấp Tối Đa",
                    style = MaterialTheme.typography.labelSmall,
                    color = jade.coinGold
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (plantedSeed == null) {
            OutlinedButton(
                onClick = onPlantClick,
                border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plant_plot_${plot.index}")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = jade.accentText, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Đất trống — Chọn hạt giống để gieo", color = jade.accentText, fontSize = 12.5.sp)
            }
        } else {
            val prog = (plot.elapsedSeconds / plantedSeed.growSeconds).toFloat().coerceIn(0f, 1f)
            val rem = (plantedSeed.growSeconds - plot.elapsedSeconds).coerceAtLeast(0.0)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plantedSeed.cropName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = plantedSeed.rarity.color
                )
                if (plot.soilLevel > plantedSeed.requiredSoilLevel) {
                    Text(
                        text = "Đất tốt: nhanh +${(plot.soilLevel - plantedSeed.requiredSoilLevel) * 15}% • +1 sản lượng",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = jade.statusSuccess
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            GlowingProgressBar(
                progress = prog,
                startColor = if (isReady) jade.staminaStart else jade.glowStart,
                endColor = if (isReady) jade.staminaEnd else jade.glowEnd,
                height = 16.dp,
                showShimmer = isReady,
                labelLeft = if (isReady) "Đã chín! Sẵn sàng thu hoạch" else "Đang sinh trưởng...",
                labelRight = if (isReady) "100%" else GameFormulas.formatDuration(rem)
            )
            if (isReady) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onHarvest,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = jade.statusSuccess,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("harvest_plot_${plot.index}")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Thu Hoạch ${plantedSeed.cropName}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
