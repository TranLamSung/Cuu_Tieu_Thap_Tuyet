package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.model.ComputedStats
import com.example.model.CourtyardActivity
import com.example.model.ExpeditionAreaDef
import com.example.model.ExpeditionDropKind
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.ricePaperGrain
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily
import kotlin.math.roundToInt

/**
 * Popup Lịch Luyện & Thí Luyện (Mục 2.10):
 * - Đồng bộ hệ bo góc JadeCardShape (8.dp) + ancientDoubleFrame.
 * - Đóng bằng chạm vùng tối bên ngoài hoặc nút Back (không đặt nút Đóng / X).
 * - Hiển thị Chỉ Số Chiến Đấu, tiến độ vòng lặp 15s, chiến báo gần nhất và 7 khu vực thí luyện.
 */
@Composable
fun ExpeditionDialog(
    state: GameState,
    stats: ComputedStats,
    lastReport: GameFormulas.ExpeditionReport?,
    onStartExpedition: (areaId: String, autoLoop: Boolean) -> Unit,
    onStopExpedition: () -> Unit,
    onToggleAutoExpedition: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val combat = stats.combatStats
    val activeExp = state.activeExpedition
    val activeArea = activeExp?.let { GameCatalog.expeditionAreaById(it.areaId) }
    val isRestingForExp = activeArea != null &&
        state.courtyardActivity == CourtyardActivity.RESTING_ON_BED &&
        state.suspendedActivityForRest == "EXPEDITION:${activeArea.id}"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val listMaxH = if (maxHeight != Dp.Infinity) {
                (maxHeight - 136.dp).coerceIn(180.dp, 560.dp)
            } else {
                440.dp
            }

            // Lớp nền tối tách biệt (không bọc Surface để tránh clickable gộp semantics con)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.64f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .testTag("expedition_dialog_scrim")
            )

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 18.dp)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .shadow(12.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.92f),
                        innerColor = jade.borderBright.copy(alpha = 0.28f),
                        cornerAccentColor = jade.cinnabar,
                        outerWidth = 1.25.dp,
                        inset = 3.dp,
                        cornerLength = 9.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("expedition_dialog_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. Tiêu đề ghim cố định + Danh Vọng + Vitals nhanh (tắt bằng chạm vùng tối bên ngoài)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val emblemShape = RoundedCornerShape(6.dp)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(emblemShape)
                                    .background(jade.cinnabar.copy(alpha = 0.14f))
                                    .border(0.9.dp, jade.cinnabar.copy(alpha = 0.55f), emblemShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MilitaryTech,
                                    contentDescription = null,
                                    tint = jade.cinnabar,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.title_expedition),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.fullRealmTitle} • HP ${GameFormulas.formatCompactInt(state.hp)}/${GameFormulas.formatCompactInt(stats.maxHp)} • TL ${GameFormulas.formatCompactInt(state.stamina)}/${GameFormulas.formatCompactInt(stats.maxStamina)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontSize = 9.5.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = jade.inkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            color = jade.brassGold.copy(alpha = if (jade.isDark) 0.18f else 0.14f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.9.dp, jade.brassGold.copy(alpha = 0.78f))
                        ) {
                            Text(
                                text = "Danh Vọng: ${GameFormulas.formatCompactInt(state.reputation.toDouble())}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = jade.coinGold,
                                modifier = Modifier
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                                    .testTag("expedition_reputation_badge")
                            )
                        }
                    }

                    // 2. Nội dung cuộn bên trong Popup (Chỉ Số Chiến Đấu, Tiến Trình 15s, Chiến Báo, 7 Khu Vực)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = listMaxH)
                            .testTag("expedition_areas_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "combat_stats") {
                            Surface(
                                color = jade.cardElevated,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("expedition_combat_stats_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "CHỈ SỐ CHIẾN ĐẤU",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaDisplayFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                letterSpacing = 0.4.sp
                                            ),
                                            color = jade.accentText
                                        )
                                        Text(
                                            text = "Bạo 1.75x • Né ≤45% • Bạo ≤50%",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontSize = 9.sp
                                            ),
                                            color = jade.inkMuted
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        CombatStatCell(
                                            label = "Công (ATK)",
                                            value = GameFormulas.formatStatValue(combat.atk),
                                            accent = jade.cinnabar,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CombatStatCell(
                                            label = "Thủ (DEF)",
                                            value = GameFormulas.formatStatValue(combat.def),
                                            accent = jade.accentText,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CombatStatCell(
                                            label = "Sinh Lực",
                                            value = GameFormulas.formatStatValue(combat.maxHp),
                                            accent = jade.hpEnd,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        CombatStatCell(
                                            label = "Tốc (SPD)",
                                            value = GameFormulas.formatStatValue(combat.spd),
                                            accent = jade.staminaEnd,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CombatStatCell(
                                            label = "Né Tránh",
                                            value = "${GameFormulas.formatDecimal(combat.dodgeVsEqualPct, 1)}%",
                                            accent = jade.staminaStart,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CombatStatCell(
                                            label = "Bạo / Kháng",
                                            value = "${GameFormulas.formatDecimal(combat.critVsZeroAntiCritPct, 0)}% / ${GameFormulas.formatStatValue(combat.antiCritScore)}",
                                            accent = jade.coinGold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (combat.atk <= 0.0) {
                                        Text(
                                            text = "Cần tu luyện ít nhất 1 Công Pháp lên Viên Mãn mới có Công Kích (ATK).",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = jade.cinnabar
                                        )
                                    }
                                }
                            }
                        }

                        if (activeArea != null) {
                            item(key = "active_expedition") {
                                val progress = (activeExp.elapsedSeconds / GameCatalog.EXPEDITION_DURATION_SEC).toFloat().coerceIn(0f, 1f)
                                Surface(
                                    color = if (isRestingForExp) {
                                        jade.statusGold.copy(alpha = if (jade.isDark) 0.14f else 0.10f)
                                    } else {
                                        jade.softSky.copy(alpha = 0.65f)
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isRestingForExp) jade.statusGold.copy(alpha = 0.8f) else jade.accentText.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("expedition_active_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isRestingForExp) {
                                                        "Đang nghỉ Giường hồi sức (${activeArea.name})"
                                                    } else {
                                                        "Đang thí luyện: ${activeArea.name}"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = WuxiaDisplayFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (isRestingForExp) {
                                                        "Tự xuất chiến lại khi TL ≥ 90 & HP ≥ 80% • Thắng ${activeExp.battlesWon}/${activeExp.battlesCompleted} trận"
                                                    } else {
                                                        "Đối thủ: ${activeArea.enemyName} • Thắng ${activeExp.battlesWon}/${activeExp.battlesCompleted} trận"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = WuxiaMonoFamily,
                                                        fontSize = 9.5.sp,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = jade.inkMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            val autoToggleShape = RoundedCornerShape(5.dp)
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(autoToggleShape)
                                                    .background(
                                                        if (state.isAutoExpedition) jade.pineNavSurface else jade.cardBottom,
                                                        autoToggleShape
                                                    )
                                                    .border(
                                                        0.9.dp,
                                                        if (state.isAutoExpedition) jade.brassGold else jade.borderSubtle,
                                                        autoToggleShape
                                                    )
                                                    .clickable { onToggleAutoExpedition(!state.isAutoExpedition) }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                                    .testTag("expedition_auto_toggle"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.AutoMode,
                                                        contentDescription = null,
                                                        tint = if (state.isAutoExpedition) Color(0xFFFAF6EC) else jade.inkMuted,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = if (state.isAutoExpedition) "Tự Lặp: Bật" else "1 Trận",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = WuxiaMonoFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.5.sp
                                                        ),
                                                        color = if (state.isAutoExpedition) Color(0xFFFAF6EC) else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }

                                        SquareExpeditionProgressBar(
                                            progress = if (isRestingForExp) {
                                                (state.hp / (stats.maxHp * GameCatalog.EXPEDITION_RESUME_HP_THRESHOLD)).toFloat().coerceIn(0f, 1f)
                                            } else progress,
                                            label = if (isRestingForExp) {
                                                "Hồi HP ${((state.hp / stats.maxHp.coerceAtLeast(1.0)) * 100.0).roundToInt()}%/80% • TL ${GameFormulas.formatCompactInt(state.stamina)}/${GameFormulas.formatCompactInt(stats.maxStamina)}"
                                            } else {
                                                "Giao chiến ${GameFormulas.formatDecimal(activeExp.elapsedSeconds, 1)}s / ${GameCatalog.EXPEDITION_DURATION_SEC.toInt()}s"
                                            },
                                            fillStart = if (isRestingForExp) jade.statusGold else jade.cinnabar,
                                            fillEnd = jade.brassGold
                                        )

                                        OutlinedButton(
                                            onClick = onStopExpedition,
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, jade.statusDanger.copy(alpha = 0.78f)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = jade.statusDanger
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("expedition_stop_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Stop,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Thu Binh Ngừng Lịch Luyện",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (lastReport != null) {
                            item(key = "last_report") {
                                val reportColor = if (lastReport.won) jade.statusSuccess else jade.statusDanger
                                Surface(
                                    color = reportColor.copy(alpha = if (jade.isDark) 0.14f else 0.08f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(0.85.dp, reportColor.copy(alpha = 0.60f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("expedition_last_report_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        val resultTag = if (lastReport.won) "Chiến Thắng" else "Bất Lợi"
                                        Text(
                                            text = "$resultTag • ${lastReport.enemyName} (-${GameFormulas.formatCompactInt(lastReport.hpLost)} HP${if (lastReport.reputationGained > 0) ", +${GameFormulas.formatCompactInt(lastReport.reputationGained.toDouble())} DV" else ""})",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = WuxiaMonoFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = reportColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val lootLine = buildString {
                                            if (lastReport.dropLabels.isNotEmpty()) {
                                                append("Chiến lợi phẩm: ")
                                                append(lastReport.dropLabels.joinToString(", "))
                                            } else if (lastReport.won) {
                                                append("Chưa rơi thêm bảo vật ở trận này.")
                                            }
                                            if (lastReport.autoHealedPill != null) {
                                                if (isNotEmpty()) append(" • ")
                                                append("Tự uống ${lastReport.autoHealedPill}")
                                            }
                                        }
                                        if (lootLine.isNotEmpty()) {
                                            Text(
                                                text = lootLine,
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(GameCatalog.expeditionAreas, key = { it.id }) { area ->
                            val unlocked = GameFormulas.canUnlockExpeditionArea(state, area)
                            val isCurrentArea = activeArea?.id == area.id
                            ExpeditionAreaCard(
                                area = area,
                                unlocked = unlocked,
                                isActiveArea = isCurrentArea,
                                isAutoLoop = state.isAutoExpedition && isCurrentArea,
                                playerThanPhap = stats.total.thanPhap,
                                playerNgoTinh = stats.total.ngoTinh,
                                onStartOnce = { onStartExpedition(area.id, false) },
                                onStartAuto = { onStartExpedition(area.id, true) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CombatStatCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    val cellShape = RoundedCornerShape(5.dp)
    Column(
        modifier = modifier
            .clip(cellShape)
            .background(jade.cardBottom, cellShape)
            .border(0.75.dp, jade.borderSubtle, cellShape)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.8.sp),
            color = jade.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                fontFeatureSettings = "tnum"
            ),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SquareExpeditionProgressBar(
    progress: Float,
    label: String,
    fillStart: Color,
    fillEnd: Color
) {
    val jade = JadeTheme.colors
    val clamped = progress.coerceIn(0f, 1f)
    val barShape = RoundedCornerShape(4.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
            .clip(barShape)
            .background(jade.progressTrack, barShape)
            .border(0.9.dp, fillStart.copy(alpha = 0.65f), barShape),
        contentAlignment = Alignment.CenterStart
    ) {
        if (clamped > 0.002f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(fillStart, fillEnd)), barShape)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                fontFeatureSettings = "tnum"
            ),
            color = if (clamped > 0.45f) Color(0xFFFFFDF9) else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 6.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpeditionAreaCard(
    area: ExpeditionAreaDef,
    unlocked: Boolean,
    isActiveArea: Boolean,
    isAutoLoop: Boolean,
    playerThanPhap: Double,
    playerNgoTinh: Double,
    onStartOnce: () -> Unit,
    onStartAuto: () -> Unit
) {
    val jade = JadeTheme.colors
    val borderColor = when {
        isActiveArea -> jade.cinnabar
        unlocked -> jade.brassGold.copy(alpha = 0.70f)
        else -> jade.borderSubtle
    }
    val dodgeVsEnemy = GameFormulas.playerDodgeChance(playerThanPhap, area.enemySpd) * 100.0
    val critVsEnemy = GameFormulas.playerCritChance(playerNgoTinh, area.enemyAntiCrit) * 100.0

    Surface(
        color = jade.cardElevated,
        shape = JadeCardShape,
        border = BorderStroke(if (isActiveArea) 1.25.dp else 0.9.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expedition_area_${area.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Header row: Name + Unlock status + Stamina / Rep
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (unlocked) jade.statusSuccess else jade.inkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = area.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = WuxiaDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = if (unlocked) MaterialTheme.colorScheme.onSurface else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val badgeShape = RoundedCornerShape(4.dp)
                Box(
                    modifier = Modifier
                        .clip(badgeShape)
                        .background(
                            if (unlocked) jade.accentText.copy(alpha = 0.12f) else jade.progressTrack,
                            badgeShape
                        )
                        .border(
                            0.75.dp,
                            if (unlocked) jade.accentText.copy(alpha = 0.45f) else jade.borderSubtle,
                            badgeShape
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (unlocked) "${area.minRealm.displayName}+" else "Cần ${area.minRealm.displayName}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = WuxiaMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = if (unlocked) jade.accentText else jade.inkMuted
                    )
                }
            }

            // Monster + Cost/Reward + Effective Dodge/Crit vs enemy
            Text(
                text = "Yêu thú: ${area.enemyName} • HP ${GameFormulas.formatStatValue(area.enemyHp)} • ATK ${GameFormulas.formatStatValue(area.enemyAtk)} • DEF ${GameFormulas.formatStatValue(area.enemyDef)} • SPD ${GameFormulas.formatStatValue(area.enemySpd)}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = 9.5.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "-${GameFormulas.formatCompactInt(area.staminaCost)} TL / 15s • +${GameFormulas.formatCompactInt(area.reputationReward.toDouble())} Danh Vọng • Né ${GameFormulas.formatDecimal(dodgeVsEnemy, 1)}% • Bạo ${GameFormulas.formatDecimal(critVsEnemy, 1)}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = WuxiaMonoFamily,
                    fontSize = 9.3.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = jade.coinGold
            )

            Text(
                text = area.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = jade.inkMuted
            )

            // Drop Table Chips (0.dp RectangleShape)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                area.drops.forEach { drop ->
                    val name = GameFormulas.expeditionDropItemName(drop.itemKind, drop.itemId)
                    val qtyLabel = if (drop.minQty == drop.maxQty) "x${drop.minQty}" else "x${drop.minQty}-${drop.maxQty}"
                    val chancePct = (drop.dropChance * 100.0).roundToInt()
                    val chipAccent = when (drop.itemKind) {
                        ExpeditionDropKind.MATERIAL -> jade.brassGold
                        ExpeditionDropKind.CONSUMABLE -> jade.cinnabar
                        ExpeditionDropKind.RAW_INGREDIENT -> jade.staminaStart
                    }
                    val chipShape = RoundedCornerShape(4.dp)
                    Box(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(chipAccent.copy(alpha = if (jade.isDark) 0.14f else 0.10f), chipShape)
                            .border(0.75.dp, chipAccent.copy(alpha = 0.50f), chipShape)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$name $qtyLabel ($chancePct%)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = WuxiaMonoFamily,
                                fontSize = 8.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Action Buttons (Rounded 6.dp, >= 48.dp touch target)
            val actionBtnShape = RoundedCornerShape(6.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(actionBtnShape)
                        .background(
                            if (unlocked) jade.cardBottom else jade.progressTrack,
                            actionBtnShape
                        )
                        .border(
                            0.95.dp,
                            if (unlocked) jade.accentText.copy(alpha = 0.78f) else jade.borderSubtle,
                            actionBtnShape
                        )
                        .clickable(enabled = unlocked, onClick = onStartOnce)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .semantics { contentDescription = "Thí luyện 1 trận tại ${area.name}" }
                        .testTag("expedition_btn_once_${area.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isActiveArea && !isAutoLoop) "Đang Đánh 1 Trận" else "Thí Luyện 1 Trận",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = if (unlocked) jade.accentText else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(actionBtnShape)
                        .background(
                            when {
                                !unlocked -> jade.progressTrack
                                isAutoLoop -> jade.cinnabar
                                else -> jade.pineNavSurface
                            },
                            actionBtnShape
                        )
                        .border(
                            0.95.dp,
                            when {
                                !unlocked -> jade.borderSubtle
                                isAutoLoop -> jade.cinnabar
                                else -> jade.brassGold.copy(alpha = 0.85f)
                            },
                            actionBtnShape
                        )
                        .clickable(enabled = unlocked, onClick = onStartAuto)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .semantics { contentDescription = "Tự động lịch luyện 15 giây tại ${area.name}" }
                        .testTag("expedition_btn_auto_${area.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAutoLoop) "Đang Tự Luyện" else "Tự Động Luyện",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = if (unlocked) Color(0xFFFAF6EC) else jade.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
