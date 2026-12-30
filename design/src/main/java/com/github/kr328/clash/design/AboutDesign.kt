package com.github.kr328.clash.design

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Link
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.kr328.clash.design.ui.rememberMiuixIcon
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.github.kr328.clash.design.ui.couiStatusBarTop
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

class AboutDesign(
    context: Context,
    private val version: String?,
) : Design<AboutDesign.Request>(context) {
    sealed class Request {
        data class OpenLink(val url: String) : Request()
    }

    private val state: MutableState<String?> = mutableStateOf(version)

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            val uiStyle = com.github.kr328.clash.design.ui.currentUiStyle(context)
            if (uiStyle == com.github.kr328.clash.design.model.UiStyle.Material) {
                MaterialAboutScreen(
                    version = state.value,
                    onBack = { (context as? android.app.Activity)?.onBackPressed() },
                    onOpenLink = { url -> requests.trySend(Request.OpenLink(url)) },
                )
                return@setContent
            }
            if (uiStyle == com.github.kr328.clash.design.model.UiStyle.Miuix) {
                MiuixAboutScreen(
                    version = state.value,
                    onBack = { (context as? android.app.Activity)?.onBackPressed() },
                    onOpenLink = { url -> requests.trySend(Request.OpenLink(url)) },
                )
            } else {
                AboutScreen(
                    version = state.value,
                    onBack = { (context as? android.app.Activity)?.onBackPressed() },
                    onOpenLink = { url -> requests.trySend(Request.OpenLink(url)) },
                )
            }
        }
    }

    override val root: View
        get() = content
}

@Composable
private fun AboutLinkRow(
    title: String,
    url: String,
    colors: com.itos.coui.layout.CouiPageColors,
    onClick: () -> Unit,
) {
    Item(
        icon = {
            Image(
                painter = painterResource(R.drawable.ic_baseline_info),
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
        onClick = onClick,
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }
}

@Composable
private fun AboutScreen(
    version: String?,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val backdrop = rememberCouiBackdrop()
        val statusTop = couiStatusBarTop()
        val scroll = rememberScrollState()
        val behavior =
            com.itos.coui.topappbar.CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(scroll)

        ProvideCouiBackdrop(backdrop) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .nestedScroll(behavior.nestedScrollConnection)
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .couiBackdrop(backdrop)
                        .background(colors.background)
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(scroll)
                            .padding(bottom = 32.dp)
                    ) {
                        Spacer(Modifier.height(110.dp + statusTop))

                        Spacer(Modifier.height(24.dp))

                        Box(
                            Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    ImageView(ctx).apply {
                                        setImageDrawable(ctx.applicationInfo.loadIcon(ctx.packageManager))
                                        val px = (96 * ctx.resources.displayMetrics.density).toInt()
                                        layoutParams = ViewGroup.LayoutParams(px, px)
                                        scaleType = ImageView.ScaleType.FIT_CENTER
                                    }
                                },
                                modifier = Modifier.size(96.dp),
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            BasicText(
                                text = context.getString(R.string.application_name),
                                style = TextStyle(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.title,
                                ),
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = version?.let { "v$it" } ?: "",
                                kind = CouiTextKind.ItemSummary,
                                color = colors.summary,
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        Group(title = "开源项目") {
                            AboutLinkRow(
                                title = "CMFA Compose（本项目）",
                                url = "github.com/Linyi4464/CFMA-Compose",
                                colors = colors,
                            ) { onOpenLink("https://github.com/Linyi4464/CFMA-Compose") }

                            Divider()

                            AboutLinkRow(
                                title = "Clash Meta for Android（上游）",
                                url = "github.com/MetaCubeX/ClashMetaForAndroid",
                                colors = colors,
                            ) { onOpenLink("https://github.com/MetaCubeX/ClashMetaForAndroid") }

                            Divider()

                            AboutLinkRow(
                                title = "COUI",
                                url = "github.com/ItosEO/COUI-Kit",
                                colors = colors,
                            ) { onOpenLink("https://github.com/ItosEO/COUI-Kit") }

                            Divider()

                            AboutLinkRow(
                                title = "Miuix",
                                url = "github.com/compose-miuix-ui/miuix",
                                colors = colors,
                            ) { onOpenLink("https://github.com/compose-miuix-ui/miuix") }
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = context.getString(R.string.tips_help_plain),
                            kind = CouiTextKind.ItemSummary,
                            color = colors.summary,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }

                com.github.kr328.clash.design.ui.CouiLargeTopBarActions(
                    backdrop = backdrop,
                    scrollBehavior = behavior,
                    modifier = Modifier.align(Alignment.TopCenter),
                    onBack = onBack,
                    title = context.getString(R.string.about),
                )
            }
        }
    }
}

@Composable
private fun MiuixAboutScreen(
    version: String?,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        val aboutScroll = rememberScrollState()

        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.about),
            onBack = onBack,
        ) { _, padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(aboutScroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 24.dp)
            ) {
                Spacer(Modifier.height(12.dp))

                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AndroidView(
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                setImageDrawable(ctx.applicationInfo.loadIcon(ctx.packageManager))
                                val px = (96 * ctx.resources.displayMetrics.density).toInt()
                                layoutParams = ViewGroup.LayoutParams(px, px)
                                scaleType = ImageView.ScaleType.FIT_CENTER
                            }
                        },
                        modifier = Modifier.size(96.dp),
                    )
                }

                Spacer(Modifier.height(12.dp))

                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = context.getString(R.string.application_name),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(Modifier.height(4.dp))

                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = version?.let { "v$it" } ?: "",
                        fontSize = 14.sp,
                        color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }

                Spacer(Modifier.height(12.dp))

                top.yukonga.miuix.kmp.basic.SmallTitle(text = "开源项目")

                top.yukonga.miuix.kmp.basic.Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    MiuixAboutLink(
                        title = "CMFA Compose（本项目）",
                        url = "github.com/Linyi4464/CFMA-Compose",
                    ) { onOpenLink("https://github.com/Linyi4464/CFMA-Compose") }

                    MiuixAboutLink(
                        title = "Clash Meta for Android（上游）",
                        url = "github.com/MetaCubeX/ClashMetaForAndroid",
                    ) { onOpenLink("https://github.com/MetaCubeX/ClashMetaForAndroid") }

                    MiuixAboutLink(
                        title = "COUI",
                        url = "github.com/ItosEO/COUI-Kit",
                    ) { onOpenLink("https://github.com/ItosEO/COUI-Kit") }

                    MiuixAboutLink(
                        title = "Miuix",
                        url = "github.com/compose-miuix-ui/miuix",
                    ) { onOpenLink("https://github.com/compose-miuix-ui/miuix") }
                }

                Spacer(Modifier.height(16.dp))

                top.yukonga.miuix.kmp.basic.Text(
                    text = context.getString(R.string.tips_help_plain),
                    fontSize = 13.sp,
                    color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun MiuixAboutLink(
    title: String,
    url: String,
    onClick: () -> Unit,
) {
    top.yukonga.miuix.kmp.preference.ArrowPreference(
        title = title,
        summary = url,
        startAction = {
            Image(
                imageVector = rememberMiuixIcon(MiuixIcons.Symbol.Link),
                contentDescription = null,
                colorFilter = ColorFilter.tint(
                    top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface
                ),
                modifier = Modifier.size(22.dp),
            )
        },
        onClick = onClick,
    )
}
