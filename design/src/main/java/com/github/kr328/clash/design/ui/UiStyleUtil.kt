package com.github.kr328.clash.design.ui

import android.content.Context
import com.github.kr328.clash.design.model.UiStyle

/** 读取 miuix 底栏是否使用悬浮样式。 */
fun miuixFloatingNavBar(context: Context): Boolean = context
    .getSharedPreferences("ui", Context.MODE_PRIVATE)
    .getBoolean("miuix_floating_nav", true)

/** 读取当前界面风格（不依赖 UiStore 实例，供各页面分支使用）。 */
fun currentUiStyle(context: Context): UiStyle {
    val raw = context
        .getSharedPreferences("ui", Context.MODE_PRIVATE)
        .getString("ui_style", null)
    return runCatching { UiStyle.valueOf(raw ?: "Coui") }.getOrDefault(UiStyle.Coui)
}

/** 读取 miuix 底栏样式（floating / standard / liquid）。 */
fun miuixNavBarStyle(context: Context): com.github.kr328.clash.design.model.MiuixNavBarStyle {
    val raw = context
        .getSharedPreferences("ui", Context.MODE_PRIVATE)
        .getString("miuix_nav_bar_style", null)
    return runCatching {
        com.github.kr328.clash.design.model.MiuixNavBarStyle.valueOf(raw ?: "Floating")
    }.getOrDefault(com.github.kr328.clash.design.model.MiuixNavBarStyle.Floating)
}

/** 是否启用 miuix 的 Monet 动态取色。 */
fun miuixMonetEnabled(context: Context): Boolean = context
    .getSharedPreferences("ui", Context.MODE_PRIVATE)
    .getBoolean("miuix_monet", false)
/** 是否使用 miuix 系界面（Miuix 或尚未单独实现的 Material 页面统一回落 miuix）。 */
fun currentIsMiuix(context: Context): Boolean =
    currentUiStyle(context) != com.github.kr328.clash.design.model.UiStyle.Coui