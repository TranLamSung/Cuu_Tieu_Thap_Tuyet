package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.QiBloodOvercap
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Fixed persistent Header pinned across all 5 tabs (ordered top to bottom):
 * 1. Grand Classical Ink-Wash Architecture Banner (~122.dp):
 *    - Top-left: Current region label (THÔN THANH KHÊ)
 *    - Middle: Calendar (Năm • Tháng • Ngày) & Age / Lifespan (16/80)
 *    - Bottom: Large Character Name + Edit icon + Current Realm seal (NO "Chiến Lực")
 *    - Top-right: Single Gear (Settings) icon button
 * 2. 3 stacked horizontal status bars directly under the Banner:
 *    Sinh Lực (+.../s), Thể Lực (+.../s), Current Realm Resource
 * 3. Unified full-width horizontal Currency bar below the 3 status bars:
 *    Left: `[Icon Vàng] 0   [Icon Bạc] 0   [Icon Đồng] 100` (no individual pill borders)
 *    Right: `+ 0 [Icon Đồng]/s` passive income per second
 */
@Composable
fun FixedGameHeader(
    state: GameState,
    stats: ComputedStats,
    onEditNameClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val calendar = remember(state.inGameElapsedDays.toInt(), state.majorRealm, state.startingAge) {
        GameFormulas.calendarInfo(state)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(jade.headerSurface)
            .statusBarsPadding()
    ) {
        // TIER 1 — Grand Classical Ink-Wash Architecture Banner (122.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 5.dp)
                .height(122.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    width = 0.95.dp,
                    color = if (jade.isDark) jade.borderBright.copy(alpha = 0.52f) else jade.skyWash,
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            InkArchitectureBannerBackdrop(
                isDark = jade.isDark,
                modifier = Modifier.fillMaxSize()
            )

            // Spacious vertical layout: Region -> Calendar & Age/Lifespan -> Large Name + Realm
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 14.dp, end = 14.dp, top = 11.dp, bottom = 11.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top group: Region label + Calendar & Age/Lifespan directly below
                Column(
                    modifier = Modifier.padding(end = 44.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Region stamp: THÔN THANH KHÊ
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("header_region_label")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (jade.isDark) jade.glowEnd else Color(0xFF0284C7))
                        )
                        Text(
                            text = stringResource(R.string.header_region_name),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp,
                                letterSpacing = 1.4.sp
                            ),
                            color = if (jade.isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1),
                            maxLines = 1
                        )
                    }

                    // Calendar (Năm • Tháng • Ngày) + Age/Lifespan (Tuổi/Thọ nguyên)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("header_calendar_row")
                    ) {
                        Text(
                            text = "Năm ${calendar.year} • Tháng ${calendar.month} • Ngày ${calendar.day}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = if (jade.isDark) Color(0xFFE0F2FE) else Color(0xFF0C4A6E),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(10.dp)
                                .background(
                                    if (jade.isDark) jade.borderBright.copy(alpha = 0.5f)
                                    else Color(0xFF0284C7).copy(alpha = 0.35f)
                                )
                        )
                        Text(
                            text = "Thọ ${calendar.ageYears}/${calendar.lifespanYears}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = if (jade.isDark) Color(0xFFBAE6FD) else Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }

                // Bottom group: Large Character Name + Edit icon + Realm seal pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onEditNameClick)
                            .padding(end = 3.dp, top = 2.dp, bottom = 2.dp)
                            .testTag("character_name_button")
                    ) {
                        Text(
                            text = state.characterName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                lineHeight = 26.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.cd_rename_character),
                            tint = if (jade.isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    // Realm Seal Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (jade.isDark) {
                                    Brush.horizontalGradient(
                                        listOf(
                                            jade.glowStart.copy(alpha = 0.32f),
                                            jade.glowEnd.copy(alpha = 0.18f)
                                        )
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF0284C7), Color(0xFF0EA5E9))
                                    )
                                }
                            )
                            .border(
                                width = 0.85.dp,
                                color = if (jade.isDark) jade.borderBright.copy(alpha = 0.8f) else Color(0xFF0369A1),
                                shape = RoundedCornerShape(999.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                            .testTag("header_realm_badge")
                    ) {
                        Text(
                            text = state.fullRealmTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.25.sp
                            ),
                            color = if (jade.isDark) jade.glowEnd else Color.White,
                            maxLines = 1
                        )
                    }
                }
            }

            // Single Settings Gear icon button in top-right corner of Banner (48dp touch area)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSettingsClick)
                    .testTag("header_settings_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (jade.isDark) Color(0xFF0D1B22).copy(alpha = 0.72f)
                            else Color.White.copy(alpha = 0.86f)
                        )
                        .border(
                            0.85.dp,
                            if (jade.isDark) jade.borderBright.copy(alpha = 0.55f) else Color(0xFF7DD3FC),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = jade.accentText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // TIER 2 — 3 Stacked Horizontal Vital & Resource Bars (immediately beneath Banner)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val hpRatio = (state.hp / stats.maxHp).toFloat().coerceIn(0f, 1f)
            GlowingProgressBar(
                progress = hpRatio,
                startColor = jade.hpStart,
                endColor = jade.hpEnd,
                height = 14.dp,
                labelLeft = "Sinh Lực (+${GameFormulas.formatDecimal(stats.hpRegenPerSec, 2)}/s)",
                labelRight = "${GameFormulas.formatDecimal(state.hp, 1)} / ${GameFormulas.formatDecimal(stats.maxHp, 0)}",
                modifier = Modifier.testTag("header_hp_bar")
            )

            val stamRatio = (state.stamina / stats.maxStamina).toFloat().coerceIn(0f, 1f)
            GlowingProgressBar(
                progress = stamRatio,
                startColor = jade.staminaStart,
                endColor = jade.staminaEnd,
                height = 14.dp,
                labelLeft = "Thể Lực (+${GameFormulas.formatDecimal(stats.staminaRegenPerSec, 2)}/s)",
                labelRight = "${GameFormulas.formatDecimal(state.stamina, 1)} / ${GameFormulas.formatDecimal(stats.maxStamina, 0)}",
                modifier = Modifier.testTag("header_stamina_bar")
            )

            val resType = state.activeResourceType
            val isLocked = resType == RealmResourceType.LOCKED
            val isOvercapQi = resType == RealmResourceType.QI_BLOOD &&
                state.qiBlood > GameCatalog.PHAM_NHAN_BREAKTHROUGH_MIN
            val req = GameFormulas.breakthroughRequirement(state.majorRealm, state.subRealm)
            val denom = if (state.majorRealm == MajorRealm.PHAM_NHAN && isOvercapQi) {
                GameCatalog.PHAM_NHAN_MAX_QI_BLOOD
            } else {
                req
            }
            val resRatio = if (isLocked) 0f else (state.currentResourceAmount / denom).toFloat().coerceIn(0f, 1f)
            val rightText = when {
                isLocked -> "Võ Quán: 10 Bạc"
                state.majorRealm == MajorRealm.PHAM_NHAN ->
                    "${GameFormulas.formatDecimal(state.qiBlood, 0)} / ${if (isOvercapQi) "999 (Nén)" else "100 (Cực 999)"}"
                state.isPeakPartOne ->
                    "${GameFormulas.formatResourceAmount(resType, state.currentResourceAmount)} (Đỉnh)"
                else ->
                    "${GameFormulas.formatResourceAmount(resType, state.currentResourceAmount)} / ${GameFormulas.formatDecimal(req, 0)}"
            }

            GlowingProgressBar(
                progress = resRatio,
                startColor = resType.startColor,
                endColor = if (isOvercapQi) QiBloodOvercap else resType.endColor,
                height = 14.dp,
                labelLeft = if (isLocked) "Tài Nguyên: Đang Khóa" else resType.displayName,
                labelRight = rightText,
                isLocked = isLocked,
                showShimmer = state.isCultivating,
                modifier = Modifier.testTag("header_resource_bar")
            )
        }

        // Subtle hairline separating status bars from unified currency strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.75.dp)
                .background(jade.borderSubtle.copy(alpha = if (jade.isDark) 0.55f else 0.75f))
        )

        // TIER 3 — Single Unified Full-Width Currency Bar (below the 3 status bars, NO individual coin pills)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (jade.isDark) Color(0xFF0A161C)
                    else Color(0xFFE0F2FE).copy(alpha = 0.62f)
                )
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CurrencyIconRow(
                totalCopper = state.totalCopper,
                iconSize = 15.dp,
                modifier = Modifier.testTag("header_currency_row")
            )
            PassiveIncomePerSecRow(
                copperPerSec = stats.passiveIncomePerSecCopper,
                modifier = Modifier.testTag("header_passive_income_sec")
            )
        }

        // Delicate bottom divider hairline below Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            jade.borderBright.copy(alpha = if (jade.isDark) 0.55f else 0.35f),
                            jade.glowEnd.copy(alpha = if (jade.isDark) 0.8f else 0.55f),
                            jade.borderBright.copy(alpha = if (jade.isDark) 0.55f else 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Classical ancient ink-wash architecture backdrop for the grand sticky Header Banner.
 * Light Mode: pale sky-blue (#E0F2FE / #BAE6FD) watercolor paper + monochrome architectural texture + layered sumi-e mountains, moon & three-tier pavilion eaves with mist depth.
 * Dark Mode: rich moonlit night-jade ancient pavilion photography with deep atmospheric left veil.
 */
@Composable
private fun InkArchitectureBannerBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    Box(modifier = modifier) {
        if (isDark) {
            Image(
                painter = painterResource(id = R.drawable.img_town_banner_1796657521665),
                contentDescription = stringResource(R.string.cd_header_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xFF0D1B22).copy(alpha = 0.88f),
                            0.52f to Color(0xFF0D1B22).copy(alpha = 0.58f),
                            1.0f to Color(0xFF0D1B22).copy(alpha = 0.25f)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF0D1B22).copy(alpha = 0.35f),
                            0.5f to Color.Transparent,
                            1.0f to Color(0xFF0D1B22).copy(alpha = 0.72f)
                        )
                    )
            )
        } else {
            // Soft sky-blue watercolor paper base
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFFF0F9FF),
                            0.52f to Color(0xFFE0F2FE),
                            1.0f to Color(0xFFBAE6FD)
                        )
                    )
            )
            // Clear monochrome ancient architecture ink texture with depth
            Image(
                painter = painterResource(id = R.drawable.img_town_banner_1796657521665),
                contentDescription = stringResource(R.string.cd_header_banner),
                contentScale = ContentScale.Crop,
                colorFilter = grayscaleFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.24f)
            )
            // Layered sumi-e mountains, drifting mist, curved classical pavilion & moon on the right
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Distant ink-wash mountain ridge (far layer)
                val farPeak = Path().apply {
                    moveTo(w * 0.18f, h)
                    quadraticTo(w * 0.38f, h * 0.42f, w * 0.54f, h * 0.62f)
                    quadraticTo(w * 0.72f, h * 0.18f, w * 0.90f, h * 0.46f)
                    lineTo(w, h * 0.36f)
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = farPeak,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF0284C7).copy(alpha = 0.18f),
                            Color(0xFF7DD3FC).copy(alpha = 0.05f)
                        )
                    )
                )

                // Mid-ground mountain slope for layered depth
                val midPeak = Path().apply {
                    moveTo(w * 0.44f, h)
                    quadraticTo(w * 0.60f, h * 0.56f, w * 0.76f, h * 0.70f)
                    quadraticTo(w * 0.89f, h * 0.48f, w, h * 0.60f)
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = midPeak,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF0369A1).copy(alpha = 0.18f),
                            Color(0xFF0C4A6E).copy(alpha = 0.06f)
                        )
                    )
                )

                // Soft glowing pale moon disc behind the pavilion
                drawCircle(
                    color = Color.White.copy(alpha = 0.80f),
                    radius = h * 0.21f,
                    center = Offset(w * 0.78f, h * 0.31f)
                )

                // Classical curved multi-tier pavilion silhouette (Kiến trúc cổ thủy mặc)
                val roofInk = Color(0xFF0C4A6E).copy(alpha = 0.28f)
                val bodyInk = Color(0xFF0C4A6E).copy(alpha = 0.16f)

                // Spire finial
                drawLine(
                    color = roofInk,
                    start = Offset(w * 0.77f, h * 0.24f),
                    end = Offset(w * 0.77f, h * 0.34f),
                    strokeWidth = 2.2f
                )

                // Top curved eave
                val topRoof = Path().apply {
                    moveTo(w * 0.68f, h * 0.50f)
                    quadraticTo(w * 0.74f, h * 0.44f, w * 0.77f, h * 0.33f)
                    quadraticTo(w * 0.80f, h * 0.44f, w * 0.86f, h * 0.50f)
                    quadraticTo(w * 0.77f, h * 0.46f, w * 0.68f, h * 0.50f)
                    close()
                }
                drawPath(topRoof, color = roofInk)

                drawRect(
                    color = bodyInk,
                    topLeft = Offset(w * 0.73f, h * 0.48f),
                    size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.12f)
                )

                // Middle curved eave
                val midRoof = Path().apply {
                    moveTo(w * 0.63f, h * 0.68f)
                    quadraticTo(w * 0.73f, h * 0.61f, w * 0.77f, h * 0.53f)
                    quadraticTo(w * 0.81f, h * 0.61f, w * 0.91f, h * 0.68f)
                    quadraticTo(w * 0.77f, h * 0.64f, w * 0.63f, h * 0.68f)
                    close()
                }
                drawPath(midRoof, color = roofInk)

                // Lower base & pillars
                drawRect(
                    color = bodyInk,
                    topLeft = Offset(w * 0.695f, h * 0.66f),
                    size = androidx.compose.ui.geometry.Size(w * 0.15f, h * 0.34f)
                )

                // Secondary courtyard side roof
                val sideRoof = Path().apply {
                    moveTo(w * 0.52f, h * 0.83f)
                    quadraticTo(w * 0.60f, h * 0.77f, w * 0.64f, h * 0.72f)
                    quadraticTo(w * 0.68f, h * 0.77f, w * 0.74f, h * 0.83f)
                    close()
                }
                drawPath(sideRoof, color = roofInk.copy(alpha = 0.22f))

                // Soft ivory mist veil across left text region so text stays crisp
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.0f to Color(0xFFF8FAFC).copy(alpha = 0.84f),
                        0.48f to Color(0xFFE0F2FE).copy(alpha = 0.46f),
                        0.76f to Color(0xFFE0F2FE).copy(alpha = 0.08f),
                        1.0f to Color.Transparent
                    )
                )
            }
        }
    }
}

/**
 * Fixed 5-Tab Bottom Navigation Bar with classical names:
 * Tàng Kinh • Căn Cốt • Tiểu Viện (center elevated) • Linh Điền • Phường Thị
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(jade.headerSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            jade.borderBright.copy(alpha = if (jade.isDark) 0.55f else 0.32f),
                            jade.glowEnd.copy(alpha = if (jade.isDark) 0.85f else 0.52f),
                            jade.borderBright.copy(alpha = if (jade.isDark) 0.55f else 0.32f),
                            Color.Transparent
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(66.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val isCenter = tab == BottomTab.HOME
                val icon = when (tab) {
                    BottomTab.MARTIAL -> if (isSelected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
                    BottomTab.STATS -> if (isSelected) Icons.Filled.BarChart else Icons.Outlined.BarChart
                    BottomTab.HOME -> if (isSelected) Icons.Filled.SelfImprovement else Icons.Outlined.SelfImprovement
                    BottomTab.FARM -> if (isSelected) Icons.Filled.Agriculture else Icons.Outlined.Agriculture
                    BottomTab.TOWN -> if (isSelected) Icons.Filled.AccountBalance else Icons.Outlined.AccountBalance
                }
                val showDot = when (tab) {
                    BottomTab.FARM -> readyHarvestCount > 0
                    BottomTab.HOME -> canBreakthrough
                    BottomTab.TOWN -> hasPendingIncome
                    else -> false
                }

                if (isCenter) {
                    Box(
                        modifier = Modifier
                            .weight(1.18f)
                            .height(64.dp)
                            .clickable { onSelectTab(tab) }
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.offset(y = (-6).dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .shadow(
                                        elevation = if (isSelected) 10.dp else 4.dp,
                                        shape = CircleShape,
                                        ambientColor = jade.glowStart,
                                        spotColor = jade.glowStart
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) {
                                            Brush.linearGradient(listOf(jade.glowStart, jade.glowEnd))
                                        } else {
                                            Brush.linearGradient(
                                                listOf(jade.cardElevated, MaterialTheme.colorScheme.surface)
                                            )
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else jade.borderBright.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) jade.onGlowText else jade.accentText,
                                    modifier = Modifier.size(25.dp)
                                )
                                if (showDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-6).dp, y = 6.dp)
                                            .clip(CircleShape)
                                            .background(jade.goldBtnStart)
                                            .border(1.dp, jade.headerSurface, CircleShape)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                color = if (isSelected) jade.accentText else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (isSelected) jade.glowStart.copy(alpha = if (jade.isDark) 0.22f else 0.14f)
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) jade.accentText else jade.inkMuted,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (showDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 3.dp, y = (-2).dp)
                                            .clip(CircleShape)
                                            .background(jade.statusSuccess)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                ),
                                color = if (isSelected) jade.accentText else jade.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
