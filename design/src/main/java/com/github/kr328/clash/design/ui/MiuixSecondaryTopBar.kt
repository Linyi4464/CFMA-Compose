package com.github.kr328.clash.design.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 列表已上滑（用于需要感知滚动的页面逻辑）。 */
@Composable
fun rememberMiuixCollapsed(scroll: ScrollState): Boolean {
    val collapsed by remember {
        derivedStateOf { scroll.value > 24 }
    }
    return collapsed
}

/**
 * 顶栏圆形按钮。统一使用 miuix 官方 [GlassIconButton]：
 * 材质、边缘高光、阴影、上滑渐显都由 [GlassTopAppBar] 的 context 驱动，不再自己拼一个普通按钮。
 */
@Composable
fun MiuixCircleIconButton(
    onClick: () -> Unit,
    tint: Color = MiuixTheme.colorScheme.onSurface,
    iconRes: Int? = null,
    content: @Composable (() -> Unit)? = null,
) {
    GlassIconButton(onClick = onClick) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(tint),
                modifier = Modifier.size(24.dp),
            )
        } else {
            content?.invoke()
        }
    }
}

/** 二级页顶栏：官方 [GlassTopAppBar]，带渐变模糊带、玻璃按钮与折叠大标题。 */
@Composable
fun MiuixSecondaryTopBar(
    title: String,
    onBack: () -> Unit,
    scrollBehavior: ScrollBehavior,
    backdrop: Backdrop?,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: (@Composable () -> Unit)? = null,
) {
    val surfaceColor = MiuixTheme.colorScheme.surface
    val blurSupported = isRuntimeShaderSupported()

    GlassTopAppBar(
        title = title,
        largeTitle = title,
        scrollBehavior = scrollBehavior,
        backdrop = backdrop,
        progressiveBlur = blurSupported && backdrop != null,
        bandBrush = GlassTopAppBarDefaults.bandBrush(surfaceColor),
        bandOverhang = GlassTopAppBarDefaults.BandOverhang,
        navigationIcon = {
            MiuixCircleIconButton(onBack) {
                Image(
                    imageVector = rememberMiuixIcon(MiuixIcons.Symbol.ChevronBackward),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurface),
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        actions = { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { actions() } },
        bottomContent = {
            if (bottomContent != null) {
                bottomContent()
            }
        },
    )
}
