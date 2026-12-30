package com.github.kr328.clash.design

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.github.kr328.clash.design.model.AppInfo
import com.github.kr328.clash.design.model.AppInfoSort
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.ui.rememberMiuixIcon
import com.github.kr328.clash.design.ui.MiuixCircleIconButton
import com.github.kr328.clash.design.ui.MiuixSecondaryTopBar
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** 访问控制的 miuix 版本。 */
@Composable
internal fun MiuixAccessControlScreen(
    apps: List<AppInfo>,
    selected: Set<String>,
    version: Int,
    query: String,
    searchOpen: Boolean,
    uiStore: UiStore,
    onBack: () -> Unit,
    onToggle: (String) -> Unit,
    onQuery: (String) -> Unit,
    onSearchOpen: () -> Unit,
    onSearchClose: () -> Unit,
    onRequest: (AccessControlDesign.Request) -> Unit,
    onReload: () -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    @Suppress("UNUSED_EXPRESSION")
    version

    val visible = if (query.isBlank()) {
        apps
    } else {
        apps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    val moreAnchor = top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor()
    val showMoreMenu = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(false)
    }

    MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.access_control),
            onBack = onBack,
            searchExpanded = searchOpen,
            actions = {
                MiuixCircleIconButton(
                    onClick = { if (searchOpen) onSearchClose() else onSearchOpen() },
                    content = {
                        Image(
                            imageVector = rememberMiuixIcon(MiuixIcons.Symbol.Search),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurface),
                        )
                    },
                )

                top.yukonga.miuix.kmp.glass.GlassIconButton(
                    onClick = { showMoreMenu.value = true },
                    modifier = Modifier.glassPopupAnchor(
                        anchor = moreAnchor,
                        cornerRadius = 22.dp,
                        floating = true,
                    ),
                ) {
                    Image(
                        imageVector = rememberMiuixIcon(MiuixIcons.Symbol.More),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurface),
                        modifier = Modifier.glassPopupAnchorContent(moreAnchor),
                    )
                }
            },
            overlay = { overlayBackdrop ->
                com.github.kr328.clash.design.ui.MiuixGlassEntriesHost(
                    show = showMoreMenu.value,
                    onDismiss = { showMoreMenu.value = false },
                    anchor = moreAnchor,
                    backdrop = overlayBackdrop,
                    entries = miuixAccessControlMenuEntries(
                        context = context,
                        uiStore = uiStore,
                        onRequest = onRequest,
                        onReload = onReload,
                        onDismiss = { showMoreMenu.value = false },
                    ),
                    anchorContent = {
                        Image(
                            imageVector = rememberMiuixIcon(MiuixIcons.Symbol.More),
                            contentDescription = null,
                        )
                    },
                )

                com.github.kr328.clash.design.ui.MiuixSearchOverlay(
                    expanded = searchOpen,
                    label = context.getString(R.string.search),
                    onDismiss = onSearchClose,
                ) { searchQuery ->
                    val results = if (searchQuery.isBlank()) {
                        apps
                    } else {
                        apps.filter {
                            it.label.contains(searchQuery, ignoreCase = true) ||
                                it.packageName.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 24.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(results, key = { it.packageName }) { app ->
                            MiuixAppRow(
                                app = app,
                                checked = app.packageName in selected,
                                onToggle = { onToggle(app.packageName) },
                            )
                        }
                    }
                }
            },
        ) { _, padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visible, key = { it.packageName }) { app ->
                    MiuixAppRow(
                        app = app,
                        checked = app.packageName in selected,
                        onToggle = { onToggle(app.packageName) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MiuixAppRow(app: AppInfo, checked: Boolean, onToggle: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
    ) {
        BasicComponent(
            title = app.label,
            summary = app.packageName,
            startAction = {
                MiuixAppIcon(app.icon, Modifier.size(36.dp))
            },
            endActions = {
                Switch(
                    checked = checked,
                    onCheckedChange = null,
                )
            },
            onClick = onToggle,
        )
    }
}

/** 右上角「更多」菜单：使用 miuix 官方下拉分组。 */
private fun miuixAccessControlMenuEntries(
    context: Context,
    uiStore: UiStore,
    onRequest: (AccessControlDesign.Request) -> Unit,
    onReload: () -> Unit,
    onDismiss: () -> Unit,
): List<DropdownEntry> = listOf(
    DropdownEntry(
        listOf(
            DropdownItem(
                text = context.getString(R.string.select_all),
                onClick = { onRequest(AccessControlDesign.Request.SelectAll); onDismiss()
                },
            ),
            DropdownItem(
                text = context.getString(R.string.select_none),
                onClick = { onRequest(AccessControlDesign.Request.SelectNone); onDismiss()
                },
            ),
            DropdownItem(
                text = context.getString(R.string.select_invert),
                onClick = { onRequest(AccessControlDesign.Request.SelectInvert); onDismiss()
                },
            ),
        )
    ),
    DropdownEntry(
        listOf(
            DropdownItem(
                text = context.getString(R.string.import_),
                onClick = { onRequest(AccessControlDesign.Request.Import); onDismiss()
                },
            ),
            DropdownItem(
                text = context.getString(R.string.export),
                onClick = { onRequest(AccessControlDesign.Request.Export); onDismiss()
                },
            ),
        )
    ),
    DropdownEntry(
        listOf(
            DropdownItem(
                text = context.getString(R.string.sort_by_name),
                selected = uiStore.accessControlSort == AppInfoSort.Label,
                onClick = {
                    uiStore.accessControlSort = AppInfoSort.Label
                    onReload()
                    onDismiss()
                },
            ),
            DropdownItem(
                text = context.getString(R.string.sort_by_package_name),
                selected = uiStore.accessControlSort == AppInfoSort.PackageName,
                onClick = {
                    uiStore.accessControlSort = AppInfoSort.PackageName
                    onReload()
                    onDismiss()
                },
            ),
            DropdownItem(
                text = context.getString(R.string.sort_by_install_time),
                selected = uiStore.accessControlSort == AppInfoSort.InstallTime,
                onClick = {
                    uiStore.accessControlSort = AppInfoSort.InstallTime
                    onReload()
                    onDismiss()
                },
            ),
            DropdownItem(
                text = context.getString(R.string.sort_by_update_time),
                selected = uiStore.accessControlSort == AppInfoSort.UpdateTime,
                onClick = {
                    uiStore.accessControlSort = AppInfoSort.UpdateTime
                    onReload()
                    onDismiss()
                },
            ),
        )
    ),
    DropdownEntry(
        listOf(
            DropdownItem(
                text = context.getString(R.string.show_system_apps),
                selected = !uiStore.accessControlSystemApp,
                onClick = {
                    uiStore.accessControlSystemApp = !uiStore.accessControlSystemApp
                    onReload()
                    onDismiss()
                },
            ),
            DropdownItem(
                text = context.getString(R.string.reverse_order),
                selected = uiStore.accessControlReverse,
                onClick = {
                    uiStore.accessControlReverse = !uiStore.accessControlReverse
                    onReload()
                    onDismiss()
                },
            ),
        )
    ),
)

@Composable
private fun MiuixAppIcon(drawable: Drawable, modifier: Modifier = Modifier) {
    val bitmap = remember(drawable) {
        runCatching { drawable.toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }

    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = null, modifier = modifier)
    }
}