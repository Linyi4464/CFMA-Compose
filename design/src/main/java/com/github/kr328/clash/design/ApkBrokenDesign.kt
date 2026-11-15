package com.github.kr328.clash.design

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

class ApkBrokenDesign(context: Context) : Design<ApkBrokenDesign.Request>(context) {
    data class Request(val url: String)

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            BrokenScreen(
                onOpen = { url -> requests.trySend(Request(url)) },
            )
        }
    }

    override val root: View
        get() = content
}

@Composable
private fun BrokenScreen(onOpen: (String) -> Unit) {
    val context = LocalContext.current

    CouiTheme(darkTheme = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val url = context.getString(R.string.meta_github_url)

        Column(
            Modifier
                .fillMaxSize()
                .background(colors.background).systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CouiPageDefaults.horizontalMargin, vertical = 16.dp)
        ) {
            Text(
                text = context.getString(R.string.application_broken),
                kind = CouiTextKind.TopBar,
                color = colors.title,
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = context.getString(R.string.application_broken_tips),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
            )

            Spacer(Modifier.height(16.dp))

            Group(title = context.getString(R.string.reinstall)) {
                Item(
                    icon = {
                        Image(
                            painter = painterResource(R.drawable.ic_baseline_publish),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.accent),
                            modifier = Modifier.size(CouiPageDefaults.iconSize),
                        )
                    },
                    summary = {
                        Text(text = url, kind = CouiTextKind.ItemSummary, color = colors.summary)
                    },
                    trailing = {
                        Image(
                            painter = painterResource(R.drawable.ic_coui_chevron),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = { onOpen(url) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = context.getString(R.string.github_releases),
                        kind = CouiTextKind.ItemTitle,
                        color = colors.title,
                    )
                }
            }
        }
    }
}
