package com.github.kr328.clash.design.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * miuix 0.9.5 起图标改为可变字形 [VariableSymbol]（[top.yukonga.miuix.kmp.icon.MiuixIcons.Symbol]）。
 * 一些官方组件（导航栏、玻璃弹层等）仍只接受 ImageVector，
 * 这里按默认字重物化并缓存，避免每次重组重新构建路径。
 */
@Composable
fun rememberMiuixIcon(symbol: VariableSymbol): ImageVector =
    remember(symbol) { symbol.toImageVector() }
