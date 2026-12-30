package com.github.kr328.clash.design.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Material You 二级页面骨架：标准 Small Top App Bar + 内容。 */
@Composable
fun MaterialPageScaffold(
    title: String,
    dark: Boolean,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    MaterialAppTheme(dark = dark) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLargeEmphasized,
                        )
                    },
                    navigationIcon = {
                        MaterialTopBarIconButton(
                            icon = com.github.kr328.clash.design.R.drawable.ic_baseline_arrow_back,
                            contentDescription = stringResource(com.github.kr328.clash.design.R.string.back),
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    },
                    actions = actions,
                )
            },
        ) { padding ->
            content(padding)
        }
    }
}

/** 顶栏图标动作：Material 3 Filled Icon Button。 */
@Composable
fun MaterialTopBarIconButton(
    icon: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = tint,
        ),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
        )
    }
}

/** 分组标题。 */
@Composable
fun MaterialSection(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

/**
 * Material 3 Expressive 分段列表容器：不再使用外层 Card。
 * 每行通过 [MaterialGroupScope.row] 注册，由容器按位置计算分段圆角与 2dp 间隔。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MaterialGroup(
    modifier: Modifier = Modifier,
    content: MaterialGroupScope.() -> Unit,
) {
    val scope = MaterialGroupScope().apply(content)
    val rows = scope.rows
    // segmentedColors() 默认容器色是 surface，与页面背景相同会导致分段不可见；
    // 按 M3 Expressive 示例使用 surfaceContainer 作为分段底色。
    val containerColor = MaterialTheme.colorScheme.surfaceContainer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        rows.forEachIndexed { index, row ->
            val shape = ListItemDefaults
                .segmentedShapes(index = index, count = rows.size)
                .shape
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(containerColor),
            ) {
                row()
            }
        }
    }
}

/** [MaterialGroup] 的行注册作用域。 */
class MaterialGroupScope {
    internal val rows = mutableListOf<@Composable () -> Unit>()

    fun row(content: @Composable () -> Unit) {
        rows.add(content)
    }
}

/** 开关行。 */
@Composable
fun MaterialSwitchRow(
    title: String,
    summary: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        onClick = { onCheckedChange(!checked) },
        enabled = enabled,
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = {
            Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = onCheckedChange,
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    ) {
        Text(title)
    }
}

/** 点击行（跳转 / 弹窗）。 */
@Composable
fun MaterialValueRow(
    title: String,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val support: (@Composable () -> Unit)? = summary?.let { { Text(it) } }
    val trailing: (@Composable () -> Unit)? = value?.let {
        {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    val colors = ListItemDefaults.colors(containerColor = Color.Transparent)

    if (onClick != null) {
        ListItem(
            onClick = onClick,
            enabled = enabled,
            supportingContent = support,
            trailingContent = trailing,
            colors = colors,
        ) {
            Text(title)
        }
    } else {
        ListItem(
            enabled = enabled,
            supportingContent = support,
            trailingContent = trailing,
            colors = colors,
        ) {
            Text(title)
        }
    }
}

/**
 * 行内锚定的单选菜单：Material 3 DropdownMenu + DropdownMenuItem。
 * 选中项仅使用行尾勾选图标，不覆盖菜单容器的颜色、形状与阴影。
 */
@Composable
fun MaterialMenuRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxWidth()) {
        MaterialValueRow(
            title = title,
            summary = summary,
            value = value,
            enabled = enabled,
            onClick = { expanded = true },
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = MaterialTheme.shapes.small,
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        expanded = false
                        onSelect(index)
                    },
                    trailingIcon = if (index == selectedIndex) {
                        {
                            Icon(
                                painter = painterResource(
                                    com.github.kr328.clash.design.R.drawable.ic_outline_check_circle
                                ),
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
        }
    }
}

/** 页面底部留白。 */
@Composable
fun MaterialBottomSpacer() {
    Spacer(Modifier.height(24.dp))
}

/** 链接行：标题 + 地址 + 箭头。 */
@Composable
fun MaterialLinkRow(
    title: String,
    url: String,
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        supportingContent = {
            Text(
                text = url,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            Icon(
                painter = painterResource(
                    com.github.kr328.clash.design.R.drawable.ic_coui_chevron
                ),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    ) {
        Text(title)
    }
}

/** 带尾部动作按钮的行（例如「更新」）。 */
@Composable
fun MaterialActionRow(
    title: String,
    icon: Int,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    ListItem(
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = {
            IconButton(onClick = onClick, enabled = enabled) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = title,
                    modifier = Modifier.size(22.dp),
                    tint = if (enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    ) {
        Text(title)
    }
}

/** 文本输入弹窗。 */
@Composable
fun MaterialInputDialog(
    title: String,
    initial: String = "",
    hint: String = "",
    errorText: String = "",
    validator: (String) -> Boolean = { true },
    confirmText: String = "",
    multiline: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val context = LocalContext.current
    var value by remember { mutableStateOf(initial) }
    var touched by remember { mutableStateOf(false) }
    val valid = validator(value)
    val resolvedError = errorText.ifBlank {
        context.getString(com.github.kr328.clash.design.R.string.invalid_format)
    }

    MaterialAppTheme(dark = context.isCouiDarkTheme()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = {
                        value = it
                        touched = true
                    },
                    label = { Text(hint) },
                    singleLine = !multiline,
                    minLines = if (multiline) 4 else 1,
                    maxLines = if (multiline) 8 else 1,
                    isError = touched && !valid,
                    supportingText = if (touched && !valid) {
                        { Text(resolvedError) }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { onConfirm(value) },
                    enabled = valid,
                ) {
                    Text(confirmText.ifBlank { context.getString(com.github.kr328.clash.design.R.string.ok) })
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(context.getString(com.github.kr328.clash.design.R.string.cancel))
                }
            },
        )
    }
}

/** 加载弹窗。 */
@Composable
fun MaterialLoadingDialog(message: String) {
    val context = LocalContext.current
    MaterialAppTheme(dark = context.isCouiDarkTheme()) {
        AlertDialog(
            onDismissRequest = {},
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CircularWavyProgressIndicator(
                        modifier = Modifier.size(24.dp),
                    )
                    Text(text = message, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {},
        )
    }
}

/** 二维码分享弹窗。 */
@Composable
fun MaterialQrCodeDialog(
    bitmap: android.graphics.Bitmap,
    title: String? = null,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val resolvedTitle = title ?: context.getString(com.github.kr328.clash.design.R.string.share_qr_code)
    MaterialAppTheme(dark = context.isCouiDarkTheme()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(resolvedTitle) },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    androidx.compose.foundation.Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = resolvedTitle,
                        modifier = Modifier.size(240.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(context.getString(com.github.kr328.clash.design.R.string.close))
                }
            },
        )
    }
}

/** 普通确认弹窗（删除等）。 */
@Composable
fun MaterialConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "",
    dismissText: String = "",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    MaterialAppTheme(dark = context.isCouiDarkTheme()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(confirmText.ifBlank { context.getString(com.github.kr328.clash.design.R.string.ok) })
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(dismissText.ifBlank { context.getString(com.github.kr328.clash.design.R.string.cancel) })
                }
            },
        )
    }
}

/** 图标（用 drawable 资源）。 */
@Composable
fun MaterialRowIcon(resId: Int, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Icon(
        painter = painterResource(resId),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(22.dp),
    )
}
