package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
    val subLabel = when (subRealm) {
        SubRealm.HA -> "Hạ"
        SubRealm.TRUNG -> "Trung"
        SubRealm.HAU -> "Hậu"
        SubRealm.DINH_PHONG -> "Đỉnh Phong"
        SubRealm.THAP_TUYET -> "Thập Tuyệt"
    }
    return "${majorRealm.displayName} - $subLabel"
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
 * Classical double-line rectangular border with crisp L-shaped ancient seal corner brackets
 * (khung viền đôi + góc hồi văn cổ điển, 0dp sắc nét).
 */
fun Modifier.ancientDoubleFrame(
    outerColor: Color,
    innerColor: Color = outerColor.copy(alpha = 0.35f),
    cornerAccentColor: Color = outerColor,
    outerWidth: Dp = 1.dp,
    inset: Dp = 3.dp,
    cornerLength: Dp = 7.dp,
    drawInnerLine: Boolean = true,
    drawCorners: Boolean = true
): Modifier = this.drawWithContent {
    drawContent()
    val ow = outerWidth.toPx()
    val half = ow / 2f

    // Sharp outer hairline rectangle
    drawRect(
        color = outerColor,
        topLeft = Offset(half, half),
        size = Size(size.width - ow, size.height - ow),
        style = Stroke(width = ow)
    )

    // Delicate inset inner rectangle (double-frame scroll style)
    if (drawInnerLine && size.width > inset.toPx() * 4f && size.height > inset.toPx() * 4f) {
        val ins = inset.toPx()
        drawRect(
            color = innerColor,
            topLeft = Offset(ins, ins),
            size = Size(size.width - ins * 2f, size.height - ins * 2f),
            style = Stroke(width = (ow * 0.6f).coerceAtLeast(0.75f))
        )
    }

    // Crisp classical L-shaped corner seal brackets
    if (drawCorners && cornerLength.value > 0f) {
        val cl = cornerLength.toPx().coerceAtMost(size.minDimension * 0.28f)
        val cw = (ow * 1.65f).coerceAtLeast(1.8f)
        val off = cw * 0.45f

        // Top-left
        drawLine(cornerAccentColor, Offset(off, off), Offset(cl, off), cw, StrokeCap.Square)
        drawLine(cornerAccentColor, Offset(off, off), Offset(off, cl), cw, StrokeCap.Square)
        // Top-right
        drawLine(cornerAccentColor, Offset(size.width - cl, off), Offset(size.width - off, off), cw, StrokeCap.Square)
        drawLine(cornerAccentColor, Offset(size.width - off, off), Offset(size.width - off, cl), cw, StrokeCap.Square)
        // Bottom-left
        drawLine(cornerAccentColor, Offset(off, size.height - off), Offset(cl, size.height - off), cw, StrokeCap.Square)
        drawLine(cornerAccentColor, Offset(off, size.height - cl), Offset(off, size.height - off), cw, StrokeCap.Square)
        // Bottom-right
        drawLine(cornerAccentColor, Offset(size.width - cl, size.height - off), Offset(size.width - off, size.height - off), cw, StrokeCap.Square)
        drawLine(cornerAccentColor, Offset(size.width - off, size.height - cl), Offset(size.width - off, size.height - off), cw, StrokeCap.Square)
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
