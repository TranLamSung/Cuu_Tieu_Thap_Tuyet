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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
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
import com.example.ui.theme.WuxiaMonoFamily

/**
 * Fixed persistent Header pinned across all 5 tabs — sharp square classical wuxia aesthetic:
 * 1. Tier 1 — Grand Classical Ink-Wash Banner (122.dp, double border + corner seal brackets):
 *    - Top-left: Region label (THÔN THANH KHÊ) with diamond seal mark
 *    - Middle: Calendar (Năm • Tháng • Ngày) & Age/Lifespan (Thọ 16/80)
 *    - Bottom: Large Serif Character Name + Calligraphy Brush icon + Hyphenated Realm Seal
 *    - Top-right: Single Bagua/Taiji ancient seal button (Settings)
 * 2. Tier 2 — 3 Sharp Square Horizontal Status Bars (NO stat names shown):
 *    - Centered: current/max (e.g. `100/100`)
 *    - Right: regen rate in parentheses (e.g. `(+0.09/s)`)
 *    - Dynamic 3rd bar palette: Khí Huyết (deep red), Nội Kình (pale yellow), Hóa Kình (pale celadon), Chân Khí (milky white)
 * 3. Tier 3 — Unified Full-Width Sharp Resource Bar:
 *    - Left: `[Icon Vàng] 1 | [Icon Bạc] 212 | [Icon Đồng] 132`
 *    - Right: `+ 0 [Icon Đồng]/s`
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
    val (regionTitle, bannerDrawableRes) = remember(selectedTab, activeBuilding) {
        resolveHeaderLocation(selectedTab, activeBuilding)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(jade.headerSurface)
            .statusBarsPadding()
    ) {
        // TIER 1 — Grand Classical Ink-Wash Architecture Banner (122.dp, sharp square double frame)
        val bannerOuter = if (jade.isDark) jade.borderBright.copy(alpha = 0.62f) else Color(0xFF0284C7).copy(alpha = 0.55f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 5.dp)
                .height(122.dp)
                .clip(RectangleShape)
                .ancientDoubleFrame(
                    outerColor = bannerOuter,
                    innerColor = bannerOuter.copy(alpha = 0.32f),
                    cornerAccentColor = if (jade.isDark) jade.glowEnd else Color(0xFF0369A1),
                    outerWidth = 1.1.dp,
                    inset = 3.5.dp,
                    cornerLength = 9.dp
                )
        ) {
            InkArchitectureBannerBackdrop(
                isDark = jade.isDark,
                bannerDrawableRes = bannerDrawableRes,
                modifier = Modifier.fillMaxSize()
            )

            // Spacious vertical layout: Region -> Calendar & Age/Lifespan -> Large Name + Realm
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 15.dp, end = 15.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top group: Region label + Calendar & Age/Lifespan
                Column(
                    modifier = Modifier.padding(end = 46.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("header_region_label")
                    ) {
                        RegionSealDiamond(
                            tint = if (jade.isDark) jade.glowEnd else Color(0xFF0284C7),
                            size = 7.dp
                        )
                        Text(
                            text = regionTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 1.6.sp
                            ),
                            color = if (jade.isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1),
                            maxLines = 1
                        )
                    }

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
                                fontSize = 10.5.sp,
                                fontFeatureSettings = "tnum"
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
                                    else Color(0xFF0284C7).copy(alpha = 0.40f)
                                )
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
                                fontSize = 10.5.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (state.isDeceased) {
                                jade.statusDanger
                            } else if (jade.isDark) {
                                Color(0xFFBAE6FD)
                            } else {
                                Color(0xFF334155)
                            },
                            maxLines = 1
                        )
                    }
                }

                // Bottom group: Large Classical Serif Character Name + Brush Pen (with clearance for bottom-right realm seal)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 132.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clickable(onClick = onEditNameClick)
                            .padding(end = 3.dp, top = 2.dp, bottom = 2.dp)
                            .testTag("character_name_button")
                    ) {
                        Text(
                            text = state.characterName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 23.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        BrushPenIcon(
                            tint = if (jade.isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                            contentDescription = stringResource(R.string.cd_rename_character),
                            size = 14.dp
                        )
                    }
                }
            }

            // Sharp Square Ancient Realm Stamp Seal anchored flush to bottom-right corner of Banner
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 5.dp, bottom = 5.dp)
                    .background(
                        if (jade.isDark) {
                            Brush.horizontalGradient(
                                listOf(
                                    jade.glowStart.copy(alpha = 0.28f),
                                    jade.glowEnd.copy(alpha = 0.14f)
                                )
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0369A1), Color(0xFF0284C7))
                            )
                        }
                    )
                    .ancientDoubleFrame(
                        outerColor = if (jade.isDark) jade.borderBright.copy(alpha = 0.85f) else Color(0xFF0C4A6E),
                        innerColor = Color.White.copy(alpha = if (jade.isDark) 0.25f else 0.40f),
                        cornerAccentColor = if (jade.isDark) jade.glowEnd else Color(0xFFE0F2FE),
                        outerWidth = 0.85.dp,
                        inset = 2.dp,
                        cornerLength = 4.dp
                    )
                    .padding(horizontal = 10.dp, vertical = 3.5.dp)
                    .testTag("header_realm_badge")
            ) {
                Text(
                    text = realmTitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp
                    ),
                    color = if (jade.isDark) jade.glowEnd else Color.White,
                    maxLines = 1
                )
            }

            // Single Ancient Bagua Seal Settings icon flush to top-right corner (no background/border, 48dp touch target)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clickable(onClick = onSettingsClick)
                    .padding(top = 8.dp, end = 8.dp)
                    .testTag("header_settings_button"),
                contentAlignment = Alignment.TopEnd
            ) {
                BaguaSealIcon(
                    tint = jade.accentText,
                    contentDescription = stringResource(R.string.cd_settings),
                    size = 21.dp
                )
            }
        }

        // TIER 2 — 4 Sharp Square Soft Status Bars (HP, Stamina, Satiety, Cultivation Progress)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Bar 1: Sinh Mệnh (live effective regen including Giường Nghỉ & Đói)
            val hpRatio = (state.hp / stats.maxHp).toFloat().coerceIn(0f, 1f)
            val hpCurStr = GameFormulas.formatDecimal(state.hp, 0)
            val hpMaxStr = GameFormulas.formatDecimal(stats.maxHp, 0)
            val effectiveHpRegen = if (state.isDeceased) 0.0 else GameFormulas.effectiveActivityHpRegenPerSec(state, stats)
            val hpRegenStr = GameFormulas.formatDecimal(effectiveHpRegen, 2)
            GlowingProgressBar(
                progress = hpRatio,
                startColor = if (jade.isDark) HpSoftDarkStart else HpSoftLightStart,
                endColor = if (jade.isDark) HpSoftDarkEnd else HpSoftLightEnd,
                trackColor = if (jade.isDark) Color(0xFF1A2026) else HpSoftLightTrack,
                borderColorOverride = if (jade.isDark) Color(0xFF9C4650).copy(alpha = 0.65f) else Color(0xFFD68C8C),
                height = 13.5.dp,
                labelCenter = "$hpCurStr/$hpMaxStr",
                labelRight = if (state.isDeceased) "(Tọa Hóa)" else "(+$hpRegenStr/s)",
                useLightTextOnFill = jade.isDark,
                accessibleLabel = "Sinh mệnh $hpCurStr trên $hpMaxStr, hồi $hpRegenStr mỗi giây",
                modifier = Modifier.testTag("header_hp_bar")
            )

            // Bar 2: Thể Lực (0..100, live effective regen including Giường Nghỉ & Đói)
            val stamRatio = (state.stamina / stats.maxStamina).toFloat().coerceIn(0f, 1f)
            val stCurStr = GameFormulas.formatDecimal(state.stamina, 0)
            val stMaxStr = GameFormulas.formatDecimal(stats.maxStamina, 0)
            val effectiveStamRegen = if (state.isDeceased) 0.0 else GameFormulas.effectiveActivityStaminaRegenPerSec(state, stats)
            val stRegenStr = GameFormulas.formatDecimal(effectiveStamRegen, 2)
            GlowingProgressBar(
                progress = stamRatio,
                startColor = if (jade.isDark) StaminaSoftDarkStart else StaminaSoftLightStart,
                endColor = if (jade.isDark) StaminaSoftDarkEnd else StaminaSoftLightEnd,
                trackColor = if (jade.isDark) Color(0xFF132422) else StaminaSoftLightTrack,
                borderColorOverride = if (jade.isDark) Color(0xFF3F856B).copy(alpha = 0.65f) else Color(0xFF7CB898),
                height = 13.5.dp,
                labelCenter = "$stCurStr/$stMaxStr",
                labelRight = if (state.isDeceased) "(Tọa Hóa)" else "(+$stRegenStr/s)",
                useLightTextOnFill = jade.isDark,
                accessibleLabel = "Thể lực $stCurStr trên $stMaxStr, hồi $stRegenStr mỗi giây",
                modifier = Modifier.testTag("header_stamina_bar")
            )

            // Bar 3: Độ No (0..100, <85% chậm 25%, ĐÓI -99% khi Độ No == 0)
            val satRatio = (state.satiety / stats.maxSatiety).toFloat().coerceIn(0f, 1f)
            val satCurStr = GameFormulas.formatDecimal(state.satiety, 1)
            val satMaxStr = GameFormulas.formatDecimal(stats.maxSatiety, 0)
            val satDecay = GameFormulas.formatDecimal(
                GameFormulas.satietyDecayPerGameDay(state.majorRealm) * stats.satietyDecayMultiplier,
                1
            )
            GlowingProgressBar(
                progress = satRatio,
                startColor = if (state.isStarving) jade.statusDanger else if (jade.isDark) Color(0xFF8C5D22) else Color(0xFFE7B876),
                endColor = if (state.isStarving) jade.statusDanger else if (jade.isDark) Color(0xFFB37930) else Color(0xFFF3CF95),
                trackColor = if (jade.isDark) Color(0xFF1E1912) else Color(0xFFFAF3E6),
                borderColorOverride = if (state.isStarving) jade.statusDanger else if (jade.isDark) Color(0xFFB37930).copy(alpha = 0.65f) else Color(0xFFD6A35C),
                height = 13.5.dp,
                labelCenter = if (state.isStarving) "0/$satMaxStr • ĐÓI" else "$satCurStr/$satMaxStr",
                labelRight = when {
                    state.isStarving -> "(-99%)"
                    state.isLowSatiety -> "(-25% • -$satDecay/ngày)"
                    else -> "(-$satDecay/ngày)"
                },
                useLightTextOnFill = jade.isDark || state.isStarving,
                accessibleLabel = when {
                    state.isStarving -> "Độ no 0, đang đói giảm 99% tốc độ"
                    state.isLowSatiety -> "Độ no $satCurStr trên $satMaxStr, dưới 85% giảm 25% tốc độ"
                    else -> "Độ no $satCurStr trên $satMaxStr, tiêu hao $satDecay mỗi ngày"
                },
                modifier = Modifier.testTag("header_satiety_bar")
            )

            // Bar 4: Tu Vi thống nhất (tự động đổi tên & màu theo cảnh giới)
            val resType = state.activeResourceType
            val isLocked = resType == RealmResourceType.LOCKED
            val isOvercapQi = resType == RealmResourceType.QI_BLOOD &&
                state.cultivationProgress > GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN
            val req = GameFormulas.breakthroughRequirement(state.majorRealm, state.subRealm)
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

            val centerText = when {
                isLocked -> if (state.hasJoinedSect) "Khóa (Cần Khai Mạch)" else "0/999 (Đang Khóa)"
                state.majorRealm == MajorRealm.PHAM_TRAN ->
                    "${GameFormulas.formatDecimal(state.cultivationProgress, 0)}/999"
                state.isPeakPartOne ->
                    GameFormulas.formatResourceAmount(resType, state.currentResourceAmount)
                else ->
                    "${GameFormulas.formatResourceAmount(resType, state.currentResourceAmount)}/${GameFormulas.formatDecimal(req, 0)}"
            }
            val isMeditating = state.isCultivating &&
                state.courtyardActivity == com.example.model.CourtyardActivity.MEDITATING_ON_MAT
            val ratePerSec = if (isMeditating && !state.isDeceased && !isLocked) {
                val speedMult = GameFormulas.effectiveCultivationSpeedMultiplier(state, stats)
                if (state.majorRealm == MajorRealm.PHAM_TRAN) {
                    val buff = GameFormulas.voQuanTrainingBuff(state)
                    val essencePerCycle = 49.5 + buff * 20.0
                    (essencePerCycle * speedMult) / GameCatalog.ESSENCE_PER_QI_BLOOD / GameCatalog.CHU_THIEN_DURATION_SEC
                } else {
                    (stats.cycleYieldEstimate * speedMult) / GameCatalog.CHU_THIEN_DURATION_SEC
                }
            } else 0.0
            val rightText = when {
                state.isDeceased -> "(Tọa Hóa)"
                isLocked -> "(Đang Khóa)"
                state.isPeakPartOne && !isMeditating -> "(Viên mãn)"
                isMeditating -> "(+${GameFormulas.formatDecimal(ratePerSec, 2)}/s)"
                else -> "(+0.00/s)"
            }

            GlowingProgressBar(
                progress = resRatio,
                startColor = barStart,
                endColor = barEnd,
                trackColor = barTrack,
                borderColorOverride = barBorder,
                height = 13.5.dp,
                labelCenter = centerText,
                labelRight = rightText,
                isLocked = isLocked,
                showShimmer = isMeditating && !state.isDeceased,
                useLightTextOnFill = lightOnFill,
                accessibleLabel = "${resType.displayName} $centerText $rightText",
                modifier = Modifier.testTag("header_resource_bar")
            )
        }

        // Sharp hairline dividing status bars from unified currency strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(jade.borderBright.copy(alpha = if (jade.isDark) 0.36f else 0.35f))
        )

        // TIER 3 — Single Unified Full-Width Resource Bar: [Vàng] X | [Bạc] Y | [Đồng] Z   + 0 [Đồng]/s
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (jade.isDark) Color(0xFF0A161C)
                    else Color(0xFFE0F2FE).copy(alpha = 0.58f)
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

        // Double hairline bottom edge closing the fixed Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.2.dp)
                .background(jade.borderBright.copy(alpha = if (jade.isDark) 0.62f else 0.50f))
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

/**
 * Dynamic 3rd bar color mapping strictly matching user specification:
 * - Khí Huyết -> Đỏ đậm cổ điển (deep wine/cinnabar red)
 * - Nội Kình  -> Vàng nhạt (pale imperial gold)
 * - Hóa Kình  -> Lục ngọc nhạt (pale celadon bridging Nội Kình & Chân Khí)
 * - Chân Khí  -> Trắng sữa ngà ngọc (milky jade white)
 */
private fun resolveEnergyBarPalette(
    resType: RealmResourceType,
    isOvercapQi: Boolean,
    isDark: Boolean
): EnergyBarPalette = when (resType) {
    RealmResourceType.LOCKED -> EnergyBarPalette(
        start = Color(0xFF94A3B8),
        end = Color(0xFFCBD5E1),
        track = if (isDark) Color(0xFF15222A) else Color(0xFFE7EFF5),
        border = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8),
        lightTextOnFill = isDark
    )
    RealmResourceType.QI_BLOOD -> EnergyBarPalette(
        start = if (isOvercapQi) QiBloodOvercap else QiBloodStart,
        end = if (isOvercapQi) QiBloodStart else QiBloodEnd,
        track = if (isDark) Color(0xFF231317) else Color(0xFFF3E4E6),
        border = if (isDark) Color(0xFFA63440) else Color(0xFF7F1D26).copy(alpha = 0.85f),
        lightTextOnFill = true
    )
    RealmResourceType.INTERNAL_FORCE -> EnergyBarPalette(
        start = if (isDark) Color(0xFFCBB66E) else InternalForceStart,
        end = if (isDark) Color(0xFFE2D08E) else InternalForceEnd,
        track = if (isDark) Color(0xFF222015) else Color(0xFFFAF6E6),
        border = if (isDark) Color(0xFFCBB66E).copy(alpha = 0.80f) else Color(0xFFC7B267),
        lightTextOnFill = false
    )
    RealmResourceType.TRANSFORM_FORCE -> EnergyBarPalette(
        start = if (isDark) Color(0xFF6B8E7A) else TransformForceStart,
        end = if (isDark) Color(0xFF8AA896) else TransformForceEnd,
        track = if (isDark) Color(0xFF16221C) else Color(0xFFEDF4EF),
        border = if (isDark) Color(0xFF8AA896).copy(alpha = 0.72f) else Color(0xFF8FB09C),
        lightTextOnFill = false
    )
    RealmResourceType.TRUE_QI -> EnergyBarPalette(
        start = TrueQiStart,
        end = TrueQiEnd,
        track = if (isDark) Color(0xFF25323B) else Color(0xFFD2E1EC),
        border = if (isDark) Color(0xFFE5DFCE) else Color(0xFF9FB4C4),
        lightTextOnFill = false
    )
}

private fun resolveHeaderLocation(
    selectedTab: BottomTab,
    activeBuilding: TownBuilding?
): Pair<String, Int> = when (selectedTab) {
    BottomTab.HOME -> "TIỂU VIỆN THANH KHÊ" to R.drawable.img_banner_courtyard_1796799721159
    BottomTab.MARTIAL -> "TÀNG KINH LÂU" to R.drawable.img_banner_pavilion_1796799723879
    BottomTab.STATS -> "TỊNH THẤT CĂN CỐT" to R.drawable.img_banner_courtyard_1796799721159
    BottomTab.FARM -> "LINH ĐIỀN THANH KHÊ" to R.drawable.img_farm_banner_1796657520492
    BottomTab.TOWN -> when (activeBuilding) {
        null -> "THANH KHÊ ĐỊA ĐỒ" to R.drawable.img_town_banner_1796657521665
        TownBuilding.MARTIAL_HALL -> "VÕ QUÁN THANH KHÊ" to R.drawable.img_banner_pavilion_1796799723879
        TownBuilding.MANUAL_SHOP -> "TÀNG THƯ CÁC" to R.drawable.img_banner_pavilion_1796799723879
        TownBuilding.ALCHEMY_SHOP -> "ĐAN DƯỢC ĐƯỜNG" to R.drawable.img_banner_pavilion_1796799723879
        TownBuilding.EQUIPMENT_SHOP -> "THẦN BINH PHỔ" to R.drawable.img_banner_pavilion_1796799723879
        TownBuilding.INN -> "THANH KHÊ TỬU QUÁN" to R.drawable.img_town_banner_1796657521665
        TownBuilding.ESTATE -> "KHU SẢN NGHIỆP" to R.drawable.img_town_banner_1796657521665
        TownBuilding.MARKET -> "THƯƠNG THỊ THANH KHÊ" to R.drawable.img_town_banner_1796657521665
        TownBuilding.VILLAGE_JOBS -> "THÔN XÃ ỦY THÁC" to R.drawable.img_town_banner_1796657521665
    }
}

/**
 * Classical ancient ink-wash architecture backdrop for the grand sticky Header Banner.
 */
@Composable
private fun InkArchitectureBannerBackdrop(
    isDark: Boolean,
    bannerDrawableRes: Int,
    modifier: Modifier = Modifier
) {
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    Box(modifier = modifier) {
        if (isDark) {
            Image(
                painter = painterResource(id = bannerDrawableRes),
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
            Image(
                painter = painterResource(id = bannerDrawableRes),
                contentDescription = stringResource(R.string.cd_header_banner),
                contentScale = ContentScale.Crop,
                colorFilter = grayscaleFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.28f)
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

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

                drawCircle(
                    color = Color.White.copy(alpha = 0.80f),
                    radius = h * 0.21f,
                    center = Offset(w * 0.78f, h * 0.31f)
                )

                val roofInk = Color(0xFF0C4A6E).copy(alpha = 0.28f)
                val bodyInk = Color(0xFF0C4A6E).copy(alpha = 0.16f)

                drawLine(
                    color = roofInk,
                    start = Offset(w * 0.77f, h * 0.24f),
                    end = Offset(w * 0.77f, h * 0.34f),
                    strokeWidth = 2.2f
                )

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
                    size = Size(w * 0.08f, h * 0.12f)
                )

                val midRoof = Path().apply {
                    moveTo(w * 0.63f, h * 0.68f)
                    quadraticTo(w * 0.73f, h * 0.61f, w * 0.77f, h * 0.53f)
                    quadraticTo(w * 0.81f, h * 0.61f, w * 0.91f, h * 0.68f)
                    quadraticTo(w * 0.77f, h * 0.64f, w * 0.63f, h * 0.68f)
                    close()
                }
                drawPath(midRoof, color = roofInk)

                drawRect(
                    color = bodyInk,
                    topLeft = Offset(w * 0.695f, h * 0.66f),
                    size = Size(w * 0.15f, h * 0.34f)
                )

                val sideRoof = Path().apply {
                    moveTo(w * 0.52f, h * 0.83f)
                    quadraticTo(w * 0.60f, h * 0.77f, w * 0.64f, h * 0.72f)
                    quadraticTo(w * 0.68f, h * 0.77f, w * 0.74f, h * 0.83f)
                    close()
                }
                drawPath(sideRoof, color = roofInk.copy(alpha = 0.22f))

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
 * Fixed 5-Tab Classical Square Bottom Navigation Bar (0dp sharp corners, vertical dividers,
 * custom ancient Canvas icons, active top seal accent bar):
 * Tàng Kinh | Căn Cốt | Tiểu Viện | Linh Điền | Phường Thị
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
    val dividerColor = jade.borderBright.copy(alpha = if (jade.isDark) 0.32f else 0.34f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(jade.headerSurface)
    ) {
        // Sharp top double hairline border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.25.dp)
                .background(jade.borderBright.copy(alpha = if (jade.isDark) 0.65f else 0.52f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(62.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab.entries.forEachIndexed { index, tab ->
                val isSelected = tab == selectedTab
                val isCenter = tab == BottomTab.HOME
                val showDot = when (tab) {
                    BottomTab.FARM -> readyHarvestCount > 0
                    BottomTab.HOME -> canBreakthrough
                    BottomTab.TOWN -> hasPendingIncome
                    else -> false
                }
                val dotColor = if (tab == BottomTab.HOME) jade.goldBtnStart else jade.statusSuccess

                val cellBg = when {
                    isSelected -> Brush.verticalGradient(
                        listOf(
                            jade.glowStart.copy(alpha = if (jade.isDark) 0.26f else 0.17f),
                            jade.glowStart.copy(alpha = if (jade.isDark) 0.08f else 0.04f)
                        )
                    )
                    isCenter -> Brush.verticalGradient(
                        listOf(
                            jade.softSky.copy(alpha = if (jade.isDark) 0.25f else 0.38f),
                            Color.Transparent
                        )
                    )
                    else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }

                val tint = if (isSelected) jade.accentText else jade.inkMuted

                Box(
                    modifier = Modifier
                        .weight(if (isCenter) 1.08f else 1f)
                        .fillMaxHeight()
                        .background(cellBg)
                        .then(
                            if (isSelected) {
                                Modifier.ancientDoubleFrame(
                                    outerColor = jade.accentText.copy(alpha = if (jade.isDark) 0.72f else 0.55f),
                                    innerColor = Color.Transparent,
                                    cornerAccentColor = jade.accentText,
                                    outerWidth = 0.75.dp,
                                    cornerLength = 5.dp,
                                    drawInnerLine = false
                                )
                            } else Modifier
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    // Crisp top highlight bar + tiny diamond ornament on active tab
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(jade.glowStart, jade.glowEnd, jade.glowStart)
                                    )
                                )
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AncientTabIcon(
                                tab = tab,
                                tint = tint,
                                selected = isSelected,
                                contentDescription = tab.title,
                                size = if (isCenter) 23.dp else 20.dp
                            )
                            if (showDot) {
                                // Sharp square ancient diamond seal dot
                                RegionSealDiamond(
                                    tint = dotColor,
                                    size = 7.dp,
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
                                letterSpacing = 0.25.sp
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Delicate vertical divider between adjacent rectangular tab cells
                if (index < BottomTab.entries.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(0.75.dp)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp)
                            .background(dividerColor)
                    )
                }
            }
        }
    }
}
