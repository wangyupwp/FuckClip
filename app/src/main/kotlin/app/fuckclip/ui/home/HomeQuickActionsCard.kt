package app.fuckclip.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SecurityUpdateGood
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.fuckclip.R
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.utils.G2RoundedCornerShape

/**
 * Quick access shortcuts card for navigation to Whitelist, Log, and Theme screens.
 *
 * 快捷功能入口卡片，支持快速跳转至白名单、拦截日志以及主题页面。
 */
@Composable
internal fun QuickActionsCard(
    onNavigateToWhitelist: () -> Unit,
    onNavigateToLog: () -> Unit,
    onNavigateToTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.dashboard_section_quick),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp
        ) {
            QuickActionRow(
                icon = Icons.Default.SecurityUpdateGood,
                title = stringResource(R.string.title_app),
                subtitle = stringResource(R.string.dashboard_quick_apps_desc),
                onClick = onNavigateToWhitelist
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            QuickActionRow(
                icon = Icons.Default.History,
                title = stringResource(R.string.title_history),
                subtitle = stringResource(R.string.dashboard_quick_history_desc),
                onClick = onNavigateToLog
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            QuickActionRow(
                icon = Icons.Default.Palette,
                title = stringResource(R.string.title_theme),
                subtitle = stringResource(R.string.dashboard_quick_theme_desc),
                onClick = onNavigateToTheme
            )
        }
    }
}

/**
 * Single row inside the quick actions card.
 *
 * 快捷控制卡片内的单行项目。
 */
@Composable
private fun QuickActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    SuperArrow(
        title = title,
        summary = subtitle,
        leftAction = {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(G2RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        onClick = onClick
    )
}
