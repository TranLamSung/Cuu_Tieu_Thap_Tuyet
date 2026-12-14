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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import com.example.model.EquipmentSetStyle
import com.example.model.EquipmentSlot
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.MartialGrade
import com.example.model.MartialType
import com.example.model.ProfessionProgress
import com.example.model.VillageJobDef
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.JadeCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.RarityItemIconBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.WuxiaItemCategory
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.pressScale
import com.example.ui.components.ricePaperGrain
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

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
    contentPadding: PaddingValues = PaddingValues(horizontal = 11.dp, vertical = 6.dp)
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

    val shape = RoundedCornerShape(5.dp)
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (owned) {
                    CinnabarSealStamp(text = "Đã có", sealColor = jade.statusSuccess)
                } else {
                    TownBeveledActionButton(
                        text = if (canPurchase) "Mua" else "Khóa",
                        tone = if (canPurchase && canAfford) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = canPurchase && canAfford,
                        onClick = { onBuyMartialArt(def.id) },
                        modifier = Modifier.testTag("buy_art_${def.id}")
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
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
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (canAfford || owned) jade.coinGold else jade.cinnabar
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
                Text(
                    text = GameFormulas.formatCurrencyCompact(pill.priceCopper),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TownBeveledActionButton(
                        text = "x5",
                        tone = if (canBuy5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = canBuy5,
                        onClick = { onBuyConsumable(pill.id, 5) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                    )
                    TownBeveledActionButton(
                        text = "Mua",
                        tone = if (canBuy1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = canBuy1,
                        onClick = { onBuyConsumable(pill.id, 1) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                        modifier = Modifier.testTag("buy_pill_${pill.id}")
                    )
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (owned) {
                    CinnabarSealStamp(text = "Đã mua", sealColor = jade.statusSuccess)
                } else {
                    TownBeveledActionButton(
                        text = if (realmOk) "Mua" else "Khóa",
                        tone = if (realmOk && canAfford) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = realmOk && canAfford,
                        onClick = { onBuyEquipment(eq.id) },
                        modifier = Modifier.testTag("buy_eq_${eq.id}")
                    )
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Giá: ${GameFormulas.formatCurrencyCompact(eq.priceCopper)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (canAfford || owned) jade.coinGold else jade.cinnabar
                )
                Text(
                    text = "Yêu cầu: ${eq.minRealm.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (realmOk) jade.inkMuted else jade.cinnabar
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
                }
            }
            Spacer(Modifier.height(7.dp))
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
                    color = if (!realmOk) jade.cinnabar else jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TownBeveledActionButton(
                        text = "x5",
                        tone = if (can5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = can5,
                        onClick = { onBuyEquipmentMaterial(mat.id, 5) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                    )
                    TownBeveledActionButton(
                        text = if (realmOk) "Mua" else "Khóa",
                        tone = if (can1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = can1,
                        onClick = { onBuyEquipmentMaterial(mat.id, 1) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                        modifier = Modifier.testTag("buy_material_${mat.id}")
                    )
                }
            }
        }
    }
}

fun LazyListScope.villageJobItems(
    state: GameState,
    onStartJob: (String) -> Unit,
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
        val enoughStam = state.stamina >= job.staminaCost
        val isLevelMaxed = prog.level >= GameCatalog.PROFESSION_MAX_LEVEL
        val xpProgress = if (isLevelMaxed) 1f else (prog.xp / reqXp).toFloat().coerceIn(0f, 1f)
        val infoShape = RoundedCornerShape(4.dp)

        JadeCard(
            highlighted = canEvolve || isThisActive,
            borderColor = when {
                canEvolve -> jade.brassGold.copy(alpha = 0.88f)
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
                        Surface(
                            color = jade.cardElevated,
                            shape = infoShape,
                            border = BorderStroke(0.75.dp, jade.brassGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "Bậc ${prog.tier}/${GameCatalog.PROFESSION_MAX_TIER} • C${prog.level}/${GameCatalog.PROFESSION_MAX_LEVEL}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = if (canEvolve) jade.coinGold else jade.accentText,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (isTierMaxedWaitingRealm && nextTierRealmName != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Chờ đột phá $nextTierRealmName để tiến hóa Bậc ${prog.tier + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = jade.coinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                val actionButtonModifier = Modifier
                    .width(88.dp)
                    .height(32.dp)
                if (canEvolve) {
                    TownBeveledActionButton(
                        text = "Tiến Hóa",
                        tone = WuxiaBevelTone.BRASS_GOLD,
                        enabled = true,
                        onClick = { onEvolveProfession(job.id) },
                        fontSize = 11.5f,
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
                        fontSize = 11.5f,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = actionButtonModifier.testTag("start_job_${job.id}")
                    )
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

@Composable
fun JobDetailDialog(
    job: VillageJobDef,
    state: GameState,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val prog = state.professions[job.id] ?: ProfessionProgress()
    val reqXp = GameFormulas.professionRequiredXp(prog.tier, prog.level)
    val xpGain = GameFormulas.professionXpGain(prog.tier, prog.level)
    val wage = GameFormulas.professionRewardCopper(job, prog.tier, prog.level)
    val statGain = GameFormulas.professionStatGain(prog.tier, prog.level)
    val tierRealmName = MajorRealm.entries.getOrNull(prog.tier - 1)?.displayName ?: MajorRealm.PHAM_TRAN.displayName
    val nextTierRealmName = MajorRealm.entries.getOrNull(prog.tier)?.displayName
    val hasNextLevel = prog.level < GameCatalog.PROFESSION_MAX_LEVEL
    val nextLevelWage = if (hasNextLevel) GameFormulas.professionRewardCopper(job, prog.tier, prog.level + 1) else wage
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
                                Text(
                                    text = "• Ngân lượng: +${GameFormulas.formatCurrencyCompact(wage)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.coinGold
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
                                    Text(
                                        text = "• Cấp ${prog.level + 1}: +${GameFormulas.formatCurrencyCompact(nextLevelWage)} • +${GameFormulas.formatProfessionStatGain(nextLevelStat)} ${job.statType.displayName}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = jade.accentText
                                    )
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
                Text(
                    text = GameFormulas.formatCurrencyCompact(ing.priceCopper),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TownBeveledActionButton(
                        text = "Mua x5",
                        tone = if (can5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = can5,
                        onClick = { onBuyCookingIngredient(ing.id, 5) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                    )
                    TownBeveledActionButton(
                        text = "Mua x1",
                        tone = if (can1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = can1,
                        onClick = { onBuyCookingIngredient(ing.id, 1) },
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp),
                        modifier = Modifier.testTag("buy_ing_${ing.id}")
                    )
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
                Text(
                    text = GameFormulas.formatCurrencyCompact(fert.priceCopper) +
                        if (!realmOk) " • Cần ${fert.minRealm.displayName}" else "",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (!realmOk) jade.cinnabar else jade.coinGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TownBeveledActionButton(
                        text = "x5",
                        tone = if (can5) WuxiaBevelTone.BRASS_GOLD else WuxiaBevelTone.STONE,
                        enabled = can5,
                        onClick = { onBuyFertilizer(fert.id, 5) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                    )
                    TownBeveledActionButton(
                        text = if (realmOk) "Mua" else "Khóa",
                        tone = if (can1) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                        enabled = can1,
                        onClick = { onBuyFertilizer(fert.id, 1) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                        modifier = Modifier.testTag("buy_fert_${fert.id}")
                    )
                }
            }
        }
    }
}
