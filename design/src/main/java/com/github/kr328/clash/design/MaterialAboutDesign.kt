package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialLinkRow
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.isCouiDarkTheme

/** Material You 版本的「关于」页。 */
@Composable
internal fun MaterialAboutScreen(
    version: String?,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    MaterialPageScaffold(
        title = context.getString(R.string.about),
        dark = dark,
        onBack = onBack,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                AndroidView(
                    factory = { ctx ->
                        android.widget.ImageView(ctx).apply {
                            setImageDrawable(ctx.applicationInfo.loadIcon(ctx.packageManager))
                            val px = (96 * ctx.resources.displayMetrics.density).toInt()
                            layoutParams = android.view.ViewGroup.LayoutParams(px, px)
                            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                        }
                    },
                    modifier = Modifier.size(96.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = context.getString(R.string.application_name),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = version?.let { "v$it" } ?: "",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))

            MaterialSection(context.getString(R.string.sources))

            MaterialGroup {
                row {
                    MaterialLinkRow(
                        title = "CMFA Compose（本项目）",
                        url = "github.com/Linyi4464/CFMA-Compose",
                    ) { onOpenLink("https://github.com/Linyi4464/CFMA-Compose") }
                }
                row {
                    MaterialLinkRow(
                        title = "Clash Meta for Android（上游）",
                        url = "github.com/MetaCubeX/ClashMetaForAndroid",
                    ) { onOpenLink("https://github.com/MetaCubeX/ClashMetaForAndroid") }
                }
                row {
                    MaterialLinkRow(
                        title = "COUI",
                        url = "github.com/ItosEO/COUI-Kit",
                    ) { onOpenLink("https://github.com/ItosEO/COUI-Kit") }
                }
                row {
                    MaterialLinkRow(
                        title = "Miuix",
                        url = "github.com/compose-miuix-ui/miuix",
                    ) { onOpenLink("https://github.com/compose-miuix-ui/miuix") }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = context.getString(R.string.tips_help_plain),
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
