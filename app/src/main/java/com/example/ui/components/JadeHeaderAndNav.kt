package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BottomTab
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.RealmResourceType
import com.example.model.TownBuilding
import com.example.ui.theme.HpSoftDarkEnd
import com.example.ui.theme.HpSoftDarkStart
import com.example.ui.theme.HpSoftLightEnd
import com.example.ui.theme.HpSoftLightStart
import com.example.ui.theme.HpSoftLightTrack
import com.example.ui.theme.InternalForceEnd
import com.example.ui.theme.InternalForceStart
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.QiBloodEnd
import com.example.ui.theme.QiBloodOvercap
import com.example.ui.theme.QiBloodStart
import com.example.ui.theme.StaminaSoftDarkEnd
import com.example.ui.theme.StaminaSoftDarkStart
import com.example.ui.theme.StaminaSoftLightEnd
import com.example.ui.theme.StaminaSoftLightStart
import com.example.ui.theme.StaminaSoftLightTrack
import com.example.ui.theme.TransformForceEnd
import com.example.ui.theme.TransformForceStart
import com.example.ui.theme.TrueQiEnd
import com.example.ui.theme.TrueQiStart
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Compact 2-Tier Master HUD (saves ~26dp vertical height for the 5 non-scrolling tabs):
 * - Tầng 1 (Danh tính, Thời gian & Hệ thống):
 *   Trái: Tên nhân vật + BrushPenIcon (chạm đổi tên), Badge Cảnh giới hiện tại, và dòng thu gọn Năm X • Th.Y • Ng.Z | Thọ A/B
 *   Phải: Nút BaguaSealIcon (Cài đặt)
 * - Tầng 2 (Tài sản & Lưới 2x2 Sinh tồn):
 *   Thanh [Vàng | Bạc | Đồng | +X/s] ngay phía trên lưới 2x2 thanh trạng thái (Sinh Lực, Thể Lực, Độ No, Năng Lượng 4 tầng)
 */
@Composable
fun FixedGameHeader(
    state: GameState,
    stats: ComputedStats,
    selectedTab: BottomTab,
    activeBuilding: TownBuilding?,
    onEditNameClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val calendar = remember(state.inGameElapsedDays.toInt(), state.majorRealm, state.startingAge) {
        GameFormulas.calendarInfo(state)
    }
    val realmTitle = remember(state.majorRealm, state.subRealm, state.isDeceased) {
        if (state.isDeceased) "Đã Tọa Hóa" else formatClassicalRealmTitle(state.majorRealm, state.subRealm)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(jade.headerSurface)
            .statusBarsPadding()
    ) {
        // TẦNG 1 — Gộp Danh tính + Cảnh giới + Thời gian/Thọ (trái) & Cài đặt (phải)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(jade.borderBright.copy(alpha = if (jade.isDark) 0.10f else 0.06f))
                .padding(horizontal = 12.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clickable(onClick = onEditNameClick)
                            .testTag("character_name_button")
                    ) {
                        Text(
                            text = state.characterName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(4.dp))
                        BrushPenIcon(
                            tint = jade.inkMuted,
                            contentDescription = stringResource(R.string.cd_rename_character),
                            size = 11.dp
                        )
                    }

                    Surface(
                        color = if (jade.isDark) jade.accentText.copy(alpha = 0.20f) else jade.pineNavSurface,
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(
                            0.85.dp,
                            if (jade.isDark) jade.accentText.copy(alpha = 0.50f) else jade.brassGold.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.testTag("header_realm_badge")
                    ) {
                        Text(
                            text = realmTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                lineHeight = 11.sp
                            ),
                            color = if (jade.isDark) jade.accentText else Color(0xFFF9F4E6),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.testTag("header_calendar_row")
                ) {
                    Text(
                        text = "Năm ${calendar.year} • Th.${calendar.month} • Ng.${calendar.day}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.4.sp,
                            lineHeight = 11.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .width(0.8.dp)
                            .height(9.dp)
                            .background(jade.borderBright.copy(alpha = 0.30f))
                    )
                    Text(
                        text = if (state.isDeceased) {
                            "Thọ ${calendar.ageYears}/${calendar.lifespanYears} (Cạn)"
                        } else {
                            "Thọ ${calendar.ageYears}/${calendar.lifespanYears}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.4.sp,
                            lineHeight = 11.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (state.isDeceased) jade.statusDanger else jade.inkMuted,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clickable(onClick = onSettingsClick)
                    .padding(horizontal = 5.dp, vertical = 4.dp)
                    .testTag("header_settings_button"),
                contentAlignment = Alignment.Center
            ) {
                BaguaSealIcon(
                    tint = jade.accentText,
                    contentDescription = stringResource(R.string.cd_settings),
                    size = 19.dp
                )
            }
        }

        // TẦNG 2 — Tài sản [Vàng | Bạc | Đồng | +X/s] & Lưới 2x2 thanh trạng thái sinh tồn
        val hpRatio = (state.hp / stats.maxHp).toFloat().coerceIn(0f, 1f)
        val hpCurStr = GameFormulas.formatDecimal(state.hp, 0)
        val hpMaxStr = GameFormulas.formatDecimal(stats.maxHp, 0)
        val effectiveHpRegen = if (state.isDeceased) 0.0 else GameFormulas.effectiveActivityHpRegenPerSec(state, stats)
        val hpRegenStr = GameFormulas.formatDecimal(effectiveHpRegen, 2)

        val stamRatio = (state.stamina / stats.maxStamina).toFloat().coerceIn(0f, 1f)
        val stCurStr = GameFormulas.formatDecimal(state.stamina, 0)
        val stMaxStr = GameFormulas.formatDecimal(stats.maxStamina, 0)
        val effectiveStamRegen = if (state.isDeceased) 0.0 else GameFormulas.effectiveActivityStaminaRegenPerSec(state, stats)
        val stRegenStr = GameFormulas.formatDecimal(effectiveStamRegen, 2)

        val satRatio = (state.satiety / stats.maxSatiety).toFloat().coerceIn(0f, 1f)
        val satCurStr = GameFormulas.formatDecimal(state.satiety, 0)
        val satMaxStr = GameFormulas.formatDecimal(stats.maxSatiety, 0)

        val resType = state.activeResourceType
        val isLocked = resType == RealmResourceType.LOCKED
        val isOvercapQi = resType == RealmResourceType.QI_BLOOD &&
            state.cultivationProgress > GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN
        val req = stats.effectiveBreakthroughReq
        val denom = if (state.majorRealm == MajorRealm.PHAM_TRAN) {
            GameCatalog.PHAM_TRAN_MAX_QI_BLOOD
        } else {
            req
        }
        val resRatio = if (isLocked) 0f else (state.currentResourceAmount / denom).toFloat().coerceIn(0f, 1f)
        val (barStart, barEnd, barTrack, barBorder, lightOnFill) = resolveEnergyBarPalette(
            resType = resType,
            isOvercapQi = isOvercapQi,
            isDark = jade.isDark
        )
        val resCenterText = when {
            isLocked -> if (state.hasJoinedSect) "Cần Khai Mạch" else "Chưa Mở"
            state.majorRealm == MajorRealm.PHAM_TRAN ->
                "${GameFormulas.formatDecimal(state.cultivationProgress, 0)}/999"
            state.isPeakPartOne ->
                GameFormulas.formatResourceAmount(resType, state.currentResourceAmount)
            else ->
                "${GameFormulas.formatResourceAmount(resType, state.currentResourceAmount)}/${GameFormulas.formatDecimal(req, 0)}"
        }
        val isMeditating = state.isCultivating &&
            state.courtyardActivity == com.example.model.CourtyardActivity.MEDITATING_ON_MAT

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 2.5.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CurrencyIconRow(
                    totalCopper = state.totalCopper,
                    iconSize = 12.dp,
                    compact = true,
                    modifier = Modifier.testTag("header_currency_row")
                )
                PassiveIncomePerSecRow(
                    copperPerSec = stats.passiveIncomePerSecCopper,
                    compact = true,
                    modifier = Modifier.testTag("header_passive_income_sec")
                )
            }

            // Hàng 1: Sinh Lực | Thể Lực
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlowingProgressBar(
                    progress = hpRatio,
                    startColor = if (jade.isDark) HpSoftDarkStart else HpSoftLightStart,
                    endColor = if (jade.isDark) HpSoftDarkEnd else HpSoftLightEnd,
                    trackColor = if (jade.isDark) Color(0xFF1A2026) else HpSoftLightTrack,
                    borderColorOverride = if (jade.isDark) Color(0xFF9C4650).copy(alpha = 0.55f) else Color(0xFFB83B2A).copy(alpha = 0.35f),
                    height = 14.5.dp,
                    labelLeft = "Sinh Lực",
                    labelRight = if (state.isDeceased) "$hpCurStr/$hpMaxStr" else "$hpCurStr/$hpMaxStr (+$hpRegenStr)",
                    accessibleLabel = "Sinh lực $hpCurStr trên $hpMaxStr, hồi $hpRegenStr mỗi giây",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("header_hp_bar")
                )
                GlowingProgressBar(
                    progress = stamRatio,
                    startColor = if (jade.isDark) StaminaSoftDarkStart else StaminaSoftLightStart,
                    endColor = if (jade.isDark) StaminaSoftDarkEnd else StaminaSoftLightEnd,
                    trackColor = if (jade.isDark) Color(0xFF132422) else StaminaSoftLightTrack,
                    borderColorOverride = if (jade.isDark) Color(0xFF3F856B).copy(alpha = 0.55f) else Color(0xFF2D8A68).copy(alpha = 0.35f),
                    height = 14.5.dp,
                    labelLeft = "Thể Lực",
                    labelRight = if (state.isDeceased) "$stCurStr/$stMaxStr" else "$stCurStr/$stMaxStr (+$stRegenStr)",
                    accessibleLabel = "Thể lực $stCurStr trên $stMaxStr, hồi $stRegenStr mỗi giây",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("header_stamina_bar")
                )
            }

            // Hàng 2: Độ No | Khí Huyết (hoặc Nội Kình / Hóa Kình / Chân Khí)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val satPenaltyPct = GameCatalog.satietyPenaltyPercent(state.satiety)
                val isCriticalHunger = state.isStarving || state.satiety < GameCatalog.SATIETY_TIER_5_THRESHOLD
                GlowingProgressBar(
                    progress = satRatio,
                    startColor = if (isCriticalHunger) jade.statusDanger else if (jade.isDark) Color(0xFF8C5D22) else Color(0xFFC87D32),
                    endColor = if (isCriticalHunger) jade.statusDanger else if (jade.isDark) Color(0xFFB37930) else Color(0xFFE3A659),
                    trackColor = if (jade.isDark) Color(0xFF1E1912) else Color(0xFFF3ECE0),
                    borderColorOverride = if (isCriticalHunger) jade.statusDanger else if (jade.isDark) Color(0xFFB37930).copy(alpha = 0.5f) else Color(0xFFC87D32).copy(alpha = 0.35f),
                    height = 14.5.dp,
                    labelLeft = if (isCriticalHunger) "No • ĐÓI" else "Độ No",
                    labelRight = when {
                        state.isStarving -> "0/$satMaxStr (-99%)"
                        satPenaltyPct > 0 -> "$satCurStr/$satMaxStr (-$satPenaltyPct%)"
                        else -> "$satCurStr/$satMaxStr"
                    },
                    pulseRedBorder = isCriticalHunger,
                    accessibleLabel = when {
                        state.isStarving -> "Độ no 0, đang đói giảm 99% tốc độ"
                        satPenaltyPct > 0 -> "Độ no $satCurStr trên $satMaxStr, giảm $satPenaltyPct% tốc độ"
                        else -> "Độ no $satCurStr trên $satMaxStr"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("header_satiety_bar")
                )
                GlowingProgressBar(
                    progress = resRatio,
                    startColor = barStart,
                    endColor = barEnd,
                    trackColor = barTrack,
                    borderColorOverride = barBorder,
                    height = 14.5.dp,
                    labelLeft = if (isLocked) "Khí Huyết" else resType.displayName,
                    labelRight = resCenterText,
                    isLocked = isLocked,
                    showShimmer = isMeditating && !state.isDeceased,
                    useLightTextOnFill = lightOnFill,
                    accessibleLabel = "${resType.displayName} $resCenterText",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("header_resource_bar")
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.85.dp)
                .background(jade.borderBright.copy(alpha = if (jade.isDark) 0.32f else 0.18f))
        )
    }
}

private data class EnergyBarPalette(
    val start: Color,
    val end: Color,
    val track: Color,
    val border: Color,
    val lightTextOnFill: Boolean
)

private fun resolveEnergyBarPalette(
    resType: RealmResourceType,
    isOvercapQi: Boolean,
    isDark: Boolean
): EnergyBarPalette = when (resType) {
    RealmResourceType.LOCKED -> EnergyBarPalette(
        start = Color(0xFF7D8590),
        end = Color(0xFF9AA3AE),
        track = if (isDark) Color(0xFF15222A) else Color(0xFFE7E3DA),
        border = if (isDark) Color(0xFF475569) else Color(0xFF7D8590).copy(alpha = 0.45f),
        lightTextOnFill = isDark
    )
    RealmResourceType.QI_BLOOD -> EnergyBarPalette(
        start = if (isOvercapQi) QiBloodOvercap else QiBloodStart,
        end = if (isOvercapQi) QiBloodStart else QiBloodEnd,
        track = if (isDark) Color(0xFF231317) else Color(0xFFF1E3DF),
        border = if (isDark) Color(0xFFA63440) else Color(0xFFB83B2A).copy(alpha = 0.45f),
        lightTextOnFill = true
    )
    RealmResourceType.INTERNAL_FORCE -> EnergyBarPalette(
        start = if (isDark) Color(0xFFC87D32) else InternalForceStart,
        end = if (isDark) Color(0xFFE2A85D) else InternalForceEnd,
        track = if (isDark) Color(0xFF222015) else Color(0xFFF3ECE0),
        border = if (isDark) Color(0xFFCBB66E).copy(alpha = 0.70f) else Color(0xFFC87D32).copy(alpha = 0.45f),
        lightTextOnFill = false
    )
    RealmResourceType.TRANSFORM_FORCE -> EnergyBarPalette(
        start = if (isDark) Color(0xFF2B8C9E) else TransformForceStart,
        end = if (isDark) Color(0xFF7FD1DC) else TransformForceEnd,
        track = if (isDark) Color(0xFF16221C) else Color(0xFFE4EEEE),
        border = if (isDark) Color(0xFF7FD1DC).copy(alpha = 0.65f) else Color(0xFF2B6777).copy(alpha = 0.40f),
        lightTextOnFill = !isDark
    )
    RealmResourceType.TRUE_QI -> EnergyBarPalette(
        start = TrueQiStart,
        end = TrueQiEnd,
        track = if (isDark) Color(0xFF25323B) else Color(0xFFE2DFD5),
        border = if (isDark) Color(0xFFE5DFCE) else Color(0xFF2B6777).copy(alpha = 0.40f),
        lightTextOnFill = false
    )
}

/**
 * Classical Pine-Jade 5-Tab Bottom Navigation Bar (`#1E4D45`):
 * - Deep pine-jade bar (`#1E4D45`) with delicate antique-gold top hairline
 * - Active tab has warm illuminated emerald highlight, gold top bar (`#C5A059`), and scaled-up icon (`1.08x`)
 */
@Composable
fun JadeBottomNavBar(
    selectedTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    readyHarvestCount: Int,
    canBreakthrough: Boolean,
    hasPendingIncome: Boolean,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val navBg = if (jade.isDark) jade.headerSurface else jade.pineNavSurface
    val activeTint = if (jade.isDark) jade.accentText else Color(0xFFF6E7BD)
    val inactiveTint = if (jade.isDark) jade.inkMuted else Color(0xFFD5D4C4).copy(alpha = 0.72f)
    val activeTopBar = if (jade.isDark) jade.accentText else Color(0xFFD9B66C)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(navBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(jade.brassGold.copy(alpha = if (jade.isDark) 0.35f else 0.55f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val isCenter = tab == BottomTab.HOME
                val showDot = when (tab) {
                    BottomTab.FARM -> readyHarvestCount > 0
                    BottomTab.HOME -> canBreakthrough
                    BottomTab.TOWN -> hasPendingIncome
                    else -> false
                }
                val dotColor = if (tab == BottomTab.HOME) jade.goldBtnEnd else Color(0xFF6EE7B7)
                val interactionSource = remember { MutableInteractionSource() }

                val tint by animateColorAsState(
                    targetValue = if (isSelected) activeTint else inactiveTint,
                    animationSpec = tween(durationMillis = 180),
                    label = "nav_tint"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 1.0f,
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                    label = "nav_icon_scale"
                )
                val activeHighlightAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = tween(durationMillis = 180),
                    label = "nav_highlight"
                )

                Box(
                    modifier = Modifier
                        .weight(if (isCenter) 1.06f else 1f)
                        .fillMaxHeight()
                        .background(
                            if (jade.isDark) {
                                jade.glowStart.copy(alpha = 0.14f * activeHighlightAlpha)
                            } else {
                                Color(0xFF2D6E62).copy(alpha = 0.55f * activeHighlightAlpha)
                            }
                        )
                        .pressScale(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(
                                bounded = true,
                                color = activeTint
                            ),
                            onClick = { onSelectTab(tab) }
                        )
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    // Gold top indicator bar on active tab
                    if (activeHighlightAlpha > 0.02f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(activeTopBar.copy(alpha = activeHighlightAlpha))
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                        ) {
                            AncientTabIcon(
                                tab = tab,
                                tint = tint,
                                selected = isSelected,
                                contentDescription = tab.title,
                                size = if (isCenter) 22.dp else 20.dp
                            )
                            if (showDot) {
                                RegionSealDiamond(
                                    tint = dotColor,
                                    size = 6.5.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-3).dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
