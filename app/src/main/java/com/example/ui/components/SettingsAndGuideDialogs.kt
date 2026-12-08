package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.model.GameSnapshotInfo
import com.example.model.MajorRealm
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Settings Popup opened by tapping the Bagua Seal button on the top-right of the Header Banner.
 * Sharp 0dp square classical design:
 * 1. Theme toggle: Sáng (Thủy Mặc) / Tối (Dạ Ngọc)
 * 2. Button to open [Võ Đạo Chí]
 * 3. Minimalist square icon-only data actions: Lưu Game, Tải Game, Chơi Lại (JSON backup removed)
 */
@Composable
fun SettingsDialog(
    isDarkMode: Boolean,
    saveSnapshots: List<GameSnapshotInfo>,
    onSetDarkMode: (Boolean) -> Unit,
    onOpenChronicle: () -> Unit,
    onSaveGame: () -> Unit,
    onLoadGame: () -> Unit,
    onResetGame: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val manualSnap = saveSnapshots.find { it.slotKey == GameRepository.SLOT_MANUAL }
    val autoSnap = saveSnapshots.find { it.slotKey == GameRepository.SLOT_AUTOSAVE }
    var showResetConfirm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RectangleShape,
        modifier = Modifier.ancientDoubleFrame(
            outerColor = jade.borderBright.copy(alpha = 0.72f),
            innerColor = jade.borderSubtle,
            cornerAccentColor = jade.accentText,
            outerWidth = 1.1.dp,
            inset = 3.dp,
            cornerLength = 8.dp
        ),
        icon = {
            BaguaSealIcon(
                tint = jade.accentText,
                size = 28.dp
            )
        },
        title = {
            Text(
                text = "Cài Đặt Hệ Thống",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Theme switcher
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Sắc Thái Giao Diện",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RectangleShape)
                            .background(jade.progressTrack)
                            .border(0.8.dp, jade.borderSubtle, RectangleShape)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemeTogglePill(
                            label = "Sáng (Thủy Mặc)",
                            icon = Icons.Filled.LightMode,
                            selected = !isDarkMode,
                            onClick = { onSetDarkMode(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_light_button")
                        )
                        ThemeTogglePill(
                            label = "Tối (Dạ Ngọc)",
                            icon = Icons.Filled.DarkMode,
                            selected = isDarkMode,
                            onClick = { onSetDarkMode(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_dark_button")
                        )
                    }
                }

                HorizontalDivider(color = jade.borderSubtle)

                // 2. Võ Đạo Chí button
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenChronicle()
                    },
                    border = BorderStroke(1.dp, jade.borderBright),
                    shape = RectangleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_martial_chronicle_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = jade.accentText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Mở Võ Đạo Chí (Hướng Dẫn & 7 Cảnh Giới)",
                        color = jade.accentText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                HorizontalDivider(color = jade.borderSubtle)

                // 3. Minimalist square icon-only Save / Load / Reset buttons (no JSON)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Lưu / Tải Dữ Liệu (Tự lưu mỗi 15s)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (manualSnap != null) {
                            "Bản lưu thủ công: ${manualSnap.characterName} • ${manualSnap.realmLabel} (${formatSaveTime(manualSnap.savedAtMillis)})"
                        } else {
                            "Chưa có bản lưu thủ công."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (autoSnap != null) {
                        Text(
                            text = "Tự động lưu: ${formatSaveTime(autoSnap.savedAtMillis)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                            color = jade.inkMuted
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SquareIconActionButton(
                            icon = Icons.Filled.Save,
                            contentDescription = "Lưu Game",
                            tint = jade.onGlowText,
                            containerColor = jade.glowStart,
                            borderColor = jade.borderBright,
                            cornerAccent = jade.onGlowText.copy(alpha = 0.65f),
                            enabled = true,
                            onClick = onSaveGame,
                            modifier = Modifier.testTag("settings_save_button")
                        )
                        SquareIconActionButton(
                            icon = Icons.Filled.Download,
                            contentDescription = "Tải Game",
                            tint = if (manualSnap != null) jade.accentText else jade.inkMuted,
                            containerColor = jade.cardElevated,
                            borderColor = if (manualSnap != null) jade.borderBright else jade.inkMuted.copy(alpha = 0.35f),
                            cornerAccent = if (manualSnap != null) jade.accentText else jade.inkMuted.copy(alpha = 0.4f),
                            enabled = manualSnap != null,
                            onClick = onLoadGame,
                            modifier = Modifier.testTag("settings_load_button")
                        )
                        SquareIconActionButton(
                            icon = Icons.Filled.RestartAlt,
                            contentDescription = "Chơi Lại",
                            tint = jade.statusDanger,
                            containerColor = jade.statusDanger.copy(alpha = 0.10f),
                            borderColor = jade.statusDanger.copy(alpha = 0.72f),
                            cornerAccent = jade.statusDanger,
                            enabled = true,
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.testTag("settings_reset_button")
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                shape = RectangleShape
            ) {
                Text("Đóng", color = jade.accentText, fontWeight = FontWeight.Bold)
            }
        }
    )

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RectangleShape,
            title = { Text("Khởi Tạo Hành Trình Mới?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Tiến độ hiện tại sẽ đặt lại về Phàm Nhân với 100 Đồng (bản lưu thủ công vẫn giữ nguyên nếu đã Lưu Game).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetGame()
                    },
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = jade.statusDanger, contentColor = Color.White)
                ) {
                    Text("Chơi Lại", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    shape = RectangleShape
                ) {
                    Text("Hủy", color = jade.accentText)
                }
            }
        )
    }
}

/**
 * Crisp 0dp angular square icon-only action button (>= 48dp touch target).
 */
@Composable
private fun SquareIconActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    containerColor: Color,
    borderColor: Color,
    cornerAccent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(RectangleShape)
            .alpha(if (enabled) 1f else 0.45f)
            .background(containerColor)
            .ancientDoubleFrame(
                outerColor = borderColor,
                innerColor = borderColor.copy(alpha = 0.28f),
                cornerAccentColor = cornerAccent,
                outerWidth = 1.1.dp,
                inset = 3.dp,
                cornerLength = 6.dp
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ThemeTogglePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .clip(RectangleShape)
            .background(if (selected) jade.glowStart else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) jade.onGlowText else jade.inkMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                color = if (selected) jade.onGlowText else jade.inkMuted,
                maxLines = 1
            )
        }
    }
}

/**
 * [Võ Đạo Chí] — Classical guide displaying the 7 Major Realms roadmap and core cultivation rules.
 */
@Composable
fun MartialChronicleDialog(
    currentRealm: MajorRealm,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RectangleShape,
        icon = {
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = null,
                tint = jade.accentText,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Võ Đạo Chí",
                style = MaterialTheme.typography.headlineSmall,
                color = jade.accentText
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "I. Quy Tắc Tu Luyện",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = jade.softSky,
                    shape = RectangleShape,
                    border = BorderStroke(0.8.dp, jade.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ChronicleRuleLine("Tiền tệ hệ 1.000: 1.000 Đồng = 1 Bạc • 1.000 Bạc = 1 Vàng.")
                        ChronicleRuleLine("Nhập môn: Đến Địa Đồ → Võ Quán nộp 10 Bạc nhận Bát Đoạn Cẩm và khai mở Khí Huyết ở mức 100.")
                        ChronicleRuleLine("Nén Khí Huyết (101–999): Mỗi điểm cộng +0.1% vĩnh viễn vào 5 chỉ số căn cốt (tối đa +89.9% ở 999).")
                        ChronicleRuleLine("Quy đổi đột phá: Phàm Nhân → Minh Kình tính theo tỷ lệ 999 Khí Huyết = 1.000 Nội Kình nền tảng.")
                        ChronicleRuleLine("Chu Thiên 9 giây: Bấm Vận Công tốn Thể Lực để tích lũy tài nguyên và tăng độ thuần thục bí tịch.")
                        ChronicleRuleLine("Tự Động treo máy: Dùng Vàng mua thời gian tự vận công (1 Vàng = 60 giây), có thể tạm dừng bảo lưu.")
                        ChronicleRuleLine("Bộ Trang Bị (6 ô): Mặc đủ 2 / 4 / 6 món cùng Bộ (Thanh Phong, Hàn Thiết, Lưu Vân Cửu Tiêu) để kích hoạt cộng hưởng.")
                    }
                }

                Text(
                    text = "II. Ý Nghĩa Ngũ Đại Căn Cốt",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = jade.softSky,
                    shape = RectangleShape,
                    border = BorderStroke(0.8.dp, jade.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ChronicleRuleLine("Sức Mạnh: Tăng uy lực ngoại công & quyền cước thực chiến.")
                        ChronicleRuleLine("Thể Chất: Tăng Sinh Lực tối đa (+6 HP/điểm) & sức bền gân cốt.")
                        ChronicleRuleLine("Thân Pháp: Tăng Thể Lực tối đa (+3 TL/điểm) & độ linh hoạt né tránh.")
                        ChronicleRuleLine("Tinh Thần: Tăng hiệu suất vận công chu thiên (+1.5%/điểm).")
                        ChronicleRuleLine("Ngộ Tính: Tăng tốc lĩnh ngộ bí tịch & hiệu suất chu thiên (+2.5%/điểm).")
                    }
                }

                Text(
                    text = "III. Cơ Chế Khóa Trần Căn Cốt",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = jade.progressTrack,
                    shape = RectangleShape,
                    border = BorderStroke(0.8.dp, jade.coinGold.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Mỗi Đại Cảnh Giới giới hạn mức trần tối đa của 5 chỉ số gốc (khởi đầu Trần 10 tại Phàm Nhân, hiển thị dạng Gốc (+Cộng Thêm)). Đột phá lên Đại Cảnh Giới mới sẽ tự động mở khóa trần cao hơn. Phần cộng thêm từ Võ Học, Bí Tịch Viên Mãn, Trang Bị, Bộ Trang Bị và Nén Khí Huyết không bị khóa trần.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.2.sp,
                                lineHeight = 15.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(3.dp))
                        MajorRealm.entries.forEach { realm ->
                            val isCurrent = realm == currentRealm
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isCurrent) jade.cardElevated else Color.Transparent)
                                    .padding(horizontal = 6.dp, vertical = 2.5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isCurrent) "▶ ${realm.displayName}" else realm.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isCurrent) jade.coinGold else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Trần ${realm.baseStatCap}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (isCurrent) jade.coinGold else jade.accentText
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "IV. Lộ Trình Thất Đại Cảnh Giới",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                MajorRealm.entries.forEach { realm ->
                    val isCurrent = realm == currentRealm
                    Surface(
                        color = if (isCurrent) jade.cardElevated else MaterialTheme.colorScheme.background,
                        shape = RectangleShape,
                        border = BorderStroke(
                            width = if (isCurrent) 1.2.dp else 0.7.dp,
                            color = if (isCurrent) jade.borderBright else jade.borderSubtle
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${realm.order + 1}. ${realm.displayName}" + if (isCurrent) " (Hiện tại)" else "",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isCurrent) jade.accentText else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = realm.resourceType.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = realm.resourceType.startColor
                                )
                            }
                            Text(
                                text = realm.shortLore,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Thọ nguyên: ${realm.lifespanYears} tuổi • Trần căn cốt: ${realm.baseStatCap}" +
                                    if (realm.hasSubRealms) " • 4 tiểu cảnh" else " • Nén 100–999",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontSize = 9.5.sp
                                ),
                                color = jade.inkMuted
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = jade.glowStart,
                    contentColor = jade.onGlowText
                )
            ) {
                Text("Đóng", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun ChronicleRuleLine(text: String) {
    val jade = JadeTheme.colors
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = "• ",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = jade.accentText
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

fun formatSaveTime(millis: Long): String {
    return SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault()).format(Date(millis))
}
