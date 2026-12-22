package app.fuckclip.ui.log

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.fuckclip.R
import app.fuckclip.core.model.HookLog
import app.fuckclip.ui.component.MiuixDialog
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.G2RoundedCornerShape

/**
 * Detail dialog displaying complete clipboard text with character count and one-click copy capability.
 *
 * 展示完整剪贴板文本、字符计数与一键复制功能的详情弹窗组件。
 */
@Composable
internal fun ClipboardContentDetailDialog(
    log: HookLog,
    context: Context,
    onDismiss: () -> Unit
) {
    val text = log.content.orEmpty()
    val isWrite = log.action.equals("WRITE", ignoreCase = true)

    MiuixDialog(
        title = stringResource(R.string.log_dialog_title),
        onDismiss = onDismiss,
        dismissText = stringResource(R.string.ui_close),
        confirmText = if (text.isNotEmpty()) stringResource(R.string.ui_copy) else null,
        onConfirm = {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("Clipboard", text))
            Toast.makeText(context, context.getString(R.string.ui_copied_to_clipboard), Toast.LENGTH_SHORT).show()
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = log.appName ?: log.packageName,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            ActionDirectionBadge(isWrite = isWrite, allowed = log.allowed)
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (log.count > 1) {
            Text(
                text = stringResource(R.string.log_dialog_count, log.count),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (text.isNotEmpty()) {
            Text(
                text = stringResource(R.string.log_dialog_char_count, text.length),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = G2RoundedCornerShape(12.dp),
                color = MiuixTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                SelectionContainer {
                    Text(
                        text = text,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else {
            Text(
                text = stringResource(R.string.log_empty_content),
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}
