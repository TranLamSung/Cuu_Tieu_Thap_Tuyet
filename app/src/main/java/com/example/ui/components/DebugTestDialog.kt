package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.model.RootStatType
import com.example.model.SubRealm
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlinx.coroutines.delay

/**
 * Bảng Điều Khiển Thử Nghiệm (Debug / Test Panel v2.0)
 * - Đồng bộ hệ bo góc JadeCardShape (8.dp) + ancientDoubleFrame
 * - Có vùng cuộn dọc bên trong
 * - Chạm vùng tối bên ngoài hoặc nút Back để đóng (không có nút Đóng / X)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DebugTestDialog(
    state: GameState,
    onAddCurrency: (Long) -> Unit,
    onSetCurrencyZero: () -> Unit,
    onSetCurrency: (Long) -> Unit,
    onSetContribution: (Double) -> Unit,
    onAddReputation: (Int) -> Unit,
    onSetReputation: (Int) -> Unit,
    onRestoreFullVitals: () -> Unit,
    onMakeStarving: () -> Unit,
    onSetSatiety: (Double) -> Unit,
    onSetHpAndStaminaPercent: (Int) -> Unit,
    onAdvanceTime: (Double, String) -> Unit,
    onSetStage1BaseStatsTen: () -> Unit,
    onMaxBaseStatsToCurrentCap: () -> Unit,
    onSetAllBaseStats: (Double) -> Unit,
    onSetSingleBaseStat: (RootStatType, Double) -> Unit,
    onUnlockKhaiMach: () -> Unit,
    onSetPhamTranQiBlood: (Double) -> Unit,
    onFillCurrentCultivation: () -> Unit,
    onSetRealm: (MajorRealm, SubRealm) -> Unit,
    onGrantAllItemsPlus10: () -> Unit,
    onMasterHungMartialArts: () -> Unit,
    onMaxNinePlotsSoilTen: () -> Unit,
    onUnlockUnifiedSpiritEye: () -> Unit,
    onResetAllData: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    var confirmResetArmed by remember { mutableStateOf(false) }

    val splitCur = remember(state.totalCopper) { GameFormulas.splitCurrency(state.totalCopper) }
    var goldInput by remember(state.totalCopper) { mutableStateOf(splitCur.gold.toString()) }
    var silverInput by remember(state.totalCopper) { mutableStateOf(splitCur.silver.toString()) }
    var copperInput by remember(state.totalCopper) { mutableStateOf(splitCur.copper.toString()) }
    var contribInput by remember(state.sectContribution) { mutableStateOf(state.sectContribution.toInt().toString()) }
    var repInput by remember(state.reputation) { mutableStateOf(state.reputation.toString()) }
    var satietyInput by remember(state.satiety) { mutableStateOf(state.satiety.toInt().toString()) }
    var vitalsPctInput by remember { mutableStateOf("100") }
    var allStatsInput by remember(state.baseStats) {
        mutableStateOf(GameFormulas.formatStatValue(state.baseStats.lucDao))
    }
    var selectedRootStat by remember { mutableStateOf(RootStatType.LUC_DAO) }
    var singleStatInput by remember(selectedRootStat, state.baseStats) {
        val cur = when (selectedRootStat) {
            RootStatType.LUC_DAO -> state.baseStats.lucDao
            RootStatType.THAN_PHAP -> state.baseStats.thanPhap
            RootStatType.THE_PHACH -> state.baseStats.thePhach
            RootStatType.NGO_TINH -> state.baseStats.ngoTinh
            RootStatType.CAN_CO -> state.baseStats.canCo
        }
        mutableStateOf(GameFormulas.formatStatValue(cur))
    }

    LaunchedEffect(confirmResetArmed) {
        if (confirmResetArmed) {
            delay(4_500L)
            confirmResetArmed = false
        }
    }

    val calendar = remember(state.inGameElapsedDays, state.majorRealm, state.startingAge) {
        GameFormulas.calendarInfo(state)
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
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxDialogHeight = (maxHeight - 24.dp).coerceAtLeast(320.dp)

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 430.dp)
                    .heightIn(max = maxDialogHeight)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright.copy(alpha = 0.85f),
                        innerColor = jade.borderSubtle,
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.2.dp,
                        inset = 3.5.dp,
                        cornerLength = 9.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("debug_test_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header cố định trong popup
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = null,
                                tint = jade.coinGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Bảng Điều Khiển Thử Nghiệm",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            color = jade.coinGold.copy(alpha = if (jade.isDark) 0.18f else 0.12f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.8.dp, jade.coinGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "DEBUG v2.0",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = jade.coinGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Dải tóm tắt trạng thái nhanh để theo dõi trực tiếp khi bấm
                    Surface(
                        color = jade.softSky.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, jade.borderSubtle)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (state.isDeceased) "${state.fullRealmTitle} (Tọa Hóa)" else state.fullRealmTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (state.isDeceased) jade.statusDanger else jade.accentText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Năm ${calendar.year} • Th${calendar.month} • Ng${calendar.day} (Thọ ${calendar.ageYears}/${calendar.lifespanYears})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontSize = 10.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InlineCurrencyWithIcons(
                                    totalCopper = state.totalCopper,
                                    textColor = jade.coinGold,
                                    iconSize = 11.5.dp,
                                    fontSize = 11f
                                )
                                Text(
                                    text = "Cống Hiến: ${GameFormulas.formatCompactInt(state.sectContribution)} • DV: ${GameFormulas.formatCompactInt(state.reputation.toDouble())} • No: ${state.satiety.toInt()}/100",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontSize = 9.5.sp
                                    ),
                                    color = if (state.isStarving) jade.statusDanger else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = jade.borderSubtle)

                    // Vùng cuộn dọc chứa toàn bộ nhóm chức năng thử nghiệm
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. TIỀN TỆ, CỐNG HIẾN & DANH VỌNG
                        DebugSectionBlock(title = "Tiền Tệ, Cống Hiến & Danh Vọng") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "+10 Bạc",
                                    accentColor = jade.coinSilver,
                                    onClick = { onAddCurrency(10_000L) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_add_10_silver"),
                                    customContent = { textColor ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "+10",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = WuxiaMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = textColor
                                            )
                                            SilverIngotIcon(size = 13.dp)
                                        }
                                    }
                                )
                                DebugActionButton(
                                    label = "+10 Vàng",
                                    accentColor = jade.coinGold,
                                    onClick = { onAddCurrency(10_000_000L) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_add_10_gold"),
                                    customContent = { textColor ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "+10",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = WuxiaMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = textColor
                                            )
                                            GoldIngotIcon(size = 13.dp)
                                        }
                                    }
                                )
                                DebugActionButton(
                                    label = "+1.000 Vàng",
                                    accentColor = jade.coinGold,
                                    onClick = { onAddCurrency(1_000_000_000L) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_add_1000_gold"),
                                    customContent = { textColor ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "+1.000",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = WuxiaMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = textColor
                                            )
                                            GoldIngotIcon(size = 13.dp)
                                        }
                                    }
                                )
                            }
                            // Đặt chính xác Vàng / Bạc / Đồng
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DebugNumberField(
                                    value = goldInput,
                                    onValueChange = { goldInput = it.filter(Char::isDigit).take(9) },
                                    label = "Vàng",
                                    isDecimal = false,
                                    labelIcon = { GoldIngotIcon(size = 12.dp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_input_gold")
                                )
                                DebugNumberField(
                                    value = silverInput,
                                    onValueChange = { silverInput = it.filter(Char::isDigit).take(3) },
                                    label = "Bạc",
                                    isDecimal = false,
                                    labelIcon = { SilverIngotIcon(size = 12.dp) },
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .testTag("debug_input_silver")
                                )
                                DebugNumberField(
                                    value = copperInput,
                                    onValueChange = { copperInput = it.filter(Char::isDigit).take(3) },
                                    label = "Đồng",
                                    isDecimal = false,
                                    labelIcon = { CopperCoinIcon(size = 11.5.dp) },
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .testTag("debug_input_copper")
                                )
                                DebugActionButton(
                                    label = "Đặt Tiền",
                                    accentColor = jade.coinGold,
                                    onClick = {
                                        val g = goldInput.toLongOrNull() ?: 0L
                                        val s = (silverInput.toLongOrNull() ?: 0L).coerceIn(0L, 999L)
                                        val c = (copperInput.toLongOrNull() ?: 0L).coerceIn(0L, 999L)
                                        onSetCurrency(g * 1_000_000L + s * 1_000L + c)
                                    },
                                    modifier = Modifier
                                        .width(74.dp)
                                        .testTag("debug_set_currency_button")
                                )
                            }

                            // Đặt Cống Hiến & Danh Vọng tùy chỉnh
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DebugNumberField(
                                    value = contribInput,
                                    onValueChange = { contribInput = it.filter(Char::isDigit).take(7) },
                                    label = "Cống Hiến",
                                    isDecimal = false,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_input_contrib")
                                )
                                DebugActionButton(
                                    label = "Đặt CH",
                                    accentColor = jade.accentText,
                                    onClick = {
                                        val v = contribInput.toDoubleOrNull() ?: 0.0
                                        onSetContribution(v)
                                    },
                                    modifier = Modifier
                                        .width(66.dp)
                                        .testTag("debug_set_contrib_button")
                                )
                                DebugNumberField(
                                    value = repInput,
                                    onValueChange = { repInput = it.filter(Char::isDigit).take(7) },
                                    label = "Danh Vọng",
                                    isDecimal = false,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_input_rep")
                                )
                                DebugActionButton(
                                    label = "Đặt DV",
                                    accentColor = jade.accentText,
                                    onClick = {
                                        val v = repInput.toIntOrNull() ?: 0
                                        onSetReputation(v)
                                    },
                                    modifier = Modifier
                                        .width(66.dp)
                                        .testTag("debug_set_rep_button")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "+500 Danh Vọng",
                                    accentColor = jade.accentText,
                                    onClick = { onAddReputation(500) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_add_500_rep")
                                )
                                DebugActionButton(
                                    label = "+3.000 Danh Vọng",
                                    accentColor = jade.accentText,
                                    onClick = { onAddReputation(3_000) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_add_3000_rep")
                                )
                            }
                            DebugActionButton(
                                label = "Đặt Tiền = 0 (Test Nợ Học Phí Võ Quán)",
                                accentColor = jade.statusDanger,
                                onClick = onSetCurrencyZero,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("debug_zero_currency")
                            )
                        }

                        // 2. SINH TỒN & THỜI GIAN
                        DebugSectionBlock(title = "Sinh Tồn & Thời Gian") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "Hồi Đầy HP / TL / No",
                                    accentColor = jade.statusSuccess,
                                    onClick = onRestoreFullVitals,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_full_vitals")
                                )
                                DebugActionButton(
                                    label = "Làm Đói (No = 0)",
                                    accentColor = jade.statusDanger,
                                    onClick = onMakeStarving,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_make_starving")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DebugNumberField(
                                    value = satietyInput,
                                    onValueChange = { satietyInput = it.filter(Char::isDigit).take(3) },
                                    label = "Độ No (0-100)",
                                    isDecimal = false,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_input_satiety")
                                )
                                DebugActionButton(
                                    label = "Đặt No",
                                    accentColor = jade.statusSuccess,
                                    onClick = {
                                        val v = (satietyInput.toDoubleOrNull() ?: 100.0).coerceIn(0.0, 100.0)
                                        onSetSatiety(v)
                                    },
                                    modifier = Modifier
                                        .width(68.dp)
                                        .testTag("debug_set_satiety_button")
                                )
                                DebugNumberField(
                                    value = vitalsPctInput,
                                    onValueChange = { vitalsPctInput = it.filter(Char::isDigit).take(3) },
                                    label = "HP/TL %",
                                    isDecimal = false,
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .testTag("debug_input_vitals_pct")
                                )
                                DebugActionButton(
                                    label = "Đặt %",
                                    accentColor = jade.accentText,
                                    onClick = {
                                        val p = (vitalsPctInput.toIntOrNull() ?: 100).coerceIn(1, 100)
                                        onSetHpAndStaminaPercent(p)
                                    },
                                    modifier = Modifier
                                        .width(64.dp)
                                        .testTag("debug_set_vitals_pct_button")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "HP/TL 25%",
                                    accentColor = jade.statusDanger,
                                    onClick = { onSetHpAndStaminaPercent(25) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_vitals_25")
                                )
                                DebugActionButton(
                                    label = "HP/TL 50%",
                                    accentColor = jade.coinGold,
                                    onClick = { onSetHpAndStaminaPercent(50) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_vitals_50")
                                )
                                DebugActionButton(
                                    label = "HP/TL 100%",
                                    accentColor = jade.statusSuccess,
                                    onClick = { onSetHpAndStaminaPercent(100) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_vitals_100")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "Tua +1 Ngày",
                                    subLabel = "24s",
                                    accentColor = jade.accentText,
                                    onClick = {
                                        onAdvanceTime(GameCatalog.REAL_SECONDS_PER_GAME_DAY, "+1 Ngày")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_advance_1_day")
                                )
                                DebugActionButton(
                                    label = "+1 Tháng",
                                    subLabel = "30 ngày",
                                    accentColor = jade.accentText,
                                    onClick = {
                                        onAdvanceTime(
                                            GameCatalog.DAYS_PER_MONTH * GameCatalog.REAL_SECONDS_PER_GAME_DAY,
                                            "+1 Tháng (30 ngày)"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_advance_1_month")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "+1 Năm",
                                    subLabel = "360 ngày",
                                    accentColor = jade.coinGold,
                                    onClick = {
                                        onAdvanceTime(
                                            GameCatalog.DAYS_PER_YEAR * GameCatalog.REAL_SECONDS_PER_GAME_DAY,
                                            "+1 Năm (360 ngày)"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_advance_1_year")
                                )
                                DebugActionButton(
                                    label = "+1 Kỳ Võ Quán",
                                    subLabel = "90s",
                                    accentColor = jade.coinGold,
                                    onClick = {
                                        onAdvanceTime(
                                            GameCatalog.SECT_MONTH_COOLDOWN_SEC,
                                            "+1 Kỳ Võ Quán (90s)"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_advance_1_sect_cycle")
                                )
                            }
                        }

                        // 3. NGŨ ĐẠI CĂN CỐT & KHAI MẠCH
                        DebugSectionBlock(title = "Ngũ Đại Căn Cốt & Khai Mạch") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "Căn Cốt 10/10",
                                    subLabel = "Phàm Nhân",
                                    accentColor = jade.accentText,
                                    onClick = onSetStage1BaseStatsTen,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_stats_10")
                                )
                                DebugActionButton(
                                    label = "Max Căn Cốt",
                                    subLabel = "Trần ${GameFormulas.formatStatValue(GameFormulas.computeStats(state).statCap)}",
                                    accentColor = jade.coinGold,
                                    onClick = onMaxBaseStatsToCurrentCap,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_stats_max_cap")
                                )
                            }
                            // Chỉnh cả 5 chỉ số gốc (Double)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DebugNumberField(
                                    value = allStatsInput,
                                    onValueChange = { allStatsInput = filterDecimalInput(it) },
                                    label = "Đặt cả 5 Căn Cốt (Double)",
                                    isDecimal = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_input_all_stats")
                                )
                                DebugActionButton(
                                    label = "Đặt Cả 5",
                                    accentColor = jade.coinGold,
                                    onClick = {
                                        val v = allStatsInput.toDoubleOrNull() ?: return@DebugActionButton
                                        onSetAllBaseStats(v)
                                    },
                                    modifier = Modifier
                                        .width(86.dp)
                                        .testTag("debug_set_all_stats_button")
                                )
                            }

                            // Chỉnh từng chỉ số riêng lẻ
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                RootStatType.entries.forEach { statType ->
                                    DebugSelectorChip(
                                        label = statType.displayName,
                                        selected = selectedRootStat == statType,
                                        accentColor = jade.accentText,
                                        onClick = { selectedRootStat = statType },
                                        modifier = Modifier.testTag("debug_select_stat_${statType.name}")
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DebugNumberField(
                                    value = singleStatInput,
                                    onValueChange = { singleStatInput = filterDecimalInput(it) },
                                    label = "${selectedRootStat.displayName} (Double)",
                                    isDecimal = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_input_single_stat")
                                )
                                DebugActionButton(
                                    label = "Đặt Chỉ Số",
                                    accentColor = jade.accentText,
                                    onClick = {
                                        val v = singleStatInput.toDoubleOrNull() ?: return@DebugActionButton
                                        onSetSingleBaseStat(selectedRootStat, v)
                                    },
                                    modifier = Modifier
                                        .width(86.dp)
                                        .testTag("debug_set_single_stat_button")
                                )
                            }

                            DebugActionButton(
                                label = "Mở Khóa Khai Mạch (Mở Thanh Khí Huyết Phàm Trần)",
                                accentColor = jade.statusSuccess,
                                onClick = onUnlockKhaiMach,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("debug_unlock_khai_mach")
                            )
                        }

                        // 4. CẢNH GIỚI & TU VI
                        DebugSectionBlock(title = "Cảnh Giới & Tu Vi") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "Nén Khí Huyết = 100",
                                    accentColor = jade.accentText,
                                    enabled = state.majorRealm == MajorRealm.PHAM_TRAN,
                                    onClick = { onSetPhamTranQiBlood(100.0) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_qi_100")
                                )
                                DebugActionButton(
                                    label = "Nén Khí Huyết = 999",
                                    accentColor = jade.coinGold,
                                    enabled = state.majorRealm == MajorRealm.PHAM_TRAN,
                                    onClick = { onSetPhamTranQiBlood(999.0) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_qi_999")
                                )
                            }
                            DebugActionButton(
                                label = "Đầy Thanh Tu Vi Hiện Tại (Sẵn Sàng Đột Phá)",
                                accentColor = jade.statusSuccess,
                                onClick = onFillCurrentCultivation,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("debug_fill_cultivation")
                            )

                            Text(
                                text = "Chuyển Nhanh Đại Cảnh Giới:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                MajorRealm.entries.forEach { realm ->
                                    val selected = state.majorRealm == realm
                                    DebugSelectorChip(
                                        label = realm.displayName,
                                        selected = selected,
                                        accentColor = if (realm == MajorRealm.TIEN_THIEN) jade.coinGold else jade.accentText,
                                        onClick = {
                                            val nextSub = if (realm == MajorRealm.PHAM_TRAN) SubRealm.TRONG_1 else state.subRealm
                                            onSetRealm(realm, nextSub)
                                        },
                                        modifier = Modifier.testTag("debug_major_${realm.name}")
                                    )
                                }
                            }

                            Text(
                                text = "Chuyển Nhanh Tiểu Cảnh Giới:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                SubRealm.entries.forEach { sub ->
                                    val isPhamTran = state.majorRealm == MajorRealm.PHAM_TRAN
                                    val selected = !isPhamTran && state.subRealm == sub
                                    val chipAccent = if (sub == SubRealm.TRONG_10) jade.coinGold else jade.accentText
                                    DebugSelectorChip(
                                        label = sub.shortLabel,
                                        selected = selected,
                                        enabled = !isPhamTran,
                                        accentColor = chipAccent,
                                        onClick = { onSetRealm(state.majorRealm, sub) },
                                        modifier = Modifier.testTag("debug_sub_${sub.name}")
                                    )
                                }
                            }
                        }

                        // 5. VẬT PHẨM & BÍ TỊCH
                        DebugSectionBlock(title = "Vật Phẩm & Bí Tịch") {
                            DebugActionButton(
                                label = "+10 Tất Cả Nguyên Liệu, Phôi & Đan Dược",
                                subLabel = "Gồm Khoáng/Phôi, Hạt Giống, Khai Mạch & Đan Thập Tuyệt",
                                accentColor = jade.coinGold,
                                onClick = onGrantAllItemsPlus10,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("debug_grant_all_items")
                            )
                            DebugActionButton(
                                label = "Viên Mãn (Cấp 10) Bí Tịch Đang Treo",
                                accentColor = jade.accentText,
                                onClick = onMasterHungMartialArts,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("debug_master_hung_manuals")
                            )
                        }

                        // 6. LINH ĐIỀN 9 Ô & CỬU ĐIỀN QUY NHẤT
                        DebugSectionBlock(title = "Linh Điền 9 Ô & Cửu Điền Quy Nhất") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DebugActionButton(
                                    label = "Mở 9 Ô Đất Cấp 10",
                                    subLabel = "3×3 Tối Đa",
                                    accentColor = jade.statusSuccess,
                                    onClick = onMaxNinePlotsSoilTen,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_farm_max_9")
                                )
                                DebugActionButton(
                                    label = "Cửu Điền Quy Nhất",
                                    subLabel = "Đại Linh Nhãn x3 / x9",
                                    accentColor = jade.coinGold,
                                    onClick = onUnlockUnifiedSpiritEye,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_farm_unify")
                                )
                            }
                        }

                        // 7. ĐẶT LẠI TOÀN BỘ DỮ LIỆU (XÁC NHẬN 2 LẦN)
                        HorizontalDivider(color = jade.statusDanger.copy(alpha = 0.35f))
                            val resetShape = RoundedCornerShape(6.dp)
                            Surface(
                                color = if (confirmResetArmed) {
                                    jade.statusDanger.copy(alpha = if (jade.isDark) 0.32f else 0.16f)
                                } else {
                                    jade.statusDanger.copy(alpha = if (jade.isDark) 0.18f else 0.08f)
                                },
                                shape = resetShape,
                                border = BorderStroke(
                                    width = if (confirmResetArmed) 1.4.dp else 1.dp,
                                    color = jade.statusDanger
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(resetShape)
                                .clickable {
                                    if (!confirmResetArmed) {
                                        confirmResetArmed = true
                                    } else {
                                        confirmResetArmed = false
                                        onResetAllData()
                                    }
                                }
                                .testTag("debug_reset_all_data_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (confirmResetArmed) Icons.Filled.Warning else Icons.Filled.DeleteForever,
                                    contentDescription = null,
                                    tint = jade.statusDanger,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (confirmResetArmed) {
                                        "Chạm lần nữa để xác nhận xóa toàn bộ save"
                                    } else {
                                        "Đặt Lại Toàn Bộ Dữ Liệu (Chơi Lại Từ Đầu)"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = jade.statusDanger,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun filterDecimalInput(raw: String): String {
    var dotSeen = false
    val sb = StringBuilder()
    for (ch in raw) {
        when {
            ch.isDigit() -> sb.append(ch)
            (ch == '.' || ch == ',') && !dotSeen -> {
                dotSeen = true
                sb.append('.')
            }
        }
        if (sb.length >= 13) break
    }
    return sb.toString()
}

@Composable
private fun DebugNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isDecimal: Boolean,
    modifier: Modifier = Modifier,
    labelIcon: (@Composable () -> Unit)? = null
) {
    val jade = JadeTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.65f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = label }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.Center
        ) {
            if (labelIcon != null) {
                Box(
                    modifier = Modifier.height(13.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    labelIcon()
                }
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = jade.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(2.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                if (value.isEmpty()) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontSize = 12.sp
                        ),
                        color = jade.inkMuted.copy(alpha = 0.6f)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(jade.accentText),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DebugSectionBlock(
    title: String,
    content: @Composable () -> Unit
) {
    val jade = JadeTheme.colors
    val blockShape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(blockShape)
            .background(jade.cardBottom)
            .border(0.8.dp, jade.borderSubtle, blockShape)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SectionHeader(title = title)
        content()
    }
}

@Composable
private fun DebugActionButton(
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    enabled: Boolean = true,
    customContent: (@Composable ColumnScope.(Color) -> Unit)? = null
) {
    val jade = JadeTheme.colors
    val bgColor = if (enabled) {
        accentColor.copy(alpha = if (jade.isDark) 0.16f else 0.09f)
    } else {
        jade.progressTrack
    }
    val borderColor = if (enabled) accentColor.copy(alpha = 0.72f) else jade.borderSubtle
    val textColor = if (enabled) MaterialTheme.colorScheme.onSurface else jade.inkMuted

    val btnShape = RoundedCornerShape(6.dp)
    Surface(
        color = bgColor,
        shape = btnShape,
        border = BorderStroke(0.9.dp, borderColor),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(btnShape)
            .semantics { contentDescription = label }
            .clickable(enabled = true, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (customContent != null) {
                customContent(textColor)
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (subLabel != null) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = WuxiaMonoFamily,
                        fontSize = 9.5.sp
                    ),
                    color = if (enabled) accentColor else jade.inkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DebugSelectorChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val jade = JadeTheme.colors
    val bgColor = when {
        !enabled -> jade.progressTrack
        selected -> accentColor.copy(alpha = if (jade.isDark) 0.28f else 0.18f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        !enabled -> jade.borderSubtle
        selected -> accentColor
        else -> jade.borderSubtle
    }
    val textColor = when {
        !enabled -> jade.inkMuted
        selected -> accentColor
        else -> MaterialTheme.colorScheme.onSurface
    }

    val chipShape = RoundedCornerShape(5.dp)
    Surface(
        color = bgColor,
        shape = chipShape,
        border = BorderStroke(if (selected) 1.2.dp else 0.8.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(chipShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}
