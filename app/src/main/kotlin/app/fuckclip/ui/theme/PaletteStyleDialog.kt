package app.fuckclip.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.fuckclip.R
import app.fuckclip.ui.component.MiuixDialog
import com.materialkolor.PaletteStyle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Selection dialog for Material 3 palette style algorithm.
 *
 * Material 3 调色算法风格选择对话框。
 */
@Composable
internal fun PaletteStyleDialog(
    currentStyle: PaletteStyle,
    onStyleSelected: (PaletteStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val styles = listOf(
        PaletteStyle.TonalSpot,
        PaletteStyle.Vibrant,
        PaletteStyle.Expressive,
        PaletteStyle.Neutral,
        PaletteStyle.Monochrome
    )

    MiuixDialog(
        title = stringResource(R.string.theme_style),
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.selectableGroup()) {
            styles.forEach { style ->
                val selected = currentStyle == style
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(selected, role = Role.RadioButton) { onStyleSelected(style) }
                        .padding(horizontal = 8.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected, onClick = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = getPaletteStyleLabel(style), style = MiuixTheme.textStyles.body1)
                }
            }
        }
    }
}

/**
 * Resolves localized display title for a given [PaletteStyle].
 *
 * 解析指定 [PaletteStyle] 的本地化显示标题。
 */
@Composable
internal fun getPaletteStyleLabel(style: PaletteStyle): String {
    return when (style) {
        PaletteStyle.TonalSpot -> stringResource(R.string.theme_variant_tonal_spot)
        PaletteStyle.Vibrant -> stringResource(R.string.theme_variant_vibrant)
        PaletteStyle.Expressive -> stringResource(R.string.theme_variant_expressive)
        PaletteStyle.Neutral -> stringResource(R.string.theme_variant_neutral)
        PaletteStyle.Monochrome -> stringResource(R.string.theme_variant_monochrome)
        else -> style.name
    }
}
