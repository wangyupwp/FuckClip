package app.fuckclip.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.materialkolor.PaletteStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/**
 * Composition local providing the active [ColorMode] down the composable tree.
 *
 * 向 Composable 组件树向下传递当前生效 [ColorMode] 的局部组合对象。
 */
val LocalColorMode = staticCompositionLocalOf { ColorMode.SYSTEM }

/**
 * Checks whether the current display theme should be rendered in dark mode.
 *
 * 检查当前显示主题是否应以深色模式渲染。
 */
@Composable
@ReadOnlyComposable
fun isInDarkTheme(): Boolean {
    val mode = LocalColorMode.current
    return when {
        mode.isDark -> true
        mode == ColorMode.LIGHT -> false
        else -> isSystemInDarkTheme()
    }
}

/**
 * 为 Miuix 界面提供动态配色，并为 Material 组件共享相同的背景和表面色。
 */
@Composable
fun FuckClipTheme(
    colorMode: ColorMode = ColorMode.SYSTEM,
    keyColor: Int = 0,
    paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val darkTheme = colorMode.isDark || (colorMode.isSystem && systemDark)
    val amoledMode = colorMode.isAmoled

    val seedColor = if (keyColor == 0) Color.Unspecified else Color(keyColor)
    val baseScheme = rememberFuckClipColorScheme(
        seedColor = seedColor,
        isDark = darkTheme,
        isAmoled = amoledMode,
        paletteStyle = paletteStyle
    )
    val miuixDefaults = remember(darkTheme, amoledMode) {
        val defaults = if (darkTheme) darkColorScheme() else lightColorScheme()
        if (amoledMode) {
            defaults.copy(
                surface = Color.Black,
                surfaceVariant = Color.Black,
                surfaceContainer = Color.Black,
                surfaceContainerHigh = Color.Black,
                surfaceContainerHighest = Color.Black
            )
        } else {
            defaults
        }
    }
    val animatedScheme = baseScheme.copy(
        background = miuixDefaults.background,
        onBackground = miuixDefaults.onBackground,
        surface = miuixDefaults.surface,
        onSurface = miuixDefaults.onSurface,
        surfaceVariant = miuixDefaults.surfaceVariant,
        onSurfaceVariant = miuixDefaults.onSurfaceSecondary,
        surfaceDim = miuixDefaults.background,
        surfaceBright = miuixDefaults.surfaceContainerHighest,
        surfaceContainerLowest = miuixDefaults.background,
        surfaceContainerLow = miuixDefaults.surface,
        surfaceContainer = miuixDefaults.surfaceContainer,
        surfaceContainerHigh = miuixDefaults.surfaceContainerHigh,
        surfaceContainerHighest = miuixDefaults.surfaceContainerHighest,
        outlineVariant = miuixDefaults.dividerLine
    ).animateAsState()
    val miuixScheme = remember(miuixDefaults, animatedScheme) {
        val accent = animatedScheme.primary
        val mutedAccent = lerp(animatedScheme.surface, accent, 0.28f)
        miuixDefaults.copy(
            primary = accent,
            onPrimary = animatedScheme.onPrimary,
            primaryVariant = accent,
            onPrimaryVariant = animatedScheme.primaryContainer,
            disabledPrimary = mutedAccent,
            disabledPrimaryButton = mutedAccent,
            disabledPrimarySlider = mutedAccent,
            primaryContainer = animatedScheme.primaryContainer,
            onPrimaryContainer = animatedScheme.onPrimaryContainer,
            tertiaryContainer = animatedScheme.primaryContainer,
            onTertiaryContainer = animatedScheme.onPrimaryContainer,
            tertiaryContainerVariant = animatedScheme.primaryContainer,
            background = animatedScheme.background,
            onBackground = animatedScheme.onBackground,
            surface = animatedScheme.surface,
            onSurface = animatedScheme.onSurface,
            surfaceVariant = animatedScheme.surfaceVariant,
            surfaceContainer = animatedScheme.surfaceContainer,
            surfaceContainerHigh = animatedScheme.surfaceContainerHigh,
            surfaceContainerHighest = animatedScheme.surfaceContainerHighest
        )
    }

    LaunchedEffect(darkTheme) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalColorMode provides colorMode,
        LocalContentColor provides animatedScheme.onBackground
    ) {
        MaterialTheme(colorScheme = animatedScheme) {
            MiuixTheme(colors = miuixScheme, content = content)
        }
    }
}
