package com.github.kr328.clash.shell

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.github.kr328.clash.design.ui.CouiTab
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

/**
 * 主界面三个 tab 共享一个 PagerState。
 *
 * 底部栏点击仍写入 ShellDesign 的 tab 状态；外部入口（通知、快捷方式等）
 * 通过 showTab() 切页时也会在这里驱动 pager 过渡。用户横向滑动的结果
 * 在 pager settle 后回写到 tab，保证顶栏和内容状态一致。
 *
 * 用户拖动/惯性滑动期间不写 tab，等 pager settle 后再回写，避免横向手势
 * 与程序化的 animateScrollToPage 互相抢动画（快速甩动时会卡在两页之间）。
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

    LaunchedEffect(pagerState) {
        snapshotFlow {
            if (pagerState.isScrollInProgress) null else pagerState.settledPage
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { page ->
                CouiTab.entries.getOrNull(page)?.let(currentOnSelect)
            }
    }

    LaunchedEffect(state.tab) {
        val target = state.tab.ordinal
        if (pagerState.currentPage != target || pagerState.targetPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    return pagerState
}
