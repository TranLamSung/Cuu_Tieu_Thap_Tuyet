package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaMonoFamily
import com.example.update.AppUpdateStatus
import com.example.update.AppUpdateUiState
import com.example.update.GitHubReleaseInfo
import com.example.update.formatFileSizeMb
import com.example.update.formatLocalDateTime

/**
 * Classical Sky-Jade rounded dialog (`JadeCardShape`, 8.dp) for GitHub Release APK Update,
 * download progress bar, and FileProvider installation prompt.
 */
@Composable
fun AppUpdateDialog(
    updateState: AppUpdateUiState,
    onDownloadAndInstall: () -> Unit,
    onBuildManageUnknownSourcesIntent: () -> android.content.Intent,
    onRetryInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val status = updateState.status

    val releaseInfo: GitHubReleaseInfo? = when (status) {
        is AppUpdateStatus.UpdateAvailable -> status.releaseInfo
        is AppUpdateStatus.Downloading -> status.releaseInfo
        is AppUpdateStatus.ReadyToInstall -> status.releaseInfo
        is AppUpdateStatus.Error -> status.releaseInfo
        is AppUpdateStatus.UpToDate -> status.releaseInfo
        AppUpdateStatus.Idle, AppUpdateStatus.Checking -> null
    }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onRetryInstall()
    }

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
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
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
                        cornerAccentColor = jade.accentText,
                        outerWidth = 1.25.dp,
                        inset = 3.5.dp,
                        cornerLength = 9.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
                    .testTag("app_update_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = jade.accentText,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (status) {
                                    is AppUpdateStatus.Downloading -> "Đang Tải Bản Cập Nhật"
                                    is AppUpdateStatus.ReadyToInstall -> "Sẵn Sàng Cài Đặt"
                                    else -> "Có Bản Cập Nhật Mới"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Nguồn phát hành: GitHub Releases (latest)",
                                style = MaterialTheme.typography.labelSmall,
                                color = jade.inkMuted
                            )
                        }
                    }

                    HorizontalDivider(color = jade.borderSubtle)

                    // Release Info Card
                    if (releaseInfo != null) {
                        val cardInnerShape = RoundedCornerShape(6.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                                .verticalScroll(rememberScrollState())
                                .clip(cardInnerShape)
                                .background(jade.softSky.copy(alpha = 0.78f))
                                .border(0.8.dp, jade.borderSubtle, cardInnerShape)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = releaseInfo.releaseName,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.accentText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = jade.cardElevated,
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(0.7.dp, jade.borderBright.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = releaseInfo.tagName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        ),
                                        color = jade.accentText,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            UpdateMetaRow(
                                label = "Thời gian mới:",
                                value = formatLocalDateTime(releaseInfo.effectiveTimestampMillis)
                            )
                            UpdateMetaRow(
                                label = "Bản trên máy:",
                                value = "v${updateState.installedVersionName} (${updateState.installedStampDisplay})"
                            )
                            if (releaseInfo.commitSignature.isNotBlank()) {
                                UpdateMetaRow(
                                    label = "Phiên bản mã:",
                                    value = releaseInfo.commitSignature.take(10)
                                )
                            }
                            UpdateMetaRow(
                                label = "Gói cài đặt:",
                                value = "${releaseInfo.apkAssetName} • ${formatFileSizeMb(releaseInfo.apkSizeBytes)}"
                            )

                            if (releaseInfo.body.isNotBlank()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 2.dp),
                                    color = jade.borderSubtle
                                )
                                Text(
                                    text = releaseInfo.body.trim(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Download Progress Section
                    if (status is AppUpdateStatus.Downloading) {
                        val pct = (status.progress * 100f).toInt().coerceIn(0, 100)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlowingProgressBar(
                                progress = status.progress,
                                startColor = jade.glowStart,
                                endColor = jade.glowEnd,
                                height = 18.dp,
                                labelCenter = "$pct%",
                                showShimmer = true,
                                accessibleLabel = "Tiến trình tải bản cập nhật $pct phần trăm"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Đang tải ${status.releaseInfo.apkAssetName}...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = jade.accentText
                                )
                                val totalStr = if (status.totalBytes > 0L) {
                                    " / ${formatFileSizeMb(status.totalBytes)}"
                                } else ""
                                Text(
                                    text = "${formatFileSizeMb(status.downloadedBytes)}$totalStr",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Permission or Ready Notice
                    if (status is AppUpdateStatus.ReadyToInstall) {
                        Surface(
                            color = if (status.needsUnknownSourcePermission) {
                                jade.statusGold.copy(alpha = if (jade.isDark) 0.14f else 0.10f)
                            } else {
                                jade.statusSuccess.copy(alpha = if (jade.isDark) 0.14f else 0.10f)
                            },
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                0.8.dp,
                                if (status.needsUnknownSourcePermission) jade.statusGold else jade.statusSuccess
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (status.needsUnknownSourcePermission) {
                                        Icons.Filled.Security
                                    } else {
                                        Icons.Filled.CheckCircle
                                    },
                                    contentDescription = null,
                                    tint = if (status.needsUnknownSourcePermission) jade.statusGold else jade.statusSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (status.needsUnknownSourcePermission) {
                                        "Cần bật quyền 'Cài đặt ứng dụng không xác định' cho Cửu Tiêu Thập Tuyệt để mở trình cài đè APK."
                                    } else {
                                        "Đã tải xong 100%. Nếu hộp thoại cài đặt của hệ thống chưa hiện, hãy nhấn Cài Đặt APK."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Error banner if download/install failed
                    if (status is AppUpdateStatus.Error) {
                        Surface(
                            color = jade.statusDanger.copy(alpha = if (jade.isDark) 0.14f else 0.09f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, jade.statusDanger.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = jade.statusDanger,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = status.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.9.dp, jade.borderBright.copy(alpha = 0.60f)),
                            modifier = Modifier
                                .weight(0.38f)
                                .heightIn(min = 46.dp)
                                .testTag("dismiss_update_button")
                        ) {
                            Text(
                                text = if (status is AppUpdateStatus.Downloading) "Ẩn" else "Để Sau",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val isDownloading = status is AppUpdateStatus.Downloading
                        val ctaText = when (status) {
                            is AppUpdateStatus.Downloading -> "Đang Tải ${(status.progress * 100f).toInt()}%"
                            is AppUpdateStatus.ReadyToInstall -> if (status.needsUnknownSourcePermission) {
                                "Cấp Quyền & Cài"
                            } else {
                                "Cài Đặt APK"
                            }
                            else -> "Tải & Cài Đặt"
                        }

                        JadeGlowButton(
                            text = ctaText,
                            icon = Icons.Filled.Download,
                            enabled = !isDownloading,
                            minHeight = 46.dp,
                            onClick = {
                                when (status) {
                                    is AppUpdateStatus.ReadyToInstall -> {
                                        if (status.needsUnknownSourcePermission) {
                                            unknownSourcesLauncher.launch(onBuildManageUnknownSourcesIntent())
                                        } else {
                                            onRetryInstall()
                                        }
                                    }
                                    is AppUpdateStatus.Downloading -> Unit
                                    else -> onDownloadAndInstall()
                                }
                            },
                            modifier = Modifier
                                .weight(0.62f)
                                .testTag("download_install_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateMetaRow(
    label: String,
    value: String
) {
    val jade = JadeTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = jade.inkMuted
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = WuxiaMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
