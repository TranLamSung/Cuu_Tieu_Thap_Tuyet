package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
import com.example.model.CourtyardActivity
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.TownBuilding
import com.example.ui.components.InlineCurrencyWithIcons
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.pressScale
import com.example.ui.components.ricePaperGrain
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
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
    val gatePlaqueBg: Color,
    val gatePlaqueText: Color,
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
            frameInner = jade.brassGold.copy(alpha = 0.36f),
            frameCorner = jade.brassGold,
            inkDark = Color(0xFFE0F2FE),
            inkMid = Color(0xFF8CC4DA),
            inkSoft = Color(0xFF38BDF8).copy(alpha = 0.10f),
            mountainFar = Color(0xFF1D4354).copy(alpha = 0.62f),
            mountainNear = Color(0xFF163544).copy(alpha = 0.85f),
            riverFill = Color(0xFF0B3A4E).copy(alpha = 0.78f),
            riverEdge = Color(0xFF38BDF8).copy(alpha = 0.42f),
            roadDash = Color(0xFF7DD3FC).copy(alpha = 0.50f),
            wallFill = Color(0xFF1B3442),
            wallStroke = Color(0xFF7DD3FC).copy(alpha = 0.75f),
            gatePlaqueBg = jade.pineNavSurface,
            gatePlaqueText = Color(0xFFFAF6EC),
            sealRed = jade.cinnabar,
            plaqueBg = Color(0xFF0E212B).copy(alpha = 0.94f),
            plaqueBorder = jade.brassGold.copy(alpha = 0.70f),
            plaqueText = Color(0xFFEBF6FA),
            alertGold = jade.coinGold,
            alertRed = jade.cinnabar,
            treeInk = Color(0xFF34D399).copy(alpha = 0.30f),
            compassInk = Color(0xFF7DD3FC).copy(alpha = 0.22f)
        )
    } else {
        // Warm Xuan Parchment (#F5F1E6) + Pine-Jade (#1E4D45) + Antique Brass Gold (#C5A059) + Cinnabar (#B83B2A)
        MapPalette(
            paperTop = Color(0xFFF7F3E8),
            paperMid = Color(0xFFF5F1E6),
            paperBottom = Color(0xFFEDE5D2),
            frameOuter = jade.pineNavSurface.copy(alpha = 0.86f),
            frameInner = jade.brassGold.copy(alpha = 0.46f),
            frameCorner = jade.pineNavSurface,
            inkDark = Color(0xFF222629),
            inkMid = Color(0xFF555148),
            inkSoft = Color(0xFF1E4D45).copy(alpha = 0.06f),
            mountainFar = Color(0xFF8CA8A0).copy(alpha = 0.26f),
            mountainNear = Color(0xFF6B7F79).copy(alpha = 0.16f),
            riverFill = Color(0xFFC8DCD7).copy(alpha = 0.72f),
            riverEdge = Color(0xFF1E4D45).copy(alpha = 0.36f),
            roadDash = Color(0xFF635B4C).copy(alpha = 0.56f),
            wallFill = Color(0xFFE9E0CB),
            wallStroke = Color(0xFF1E4D45).copy(alpha = 0.85f),
            gatePlaqueBg = jade.pineNavSurface,
            gatePlaqueText = Color(0xFFFAF6EC),
            sealRed = jade.cinnabar,
            plaqueBg = Color(0xFFFAF6EC).copy(alpha = 0.96f),
            plaqueBorder = jade.brassGold.copy(alpha = 0.82f),
            plaqueText = Color(0xFF222629),
            alertGold = jade.brassGold,
            alertRed = jade.cinnabar,
            treeInk = Color(0xFF1E4D45).copy(alpha = 0.24f),
            compassInk = Color(0xFF1E4D45).copy(alpha = 0.18f)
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
    HOME_COURTYARD,
    EXPEDITION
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
    val microCurrencyCopper: Long? = null,
    val microCurrencyPrefix: String = "",
    val microCurrencyPerSec: Boolean = false,
    val microTagColor: Color? = null,
    val accentColor: Color,
    val isPrimary: Boolean = false,
    val highlightCinnabar: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Interactive single-sheet Ancient Ink-Wash Map ([Địa Đồ]) matching Xuan Parchment & Wuxia art direction:
 * - Upper Region: [Thanh Khê Thành] with 7 buildings arranged along ancient city avenues.
 * - Center Divider: Crenellated ink-wash city wall & Pine-Jade [THANH KHÊ MÔN] gatehouse.
 * - Lower Region: [Thôn Thanh Khê] countryside along a winding river with [Tiểu Viện] & [Làm Thuê Thôn].
 */
@Composable
fun AncientWorldMapView(
    state: GameState,
    stats: ComputedStats,
    onOpenBuilding: (TownBuilding) -> Unit,
    onGoToHome: () -> Unit,
    onOpenExpedition: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val palette = rememberMapPalette(isDark = jade.isDark)
    val pendingCopper = floor(state.pendingBusinessCopper).toLong()
    val totalCrops = state.crops.values.sum()
    val martialNeedsAction = !state.hasJoinedSect || state.tuitionDebtMonths > 0
    val martialTag = when {
        !state.hasJoinedSect -> "Nhập môn"
        state.tuitionDebtMonths > 0 -> "Nợ học phí!"
        else -> null
    }

    val markers = listOf(
        // === VÙNG THƯỢNG: THANH KHÊ THÀNH ===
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
            accentColor = if (martialNeedsAction) palette.sealRed else jade.brassGold,
            isPrimary = true,
            highlightCinnabar = martialNeedsAction,
            onClick = { onOpenBuilding(TownBuilding.MARTIAL_HALL) }
        ),
        MapMarkerSpec(
            id = "manual_shop",
            title = "Tàng Thư Các",
            xFraction = 0.24f,
            yFraction = 0.278f,
            iconType = MapIconType.MANUAL_SHOP,
            testTag = TownBuilding.MANUAL_SHOP.testTag,
            accentColor = jade.accentText,
            onClick = { onOpenBuilding(TownBuilding.MANUAL_SHOP) }
        ),
        MapMarkerSpec(
            id = "alchemy_shop",
            title = "Đan Dược Đường",
            xFraction = 0.76f,
            yFraction = 0.278f,
            iconType = MapIconType.ALCHEMY_SHOP,
            testTag = TownBuilding.ALCHEMY_SHOP.testTag,
            accentColor = if (jade.isDark) Color(0xFFC084FC) else Color(0xFF7E3A8E),
            onClick = { onOpenBuilding(TownBuilding.ALCHEMY_SHOP) }
        ),
        MapMarkerSpec(
            id = "equipment_shop",
            title = "Thần Binh Phố",
            xFraction = 0.23f,
            yFraction = 0.408f,
            iconType = MapIconType.EQUIPMENT_SHOP,
            testTag = TownBuilding.EQUIPMENT_SHOP.testTag,
            accentColor = if (jade.isDark) Color(0xFF38BDF8) else jade.pineNavSurface,
            onClick = { onOpenBuilding(TownBuilding.EQUIPMENT_SHOP) }
        ),
        MapMarkerSpec(
            id = "estate",
            title = "Sản Nghiệp",
            xFraction = 0.77f,
            yFraction = 0.408f,
            iconType = MapIconType.ESTATE,
            testTag = TownBuilding.ESTATE.testTag,
            badgeDotColor = if (pendingCopper > 0L) palette.alertGold else null,
            microCurrencyCopper = when {
                pendingCopper > 0L -> pendingCopper
                stats.passiveIncomePerSecCopper > 0L -> stats.passiveIncomePerSecCopper
                else -> null
            },
            microCurrencyPrefix = "+",
            microCurrencyPerSec = pendingCopper <= 0L && stats.passiveIncomePerSecCopper > 0L,
            microTagColor = jade.coinGold,
            accentColor = jade.brassGold,
            onClick = { onOpenBuilding(TownBuilding.ESTATE) }
        ),
        MapMarkerSpec(
            id = "inn",
            title = "Tửu Quán",
            xFraction = 0.25f,
            yFraction = 0.532f,
            iconType = MapIconType.INN,
            testTag = TownBuilding.INN.testTag,
            accentColor = jade.staminaStart,
            onClick = { onOpenBuilding(TownBuilding.INN) }
        ),
        MapMarkerSpec(
            id = "market",
            title = "Thương Thị",
            xFraction = 0.75f,
            yFraction = 0.532f,
            iconType = MapIconType.MARKET,
            testTag = TownBuilding.MARKET.testTag,
            badgeDotColor = if (totalCrops > 0) palette.alertGold else null,
            microTag = if (totalCrops > 0) "$totalCrops bán" else null,
            microTagColor = jade.statusSuccess,
            accentColor = jade.statusSuccess,
            onClick = { onOpenBuilding(TownBuilding.MARKET) }
        ),

        // === VÙNG HẠ: THÔN THANH KHÊ ===
        MapMarkerSpec(
            id = "home_courtyard",
            title = "Tiểu Viện",
            xFraction = 0.27f,
            yFraction = 0.838f,
            iconType = MapIconType.HOME_COURTYARD,
            testTag = "map_marker_home",
            accentColor = jade.accentText,
            onClick = onGoToHome
        ),
        MapMarkerSpec(
            id = "village_jobs",
            title = "Làm Thuê Thôn",
            xFraction = 0.73f,
            yFraction = 0.838f,
            iconType = MapIconType.VILLAGE_JOBS,
            testTag = TownBuilding.VILLAGE_JOBS.testTag,
            badgeDotColor = if (state.activeJob != null) palette.alertGold else null,
            microTag = if (state.activeJob != null) "Đang làm!" else null,
            microTagColor = jade.coinGold,
            accentColor = jade.brassGold,
            onClick = { onOpenBuilding(TownBuilding.VILLAGE_JOBS) }
        ),
        MapMarkerSpec(
            id = "expedition",
            title = "Lịch Luyện",
            xFraction = 0.76f,
            yFraction = 0.728f,
            iconType = MapIconType.EXPEDITION,
            testTag = "map_marker_expedition",
            badgeDotColor = if (state.activeExpedition != null) palette.sealRed else null,
            microTag = when {
                state.activeExpedition != null &&
                    state.courtyardActivity == CourtyardActivity.RESTING_ON_BED &&
                    state.suspendedActivityForRest?.startsWith("EXPEDITION:") == true -> "Nghỉ hồi"
                state.activeExpedition != null -> "Đang chiến!"
                else -> "7 khu vực"
            },
            microTagColor = if (state.activeExpedition != null) palette.sealRed else jade.accentText,
            accentColor = palette.sealRed,
            highlightCinnabar = state.activeExpedition != null,
            onClick = onOpenExpedition
        )
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (jade.isDark) 4.dp else 3.dp,
                    shape = JadeCardShape,
                    ambientColor = jade.cardShadow.copy(alpha = 0.14f),
                    spotColor = jade.cardShadow.copy(alpha = 0.16f)
                )
                .clip(JadeCardShape)
                .background(
                    Brush.verticalGradient(
                        0.0f to palette.paperTop,
                        0.55f to palette.paperMid,
                        1.0f to palette.paperBottom
                    )
                )
                .ricePaperGrain(isDark = jade.isDark)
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

            // 2. Top-left vertical cinnabar seal stamp (Ấn triện cổ ĐỊA ĐỒ)
            AncientCinnabarSeal(
                line1 = "ĐỊA",
                line2 = "ĐỒ",
                sealColor = palette.sealRed,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 16.dp)
            )

            // 3. Fractional coordinate overlay for region plaques, gatehouse sign & all 9 markers
            FractionalMapOverlay(
                modifier = Modifier.fillMaxSize(),
                items = buildList {
                    // Upper Region Plaque: Thanh Khê Thành
                    add(
                        FractionalItem(0.50f, 0.056f) {
                            RegionNamePlaque(
                                name = "Thanh Khê Thành",
                                sealChar = "THÀNH",
                                palette = palette,
                                modifier = Modifier.testTag("map_region_city")
                            )
                        }
                    )
                    // Center Gate Plaque: THANH KHÊ MÔN (Pine-Jade with Antique Brass Gold trim)
                    add(
                        FractionalItem(0.50f, 0.656f) {
                            val gateShape = RoundedCornerShape(4.dp)
                            Box(
                                modifier = Modifier
                                    .shadow(2.dp, gateShape)
                                    .clip(gateShape)
                                    .background(palette.gatePlaqueBg)
                                    .border(0.9.dp, jade.brassGold.copy(alpha = 0.80f), gateShape)
                                    .padding(horizontal = 10.dp, vertical = 2.5.dp)
                            ) {
                                Text(
                                    text = "THANH KHÊ MÔN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        letterSpacing = 1.2.sp
                                    ),
                                    color = palette.gatePlaqueText,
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
    val plaqueShape = RoundedCornerShape(6.dp)
    val sealShape = RoundedCornerShape(3.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .shadow(2.dp, plaqueShape, ambientColor = Color.Black.copy(alpha = 0.08f))
            .clip(plaqueShape)
            .background(palette.plaqueBg)
            .ancientDoubleFrame(
                outerColor = palette.frameOuter,
                innerColor = palette.frameInner,
                cornerAccentColor = palette.sealRed,
                outerWidth = 1.dp,
                inset = 2.5.dp,
                cornerLength = 5.dp,
                cornerRadius = 6.dp
            )
            .padding(
                horizontal = if (compact) 8.dp else 11.dp,
                vertical = if (compact) 3.5.dp else 4.5.dp
            )
    ) {
        Box(
            modifier = Modifier
                .clip(sealShape)
                .background(palette.sealRed)
                .padding(horizontal = 4.5.dp, vertical = 1.dp)
        ) {
            Text(
                text = sealChar,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 6.5.sp else 7.2.sp,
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
                fontFamily = WuxiaDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 11.sp else 12.8.sp,
                letterSpacing = 0.4.sp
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
    val sealShape = RoundedCornerShape(4.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(sealShape)
            .border(1.2.dp, sealColor.copy(alpha = 0.65f), sealShape)
            .background(sealColor.copy(alpha = 0.10f))
            .padding(horizontal = 5.dp, vertical = 3.5.dp)
    ) {
        Text(
            text = line1,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                lineHeight = 9.5.sp,
                letterSpacing = 0.6.sp
            ),
            color = sealColor.copy(alpha = 0.85f)
        )
        Box(
            modifier = Modifier
                .width(15.dp)
                .height(0.7.dp)
                .background(sealColor.copy(alpha = 0.38f))
        )
        Text(
            text = line2,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                lineHeight = 9.5.sp,
                letterSpacing = 0.6.sp
            ),
            color = sealColor.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun AncientMapLocationMarker(
    spec: MapMarkerSpec,
    palette: MapPalette,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val badgeDot = spec.badgeDotColor
    val hasAlert = badgeDot != null
    val borderColor = when {
        spec.highlightCinnabar -> palette.sealRed.copy(alpha = 0.90f)
        badgeDot != null -> badgeDot.copy(alpha = 0.88f)
        spec.isPrimary -> spec.accentColor.copy(alpha = 0.88f)
        else -> palette.plaqueBorder
    }
    val plaqueShape = RoundedCornerShape(6.dp)
    val plaqueBackground = if (spec.highlightCinnabar) {
        palette.sealRed.copy(alpha = 0.08f)
    } else {
        Color.Transparent
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .pressScale(interactionSource)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = spec.onClick
            )
            .padding(horizontal = 2.dp, vertical = 1.dp)
            .semantics {
                contentDescription = buildString {
                    append(spec.title)
                    if (spec.microCurrencyCopper != null) {
                        append(" — ")
                        append(spec.microCurrencyPrefix)
                        append(GameFormulas.formatCurrencyCompact(spec.microCurrencyCopper))
                        if (spec.microCurrencyPerSec) append("/s")
                    } else if (spec.microTag != null) {
                        append(" — ")
                        append(spec.microTag)
                    }
                }
            }
            .testTag(spec.testTag)
    ) {
        // Miniature ink-wash building vector silhouette
        Box(contentAlignment = Alignment.Center) {
            MiniatureBuildingArt(
                type = spec.iconType,
                inkColor = palette.inkDark,
                accentColor = spec.accentColor,
                size = if (spec.isPrimary) 34.dp else 28.dp
            )
        }

        Spacer(Modifier.height(1.dp))

        // Classical Xuan parchment & Brass-Gold / Cinnabar nameplate
        Box(contentAlignment = Alignment.TopEnd) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(min = 76.dp, max = 132.dp)
                    .shadow(2.dp, plaqueShape, ambientColor = Color.Black.copy(alpha = 0.08f))
                    .clip(plaqueShape)
                    .background(palette.plaqueBg)
                    .background(plaqueBackground)
                    .ancientDoubleFrame(
                        outerColor = borderColor,
                        innerColor = borderColor.copy(alpha = 0.30f),
                        cornerAccentColor = if (spec.highlightCinnabar) palette.sealRed else badgeDot ?: spec.accentColor,
                        outerWidth = if (spec.isPrimary || hasAlert) 1.15.dp else 0.9.dp,
                        inset = 2.dp,
                        cornerLength = 4.dp,
                        drawInnerLine = spec.isPrimary || hasAlert,
                        cornerRadius = 6.dp
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (spec.isPrimary) 11.sp else 10.sp,
                        letterSpacing = 0.15.sp
                    ),
                    color = if (spec.highlightCinnabar) palette.sealRed else palette.plaqueText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (spec.microCurrencyCopper != null) {
                    InlineCurrencyWithIcons(
                        totalCopper = spec.microCurrencyCopper,
                        textColor = spec.microTagColor ?: spec.accentColor,
                        iconSize = 8.5.dp,
                        fontSize = 8f,
                        spacedBy = 2.dp,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        prefix = spec.microCurrencyPrefix.ifEmpty { null },
                        showPerSecSuffix = spec.microCurrencyPerSec
                    )
                } else if (spec.microTag != null) {
                    Text(
                        text = spec.microTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            lineHeight = 9.5.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = spec.microTagColor ?: spec.accentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Crisp notification dot pinned to the top-right corner of the nameplate
            if (spec.badgeDotColor != null) {
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(7.5.dp)
                        .clip(CircleShape)
                        .background(spec.badgeDotColor)
                        .border(1.dp, palette.plaqueBg, CircleShape)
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
            cap = StrokeCap.Round
        )

        when (type) {
            MapIconType.MARTIAL_HALL -> {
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
                drawRect(accentColor.copy(alpha = 0.76f), Offset(w * 0.41f, h * 0.68f), Size(w * 0.18f, h * 0.24f))
            }

            MapIconType.MANUAL_SHOP -> {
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
                drawRect(accentColor, Offset(w * 0.39f, h * 0.64f), Size(w * 0.22f, h * 0.15f))
                drawLine(accentColor, Offset(w * 0.42f, h * 0.79f), Offset(w * 0.40f, h * 0.88f), sw * 0.85f)
                drawLine(accentColor, Offset(w * 0.58f, h * 0.79f), Offset(w * 0.60f, h * 0.88f), sw * 0.85f)
            }

            MapIconType.EQUIPMENT_SHOP -> {
                val roof = Path().apply {
                    moveTo(w * 0.10f, h * 0.50f)
                    lineTo(w * 0.26f, h * 0.24f)
                    lineTo(w * 0.74f, h * 0.24f)
                    lineTo(w * 0.90f, h * 0.50f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawRect(accentColor.copy(alpha = 0.45f), Offset(w * 0.66f, h * 0.10f), Size(w * 0.12f, h * 0.14f))
                drawRect(inkColor, Offset(w * 0.66f, h * 0.10f), Size(w * 0.12f, h * 0.14f), style = Stroke(sw * 0.75f))
                drawRect(wallFill, Offset(w * 0.20f, h * 0.50f), Size(w * 0.60f, h * 0.42f))
                drawRect(inkColor, Offset(w * 0.20f, h * 0.50f), Size(w * 0.60f, h * 0.42f), style = Stroke(sw * 0.9f))
                drawLine(accentColor, Offset(w * 0.38f, h * 0.60f), Offset(w * 0.62f, h * 0.84f), sw * 0.9f)
                drawLine(accentColor, Offset(w * 0.62f, h * 0.60f), Offset(w * 0.38f, h * 0.84f), sw * 0.9f)
            }

            MapIconType.INN -> {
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
                drawLine(inkColor, Offset(w * 0.76f, h * 0.44f), Offset(w * 0.92f, h * 0.34f), sw * 0.8f)
                drawRect(accentColor, Offset(w * 0.83f, h * 0.40f), Size(w * 0.09f, h * 0.26f))
                drawRect(inkColor.copy(alpha = 0.6f), Offset(w * 0.38f, h * 0.64f), Size(w * 0.18f, h * 0.28f), style = Stroke(sw * 0.75f))
            }

            MapIconType.ESTATE -> {
                val roof = Path().apply {
                    moveTo(w * 0.14f, h * 0.42f)
                    lineTo(w * 0.30f, h * 0.20f)
                    lineTo(w * 0.70f, h * 0.20f)
                    lineTo(w * 0.86f, h * 0.42f)
                    close()
                }
                drawPath(roof, color = roofFill)
                drawPath(roof, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawRect(wallFill, Offset(w * 0.12f, h * 0.42f), Size(w * 0.76f, h * 0.50f))
                drawRect(inkColor, Offset(w * 0.12f, h * 0.42f), Size(w * 0.76f, h * 0.50f), style = Stroke(sw * 0.9f))
                drawRect(accentColor, Offset(cx - w * 0.08f, h * 0.50f), Size(w * 0.16f, h * 0.14f))
                drawRect(inkColor, Offset(w * 0.36f, h * 0.70f), Size(w * 0.28f, h * 0.22f), style = Stroke(sw * 0.8f))
                drawLine(inkColor, Offset(cx, h * 0.70f), Offset(cx, h * 0.92f), sw * 0.7f)
            }

            MapIconType.MARKET -> {
                drawLine(inkColor, Offset(w * 0.22f, h * 0.30f), Offset(w * 0.22f, h * 0.92f), sw * 1.05f)
                drawLine(inkColor, Offset(w * 0.78f, h * 0.30f), Offset(w * 0.78f, h * 0.92f), sw * 1.05f)
                val cap = Path().apply {
                    moveTo(w * 0.08f, h * 0.36f)
                    lineTo(w * 0.20f, h * 0.18f)
                    lineTo(w * 0.80f, h * 0.18f)
                    lineTo(w * 0.92f, h * 0.36f)
                    close()
                }
                drawPath(cap, color = roofFill)
                drawPath(cap, color = inkColor, style = Stroke(sw, join = StrokeJoin.Miter))
                drawRect(accentColor.copy(alpha = 0.78f), Offset(w * 0.36f, h * 0.40f), Size(w * 0.28f, h * 0.14f))
                drawRect(inkColor, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.06f), style = Stroke(sw * 0.7f))
                drawRect(accentColor, Offset(w * 0.28f, h * 0.56f), Size(w * 0.08f, h * 0.14f))
                drawRect(accentColor, Offset(w * 0.64f, h * 0.56f), Size(w * 0.08f, h * 0.14f))
            }

            MapIconType.HOME_COURTYARD -> {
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

            MapIconType.EXPEDITION -> {
                // Mountain silhouette + crossed ancient blades
                val peak = Path().apply {
                    moveTo(w * 0.14f, h * 0.90f)
                    lineTo(w * 0.40f, h * 0.34f)
                    lineTo(cx, h * 0.52f)
                    lineTo(w * 0.66f, h * 0.24f)
                    lineTo(w * 0.88f, h * 0.90f)
                    close()
                }
                drawPath(peak, color = roofFill)
                drawPath(peak, color = inkColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Miter))
                // Crossed swords
                drawLine(accentColor, Offset(w * 0.28f, h * 0.82f), Offset(w * 0.72f, h * 0.14f), sw * 1.15f, StrokeCap.Square)
                drawLine(accentColor, Offset(w * 0.72f, h * 0.82f), Offset(w * 0.28f, h * 0.14f), sw * 1.15f, StrokeCap.Square)
                drawLine(inkColor, Offset(w * 0.24f, h * 0.64f), Offset(w * 0.38f, h * 0.74f), sw * 0.8f)
                drawLine(inkColor, Offset(w * 0.76f, h * 0.64f), Offset(w * 0.62f, h * 0.74f), sw * 0.8f)
            }
        }
    }
}

// ==================== INK-WASH CARTOGRAPHY CANVAS HELPERS ====================

private fun DrawScope.drawPaperTextureAndGrid(palette: MapPalette) {
    val w = size.width
    val h = size.height
    val gridColor = palette.inkSoft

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

    val ridgeStroke = Path().apply {
        moveTo(0f, h * 0.21f)
        quadraticTo(w * 0.12f, h * 0.09f, w * 0.24f, h * 0.16f)
        quadraticTo(w * 0.38f, h * 0.05f, w * 0.52f, h * 0.13f)
        quadraticTo(w * 0.68f, h * 0.04f, w * 0.82f, h * 0.14f)
        quadraticTo(w * 0.92f, h * 0.08f, w, h * 0.17f)
    }
    drawPath(ridgeStroke, color = palette.inkMid.copy(alpha = 0.22f), style = Stroke(width = 1.6f))

    val leftHill = Path().apply {
        moveTo(0f, h * 0.96f)
        quadraticTo(w * 0.08f, h * 0.88f, w * 0.18f, h * 0.93f)
        quadraticTo(w * 0.28f, h * 0.90f, w * 0.38f, h)
        lineTo(0f, h)
        close()
    }
    drawPath(leftHill, color = palette.mountainNear)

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
    val roadBg = palette.roadDash.copy(alpha = 0.14f)

    val spine = Path().apply {
        moveTo(cx, h * 0.165f)
        lineTo(cx, h * 0.785f)
    }
    drawPath(spine, color = roadBg, style = Stroke(width = 12f))
    drawPath(spine, color = palette.roadDash, style = Stroke(width = 2.4f, pathEffect = mainDash))

    listOf(0.288f, 0.418f, 0.542f).forEach { yFrac ->
        val y = h * yFrac
        drawLine(roadBg, Offset(w * 0.24f, y), Offset(w * 0.76f, y), strokeWidth = 8f)
        drawLine(
            color = palette.roadDash,
            start = Offset(w * 0.24f, y),
            end = Offset(w * 0.76f, y),
            strokeWidth = 1.8f,
            pathEffect = subDash
        )
        drawRect(
            color = palette.roadDash,
            topLeft = Offset(cx - 3.5f, y - 3.5f),
            size = Size(7f, 7f)
        )
    }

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

    drawLine(palette.wallStroke, Offset(insetX, wallTop), Offset(cx - gateHalfW, wallTop), 2.0f)
    drawLine(palette.wallStroke, Offset(insetX, wallTop + wallH), Offset(cx - gateHalfW, wallTop + wallH), 2.0f)
    drawLine(palette.wallStroke, Offset(cx + gateHalfW, wallTop), Offset(w - insetX, wallTop), 2.0f)
    drawLine(palette.wallStroke, Offset(cx + gateHalfW, wallTop + wallH), Offset(w - insetX, wallTop + wallH), 2.0f)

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

    val baseTop = wallTop - 10f
    val baseH = wallH + 12f
    drawRect(palette.wallFill, Offset(cx - gateHalfW, baseTop), Size(gateHalfW * 2f, baseH))
    drawRect(palette.wallStroke, Offset(cx - gateHalfW, baseTop), Size(gateHalfW * 2f, baseH), style = Stroke(2.0f))

    val archW = gateHalfW * 0.56f
    val archH = wallH * 0.92f
    drawRect(
        color = palette.wallStroke.copy(alpha = 0.85f),
        topLeft = Offset(cx - archW / 2f, wallTop + wallH - archH),
        size = Size(archW, archH)
    )

    val towerRoof = Path().apply {
        moveTo(cx - gateHalfW * 1.18f, baseTop + 1f)
        quadraticTo(cx - gateHalfW * 0.45f, baseTop - 10f, cx, baseTop - 22f)
        quadraticTo(cx + gateHalfW * 0.45f, baseTop - 10f, cx + gateHalfW * 1.18f, baseTop + 1f)
        close()
    }
    drawPath(towerRoof, color = palette.wallFill)
    drawPath(towerRoof, color = palette.wallStroke, style = Stroke(2.0f, join = StrokeJoin.Miter))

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
    drawPath(northTip, color = palette.sealRed.copy(alpha = 0.28f))
}

private fun DrawScope.drawOrnateCornerFretworkFrame(palette: MapPalette) {
    val w = size.width
    val h = size.height
    val outerStroke = 1.6.dp.toPx()
    val half = outerStroke / 2f
    val inset = 5.dp.toPx()
    val rPx = JadeCardCornerRadius.toPx().coerceAtMost(size.minDimension * 0.35f)
    val innerR = (rPx - inset * 0.55f).coerceAtLeast(0f)

    // Rounded outer scroll border
    drawRoundRect(
        color = palette.frameOuter,
        topLeft = Offset(half, half),
        size = Size((w - outerStroke).coerceAtLeast(0f), (h - outerStroke).coerceAtLeast(0f)),
        cornerRadius = CornerRadius(rPx, rPx),
        style = Stroke(outerStroke)
    )
    // Inner antique brass hairline
    drawRoundRect(
        color = palette.frameInner,
        topLeft = Offset(inset, inset),
        size = Size((w - inset * 2f).coerceAtLeast(0f), (h - inset * 2f).coerceAtLeast(0f)),
        cornerRadius = CornerRadius(innerR, innerR),
        style = Stroke(0.9.dp.toPx())
    )

    // 4 stepped ancient Hồi Văn (key fret) corner brackets inset cleanly inside rounded corners
    val cl = 14.dp.toPx()
    val hook = cl * 0.38f
    val cw = 1.8.dp.toPx()
    val m = inset + 2.dp.toPx()

    fun drawCorner(ox: Float, oy: Float, dx: Float, dy: Float) {
        val p = Path().apply {
            moveTo(ox + dx * cl, oy)
            lineTo(ox, oy)
            lineTo(ox, oy + dy * cl)
            lineTo(ox + dx * hook, oy + dy * cl)
            lineTo(ox + dx * hook, oy + dy * hook)
            lineTo(ox + dx * cl, oy + dy * hook)
        }
        drawPath(
            path = p,
            color = palette.frameCorner.copy(alpha = 0.78f),
            style = Stroke(width = cw, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )
    }

    drawCorner(m, m, 1f, 1f)
    drawCorner(w - m, m, -1f, 1f)
    drawCorner(m, h - m, 1f, -1f)
    drawCorner(w - m, h - m, -1f, -1f)
}
