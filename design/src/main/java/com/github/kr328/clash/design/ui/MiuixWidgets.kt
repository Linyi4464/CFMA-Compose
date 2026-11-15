package com.github.kr328.clash.design.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * miuix 输入弹窗：官方 WindowDialog + 官方 TextField + TextButton。
 * 使用官方 WindowDialog（窗口级弹窗，无需 Scaffold PopupHost）。
 */
@Composable
fun MiuixInputDialog(
    title: String,
    initial: String,
    hint: String?,
    error: String?,
    multiline: Boolean = false,
    validator: ((String) -> String?)? = null,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val textState = rememberTextFieldState(initial)
    var localError by remember(initial) { mutableStateOf<String?>(null) }
    val shownError = localError ?: error

    WindowDialog(
        show = true,
        title = title,
        summary = shownError,
        onDismissRequest = onDismiss,
    ) {
        Column(Modifier.fillMaxWidth()) {
            TextField(
                state = textState,
                modifier = Modifier.fillMaxWidth(),
                label = hint ?: "",
                useLabelAsPlaceholder = hint != null,
                lineLimits = if (multiline) {
                    TextFieldLineLimits.MultiLine()
                } else {
                    TextFieldLineLimits.SingleLine
                },
            )

            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth()) {
                TextButton(
                    text = "取消",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(16.dp))
                TextButton(
                    text = "确定",
                    onClick = {
                        val value = textState.text.toString()
                        val result = validator?.invoke(value)
                        if (result != null) {
                            localError = result
                        } else {
                            onConfirm(value)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

/** miuix 确认弹窗：官方 WindowDialog。 */
@Composable
fun MiuixConfirmDialog(
    title: String,
    message: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    WindowDialog(
        show = true,
        title = title,
        summary = message,
        onDismissRequest = onDismiss,
    ) {
        Row(Modifier.fillMaxWidth()) {
            TextButton(
                text = "取消",
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(16.dp))
            TextButton(
                text = "确定",
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }
}

/** miuix 风格开关行。 */
@Composable
fun MiuixSwitchRow(
    title: String,
    summary: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    BasicComponent(
        title = title,
        summary = summary,
        endActions = {
            top.yukonga.miuix.kmp.basic.Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = onCheckedChange,
            )
        },
        onClick = { if (enabled) onCheckedChange(!checked) },
    )
}

/** 玻璃分组菜单宿主（与设置页下拉同款材质）。需放在 `layerBackdrop` 之外的全屏容器里。 */
@Composable
fun MiuixGlassEntriesHost(
    show: Boolean,
    onDismiss: () -> Unit,
    anchor: top.yukonga.miuix.kmp.glass.GlassPopupAnchor,
    backdrop: top.yukonga.miuix.kmp.blur.Backdrop?,
    entries: List<top.yukonga.miuix.kmp.basic.DropdownEntry>,
    anchorContent: @Composable (() -> Unit)? = null,
) {
    Box(Modifier.fillMaxSize()) {
        GlassIconDropdownMenu(
            show = show,
            onDismissRequest = onDismiss,
            anchor = anchor,
            anchorContent = {
                if (anchorContent != null) {
                    anchorContent()
                } else {
                    Image(
                        painter = painterResource(
                            com.github.kr328.clash.design.R.drawable.ic_coui_chevron
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            },
            entries = entries,
            backdrop = backdrop,
            collapseOnSelection = true,
        )
    }
}

/** 单组选项的玻璃菜单宿主。 */
@Composable
fun MiuixGlassMenuHost(
    show: Boolean,
    onDismiss: () -> Unit,
    anchor: top.yukonga.miuix.kmp.glass.GlassPopupAnchor,
    backdrop: top.yukonga.miuix.kmp.blur.Backdrop?,
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    MiuixGlassEntriesHost(
        show = show,
        onDismiss = onDismiss,
        anchor = anchor,
        backdrop = backdrop,
        entries = listOf(
            top.yukonga.miuix.kmp.basic.DropdownEntry(
                items.mapIndexed { index, text ->
                    top.yukonga.miuix.kmp.basic.DropdownItem(
                        text = text,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) },
                    )
                }
            )
        ),
    )
}

/** miuix 加载弹窗：官方 WindowDialog + 官方 CircularProgressIndicator（不定进度）。 */
@Composable
fun MiuixLoadingDialog(message: String?) {
    WindowDialog(
        show = true,
        onDismissRequest = null,
        content = {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) {
                top.yukonga.miuix.kmp.basic.CircularProgressIndicator(progress = null)
                if (!message.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    top.yukonga.miuix.kmp.basic.Text(
                        text = message,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp),
                        color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        },
    )
}