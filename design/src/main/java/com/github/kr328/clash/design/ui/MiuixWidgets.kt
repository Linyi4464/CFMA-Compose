package com.github.kr328.clash.design.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 当前页面的背景采样，供页面内的 Glass 对话框使用。 */
val LocalMiuixPageBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * miuix 输入弹窗：官方 GlassDialog + GlassTextField + GlassDialogButton（柔光玻璃样式）。
 * 需要在 Miuix Scaffold 内调用（页面骨架已通过 dialogs 槽位提供宿主）。
 */
@Composable
fun MiuixInputDialog(
    title: String,
    initial: String,
    hint: String?,
    error: String?,
    multiline: Boolean = false,
    validator: ((String) -> String?)? = null,
    backdrop: Backdrop? = LocalMiuixPageBackdrop.current,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val textState = rememberTextFieldState(initial)
    var localError by remember(initial) { mutableStateOf<String?>(null) }
    val shownError = localError ?: error

    GlassDialog(
        show = true,
        onDismissRequest = onDismiss,
        backdrop = backdrop,
        title = title,
        summary = shownError,
    ) {
        Column(Modifier.fillMaxWidth()) {
            GlassTextField(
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

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassDialogButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "取消", style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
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
                    role = GlassDialogButtonRole.Primary,
                ) {
                    Text(text = "确定", style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/** miuix 确认弹窗：官方 GlassDialog + GlassDialogButton。 */
@Composable
fun MiuixConfirmDialog(
    title: String,
    message: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    backdrop: Backdrop? = LocalMiuixPageBackdrop.current,
) {
    GlassDialog(
        show = true,
        onDismissRequest = onDismiss,
        backdrop = backdrop,
        title = title,
        summary = message,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            ) {
                Text(text = "取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                role = if (destructive) {
                    GlassDialogButtonRole.Destructive
                } else {
                    GlassDialogButtonRole.Primary
                },
            ) {
                Text(text = "确定", style = MiuixTheme.textStyles.button)
            }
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
    backdrop: Backdrop?,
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
    backdrop: Backdrop?,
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

/** miuix 加载弹窗：官方 GlassDialog + 官方 CircularProgressIndicator（不定进度）。 */
@Composable
fun MiuixLoadingDialog(
    message: String?,
    backdrop: Backdrop? = LocalMiuixPageBackdrop.current,
) {
    GlassDialog(
        show = true,
        onDismissRequest = {},
        backdrop = backdrop,
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(progress = null)
            if (!message.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = message,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 14.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}
