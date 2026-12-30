package com.github.kr328.clash.design

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.model.Behavior
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.service.store.ServiceStore
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.topappbar.TopAppBarSurface
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

class AppSettingsDesign(
    context: Context,
    private val uiStore: UiStore,
    private val srvStore: ServiceStore,
    private val behavior: Behavior,
    private val running: Boolean,
    private val onHideIconChange: (hide: Boolean) -> Unit,
) : Design<AppSettingsDesign.Request>(context) {
    enum class Request {
        ReCreateAllActivities,
        OpenMiuixSettings,
    }

    data class State(
        val autoRestart: Boolean,
        val darkMode: DarkMode,
        val hideAppIcon: Boolean,
        val hideFromRecents: Boolean,
        val dynamicNotification: Boolean,
        val uiStyle: com.github.kr328.clash.design.model.UiStyle,
        val diagnosticLogs: Boolean,
        val darkModeMenu: Boolean = false,
    )

    private val state: MutableState<State> = mutableStateOf(
        State(
            autoRestart = behavior.autoRestart,
            darkMode = uiStore.darkMode,
            hideAppIcon = uiStore.hideAppIcon,
            hideFromRecents = uiStore.hideFromRecents,
            dynamicNotification = srvStore.dynamicNotification,
            uiStyle = uiStore.uiStyle,
            diagnosticLogs = uiStore.diagnosticLogs,
        )
    )

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            if (com.github.kr328.clash.design.ui.currentUiStyle(context) ==
                com.github.kr328.clash.design.model.UiStyle.Material
            ) {
                MaterialAppSettingsScreen(
                    autoRestart = state.value.autoRestart,
                    darkMode = state.value.darkMode,
                    hideAppIcon = state.value.hideAppIcon,
                    hideFromRecents = state.value.hideFromRecents,
                    dynamicNotification = state.value.dynamicNotification,
                    uiStyle = state.value.uiStyle,
                    diagnosticLogs = state.value.diagnosticLogs,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onAutoRestart = { value ->
                        behavior.autoRestart = value
                        state.value = state.value.copy(autoRestart = value)
                    },
                    onUiStyle = { value ->
                        uiStore.uiStyle = value
                        state.value = state.value.copy(uiStyle = value)
                        requests.trySend(Request.ReCreateAllActivities)
                    },
                    onDarkMode = { value ->
                        uiStore.darkMode = value
                        state.value = state.value.copy(darkMode = value)
                        requests.trySend(Request.ReCreateAllActivities)
                    },
                    onHideAppIcon = { value ->
                        onHideIconChange(value)
                        uiStore.hideAppIcon = value
                        state.value = state.value.copy(hideAppIcon = value)
                    },
                    onHideFromRecents = { value ->
                        uiStore.hideFromRecents = value
                        state.value = state.value.copy(hideFromRecents = value)
                    },
                    onDynamicNotification = { value ->
                        srvStore.dynamicNotification = value
                        state.value = state.value.copy(dynamicNotification = value)
                    },
                    onDiagnosticLogs = { value ->
                        uiStore.diagnosticLogs = value
                        state.value = state.value.copy(diagnosticLogs = value)
                    },
                    onOpenMiuixSettings = { requests.trySend(Request.OpenMiuixSettings) },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)) {
                MiuixAppSettingsScreen(
                    state = state.value,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onAutoRestart = { value ->
                        behavior.autoRestart = value
                        state.value = state.value.copy(autoRestart = value)
                    },
                    onDarkMode = { value ->
                        uiStore.darkMode = value
                        state.value = state.value.copy(darkMode = value, darkModeMenu = false)
                        requests.trySend(Request.ReCreateAllActivities)
                    },
                    onUiStyle = { value ->
                        uiStore.uiStyle = value
                        state.value = state.value.copy(uiStyle = value)
                        requests.trySend(Request.ReCreateAllActivities)
                    },
                    onHideAppIcon = { value ->
                        onHideIconChange(value)
                        uiStore.hideAppIcon = value
                        state.value = state.value.copy(hideAppIcon = value)
                    },
                    onHideFromRecents = { value ->
                        uiStore.hideFromRecents = value
                        state.value = state.value.copy(hideFromRecents = value)
                    },
                    onDynamicNotification = { value ->
                        srvStore.dynamicNotification = value
                        state.value = state.value.copy(dynamicNotification = value)
                    },
                    onDiagnosticLogs = { value ->
                        uiStore.diagnosticLogs = value
                        state.value = state.value.copy(diagnosticLogs = value)
                    },
                    onOpenMiuixSettings = { requests.trySend(Request.OpenMiuixSettings) },
                )
                return@setContent
            }
            AppSettingsScreen(
                state = state.value,
                running = running,
                onBack = { (context as? Activity)?.onBackPressed() },
                onAutoRestart = { value ->
                    behavior.autoRestart = value
                    state.value = state.value.copy(autoRestart = value)
                },
                onDarkModeMenu = { state.value = state.value.copy(darkModeMenu = true) },
                onDarkModeDismiss = { state.value = state.value.copy(darkModeMenu = false) },
                onDiagnosticLogs = { value ->
                    uiStore.diagnosticLogs = value
                    state.value = state.value.copy(diagnosticLogs = value)
                },
                onOpenMiuixSettings = { requests.trySend(Request.OpenMiuixSettings) },
                onUiStyle = { value ->
                    uiStore.uiStyle = value
                    state.value = state.value.copy(uiStyle = value)
                        requests.trySend(Request.ReCreateAllActivities)
                },
                onDarkMode = { value ->
                    uiStore.darkMode = value
                    state.value = state.value.copy(darkMode = value, darkModeMenu = false)
                    requests.trySend(Request.ReCreateAllActivities)
                },
                onHideAppIcon = { value ->
                    onHideIconChange(value)
                    uiStore.hideAppIcon = value
                    state.value = state.value.copy(hideAppIcon = value)
                },
                onHideFromRecents = { value ->
                    uiStore.hideFromRecents = value
                    state.value = state.value.copy(hideFromRecents = value)
                },
                onDynamicNotification = { value ->
                    srvStore.dynamicNotification = value
                    state.value = state.value.copy(dynamicNotification = value)
                },
            )
        }
    }

    override val root: View
        get() = content
}

@Composable
private fun AppSettingsScreen(
    state: AppSettingsDesign.State,
    running: Boolean,
    onBack: () -> Unit,
    onAutoRestart: (Boolean) -> Unit,
    onOpenMiuixSettings: () -> Unit,
    onDiagnosticLogs: (Boolean) -> Unit,
    onUiStyle: (com.github.kr328.clash.design.model.UiStyle) -> Unit,
    onDarkModeMenu: () -> Unit,
    onDarkModeDismiss: () -> Unit,
    onDarkMode: (DarkMode) -> Unit,
    onHideAppIcon: (Boolean) -> Unit,
    onHideFromRecents: (Boolean) -> Unit,
    onDynamicNotification: (Boolean) -> Unit,
) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()

        val backdrop = rememberCouiBackdrop()

        ProvideCouiBackdrop(backdrop) {
        Box(Modifier.fillMaxSize().background(colors.background)) {
            Box(Modifier.fillMaxSize().couiBackdrop(backdrop).background(colors.background)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp)
            ) {
                Spacer(Modifier.height(64.dp + com.github.kr328.clash.design.ui.couiStatusBarTop()))

                Group(title = context.getString(R.string.behavior)) {
                    SwitchRow(
                        title = context.getString(R.string.auto_restart),
                        summary = context.getString(R.string.allow_clash_auto_restart),
                        icon = R.drawable.ic_baseline_restore,
                        checked = state.autoRestart,
                        enabled = true,
                        onCheckedChange = onAutoRestart,
                    )
                }

                Group(title = context.getString(R.string.interface_)) {
                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.ui_style),
                        icon = R.drawable.ic_baseline_palette,
                        summary = when (state.uiStyle) {
                            com.github.kr328.clash.design.model.UiStyle.Miuix -> "Miuix"
                            com.github.kr328.clash.design.model.UiStyle.Material -> "Material You"
                            else -> "COUI (ColorOS)"
                        },
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem(
                                com.github.kr328.clash.design.model.UiStyle.Coui,
                                "COUI (ColorOS)",
                                selected = state.uiStyle == com.github.kr328.clash.design.model.UiStyle.Coui,
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                com.github.kr328.clash.design.model.UiStyle.Miuix,
                                "Miuix",
                                selected = state.uiStyle == com.github.kr328.clash.design.model.UiStyle.Miuix,
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                com.github.kr328.clash.design.model.UiStyle.Material,
                                "Material You",
                                selected = state.uiStyle == com.github.kr328.clash.design.model.UiStyle.Material,
                            ),
                        ),
                        onSelect = onUiStyle,
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.uiStyle == com.github.kr328.clash.design.model.UiStyle.Miuix,
                        enter = androidx.compose.animation.fadeIn(
                            androidx.compose.animation.core.tween(220)
                        ) + androidx.compose.animation.expandVertically(
                            animationSpec = androidx.compose.animation.core.tween(280)
                        ),
                        exit = androidx.compose.animation.fadeOut(
                            androidx.compose.animation.core.tween(160)
                        ) + androidx.compose.animation.shrinkVertically(
                            animationSpec = androidx.compose.animation.core.tween(240)
                        ),
                    ) {
                        Column {
                        Divider()

                        Item(
                            icon = {
                                Image(
                                    painter = painterResource(R.drawable.ic_baseline_settings),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.accent),
                                    modifier = Modifier.size(CouiPageDefaults.iconSize),
                                )
                            },
                            trailing = {
                                Image(
                                    painter = painterResource(R.drawable.ic_coui_chevron),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            onClick = onOpenMiuixSettings,
                        ) {
                            Text(
                                text = "Miuix 设置",
                                kind = CouiTextKind.ItemTitle,
                                color = colors.title,
                            )
                        }
                        }
                    }

                    Divider()

                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.dark_mode),
                        icon = R.drawable.ic_baseline_brightness_4,
                        summary = context.getString(
                            when (state.darkMode) {
                                DarkMode.Auto -> R.string.follow_system_android_10
                                DarkMode.ForceLight -> R.string.always_light
                                DarkMode.ForceDark -> R.string.always_dark
                            }
                        ),
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem(
                                DarkMode.Auto,
                                context.getString(R.string.follow_system_android_10),
                                selected = state.darkMode == DarkMode.Auto,
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                DarkMode.ForceLight,
                                context.getString(R.string.always_light),
                                selected = state.darkMode == DarkMode.ForceLight,
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                DarkMode.ForceDark,
                                context.getString(R.string.always_dark),
                                selected = state.darkMode == DarkMode.ForceDark,
                            ),
                        ),
                        onSelect = onDarkMode,
                    )

                    Divider()

                    SwitchRow(
                        title = context.getString(R.string.diagnostic_logs),
                        summary = context.getString(R.string.diagnostic_logs_summary),
                        icon = R.drawable.ic_baseline_assignment,
                        checked = state.diagnosticLogs,
                        enabled = true,
                        onCheckedChange = onDiagnosticLogs,
                    )

                    Divider()

                    SwitchRow(
                        title = context.getString(R.string.hide_app_icon_title),
                        summary = context.getString(R.string.hide_app_icon_desc),
                        icon = R.drawable.ic_baseline_hide,
                        checked = state.hideAppIcon,
                        enabled = true,
                        onCheckedChange = onHideAppIcon,
                    )

                    Divider()

                    SwitchRow(
                        title = context.getString(R.string.hide_from_recents_title),
                        summary = context.getString(R.string.hide_from_recents_desc),
                        icon = R.drawable.ic_baseline_stack,
                        checked = state.hideFromRecents,
                        enabled = true,
                        onCheckedChange = onHideFromRecents,
                    )
                }

                Group(title = context.getString(R.string.service)) {
                    SwitchRow(
                        title = context.getString(R.string.show_traffic),
                        summary = context.getString(R.string.show_traffic_summary),
                        icon = R.drawable.ic_baseline_domain,
                        checked = state.dynamicNotification,
                        enabled = !running,
                        onCheckedChange = onDynamicNotification,
                    )
                }
            }
            }

            val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()

    TopAppBarSurface(
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                topExtension = { statusTop },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CouiTopBarButton(
                        icon = R.drawable.ic_baseline_arrow_back,
                        iconSize = 22.dp,
                        onClick = onBack,
                    )

                    BasicText(
                        text = context.getString(R.string.app),
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.title,
                        ),
                        modifier = Modifier.weight(1f).padding(start = 6.dp),
                    )
                }
            }
            }
        }
        val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

        if (state.darkModeMenu) {
            CouiDialog(
                onDismissRequest = onDarkModeDismiss,
                confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.cancel), onDarkModeDismiss),
                title = context.getString(R.string.dark_mode),
                material = dialogWindow.material,
                backdrop = dialogWindow.backdrop,
            ) {
                Column {
                    DarkModeOption(R.string.follow_system_android_10, state.darkMode == DarkMode.Auto) {
                        onDarkMode(DarkMode.Auto)
                    }
                    Divider()
                    DarkModeOption(R.string.always_light, state.darkMode == DarkMode.ForceLight) {
                        onDarkMode(DarkMode.ForceLight)
                    }
                    Divider()
                    DarkModeOption(R.string.always_dark, state.darkMode == DarkMode.ForceDark) {
                        onDarkMode(DarkMode.ForceDark)
                    }
                }


            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    summary: String?,
    icon: Int,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        icon = {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.accent),
                modifier = Modifier.size(CouiPageDefaults.iconSize),
            )
        },
        summary = summary?.let { { Text(text = it, kind = CouiTextKind.ItemSummary, color = colors.summary) } },
        trailing = {
            Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
        },
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }
}

@Composable
private fun SelectRow(title: String, summary: String, icon: Int, onClick: () -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        icon = {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.accent),
                modifier = Modifier.size(CouiPageDefaults.iconSize),
            )
        },
        summary = { Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.summary) },
        trailing = {
            Image(
                painter = painterResource(R.drawable.ic_coui_chevron),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                modifier = Modifier.size(18.dp),
            )
        },
        onClick = onClick,
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }
}

@Composable
private fun DarkModeOption(textRes: Int, selected: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()

    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = context.getString(textRes),
            kind = CouiTextKind.ItemTitle,
            color = if (selected) colors.accent else colors.title,
        )

        if (selected) {
            Image(
                painter = painterResource(R.drawable.ic_outline_check_circle),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.accent),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun MiuixAppSettingsScreen(
    state: AppSettingsDesign.State,
    onBack: () -> Unit,
    onAutoRestart: (Boolean) -> Unit,
    onDarkMode: (com.github.kr328.clash.design.model.DarkMode) -> Unit,
    onUiStyle: (com.github.kr328.clash.design.model.UiStyle) -> Unit,
    onHideAppIcon: (Boolean) -> Unit,
    onHideFromRecents: (Boolean) -> Unit,
    onDynamicNotification: (Boolean) -> Unit,
    onDiagnosticLogs: (Boolean) -> Unit,
    onOpenMiuixSettings: () -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = androidx.compose.foundation.rememberScrollState()
    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.app),
            onBack = onBack,
        ) { backdrop, padding ->
            androidx.compose.foundation.layout.Column(
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 24.dp)
            ) {
                top.yukonga.miuix.kmp.basic.SmallTitle(text = "通用")

                top.yukonga.miuix.kmp.basic.Card(
                    androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.auto_restart),
                        checked = state.autoRestart,
                        onCheckedChange = onAutoRestart,
                    )
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.show_traffic_summary),
                        checked = state.dynamicNotification,
                        onCheckedChange = onDynamicNotification,
                    )
                }

                top.yukonga.miuix.kmp.basic.SmallTitle(text = "界面")

                top.yukonga.miuix.kmp.basic.Card(
                    androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixEnumRow(
                        title = context.getString(R.string.ui_style),
                        items = listOf("COUI (ColorOS)", "Miuix", "Material You"),
                        selectedIndex = when (state.uiStyle) {
                            com.github.kr328.clash.design.model.UiStyle.Coui -> 0
                            com.github.kr328.clash.design.model.UiStyle.Miuix -> 1
                            com.github.kr328.clash.design.model.UiStyle.Material -> 2
                        },
                        backdrop = backdrop,
                    ) { index ->
                        onUiStyle(
                            when (index) {
                                1 -> com.github.kr328.clash.design.model.UiStyle.Miuix
                                2 -> com.github.kr328.clash.design.model.UiStyle.Material
                                else -> com.github.kr328.clash.design.model.UiStyle.Coui
                            }
                        )
                    }
                    MiuixEnumRow(
                        title = context.getString(R.string.dark_mode),
                        items = listOf(
                            context.getString(R.string.follow_system_android_10),
                            context.getString(R.string.always_light),
                            context.getString(R.string.always_dark),
                        ),
                        selectedIndex = when (state.darkMode) {
                            com.github.kr328.clash.design.model.DarkMode.Auto -> 0
                            com.github.kr328.clash.design.model.DarkMode.ForceLight -> 1
                            com.github.kr328.clash.design.model.DarkMode.ForceDark -> 2
                            else -> 0
                        },
                        backdrop = backdrop,
                    ) { index ->
                        onDarkMode(
                            when (index) {
                                1 -> com.github.kr328.clash.design.model.DarkMode.ForceLight
                                2 -> com.github.kr328.clash.design.model.DarkMode.ForceDark
                                else -> com.github.kr328.clash.design.model.DarkMode.Auto
                            }
                        )
                    }
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.hide_app_icon_title),
                        summary = context.getString(R.string.hide_app_icon_desc),
                        checked = state.hideAppIcon,
                        onCheckedChange = onHideAppIcon,
                    )
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.hide_from_recents_title),
                        checked = state.hideFromRecents,
                        onCheckedChange = onHideFromRecents,
                    )
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.diagnostic_logs),
                        summary = context.getString(R.string.diagnostic_logs_summary),
                        checked = state.diagnosticLogs,
                        onCheckedChange = onDiagnosticLogs,
                    )
                    MiuixClickRow(
                        title = "Miuix 设置",
                        summary = "底栏样式与界面细节",
                        onClick = onOpenMiuixSettings,
                    )
                }
            }
        }
    }
}
