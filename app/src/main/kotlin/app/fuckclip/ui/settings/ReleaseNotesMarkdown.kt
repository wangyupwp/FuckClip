package app.fuckclip.ui.settings

import android.util.TypedValue
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.LinkResolverDef
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration
import io.noties.markwon.core.MarkwonTheme
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tables.TableAwareMovementMethod
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.movement.MovementMethodPlugin
import java.net.URI
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun ReleaseNotesMarkdown(source: String, releaseUrl: String) {
    val context = LocalContext.current
    val colors = MiuixTheme.colorScheme
    val textColor = colors.onSurface.toArgb()
    val linkColor = colors.primary.toArgb()
    val codeBackground = colors.onSurface.copy(alpha = 0.08f).toArgb()
    val textSize = with(LocalDensity.current) { MiuixTheme.textStyles.body2.fontSize.toPx() }

    val renderer = remember(context, releaseUrl, codeBackground, linkColor) {
        Markwon.builder(context)
            .usePlugin(StrikethroughPlugin.create())
            .usePlugin(TablePlugin.create { it.tableHeaderRowBackgroundColor(codeBackground) })
            .usePlugin(MovementMethodPlugin.create(TableAwareMovementMethod.create()))
            .usePlugin(object : AbstractMarkwonPlugin() {
                override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                    val browser = LinkResolverDef()
                    builder.linkResolver { view, destination ->
                        val url = runCatching {
                            val link = URI(destination)
                            if (link.isAbsolute) link else URI(releaseUrl).resolve(link)
                        }.getOrNull()
                        if (url?.host != null && url.scheme.lowercase() in setOf("http", "https")) {
                            browser.resolve(view, url.toASCIIString())
                        }
                    }
                }

                override fun configureTheme(builder: MarkwonTheme.Builder) {
                    builder.linkColor(linkColor)
                        .codeBackgroundColor(codeBackground)
                        .codeBlockBackgroundColor(codeBackground)
                }
            })
            .build()
    }
    val content = remember(renderer, source, textSize, textColor) { renderer.toMarkdown(source) }

    AndroidView(
        factory = {
            TextView(it).apply {
                includeFontPadding = false
                setLineSpacing(0f, 1.2f)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        update = { view ->
            view.setTextColor(textColor)
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
            if (view.tag !== content) {
                renderer.setParsedMarkdown(view, content)
                view.tag = content
            }
        }
    )
}
