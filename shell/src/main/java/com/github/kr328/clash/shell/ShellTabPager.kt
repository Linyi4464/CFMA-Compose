package com.github.kr328.clash.shell

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.github.kr328.clash.design.ui.CouiTab
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 主界面三个 tab 共享一个 PagerState。
 *
 * 底部栏点击仍写入 ShellDesign 的 tab 状态；外部入口（通知、快捷方式等）
 * 通过 showTab() 切页时也会在这里驱动 pager 过渡。用户横向滑动时则把
 * pager 的目标页回写到 tab，保证顶栏和内容状态一致。
 *
 * 用户拖动时 pager 也会更新 targetPage，用 pagerDrivenTab 标记这种变化，
 * 避免它反过来触发程序化滚动；底部栏或外部入口的变化则始终优先动画到目标页。
 */
@Composable
internal fun rememberShellTabPager(
    state: ShellDesign.UiState,
    onSelectTab: (CouiTab) -> Unit,
): PagerState {
    val pagerState = rememberPagerState(initialPage = state.tab.ordinal) {
        CouiTab.entries.size
    }
    val currentOnSelect by rememberUpdatedState(onSelectTab)
    val currentTab by rememberUpdatedState(state.tab)
    var pagerDrivenTab by remember { mutableStateOf<CouiTab?>(null) }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.targetPage }
            .distinctUntilChanged()
            .collect { page ->
                val tab = CouiTab.entries.getOrNull(page) ?: return@collect
                if (currentTab != tab) {
                    pagerDrivenTab = tab
                    currentOnSelect(tab)
                }
            }
    }

    LaunchedEffect(state.tab) {
        if (pagerDrivenTab == state.tab) {
            pagerDrivenTab = null
            return@LaunchedEffect
        }
        val target = state.tab.ordinal
        if (pagerState.targetPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    return pagerState
}
