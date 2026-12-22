package app.fuckclip.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fuckclip.R
import org.koin.androidx.compose.koinViewModel
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Screen providing comprehensive appearance and dynamic theme configuration.
 *
 * 外观与动态主题配置界面。
 */
@Composable
fun ThemeScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ThemeViewModel = koinViewModel()
) {
    val colorMode by viewModel.themeColorMode.collectAsStateWithLifecycle()
    val keyColor by viewModel.themeKeyColor.collectAsStateWithLifecycle()
    val paletteStyle by viewModel.themePaletteStyle.collectAsStateWithLifecycle()
    val isFloatingNav by viewModel.isFloatingNavEnabled.collectAsStateWithLifecycle()

    var showStyleDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SmallTopAppBar(
                title = stringResource(R.string.title_theme),
                horizontalPadding = 12.dp,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Theme Preview Card
            ThemePreviewCard()

            // Display / Dark Mode Selection
            ThemeModeSelector(
                currentMode = colorMode,
                onModeSelected = viewModel::setThemeColorMode
            )

            // Color Palette Selection (Dynamic Monet + Preset Colors)
            ThemePaletteSelector(
                selectedKeyColor = keyColor,
                currentPaletteStyle = paletteStyle,
                onKeyColorSelected = viewModel::setThemeKeyColor
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                SuperArrow(
                    title = stringResource(R.string.theme_style),
                    summary = getPaletteStyleLabel(paletteStyle),
                    leftAction = {
                        Icon(
                            imageVector = Icons.Default.Style,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary
                        )
                    },
                    onClick = { showStyleDialog = true }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SuperSwitch(
                    title = stringResource(R.string.theme_floating_nav),
                    summary = stringResource(R.string.theme_floating_nav_summary),
                    checked = isFloatingNav,
                    onCheckedChange = viewModel::setFloatingNavEnabled,
                    leftAction = {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary
                        )
                    }
                )
            }
        }
    }

    if (showStyleDialog) {
        PaletteStyleDialog(
            currentStyle = paletteStyle,
            onStyleSelected = {
                viewModel.setThemePaletteStyle(it)
                showStyleDialog = false
            },
            onDismiss = { showStyleDialog = false }
        )
    }
}
