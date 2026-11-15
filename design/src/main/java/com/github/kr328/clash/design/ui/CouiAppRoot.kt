package com.github.kr328.clash.design.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.itos.coui.menu.ProvideCouiMenuBackdrop
import com.itos.coui.theme.CouiTheme

/**
 * 页面根：COUI 主题 + 窗口级菜单采样源。
 * 菜单/材质弹窗可采样整窗内容，获得与 demo 一致的模糊与轮廓光。
 */
@Composable
fun CouiAppRoot(
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    CouiTheme(darkTheme = dark) {
        ProvideCouiMenuBackdrop(isolateContent = false) { windowSource ->
            Box(Modifier.fillMaxSize().then(windowSource)) {
                content()
            }
        }
    }
}
