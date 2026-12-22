package app.fuckclip.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.fuckclip.R
import app.fuckclip.data.SettingsRepository
import app.fuckclip.ui.home.HomeScreen
import app.fuckclip.ui.log.LogScreen
import app.fuckclip.ui.settings.SettingsScreen
import app.fuckclip.ui.settings.UpdateDialogHost
import app.fuckclip.ui.theme.ThemeScreen
import app.fuckclip.ui.whitelist.WhitelistScreen
import org.koin.compose.koinInject
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.G2RoundedCornerShape

/**
 * Enumeration of navigation destinations available in the bottom navigation bar.
 *
 * 底部导航栏中可用的导航目标枚举。
 */
sealed class Screen(
    /**
     * Unique navigation route path string.
     *
     * 唯一的导航路由路径字符串。
     */
    val route: String,

    /**
     * Icon displayed for this navigation destination.
     *
     * 该导航目标所展示的图标。
     */
    val icon: ImageVector,

    /**
     * String resource ID for the destination title.
     *
     * 目标页面标题的字符串资源 ID。
     */
    @param:StringRes val titleRes: Int
) {
    /**
     * Home dashboard destination.
     *
     * 首页仪表盘导航目标。
     */
    object Home : Screen("home", Icons.Default.Home, R.string.title_home)

    /**
     * Application whitelist and rule management destination.
     *
     * 应用白名单与规则管理导航目标。
     */
    object Whitelist : Screen("whitelist", Icons.Default.Checklist, R.string.title_app)

    /**
     * Interception and access logs history destination.
     *
     * 拦截与放行历史记录导航目标。
     */
    object Log : Screen("log", Icons.Default.History, R.string.title_history)

    /**
     * Settings, theme, and about destination.
     *
     * 设置、主题与关于导航目标。
     */
    object Settings : Screen("settings", Icons.Default.Settings, R.string.title_settings)
}

private val navItems = listOf(
    Screen.Home,
    Screen.Whitelist,
    Screen.Log,
    Screen.Settings
)

/**
 * Main application navigation graph hosting the bottom navigation bar and page destinations.
 *
 * 承载底部导航栏与各页面导航目标的主导航图组件。
 */
@Composable
fun MainNavHost(
    modifier: Modifier = Modifier,
    settingsRepository: SettingsRepository = koinInject()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isFloatingNav by settingsRepository.isFloatingNavEnabled.collectAsStateWithLifecycle()

    fun navigateToTab(screen: Screen) {
        if (currentRoute == screen.route) return
        navController.navigate(screen.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (navItems.any { it.route == currentRoute }) {
                MainNavigationBar(currentRoute, isFloatingNav, ::navigateToTab)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToTheme = { navController.navigate("theme") },
                    onNavigateToWhitelist = { navigateToTab(Screen.Whitelist) },
                    onNavigateToLog = { navigateToTab(Screen.Log) }
                )
            }
            composable(Screen.Whitelist.route) {
                WhitelistScreen()
            }
            composable(Screen.Log.route) {
                LogScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onNavigateToTheme = { navController.navigate("theme") })
            }
            composable("theme") {
                ThemeScreen(onBack = { navController.popBackStack() })
            }
        }

        UpdateDialogHost()
    }
}

@Composable
private fun MainNavigationBar(
    currentRoute: String?,
    floating: Boolean,
    onSelect: (Screen) -> Unit
) {
    val colors = MiuixTheme.colorScheme
    if (floating) {
        Surface(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            shape = G2RoundedCornerShape(28.dp),
            color = colors.surfaceContainer,
            border = BorderStroke(0.75.dp, colors.dividerLine),
            shadowElevation = 4.dp
        ) {
            NavigationItems(currentRoute, floating = true, onSelect = onSelect)
        }
    } else {
        Surface(color = colors.surfaceContainer) {
            Column(Modifier.navigationBarsPadding()) {
                HorizontalDivider()
                NavigationItems(currentRoute, floating = false, onSelect = onSelect)
            }
        }
    }
}

@Composable
private fun NavigationItems(
    currentRoute: String?,
    floating: Boolean,
    onSelect: (Screen) -> Unit
) {
    val colors = MiuixTheme.colorScheme
    Row(Modifier.fillMaxWidth().selectableGroup()) {
        navItems.forEach { screen ->
            val selected = currentRoute == screen.route
            val label = stringResource(screen.titleRes)
            val tint = if (selected) colors.primary else colors.onSurfaceSecondary

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(G2RoundedCornerShape(16.dp))
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(screen) })
                    .heightIn(min = if (floating) 56.dp else 64.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = screen.icon,
                    contentDescription = if (floating) label else null,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
                if (!floating) {
                    Text(
                        text = label,
                        color = tint,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
