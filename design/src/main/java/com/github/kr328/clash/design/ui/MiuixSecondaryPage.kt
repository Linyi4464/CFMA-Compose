package com.github.kr328.clash.design.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * miuix 二级页统一骨架（对齐官方 demo 的 GlassTopAppBar + 搜索模式用法）：
 *
 * - 顶栏由官方 [top.yukonga.miuix.kmp.glass.GlassTopAppBar] 提供
 * - 内容区通过 `Modifier.layerBackdrop` 记录，供顶栏模糊带采样
 * - `searchExpanded` 为 true 时整页淡出（150ms），搜索浮层由 `overlay` 提供并在页面之上渲染
 * - `overlay` 位于 Scaffold 之外，因此不受整页淡出影响，也不会被顶栏盖住
 */
@Composable
fun MiuixSecondaryPageScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: (@Composable () -> Unit)? = null,
    searchExpanded: Boolean = false,
    overlay: @Composable (backdrop: Backdrop) -> Unit = {},
    dialogs: @Composable (backdrop: Backdrop) -> Unit = {},
    content: @Composable (backdrop: Backdrop, padding: PaddingValues) -> Unit,
) {
    val surfaceColor = MiuixTheme.colorScheme.surface
    val backdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)
    val scrollBehavior = MiuixScrollBehavior()
    val pageAlpha by animateFloatAsState(
        targetValue = if (searchExpanded) 0f else 1f,
        animationSpec = tween(durationMillis = if (searchExpanded) 150 else 180),
        label = "miuixPageSearchAlpha",
    )

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = pageAlpha },
            topBar = {
                MiuixSecondaryTopBar(
                    title = title,
                    onBack = onBack,
                    scrollBehavior = scrollBehavior,
                    backdrop = backdrop,
                    actions = actions,
                    bottomContent = bottomContent,
                )
            },
        ) { padding ->
            CompositionLocalProvider(LocalMiuixPageBackdrop provides backdrop) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                ) {
                    content(backdrop, padding)
                }
                // GlassDialog 需要 Scaffold 的 MiuixPopupHost；放在内容层之外，
                // 且不进入 layerBackdrop 采样范围。
                dialogs(backdrop)
            }
        }

        // 弹层与搜索浮层放在 Scaffold 之外：不受整页淡出影响，也不会被顶栏遮挡
        Box(Modifier.fillMaxSize()) {
            overlay(backdrop)
        }
    }
}
