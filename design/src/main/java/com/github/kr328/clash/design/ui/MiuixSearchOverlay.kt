package com.github.kr328.clash.design.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 搜索浮层：直接使用 miuix 0.9.5 官方 GlassSearchOverlay
 * （渐进模糊顶带 + 胶囊玻璃搜索栏的柔光玻璃样式）。
 */
@Composable
fun MiuixSearchOverlay(
    expanded: Boolean,
    label: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(String) -> Unit = {},
) {
    top.yukonga.miuix.kmp.glass.GlassSearchOverlay(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier,
        label = label,
        content = content,
    )
}
