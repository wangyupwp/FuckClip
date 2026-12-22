package app.fuckclip.ui.log

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.annotation.StringRes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fuckclip.R
import app.fuckclip.core.model.HookLog
import app.fuckclip.ui.SearchField
import app.fuckclip.ui.component.MiuixDialog
import org.koin.androidx.compose.koinViewModel
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Screen displaying the history of clipboard read and write access records.
 *
 * 显示剪贴板读取与写入访问使用记录界面的 Composable 组件。
 */
@Composable
fun LogScreen(
    viewModel: LogViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val allLogs by viewModel.logs.collectAsStateWithLifecycle()
    val logs by viewModel.displayedLogs.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterMode by viewModel.filterMode.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dateFormat = rememberDateFormat()

    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showArchive by remember { mutableStateOf(false) }
    var selectedLogForDetail by remember { mutableStateOf<HookLog?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        SmallTopAppBar(
            title = stringResource(R.string.title_history),
            horizontalPadding = 0.dp,
            defaultWindowInsetsPadding = false,
            actions = {
                TextButton(onClick = { showArchive = true }) {
                    Text(stringResource(R.string.log_archive_title))
                }
                if (allLogs.isNotEmpty()) {
                    IconButton(onClick = { showClearConfirmDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = stringResource(R.string.options_clear_history),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (allLogs.isNotEmpty()) {
            // Search bar
            SearchField(query = searchQuery, onQueryChange = viewModel::setSearchQuery)

            Spacer(modifier = Modifier.height(10.dp))

            // Direction and outcome filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LogFilterMode.entries.forEach { mode ->
                    FilterChip(
                        selected = filterMode == mode,
                        onClick = { viewModel.setFilterMode(mode) },
                        label = { Text(stringResource(mode.labelRes())) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (allLogs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.empty_record_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.empty_record_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else if (logs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.log_filter_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs, key = { it.id }, contentType = { "log" }) { log ->
                    LogRecordCard(
                        log = log,
                        context = context,
                        dateFormat = dateFormat,
                        onClick = { selectedLogForDetail = log }
                    )
                }
            }
        }
    }

    if (showArchive) {
        LogArchiveDialog(viewModel, dateFormat, onDismiss = { showArchive = false })
    }

    // Detail Dialog for Full Content View
    selectedLogForDetail?.let { log ->
        ClipboardContentDetailDialog(
            log = log,
            context = context,
            onDismiss = { selectedLogForDetail = null }
        )
    }

    // Clear History Confirmation Dialog
    if (showClearConfirmDialog) {
        MiuixDialog(
            title = stringResource(R.string.settings_clear_history_confirm),
            onDismiss = { showClearConfirmDialog = false },
            actions = {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiuixTextButton(
                        text = stringResource(android.R.string.cancel),
                        onClick = { showClearConfirmDialog = false },
                        modifier = Modifier.weight(1f),
                        minHeight = 48.dp
                    )
                    MiuixTextButton(
                        text = stringResource(android.R.string.ok),
                        onClick = {
                            viewModel.clearLogs()
                            showClearConfirmDialog = false
                        },
                        modifier = Modifier.weight(1f),
                        minHeight = 48.dp,
                        colors = ButtonDefaults.textButtonColors(
                            color = MaterialTheme.colorScheme.errorContainer,
                            textColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    )
                }
            }
        ) {
            Text(stringResource(R.string.log_clear_including_archive))
        }
    }
}

@Composable
private fun rememberDateFormat(): SimpleDateFormat {
    return remember { SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault()) }
}

/**
 * Localized chip label resource for a history filter mode.
 *
 * 使用记录筛选模式对应的本地化标签资源。
 */
@StringRes
private fun LogFilterMode.labelRes(): Int = when (this) {
    LogFilterMode.ALL -> R.string.whitelist_filter_all
    LogFilterMode.READ -> R.string.ui_rule_read
    LogFilterMode.WRITE -> R.string.ui_rule_write
    LogFilterMode.ALLOWED -> R.string.ui_action_allowed
    LogFilterMode.DENIED -> R.string.ui_action_denied
}
