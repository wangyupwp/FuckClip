package app.fuckclip.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.fuckclip.R
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.G2RoundedCornerShape

/**
 * Header banner card displaying application title, version metadata, and active protection pill.
 *
 * 顶部横幅卡片，展示应用标题、版本信息以及防护状态胶囊。
 */
@Composable
internal fun HeroHeaderCard(
    versionName: String,
    versionCode: Long,
    masterEnabled: Boolean
) {
    val colors = MiuixTheme.colorScheme
    val textColor = if (masterEnabled) colors.onPrimaryContainer else colors.onSurface
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(
            color = if (masterEnabled) colors.primaryContainer else colors.surface,
            contentColor = textColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MiuixTheme.textStyles.title2,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.ui_version_badge, versionName, versionCode),
                style = MiuixTheme.textStyles.body2,
                color = textColor.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = G2RoundedCornerShape(12.dp),
                color = if (masterEnabled) {
                    colors.primary.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                }
            ) {
                Text(
                    text = if (masterEnabled) {
                        stringResource(R.string.dashboard_status_pill)
                    } else {
                        stringResource(R.string.dashboard_status_pill_paused)
                    },
                    style = MiuixTheme.textStyles.footnote1,
                    fontWeight = FontWeight.SemiBold,
                    color = if (masterEnabled) {
                        textColor
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Header title text for a settings section category.
 *
 * 设置分类组的分区标题文本。
 */
@Composable
internal fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        SmallTitle(
            text = title,
            modifier = Modifier.semantics { heading() },
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        )
        Card(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * Clickable row item with icon, title, subtitle, and chevron navigation indicator.
 *
 * 具有图标、主标题、副标题与右箭头指示器的可点击设置行。
 */
@Composable
internal fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    SuperArrow(
        title = title,
        summary = subtitle,
        leftAction = { SettingsRowIcon(icon) },
        onClick = onClick
    )
}

/**
 * Toggleable settings row item containing a switch widget.
 *
 * 带有开关切换控件的设置项展示行。
 */
@Composable
internal fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    SuperSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        summary = subtitle,
        leftAction = { SettingsRowIcon(icon) }
    )
}

@Composable
private fun SettingsRowIcon(icon: ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.padding(end = 12.dp),
        tint = MiuixTheme.colorScheme.primary
    )
}

/**
 * Presentation row for contributor attribution and developer credits.
 *
 * 展现贡献者致谢与开发者信息的展示行。
 */
@Composable
internal fun SettingsCreditRow(
    title: String,
    name: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            tint = MiuixTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = name,
            style = MiuixTheme.textStyles.body1,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
    }
}
