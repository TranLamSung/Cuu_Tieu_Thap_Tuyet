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
import com.example.model.EquipmentSetStyle
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.MartialGrade
import com.example.model.MartialType
import com.example.model.ProfessionProgress
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

import com.example.model.SubRealm

enum class ManualShopFilter(val label: String) {
    ALL("Tất cả Bí Tịch"),
    CONG_PHAP("Công Pháp"),
    VO_KY("Võ Kỹ"),
    BI_THUAT("Bí Thuật"),
    SO_PHAM("Nhất–Tam Phẩm"),
    TRUNG_PHAM("Tứ–Lục Phẩm"),
    CAO_PHAM("Thất–Bát Phẩm"),
    DINH_PHONG("Cửu Phẩm–Thập Tuyệt")
}

enum class MarketTab(val label: String) {
    SEEDS("Hạt Giống"),
    INGREDIENTS("Nguyên Liệu"),
    FERTILIZERS("Phân Bón"),
    SELL("Bán")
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
    PHAM_TRAN("Phàm Trần", realm = MajorRealm.PHAM_TRAN),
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
    selectedFloor: Int,
    filter: ManualShopFilter,
    onBuyMartialArt: (String) -> Unit
) {
    val (floorUnlocked, floorReason) = GameFormulas.canUnlockLibraryFloor(state, selectedFloor)
    val list = GameCatalog.manualsOnLibraryFloor(selectedFloor)
        .filter { def ->
            when (filter) {
                ManualShopFilter.ALL -> true
                ManualShopFilter.CONG_PHAP -> def.type == MartialType.CONG_PHAP
                ManualShopFilter.VO_KY -> def.type == MartialType.VO_KY
                ManualShopFilter.BI_THUAT -> def.type == MartialType.BI_THUAT
                ManualShopFilter.SO_PHAM -> def.grade.tier in 1..3
                ManualShopFilter.TRUNG_PHAM -> def.grade.tier in 4..6
                ManualShopFilter.CAO_PHAM -> def.grade.tier in 7..8
                ManualShopFilter.DINH_PHONG -> def.grade.tier in 9..10
            }
        }

    if (list.isEmpty()) {
        item(key = "manual_empty_floor_$selectedFloor") {
            val jade = JadeTheme.colors
            JadeCard(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = if (!floorUnlocked) floorReason else "Không có bí tịch khớp bộ lọc ở Tầng $selectedFloor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = jade.inkMuted
                )
            }
        }
        return
    }

    items(list, key = { it.id }) { def ->
        val jade = JadeTheme.colors
        val owned = state.ownedMartialArts.containsKey(def.id)
        val reqSub = def.requiredSubRealm
        val realmOk = state.majorRealm.order > def.minRealm.order ||
            (state.majorRealm.order == def.minRealm.order && (reqSub == null || state.subRealm.order >= reqSub.order))
        val canPurchase = floorUnlocked && realmOk
        val canAfford = state.totalCopper >= def.priceCopper

        JadeCard(
            borderColor = if (def.isTuTienManual) {
                jade.coinGold.copy(alpha = 0.72f)
            } else {
                def.grade.color.copy(alpha = if (owned) 0.7f else 0.4f)
            },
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
                        if (def.isTuTienManual) {
                            Surface(
                                color = jade.coinGold.copy(alpha = if (jade.isDark) 0.2f else 0.12f),
                                shape = RectangleShape,
                                border = BorderStroke(0.7.dp, jade.coinGold.copy(alpha = 0.75f))
                            ) {
                                Text(
                                    text = "Tu Tiên Nhập Đạo",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                    color = jade.coinGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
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
                        enabled = canPurchase && canAfford,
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
                        Text(if (canPurchase) "Mua" else "Khóa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = buildStatSummary(def.statBonus, def.baseCycleYield, def.hpRegenBonus, def.staminaRegenBonus),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                color = jade.accentText
            )
            if (def.description.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = def.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
                val reqLabel = buildString {
                    append("Mở: ")
                    append(def.minRealm.displayName)
                    if (reqSub != null) append(" ${reqSub.displayName}")
                }
                Text(
                    text = "Luyện tối đa: ${def.grade.maxRealm.displayName} • $reqLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (canPurchase) jade.inkMuted else jade.statusDanger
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
    onBuyConsumable: (String, Int) -> Unit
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
            if (pill.statTemperAll > 0.0) add("+${GameFormulas.formatStatValue(pill.statTemperAll)} Ngũ Đại Căn Cốt")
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
    styleFilter: EquipmentSetStyle? = null,
    onBuyEquipment: (String) -> Unit
) {
    val list = GameCatalog.shopEquipments
        .filter { slotFilter == null || it.slot == slotFilter }
        .filter { realmFilter == null || it.minRealm == realmFilter }
        .filter { styleFilter == null || it.style == styleFilter }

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
                        Surface(color = jade.progressTrack, shape = RectangleShape) {
                            Text(
                                text = eq.style.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = jade.accentText,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (setName != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = setName,
                            style = MaterialTheme.typography.labelSmall,
                            color = jade.coinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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

fun LazyListScope.equipmentMaterialShopItems(
    state: GameState,
    onBuyEquipmentMaterial: (String, Int) -> Unit
) {
    item(key = "hdr_eq_materials") {
        SectionHeader(
            title = "Phôi & Khoáng Thạch Luyện Khí",
            trailing = "${GameCatalog.equipmentMaterials.size} loại"
        )
    }

    items(GameCatalog.equipmentMaterials, key = { "eqmat_${it.id}" }) { mat ->
        val jade = JadeTheme.colors
        val owned = state.equipmentMaterials[mat.id] ?: 0
        val realmOk = state.majorRealm.order >= mat.minRealm.order
        val can1 = realmOk && state.totalCopper >= mat.priceCopper
        val can5 = realmOk && state.totalCopper >= mat.priceCopper * 5

        JadeCard(
            borderColor = mat.rarity.color.copy(alpha = 0.48f),
            contentPadding = PaddingValues(13.dp)
        ) {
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
                        text = mat.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = mat.rarity.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    RarityBadge(mat.rarity)
                    Surface(color = jade.cardElevated, shape = RectangleShape) {
                        Text(
                            text = if (mat.isBlank) "Phôi" else "Khoáng Thạch",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                if (owned > 0) {
                    Text(
                        text = "Kho: $owned",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = jade.accentText
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Phẩm ${mat.minTier}–${mat.maxTier} • ${mat.description}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = GameFormulas.formatCurrencyCompact(mat.priceCopper) +
                        if (!realmOk) " • Cần ${mat.minRealm.displayName}" else "",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (!realmOk) jade.statusDanger else jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onBuyEquipmentMaterial(mat.id, 5) },
                        enabled = can5,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        border = BorderStroke(0.8.dp, if (can5) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f))
                    ) {
                        Text("x5", color = if (can5) jade.accentText else jade.inkMuted, fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = { onBuyEquipmentMaterial(mat.id, 1) },
                        enabled = can1,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        modifier = Modifier.testTag("buy_material_${mat.id}")
                    ) {
                        Text(if (realmOk) "Mua" else "Khóa", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun LazyListScope.villageJobItems(
    state: GameState,
    onStartJob: (String) -> Unit,
    onEvolveProfession: (String) -> Unit
) {
    item {
        SectionHeader(
            title = "Ngũ Đại Nghề Tại Thôn",
            trailing = "${GameCatalog.villageJobs.size} nghề • Tiền + Căn Cốt + EXP"
        )
    }

    items(GameCatalog.villageJobs, key = { it.id }) { job ->
        val jade = JadeTheme.colors
        val prog = state.professions[job.id] ?: ProfessionProgress()
        val reqXp = GameFormulas.professionRequiredXp(prog.tier, prog.level)
        val xpGain = GameFormulas.professionXpGain(prog.tier).roundToInt().coerceAtLeast(1)
        val wage = GameFormulas.professionRewardCopper(job, prog.tier, prog.level)
        val statGain = GameFormulas.professionStatGain(prog.tier, prog.level)
        val canEvolve = GameFormulas.canEvolveProfession(prog, state.majorRealm)
        val isTierMaxedWaitingRealm = prog.level >= GameCatalog.PROFESSION_MAX_LEVEL &&
            prog.tier < GameCatalog.PROFESSION_MAX_TIER &&
            state.majorRealm.order < prog.tier
        val tierRealmName = MajorRealm.entries.getOrNull(prog.tier - 1)?.displayName ?: MajorRealm.PHAM_TRAN.displayName
        val nextTierRealmName = MajorRealm.entries.getOrNull(prog.tier)?.displayName
        val isBusy = state.activeJob != null
        val enoughStam = state.stamina >= job.staminaCost
        val xpProgress = (prog.xp / reqXp).toFloat().coerceIn(0f, 1f)

        JadeCard(
            highlighted = canEvolve || state.activeJob?.jobId == job.id,
            borderColor = if (canEvolve) jade.coinGold.copy(alpha = 0.85f) else null,
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier.testTag("job_card_${job.id}")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = job.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = jade.cardElevated,
                            shape = RectangleShape,
                            border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Bậc ${prog.tier}/${GameCatalog.PROFESSION_MAX_TIER} • C${prog.level}/${GameCatalog.PROFESSION_MAX_LEVEL}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = if (canEvolve) jade.coinGold else jade.accentText,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "+${GameFormulas.formatCurrencyCompact(wage)} • +${GameFormulas.formatProfessionStatGain(statGain)} ${job.statType.displayName} • +$xpGain EXP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = jade.statusSuccess
                    )
                    Text(
                        text = "${job.durationSeconds.toInt()}s • -${job.staminaCost.toInt()} Thể Lực • Hệ $tierRealmName",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                        color = jade.coinGold
                    )
                    if (isTierMaxedWaitingRealm && nextTierRealmName != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Cấp 10 viên mãn bậc • Cần đột phá $nextTierRealmName để tiến hóa Bậc ${prog.tier + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = jade.coinGold
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (canEvolve) {
                    Button(
                        onClick = { onEvolveProfession(job.id) },
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.coinGold,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("evolve_job_${job.id}")
                    ) {
                        Text("Tiến Hóa", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { onStartJob(job.id) },
                        enabled = !isBusy && enoughStam && !state.isDeceased,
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
                                state.activeJob?.jobId == job.id -> "Đang làm"
                                !enoughStam -> "Thiếu TL"
                                else -> "Làm"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            GlowingProgressBar(
                progress = xpProgress,
                startColor = jade.glowStart,
                endColor = jade.glowEnd,
                height = 12.dp,
                labelLeft = "EXP Nghề",
                labelRight = "${prog.xp.roundToInt()}/${reqXp.roundToInt()}",
                modifier = Modifier.testTag("job_xp_bar_${job.id}")
            )
        }
    }
}

fun LazyListScope.marketIngredientsItems(
    state: GameState,
    onBuyCookingIngredient: (String, Int) -> Unit
) {
    item(key = "hdr_market_ingredients") {
        SectionHeader(
            title = "Nguyên Liệu Bếp Lửa",
            trailing = "${GameCatalog.cookingIngredients.size} loại"
        )
    }

    items(GameCatalog.cookingIngredients, key = { "ing_${it.id}" }) { ing ->
        val jade = JadeTheme.colors
        val owned = state.rawIngredients[ing.id] ?: 0
        val can1 = state.totalCopper >= ing.priceCopper
        val can5 = state.totalCopper >= ing.priceCopper * 5

        JadeCard(
            borderColor = ing.rarity.color.copy(alpha = 0.45f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(ing.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    RarityBadge(ing.rarity)
                }
                if (owned > 0) {
                    Text(
                        text = "Bếp: $owned",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                        color = jade.accentText
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = ing.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = GameFormulas.formatCurrencyCompact(ing.priceCopper),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                    color = jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onBuyCookingIngredient(ing.id, 5) },
                        enabled = can5,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        border = BorderStroke(0.8.dp, if (can5) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f))
                    ) {
                        Text("Mua x5", color = if (can5) jade.accentText else jade.inkMuted, fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = { onBuyCookingIngredient(ing.id, 1) },
                        enabled = can1,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        modifier = Modifier.testTag("buy_ing_${ing.id}")
                    ) {
                        Text("Mua x1", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun LazyListScope.marketFertilizersItems(
    state: GameState,
    onBuyFertilizer: (String, Int) -> Unit
) {
    item(key = "hdr_market_fertilizers") {
        SectionHeader(
            title = "Phân Bón Linh Điền",
            trailing = "${GameCatalog.fertilizers.size} loại"
        )
    }

    items(GameCatalog.fertilizers, key = { "fert_${it.id}" }) { fert ->
        val jade = JadeTheme.colors
        val realmOk = state.majorRealm.order >= fert.minRealm.order
        val owned = state.consumables[fert.id] ?: 0
        val can1 = realmOk && state.totalCopper >= fert.priceCopper
        val can5 = realmOk && state.totalCopper >= fert.priceCopper * 5

        JadeCard(
            borderColor = fert.rarity.color.copy(alpha = 0.48f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(fert.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    RarityBadge(fert.rarity)
                }
                if (owned > 0) {
                    Text(
                        text = "Kho: $owned",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                        color = jade.accentText
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = "+${fert.speedBonusPct.toInt()}% tốc độ lớn • +${fert.yieldBonus} sản lượng • Hiệu lực ${GameFormulas.formatDuration(fert.durationSec)}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                color = jade.statusSuccess
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = fert.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = GameFormulas.formatCurrencyCompact(fert.priceCopper) +
                        if (!realmOk) " • Cần ${fert.minRealm.displayName}" else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily, fontWeight = FontWeight.Bold),
                    color = if (!realmOk) jade.statusDanger else jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onBuyFertilizer(fert.id, 5) },
                        enabled = can5,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        border = BorderStroke(0.8.dp, if (can5) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f))
                    ) {
                        Text("x5", color = if (can5) jade.accentText else jade.inkMuted, fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = { onBuyFertilizer(fert.id, 1) },
                        enabled = can1,
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = jade.cardElevated,
                            disabledContentColor = jade.inkMuted
                        ),
                        modifier = Modifier.testTag("buy_fert_${fert.id}")
                    ) {
                        Text(if (realmOk) "Mua" else "Khóa", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

