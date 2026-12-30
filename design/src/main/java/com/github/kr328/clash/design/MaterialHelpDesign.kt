package com.github.kr328.clash.design

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialLinkRow
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.isCouiDarkTheme

/** Material You 版本的「帮助」。 */
@Composable
internal fun MaterialHelpScreen(
    onBack: () -> Unit,
    openLink: (Uri) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    MaterialPageScaffold(
        title = context.getString(R.string.help),
        dark = dark,
        onBack = onBack,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = android.text.Html.fromHtml(
                    context.getString(R.string.tips_help),
                    android.text.Html.FROM_HTML_MODE_LEGACY,
                ).toString(),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            MaterialSection(context.getString(R.string.document))

            MaterialGroup {
                row {
                    MaterialLinkRow(
                        title = context.getString(R.string.clash_wiki),
                        url = context.getString(R.string.clash_wiki_url),
                    ) { openLink(Uri.parse(context.getString(R.string.clash_wiki_url))) }
                }
                row {
                    MaterialLinkRow(
                        title = context.getString(R.string.clash_meta_wiki),
                        url = context.getString(R.string.clash_meta_wiki_url),
                    ) { openLink(Uri.parse(context.getString(R.string.clash_meta_wiki_url))) }
                }
            }

            MaterialSection(context.getString(R.string.sources))

            MaterialGroup {
                row {
                    MaterialLinkRow(
                        title = context.getString(R.string.clash_meta_core),
                        url = context.getString(R.string.clash_meta_core_url),
                    ) { openLink(Uri.parse(context.getString(R.string.clash_meta_core_url))) }
                }
                row {
                    MaterialLinkRow(
                        title = context.getString(R.string.clash_meta_for_android),
                        url = context.getString(R.string.meta_github_url),
                    ) { openLink(Uri.parse(context.getString(R.string.meta_github_url))) }
                }
            }

            MaterialBottomSpacer()
        }
    }
}
