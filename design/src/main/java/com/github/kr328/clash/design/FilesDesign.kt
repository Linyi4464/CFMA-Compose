package com.github.kr328.clash.design

import android.app.Activity
import android.content.Context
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.model.File
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.ValidatorFileName
import com.github.kr328.clash.design.util.elapsedIntervalString
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.dialog.InputDialog
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/** 文件浏览页，Compose + COUI；对外 API 与原 View 版本一致。 */
class FilesDesign(context: Context) : Design<FilesDesign.Request>(context) {
    sealed class Request {
        data class OpenFile(val file: File) : Request()
        data class OpenDirectory(val file: File) : Request()
        data class RenameFile(val file: File) : Request()
        data class DeleteFile(val file: File) : Request()
        data class ImportFile(val file: File?) : Request()
        data class ExportFile(val file: File) : Request()

        object PopStack : Request()
    }

    private data class State(
        val files: List<File> = emptyList(),
        val currentInBaseDir: Boolean = false,
        val now: Long = 0L,
        val menuFile: File? = null,
    )

    private val state: MutableState<State> = mutableStateOf(State())

    private var renameRequest: MutableState<Pair<String, (String?) -> Unit>?> = mutableStateOf(null)

    var configurationEditable: Boolean = true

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
                MaterialFilesScreen(
                    files = state.value.files,
                    editable = configurationEditable,
                    inBaseDir = state.value.currentInBaseDir,
                    now = state.value.now,
                    menuFile = state.value.menuFile,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onNew = { requestNew() },
                    onOpen = { requestOpen(it) },
                    onMenu = { state.value = state.value.copy(menuFile = it) },
                    onDismissMenu = { state.value = state.value.copy(menuFile = null) },
                    onAction = { file, action ->
                        state.value = state.value.copy(menuFile = null)
                        when (action) {
                            0 -> requests.trySend(Request.RenameFile(file))
                            1 -> requests.trySend(Request.ImportFile(file))
                            2 -> requests.trySend(Request.ExportFile(file))
                            3 -> requests.trySend(Request.DeleteFile(file))
                        }
                    },
                    rename = renameRequest.value,
                    onRenameDismiss = { renameRequest.value = null },
                    onRenameSubmit = { value ->
                        renameRequest.value?.second?.invoke(value)
                        renameRequest.value = null
                    },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixFilesScreen(
                    files = state.value.files,
                    editable = configurationEditable,
                    inBaseDir = state.value.currentInBaseDir,
                    now = state.value.now,
                    menuFile = state.value.menuFile,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onNew = { requestNew() },
                    onOpen = { requestOpen(it) },
                    onMenu = { state.value = state.value.copy(menuFile = it) },
                    onDismissMenu = { state.value = state.value.copy(menuFile = null) },
                    onAction = { file, action ->
                        state.value = state.value.copy(menuFile = null)
                        when (action) {
                            0 -> requests.trySend(Request.RenameFile(file))
                            1 -> requests.trySend(Request.ImportFile(file))
                            2 -> requests.trySend(Request.ExportFile(file))
                            3 -> requests.trySend(Request.DeleteFile(file))
                        }
                    },
                    rename = renameRequest.value,
                    onRenameDismiss = { renameRequest.value = null },
                    onRenameSubmit = { value ->
                        renameRequest.value?.second?.invoke(value)
                        renameRequest.value = null
                    },
                )
                return@setContent
            }
            FilesScreen(
                state = state.value,
                editable = configurationEditable,
                inBaseDir = state.value.currentInBaseDir,
                onBack = { (context as? Activity)?.onBackPressed() },
                onNew = { requestNew() },
                onOpen = { requestOpen(it) },
                onMenu = { state.value = state.value.copy(menuFile = it) },
                onDismissMenu = { state.value = state.value.copy(menuFile = null) },
                onAction = { file, action ->
                    state.value = state.value.copy(menuFile = null)
                    when (action) {
                        0 -> requests.trySend(Request.RenameFile(file))
                        1 -> requests.trySend(Request.ImportFile(file))
                        2 -> requests.trySend(Request.ExportFile(file))
                        3 -> requests.trySend(Request.DeleteFile(file))
                    }
                },
                rename = renameRequest.value,
                onRenameDismiss = { renameRequest.value = null },
                onRenameSubmit = { value ->
                    renameRequest.value?.second?.invoke(value)
                    renameRequest.value = null
                },
            )
        }
    }

    override val root: View
        get() = content

    suspend fun swapFiles(files: List<File>, currentInBaseDir: Boolean) {
        withContext(Dispatchers.Main) {
            state.value = state.value.copy(
                files = files,
                currentInBaseDir = currentInBaseDir,
                now = System.currentTimeMillis(),
            )
        }
    }

    fun updateElapsed() {
        state.value = state.value.copy(now = System.currentTimeMillis())
    }

    suspend fun requestFileName(name: String): String {
        return withContext(Dispatchers.Main) {
            kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
                renameRequest.value = name to { result ->
                    if (continuation.isActive) continuation.resume(result ?: name)
                }
            }
        }
    }

    fun requestNew() {
        requests.trySend(Request.ImportFile(null))
    }

    // 兼容旧布局 dialog_files_menu.xml 的 data binding
    fun requestRename(dialog: android.app.Dialog, file: File) {
        requests.trySend(Request.RenameFile(file))
        dialog.dismiss()
    }

    fun requestImport(dialog: android.app.Dialog, file: File) {
        requests.trySend(Request.ImportFile(file))
        dialog.dismiss()
    }

    fun requestExport(dialog: android.app.Dialog, file: File) {
        requests.trySend(Request.ExportFile(file))
        dialog.dismiss()
    }

    fun requestDelete(dialog: android.app.Dialog, file: File) {
        requests.trySend(Request.DeleteFile(file))
        dialog.dismiss()
    }

    private fun requestOpen(file: File) {
        if (file.isDirectory) requests.trySend(Request.OpenDirectory(file))
        else requests.trySend(Request.OpenFile(file))
    }

    @Composable
private fun FilesScreen(
    state: State,
    editable: Boolean,
    inBaseDir: Boolean,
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

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val backdrop = com.itos.coui.backdrop.rememberCouiBackdrop()
        val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        val behavior =
            com.itos.coui.topappbar.CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(listState)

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
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = CouiPageDefaults.horizontalMargin,
                        end = CouiPageDefaults.horizontalMargin,
                        top = 110.dp + statusTop,
                        bottom = 32.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.files, key = { it.id }) { file ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(CouiPageDefaults.shape)
                                .background(colors.card)
                        ) {
                            Item(
                                icon = {
                                    Image(
                                        painter = painterResource(
                                            if (file.isDirectory) R.drawable.ic_outline_folder
                                            else R.drawable.ic_baseline_attach_file
                                        ),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.accent),
                                        modifier = Modifier.size(CouiPageDefaults.iconSize),
                                    )
                                },
                                summary = {
                                    val delta = (state.now - file.lastModified).coerceAtLeast(0)
                                    Text(
                                        text = delta.elapsedIntervalString(context),
                                        kind = CouiTextKind.ItemSummary,
                                        color = colors.summary,
                                    )
                                },
                                trailing = {
                                    if (editable) {
                                        com.github.kr328.clash.design.ui.CouiMenuTrigger(
                                            items = buildList {
                                                add(com.itos.coui.menu.CouiMenuItem(0, context.getString(R.string.rename)))
                                                if (inBaseDir) {
                                                    add(com.itos.coui.menu.CouiMenuItem(1, context.getString(R.string.import_)))
                                                }
                                                add(com.itos.coui.menu.CouiMenuItem(2, context.getString(R.string.export)))
                                                if (editable) {
                                                    add(
                                                        com.itos.coui.menu.CouiMenuItem(
                                                            3,
                                                            context.getString(R.string.delete),
                                                            dividerBefore = true,
                                                        )
                                                    )
                                                }
                                            },
                                            onSelect = { action -> onAction(file, action) },
                                        ) { open ->
                                            Box(
                                                Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .clickable(onClick = open),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Image(
                                                    painter = painterResource(R.drawable.ic_baseline_more_vert),
                                                    contentDescription = null,
                                                    colorFilter = ColorFilter.tint(colors.summary),
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                    }
                                },
                                onClick = { onOpen(file) },
                            ) {
                                Text(text = file.name, kind = CouiTextKind.ItemTitle, color = colors.title)
                            }
                        }
                    }
                }
            }

            com.github.kr328.clash.design.ui.CouiLargeTopBarActions(
                backdrop = backdrop,
                scrollBehavior = behavior,
                modifier = Modifier.align(Alignment.TopCenter),
                onBack = onBack,
                title = context.getString(R.string.files),
            ) {
                com.github.kr328.clash.design.ui.CouiTopBarButton(
                    icon = R.drawable.ic_baseline_add,
                    onClick = onNew,
                )
            }
        }

        state.menuFile?.let { file ->
            FilesMenuDialog(
                file = file,
                inBaseDir = inBaseDir,
                editable = editable,
                onDismiss = onDismissMenu,
                onAction = { onAction(file, it) },
            )
        }

        rename?.let { (initial, _) ->
            RenameDialog(initial, onRenameDismiss, onRenameSubmit)
        }
    }
}

    @Composable
    private fun FilesMenuDialog(
        file: File,
        inBaseDir: Boolean,
        editable: Boolean,
        onDismiss: () -> Unit,
        onAction: (Int) -> Unit,
    ) {
        val context = LocalContext.current
        val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

        CouiDialog(
            onDismissRequest = onDismiss,
            confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.close), onDismiss),
            title = file.name,
            material = dialogWindow.material,
            backdrop = dialogWindow.backdrop,
        ) {
            Column {
                MenuRow(context.getString(R.string.rename), R.drawable.ic_baseline_edit) { onAction(0) }
                Divider()
                if (inBaseDir) {
                    MenuRow(context.getString(R.string.import_), R.drawable.ic_baseline_publish) { onAction(1) }
                    Divider()
                }
                MenuRow(context.getString(R.string.export), R.drawable.ic_baseline_cloud_download) { onAction(2) }
                if (editable) {
                    Divider()
                    MenuRow(
                        context.getString(R.string.delete),
                        R.drawable.ic_baseline_delete,
                        com.itos.coui.theme.CouiColor.Night.RED,
                    ) { onAction(3) }
                }
            }
        }
    }

    @Composable
    private fun MenuRow(
        title: String,
        icon: Int,
        tint: androidx.compose.ui.graphics.Color = CouiPageDefaults.themeColors().accent,
        onClick: () -> Unit,
    ) {
        val colors = CouiPageDefaults.themeColors()

        Item(
            icon = {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(tint),
                    modifier = Modifier.size(CouiPageDefaults.iconSize),
                )
            },
            onClick = onClick,
        ) {
            Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
        }
    }

    @Composable
    private fun RenameDialog(initial: String, onDismiss: () -> Unit, onSubmit: (String?) -> Unit) {
        val context = LocalContext.current
        val inputState = androidx.compose.foundation.text.input.rememberTextFieldState(initial)
        var error by remember(initial) { mutableStateOf<String?>(null) }
        var errorFor by remember(initial) { mutableStateOf("") }
        val text = inputState.text.toString()
        val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

        InputDialog(
            state = inputState,
            onDismissRequest = onDismiss,
            confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.ok), {
                if (ValidatorFileName(text)) onSubmit(text)
                else {
                    error = context.getString(R.string.invalid_file_name)
                    errorFor = text
                }
            }),
            clearContentDescription = context.getString(R.string.clear),
            title = context.getString(R.string.file_name),
            placeholder = context.getString(R.string.file_name),
            message = if (error != null && errorFor == text) error else null,
            dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(context.getString(R.string.cancel), { onSubmit(null) }),
            material = dialogWindow.material,
            backdrop = dialogWindow.backdrop,
        )
    }
}
