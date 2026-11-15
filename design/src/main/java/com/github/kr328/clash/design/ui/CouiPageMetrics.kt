package com.github.kr328.clash.design.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 顶栏内容高度（不含状态栏）。 */
val CouiTopBarHeight: Dp = 56.dp

/** 状态栏高度（含挖孔），用于顶栏背景向上延伸与内容起始留白。 */
@Composable
fun couiStatusBarTop(): Dp {
    val density = LocalDensity.current
    val top = WindowInsets.statusBars.getTop(density)
    return with(density) { top.toDp() }
}
