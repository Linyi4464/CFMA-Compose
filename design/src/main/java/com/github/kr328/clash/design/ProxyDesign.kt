package com.github.kr328.clash.design

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.graphicsLayer
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.motion.rememberCouiPressMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.component.ProxyViewConfig
import com.github.kr328.clash.design.model.ProxyState
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.resolveThemedColor
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.chip.ChipTabRow
import com.itos.coui.chip.CouiChipTabItem
import com.github.kr328.clash.design.ui.CouiAccentFab
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.github.kr328.clash.design.ui.CouiIconFab
import com.github.kr328.clash.design.ui.CouiMenuTrigger
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProxyDesign(
    context: Context,
    overrideMode: TunnelState.Mode?,
    private val groupNames: List<String>,
    private val uiStore: UiStore,
) : Design<ProxyDesign.Request>(context) {
    sealed class Request {
        object ReloadAll : Request()
        object ReLaunch : Request()

        data class PatchMode(val mode: TunnelState.Mode?) : Request()
        data class Reload(val index: Int) : Request()
        data class Select(val index: Int, val name: String) : Request()
        data class UrlTest(val index: Int) : Request()
    }

    data class Page(
        val proxies: List<Proxy> = emptyList(),
        val selectable: Boolean = false,
        val selected: String = "",
        val urlTesting: Boolean = false,
        val parent: ProxyState? = null,
    )

    data class UiState(
        val pages: List<Page> = emptyList(),
        val current: Int = 0,
        val columns: Int = 2,
        val title: String = "",
        val menuOpen: Boolean = false,
    )

    private val config = ProxyViewConfig(context, uiStore.proxyLine)

    private val initialIndex = groupNames.indexOf(uiStore.proxyLastGroup).coerceAtLeast(0)

    private val state: MutableState<UiState> = mutableStateOf(
        UiState(
            pages = List(groupNames.size) { Page() },
            current = initialIndex,
            columns = uiStore.proxyLine,
            title = (context as? Activity)?.title?.toString() ?: "",
        )
    )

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
                MaterialProxyScreen(
                    pages = state.value.pages.map { page ->
                        MaterialProxyPage(
                            proxies = page.proxies,
                            selectable = page.selectable,
                            selected = page.selected,
                            urlTesting = page.urlTesting,
                        )
                    },
                    current = state.value.current,
                    columns = state.value.columns,
                    groups = groupNames,
                    mode = overrideMode,
                    excludeNotSelectable = uiStore.proxyExcludeNotSelectable,
                    proxySort = uiStore.proxySort,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onSelectGroup = { setCurrentGroup(it) },
                    onSelectProxy = { name -> selectCurrent(name) },
                    onUrlTest = { requestUrlTesting() },
                    onExcludeNotSelectable = { setExcludeNotSelectable(it) },
                    onLayout = { setLayout(it) },
                    onSort = { setSort(it) },
                    onMode = { requestMode(it) },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixProxyScreen(
                    pages = state.value.pages.map { page ->
                        MiuixProxyPage(
                            proxies = page.proxies,
                            selectable = page.selectable,
                            selected = page.selected,
                            urlTesting = page.urlTesting,
                        )
                    },
                    current = state.value.current,
                    columns = state.value.columns,
                    groups = groupNames,
                    mode = overrideMode,
                    excludeNotSelectable = uiStore.proxyExcludeNotSelectable,
                    proxySort = uiStore.proxySort,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onSelectGroup = { setCurrentGroup(it) },
                    onSelectProxy = { name -> selectCurrent(name) },
                    onUrlTest = { requestUrlTesting() },
                    onExcludeNotSelectable = { setExcludeNotSelectable(it) },
                    onLayout = { setLayout(it) },
                    onSort = { setSort(it) },
                    onMode = { requestMode(it) },
                )
                return@setContent
            }
            ProxyScreen(
                state = state.value,
                groups = groupNames,
                mode = overrideMode,
                excludeNotSelectable = uiStore.proxyExcludeNotSelectable,
                proxyLine = uiStore.proxyLine,
                proxySort = uiStore.proxySort,
                onBack = { (context as? Activity)?.onBackPressed() },
                onSelectGroup = { setCurrentGroup(it) },
                onSelectProxy = { name -> selectCurrent(name) },
                onUrlTest = { requestUrlTesting() },
                onMenu = { showMenu(overrideMode) },
                onDismissMenu = { dismissMenu() },
                onExcludeNotSelectable = { setExcludeNotSelectable(it) },
                onLayout = { setLayout(it) },
                onSort = { setSort(it) },
                onMode = { requestMode(it) },
            )
        }
    }

    override val root: View = content

    private fun showMenu(mode: TunnelState.Mode?) {
        state.value = state.value.copy(menuOpen = true)
    }

    private fun dismissMenu() {
        state.value = state.value.copy(menuOpen = false)
    }

    private fun setExcludeNotSelectable(value: Boolean) {
        uiStore.proxyExcludeNotSelectable = value
        requests.trySend(Request.ReLaunch)
    }

    private fun setLayout(lines: Int) {
        uiStore.proxyLine = lines
        config.proxyLine = lines
        state.value = state.value.copy(columns = lines)
        requests.trySend(Request.ReloadAll)
    }

    private fun setSort(sort: com.github.kr328.clash.core.model.ProxySort) {
        uiStore.proxySort = sort
        requests.trySend(Request.ReloadAll)
    }

    private fun requestMode(mode: TunnelState.Mode?) {
        requests.trySend(Request.PatchMode(mode))
    }

    private fun setCurrentGroup(index: Int) {
        state.value = state.value.copy(current = index)
        if (index in groupNames.indices) {
            uiStore.proxyLastGroup = groupNames[index]
        }
    }

    private fun selectCurrent(name: String) {
        requests.trySend(Request.Select(state.value.current, name))
    }

    suspend fun updateGroup(
        position: Int,
        proxies: List<Proxy>,
        selectable: Boolean,
        parent: ProxyState,
        links: Map<String, ProxyState>
    ) {
        withContext(Dispatchers.Main) {
            val pages = state.value.pages.toMutableList()
            if (position in pages.indices) {
                pages[position] = Page(
                    proxies = proxies,
                    selectable = selectable,
                    selected = parent.now,
                    urlTesting = false,
                    parent = parent,
                )
            }
            state.value = state.value.copy(pages = pages)
        }
    }

    suspend fun requestRedrawVisible() {
        withContext(Dispatchers.Main) {
            // ProxyState 是可变的：切换节点后从这里重新读一次选中项，并触发重组
            state.value = state.value.copy(
                pages = state.value.pages.map { page ->
                    page.copy(selected = page.parent?.now ?: page.selected)
                }
            )
        }
    }

    suspend fun showModeSwitchTips() {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, R.string.mode_switch_tips, Toast.LENGTH_LONG).show()
        }
    }

    fun requestUrlTesting() {
        val current = state.value.current
        val pages = state.value.pages.toMutableList()
        if (current in pages.indices) {
            pages[current] = pages[current].copy(urlTesting = true)
        }
        state.value = state.value.copy(pages = pages)

        requests.trySend(Request.UrlTest(current))
    }
}

@Composable
private fun ProxyScreen(
    state: ProxyDesign.UiState,
    groups: List<String>,
    mode: TunnelState.Mode?,
    excludeNotSelectable: Boolean,
    proxyLine: Int,
    proxySort: com.github.kr328.clash.core.model.ProxySort,
    onBack: () -> Unit,
    onSelectGroup: (Int) -> Unit,
    onSelectProxy: (String) -> Unit,
    onUrlTest: () -> Unit,
    onMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onExcludeNotSelectable: (Boolean) -> Unit,
    onLayout: (Int) -> Unit,
    onSort: (com.github.kr328.clash.core.model.ProxySort) -> Unit,
    onMode: (TunnelState.Mode?) -> Unit,
) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val page = state.pages.getOrNull(state.current) ?: ProxyDesign.Page()
        val testing = page.urlTesting
        val backdrop = rememberCouiBackdrop()
        val chipBackdrop = rememberCouiBackdrop()
        val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()
        val scroll = androidx.compose.foundation.rememberScrollState()
        val grid = state.columns >= 2

        ProvideCouiBackdrop(backdrop) {
            Box(Modifier.fillMaxSize().background(colors.background)) {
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
                    ) {
                        Spacer(Modifier.height(56.dp + statusTop))

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                BasicText(
                                    text = context.getString(R.string.proxy),
                                    style = TextStyle(
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.title,
                                    ),
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = context.getString(
                                        R.string.format_nodes_count,
                                        state.pages.sumOf { it.proxies.size },
                                    ),
                                    kind = CouiTextKind.ItemSummary,
                                    color = colors.summary,
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (state.pages.size > 1) {
                            ChipTabRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, end = 16.dp),
                                items = state.pages.indices.map { index ->
                                    CouiChipTabItem(
                                        key = index,
                                        label = groups.getOrElse(index) { "" },
                                    )
                                },
                                selectedKey = state.current,
                                onSelectedKeyChange = { onSelectGroup(it as Int) },
                                backdrop = chipBackdrop,
                            )

                            Spacer(Modifier.height(14.dp))
                        }

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = groups.getOrElse(state.current) { "" },
                                kind = CouiTextKind.ItemTitle,
                                color = colors.title,
                                modifier = Modifier.weight(1f),
                            )

                            Text(
                                text = context.getString(R.string.format_count_short, page.proxies.size),
                                kind = CouiTextKind.ItemSummary,
                                color = colors.summary,
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        if (page.proxies.isEmpty()) {
                            Spacer(Modifier.height(24.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = context.getString(R.string.proxy_empty_tips),
                                    kind = CouiTextKind.ItemSummary,
                                    color = colors.summary,
                                )
                            }
                        } else if (grid) {
                            page.proxies.chunked(2).forEach { row ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    row.forEach { proxy ->
                                        ProxyCard(
                                            proxy = proxy,
                                            selected = proxy.name == page.selected,
                                            enabled = page.selectable,
                                            compact = true,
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
                                ProxyCard(
                                    proxy = proxy,
                                    selected = proxy.name == page.selected,
                                    enabled = page.selectable,
                                    compact = false,
                                    grid = false,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    onSelect = { onSelectProxy(proxy.name) },
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                        }

                        Spacer(Modifier.height(140.dp))
                    }
                }

                CouiTopBarActions(
                    backdrop = backdrop,
                    modifier = Modifier.align(Alignment.TopCenter),
                    onBack = onBack,
                ) {
                    CouiMenuTrigger(
                        items = buildList {
                            add(
                                com.itos.coui.menu.CouiMenuItem(
                                    0,
                                    context.getString(R.string.not_selectable),
                                    checked = excludeNotSelectable,
                                )
                            )
                            add(
                                com.itos.coui.menu.CouiMenuItem(
                                    -1,
                                    context.getString(R.string.mode),
                                    children = listOf(
                                        com.itos.coui.menu.CouiMenuItem(10, context.getString(R.string.dont_modify), selected = mode == null),
                                        com.itos.coui.menu.CouiMenuItem(11, context.getString(R.string.direct_mode), selected = mode == TunnelState.Mode.Direct),
                                        com.itos.coui.menu.CouiMenuItem(12, context.getString(R.string.global_mode), selected = mode == TunnelState.Mode.Global),
                                        com.itos.coui.menu.CouiMenuItem(13, context.getString(R.string.rule_mode), selected = mode == TunnelState.Mode.Rule),
                                    ),
                                    dividerBefore = true,
                                )
                            )
                            add(
                                com.itos.coui.menu.CouiMenuItem(
                                    -1,
                                    context.getString(R.string.layout),
                                    children = listOf(
                                        com.itos.coui.menu.CouiMenuItem(20, context.getString(R.string.single), selected = proxyLine <= 1),
                                        com.itos.coui.menu.CouiMenuItem(21, context.getString(R.string.doubles), selected = proxyLine >= 2),
                                    ),
                                )
                            )
                            add(
                                com.itos.coui.menu.CouiMenuItem(
                                    -1,
                                    context.getString(R.string.sort),
                                    children = listOf(
                                        com.itos.coui.menu.CouiMenuItem(30, context.getString(R.string.default_), selected = proxySort == com.github.kr328.clash.core.model.ProxySort.Default),
                                        com.itos.coui.menu.CouiMenuItem(31, context.getString(R.string.name), selected = proxySort == com.github.kr328.clash.core.model.ProxySort.Title),
                                        com.itos.coui.menu.CouiMenuItem(32, context.getString(R.string.delay), selected = proxySort == com.github.kr328.clash.core.model.ProxySort.Delay),
                                    ),
                                )
                            )
                        },
                        onSelect = { action ->
                            when (action) {
                                0 -> onExcludeNotSelectable(!excludeNotSelectable)
                                10 -> onMode(null)
                                11 -> onMode(TunnelState.Mode.Direct)
                                12 -> onMode(TunnelState.Mode.Global)
                                13 -> onMode(TunnelState.Mode.Rule)
                                20 -> onLayout(1)
                                21 -> onLayout(2)
                                30 -> onSort(com.github.kr328.clash.core.model.ProxySort.Default)
                                31 -> onSort(com.github.kr328.clash.core.model.ProxySort.Title)
                                32 -> onSort(com.github.kr328.clash.core.model.ProxySort.Delay)
                            }
                        },
                    ) { open ->
                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_more_vert,
                            onClick = open,
                        )
                    }
                }

                val fabVisible = androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf(false)
                }
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(280)
                    fabVisible.value = true
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = fabVisible.value,
                    enter = androidx.compose.animation.scaleIn(
                        initialScale = 0.7f,
                        animationSpec = androidx.compose.animation.core.spring(
                            dampingRatio = 0.7f,
                            stiffness = 300f,
                        ),
                    ),
                    exit = androidx.compose.animation.fadeOut(),
                    modifier = Modifier.align(Alignment.BottomEnd),
                ) {
                CouiAccentFab(
                    icon = R.drawable.ic_baseline_flash_on,
                    backdrop = backdrop,
                    onClick = onUrlTest,
                    enabled = !testing,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .systemBarsPadding()
                        .padding(end = 20.dp, bottom = 28.dp),
                    size = 56.dp,
                    iconSize = 24.dp,
                )
                }
            }
        }
    }
}

@Composable
private fun ProxyMenuDialog(
    mode: TunnelState.Mode?,
    excludeNotSelectable: Boolean,
    proxyLine: Int,
    proxySort: com.github.kr328.clash.core.model.ProxySort,
    onDismiss: () -> Unit,
    onExcludeNotSelectable: (Boolean) -> Unit,
    onLayout: (Int) -> Unit,
    onSort: (com.github.kr328.clash.core.model.ProxySort) -> Unit,
    onMode: (TunnelState.Mode?) -> Unit,
) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()
    val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

    CouiDialog(
        onDismissRequest = onDismiss,
        confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.close), onDismiss),
        title = context.getString(R.string.proxy),
        material = dialogWindow.material,
        backdrop = dialogWindow.backdrop,
    ) {
        Column {
            Item(
                summary = {
                    Text(
                        text = context.getString(R.string.filter),
                        kind = CouiTextKind.ItemSummary,
                        color = colors.summary,
                    )
                },
                trailing = {
                    com.itos.coui.switch.Switch(
                        checked = excludeNotSelectable,
                        onCheckedChange = onExcludeNotSelectable,
                    )
                },
            ) {
                Text(
                    text = context.getString(R.string.not_selectable),
                    kind = CouiTextKind.ItemTitle,
                    color = colors.title,
                )
            }

            Divider()

            MenuOption(
                context.getString(R.string.mode),
                context.getString(R.string.dont_modify),
                selected = mode == null,
            ) { onMode(null); onDismiss() }
            MenuOption(
                null,
                context.getString(R.string.direct_mode),
                selected = mode == TunnelState.Mode.Direct,
            ) { onMode(TunnelState.Mode.Direct); onDismiss() }
            MenuOption(null, context.getString(R.string.global_mode), selected = mode == TunnelState.Mode.Global) {
                onMode(TunnelState.Mode.Global); onDismiss()
            }
            MenuOption(null, context.getString(R.string.rule_mode), selected = mode == TunnelState.Mode.Rule) {
                onMode(TunnelState.Mode.Rule); onDismiss()
            }

            Divider()

            MenuOption(context.getString(R.string.layout), context.getString(R.string.single), selected = proxyLine == 1) {
                onLayout(1); onDismiss()
            }
            MenuOption(null, context.getString(R.string.doubles), selected = proxyLine == 2) {
                onLayout(2); onDismiss()
            }
            MenuOption(null, context.getString(R.string.multiple), selected = proxyLine == 3) {
                onLayout(3); onDismiss()
            }

            Divider()

            MenuOption(
                context.getString(R.string.sort),
                context.getString(R.string.default_),
                selected = proxySort == com.github.kr328.clash.core.model.ProxySort.Default,
            ) { onSort(com.github.kr328.clash.core.model.ProxySort.Default); onDismiss() }
            MenuOption(
                null,
                context.getString(R.string.name),
                selected = proxySort == com.github.kr328.clash.core.model.ProxySort.Title,
            ) { onSort(com.github.kr328.clash.core.model.ProxySort.Title); onDismiss() }
            MenuOption(
                null,
                context.getString(R.string.delay),
                selected = proxySort == com.github.kr328.clash.core.model.ProxySort.Delay,
            ) { onSort(com.github.kr328.clash.core.model.ProxySort.Delay); onDismiss() }
        }
    }
}

@Composable
private fun MenuOption(title: String?, text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        summary = title?.let { { Text(text = it, kind = CouiTextKind.ItemSummary, color = colors.summary) } },
        trailing = {
            if (selected) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.ic_outline_check_circle),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.accent),
                    modifier = Modifier.size(20.dp),
                )
            }
        },
        onClick = onClick,
    ) {
        Text(
            text = text,
            kind = CouiTextKind.ItemTitle,
            color = if (selected) colors.accent else colors.title,
        )
    }
}

@Composable
private fun HeaderIcon(
    icon: Int,
    tint: androidx.compose.ui.graphics.Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun ProxyCard(
    proxy: Proxy,
    selected: Boolean,
    enabled: Boolean,
    compact: Boolean,
    grid: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()
    val source = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val press = com.itos.coui.motion.rememberCouiPressMotion()

    val pressModifier = Modifier
        .graphicsLayer {
            scaleX = 1f + (press.scale.value - 1f) * 1.8f
            scaleY = 1f + (press.scale.value - 1f) * 1.8f
        }
        .couiPressMotion(press, enabled)

    if (grid) {
        Column(
            modifier = modifier
                .height(96.dp)
                .clip(CouiPageDefaults.shape)
                .background(colors.card)
                .then(pressModifier)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    onClick = onSelect,
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = proxy.title,
                    kind = CouiTextKind.ItemTitle,
                    color = colors.title,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
            }

            Spacer(Modifier.height(4.dp))

            if (proxy.subtitle.isNotEmpty()) {
                Text(
                    text = proxy.subtitle,
                    kind = CouiTextKind.ItemSummary,
                    color = colors.summary,
                    maxLines = 1,
                )
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (proxy.delay >= 65535) {
                    Text(
                        text = context.getString(R.string.timeout_label),
                        kind = CouiTextKind.ItemSummary,
                        color = androidx.compose.ui.graphics.Color(0xFFE5484D),
                        modifier = Modifier.weight(1f),
                    )
                } else if (proxy.delay > 0) {
                    Text(
                        text = proxy.delay.toString(),
                        kind = CouiTextKind.ItemSummary,
                        color = colors.summary,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }

                if (selected) {
                    Image(
                        painter = painterResource(R.drawable.ic_outline_check_circle),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.accent),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(CouiPageDefaults.shape)
            .background(colors.card)
            .then(pressModifier)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                onClick = onSelect,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .padding(start = 10.dp)
                .width(3.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) colors.accent else colors.card)
        )

        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 14.dp)
        ) {
            Text(
                text = proxy.title,
                kind = CouiTextKind.ItemTitle,
                color = colors.title,
            )

            if (proxy.subtitle.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = proxy.subtitle,
                    kind = CouiTextKind.ItemSummary,
                    color = colors.summary,
                    maxLines = 1,
                )
            }
        }

        if (selected) {
            Image(
                painter = painterResource(R.drawable.ic_outline_check_circle),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.accent),
                modifier = Modifier.padding(end = 16.dp).size(22.dp),
            )
        } else if (proxy.delay >= 65535) {
            Text(
                text = context.getString(R.string.timeout_label),
                kind = CouiTextKind.ItemSummary,
                color = androidx.compose.ui.graphics.Color(0xFFE5484D),
                modifier = Modifier.padding(end = 16.dp),
            )
        } else if (proxy.delay > 0) {
            Text(
                text = proxy.delay.toString(),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
                modifier = Modifier.padding(end = 16.dp),
            )
        }
    }
}
