package com.github.kr328.clash.design.ui

import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.R
import com.github.kr328.clash.design.util.DiagnosticTrace
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar
import com.itos.coui.theme.CouiTheme
import com.itos.coui.layout.Scaffold

/** 悬浮底栏的三个板块。 */
enum class CouiTab(val titleRes: Int, val iconRes: Int) {
    Home(R.string.home, R.drawable.ic_coui_home),
    Profiles(R.string.profile, R.drawable.ic_baseline_view_list),
    Settings(R.string.settings, R.drawable.ic_baseline_settings),
}

/** 页面骨架：使用 COUI 官方 Scaffold 承载顶栏与底部导航栏。 */
@RequiresApi(34)
@Composable
fun CouiScaffold(
    selected: CouiTab,
    onSelect: (CouiTab) -> Unit,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val context = LocalContext.current
    val renderer = remember { CouiFloatingRenderer() }
    val items = CouiTab.entries.map { tab ->
        val icon: ImageVector = ImageVector.vectorResource(tab.iconRes)
        CouiNavigationItem(
            title = context.getString(tab.titleRes),
            icon = icon,
            selectedIcon = icon,
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = topBar,
        bottomBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Press ||
                                    event.type == PointerEventType.Release
                                ) {
                                    val change = event.changes.firstOrNull() ?: continue
                                    DiagnosticTrace.append(
                                        context,
                                        "coui-nav-touch type=${event.type} " +
                                            "x=${change.position.x.toInt()} " +
                                            "y=${change.position.y.toInt()} pressed=${change.pressed}",
                                    )
                                }
                            }
                        }
                    }
            ) {
                NavigationBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    renderer = renderer,
                    items = items,
                    selectedIndex = selected.ordinal,
                    onSelection = { index ->
                        DiagnosticTrace.append(
                            context,
                            "coui-nav-select index=$index selected=${selected.ordinal}",
                        )
                        onSelect(CouiTab.entries[index])
                    },
                )
            }
        },
        containerColor = CouiTheme.colorScheme.background,
    ) { padding ->
        content(padding)
    }
}

@RequiresApi(34)
@Composable
private fun CouiBlurScaffold(
    selected: CouiTab,
    onSelect: (CouiTab) -> Unit,
    animating: Boolean,
    overlay: @Composable BoxScope.(CouiBackdrop) -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val backdrop = rememberCouiBackdrop()
    val context = LocalContext.current

    val items = CouiTab.entries.map { tab ->
        val icon: ImageVector = ImageVector.vectorResource(tab.iconRes)
        CouiNavigationItem(
            title = context.getString(tab.titleRes),
            icon = icon,
            selectedIcon = icon,
        )
    }

    Box(Modifier.fillMaxSize()) {
        ProvideCouiBackdrop(backdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .couiBackdrop(backdrop)
            ) {
                content()
            }
        }

        overlay(backdrop)

        NavigationBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            backdrop = backdrop,
            items = items,
            selectedIndex = selected.ordinal,
            onSelection = { index -> onSelect(CouiTab.entries[index]) },
        )
    }
}

@Composable
private fun CouiSolidScaffold(
    selected: CouiTab,
    onSelect: (CouiTab) -> Unit,
    overlay: @Composable BoxScope.(CouiBackdrop) -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = CouiTheme.colorScheme
    val backdrop = rememberCouiBackdrop()

    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            content()
        }

        overlay(backdrop)

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 40.dp, vertical = 12.dp)
                .shadow(20.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(
                    if (CouiTheme.isDark) colors.container.copy(alpha = 0.94f)
                    else colors.surface.copy(alpha = 0.97f)
                )
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CouiTab.entries.forEach { tab ->
                BottomBarItem(
                    tab = tab,
                    selected = tab == selected,
                    accent = colors.accent,
                    inactive = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    onClick = { if (tab != selected) onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    tab: CouiTab,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    inactive: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val tint by animateColorAsState(
        targetValue = if (selected) accent else inactive,
        label = "bottom-bar-tint",
    )
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(tab.iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(22.dp),
        )

        Spacer(Modifier.height(3.dp))

        BasicText(
            text = context.getString(tab.titleRes),
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                color = tint,
            ),
        )
    }
}
