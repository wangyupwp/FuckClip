package app.fuckclip.ui.settings

import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fuckclip.R
import app.fuckclip.ui.component.MiuixDialog
import app.fuckclip.update.UpdateInfo
import org.koin.androidx.compose.koinViewModel
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Top-level update dialog host rendering checking spinner, new version alert, download progress, and failure dialogs.
 *
 * 顶层更新弹窗宿主，负责统一渲染检测中、新版本提示、下载进度以及失败回退弹窗。
 */
@Composable
fun UpdateDialogHost(
    viewModel: SettingsViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val updateUiState by viewModel.updateUiState.collectAsStateWithLifecycle()

    // Observe one-off events
    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is SettingsEvent.ShowMessage -> {
                    val text = if (event.formatArgs.isEmpty()) {
                        context.getString(event.messageRes)
                    } else {
                        context.getString(event.messageRes, *event.formatArgs.toTypedArray())
                    }
                    Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    when (val state = updateUiState) {
        is UpdateUiState.Idle -> {
            // No dialog visible
        }
        is UpdateUiState.Checking -> {
            UpdateDialog(
                onDismissRequest = { viewModel.dismissUpdateDialog() },
                title = stringResource(R.string.about_checking),
                content = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        InfiniteProgressIndicator(
                            modifier = Modifier.semantics {
                                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
                            },
                            color = MiuixTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    TextButton(
                        text = stringResource(R.string.about_update_cancel),
                        onClick = viewModel::dismissUpdateDialog
                    )
                }
            )
        }
        is UpdateUiState.UpdateAvailable -> {
            UpdateAvailableDialog(
                info = state.info,
                isManual = state.isManual,
                onUpdate = {
                    val apk = state.info.apk
                    if (apk != null) {
                        viewModel.startDownload(state.info, apk)
                    } else {
                        runCatching {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(state.info.pageUrl.ifBlank { viewModel.repoUrl })
                            )
                            context.startActivity(intent)
                        }
                        viewModel.dismissUpdateDialog()
                    }
                },
                onSkip = {
                    viewModel.skipVersion(state.info.tag)
                },
                onDismiss = { viewModel.dismissUpdateDialog() }
            )
        }
        is UpdateUiState.Downloading -> {
            DownloadProgressDialog(
                done = state.bytesDownloaded,
                total = state.totalBytes,
                onCancel = { viewModel.cancelDownload() }
            )
        }
        is UpdateUiState.DownloadFailed -> {
            UpdateDialog(
                onDismissRequest = viewModel::dismissUpdateDialog,
                title = stringResource(R.string.update_download_failed),
                content = {
                    Text(
                        text = state.message ?: stringResource(R.string.update_download_failed_hint)
                    )
                },
                actions = {
                    TextButton(
                        text = stringResource(R.string.ui_close),
                        onClick = viewModel::dismissUpdateDialog
                    )
                    TextButton(
                        text = stringResource(R.string.update_open_browser),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        onClick = {
                            viewModel.dismissUpdateDialog()
                            runCatching {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(state.info.pageUrl.ifBlank { viewModel.repoUrl })
                                )
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            )
        }
    }
}

/**
 * Dialog alerting the user to an available application update with release notes.
 *
 * 提示用户存在新可用更新并展示更新日志与版本详情的对话框。
 */
@Composable
internal fun UpdateAvailableDialog(
    info: UpdateInfo,
    isManual: Boolean,
    onUpdate: () -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    UpdateDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.about_new_version, info.tag),
        content = {
            if (info.title.isNotBlank() && info.title != info.tag) {
                Text(info.title, style = MiuixTheme.textStyles.title4)
            }
            if (info.notes.isBlank()) {
                Text(stringResource(R.string.update_notes_empty))
            } else {
                ReleaseNotesMarkdown(info.notes, info.pageUrl)
            }
            val apkSize = info.apk?.size ?: 0L
            if (apkSize > 0L) {
                Text(
                    stringResource(R.string.update_size, Formatter.formatFileSize(context, apkSize)),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary
                )
            }
        },
        actions = {
            if (!isManual) {
                TextButton(
                    text = stringResource(R.string.update_skip),
                    onClick = onSkip
                )
            }
            TextButton(
                text = stringResource(R.string.about_update_cancel),
                onClick = onDismiss
            )
            TextButton(
                text = stringResource(R.string.about_update_now),
                onClick = onUpdate,
                colors = ButtonDefaults.textButtonColorsPrimary()
            )
        }
    )
}

/**
 * Modal progress dialog displaying current APK download progress and byte metrics.
 *
 * 展示当前 APK 下载进度条与字节数统计的模态进度弹窗。
 */
@Composable
internal fun DownloadProgressDialog(
    done: Long,
    total: Long,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val progress = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else null
    UpdateDialog(
        title = stringResource(R.string.update_downloading),
        onDismissRequest = null,
        content = {
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.semantics {
                    progressBarRangeInfo = if (progress == null) ProgressBarRangeInfo.Indeterminate
                    else ProgressBarRangeInfo(progress, 0f..1f)
                }
            )
            Text(
                text = if (progress != null) {
                    stringResource(
                        R.string.update_progress,
                        Formatter.formatFileSize(context, done),
                        Formatter.formatFileSize(context, total),
                        (progress * 100).toInt()
                    )
                } else {
                    Formatter.formatFileSize(context, done)
                },
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceSecondary
            )
        },
        actions = {
            TextButton(text = stringResource(android.R.string.cancel), onClick = onCancel)
        }
    )
}

@Composable
private fun UpdateDialog(
    title: String,
    onDismissRequest: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
    actions: @Composable RowScope.() -> Unit
) {
    MiuixDialog(
        title = title,
        onDismiss = { onDismissRequest?.invoke() },
        properties = DialogProperties(
            dismissOnBackPress = onDismissRequest != null,
            dismissOnClickOutside = onDismissRequest != null
        ),
        scrollContent = false,
        actions = {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                actions()
            }
        }
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 400.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
