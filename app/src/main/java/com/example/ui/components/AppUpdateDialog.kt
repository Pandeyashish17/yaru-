package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.AppUpdateDialogState
import java.util.Locale

@Composable
fun AppUpdateDialog(
    state: AppUpdateDialogState,
    onDownloadClick: () -> Unit,
    onInstallClick: () -> Unit,
    onLaterClick: () -> Unit
) {
    val isDownloading = state is AppUpdateDialogState.Downloading
    val info = when (state) {
        is AppUpdateDialogState.Available -> state.info
        is AppUpdateDialogState.Downloading -> state.info
        is AppUpdateDialogState.ReadyToInstall -> state.info
        is AppUpdateDialogState.DownloadFailed -> state.info
    }
    val canDismiss = !isDownloading && !info.mandatory

    Dialog(
        onDismissRequest = { if (canDismiss) onLaterClick() },
        properties = DialogProperties(
            dismissOnBackPress = canDismiss,
            dismissOnClickOutside = canDismiss
        )
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MinimalBorderSubtle),
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("app_update_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val icon = when (state) {
                    is AppUpdateDialogState.ReadyToInstall -> Icons.Rounded.CheckCircle
                    is AppUpdateDialogState.DownloadFailed -> Icons.Rounded.ErrorOutline
                    else -> Icons.Rounded.SystemUpdate
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "App update",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val title = when (state) {
                    is AppUpdateDialogState.Available -> "Update Available"
                    is AppUpdateDialogState.Downloading -> "Downloading Update…"
                    is AppUpdateDialogState.ReadyToInstall ->
                        if (state.needsInstallPermission) "Allow Install Permission" else "Ready to Install"
                    is AppUpdateDialogState.DownloadFailed -> "Download Failed"
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                val versionLabel = if (info.versionName.isNotBlank()) {
                    "Version ${info.versionName} (${info.versionCode})"
                } else {
                    "Build ${info.versionCode}"
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = versionLabel,
                    fontSize = 12.5.sp,
                    color = MinimalTextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                when (state) {
                    is AppUpdateDialogState.Available -> {
                        Text(
                            text = state.info.updateMessage,
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }

                    is AppUpdateDialogState.Downloading -> {
                        if (state.progress != null) {
                            LinearProgressIndicator(
                                progress = { state.progress.coerceIn(0f, 1f) },
                                color = MaterialTheme.colorScheme.onSurface,
                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val pct = (state.progress * 100).toInt().coerceIn(0, 100)
                            Text(
                                text = "$pct% · ${formatMb(state.downloadedBytes)} / ${formatMb(state.totalBytes)}",
                                fontSize = 12.5.sp,
                                color = MinimalTextMuted
                            )
                        } else {
                            LinearProgressIndicator(
                                color = MaterialTheme.colorScheme.onSurface,
                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${formatMb(state.downloadedBytes)} downloaded",
                                fontSize = 12.5.sp,
                                color = MinimalTextMuted
                            )
                        }
                    }

                    is AppUpdateDialogState.ReadyToInstall -> {
                        Text(
                            text = if (state.needsInstallPermission) {
                                "Please enable \"Install unknown apps\" for this app in Settings, then return to install the update."
                            } else {
                                "The update APK has finished downloading. Tap Install to continue."
                            },
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }

                    is AppUpdateDialogState.DownloadFailed -> {
                        Text(
                            text = state.reason,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                when (state) {
                    is AppUpdateDialogState.Available -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!info.mandatory) {
                                OutlinedButton(
                                    onClick = onLaterClick,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("update_later_button")
                                ) {
                                    Text(
                                        text = "Later",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Button(
                                onClick = onDownloadClick,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onSurface,
                                    contentColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_download_button")
                            ) {
                                Text(
                                    text = "Download",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    is AppUpdateDialogState.Downloading -> {
                        OutlinedButton(
                            onClick = onLaterClick,
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = "Downloading…",
                                color = MinimalTextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    is AppUpdateDialogState.ReadyToInstall -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onLaterClick,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MinimalBorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_later_button")
                            ) {
                                Text(
                                    text = "Later",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.width(0.dp))
                            Button(
                                onClick = onInstallClick,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onSurface,
                                    contentColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_install_button")
                            ) {
                                Text(
                                    text = if (state.needsInstallPermission) "Open Settings" else "Install",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    is AppUpdateDialogState.DownloadFailed -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onLaterClick,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MinimalBorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_later_button")
                            ) {
                                Text(
                                    text = "Later",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = onDownloadClick,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onSurface,
                                    contentColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_retry_button")
                            ) {
                                Text(
                                    text = "Retry",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMb(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}
