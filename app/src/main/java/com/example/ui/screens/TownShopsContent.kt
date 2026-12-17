package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BusinessDef
import com.example.model.EquipmentSetStyle
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.KhaiMachItemDef
import com.example.model.MajorRealm
import com.example.model.MartialGrade
import com.example.model.MartialType
import com.example.model.ProfessionProgress
import com.example.model.VillageJobDef
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.InlineCurrencyWithIcons
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.RarityItemIconBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.WuxiaItemCategory
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.pressScale
import com.example.ui.components.ricePaperGrain
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

enum class ManualShopFilter(val label: String) {
    ALL("Tất cả Bí Tịch"),
    CONG_PHAP("Công Pháp"),
    VO_KY("Võ Kỹ"),
    BI_THUAT("Bí Thuật")
}

enum class MarketTab(val label: String) {
    SEEDS("Hạt Giống"),
    INGREDIENTS("Nguyên Liệu"),
    FERTILIZERS("Phân Bón"),
    SELL("Bán")
}

private data class TownBevelPalette(
    val top: Color,
    val bottom: Color,
    val bevel: Color,
    val text: Color,
    val border: Color
)

@Composable
internal fun TownBeveledActionButton(
    text: String,
    tone: WuxiaBevelTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fontSize: Float = 11f,
    contentPadding: PaddingValues = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
    customContent: (@Composable RowScope.(Color) -> Unit)? = null
) {
    val jade = JadeTheme.colors
    val isDark = jade.isDark
    val interactionSource = remember { MutableInteractionSource() }

    val palette = if (!enabled) {
        if (isDark) {
            TownBevelPalette(
                top = jade.cardElevated.copy(alpha = 0.72f),
                bottom = jade.cardBottom.copy(alpha = 0.78f),
                bevel = Color(0xFF0A161C),
                text = jade.inkMuted,
                border = jade.borderSubtle
            )
        } else {
            TownBevelPalette(
                top = Color(0xFFEAE3D3),
                bottom = Color(0xFFDCD3BF),
                bevel = Color(0xFFB5AA92),
                text = jade.inkMuted,
                border = jade.borderSubtle
            )
        }
    } else {
        when (tone) {
            WuxiaBevelTone.CINNABAR -> TownBevelPalette(
                top = Color(0xFFC94936),
                bottom = Color(0xFFA72C1E),
                bevel = Color(0xFF70180F),
                text = Color(0xFFFFFBF2),
                border = Color(0xFFE0B46C).copy(alpha = 0.55f)
            )
            WuxiaBevelTone.BRASS_GOLD -> TownBevelPalette(
                top = Color(0xFFECD69B),
                bottom = Color(0xFFC5A059),
                bevel = Color(0xFF8B6A2B),
                text = Color(0xFF2B200E),
                border = Color(0xFF8B6A2B).copy(alpha = 0.72f)
            )
            WuxiaBevelTone.STONE -> if (isDark) {
                TownBevelPalette(
                    top = Color(0xFF213F4C),
                    bottom = Color(0xFF172F3A),
                    bevel = Color(0xFF0D1D24),
                    text = Color(0xFFDCEBF0),
                    border = Color(0xFF4FB3BF).copy(alpha = 0.45f)
                )
            } else {
                TownBevelPalette(
                    top = Color(0xFFEFEADF),
                    bottom = Color(0xFFDCD3C0),
                    bevel = Color(0xFFA89C84),
                    text = Color(0xFF2F2D27),
                    border = Color(0xFF9E9279).copy(alpha = 0.72f)
                )
            }
            WuxiaBevelTone.PINE_JADE -> TownBevelPalette(
                top = Color(0xFF276258),
                bottom = Color(0xFF1E4D45),
                bevel = Color(0xFF102E29),
                text = Color(0xFFFAF6EC),
                border = Color(0xFFC5A059).copy(alpha = 0.65f)
            )
        }
    }

    val shape = RectangleShape
    Box(
        modifier = modifier
            .pressScale(interactionSource, enabled = enabled)
            .alpha(if (enabled) 1f else 0.74f)
            .then(
                if (enabled) {
                    Modifier.shadow(2.dp, shape, ambientColor = Color.Black.copy(alpha = 0.14f))
                } else Modifier
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.top, palette.bottom)))
            .border(0.85.dp, palette.border, shape)
            .drawBehind {
                val lipH = 2.dp.toPx()
                drawRect(
                    color = palette.bevel,
                    topLeft = Offset(0f, size.height - lipH),
                    size = Size(size.width, lipH)
                )
                if (enabled) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.24f),
                        start = Offset(2.dp.toPx(), 1.dp.toPx()),
                        end = Offset(size.width - 2.dp.toPx(), 1.dp.toPx()),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = palette.text),
                enabled = enabled,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        if (customContent != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                customContent(palette.text)
            }
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = palette.text,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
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
    val shape = RoundedCornerShape(6.dp)

    Box(modifier = modifier) {
        Surface(
            color = jade.cardElevated,
            shape = shape,
            border = BorderStroke(0.95.dp, jade.brassGold.copy(alpha = 0.62f)),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { expanded = true }
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp, vertical = 9.dp),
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
                    tint = jade.brassGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = JadeCardShape,
            containerColor = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, jade.brassGold.copy(alpha = 0.70f))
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
                        if (isSelected) jade.glowStart.copy(alpha = 0.14f)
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
            highlighted = def.isTuTienManual || owned,
            borderColor = when {
                def.isTuTienManual -> jade.brassGold.copy(alpha = 0.80f)
                owned -> jade.statusSuccess.copy(alpha = 0.65f)
                else -> def.grade.color.copy(alpha = 0.45f)
            },
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                RarityItemIconBox(
                    category = WuxiaItemCategory.MANUAL,
                    rarityColor = def.grade.color,
                    isLocked = !canPurchase && !owned,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MartialGradeBadge(def.grade)
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.65.dp, jade.borderSubtle)
                        ) {
                            Text(
                                text = def.type.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        if (def.isTuTienManual) {
                            CinnabarSealStamp(text = "Tu Tiên", sealColor = jade.coinGold)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (owned) {
                        CinnabarSealStamp(text = "Đã có", sealColor = jade.statusSuccess)
                    } else {
                        TownBeveledActionButton(
                            text = if (canPurchase) "Mua" else "Khóa",
                            tone = if (canPurchase && canAfford) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                            enabled = canPurchase && canAfford,
                            onClick = { onBuyMartialArt(def.id) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .testTag("buy_art_${def.id}")
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = buildStatSummary(
                    stats = def.statBonus,
                    cycleYield = def.baseCycleYield,
                    hpRegen = def.hpRegenBonus,
                    stamRegen = def.staminaRegenBonus,
                    maxHp = def.maxHpBonus,
                    maxStam = def.maxStaminaBonus
                ),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InlineCurrencyWithIcons(
                    totalCopper = def.priceCopper,
                    textColor = if (canAfford || owned) jade.coinGold else jade.cinnabar,
                    iconSize = 11.5.dp,
                    fontSize = 11f,
                    prefix = "Giá: "
                )
                val reqLabel = buildString {
                    append("Mở: ")
                    append(def.minRealm.displayName)
                    if (reqSub != null) append(" ${reqSub.displayName}")
                }
                Text(
                    text = "Luyện tối đa: ${def.grade.maxRealm.displayName} • $reqLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (canPurchase) jade.inkMuted else jade.cinnabar
                )
            }
        }
    }
}

@Composable
private fun MartialGradeBadge(grade: MartialGrade) {
    val jade = JadeTheme.colors
    if (grade.tier == 1) {
        CinnabarSealStamp(text = grade.displayName, sealColor = jade.cinnabar)
        return
    }
    Surface(
        color = grade.color.copy(alpha = if (jade.isDark) 0.18f else 0.11f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.8.dp, grade.color.copy(alpha = 0.70f))
    ) {
        Text(
            text = grade.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.5.sp,
                letterSpacing = 0.25.sp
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
    onBuyKhaiMachItem: (String) -> Unit
) {
    if (realmFilter == null || realmFilter == MajorRealm.PHAM_TRAN) {
        item(key = "hdr_alchemy_khai_mach") {
            SectionHeader(
                title = "Bảo Vật Khai Mạch",
                trailing = if (state.hasCompletedKhaiMach) {
                    "Đã Khai Mạch"
                } else {
                    "${state.ownedKhaiMachItemIds.size}/${GameCatalog.khaiMachItems.size} món"
                }
            )
        }
        items(GameCatalog.khaiMachItems, key = { "alchemy_km_${it.id}" }) { kmItem ->
            val jade = JadeTheme.colors
            val isOwned = kmItem.id in state.ownedKhaiMachItemIds
            val canBuy = !isOwned && !state.hasCompletedKhaiMach && state.totalCopper >= kmItem.priceCopper
            val iconCategory = when (kmItem.id) {
                "km_huyet_mach_thao" -> WuxiaItemCategory.SEED
                "km_thong_khieu_dan" -> WuxiaItemCategory.PILL
                else -> WuxiaItemCategory.ACCESSORY
            }
            JadeCard(
                highlighted = isOwned || state.hasCompletedKhaiMach,
                borderColor = if (isOwned || state.hasCompletedKhaiMach) {
                    jade.statusSuccess.copy(alpha = 0.65f)
                } else {
                    kmItem.rarity.color.copy(alpha = 0.50f)
                },
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RarityItemIconBox(
                        category = iconCategory,
                        rarityColor = if (isOwned || state.hasCompletedKhaiMach) jade.statusSuccess else kmItem.rarity.color,
                        size = 42.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = kmItem.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isOwned || state.hasCompletedKhaiMach) jade.statusSuccess else kmItem.rarity.color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RarityBadge(kmItem.rarity)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = kmItem.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(7.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InlineCurrencyWithIcons(
                        totalCopper = kmItem.priceCopper,
                        textColor = jade.coinGold
                    )
                    Box(
                        modifier = Modifier
                            .width(114.dp)
                            .height(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isOwned || state.hasCompletedKhaiMach) {
                            CinnabarSealStamp(
                                text = if (state.hasCompletedKhaiMach) "Đã Khai Mạch" else "Đã có",
                                sealColor = jade.statusSuccess
                            )
                        } else {
                            TownBeveledActionButton(
                                text = "Mua",
                                tone = if (canBuy) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                                enabled = canBuy,
                                onClick = { onBuyKhaiMachItem(kmItem.id) },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .testTag("buy_khai_mach_${kmItem.id}")
                            )
                        }
                    }
                }
            }
        }
        item(key = "hdr_alchemy_pills") {
            SectionHeader(
                title = "Đan Dược Tu Luyện",
                trailing = "${GameCatalog.consumables.count { realmFilter == null || it.minRealm == realmFilter }} loại"
            )
        }
    }

    val list = GameCatalog.consumables.filter { realmFilter == null || it.minRealm == realmFilter }
    items(list, key = { it.id }) { pill ->
        val jade = JadeTheme.colors
        val ownedQty = state.consumables[pill.id] ?: 0
        val canBuy1 = state.totalCopper >= pill.priceCopper
        val canBuy5 = state.totalCopper >= pill.priceCopper * 5

        val currentStatCap = GameFormulas.statCapFor(state.majorRealm, state.subRealm)
        val statTemperGain = GameFormulas.effectiveConsumableStatTemperGain(pill, currentStatCap)
        val effectSummary = buildList {
            if (pill.hpRestore > 0.0) add("+${GameFormulas.formatCompactInt(pill.hpRestore)} Sinh Lực")
            if (pill.staminaRestore > 0.0) add("+${GameFormulas.formatCompactInt(pill.staminaRestore)} Thể Lực")
            if (pill.isPreciousMeat && pill.resourceGain > 0.0) {
                add("+${GameFormulas.formatCompactInt(pill.resourceGain)} Tinh Khí")
            } else if (pill.targetResource != null && pill.resourceGain > 0.0) {
                add("+${GameFormulas.formatResourceAmount(pill.targetResource, pill.resourceGain)} ${pill.targetResource.displayName}")
            }
            if (statTemperGain > 0.0) {
                val pctTag = if (pill.statTemperCapPct > 0.0) " (${pill.statTemperCapPct}% trần)" else ""
                add("+${GameFormulas.formatStatValue(statTemperGain)} Ngũ Đại Căn Cốt$pctTag")
            }
            if (pill.boNguyenQiRestore > 0.0) {
                add("Bổ Nguyên +${GameFormulas.formatCompactInt(pill.boNguyenQiRestore)} Khí Huyết")
            }
            if (pill.masteryXpBoost > 0.0) add("+${GameFormulas.formatXpValue(pill.masteryXpBoost)} Thuần Thục")
        }.joinToString(" • ")

        JadeCard(
            borderColor = pill.rarity.color.copy(alpha = 0.45f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityItemIconBox(
                    category = WuxiaItemCategory.PILL,
                    rarityColor = pill.rarity.color,
                    size = 42.dp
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
                                text = pill.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RarityBadge(pill.rarity)
                        }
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
                    if (effectSummary.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = effectSummary,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = jade.accentText
                        )
                    }
                    if (pill.minRealm.order > 0) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Phù hợp: ${pill.minRealm.displayName}+",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.majorRealm.order >= pill.minRealm.order) jade.inkMuted else jade.coinGold
                        )
                    }
                }
            }
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    InlineCurrencyWithIcons(
                        totalCopper = pill.priceCopper,
                        textColor = jade.coinGold,
                        iconSize = 12.dp,
                        fontSize = 11.5f
                    )
                    InlineCurrencyWithIcons(
                        totalCopper = pill.sellPriceCopper,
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
                        tone = if (canBuy5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = canBuy5,
                        onClick = { onBuyConsumable(pill.id, 5) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(48.dp)
                            .height(32.dp)
                    )
                    TownBeveledActionButton(
                        text = "Mua",
                        tone = if (canBuy1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = canBuy1,
                        onClick = { onBuyConsumable(pill.id, 1) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(68.dp)
                            .height(32.dp)
                            .testTag("buy_pill_${pill.id}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
            highlighted = owned,
            borderColor = eq.rarity.color.copy(alpha = if (owned) 0.72f else 0.44f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                RarityItemIconBox(
                    category = when (eq.slot) {
                        EquipmentSlot.VU_KHI -> WuxiaItemCategory.SWORD
                        EquipmentSlot.MU -> WuxiaItemCategory.HELMET
                        EquipmentSlot.AO -> WuxiaItemCategory.ARMOR
                        EquipmentSlot.QUAN -> WuxiaItemCategory.PANTS
                        EquipmentSlot.GANG_TAY -> WuxiaItemCategory.GAUNTLET
                        EquipmentSlot.GIAY -> WuxiaItemCategory.BOOTS
                        EquipmentSlot.PHU_KIEN -> WuxiaItemCategory.ACCESSORY
                    },
                    rarityColor = eq.rarity.color,
                    isLocked = !realmOk && !owned,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RarityBadge(eq.rarity)
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.65.dp, jade.borderSubtle)
                        ) {
                            Text(
                                text = eq.slot.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            color = jade.softSky,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.65.dp, jade.borderBright.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = eq.style.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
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
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = eq.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (owned) {
                        CinnabarSealStamp(text = "Đã mua", sealColor = jade.statusSuccess)
                    } else {
                        TownBeveledActionButton(
                            text = if (realmOk) "Mua" else "Khóa",
                            tone = if (realmOk && canAfford) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                            enabled = realmOk && canAfford,
                            onClick = { onBuyEquipment(eq.id) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .testTag("buy_eq_${eq.id}")
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val priceColor = if (canAfford || owned) jade.coinGold else jade.cinnabar
                FlowRow(
                    modifier = Modifier.weight(1f, fill = false),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    InlineCurrencyWithIcons(
                        totalCopper = eq.priceCopper,
                        textColor = priceColor,
                        iconSize = 11.5.dp,
                        fontSize = 11f,
                        prefix = "Giá: ",
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                        color = priceColor,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    InlineCurrencyWithIcons(
                        totalCopper = eq.sellPriceCopper,
                        textColor = priceColor,
                        iconSize = 11.dp,
                        fontSize = 11f,
                        prefix = "Bán: ",
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Yêu cầu: ${eq.minRealm.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (realmOk) jade.inkMuted else jade.cinnabar
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityItemIconBox(
                    category = if (mat.isBlank) WuxiaItemCategory.SWORD else WuxiaItemCategory.ACCESSORY,
                    rarityColor = mat.rarity.color,
                    isLocked = !realmOk,
                    size = 42.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = mat.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = mat.rarity.color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RarityBadge(mat.rarity)
                            Surface(
                                color = jade.cardElevated,
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.65.dp, jade.borderSubtle)
                            ) {
                                Text(
                                    text = if (mat.isBlank) "Phôi" else "Khoáng",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (owned > 0) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Kho: ${GameFormulas.formatCompactInt(owned.toDouble())}",
                                style = MaterialTheme.typography.labelSmall.copy(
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
                        text = "Phẩm ${mat.minTier}–${mat.maxTier} • ${mat.description}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    val matPriceColor = if (!realmOk) jade.cinnabar else jade.coinGold
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        InlineCurrencyWithIcons(
                            totalCopper = mat.priceCopper,
                            textColor = matPriceColor,
                            iconSize = 11.5.dp,
                            fontSize = 11f,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        if (!realmOk) {
                            Text(
                                text = "• Cần ${mat.minRealm.displayName}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = matPriceColor,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }
                    InlineCurrencyWithIcons(
                        totalCopper = mat.sellPriceCopper,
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
                        tone = if (can5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = can5,
                        onClick = { onBuyEquipmentMaterial(mat.id, 5) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(48.dp)
                            .height(32.dp)
                    )
                    TownBeveledActionButton(
                        text = if (realmOk) "Mua" else "Khóa",
                        tone = if (can1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = can1,
                        onClick = { onBuyEquipmentMaterial(mat.id, 1) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(72.dp)
                            .height(32.dp)
                            .testTag("buy_material_${mat.id}")
                    )
                }
            }
        }
    }
}

fun LazyListScope.villageJobItems(
    state: GameState,
    onStartJob: (String) -> Unit,
    onToggleAutoJob: (String) -> Unit,
    onEvolveProfession: (String) -> Unit,
    onShowJobDetail: (VillageJobDef) -> Unit
) {
    items(GameCatalog.villageJobs, key = { it.id }) { job ->
        val jade = JadeTheme.colors
        val prog = state.professions[job.id] ?: ProfessionProgress()
        val reqXp = GameFormulas.professionRequiredXp(prog.tier, prog.level)
        val canEvolve = GameFormulas.canEvolveProfession(prog, state.majorRealm)
        val isTierMaxedWaitingRealm = prog.level >= GameCatalog.PROFESSION_MAX_LEVEL &&
            prog.tier < GameCatalog.PROFESSION_MAX_TIER &&
            state.majorRealm.order < prog.tier
        val nextTierRealmName = MajorRealm.entries.getOrNull(prog.tier)?.displayName
        val isBusy = state.activeJob != null
        val isThisActive = state.activeJob?.jobId == job.id
        val isAutoOn = state.autoJobId == job.id
        val enoughStam = state.stamina >= job.staminaCost
        val isLevelMaxed = prog.level >= GameCatalog.PROFESSION_MAX_LEVEL
        val xpProgress = if (isLevelMaxed) 1f else (prog.xp / reqXp).toFloat().coerceIn(0f, 1f)
        val infoShape = RectangleShape

        JadeCard(
            highlighted = canEvolve || isThisActive || isAutoOn,
            borderColor = when {
                canEvolve -> jade.brassGold.copy(alpha = 0.88f)
                isAutoOn -> jade.brassGold.copy(alpha = 0.72f)
                isThisActive -> jade.pineNavSurface.copy(alpha = 0.72f)
                else -> null
            },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
            modifier = Modifier.testTag("job_card_${job.id}")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = job.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = jade.cardElevated,
                            shape = infoShape,
                            border = BorderStroke(0.85.dp, jade.brassGold.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onShowJobDetail(job) }
                                .semantics { contentDescription = "Chi tiết ${job.name}" }
                                .testTag("job_info_${job.id}")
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
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isTierMaxedWaitingRealm && nextTierRealmName != null) {
                            "Chờ đột phá $nextTierRealmName để tiến hóa Bậc ${prog.tier + 1}"
                        } else {
                            "Bậc ${prog.tier}/${GameCatalog.PROFESSION_MAX_TIER} • Cấp ${prog.level}/${GameCatalog.PROFESSION_MAX_LEVEL}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isTierMaxedWaitingRealm) jade.coinGold else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TownBeveledActionButton(
                        text = if (isAutoOn) "Auto: Bật" else "Auto: Tắt",
                        tone = if (isAutoOn) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = !state.isDeceased,
                        onClick = { onToggleAutoJob(job.id) },
                        fontSize = 10f,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(64.dp)
                            .height(32.dp)
                            .testTag("auto_job_${job.id}")
                    )
                    val actionButtonModifier = Modifier
                        .width(74.dp)
                        .height(32.dp)
                    if (canEvolve) {
                        TownBeveledActionButton(
                            text = "Tiến Hóa",
                            tone = WuxiaBevelTone.BRASS_GOLD,
                            enabled = true,
                            onClick = { onEvolveProfession(job.id) },
                            fontSize = 11f,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = actionButtonModifier.testTag("evolve_job_${job.id}")
                        )
                    } else {
                        val canStart = !isBusy && enoughStam && !state.isDeceased
                        TownBeveledActionButton(
                            text = when {
                                isThisActive -> "Đang làm"
                                !enoughStam -> "Thiếu TL"
                                else -> "Làm"
                            },
                            tone = if (canStart) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                            enabled = canStart,
                            onClick = { onStartJob(job.id) },
                            fontSize = 11f,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            modifier = actionButtonModifier.testTag("start_job_${job.id}")
                        )
                    }
                }
            }
            Spacer(Modifier.height(5.dp))
            GlowingProgressBar(
                progress = xpProgress,
                startColor = jade.glowStart,
                endColor = jade.glowEnd,
                height = 14.dp,
                labelCenter = if (isLevelMaxed) {
                    "Cấp 10 • Max"
                } else {
                    "${GameFormulas.formatXpValue(prog.xp)}/${GameFormulas.formatXpValue(reqXp)}"
                },
                modifier = Modifier.testTag("job_xp_bar_${job.id}")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobDetailDialog(
    job: VillageJobDef,
    state: GameState,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val stats = remember(state) { GameFormulas.computeStats(state) }
    val prog = state.professions[job.id] ?: ProfessionProgress()
    val reqXp = GameFormulas.professionRequiredXp(prog.tier, prog.level)
    val xpGain = GameFormulas.professionXpGain(prog.tier, prog.level)
    val wage = GameFormulas.professionRewardCopper(job, prog.tier, prog.level, stats.total.lucDao, stats.statCap)
    val statGain = GameFormulas.professionStatGain(prog.tier, prog.level)
    val tierRealmName = MajorRealm.entries.getOrNull(prog.tier - 1)?.displayName ?: MajorRealm.PHAM_TRAN.displayName
    val nextTierRealmName = MajorRealm.entries.getOrNull(prog.tier)?.displayName
    val hasNextLevel = prog.level < GameCatalog.PROFESSION_MAX_LEVEL
    val nextLevelWage = if (hasNextLevel) {
        GameFormulas.professionRewardCopper(job, prog.tier, prog.level + 1, stats.total.lucDao, stats.statCap)
    } else wage
    val nextLevelStat = if (hasNextLevel) GameFormulas.professionStatGain(prog.tier, prog.level + 1) else statGain

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.54f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxBodyH = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.65f).coerceIn(220.dp, 420.dp)
            } else {
                380.dp
            }
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 430.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.85f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.pineNavSurface,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = 8.dp
                    )
                    .testTag("job_detail_dialog_${job.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = job.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.accentText
                            )
                            Spacer(Modifier.height(2.dp))
                            Surface(
                                color = jade.cardElevated,
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.8.dp, jade.brassGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "Bậc ${prog.tier}/${GameCatalog.PROFESSION_MAX_TIER} • C${prog.level}/${GameCatalog.PROFESSION_MAX_LEVEL}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.coinGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxBodyH)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = job.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            color = jade.softSky,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.40f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Thu hoạch mỗi lần (Hệ $tierRealmName):",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val wageBonusTag = if (stats.jobWageBonusPct >= 0.1) {
                                    " (+${GameFormulas.formatDecimal(stats.jobWageBonusPct, 1)}% Lực Đạo)"
                                } else ""
                                InlineCurrencyWithIcons(
                                    totalCopper = wage,
                                    textColor = jade.coinGold,
                                    iconSize = 11.5.dp,
                                    fontSize = 11f,
                                    prefix = "• Ngân lượng: +",
                                    suffix = wageBonusTag.ifEmpty { null }
                                )
                                Text(
                                    text = "• Căn cốt: +${GameFormulas.formatProfessionStatGain(statGain)} ${job.statType.displayName}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.statusSuccess
                                )
                                val xpText = if (prog.level >= GameCatalog.PROFESSION_MAX_LEVEL) {
                                    "• Kinh nghiệm: +${GameFormulas.formatXpValue(xpGain)} EXP (Cấp 10 • Max)"
                                } else {
                                    "• Kinh nghiệm: +${GameFormulas.formatXpValue(xpGain)} EXP (${GameFormulas.formatXpValue(prog.xp)}/${GameFormulas.formatXpValue(reqXp)})"
                                }
                                Text(
                                    text = xpText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = jade.accentText
                                )
                            }
                        }

                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, jade.brassGold.copy(alpha = 0.42f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Thời gian & Tiêu hao:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "• Thời gian: ${job.durationSeconds.toInt()} giây  •  Thể Lực: -${job.staminaCost.toInt()}  •  Độ No: -${GameFormulas.formatDecimal(job.satietyCost, 1)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = jade.inkMuted
                                )
                                if (hasNextLevel) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        InlineCurrencyWithIcons(
                                            totalCopper = nextLevelWage,
                                            textColor = jade.accentText,
                                            iconSize = 11.dp,
                                            fontSize = 11f,
                                            fontWeight = FontWeight.Normal,
                                            prefix = "• Cấp ${prog.level + 1}: +",
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                        Text(
                                            text = "• +${GameFormulas.formatProfessionStatGain(nextLevelStat)} ${job.statType.displayName}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = jade.accentText,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                    }
                                } else if (nextTierRealmName != null) {
                                    Text(
                                        text = "• Đã đạt Cấp 10 bậc này — đột phá $nextTierRealmName để tiến hóa lên Bậc ${prog.tier + 1}.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = jade.coinGold
                                    )
                                } else {
                                    Text(
                                        text = "• Đã đạt Bậc & Cấp tối thượng của nghề.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = jade.coinGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BusinessDetailDialog(
    biz: BusinessDef,
    state: GameState,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val lvl = state.businessLevels[biz.id] ?: 0
    val isMax = lvl >= biz.maxLevel
    val realmOk = lvl > 0 || state.majorRealm.order >= biz.minRealm.order
    val cost = GameCatalog.businessUpgradeCost(biz, lvl)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.54f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.85f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.pineNavSurface,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("biz_detail_dialog_${biz.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = biz.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (biz.isSectEstate) jade.coinGold else jade.accentText,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.8.dp, jade.brassGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = when {
                                    biz.isSectEstate && lvl > 0 -> "Tông Môn • Cấp $lvl/${biz.maxLevel}"
                                    biz.isSectEstate -> "Tông Môn"
                                    lvl > 0 -> "Cấp $lvl/${biz.maxLevel}"
                                    else -> "Chưa sở hữu"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (lvl > 0) jade.statusSuccess else jade.coinGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (biz.description.isNotBlank()) {
                        Text(
                            text = biz.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        color = jade.softSky,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.40f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Thu nhập mỗi cấp:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                InlineCurrencyWithIcons(
                                    totalCopper = biz.incomePerSecCopper,
                                    textColor = jade.statusSuccess,
                                    showPerSecSuffix = true
                                )
                            }
                            if (lvl > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Hiện tại (Cấp $lvl):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    InlineCurrencyWithIcons(
                                        totalCopper = biz.incomePerSecCopper * lvl,
                                        textColor = jade.statusSuccess,
                                        showPerSecSuffix = true
                                    )
                                }
                            }
                            if (!isMax) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (lvl == 0) "Giá mua:" else "Giá nâng cấp:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    InlineCurrencyWithIcons(
                                        totalCopper = cost,
                                        textColor = jade.coinGold
                                    )
                                }
                            }
                            if (biz.minRealm.order > 0) {
                                Text(
                                    text = "Yêu cầu cảnh giới: ${biz.minRealm.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (realmOk) jade.inkMuted else jade.cinnabar
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KhaiMachItemDetailDialog(
    item: KhaiMachItemDef,
    isOwned: Boolean,
    hasCompletedKhaiMach: Boolean,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val iconCategory = when (item.id) {
        "km_huyet_mach_thao" -> WuxiaItemCategory.SEED
        "km_thong_khieu_dan" -> WuxiaItemCategory.PILL
        else -> WuxiaItemCategory.ACCESSORY
    }
    val ownedOrDone = isOwned || hasCompletedKhaiMach

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.54f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 410.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = if (ownedOrDone) jade.statusSuccess else item.rarity.color.copy(alpha = 0.85f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.pineNavSurface,
                        outerWidth = 1.2.dp,
                        inset = 3.dp,
                        cornerLength = 8.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("khai_mach_detail_dialog_${item.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RarityItemIconBox(
                            category = iconCategory,
                            rarityColor = if (ownedOrDone) jade.statusSuccess else item.rarity.color,
                            size = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (ownedOrDone) jade.statusSuccess else item.rarity.color
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RarityBadge(item.rarity)
                                Surface(
                                    color = jade.cardElevated,
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (ownedOrDone) jade.statusSuccess.copy(alpha = 0.7f) else jade.brassGold.copy(alpha = 0.55f)
                                    )
                                ) {
                                    Text(
                                        text = when {
                                            hasCompletedKhaiMach -> "Đã Khai Mạch"
                                            isOwned -> "Đã sở hữu"
                                            else -> "Chưa sở hữu"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (ownedOrDone) jade.statusSuccess else jade.cinnabar,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        color = jade.softSky,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.40f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Giá tại Đan Dược Đường:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                InlineCurrencyWithIcons(
                                    totalCopper = item.priceCopper,
                                    textColor = jade.coinGold
                                )
                            }
                            if (!ownedOrDone) {
                                Text(
                                    text = "Hãy ghé Đan Dược Đường trên Địa Đồ để thỉnh bảo vật này.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = jade.accentText
                                )
                            }
                        }
                    }
                }
            }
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityItemIconBox(
                    category = WuxiaItemCategory.FOOD,
                    rarityColor = ing.rarity.color,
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
                                text = ing.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RarityBadge(ing.rarity)
                        }
                        if (owned > 0) {
                            Text(
                                text = "Bếp: $owned",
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
                        text = ing.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    InlineCurrencyWithIcons(
                        totalCopper = ing.priceCopper,
                        textColor = jade.coinGold,
                        iconSize = 12.dp,
                        fontSize = 11.5f
                    )
                    InlineCurrencyWithIcons(
                        totalCopper = ing.sellPriceCopper,
                        textColor = jade.inkMuted,
                        iconSize = 10.dp,
                        fontSize = 9.5f,
                        fontWeight = FontWeight.Normal,
                        prefix = "Bán: "
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TownBeveledActionButton(
                        text = "Mua x5",
                        tone = if (can5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = can5,
                        onClick = { onBuyCookingIngredient(ing.id, 5) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(68.dp)
                            .height(32.dp)
                    )
                    TownBeveledActionButton(
                        text = "Mua x1",
                        tone = if (can1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = can1,
                        onClick = { onBuyCookingIngredient(ing.id, 1) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(68.dp)
                            .height(32.dp)
                            .testTag("buy_ing_${ing.id}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityItemIconBox(
                    category = WuxiaItemCategory.FERTILIZER,
                    rarityColor = fert.rarity.color,
                    isLocked = !realmOk,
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
                                text = fert.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RarityBadge(fert.rarity)
                        }
                        if (owned > 0) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Kho: ${GameFormulas.formatCompactInt(owned.toDouble())}",
                                style = MaterialTheme.typography.labelSmall.copy(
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
                    val fertPriceColor = if (!realmOk) jade.cinnabar else jade.coinGold
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        InlineCurrencyWithIcons(
                            totalCopper = fert.priceCopper,
                            textColor = fertPriceColor,
                            iconSize = 11.5.dp,
                            fontSize = 11f,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        if (!realmOk) {
                            Text(
                                text = "• Cần ${fert.minRealm.displayName}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = fertPriceColor,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }
                    InlineCurrencyWithIcons(
                        totalCopper = fert.sellPriceCopper,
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
                        tone = if (can5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = can5,
                        onClick = { onBuyFertilizer(fert.id, 5) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(48.dp)
                            .height(32.dp)
                    )
                    TownBeveledActionButton(
                        text = if (realmOk) "Mua" else "Khóa",
                        tone = if (can1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = can1,
                        onClick = { onBuyFertilizer(fert.id, 1) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .width(72.dp)
                            .height(32.dp)
                            .testTag("buy_fert_${fert.id}")
                    )
                }
            }
        }
    }
}
