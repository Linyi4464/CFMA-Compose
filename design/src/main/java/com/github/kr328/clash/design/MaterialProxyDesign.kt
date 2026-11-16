package com.github.kr328.clash.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.materialMenuContainerColor

/** 代理页分组数据（Material You 版）。 */
internal data class MaterialProxyPage(
    val proxies: List<Proxy>,
    val selectable: Boolean,
    val selected: String,
    val urlTesting: Boolean,
)

/** Material You 版本的「代理」。 */
@Composable
internal fun MaterialProxyScreen(
    pages: List<MaterialProxyPage>,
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
    var menuOpen by remember { mutableStateOf(false) }
    val page = pages.getOrNull(current) ?: MaterialProxyPage(emptyList(), false, "", false)
    val grid = columns >= 2

    MaterialPageScaffold(
        title = context.getString(R.string.proxy),
        dark = dark,
        onBack = onBack,
        actions = {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_baseline_settings),
                        contentDescription = null,
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = materialMenuContainerColor(),
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp,
                ) {
                    DropdownMenuItem(
                        text = { Text(context.getString(R.string.not_selectable), fontSize = 14.sp) },
                        trailingIcon = {
                            if (excludeNotSelectable) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_outline_check_circle),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                        onClick = {
                            menuOpen = false
                            onExcludeNotSelectable(!excludeNotSelectable)
                        },
                    )

                    PopupMenuLabel(context.getString(R.string.mode))
                    PopupMenuChoice(
                        text = context.getString(R.string.dont_modify),
                        selected = mode == null,
                    ) { menuOpen = false; onMode(null) }
                    PopupMenuChoice(
                        text = context.getString(R.string.direct_mode),
                        selected = mode == TunnelState.Mode.Direct,
                    ) { menuOpen = false; onMode(TunnelState.Mode.Direct) }
                    PopupMenuChoice(
                        text = context.getString(R.string.global_mode),
                        selected = mode == TunnelState.Mode.Global,
                    ) { menuOpen = false; onMode(TunnelState.Mode.Global) }
                    PopupMenuChoice(
                        text = context.getString(R.string.rule_mode),
                        selected = mode == TunnelState.Mode.Rule,
                    ) { menuOpen = false; onMode(TunnelState.Mode.Rule) }

                    PopupMenuLabel(context.getString(R.string.layout))
                    PopupMenuChoice(
                        text = context.getString(R.string.single),
                        selected = !grid,
                    ) { menuOpen = false; onLayout(1) }
                    PopupMenuChoice(
                        text = context.getString(R.string.doubles),
                        selected = grid,
                    ) { menuOpen = false; onLayout(2) }

                    PopupMenuLabel(context.getString(R.string.sort))
                    PopupMenuChoice(
                        text = context.getString(R.string.default_),
                        selected = proxySort == ProxySort.Default,
                    ) { menuOpen = false; onSort(ProxySort.Default) }
                    PopupMenuChoice(
                        text = context.getString(R.string.name),
                        selected = proxySort == ProxySort.Title,
                    ) { menuOpen = false; onSort(ProxySort.Title) }
                    PopupMenuChoice(
                        text = context.getString(R.string.delay),
                        selected = proxySort == ProxySort.Delay,
                    ) { menuOpen = false; onSort(ProxySort.Delay) }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 96.dp)
            ) {
                if (pages.size > 1) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        groups.forEachIndexed { index, name ->
                            FilterChip(
                                selected = index == current,
                                onClick = { onSelectGroup(index) },
                                label = { Text(name, fontSize = 13.sp) },
                            )
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = groups.getOrElse(current) { "" },
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = context.getString(
                            R.string.format_count_short,
                            page.proxies.size,
                        ),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (page.proxies.isEmpty()) {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = context.getString(R.string.proxy_empty_tips),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else if (grid) {
                    page.proxies.chunked(2).forEach { row ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { proxy ->
                                MaterialProxyCard(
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
                        Spacer(Modifier.height(8.dp))
                    }
                } else {
                    page.proxies.forEach { proxy ->
                        MaterialProxyCard(
                            proxy = proxy,
                            selected = proxy.name == page.selected,
                            enabled = page.selectable,
                            grid = false,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            onSelect = { onSelectProxy(proxy.name) },
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            FloatingActionButton(
                onClick = { if (!page.urlTesting) onUrlTest() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp),
                // 测速中：按钮变灰，提示正在测速
                containerColor = if (page.urlTesting) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (page.urlTesting) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
            ) {
                if (page.urlTesting) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_baseline_sync),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PopupMenuLabel(text: String) {
    HorizontalDivider(
        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
    Text(
        text = text,
        modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 2.dp),
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun PopupMenuChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text, fontSize = 14.sp)
                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_outline_check_circle),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        onClick = onClick,
        modifier = if (selected) {
            Modifier
                .padding(horizontal = 8.dp)
                .background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    RoundedCornerShape(12.dp),
                )
        } else {
            Modifier
        },
    )
}

@Composable
private fun MaterialProxyCard(
    proxy: Proxy,
    selected: Boolean,
    enabled: Boolean,
    grid: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val context = LocalContext.current
    val delayText = when {
        proxy.delay >= 65535 -> context.getString(R.string.timeout_label)
        proxy.delay > 0 -> proxy.delay.toString()
        else -> null
    }
    val delayColor = if (proxy.delay >= 65535) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val container = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    if (grid) {
        Card(
            modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = container),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clickable(enabled = enabled, onClick = onSelect)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = proxy.title,
                    fontSize = 15.sp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                )
                if (proxy.subtitle.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = proxy.subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    RadioButton(selected = selected, onClick = null, enabled = enabled)
                }
            }
        }
    } else {
        Card(
            modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = container),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled, onClick = onSelect)
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = proxy.title,
                        fontSize = 16.sp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                    )
                    if (proxy.subtitle.isNotEmpty()) {
                        Text(
                            text = proxy.subtitle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                if (delayText != null) {
                    Text(
                        text = delayText,
                        fontSize = 13.sp,
                        color = delayColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                }
                RadioButton(selected = selected, onClick = null, enabled = enabled)
            }
        }
    }
}
