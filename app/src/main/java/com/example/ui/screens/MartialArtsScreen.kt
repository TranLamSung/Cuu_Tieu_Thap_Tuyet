package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upgrade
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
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
import com.example.ui.components.RarityBadge
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.floor

/**
 * Tab 1 [Tàng Kinh] — GDD v2.0 §6:
 * 1. Công Pháp Bản Mệnh duy nhất (`Cửu Tiêu Thập Tuyệt Quyết`, tiến hóa 10 bậc cực khó)
 * 2. Đài Tự Động Treo (10 cấp, 1–3 ô treo, nạp/rút quỹ Đồng trừ dần, EXP x10 mỗi cấp 100 -> 100 Tỷ)
 * 3. Truyền Thừa Viên Mãn & Kho Bí Tịch
 * - Không cuộn dọc cấp độ tab (dùng BoxWithConstraints co giãn khít 1 màn hình)
 * - 100% góc cạnh vuông vức 0.dp (RectangleShape)
 */
@Composable
fun MartialArtsScreen(
    state: GameState,
    stats: ComputedStats,
    onMountPedestalManual: (String, Int?) -> Unit,
    onUnmountPedestalManual: (String) -> Unit,
    onDepositPedestalFund: (Long) -> Unit,
    onWithdrawPedestalFund: () -> Unit,
    onUpgradePedestal: () -> Unit,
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
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 540.dp
        val isUltraTight = availH < 475.dp
        val isTight = availH < 560.dp

        val outerVertPad = if (isUltraTight) 3.dp else 5.dp
        val sectionGap = if (isUltraTight) 4.dp else if (isTight) 5.dp else 7.dp
        val headerGap = if (isUltraTight) 1.5.dp else 2.5.dp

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
                    } else {
                        "Chưa thức tỉnh"
                    },
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                CoreBanMenhCard(
                    state = state,
                    coreActive = coreActive,
                    compact = isTight,
                    ultraCompact = isUltraTight,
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
                    trailing = "Cấp ${state.pedestalLevel}/${GameCatalog.MAX_PEDESTAL_LEVEL} • ${hungIds.size}/${pedestalDef.maxSlots} Ô",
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

            // ==================== 3. TRUYỀN THỪA & KHO BÍ TỊCH ====================
            Column(modifier = Modifier.fillMaxWidth()) {
                CompactMartialSectionHeader(
                    title = "Truyền Thừa & Tàng Thư",
                    trailing = "${permSummary.masteredArtIds.size}/${GameCatalog.martialArts.size} Viên Mãn",
                    compact = isTight
                )
                Spacer(Modifier.height(headerGap))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PermanentAttributesSummaryBar(
                        summary = permSummary,
                        compact = isTight,
                        onClick = { showHeritageDialog = true },
                        modifier = Modifier.weight(1.65f)
                    )
                    OwnedLibraryActionCard(
                        ownedCount = state.ownedMartialArts.size,
                        compact = isTight,
                        onClick = { showLibraryDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showCoreEvolutionDialog) {
        CoreBanMenhEvolutionDialog(
            state = state,
            coreActive = coreActive,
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

@Composable
private fun CompactMartialSectionHeader(
    title: String,
    trailing: String,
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
                    .width(2.5.dp)
                    .height(if (compact) 11.dp else 13.dp)
                    .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 12.sp else 13.sp,
                    lineHeight = 15.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontSize = if (compact) 9.4.sp else 10.sp,
                lineHeight = 13.sp
            ),
            color = jade.accentText,
            maxLines = 1
        )
    }
}

// ==================== 1. CÔNG PHÁP BẢN MỆNH ====================

@Composable
private fun CoreBanMenhCard(
    state: GameState,
    coreActive: Boolean,
    compact: Boolean,
    ultraCompact: Boolean,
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
    val accent = if (coreActive) jade.coinGold else jade.inkMuted
    val outerBorder = when {
        coreActive && evoPreview.canUpgrade -> jade.coinGold
        coreActive -> jade.coinGold.copy(alpha = 0.72f)
        else -> jade.borderSubtle
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    if (coreActive) {
                        listOf(jade.cardElevated, jade.cardBottom)
                    } else {
                        listOf(jade.progressTrack.copy(alpha = 0.72f), MaterialTheme.colorScheme.surface)
                    }
                ),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = outerBorder,
                innerColor = outerBorder.copy(alpha = 0.25f),
                cornerAccentColor = accent,
                outerWidth = if (coreActive) 1.15.dp else 0.85.dp,
                inset = 2.dp,
                cornerLength = 5.dp
            )
            .clickable(role = Role.Button, onClick = onOpenDetail)
            .padding(horizontal = 9.dp, vertical = if (ultraCompact) 5.dp else if (compact) 6.dp else 7.5.dp)
            .testTag("core_ban_menh_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 3.dp else 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = if (coreActive) Icons.Filled.AutoAwesome else Icons.Filled.Lock,
                    contentDescription = "Cửu Tiêu Thập Tuyệt Quyết",
                    tint = accent,
                    modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = coreDef.name,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 12.2.sp else 13.sp,
                                lineHeight = 15.sp
                            ),
                            color = if (coreActive) jade.coinGold else jade.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (coreActive) {
                            RarityBadge(rarity = coreDef.rarity)
                        }
                    }
                    Text(
                        text = if (coreActive) {
                            buildStatSummary(
                                stats = coreDef.statBonus,
                                cycleYield = coreDef.baseCycleYield,
                                hpRegen = coreDef.hpRegenBonus,
                                stamRegen = coreDef.staminaRegenBonus
                            )
                        } else {
                            "Nhập môn Thanh Vân Võ Quán để thức tỉnh Bản Mệnh"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 8.6.sp else 9.2.sp,
                            lineHeight = 12.sp
                        ),
                        color = if (coreActive) jade.accentText else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (coreActive) {
                    val metCount = evoPreview.conditions.count { it.met }
                    Surface(
                        color = when {
                            evoPreview.isMaxTier -> jade.coinGold.copy(alpha = 0.18f)
                            evoPreview.canUpgrade -> jade.coinGold.copy(alpha = 0.22f)
                            else -> jade.progressTrack
                        },
                        shape = RectangleShape,
                        border = BorderStroke(
                            0.9.dp,
                            when {
                                evoPreview.isMaxTier || evoPreview.canUpgrade -> jade.coinGold
                                else -> jade.borderBright.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .clickable(onClick = onOpenDetail)
                            .testTag("upgrade_core_martial_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (!evoPreview.isMaxTier) {
                                Icon(
                                    imageVector = Icons.Filled.Upgrade,
                                    contentDescription = "Tiến hóa Bản Mệnh",
                                    tint = if (evoPreview.canUpgrade) jade.coinGold else jade.accentText,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = when {
                                    evoPreview.isMaxTier -> "Thập Tuyệt"
                                    evoPreview.canUpgrade -> "Tiến Hóa B.${evoPreview.nextTier}"
                                    else -> "B.${evoPreview.nextTier} ($metCount/4)"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.2.sp
                                ),
                                color = if (evoPreview.canUpgrade || evoPreview.isMaxTier) jade.coinGold else jade.accentText,
                                maxLines = 1
                            )
                        }
                    }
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
    onWithdrawFund: () -> Unit,
    onOpenUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val fundWhole = floor(state.pedestalFundCopper).toLong()
    val hasHung = hungIds.isNotEmpty()
    val isRunning = hasHung && state.pedestalFundCopper > 0.0
    val upgradeCheck = remember(state.pedestalLevel, state.majorRealm, state.totalCopper) {
        GameFormulas.pedestalUpgradeCheck(state)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(jade.cardElevated, MaterialTheme.colorScheme.surface)),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.78f),
                innerColor = jade.borderBright.copy(alpha = 0.25f),
                cornerAccentColor = if (isRunning) jade.glowEnd else jade.accentText,
                outerWidth = 1.1.dp,
                inset = 2.5.dp,
                cornerLength = 6.dp
            )
            .padding(horizontal = 9.dp, vertical = if (ultraCompact) 5.dp else if (compact) 6.dp else 8.dp)
            .testTag("auto_pedestal_card")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 4.dp else if (compact) 5.dp else 6.dp)
        ) {
            // Top bar: Pedestal Name + Rate/Cost + Upgrade Button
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
                                fontSize = if (compact) 12.5.sp else 13.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    when {
                                        isRunning -> jade.statusSuccess.copy(alpha = 0.16f)
                                        hasHung -> jade.statusDanger.copy(alpha = 0.14f)
                                        else -> jade.progressTrack
                                    },
                                    RectangleShape
                                )
                                .border(
                                    0.7.dp,
                                    when {
                                        isRunning -> jade.statusSuccess
                                        hasHung -> jade.statusDanger
                                        else -> jade.borderSubtle
                                    },
                                    RectangleShape
                                )
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = when {
                                    isRunning -> "Đang vận"
                                    hasHung -> "Cạn quỹ"
                                    else -> "Chờ treo"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.4.sp
                                ),
                                color = when {
                                    isRunning -> jade.statusSuccess
                                    hasHung -> jade.statusDanger
                                    else -> jade.inkMuted
                                }
                            )
                        }
                    }
                    Text(
                        text = "+${GameFormulas.formatXpValue(stats.pedestalExpPerSec)} EXP/s nền • -${GameFormulas.formatCurrencyCompact(pedestalDef.costPerSecCopper.toLong())}/s/ô",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 8.8.sp else 9.4.sp,
                            lineHeight = 12.sp
                        ),
                        color = jade.accentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(6.dp))
                Surface(
                    color = if (upgradeCheck.first) jade.coinGold.copy(alpha = 0.18f) else jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(
                        0.9.dp,
                        if (upgradeCheck.first) jade.coinGold else jade.borderBright.copy(alpha = 0.48f)
                    ),
                    modifier = Modifier
                        .clickable(onClick = onOpenUpgrade)
                        .testTag("upgrade_pedestal_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Upgrade,
                            contentDescription = "Nâng cấp Đài",
                            tint = if (upgradeCheck.first) jade.coinGold else jade.accentText,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (state.pedestalLevel >= GameCatalog.MAX_PEDESTAL_LEVEL) {
                                "Đỉnh Cấp"
                            } else {
                                "Nâng Đài"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            ),
                            color = if (upgradeCheck.first) jade.coinGold else jade.accentText,
                            maxLines = 1
                        )
                    }
                }
            }

            // Fund Bar: Quỹ Đài + Quick Deposit/Withdraw
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(jade.softSky.copy(alpha = 0.40f), RectangleShape)
                    .border(0.75.dp, jade.borderBright.copy(alpha = 0.35f), RectangleShape)
                    .padding(horizontal = 7.dp, vertical = if (ultraCompact) 3.5.dp else 4.5.dp),
                verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 3.dp else 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quỹ Đài: ${GameFormulas.formatCurrencyCompact(fundWhole)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 10.sp else 10.8.sp
                        ),
                        color = if (fundWhole > 0L) jade.coinGold else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val activeBurnSec = hungIds.size * pedestalDef.costPerSecCopper
                    val burnHint = if (activeBurnSec > 0.0 && fundWhole > 0L) {
                        "~${GameFormulas.formatDuration(state.pedestalFundCopper / activeBurnSec)}"
                    } else if (activeBurnSec > 0.0) {
                        "-${GameFormulas.formatCurrencyCompact(activeBurnSec.toLong())}/s"
                    } else {
                        "Chưa tốn Đồng"
                    }
                    Text(
                        text = burnHint,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = if (compact) 8.8.sp else 9.4.sp
                        ),
                        color = jade.inkMuted,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PedestalFundChip(
                        label = "+1 Bạc",
                        enabled = state.totalCopper >= 1_000L,
                        accentColor = jade.accentText,
                        onClick = { onDepositFund(1_000L) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("deposit_pedestal_1s")
                    )
                    PedestalFundChip(
                        label = "+10 Bạc",
                        enabled = state.totalCopper >= 10_000L,
                        accentColor = jade.accentText,
                        onClick = { onDepositFund(10_000L) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("deposit_pedestal_10s")
                    )
                    PedestalFundChip(
                        label = "+1 Vàng",
                        enabled = state.totalCopper >= 1_000_000L,
                        accentColor = jade.coinGold,
                        onClick = { onDepositFund(1_000_000L) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("deposit_pedestal_1g")
                    )
                    PedestalFundChip(
                        label = "Rút Quỹ",
                        enabled = fundWhole > 0L,
                        accentColor = jade.statusGold,
                        onClick = onWithdrawFund,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("withdraw_pedestal_fund")
                    )
                }
            }

            // 3 Hanging Slots (Lv1-3 -> 1, Lv4-7 -> 2, Lv8-10 -> 3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (ultraCompact) 3.5.dp else if (compact) 4.5.dp else 5.5.dp)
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
                        artId = artId,
                        state = state,
                        stats = stats,
                        compact = compact,
                        ultraCompact = ultraCompact,
                        onClick = { onClickSlot(slotIndex) },
                        onUnmount = { if (artId != null) onUnmountSlot(artId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("pedestal_slot_$slotIndex")
                    )
                }
            }
        }
    }
}

@Composable
private fun PedestalFundChip(
    label: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .height(27.dp)
            .background(
                if (enabled) accentColor.copy(alpha = if (jade.isDark) 0.16f else 0.10f)
                else jade.progressTrack.copy(alpha = 0.55f),
                RectangleShape
            )
            .border(
                0.8.dp,
                if (enabled) accentColor.copy(alpha = 0.72f) else jade.borderSubtle,
                RectangleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.4.sp
            ),
            color = if (enabled) accentColor else jade.inkMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun PedestalHangingSlotCard(
    slotIndex: Int,
    isUnlocked: Boolean,
    unlockReqLevel: Int,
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

    if (!isUnlocked) {
        Row(
            modifier = modifier
                .background(jade.progressTrack.copy(alpha = 0.45f), RectangleShape)
                .border(0.8.dp, jade.borderSubtle, RectangleShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Ô treo bị khóa",
                tint = jade.inkMuted,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Ô Treo ${slotIndex + 1} • Mở khóa khi Đài đạt Cấp $unlockReqLevel",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = if (compact) 10.sp else 10.8.sp
                ),
                color = jade.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    if (artId == null) {
        Row(
            modifier = modifier
                .background(jade.progressTrack.copy(alpha = 0.62f), RectangleShape)
                .border(0.85.dp, jade.borderBright.copy(alpha = 0.42f), RectangleShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Chọn bí tịch treo lên Đài",
                tint = jade.accentText,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Ô Treo ${slotIndex + 1} (Trống) — Chạm để treo Bí Tịch",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 10.2.sp else 11.sp
                ),
                color = jade.accentText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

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

    Column(
        modifier = modifier
            .background(jade.cardElevated, RectangleShape)
            .border(1.dp, def.rarity.color.copy(alpha = 0.68f), RectangleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (ultraCompact) 3.5.dp else 4.5.dp),
        verticalArrangement = Arrangement.SpaceBetween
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
                        fontSize = 8.8.sp
                    ),
                    color = jade.statusSuccess,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .background(jade.progressTrack, RectangleShape)
                        .border(0.7.dp, jade.borderBright.copy(alpha = 0.5f), RectangleShape)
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
                lineHeight = 11.sp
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

// ==================== 3. TRUYỀN THỪA & KHO BÍ TỊCH ====================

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
    val hasCompletedSet = summary.completedSetIds.isNotEmpty()
    val badges = remember(summary) { buildPermanentStatBadges(summary) }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .background(
                if (hasAnyBonus) jade.cardElevated else jade.progressTrack.copy(alpha = 0.60f),
                RectangleShape
            )
            .ancientDoubleFrame(
                outerColor = if (hasAnyBonus) jade.coinGold.copy(alpha = 0.78f) else jade.borderBright.copy(alpha = 0.42f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = if (hasAnyBonus) jade.coinGold else jade.borderBright,
                outerWidth = 1.05.dp,
                inset = 2.5.dp,
                cornerLength = 5.dp
            )
            .semantics {
                contentDescription = "Tổng thuộc tính vĩnh viễn, ${summary.completedSetIds.size} trên ${GameCatalog.martialSets.size} bộ đủ. Chạm để xem chi tiết."
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (compact) 5.dp else 6.dp)
            .testTag("permanent_stats_summary_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Khắc Cốt (${summary.completedSetIds.size}/${GameCatalog.martialSets.size} Bộ)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.sp else 11.8.sp,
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
                            fontSize = if (compact) 9.sp else 9.6.sp,
                            lineHeight = 12.sp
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
                        badges.take(3).forEach { badgeText ->
                            Box(
                                modifier = Modifier
                                    .background(jade.softSky.copy(alpha = 0.65f), RectangleShape)
                                    .border(0.6.dp, jade.borderBright.copy(alpha = 0.50f), RectangleShape)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 8.2.sp,
                                        lineHeight = 11.sp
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
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (hasCompletedSet) jade.coinGold else jade.inkMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun OwnedLibraryActionCard(
    ownedCount: Int,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .background(jade.cardElevated, RectangleShape)
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.65f),
                innerColor = jade.borderBright.copy(alpha = 0.22f),
                cornerAccentColor = jade.accentText,
                outerWidth = 1.05.dp,
                inset = 2.5.dp,
                cornerLength = 5.dp
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (compact) 5.dp else 6.dp)
            .testTag("owned_manuals_library_button")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = "Kho Bí Tịch",
                tint = jade.accentText,
                modifier = Modifier.size(17.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Kho Bí Tịch",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 11.sp else 11.8.sp,
                        lineHeight = 14.sp
                    ),
                    color = jade.accentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$ownedCount quyển",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = if (compact) 9.sp else 9.6.sp,
                        lineHeight = 12.sp
                    ),
                    color = jade.inkMuted,
                    maxLines = 1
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
    if (cycleYield != null) parts += "Chu thiên +${GameFormulas.formatDecimal(cycleYield, 1)}"
    if (stats.lucDao > 0.0) parts += "LĐ +${GameFormulas.formatStatValue(stats.lucDao)}"
    if (stats.thePhach > 0.0) parts += "TPh +${GameFormulas.formatStatValue(stats.thePhach)}"
    if (stats.thanPhap > 0.0) parts += "TP +${GameFormulas.formatStatValue(stats.thanPhap)}"
    if (stats.canCo > 0.0) parts += "CC +${GameFormulas.formatStatValue(stats.canCo)}"
    if (stats.ngoTinh > 0.0) parts += "NT +${GameFormulas.formatStatValue(stats.ngoTinh)}"
    if (maxHp > 0) parts += "HP +${maxHp.toInt()}"
    if (maxStam > 0) parts += "TL +${maxStam.toInt()}"
    if (hpRegen > 0) parts += "Hồi HP +${GameFormulas.formatDecimal(hpRegen, 2)}/s"
    if (stamRegen > 0) parts += "Hồi TL +${GameFormulas.formatDecimal(stamRegen, 2)}/s"
    return parts.joinToString(" • ")
}
