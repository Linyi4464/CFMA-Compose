package com.github.kr328.clash.design.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.effect.CouiFloatingMaterial
import com.itos.coui.floatingactionbutton.CouiFabDefaults
import com.itos.coui.floatingactionbutton.Fab
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.theme.CouiTheme

/**
 * 小尺寸 COUI 图标悬浮按钮。
 *
 * 注意：调用方必须保证它位于 `couiBackdrop` 采样子树之外（作为兄弟节点），
 * 否则会形成自采样并在 HWUI 里栈溢出。
 */
@Composable
fun CouiIconFab(
    icon: Int,
    backdrop: CouiBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 18.dp,
    tint: Color = CouiPageDefaults.themeColors().title,
    shape: Shape = CouiFabDefaults.circleShape,
    material: CouiFloatingMaterial? = null,
) {
    val dark = CouiTheme.isDark
    val colors = CouiPageDefaults.themeColors()

    Fab(
        modifier = modifier.size(size),
        backdrop = backdrop,
        onClick = onClick,
        dark = dark,
        shape = shape,
        material = material ?: CouiFabDefaults.material(
            if (dark) Color(0xFF1E1E1E) else Color.White,
            dark
        ),
        contentColor = tint,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(iconSize),
        )
    }
}

/** 强调色悬浮按钮（用于代理页延迟测试等主操作）。 */
@Composable
fun CouiAccentFab(
    icon: Int,
    backdrop: CouiBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    iconSize: Dp = 22.dp,
    enabled: Boolean = true,
    tint: Color = Color.White,
) {
    val dark = CouiTheme.isDark

    Fab(
        modifier = modifier.size(size),
        backdrop = backdrop,
        onClick = { if (enabled) onClick() },
        dark = dark,
        material = CouiFabDefaults.material(CouiTheme.colorSchemeFor(dark).accent, dark),
        contentColor = tint,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint.copy(alpha = if (enabled) 1f else 0.5f)),
            modifier = Modifier.size(iconSize),
        )
    }
}
