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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.model.SubRealm
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import kotlinx.coroutines.delay

/**
 * Bảng Điều Khiển Thử Nghiệm (Debug / Test Panel)
 * - 100% góc cạnh vuông vức 0.dp (RectangleShape)
 * - Có vùng cuộn dọc bên trong
 * - Chạm vùng tối bên ngoài hoặc nút Back để đóng (không có nút Đóng / X)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DebugTestDialog(
    state: GameState,
    onAddCurrency: (Long) -> Unit,
    onSetCurrencyZero: () -> Unit,
    onAddReputation: (Int) -> Unit,
    onRestoreFullVitals: () -> Unit,
    onMakeStarving: () -> Unit,
    onAdvanceTime: (Double, String) -> Unit,
    onSetStage1BaseStatsTen: () -> Unit,
    onMaxBaseStatsToCurrentCap: () -> Unit,
    onUnlockKhaiMach: () -> Unit,
    onSetPhamTranQiBlood: (Double) -> Unit,
    onFillCurrentCultivation: () -> Unit,
    onSetRealm: (MajorRealm, SubRealm) -> Unit,
    onGrantAllItemsPlus10: () -> Unit,
    onMasterHungMartialArts: () -> Unit,
    onResetAllData: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    var confirmResetArmed by remember { mutableStateOf(false) }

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
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .heightIn(max = maxDialogHeight)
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
                        cornerLength = 9.dp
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
                            shape = RectangleShape,
                            border = BorderStroke(0.8.dp, jade.coinGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "DEBUG",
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
                        shape = RectangleShape,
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
                                Text(
                                    text = GameFormulas.formatCurrencyCompact(state.totalCopper),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.coinGold
                                )
                                Text(
                                    text = "Danh Vọng: ${state.reputation} • No: ${state.satiety.toInt()}/100",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontSize = 10.sp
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
                        // 1. TIỀN TỆ & DANH VỌNG
                        DebugSectionBlock(title = "Tiền Tệ & Danh Vọng") {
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
                                        .testTag("debug_add_10_silver")
                                )
                                DebugActionButton(
                                    label = "+10 Vàng",
                                    accentColor = jade.coinGold,
                                    onClick = { onAddCurrency(10_000_000L) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_add_10_gold")
                                )
                                DebugActionButton(
                                    label = "+1.000 Vàng",
                                    accentColor = jade.coinGold,
                                    onClick = { onAddCurrency(1_000_000_000L) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("debug_add_1000_gold")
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
                                    subLabel = "60s",
                                    accentColor = jade.coinGold,
                                    onClick = {
                                        onAdvanceTime(
                                            GameCatalog.SECT_MONTH_COOLDOWN_SEC,
                                            "+1 Kỳ Võ Quán (60s)"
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
                                label = "+10 Tất Cả Nguyên Liệu, Phân Bón & Đan Dược",
                                subLabel = "Gồm Bộ Khai Mạch & Đan Hộ Tâm Thập Tuyệt",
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

                        // 6. ĐẶT LẠI TOÀN BỘ DỮ LIỆU (XÁC NHẬN 2 LẦN)
                        HorizontalDivider(color = jade.statusDanger.copy(alpha = 0.35f))
                        Surface(
                            color = if (confirmResetArmed) {
                                jade.statusDanger.copy(alpha = if (jade.isDark) 0.32f else 0.16f)
                            } else {
                                jade.statusDanger.copy(alpha = if (jade.isDark) 0.18f else 0.08f)
                            },
                            shape = RectangleShape,
                            border = BorderStroke(
                                width = if (confirmResetArmed) 1.4.dp else 1.dp,
                                color = jade.statusDanger
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RectangleShape)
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

@Composable
private fun DebugSectionBlock(
    title: String,
    content: @Composable () -> Unit
) {
    val jade = JadeTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(jade.cardBottom)
            .border(0.8.dp, jade.borderSubtle, RectangleShape)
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
    enabled: Boolean = true
) {
    val jade = JadeTheme.colors
    val bgColor = if (enabled) {
        accentColor.copy(alpha = if (jade.isDark) 0.16f else 0.09f)
    } else {
        jade.progressTrack
    }
    val borderColor = if (enabled) accentColor.copy(alpha = 0.72f) else jade.borderSubtle
    val textColor = if (enabled) MaterialTheme.colorScheme.onSurface else jade.inkMuted

    Surface(
        color = bgColor,
        shape = RectangleShape,
        border = BorderStroke(0.9.dp, borderColor),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RectangleShape)
            .clickable(enabled = true, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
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

    Surface(
        color = bgColor,
        shape = RectangleShape,
        border = BorderStroke(if (selected) 1.2.dp else 0.8.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RectangleShape)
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
