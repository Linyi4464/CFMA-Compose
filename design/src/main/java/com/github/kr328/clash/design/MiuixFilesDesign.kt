package com.github.kr328.clash.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.ui.rememberMiuixIcon
import com.github.kr328.clash.design.ui.MiuixCircleIconButton
import com.github.kr328.clash.design.ui.MiuixInputDialog
import com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.ValidatorFileName
import com.github.kr328.clash.design.util.elapsedIntervalString
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import com.github.kr328.clash.design.model.File

/** 文件浏览页的 miuix 版本。 */
@Composable
internal fun MiuixFilesScreen(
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
    val menuAnchor = top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor()
    val showMenu = remember { androidx.compose.runtime.mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(menuFile) {
        if (menuFile != null) {
            androidx.compose.runtime.withFrameNanos { }
            showMenu.value = true
        }
    }

    MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        MiuixSecondaryPageScaffold(
            title = context.getString(R.string.files),
            onBack = onBack,
            actions = {
                MiuixCircleIconButton(
                    onClick = onNew,
                    tint = MiuixTheme.colorScheme.primary,
                    iconRes = R.drawable.ic_baseline_add,
                )
            },
            overlay = { backdrop ->
                com.github.kr328.clash.design.ui.MiuixGlassEntriesHost(
                    show = showMenu.value,
                    onDismiss = {
                        showMenu.value = false
                        onDismissMenu()
                    },
                    anchor = menuAnchor,
                    backdrop = backdrop,
                    entries = remember(menuFile, inBaseDir, editable, context) {
                        val target = menuFile
                        val items = mutableListOf<top.yukonga.miuix.kmp.basic.DropdownItem>()
                        if (target != null) {
                            items += top.yukonga.miuix.kmp.basic.DropdownItem(
                                text = context.getString(R.string.rename),
                                onClick = { onAction(target, 0) },
                            )
                            if (inBaseDir) {
                                items += top.yukonga.miuix.kmp.basic.DropdownItem(
                                    text = context.getString(R.string.import_),
                                    onClick = { onAction(target, 1) },
                                )
                            }
                            items += top.yukonga.miuix.kmp.basic.DropdownItem(
                                text = context.getString(R.string.export),
                                onClick = { onAction(target, 2) },
                            )
                            if (editable) {
                                items += top.yukonga.miuix.kmp.basic.DropdownItem(
                                    text = context.getString(R.string.delete),
                                    onClick = { onAction(target, 3) },
                                )
                            }
                        }
                        listOf(top.yukonga.miuix.kmp.basic.DropdownEntry(items))
                    },
                    anchorContent = {
                        Image(
                            imageVector = rememberMiuixIcon(MiuixIcons.Symbol.More),
                            contentDescription = null,
                        )
                    },
                )
            },
            dialogs = { _ ->
                rename?.let { (initial, _) ->
                    MiuixInputDialog(
                        title = context.getString(R.string.file_name),
                        initial = initial,
                        hint = context.getString(R.string.file_name),
                        error = null,
                        validator = { name ->
                            if (ValidatorFileName(name)) {
                                null
                            } else {
                                context.getString(R.string.invalid_file_name)
                            }
                        },
                        onDismiss = { onRenameSubmit(null) },
                        onConfirm = { onRenameSubmit(it) },
                    )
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
                items(files, key = { it.id }) { file ->
                    Card(
                        Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                    ) {
                        BasicComponent(
                            title = file.name,
                            summary = (now - file.lastModified)
                                .coerceAtLeast(0)
                                .elapsedIntervalString(context),
                            startAction = {
                                Image(
                                    painter = painterResource(
                                        if (file.isDirectory) R.drawable.ic_outline_folder
                                        else R.drawable.ic_baseline_attach_file
                                    ),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.primary),
                                    modifier = Modifier.size(22.dp),
                                )
                            },
                            endActions = if (editable) {
                                {
                                    val active = menuFile == file
                                    androidx.compose.foundation.layout.Box(
                                        Modifier
                                            .size(40.dp)
                                            .then(
                                                if (active) {
                                                    Modifier.glassPopupAnchor(
                                                        menuAnchor,
                                                        cornerRadius = 20.dp,
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { onMenu(file) },
                                        contentAlignment = androidx.compose.ui.Alignment.Center,
                                    ) {
                                        Image(
                                            imageVector = rememberMiuixIcon(MiuixIcons.Symbol.More),
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(
                                                MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            ),
                                            modifier = Modifier
                                                .size(22.dp)
                                                .then(
                                                    if (active) {
                                                        Modifier.glassPopupAnchorContent(menuAnchor)
                                                    } else {
                                                        Modifier
                                                    }
                                                ),
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                            onClick = { onOpen(file) },
                        )
                    }
                }
            }
        }
    }
}
