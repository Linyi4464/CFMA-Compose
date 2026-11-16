package com.github.kr328.clash.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Material You 页面骨架：大标题顶栏（滚动折叠）+ 内容。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialPageScaffold(
    title: String,
    dark: Boolean,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    MaterialAppTheme(dark = dark) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                LargeTopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(
                                    com.github.kr328.clash.design.R.drawable.ic_baseline_arrow_back
                                ),
                                contentDescription = null,
                            )
                        }
                    },
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { padding ->
            content(padding)
        }
    }
}

/** 分组标题。 */
@Composable
fun MaterialSection(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp),
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.primary,
    )
}

/** 分组卡片容器：一整张卡，行间用 [MaterialRowDivider] 打缺口。 */
@Composable
fun MaterialGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(content = content)
    }
}

/** 行间「缺口」：与页面同色的粗分隔线，两端 2dp 圆角。 */
@Composable
fun MaterialRowDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.5.dp)
            .background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(2.dp),
            )
    )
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
        headlineContent = { Text(title, fontSize = 16.sp) },
        supportingContent = summary?.let { { Text(it, fontSize = 13.sp) } },
        trailingContent = {
            Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = onCheckedChange,
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(enabled = enabled) { onCheckedChange(!checked) },
    )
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
    ListItem(
        headlineContent = { Text(title, fontSize = 16.sp) },
        supportingContent = summary?.let { { Text(it, fontSize = 13.sp) } },
        trailingContent = value?.let {
            {
                Text(
                    text = it,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = if (onClick != null) {
            Modifier.clickable(enabled = enabled, onClick = onClick)
        } else {
            Modifier
        },
    )
}

/** 弹出菜单底色：比卡片更深一档（深色模式压暗，浅色模式提亮）。 */
@Composable
fun materialMenuContainerColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.surface.luminance() < 0.5f) {
        scheme.surfaceContainerLow
    } else {
        scheme.surfaceContainerHighest
    }
}

/**
 * 行内锚定的单选菜单（KernelSU 风格）：点击行后贴着这一行向下弹出，靠右对齐，
 * 不是独立的居中窗口；选中项是填充色胶囊 + 勾。
 */
@Composable
fun MaterialMenuRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    menuMaxWidth: Dp = 260.dp,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // 菜单宽度：跟随行宽（左右各留 8dp），上限 menuMaxWidth，再整体靠右对齐
        val popupWidth = (maxWidth - 16.dp).coerceAtMost(menuMaxWidth)
        val offsetX = (maxWidth - popupWidth - 8.dp).coerceAtLeast(0.dp)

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
            offset = DpOffset(offsetX, 4.dp),
            shape = RoundedCornerShape(20.dp),
            containerColor = materialMenuContainerColor(),
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
        ) {
            Column(
                Modifier
                    .width(popupWidth)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                options.forEachIndexed { index, option ->
                    val selected = index == selectedIndex
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    Color.Transparent
                                }
                            )
                            .clickable {
                                expanded = false
                                onSelect(index)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (selected) {
                            Icon(
                                painter = painterResource(
                                    com.github.kr328.clash.design.R.drawable.ic_outline_check_circle
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(Modifier.size(10.dp))
                        }
                        Text(
                            text = option,
                            fontSize = 15.sp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }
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
        headlineContent = { Text(title, fontSize = 15.sp) },
        supportingContent = {
            Text(
                text = url,
                fontSize = 12.sp,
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
        modifier = Modifier.clickable(onClick = onClick),
    )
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
        headlineContent = { Text(title, fontSize = 16.sp) },
        supportingContent = summary?.let { { Text(it, fontSize = 13.sp) } },
        trailingContent = {
            IconButton(onClick = onClick, enabled = enabled) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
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
    )
}

/** 文本输入弹窗。 */
@Composable
fun MaterialInputDialog(
    title: String,
    initial: String = "",
    hint: String = "",
    errorText: String = "格式不正确",
    validator: (String) -> Boolean = { true },
    confirmText: String = "确定",
    multiline: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val dialogContext = androidx.compose.ui.platform.LocalContext.current
    var value by remember { mutableStateOf(initial) }
    var touched by remember { mutableStateOf(false) }
    val valid = validator(value)

    MaterialAppTheme(dark = dialogContext.isCouiDarkTheme()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = {
                androidx.compose.material3.OutlinedTextField(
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
                        { Text(errorText) }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            containerColor = materialMenuContainerColor(),
            shape = RoundedCornerShape(24.dp),
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { onConfirm(value) },
                    enabled = valid,
                ) { Text(confirmText) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = onDismiss) { Text("取消") }
            },
        )
    }
}

/** 加载弹窗。 */
@Composable
fun MaterialLoadingDialog(message: String) {
    val dialogContext = androidx.compose.ui.platform.LocalContext.current
    MaterialAppTheme(dark = dialogContext.isCouiDarkTheme()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {},
            containerColor = materialMenuContainerColor(),
            shape = RoundedCornerShape(24.dp),
            text = {
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 3.dp,
                    )
                    Text(message, fontSize = 15.sp)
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
    title: String = "分享二维码",
    onDismiss: () -> Unit,
) {
    val dialogContext = androidx.compose.ui.platform.LocalContext.current
    MaterialAppTheme(dark = dialogContext.isCouiDarkTheme()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = materialMenuContainerColor(),
            shape = RoundedCornerShape(24.dp),
            title = { Text(title) },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    androidx.compose.foundation.Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(240.dp),
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = onDismiss) { Text("关闭") }
            },
        )
    }
}

/** 普通确认弹窗（删除等），底色与弹出菜单一致。 */
@Composable
fun MaterialConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "确定",
    dismissText: String = "取消",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dialogContext = androidx.compose.ui.platform.LocalContext.current
    MaterialAppTheme(dark = dialogContext.isCouiDarkTheme()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = { Text(message, fontSize = 14.sp) },
            containerColor = materialMenuContainerColor(),
            shape = RoundedCornerShape(24.dp),
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = onConfirm) { Text(confirmText) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = onDismiss) { Text(dismissText) }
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
