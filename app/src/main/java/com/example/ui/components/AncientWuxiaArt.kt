package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BottomTab
import com.example.model.EquipmentSlot
import com.example.model.MajorRealm
import com.example.model.SubRealm
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ==================== CLASSICAL REALM & DISPLAY FORMATTERS (UI-ONLY) ====================

/**
 * Formats realm title strictly in classical hyphenated format:
 * e.g. `Minh Kình - Hậu Kỳ`, `Ám Kình - Sơ Kỳ`, `Tiên Thiên - Viên Mãn`, `Phàm Nhân`.
 */
fun formatClassicalRealmTitle(majorRealm: MajorRealm, subRealm: SubRealm): String {
    if (!majorRealm.hasSubRealms) return majorRealm.displayName
    return "${majorRealm.displayName} - ${subRealm.displayName}"
}

/**
 * Dynamic primary cultivation button label mapped to major realm:
 * - Phàm Trần -> Rèn Luyện
 * - Minh Kình, Ám Kình, Tông Sư, Đại Tông Sư -> Vận Kình
 * - Hậu Thiên, Tiên Thiên -> Chu Thiên
 */
fun primaryCultivationActionLabel(majorRealm: MajorRealm): String = when (majorRealm) {
    MajorRealm.PHAM_TRAN -> "Rèn Luyện"
    MajorRealm.MINH_KINH, MajorRealm.AM_KINH, MajorRealm.TONG_SU, MajorRealm.DAI_TONG_SU -> "Vận Kình"
    MajorRealm.HAU_THIEN, MajorRealm.TIEN_THIEN -> "Chu Thiên"
}

/**
 * Ultra-subtle handmade Xuan / Do rice paper grain overlay (`vân giấy xước siêu nhẹ`).
 */
fun Modifier.ricePaperGrain(isDark: Boolean): Modifier = this.drawBehind {
    val fiberColor = if (isDark) {
        Color(0xFF7FD1DC).copy(alpha = 0.025f)
    } else {
        Color(0xFF2B6777).copy(alpha = 0.035f)
    }
    val warmFiber = if (isDark) {
        Color(0xFFFFFFFF).copy(alpha = 0.015f)
    } else {
        Color(0xFFC87D32).copy(alpha = 0.028f)
    }
    val stepY = 22.dp.toPx()
    val stepX = 36.dp.toPx()
    var row = 0
    var y = 6.dp.toPx()
    while (y < size.height) {
        val xOffset = if (row % 2 == 0) 0f else stepX * 0.5f
        var x = xOffset
        var col = 0
        while (x < size.width) {
            val seed = (row * 31 + col * 17) % 7
            val len = (7f + seed * 2.2f).dp.toPx()
            val tilt = (seed - 3) * 0.9f
            drawLine(
                color = if ((row + col) % 3 == 0) warmFiber else fiberColor,
                start = Offset(x, y),
                end = Offset(x + len, y + tilt),
                strokeWidth = 0.7.dp.toPx(),
                cap = StrokeCap.Round
            )
            x += stepX
            col++
        }
        y += stepY
        row++
    }
}

/**
 * Classical rounded scroll border (`8.dp`) with 4 stepped ancient meander corner ornaments
 * (viền mảnh thanh ngọc + họa tiết 4 góc hồi văn cổ điển).
 */
fun Modifier.ancientDoubleFrame(
    outerColor: Color,
    innerColor: Color = outerColor.copy(alpha = 0.25f),
    cornerAccentColor: Color = outerColor,
    outerWidth: Dp = 1.dp,
    inset: Dp = 3.dp,
    cornerLength: Dp = 7.dp,
    drawInnerLine: Boolean = true,
    drawCorners: Boolean = true,
    cornerRadius: Dp = 8.dp
): Modifier = this.drawWithContent {
    drawContent()
    val ow = outerWidth.toPx()
    val half = ow / 2f
    val rPx = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.35f)
    val cr = CornerRadius(rPx, rPx)

    // Thin outer rounded border
    drawRoundRect(
        color = outerColor,
        topLeft = Offset(half, half),
        size = Size((size.width - ow).coerceAtLeast(0f), (size.height - ow).coerceAtLeast(0f)),
        cornerRadius = cr,
        style = Stroke(width = ow)
    )

    // Delicate optional inset hairline
    if (drawInnerLine && size.width > inset.toPx() * 5f && size.height > inset.toPx() * 5f) {
        val ins = inset.toPx()
        val innerR = (rPx - ins * 0.55f).coerceAtLeast(0f)
        drawRoundRect(
            color = innerColor,
            topLeft = Offset(ins, ins),
            size = Size((size.width - ins * 2f).coerceAtLeast(0f), (size.height - ins * 2f).coerceAtLeast(0f)),
            cornerRadius = CornerRadius(innerR, innerR),
            style = Stroke(width = (ow * 0.55f).coerceAtLeast(0.65f))
        )
    }

    // 4 classical stepped meander corner ornaments (hồi văn cổ điển) inset cleanly inside rounded corners
    if (drawCorners && cornerLength.value > 0f && size.minDimension > 24f) {
        val cl = cornerLength.toPx().coerceAtMost(size.minDimension * 0.22f)
        val cw = (ow * 1.15f).coerceAtLeast(1.1.dp.toPx())
        val pad = (inset.toPx() + 1.5.dp.toPx()).coerceAtMost(size.minDimension * 0.16f)
        val hook = cl * 0.38f
        val meanderColor = cornerAccentColor.copy(alpha = 0.72f)

        fun drawMeanderCorner(originX: Float, originY: Float, dirX: Float, dirY: Float) {
            val p = Path().apply {
                moveTo(originX + dirX * cl, originY)
                lineTo(originX, originY)
                lineTo(originX, originY + dirY * cl)
                lineTo(originX + dirX * hook, originY + dirY * cl)
                lineTo(originX + dirX * hook, originY + dirY * hook)
                lineTo(originX + dirX * cl, originY + dirY * hook)
            }
            drawPath(
                path = p,
                color = meanderColor,
                style = Stroke(width = cw, cap = StrokeCap.Square, join = StrokeJoin.Miter)
            )
        }

        drawMeanderCorner(pad, pad, 1f, 1f)
        drawMeanderCorner(size.width - pad, pad, -1f, 1f)
        drawMeanderCorner(pad, size.height - pad, 1f, -1f)
        drawMeanderCorner(size.width - pad, size.height - pad, -1f, -1f)
    }
}

// ==================== CLASSICAL ANCIENT WUXIA / XIANXIA ICONS ====================

/**
 * Octagonal Bagua & Taiji Yin-Yang seal icon (replaces modern Settings gear).
 */
@Composable
fun BaguaSealIcon(
    tint: Color,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier
            )
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.46f
        val innerR = outerR * 0.56f
        val strokeW = this.size.minDimension * 0.065f

        // Outer octagon frame (Bát Quái)
        val octagon = Path()
        for (i in 0 until 8) {
            val a = (i * 45.0 - 22.5) * PI / 180.0
            val x = cx + (cos(a) * outerR).toFloat()
            val y = cy + (sin(a) * outerR).toFloat()
            if (i == 0) octagon.moveTo(x, y) else octagon.lineTo(x, y)
        }
        octagon.close()
        drawPath(octagon, color = tint, style = Stroke(width = strokeW, join = StrokeJoin.Miter))

        // 8 delicate radial trigram ticks between octagon and inner Taiji circle
        val tickR1 = innerR + strokeW * 1.15f
        val tickR2 = outerR - strokeW * 1.15f
        for (i in 0 until 8) {
            val a = (i * 45.0) * PI / 180.0
            val sx = cx + (cos(a) * tickR1).toFloat()
            val sy = cy + (sin(a) * tickR1).toFloat()
            val ex = cx + (cos(a) * tickR2).toFloat()
            val ey = cy + (sin(a) * tickR2).toFloat()
            drawLine(tint.copy(alpha = 0.78f), Offset(sx, sy), Offset(ex, ey), strokeW * 0.7f, StrokeCap.Butt)
        }

        // Inner Taiji ring
        drawCircle(tint, radius = innerR, center = Offset(cx, cy), style = Stroke(width = strokeW * 0.9f))

        // S-curve dividing Yin & Yang
        val sCurve = Path().apply {
            moveTo(cx, cy - innerR)
            cubicTo(cx + innerR * 0.72f, cy - innerR * 0.5f, cx - innerR * 0.72f, cy + innerR * 0.5f, cx, cy + innerR)
        }
        drawPath(sCurve, color = tint, style = Stroke(width = strokeW * 0.8f))

        // Yin / Yang eyes
        drawCircle(tint, radius = innerR * 0.16f, center = Offset(cx, cy - innerR * 0.45f))
        drawCircle(tint, radius = innerR * 0.16f, center = Offset(cx, cy + innerR * 0.45f), style = Stroke(width = strokeW * 0.65f))
    }
}

/**
 * Classical bamboo calligraphy brush icon (replaces modern edit pencil).
 */
@Composable
fun BrushPenIcon(
    tint: Color,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.11f
        // Bamboo shaft
        drawLine(
            color = tint,
            start = Offset(w * 0.84f, h * 0.14f),
            end = Offset(w * 0.36f, h * 0.62f),
            strokeWidth = sw,
            cap = StrokeCap.Square
        )
        // Collar band
        drawLine(
            color = tint,
            start = Offset(w * 0.30f, h * 0.56f),
            end = Offset(w * 0.42f, h * 0.68f),
            strokeWidth = sw * 0.7f,
            cap = StrokeCap.Butt
        )
        // Tapered ink brush tip
        val tip = Path().apply {
            moveTo(w * 0.36f, h * 0.62f)
            quadraticTo(w * 0.18f, h * 0.66f, w * 0.14f, h * 0.86f)
            quadraticTo(w * 0.34f, h * 0.82f, w * 0.36f, h * 0.62f)
            close()
        }
        drawPath(tip, color = tint)
    }
}

/**
 * Classical region mountain-seal mark for header location tag.
 */
@Composable
fun RegionSealDiamond(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 9.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val diamond = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.5f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.5f)
            close()
        }
        drawPath(diamond, color = tint)
    }
}

/**
 * Classical icon switcher for the 5 bottom navigation tabs:
 * - Tàng Kinh: Ancient bound silk/bamboo scripture scroll
 * - Căn Cốt: Meridian diamond jade & spine nodes
 * - Tiểu Viện: Classical upturned-eave pavilion courtyard roof
 * - Linh Điền: Ancient square field glyph (`田`) with tender sprout
 * - Phường Thị: Classical town gatehouse archway / octagonal lantern
 */
@Composable
fun AncientTabIcon(
    tab: BottomTab,
    tint: Color,
    selected: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * if (selected) 0.085f else 0.068f

        when (tab) {
            BottomTab.MARTIAL -> {
                // Tàng Kinh — Ancient silk scripture book / scroll with vertical binding
                val fillAlpha = if (selected) 0.18f else 0f
                drawRect(
                    color = tint.copy(alpha = fillAlpha),
                    topLeft = Offset(w * 0.18f, h * 0.15f),
                    size = Size(w * 0.64f, h * 0.70f)
                )
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.15f),
                    size = Size(w * 0.64f, h * 0.70f),
                    style = Stroke(width = sw)
                )
                // Thread-bound spine line & 3 horizontal stitch marks
                drawLine(tint, Offset(w * 0.34f, h * 0.15f), Offset(w * 0.34f, h * 0.85f), sw * 0.85f)
                listOf(0.32f, 0.50f, 0.68f).forEach { y ->
                    drawLine(tint, Offset(w * 0.18f, h * y), Offset(w * 0.34f, h * y), sw * 0.65f)
                }
                // Inner title slip box (thư thiêm)
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.50f, h * 0.27f),
                    size = Size(w * 0.20f, h * 0.36f),
                    style = Stroke(width = sw * 0.75f)
                )
                drawLine(tint, Offset(w * 0.60f, h * 0.34f), Offset(w * 0.60f, h * 0.56f), sw * 0.6f)
            }

            BottomTab.STATS -> {
                // Căn Cốt — Meridian jade lozenge with 5-element dantian nodes
                val outer = Path().apply {
                    moveTo(w * 0.50f, h * 0.10f)
                    lineTo(w * 0.88f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.90f)
                    lineTo(w * 0.12f, h * 0.50f)
                    close()
                }
                if (selected) drawPath(outer, color = tint.copy(alpha = 0.18f))
                drawPath(outer, color = tint, style = Stroke(width = sw, join = StrokeJoin.Miter))
                // Cross meridian channels
                drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.78f), sw * 0.65f)
                drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.26f, h * 0.50f), Offset(w * 0.74f, h * 0.50f), sw * 0.65f)
                // Inner square dantian seal
                val core = w * 0.18f
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.50f - core / 2f, h * 0.50f - core / 2f),
                    size = Size(core, core),
                    style = if (selected) androidx.compose.ui.graphics.drawscope.Fill else Stroke(width = sw * 0.85f)
                )
            }

            BottomTab.HOME -> {
                // Tiểu Viện — Upturned classical two-eave pavilion roof + courtyard pillars
                val roof = Path().apply {
                    moveTo(w * 0.10f, h * 0.44f)
                    quadraticTo(w * 0.36f, h * 0.34f, w * 0.50f, h * 0.14f)
                    quadraticTo(w * 0.64f, h * 0.34f, w * 0.90f, h * 0.44f)
                    close()
                }
                if (selected) drawPath(roof, color = tint.copy(alpha = 0.22f))
                drawPath(roof, color = tint, style = Stroke(width = sw, join = StrokeJoin.Miter))
                // Spire finial
                drawLine(tint, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.15f), sw * 0.9f)
                // Pillars & inner moon-door frame
                drawLine(tint, Offset(w * 0.25f, h * 0.44f), Offset(w * 0.25f, h * 0.84f), sw)
                drawLine(tint, Offset(w * 0.75f, h * 0.44f), Offset(w * 0.75f, h * 0.84f), sw)
                drawLine(tint, Offset(w * 0.14f, h * 0.84f), Offset(w * 0.86f, h * 0.84f), sw)
                // Courtyard inner door square
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.41f, h * 0.56f),
                    size = Size(w * 0.18f, h * 0.28f),
                    style = if (selected) androidx.compose.ui.graphics.drawscope.Fill else Stroke(width = sw * 0.78f)
                )
            }

            BottomTab.FARM -> {
                // Linh Điền — Ancient character 田 (terraced square plot) topped with spirit leaf
                val plotTop = h * 0.34f
                val plotSize = w * 0.58f
                val plotLeft = (w - plotSize) / 2f
                if (selected) {
                    drawRect(tint.copy(alpha = 0.18f), Offset(plotLeft, plotTop), Size(plotSize, plotSize * 0.88f))
                }
                val plotH = plotSize * 0.88f
                drawRect(tint, Offset(plotLeft, plotTop), Size(plotSize, plotH), style = Stroke(width = sw))
                drawLine(tint, Offset(w * 0.50f, plotTop), Offset(w * 0.50f, plotTop + plotH), sw * 0.8f)
                drawLine(tint, Offset(plotLeft, plotTop + plotH * 0.5f), Offset(plotLeft + plotSize, plotTop + plotH * 0.5f), sw * 0.8f)
                // Sprouting twin leaves above the field
                drawLine(tint, Offset(w * 0.50f, h * 0.15f), Offset(w * 0.50f, plotTop), sw * 0.8f)
                val leftLeaf = Path().apply {
                    moveTo(w * 0.50f, h * 0.26f)
                    quadraticTo(w * 0.34f, h * 0.24f, w * 0.30f, h * 0.12f)
                    quadraticTo(w * 0.44f, h * 0.14f, w * 0.50f, h * 0.26f)
                }
                val rightLeaf = Path().apply {
                    moveTo(w * 0.50f, h * 0.26f)
                    quadraticTo(w * 0.66f, h * 0.24f, w * 0.70f, h * 0.12f)
                    quadraticTo(w * 0.56f, h * 0.14f, w * 0.50f, h * 0.26f)
                }
                drawPath(leftLeaf, color = tint, style = Stroke(width = sw * 0.72f))
                drawPath(rightLeaf, color = tint, style = Stroke(width = sw * 0.72f))
            }

            BottomTab.TOWN -> {
                // Địa Đồ — La bàn bát quái cổ phong (octagonal compass & diamond needle)
                val cx = w * 0.50f
                val cy = h * 0.50f
                val outerR = this.size.minDimension * 0.43f
                val innerR = outerR * 0.68f

                // Outer sharp octagon frame
                val oct = Path()
                for (i in 0 until 8) {
                    val a = (i * 45.0 - 22.5) * PI / 180.0
                    val x = cx + (cos(a) * outerR).toFloat()
                    val y = cy + (sin(a) * outerR).toFloat()
                    if (i == 0) oct.moveTo(x, y) else oct.lineTo(x, y)
                }
                oct.close()
                if (selected) drawPath(oct, color = tint.copy(alpha = 0.16f))
                drawPath(oct, color = tint, style = Stroke(width = sw, join = StrokeJoin.Miter))

                // 4 cardinal compass ticks (Bắc - Đông - Nam - Tây)
                for (i in 0 until 4) {
                    val a = (i * 90.0) * PI / 180.0
                    val sx = cx + (cos(a) * innerR).toFloat()
                    val sy = cy + (sin(a) * innerR).toFloat()
                    val ex = cx + (cos(a) * outerR).toFloat()
                    val ey = cy + (sin(a) * outerR).toFloat()
                    drawLine(tint, Offset(sx, sy), Offset(ex, ey), sw * 0.85f, StrokeCap.Butt)
                }

                // Tilted sharp diamond compass needle (NE-SW axis)
                val needleLen = outerR * 0.68f
                val needleHalfW = outerR * 0.22f
                val angle = -45.0 * PI / 180.0
                val perp = angle + PI / 2.0
                val tipX = cx + (cos(angle) * needleLen).toFloat()
                val tipY = cy + (sin(angle) * needleLen).toFloat()
                val tailX = cx - (cos(angle) * needleLen).toFloat()
                val tailY = cy - (sin(angle) * needleLen).toFloat()
                val side1X = cx + (cos(perp) * needleHalfW).toFloat()
                val side1Y = cy + (sin(perp) * needleHalfW).toFloat()
                val side2X = cx - (cos(perp) * needleHalfW).toFloat()
                val side2Y = cy - (sin(perp) * needleHalfW).toFloat()

                // Filled north-east half needle
                val northHalf = Path().apply {
                    moveTo(tipX, tipY)
                    lineTo(side1X, side1Y)
                    lineTo(side2X, side2Y)
                    close()
                }
                drawPath(northHalf, color = tint)

                // Outlined south-west half needle
                val southHalf = Path().apply {
                    moveTo(tailX, tailY)
                    lineTo(side1X, side1Y)
                    lineTo(side2X, side2Y)
                    close()
                }
                drawPath(southHalf, color = tint, style = Stroke(width = sw * 0.72f, join = StrokeJoin.Miter))

                // Square axle pivot in center
                val pivot = w * 0.08f
                drawRect(
                    color = tint,
                    topLeft = Offset(cx - pivot / 2f, cy - pivot / 2f),
                    size = Size(pivot, pivot)
                )
            }
        }
    }
}

/**
 * Ancient dynamic cultivation action icon for the left primary button.
 */
@Composable
fun ActionQiIcon(
    majorRealm: MajorRealm,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val sw = this.size.minDimension * 0.095f

        when (majorRealm) {
            MajorRealm.PHAM_TRAN -> {
                // Rèn Thể — Angular flame / forged body anvil diamond seal
                val body = Path().apply {
                    moveTo(cx, h * 0.10f)
                    lineTo(w * 0.84f, h * 0.38f)
                    lineTo(w * 0.68f, h * 0.88f)
                    lineTo(w * 0.32f, h * 0.88f)
                    lineTo(w * 0.16f, h * 0.38f)
                    close()
                }
                drawPath(body, color = tint, style = Stroke(width = sw, join = StrokeJoin.Miter))
                drawLine(tint, Offset(cx, h * 0.26f), Offset(cx, h * 0.72f), sw * 0.9f)
                drawLine(tint, Offset(w * 0.34f, h * 0.46f), Offset(w * 0.66f, h * 0.46f), sw * 0.9f)
            }

            MajorRealm.MINH_KINH, MajorRealm.AM_KINH -> {
                // Vận Công — Classical inner dantian Taiji ring
                val r = this.size.minDimension * 0.39f
                drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(width = sw))
                val s = Path().apply {
                    moveTo(cx, cy - r)
                    cubicTo(cx + r * 0.7f, cy - r * 0.45f, cx - r * 0.7f, cy + r * 0.45f, cx, cy + r)
                }
                drawPath(s, color = tint, style = Stroke(width = sw * 0.85f))
                drawCircle(tint, radius = r * 0.17f, center = Offset(cx, cy - r * 0.45f))
            }

            MajorRealm.TONG_SU, MajorRealm.DAI_TONG_SU -> {
                // Vận Kình — Twin concentric diamond force seal
                val outer = Path().apply {
                    moveTo(cx, h * 0.08f)
                    lineTo(w * 0.92f, cy)
                    lineTo(cx, h * 0.92f)
                    lineTo(w * 0.08f, cy)
                    close()
                }
                val inner = Path().apply {
                    moveTo(cx, h * 0.28f)
                    lineTo(w * 0.72f, cy)
                    lineTo(cx, h * 0.72f)
                    lineTo(w * 0.28f, cy)
                    close()
                }
                drawPath(outer, color = tint, style = Stroke(width = sw))
                drawPath(inner, color = tint, style = Stroke(width = sw * 0.8f))
            }

            MajorRealm.HAU_THIEN, MajorRealm.TIEN_THIEN -> {
                // Chu Thiên — Celestial orbit star-ring with 4 cardinal points
                val r = this.size.minDimension * 0.34f
                drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(width = sw * 0.9f))
                drawLine(tint, Offset(cx, h * 0.06f), Offset(cx, h * 0.26f), sw)
                drawLine(tint, Offset(cx, h * 0.74f), Offset(cx, h * 0.94f), sw)
                drawLine(tint, Offset(w * 0.06f, cy), Offset(w * 0.26f, cy), sw)
                drawLine(tint, Offset(w * 0.74f, cy), Offset(w * 0.94f, cy), sw)
                drawCircle(tint, radius = r * 0.28f, center = Offset(cx, cy))
            }
        }
    }
}

/**
 * Ancient closed-door seclusion icon (Bế Quan — classical incense censer / lotus meditation seal).
 */
@Composable
fun SeclusionSealIcon(
    tint: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val sw = this.size.minDimension * 0.092f

        if (isActive) {
            // Double square vertical pause pillars inside an ancient diamond frame
            drawRect(
                color = tint,
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.72f, h * 0.72f),
                style = Stroke(width = sw * 0.85f)
            )
            drawLine(tint, Offset(w * 0.40f, h * 0.32f), Offset(w * 0.40f, h * 0.68f), sw * 1.15f, StrokeCap.Square)
            drawLine(tint, Offset(w * 0.60f, h * 0.32f), Offset(w * 0.60f, h * 0.68f), sw * 1.15f, StrokeCap.Square)
        } else {
            // Classical cave-gate & rising incense wisp (Bế Quan Tu Luyện)
            drawLine(tint, Offset(w * 0.12f, h * 0.84f), Offset(w * 0.88f, h * 0.84f), sw)
            val gate = Path().apply {
                moveTo(w * 0.22f, h * 0.84f)
                lineTo(w * 0.22f, h * 0.44f)
                lineTo(cx, h * 0.22f)
                lineTo(w * 0.78f, h * 0.44f)
                lineTo(w * 0.78f, h * 0.84f)
            }
            drawPath(gate, color = tint, style = Stroke(width = sw, join = StrokeJoin.Miter))
            // Center vertical closed-door seam & knocker dot
            drawLine(tint.copy(alpha = 0.75f), Offset(cx, h * 0.44f), Offset(cx, h * 0.84f), sw * 0.7f)
            drawRect(tint, topLeft = Offset(cx - w * 0.08f, h * 0.10f), size = Size(w * 0.16f, h * 0.07f))
            drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.38f, h * 0.64f))
            drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.62f, h * 0.64f))
        }
    }
}

/**
 * Ancient sword-apex seal icon used on locked/dimmed Breakthrough button.
 */
@Composable
fun BreakthroughSealIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 17.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val sw = this.size.minDimension * 0.09f
        // Upward ascending double chevron / sword tip breaking sky
        val blade = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.66f, h * 0.62f)
            lineTo(cx, h * 0.56f)
            lineTo(w * 0.34f, h * 0.62f)
            close()
        }
        drawPath(blade, color = tint, style = Stroke(width = sw, join = StrokeJoin.Miter))
        drawLine(tint, Offset(w * 0.24f, h * 0.70f), Offset(w * 0.76f, h * 0.70f), sw)
        drawLine(tint, Offset(cx, h * 0.70f), Offset(cx, h * 0.92f), sw * 1.1f)
    }
}

/**
 * Subtle translucent bamboo leaves (`lá trúc`) and ink-wash cloud swirls (`mây thủy mặc`)
 * rendered gently onto the rice-paper background corners.
 */
fun Modifier.wuxiaInkWashBackdrop(isDark: Boolean): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    val leafInk = if (isDark) Color(0xFF7FD1DC).copy(alpha = 0.045f) else Color(0xFF1E4D45).copy(alpha = 0.065f)
    val cloudInk = if (isDark) Color(0xFF9FB8C4).copy(alpha = 0.035f) else Color(0xFF8C7B5C).copy(alpha = 0.055f)

    // Top-right delicate bamboo branch & leaves
    drawLine(
        color = leafInk,
        start = Offset(w * 1.02f, h * 0.04f),
        end = Offset(w * 0.76f, h * 0.22f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round
    )
    fun drawBambooLeaf(ox: Float, oy: Float, tx: Float, ty: Float, bulge: Float) {
        val mx = (ox + tx) * 0.5f
        val my = (oy + ty) * 0.5f
        val p = Path().apply {
            moveTo(ox, oy)
            quadraticTo(mx - bulge, my - bulge * 0.55f, tx, ty)
            quadraticTo(mx + bulge * 0.6f, my + bulge, ox, oy)
            close()
        }
        drawPath(p, color = leafInk)
    }
    drawBambooLeaf(w * 0.92f, h * 0.11f, w * 0.78f, h * 0.14f, 6.dp.toPx())
    drawBambooLeaf(w * 0.89f, h * 0.13f, w * 0.81f, h * 0.21f, 6.5.dp.toPx())
    drawBambooLeaf(w * 0.83f, h * 0.17f, w * 0.72f, h * 0.19f, 5.5.dp.toPx())
    drawBambooLeaf(w * 0.96f, h * 0.08f, w * 0.87f, h * 0.05f, 5.dp.toPx())

    // Subtle mist & cloud swirl on middle-right and bottom-left
    val swirlStroke = 1.2.dp.toPx()
    val cloud1 = Path().apply {
        moveTo(w * 0.62f, h * 0.34f)
        cubicTo(w * 0.72f, h * 0.30f, w * 0.84f, h * 0.36f, w * 0.96f, h * 0.32f)
        moveTo(w * 0.74f, h * 0.36f)
        cubicTo(w * 0.82f, h * 0.34f, w * 0.90f, h * 0.38f, w * 0.99f, h * 0.36f)
    }
    drawPath(cloud1, color = cloudInk, style = Stroke(width = swirlStroke, cap = StrokeCap.Round))

    val cloud2 = Path().apply {
        moveTo(0f, h * 0.82f)
        cubicTo(w * 0.10f, h * 0.79f, w * 0.16f, h * 0.85f, w * 0.26f, h * 0.83f)
    }
    drawPath(cloud2, color = cloudInk, style = Stroke(width = swirlStroke, cap = StrokeCap.Round))
    drawBambooLeaf(0f, h * 0.78f, w * 0.07f, h * 0.84f, 4.dp.toPx())
}

/**
 * Vertical Pine-Jade & Antique-Gold horizontal scroll roller rod (`trục cuộn cổ thư`).
 */
@Composable
fun ScrollRollerRod(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val jadeDark = if (isDark) Color(0xFF0E2930) else Color(0xFF163A34)
    val jadeMid = if (isDark) Color(0xFF2B6E7D) else Color(0xFF3A7368)
    val jadeLight = if (isDark) Color(0xFF5CAAB8) else Color(0xFF6BA094)
    val goldDark = Color(0xFF8C6B2D)
    val goldLight = Color(0xFFE7CE8A)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val capH = (h * 0.09f).coerceIn(5.dp.toPx(), 10.dp.toPx())
        val knobH = (h * 0.045f).coerceIn(2.5.dp.toPx(), 5.dp.toPx())
        val bodyTop = knobH + capH
        val bodyBottom = h - knobH - capH

        // Top & bottom subtle brass spindle tips
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(goldDark, goldLight, goldDark)),
            topLeft = Offset(w * 0.24f, 0f),
            size = Size(w * 0.52f, knobH + 1f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(goldDark, goldLight, goldDark)),
            topLeft = Offset(w * 0.24f, h - knobH - 1f),
            size = Size(w * 0.52f, knobH + 1f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )

        // Brass ferrule rings
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(goldDark, goldLight, goldDark)),
            topLeft = Offset(w * 0.04f, knobH),
            size = Size(w * 0.92f, capH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(goldDark, goldLight, goldDark)),
            topLeft = Offset(w * 0.04f, bodyBottom),
            size = Size(w * 0.92f, capH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )

        // Pine-Jade wooden scroll cylinder
        drawRect(
            brush = Brush.horizontalGradient(listOf(jadeDark, jadeMid, jadeLight, jadeDark)),
            topLeft = Offset(w * 0.08f, bodyTop),
            size = Size(w * 0.84f, (bodyBottom - bodyTop).coerceAtLeast(1f))
        )
        drawLine(
            color = goldDark.copy(alpha = 0.7f),
            start = Offset(w * 0.06f, bodyTop),
            end = Offset(w * 0.94f, bodyTop),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = goldDark.copy(alpha = 0.7f),
            start = Offset(w * 0.06f, bodyBottom),
            end = Offset(w * 0.94f, bodyBottom),
            strokeWidth = 1.dp.toPx()
        )
    }
}

/**
 * Circular jade-and-gold medallion emblem with ancient scripture & `+` icon for empty Pedestal slot.
 */
@Composable
fun MedallionBookAddIcon(
    jadeColor: Color,
    goldColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val outerR = this.size.minDimension * 0.46f
        val innerR = outerR * 0.82f
        val sw = this.size.minDimension * 0.055f

        // Outer scalloped gold wreath ring
        drawCircle(
            color = goldColor.copy(alpha = 0.30f),
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = sw * 1.1f)
        )
        for (i in 0 until 8) {
            val a = (i * 45.0) * PI / 180.0
            val px = cx + (cos(a) * outerR).toFloat()
            val py = cy + (sin(a) * outerR).toFloat()
            drawCircle(color = goldColor.copy(alpha = 0.68f), radius = sw * 0.55f, center = Offset(px, py))
        }

        // Inner pine-jade medallion fill
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(jadeColor.copy(alpha = 0.88f), jadeColor),
                center = Offset(cx - innerR * 0.25f, cy - innerR * 0.25f),
                radius = innerR * 1.4f
            ),
            radius = innerR,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = goldColor.copy(alpha = 0.85f),
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = sw * 0.75f)
        )

        // Centered scripture book + plus
        val bookColor = Color(0xFFFAF6EC)
        val bw = innerR * 0.82f
        val bh = innerR * 1.04f
        val left = cx - bw * 0.5f
        val top = cy - bh * 0.5f
        drawRoundRect(
            color = bookColor.copy(alpha = 0.92f),
            topLeft = Offset(left, top),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = sw * 0.85f)
        )
        drawLine(
            color = bookColor.copy(alpha = 0.75f),
            start = Offset(left + bw * 0.22f, top),
            end = Offset(left + bw * 0.22f, top + bh),
            strokeWidth = sw * 0.65f
        )
        val plusHalf = bw * 0.22f
        val pxCenter = cx + bw * 0.08f
        drawLine(bookColor, Offset(pxCenter - plusHalf, cy), Offset(pxCenter + plusHalf, cy), sw * 0.95f, StrokeCap.Round)
        drawLine(bookColor, Offset(pxCenter, cy - plusHalf), Offset(pxCenter, cy + plusHalf), sw * 0.95f, StrokeCap.Round)
    }
}

/**
 * Classical bone-carving relic icon for `Khắc Cốt`.
 */
@Composable
fun AncientBoneRelicIcon(
    tint: Color,
    fillTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        // Tilted classical bone silhouette
        val path = Path().apply {
            moveTo(w * 0.26f, h * 0.66f)
            lineTo(w * 0.66f, h * 0.26f)
            quadraticTo(w * 0.64f, h * 0.14f, w * 0.74f, h * 0.14f)
            quadraticTo(w * 0.82f, h * 0.14f, w * 0.82f, h * 0.24f)
            quadraticTo(w * 0.88f, h * 0.26f, w * 0.88f, h * 0.34f)
            quadraticTo(w * 0.88f, h * 0.44f, w * 0.76f, h * 0.40f)
            lineTo(w * 0.38f, h * 0.78f)
            quadraticTo(w * 0.40f, h * 0.90f, w * 0.30f, h * 0.90f)
            quadraticTo(w * 0.20f, h * 0.90f, w * 0.20f, h * 0.80f)
            quadraticTo(w * 0.12f, h * 0.78f, w * 0.12f, h * 0.70f)
            quadraticTo(w * 0.12f, h * 0.60f, w * 0.26f, h * 0.66f)
            close()
        }
        drawPath(path, color = fillTint)
        drawPath(path, color = tint, style = Stroke(width = sw, join = StrokeJoin.Round))
    }
}

/**
 * Classical open scripture book icon for `Kho Bí Tịch`.
 */
@Composable
fun OpenScriptureBookIcon(
    tint: Color,
    pageTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.08f
        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            quadraticTo(w * 0.30f, h * 0.18f, w * 0.12f, h * 0.26f)
            lineTo(w * 0.12f, h * 0.78f)
            quadraticTo(w * 0.30f, h * 0.70f, w * 0.50f, h * 0.80f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            quadraticTo(w * 0.70f, h * 0.18f, w * 0.88f, h * 0.26f)
            lineTo(w * 0.88f, h * 0.78f)
            quadraticTo(w * 0.70f, h * 0.70f, w * 0.50f, h * 0.80f)
            close()
        }
        drawPath(leftPage, color = pageTint)
        drawPath(rightPage, color = pageTint)
        drawPath(leftPage, color = tint, style = Stroke(width = sw, join = StrokeJoin.Round))
        drawPath(rightPage, color = tint, style = Stroke(width = sw, join = StrokeJoin.Round))
        // Subtle scripture lines
        drawLine(tint.copy(alpha = 0.55f), Offset(w * 0.20f, h * 0.40f), Offset(w * 0.42f, h * 0.42f), sw * 0.65f, StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.55f), Offset(w * 0.20f, h * 0.54f), Offset(w * 0.42f, h * 0.56f), sw * 0.65f, StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.55f), Offset(w * 0.58f, h * 0.42f), Offset(w * 0.80f, h * 0.40f), sw * 0.65f, StrokeCap.Round)
        drawLine(tint.copy(alpha = 0.55f), Offset(w * 0.58f, h * 0.56f), Offset(w * 0.80f, h * 0.54f), sw * 0.65f, StrokeCap.Round)
    }
}

/**
 * Ink-wash wuxia swordsman silhouette standing upon a perspective Bagua / Taiji formation circle
 * (nhân vật kiếm khách thủy mặc đứng trên trận đồ Bát Quái Thái Cực).
 */
@Composable
fun InkWashCultivatorSilhouette(
    inkPrimary: Color,
    inkSecondary: Color,
    formationTint: Color,
    auraColor: Color,
    hasActiveAura: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.50f

        // 1. Subtle radial ink-wash qi halo behind figure
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    auraColor.copy(alpha = if (hasActiveAura) 0.16f else 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.45f),
                radius = minOf(w, h) * 0.55f
            ),
            radius = minOf(w, h) * 0.55f,
            center = Offset(cx, h * 0.45f)
        )

        // 2. Perspective Bagua & Taiji floor circle beneath boots
        val floorCenterY = h * 0.835f
        val rx = w * 0.41f
        val ry = h * 0.125f
        val ovalLeft = cx - rx
        val ovalTop = floorCenterY - ry
        drawOval(
            color = formationTint.copy(alpha = 0.28f),
            topLeft = Offset(ovalLeft, ovalTop),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = 1.dp.toPx())
        )
        drawOval(
            color = formationTint.copy(alpha = 0.22f),
            topLeft = Offset(cx - rx * 0.66f, floorCenterY - ry * 0.66f),
            size = Size(rx * 1.32f, ry * 1.32f),
            style = Stroke(width = 0.8.dp.toPx())
        )
        // 8 trigram dash marks along the Bagua ring
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            val rMidX = rx * 0.83f
            val rMidY = ry * 0.83f
            val tx = cx + (cos(a) * rMidX).toFloat()
            val ty = floorCenterY + (sin(a) * rMidY).toFloat()
            val tangentX = (-sin(a) * rx * 0.10f).toFloat()
            val tangentY = (cos(a) * ry * 0.10f).toFloat()
            drawLine(
                color = formationTint.copy(alpha = 0.34f),
                start = Offset(tx - tangentX, ty - tangentY),
                end = Offset(tx + tangentX, ty + tangentY),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Butt
            )
        }
        // Faint Taiji S-curve in center ellipse
        val taijiCurve = Path().apply {
            moveTo(cx, floorCenterY - ry * 0.66f)
            cubicTo(
                cx + rx * 0.30f, floorCenterY - ry * 0.22f,
                cx - rx * 0.30f, floorCenterY + ry * 0.22f,
                cx, floorCenterY + ry * 0.66f
            )
        }
        drawPath(taijiCurve, color = formationTint.copy(alpha = 0.26f), style = Stroke(width = 0.85.dp.toPx()))

        // 3. Flowing ink-wash topknot hair & hair ribbons streaming left-windward
        val hairPath = Path().apply {
            moveTo(cx - w * 0.03f, h * 0.135f)
            quadraticTo(cx - w * 0.16f, h * 0.13f, cx - w * 0.24f, h * 0.21f)
            quadraticTo(cx - w * 0.16f, h * 0.19f, cx - w * 0.09f, h * 0.19f)
            quadraticTo(cx - w * 0.18f, h * 0.24f, cx - w * 0.26f, h * 0.30f)
            quadraticTo(cx - w * 0.15f, h * 0.27f, cx - w * 0.04f, h * 0.22f)
            close()
        }
        drawPath(hairPath, color = inkPrimary.copy(alpha = 0.88f))
        // Topknot bun
        drawOval(
            color = inkPrimary,
            topLeft = Offset(cx - w * 0.035f, h * 0.095f),
            size = Size(w * 0.07f, h * 0.055f)
        )

        // Head silhouette
        val headR = minOf(w * 0.068f, h * 0.052f)
        drawCircle(
            color = inkPrimary,
            radius = headR,
            center = Offset(cx + w * 0.005f, h * 0.175f)
        )

        // 4. Left billowing sleeve (gracefully extended to left/viewer-left)
        val leftSleeve = Path().apply {
            moveTo(cx - w * 0.05f, h * 0.25f)
            lineTo(cx - w * 0.25f, h * 0.38f)
            quadraticTo(cx - w * 0.29f, h * 0.45f, cx - w * 0.21f, h * 0.49f)
            lineTo(cx - w * 0.06f, h * 0.38f)
            close()
        }
        drawPath(
            leftSleeve,
            brush = Brush.linearGradient(
                listOf(inkSecondary.copy(alpha = 0.65f), inkPrimary.copy(alpha = 0.82f)),
                start = Offset(cx - w * 0.25f, h * 0.36f),
                end = Offset(cx, h * 0.42f)
            )
        )
        drawPath(leftSleeve, color = inkPrimary.copy(alpha = 0.72f), style = Stroke(width = 0.9.dp.toPx()))

        // 5. Right arm holding jian sword (viewer-right) + forearm bracer
        val rightArm = Path().apply {
            moveTo(cx + w * 0.06f, h * 0.25f)
            lineTo(cx + w * 0.24f, h * 0.36f)
            lineTo(cx + w * 0.17f, h * 0.46f)
            lineTo(cx + w * 0.06f, h * 0.37f)
            close()
        }
        drawPath(rightArm, color = inkSecondary.copy(alpha = 0.78f))
        // Right forearm cuff reaching toward sword hilt (viewer-left lower)
        val swordHand = Path().apply {
            moveTo(cx - w * 0.14f, h * 0.50f)
            lineTo(cx - w * 0.23f, h * 0.53f)
            lineTo(cx - w * 0.20f, h * 0.57f)
            lineTo(cx - w * 0.11f, h * 0.53f)
            close()
        }
        // Wait: draw sword held cleanly in viewer-left extended hand OR viewer-right hand!
        // In the mockup, the sword extends diagonally down-left from the character's viewer-left hand!
        // Let's draw a sharp ink-wash jian sword extending diagonally from (cx - w*0.21f, h*0.47f) down-left!
        val hiltX = cx - w * 0.20f
        val hiltY = h * 0.465f
        val tipX = cx - w * 0.36f
        val tipY = h * 0.755f
        val pommelX = cx - w * 0.155f
        val pommelY = h * 0.39f
        // Sword blade
        val bladePath = Path().apply {
            moveTo(hiltX - w * 0.015f, hiltY)
            lineTo(tipX, tipY)
            lineTo(hiltX + w * 0.018f, hiltY + h * 0.012f)
            close()
        }
        drawPath(
            bladePath,
            brush = Brush.linearGradient(
                listOf(inkPrimary.copy(alpha = 0.90f), inkSecondary.copy(alpha = 0.65f)),
                start = Offset(hiltX, hiltY),
                end = Offset(tipX, tipY)
            )
        )
        // Crossguard & hilt
        drawLine(
            color = inkPrimary,
            start = Offset(hiltX - w * 0.036f, hiltY - h * 0.012f),
            end = Offset(hiltX + w * 0.036f, hiltY + h * 0.014f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = inkPrimary,
            start = Offset(hiltX, hiltY),
            end = Offset(pommelX, pommelY),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 6. Central Martial Robe Torso & Cross-Collar + Flowing Skirt Hem
        val torso = Path().apply {
            moveTo(cx - w * 0.07f, h * 0.23f)
            lineTo(cx + w * 0.08f, h * 0.23f)
            lineTo(cx + w * 0.11f, h * 0.46f)
            lineTo(cx + w * 0.20f, h * 0.71f)
            quadraticTo(cx + w * 0.04f, h * 0.66f, cx - w * 0.02f, h * 0.68f)
            lineTo(cx - w * 0.15f, h * 0.72f)
            lineTo(cx - w * 0.08f, h * 0.46f)
            close()
        }
        drawPath(
            torso,
            brush = Brush.verticalGradient(
                listOf(
                    inkSecondary.copy(alpha = 0.72f),
                    inkPrimary.copy(alpha = 0.85f),
                    inkSecondary.copy(alpha = 0.58f)
                )
            )
        )
        drawPath(torso, color = inkPrimary.copy(alpha = 0.82f), style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))

        // Cross-collar ink lines + sash belt
        drawLine(inkPrimary, Offset(cx - w * 0.05f, h * 0.235f), Offset(cx + w * 0.04f, h * 0.37f), 1.2.dp.toPx())
        drawLine(inkPrimary, Offset(cx + w * 0.06f, h * 0.235f), Offset(cx - w * 0.01f, h * 0.35f), 1.2.dp.toPx())
        // Waist sash & hanging ribbon
        drawRect(
            color = inkPrimary,
            topLeft = Offset(cx - w * 0.095f, h * 0.44f),
            size = Size(w * 0.20f, h * 0.036f)
        )
        drawLine(inkPrimary.copy(alpha = 0.82f), Offset(cx - w * 0.03f, h * 0.47f), Offset(cx - w * 0.07f, h * 0.62f), 1.6.dp.toPx())

        // 7. Boots / Stance anchored firmly on Bagua circle
        val leftLeg = Path().apply {
            moveTo(cx - w * 0.09f, h * 0.66f)
            lineTo(cx - w * 0.02f, h * 0.66f)
            lineTo(cx - w * 0.08f, h * 0.82f)
            lineTo(cx - w * 0.16f, h * 0.82f)
            close()
        }
        val rightLeg = Path().apply {
            moveTo(cx + w * 0.03f, h * 0.66f)
            lineTo(cx + w * 0.11f, h * 0.66f)
            lineTo(cx + w * 0.16f, h * 0.83f)
            lineTo(cx + w * 0.07f, h * 0.83f)
            close()
        }
        drawPath(leftLeg, color = inkPrimary)
        drawPath(rightLeg, color = inkPrimary)
    }
}

/**
 * Monochrome ink-wash silhouette icon for each of the 7 Equipment Slots (empty & equipped states).
 */
@Composable
fun EquipmentSlotSilhouetteIcon(
    slot: EquipmentSlot,
    tint: Color,
    fillTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f
        val sw = this.size.minDimension * 0.075f

        when (slot) {
            EquipmentSlot.MU -> {
                // Conical Wuxia Bamboo Hat (Nón lá / Đấu lạp cổ trang)
                val brim = Path().apply {
                    moveTo(w * 0.08f, h * 0.62f)
                    lineTo(cx, h * 0.24f)
                    lineTo(w * 0.92f, h * 0.62f)
                    quadraticTo(cx, h * 0.72f, w * 0.08f, h * 0.62f)
                    close()
                }
                drawPath(brim, color = fillTint)
                drawPath(brim, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(tint.copy(alpha = 0.65f), Offset(cx, h * 0.25f), Offset(w * 0.26f, h * 0.63f), sw * 0.55f)
                drawLine(tint.copy(alpha = 0.65f), Offset(cx, h * 0.25f), Offset(w * 0.74f, h * 0.63f), sw * 0.55f)
                drawArc(
                    color = tint.copy(alpha = 0.75f),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.30f, h * 0.56f),
                    size = Size(w * 0.40f, h * 0.24f),
                    style = Stroke(sw * 0.7f, cap = StrokeCap.Round)
                )
            }
            EquipmentSlot.AO -> {
                // Traditional Cross-Collar Martial Robe (Võ phục / Đạo bào)
                val robe = Path().apply {
                    moveTo(w * 0.36f, h * 0.16f)
                    lineTo(w * 0.10f, h * 0.34f)
                    lineTo(w * 0.20f, h * 0.50f)
                    lineTo(w * 0.28f, h * 0.44f)
                    lineTo(w * 0.26f, h * 0.84f)
                    lineTo(w * 0.74f, h * 0.84f)
                    lineTo(w * 0.72f, h * 0.44f)
                    lineTo(w * 0.80f, h * 0.50f)
                    lineTo(w * 0.90f, h * 0.34f)
                    lineTo(w * 0.64f, h * 0.16f)
                    quadraticTo(cx, h * 0.28f, w * 0.36f, h * 0.16f)
                    close()
                }
                drawPath(robe, color = fillTint)
                drawPath(robe, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(tint.copy(alpha = 0.75f), Offset(w * 0.38f, h * 0.20f), Offset(w * 0.58f, h * 0.46f), sw * 0.7f)
                drawLine(tint.copy(alpha = 0.75f), Offset(w * 0.27f, h * 0.54f), Offset(w * 0.73f, h * 0.54f), sw * 0.85f)
            }
            EquipmentSlot.QUAN -> {
                // Wide Martial Trousers (Quần võ)
                val pants = Path().apply {
                    moveTo(w * 0.26f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.16f)
                    lineTo(w * 0.80f, h * 0.84f)
                    lineTo(w * 0.56f, h * 0.84f)
                    lineTo(cx, h * 0.48f)
                    lineTo(w * 0.44f, h * 0.84f)
                    lineTo(w * 0.20f, h * 0.84f)
                    close()
                }
                drawPath(pants, color = fillTint)
                drawPath(pants, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(tint.copy(alpha = 0.75f), Offset(w * 0.26f, h * 0.27f), Offset(w * 0.74f, h * 0.27f), sw * 0.8f)
            }
            EquipmentSlot.VU_KHI -> {
                // Classical Straight Jian Sword (Kiếm cổ trang)
                val blade = Path().apply {
                    moveTo(w * 0.84f, h * 0.14f)
                    lineTo(w * 0.76f, h * 0.30f)
                    lineTo(w * 0.38f, h * 0.68f)
                    lineTo(w * 0.30f, h * 0.60f)
                    lineTo(w * 0.68f, h * 0.22f)
                    close()
                }
                drawPath(blade, color = fillTint)
                drawPath(blade, color = tint, style = Stroke(sw * 0.9f, join = StrokeJoin.Miter))
                drawLine(tint, Offset(w * 0.22f, h * 0.54f), Offset(w * 0.44f, h * 0.76f), sw * 1.25f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.66f), Offset(w * 0.16f, h * 0.82f), sw * 1.1f, StrokeCap.Round)
            }
            EquipmentSlot.GANG_TAY -> {
                // Armored Gauntlet / Bracer (Hộ uyển / Găng tay)
                val glove = Path().apply {
                    moveTo(w * 0.26f, h * 0.34f)
                    lineTo(w * 0.38f, h * 0.16f)
                    lineTo(w * 0.62f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.34f)
                    lineTo(w * 0.70f, h * 0.82f)
                    lineTo(w * 0.30f, h * 0.82f)
                    close()
                }
                drawPath(glove, color = fillTint)
                drawPath(glove, color = tint, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.30f, h * 0.66f), Offset(w * 0.70f, h * 0.66f), sw * 0.8f)
                drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.43f, h * 0.18f), Offset(w * 0.43f, h * 0.42f), sw * 0.7f)
                drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.57f, h * 0.18f), Offset(w * 0.57f, h * 0.42f), sw * 0.7f)
            }
            EquipmentSlot.GIAY -> {
                // Twin Traditional Martial Boots (Hài / Ủng võ giả)
                val leftBoot = Path().apply {
                    moveTo(w * 0.16f, h * 0.22f)
                    lineTo(w * 0.40f, h * 0.22f)
                    lineTo(w * 0.40f, h * 0.62f)
                    quadraticTo(w * 0.50f, h * 0.66f, w * 0.50f, h * 0.80f)
                    lineTo(w * 0.14f, h * 0.80f)
                    close()
                }
                val rightBoot = Path().apply {
                    moveTo(w * 0.52f, h * 0.22f)
                    lineTo(w * 0.76f, h * 0.22f)
                    lineTo(w * 0.76f, h * 0.62f)
                    quadraticTo(w * 0.88f, h * 0.66f, w * 0.88f, h * 0.80f)
                    lineTo(w * 0.50f, h * 0.80f)
                    close()
                }
                drawPath(leftBoot, color = fillTint)
                drawPath(rightBoot, color = fillTint)
                drawPath(leftBoot, color = tint, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
                drawPath(rightBoot, color = tint, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
            }
            EquipmentSlot.PHU_KIEN -> {
                // Jade Pendant & Tassel (Ngọc bội hộ thân)
                val r = this.size.minDimension * 0.28f
                val discCenter = Offset(cx, h * 0.48f)
                drawCircle(color = fillTint, radius = r, center = discCenter)
                drawCircle(color = tint, radius = r, center = discCenter, style = Stroke(sw))
                drawCircle(color = tint, radius = r * 0.34f, center = discCenter, style = Stroke(sw * 0.8f))
                drawLine(tint, Offset(cx, h * 0.10f), Offset(cx, h * 0.20f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.76f), Offset(cx - w * 0.08f, h * 0.90f), sw * 0.8f, StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.76f), Offset(cx + w * 0.08f, h * 0.90f), sw * 0.8f, StrokeCap.Round)
            }
        }
    }
}

