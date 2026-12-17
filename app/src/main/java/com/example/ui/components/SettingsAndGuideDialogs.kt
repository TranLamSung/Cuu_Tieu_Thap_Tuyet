package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.MajorRealm
import com.example.model.SubRealm
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import com.example.update.AppUpdateStatus
import com.example.update.AppUpdateUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Compact Classical Settings Popup opened from the top-right Bagua Seal:
 * - Inline title: `[BaguaSealIcon] Cài Đặt Hệ Thống`
 * - Compact 2-item body:
 *   1. Theme Light / Dark switch (`Sáng Thủy Mặc` / `Tối Dạ Ngọc`)
 *   2. Minimalist `Võ Đạo Chí` action (`[BookIcon] Võ Đạo Chí`)
 * - Tap outside dark overlay to dismiss (no Close button, no manual Save/Load/Reset UI).
 */
@Composable
fun SettingsDialog(
    isDarkMode: Boolean,
    autoSustainEnabled: Boolean,
    updateState: AppUpdateUiState,
    onSetDarkMode: (Boolean) -> Unit,
    onSetAutoSustain: (Boolean) -> Unit,
    onOpenChronicle: () -> Unit,
    onCheckUpdateClick: () -> Unit,
    onOpenDebugPanel: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.borderBright.copy(alpha = 0.78f),
                        innerColor = jade.borderSubtle,
                        cornerAccentColor = jade.accentText,
                        outerWidth = 1.15.dp,
                        inset = 3.5.dp,
                        cornerLength = 8.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("settings_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Inline Title Row: [BaguaSealIcon] Cài Đặt Hệ Thống
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BaguaSealIcon(
                            tint = jade.accentText,
                            size = 24.dp
                        )
                        Text(
                            text = "Cài Đặt Hệ Thống",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    HorizontalDivider(color = jade.borderSubtle)

                    // 1. Single compact Switch row for Light / Dark theme
                    val itemShape = RoundedCornerShape(6.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(jade.softSky.copy(alpha = 0.75f))
                            .border(0.8.dp, jade.borderSubtle, itemShape)
                            .clickable { onSetDarkMode(!isDarkMode) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                contentDescription = null,
                                tint = jade.accentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Sắc Thái Giao Diện",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isDarkMode) "Tối Dạ Ngọc" else "Sáng Thủy Mặc",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = jade.accentText
                                )
                            }
                        }

                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = onSetDarkMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = jade.onGlowText,
                                checkedTrackColor = jade.glowStart,
                                checkedBorderColor = jade.borderBright,
                                uncheckedThumbColor = jade.accentText,
                                uncheckedTrackColor = jade.progressTrack,
                                uncheckedBorderColor = jade.borderBright.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("theme_mode_switch")
                        )
                    }

                    // 1b. Auto-Sustain (Auto-Eat < 30% & Auto-Rest on Bed <-> Resume >= 90%)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(jade.softSky.copy(alpha = 0.75f))
                            .border(0.8.dp, jade.borderSubtle, itemShape)
                            .clickable { onSetAutoSustain(!autoSustainEnabled) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Restaurant,
                                contentDescription = null,
                                tint = jade.accentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Tự Động Ăn Uống & Nghỉ Ngơi",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (autoSustainEnabled) "Ăn khi đói <30 • Nghỉ giường & hồi 90% tự tiếp tục" else "Đang tắt (điều khiển thủ công)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = jade.accentText
                                )
                            }
                        }

                        Switch(
                            checked = autoSustainEnabled,
                            onCheckedChange = onSetAutoSustain,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = jade.onGlowText,
                                checkedTrackColor = jade.glowStart,
                                checkedBorderColor = jade.borderBright,
                                uncheckedThumbColor = jade.accentText,
                                uncheckedTrackColor = jade.progressTrack,
                                uncheckedBorderColor = jade.borderBright.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("auto_sustain_switch")
                        )
                    }

                    // 2. Minimalist Võ Đạo Chí button ([BookIcon] Võ Đạo Chí)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(jade.cardElevated)
                            .border(1.dp, jade.borderBright.copy(alpha = 0.75f), itemShape)
                            .clickable {
                                onDismiss()
                                onOpenChronicle()
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("open_martial_chronicle_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = jade.accentText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Võ Đạo Chí",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = jade.accentText
                        )
                    }

                    // 3. Cập Nhật Phiên Bản (GitHub Releases latest check & APK install)
                    val updateStatus = updateState.status
                    val updateSubtitle = when (updateStatus) {
                        AppUpdateStatus.Idle ->
                            "v${updateState.installedVersionName} • ${updateState.installedStampDisplay}"
                        AppUpdateStatus.Checking ->
                            "Đang kiểm tra kết nối GitHub..."
                        is AppUpdateStatus.UpToDate ->
                            "Đang ở phiên bản mới nhất"
                        is AppUpdateStatus.UpdateAvailable ->
                            "Có bản cập nhật mới • Chạm để tải"
                        is AppUpdateStatus.Downloading ->
                            "Đang tải bản cập nhật... ${(updateStatus.progress * 100f).toInt()}%"
                        is AppUpdateStatus.ReadyToInstall ->
                            "Đã tải xong • Chạm để cài đặt"
                        is AppUpdateStatus.Error ->
                            updateStatus.message
                    }
                    val updateSubtitleColor = when (updateStatus) {
                        is AppUpdateStatus.UpToDate,
                        is AppUpdateStatus.ReadyToInstall -> jade.statusSuccess
                        is AppUpdateStatus.UpdateAvailable -> jade.coinGold
                        is AppUpdateStatus.Error -> jade.statusDanger
                        else -> jade.accentText
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(jade.softSky.copy(alpha = 0.75f))
                            .border(
                                width = if (updateStatus is AppUpdateStatus.UpdateAvailable) 1.dp else 0.8.dp,
                                color = if (updateStatus is AppUpdateStatus.UpdateAvailable) {
                                    jade.coinGold.copy(alpha = 0.75f)
                                } else {
                                    jade.borderSubtle
                                },
                                shape = itemShape
                            )
                            .clickable(onClick = onCheckUpdateClick)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("check_update_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SystemUpdate,
                                contentDescription = "Cập nhật phiên bản",
                                tint = if (updateStatus is AppUpdateStatus.UpdateAvailable) jade.coinGold else jade.accentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Cập Nhật Phiên Bản",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = updateSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = updateSubtitleColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        when (updateStatus) {
                            AppUpdateStatus.Checking,
                            is AppUpdateStatus.Downloading -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = jade.accentText
                                )
                            }

                            is AppUpdateStatus.UpToDate -> {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Đã là bản mới nhất",
                                    tint = jade.statusSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            is AppUpdateStatus.UpdateAvailable -> {
                                Surface(
                                    color = jade.coinGold.copy(alpha = if (jade.isDark) 0.22f else 0.14f),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(0.8.dp, jade.coinGold)
                                ) {
                                    Text(
                                        text = "MỚI",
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

                            else -> {
                                Surface(
                                    color = jade.cardElevated,
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(0.7.dp, jade.borderSubtle)
                                ) {
                                    Text(
                                        text = "v${updateState.installedVersionName}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        ),
                                        color = jade.accentText,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 4. Bảng Điều Khiển Thử Nghiệm (Debug / Test Panel)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(jade.coinGold.copy(alpha = if (jade.isDark) 0.14f else 0.08f))
                            .border(1.dp, jade.coinGold.copy(alpha = 0.65f), itemShape)
                            .clickable {
                                onDismiss()
                                onOpenDebugPanel()
                            }
                            .padding(horizontal = 12.dp, vertical = 11.dp)
                            .testTag("open_debug_panel_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = "Bảng Điều Khiển Thử Nghiệm",
                            tint = jade.coinGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Bảng Điều Khiển Thử Nghiệm",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = jade.coinGold
                        )
                    }
                }
            }
        }
    }
}

/**
 * [Võ Đạo Chí] — Comprehensive classical guide covering Realms, Base Stat Caps,
 * Cultivation Mechanics, 10-tier Võ Quán, Martial Grade Caps, Farm, Estates & Equipment.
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
        shape = JadeCardShape,
        modifier = Modifier
            .clip(JadeCardShape)
            .ancientDoubleFrame(
                outerColor = jade.borderBright.copy(alpha = 0.72f),
                innerColor = jade.borderSubtle,
                cornerAccentColor = jade.accentText,
                outerWidth = 1.1.dp,
                inset = 3.dp,
                cornerLength = 8.dp,
                cornerRadius = JadeCardCornerRadius
            )
            .testTag("chronicle_dialog"),
        icon = {
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = null,
                tint = jade.accentText,
                modifier = Modifier.size(26.dp)
            )
        },
        title = {
            Text(
                text = "Võ Đạo Chí",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = jade.accentText
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChronicleSectionTitle("I. Tu Luyện, Thời Gian & Thọ Nguyên")
                ChronicleCard {
                    ChronicleRuleLine("Thời gian chuẩn: 24 giây thực tế = 1 ngày (30 ngày/tháng, 12 tháng/năm). Cạn Thọ Nguyên sẽ rơi vào trạng thái Tọa Hóa.")
                    ChronicleRuleLine("Tiền tệ hệ 1.000: 1.000 Đồng = 1 Bạc • 1.000 Bạc = 1 Vàng.")
                    ChronicleRuleLine("Rèn Luyện (Phàm Trần): Mỗi chu kỳ 9 giây tiêu hao 99 Sinh Mệnh để nén +1 Khí Huyết (cộng thêm buff theo cấp bậc Võ Quán khi đang là đệ tử).")
                    ChronicleRuleLine("Vận Kình (Minh Kình → Đại Tông Sư): Tiêu hao Thể Lực (0–100) mỗi 9 giây để ngưng tụ Nội Kình / Hóa Kình.")
                    ChronicleRuleLine("Chu Thiên (Hậu Thiên & Tiên Thiên): Dẫn thiên địa linh khí hành đại chu thiên mỗi 9 giây để tích lũy Chân Khí.")
                    ChronicleRuleLine("Nén Khí Huyết (101–999): Đạt tối thiểu 100 Khí Huyết có thể đột phá sang Minh Kình; tối đa nén 999 Khí Huyết. Nén Khí Huyết chỉ quy đổi sang Nội Kình khởi đầu (999 Khí Huyết = 1.000 Nội Kình) và giữ mốc Thập Tuyệt, không cộng thêm vào Ngũ Đại Căn Cốt.")
                    ChronicleRuleLine("Bế Quan & Độ No: Thanh Độ No (0–100) giảm đều từ 100 xuống 0 sau ${GameCatalog.SATIETY_DAYS_TO_ZERO.toInt()} ngày, hồi qua ẩm thực tại Tửu Quán hoặc linh thảo. Độ No < 30% giảm 70% tốc độ mọi hoạt động, < 20% giảm 85%, < 10% giảm 90%, < 5% giảm 99%.")
                }

                ChronicleSectionTitle("II. Võ Quán, Khai Mạch & Tiểu Viện 10 Cấp")
                ChronicleCard {
                    ChronicleRuleLine("Chặng 1 Phàm Trần: Làm thuê rèn Ngũ Đại Căn Cốt, nộp ${GameFormulas.formatCurrencyCompact(GameCatalog.SECT_ENTRY_FEE_COPPER)} vào Thanh Vân Võ Quán nhận Bát Đoạn Cẩm (Nhất Phẩm) và thu thập đủ 3 món Bộ Vật Phẩm Khai Mạch để mở khóa thanh Khí Huyết.")
                    ChronicleRuleLine("Khảo Hạch (${GameFormulas.formatCurrencyCompact(GameCatalog.SECT_PRACTICE_COST_COPPER)}/lần): Điểm Cống Hiến thăng cấp từ Cấp 1 đến Cấp 10 chỉ nhận duy nhất qua nút Khảo Hạch. Cấp bậc càng cao, Rèn Luyện càng nhận thêm buff Khí Huyết.")
                    ChronicleRuleLine("Tiểu Viện 10 Cấp (Lều Tranh → Nhà Gỗ → Tĩnh Viện Đá Xanh → Cửu Tiêu Trạch Viện): Tăng hồi Sinh Lực/Thể Lực, tốc độ tu luyện và giảm tốc độ hao Độ No.")
                }

                ChronicleSectionTitle("III. Cửu Tiêu Thập Tuyệt Quyết & Đài Tự Động Treo")
                ChronicleCard {
                    ChronicleRuleLine("Quy luật 9–10: Trang bị & Bí tịch chia từ Nhất Phẩm → Cửu Phẩm cùng bậc 10 Thập Tuyệt. Mỗi bí tịch có 10 cấp thuần thục (mốc EXP x5 mỗi cấp từ 100 → 40 Triệu EXP).")
                    ChronicleRuleLine("Công Pháp Bản Mệnh: Duy nhất Cửu Tiêu Thập Tuyệt Quyết, tiến hóa 10 bậc cực khó yêu cầu đồng thời Cảnh giới, Bí tịch Viên Mãn, Căn Cốt và Đan dược hiếm.")
                    ChronicleRuleLine("Đài Tự Động Treo (10 Cấp): Cấp 1–3 mở 1 ô, Cấp 4–7 mở 2 ô, Cấp 8–10 mở 3 ô. Nạp ngân quỹ Đồng vào Đài để tự động tăng thuần thục; đạt Cấp 10 Viên Mãn sẽ tự tháo và khắc cốt vĩnh viễn. Khi tháo bí tịch hoặc cạn quỹ dừng treo, hoàn 50% quỹ dư của chu kỳ.")
                }

                ChronicleSectionTitle("IV. Linh Điền 9 Ô, Sản Nghiệp 10 Cấp & Trang Bị 7 Ô")
                ChronicleCard {
                    ChronicleRuleLine("Linh Điền 9 Ô (3×3): Gồm 10 bậc đất và 10 loại hạt giống tương ứng. Khi cả 9 ô đạt Đất Cấp 10 và nhân vật đạt Tiên Thiên Thập Trọng Đỉnh Phong, có thể thi triển Cửu Điền Quy Nhất hợp nhất thành 1 Đại Linh Nhãn Duy Nhất (x3.0 tốc độ, x9 sản lượng) để trồng Tiên Thảo Tu Tiên.")
                    ChronicleRuleLine("Sản Nghiệp 10 Cấp: Đầu tư 10 bậc cơ nghiệp tăng dần theo cảnh giới để nhận đồng bạc thụ động quy mô lớn, phục vụ chi phí Đài Treo Bí Tịch giai đoạn hậu kỳ.")
                    ChronicleRuleLine("Trang Bị 7 Ô (1–10 Phẩm): Mũ, Áo, Quần, Giày, Găng Tay, Vũ Khí, Phụ Kiện. Hỗ trợ Cường Hóa (+1 → +10) và Dung Hợp thăng phẩm (1 → 10 Phẩm) bằng Phôi & Khoáng Thạch tại Thần Binh Phố; mặc đủ 2 / 4 / 6 / 7 món cùng Bộ kích hoạt cộng hưởng.")
                }

                ChronicleSectionTitle("V. Ngũ Đại Căn Cốt & Khóa Trần")
                ChronicleCard {
                    ChronicleRuleLine("Lực Đạo: Tăng tiền công Làm Thuê (+0.5% mỗi 1% trần), giảm yêu cầu Tu Vi đột phá (tối đa -20%) & tăng ngoại công.")
                    ChronicleRuleLine("Thân Pháp: Rút ngắn thời gian 1 Chu Thiên (9.0s → tối thiểu 4.5s theo trần), tăng hồi Thể Lực (+0.005/s mỗi điểm) & né tránh.")
                    ChronicleRuleLine("Thể Phách: Tăng MaxHP (+0.8% baseMaxHp mỗi 1% trần, +6/điểm), giảm tiêu hao Thể Lực Chu Thiên (tối đa -25%) & hồi Sinh Mệnh.")
                    ChronicleRuleLine("Ngộ Tính: Khuếch đại sản lượng Tu Vi Chu Thiên (+2.2%/điểm) & tốc độ EXP Đài Treo.")
                    ChronicleRuleLine("Căn Cơ: Khuếch đại sản lượng Tu Vi Chu Thiên (+1.3%/điểm) & nền tảng võ đạo.")
                }

                Surface(
                    color = jade.progressTrack,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.8.dp, jade.coinGold.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Mỗi Đại Cảnh Giới giới hạn mức trần của 5 chỉ số gốc (khởi đầu Trần 10 tại Phàm Trần). Đột phá lên Đại Cảnh Giới mới sẽ mở trần cao hơn; phần cộng thêm từ Bí Tịch, Trang Bị và Khí Huyết không bị khóa trần.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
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
                                val capText = if (realm.hasSubRealms) {
                                    "${GameFormulas.formatStatValue(GameFormulas.statCapFor(realm, SubRealm.TRONG_1))} → ${GameFormulas.formatStatValue(GameFormulas.statCapFor(realm, SubRealm.TRONG_10))}"
                                } else {
                                    "Trần ${GameFormulas.formatStatValue(realm.baseStatCap)}"
                                }
                                Text(
                                    text = capText,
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

                ChronicleSectionTitle("VI. Thất Đại Cảnh Giới")
                MajorRealm.entries.forEach { realm ->
                    val isCurrent = realm == currentRealm
                    Surface(
                        color = if (isCurrent) jade.cardElevated else MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(6.dp),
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
                            val rangeStr = if (realm.hasSubRealms) {
                                "${GameFormulas.formatStatValue(GameFormulas.statCapFor(realm, SubRealm.TRONG_1))}–${GameFormulas.formatStatValue(GameFormulas.statCapFor(realm, SubRealm.TRONG_10))} • 10 Trọng (Sơ/Trung/Hậu Kỳ • Thập Tuyệt)"
                            } else {
                                "${GameFormulas.formatStatValue(realm.baseStatCap)} • Nén 100–999"
                            }
                            Text(
                                text = "Thọ nguyên: ${realm.lifespanYears} tuổi • Trần căn cốt: $rangeStr",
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
        confirmButton = {}
    )
}

@Composable
private fun ChronicleSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun ChronicleCard(content: @Composable () -> Unit) {
    val jade = JadeTheme.colors
    Surface(
        color = jade.softSky,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.8.dp, jade.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            content()
        }
    }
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
        RichCurrencyText(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
            color = MaterialTheme.colorScheme.onSurface,
            iconSize = 11.dp
        )
    }
}

fun formatSaveTime(millis: Long): String {
    return SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault()).format(Date(millis))
}
