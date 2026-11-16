package com.github.kr328.clash.design.model

/** 界面风格：COUI（ColorOS）或 Miuix。 */
enum class UiStyle {
    Coui,
    Miuix,

    /** Material You（Material 3 + 动态取色）。 */
    Material,
}

/** miuix 底栏样式。 */
enum class MiuixNavBarStyle {
    /** 悬浮玻璃胶囊。 */
    Floating,

    /** 标准通栏底栏。 */
    Standard,

    /** iOS 液态玻璃底栏。 */
    Liquid,
}