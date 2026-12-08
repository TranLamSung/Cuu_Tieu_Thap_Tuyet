package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ComputedStats
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.TownBuilding
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

private data class MapPalette(
    val paperTop: Color,
    val paperMid: Color,
    val paperBottom: Color,
    val frameOuter: Color,
    val frameInner: Color,
    val frameCorner: Color,
    val inkDark: Color,
    val inkMid: Color,
    val inkSoft: Color,
    val mountainFar: Color,
    val mountainNear: Color,
    val riverFill: Color,
    val riverEdge: Color,
    val roadDash: Color,
    val wallFill: Color,
    val wallStroke: Color,
    val sealRed: Color,
    val plaqueBg: Color,
    val plaqueBorder: Color,
    val plaqueText: Color,
    val alertGold: Color,
    val alertRed: Color,
    val treeInk: Color,
    val compassInk: Color
)

@Composable
private fun rememberMapPalette(isDark: Boolean): MapPalette {
    val jade = JadeTheme.colors
    return if (isDark) {
        MapPalette(
            paperTop = Color(0xFF0E2029),
            paperMid = Color(0xFF122732),
            paperBottom = Color(0xFF0C1B23),
            frameOuter = jade.borderBright.copy(alpha = 0.72f),
            frameInner = jade.borderBright.copy(alpha = 0.28f),
            frameCorner = jade.glowEnd,
            inkDark = Color(0xFFE0F2FE),
            inkMid = Color(0xFF8CC4DA),
            inkSoft = Color(0xFF38BDF8).copy(alpha = 0.14f),
            mountainFar = Color(0xFF1D4354).copy(alpha = 0.62f),
            mountainNear = Color(0xFF163544).copy(alpha = 0.85f),
            riverFill = Color(0xFF0B3A4E).copy(alpha = 0.78f),
            riverEdge = Color(0xFF38BDF8).copy(alpha = 0.42f),
            roadDash = Color(0xFF7DD3FC).copy(alpha = 0.55f),
            wallFill = Color(0xFF1B3442),
            wallStroke = Color(0xFF7DD3FC).copy(alpha = 0.75f),
            sealRed = Color(0xFFDC4C58),
            plaqueBg = Color(0xFF0E212B).copy(alpha = 0.94f),
            plaqueBorder = Color(0xFF38BDF8).copy(alpha = 0.62f),
            plaqueText = Color(0xFFEBF6FA),
            alertGold = Color(0xFFFBBF24),
            alertRed = Color(0xFFEF4444),
            treeInk = Color(0xFF34D399).copy(alpha = 0.34f),
            compassInk = Color(0xFF7DD3FC).copy(alpha = 0.24f)
        )
    } else {
        MapPalette(
            paperTop = Color(0xFFF3F8FB),
            paperMid = Color(0xFFF8F6EF),
            paperBottom = Color(0xFFEAF3F7),
            frameOuter = Color(0xFF0369A1).copy(alpha = 0.76f),
            frameInner = Color(0xFF0284C7).copy(alpha = 0.28f),
            frameCorner = Color(0xFF0C4A6E),
            inkDark = Color(0xFF0F172A),
            inkMid = Color(0xFF334155),
            inkSoft = Color(0xFF0369A1).copy(alpha = 0.10f),
            mountainFar = Color(0xFF93C5DF).copy(alpha = 0.34f),
            mountainNear = Color(0xFF64748B).copy(alpha = 0.20f),
            riverFill = Color(0xFFBAE6FD).copy(alpha = 0.72f),
            riverEdge = Color(0xFF0284C7).copy(alpha = 0.44f),
            roadDash = Color(0xFF475569).copy(alpha = 0.62f),
            wallFill = Color(0xFFDBE7EF),
            wallStroke = Color(0xFF0C4A6E).copy(alpha = 0.78f),
            sealRed = Color(0xFF9E2A35),
            plaqueBg = Color(0xFFFFFFFF).copy(alpha = 0.95f),
            plaqueBorder = Color(0xFF0369A1).copy(alpha = 0.62f),
            plaqueText = Color(0xFF0F172A),
            alertGold = Color(0xFFD97706),
            alertRed = Color(0xFFDC2626),
            treeInk = Color(0xFF0F766E).copy(alpha = 0.28f),
            compassInk = Color(0xFF0C4A6E).copy(alpha = 0.19f)
        )
    }
}

private enum class MapIconType {
    MARTIAL_HALL,
    MANUAL_SHOP,
    ALCHEMY_SHOP,
    EQUIPMENT_SHOP,
    INN,
    ESTATE,
    MARKET,
    VILLAGE_JOBS,
    HOME_COURTYARD
}

private data class MapMarkerSpec(
    val id: String,
    val title: String,
    val xFraction: Float,
    val yFraction: Float,
    val iconType: MapIconType,
    val testTag: String,
    val badgeDotColor: Color? = null,
    val microTag: String? = null,
    val microTagColor: Color? = null,
    val accentColor: Color,
    val isPrimary: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Interactive single-sheet Ancient Ink-Wash Map ([Địa Đồ]) replacing the old Phường Thị list.
 * Sharp 0dp square classical framing:
 * - Upper Region: [Thanh Khê Thành] with 7 buildings arranged along ancient city avenues.
 * - Center Divider: Crenellated ink-wash city wall & [Thanh Khê Môn] gatehouse.
 * - Lower Region: [Thôn Thanh Khê] countryside along a winding river with [Tiểu Viện] & [Làm Thuê Thôn].
 */
@Composable
fun AncientWorldMapView(
    state: GameState,
    stats: ComputedStats,
    onOpenBuilding: (TownBuilding) -> Unit,
    onGoToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val palette = rememberMapPalette(isDark = jade.isDark)
    val pendingCopper = floor(state.pendingBusinessCopper).toLong()
    val totalCrops = state.crops.values.sum()
    val martialNeedsAction = !state.hasJoinedSect || state.tuitionCooldownSec <= 0.0
    val martialTag = when {
        !state.hasJoinedSect -> "Nhập môn"
        state.tuitionCooldownSec <= 0.0 -> "Lĩnh tháng!"
        else -> null
    }

    val markers = listOf(
        // === VÙNG THƯỢNG: THANH KHÊ THÀNH (7 công trình phân bố 2 bên trục phố cổ) ===
        MapMarkerSpec(
            id = "martial_hall",
            title = "Võ Quán",
            xFraction = 0.50f,
            yFraction = 0.155f,
            iconType = MapIconType.MARTIAL_HALL,
            testTag = TownBuilding.MARTIAL_HALL.testTag,
            badgeDotColor = if (martialNeedsAction) palette.alertRed else null,
            microTag = martialTag,
            microTagColor = palette.alertRed,
            accentColor = jade.coinGold,
            isPrimary = true,
            onClick = { onOpenBuilding(TownBuilding.MARTIAL_HALL) }
        ),
        MapMarkerSpec(
            id = "manual_shop",
            title = "Tàng Thư Các",
            xFraction = 0.24f,
            yFraction = 0.275f,
            iconType = MapIconType.MANUAL_SHOP,
            testTag = TownBuilding.MANUAL_SHOP.testTag,
            accentColor = jade.accentText,
            onClick = { onOpenBuilding(TownBuilding.MANUAL_SHOP) }
        ),
        MapMarkerSpec(
            id = "alchemy_shop",
            title = "Đan Dược Đường",
            xFraction = 0.76f,
            yFraction = 0.275f,
            iconType = MapIconType.ALCHEMY_SHOP,
            testTag = TownBuilding.ALCHEMY_SHOP.testTag,
            accentColor = if (jade.isDark) Color(0xFFC084FC) else Color(0xFF7E22CE),
            onClick = { onOpenBuilding(TownBuilding.ALCHEMY_SHOP) }
        ),
        MapMarkerSpec(
            id = "equipment_shop",
            title = "Thần Binh Phố",
            xFraction = 0.23f,
            yFraction = 0.405f,
            iconType = MapIconType.EQUIPMENT_SHOP,
            testTag = TownBuilding.EQUIPMENT_SHOP.testTag,
            accentColor = if (jade.isDark) Color(0xFF38BDF8) else Color(0xFF0369A1),
            onClick = { onOpenBuilding(TownBuilding.EQUIPMENT_SHOP) }
        ),
        MapMarkerSpec(
            id = "estate",
            title = "Sản Nghiệp",
            xFraction = 0.77f,
            yFraction = 0.405f,
            iconType = MapIconType.ESTATE,
            testTag = TownBuilding.ESTATE.testTag,
            badgeDotColor = if (pendingCopper > 0L) palette.alertGold else null,
            microTag = when {
                pendingCopper > 0L -> "+${GameFormulas.formatCurrencyCompact(pendingCopper)}"
                stats.passiveIncomePerSecCopper > 0L -> "+${GameFormulas.formatCurrencyCompact(stats.passiveIncomePerSecCopper)}/s"
                else -> null
            },
            microTagColor = palette.alertGold,
            accentColor = jade.coinGold,
            onClick = { onOpenBuilding(TownBuilding.ESTATE) }
        ),
        MapMarkerSpec(
            id = "inn",
            title = "Tửu Quán",
            xFraction = 0.25f,
            yFraction = 0.530f,
            iconType = MapIconType.INN,
            testTag = TownBuilding.INN.testTag,
            accentColor = jade.staminaStart,
            onClick = { onOpenBuilding(TownBuilding.INN) }
        ),
        MapMarkerSpec(
            id = "market",
            title = "Thương Thị",
            xFraction = 0.75f,
            yFraction = 0.530f,
            iconType = MapIconType.MARKET,
            testTag = TownBuilding.MARKET.testTag,
            badgeDotColor = if (totalCrops > 0) palette.alertGold else null,
            microTag = if (totalCrops > 0) "$totalCrops bán" else null,
            microTagColor = jade.statusSuccess,
            accentColor = jade.statusSuccess,
            onClick = { onOpenBuilding(TownBuilding.MARKET) }
        ),

        // === VÙNG HẠ: THÔN THANH KHÊ (2 điểm mốc ven sông / chân núi) ===
        MapMarkerSpec(
            id = "home_courtyard",
            title = "Tiểu Viện",
            xFraction = 0.27f,
            yFraction = 0.835f,
            iconType = MapIconType.HOME_COURTYARD,
            testTag = "map_marker_home",
            accentColor = jade.accentText,
            onClick = onGoToHome
        ),
        MapMarkerSpec(
            id = "village_jobs",
            title = "Làm Thuê Thôn",
            xFraction = 0.73f,
            yFraction = 0.835f,
            iconType = MapIconType.VILLAGE_JOBS,
            testTag = TownBuilding.VILLAGE_JOBS.testTag,
            badgeDotColor = if (state.activeJob != null) palette.alertGold else null,
            microTag = if (state.activeJob != null) "Đang làm!" else null,
            microTagColor = palette.alertGold,
            accentColor = if (jade.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
            onClick = { onOpenBuilding(TownBuilding.VILLAGE_JOBS) }
        )
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        // Fill available viewport height nicely while keeping at least 560.dp so markers never crowd
        val availableHeight = if (maxHeight != Dp.Infinity) (maxHeight - 16.dp) else 560.dp
        val targetHeight = availableHeight.coerceAtLeast(560.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(targetHeight)
                    .clip(RectangleShape)
                    .background(
                        Brush.verticalGradient(
                            0.0f to palette.paperTop,
                            0.55f to palette.paperMid,
                            1.0f to palette.paperBottom
                        )
                    )
                    .testTag("ancient_world_map")
            ) {
            // 1. Base Ink-Wash Landscape, Mountains, River, Dashed Roads, City Wall & Watermarks
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawPaperTextureAndGrid(palette)
                drawDistantMountains(palette)
                drawMeanderingRiver(palette)
                drawVillageFoliageAndTerraces(palette)
                drawDashedRoadNetwork(palette)
                drawCityWallAndGatehouse(palette)
                drawBaguaCompassWatermark(palette)
                drawOrnateCornerFretworkFrame(palette)
            }

            // 2. Top-left vertical cinnabar seal stamp (Ấn triện cổ)
            AncientCinnabarSeal(
                line1 = "ĐỊA",
                line2 = "ĐỒ",
                sealColor = palette.sealRed,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 15.dp, top = 15.dp)
            )

            // 3. Fractional coordinate overlay for region plaques, gatehouse sign & all 9 markers
            FractionalMapOverlay(
                modifier = Modifier.fillMaxSize(),
                items = buildList {
                    // Upper Region Plaque: Thanh Khê Thành
                    add(
                        FractionalItem(0.50f, 0.055f) {
                            RegionNamePlaque(
                                name = "Thanh Khê Thành",
                                sealChar = "THÀNH",
                                palette = palette,
                                modifier = Modifier.testTag("map_region_city")
                            )
                        }
                    )
                    // Center Gate Plaque: Thanh Khê Môn
                    add(
                        FractionalItem(0.50f, 0.656f) {
                            Box(
                                modifier = Modifier
                                    .background(palette.wallStroke)
                                    .border(0.8.dp, palette.paperTop.copy(alpha = 0.7f), RectangleShape)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "THANH KHÊ MÔN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.5.sp,
                                        letterSpacing = 1.1.sp
                                    ),
                                    color = if (jade.isDark) Color(0xFF07161E) else Color(0xFFF8FAFC),
                                    maxLines = 1
                                )
                            }
                        }
                    )
                    // Lower Region Plaque: Thôn Thanh Khê
                    add(
                        FractionalItem(0.24f, 0.728f) {
                            RegionNamePlaque(
                                name = "Thôn Thanh Khê",
                                sealChar = "THÔN",
                                palette = palette,
                                compact = true,
                                modifier = Modifier.testTag("map_region_village")
                            )
                        }
                    )
                    // All 9 Interactive Location Markers (7 City + 2 Village)
                    markers.forEach { spec ->
                        add(
                            FractionalItem(spec.xFraction, spec.yFraction) {
                                AncientMapLocationMarker(
                                    spec = spec,
                                    palette = palette
                                )
                            }
                        )
                    }
                }
            )
            }
        }
    }
}

private data class FractionalItem(
    val xFraction: Float,
    val yFraction: Float,
    val content: @Composable () -> Unit
)

@Composable
private fun FractionalMapOverlay(
    items: List<FractionalItem>,
    modifier: Modifier = Modifier
) {
    Layout(
        content = {
            items.forEach { item ->
                Box { item.content() }
            }
        },
        modifier = modifier
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(loose) }
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        val pad = 10.dp.roundToPx()

        layout(w, h) {
            placeables.forEachIndexed { index, placeable ->
                val spec = items[index]
                val cx = (w * spec.xFraction).roundToInt()
                val cy = (h * spec.yFraction).roundToInt()
                val x = (cx - placeable.width / 2).coerceIn(pad, (w - placeable.width - pad).coerceAtLeast(pad))
                val y = (cy - placeable.height / 2).coerceIn(pad, (h - placeable.height - pad).coerceAtLeast(pad))
                placeable.placeRelative(IntOffset(x, y))
            }
        }
    }
}

@Composable
private fun RegionNamePlaque(
    name: String,
    sealChar: String,
    palette: MapPalette,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(palette.plaqueBg)
            .ancientDoubleFrame(
                outerColor = palette.frameOuter,
                innerColor = palette.frameInner,
                cornerAccentColor = palette.sealRed,
                outerWidth = 1.dp,
                inset = 2.5.dp,
                cornerLength = 4.5.dp
            )
            .padding(
                horizontal = if (compact) 7.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp
            )
    ) {
        Box(
            modifier = Modifier
                .background(palette.sealRed)
                .padding(horizontal = 3.5.dp, vertical = 1.dp)
        ) {
            Text(
                text = sealChar,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 6.5.sp else 7.sp,
                    letterSpacing = 0.5.sp
                ),
                color = Color(0xFFFFFBF2),
                maxLines = 1
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 10.5.sp else 12.sp,
                letterSpacing = 0.6.sp
            ),
            color = palette.plaqueText,
            maxLines = 1
        )
    }
}

@Composable
private fun AncientCinnabarSeal(
    line1: String,
    line2: String,
    sealColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .border(1.2.dp, sealColor.copy(alpha = 0.52f), RectangleShape)
            .background(sealColor.copy(alpha = 0.08f))
            .padding(horizontal = 4.dp, vertical = 3.dp)
    ) {
        Text(
            text = line1,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                letterSpacing = 0.6.sp
            ),
            color = sealColor.copy(alpha = 0.68f)
        )
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(0.6.dp)
                .background(sealColor.copy(alpha = 0.35f))
        )
        Text(
            text = line2,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                letterSpacing = 0.6.sp
            ),
            color = sealColor.copy(alpha = 0.68f)
        )
    }
}

@Composable
private fun AncientMapLocationMarker(
    spec: MapMarkerSpec,
    palette: MapPalette,
    modifier: Modifier = Modifier
) {
    val hasAlert = spec.badgeDotColor != null
    val borderColor = if (hasAlert) {
        spec.badgeDotColor!!.copy(alpha = 0.88f)
    } else if (spec.isPrimary) {
        spec.accentColor.copy(alpha = 0.85f)
    } else {
        palette.plaqueBorder
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = spec.onClick)
            .padding(horizontal = 2.dp, vertical = 1.dp)
            .semantics {
                contentDescription = buildString {
                    append(spec.title)
                    if (spec.microTag != null) {
                        append(" — ")
                        append(spec.microTag)
                    }
                }
            }
            .testTag(spec.testTag)
    ) {
        // Miniature ink-wash building vector silhouette + sharp corner notification dot
        Box(contentAlignment = Alignment.Center) {
            MiniatureBuildingArt(
                type = spec.iconType,
                inkColor = palette.inkDark,
                accentColor = spec.accentColor,
                size = if (spec.isPrimary) 34.dp else 28.dp
            )
        }

        Spacer(Modifier.height(1.dp))

        // Crisp angular rectangular wooden/paper nameplate
        Box(contentAlignment = Alignment.TopEnd) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(min = 74.dp, max = 128.dp)
                    .background(palette.plaqueBg)
                    .ancientDoubleFrame(
                        outerColor = borderColor,
                        innerColor = borderColor.copy(alpha = 0.28f),
                        cornerAccentColor = if (hasAlert) spec.badgeDotColor!! else spec.accentColor,
                        outerWidth = if (spec.isPrimary || hasAlert) 1.1.dp else 0.85.dp,
                        inset = 2.dp,
                        cornerLength = 3.5.dp,
                        drawInnerLine = spec.isPrimary || hasAlert
                    )
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (spec.isPrimary) 10.5.sp else 9.8.sp,
                        letterSpacing = 0.15.sp
                    ),
                    color = palette.plaqueText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (spec.microTag != null) {
                    Text(
                        text = spec.microTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            lineHeight = 9.5.sp
                        ),
                        color = spec.microTagColor ?: spec.accentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Crisp square red/gold notification dot pinned to the top-right corner of the nameplate
            if (spec.badgeDotColor != null) {
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(7.dp)
                        .background(spec.badgeDotColor)
                        .border(0.8.dp, palette.plaqueBg, RectangleShape)
                )
            }
        }
    }
}

/**
 * Miniature classical Chinese/Vietnamese ink-wash building vector icons drawn on Canvas.
 */
@Composable
private fun MiniatureBuildingArt(
    type: MapIconType,
    inkColor: Color,
    accentColor: Color,
    size: Dp
) {
    Canvas(modifier = Modifier.size(width = size * 1.32f, height = size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val sw = (h * 0.068f).coerceAtLeast(1.4f)
        val roofFill = accentColor.copy(alpha = 0.24f)
        val wallFill = inkColor.copy(alpha = 0.08f)

        // Subtle ink ground shadow line under each structure
        drawLine(
            color = inkColor.copy(alpha = 0.45f),
            start = Offset(w * 0.10f, h * 0.92f),
            end = Offset(w * 0.90f, h * 0.92f),
            strokeWidth = sw * 0.9f,
            cap = StrokeCap.Square
        )

        when (type) {
            MapIconType.MARTIAL_HALL -> {
                // Grand twin-eave martial hall roof + finial + tall central pillars
                val upperRoof = Path().apply {
                    moveTo(w * 0.16f, h * 0.38f)
                    quadraticTo(w * 0.36f, h * 0.28f, cx, h * 0.12f)
                    quadraticTo(w * 0.64f, h * 0.28f, w * 0.84f, h * 0.38f)
                    close()
                }
                drawPath(upperRoof, color = roofFill)
                drawPath(upperRoof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawLine(accentColor, Offset(cx, h * 0.04f), Offset(cx, h * 0.13f), sw * 1.1f)

                val lowerRoof = Path().apply {
                    moveTo(w * 0.06f, h * 0.58f)
                    lineTo(w * 0.22f, h * 0.44f)
                    lineTo(w * 0.78f, h * 0.44f)
                    lineTo(w * 0.94f, h * 0.58f)
                    close()
                }
                drawPath(lowerRoof, color = roofFill)
                drawPath(lowerRoof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))

                drawRect(wallFill, Offset(w * 0.20f, h * 0.58f), Size(w * 0.60f, h * 0.34f))
                drawRect(inkColor, Offset(w * 0.20f, h * 0.58f), Size(w * 0.60f, h * 0.34f), style = Stroke(sw * 0.9f))
                drawRect(accentColor.copy(alpha = 0.72f), Offset(w * 0.41f, h * 0.68f), Size(w * 0.18f, h * 0.24f))
            }

            MapIconType.MANUAL_SHOP -> {
                // Tall 2-tier scripture pavilion (Tàng Thư Các)
                val tier1 = Path().apply {
                    moveTo(w * 0.22f, h * 0.34f)
                    lineTo(cx, h * 0.10f)
                    lineTo(w * 0.78f, h * 0.34f)
                    close()
                }
                drawPath(tier1, color = roofFill)
                drawPath(tier1, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawRect(wallFill, Offset(w * 0.30f, h * 0.34f), Size(w * 0.40f, h * 0.20f))
                drawRect(inkColor, Offset(w * 0.30f, h * 0.34f), Size(w * 0.40f, h * 0.20f), style = Stroke(sw * 0.8f))

                val tier2 = Path().apply {
                    moveTo(w * 0.12f, h * 0.60f)
                    lineTo(w * 0.26f, h * 0.50f)
                    lineTo(w * 0.74f, h * 0.50f)
                    lineTo(w * 0.88f, h * 0.60f)
                    close()
                }
                drawPath(tier2, color = roofFill)
                drawPath(tier2, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawRect(wallFill, Offset(w * 0.22f, h * 0.60f), Size(w * 0.56f, h * 0.32f))
                drawRect(inkColor, Offset(w * 0.22f, h * 0.60f), Size(w * 0.56f, h * 0.32f), style = Stroke(sw * 0.9f))
                drawLine(accentColor, Offset(cx, h * 0.66f), Offset(cx, h * 0.86f), sw * 1.0f)
            }

            MapIconType.ALCHEMY_SHOP -> {
                // Alchemy hall roof + square elixir plaque / mini cauldron crest
                val roof = Path().apply {
                    moveTo(w * 0.12f, h * 0.48f)
                    quadraticTo(w * 0.34f, h * 0.36f, cx, h * 0.18f)
                    quadraticTo(w * 0.66f, h * 0.36f, w * 0.88f, h * 0.48f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawRect(wallFill, Offset(w * 0.22f, h * 0.48f), Size(w * 0.56f, h * 0.44f))
                drawRect(inkColor, Offset(w * 0.22f, h * 0.48f), Size(w * 0.56f, h * 0.44f), style = Stroke(sw * 0.9f))
                // Mini alchemy tripod cauldron in center
                drawRect(accentColor, Offset(w * 0.39f, h * 0.64f), Size(w * 0.22f, h * 0.15f))
                drawLine(accentColor, Offset(w * 0.42f, h * 0.79f), Offset(w * 0.40f, h * 0.88f), sw * 0.85f)
                drawLine(accentColor, Offset(w * 0.58f, h * 0.79f), Offset(w * 0.60f, h * 0.88f), sw * 0.85f)
            }

            MapIconType.EQUIPMENT_SHOP -> {
                // Sharp angular forge house with rising chimney & blade roof ridge
                val roof = Path().apply {
                    moveTo(w * 0.10f, h * 0.50f)
                    lineTo(w * 0.26f, h * 0.24f)
                    lineTo(w * 0.74f, h * 0.24f)
                    lineTo(w * 0.90f, h * 0.50f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                // Forge chimney on right
                drawRect(accentColor.copy(alpha = 0.45f), Offset(w * 0.66f, h * 0.10f), Size(w * 0.12f, h * 0.14f))
                drawRect(inkColor, Offset(w * 0.66f, h * 0.10f), Size(w * 0.12f, h * 0.14f), style = Stroke(sw * 0.75f))
                // Body & crossed blade motif
                drawRect(wallFill, Offset(w * 0.20f, h * 0.50f), Size(w * 0.60f, h * 0.42f))
                drawRect(inkColor, Offset(w * 0.20f, h * 0.50f), Size(w * 0.60f, h * 0.42f), style = Stroke(sw * 0.9f))
                drawLine(accentColor, Offset(w * 0.38f, h * 0.60f), Offset(w * 0.62f, h * 0.84f), sw * 0.9f)
                drawLine(accentColor, Offset(w * 0.62f, h * 0.60f), Offset(w * 0.38f, h * 0.84f), sw * 0.9f)
            }

            MapIconType.INN -> {
                // Tavern roof + hanging vertical wine flag (tửu kỳ)
                val roof = Path().apply {
                    moveTo(w * 0.10f, h * 0.48f)
                    lineTo(w * 0.24f, h * 0.22f)
                    lineTo(w * 0.70f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.48f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawRect(wallFill, Offset(w * 0.18f, h * 0.48f), Size(w * 0.58f, h * 0.44f))
                drawRect(inkColor, Offset(w * 0.18f, h * 0.48f), Size(w * 0.58f, h * 0.44f), style = Stroke(sw * 0.9f))
                // Wine pennant flag sticking out right eave
                drawLine(inkColor, Offset(w * 0.76f, h * 0.44f), Offset(w * 0.92f, h * 0.34f), sw * 0.8f)
                drawRect(accentColor, Offset(w * 0.83f, h * 0.40f), Size(w * 0.09f, h * 0.26f))
                drawRect(inkColor.copy(alpha = 0.6f), Offset(w * 0.38f, h * 0.64f), Size(w * 0.18f, h * 0.28f), style = Stroke(sw * 0.75f))
            }

            MapIconType.ESTATE -> {
                // Grand merchant mansion compound with stepped gable walls
                val roof = Path().apply {
                    moveTo(w * 0.14f, h * 0.42f)
                    lineTo(w * 0.30f, h * 0.20f)
                    lineTo(w * 0.70f, h * 0.20f)
                    lineTo(w * 0.86f, h * 0.42f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                // Outer courtyard walls flanking main hall
                drawRect(wallFill, Offset(w * 0.12f, h * 0.42f), Size(w * 0.76f, h * 0.50f))
                drawRect(inkColor, Offset(w * 0.12f, h * 0.42f), Size(w * 0.76f, h * 0.50f), style = Stroke(sw * 0.9f))
                // Golden treasure coin square emblem above twin gate
                drawRect(accentColor, Offset(cx - w * 0.08f, h * 0.50f), Size(w * 0.16f, h * 0.14f))
                drawRect(inkColor, Offset(w * 0.36f, h * 0.70f), Size(w * 0.28f, h * 0.22f), style = Stroke(sw * 0.8f))
                drawLine(inkColor, Offset(cx, h * 0.70f), Offset(cx, h * 0.92f), sw * 0.7f)
            }

            MapIconType.MARKET -> {
                // Classical market archway (phường bài) with hanging side lanterns
                drawLine(inkColor, Offset(w * 0.22f, h * 0.30f), Offset(w * 0.22f, h * 0.92f), sw * 1.05f)
                drawLine(inkColor, Offset(w * 0.78f, h * 0.30f), Offset(w * 0.78f, h * 0.92f), sw * 1.05f)
                // Archway eaves
                val cap = Path().apply {
                    moveTo(w * 0.08f, h * 0.36f)
                    lineTo(w * 0.20f, h * 0.18f)
                    lineTo(w * 0.80f, h * 0.18f)
                    lineTo(w * 0.92f, h * 0.36f)
                    close()
                }
                drawPath(cap, color = roofFill)
                drawPath(cap, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                // Center lintel beam & square lantern boxes
                drawRect(accentColor.copy(alpha = 0.78f), Offset(w * 0.36f, h * 0.40f), Size(w * 0.28f, h * 0.14f))
                drawRect(inkColor, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.06f), style = Stroke(sw * 0.7f))
                drawRect(accentColor, Offset(w * 0.28f, h * 0.56f), Size(w * 0.08f, h * 0.14f))
                drawRect(accentColor, Offset(w * 0.64f, h * 0.56f), Size(w * 0.08f, h * 0.14f))
            }

            MapIconType.HOME_COURTYARD -> {
                // Serene courtyard pavilion (Tiểu Viện) with upturned eave & door
                val roof = Path().apply {
                    moveTo(w * 0.10f, h * 0.48f)
                    quadraticTo(w * 0.34f, h * 0.36f, cx, h * 0.16f)
                    quadraticTo(w * 0.66f, h * 0.36f, w * 0.90f, h * 0.48f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawLine(accentColor, Offset(cx, h * 0.08f), Offset(cx, h * 0.17f), sw)
                drawRect(wallFill, Offset(w * 0.22f, h * 0.48f), Size(w * 0.56f, h * 0.44f))
                drawLine(inkColor, Offset(w * 0.22f, h * 0.48f), Offset(w * 0.22f, h * 0.92f), sw)
                drawLine(inkColor, Offset(w * 0.78f, h * 0.48f), Offset(w * 0.78f, h * 0.92f), sw)
                drawRect(accentColor.copy(alpha = 0.75f), Offset(w * 0.41f, h * 0.62f), Size(w * 0.18f, h * 0.30f))
            }

            MapIconType.VILLAGE_JOBS -> {
                // Village notice board pavilion (bảng cáo thị làm thuê)
                val roof = Path().apply {
                    moveTo(w * 0.14f, h * 0.38f)
                    lineTo(cx, h * 0.18f)
                    lineTo(w * 0.86f, h * 0.38f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawLine(inkColor, Offset(w * 0.28f, h * 0.38f), Offset(w * 0.28f, h * 0.92f), sw)
                drawLine(inkColor, Offset(w * 0.72f, h * 0.38f), Offset(w * 0.72f, h * 0.92f), sw)
                drawRect(wallFill, Offset(w * 0.28f, h * 0.42f), Size(w * 0.44f, h * 0.34f))
                drawRect(inkColor, Offset(w * 0.28f, h * 0.42f), Size(w * 0.44f, h * 0.34f), style = Stroke(sw * 0.85f))
                drawLine(accentColor, Offset(w * 0.35f, h * 0.53f), Offset(w * 0.65f, h * 0.53f), sw * 0.8f)
                drawLine(accentColor.copy(alpha = 0.75f), Offset(w * 0.35f, h * 0.65f), Offset(w * 0.58f, h * 0.65f), sw * 0.8f)
            }
        }
    }
}

// ==================== INK-WASH CARTOGRAPHY CANVAS HELPERS ====================

private fun DrawScope.drawPaperTextureAndGrid(palette: MapPalette) {
    val w = size.width
    val h = size.height
    val gridColor = palette.inkSoft

    // Subtle ancient scroll cartography grid lines
    val cols = 6
    val rows = 10
    for (i in 1 until cols) {
        val x = w * (i.toFloat() / cols)
        drawLine(gridColor, Offset(x, 12f), Offset(x, h - 12f), strokeWidth = 0.8f)
    }
    for (j in 1 until rows) {
        val y = h * (j.toFloat() / rows)
        drawLine(gridColor, Offset(12f, y), Offset(w - 12f, y), strokeWidth = 0.8f)
    }

    // Soft radial ink vignette wash in top city & bottom rural zones
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to palette.mountainFar.copy(alpha = 0.22f),
            0.22f to Color.Transparent,
            0.64f to Color.Transparent,
            0.70f to palette.riverFill.copy(alpha = 0.16f),
            1.0f to palette.mountainFar.copy(alpha = 0.20f)
        )
    )
}

private fun DrawScope.drawDistantMountains(palette: MapPalette) {
    val w = size.width
    val h = size.height

    // Upper far mountain range behind Thanh Khê Thành
    val farRange = Path().apply {
        moveTo(0f, h * 0.21f)
        quadraticTo(w * 0.12f, h * 0.09f, w * 0.24f, h * 0.16f)
        quadraticTo(w * 0.38f, h * 0.05f, w * 0.52f, h * 0.13f)
        quadraticTo(w * 0.68f, h * 0.04f, w * 0.82f, h * 0.14f)
        quadraticTo(w * 0.92f, h * 0.08f, w, h * 0.17f)
        lineTo(w, h * 0.25f)
        lineTo(0f, h * 0.25f)
        close()
    }
    drawPath(
        path = farRange,
        brush = Brush.verticalGradient(
            colors = listOf(palette.mountainFar, Color.Transparent),
            startY = h * 0.04f,
            endY = h * 0.25f
        )
    )

    // Delicate ink ridge strokes on distant peaks
    val ridgeStroke = Path().apply {
        moveTo(0f, h * 0.21f)
        quadraticTo(w * 0.12f, h * 0.09f, w * 0.24f, h * 0.16f)
        quadraticTo(w * 0.38f, h * 0.05f, w * 0.52f, h * 0.13f)
        quadraticTo(w * 0.68f, h * 0.04f, w * 0.82f, h * 0.14f)
        quadraticTo(w * 0.92f, h * 0.08f, w, h * 0.17f)
    }
    drawPath(ridgeStroke, color = palette.inkMid.copy(alpha = 0.22f), style = Stroke(width = 1.6f))

    // Left lower foothills beside Thôn Thanh Khê
    val leftHill = Path().apply {
        moveTo(0f, h * 0.96f)
        quadraticTo(w * 0.08f, h * 0.88f, w * 0.18f, h * 0.93f)
        quadraticTo(w * 0.28f, h * 0.90f, w * 0.38f, h)
        lineTo(0f, h)
        close()
    }
    drawPath(leftHill, color = palette.mountainNear)

    // Right shoulder ridge behind city wall edge
    val rightRidge = Path().apply {
        moveTo(w * 0.84f, h * 0.63f)
        quadraticTo(w * 0.92f, h * 0.55f, w, h * 0.59f)
        lineTo(w, h * 0.64f)
        close()
    }
    drawPath(rightRidge, color = palette.mountainNear.copy(alpha = 0.55f))
}

private fun DrawScope.drawMeanderingRiver(palette: MapPalette) {
    val w = size.width
    val h = size.height

    // Winding Thanh Khê river sweeping gently across the village zone
    val riverCenter = Path().apply {
        moveTo(-10f, h * 0.77f)
        cubicTo(w * 0.26f, h * 0.73f, w * 0.36f, h * 0.93f, w * 0.56f, h * 0.92f)
        cubicTo(w * 0.72f, h * 0.91f, w * 0.84f, h * 0.74f, w + 10f, h * 0.76f)
    }
    drawPath(
        path = riverCenter,
        color = palette.riverFill,
        style = Stroke(width = w * 0.072f, cap = StrokeCap.Butt)
    )
    drawPath(
        path = riverCenter,
        color = palette.riverEdge,
        style = Stroke(width = 1.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f))
    )

    // Parallel delicate bank outline ripples
    val rippleOffset = Path().apply {
        moveTo(w * 0.05f, h * 0.765f)
        quadraticTo(w * 0.17f, h * 0.755f, w * 0.24f, h * 0.79f)
        moveTo(w * 0.42f, h * 0.90f)
        quadraticTo(w * 0.51f, h * 0.93f, w * 0.62f, h * 0.91f)
        moveTo(w * 0.78f, h * 0.79f)
        quadraticTo(w * 0.88f, h * 0.75f, w * 0.96f, h * 0.76f)
    }
    drawPath(rippleOffset, color = palette.riverEdge.copy(alpha = 0.65f), style = Stroke(width = 1.1f))
}

private fun DrawScope.drawVillageFoliageAndTerraces(palette: MapPalette) {
    val w = size.width
    val h = size.height
    val c = palette.treeInk

    // Minimalist ink pine / cypress tufts scattered around hills & corners
    val tufts = listOf(
        Offset(w * 0.09f, h * 0.26f),
        Offset(w * 0.91f, h * 0.24f),
        Offset(w * 0.08f, h * 0.55f),
        Offset(w * 0.92f, h * 0.54f),
        Offset(w * 0.11f, h * 0.86f),
        Offset(w * 0.15f, h * 0.90f),
        Offset(w * 0.89f, h * 0.72f),
        Offset(w * 0.44f, h * 0.74f)
    )
    tufts.forEach { p ->
        val pine = Path().apply {
            moveTo(p.x, p.y - 14f)
            lineTo(p.x - 8f, p.y)
            lineTo(p.x + 8f, p.y)
            close()
            moveTo(p.x, p.y - 7f)
            lineTo(p.x - 10f, p.y + 8f)
            lineTo(p.x + 10f, p.y + 8f)
            close()
        }
        drawPath(pine, color = c)
        drawLine(c, Offset(p.x, p.y + 8f), Offset(p.x, p.y + 14f), strokeWidth = 1.8f)
    }

    // Subtle square field plot lines near Thôn Thanh Khê (bottom center-left)
    val terraceColor = palette.inkMid.copy(alpha = 0.14f)
    drawRect(terraceColor, Offset(w * 0.08f, h * 0.695f), Size(w * 0.09f, h * 0.032f), style = Stroke(1f))
    drawRect(terraceColor, Offset(w * 0.17f, h * 0.695f), Size(w * 0.07f, h * 0.032f), style = Stroke(1f))
}

private fun DrawScope.drawDashedRoadNetwork(palette: MapPalette) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val mainDash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    val subDash = PathEffect.dashPathEffect(floatArrayOf(8f, 7f), 0f)
    val roadBg = palette.roadDash.copy(alpha = 0.16f)

    // Grand North-South Avenue from Võ Quán straight down through Thanh Khê Môn into village crossroads
    val spine = Path().apply {
        moveTo(cx, h * 0.165f)
        lineTo(cx, h * 0.785f)
    }
    drawPath(spine, color = roadBg, style = Stroke(width = 12f))
    drawPath(spine, color = palette.roadDash, style = Stroke(width = 2.4f, pathEffect = mainDash))

    // 3 East-West city avenues inside Thanh Khê Thành linking all 6 flanking buildings
    listOf(0.285f, 0.415f, 0.540f).forEach { yFrac ->
        val y = h * yFrac
        drawLine(roadBg, Offset(w * 0.24f, y), Offset(w * 0.76f, y), strokeWidth = 8f)
        drawLine(
            color = palette.roadDash,
            start = Offset(w * 0.24f, y),
            end = Offset(w * 0.76f, y),
            strokeWidth = 1.8f,
            pathEffect = subDash
        )
        // Small square intersection junction stone
        drawRect(
            color = palette.roadDash,
            topLeft = Offset(cx - 3.5f, y - 3.5f),
            size = Size(7f, 7f)
        )
    }

    // Winding village dirt trails branching from crossroads (cx, 0.785) to Tiểu Viện & Làm Thuê Thôn
    val toHome = Path().apply {
        moveTo(cx, h * 0.785f)
        quadraticTo(w * 0.40f, h * 0.80f, w * 0.27f, h * 0.84f)
    }
    val toJobs = Path().apply {
        moveTo(cx, h * 0.785f)
        quadraticTo(w * 0.60f, h * 0.80f, w * 0.73f, h * 0.84f)
    }
    drawPath(toHome, color = roadBg, style = Stroke(width = 7f))
    drawPath(toHome, color = palette.roadDash, style = Stroke(width = 2.0f, pathEffect = subDash))
    drawPath(toJobs, color = roadBg, style = Stroke(width = 7f))
    drawPath(toJobs, color = palette.roadDash, style = Stroke(width = 2.0f, pathEffect = subDash))

    // Tiny square stone bridge spanning the river along the central village fork
    val bridgeY = h * 0.825f
    drawRect(
        color = palette.wallFill,
        topLeft = Offset(w * 0.35f, bridgeY - 5f),
        size = Size(18f, 10f)
    )
    drawRect(
        color = palette.wallStroke.copy(alpha = 0.65f),
        topLeft = Offset(w * 0.35f, bridgeY - 5f),
        size = Size(18f, 10f),
        style = Stroke(1.3f)
    )
}

private fun DrawScope.drawCityWallAndGatehouse(palette: MapPalette) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val wallTop = h * 0.630f
    val wallH = (h * 0.028f).coerceIn(13f, 20f)
    val gateHalfW = w * 0.145f
    val insetX = 12f

    // Left & Right continuous masonry wall segments
    drawRect(
        color = palette.wallFill,
        topLeft = Offset(insetX, wallTop),
        size = Size(cx - gateHalfW - insetX, wallH)
    )
    drawRect(
        color = palette.wallFill,
        topLeft = Offset(cx + gateHalfW, wallTop),
        size = Size(w - insetX - (cx + gateHalfW), wallH)
    )

    // Wall horizontal strokes & stone courses
    drawLine(palette.wallStroke, Offset(insetX, wallTop), Offset(cx - gateHalfW, wallTop), 2.0f)
    drawLine(palette.wallStroke, Offset(insetX, wallTop + wallH), Offset(cx - gateHalfW, wallTop + wallH), 2.0f)
    drawLine(palette.wallStroke, Offset(cx + gateHalfW, wallTop), Offset(w - insetX, wallTop), 2.0f)
    drawLine(palette.wallStroke, Offset(cx + gateHalfW, wallTop + wallH), Offset(w - insetX, wallTop + wallH), 2.0f)

    // Crenellated square battlements (răng cưa tường thành)
    val merlonW = 11f
    val merlonH = 6f
    val step = 19f
    var x = insetX + 6f
    while (x + merlonW < cx - gateHalfW - 4f) {
        drawRect(palette.wallFill, Offset(x, wallTop - merlonH), Size(merlonW, merlonH))
        drawRect(palette.wallStroke, Offset(x, wallTop - merlonH), Size(merlonW, merlonH), style = Stroke(1.3f))
        x += step
    }
    x = cx + gateHalfW + 8f
    while (x + merlonW < w - insetX - 6f) {
        drawRect(palette.wallFill, Offset(x, wallTop - merlonH), Size(merlonW, merlonH))
        drawRect(palette.wallStroke, Offset(x, wallTop - merlonH), Size(merlonW, merlonH), style = Stroke(1.3f))
        x += step
    }

    // Center Gatehouse Base (Thanh Khê Môn)
    val baseTop = wallTop - 10f
    val baseH = wallH + 12f
    drawRect(palette.wallFill, Offset(cx - gateHalfW, baseTop), Size(gateHalfW * 2f, baseH))
    drawRect(palette.wallStroke, Offset(cx - gateHalfW, baseTop), Size(gateHalfW * 2f, baseH), style = Stroke(2.0f))

    // Gate archway opening where the dashed road enters the city
    val archW = gateHalfW * 0.56f
    val archH = wallH * 0.92f
    drawRect(
        color = palette.wallStroke.copy(alpha = 0.85f),
        topLeft = Offset(cx - archW / 2f, wallTop + wallH - archH),
        size = Size(archW, archH)
    )

    // Classical upturned double-eaved gatehouse watchtower roof
    val towerRoof = Path().apply {
        moveTo(cx - gateHalfW * 1.18f, baseTop + 1f)
        quadraticTo(cx - gateHalfW * 0.45f, baseTop - 10f, cx, baseTop - 22f)
        quadraticTo(cx + gateHalfW * 0.45f, baseTop - 10f, cx + gateHalfW * 1.18f, baseTop + 1f)
        close()
    }
    drawPath(towerRoof, color = palette.wallFill)
    drawPath(towerRoof, color = palette.wallStroke, style = Stroke(2.0f, join = StrokeJoin.Miter))

    // Side bastion watchtowers near left & right borders
    listOf(insetX + 18f, w - insetX - 18f).forEach { tx ->
        drawRect(palette.wallFill, Offset(tx - 10f, wallTop - 12f), Size(20f, wallH + 12f))
        drawRect(palette.wallStroke, Offset(tx - 10f, wallTop - 12f), Size(20f, wallH + 12f), style = Stroke(1.6f))
        val cap = Path().apply {
            moveTo(tx - 14f, wallTop - 12f)
            lineTo(tx, wallTop - 21f)
            lineTo(tx + 14f, wallTop - 12f)
            close()
        }
        drawPath(cap, color = palette.wallStroke)
    }
}

private fun DrawScope.drawBaguaCompassWatermark(palette: MapPalette) {
    val cx = size.width - 44.dp.toPx()
    val cy = size.height - 36.dp.toPx()
    val outerR = 26.dp.toPx()
    val innerR = outerR * 0.62f
    val c = palette.compassInk

    // Outer octagon (Bát Quái)
    val oct = Path()
    for (i in 0 until 8) {
        val a = (i * 45.0 - 22.5) * PI / 180.0
        val x = cx + (cos(a) * outerR).toFloat()
        val y = cy + (sin(a) * outerR).toFloat()
        if (i == 0) oct.moveTo(x, y) else oct.lineTo(x, y)
    }
    oct.close()
    drawPath(oct, color = c, style = Stroke(width = 1.5f, join = StrokeJoin.Miter))
    drawCircle(c, radius = innerR, center = Offset(cx, cy), style = Stroke(width = 1.1f))

    // 8 trigram radial ticks
    for (i in 0 until 8) {
        val a = (i * 45.0) * PI / 180.0
        val rStart = if (i % 2 == 0) innerR * 0.72f else innerR * 1.05f
        val rEnd = outerR * 0.94f
        drawLine(
            color = c,
            start = Offset(cx + (cos(a) * rStart).toFloat(), cy + (sin(a) * rStart).toFloat()),
            end = Offset(cx + (cos(a) * rEnd).toFloat(), cy + (sin(a) * rEnd).toFloat()),
            strokeWidth = if (i % 2 == 0) 1.5f else 1.0f
        )
    }

    // North-South sharp compass diamond pointer
    val needle = Path().apply {
        moveTo(cx, cy - innerR * 0.9f)
        lineTo(cx + innerR * 0.24f, cy)
        lineTo(cx, cy + innerR * 0.9f)
        lineTo(cx - innerR * 0.24f, cy)
        close()
    }
    drawPath(needle, color = c, style = Stroke(width = 1.2f))
    val northTip = Path().apply {
        moveTo(cx, cy - innerR * 0.9f)
        lineTo(cx + innerR * 0.22f, cy)
        lineTo(cx - innerR * 0.22f, cy)
        close()
    }
    drawPath(northTip, color = palette.sealRed.copy(alpha = 0.26f))
}

private fun DrawScope.drawOrnateCornerFretworkFrame(palette: MapPalette) {
    val w = size.width
    val h = size.height
    val outerStroke = 1.6.dp.toPx()
    val inset = 5.dp.toPx()
    val cl = 15.dp.toPx()
    val step = 6.dp.toPx()
    val cw = 2.0.dp.toPx()

    // Outer border rectangle
    drawRect(
        color = palette.frameOuter,
        topLeft = Offset(outerStroke / 2f, outerStroke / 2f),
        size = Size(w - outerStroke, h - outerStroke),
        style = Stroke(outerStroke)
    )
    // Inner hairline rectangle
    drawRect(
        color = palette.frameInner,
        topLeft = Offset(inset, inset),
        size = Size(w - inset * 2f, h - inset * 2f),
        style = Stroke(0.9.dp.toPx())
    )

    // 4 stepped ancient Hồi Văn (key fret) corner brackets
    fun drawCorner(ox: Float, oy: Float, dx: Float, dy: Float) {
        val p = Path().apply {
            moveTo(ox + dx * cl, oy)
            lineTo(ox, oy)
            lineTo(ox, oy + dy * cl)
            moveTo(ox + dx * step, oy + dy * (cl * 0.62f))
            lineTo(ox + dx * step, oy + dy * step)
            lineTo(ox + dx * (cl * 0.62f), oy + dy * step)
        }
        drawPath(p, color = palette.frameCorner, style = Stroke(width = cw, cap = StrokeCap.Square, join = StrokeJoin.Miter))
    }

    val m = 2.dp.toPx()
    drawCorner(m, m, 1f, 1f)
    drawCorner(w - m, m, -1f, 1f)
    drawCorner(m, h - m, 1f, -1f)
    drawCorner(w - m, h - m, -1f, -1f)
}
