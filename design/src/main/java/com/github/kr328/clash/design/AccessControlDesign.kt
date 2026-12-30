package com.github.kr328.clash.design

import android.app.Activity
import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.github.kr328.clash.design.model.AppInfo
import com.github.kr328.clash.design.model.AppInfoSort
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.topappbar.TopAppBarSurface
import androidx.compose.ui.text.font.FontWeight
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AccessControlDesign(
    context: Context,
    private val uiStore: UiStore,
    private val selected: MutableSet<String>,
) : Design<AccessControlDesign.Request>(context) {
    enum class Request {
        ReloadApps,
        SelectAll,
        SelectNone,
        SelectInvert,
        Import,
        Export,
    }

    private var appsState by mutableStateOf<List<AppInfo>>(emptyList())
    private var selectedSnapshot by mutableStateOf<Set<String>>(selected.toSet())
    private var query by mutableStateOf("")
    private var searchOpen by mutableStateOf(false)
    private var menuOpen by mutableStateOf(false)
    private var version by mutableStateOf(0)

    val apps: List<AppInfo>
        get() = appsState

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
                MaterialAccessControlScreen(
                    apps = appsState,
                    selected = selectedSnapshot,
                    version = version,
                    query = query,
                    searchOpen = searchOpen,
                    uiStore = uiStore,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onToggle = { packageName ->
                        if (packageName in selected) selected.remove(packageName) else selected.add(packageName)
                        selectedSnapshot = selected.toSet()
                        version++
                    },
                    onQuery = { query = it },
                    onSearchOpen = { searchOpen = true; query = "" },
                    onSearchClose = { searchOpen = false; query = "" },
                    onRequest = { requests.trySend(it) },
                    onReload = { requests.trySend(Request.ReloadApps) },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixAccessControlScreen(
                    apps = appsState,
                    selected = selectedSnapshot,
                    version = version,
                    query = query,
                    searchOpen = searchOpen,
                    uiStore = uiStore,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onToggle = { packageName ->
                        if (packageName in selected) selected.remove(packageName) else selected.add(packageName)
                        selectedSnapshot = selected.toSet()
                        version++
                    },
                    onQuery = { query = it },
                    onSearchOpen = { searchOpen = true; query = "" },
                    onSearchClose = { searchOpen = false; query = "" },
                    onRequest = { requests.trySend(it) },
                    onReload = { requests.trySend(Request.ReloadApps) },
                )
                return@setContent
            }
            AccessControlScreen(
                apps = appsState,
                selected = selectedSnapshot,
                version = version,
                query = query,
                searchOpen = searchOpen,
                menuOpen = menuOpen,
                uiStore = uiStore,
                onBack = { (context as? Activity)?.onBackPressed() },
                onToggle = { packageName ->
                    if (packageName in selected) selected.remove(packageName) else selected.add(packageName)
                    selectedSnapshot = selected.toSet()
                    version++
                },
                onQuery = { query = it },
                onSearchOpen = { searchOpen = true; query = "" },
                onSearchClose = { searchOpen = false; query = "" },
                onMenuOpen = { menuOpen = true },
                onMenuDismiss = { menuOpen = false },
                onRequest = { requests.trySend(it) },
                onReload = { requests.trySend(Request.ReloadApps) },
            )
        }
    }

    override val root: View
        get() = content

    suspend fun patchApps(apps: List<AppInfo>) {
        withContext(Dispatchers.Main) {
            appsState = apps
        }
    }

    suspend fun rebindAll() {
        withContext(Dispatchers.Main) {
            selectedSnapshot = selected.toSet()
            version++
        }
    }
}

@Composable
private fun AccessControlScreen(
    apps: List<AppInfo>,
    selected: Set<String>,
    version: Int,
    query: String,
    searchOpen: Boolean,
    menuOpen: Boolean,
    uiStore: UiStore,
    onBack: () -> Unit,
    onToggle: (String) -> Unit,
    onQuery: (String) -> Unit,
    onSearchOpen: () -> Unit,
    onSearchClose: () -> Unit,
    onMenuOpen: () -> Unit,
    onMenuDismiss: () -> Unit,
    onRequest: (AccessControlDesign.Request) -> Unit,
    onReload: () -> Unit,
) {
    val context = LocalContext.current

    @Suppress("UNUSED_EXPRESSION")
    version

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val backdrop = rememberCouiBackdrop()
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        val behavior =
            com.itos.coui.topappbar.CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(listState)

        val visible = if (query.isBlank()) apps else apps.filter {
            it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }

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
                        .couiBackdrop(backdrop).background(colors.background)
                ) {
                    Column(Modifier.fillMaxSize()) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = CouiPageDefaults.horizontalMargin,
                                end = CouiPageDefaults.horizontalMargin,
                                top = (if (searchOpen) 56.dp else 110.dp) +
                                    com.github.kr328.clash.design.ui.couiStatusBarTop(),
                                bottom = 32.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(visible, key = { it.packageName }) { app ->
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(CouiPageDefaults.shape)
                                        .background(colors.card)
                                ) {
                                    Item(
                                        icon = { AppIcon(app.icon, Modifier.size(CouiPageDefaults.iconSize)) },
                                        summary = {
                                            Text(
                                                text = app.packageName,
                                                kind = CouiTextKind.ItemSummary,
                                                color = colors.summary,
                                            )
                                        },
                                        trailing = {
                                            Switch(
                                                checked = app.packageName in selected,
                                                onCheckedChange = null,
                                            )
                                        },
                                        onClick = { onToggle(app.packageName) },
                                    ) {
                                        Text(text = app.label, kind = CouiTextKind.ItemTitle, color = colors.title)
                                    }
                                }
                            }
                        }
                    }
                }

                AccessControlTopBar(
                    backdrop = backdrop,
                    searchOpen = searchOpen,
                    query = query,
                    onQuery = onQuery,
                    onSearchOpen = onSearchOpen,
                    onSearchClose = onSearchClose,
                    onBack = onBack,
                    menuItems = buildList {
                        add(com.itos.coui.menu.CouiMenuItem(0, context.getString(R.string.select_all)))
                        add(com.itos.coui.menu.CouiMenuItem(1, context.getString(R.string.select_none)))
                        add(com.itos.coui.menu.CouiMenuItem(2, context.getString(R.string.select_invert)))
                        add(com.itos.coui.menu.CouiMenuItem(3, context.getString(R.string.import_), dividerBefore = true))
                        add(com.itos.coui.menu.CouiMenuItem(4, context.getString(R.string.export)))
                        add(
                            com.itos.coui.menu.CouiMenuItem(
                                5,
                                context.getString(R.string.sort_by_name),
                                selected = uiStore.accessControlSort == AppInfoSort.Label,
                                dividerBefore = true,
                            )
                        )
                        add(
                            com.itos.coui.menu.CouiMenuItem(
                                6,
                                context.getString(R.string.sort_by_package_name),
                                selected = uiStore.accessControlSort == AppInfoSort.PackageName,
                            )
                        )
                        add(
                            com.itos.coui.menu.CouiMenuItem(
                                7,
                                context.getString(R.string.sort_by_install_time),
                                selected = uiStore.accessControlSort == AppInfoSort.InstallTime,
                            )
                        )
                        add(
                            com.itos.coui.menu.CouiMenuItem(
                                8,
                                context.getString(R.string.sort_by_update_time),
                                selected = uiStore.accessControlSort == AppInfoSort.UpdateTime,
                            )
                        )
                        add(
                            com.itos.coui.menu.CouiMenuItem(
                                9,
                                context.getString(R.string.show_system_apps),
                                checked = !uiStore.accessControlSystemApp,
                                dividerBefore = true,
                            )
                        )
                        add(
                            com.itos.coui.menu.CouiMenuItem(
                                10,
                                context.getString(R.string.reverse_order),
                                checked = uiStore.accessControlReverse,
                            )
                        )
                    },
                    onMenuAction = { action ->
                        when (action) {
                            0 -> onRequest(AccessControlDesign.Request.SelectAll)
                            1 -> onRequest(AccessControlDesign.Request.SelectNone)
                            2 -> onRequest(AccessControlDesign.Request.SelectInvert)
                            3 -> onRequest(AccessControlDesign.Request.Import)
                            4 -> onRequest(AccessControlDesign.Request.Export)
                            5 -> { uiStore.accessControlSort = AppInfoSort.Label; onReload() }
                            6 -> { uiStore.accessControlSort = AppInfoSort.PackageName; onReload() }
                            7 -> { uiStore.accessControlSort = AppInfoSort.InstallTime; onReload() }
                            8 -> { uiStore.accessControlSort = AppInfoSort.UpdateTime; onReload() }
                            9 -> { uiStore.accessControlSystemApp = !uiStore.accessControlSystemApp; onReload() }
                            10 -> { uiStore.accessControlReverse = !uiStore.accessControlReverse; onReload() }
                        }
                    },
                    title = context.getString(R.string.access_control),
                    searchHint = context.getString(R.string.search),
                    scrollBehavior = behavior,
                )
            }

            if (menuOpen) {
                AccessControlMenuDialog(
                    uiStore = uiStore,
                    onDismiss = onMenuDismiss,
                    onRequest = onRequest,
                    onReload = onReload,
                )
            }
        }
    }
}

@Composable
private fun AccessControlTopBar(
    backdrop: CouiBackdrop,
    scrollBehavior: com.itos.coui.topappbar.CouiTopAppBarScrollBehavior,
    searchOpen: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    onSearchOpen: () -> Unit,
    onSearchClose: () -> Unit,
    onBack: () -> Unit,
    menuItems: List<com.itos.coui.menu.CouiMenuItem<Int>>,
    onMenuAction: (Int) -> Unit,
    title: String,
    searchHint: String,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val colors = CouiPageDefaults.themeColors()
    val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()
    val style = com.itos.coui.topappbar.CouiTopAppBarButtonDefaults.style(search = true)
    val state = com.itos.coui.topappbar.rememberCouiTopAppBarSearchState(searchOpen)
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    var focusPending by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    if (!searchOpen) {
        com.github.kr328.clash.design.ui.CouiLargeTopBarActions(
            backdrop = backdrop,
            scrollBehavior = scrollBehavior,
            modifier = Modifier.fillMaxWidth(),
            onBack = onBack,
            title = title,
        ) {
            com.itos.coui.topappbar.TopAppBarButtonGroup {
                com.itos.coui.topappbar.TopAppBarSearchButton(
                    state = state,
                    style = style,
                    onClick = {
                        focusPending = true
                        onSearchOpen()
                    },
                    contentDescription = searchHint,
                )

                com.github.kr328.clash.design.ui.CouiMenuTrigger(
                    items = menuItems,
                    onSelect = onMenuAction,
                ) { open ->
                    CouiTopBarButton(
                        icon = R.drawable.ic_baseline_more_vert,
                        onClick = open,
                    )
                }
            }
        }
        return
    }

    TopAppBarSurface(
        backdrop = backdrop,
        modifier = Modifier.fillMaxWidth(),
        topExtension = { statusTop },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            com.itos.coui.topappbar.TopAppBarActionVisibility(visible = !searchOpen, animateSize = true) {
                CouiTopBarButton(
                    icon = R.drawable.ic_baseline_arrow_back,
                    iconSize = 22.dp,
                    onClick = onBack,
                )
            }

            Spacer(Modifier.width(4.dp))

            com.itos.coui.topappbar.TopAppBarSearch(
                modifier = Modifier.weight(1f),
                state = state,
                style = style,
                query = query,
                onQueryChange = onQuery,
                onSearch = { },
                placeholder = searchHint,
                focusPending = focusPending,
                onFocused = { focusPending = false },
                action = {
                    BasicText(
                        text = context.getString(R.string.cancel),
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.accent,
                        ),
                    )
                },
                onActionClick = {
                    onSearchClose()
                    keyboard?.hide()
                },
            ) {
                BasicText(
                    text = title,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.title,
                    ),
                )
            }

            com.itos.coui.topappbar.TopAppBarButtonGroup {
                com.itos.coui.topappbar.TopAppBarActionVisibility(visible = !searchOpen) {
                    com.itos.coui.topappbar.TopAppBarSearchButton(
                        state = state,
                        style = style,
                        onClick = {
                            focusPending = true
                            onSearchOpen()
                        },
                        contentDescription = searchHint,
                    )
                }

                com.itos.coui.topappbar.TopAppBarActionVisibility(visible = !searchOpen) {
                    com.github.kr328.clash.design.ui.CouiMenuTrigger(
                        items = menuItems,
                        onSelect = onMenuAction,
                    ) { open ->
                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_more_vert,
                            onClick = open,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIcon(drawable: Drawable, modifier: Modifier = Modifier) {
    val bitmap = androidx.compose.runtime.remember(drawable) {
        runCatching { drawable.toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }

    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = null, modifier = modifier)
    }
}

@Composable
private fun AccessControlMenuDialog(
    uiStore: UiStore,
    onDismiss: () -> Unit,
    onRequest: (AccessControlDesign.Request) -> Unit,
    onReload: () -> Unit,
) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()
    val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

    CouiDialog(
        onDismissRequest = onDismiss,
        confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.close), onDismiss),
        title = context.getString(R.string.access_control),
        material = dialogWindow.material,
        backdrop = dialogWindow.backdrop,
    ) {
        Column {
            MenuItemRow(context.getString(R.string.select_all)) { onRequest(AccessControlDesign.Request.SelectAll); onDismiss() }
            Divider()
            MenuItemRow(context.getString(R.string.select_none)) { onRequest(AccessControlDesign.Request.SelectNone); onDismiss() }
            Divider()
            MenuItemRow(context.getString(R.string.select_invert)) { onRequest(AccessControlDesign.Request.SelectInvert); onDismiss() }
            Divider()
            MenuItemRow(context.getString(R.string.import_)) { onRequest(AccessControlDesign.Request.Import); onDismiss() }
            Divider()
            MenuItemRow(context.getString(R.string.export)) { onRequest(AccessControlDesign.Request.Export); onDismiss() }

            Divider()

            MenuItemRow(
                context.getString(R.string.sort_by_name),
                selected = uiStore.accessControlSort == AppInfoSort.Label,
            ) {
                uiStore.accessControlSort = AppInfoSort.Label; onReload(); onDismiss()
            }
            MenuItemRow(
                context.getString(R.string.sort_by_package_name),
                selected = uiStore.accessControlSort == AppInfoSort.PackageName,
            ) {
                uiStore.accessControlSort = AppInfoSort.PackageName; onReload(); onDismiss()
            }
            MenuItemRow(
                context.getString(R.string.sort_by_install_time),
                selected = uiStore.accessControlSort == AppInfoSort.InstallTime,
            ) {
                uiStore.accessControlSort = AppInfoSort.InstallTime; onReload(); onDismiss()
            }
            MenuItemRow(
                context.getString(R.string.sort_by_update_time),
                selected = uiStore.accessControlSort == AppInfoSort.UpdateTime,
            ) {
                uiStore.accessControlSort = AppInfoSort.UpdateTime; onReload(); onDismiss()
            }

            Divider()

            Item(
                summary = {
                    Text(
                        text = context.getString(R.string.system_apps),
                        kind = CouiTextKind.ItemSummary,
                        color = colors.summary,
                    )
                },
                trailing = {
                    Switch(
                        checked = !uiStore.accessControlSystemApp,
                        onCheckedChange = {
                            uiStore.accessControlSystemApp = !it
                            onReload()
                        },
                    )
                },
            ) {
                Text(text = context.getString(R.string.show_system_apps), kind = CouiTextKind.ItemTitle, color = colors.title)
            }

            Item(
                summary = {
                    Text(
                        text = context.getString(R.string.reverse),
                        kind = CouiTextKind.ItemSummary,
                        color = colors.summary,
                    )
                },
                trailing = {
                    Switch(
                        checked = uiStore.accessControlReverse,
                        onCheckedChange = {
                            uiStore.accessControlReverse = it
                            onReload()
                        },
                    )
                },
            ) {
                Text(text = context.getString(R.string.reverse_order), kind = CouiTextKind.ItemTitle, color = colors.title)
            }
        }
    }
}

@Composable
private fun MenuItemRow(text: String, selected: Boolean = false, onClick: () -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        trailing = {
            if (selected) {
                Image(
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
