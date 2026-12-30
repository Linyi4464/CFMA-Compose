package com.github.kr328.clash.design

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.icon.MiuixIcons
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.topappbar.TopAppBarSurface
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class LogsDesign(context: Context) : Design<LogsDesign.Request>(context) {
    sealed class Request {
        object StartLogcat : Request()
        object DeleteAll : Request()

        data class OpenFile(val file: LogFile) : Request()
    }

    private var logs by mutableStateOf<List<LogFile>>(emptyList())
    private var deletePrompt by mutableStateOf(false)
    private var deleteContinuation: ((Boolean) -> Unit)? = null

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
                MaterialLogsScreen(
                    logs = logs,
                    deletePrompt = deletePrompt,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onStartLogcat = { requests.trySend(Request.StartLogcat) },
                    onDeleteAll = { requests.trySend(Request.DeleteAll) },
                    onOpen = { requests.trySend(Request.OpenFile(it)) },
                    onDeleteAnswer = { answer ->
                        deleteContinuation?.invoke(answer)
                        deleteContinuation = null
                        deletePrompt = false
                    },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixLogsScreen(
                    logs = logs,
                    deletePrompt = deletePrompt,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onStartLogcat = { requests.trySend(Request.StartLogcat) },
                    onDeleteAll = { requests.trySend(Request.DeleteAll) },
                    onOpen = { requests.trySend(Request.OpenFile(it)) },
                    onDeleteAnswer = { answer ->
                        deleteContinuation?.invoke(answer)
                        deleteContinuation = null
                        deletePrompt = false
                    },
                )
                return@setContent
            }
            LogsScreen(
                logs = logs,
                deletePrompt = deletePrompt,
                onBack = { (context as? Activity)?.onBackPressed() },
                onStartLogcat = { requests.trySend(Request.StartLogcat) },
                onDeleteAll = { requests.trySend(Request.DeleteAll) },
                onOpen = { requests.trySend(Request.OpenFile(it)) },
                onDeleteAnswer = { answer ->
                    deletePrompt = false
                    deleteContinuation?.invoke(answer)
                    deleteContinuation = null
                },
            )
        }
    }

    override val root: View
        get() = content

    suspend fun patchLogs(newLogs: List<LogFile>) {
        withContext(Dispatchers.Main) {
            logs = newLogs
        }
    }

    suspend fun requestDeleteAll(): Boolean = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { continuation ->
            deleteContinuation = { answer ->
                if (continuation.isActive) continuation.resume(answer)
            }
            deletePrompt = true
            continuation.invokeOnCancellation { deleteContinuation = null }
        }
    }
}

@Composable
private fun LogsScreen(
    logs: List<LogFile>,
    deletePrompt: Boolean,
    onBack: () -> Unit,
    onStartLogcat: () -> Unit,
    onDeleteAll: () -> Unit,
    onOpen: (LogFile) -> Unit,
    onDeleteAnswer: (Boolean) -> Unit,
) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val backdrop = rememberCouiBackdrop()
        val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()
        val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

        ProvideCouiBackdrop(backdrop) {
            Box(Modifier.fillMaxSize().background(colors.background)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .couiBackdrop(backdrop)
                        .background(colors.background)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = CouiPageDefaults.horizontalMargin,
                            end = CouiPageDefaults.horizontalMargin,
                            top = 56.dp + statusTop,
                            bottom = 32.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(logs, key = { it.fileName }) { file ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(CouiPageDefaults.shape)
                                    .background(colors.card)
                            ) {
                                Item(
                                    icon = {
                                        Image(
                                            painter = painterResource(R.drawable.ic_baseline_attach_file),
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(colors.accent),
                                            modifier = Modifier.size(CouiPageDefaults.iconSize),
                                        )
                                    },
                                    summary = {
                                        Text(
                                            text = file.date.toString(),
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
                                    onClick = { onOpen(file) },
                                ) {
                                    Text(
                                        text = file.fileName,
                                        kind = CouiTextKind.ItemTitle,
                                        color = colors.title,
                                    )
                                }
                            }
                        }
                    }
                }

                TopAppBarSurface(
                    backdrop = backdrop,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    topExtension = { statusTop },
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(56.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_arrow_back,
                            onClick = onBack,
                            iconSize = 22.dp,
                        )

                        BasicText(
                            text = context.getString(R.string.logs),
                            style = TextStyle(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.title,
                            ),
                            modifier = Modifier.weight(1f).padding(start = 4.dp),
                        )

                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_assignment,
                            onClick = onStartLogcat,
                            tint = colors.accent,
                        )

                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_clear_all,
                            onClick = onDeleteAll,
                        )
                    }
                }
            }
        }

        if (deletePrompt) {
            CouiDialog(
                onDismissRequest = { onDeleteAnswer(false) },
                confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.ok), { onDeleteAnswer(true) }),
                dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(context.getString(R.string.cancel), { onDeleteAnswer(false) }),
                title = context.getString(R.string.delete_all_logs),
                message = context.getString(R.string.delete_all_logs_warn),
                material = dialogWindow.material,
                backdrop = dialogWindow.backdrop,
            )
        }
    }
}

@Composable
private fun HeaderAction(icon: Int, tint: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun MiuixLogsScreen(
    logs: List<LogFile>,
    deletePrompt: Boolean,
    onBack: () -> Unit,
    onStartLogcat: () -> Unit,
    onDeleteAll: () -> Unit,
    onOpen: (LogFile) -> Unit,
    onDeleteAnswer: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        val scroll = rememberScrollState()

        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.logs),
            onBack = onBack,
            actions = {
                com.github.kr328.clash.design.ui.MiuixCircleIconButton(
                    onClick = onStartLogcat,
                    tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary,
                    iconRes = R.drawable.ic_baseline_assignment,
                )
                com.github.kr328.clash.design.ui.MiuixCircleIconButton(
                    onClick = onDeleteAll,
                    iconRes = R.drawable.ic_baseline_clear_all,
                )
            },
            dialogs = { _ ->
                if (deletePrompt) {
                    com.github.kr328.clash.design.ui.MiuixConfirmDialog(
                        title = context.getString(R.string.delete_all_logs),
                        message = context.getString(R.string.delete_all_logs_warn),
                        onConfirm = { onDeleteAnswer(true) },
                        onDismiss = { onDeleteAnswer(false) },
                        destructive = true,
                    )
                }
            },
        ) { _, padding ->
            androidx.compose.foundation.layout.Column(
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 24.dp)
            ) {
                if (logs.isEmpty()) {
                    top.yukonga.miuix.kmp.basic.Card(
                        Modifier.fillMaxWidth().padding(16.dp),
                        cornerRadius = 20.dp,
                    ) {
                        top.yukonga.miuix.kmp.basic.BasicComponent(
                            title = context.getString(R.string.logs),
                            summary = context.getString(R.string.proxy_empty_tips),
                        )
                    }
                } else {
                    top.yukonga.miuix.kmp.basic.Card(
                        Modifier.fillMaxWidth().padding(16.dp),
                        cornerRadius = 20.dp,
                    ) {
                        logs.forEach { file ->
                            top.yukonga.miuix.kmp.basic.BasicComponent(
                                title = file.fileName,
                                summary = file.date.toString(),
                                onClick = { onOpen(file) },
                            )
                        }
                    }
                }
            }
        }
    }
}
