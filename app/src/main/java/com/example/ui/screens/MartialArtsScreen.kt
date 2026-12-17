package com.example.ui.screens

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.ui.components.CopperCoinIcon
import com.example.ui.components.GoldIngotIcon
import com.example.ui.components.InlineCurrencyWithIcons
import com.example.ui.components.SilverIngotIcon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MartialArtDef
import com.example.model.PedestalLevelDef
import com.example.model.PermanentMasterySummary
import com.example.model.StatBlock
import com.example.ui.components.AncientBoneRelicIcon
import com.example.ui.components.MedallionBookAddIcon
import com.example.ui.components.OpenScriptureBookIcon
import com.example.ui.components.RarityBadge
import com.example.ui.components.RarityItemIconBox
import com.example.ui.components.ScrollRollerRod
import com.example.ui.components.WuxiaItemCategory
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.pressScale
import com.example.ui.components.thapTuyetShimmer
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.RarityThapTuyet
import com.example.ui.theme.RarityThapTuyetGold
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlinx.coroutines.delay
import kotlin.math.floor

/**
 * Tab 1 [Tàng Kinh] — Thủy Mặc Cổ Phong & Giấy Tuyên Chỉ:
 * 1. Công Pháp Bản Mệnh dạng cuộn trục ngang với ấn triện đỏ & nút Thức Tỉnh / Tiến Hóa
 * 2. Đài Tự Động Treo 10 cấp: nạp/rút quỹ 4 nút nổi khối, 3 ô treo (viền nét đứt ô mở, ổ khóa ô đóng)
 * 3. Truyền Thừa & Tàng Thư: 2 thẻ ngang cân đối (Khắc Cốt & Kho Bí Tịch)
 */
@Composable
fun MartialArtsScreen(
    state: GameState,
    stats: ComputedStats,
    onMountPedestalManual: (String, Int?) -> Unit,
    onUnmountPedestalManual: (String) -> Unit,
    onDepositPedestalFund: (Long) -> Unit,
    onWithdrawPedestalFund: (Long) -> Unit,
    onUpgradePedestal: () -> Unit,
    onAwakenCoreMartial: () -> Unit = {},
    onUpgradeCoreMartial: () -> Unit,
    onGoToManualShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickingSlotIndex by remember { mutableStateOf<Int?>(null) }
    var showCoreEvolutionDialog by remember { mutableStateOf(false) }
    var showPedestalUpgradeDialog by remember { mutableStateOf(false) }
    var showLibraryDialog by remember { mutableStateOf(false) }
    var showHeritageDialog by remember { mutableStateOf(false) }

    val coreActive = remember(
        state.hasCompletedKhaiMach,
        state.hasJoinedSect,
        state.coreMartialTier,
        state.coreMartialMasteryXp
    ) { GameFormulas.isCoreBanMenhActive(state) }

    val pedestalDef = remember(state.pedestalLevel) {
        GameCatalog.pedestalLevelDef(state.pedestalLevel)
    }
    val hungIds = remember(
        state.pedestalLevel,
        state.pedestalHungManualIds,
        state.ownedMartialArts,
        state.coreMartialMasteryXp,
        coreActive
    ) { GameFormulas.normalizedHungManualIds(state) }

    val permSummary = stats.permanentMasterySummary

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 560.dp
        val isUltraTight = availH < 485.dp
        val isTight = availH < 565.dp

        val outerVertPad = if (isUltraTight) 4.dp else 6.dp
        val sectionGap = if (isUltraTight) 5.dp else if (isTight) 6.dp else 8.dp
        val headerGap = if (isUltraTight) 2.dp else 3.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = outerVertPad),
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {
            // ==================== 1. CÔNG PHÁP BẢN MỆNH ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Công Pháp Bản Mệnh",
                    trailing = if (coreActive) {
                        "Bậc ${state.coreMartialTier}/${GameCatalog.MAX_CORE_MARTIAL_TIER}"
                    } else null,
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                CoreBanMenhScrollCard(
                    state = state,
                    coreActive = coreActive,
                    compact = isTight,
                    ultraCompact = isUltraTight,
                    onAwaken = onAwakenCoreMartial,
                    onOpenDetail = { showCoreEvolutionDialog = true }
                )
            }

            // ==================== 2. ĐÀI TỰ ĐỘNG TREO ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                CompactMartialSectionHeader(
                    title = "Đài Tự Động Treo",
                    trailing = null,
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                AutoPedestalCard(
                    state = state,
                    stats = stats,
                    pedestalDef = pedestalDef,
                    hungIds = hungIds,
                    compact = isTight,
                    ultraCompact = isUltraTight,
                    onClickSlot = { slotIndex ->
                        if (slotIndex < pedestalDef.maxSlots) {
                            pickingSlotIndex = slotIndex
                        } else {
                            showPedestalUpgradeDialog = true
                        }
                    },
                    onUnmountSlot = onUnmountPedestalManual,
                    onDepositFund = onDepositPedestalFund,
                    onWithdrawFund = onWithdrawPedestalFund,
                    onOpenUpgrade = { showPedestalUpgradeDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // ==================== 3. TRUYỀN THỪA & TÀNG THƯ ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Truyền Thừa & Tàng Thư",
                    trailing = "${permSummary.masteredArtIds.size}/${GameCatalog.martialArts.size} Viên Mãn",
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PermanentAttributesSummaryBar(
                        summary = permSummary,
                        compact = isTight,
                        onClick = { showHeritageDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    OwnedLibraryActionCard(
                        ownedCount = state.ownedMartialArts.size,
                        masteredCount = permSummary.masteredArtIds.size,
                        totalCatalogCount = GameCatalog.martialArts.size,
                        compact = isTight,
                        onClick = { showLibraryDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }

    if (showCoreEvolutionDialog) {
        CoreBanMenhEvolutionDialog(
            state = state,
            coreActive = coreActive,
            onAwakenCoreMartial = onAwakenCoreMartial,
            onUpgradeCoreMartial = onUpgradeCoreMartial,
            onMountToPedestal = { onMountPedestalManual(GameCatalog.CORE_MARTIAL_ID, null) },
            onDismiss = { showCoreEvolutionDialog = false }
        )
    }

    if (showPedestalUpgradeDialog) {
        PedestalUpgradeDialog(
            state = state,
            onUpgradePedestal = onUpgradePedestal,
            onDismiss = { showPedestalUpgradeDialog = false }
        )
    }

    pickingSlotIndex?.let { slotIdx ->
        PedestalManualPickerPopup(
            slotIndex = slotIdx,
            state = state,
            stats = stats,
            hungIds = hungIds,
            onSelectManual = { artId ->
                val replaceIdx = if (slotIdx < hungIds.size) slotIdx else null
                onMountPedestalManual(artId, replaceIdx)
                pickingSlotIndex = null
            },
            onUnmountManual = { artId ->
                onUnmountPedestalManual(artId)
                pickingSlotIndex = null
            },
            onGoToShop = {
                pickingSlotIndex = null
                onGoToManualShop()
            },
            onDismiss = { pickingSlotIndex = null }
        )
    }

    if (showLibraryDialog) {
        OwnedManualsLibraryPopup(
            state = state,
            hungIds = hungIds,
            onMountManual = { artId ->
                onMountPedestalManual(artId, null)
            },
            onUnmountManual = onUnmountPedestalManual,
            onGoToShop = {
                showLibraryDialog = false
                onGoToManualShop()
            },
            onDismiss = { showLibraryDialog = false }
        )
    }

    if (showHeritageDialog) {
        MartialHeritageSetsDialog(
            state = state,
            permSummary = permSummary,
            onDismiss = { showHeritageDialog = false }
        )
    }
}

// ==================== SHARED PHYSICAL 3D BEVELED BUTTON & SEAL ====================

internal enum class WuxiaBevelTone {
    CINNABAR,
    BRASS_GOLD,
    STONE,
    PINE_JADE
}

@Composable
internal fun WuxiaBeveledButton(
    text: String,
    tone: WuxiaBevelTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dimmedWhenDisabled: Boolean = true,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    fontSize: Float = 10.5f,
    contentPadding: PaddingValues = PaddingValues(horizontal = 9.dp, vertical = 5.dp),
    customContent: (@Composable RowScope.(Color) -> Unit)? = null
) {
    val jade = JadeTheme.colors
    val isDark = jade.isDark
    val interactionSource = remember { MutableInteractionSource() }

    val (topColor, bottomColor, bevelColor, textColor, borderColor) = when (tone) {
        WuxiaBevelTone.CINNABAR -> listOf(
            Color(0xFFC94936),
            Color(0xFFA72C1E),
            Color(0xFF70180F),
            Color(0xFFFFFBF2),
            Color(0xFFE0B46C).copy(alpha = 0.55f)
        )
        WuxiaBevelTone.BRASS_GOLD -> listOf(
            Color(0xFFECD69B),
            Color(0xFFC5A059),
            Color(0xFF8B6A2B),
            Color(0xFF2B200E),
            Color(0xFF8B6A2B).copy(alpha = 0.72f)
        )
        WuxiaBevelTone.STONE -> if (isDark) {
            listOf(
                Color(0xFF213F4C),
                Color(0xFF172F3A),
                Color(0xFF0D1D24),
                Color(0xFFDCEBF0),
                Color(0xFF4FB3BF).copy(alpha = 0.45f)
            )
        } else {
            listOf(
                Color(0xFFEFEADF),
                Color(0xFFDCD3C0),
                Color(0xFFA89C84),
                Color(0xFF2F2D27),
                Color(0xFF9E9279).copy(alpha = 0.72f)
            )
        }
        WuxiaBevelTone.PINE_JADE -> listOf(
            Color(0xFF276258),
            Color(0xFF1E4D45),
            Color(0xFF102E29),
            Color(0xFFFAF6EC),
            Color(0xFFC5A059).copy(alpha = 0.65f)
        )
    }

    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .pressScale(interactionSource, enabled = true)
            .alpha(if (!enabled && dimmedWhenDisabled) 0.78f else 1f)
            .shadow(2.dp, shape, ambientColor = Color.Black.copy(alpha = 0.16f), spotColor = Color.Black.copy(alpha = 0.18f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(0.85.dp, borderColor, shape)
            .drawBehind {
                // Physical 3D bottom lip bevel
                val lipH = 2.dp.toPx()
                drawRect(
                    color = bevelColor,
                    topLeft = Offset(0f, size.height - lipH),
                    size = Size(size.width, lipH)
                )
                // Delicate top specular highlight
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(2.dp.toPx(), 1.dp.toPx()),
                    end = Offset(size.width - 2.dp.toPx(), 1.dp.toPx()),
                    strokeWidth = 0.8.dp.toPx()
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = textColor),
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (customContent != null) {
                customContent(textColor)
            } else {
                if (leadingIcon != null) {
                    leadingIcon(textColor)
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = fontSize.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun CinnabarSealStamp(
    text: String,
    sealColor: Color,
    modifier: Modifier = Modifier,
    isUltimate: Boolean = (sealColor == RarityThapTuyet)
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (isUltimate) {
                    Modifier
                        .background(Brush.horizontalGradient(listOf(RarityThapTuyet, Color(0xFF822727))))
                        .border(1.dp, RarityThapTuyetGold.copy(alpha = 0.90f), shape)
                        .thapTuyetShimmer(enabled = true, cornerRadius = 4.dp)
                } else {
                    Modifier
                        .background(sealColor)
                        .border(0.9.dp, Color(0xFFFFE4C4).copy(alpha = 0.65f), shape)
                }
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.2.sp,
                letterSpacing = 0.2.sp
            ),
            color = if (isUltimate) RarityThapTuyetGold else Color(0xFFFFFBF2),
            maxLines = 1
        )
    }
}

@Composable
private fun CompactMartialSectionHeader(
    title: String,
    trailing: String?,
    compact: Boolean
) {
    val jade = JadeTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (compact) 0.5.dp else 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(if (compact) 12.dp else 14.dp)
                    .background(jade.accentText, RoundedCornerShape(1.dp))
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = WuxiaDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 12.5.sp else 13.8.sp,
                    lineHeight = 16.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = if (compact) 9.4.sp else 10.sp,
                    lineHeight = 13.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = jade.inkMuted,
                maxLines = 1
            )
        }
    }
}

// ==================== 1. CÔNG PHÁP BẢN MỆNH (CUỘN TRỤC NGANG) ====================

@Composable
private fun CoreBanMenhScrollCard(
    state: GameState,
    coreActive: Boolean,
    compact: Boolean,
    ultraCompact: Boolean,
    onAwaken: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val jade = JadeTheme.colors
    val coreDef = remember(state.coreMartialTier) {
        GameCatalog.coreMartialDefForTier(state.coreMartialTier)
    }
    val stage = remember(state.coreMartialMasteryXp) {
        GameFormulas.masteryStage(state.coreMartialMasteryXp)
    }
    val evoPreview = remember(
        state.majorRealm,
        state.subRealm,
        state.coreMartialTier,
        state.ownedMartialArts,
        state.coreMartialMasteryXp,
        state.baseStats,
        state.consumables,
        state.totalCopper
    ) {
        GameFormulas.coreMartialUpgradePreview(state)
    }

    val scrollBg = if (jade.isDark) {
        Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFCF8EE), Color(0xFFF3ECE0)))
    }
    val innerWellBg = if (jade.isDark) {
        jade.progressTrack.copy(alpha = 0.55f)
    } else {
        Color(0xFFEFE9DA).copy(alpha = 0.85f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .testTag("core_ban_menh_card"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Pine-Jade & Gold Scroll Roller
        ScrollRollerRod(
            isDark = jade.isDark,
            modifier = Modifier
                .width(12.dp)
                .fillMaxHeight()
        )

        // Center Parchment Scroll Sheet
        val isCoreUltimate = coreActive && coreDef.rarity.isUltimate
        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(3.dp),
                    ambientColor = jade.cardShadow.copy(alpha = 0.10f),
                    spotColor = jade.cardShadow.copy(alpha = 0.12f)
                )
                .background(scrollBg, RoundedCornerShape(3.dp))
                .ancientDoubleFrame(
                    outerColor = when {
                        isCoreUltimate -> RarityThapTuyet
                        coreActive -> jade.brassGold
                        else -> jade.borderBright.copy(alpha = 0.85f)
                    },
                    innerColor = if (isCoreUltimate) RarityThapTuyetGold.copy(alpha = 0.42f) else jade.borderBright.copy(alpha = 0.25f),
                    cornerAccentColor = if (isCoreUltimate) RarityThapTuyetGold else jade.brassGold,
                    outerWidth = if (isCoreUltimate) 1.25.dp else 1.05.dp,
                    inset = 3.dp,
                    cornerLength = 6.dp,
                    cornerRadius = 3.dp
                )
                .thapTuyetShimmer(enabled = isCoreUltimate, cornerRadius = 3.dp)
                .clickable(role = Role.Button, onClick = onOpenDetail)
                .padding(horizontal = 10.dp, vertical = if (ultraCompact) 6.dp else if (compact) 7.dp else 8.5.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 4.dp else 5.5.dp)) {
                // Header row: Name + Red Seal "Nhất Phẩm" + Right status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = coreDef.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (compact) 13.sp else 14.sp,
                                    lineHeight = 17.sp
                                ),
                                color = if (isCoreUltimate) {
                                    if (jade.isDark) RarityThapTuyetGold else RarityThapTuyet
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            CinnabarSealStamp(
                                text = coreDef.rarity.displayName,
                                sealColor = if (coreActive && coreDef.rarity.tier > 1) coreDef.rarity.color else jade.cinnabar,
                                isUltimate = isCoreUltimate
                            )
                        }
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = "Công Pháp Bản Mệnh • Bậc ${state.coreMartialTier}/${GameCatalog.MAX_CORE_MARTIAL_TIER}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 9.4.sp else 10.sp,
                                lineHeight = 13.sp
                            ),
                            color = jade.inkMuted,
                            maxLines = 1
                        )
                    }

                    Spacer(Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        if (!coreActive) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Chưa thức tỉnh",
                                tint = jade.inkMuted,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = if (coreActive) "Đã thức tỉnh" else "Chưa thức tỉnh",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 9.5.sp
                            ),
                            color = if (coreActive) jade.statusSuccess else jade.inkMuted,
                            maxLines = 1
                        )
                    }
                }

                // Inner Stat Well + Right Action CTA
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(5.dp))
                        .background(innerWellBg)
                        .border(0.75.dp, jade.borderBright.copy(alpha = 0.25f), RoundedCornerShape(5.dp))
                        .padding(horizontal = 8.dp, vertical = if (ultraCompact) 5.dp else 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.5.dp)
                    ) {
                        Text(
                            text = "✦ +${GameFormulas.formatStatValue(coreDef.baseCycleYield)} Chu thiên • +${GameFormulas.formatStatValue(coreDef.statBonus.lucDao)} LĐ • +${GameFormulas.formatStatValue(coreDef.statBonus.thePhach)} TPh",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = if (compact) 8.8.sp else 9.4.sp,
                                lineHeight = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "⚡ +${GameFormulas.formatStatValue(coreDef.statBonus.thanPhap)} TP • +${GameFormulas.formatStatValue(coreDef.statBonus.canCo)} CC • +${GameFormulas.formatStatValue(coreDef.statBonus.ngoTinh)} NT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = if (compact) 8.8.sp else 9.4.sp,
                                lineHeight = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = jade.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    if (!coreActive) {
                        val awakenFont = if (compact) 9.8f else 10.4f
                        val entryFeeLabel = GameFormulas.formatCurrencyCompact(GameCatalog.SECT_ENTRY_FEE_COPPER)
                        val entrySilver = GameCatalog.SECT_ENTRY_FEE_COPPER / 1_000L
                        WuxiaBeveledButton(
                            text = "Thức Tỉnh ($entryFeeLabel)",
                            tone = WuxiaBevelTone.CINNABAR,
                            fontSize = awakenFont,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = if (ultraCompact) 6.dp else 7.dp),
                            onClick = onAwaken,
                            modifier = Modifier
                                .testTag("awaken_core_martial_button")
                                .semantics { contentDescription = "Thức Tỉnh ($entryFeeLabel)" },
                            customContent = { tint ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Thức Tỉnh ($entrySilver",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = awakenFont.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = tint,
                                        maxLines = 1
                                    )
                                    SilverIngotIcon(size = 11.5.dp)
                                    Text(
                                        text = ")",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = awakenFont.sp
                                        ),
                                        color = tint,
                                        maxLines = 1
                                    )
                                }
                            }
                        )
                    } else {
                        val metCount = evoPreview.conditions.count { it.met }
                        WuxiaBeveledButton(
                            text = when {
                                evoPreview.isMaxTier -> "Thập Tuyệt"
                                evoPreview.canUpgrade -> "Tiến Hóa B.${evoPreview.nextTier}"
                                else -> "B.${evoPreview.nextTier} ($metCount/4)"
                            },
                            tone = if (evoPreview.canUpgrade || evoPreview.isMaxTier) {
                                WuxiaBevelTone.BRASS_GOLD
                            } else {
                                WuxiaBevelTone.STONE
                            },
                            fontSize = if (compact) 9.6f else 10.2f,
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                            onClick = onOpenDetail,
                            modifier = Modifier.testTag("upgrade_core_martial_button")
                        )
                    }
                }

                if (coreActive) {
                    MasteryStageProgressBar(
                        progress = stage.progressInTier,
                        accentColor = coreDef.rarity.color,
                        stageLabel = stage.label,
                        valueLabel = "${GameFormulas.formatXpValue(state.coreMartialMasteryXp)} / ${GameFormulas.formatXpValue(stage.nextThresholdXp)}",
                        height = if (ultraCompact) 14.dp else if (compact) 15.dp else 16.dp
                    )
                }
            }
        }

        // Right Pine-Jade & Gold Scroll Roller
        ScrollRollerRod(
            isDark = jade.isDark,
            modifier = Modifier
                .width(12.dp)
                .fillMaxHeight()
        )
    }
}

// ==================== 2. ĐÀI TỰ ĐỘNG TREO ====================

@Composable
private fun AutoPedestalCard(
    state: GameState,
    stats: ComputedStats,
    pedestalDef: PedestalLevelDef,
    hungIds: List<String>,
    compact: Boolean,
    ultraCompact: Boolean,
    onClickSlot: (Int) -> Unit,
    onUnmountSlot: (String) -> Unit,
    onDepositFund: (Long) -> Unit,
    onWithdrawFund: (Long) -> Unit,
    onOpenUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val fundWhole = floor(state.pedestalFundCopper).toLong()
    val hasHung = hungIds.isNotEmpty()
    val isRunning = hasHung && state.pedestalFundCopper > 0.0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.5.dp,
                shape = JadeCardShape,
                ambientColor = jade.cardShadow.copy(alpha = 0.08f),
                spotColor = jade.cardShadow.copy(alpha = 0.10f)
            )
            .clip(JadeCardShape)
            .background(
                Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
            )
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.80f),
                innerColor = jade.borderBright.copy(alpha = 0.25f),
                cornerAccentColor = if (isRunning) jade.accentText else jade.brassGold,
                outerWidth = 1.1.dp,
                inset = 3.dp,
                cornerLength = 7.dp,
                cornerRadius = 8.dp
            )
            .padding(horizontal = 10.dp, vertical = if (ultraCompact) 6.dp else if (compact) 7.dp else 9.dp)
            .testTag("auto_pedestal_card")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 5.dp else if (compact) 6.dp else 7.dp)
        ) {
            // Top bar: Pedestal Name + Rate/Cost + Gold "Nâng Đài" Button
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
                        Text(
                            text = pedestalDef.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 13.sp else 14.sp,
                                lineHeight = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "Cấp ${state.pedestalLevel}/${GameCatalog.MAX_PEDESTAL_LEVEL} • ${hungIds.size}/${pedestalDef.maxSlots} Ô",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = if (compact) 9.4.sp else 10.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = jade.inkMuted,
                            maxLines = 1
                        )
                        if (hasHung) {
                            val pillColor = if (isRunning) jade.statusSuccess else jade.statusDanger
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(pillColor.copy(alpha = 0.14f))
                                    .border(0.7.dp, pillColor, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (isRunning) "Đang vận" else "Cạn quỹ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.2.sp
                                    ),
                                    color = pillColor
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val rateFont = if (compact) 9.2f else 9.8f
                        Text(
                            text = "+${GameFormulas.formatXpValue(stats.pedestalExpPerSec)} EXP/s nền •",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = rateFont.sp,
                                lineHeight = 13.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = jade.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        InlineCurrencyWithIcons(
                            totalCopper = pedestalDef.costPerSecCopper.toLong(),
                            textColor = jade.inkMuted,
                            iconSize = 10.dp,
                            fontSize = rateFont,
                            fontWeight = FontWeight.Normal,
                            spacedBy = 2.dp,
                            prefix = "-",
                            suffix = "/s/ô"
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))
                WuxiaBeveledButton(
                    text = if (state.pedestalLevel >= GameCatalog.MAX_PEDESTAL_LEVEL) "Đỉnh Cấp" else "Nâng Đài",
                    tone = WuxiaBevelTone.BRASS_GOLD,
                    leadingIcon = { iconTint ->
                        Icon(
                            imageVector = Icons.Filled.Upgrade,
                            contentDescription = "Nâng cấp Đài",
                            tint = iconTint,
                            modifier = Modifier.size(13.dp)
                        )
                    },
                    fontSize = if (compact) 9.8f else 10.5f,
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.5.dp),
                    onClick = onOpenUpgrade,
                    modifier = Modifier.testTag("upgrade_pedestal_button")
                )
            }

            
// Fund Bar: Nhập số tiền, chọn loại tiền, nạp/rút
var fundAmountText by remember { mutableStateOf("1") }
var useGoldCurrency by remember { mutableStateOf(false) }
var confirmGoldArmed by remember { mutableStateOf(false) }

LaunchedEffect(confirmGoldArmed) {
    if (confirmGoldArmed) {
        delay(3_500L)
        confirmGoldArmed = false
    }
}

val currencyUnit = if (useGoldCurrency) 1_000_000L else 1_000L
val amountCopper = fundAmountText.toLongOrNull()
    ?.takeIf { it > 0L && it <= Long.MAX_VALUE / currencyUnit }
    ?.times(currencyUnit)

val fundGoldWhole = fundWhole / 1_000_000L
val fundSilverWhole = (fundWhole % 1_000_000L) / 1_000L
val fundCopperRemainder = fundWhole % 1_000L

Column(
    modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(6.dp))
        .background(
            if (jade.isDark) jade.progressTrack.copy(alpha = 0.45f)
            else Color(0xFFF1ECE0)
        )
        .border(
            0.75.dp,
            jade.borderBright.copy(alpha = 0.28f),
            RoundedCornerShape(6.dp)
        )
        .padding(horizontal = 8.dp, vertical = if (ultraCompact) 4.5.dp else 6.dp),
    verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 4.dp else 5.5.dp)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
    verticalArrangement = Arrangement.spacedBy(2.dp)
) {
    Text(
        text = "Quỹ Đài",
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 9.sp else 9.5.sp
        ),
        color = jade.inkMuted,
        maxLines = 1
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Số vàng
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            GoldIngotIcon(size = 12.dp)

            Text(
                text = GameFormulas.formatCompactGold(fundGoldWhole),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 10.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = jade.coinGold
            )
        }

        // Số bạc
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SilverIngotIcon(size = 12.dp)

            Text(
                text = fundSilverWhole.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 10.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Đồng lẻ, chỉ hiện khi có
        if (fundCopperRemainder > 0L) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "$fundCopperRemainder đồng"
                }
            ) {
                CopperCoinIcon(size = 11.dp)
                Text(
                    text = fundCopperRemainder.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 9.5.sp else 10.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = jade.coinCopper,
                    maxLines = 1
                )
            }
        }
    }
}

        val activeBurnSec = hungIds.size * pedestalDef.costPerSecCopper
        val burnFont = if (compact) 9f else 9.6f
        when {
            activeBurnSec > 0.0 && fundWhole > 0L -> {
                Text(
                    text = "~${GameFormulas.formatDuration(state.pedestalFundCopper / activeBurnSec)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = burnFont.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = jade.inkMuted,
                    maxLines = 1
                )
            }
            activeBurnSec > 0.0 -> {
                InlineCurrencyWithIcons(
                    totalCopper = activeBurnSec.toLong(),
                    textColor = jade.inkMuted,
                    iconSize = 10.dp,
                    fontSize = burnFont,
                    fontWeight = FontWeight.Normal,
                    spacedBy = 2.dp,
                    prefix = "-",
                    showPerSecSuffix = true
                )
            }
            else -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Chưa tốn Đồng"
                    }
                ) {
                    Text(
                        text = "Chưa tốn",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = burnFont.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = jade.inkMuted,
                        maxLines = 1
                    )
                    CopperCoinIcon(size = 10.dp)
                }
            }
        }
    }


    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Ô nhập số tiền
        BasicTextField(
            value = fundAmountText,
            onValueChange = {
                if (it.length <= 12 && it.all { ch -> ch.isDigit() }) {
                    fundAmountText = it
                    confirmGoldArmed = false
                }
            },
            modifier = Modifier
                .weight(1.25f)
                .clip(RoundedCornerShape(4.dp))
                .background(jade.cardElevated)
                .border(0.8.dp, jade.borderBright, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = if (ultraCompact) 7.dp else 9.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (fundAmountText.isEmpty()) {
                        Text(
                            "Số tiền",
                            color = jade.inkMuted,
                            fontSize = 11.sp
                        )
                    }
                    innerTextField()
                }
            }
        )

        // Chọn bạc hoặc vàng (chỉ hiển thị icon)
        WuxiaBeveledButton(
            text = if (useGoldCurrency) "Vàng" else "Bạc",
            tone = if (useGoldCurrency) {
                WuxiaBevelTone.BRASS_GOLD
            } else {
                WuxiaBevelTone.STONE
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
            onClick = {
                useGoldCurrency = !useGoldCurrency
                confirmGoldArmed = false
            },
            modifier = Modifier
                .weight(0.55f)
                .testTag("pedestal_currency_selector")
                .semantics {
                    contentDescription = if (useGoldCurrency) "Đơn vị nạp quỹ: Vàng" else "Đơn vị nạp quỹ: Bạc"
                },
            customContent = {
                if (useGoldCurrency) {
                    GoldIngotIcon(size = 16.dp)
                } else {
                    SilverIngotIcon(size = 16.dp)
                }
            }
        )

        // Nhập tiền vào quỹ
        WuxiaBeveledButton(
            text = if (confirmGoldArmed) "Xác nhận" else "Nhập",
            tone = if (confirmGoldArmed) {
                WuxiaBevelTone.CINNABAR
            } else {
                WuxiaBevelTone.PINE_JADE
            },
            enabled = amountCopper != null && state.totalCopper >= amountCopper,
            dimmedWhenDisabled = false,
            fontSize = 9.5f,
            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 7.dp),
            onClick = {
                val amount = amountCopper ?: return@WuxiaBeveledButton

                if (useGoldCurrency && amount >= 1_000_000L && !confirmGoldArmed) {
                    confirmGoldArmed = true
                } else {
                    confirmGoldArmed = false
                    onDepositFund(amount)
                }
            },
            modifier = Modifier
                .weight(0.85f)
                .testTag("deposit_pedestal_amount")
        )

        // Rút tiền khỏi quỹ
        WuxiaBeveledButton(
    text = "Rút hết",
    tone = WuxiaBevelTone.CINNABAR,
    enabled = fundWhole > 0L,
    dimmedWhenDisabled = false,
    fontSize = 9.5f,
    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 7.dp),
    onClick = {
        confirmGoldArmed = false
        onWithdrawFund(fundWhole)
    },
    modifier = Modifier
        .weight(0.85f)
        .testTag("withdraw_pedestal_amount")
)
    }
}

            

            // 3 Hanging Slots (Lv1-3 -> 1, Lv4-7 -> 2, Lv8-10 -> 3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 4.dp else if (compact) 5.dp else 6.dp)
            ) {
                for (slotIndex in 0 until GameCatalog.MAX_PEDESTAL_SLOTS) {
                    val isUnlocked = slotIndex < pedestalDef.maxSlots
                    val artId = if (isUnlocked) hungIds.getOrNull(slotIndex) else null
                    val unlockReqLevel = when (slotIndex) {
                        0 -> 1
                        1 -> 4
                        else -> 8
                    }
                    PedestalHangingSlotCard(
                        slotIndex = slotIndex,
                        isUnlocked = isUnlocked,
                        unlockReqLevel = unlockReqLevel,
                        pedestalDef = pedestalDef,
                        artId = artId,
                        state = state,
                        stats = stats,
                        compact = compact,
                        ultraCompact = ultraCompact,
                        onClick = { onClickSlot(slotIndex) },
                        onUnmount = { if (artId != null) onUnmountSlot(artId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(
    when {
        !isUnlocked -> 0.42f
        artId == null -> 1.25f
        else -> 1f
    }
)
                            .testTag("pedestal_slot_$slotIndex")
                    )
                }
            }
        }
    }
}

@Composable
private fun PedestalHangingSlotCard(
    slotIndex: Int,
    isUnlocked: Boolean,
    unlockReqLevel: Int,
    pedestalDef: PedestalLevelDef,
    artId: String?,
    state: GameState,
    stats: ComputedStats,
    compact: Boolean,
    ultraCompact: Boolean,
    onClick: () -> Unit,
    onUnmount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val slotShape = RoundedCornerShape(6.dp)

    
if (!isUnlocked) {
    // Compact Locked Slot — thanh khóa ngang
    Box(
        modifier = modifier
            .clip(slotShape)
            .background(
                if (jade.isDark)
                    jade.progressTrack.copy(alpha = 0.42f)
                else
                    Color(0xFFECE6D8)
            )
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.35f),
                innerColor = jade.borderBright.copy(alpha = 0.14f),
                cornerAccentColor = jade.inkMuted.copy(alpha = 0.45f),
                outerWidth = 0.8.dp,
                inset = 2.5.dp,
                cornerLength = 5.dp,
                cornerRadius = 6.dp
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = 12.dp,
                vertical = if (ultraCompact) 3.dp else 5.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Ô treo bị khóa",
                tint = jade.inkMuted.copy(alpha = 0.75f),
                modifier = Modifier.size(
                    if (ultraCompact) 13.dp else 15.dp
                )
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = "Mở khóa khi Đài đạt Cấp $unlockReqLevel",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = if (compact) 9.5.sp else 10.sp
                ),
                color = jade.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    return
}


    if (artId == null) {
        // Open Empty Slot — Dashed pine-jade border + centered medallion book-plus icon
        val dashColor = jade.accentText.copy(alpha = 0.72f)
        val expMult = GameFormulas.formatDecimal((pedestalDef.expPerSec / 15.0).coerceAtLeast(1.0), 1)
        Box(
            modifier = modifier
                .clip(slotShape)
                .background(if (jade.isDark) jade.softSky.copy(alpha = 0.28f) else Color(0xFFF6F2E6))
                .drawBehind {
                    val rPx = 6.dp.toPx()
                    val strokeW = 1.25.dp.toPx()
                    drawRoundRect(
                        color = dashColor,
                        topLeft = Offset(strokeW / 2f, strokeW / 2f),
                        size = Size(size.width - strokeW, size.height - strokeW),
                        cornerRadius = CornerRadius(rPx, rPx),
                        style = Stroke(
                            width = strokeW,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    )
                }
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = if (ultraCompact) 4.dp else 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 2.dp else 4.dp)
            ) {
                MedallionBookAddIcon(
                    jadeColor = jade.accentText,
                    goldColor = jade.brassGold,
                    size = if (ultraCompact) 32.dp else if (compact) 38.dp else 44.dp
                )
                Text(
                    text = "Chạm để treo Bí Tịch",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 10.8.sp else 11.6.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "EXP x$expMult",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = if (compact) 9.sp else 9.6.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = jade.inkMuted,
                    maxLines = 1
                )
            }
        }
        return
    }

    // Occupied Slot — Rarity border + icon + stats + progress bar + Tháo button
    val def: MartialArtDef? = if (artId == GameCatalog.CORE_MARTIAL_ID) {
        GameCatalog.coreMartialDefForTier(state.coreMartialTier)
    } else {
        GameCatalog.martialArtById(artId)
    }
    val xp = if (artId == GameCatalog.CORE_MARTIAL_ID) {
        state.coreMartialMasteryXp
    } else {
        state.ownedMartialArts[artId]?.masteryXp ?: 0.0
    }
    if (def == null) return

    val stage = GameFormulas.masteryStage(xp)
    val expRate = GameFormulas.pedestalExpPerSecForManual(state.pedestalLevel, def.rarity, stats.total)

    val isSlotUltimate = def.rarity.isUltimate
    Row(
        modifier = modifier
            .clip(slotShape)
            .background(jade.cardElevated)
            .then(
                if (isSlotUltimate) {
                    Modifier
                        .border(
                            1.15.dp,
                            Brush.linearGradient(listOf(RarityThapTuyet, RarityThapTuyetGold)),
                            slotShape
                        )
                        .thapTuyetShimmer(enabled = true, cornerRadius = 6.dp)
                } else {
                    Modifier.border(1.dp, def.rarity.color.copy(alpha = 0.68f), slotShape)
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (ultraCompact) 4.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        RarityItemIconBox(
            category = WuxiaItemCategory.MANUAL,
            rarityColor = def.rarity.color,
            size = if (ultraCompact) 32.dp else 36.dp,
            isUltimate = isSlotUltimate
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.2.sp else 12.sp,
                            lineHeight = 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    RarityBadge(rarity = def.rarity)
                }

                Spacer(Modifier.width(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "+${GameFormulas.formatXpValue(expRate)}/s",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.8.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = jade.statusSuccess,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(jade.progressTrack)
                            .border(0.7.dp, jade.borderBright.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .clickable(onClick = onUnmount)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                            .testTag("unmount_slot_$slotIndex")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Tháo bí tịch",
                                tint = jade.inkMuted,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "Tháo",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = jade.inkMuted
                            )
                        }
                    }
                }
            }

            Text(
                text = buildStatSummary(
                    stats = def.statBonus,
                    cycleYield = null,
                    hpRegen = def.hpRegenBonus,
                    stamRegen = def.staminaRegenBonus
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = if (compact) 8.4.sp else 9.sp,
                    lineHeight = 11.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = jade.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            MasteryStageProgressBar(
                progress = stage.progressInTier,
                accentColor = def.rarity.color,
                stageLabel = "${stage.label}/10",
                valueLabel = "${GameFormulas.formatXpValue(xp)} / ${GameFormulas.formatXpValue(stage.nextThresholdXp)}",
                height = if (ultraCompact) 13.dp else if (compact) 14.dp else 15.dp
            )
        }
    }
}

// ==================== 3. TRUYỀN THỪA & TÀNG THƯ ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PermanentAttributesSummaryBar(
    summary: PermanentMasterySummary,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val hasAnyBonus = summary.masteredArtIds.isNotEmpty() || summary.completedSetIds.isNotEmpty()
    val badges = remember(summary) { buildPermanentStatBadges(summary) }
    val setRatio = (summary.completedSetIds.size.toFloat() / GameCatalog.martialSets.size.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(1.5.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.06f))
            .clip(JadeCardShape)
            .background(if (hasAnyBonus) jade.cardElevated else jade.cardBottom)
            .ancientDoubleFrame(
                outerColor = if (hasAnyBonus) jade.coinGold.copy(alpha = 0.85f) else jade.borderBright.copy(alpha = 0.60f),
                innerColor = jade.borderBright.copy(alpha = 0.20f),
                cornerAccentColor = if (hasAnyBonus) jade.coinGold else jade.brassGold,
                outerWidth = 1.dp,
                inset = 2.5.dp,
                cornerLength = 5.dp,
                cornerRadius = 8.dp
            )
            .semantics {
                contentDescription = "Tổng thuộc tính vĩnh viễn, ${summary.completedSetIds.size} trên ${GameCatalog.martialSets.size} bộ đủ. Chạm để xem chi tiết."
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = if (compact) 6.dp else 7.5.dp)
            .testTag("permanent_stats_summary_bar")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                AncientBoneRelicIcon(
                    tint = if (hasAnyBonus) jade.coinGold else jade.inkMuted,
                    fillTint = if (hasAnyBonus) jade.coinGold.copy(alpha = 0.16f) else jade.progressTrack,
                    size = if (compact) 22.dp else 24.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.5.dp)
                ) {
                    Text(
                        text = "Khắc Cốt (${summary.completedSetIds.size}/${GameCatalog.martialSets.size} Bộ)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.2.sp else 12.sp,
                            lineHeight = 14.sp
                        ),
                        color = if (hasAnyBonus) jade.coinGold else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!hasAnyBonus || badges.isEmpty()) {
                        Text(
                            text = "Cấp 10 Viên Mãn khắc cốt vĩnh viễn",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (compact) 8.6.sp else 9.2.sp,
                                lineHeight = 11.sp
                            ),
                            color = jade.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            maxLines = 1
                        ) {
                            badges.take(2).forEach { badgeText ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(jade.softSky.copy(alpha = 0.72f))
                                        .border(0.6.dp, jade.accentText.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 8.sp,
                                            lineHeight = 10.sp
                                        ),
                                        color = jade.accentText,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Slim bottom progress track matching mockup
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(jade.progressTrack)
            ) {
                if (setRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(setRatio.coerceAtLeast(0.06f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(jade.coinGold)
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnedLibraryActionCard(
    ownedCount: Int,
    masteredCount: Int,
    totalCatalogCount: Int,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(1.5.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.06f))
            .clip(JadeCardShape)
            .background(jade.cardElevated)
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.65f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = jade.accentText,
                outerWidth = 1.dp,
                inset = 2.5.dp,
                cornerLength = 5.dp,
                cornerRadius = 8.dp
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = if (compact) 6.dp else 7.5.dp)
            .testTag("owned_manuals_library_button")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OpenScriptureBookIcon(
                tint = jade.accentText,
                pageTint = jade.softSky,
                size = if (compact) 23.dp else 26.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kho Bí Tịch",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.4.sp else 12.2.sp,
                            lineHeight = 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Text(
                    text = "$ownedCount quyển • $masteredCount/$totalCatalogCount Viên Mãn",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = if (compact) 8.8.sp else 9.4.sp,
                        lineHeight = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = jade.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun buildStatSummary(
    stats: StatBlock,
    cycleYield: Double? = null,
    hpRegen: Double = 0.0,
    stamRegen: Double = 0.0,
    maxHp: Double = 0.0,
    maxStam: Double = 0.0
): String {
    val parts = mutableListOf<String>()
    if (cycleYield != null) parts += "Chu thiên +${GameFormulas.formatStatValue(cycleYield)}"
    if (stats.lucDao > 0.0) parts += "LĐ +${GameFormulas.formatStatValue(stats.lucDao)}"
    if (stats.thePhach > 0.0) parts += "TPh +${GameFormulas.formatStatValue(stats.thePhach)}"
    if (stats.thanPhap > 0.0) parts += "TP +${GameFormulas.formatStatValue(stats.thanPhap)}"
    if (stats.canCo > 0.0) parts += "CC +${GameFormulas.formatStatValue(stats.canCo)}"
    if (stats.ngoTinh > 0.0) parts += "NT +${GameFormulas.formatStatValue(stats.ngoTinh)}"
    if (maxHp > 0) parts += "HP +${GameFormulas.formatCompactInt(maxHp)}"
    if (maxStam > 0) parts += "TL +${GameFormulas.formatCompactInt(maxStam)}"
    if (hpRegen > 0) parts += "Hồi HP +${GameFormulas.formatRegenRate(hpRegen)}/s"
    if (stamRegen > 0) parts += "Hồi TL +${GameFormulas.formatRegenRate(stamRegen)}/s"
    return parts.joinToString(" • ")
}
