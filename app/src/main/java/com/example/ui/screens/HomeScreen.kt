package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ComputedStats
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.RealmResourceType
import com.example.ui.components.FloatingQiAuraCanvas
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.GoldIngotIcon
import com.example.ui.components.JadeGlowButton
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import com.example.viewmodel.FloatingGain
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Tab 3 [Tiểu Viện]:
 * - Full-bleed expanding (`weight(1f)` / flex-1) classical ink-wash meditating cultivator frame
 *   filling all available center space with NO "Tự động: BẬT" label and NO locked-sect notice card.
 * - Rising glowing floating number animations (+X Nội Kình / Khí Huyết) after each 9s Chu Thiên.
 * - Docked cleanly right above the 5-tab Bottom Navigation Bar (zero wasted bottom gap):
 *   1. Single Chu Thiên progress bar (`0.0s / 9.0s`)
 *   2. Top row (2 buttons side-by-side): [Vận Công] & [Tự Động]
 *   3. Bottom row (1 full-width button): [Đột Phá] (clickable even when dimmed to show missing requirements)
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
    val mainArtName = state.equippedCongPhapIds.firstOrNull()
        ?.let { GameCatalog.martialArtById(it)?.name }
        ?: state.equippedVoKyIds.firstOrNull()?.let { GameCatalog.martialArtById(it)?.name }
        ?: "Chưa gắn tâm pháp"

    val cultivatorDrawable = if (jade.isDark) {
        R.drawable.img_cultivator_meditate_1796657519602
    } else {
        R.drawable.img_cultivator_ink_light_1796694716548
    }

    val elapsedDisplay = if (state.isCultivating) {
        GameFormulas.formatDecimal(
            state.cycleElapsedSec.coerceIn(0.0, GameCatalog.CHU_THIEN_DURATION_SEC),
            1
        )
    } else {
        "0.0"
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val compactVertical = maxHeight < 360.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (compactVertical) Modifier.verticalScroll(rememberScrollState())
                    else Modifier
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // 1. Centerpiece Meditating Cultivator Stage — expands (`weight(1f)`) to fill all center space
            CultivatorStage(
                state = state,
                stats = stats,
                resType = resType,
                isLocked = isLocked,
                cycleProgress = cycleProgress,
                mainArtName = mainArtName,
                cultivatorDrawable = cultivatorDrawable,
                floatingGains = floatingGains,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (compactVertical) Modifier.height(210.dp)
                        else Modifier.weight(1f)
                    )
            )

            // 2. SINGLE Clean Chu Thiên Progress Bar directly beneath character (`0.0s / 9.0s`)
            GlowingProgressBar(
                progress = if (state.isCultivating) cycleProgress else 0f,
                startColor = if (isLocked) resType.startColor else jade.glowStart,
                endColor = if (isLocked) resType.endColor else jade.glowEnd,
                height = 24.dp,
                isLocked = isLocked,
                showShimmer = state.isCultivating,
                labelCenter = if (isLocked) "Đang Khóa • 0.0s / 9.0s" else "${elapsedDisplay}s / 9.0s",
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chu_thien_progress_bar")
            )

            // 3. TWO CLEAR BUTTON ROWS snug right above the 5-Tab Bottom Bar
            val hitQiCap = state.majorRealm == MajorRealm.PHAM_NHAN &&
                state.qiBlood >= GameCatalog.PHAM_NHAN_MAX_QI_BLOOD
            val hasAutoTime = state.autoCultivateRemainingSec > 0.0
            val autoSecondsLeft = ceil(state.autoCultivateRemainingSec).toInt()
            val autoTimeLabel = formatAutoCountdown(autoSecondsLeft)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Top Row (2 buttons side by side): [Vận Công] & [Tự Động]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Button 1: [Vận Công] (manual 1 cycle = 9s)
                    JadeGlowButton(
                        text = when {
                            state.isCultivating -> stringResource(R.string.action_cultivating)
                            hitQiCap -> "Cực Hạn 999"
                            else -> stringResource(R.string.action_cultivate)
                        },
                        subtitle = when {
                            isLocked -> "Cần nhập môn"
                            state.isCultivating -> "${elapsedDisplay}s / 9.0s"
                            hitQiCap -> "Sẵn đột phá"
                            else -> "-${GameFormulas.formatDecimal(stats.cycleStaminaCost, 0)} Thể Lực"
                        },
                        icon = Icons.Filled.SelfImprovement,
                        enabled = !isLocked && !hitQiCap && !state.isCultivating,
                        onClick = onCultivate,
                        minHeight = 54.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cultivate_button")
                    )

                    // Button 2: [Tự Động] (toggle + Gold-paid countdown directly on button)
                    Box(modifier = Modifier.weight(1f)) {
                        val autoActive = state.autoCultivate && hasAutoTime
                        JadeGlowButton(
                            text = when {
                                autoActive -> "Tự Động • $autoTimeLabel"
                                hasAutoTime -> "Tạm Dừng • $autoTimeLabel"
                                else -> stringResource(R.string.action_auto)
                            },
                            subtitle = if (hasAutoTime) {
                                if (autoActive) "Chạm để tạm dừng" else "Chạm để tiếp tục"
                            } else null,
                            subtitleContent = if (!hasAutoTime) {
                                {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "1 ",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontSize = 10.sp
                                            ),
                                            color = if (!isLocked) jade.inkMuted else jade.inkMuted.copy(alpha = 0.7f)
                                        )
                                        GoldIngotIcon(size = 11.dp)
                                        Text(
                                            text = " / 60s",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontSize = 10.sp
                                            ),
                                            color = if (!isLocked) jade.inkMuted else jade.inkMuted.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            } else null,
                            icon = if (autoActive) Icons.Filled.Pause else Icons.Filled.Autorenew,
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

                        // Subtle top-right "+" pill to buy additional Gold time when player already has remaining seconds
                        if (hasAutoTime) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(jade.goldBtnStart)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                    .clickable(onClick = onOpenAutoPackDialog)
                                    .testTag("auto_add_time_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Mua thêm thời gian tự động",
                                    tint = jade.goldBtnText,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Row (1 large full-width button alone underneath): [Đột Phá]
                JadeGlowButton(
                    text = when {
                        state.isPeakPartOne -> "Đỉnh Cao Tiên Thiên Viên Mãn"
                        preview.canBreakthrough -> "${stringResource(R.string.action_breakthrough)} → ${preview.nextTitle}"
                        else -> stringResource(R.string.action_breakthrough)
                    },
                    subtitle = when {
                        state.isPeakPartOne -> "Hoàn tất Phần 1 — Chạm để xem chi tiết"
                        preview.canBreakthrough -> "Đã đủ điều kiện • Chạm để đột phá ngay!"
                        isLocked -> "Chưa đủ điều kiện • Chạm để xem yêu cầu"
                        else -> "${GameFormulas.formatResourceAmount(resType, preview.currentAmount)} / ${GameFormulas.formatDecimal(preview.requiredAmount, 0)} ${resType.displayName} • Chạm xem điều kiện"
                    },
                    icon = Icons.Filled.Bolt,
                    enabled = preview.canBreakthrough || state.isPeakPartOne,
                    clickableWhenDimmed = true,
                    accentStart = jade.goldBtnStart,
                    accentEnd = jade.goldBtnEnd,
                    contentColorOverride = jade.goldBtnText,
                    onClick = onBreakthroughClick,
                    minHeight = 54.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("breakthrough_button")
                )
            }
        }
    }
}

@Composable
private fun CultivatorStage(
    state: GameState,
    stats: ComputedStats,
    resType: RealmResourceType,
    isLocked: Boolean,
    cycleProgress: Float,
    mainArtName: String,
    cultivatorDrawable: Int,
    floatingGains: List<FloatingGain>,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val edgeBlendColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(edgeBlendColor)
            .border(
                width = if (state.isCultivating) 1.35.dp else 0.9.dp,
                color = if (state.isCultivating) jade.borderBright else jade.borderSubtle,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("cultivator_stage")
    ) {
        Image(
            painter = painterResource(id = cultivatorDrawable),
            contentDescription = stringResource(R.string.cd_cultivator_art),
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )

        // Soft edge-blending vignette into ivory paper (#F8FAFC) or midnight jade (#0D1B22)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to edgeBlendColor.copy(alpha = if (jade.isDark) 0.36f else 0.18f),
                        0.16f to Color.Transparent,
                        0.76f to Color.Transparent,
                        1.0f to edgeBlendColor.copy(alpha = if (jade.isDark) 0.90f else 0.92f)
                    )
                )
        )

        // Animated sky-blue ink-wash meridian aura when cultivating
        FloatingQiAuraCanvas(
            isCultivating = state.isCultivating,
            cycleProgress = cycleProgress,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle poetic top-left posture seal (NO "Tự động: BẬT" anywhere on the frame)
        Surface(
            color = if (jade.isDark) Color(0xFF0D1B22).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.85f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(
                0.8.dp,
                if (state.isCultivating) jade.borderBright else jade.borderSubtle
            ),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isLocked -> jade.inkMuted
                                state.isCultivating -> jade.glowStart
                                else -> jade.statusSuccess
                            }
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        isLocked -> "Chưa Nhập Môn"
                        state.isCultivating -> "Hành Chu Thiên"
                        state.isPeakPartOne -> "Tiên Thiên Viên Mãn"
                        else -> "Tĩnh Tọa Tiểu Viện"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (state.isCultivating) jade.accentText else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Rising glowing floating numbers upon completing each 9-second Chu Thiên
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center
        ) {
            floatingGains.forEach { gain ->
                key(gain.id) {
                    RisingFloatingGainBadge(gain = gain)
                }
            }
        }

        // Bottom classical inscription inside stage
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.fullRealmTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = jade.accentText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (isLocked) {
                    "Tâm pháp: $mainArtName"
                } else {
                    "Tâm pháp: $mainArtName • +${GameFormulas.formatDecimal(stats.cycleYieldEstimate, 1)} ${resType.displayName}/chu thiên"
                },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (state.majorRealm == MajorRealm.PHAM_NHAN && !isLocked) {
                val bonusPct = GameFormulas.activeQiBloodBonusPercent(state)
                val converted = GameFormulas.convertQiBloodToInternalForce(state.qiBlood)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Nén Khí Huyết ${GameFormulas.formatDecimal(state.qiBlood, 0)}/999 (+${GameFormulas.formatDecimal(bonusPct, 1)}% • → ${GameFormulas.formatDecimal(converted, 3)} Nội Kình)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    ),
                    color = jade.coinGold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Luminous floating number/text rising smoothly upward from the meditating cultivator
 * at the end of every 9-second Chu Thiên cycle.
 */
@Composable
private fun RisingFloatingGainBadge(gain: FloatingGain) {
    val jade = JadeTheme.colors
    val rise = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.75f) }

    LaunchedEffect(gain.id) {
        launch {
            rise.animateTo(
                targetValue = -145f,
                animationSpec = tween(durationMillis = 1950, easing = FastOutSlowInEasing)
            )
        }
        launch {
            scale.animateTo(1.12f, animationSpec = tween(240, easing = FastOutSlowInEasing))
            scale.animateTo(1.0f, animationSpec = tween(220, easing = LinearEasing))
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(180))
            kotlinx.coroutines.delay(1100L)
            alpha.animateTo(0f, animationSpec = tween(680, easing = LinearEasing))
        }
    }

    val textColor = if (jade.isDark) gain.resourceType.endColor else gain.resourceType.startColor
    val glowColor = if (jade.isDark) gain.resourceType.endColor else Color(0xFF0284C7)

    Box(
        modifier = Modifier
            .offset { IntOffset(0, rise.value.roundToInt()) }
            .scale(scale.value)
            .alpha(alpha.value)
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (jade.isDark) Color(0xFF0D1B22).copy(alpha = 0.78f)
                else Color.White.copy(alpha = 0.90f)
            )
            .border(1.dp, textColor.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
            .padding(horizontal = 14.dp, vertical = 5.dp)
    ) {
        Text(
            text = gain.text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                shadow = Shadow(
                    color = glowColor.copy(alpha = 0.55f),
                    offset = Offset(0f, 0f),
                    blurRadius = 10f
                )
            ),
            color = textColor
        )
    }
}

private fun formatAutoCountdown(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return if (m > 0) "${m}p${if (s < 10) "0$s" else "$s"}s" else "${s}s"
}
