package com.github.kr328.clash.design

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.github.kr328.clash.design.model.AppInfo
import com.github.kr328.clash.design.model.AppInfoSort
import com.github.kr328.clash.design.model.File
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.ui.MaterialInputDialog
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialTopBarIconButton
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.ValidatorFileName
import com.github.kr328.clash.design.util.elapsedIntervalString

/** Material You 版本的「访问控制（应用列表）」。 */
@Composable
internal fun MaterialAccessControlScreen(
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
    var menuOpen by remember { mutableStateOf(false) }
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

    MaterialPageScaffold(
        title = context.getString(R.string.access_control),
        dark = dark,
        onBack = onBack,
        actions = {
            MaterialTopBarIconButton(
                icon = if (searchOpen) R.drawable.ic_baseline_close else R.drawable.ic_baseline_search,
                contentDescription = context.getString(
                    if (searchOpen) R.string.close else R.string.search
                ),
                onClick = { if (searchOpen) onSearchClose() else onSearchOpen() },
            )
            Box {
                MaterialTopBarIconButton(
                    icon = R.drawable.ic_baseline_more_vert,
                    contentDescription = context.getString(R.string.more),
                    onClick = { menuOpen = true },
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    shape = MaterialTheme.shapes.small,
                ) {
                    MaterialMenuAction(context.getString(R.string.select_all)) {
                        menuOpen = false
                        onRequest(AccessControlDesign.Request.SelectAll)
                    }
                    MaterialMenuAction(context.getString(R.string.select_none)) {
                        menuOpen = false
                        onRequest(AccessControlDesign.Request.SelectNone)
                    }
                    MaterialMenuAction(context.getString(R.string.select_invert)) {
                        menuOpen = false
                        onRequest(AccessControlDesign.Request.SelectInvert)
                    }
                    MenuGroupDivider()
                    MaterialMenuAction(context.getString(R.string.import_)) {
                        menuOpen = false
                        onRequest(AccessControlDesign.Request.Import)
                    }
                    MaterialMenuAction(context.getString(R.string.export)) {
                        menuOpen = false
                        onRequest(AccessControlDesign.Request.Export)
                    }
                    MenuGroupDivider()
                    MaterialMenuAction(
                        context.getString(R.string.sort_by_name),
                        checked = uiStore.accessControlSort == AppInfoSort.Label,
                    ) {
                        menuOpen = false
                        uiStore.accessControlSort = AppInfoSort.Label
                        onReload()
                    }
                    MaterialMenuAction(
                        context.getString(R.string.sort_by_package_name),
                        checked = uiStore.accessControlSort == AppInfoSort.PackageName,
                    ) {
                        menuOpen = false
                        uiStore.accessControlSort = AppInfoSort.PackageName
                        onReload()
                    }
                    MaterialMenuAction(
                        context.getString(R.string.sort_by_install_time),
                        checked = uiStore.accessControlSort == AppInfoSort.InstallTime,
                    ) {
                        menuOpen = false
                        uiStore.accessControlSort = AppInfoSort.InstallTime
                        onReload()
                    }
                    MaterialMenuAction(
                        context.getString(R.string.sort_by_update_time),
                        checked = uiStore.accessControlSort == AppInfoSort.UpdateTime,
                    ) {
                        menuOpen = false
                        uiStore.accessControlSort = AppInfoSort.UpdateTime
                        onReload()
                    }
                    MenuGroupDivider()
                    MaterialMenuAction(
                        context.getString(R.string.show_system_apps),
                        checked = !uiStore.accessControlSystemApp,
                    ) {
                        menuOpen = false
                        uiStore.accessControlSystemApp = !uiStore.accessControlSystemApp
                        onReload()
                    }
                    MaterialMenuAction(
                        context.getString(R.string.reverse_order),
                        checked = uiStore.accessControlReverse,
                    ) {
                        menuOpen = false
                        uiStore.accessControlReverse = !uiStore.accessControlReverse
                        onReload()
                    }
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (searchOpen) {
                androidx.compose.material3.OutlinedTextField(
                    value = query,
                    onValueChange = onQuery,
                    singleLine = true,
                    placeholder = { Text(context.getString(R.string.search)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(visible, key = { it.packageName }) { app ->
                    Card(
                        Modifier.fillMaxWidth(),
                    ) {
                        ListItem(
                            onClick = { onToggle(app.packageName) },
                            supportingContent = { Text(app.packageName) },
                            leadingContent = { MaterialAppIcon(app) },
                            trailingContent = {
                                Switch(
                                    checked = app.packageName in selected,
                                    onCheckedChange = { onToggle(app.packageName) },
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        ) {
                            Text(app.label)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaterialAppIcon(app: AppInfo) {
    val bitmap = remember(app.icon) {
        runCatching { app.icon.toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.size(36.dp))
    } else {
        Box(Modifier.size(36.dp))
    }
}

@Composable
private fun MaterialMenuAction(
    text: String,
    checked: Boolean = false,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onClick,
        trailingIcon = if (checked) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_outline_check_circle),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun MenuGroupDivider() {
    HorizontalDivider(
        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** Material You 版本的「文件浏览」。 */
@Composable
internal fun MaterialFilesScreen(
    files: List<File>,
    editable: Boolean,
    inBaseDir: Boolean,
    now: Long,
    menuFile: File?,
    onBack: () -> Unit,
    onNew: () -> Unit,
    onOpen: (File) -> Unit,
    onMenu: (File) -> Unit,
    onDismissMenu: () -> Unit,
    onAction: (File, Int) -> Unit,
    rename: Pair<String, (String?) -> Unit>?,
    onRenameDismiss: () -> Unit,
    onRenameSubmit: (String?) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    MaterialPageScaffold(
        title = context.getString(R.string.files),
        dark = dark,
        onBack = onBack,
        actions = {
            MaterialTopBarIconButton(
                icon = R.drawable.ic_baseline_add,
                contentDescription = context.getString(R.string.add),
                onClick = onNew,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(files, key = { it.id }) { file ->
                Card(
                    Modifier.fillMaxWidth(),
                ) {
                    val menuExpanded = menuFile == file
                    ListItem(
                        onClick = { onOpen(file) },
                        supportingContent = {
                            Text(
                                (now - file.lastModified)
                                    .coerceAtLeast(0)
                                    .elapsedIntervalString(context)
                            )
                        },
                        leadingContent = {
                            Icon(
                                painter = painterResource(
                                    if (file.isDirectory) {
                                        R.drawable.ic_outline_folder
                                    } else {
                                        R.drawable.ic_baseline_attach_file
                                    }
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        trailingContent = {
                            if (editable) {
                                Box {
                                    IconButton(onClick = { onMenu(file) }) {
                                        Icon(
                                            painter = painterResource(
                                                R.drawable.ic_baseline_more_vert
                                            ),
                                            contentDescription = context.getString(R.string.more),
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = onDismissMenu,
                                        shape = MaterialTheme.shapes.small,
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(context.getString(R.string.rename)) },
                                            onClick = { onAction(file, 0) },
                                        )
                                        if (inBaseDir) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(context.getString(R.string.import_))
                                                },
                                                onClick = { onAction(file, 1) },
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text(context.getString(R.string.export)) },
                                            onClick = { onAction(file, 2) },
                                        )
                                        if (editable) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        context.getString(R.string.delete),
                                                        color = MaterialTheme.colorScheme.error,
                                                    )
                                                },
                                                onClick = { onAction(file, 3) },
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    ) {
                        Text(file.name)
                    }
                }
            }
        }
    }

    rename?.let { (initial, _) ->
        MaterialInputDialog(
            title = context.getString(R.string.file_name),
            initial = initial,
            hint = context.getString(R.string.file_name),
            errorText = context.getString(R.string.invalid_file_name),
            validator = { ValidatorFileName(it) },
            onDismiss = { onRenameDismiss() },
            onConfirm = { onRenameSubmit(it) },
        )
    }
}
