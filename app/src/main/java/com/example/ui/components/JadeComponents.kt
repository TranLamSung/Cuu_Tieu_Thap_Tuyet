package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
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
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.RarityThapTuyet
import com.example.ui.theme.RarityThapTuyetGold
import com.example.ui.theme.WuxiaCalligraphyFamily
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = 95, easing = FastOutSlowInEasing),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Subtle sweeping Huyết Kim (`#C53030` + `#F6E05E`) border glow & sheen reserved exclusively
 * for Tier 10 (`10 Thập Tuyệt`) cards, icon frames, and badges.
 */
fun Modifier.thapTuyetShimmer(
    enabled: Boolean = true,
    cornerRadius: Dp = 8.dp
): Modifier = if (!enabled) this else composed {
    val transition = rememberInfiniteTransition(label = "thap_tuyet_shimmer")
    val sweep by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "thap_tuyet_sweep"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@drawWithContent
        val rPx = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.45f)
        val bandCenter = w * sweep
        val bandHalf = (w * 0.30f).coerceAtLeast(18.dp.toPx())
        val shimmerBrush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                RarityThapTuyet.copy(alpha = 0.28f),
                RarityThapTuyetGold.copy(alpha = 0.72f),
                RarityThapTuyet.copy(alpha = 0.28f),
                Color.Transparent
            ),
            start = Offset(bandCenter - bandHalf, 0f),
            end = Offset(bandCenter + bandHalf, h)
        )
        drawRoundRect(
            brush = shimmerBrush,
            cornerRadius = CornerRadius(rPx, rPx),
            style = Stroke(width = 1.4.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    RarityThapTuyetGold.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                start = Offset(bandCenter - bandHalf * 0.8f, 0f),
                end = Offset(bandCenter + bandHalf * 0.8f, h)
            ),
            cornerRadius = CornerRadius(rPx, rPx)
        )
    }
}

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
    iconSize: Dp = 14.dp,
    compact: Boolean = false
) {
    val jade = JadeTheme.colors
    val split = remember(totalCopper) { GameFormulas.splitCurrency(totalCopper) }
    val accessibleText = "${split.gold} vàng, ${split.silver} bạc, ${split.copper} đồng"

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = accessibleText
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)
    ) {
        InlineCoinAmount(value = split.gold, textColor = jade.coinGold, compact = compact) {
            GoldIngotIcon(size = iconSize)
        }
        CurrencyPipeDivider(color = jade.borderBright.copy(alpha = if (jade.isDark) 0.30f else 0.25f))
        InlineCoinAmount(value = split.silver, textColor = jade.coinSilver, compact = compact) {
            SilverIngotIcon(size = iconSize)
        }
        CurrencyPipeDivider(color = jade.borderBright.copy(alpha = if (jade.isDark) 0.30f else 0.25f))
        InlineCoinAmount(value = split.copper, textColor = jade.coinCopper, compact = compact) {
            CopperCoinIcon(size = iconSize * 0.94f)
        }
    }
}

@Composable
private fun CurrencyPipeDivider(color: Color) {
    Box(
        modifier = Modifier
            .width(0.8.dp)
            .height(10.dp)
            .background(color)
    )
}

@Composable
private fun InlineCoinAmount(
    value: Long,
    textColor: Color,
    compact: Boolean = false,
    icon: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon()
        Spacer(Modifier.width(if (compact) 2.5.dp else 4.dp))
        Text(
            text = GameFormulas.formatCompactGold(value),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 11.sp else 12.sp,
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
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val jade = JadeTheme.colors
    val split = remember(copperPerSec) { GameFormulas.splitCurrency(copperPerSec) }
    val a11y = "Thu nhập thụ động mỗi giây: ${split.gold} vàng, ${split.silver} bạc, ${split.copper} đồng"

    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = a11y },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 3.dp)
    ) {
        val textColor = if (copperPerSec > 0L) jade.statusSuccess else jade.inkMuted
        val numStyle = MaterialTheme.typography.labelSmall.copy(
            fontFamily = WuxiaMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 10.sp else 11.sp,
            fontFeatureSettings = "tnum"
        )
        val iconSz = if (compact) 10.5.dp else 12.dp
        Text(text = "+", style = numStyle, color = textColor)
        if (split.gold > 0L) {
            Text(text = GameFormulas.formatCompactGold(split.gold), style = numStyle, color = textColor)
            GoldIngotIcon(size = iconSz)
        }
        if (split.silver > 0L) {
            Text(text = "${split.silver}", style = numStyle, color = textColor)
            SilverIngotIcon(size = iconSz)
        }
        if (split.copper > 0L || (split.gold == 0L && split.silver == 0L)) {
            Text(text = "${split.copper}", style = numStyle, color = textColor)
            CopperCoinIcon(size = iconSz * 0.96f)
        }
        Text(
            text = "/s",
            style = numStyle.copy(fontWeight = FontWeight.SemiBold),
            color = textColor
        )
    }
}

/**
 * Hiển thị lượng tiền tệ đồng bộ bằng icon (Vàng / Bạc / Đồng), tuyệt đối không dùng chữ đơn vị.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InlineCurrencyWithIcons(
    totalCopper: Long,
    textColor: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 12.dp,
    fontSize: Float = 11.5f,
    fontWeight: FontWeight = FontWeight.Bold,
    spacedBy: Dp = 3.dp,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    prefix: String? = null,
    suffix: String? = null,
    showPerSecSuffix: Boolean = false
) {
    val breakdown = remember(totalCopper) { GameFormulas.splitCurrency(totalCopper) }
    val style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = WuxiaMonoFamily,
        fontWeight = fontWeight,
        fontSize = fontSize.sp,
        lineHeight = (fontSize + 3.5f).sp,
        fontFeatureSettings = "tnum"
    )
    val prefixAttached = prefix != null && !prefix.endsWith(" ")
    val prefixSeparate = prefix != null && prefix.endsWith(" ")
    val resolvedSuffix = buildString {
        if (showPerSecSuffix) append("/s")
        if (!suffix.isNullOrEmpty()) append(suffix)
    }
    val suffixAttached = resolvedSuffix.isNotEmpty() && !resolvedSuffix.startsWith(" ")
    val suffixSeparate = resolvedSuffix.isNotEmpty() && resolvedSuffix.startsWith(" ")
    val accessibleText = "${prefix.orEmpty()}${GameFormulas.formatCurrencyCompact(totalCopper)}$resolvedSuffix"

    val hasGold = breakdown.gold > 0L
    val hasSilver = breakdown.silver > 0L
    val hasCopper = breakdown.copper > 0L || (!hasGold && !hasSilver)
    val firstUnit = when {
        hasGold -> 0
        hasSilver -> 1
        else -> 2
    }
    val lastUnit = when {
        hasCopper -> 2
        hasSilver -> 1
        else -> 0
    }

    FlowRow(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = accessibleText
        },
        horizontalArrangement = Arrangement.spacedBy(spacedBy, horizontalAlignment),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (prefixSeparate) {
            Text(
                text = prefix!!.trimEnd(),
                style = style,
                color = textColor,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
        if (hasGold) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                val goldText = GameFormulas.formatCompactGold(breakdown.gold)
                val amtText = if (prefixAttached && firstUnit == 0) "$prefix$goldText" else goldText
                Text(text = amtText, style = style, color = textColor, maxLines = 1, softWrap = false)
                GoldIngotIcon(size = iconSize)
                if (suffixAttached && lastUnit == 0) {
                    Text(text = resolvedSuffix, style = style, color = textColor, maxLines = 1, softWrap = false)
                }
            }
        }
        if (hasSilver) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                val amtText = if (prefixAttached && firstUnit == 1) "$prefix${breakdown.silver}" else "${breakdown.silver}"
                Text(text = amtText, style = style, color = textColor, maxLines = 1, softWrap = false)
                SilverIngotIcon(size = iconSize)
                if (suffixAttached && lastUnit == 1) {
                    Text(text = resolvedSuffix, style = style, color = textColor, maxLines = 1, softWrap = false)
                }
            }
        }
        if (hasCopper) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                val amtText = if (prefixAttached && firstUnit == 2) "$prefix${breakdown.copper}" else "${breakdown.copper}"
                Text(text = amtText, style = style, color = textColor, maxLines = 1, softWrap = false)
                CopperCoinIcon(size = iconSize)
                if (suffixAttached && lastUnit == 2) {
                    Text(text = resolvedSuffix, style = style, color = textColor, maxLines = 1, softWrap = false)
                }
            }
        }
        if (suffixSeparate) {
            Text(
                text = resolvedSuffix.trimStart(),
                style = style,
                color = textColor,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}

private val CurrencyTextTokenRegex = Regex("""([+-]?\d[\d.,]*)\s*(Vàng|Bạc|Đồng)\b""", RegexOption.IGNORE_CASE)

private sealed interface RichCurrencyPart {
    data class Word(val text: String) : RichCurrencyPart
    data class Currency(
        val leading: String,
        val amount: String,
        val unitLower: String,
        val trailing: String
    ) : RichCurrencyPart
}

private fun parseRichCurrencyParts(text: String): List<RichCurrencyPart> {
    val matches = CurrencyTextTokenRegex.findAll(text).toList()
    if (matches.isEmpty()) return emptyList()

    val parts = mutableListOf<RichCurrencyPart>()
    var cursor = 0
    for (match in matches) {
        var before = if (match.range.first > cursor) text.substring(cursor, match.range.first) else ""
        var leading = ""
        if (before.isNotEmpty() && !before.last().isWhitespace()) {
            val lastWs = before.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
            leading = if (lastWs >= 0) before.substring(lastWs + 1) else before
            before = if (lastWs >= 0) before.substring(0, lastWs + 1) else ""
        }
        if (before.isNotBlank()) {
            before.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.forEach { w ->
                parts.add(RichCurrencyPart.Word(w))
            }
        }

        var nextIdx = match.range.last + 1
        var trailing = ""
        if (nextIdx < text.length && !text[nextIdx].isWhitespace()) {
            var endIdx = nextIdx
            while (endIdx < text.length && !text[endIdx].isWhitespace()) {
                endIdx++
            }
            trailing = text.substring(nextIdx, endIdx)
            nextIdx = endIdx
        }

        parts.add(
            RichCurrencyPart.Currency(
                leading = leading,
                amount = match.groupValues[1],
                unitLower = match.groupValues[2].lowercase(),
                trailing = trailing
            )
        )
        cursor = nextIdx
    }
    if (cursor < text.length) {
        val tail = text.substring(cursor).trim()
        if (tail.isNotEmpty()) {
            tail.split(Regex("\\s+")).filter { it.isNotEmpty() }.forEach { w ->
                parts.add(RichCurrencyPart.Word(w))
            }
        }
    }
    return parts
}

/**
 * Thay thế tự động mọi cụm "<số> Vàng/Bạc/Đồng" trong chuỗi văn bản bằng icon tiền tệ tương ứng.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RichCurrencyText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 11.5.dp,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    val parts = remember(text) { parseRichCurrencyParts(text) }
    if (parts.isEmpty()) {
        Text(
            text = text,
            style = style,
            color = color,
            modifier = modifier
        )
        return
    }
    FlowRow(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = text
        },
        horizontalArrangement = Arrangement.spacedBy(3.dp, horizontalAlignment),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        parts.forEach { part ->
            when (part) {
                is RichCurrencyPart.Word -> {
                    Text(
                        text = part.text,
                        style = style,
                        color = color,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                is RichCurrencyPart.Currency -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text(
                            text = "${part.leading}${part.amount}",
                            style = style,
                            color = color,
                            maxLines = 1,
                            softWrap = false
                        )
                        when (part.unitLower) {
                            "vàng" -> GoldIngotIcon(size = iconSize)
                            "bạc" -> SilverIngotIcon(size = iconSize)
                            else -> CopperCoinIcon(size = iconSize)
                        }
                        if (part.trailing.isNotEmpty()) {
                            Text(
                                text = part.trailing,
                                style = style,
                                color = color,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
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
    val shape = JadeCardShape
    val interactionSource = remember { MutableInteractionSource() }
    val resolvedBorder = borderColor ?: if (highlighted) {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.78f else 0.55f)
    } else {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.28f else 0.20f)
    }
    val bgBrush = if (highlighted) {
        Brush.verticalGradient(
            listOf(jade.cardElevated, MaterialTheme.colorScheme.surface)
        )
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surface,
                jade.cardBottom
            )
        )
    }

    Box(
        modifier = modifier
            .then(
                if (onClick != null) Modifier.pressScale(interactionSource) else Modifier
            )
            .shadow(
                elevation = if (jade.isDark) {
                    if (highlighted) 4.dp else 2.dp
                } else {
                    if (highlighted) 4.dp else 2.5.dp
                },
                shape = shape,
                ambientColor = jade.cardShadow.copy(alpha = if (jade.isDark) 0.25f else 0.08f),
                spotColor = jade.cardShadow.copy(alpha = if (jade.isDark) 0.25f else 0.09f)
            )
            .clip(shape)
            .background(bgBrush)
            .ancientDoubleFrame(
                outerColor = resolvedBorder,
                innerColor = resolvedBorder.copy(alpha = if (highlighted) 0.28f else 0.16f),
                cornerAccentColor = if (highlighted) jade.accentText else jade.borderBright.copy(alpha = 0.45f),
                outerWidth = if (highlighted) 1.15.dp else 0.95.dp,
                inset = 3.dp,
                cornerLength = if (highlighted) 7.dp else 5.5.dp,
                drawInnerLine = false,
                cornerRadius = JadeCardCornerRadius
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onClick
                    )
                } else Modifier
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
    val shape = JadeCardShape
    val activeTextColor = contentColorOverride ?: jade.onGlowText
    val isClickable = enabled || clickableWhenDimmed
    val interactionSource = remember { MutableInteractionSource() }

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
                    jade.progressTrack.copy(alpha = 0.85f),
                    jade.softSky.copy(alpha = 0.55f)
                )
            )
        }
    }

    val outerBorder = if (enabled) {
        if (jade.isDark) end.copy(alpha = 0.78f) else start.copy(alpha = 0.88f)
    } else {
        jade.borderBright.copy(alpha = if (jade.isDark) 0.25f else 0.22f)
    }
    val innerBorder = if (enabled) {
        Color.White.copy(alpha = if (jade.isDark) 0.35f else 0.40f)
    } else {
        outerBorder.copy(alpha = 0.25f)
    }
    val tint = if (enabled) activeTextColor else jade.inkMuted

    Box(
        modifier = modifier
            .pressScale(interactionSource, enabled = isClickable)
            .heightIn(min = minHeight)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = if (jade.isDark) 5.dp else 3.dp,
                        shape = shape,
                        ambientColor = start.copy(alpha = 0.25f),
                        spotColor = start.copy(alpha = 0.28f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(bgBrush)
            .ancientDoubleFrame(
                outerColor = outerBorder,
                innerColor = innerBorder,
                cornerAccentColor = if (enabled) activeTextColor.copy(alpha = 0.55f) else outerBorder,
                outerWidth = if (enabled) 1.05.dp else 0.85.dp,
                inset = 2.8.dp,
                cornerLength = 5.5.dp,
                drawInnerLine = false,
                cornerRadius = JadeCardCornerRadius
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                enabled = isClickable,
                onClick = onClick
            )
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
                        fontSize = 13.5.sp,
                        letterSpacing = 0.3.sp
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
                            activeTextColor.copy(alpha = 0.90f)
                        } else jade.inkMuted.copy(alpha = 0.90f),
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
    height: Dp = 14.dp,
    trackColor: Color? = null,
    borderColorOverride: Color? = null,
    labelLeft: String? = null,
    labelCenter: String? = null,
    labelRight: String? = null,
    isLocked: Boolean = false,
    showShimmer: Boolean = false,
    pulseRedBorder: Boolean = false,
    useLightTextOnFill: Boolean? = null,
    accessibleLabel: String? = null
) {
    val jade = JadeTheme.colors
    val target = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 120, easing = LinearEasing),
        label = "bar_progress"
    )
    val shape = RoundedCornerShape(999.dp)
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

    val pulseAlpha = if (pulseRedBorder) {
        val inf = rememberInfiniteTransition(label = "bar_pulse_red")
        val a by inf.animateFloat(
            initialValue = 0.30f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(580, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_red_alpha"
        )
        a
    } else 1f

    val avgLuminance = ((startColor.red * 0.299f + startColor.green * 0.587f + startColor.blue * 0.114f) +
        (endColor.red * 0.299f + endColor.green * 0.587f + endColor.blue * 0.114f)) / 2f
    val fillNeedsLightText = useLightTextOnFill ?: (avgLuminance < 0.54f)
    val trackLuminance = resolvedTrack.red * 0.299f + resolvedTrack.green * 0.587f + resolvedTrack.blue * 0.114f
    val trackTextColor = if (trackLuminance < 0.45f) Color(0xFFEAF3F7) else Color(0xFF222629)
    val fillTextColor = if (fillNeedsLightText) Color(0xFFFFFDF9) else Color(0xFF222629)

    val lightShadow = Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(0f, 0.8f), blurRadius = 2.5f)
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

    val resolvedBorder = when {
        pulseRedBorder -> jade.statusDanger.copy(alpha = pulseAlpha)
        borderColorOverride != null -> borderColorOverride
        isLocked -> jade.inkMuted.copy(alpha = 0.32f)
        avgLuminance > 0.82f -> jade.borderBright.copy(alpha = if (jade.isDark) 0.45f else 0.30f)
        else -> startColor.copy(alpha = if (jade.isDark) 0.55f else 0.42f)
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
            .border(
                width = if (pulseRedBorder) 1.3.dp else 0.85.dp,
                color = resolvedBorder,
                shape = shape
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        if (!isLocked && animatedProgress > 0.002f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                startColor.copy(alpha = shimmerAlpha),
                                endColor.copy(alpha = shimmerAlpha)
                            )
                        )
                    )
            )
            if (height >= 10.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight(0.32f)
                        .align(Alignment.TopStart)
                        .background(Color.White.copy(alpha = if (fillNeedsLightText) 0.14f else 0.28f))
                )
            }
        }

        if (labelCenter != null && height >= 11.dp) {
            Text(
                text = labelCenter,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    fontFeatureSettings = "tnum",
                    shadow = if (centerTextColor == Color(0xFFFFFDF9)) lightShadow else null
                ),
                color = centerTextColor,
                maxLines = 1,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if ((labelLeft != null || labelRight != null) && height >= 11.dp) {
            val isCompactBar = height <= 15.dp
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isCompactBar) 6.dp else 8.dp),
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
                                modifier = Modifier.size(if (isCompactBar) 9.dp else 10.dp)
                            )
                            Spacer(Modifier.width(2.5.dp))
                        }
                        Text(
                            text = labelLeft,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (isCompactBar) 9.sp else 9.5.sp,
                                lineHeight = if (isCompactBar) 11.sp else 12.sp,
                                shadow = if (leftTextColor == Color(0xFFFFFDF9)) lightShadow else null
                            ),
                            color = leftTextColor,
                            maxLines = 1
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (labelRight != null) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = labelRight,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (isCompactBar) 8.7.sp else 9.2.sp,
                            lineHeight = if (isCompactBar) 11.sp else 12.sp,
                            fontFeatureSettings = "tnum",
                            shadow = if (rightTextColor == Color(0xFFFFFDF9)) lightShadow else null
                        ),
                        color = rightTextColor.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
    val isUltimate = rarity.isUltimate
    val shape = RoundedCornerShape(4.dp)
    if (isUltimate) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            RarityThapTuyet.copy(alpha = if (jade.isDark) 0.34f else 0.18f),
                            RarityThapTuyetGold.copy(alpha = if (jade.isDark) 0.22f else 0.16f)
                        )
                    )
                )
                .border(
                    width = 0.95.dp,
                    brush = Brush.horizontalGradient(listOf(RarityThapTuyet, RarityThapTuyetGold)),
                    shape = shape
                )
                .thapTuyetShimmer(enabled = true, cornerRadius = 4.dp)
        ) {
            Text(
                text = rarity.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.3.sp
                ),
                color = if (jade.isDark) RarityThapTuyetGold else RarityThapTuyet,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    } else {
        Surface(
            modifier = modifier,
            color = rarity.color.copy(alpha = if (jade.isDark) 0.18f else 0.10f),
            shape = shape,
            border = BorderStroke(0.8.dp, rarity.color.copy(alpha = 0.65f))
        ) {
            Text(
                text = rarity.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.25.sp
                ),
                color = rarity.color,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

enum class WuxiaItemCategory {
    SWORD,
    HELMET,
    ARMOR,
    PANTS,
    GAUNTLET,
    BOOTS,
    ACCESSORY,
    PILL,
    MANUAL,
    TEAPOT,
    FOOD,
    SEED,
    FERTILIZER,
    ESTATE
}

/**
 * Rounded 48x48dp visual anchor box with rarity-colored border and minimalist classical Canvas glyph.
 */
@Composable
fun RarityItemIconBox(
    category: WuxiaItemCategory,
    rarityColor: Color,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false,
    size: Dp = 48.dp,
    isUltimate: Boolean = (rarityColor == RarityThapTuyet)
) {
    val jade = JadeTheme.colors
    val shape = JadeCardShape
    val tint = if (isLocked) jade.inkMuted else rarityColor
    val ultimateActive = isUltimate && !isLocked

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                when {
                    isLocked -> Brush.verticalGradient(
                        listOf(jade.progressTrack.copy(alpha = 0.72f), jade.progressTrack.copy(alpha = 0.72f))
                    )
                    ultimateActive -> Brush.linearGradient(
                        listOf(
                            RarityThapTuyet.copy(alpha = if (jade.isDark) 0.28f else 0.16f),
                            RarityThapTuyetGold.copy(alpha = if (jade.isDark) 0.18f else 0.14f)
                        )
                    )
                    else -> Brush.verticalGradient(
                        listOf(
                            rarityColor.copy(alpha = if (jade.isDark) 0.16f else 0.09f),
                            rarityColor.copy(alpha = if (jade.isDark) 0.16f else 0.09f)
                        )
                    )
                }
            )
            .then(
                if (ultimateActive) {
                    Modifier.border(
                        width = 1.15.dp,
                        brush = Brush.linearGradient(listOf(RarityThapTuyet, RarityThapTuyetGold)),
                        shape = shape
                    )
                } else {
                    Modifier.border(
                        width = 1.dp,
                        color = if (isLocked) jade.inkMuted.copy(alpha = 0.35f) else rarityColor.copy(alpha = 0.60f),
                        shape = shape
                    )
                }
            )
            .thapTuyetShimmer(enabled = ultimateActive, cornerRadius = JadeCardCornerRadius),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size * 0.56f)
                .alpha(if (isLocked) 0.38f else 1f)
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val sw = this.size.minDimension * 0.085f

            when (category) {
                WuxiaItemCategory.SWORD -> {
                    // Minimal diagonal wuxia sword
                    drawLine(tint, Offset(w * 0.78f, h * 0.14f), Offset(w * 0.28f, h * 0.64f), sw * 1.25f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.20f, h * 0.54f), Offset(w * 0.40f, h * 0.74f), sw * 1.15f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.28f, h * 0.64f), Offset(w * 0.14f, h * 0.80f), sw, StrokeCap.Round)
                }
                WuxiaItemCategory.HELMET -> {
                    val crown = Path().apply {
                        moveTo(w * 0.18f, h * 0.72f)
                        quadraticTo(w * 0.20f, h * 0.24f, cx, h * 0.20f)
                        quadraticTo(w * 0.80f, h * 0.24f, w * 0.82f, h * 0.72f)
                        close()
                    }
                    drawPath(crown, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                    drawLine(tint, Offset(cx, h * 0.10f), Offset(cx, h * 0.22f), sw, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.14f, h * 0.74f), Offset(w * 0.86f, h * 0.74f), sw, StrokeCap.Round)
                }
                WuxiaItemCategory.ARMOR -> {
                    val robe = Path().apply {
                        moveTo(w * 0.34f, h * 0.16f)
                        lineTo(w * 0.12f, h * 0.34f)
                        lineTo(w * 0.24f, h * 0.46f)
                        lineTo(w * 0.28f, h * 0.84f)
                        lineTo(w * 0.72f, h * 0.84f)
                        lineTo(w * 0.76f, h * 0.46f)
                        lineTo(w * 0.88f, h * 0.34f)
                        lineTo(w * 0.66f, h * 0.16f)
                        quadraticTo(cx, h * 0.26f, w * 0.34f, h * 0.16f)
                        close()
                    }
                    drawPath(robe, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                    drawLine(tint, Offset(w * 0.28f, h * 0.56f), Offset(w * 0.72f, h * 0.56f), sw * 0.8f)
                }
                WuxiaItemCategory.PANTS -> {
                    val pants = Path().apply {
                        moveTo(w * 0.26f, h * 0.16f)
                        lineTo(w * 0.74f, h * 0.16f)
                        lineTo(w * 0.80f, h * 0.84f)
                        lineTo(w * 0.58f, h * 0.84f)
                        lineTo(cx, h * 0.48f)
                        lineTo(w * 0.42f, h * 0.84f)
                        lineTo(w * 0.20f, h * 0.84f)
                        close()
                    }
                    drawPath(pants, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                    drawLine(tint, Offset(w * 0.26f, h * 0.28f), Offset(w * 0.74f, h * 0.28f), sw * 0.8f)
                }
                WuxiaItemCategory.GAUNTLET -> {
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.26f, h * 0.22f),
                        size = Size(w * 0.48f, h * 0.46f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f, w * 0.12f),
                        style = Stroke(sw)
                    )
                    drawLine(tint, Offset(w * 0.26f, h * 0.78f), Offset(w * 0.74f, h * 0.78f), sw * 1.1f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.40f, h * 0.22f), Offset(w * 0.40f, h * 0.44f), sw * 0.8f)
                    drawLine(tint, Offset(w * 0.56f, h * 0.22f), Offset(w * 0.56f, h * 0.44f), sw * 0.8f)
                }
                WuxiaItemCategory.BOOTS -> {
                    val boot = Path().apply {
                        moveTo(w * 0.30f, h * 0.18f)
                        lineTo(w * 0.56f, h * 0.18f)
                        lineTo(w * 0.56f, h * 0.56f)
                        quadraticTo(w * 0.78f, h * 0.56f, w * 0.82f, h * 0.78f)
                        lineTo(w * 0.26f, h * 0.78f)
                        close()
                    }
                    drawPath(boot, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                }
                WuxiaItemCategory.ACCESSORY -> {
                    val r = this.size.minDimension * 0.34f
                    drawCircle(tint, radius = r, center = Offset(cx, cy + h * 0.05f), style = Stroke(sw))
                    drawCircle(tint, radius = r * 0.34f, center = Offset(cx, cy + h * 0.05f), style = Stroke(sw * 0.85f))
                    drawLine(tint, Offset(cx, h * 0.10f), Offset(cx, h * 0.22f), sw, StrokeCap.Round)
                }
                WuxiaItemCategory.PILL -> {
                    val r = this.size.minDimension * 0.35f
                    drawCircle(tint.copy(alpha = 0.20f), radius = r, center = Offset(cx, cy))
                    drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(sw))
                    drawArc(
                        color = tint,
                        startAngle = -140f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.62f, cy - r * 0.62f),
                        size = Size(r * 1.24f, r * 1.24f),
                        style = Stroke(sw * 0.85f, cap = StrokeCap.Round)
                    )
                }
                WuxiaItemCategory.MANUAL -> {
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.20f, h * 0.14f),
                        size = Size(w * 0.60f, h * 0.72f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f),
                        style = Stroke(sw)
                    )
                    drawLine(tint, Offset(w * 0.34f, h * 0.14f), Offset(w * 0.34f, h * 0.86f), sw * 0.8f)
                    drawLine(tint, Offset(w * 0.48f, h * 0.34f), Offset(w * 0.66f, h * 0.34f), sw * 0.8f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.48f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), sw * 0.8f, StrokeCap.Round)
                }
                WuxiaItemCategory.TEAPOT -> {
                    drawOval(tint, Offset(w * 0.22f, h * 0.34f), Size(w * 0.52f, h * 0.46f), style = Stroke(sw))
                    drawLine(tint, Offset(w * 0.34f, h * 0.30f), Offset(w * 0.62f, h * 0.30f), sw, StrokeCap.Round)
                    drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.48f, h * 0.22f))
                    drawLine(tint, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.10f, h * 0.36f), sw, StrokeCap.Round)
                    drawArc(tint, -90f, 180f, false, Offset(w * 0.66f, h * 0.40f), Size(w * 0.20f, h * 0.30f), style = Stroke(sw))
                }
                WuxiaItemCategory.FOOD -> {
                    drawArc(tint, 0f, 180f, false, Offset(w * 0.14f, h * 0.32f), Size(w * 0.72f, h * 0.44f), style = Stroke(sw))
                    drawLine(tint, Offset(w * 0.14f, h * 0.54f), Offset(w * 0.86f, h * 0.54f), sw, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.32f, h * 0.78f), Offset(w * 0.68f, h * 0.78f), sw, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.42f, h * 0.38f), sw * 0.8f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.58f, h * 0.20f), Offset(w * 0.62f, h * 0.38f), sw * 0.8f, StrokeCap.Round)
                }
                WuxiaItemCategory.SEED, WuxiaItemCategory.FERTILIZER -> {
                    drawLine(tint, Offset(cx, h * 0.82f), Offset(cx, h * 0.36f), sw, StrokeCap.Round)
                    val leafL = Path().apply {
                        moveTo(cx, h * 0.56f)
                        quadraticTo(w * 0.18f, h * 0.50f, w * 0.20f, h * 0.24f)
                        quadraticTo(w * 0.44f, h * 0.28f, cx, h * 0.56f)
                    }
                    val leafR = Path().apply {
                        moveTo(cx, h * 0.48f)
                        quadraticTo(w * 0.82f, h * 0.42f, w * 0.80f, h * 0.18f)
                        quadraticTo(w * 0.56f, h * 0.22f, cx, h * 0.48f)
                    }
                    drawPath(leafL, color = tint, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
                    drawPath(leafR, color = tint, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
                }
                WuxiaItemCategory.ESTATE -> {
                    val roof = Path().apply {
                        moveTo(w * 0.12f, h * 0.44f)
                        lineTo(cx, h * 0.18f)
                        lineTo(w * 0.88f, h * 0.44f)
                        close()
                    }
                    drawPath(roof, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                    drawRect(tint, Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.38f), style = Stroke(sw))
                    drawRect(tint, Offset(w * 0.43f, h * 0.58f), Size(w * 0.14f, h * 0.24f), style = Stroke(sw * 0.8f))
                }
            }
        }

        if (isLocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f), RoundedCornerShape(4.dp))
                    .padding(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Chưa đủ cảnh giới",
                    tint = jade.statusDanger,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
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

// ==================== DIALOGS: BREAKTHROUGH (NORMAL + THẬP TUYỆT), RENAME ====================

@Composable
fun BreakthroughDialog(
    preview: BreakthroughPreview,
    hasJoinedSect: Boolean,
    onGoToMartialHall: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    thapTuyetPreview: BreakthroughPreview? = null,
    onConfirmThapTuyet: () -> Unit = {}
) {
    val jade = JadeTheme.colors
    var selectThapTuyet by remember(thapTuyetPreview != null) {
        mutableStateOf(thapTuyetPreview?.canBreakthrough == true)
    }
    val activePreview = if (selectThapTuyet && thapTuyetPreview != null) thapTuyetPreview else preview
    val activeConfirm = if (selectThapTuyet && thapTuyetPreview != null) onConfirmThapTuyet else onConfirm
    val accentFrame = when {
        selectThapTuyet -> jade.coinGold
        activePreview.canBreakthrough -> jade.cinnabar
        else -> jade.brassGold
    }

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
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            val listMaxH = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.56f).coerceIn(240.dp, 420.dp)
            } else {
                360.dp
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 450.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = accentFrame.copy(alpha = 0.88f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.brassGold,
                        outerWidth = 1.25.dp,
                        inset = 3.dp,
                        cornerLength = 9.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header with icon & serif title (dismiss via outside tap / Back)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val iconTint = when {
                            selectThapTuyet -> jade.coinGold
                            activePreview.canBreakthrough -> jade.cinnabar
                            else -> jade.cinnabar
                        }
                        val iconBoxShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(iconBoxShape)
                                .background(iconTint.copy(alpha = 0.12f))
                                .border(0.85.dp, iconTint.copy(alpha = 0.45f), iconBoxShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (activePreview.canBreakthrough) Icons.Filled.AutoAwesome else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = when {
                                selectThapTuyet -> "Cửu Cực • Thập Tuyệt"
                                activePreview.isPeakRealm -> "Đỉnh Cao Võ Đạo"
                                activePreview.canBreakthrough -> "Đột Phá Cảnh Giới"
                                else -> "Chưa Đủ Điều Kiện Đột Phá"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Scrollable body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = listMaxH)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        if (thapTuyetPreview != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = if (!selectThapTuyet) jade.glowStart.copy(alpha = 0.16f) else jade.progressTrack,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (!selectThapTuyet) jade.borderBright else jade.borderSubtle
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectThapTuyet = false }
                                        .testTag("tab_breakthrough_normal")
                                ) {
                                    Text(
                                        text = "Đột Phá Chuẩn",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (!selectThapTuyet) jade.accentText else jade.inkMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                    )
                                }
                                Surface(
                                    color = if (selectThapTuyet) jade.coinGold.copy(alpha = 0.18f) else jade.progressTrack,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selectThapTuyet) jade.coinGold else jade.borderSubtle
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectThapTuyet = true }
                                        .testTag("tab_breakthrough_thap_tuyet")
                                ) {
                                    Text(
                                        text = "Cực Hạn Thập Tuyệt",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selectThapTuyet) jade.coinGold else jade.inkMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Realm transition ribbon
                        Surface(
                            color = jade.cardElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.85.dp, jade.borderBright.copy(alpha = 0.42f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activePreview.currentTitle,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = WuxiaDisplayFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "→",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selectThapTuyet) jade.coinGold else jade.cinnabar
                                )
                                Text(
                                    text = activePreview.nextTitle,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (selectThapTuyet) jade.coinGold else jade.accentText
                                )
                            }
                        }

                        if (activePreview.conditions.isNotEmpty() && !activePreview.isPeakRealm) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (selectThapTuyet) "6 Điều Kiện Cửu Cực - Thập Tuyệt:" else "Điều kiện đột phá:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                activePreview.conditions.forEach { cond ->
                                    Surface(
                                        color = if (cond.met) {
                                            jade.statusSuccess.copy(alpha = if (jade.isDark) 0.14f else 0.08f)
                                        } else {
                                            jade.cinnabar.copy(alpha = if (jade.isDark) 0.14f else 0.07f)
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (cond.met) jade.statusSuccess.copy(alpha = 0.48f) else jade.cinnabar.copy(alpha = 0.48f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (cond.met) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                                contentDescription = null,
                                                tint = if (cond.met) jade.statusSuccess else jade.cinnabar,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                RichCurrencyText(
                                                    text = cond.label,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    iconSize = 11.5.dp
                                                )
                                                RichCurrencyText(
                                                    text = cond.detail,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    iconSize = 10.5.dp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = activePreview.conversionNote,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = activePreview.bonusStatNote,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp
                            ),
                            color = if (jade.isDark) jade.coinGold else Color(0xFF9C691F)
                        )
                    }

                    var showLowQiConfirm by remember(preview.currentAmount, selectThapTuyet) { mutableStateOf(false) }

                    if (showLowQiConfirm && activePreview.requiresQiBloodWarning && !selectThapTuyet) {
                        val subShape = RoundedCornerShape(6.dp)
                        Surface(
                            color = jade.cinnabar.copy(alpha = if (jade.isDark) 0.16f else 0.09f),
                            shape = subShape,
                            border = BorderStroke(1.dp, jade.cinnabar.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("low_qi_breakthrough_warning")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Khí Huyết hiện đạt ${GameFormulas.formatDecimal(activePreview.currentAmount, 0)}/999. Nén thêm sẽ quy đổi nhiều Nội Kình khởi đầu hơn khi lên Minh Kình và giữ mốc Thập Tuyệt (có thể dùng Bổ Nguyên Tái Tạo ở Minh Kình+ để bù mốc sau).",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showLowQiConfirm = false },
                                        shape = subShape,
                                        border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.55f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "Tiếp Tục Nén",
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(subShape)
                                            .background(Brush.verticalGradient(listOf(Color(0xFFC94936), Color(0xFFA72C1E))))
                                            .border(0.9.dp, jade.brassGold.copy(alpha = 0.75f), subShape)
                                            .clickable {
                                                showLowQiConfirm = false
                                                onDismiss()
                                                activeConfirm()
                                            }
                                            .padding(horizontal = 10.dp, vertical = 10.dp)
                                            .testTag("confirm_low_qi_breakthrough_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Vẫn Đột Phá",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFFFFFBF2),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Bottom action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val secondaryShape = RoundedCornerShape(6.dp)
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = secondaryShape,
                                border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.50f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dismiss_breakthrough_button")
                            ) {
                                Text(
                                    text = if (activePreview.canBreakthrough) "Tiếp Tục Nén" else "Đã Hiểu",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            when {
                                !activePreview.isPeakRealm && activePreview.canBreakthrough -> {
                                    val btnTop = if (selectThapTuyet) Color(0xFFECD69B) else Color(0xFFC94936)
                                    val btnBot = if (selectThapTuyet) Color(0xFFC5A059) else Color(0xFFA72C1E)
                                    val btnTxt = if (selectThapTuyet) Color(0xFF2B200E) else Color(0xFFFFFBF2)
                                    Box(
                                        modifier = Modifier
                                            .weight(1.15f)
                                            .shadow(2.dp, secondaryShape)
                                            .clip(secondaryShape)
                                            .background(Brush.verticalGradient(listOf(btnTop, btnBot)))
                                            .border(0.9.dp, jade.brassGold.copy(alpha = 0.72f), secondaryShape)
                                            .clickable {
                                                if (activePreview.requiresQiBloodWarning && !selectThapTuyet) {
                                                    showLowQiConfirm = true
                                                } else {
                                                    onDismiss()
                                                    activeConfirm()
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 10.dp)
                                            .testTag(
                                                if (selectThapTuyet) "confirm_thap_tuyet_button" else "confirm_breakthrough_button"
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = btnTxt, modifier = Modifier.size(15.dp))
                                            Text(
                                                text = if (selectThapTuyet) "Phá Hạn Thập Tuyệt" else "Đột Phá Ngay",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = btnTxt,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                !hasJoinedSect -> {
                                    Box(
                                        modifier = Modifier
                                            .weight(1.15f)
                                            .shadow(2.dp, secondaryShape)
                                            .clip(secondaryShape)
                                            .background(Brush.verticalGradient(listOf(Color(0xFFECD69B), Color(0xFFC5A059))))
                                            .border(0.9.dp, Color(0xFF8B6A2B).copy(alpha = 0.75f), secondaryShape)
                                            .clickable {
                                                onDismiss()
                                                onGoToMartialHall()
                                            }
                                            .padding(horizontal = 10.dp, vertical = 10.dp)
                                            .testTag("dialog_go_martial_hall"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Đến Võ Quán",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF2B200E),
                                            maxLines = 1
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
        shape = JadeCardShape,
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
                    unfocusedBorderColor = jade.borderBright.copy(alpha = 0.35f),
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
                shape = JadeCardShape,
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

/**
 * Fullscreen milestone celebration overlay ("Đóng Ấn Đột Phá / Thức Tỉnh")
 * lasting 1.8s (auto-dismiss) or skipped immediately on tap anywhere.
 */
@Composable
fun MilestoneSealOverlay(
    badge: String,
    title: String,
    subtitle: String,
    isUltimate: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val backdropAlpha = remember { Animatable(0f) }
    val scrollScale = remember { Animatable(0.88f) }
    val qiWave = remember { Animatable(0f) }
    val sealStamp = remember { Animatable(0f) }
    val impactRipple = remember { Animatable(0f) }

    val stampOvershoot = remember {
        Easing { t ->
            val x = t - 1f
            val s = 1.6f
            x * x * ((s + 1f) * x + s) + 1f
        }
    }

    LaunchedEffect(badge, title, subtitle) {
        launch { backdropAlpha.animateTo(1f, tween(180, easing = FastOutSlowInEasing)) }
        launch { scrollScale.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
        launch { qiWave.animateTo(1f, tween(1350, easing = FastOutSlowInEasing)) }
        launch {
            delay(160L)
            sealStamp.animateTo(1f, tween(310, easing = stampOvershoot))
            impactRipple.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
        delay(1_800L)
        onDismiss()
    }

    val waveColorPrimary = if (isUltimate) RarityThapTuyetGold else jade.glowEnd
    val waveColorSecondary = if (isUltimate) RarityThapTuyet else jade.brassGold
    val sealRed = if (isUltimate) RarityThapTuyet else jade.cinnabar

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f * backdropAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("milestone_seal_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Expanding radial qi aura behind the calligraphic scroll plaque
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.48f)
            val maxR = size.minDimension * 0.68f
            val waveP = qiWave.value

            // Ambient radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        waveColorPrimary.copy(alpha = (0.30f * (1f - waveP * 0.45f)).coerceIn(0f, 1f)),
                        waveColorSecondary.copy(alpha = (0.14f * (1f - waveP * 0.55f)).coerceIn(0f, 1f)),
                        Color.Transparent
                    ),
                    center = center,
                    radius = (maxR * (0.35f + waveP * 0.75f)).coerceAtLeast(1f)
                ),
                radius = maxR * (0.35f + waveP * 0.75f),
                center = center
            )

            // Twin expanding qi waves
            listOf(0f, 0.24f).forEach { lag ->
                val p = ((waveP - lag) / (1f - lag)).coerceIn(0f, 1f)
                if (p > 0.01f) {
                    val alpha = ((1f - p) * 0.65f).coerceIn(0f, 1f)
                    drawCircle(
                        color = waveColorPrimary.copy(alpha = alpha),
                        radius = maxR * (0.20f + p * 0.80f),
                        center = center,
                        style = Stroke(width = (3.5.dp.toPx() * (1f - p * 0.6f)).coerceAtLeast(1f))
                    )
                }
            }
        }

        // Calligraphic announcement plaque + bottom-right animated red seal
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scrollScale.value
                    scaleY = scrollScale.value
                    alpha = backdropAlpha.value
                }
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .ancientDoubleFrame(
                        outerColor = if (isUltimate) RarityThapTuyet else jade.brassGold,
                        innerColor = (if (isUltimate) RarityThapTuyetGold else jade.borderBright).copy(alpha = 0.40f),
                        cornerAccentColor = if (isUltimate) RarityThapTuyetGold else jade.brassGold,
                        outerWidth = 1.5.dp,
                        inset = 4.dp,
                        cornerLength = 11.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .thapTuyetShimmer(enabled = isUltimate, cornerRadius = JadeCardCornerRadius)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = sealRed.copy(alpha = if (jade.isDark) 0.22f else 0.10f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(
                            0.9.dp,
                            if (isUltimate) RarityThapTuyetGold.copy(alpha = 0.85f) else sealRed.copy(alpha = 0.70f)
                        )
                    ) {
                        Text(
                            text = badge.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp,
                                fontSize = 10.sp
                            ),
                            color = if (isUltimate && jade.isDark) RarityThapTuyetGold else sealRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = WuxiaCalligraphyFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 32.sp
                        ),
                        color = if (isUltimate) {
                            if (jade.isDark) RarityThapTuyetGold else RarityThapTuyet
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textAlign = TextAlign.Center
                    )

                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 36.dp)
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Chạm để bỏ qua",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = jade.inkMuted.copy(alpha = 0.78f)
                    )
                }
            }

            // Animated Red Cinnabar Seal slamming into the bottom-right corner
            val sealScale = 2.3f - 1.3f * sealStamp.value
            val sealAlpha = (sealStamp.value * 1.6f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 12.dp)
                    .size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                if (impactRipple.value in 0.01f..0.99f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val p = impactRipple.value
                        drawCircle(
                            color = sealRed.copy(alpha = (1f - p) * 0.65f),
                            radius = (size.minDimension * 0.45f) + p * 22.dp.toPx(),
                            style = Stroke(width = 2.dp.toPx() * (1f - p * 0.6f))
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = sealScale
                            scaleY = sealScale
                            rotationZ = -10f + 2f * sealStamp.value
                            alpha = sealAlpha
                        }
                        .size(46.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(sealRed.copy(alpha = if (jade.isDark) 0.24f else 0.14f))
                        .border(1.8.dp, sealRed, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        BreakthroughSealIcon(
                            tint = sealRed,
                            size = 18.dp
                        )
                        Text(
                            text = if (isUltimate) "THẬP TUYỆT" else "ĐẮC ĐẠO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 7.2.sp,
                                letterSpacing = 0.4.sp
                            ),
                            color = sealRed,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

