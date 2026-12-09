package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AutoCultivatePack
import com.example.model.BreakthroughPreview
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.ItemRarity
import com.example.ui.theme.CoinCopper
import com.example.ui.theme.CoinCopperBright
import com.example.ui.theme.CoinCopperDeep
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CoinSilver
import com.example.ui.theme.CoinSilverBright
import com.example.ui.theme.CoinSilverDeep
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ==================== ANCIENT CURRENCY VECTOR ICONS ====================

/** Classical golden sycee ingot (Thỏi Vàng / Kim Nguyên Bảo) */
@Composable
fun GoldIngotIcon(modifier: Modifier = Modifier, size: Dp = 16.dp) {
    val desc = stringResource(R.string.cd_gold_ingot)
    Canvas(
        modifier = modifier
            .size(width = size * 1.25f, height = size)
            .semantics { contentDescription = desc }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Raised center oval mound
        drawOval(
            brush = Brush.verticalGradient(listOf(CoinGoldBright, CoinGold)),
            topLeft = Offset(w * 0.28f, h * 0.14f),
            size = Size(w * 0.44f, h * 0.44f)
        )
        drawOval(
            color = CoinGoldDeep,
            topLeft = Offset(w * 0.28f, h * 0.14f),
            size = Size(w * 0.44f, h * 0.44f),
            style = Stroke(width = w * 0.045f)
        )

        // Boat-shaped sycee body
        val body = Path().apply {
            moveTo(w * 0.07f, h * 0.36f)
            quadraticTo(w * 0.26f, h * 0.50f, w * 0.50f, h * 0.50f)
            quadraticTo(w * 0.74f, h * 0.50f, w * 0.93f, h * 0.36f)
            quadraticTo(w * 0.87f, h * 0.86f, w * 0.50f, h * 0.88f)
            quadraticTo(w * 0.13f, h * 0.86f, w * 0.07f, h * 0.36f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(listOf(CoinGoldBright, CoinGold, CoinGoldDeep))
        )
        drawPath(
            path = body,
            color = CoinGoldDeep,
            style = Stroke(width = w * 0.055f)
        )
        // Specular sheen highlight
        drawLine(
            color = Color.White.copy(alpha = 0.72f),
            start = Offset(w * 0.34f, h * 0.65f),
            end = Offset(w * 0.56f, h * 0.68f),
            strokeWidth = h * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

/** Classical silver sycee ingot (Nén Bạc / Ngân Nguyên Bảo) */
@Composable
fun SilverIngotIcon(modifier: Modifier = Modifier, size: Dp = 16.dp) {
    val desc = stringResource(R.string.cd_silver_ingot)
    Canvas(
        modifier = modifier
            .size(width = size * 1.25f, height = size)
            .semantics { contentDescription = desc }
    ) {
        val w = this.size.width
        val h = this.size.height

        drawOval(
            brush = Brush.verticalGradient(listOf(Color.White, CoinSilverBright)),
            topLeft = Offset(w * 0.28f, h * 0.14f),
            size = Size(w * 0.44f, h * 0.44f)
        )
        drawOval(
            color = CoinSilverDeep,
            topLeft = Offset(w * 0.28f, h * 0.14f),
            size = Size(w * 0.44f, h * 0.44f),
            style = Stroke(width = w * 0.045f)
        )

        val body = Path().apply {
            moveTo(w * 0.07f, h * 0.36f)
            quadraticTo(w * 0.26f, h * 0.50f, w * 0.50f, h * 0.50f)
            quadraticTo(w * 0.74f, h * 0.50f, w * 0.93f, h * 0.36f)
            quadraticTo(w * 0.87f, h * 0.86f, w * 0.50f, h * 0.88f)
            quadraticTo(w * 0.13f, h * 0.86f, w * 0.07f, h * 0.36f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(listOf(Color.White, CoinSilverBright, CoinSilver))
        )
        drawPath(
            path = body,
            color = CoinSilverDeep,
            style = Stroke(width = w * 0.055f)
        )
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(w * 0.34f, h * 0.65f),
            end = Offset(w * 0.56f, h * 0.68f),
            strokeWidth = h * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

/** Ancient round copper coin with square hole (Đồng Tiền Xu) */
@Composable
fun CopperCoinIcon(modifier: Modifier = Modifier, size: Dp = 15.dp) {
    val desc = stringResource(R.string.cd_copper_coin)
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = desc }
    ) {
        val r = this.size.minDimension * 0.46f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CoinCopperBright, CoinCopper, CoinCopperDeep),
                center = Offset(center.x - r * 0.25f, center.y - r * 0.25f),
                radius = r * 1.45f
            ),
            radius = r,
            center = center
        )
        drawCircle(
            color = CoinCopperDeep,
            radius = r,
            center = center,
            style = Stroke(width = r * 0.16f)
        )
        // Inner square cash hole
        val hole = r * 0.58f
        drawRect(
            color = Color(0xFF451A03),
            topLeft = Offset(center.x - hole / 2f, center.y - hole / 2f),
            size = Size(hole, hole)
        )
        drawRect(
            color = CoinCopperBright.copy(alpha = 0.7f),
            topLeft = Offset(center.x - hole / 2f, center.y - hole / 2f),
            size = Size(hole, hole),
            style = Stroke(width = r * 0.08f)
        )
    }
}

/**
 * Icon-only currency purse row (no "Vàng/Bạc/Đồng" text words).
 */
@Composable
fun CurrencyIconRow(
    totalCopper: Long,
    modifier: Modifier = Modifier,
    iconSize: Dp = 15.dp
) {
    val jade = JadeTheme.colors
    val split = remember(totalCopper) { GameFormulas.splitCurrency(totalCopper) }
    val accessibleText = "${split.gold} vàng, ${split.silver} bạc, ${split.copper} đồng"

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = accessibleText
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InlineCoinAmount(value = split.gold, textColor = jade.coinGold) {
            GoldIngotIcon(size = iconSize)
        }
        CurrencyPipeDivider(color = jade.borderBright.copy(alpha = if (jade.isDark) 0.35f else 0.40f))
        InlineCoinAmount(value = split.silver, textColor = jade.coinSilver) {
            SilverIngotIcon(size = iconSize)
        }
        CurrencyPipeDivider(color = jade.borderBright.copy(alpha = if (jade.isDark) 0.35f else 0.40f))
        InlineCoinAmount(value = split.copper, textColor = jade.coinCopper) {
            CopperCoinIcon(size = iconSize * 0.94f)
        }
    }
}

@Composable
private fun CurrencyPipeDivider(color: Color) {
    Box(
        modifier = Modifier
            .width(0.9.dp)
            .height(12.dp)
            .background(color)
    )
}

@Composable
private fun InlineCoinAmount(
    value: Long,
    textColor: Color,
    icon: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon()
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$value",
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFeatureSettings = "tnum"
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Borderless inline icon-based passive income per second readout:
 * e.g. `+ 0 [Đồng]/s` or `+ 6 [Vàng] 163 [Bạc] 500 [Đồng]/s`.
 */
@Composable
fun PassiveIncomePerSecRow(
    copperPerSec: Long,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val split = remember(copperPerSec) { GameFormulas.splitCurrency(copperPerSec) }
    val a11y = "Thu nhập thụ động mỗi giây: ${split.gold} vàng, ${split.silver} bạc, ${split.copper} đồng"

    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = a11y },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        val textColor = if (copperPerSec > 0L) jade.statusSuccess else jade.inkMuted
        val numStyle = MaterialTheme.typography.labelSmall.copy(
            fontFamily = WuxiaMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        Text(text = "+", style = numStyle, color = textColor)
        if (split.gold > 0L) {
            Text(text = "${split.gold}", style = numStyle, color = textColor)
            GoldIngotIcon(size = 12.dp)
        }
        if (split.silver > 0L) {
            Text(text = "${split.silver}", style = numStyle, color = textColor)
            SilverIngotIcon(size = 12.dp)
        }
        if (split.copper > 0L || (split.gold == 0L && split.silver == 0L)) {
            Text(text = "${split.copper}", style = numStyle, color = textColor)
            CopperCoinIcon(size = 11.5.dp)
        }
        Text(
            text = "/s",
            style = numStyle.copy(fontWeight = FontWeight.SemiBold),
            color = textColor
        )
    }
}

// ==================== CORE INK-WASH CARDS, BUTTONS, & PROGRESS BARS ====================

@Composable
fun JadeCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val jade = JadeTheme.colors
    val shape = RectangleShape
    val resolvedBorder = borderColor ?: if (highlighted) {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.88f else 0.78f)
    } else {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.36f else 0.45f)
    }
    val bgBrush = if (highlighted) {
        Brush.verticalGradient(
            listOf(jade.cardElevated, MaterialTheme.colorScheme.surface)
        )
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                jade.cardBottom.copy(alpha = 0.98f)
            )
        )
    }

    Box(
        modifier = modifier
            .then(
                if (!jade.isDark) {
                    Modifier.shadow(
                        elevation = if (highlighted) 3.dp else 1.dp,
                        shape = shape,
                        ambientColor = jade.borderBright.copy(alpha = 0.16f),
                        spotColor = jade.borderBright.copy(alpha = 0.12f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(bgBrush)
            .ancientDoubleFrame(
                outerColor = resolvedBorder,
                innerColor = resolvedBorder.copy(alpha = if (highlighted) 0.36f else 0.22f),
                cornerAccentColor = if (highlighted) jade.accentText else resolvedBorder,
                outerWidth = if (highlighted) 1.2.dp else 0.9.dp,
                inset = 3.dp,
                cornerLength = if (highlighted) 8.dp else 6.dp
            )
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun JadeGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconContent: (@Composable (Color) -> Unit)? = null,
    enabled: Boolean = true,
    clickableWhenDimmed: Boolean = false,
    accentStart: Color? = null,
    accentEnd: Color? = null,
    contentColorOverride: Color? = null,
    subtitle: String? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    minHeight: Dp = 50.dp
) {
    val jade = JadeTheme.colors
    val start = accentStart ?: jade.glowStart
    val end = accentEnd ?: jade.glowEnd
    val shape = RectangleShape
    val activeTextColor = contentColorOverride ?: jade.onGlowText
    val isClickable = enabled || clickableWhenDimmed

    val bgBrush = if (enabled) {
        Brush.horizontalGradient(listOf(start, end))
    } else {
        if (jade.isDark) {
            Brush.horizontalGradient(
                listOf(
                    jade.cardElevated.copy(alpha = 0.62f),
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.62f)
                )
            )
        } else {
            Brush.horizontalGradient(
                listOf(
                    jade.softSky.copy(alpha = 0.72f),
                    jade.progressTrack.copy(alpha = 0.78f)
                )
            )
        }
    }

    val outerBorder = if (enabled) {
        if (jade.isDark) end.copy(alpha = 0.85f) else start.copy(alpha = 0.95f)
    } else {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.35f else 0.42f)
    }
    val innerBorder = if (enabled) {
        Color.White.copy(alpha = if (jade.isDark) 0.42f else 0.50f)
    } else {
        outerBorder.copy(alpha = 0.32f)
    }
    val tint = if (enabled) activeTextColor else jade.inkMuted

    Box(
        modifier = modifier
            .heightIn(min = minHeight)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = if (jade.isDark) 6.dp else 3.dp,
                        shape = shape,
                        ambientColor = start.copy(alpha = 0.38f),
                        spotColor = start.copy(alpha = 0.38f)
                    )
                } else Modifier
            )
            .then(
                if (enabled) {
                    Modifier.drawBehind {
                        drawRect(
                            color = start.copy(alpha = if (jade.isDark) 0.22f else 0.14f),
                            size = size
                        )
                    }
                } else Modifier
            )
            .clip(shape)
            .background(bgBrush)
            .ancientDoubleFrame(
                outerColor = outerBorder,
                innerColor = innerBorder,
                cornerAccentColor = if (enabled) activeTextColor.copy(alpha = 0.72f) else outerBorder,
                outerWidth = if (enabled) 1.15.dp else 0.9.dp,
                inset = 2.8.dp,
                cornerLength = 6.dp
            )
            .clickable(enabled = isClickable, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (iconContent != null) {
                iconContent(tint)
                Spacer(Modifier.width(7.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(7.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitleContent != null) {
                    subtitleContent()
                } else if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = 10.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (enabled) {
                            activeTextColor.copy(alpha = 0.88f)
                        } else jade.inkMuted.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun GlowingProgressBar(
    progress: Float,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 15.dp,
    trackColor: Color? = null,
    borderColorOverride: Color? = null,
    labelLeft: String? = null,
    labelCenter: String? = null,
    labelRight: String? = null,
    isLocked: Boolean = false,
    showShimmer: Boolean = false,
    useLightTextOnFill: Boolean? = null,
    accessibleLabel: String? = null
) {
    val jade = JadeTheme.colors
    val target = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 110, easing = LinearEasing),
        label = "bar_progress"
    )
    val shape = RectangleShape
    val resolvedTrack = trackColor ?: jade.progressTrack

    val shimmerAlpha = if (showShimmer && !isLocked) {
        val inf = rememberInfiniteTransition(label = "bar_shimmer")
        val a by inf.animateFloat(
            initialValue = 0.82f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmer_alpha"
        )
        a
    } else 1f

    // Determine crisp legible ink color based on actual fill luminance (handles pale yellow / milky white / deep red cleanly!)
    val avgLuminance = ((startColor.red * 0.299f + startColor.green * 0.587f + startColor.blue * 0.114f) +
        (endColor.red * 0.299f + endColor.green * 0.587f + endColor.blue * 0.114f)) / 2f
    val fillNeedsLightText = useLightTextOnFill ?: (avgLuminance < 0.54f)
    val trackLuminance = resolvedTrack.red * 0.299f + resolvedTrack.green * 0.587f + resolvedTrack.blue * 0.114f
    val trackTextColor = if (trackLuminance < 0.45f) Color(0xFFEAF3F7) else Color(0xFF1E293B)
    val fillTextColor = if (fillNeedsLightText) Color(0xFFFFFDF8) else Color(0xFF1E293B)

    val lightShadow = Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 0.8f), blurRadius = 2.5f)
    val leftTextColor = when {
        isLocked -> jade.inkMuted
        animatedProgress > 0.24f -> fillTextColor
        else -> trackTextColor
    }
    val centerTextColor = when {
        isLocked -> jade.inkMuted
        animatedProgress > 0.48f -> fillTextColor
        else -> trackTextColor
    }
    val rightTextColor = when {
        isLocked -> jade.inkMuted
        animatedProgress > 0.80f -> fillTextColor
        else -> trackTextColor
    }

    val resolvedBorder = borderColorOverride ?: if (isLocked) {
        jade.inkMuted.copy(alpha = 0.40f)
    } else {
        if (avgLuminance > 0.82f) {
            jade.borderBright.copy(alpha = if (jade.isDark) 0.55f else 0.50f)
        } else {
            startColor.copy(alpha = if (jade.isDark) 0.62f else 0.55f)
        }
    }

    Box(
        modifier = modifier
            .then(
                if (accessibleLabel != null) {
                    Modifier.semantics(mergeDescendants = true) { contentDescription = accessibleLabel }
                } else Modifier
            )
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(resolvedTrack)
            .border(width = 0.9.dp, color = resolvedBorder, shape = shape),
        contentAlignment = Alignment.CenterStart
    ) {
        if (!isLocked && animatedProgress > 0.002f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                startColor.copy(alpha = shimmerAlpha),
                                endColor.copy(alpha = shimmerAlpha)
                            )
                        )
                    )
            )
            // Delicate top ink-wash edge sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight(0.32f)
                    .align(Alignment.TopStart)
                    .background(Color.White.copy(alpha = if (fillNeedsLightText) 0.16f else 0.30f))
            )
        }

        // Tiny crisp end-cap inset divider line inside frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(1.2.dp)
                .border(0.45.dp, Color.White.copy(alpha = if (jade.isDark) 0.08f else 0.28f), shape)
        )

        if (labelCenter != null) {
            Text(
                text = labelCenter,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    fontFeatureSettings = "tnum",
                    shadow = if (centerTextColor == Color(0xFFFFFDF8)) lightShadow else null
                ),
                color = centerTextColor,
                maxLines = 1,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (labelLeft != null || labelRight != null) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (labelLeft != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isLocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = jade.inkMuted,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        Text(
                            text = labelLeft,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.5.sp,
                                shadow = if (leftTextColor == Color(0xFFFFFDF8)) lightShadow else null
                            ),
                            color = leftTextColor,
                            maxLines = 1
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (labelRight != null) {
                    Text(
                        text = labelRight,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 9.2.sp,
                            fontFeatureSettings = "tnum",
                            shadow = if (rightTextColor == Color(0xFFFFFDF8)) lightShadow else null
                        ),
                        color = rightTextColor.copy(alpha = 0.90f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun RarityBadge(
    rarity: ItemRarity,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Surface(
        modifier = modifier,
        color = rarity.color.copy(alpha = if (jade.isDark) 0.18f else 0.11f),
        shape = RectangleShape,
        border = BorderStroke(0.8.dp, rarity.color.copy(alpha = 0.70f))
    ) {
        Text(
            text = rarity.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.5.sp,
                letterSpacing = 0.3.sp
            ),
            color = rarity.color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .background(Brush.verticalGradient(listOf(jade.glowEnd, jade.glowStart)))
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = WuxiaMonoFamily),
                color = jade.accentText
            )
        }
    }
}

/**
 * Animated ink-wash qi meridian aura rings & ascending spirit motes overlaid seamlessly
 * on the meditating cultivator illustration in Tab 3 [Tiểu Viện].
 */
@Composable
fun FloatingQiAuraCanvas(
    isCultivating: Boolean,
    cycleProgress: Float,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val infinite = rememberInfiniteTransition(label = "qi_aura")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCultivating) 3400 else 12000, easing = LinearEasing)
        ),
        label = "qi_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCultivating) 1100 else 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "qi_pulse"
    )
    val particleRise by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCultivating) 1700 else 4400, easing = LinearEasing)
        ),
        label = "qi_particles"
    )

    val glowColor = jade.glowStart
    val paleJade = if (jade.isDark) jade.glowEnd else Color(0xFF38BDF8)
    val isDark = jade.isDark

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val dantianY = size.height * 0.56f
        val haloY = size.height * 0.49f
        val baseRadius = size.minDimension * 0.34f

        // Ambient dantian wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    paleJade.copy(alpha = if (isCultivating) (if (isDark) 0.40f else 0.28f) else (if (isDark) 0.14f else 0.10f)),
                    glowColor.copy(alpha = if (isCultivating) (if (isDark) 0.18f else 0.12f) else 0.03f),
                    Color.Transparent
                ),
                center = Offset(cx, dantianY),
                radius = baseRadius * (if (isCultivating) 0.92f * pulse else 0.55f)
            ),
            radius = baseRadius * pulse,
            center = Offset(cx, dantianY)
        )

        // Subtle meridian ring
        drawCircle(
            color = glowColor.copy(alpha = if (isCultivating) (if (isDark) 0.36f else 0.32f) else (if (isDark) 0.14f else 0.12f)),
            radius = baseRadius * 0.96f,
            center = Offset(cx, haloY),
            style = Stroke(width = if (isCultivating) 2.4f else 1.2f)
        )

        if (isCultivating) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color.Transparent, paleJade, glowColor, if (isDark) Color.White else Color(0xFF0369A1)),
                    center = Offset(cx, haloY)
                ),
                startAngle = -90f,
                sweepAngle = (cycleProgress * 360f).coerceIn(8f, 360f),
                useCenter = false,
                topLeft = Offset(cx - baseRadius * 1.07f, haloY - baseRadius * 1.07f),
                size = Size(baseRadius * 2.14f, baseRadius * 2.14f),
                style = Stroke(width = 5f, cap = StrokeCap.Butt)
            )

            // Orbiting qi orbs
            for (i in 0 until 4) {
                val angleRad = (phase + i * 90f) * (PI / 180.0)
                val ox = cx + (cos(angleRad) * baseRadius * 0.96f).toFloat()
                val oy = haloY + (sin(angleRad) * baseRadius * 0.96f).toFloat()
                drawCircle(
                    color = if (isDark) paleJade.copy(alpha = 0.88f) else glowColor.copy(alpha = 0.88f),
                    radius = 5.2f,
                    center = Offset(ox, oy)
                )
                drawCircle(
                    color = paleJade.copy(alpha = 0.28f),
                    radius = 13f,
                    center = Offset(ox, oy)
                )
            }
        }

        // Ascending spirit motes
        val moteCount = if (isCultivating) 16 else 6
        for (i in 0 until moteCount) {
            val offsetPhase = (particleRise + i * (1f / moteCount)) % 1f
            val spread = sin(i * 2.37 + offsetPhase * 4.0).toFloat()
            val mx = cx + spread * size.width * (if (isCultivating) 0.35f else 0.26f)
            val my = size.height * (0.84f - offsetPhase * 0.68f)
            val alpha = sin(offsetPhase * PI).toFloat() * (if (isCultivating) (if (isDark) 0.85f else 0.62f) else 0.25f)
            val r = if (isCultivating) 3.0f + (i % 3) * 1.3f else 2.1f
            drawCircle(
                color = if (i % 2 == 0) paleJade.copy(alpha = alpha) else glowColor.copy(alpha = alpha),
                radius = r,
                center = Offset(mx, my)
            )
        }
    }
}

// ==================== DIALOGS: BREAKTHROUGH, AUTO-CULTIVATE, RENAME ====================

@Composable
fun BreakthroughDialog(
    preview: BreakthroughPreview,
    hasJoinedSect: Boolean,
    onGoToMartialHall: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val jade = JadeTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shape = RectangleShape,
        icon = {
            Icon(
                imageVector = if (preview.canBreakthrough) Icons.Filled.AutoAwesome else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (preview.canBreakthrough) jade.accentText else jade.statusGold,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = when {
                    preview.isPeakRealm -> "Đỉnh Cao Võ Đạo"
                    preview.canBreakthrough -> "Đột Phá Cảnh Giới"
                    else -> "Chưa Đủ Điều Kiện Đột Phá"
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = jade.softSky,
                    shape = RectangleShape,
                    border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = preview.currentTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "→",
                            style = MaterialTheme.typography.titleMedium,
                            color = jade.accentText
                        )
                        Text(
                            text = preview.nextTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = jade.accentText
                        )
                    }
                }

                // Detailed conditions checklist (especially clear when missing requirements!)
                if (preview.conditions.isNotEmpty() && !preview.isPeakRealm) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Điều kiện đột phá:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        preview.conditions.forEach { cond ->
                            Surface(
                                color = if (cond.met) {
                                    jade.statusSuccess.copy(alpha = if (jade.isDark) 0.14f else 0.10f)
                                } else {
                                    jade.statusDanger.copy(alpha = if (jade.isDark) 0.14f else 0.08f)
                                },
                                shape = RectangleShape,
                                border = BorderStroke(
                                    0.7.dp,
                                    if (cond.met) jade.statusSuccess.copy(alpha = 0.50f) else jade.statusDanger.copy(alpha = 0.50f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (cond.met) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                        contentDescription = null,
                                        tint = if (cond.met) jade.statusSuccess else jade.statusDanger,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = cond.label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = cond.detail,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = preview.conversionNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = preview.bonusStatNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = jade.coinGold
                )
            }
        },
        confirmButton = {
            when {
                !preview.isPeakRealm && preview.canBreakthrough -> {
                    Button(
                        onClick = onConfirm,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.glowStart,
                            contentColor = jade.onGlowText
                        ),
                        modifier = Modifier.testTag("confirm_breakthrough_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Đột Phá Ngay", fontWeight = FontWeight.Bold)
                    }
                }
                !hasJoinedSect -> {
                    Button(
                        onClick = onGoToMartialHall,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = jade.goldBtnStart,
                            contentColor = jade.goldBtnText
                        ),
                        modifier = Modifier.testTag("dialog_go_martial_hall")
                    ) {
                        Text("Đến Võ Quán", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RectangleShape,
                border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.55f)),
                modifier = Modifier.testTag("dismiss_breakthrough_button")
            ) {
                Text(
                    text = if (preview.canBreakthrough) "Tiếp Tục Nén" else "Đã Hiểu",
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}

@Composable
fun AutoCultivateDialog(
    totalCopper: Long,
    remainingSec: Double,
    hp: Double,
    isQiBloodUnlocked: Boolean,
    hitQiCap: Boolean,
    onSeclusionTrain: () -> Unit,
    onBuyPack: (AutoCultivatePack) -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val canTrainNow = isQiBloodUnlocked && !hitQiCap && hp >= 99.0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright,
                        innerColor = jade.borderBright.copy(alpha = 0.28f),
                        cornerAccentColor = jade.accentText,
                        outerWidth = 1.3.dp,
                        inset = 3.5.dp,
                        cornerLength = 9.dp
                    )
                    .testTag("auto_cultivate_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Bế Quan Tu Luyện",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (remainingSec > 0.0) {
                            Text(
                                text = GameFormulas.formatDuration(remainingSec),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = jade.accentText
                            )
                        }
                    }

                    // Cơ chế Bế Quan rèn luyện: -99 Sinh Lực -> +1 Khí Huyết
                    Surface(
                        color = if (canTrainNow) jade.softSky else jade.progressTrack.copy(alpha = 0.65f),
                        shape = RectangleShape,
                        border = BorderStroke(
                            1.dp,
                            if (canTrainNow) jade.borderBright else jade.borderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onSeclusionTrain)
                            .testTag("seclusion_train_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bế Quan Rèn Luyện",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (canTrainNow) jade.accentText else jade.inkMuted
                                )
                                Text(
                                    text = when {
                                        hitQiCap -> "Khí Huyết đã đạt cực hạn 999"
                                        else -> "-99 Sinh Lực  →  +1 Khí Huyết"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = if (canTrainNow) MaterialTheme.colorScheme.onSurface else jade.inkMuted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(if (canTrainNow) jade.glowStart else jade.inkMuted.copy(alpha = 0.25f))
                                    .border(
                                        0.75.dp,
                                        if (canTrainNow) jade.glowEnd else Color.Transparent,
                                        RectangleShape
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Rèn Luyện",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (canTrainNow) jade.onGlowText else jade.inkMuted
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameCatalog.autoCultivatePacks.forEach { pack ->
                            val affordable = totalCopper >= pack.copperCost
                            Surface(
                                color = if (affordable) jade.cardElevated else jade.progressTrack.copy(alpha = 0.6f),
                                shape = RectangleShape,
                                border = BorderStroke(
                                    0.9.dp,
                                    if (affordable) jade.borderBright.copy(alpha = 0.70f) else jade.borderSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = affordable) { onBuyPack(pack) }
                                    .testTag("auto_pack_${pack.goldCost}g")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Bế quan ${pack.label}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (affordable) MaterialTheme.colorScheme.onSurface else jade.inkMuted
                                        )
                                        Text(
                                            text = "Tự động rèn luyện (-99 Sinh Lực → +1 Khí Huyết)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = jade.inkMuted
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(if (affordable) jade.goldBtnStart else jade.inkMuted.copy(alpha = 0.25f))
                                            .border(0.7.dp, if (affordable) jade.goldBtnEnd else Color.Transparent, RectangleShape)
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        GoldIngotIcon(size = 13.dp)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${pack.goldCost}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (affordable) jade.goldBtnText else jade.inkMuted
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
}

@Composable
fun RenameCharacterDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val jade = JadeTheme.colors
    var text by remember(currentName) { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RectangleShape,
        title = {
            Text(
                text = "Đổi Danh Xưng",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 20) text = it },
                singleLine = true,
                label = { Text("Danh xưng hiệp khách") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = jade.borderBright,
                    unfocusedBorderColor = jade.borderBright.copy(alpha = 0.4f),
                    focusedLabelColor = jade.accentText,
                    cursorColor = jade.accentText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = jade.glowStart,
                    contentColor = jade.onGlowText
                ),
                modifier = Modifier.testTag("confirm_rename_button")
            ) {
                Text("Xác Nhận", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
