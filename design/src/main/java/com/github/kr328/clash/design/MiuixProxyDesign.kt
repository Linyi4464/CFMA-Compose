package com.github.kr328.clash.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.ui.rememberMiuixIcon
import com.github.kr328.clash.design.ui.MiuixCircleIconButton
import com.github.kr328.clash.design.ui.MiuixGlassEntriesHost
import com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** 代理页分组数据（避免把 design 内部类型暴露给 miuix 页面）。 */
internal data class MiuixProxyPage(
    val proxies: List<Proxy>,
    val selectable: Boolean,
    val selected: String,
    val urlTesting: Boolean,
)

/** 代理页的 miuix 版本。 */
@Composable
internal fun MiuixProxyScreen(
    pages: List<MiuixProxyPage>,
    current: Int,
    columns: Int,
    groups: List<String>,
    mode: TunnelState.Mode?,
    excludeNotSelectable: Boolean,
    proxySort: ProxySort,
    onBack: () -> Unit,
    onSelectGroup: (Int) -> Unit,
    onSelectProxy: (String) -> Unit,
    onUrlTest: () -> Unit,
    onExcludeNotSelectable: (Boolean) -> Unit,
    onLayout: (Int) -> Unit,
    onSort: (ProxySort) -> Unit,
    onMode: (TunnelState.Mode?) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = rememberScrollState()
    val anchor = rememberGlassPopupAnchor()
    val showMenu = remember { androidx.compose.runtime.mutableStateOf(false) }
    val page = pages.getOrNull(current) ?: MiuixProxyPage(emptyList(), false, "", false)
    val grid = columns >= 2

    MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        MiuixSecondaryPageScaffold(
            title = context.getString(R.string.proxy),
            onBack = onBack,
            actions = {
                GlassIconButton(
                    onClick = { showMenu.value = true },
                    modifier = Modifier.glassPopupAnchor(
                        anchor = anchor,
                        cornerRadius = 22.dp,
                        floating = true,
                    ),
                ) {
                    Image(
                        imageVector = rememberMiuixIcon(MiuixIcons.Symbol.Settings),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurface),
                        modifier = Modifier.glassPopupAnchorContent(anchor),
                    )
                }
            },
            bottomContent = if (pages.size > 1) {
                {
                    // 分组很多时按「最长分组名」撑开并横向滚动，避免挤在一起或文字被截断
                    val gap = 12.dp
                    val chipScroll = androidx.compose.foundation.rememberScrollState()
                    val density = androidx.compose.ui.platform.LocalDensity.current
                    val textMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
                    val labelStyle = MiuixTheme.textStyles.body2
                    val longestLabelPx = remember(groups) {
                        groups.maxOfOrNull { label ->
                            textMeasurer.measure(
                                text = androidx.compose.ui.text.AnnotatedString(label),
                                style = labelStyle,
                                maxLines = 1,
                            ).size.width
                        } ?: 0
                    }
                    val minTabWidth = with(density) {
                        (longestLabelPx.toDp() + 34.dp).coerceAtLeast(96.dp)
                    }

                    androidx.compose.foundation.layout.BoxWithConstraints(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        val needed = minTabWidth * groups.size + gap * (groups.size - 1)
                        val contentWidth = if (needed > maxWidth) needed else maxWidth

                        androidx.compose.foundation.layout.Row(
                            Modifier
                                .horizontalScroll(chipScroll)
                                .width(contentWidth)
                                // 留出上下空间，否则横向滚动容器会把 tab 的投影裁掉
                                .padding(vertical = 10.dp)
                        ) {
                            GlassTabRow(
                                tabs = groups,
                                selectedIndex = current,
                                onSelect = onSelectGroup,
                                backdrop = null,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        // 选中分组自动滚到可见位置
                        androidx.compose.runtime.LaunchedEffect(current, contentWidth) {
                            if (needed > maxWidth) {
                                val tabWidth = (contentWidth - gap * (groups.size - 1)) / groups.size
                                val target = (tabWidth + gap) * current
                                val maxScroll = (needed - maxWidth)
                                chipScroll.animateScrollTo(
                                    with(density) {
                                        target.coerceIn(0.dp, maxScroll).roundToPx()
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                null
            },
            overlay = { backdrop ->
                MiuixGlassEntriesHost(
                    show = showMenu.value,
                    onDismiss = { showMenu.value = false },
                    anchor = anchor,
                    backdrop = backdrop,
                    entries = remember(mode, excludeNotSelectable, columns, proxySort) {
                        listOf(
                            DropdownEntry(
                                listOf(
                                    DropdownItem(
                                        text = context.getString(R.string.not_selectable),
                                        selected = excludeNotSelectable,
                                        onClick = {
                                            showMenu.value = false
                                            onExcludeNotSelectable(!excludeNotSelectable)
                                        },
                                    ),
                                )
                            ),
                            DropdownEntry(
                                listOf(
                                    DropdownItem(
                                        text = context.getString(R.string.mode),
                                        summary = when (mode) {
                                            null -> context.getString(R.string.dont_modify)
                                            TunnelState.Mode.Direct -> context.getString(R.string.direct_mode)
                                            TunnelState.Mode.Global -> context.getString(R.string.global_mode)
                                            TunnelState.Mode.Rule -> context.getString(R.string.rule_mode)
                                            else -> mode.name
                                        },
                                        children = listOf(
                                            DropdownItem(
                                                text = context.getString(R.string.dont_modify),
                                                selected = mode == null,
                                                onClick = { showMenu.value = false; onMode(null) },
                                            ),
                                            DropdownItem(
                                                text = context.getString(R.string.direct_mode),
                                                selected = mode == TunnelState.Mode.Direct,
                                                onClick = { showMenu.value = false; onMode(TunnelState.Mode.Direct) },
                                            ),
                                            DropdownItem(
                                                text = context.getString(R.string.global_mode),
                                                selected = mode == TunnelState.Mode.Global,
                                                onClick = { showMenu.value = false; onMode(TunnelState.Mode.Global) },
                                            ),
                                            DropdownItem(
                                                text = context.getString(R.string.rule_mode),
                                                selected = mode == TunnelState.Mode.Rule,
                                                onClick = { showMenu.value = false; onMode(TunnelState.Mode.Rule) },
                                            ),
                                        ),
                                    ),
                                )
                            ),
                            DropdownEntry(
                                listOf(
                                    DropdownItem(
                                        text = context.getString(R.string.layout),
                                        summary = if (grid) {
                                            context.getString(R.string.doubles)
                                        } else {
                                            context.getString(R.string.single)
                                        },
                                        children = listOf(
                                            DropdownItem(
                                                text = context.getString(R.string.single),
                                                selected = !grid,
                                                onClick = { showMenu.value = false; onLayout(1) },
                                            ),
                                            DropdownItem(
                                                text = context.getString(R.string.doubles),
                                                selected = grid,
                                                onClick = { showMenu.value = false; onLayout(2) },
                                            ),
                                        ),
                                    ),
                                )
                            ),
                            DropdownEntry(
                                listOf(
                                    DropdownItem(
                                        text = context.getString(R.string.sort),
                                        summary = when (proxySort) {
                                            ProxySort.Default -> context.getString(R.string.default_)
                                            ProxySort.Title -> context.getString(R.string.name)
                                            ProxySort.Delay -> context.getString(R.string.delay)
                                        },
                                        children = listOf(
                                            DropdownItem(
                                                text = context.getString(R.string.default_),
                                                selected = proxySort == ProxySort.Default,
                                                onClick = { showMenu.value = false; onSort(ProxySort.Default) },
                                            ),
                                            DropdownItem(
                                                text = context.getString(R.string.name),
                                                selected = proxySort == ProxySort.Title,
                                                onClick = { showMenu.value = false; onSort(ProxySort.Title) },
                                            ),
                                            DropdownItem(
                                                text = context.getString(R.string.delay),
                                                selected = proxySort == ProxySort.Delay,
                                                onClick = { showMenu.value = false; onSort(ProxySort.Delay) },
                                            ),
                                        ),
                                    ),
                                )
                            ),
                        )
                    },
                    anchorContent = {
                        Image(
                            imageVector = rememberMiuixIcon(MiuixIcons.Symbol.Settings),
                            contentDescription = null,
                        )
                    },
                )

                // 测速悬浮按钮
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    top.yukonga.miuix.kmp.glass.GlassFloatingActionButton(
                        onClick = { if (!page.urlTesting) onUrlTest() },
                        modifier = Modifier.padding(end = 20.dp, bottom = 28.dp),
                        // 测速中：取消背景采样并落到灰色填充，提示正在测速
                        backdrop = if (page.urlTesting) null else backdrop,
                        fill = if (page.urlTesting) {
                            MiuixTheme.colorScheme.disabledPrimaryButton
                        } else {
                            MiuixTheme.colorScheme.primary
                        },
                    ) {
                        if (page.urlTesting) {
                            top.yukonga.miuix.kmp.basic.CircularProgressIndicator(
                                size = 22.dp,
                                strokeWidth = 2.5.dp,
                                colors = top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
                                    .progressIndicatorColors(
                                        foregroundColor =
                                            MiuixTheme.colorScheme.disabledOnPrimaryButton,
                                        disabledForegroundColor =
                                            MiuixTheme.colorScheme.disabledOnPrimaryButton,
                                        backgroundColor = Color.Transparent,
                                    ),
                            )
                        } else {
                            Image(
                                imageVector = rememberMiuixIcon(MiuixIcons.Symbol.Refresh),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onPrimary),
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            },
        ) { pageBackdrop, padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 120.dp)
            ) {


                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = groups.getOrElse(current) { "" },
                        fontSize = 17.sp,
                        color = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = context.getString(R.string.format_count_short, page.proxies.size),
                        fontSize = 13.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }

                Spacer(Modifier.height(8.dp))

                if (page.proxies.isEmpty()) {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = context.getString(R.string.proxy_empty_tips),
                            fontSize = 14.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                } else if (grid) {
                    page.proxies.chunked(2).forEach { row ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { proxy ->
                                MiuixProxyCard(
                                    proxy = proxy,
                                    selected = proxy.name == page.selected,
                                    enabled = page.selectable,
                                    grid = true,
                                    modifier = Modifier.weight(1f),
                                    onSelect = { onSelectProxy(proxy.name) },
                                )
                            }
                            if (row.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                } else {
                    page.proxies.forEach { proxy ->
                        MiuixProxyCard(
                            proxy = proxy,
                            selected = proxy.name == page.selected,
                            enabled = page.selectable,
                            grid = false,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            onSelect = { onSelectProxy(proxy.name) },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiuixProxyCard(
    proxy: Proxy,
    selected: Boolean,
    enabled: Boolean,
    grid: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MiuixTheme.colorScheme
    val delayText = when {
        proxy.delay >= 65535 -> context.getString(R.string.timeout_label)
        proxy.delay > 0 -> proxy.delay.toString()
        else -> null
    }
    val delayColor = if (proxy.delay >= 65535) {
        Color(0xFFE5484D)
    } else {
        colors.onSurfaceVariantSummary
    }

    Card(
        modifier,
        cornerRadius = 16.dp,
        onClick = if (enabled) onSelect else null,
    ) {
        if (grid) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = proxy.title,
                    fontSize = 15.sp,
                    color = colors.onSurface,
                    maxLines = 1,
                )
                if (proxy.subtitle.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = proxy.subtitle,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariantSummary,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = delayText.orEmpty(),
                        fontSize = 12.sp,
                        color = delayColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f),
                    )
                    top.yukonga.miuix.kmp.basic.Checkbox(
                        state = androidx.compose.ui.state.ToggleableState(selected),
                        onClick = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        } else {
            BasicComponent(
                title = proxy.title,
                summary = proxy.subtitle.ifEmpty { null },
                titleColor = top.yukonga.miuix.kmp.basic.BasicComponentDefaults.titleColor(),
                endActions = {
                    if (delayText != null) {
                        Text(
                            text = delayText,
                            fontSize = 13.sp,
                            color = delayColor,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(end = 10.dp),
                        )
                    }
                    top.yukonga.miuix.kmp.basic.Checkbox(
                        state = androidx.compose.ui.state.ToggleableState(selected),
                        onClick = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                enabled = enabled,
                onClick = onSelect,
            )
        }
    }
}
