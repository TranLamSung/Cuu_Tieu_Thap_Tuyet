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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.MartialGrade
import com.example.model.MartialType
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily

enum class ManualShopFilter(val label: String) {
    ALL("Tất cả Bí Tịch"),
    CONG_PHAP("Chỉ Công Pháp"),
    VO_KY("Chỉ Võ Kỹ"),
    PHAM("Phàm Phẩm"),
    HOANG("Hoàng Phẩm"),
    HUYEN("Huyền Phẩm"),
    DIA("Địa Phẩm"),
    THIEN("Thiên Phẩm")
}

enum class MarketSeedFilter(val label: String) {
    ALL("Tất cả Cấp Đất"),
    SOIL_1_3("Đất Cấp 1–3 (Phàm)"),
    SOIL_4_5("Đất Cấp 4–5 (Linh)"),
    SOIL_6_7("Đất Cấp 6–7 (Huyền)"),
    SOIL_8("Đất Cấp 8 (Địa)"),
    SOIL_9_10("Đất Cấp 9–10 (Thiên)")
}

enum class EstateRealmFilter(val label: String, val realm: MajorRealm? = null, val ownedOnly: Boolean = false) {
    ALL("Tất cả Sản Nghiệp"),
    OWNED("Đã Sở Hữu", ownedOnly = true),
    PHAM_NHAN("Phàm Nhân", realm = MajorRealm.PHAM_NHAN),
    MINH_KINH("Minh Kình", realm = MajorRealm.MINH_KINH),
    AM_KINH("Ám Kình", realm = MajorRealm.AM_KINH),
    TONG_SU("Tông Sư", realm = MajorRealm.TONG_SU),
    DAI_TONG_SU("Đại Tông Sư", realm = MajorRealm.DAI_TONG_SU),
    HAU_THIEN("Hậu Thiên", realm = MajorRealm.HAU_THIEN),
    TIEN_THIEN("Tiên Thiên", realm = MajorRealm.TIEN_THIEN)
}

@Composable
fun <T> AncientDropdownSelector(
    prefix: String,
    selectedLabel: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            color = jade.cardElevated,
            shape = RectangleShape,
            border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { expanded = true }
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (prefix.isNotBlank()) "$prefix: $selectedLabel" else selectedLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = jade.accentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = jade.accentText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RectangleShape,
            containerColor = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, jade.borderBright.copy(alpha = 0.7f))
        ) {
            options.forEach { (value, label) ->
                val isSelected = label == selectedLabel
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) jade.accentText else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    },
                    modifier = Modifier.background(
                        if (isSelected) jade.glowStart.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.surface
                    )
                )
            }
        }
    }
}

fun LazyListScope.manualShopItems(
    state: GameState,
    filter: ManualShopFilter,
    onBuyMartialArt: (String) -> Unit
) {
    val list = GameCatalog.martialArts
        .filter { !it.isSectStarter }
        .filter { def ->
            when (filter) {
                ManualShopFilter.ALL -> true
                ManualShopFilter.CONG_PHAP -> def.type == MartialType.CONG_PHAP
                ManualShopFilter.VO_KY -> def.type == MartialType.VO_KY
                ManualShopFilter.PHAM -> def.grade == MartialGrade.PHAM_HA ||
                    def.grade == MartialGrade.PHAM_TRUNG ||
                    def.grade == MartialGrade.PHAM_THUONG
                ManualShopFilter.HOANG -> def.grade == MartialGrade.HOANG
                ManualShopFilter.HUYEN -> def.grade == MartialGrade.HUYEN
                ManualShopFilter.DIA -> def.grade == MartialGrade.DIA
                ManualShopFilter.THIEN -> def.grade == MartialGrade.THIEN
            }
        }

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
                    text = "Luyện tối đa: ${def.grade.maxRealm.displayName} • Mở: ${def.minRealm.displayName}",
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
    realmFilter: MajorRealm?,
    onBuyConsumable: (String, Int) -> Unit,
    onUseConsumable: (String) -> Unit
) {
    val list = GameCatalog.consumables.filter { realmFilter == null || it.minRealm == realmFilter }
    items(list, key = { it.id }) { pill ->
        val jade = JadeTheme.colors
        val ownedQty = state.consumables[pill.id] ?: 0
        val canBuy1 = state.totalCopper >= pill.priceCopper
        val canBuy5 = state.totalCopper >= pill.priceCopper * 5

        val effectSummary = buildList {
            if (pill.hpRestore > 0.0) add("+${pill.hpRestore.toInt()} Sinh Lực")
            if (pill.staminaRestore > 0.0) add("+${pill.staminaRestore.toInt()} Thể Lực")
            if (pill.isPreciousMeat && pill.resourceGain > 0.0) {
                add("+${pill.resourceGain.toInt()} Tinh Khí")
            } else if (pill.targetResource != null && pill.resourceGain > 0.0) {
                add("+${pill.resourceGain.toInt()} ${pill.targetResource.displayName}")
            }
            if (pill.statTemperAll > 0) add("+${pill.statTemperAll} Ngũ Đại Căn Cốt")
            if (pill.masteryXpBoost > 0.0) add("+${pill.masteryXpBoost.toInt()} Thuần Thục")
        }.joinToString(" • ")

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
            if (effectSummary.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = effectSummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                    color = jade.accentText
                )
            }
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
    realmFilter: MajorRealm?,
    onBuyEquipment: (String) -> Unit
) {
    val list = GameCatalog.equipments
        .filter { slotFilter == null || it.slot == slotFilter }
        .filter { realmFilter == null || it.minRealm == realmFilter }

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
                                color = jade.coinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
    item {
        SectionHeader(
            title = "Bảng Sai Dịch",
            trailing = "${GameCatalog.villageJobs.size} công việc"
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
                        text = "${GameFormulas.formatCurrencyCompact(job.rewardCopper)} • ${job.durationSeconds.toInt()}s • -${job.staminaCost.toInt()} TL • Rèn ${job.statFocus}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                        color = jade.coinGold
                    )
                    if (bonusParts.isNotEmpty()) {
                        Text(
                            text = "Thưởng: ${bonusParts.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = jade.statusSuccess
                        )
                    }
                    Text(
                        text = "Yêu cầu: ${job.minRealm.displayName}",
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
