package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComputedStats
import com.example.model.CourtyardActivity
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.RealmResourceType
import com.example.model.SubRealm
import com.example.ui.components.ActionQiIcon
import com.example.ui.components.RichCurrencyText
import com.example.ui.components.BreakthroughSealIcon
import com.example.ui.components.RegionSealDiamond
import com.example.ui.components.ScrollRollerRod
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.formatClassicalRealmTitle
import com.example.ui.components.pressScale
import com.example.ui.components.primaryCultivationActionLabel
import com.example.ui.theme.InternalForceStart
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.QiBloodEnd
import com.example.ui.theme.QiBloodStart
import com.example.ui.theme.TransformForceStart
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import com.example.viewmodel.FloatingGain
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Tab 3 [Tiểu Viện] — Thủy Mặc Cổ Phong & Giấy Tuyên Chỉ (vừa khít 1 màn hình, không cuộn dọc):
 * 1. Khung Thiền Định & Tích Lũy Trung Tâm: Vòng Bát Quái Chu Thiên đỏ chu sa quanh bồ đoàn thiền định,
 *    nhãn trạng thái đuôi én bên trái, nút nâng cấp Tiểu Viện vàng đồng bên phải, tên cảnh giới Serif đỏ.
 * 2. Hàng 3 nút chức năng Tiểu Viện: Bếp Lửa (Vàng đồng) | Giường Nghỉ (Xanh tùng) | Đang Ngồi / Rèn Luyện.
 * 3. Thanh Đột Phá dạng cuộn trục ngang phía trên Bottom Nav.
 */
@Composable
fun HomeScreen(
    state: GameState,
    stats: ComputedStats,
    floatingGains: List<FloatingGain>,
    onToggleBedRest: () -> Unit,
    onToggleMeditationMat: () -> Unit,
    onCookRecipe: (String) -> Unit,
    onGoToMarket: () -> Unit,
    onBreakthroughClick: () -> Unit,
    onUpgradeEstate: () -> Unit,
    onToggleAutoSustain: (Boolean) -> Unit,
    onUseConsumable: (String) -> Unit = {},
    onUseConsumableBatch: (String, Int) -> Unit = { _, _ -> },
    onUseFood: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    var showEstateDialog by remember { mutableStateOf(false) }
    var showKitchenDialog by remember { mutableStateOf(false) }
    var showConsumablesDialog by remember { mutableStateOf(false) }
    val ownedPills = remember(state.consumables) {
        state.consumables.entries.mapNotNull { (id, qty) ->
            if (qty <= 0) null else GameCatalog.consumableById(id)?.let { it to qty }
        }
    }
    val ownedFoods = remember(state.foods) {
        state.foods.entries.mapNotNull { (id, qty) ->
            if (qty <= 0) null else GameCatalog.foodById(id)?.let { it to qty }
        }
    }
    val totalBagCount = remember(ownedPills, ownedFoods) {
        ownedPills.sumOf { it.second } + ownedFoods.sumOf { it.second }
    }
    val resType = state.activeResourceType
    val isLocked = resType == RealmResourceType.LOCKED
    val cycleProgress = (state.cycleElapsedSec / stats.chuThienDurationSec)
        .toFloat()
        .coerceIn(0f, 1f)
    val preview = GameFormulas.breakthroughPreview(state)
    val thapTuyetPreview = if (state.majorRealm != MajorRealm.PHAM_TRAN && state.subRealm == SubRealm.TRONG_9) {
        GameFormulas.thapTuyetBreakthroughPreview(state)
    } else null

    val hungIds = GameFormulas.normalizedHungManualIds(state)
    val mainArtId = hungIds.firstOrNull { it != GameCatalog.CORE_MARTIAL_ID }
        ?: state.ownedMartialArts.keys.firstOrNull()
    val mainArtDef = mainArtId?.let { GameCatalog.martialArtById(it) }
    val mainArtMasteryLabel = mainArtId
        ?.let { state.ownedMartialArts[it]?.masteryXp }
        ?.let { xp -> formatMasteryStageInParens(GameFormulas.masteryStage(xp).label) }
    val techniqueLine = when {
        GameFormulas.isCoreBanMenhActive(state) -> {
            val coreDef = GameCatalog.coreMartialDefForTier(state.coreMartialTier)
            val coreStage = formatMasteryStageInParens(GameFormulas.masteryStage(state.coreMartialMasteryXp).label)
            "Bản Mệnh: ${coreDef.name} Bậc ${state.coreMartialTier} ($coreStage)"
        }
        mainArtDef != null && mainArtMasteryLabel != null ->
            "Bí tịch: ${mainArtDef.name} ($mainArtMasteryLabel)"
        mainArtDef != null ->
            "Bí tịch: ${mainArtDef.name}"
        else ->
            "Bí tịch: Chưa lĩnh hội bí tịch"
    }

    val realmTitle = remember(state.majorRealm, state.subRealm) {
        formatClassicalRealmTitle(state.majorRealm, state.subRealm)
    }

    val cultivatorDrawable = if (jade.isDark) {
        R.drawable.img_cultivator_meditate_1796657519602
    } else {
        R.drawable.img_cultivator_ink_light_1796694716548
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val availH = if (maxHeight != Dp.Infinity) maxHeight else 540.dp
        val isUltraTight = availH < 465.dp
        val isTight = availH < 535.dp
        val vertPad = if (isUltraTight) 4.dp else 7.dp
        val sectionGap = if (isUltraTight) 6.dp else if (isTight) 7.dp else 9.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .padding(horizontal = 12.dp, vertical = vertPad),
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {
            // ==================== 1. KHUNG THIỀN ĐỊNH & TÍCH LŨY TRUNG TÂM ====================
            CultivatorRingStage(
                state = state,
                resType = resType,
                isLocked = isLocked,
                cycleProgress = if (state.isCultivating) cycleProgress else 0f,
                realmTitle = realmTitle,
                techniqueLine = techniqueLine,
                cultivatorDrawable = cultivatorDrawable,
                floatingGains = floatingGains,
                compact = isTight,
                bagCount = totalBagCount,
                onBagClick = { showConsumablesDialog = true },
                onEstateClick = { showEstateDialog = true },
                onToggleAutoSustain = onToggleAutoSustain,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            // ==================== 2. HÀNG 3 NÚT CHỨC NĂNG TIỂU VIỆN ====================
            val hitQiCap = state.majorRealm == MajorRealm.PHAM_TRAN &&
                state.cultivationProgress >= GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
            val isRestingBed = state.courtyardActivity == CourtyardActivity.RESTING_ON_BED
            val isMeditatingMat = state.courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT

            val canCookAny = !state.isDeceased && GameCatalog.cookingRecipes.any { r ->
                state.estateLevel >= r.minEstateLevel &&
                    state.majorRealm.order >= r.minRealm.order &&
                    r.ingredients.all { (id, qty) ->
                        ((state.rawIngredients[id] ?: 0) + (state.crops[id] ?: 0) + (state.consumables[id] ?: 0)) >= qty
                    }
            }
            val bedMult = GameFormulas.bedRestHpMultiplier(state.estateLevel)
            val matLabel = when {
                state.isDeceased -> "Tọa Hóa"
                isMeditatingMat -> "Đang Ngồi"
                state.majorRealm == MajorRealm.PHAM_TRAN && state.hasJoinedSect && !state.hasCompletedKhaiMach -> "Luyện Thể"
                else -> primaryCultivationActionLabel(state.majorRealm)
            }
            val matSubtitle = when {
                !state.hasJoinedSect -> "Cần nhập môn"
                isMeditatingMat -> "Chạm dừng"
                hitQiCap -> "Đạt 999"
                else -> "Chạm hành công"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Nút 1: Bếp Lửa (Vàng đồng cổ)
                CourtyardStationCardButton(
                    title = "Bếp Lửa",
                    subtitle = if (canCookAny) "Sẵn sàng" else "Nấu ăn",
                    style = if (state.isStarving) {
                        CourtyardStationStyle.CINNABAR_ALERT
                    } else {
                        CourtyardStationStyle.BRASS_GOLD
                    },
                    isHighlighted = canCookAny || state.isStarving,
                    enabled = !state.isDeceased,
                    compact = isTight,
                    icon = { tint ->
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Bếp Lửa Nấu Ăn",
                            tint = tint,
                            modifier = Modifier.size(if (isTight) 17.dp else 19.dp)
                        )
                    },
                    onClick = { showKitchenDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("kitchen_fire_button")
                )

                // Nút 2: Giường Nghỉ (Xanh ngọc bích trầm)
                CourtyardStationCardButton(
                    title = if (isRestingBed) "Đang Nghỉ" else "Giường Nghỉ",
                    subtitle = "Hồi x${GameFormulas.formatDecimal(bedMult, 1)}",
                    style = CourtyardStationStyle.PINE_JADE,
                    isHighlighted = isRestingBed,
                    enabled = !state.isDeceased,
                    compact = isTight,
                    icon = { tint ->
                        Icon(
                            imageVector = Icons.Filled.Bed,
                            contentDescription = "Giường Nghỉ Ngơi",
                            tint = tint,
                            modifier = Modifier.size(if (isTight) 17.dp else 19.dp)
                        )
                    },
                    onClick = onToggleBedRest,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("bed_rest_button")
                )

                // Nút 3: Đang Ngồi / Rèn Luyện (Giấy sáng viền xanh tùng khi đang thiền, giấy trầm khi dừng)
                CourtyardStationCardButton(
                    title = matLabel,
                    subtitle = matSubtitle,
                    style = if (isMeditatingMat) {
                        CourtyardStationStyle.IVORY_JADE_ACTIVE
                    } else {
                        CourtyardStationStyle.STONE_PAUSED
                    },
                    isHighlighted = isMeditatingMat,
                    enabled = !state.isDeceased,
                    dimmed = !state.hasJoinedSect || hitQiCap || state.isDeceased,
                    compact = isTight,
                    icon = { tint ->
                        ActionQiIcon(
                            majorRealm = state.majorRealm,
                            tint = tint,
                            size = if (isTight) 17.dp else 19.dp
                        )
                    },
                    onClick = onToggleMeditationMat,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("cultivate_button")
                )
            }

            // ==================== 3. THANH ĐỘT PHÁ (CUỘN TRỤC NGANG) ====================
            val isReadyBreakthrough = !state.isDeceased &&
                ((preview.canBreakthrough && !state.isPeakPartOne) || (thapTuyetPreview?.canBreakthrough == true))
            val breakthroughTitle = when {
                state.isDeceased -> "Đã Tọa Hóa"
                thapTuyetPreview?.canBreakthrough == true -> "Đột Phá • Thập Tuyệt"
                state.isPeakPartOne -> "Viên Mãn"
                isLocked -> stringResource(R.string.action_breakthrough)
                else -> "${stringResource(R.string.action_breakthrough)} • ${GameFormulas.formatResourceAmount(resType, preview.currentAmount)}/${GameFormulas.formatCompactInt(preview.requiredAmount)}"
            }
            val breakthroughSubtitle = when {
                state.isDeceased -> "Thọ nguyên đã cạn"
                isReadyBreakthrough || state.isPeakPartOne -> "Đủ điều kiện • Chạm để Đột Phá"
                !state.hasJoinedSect -> "Rèn 10/10 Căn Cốt • Nộp ${GameFormulas.formatCurrencyCompact(GameCatalog.SECT_ENTRY_FEE_COPPER)} vào Võ Quán"
                isLocked -> "Luyện Bát Đoạn Cẩm Tầng 10 & Khai Mạch"
                else -> "Chạm xem điều kiện"
            }

            BreakthroughScrollBanner(
                title = breakthroughTitle,
                subtitle = breakthroughSubtitle,
                isReady = isReadyBreakthrough,
                isPeak = state.isPeakPartOne,
                isDeceased = state.isDeceased,
                compact = isTight,
                onClick = onBreakthroughClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("breakthrough_button")
            )
        }
    }

    if (showEstateDialog) {
        EstateUpgradeDialog(
            state = state,
            onUpgrade = onUpgradeEstate,
            onDismiss = { showEstateDialog = false }
        )
    }

    if (showKitchenDialog) {
        KitchenCookingDialog(
            state = state,
            onCookRecipe = onCookRecipe,
            onGoToMarket = onGoToMarket,
            onDismiss = { showKitchenDialog = false }
        )
    }

    if (showConsumablesDialog) {
        ConsumablesBagDialog(
            state = state,
            ownedPills = ownedPills,
            ownedFoods = ownedFoods,
            onUseConsumable = onUseConsumable,
            onUseConsumableBatch = onUseConsumableBatch,
            onUseFood = onUseFood,
            onDismiss = { showConsumablesDialog = false }
        )
    }
}

private enum class CourtyardStationStyle {
    BRASS_GOLD,
    CINNABAR_ALERT,
    PINE_JADE,
    IVORY_JADE_ACTIVE,
    STONE_PAUSED
}

private data class StationVisualTokens(
    val bgBrush: Brush,
    val outerBorder: Color,
    val bevelColor: Color,
    val titleColor: Color,
    val subColor: Color
)

@Composable
private fun CourtyardStationCardButton(
    title: String,
    subtitle: String,
    style: CourtyardStationStyle,
    isHighlighted: Boolean,
    enabled: Boolean,
    compact: Boolean,
    dimmed: Boolean = false,
    icon: @Composable (Color) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val interactionSource = remember { MutableInteractionSource() }

    val tokens = when (style) {
        CourtyardStationStyle.BRASS_GOLD -> StationVisualTokens(
            bgBrush = Brush.verticalGradient(listOf(Color(0xFFEBD397), Color(0xFFC5A059))),
            outerBorder = Color(0xFF8B6A2B),
            bevelColor = Color(0xFF7D5D22),
            titleColor = Color(0xFF2B200E),
            subColor = Color(0xFF4F3B1B)
        )
        CourtyardStationStyle.CINNABAR_ALERT -> StationVisualTokens(
            bgBrush = Brush.verticalGradient(listOf(Color(0xFFC94936), Color(0xFFA72C1E))),
            outerBorder = Color(0xFFE0B46C),
            bevelColor = Color(0xFF70180F),
            titleColor = Color(0xFFFFFBF2),
            subColor = Color(0xFFFFE4C4)
        )
        CourtyardStationStyle.PINE_JADE -> StationVisualTokens(
            bgBrush = Brush.verticalGradient(listOf(Color(0xFF286459), Color(0xFF1E4D45))),
            outerBorder = if (isHighlighted) jade.brassGold else Color(0xFF143630),
            bevelColor = Color(0xFF102E29),
            titleColor = Color(0xFFFAF6EC),
            subColor = Color(0xFFD5E7DF)
        )
        CourtyardStationStyle.IVORY_JADE_ACTIVE -> StationVisualTokens(
            bgBrush = if (jade.isDark) {
                Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFFFFDF7), Color(0xFFF3EFE2)))
            },
            outerBorder = jade.pineNavSurface,
            bevelColor = jade.pineNavSurface.copy(alpha = 0.85f),
            titleColor = jade.pineNavSurface,
            subColor = jade.inkMuted
        )
        CourtyardStationStyle.STONE_PAUSED -> StationVisualTokens(
            bgBrush = if (jade.isDark) {
                Brush.verticalGradient(listOf(jade.progressTrack, jade.cardBottom))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFF6F1E4), Color(0xFFE8E0CE)))
            },
            outerBorder = jade.borderBright.copy(alpha = 0.50f),
            bevelColor = Color(0xFFB5AA93),
            titleColor = MaterialTheme.colorScheme.onSurface,
            subColor = jade.inkMuted
        )
    }

    val cardShape = JadeCardShape
    val strokeColor = tokens.outerBorder
    val bottomLip = tokens.bevelColor
    val fgColor = tokens.titleColor
    val fgSubColor = tokens.subColor

    Box(
        modifier = modifier
            .pressScale(interactionSource, enabled = enabled)
            .alpha(if (dimmed && !isHighlighted) 0.78f else 1f)
            .shadow(
                elevation = if (isHighlighted) 3.dp else 1.5.dp,
                shape = cardShape,
                ambientColor = jade.cardShadow.copy(alpha = 0.14f)
            )
            .clip(cardShape)
            .background(tokens.bgBrush)
            .drawBehind {
                val lipH = 2.2.dp.toPx()
                drawRect(
                    color = bottomLip,
                    topLeft = Offset(0f, size.height - lipH),
                    size = Size(size.width, lipH)
                )
            }
            .ancientDoubleFrame(
                outerColor = strokeColor,
                innerColor = strokeColor.copy(alpha = 0.25f),
                cornerAccentColor = if (style == CourtyardStationStyle.IVORY_JADE_ACTIVE) jade.brassGold else strokeColor,
                outerWidth = if (style == CourtyardStationStyle.IVORY_JADE_ACTIVE) 1.6.dp else 1.dp,
                inset = 2.5.dp,
                cornerLength = 5.dp,
                cornerRadius = 8.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = fgColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(
                horizontal = 6.dp,
                vertical = if (compact) 6.dp else 8.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 2.dp)
        ) {
            icon(fgColor)
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.4.sp else 12.2.sp,
                    lineHeight = 14.sp
                ),
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "($subtitle)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = if (compact) 8.8.sp else 9.5.sp,
                    lineHeight = 11.5.sp
                ),
                color = fgSubColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BreakthroughScrollBanner(
    title: String,
    subtitle: String,
    isReady: Boolean,
    isPeak: Boolean,
    isDeceased: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val interactionSource = remember { MutableInteractionSource() }

    val scrollBg = when {
        isReady -> Brush.verticalGradient(listOf(Color(0xFFC94936), Color(0xFFA72C1E)))
        jade.isDark -> Brush.verticalGradient(listOf(jade.cardElevated, jade.cardBottom))
        else -> Brush.verticalGradient(listOf(Color(0xFFFCF8EE), Color(0xFFF1E9D6)))
    }
    val titleColor = when {
        isReady -> Color(0xFFFFFBF2)
        isPeak -> jade.coinGold
        isDeceased -> jade.inkMuted
        else -> jade.cinnabar
    }
    val subColor = when {
        isReady -> Color(0xFFFFE7C8)
        else -> jade.inkMuted
    }
    val borderTint = when {
        isReady -> jade.brassGold
        else -> jade.brassGold.copy(alpha = 0.78f)
    }

    Row(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .pressScale(interactionSource, enabled = !isDeceased)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = titleColor),
                role = Role.Button,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ScrollRollerRod(
            isDark = jade.isDark,
            modifier = Modifier
                .width(9.dp)
                .fillMaxHeight()
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(2.dp, RoundedCornerShape(2.dp))
                .background(scrollBg)
                .ancientDoubleFrame(
                    outerColor = borderTint,
                    innerColor = borderTint.copy(alpha = 0.25f),
                    cornerAccentColor = jade.brassGold,
                    outerWidth = 1.dp,
                    inset = 2.5.dp,
                    cornerLength = 6.dp,
                    cornerRadius = 2.dp
                )
                .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BreakthroughSealIcon(
                        tint = titleColor,
                        size = if (compact) 14.dp else 16.dp
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 14.sp else 15.2.sp,
                            lineHeight = 18.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RichCurrencyText(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 9.8.sp else 10.6.sp,
                        lineHeight = 13.sp
                    ),
                    color = subColor,
                    iconSize = if (compact) 10.dp else 11.dp,
                    horizontalAlignment = Alignment.CenterHorizontally
                )
            }
        }
        ScrollRollerRod(
            isDark = jade.isDark,
            modifier = Modifier
                .width(9.dp)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun CultivatorRingStage(
    state: GameState,
    resType: RealmResourceType,
    isLocked: Boolean,
    cycleProgress: Float,
    realmTitle: String,
    techniqueLine: String,
    cultivatorDrawable: Int,
    floatingGains: List<FloatingGain>,
    compact: Boolean,
    bagCount: Int,
    onBagClick: () -> Unit,
    onEstateClick: () -> Unit,
    onToggleAutoSustain: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val stageBg = if (jade.isDark) {
        Brush.radialGradient(listOf(jade.cardElevated, jade.cardBottom))
    } else {
        Brush.radialGradient(listOf(Color(0xFFFCF9F0), Color(0xFFF5F0E3), Color(0xFFECE4D2)))
    }
    val frameColor = if (state.isCultivating) {
        jade.pineNavSurface
    } else {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.58f else 0.72f)
    }

    Box(
        modifier = modifier
            .shadow(2.dp, JadeCardShape, ambientColor = jade.cardShadow.copy(alpha = 0.08f))
            .clip(JadeCardShape)
            .background(stageBg)
            .ancientDoubleFrame(
                outerColor = frameColor,
                innerColor = jade.brassGold.copy(alpha = 0.28f),
                cornerAccentColor = jade.brassGold,
                outerWidth = 1.25.dp,
                inset = 3.5.dp,
                cornerLength = 10.dp,
                cornerRadius = 8.dp
            )
            .testTag("cultivator_stage")
    ) {
        // Ink-wash courtyard scenery softly blended onto Xuan parchment
        Image(
            painter = painterResource(id = R.drawable.img_courtyard_backdrop_1796799723176),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (jade.isDark) 0.18f else 0.24f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to (if (jade.isDark) Color(0xFF0E2027).copy(alpha = 0.72f) else Color(0xFFF8F4EA).copy(alpha = 0.72f)),
                        0.48f to Color.Transparent,
                        1.0f to (if (jade.isDark) Color(0xFF0E2027).copy(alpha = 0.88f) else Color(0xFFF3ECE0).copy(alpha = 0.88f))
                    )
                )
        )

        // Subtle bamboo leaves accent on top-left behind ribbon
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val leafInk = if (jade.isDark) Color(0xFF7FD1DC).copy(alpha = 0.06f) else Color(0xFF1E4D45).copy(alpha = 0.09f)
            drawLine(leafInk, Offset(w * 0.02f, h * 0.12f), Offset(w * 0.18f, h * 0.36f), 1.4.dp.toPx(), StrokeCap.Round)
            fun leaf(ox: Float, oy: Float, tx: Float, ty: Float, bulge: Float) {
                val mx = (ox + tx) * 0.5f
                val my = (oy + ty) * 0.5f
                val p = Path().apply {
                    moveTo(ox, oy)
                    quadraticTo(mx - bulge, my - bulge * 0.5f, tx, ty)
                    quadraticTo(mx + bulge * 0.5f, my + bulge, ox, oy)
                    close()
                }
                drawPath(p, color = leafInk)
            }
            leaf(w * 0.09f, h * 0.21f, w * 0.23f, h * 0.17f, 5.dp.toPx())
            leaf(w * 0.12f, h * 0.25f, w * 0.25f, h * 0.27f, 5.5.dp.toPx())
            leaf(w * 0.06f, h * 0.18f, w * 0.14f, h * 0.09f, 4.5.dp.toPx())
        }

        // Top-left Swallowtail Status Ribbon (`Tích Lũy Khí Huyết` / dynamic state)
        val postureActive = state.courtyardActivity != CourtyardActivity.IDLE
        val satPenaltyPct = GameCatalog.satietyPenaltyPercent(state.satiety)
        val isSevereHunger = state.isStarving || satPenaltyPct >= 85
        val ribbonBg = when {
            state.isDeceased || isSevereHunger -> jade.cinnabar
            state.courtyardActivity == CourtyardActivity.RESTING_ON_BED -> jade.pineNavSurface
            state.courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT -> jade.cinnabar
            !state.hasJoinedSect -> jade.cinnabar
            else -> jade.pineNavSurface
        }
        val swallowtailShape = remember {
            GenericShape { size, _ ->
                val notch = size.height * 0.26f
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width - notch, size.height * 0.5f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 10.dp, start = 10.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(2.dp, swallowtailShape)
                    .clip(swallowtailShape)
                    .background(ribbonBg)
                    .padding(start = 9.dp, end = 14.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RegionSealDiamond(
                        tint = Color(0xFFFFFBF2).copy(alpha = if (postureActive || !state.hasJoinedSect) 0.95f else 0.78f),
                        size = 5.5.dp
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = when {
                            state.isDeceased -> "Đã Tọa Hóa"
                            state.courtyardActivity == CourtyardActivity.RESTING_ON_BED ->
                                if (satPenaltyPct >= 99) "Nghỉ Giường • ĐÓI" else "Đang Nghỉ Trên Giường"
                            state.courtyardActivity == CourtyardActivity.MEDITATING_ON_MAT -> when {
                                satPenaltyPct >= 99 -> "Hành Công • ĐÓI (-99%)"
                                satPenaltyPct > 0 -> "Hành Công • Đói (-$satPenaltyPct%)"
                                state.majorRealm == MajorRealm.PHAM_TRAN && !state.hasCompletedKhaiMach -> "Luyện Bát Đoạn Cẩm"
                                state.majorRealm == MajorRealm.PHAM_TRAN -> "Tích Lũy Khí Huyết"
                                state.majorRealm == MajorRealm.MINH_KINH || state.majorRealm == MajorRealm.AM_KINH ||
                                    state.majorRealm == MajorRealm.TONG_SU || state.majorRealm == MajorRealm.DAI_TONG_SU -> "Đang Vận Kình"
                                else -> "Hành Chu Thiên"
                            }
                            satPenaltyPct >= 99 -> "Đang Đói (-99%)"
                            satPenaltyPct > 0 -> "Đói (-$satPenaltyPct%)"
                            !state.hasJoinedSect -> "Phàm Nhân Chặng 1"
                            isLocked -> "Chờ Khai Mạch"
                            state.isPeakPartOne -> "Tiên Thiên Đỉnh Phong"
                            else -> "Tĩnh Tọa Tiểu Viện"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 10.sp else 10.6.sp,
                            letterSpacing = 0.25.sp
                        ),
                        color = Color(0xFFFFFBF2),
                        maxLines = 1
                    )
                }
            }

            Box(contentAlignment = Alignment.TopEnd) {
                WuxiaBeveledButton(
                    text = "Túi Đồ ($bagCount)",
                    tone = WuxiaBevelTone.BRASS_GOLD,
                    leadingIcon = { iconTint ->
                        Icon(
                            imageVector = Icons.Filled.Inventory2,
                            contentDescription = "Mở Túi Đồ",
                            tint = iconTint,
                            modifier = Modifier.size(12.dp)
                        )
                    },
                    fontSize = if (compact) 9.8f else 10.4f,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.5.dp),
                    onClick = onBagClick,
                    modifier = Modifier.testTag("consumables_bag_button")
                )
                if (bagCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 2.dp, y = (-2).dp)
                            .size(7.dp)
                            .background(jade.cinnabar, RectangleShape)
                            .border(1.dp, Color(0xFFFFFBF2), RectangleShape)
                    )
                }
            }
        }

        // Top-right Brass-Gold Beveled Estate Button + Auto-Sustain + Cooking Speed Buff
        val estateDef = remember(state.estateLevel) { GameCatalog.estateLevelDef(state.estateLevel) }
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 9.dp, end = 10.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WuxiaBeveledButton(
                text = "Tiểu Viện C${estateDef.level}",
                tone = WuxiaBevelTone.BRASS_GOLD,
                leadingIcon = { iconTint ->
                    Icon(
                        imageVector = Icons.Filled.HomeWork,
                        contentDescription = "Nâng cấp Tiểu Viện",
                        tint = iconTint,
                        modifier = Modifier.size(12.dp)
                    )
                },
                fontSize = if (compact) 9.8f else 10.4f,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.5.dp),
                onClick = onEstateClick,
                modifier = Modifier.testTag("estate_level_badge")
            )

            Box(
                modifier = Modifier
                    .clip(RectangleShape)
                    .background(
                        if (state.autoSustainEnabled) {
                            jade.pineNavSurface.copy(alpha = 0.92f)
                        } else {
                            jade.cardBottom.copy(alpha = 0.88f)
                        }
                    )
                    .border(
                        0.85.dp,
                        if (state.autoSustainEnabled) jade.brassGold.copy(alpha = 0.78f) else jade.borderSubtle,
                        RectangleShape
                    )
                    .clickable(role = Role.Switch) { onToggleAutoSustain(!state.autoSustainEnabled) }
                    .padding(horizontal = 7.dp, vertical = 3.dp)
                    .testTag("toggle_auto_sustain")
            ) {
                Text(
                    text = if (state.autoSustainEnabled) "Tự Ăn/Nghỉ: Bật" else "Tự Ăn/Nghỉ: Tắt",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 8.8.sp else 9.4.sp
                    ),
                    color = if (state.autoSustainEnabled) Color(0xFFFAF6EC) else jade.inkMuted,
                    maxLines = 1
                )
            }

            if (state.cookingSpeedBuffRemainingSec > 0.0 && state.cookingSpeedBuffPct > 0.0) {
                Box(
                    modifier = Modifier
                        .clip(RectangleShape)
                        .background(jade.brassGold.copy(alpha = 0.18f))
                        .border(0.85.dp, jade.brassGold.copy(alpha = 0.80f), RectangleShape)
                        .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        .testTag("cooking_buff_badge")
                ) {
                    Text(
                        text = "+${state.cookingSpeedBuffPct.toInt()}% Tu (${GameFormulas.formatDuration(state.cookingSpeedBuffRemainingSec)})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 8.6.sp else 9.2.sp
                        ),
                        color = jade.coinGold,
                        maxLines = 1
                    )
                }
            }
        }

        // Centerpiece Meditating Cultivator + Bagua Chu Thiên Ring + Realm Title
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = if (compact) 34.dp else 40.dp,
                    bottom = if (compact) 8.dp else 12.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val ringOuterDiameter = min(maxWidth * 0.88f, maxHeight * 0.98f).coerceIn(136.dp, 310.dp)
                val portraitDiameter = ringOuterDiameter - 30.dp

                Box(
                    modifier = Modifier
                        .size(ringOuterDiameter)
                        .testTag("chu_thien_progress_ring")
                        .semantics {
                            contentDescription = if (state.isCultivating) {
                                "Tiến trình chu thiên ${(cycleProgress * 100).roundToInt()} phần trăm"
                            } else {
                                "Vòng tròn chu thiên đang tĩnh tọa"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = cultivatorDrawable),
                        contentDescription = stringResource(R.string.cd_cultivator_art),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        modifier = Modifier
                            .size(portraitDiameter)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                    )

                    // Warm Xuan parchment rim vignette blending portrait smoothly into Bagua ring
                    Box(
                        modifier = Modifier
                            .size(portraitDiameter)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    0.0f to Color.Transparent,
                                    0.72f to Color.Transparent,
                                    1.0f to if (jade.isDark) {
                                        jade.cardBottom.copy(alpha = 0.65f)
                                    } else {
                                        Color(0xFFF5F1E6).copy(alpha = 0.62f)
                                    }
                                )
                            )
                    )

                    // Bagua Compass Ring + Cinnabar Chu Thiên Arc + Spirit Mist Wisps
                    ChuThienCircularProgressRing(
                        progress = cycleProgress,
                        isCultivating = state.isCultivating,
                        isLocked = isLocked,
                        resourceType = resType,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 4.dp else 8.dp))

            // Realm Title & Technique Subtitle
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val realmTitleColor = when {
                    jade.isDark -> jade.accentText
                    else -> jade.cinnabar
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OrnamentalHairline(
                        color = jade.brassGold.copy(alpha = 0.72f),
                        reverse = false
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = realmTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontSize = if (compact) 19.sp else 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = realmTitleColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("home_realm_title")
                    )
                    Spacer(Modifier.width(8.dp))
                    OrnamentalHairline(
                        color = jade.brassGold.copy(alpha = 0.72f),
                        reverse = true
                    )
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = techniqueLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = if (compact) 10.8.sp else 11.8.sp,
                        fontStyle = FontStyle.Normal,
                        letterSpacing = 0.15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_technique_info")
                )
            }
        }

        // Floating gains rising cleanly upon each 9-second Chu Thiên completion
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center
        ) {
            floatingGains.forEach { gain ->
                key(gain.id) {
                    RisingFloatingGainBadge(gain = gain)
                }
            }
        }
    }
}

@Composable
private fun OrnamentalHairline(color: Color, reverse: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (!reverse) {
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(1.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, color)))
            )
            Spacer(Modifier.width(3.dp))
            RegionSealDiamond(tint = color, size = 5.dp)
        } else {
            RegionSealDiamond(tint = color, size = 5.dp)
            Spacer(Modifier.width(3.dp))
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(1.dp)
                    .background(Brush.horizontalGradient(listOf(color, Color.Transparent)))
            )
        }
    }
}

/**
 * Bagua Classical Compass Ring + Cinnabar Red Chu Thiên Arc + Delicate Qi Wisps.
 */
@Composable
private fun ChuThienCircularProgressRing(
    progress: Float,
    isCultivating: Boolean,
    isLocked: Boolean,
    resourceType: RealmResourceType,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
        label = "ring_progress"
    )
    val inf = rememberInfiniteTransition(label = "ring_aura")
    val glowPulse by inf.animateFloat(
        initialValue = 0.68f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCultivating) 1150 else 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_glow_pulse"
    )

    // Cinnabar Red (#B83B2A) for Phàm Trần / Khí Huyết & default matching the attached mockup
    val ringPrimary = when {
        isLocked -> jade.inkMuted.copy(alpha = 0.45f)
        resourceType == RealmResourceType.QI_BLOOD -> if (jade.isDark) QiBloodEnd else jade.cinnabar
        resourceType == RealmResourceType.INTERNAL_FORCE -> if (jade.isDark) Color(0xFFF3E29F) else Color(0xFFC89B3C)
        resourceType == RealmResourceType.TRANSFORM_FORCE -> if (jade.isDark) Color(0xFF9AC7AE) else TransformForceStart
        resourceType == RealmResourceType.TRUE_QI -> if (jade.isDark) Color(0xFFFFFDF8) else jade.pineNavSurface
        else -> jade.cinnabar
    }
    val ringSecondary = when {
        isLocked -> jade.inkMuted.copy(alpha = 0.25f)
        resourceType == RealmResourceType.QI_BLOOD -> if (jade.isDark) Color(0xFFD96B75) else Color(0xFFD65440)
        resourceType == RealmResourceType.INTERNAL_FORCE -> InternalForceStart
        resourceType == RealmResourceType.TRUE_QI -> jade.accentText
        else -> Color(0xFFD65440)
    }
    val trackColor = if (jade.isDark) {
        jade.borderBright.copy(alpha = 0.16f)
    } else {
        Color(0xFFC5A059).copy(alpha = 0.22f)
    }
    val brassRim = if (jade.isDark) {
        jade.brassGold.copy(alpha = 0.48f)
    } else {
        Color(0xFFC5A059).copy(alpha = 0.72f)
    }
    val mistColor = if (jade.isDark) Color(0xFF7FD1DC) else Color(0xFF7BB8AE)

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.485f
        val ringStroke = 5.6.dp.toPx()
        val ringRadius = outerR - ringStroke * 1.1f
        val innerRimRadius = ringRadius - ringStroke * 0.95f

        // 1. Soft outer ambient halo when cultivating
        if (isCultivating && !isLocked) {
            drawCircle(
                color = ringPrimary.copy(alpha = (if (jade.isDark) 0.18f else 0.12f) * glowPulse),
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = ringStroke * 2.6f)
            )
        }

        // 2. Outer Antique-Gold Bagua Perimeter Ring & 8 Cardinal Diamonds
        drawCircle(
            color = brassRim.copy(alpha = 0.55f),
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        for (i in 0 until 24) {
            val isMajor = i % 3 == 0
            val a = (i * 15.0 - 90.0) * PI / 180.0
            val r1 = outerR - (if (isMajor) 3.dp.toPx() else 1.5.dp.toPx())
            val r2 = outerR + (if (isMajor) 2.dp.toPx() else 0.5.dp.toPx())
            drawLine(
                color = brassRim.copy(alpha = if (isMajor) 0.85f else 0.40f),
                start = Offset(cx + (cos(a) * r1).toFloat(), cy + (sin(a) * r1).toFloat()),
                end = Offset(cx + (cos(a) * r2).toFloat(), cy + (sin(a) * r2).toFloat()),
                strokeWidth = if (isMajor) 1.3.dp.toPx() else 0.75.dp.toPx()
            )
        }

        // 3. Delicate inner golden rim + 8 faint Bagua trigram marks inside portrait rim
        drawCircle(
            color = brassRim.copy(alpha = 0.65f),
            radius = innerRimRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        val trigramR = innerRimRadius * 0.84f
        for (i in 0 until 8) {
            val a = (i * 45.0 - 90.0) * PI / 180.0
            val tx = cx + (cos(a) * trigramR).toFloat()
            val ty = cy + (sin(a) * trigramR).toFloat()
            val perpX = (-sin(a)).toFloat()
            val perpY = cos(a).toFloat()
            val radX = cos(a).toFloat()
            val radY = sin(a).toFloat()
            val barHalf = 4.2.dp.toPx()
            for (lineIdx in 0 until 3) {
                val offsetR = (lineIdx - 1) * 2.1.dp.toPx()
                val bx = tx + radX * offsetR
                val by = ty + radY * offsetR
                val isBroken = ((i shr lineIdx) and 1) == 1
                if (!isBroken) {
                    drawLine(
                        color = brassRim.copy(alpha = 0.34f),
                        start = Offset(bx - perpX * barHalf, by - perpY * barHalf),
                        end = Offset(bx + perpX * barHalf, by + perpY * barHalf),
                        strokeWidth = 1.dp.toPx()
                    )
                } else {
                    drawLine(
                        color = brassRim.copy(alpha = 0.34f),
                        start = Offset(bx - perpX * barHalf, by - perpY * barHalf),
                        end = Offset(bx - perpX * (barHalf * 0.25f), by - perpY * (barHalf * 0.25f)),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = brassRim.copy(alpha = 0.34f),
                        start = Offset(bx + perpX * (barHalf * 0.25f), by + perpY * (barHalf * 0.25f)),
                        end = Offset(bx + perpX * barHalf, by + perpY * barHalf),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        }

        // 4. Subtle curling cyan-jade spirit qi wisps when meditating
        if (isCultivating && !isLocked) {
            val wispStroke = 2.2.dp.toPx()
            val leftWisp = Path().apply {
                moveTo(cx - innerRimRadius * 0.44f, cy + innerRimRadius * 0.10f)
                cubicTo(
                    cx - innerRimRadius * 0.62f, cy - innerRimRadius * 0.04f,
                    cx - innerRimRadius * 0.38f, cy - innerRimRadius * 0.18f,
                    cx - innerRimRadius * 0.56f, cy - innerRimRadius * 0.30f
                )
            }
            val rightWisp = Path().apply {
                moveTo(cx + innerRimRadius * 0.44f, cy + innerRimRadius * 0.10f)
                cubicTo(
                    cx + innerRimRadius * 0.62f, cy - innerRimRadius * 0.04f,
                    cx + innerRimRadius * 0.38f, cy - innerRimRadius * 0.18f,
                    cx + innerRimRadius * 0.56f, cy - innerRimRadius * 0.30f
                )
            }
            drawPath(leftWisp, color = mistColor.copy(alpha = 0.32f * glowPulse), style = Stroke(wispStroke, cap = StrokeCap.Round))
            drawPath(rightWisp, color = mistColor.copy(alpha = 0.32f * glowPulse), style = Stroke(wispStroke, cap = StrokeCap.Round))
        }

        // 5. Continuous circular Chu Thiên track & active Cinnabar Red progress arc
        val arcTopLeft = Offset(cx - ringRadius, cy - ringRadius)
        val arcSize = Size(ringRadius * 2f, ringRadius * 2f)
        val sweepAngle = (animatedProgress * 360f).coerceIn(0f, 360f)

        drawCircle(
            color = trackColor,
            radius = ringRadius,
            center = Offset(cx, cy),
            style = Stroke(width = ringStroke)
        )

        if (!isLocked && isCultivating && sweepAngle > 0.5f) {
            drawArc(
                color = ringPrimary.copy(alpha = (if (jade.isDark) 0.34f else 0.24f) * glowPulse),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = ringStroke * 1.9f, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to ringSecondary,
                    0.5f to ringPrimary,
                    1.0f to ringSecondary,
                    center = Offset(cx, cy)
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = ringStroke, cap = StrokeCap.Round)
            )

            // Leading spark on arc tip
            val tipRad = (-90.0 + sweepAngle) * PI / 180.0
            val tx = cx + (cos(tipRad) * ringRadius).toFloat()
            val ty = cy + (sin(tipRad) * ringRadius).toFloat()
            drawCircle(
                color = ringPrimary.copy(alpha = 0.42f * glowPulse),
                radius = ringStroke * 1.35f,
                center = Offset(tx, ty)
            )
            drawCircle(
                color = Color(0xFFFFFBF2),
                radius = ringStroke * 0.48f,
                center = Offset(tx, ty)
            )
        } else if (!isLocked) {
            drawCircle(
                color = ringPrimary.copy(alpha = 0.65f * glowPulse),
                radius = 2.8.dp.toPx(),
                center = Offset(cx, cy - ringRadius)
            )
        }
    }
}

/**
 * Rising glowing slip upon completing each 9-second Chu Thiên cycle.
 */
@Composable
private fun RisingFloatingGainBadge(gain: FloatingGain) {
    val jade = JadeTheme.colors
    val rise = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.78f) }

    LaunchedEffect(gain.id) {
        launch {
            rise.animateTo(
                targetValue = -140f,
                animationSpec = tween(durationMillis = 1950, easing = FastOutSlowInEasing)
            )
        }
        launch {
            scale.animateTo(1.10f, animationSpec = tween(240, easing = FastOutSlowInEasing))
            scale.animateTo(1.0f, animationSpec = tween(220, easing = LinearEasing))
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(180))
            kotlinx.coroutines.delay(1100L)
            alpha.animateTo(0f, animationSpec = tween(680, easing = LinearEasing))
        }
    }

    val textColor = when (gain.resourceType) {
        RealmResourceType.INTERNAL_FORCE -> if (jade.isDark) Color(0xFFF5E6A3) else Color(0xFF926A0E)
        RealmResourceType.TRUE_QI -> if (jade.isDark) Color(0xFFFFFDF8) else jade.accentText
        RealmResourceType.QI_BLOOD -> if (jade.isDark) Color(0xFFFCA5A5) else jade.cinnabar
        else -> if (jade.isDark) jade.glowEnd else jade.accentText
    }
    val glowColor = if (jade.isDark) textColor else jade.brassGold

    Box(
        modifier = Modifier
            .offset { IntOffset(0, rise.value.roundToInt()) }
            .scale(scale.value)
            .alpha(alpha.value)
            .shadow(3.dp, JadeCardShape)
            .clip(JadeCardShape)
            .background(
                if (jade.isDark) jade.cardElevated.copy(alpha = 0.92f)
                else Color(0xFFFFFDF8).copy(alpha = 0.95f)
            )
            .ancientDoubleFrame(
                outerColor = textColor.copy(alpha = 0.85f),
                innerColor = textColor.copy(alpha = 0.25f),
                cornerAccentColor = jade.brassGold,
                outerWidth = 0.9.dp,
                inset = 2.dp,
                cornerLength = 4.dp,
                cornerRadius = 8.dp
            )
            .padding(horizontal = 14.dp, vertical = 5.dp)
    ) {
        Text(
            text = gain.text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                shadow = Shadow(
                    color = glowColor.copy(alpha = 0.30f),
                    offset = Offset(0f, 0f),
                    blurRadius = 8f
                )
            ),
            color = textColor
        )
    }
}

private fun formatMasteryStageInParens(rawLabel: String): String {
    val trimmed = rawLabel.trim()
    if (trimmed.isEmpty()) return trimmed
    return trimmed.first().uppercaseChar() + trimmed.drop(1).lowercase()
}
