package com.github.kr328.clash.design

import top.yukonga.miuix.kmp.icon.MiuixIcons
import android.app.Activity
import android.content.Context
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

class HelpDesign(
    context: Context,
    private val openLink: (Uri) -> Unit,
) : Design<Unit>(context) {
    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            if (com.github.kr328.clash.design.ui.currentUiStyle(context)
                == com.github.kr328.clash.design.model.UiStyle.Material
            ) {
                MaterialHelpScreen(
                    onBack = { (context as? Activity)?.onBackPressed() },
                    openLink = openLink,
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixHelpScreen(
                    onBack = { (context as? Activity)?.onBackPressed() },
                    openLink = openLink,
                )
            } else {
                HelpScreen(
                    onBack = { (context as? Activity)?.onBackPressed() },
                    openLink = openLink,
                )
            }
        }
    }

    override val root: View
        get() = content
}

@Composable
private fun HelpScreen(onBack: () -> Unit, openLink: (Uri) -> Unit) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val backdrop = rememberCouiBackdrop()
        val scroll = rememberScrollState()
        val behavior =
            com.itos.coui.topappbar.CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(scroll)

        Box(
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .nestedScroll(behavior.nestedScrollConnection)
        ) {
            Box(Modifier.fillMaxSize().couiBackdrop(backdrop).background(colors.background)) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll)
                        .padding(bottom = 32.dp)
                ) {
                    Spacer(
                        Modifier.height(
                            110.dp + com.github.kr328.clash.design.ui.couiStatusBarTop()
                        )
                    )

            Text(
                text = android.text.Html.fromHtml(
                    context.getString(R.string.tips_help),
                    android.text.Html.FROM_HTML_MODE_LEGACY,
                ).toString(),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
                modifier = Modifier.padding(horizontal = CouiPageDefaults.horizontalMargin, vertical = 8.dp),
            )

            Group(title = context.getString(R.string.document)) {
                LinkRow(R.string.clash_wiki, R.string.clash_wiki_url, colors.accent, openLink, context)
                Divider()
                LinkRow(R.string.clash_meta_wiki, R.string.clash_meta_wiki_url, colors.accent, openLink, context)
            }

            Group(title = context.getString(R.string.sources)) {
                LinkRow(R.string.clash_meta_core, R.string.clash_meta_core_url, colors.accent, openLink, context)
                Divider()
                LinkRow(R.string.clash_meta_for_android, R.string.meta_github_url, colors.accent, openLink, context)
            }
                }
            }

            com.github.kr328.clash.design.ui.CouiLargeTopBarActions(
                backdrop = backdrop,
                scrollBehavior = behavior,
                modifier = Modifier.align(Alignment.TopCenter),
                onBack = onBack,
                title = context.getString(R.string.help),
            )
        }
    }
}

@Composable
private fun LinkRow(
    titleRes: Int,
    urlRes: Int,
    tint: androidx.compose.ui.graphics.Color,
    openLink: (Uri) -> Unit,
    context: Context,
) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        icon = {
            Image(
                painter = painterResource(R.drawable.ic_baseline_help_center),
                contentDescription = null,
                colorFilter = ColorFilter.tint(tint),
                modifier = Modifier.size(CouiPageDefaults.iconSize),
            )
        },
        summary = {
            Text(
                text = context.getString(urlRes),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
            )
        },
        trailing = {
            Image(
                painter = painterResource(R.drawable.ic_coui_chevron),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                modifier = Modifier.size(18.dp),
            )
        },
        onClick = { openLink(Uri.parse(context.getString(urlRes))) },
    ) {
        Text(text = context.getString(titleRes), kind = CouiTextKind.ItemTitle, color = colors.title)
    }
}

@Composable
private fun MiuixHelpScreen(onBack: () -> Unit, openLink: (Uri) -> Unit) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        val scroll = rememberScrollState()

        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.help),
            onBack = onBack,
        ) { _, padding ->
            androidx.compose.foundation.layout.Column(
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 24.dp)
            ) {
                top.yukonga.miuix.kmp.basic.Text(
                    text = android.text.Html.fromHtml(
                        context.getString(R.string.tips_help),
                        android.text.Html.FROM_HTML_MODE_LEGACY,
                    ).toString(),
                    fontSize = 13.sp,
                    color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )

                top.yukonga.miuix.kmp.basic.SmallTitle(
                    text = context.getString(R.string.document)
                )

                top.yukonga.miuix.kmp.basic.Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixHelpLink(R.string.clash_wiki, R.string.clash_wiki_url, openLink)
                    MiuixHelpLink(R.string.clash_meta_wiki, R.string.clash_meta_wiki_url, openLink)
                }

                top.yukonga.miuix.kmp.basic.SmallTitle(
                    text = context.getString(R.string.sources)
                )

                top.yukonga.miuix.kmp.basic.Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixHelpLink(R.string.clash_meta_core, R.string.clash_meta_core_url, openLink)
                    MiuixHelpLink(R.string.clash_meta_for_android, R.string.meta_github_url, openLink)
                }
            }
        }
    }
}

@Composable
private fun MiuixHelpLink(labelRes: Int, urlRes: Int, openLink: (Uri) -> Unit) {
    val context = LocalContext.current
    top.yukonga.miuix.kmp.preference.ArrowPreference(
        title = context.getString(labelRes),
        summary = context.getString(urlRes),
        onClick = { openLink(Uri.parse(context.getString(urlRes))) },
    )
}
