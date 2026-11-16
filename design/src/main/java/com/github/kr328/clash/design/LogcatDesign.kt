package com.github.kr328.clash.design

import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.design.ui.ToastDuration
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.topappbar.TopAppBarSurface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.height
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class LogcatDesign(
    context: Context,
    streaming: Boolean,
) : Design<LogcatDesign.Request>(context) {
    enum class Request {
        Close, Delete, Export, Stop
    }

    private var streamingState by mutableStateOf(streaming)

    fun stopStreaming() {
        streamingState = false
    }

    private var messages by mutableStateOf<List<LogMessage>>(emptyList())

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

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
                MaterialLogcatScreen(
                    messages = messages,
                    streaming = streamingState,
                    timeFormat = timeFormat,
                    onCopy = { text ->
                        val data = ClipData.newPlainText("log_message", text)
                        context.getSystemService<ClipboardManager>()?.setPrimaryClip(data)
                        launch { showToast(R.string.copied, ToastDuration.Short) }
                    },
                    onBack = { requests.trySend(Request.Close) },
                    onDelete = { requests.trySend(Request.Delete) },
                    onStop = { requests.trySend(Request.Stop) },
                    onExport = { requests.trySend(Request.Export) },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixLogcatScreen(
                    messages = messages,
                    streaming = streamingState,
                    timeFormat = timeFormat,
                    onCopy = { text ->
                        val data = ClipData.newPlainText("log_message", text)
                        context.getSystemService<ClipboardManager>()?.setPrimaryClip(data)
                        launch { showToast(R.string.copied, ToastDuration.Short) }
                    },
                    onBack = { requests.trySend(Request.Close) },
                    onDelete = { requests.trySend(Request.Delete) },
                    onStop = { requests.trySend(Request.Stop) },
                    onExport = { requests.trySend(Request.Export) },
                )
                return@setContent
            }
            LogcatScreen(
                messages = messages,
                streaming = streamingState,
                timeFormat = timeFormat,
                onCopy = { text ->
                    val data = ClipData.newPlainText("log_message", text)
                    context.getSystemService<ClipboardManager>()?.setPrimaryClip(data)
                    launch { showToast(R.string.copied, ToastDuration.Short) }
                },
                onBack = { requests.trySend(Request.Close) },
                onDelete = { requests.trySend(Request.Delete) },
                onStop = { requests.trySend(Request.Stop) },
                onExport = { requests.trySend(Request.Export) },
            )
        }
    }

    override val root: View
        get() = content

    suspend fun patchMessages(messages: List<LogMessage>, removed: Int, appended: Int) {
        withContext(Dispatchers.Main) {
            this@LogcatDesign.messages = messages
        }
    }
}

@Composable
private fun LogcatScreen(
    messages: List<LogMessage>,
    streaming: Boolean,
    timeFormat: SimpleDateFormat,
    onCopy: (String) -> Unit,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onStop: () -> Unit,
    onExport: () -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streaming) {
        if (messages.isNotEmpty()) {
            if (streaming) {
                listState.scrollToItem(messages.size - 1)
            }
        }
    }

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()

        val backdrop = rememberCouiBackdrop()

        ProvideCouiBackdrop(backdrop) {
            val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()

            Box(Modifier.fillMaxSize().background(colors.background)) {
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
                            top = 56.dp + statusTop,
                            bottom = 32.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(messages) { message ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(CouiPageDefaults.shape)
                                    .background(colors.card)
                                    .clickable { onCopy(message.message) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "${timeFormat.format(message.time)}  ${message.level.name}",
                                        kind = CouiTextKind.ItemSummary,
                                        color = levelColor(message.level, colors.accent, colors.summary),
                                    )

                                    Spacer(Modifier.size(4.dp))

                                    BasicText(
                                        text = message.message,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            color = colors.title,
                                            fontFamily = FontFamily.Monospace,
                                        ),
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
                            iconSize = 22.dp,
                            onClick = onBack,
                        )

                        BasicText(
                            text = context.getString(R.string.logcat),
                            style = TextStyle(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.title,
                            ),
                            modifier = Modifier.weight(1f).padding(start = 6.dp),
                        )

                        if (streaming) {
                            CouiTopBarButton(
                                icon = R.drawable.ic_baseline_stop,
                                onClick = onStop,
                                tint = androidx.compose.ui.graphics.Color(0xFFE5484D),
                            )
                        }

                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_delete,
                            onClick = onDelete,
                        )

                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_publish,
                            onClick = onExport,
                            tint = colors.accent,
                        )
                    }
                }
            }
        }
    }
}

private fun levelColor(level: LogMessage.Level, accent: Color, summary: Color): Color = when (level) {
    LogMessage.Level.Error -> Color(0xFFE5484D)
    LogMessage.Level.Warning -> Color(0xFFF5A524)
    LogMessage.Level.Info -> accent
    LogMessage.Level.Debug -> summary
    LogMessage.Level.Silent -> summary
    else -> summary
}

@Composable
private fun HeaderAction(icon: Int, tint: Color, onClick: () -> Unit) {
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
private fun MiuixLogcatScreen(
    messages: List<LogMessage>,
    streaming: Boolean,
    timeFormat: SimpleDateFormat,
    onCopy: (String) -> Unit,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onStop: () -> Unit,
    onExport: () -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {

        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.logcat),
            onBack = onBack,
            actions = {
                if (streaming) {
                    com.github.kr328.clash.design.ui.MiuixCircleIconButton(
                        onClick = onStop,
                        tint = androidx.compose.ui.graphics.Color(0xFFE53935),
                        iconRes = R.drawable.ic_baseline_stop,
                    )
                }
                com.github.kr328.clash.design.ui.MiuixCircleIconButton(
                    onClick = onDelete,
                    iconRes = R.drawable.ic_baseline_delete,
                )
                com.github.kr328.clash.design.ui.MiuixCircleIconButton(
                    onClick = onExport,
                    tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary,
                    iconRes = R.drawable.ic_baseline_publish,
                )
            },
        ) { _, padding ->
            androidx.compose.foundation.lazy.LazyColumn(
                state = listState,
                modifier = androidx.compose.ui.Modifier
                    .fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
            ) {
                items(messages) { message ->
                    top.yukonga.miuix.kmp.basic.Card(cornerRadius = 14.dp) {
                        androidx.compose.foundation.layout.Column(
                            androidx.compose.ui.Modifier
                                .fillMaxWidth()
                                .clickable { onCopy(message.message) }
                                .padding(12.dp)
                        ) {
                            top.yukonga.miuix.kmp.basic.Text(
                                text = "${timeFormat.format(message.time)}  ${message.level.name}",
                                fontSize = 12.sp,
                                color = levelColor(
                                    message.level,
                                    top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary,
                                    top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                ),
                            )

                            androidx.compose.foundation.layout.Spacer(
                                androidx.compose.ui.Modifier.size(4.dp)
                            )

                            androidx.compose.foundation.text.BasicText(
                                text = message.message,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontSize = 12.sp,
                                    color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
