package com.github.kr328.clash.design.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.ThemeController

/** 统一的 miuix 主题控制器：按设置决定是否走 Monet 动态取色。 */
@Composable
fun rememberMiuixThemeController(dark: Boolean): ThemeController {
    val monet = miuixMonetEnabled(LocalContext.current)
    return remember(dark, monet) {
        ThemeController(
            colorSchemeMode = if (monet) ColorSchemeMode.MonetSystem else ColorSchemeMode.System,
            isDark = dark,
        )
    }
}