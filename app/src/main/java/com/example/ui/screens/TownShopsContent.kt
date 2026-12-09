package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MartialGrade
import com.example.model.MartialType
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily

fun LazyListScope.manualShopItems(
    state: GameState,
    filterType: MartialType?,
    onSelectFilter: (MartialType?) -> Unit,
    onBuyMartialArt: (String) -> Unit
) {
    item {
        val jade = JadeTheme.colors
        val chipColors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = jade.glowStart.copy(alpha = 0.24f),
            selectedLabelColor = jade.accentText,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filterType == null,
                onClick = { onSelectFilter(null) },
                shape = RectangleShape,
                label = { Text("Tất cả") },
                colors = chipColors
            )
            FilterChip(
                selected = filterType == MartialType.CONG_PHAP,
                onClick = { onSelectFilter(MartialType.CONG_PHAP) },
                shape = RectangleShape,
                label = { Text("Công Pháp") },
                colors = chipColors
            )
            FilterChip(
                selected = filterType == MartialType.VO_KY,
                onClick = { onSelectFilter(MartialType.VO_KY) },
                shape = RectangleShape,
                label = { Text("Võ Kỹ") },
                colors = chipColors
            )
        }
    }

    val list = GameCatalog.martialArts
        .filter { !it.isSectStarter }
        .filter { filterType == null || it.type == filterType }

    items(list, key = { it.id }) { def ->
        val jade = JadeTheme.colors
        val owned = state.ownedMartialArts.containsKey(def.id)
        val realmOk = state.majorRealm.order >= def.minRealm.order
        val canAfford = state.totalCopper >= def.priceCopper

        JadeCard(
            borderColor = def.grade.color.copy(alpha = if (owned) 0.7f else 0.4f),
            contentPadding = PaddingValues(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        MartialGradeBadge(def.grade)
                        Surface(color = jade.cardElevated, shape = RectangleShape) {
                            Text(
                                text = def.type.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(def.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.width(8.dp))
                if (owned) {
                    Text(
                        text = "Đã có",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = jade.statusSuccess
                    )
                } else {
                    Button(
                        onClick = { onBuyMartialArt(def.id) },
                        enabled = realmOk && canAfford,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        modifier = Modifier.testTag("buy_art_${def.id}")
                    ) {
                        Text("Mua", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(def.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(5.dp))
            Text(
                text = buildStatSummary(def.statBonus, def.baseCycleYield, def.hpRegenBonus, def.staminaRegenBonus),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                color = jade.accentText
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Giá: ${GameFormulas.formatCurrencyCompact(def.priceCopper)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                    color = if (canAfford || owned) jade.coinGold else jade.statusDanger
                )
                Text(
                    text = "Luyện tới: ${def.grade.maxRealm.displayName} • Mở: ${def.minRealm.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (realmOk) jade.inkMuted else jade.statusDanger
                )
            }
        }
    }
}

@Composable
private fun MartialGradeBadge(grade: MartialGrade) {
    val jade = JadeTheme.colors
    Surface(
        color = grade.color.copy(alpha = if (jade.isDark) 0.18f else 0.11f),
        shape = RectangleShape,
        border = BorderStroke(0.8.dp, grade.color.copy(alpha = 0.70f))
    ) {
        Text(
            text = grade.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.5.sp,
                letterSpacing = 0.3.sp
            ),
            color = grade.color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

fun LazyListScope.alchemyShopItems(
    state: GameState,
    onBuyConsumable: (String, Int) -> Unit,
    onUseConsumable: (String) -> Unit
) {
    items(GameCatalog.consumables, key = { it.id }) { pill ->
        val jade = JadeTheme.colors
        val ownedQty = state.consumables[pill.id] ?: 0
        val canBuy1 = state.totalCopper >= pill.priceCopper
        val canBuy5 = state.totalCopper >= pill.priceCopper * 5

        JadeCard(
            borderColor = pill.rarity.color.copy(alpha = 0.45f),
            contentPadding = PaddingValues(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(pill.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    RarityBadge(pill.rarity)
                }
                if (ownedQty > 0) {
                    Text(
                        text = "Có: $ownedQty",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                        color = jade.accentText
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(pill.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (pill.minRealm.order > 0) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Phù hợp: ${pill.minRealm.displayName}+",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.majorRealm.order >= pill.minRealm.order) jade.inkMuted else jade.coinGold
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = GameFormulas.formatCurrencyCompact(pill.priceCopper),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                    color = jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (ownedQty > 0) {
                        OutlinedButton(
                            onClick = { onUseConsumable(pill.id) },
                            shape = RectangleShape,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(0.9.dp, jade.statusSuccess),
                            modifier = Modifier.testTag("use_pill_${pill.id}")
                        ) {
                            Text("Dùng", color = jade.statusSuccess, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { onBuyConsumable(pill.id, 5) },
                        enabled = canBuy5,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        border = BorderStroke(0.8.dp, if (canBuy5) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f))
                    ) {
                        Text("x5", color = if (canBuy5) jade.accentText else jade.inkMuted, fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = { onBuyConsumable(pill.id, 1) },
                        enabled = canBuy1,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        modifier = Modifier.testTag("buy_pill_${pill.id}")
                    ) {
                        Text("Mua", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun LazyListScope.equipmentShopItems(
    state: GameState,
    slotFilter: EquipmentSlot?,
    onSelectSlot: (EquipmentSlot?) -> Unit,
    onBuyEquipment: (String) -> Unit
) {
    item {
        val jade = JadeTheme.colors
        val chipColors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = jade.glowStart.copy(alpha = 0.24f),
            selectedLabelColor = jade.accentText,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = slotFilter == null,
                    onClick = { onSelectSlot(null) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    label = { Text("Tất cả", fontSize = 11.sp) },
                    colors = chipColors
                )
                FilterChip(
                    selected = slotFilter == EquipmentSlot.WEAPON,
                    onClick = { onSelectSlot(EquipmentSlot.WEAPON) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    label = { Text("Vũ Khí", fontSize = 11.sp) },
                    colors = chipColors
                )
                FilterChip(
                    selected = slotFilter == EquipmentSlot.HELMET,
                    onClick = { onSelectSlot(EquipmentSlot.HELMET) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    label = { Text("Mũ", fontSize = 11.sp) },
                    colors = chipColors
                )
                FilterChip(
                    selected = slotFilter == EquipmentSlot.ARMOR,
                    onClick = { onSelectSlot(EquipmentSlot.ARMOR) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    label = { Text("Áo", fontSize = 11.sp) },
                    colors = chipColors
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = slotFilter == EquipmentSlot.PANTS,
                    onClick = { onSelectSlot(EquipmentSlot.PANTS) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    label = { Text("Quần", fontSize = 11.sp) },
                    colors = chipColors
                )
                FilterChip(
                    selected = slotFilter == EquipmentSlot.BOOTS,
                    onClick = { onSelectSlot(EquipmentSlot.BOOTS) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    label = { Text("Hài", fontSize = 11.sp) },
                    colors = chipColors
                )
                FilterChip(
                    selected = slotFilter == EquipmentSlot.ACCESSORY,
                    onClick = { onSelectSlot(EquipmentSlot.ACCESSORY) },
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    label = { Text("Ngọc Bội", fontSize = 11.sp) },
                    colors = chipColors
                )
            }
        }
    }

    val list = GameCatalog.equipments.filter { slotFilter == null || it.slot == slotFilter }
    items(list, key = { it.id }) { eq ->
        val jade = JadeTheme.colors
        val owned = eq.id in state.ownedEquipmentIds
        val realmOk = state.majorRealm.order >= eq.minRealm.order
        val canAfford = state.totalCopper >= eq.priceCopper
        val setName = eq.setId?.let { GameCatalog.equipmentSetById(it)?.name }

        JadeCard(
            borderColor = eq.rarity.color.copy(alpha = if (owned) 0.7f else 0.42f),
            contentPadding = PaddingValues(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        RarityBadge(eq.rarity)
                        Surface(color = jade.cardElevated, shape = RectangleShape) {
                            Text(
                                text = eq.slot.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (setName != null) {
                            Text(
                                text = setName,
                                style = MaterialTheme.typography.labelSmall,
                                color = jade.coinGold
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(eq.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                if (owned) {
                    Text("Đã mua", style = MaterialTheme.typography.labelMedium, color = jade.statusSuccess, fontWeight = FontWeight.Bold)
                } else {
                    Button(
                        onClick = { onBuyEquipment(eq.id) },
                        enabled = realmOk && canAfford,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        modifier = Modifier.testTag("buy_eq_${eq.id}")
                    ) {
                        Text("Mua", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(eq.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(5.dp))
            Text(
                text = buildStatSummary(
                    stats = eq.statBonus,
                    hpRegen = eq.hpRegenBonus,
                    stamRegen = eq.staminaRegenBonus,
                    maxHp = eq.maxHpBonus,
                    maxStam = eq.maxStaminaBonus
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                color = jade.accentText
            )
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Giá: ${GameFormulas.formatCurrencyCompact(eq.priceCopper)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                    color = if (canAfford || owned) jade.coinGold else jade.statusDanger
                )
                Text(
                    text = "Yêu cầu: ${eq.minRealm.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (realmOk) jade.inkMuted else jade.statusDanger
                )
            }
        }
    }
}

fun LazyListScope.villageJobItems(
    state: GameState,
    onStartJob: (String) -> Unit
) {
    state.activeJob?.let { active ->
        val def = GameCatalog.jobById(active.jobId)
        if (def != null) {
            item {
                val jade = JadeTheme.colors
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
                            Icon(
                                imageVector = Icons.Filled.WorkHistory,
                                contentDescription = null,
                                tint = jade.coinGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Đang làm: ${def.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = jade.coinGold
                            )
                        }
                        Text(
                            text = "+${GameFormulas.formatCurrencyCompact(def.rewardCopper)}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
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
            trailing = "Kiếm tiền & rèn cốt"
        )
    }

    items(GameCatalog.villageJobs, key = { it.id }) { job ->
        val jade = JadeTheme.colors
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
                    val bonusParts = buildList {
                        job.rewardConsumableId?.let { id ->
                            GameCatalog.consumableById(id)?.let { c ->
                                if (job.rewardConsumableQty > 0) add("+${job.rewardConsumableQty} ${c.name}")
                            }
                        }
                        job.rewardSeedId?.let { id ->
                            GameCatalog.seedById(id)?.let { s ->
                                if (job.rewardSeedQty > 0) add("+${job.rewardSeedQty} ${s.name}")
                            }
                        }
                    }
                    Text(
                        text = "Thù lao: ${GameFormulas.formatCurrencyCompact(job.rewardCopper)} • ${job.durationSeconds.toInt()}s • -${job.staminaCost.toInt()} TL • Rèn ${job.statFocus}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                        color = jade.coinGold
                    )
                    if (bonusParts.isNotEmpty()) {
                        Text(
                            text = "Thưởng vật phẩm: ${bonusParts.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = jade.statusSuccess
                        )
                    }
                    Text(
                        text = if (lockedRealm) "Yêu cầu: ${job.minRealm.displayName}" else "Cấp nhiệm vụ: ${job.minRealm.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (lockedRealm) jade.statusDanger else jade.inkMuted
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onStartJob(job.id) },
                    enabled = !lockedRealm && !isBusy && enoughStam,
                    shape = RectangleShape,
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
