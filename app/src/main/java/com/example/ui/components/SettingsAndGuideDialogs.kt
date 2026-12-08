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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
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
 * Settings Popup opened by tapping the single Gear icon on the top-right of the Header Banner.
 * Contains:
 * 1. Theme toggle: Sáng (Thủy Mặc) / Tối (Dạ Ngọc)
 * 2. Button to open [Võ Đạo Chí] (7 Major Realms roadmap & cultivation rules)
 * 3. Save / Load / Backup JSON / Reset controls
 */
@Composable
fun SettingsDialog(
    isDarkMode: Boolean,
    saveSnapshots: List<GameSnapshotInfo>,
    onSetDarkMode: (Boolean) -> Unit,
    onOpenChronicle: () -> Unit,
    onSaveGame: () -> Unit,
    onLoadGame: () -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onResetGame: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val manualSnap = saveSnapshots.find { it.slotKey == GameRepository.SLOT_MANUAL }
    val autoSnap = saveSnapshots.find { it.slotKey == GameRepository.SLOT_AUTOSAVE }
    var showJsonDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        icon = {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                tint = jade.accentText,
                modifier = Modifier.size(26.dp)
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(jade.progressTrack)
                            .border(0.8.dp, jade.borderSubtle, RoundedCornerShape(12.dp))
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
                    shape = RoundedCornerShape(12.dp),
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

                // 3. Save / Load data
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSaveGame,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = jade.glowStart,
                                contentColor = jade.onGlowText
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_save_button")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Lưu Game", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onLoadGame,
                            enabled = manualSnap != null,
                            border = BorderStroke(
                                0.9.dp,
                                if (manualSnap != null) jade.borderBright else jade.inkMuted.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_load_button")
                        ) {
                            Icon(
                                Icons.Filled.Download,
                                contentDescription = null,
                                tint = if (manualSnap != null) jade.accentText else jade.inkMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Tải Game",
                                color = if (manualSnap != null) jade.accentText else jade.inkMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showJsonDialog = true },
                            border = BorderStroke(0.8.dp, jade.borderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.Code,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Mã JSON", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.5.sp)
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(0.8.dp, jade.statusDanger.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_reset_button")
                        ) {
                            Icon(
                                Icons.Filled.RestartAlt,
                                contentDescription = null,
                                tint = jade.statusDanger,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Chơi Mới", color = jade.statusDanger, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = jade.accentText, fontWeight = FontWeight.Bold)
            }
        }
    )

    if (showJsonDialog) {
        SaveJsonBackupDialog(
            initialExport = onExportJson(),
            onDismiss = { showJsonDialog = false },
            onImport = { raw ->
                if (onImportJson(raw)) {
                    showJsonDialog = false
                    onDismiss()
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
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
                    colors = ButtonDefaults.buttonColors(containerColor = jade.statusDanger, contentColor = Color.White)
                ) {
                    Text("Khởi Tạo Lại", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Hủy", color = jade.accentText)
                }
            }
        )
    }
}

@Composable
private fun ThemeTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jade = JadeTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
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
        shape = RoundedCornerShape(18.dp),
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
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, jade.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ChronicleRuleLine("Tiền tệ hệ 1.000: 1.000 Đồng = 1 Bạc • 1.000 Bạc = 1 Vàng.")
                        ChronicleRuleLine("Nhập môn: Đến Phường Thị → Võ Quán nộp 10 Bạc nhận Bát Đoạn Cẩm và khai mở Khí Huyết ở mức 100.")
                        ChronicleRuleLine("Nén Khí Huyết (101–999): Mỗi điểm cộng +0.1% vĩnh viễn vào 5 chỉ số căn cốt (tối đa +89.9% ở 999).")
                        ChronicleRuleLine("Quy đổi đột phá: Phàm Nhân → Minh Kình tính theo tỷ lệ 999 Khí Huyết = 1.000 Nội Kình nền tảng.")
                        ChronicleRuleLine("Chu Thiên 9 giây: Bấm Vận Công tốn Thể Lực để tích lũy tài nguyên và tăng độ thuần thục bí tịch.")
                        ChronicleRuleLine("Tự Động treo máy: Dùng Vàng mua thời gian tự vận công (1 Vàng = 60 giây), có thể tạm dừng bảo lưu.")
                    }
                }

                Text(
                    text = "II. Lộ Trình Thất Đại Cảnh Giới",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                MajorRealm.entries.forEach { realm ->
                    val isCurrent = realm == currentRealm
                    Surface(
                        color = if (isCurrent) jade.cardElevated else MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(10.dp),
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

@Composable
fun SaveJsonBackupDialog(
    initialExport: String,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    val jade = JadeTheme.colors
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf(initialExport) }
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        title = { Text("Sao Lưu / Khôi Phục Mã JSON", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Sao chép mã dưới đây để cất giữ, hoặc dán mã đã lưu rồi bấm Khôi Phục.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    maxLines = 6,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = WuxiaMonoFamily, fontSize = 10.sp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(initialExport))
                        copied = true
                    },
                    border = BorderStroke(0.8.dp, jade.borderBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (copied) "Đã sao chép vào bộ nhớ tạm!" else "Sao chép mã lưu hiện tại",
                        color = jade.accentText
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(text) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = jade.glowStart,
                    contentColor = jade.onGlowText
                )
            ) {
                Text("Khôi Phục", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

fun formatSaveTime(millis: Long): String {
    return SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault()).format(Date(millis))
}
