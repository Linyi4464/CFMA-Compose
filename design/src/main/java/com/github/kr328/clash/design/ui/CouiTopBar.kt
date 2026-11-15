package com.github.kr328.clash.design.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.topappbar.CouiTopAppBarButtonDefaults
import com.itos.coui.topappbar.TopAppBarButton
import com.itos.coui.topappbar.TopAppBarSurface

/**
 * COUI 顶栏动作区：使用官方的顶栏材质（与 demo 顶栏搜索按钮一致）。
 *
 * 需放在 `couiBackdrop` 采样子树之外，作为页面覆盖层。
 */
@Composable
fun CouiTopBarActions(
    backdrop: CouiBackdrop,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    title: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit,
) {
    val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()

    TopAppBarSurface(
        backdrop = backdrop,
        modifier = modifier.fillMaxWidth(),
        topExtension = { statusTop },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    CouiTopBarButton(
                        icon = com.github.kr328.clash.design.R.drawable.ic_baseline_arrow_back,
                        onClick = onBack,
                        iconSize = 22.dp,
                    )
                }

                Spacer(Modifier.width(4.dp))

                title()
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

/** 顶栏圆形按钮，材质来自 COUI 顶栏样式。 */
@Composable
fun CouiTopBarButton(
    icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
    tint: Color = CouiTopAppBarButtonDefaults.style().contentColor,
) {
    TopAppBarButton(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(iconSize),
        )
    }
}
