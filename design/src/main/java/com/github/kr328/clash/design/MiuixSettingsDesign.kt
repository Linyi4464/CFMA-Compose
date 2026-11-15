package com.github.kr328.clash.design

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.model.MiuixNavBarStyle
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold
import com.github.kr328.clash.design.ui.MiuixSwitchRow
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.rememberMiuixThemeController
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Miuix 设置（底栏样式 / 动态取色）。 */
class MiuixSettingsDesign(
    context: Context,
    private val uiStore: UiStore,
) : Design<MiuixSettingsDesign.Request>(context) {
    enum class Request {
        Changed,
    }

    data class State(
        val navBarStyle: MiuixNavBarStyle,
        val monet: Boolean,
    )

    private val state: MutableState<State> = mutableStateOf(
        State(
            navBarStyle = uiStore.miuixNavBarStyle,
            monet = uiStore.miuixMonet,
        )
    )

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            MiuixSettingsScreen(
                state = state.value,
                onBack = { (context as? Activity)?.onBackPressed() },
                onNavBarStyle = { style ->
                    uiStore.miuixNavBarStyle = style
                    state.value = state.value.copy(navBarStyle = style)
                    requests.trySend(Request.Changed)
                },
                onMonet = { value ->
                    uiStore.miuixMonet = value
                    state.value = state.value.copy(monet = value)
                    requests.trySend(Request.Changed)
                },
            )
        }
    }

    override val root: View
        get() = content
}

@Composable
private fun MiuixSettingsScreen(
    state: MiuixSettingsDesign.State,
    onBack: () -> Unit,
    onNavBarStyle: (MiuixNavBarStyle) -> Unit,
    onMonet: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = rememberScrollState()

    MiuixTheme(
        controller = rememberMiuixThemeController(dark)
    ) {
        MiuixSecondaryPageScaffold(
            title = "Miuix 设置",
            onBack = onBack,
        ) { backdrop, padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 32.dp)
            ) {
                SmallTitle(text = "外观")

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixEnumRow(
                        title = "底栏样式",
                        items = listOf("悬浮玻璃", "通栏底栏", "iOS 液态玻璃"),
                        selectedIndex = when (state.navBarStyle) {
                            MiuixNavBarStyle.Floating -> 0
                            MiuixNavBarStyle.Standard -> 1
                            MiuixNavBarStyle.Liquid -> 2
                        },
                        backdrop = backdrop,
                    ) { index ->
                        onNavBarStyle(
                            when (index) {
                                1 -> MiuixNavBarStyle.Standard
                                2 -> MiuixNavBarStyle.Liquid
                                else -> MiuixNavBarStyle.Floating
                            }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                SmallTitle(text = "颜色")

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixSwitchRow(
                        title = "动态取色（Monet）",
                        summary = "跟随系统壁纸取色，仅作用于 miuix 界面",
                        checked = state.monet,
                        onCheckedChange = onMonet,
                    )
                }
            }
        }
    }
}
