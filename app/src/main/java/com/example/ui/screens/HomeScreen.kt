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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.RealmResourceType
import com.example.ui.components.ActionQiIcon
import com.example.ui.components.BreakthroughSealIcon
import com.example.ui.components.JadeGlowButton
import com.example.ui.components.RegionSealDiamond
import com.example.ui.components.SeclusionSealIcon
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.formatClassicalRealmTitle
import com.example.ui.theme.InternalForceStart
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.QiBloodEnd
import com.example.ui.theme.QiBloodStart
import com.example.ui.theme.TransformForceStart
import com.example.ui.theme.WuxiaMonoFamily
import com.example.viewmodel.FloatingGain
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Tab 3 [Tiểu Viện] — Classical sharp-square Wuxia scroll layout:
 * - Expansive `weight(1f)` double-bordered courtyard scroll frame.
 * - Center meditating cultivator illustration framed by a softly glowing
 *   **Circular Progress Ring** (replaces the removed horizontal `0.0s / 9.0s` bar).
 * - Cultivation Technique Info:
 *   + Title: `Minh Kình - Hậu Kỳ` (dynamic hyphenated realm + stage)
 *   + Subtitle: `Tâm pháp: Thanh Phong Thổ Nạp Quyết (Tiểu thành)` (mastery in parentheses, no `+X/chu thiên`)
 * - 2 sharp square double-framed button rows docked cleanly above the 5-tab bar:
 *   + Top row:
 *     - Left: Dynamic action (`Rèn Thể` / `Vận Công` / `Vận Kình` / `Chu Thiên`) + stamina cost below
 *     - Right: Minimalist `Bế Quan` (Icon + label ONLY — cost hidden on button face)
 *   + Bottom row: Full-width `Đột Phá` (shows ONLY centered text `Đột Phá` when eligible!)
 */
@Composable
fun HomeScreen(
    state: GameState,
    stats: ComputedStats,
    floatingGains: List<FloatingGain>,
    onCultivate: () -> Unit,
    onAutoCultivateClick: () -> Unit,
    onOpenAutoPackDialog: () -> Unit,
    onBreakthroughClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val resType = state.activeResourceType
    val isLocked = resType == RealmResourceType.LOCKED
    val cycleProgress = (state.cycleElapsedSec / GameCatalog.CHU_THIEN_DURATION_SEC)
        .toFloat()
        .coerceIn(0f, 1f)
    val preview = GameFormulas.breakthroughPreview(state)

    // Resolve active cultivation technique name + mastery stage in parentheses
    val mainArtId = state.equippedCongPhapIds.firstOrNull() ?: state.equippedVoKyIds.firstOrNull()
    val mainArtDef = mainArtId?.let { GameCatalog.martialArtById(it) }
    val mainArtMasteryLabel = mainArtId
        ?.let { state.ownedMartialArts[it]?.masteryXp }
        ?.let { xp -> formatMasteryStageInParens(GameFormulas.masteryStage(xp).label) }
    val techniqueLine = if (mainArtDef != null && mainArtMasteryLabel != null) {
        "Tâm pháp: ${mainArtDef.name} ($mainArtMasteryLabel)"
    } else if (mainArtDef != null) {
        "Tâm pháp: ${mainArtDef.name}"
    } else {
        "Tâm pháp: Chưa gắn tâm pháp"
    }

    val realmTitle = remember(state.majorRealm, state.subRealm) {
        formatClassicalRealmTitle(state.majorRealm, state.subRealm)
    }

    val cultivatorDrawable = if (jade.isDark) {
        R.drawable.img_cultivator_meditate_1796657519602
    } else {
        R.drawable.img_cultivator_ink_light_1796694716548
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val compactVertical = maxHeight < 340.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (compactVertical) Modifier.verticalScroll(rememberScrollState())
                    else Modifier
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // 1. Centerpiece Classical Scroll Stage with Circular Chu Thiên Progress Ring
            CultivatorRingStage(
                state = state,
                resType = resType,
                isLocked = isLocked,
                cycleProgress = if (state.isCultivating) cycleProgress else 0f,
                realmTitle = realmTitle,
                techniqueLine = techniqueLine,
                cultivatorDrawable = cultivatorDrawable,
                floatingGains = floatingGains,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (compactVertical) Modifier.height(250.dp)
                        else Modifier.weight(1f)
                    )
            )

            // 2. Sharp Square Classical Action Buttons docked right above Bottom Nav
            val hitQiCap = state.majorRealm == MajorRealm.PHAM_NHAN &&
                state.qiBlood >= GameCatalog.PHAM_NHAN_MAX_QI_BLOOD
            val hasAutoTime = state.autoCultivateRemainingSec > 0.0
            val autoSecondsLeft = ceil(state.autoCultivateRemainingSec).toInt()
            val autoTimeLabel = formatAutoCountdown(autoSecondsLeft)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Top Row (2 sharp square buttons side-by-side)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Left Button: Shows ONLY "Vận Công" (stamina cost shown via floating text upon completion)
                    JadeGlowButton(
                        text = "Vận Công",
                        subtitle = null,
                        iconContent = { tint ->
                            ActionQiIcon(
                                majorRealm = state.majorRealm,
                                tint = tint,
                                size = 18.dp
                            )
                        },
                        enabled = !isLocked && !hitQiCap && !state.isCultivating,
                        onClick = onCultivate,
                        minHeight = 54.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cultivate_button")
                    )

                    // Right Button: Minimalist `Bế Quan` (Icon + Label ONLY — cost hidden on button face!)
                    Box(modifier = Modifier.weight(1f)) {
                        val autoActive = state.autoCultivate && hasAutoTime
                        JadeGlowButton(
                            text = if (hasAutoTime) {
                                "${stringResource(R.string.action_seclusion)} · $autoTimeLabel"
                            } else {
                                stringResource(R.string.action_seclusion)
                            },
                            iconContent = { tint ->
                                SeclusionSealIcon(
                                    tint = tint,
                                    isActive = autoActive,
                                    size = 18.dp
                                )
                            },
                            enabled = autoActive,
                            clickableWhenDimmed = true,
                            accentStart = if (autoActive) jade.staminaStart else jade.glowStart,
                            accentEnd = if (autoActive) jade.staminaEnd else jade.glowEnd,
                            onClick = onAutoCultivateClick,
                            minHeight = 54.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auto_cultivate_button")
                        )

                        // Tiny sharp square corner seal `+` only when player already has active Bế Quan time
                        if (hasAutoTime) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-3).dp, y = 3.dp)
                                    .size(18.dp)
                                    .background(jade.goldBtnStart)
                                    .border(0.75.dp, Color.White.copy(alpha = 0.85f), RectangleShape)
                                    .clickable(onClick = onOpenAutoPackDialog)
                                    .testTag("auto_add_time_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Gia hạn thời gian bế quan",
                                    tint = jade.goldBtnText,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Row: Full-width [Đột Phá] button
                // When ready to breakthrough -> shows ONLY the single centered word `Đột Phá`!
                val isReadyBreakthrough = preview.canBreakthrough && !state.isPeakPartOne
                JadeGlowButton(
                    text = when {
                        state.isPeakPartOne -> "Viên Mãn"
                        else -> stringResource(R.string.action_breakthrough)
                    },
                    subtitle = if (isReadyBreakthrough || state.isPeakPartOne) {
                        null
                    } else if (isLocked) {
                        "Chưa nhập môn • Chạm xem điều kiện"
                    } else {
                        "${GameFormulas.formatResourceAmount(resType, preview.currentAmount)}/${GameFormulas.formatDecimal(preview.requiredAmount, 0)} • Chạm xem điều kiện"
                    },
                    iconContent = if (isReadyBreakthrough || state.isPeakPartOne) {
                        null
                    } else {
                        { tint -> BreakthroughSealIcon(tint = tint, size = 16.dp) }
                    },
                    enabled = isReadyBreakthrough || state.isPeakPartOne,
                    clickableWhenDimmed = true,
                    accentStart = jade.goldBtnStart,
                    accentEnd = jade.goldBtnEnd,
                    contentColorOverride = jade.goldBtnText,
                    onClick = onBreakthroughClick,
                    minHeight = 52.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("breakthrough_button")
                )
            }
        }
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
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val stageBg = if (jade.isDark) {
        Brush.radialGradient(
            listOf(Color(0xFF152C38), Color(0xFF0D1B22))
        )
    } else {
        Brush.radialGradient(
            listOf(Color(0xFFFFFFFF), Color(0xFFF0F8FD), Color(0xFFE6F3FB))
        )
    }
    val frameColor = if (state.isCultivating) {
        jade.borderBright
    } else {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.48f else 0.50f)
    }

    Box(
        modifier = modifier
            .clip(RectangleShape)
            .background(stageBg)
            .ancientDoubleFrame(
                outerColor = frameColor,
                innerColor = frameColor.copy(alpha = 0.28f),
                cornerAccentColor = if (state.isCultivating) jade.accentText else frameColor,
                outerWidth = if (state.isCultivating) 1.25.dp else 1.dp,
                inset = 4.dp,
                cornerLength = 11.dp
            )
            .testTag("cultivator_stage")
    ) {
        // Subtle traditional ink-wash background mountain watermark inside courtyard scroll
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val mistColor = if (jade.isDark) Color(0xFF38BDF8).copy(alpha = 0.05f) else Color(0xFF0284C7).copy(alpha = 0.055f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(mistColor, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.44f),
                    radius = size.minDimension * 0.56f
                ),
                radius = size.minDimension * 0.56f,
                center = Offset(w * 0.5f, h * 0.44f)
            )
        }

        // Sharp square poetic posture seal at top-left (NO "Tự động: BẬT" anywhere!)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(11.dp)
                .background(
                    if (jade.isDark) Color(0xFF0D1B22).copy(alpha = 0.80f)
                    else Color.White.copy(alpha = 0.88f)
                )
                .border(
                    width = 0.8.dp,
                    color = if (state.isCultivating) jade.borderBright else jade.borderSubtle,
                    shape = RectangleShape
                )
                .padding(horizontal = 9.dp, vertical = 3.5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RegionSealDiamond(
                    tint = when {
                        isLocked -> jade.inkMuted
                        state.isCultivating -> jade.glowStart
                        else -> jade.statusSuccess
                    },
                    size = 6.dp
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        isLocked -> "Chưa Nhập Môn"
                        state.isCultivating -> "Hành Chu Thiên"
                        state.isPeakPartOne -> "Tiên Thiên Viên Mãn"
                        else -> "Tĩnh Tọa Tiểu Viện"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.35.sp
                    ),
                    color = if (state.isCultivating) jade.accentText else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Main vertical arrangement: Centered Circular Meditating Portrait + Ring above Technique Info
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Flexible area holding the circular meditating illustration + glowing Chu Thiên Ring
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val ringOuterDiameter = min(maxWidth * 0.84f, maxHeight * 0.96f).coerceIn(136.dp, 310.dp)
                val portraitDiameter = ringOuterDiameter - 26.dp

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
                    // Meditating cultivator image framed inside the circular ring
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

                    // Subtle rim vignette blending the portrait smoothly into the glowing ring
                    Box(
                        modifier = Modifier
                            .size(portraitDiameter)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    0.0f to Color.Transparent,
                                    0.78f to Color.Transparent,
                                    1.0f to if (jade.isDark) {
                                        Color(0xFF0D1B22).copy(alpha = 0.55f)
                                    } else {
                                        Color(0xFFE0F2FE).copy(alpha = 0.42f)
                                    }
                                )
                            )
                    )

                    // Luminous Circular Chu Thiên Progress Ring & subtle orbiting qi motes
                    ChuThienCircularProgressRing(
                        progress = cycleProgress,
                        isCultivating = state.isCultivating,
                        isLocked = isLocked,
                        resourceType = resType,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Classical Cultivation Technique Info Block
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Flanking classical hairline ornaments around `Minh Kình - Hậu Kỳ`
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OrnamentalHairline(
                        color = jade.borderBright.copy(alpha = if (jade.isDark) 0.50f else 0.55f),
                        reverse = false
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = realmTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = jade.accentText,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("home_realm_title")
                    )
                    Spacer(Modifier.width(8.dp))
                    OrnamentalHairline(
                        color = jade.borderBright.copy(alpha = if (jade.isDark) 0.50f else 0.55f),
                        reverse = true
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = techniqueLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Normal,
                        letterSpacing = 0.2.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_technique_info")
                )
            }
        }

        // Rising glowing floating numbers upon completing each 9-second Chu Thiên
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
                    .width(24.dp)
                    .height(0.9.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, color)))
            )
            Spacer(Modifier.width(3.dp))
            RegionSealDiamond(tint = color, size = 5.dp)
        } else {
            RegionSealDiamond(tint = color, size = 5.dp)
            Spacer(Modifier.width(3.dp))
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(0.9.dp)
                    .background(Brush.horizontalGradient(listOf(color, Color.Transparent)))
            )
        }
    }
}

/**
 * Softly glowing Circular Progress Ring running smoothly around the meditating cultivator portrait,
 * complete with engraved Bagua compass ticks, inner/outer rim hairlines, pulsing aura, and a
 * luminous leading qi-spark gliding along the circumference during Chu Thiên.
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
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCultivating) 1150 else 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_glow_pulse"
    )

    // Subtle harmonic glow color matched to current energy type (or cerulean jade on ink-wash)
    val ringPrimary = when {
        isLocked -> jade.inkMuted.copy(alpha = 0.45f)
        resourceType == RealmResourceType.QI_BLOOD -> if (jade.isDark) QiBloodEnd else QiBloodStart
        resourceType == RealmResourceType.INTERNAL_FORCE -> if (jade.isDark) Color(0xFFF3E29F) else Color(0xFFD4B24C)
        resourceType == RealmResourceType.TRANSFORM_FORCE -> if (jade.isDark) Color(0xFF9AC7AE) else TransformForceStart
        resourceType == RealmResourceType.TRUE_QI -> if (jade.isDark) Color(0xFFFFFDF8) else jade.glowStart
        else -> jade.glowStart
    }
    val ringSecondary = when {
        isLocked -> jade.inkMuted.copy(alpha = 0.25f)
        resourceType == RealmResourceType.QI_BLOOD -> Color(0xFFD96B75)
        resourceType == RealmResourceType.INTERNAL_FORCE -> InternalForceStart
        resourceType == RealmResourceType.TRUE_QI -> Color(0xFFE0F2FE)
        else -> jade.glowEnd
    }
    val trackColor = if (jade.isDark) {
        jade.borderBright.copy(alpha = 0.16f)
    } else {
        Color(0xFF0284C7).copy(alpha = 0.14f)
    }
    val hairlineColor = if (jade.isDark) {
        jade.borderBright.copy(alpha = 0.36f)
    } else {
        Color(0xFF0284C7).copy(alpha = 0.32f)
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.485f
        val ringStroke = 5.5.dp.toPx()
        val ringRadius = outerR - ringStroke * 0.9f
        val innerRimRadius = ringRadius - ringStroke * 0.72f

        // 1. Soft outer ambient halo when cultivating
        if (isCultivating && !isLocked) {
            drawCircle(
                color = ringPrimary.copy(alpha = (if (jade.isDark) 0.20f else 0.14f) * glowPulse),
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = ringStroke * 2.9f)
            )
        }

        // 2. Engraved Bagua / 12-hour classical compass ticks on outer perimeter
        val tickCount = 24
        for (i in 0 until tickCount) {
            val isMajor = i % 3 == 0
            val a = (i * (360.0 / tickCount) - 90.0) * PI / 180.0
            val r1 = outerR - (if (isMajor) 2.6.dp.toPx() else 1.4.dp.toPx())
            val r2 = outerR + (if (isMajor) 1.5.dp.toPx() else 0.5.dp.toPx())
            drawLine(
                color = hairlineColor.copy(alpha = if (isMajor) 0.65f else 0.30f),
                start = Offset(cx + (cos(a) * r1).toFloat(), cy + (sin(a) * r1).toFloat()),
                end = Offset(cx + (cos(a) * r2).toFloat(), cy + (sin(a) * r2).toFloat()),
                strokeWidth = if (isMajor) 1.2.dp.toPx() else 0.75.dp.toPx()
            )
        }

        // 3. Delicate inner portrait border ring
        drawCircle(
            color = hairlineColor,
            radius = innerRimRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )

        // 4 & 5. 9 distinct separated progress segments (1 segment = 1 second of 9s Chu Thiên)
        val segmentCount = 9
        val slotAngle = 360f / segmentCount
        val gapAngle = 7f
        val segmentSweep = slotAngle - gapAngle
        val arcTopLeft = Offset(cx - ringRadius, cy - ringRadius)
        val arcSize = Size(ringRadius * 2f, ringRadius * 2f)
        val progressSegments = (animatedProgress * segmentCount).coerceIn(0f, segmentCount.toFloat())

        for (i in 0 until segmentCount) {
            val segStartAngle = -90f + (gapAngle / 2f) + (i * slotAngle)

            // Recessed track segment
            drawArc(
                color = trackColor,
                startAngle = segStartAngle,
                sweepAngle = segmentSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = ringStroke, cap = StrokeCap.Butt)
            )
            // Subtle inner/outer segment definition edge so 9 segments stand out crisply
            drawArc(
                color = hairlineColor.copy(alpha = 0.42f),
                startAngle = segStartAngle,
                sweepAngle = segmentSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 0.8.dp.toPx(), cap = StrokeCap.Butt)
            )

            // Active luminous segment fill
            if (!isLocked && isCultivating) {
                val segFill = (progressSegments - i).coerceIn(0f, 1f)
                if (segFill > 0.005f) {
                    val fillSweep = segmentSweep * segFill

                    // Translucent ambient glow beneath active segment
                    drawArc(
                        color = ringPrimary.copy(alpha = (if (jade.isDark) 0.42f else 0.30f) * glowPulse),
                        startAngle = segStartAngle,
                        sweepAngle = fillSweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = ringStroke * 2.0f, cap = StrokeCap.Butt)
                    )

                    // Crisp luminous primary segment
                    drawArc(
                        brush = Brush.sweepGradient(
                            0.0f to ringSecondary,
                            0.5f to ringPrimary,
                            1.0f to ringSecondary,
                            center = Offset(cx, cy)
                        ),
                        startAngle = segStartAngle,
                        sweepAngle = fillSweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = ringStroke, cap = StrokeCap.Butt)
                    )
                }
            }
        }

        // Leading qi-spark at active tip while cultivating, or quiet breathing crown dot when idle
        if (!isLocked && isCultivating && progressSegments > 0.02f) {
            val activeIdx = (progressSegments.toInt()).coerceIn(0, segmentCount - 1)
            val activeFrac = (progressSegments - activeIdx).coerceIn(0f, 1f)
            val tipDeg = -90.0 + (gapAngle / 2.0) + (activeIdx * slotAngle) + (segmentSweep * activeFrac)
            val tipRad = tipDeg * PI / 180.0
            val tx = cx + (cos(tipRad) * ringRadius).toFloat()
            val ty = cy + (sin(tipRad) * ringRadius).toFloat()
            drawCircle(
                color = ringPrimary.copy(alpha = 0.38f * glowPulse),
                radius = ringStroke * 1.4f,
                center = Offset(tx, ty)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.95f),
                radius = ringStroke * 0.52f,
                center = Offset(tx, ty)
            )
        } else if (!isLocked) {
            drawCircle(
                color = ringPrimary.copy(alpha = 0.55f * glowPulse),
                radius = 2.6.dp.toPx(),
                center = Offset(cx, cy - ringRadius)
            )
        }
    }
}

/**
 * Luminous floating number/text rising smoothly upward in a sharp classical seal slip
 * upon completing every 9-second Chu Thiên cycle.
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
        RealmResourceType.QI_BLOOD -> if (jade.isDark) Color(0xFFFCA5A5) else QiBloodStart
        else -> if (jade.isDark) jade.glowEnd else jade.accentText
    }
    val glowColor = if (jade.isDark) textColor else Color(0xFF0284C7)

    Box(
        modifier = Modifier
            .offset { IntOffset(0, rise.value.roundToInt()) }
            .scale(scale.value)
            .alpha(alpha.value)
            .background(
                if (jade.isDark) Color(0xFF0D1B22).copy(alpha = 0.86f)
                else Color(0xFFFFFDF9).copy(alpha = 0.94f)
            )
            .ancientDoubleFrame(
                outerColor = textColor.copy(alpha = 0.85f),
                innerColor = textColor.copy(alpha = 0.30f),
                cornerAccentColor = textColor,
                outerWidth = 0.9.dp,
                inset = 2.dp,
                cornerLength = 4.dp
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
                    color = glowColor.copy(alpha = 0.35f),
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

private fun formatAutoCountdown(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return if (m > 0) "${m}p${if (s < 10) "0$s" else "$s"}s" else "${s}s"
}
