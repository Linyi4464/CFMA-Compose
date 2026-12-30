package com.github.kr328.clash.design

import android.app.Activity
import android.content.Context
import android.os.Build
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
import com.github.kr328.clash.design.store.UiStore
import com.github.kr328.clash.design.ui.ToastDuration
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.service.model.AccessControlMode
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
import androidx.compose.foundation.layout.height
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.launch

class NetworkSettingsDesign(
    context: Context,
    private val uiStore: UiStore,
    private val srvStore: ServiceStore,
    private val running: Boolean,
) : Design<NetworkSettingsDesign.Request>(context) {
    enum class Request {
        StartAccessControlList
    }

    enum class MenuKind { TunStack, AccessControl }

    data class State(
        val enableVpn: Boolean,
        val bypassPrivateNetwork: Boolean,
        val dnsHijacking: Boolean,
        val allowBypass: Boolean,
        val allowIpv6: Boolean,
        val systemProxy: Boolean,
        val tunStack: String,
        val accessControlMode: AccessControlMode,
        val menu: MenuKind? = null,
    )

    private val state: MutableState<State> = mutableStateOf(
        State(
            enableVpn = uiStore.enableVpn,
            bypassPrivateNetwork = srvStore.bypassPrivateNetwork,
            dnsHijacking = srvStore.dnsHijacking,
            allowBypass = srvStore.allowBypass,
            allowIpv6 = srvStore.allowIpv6,
            systemProxy = if (Build.VERSION.SDK_INT >= 29) srvStore.systemProxy else false,
            tunStack = srvStore.tunStackMode,
            accessControlMode = srvStore.accessControlMode,
        )
    )

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            if (com.github.kr328.clash.design.ui.currentUiStyle(context) == com.github.kr328.clash.design.model.UiStyle.Material) {
                MaterialNetworkSettingsScreen(
                    enableVpn = state.value.enableVpn,
                    bypassPrivateNetwork = state.value.bypassPrivateNetwork,
                    dnsHijacking = state.value.dnsHijacking,
                    allowBypass = state.value.allowBypass,
                    allowIpv6 = state.value.allowIpv6,
                    systemProxy = state.value.systemProxy,
                    tunStack = state.value.tunStack,
                    accessControlMode = state.value.accessControlMode,
                    running = running,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onEnableVpn = { value ->
                        uiStore.enableVpn = value
                        state.value = state.value.copy(enableVpn = value)
                    },
                    onBypass = { value ->
                        srvStore.bypassPrivateNetwork = value
                        state.value = state.value.copy(bypassPrivateNetwork = value)
                    },
                    onDnsHijacking = { value ->
                        srvStore.dnsHijacking = value
                        state.value = state.value.copy(dnsHijacking = value)
                    },
                    onAllowBypass = { value ->
                        srvStore.allowBypass = value
                        state.value = state.value.copy(allowBypass = value)
                    },
                    onAllowIpv6 = { value ->
                        srvStore.allowIpv6 = value
                        state.value = state.value.copy(allowIpv6 = value)
                    },
                    onSystemProxy = { value ->
                        srvStore.systemProxy = value
                        state.value = state.value.copy(systemProxy = value)
                    },
                    onTunStack = { value ->
                        srvStore.tunStackMode = value
                        state.value = state.value.copy(tunStack = value)
                    },
                    onAccessControl = { value ->
                        srvStore.accessControlMode = value
                        state.value = state.value.copy(accessControlMode = value)
                    },
                    onAccessControlList = { requests.trySend(Request.StartAccessControlList) },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)) {
                MiuixNetworkSettingsScreen(
                    state = state.value,
                    running = running,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onEnableVpn = { value ->
                        uiStore.enableVpn = value
                        state.value = state.value.copy(enableVpn = value)
                    },
                    onBypass = { value ->
                        srvStore.bypassPrivateNetwork = value
                        state.value = state.value.copy(bypassPrivateNetwork = value)
                    },
                    onDnsHijacking = { value ->
                        srvStore.dnsHijacking = value
                        state.value = state.value.copy(dnsHijacking = value)
                    },
                    onAllowBypass = { value ->
                        srvStore.allowBypass = value
                        state.value = state.value.copy(allowBypass = value)
                    },
                    onAllowIpv6 = { value ->
                        srvStore.allowIpv6 = value
                        state.value = state.value.copy(allowIpv6 = value)
                    },
                    onSystemProxy = { value ->
                        srvStore.systemProxy = value
                        state.value = state.value.copy(systemProxy = value)
                    },
                    onTunStack = { value ->
                        srvStore.tunStackMode = value
                        state.value = state.value.copy(tunStack = value)
                    },
                    onAccessControl = { value ->
                        srvStore.accessControlMode = value
                        state.value = state.value.copy(accessControlMode = value)
                    },
                    onAccessControlList = { requests.trySend(Request.StartAccessControlList) },
                )
                return@setContent
            }
            NetworkSettingsScreen(
                state = state.value,
                running = running,
                onBack = { (context as? Activity)?.onBackPressed() },
                onEnableVpn = { value ->
                    uiStore.enableVpn = value
                    state.value = state.value.copy(enableVpn = value)
                },
                onBypass = { value ->
                    srvStore.bypassPrivateNetwork = value
                    state.value = state.value.copy(bypassPrivateNetwork = value)
                },
                onDnsHijacking = { value ->
                    srvStore.dnsHijacking = value
                    state.value = state.value.copy(dnsHijacking = value)
                },
                onAllowBypass = { value ->
                    srvStore.allowBypass = value
                    state.value = state.value.copy(allowBypass = value)
                },
                onAllowIpv6 = { value ->
                    srvStore.allowIpv6 = value
                    state.value = state.value.copy(allowIpv6 = value)
                },
                onSystemProxy = { value ->
                    srvStore.systemProxy = value
                    state.value = state.value.copy(systemProxy = value)
                },
                onMenu = { kind -> state.value = state.value.copy(menu = kind) },
                onMenuDismiss = { state.value = state.value.copy(menu = null) },
                onTunStack = { value ->
                    srvStore.tunStackMode = value
                    state.value = state.value.copy(tunStack = value, menu = null)
                },
                onAccessControl = { value ->
                    srvStore.accessControlMode = value
                    state.value = state.value.copy(accessControlMode = value, menu = null)
                },
                onAccessControlList = { requests.trySend(Request.StartAccessControlList) },
            )
        }
    }

    override val root: View
        get() = content

    // 提示改到 Activity 里、根视图挂载后弹出（Snackbar 需要已附加的 parent）
}

@Composable
private fun NetworkSettingsScreen(
    state: NetworkSettingsDesign.State,
    running: Boolean,
    onBack: () -> Unit,
    onEnableVpn: (Boolean) -> Unit,
    onBypass: (Boolean) -> Unit,
    onDnsHijacking: (Boolean) -> Unit,
    onAllowBypass: (Boolean) -> Unit,
    onAllowIpv6: (Boolean) -> Unit,
    onSystemProxy: (Boolean) -> Unit,
    onMenu: (NetworkSettingsDesign.MenuKind) -> Unit,
    onMenuDismiss: () -> Unit,
    onTunStack: (String) -> Unit,
    onAccessControl: (AccessControlMode) -> Unit,
    onAccessControlList: () -> Unit,
) {
    val context = LocalContext.current
    val dependenciesEnabled = !running && state.enableVpn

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

                Group(title = context.getString(R.string.vpn_service_options)) {
                    SwitchRow(
                        title = context.getString(R.string.bypass_private_network),
                        summary = context.getString(R.string.bypass_private_network_summary),
                        icon = null,
                        checked = state.bypassPrivateNetwork,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onBypass,
                    )
                    Divider()
                    SwitchRow(
                        title = context.getString(R.string.dns_hijacking),
                        summary = context.getString(R.string.dns_hijacking_summary),
                        icon = null,
                        checked = state.dnsHijacking,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onDnsHijacking,
                    )
                    Divider()
                    SwitchRow(
                        title = context.getString(R.string.allow_bypass),
                        summary = context.getString(R.string.allow_bypass_summary),
                        icon = null,
                        checked = state.allowBypass,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onAllowBypass,
                    )
                    Divider()
                    SwitchRow(
                        title = context.getString(R.string.allow_ipv6),
                        summary = context.getString(R.string.allow_ipv6_summary),
                        icon = null,
                        checked = state.allowIpv6,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onAllowIpv6,
                    )
                    if (Build.VERSION.SDK_INT >= 29) {
                        Divider()
                        SwitchRow(
                            title = context.getString(R.string.system_proxy),
                            summary = context.getString(R.string.system_proxy_summary),
                            icon = null,
                            checked = state.systemProxy,
                            enabled = dependenciesEnabled,
                            onCheckedChange = onSystemProxy,
                        )
                    }
                    Divider()
                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.tun_stack_mode),
                        summary = context.getString(tunStackText(state.tunStack)),
                        enabled = dependenciesEnabled,
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem(
                                "system",
                                context.getString(R.string.tun_stack_system),
                                selected = state.tunStack == "system",
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                "gvisor",
                                context.getString(R.string.tun_stack_gvisor),
                                selected = state.tunStack == "gvisor",
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                "mixed",
                                context.getString(R.string.tun_stack_mixed),
                                selected = state.tunStack == "mixed",
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                "mips",
                                context.getString(R.string.tun_stack_mips),
                                selected = state.tunStack == "mips",
                            ),
                        ),
                        onSelect = onTunStack,
                    )
                    Divider()
                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.access_control_mode),
                        summary = context.getString(accessModeText(state.accessControlMode)),
                        enabled = dependenciesEnabled,
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem(
                                AccessControlMode.AcceptAll,
                                context.getString(R.string.allow_all_apps),
                                selected = state.accessControlMode == AccessControlMode.AcceptAll,
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                AccessControlMode.AcceptSelected,
                                context.getString(R.string.allow_selected_apps),
                                selected = state.accessControlMode == AccessControlMode.AcceptSelected,
                            ),
                            com.itos.coui.menu.CouiMenuItem(
                                AccessControlMode.DenySelected,
                                context.getString(R.string.deny_selected_apps),
                                selected = state.accessControlMode == AccessControlMode.DenySelected,
                            ),
                        ),
                        onSelect = onAccessControl,
                    )
                    Divider()
                    SelectRow(
                        title = context.getString(R.string.access_control_packages),
                        summary = context.getString(R.string.access_control_packages_summary),
                        enabled = true,
                        onClick = onAccessControlList,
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
                        text = context.getString(R.string.network),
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

        when (state.menu) {
            NetworkSettingsDesign.MenuKind.TunStack -> CouiDialog(
                onDismissRequest = onMenuDismiss,
                confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.cancel), onMenuDismiss),
                title = context.getString(R.string.tun_stack_mode),
                material = dialogWindow.material,
                backdrop = dialogWindow.backdrop,
            ) {
                Column {
                    OptionRow(R.string.tun_stack_system, state.tunStack == "system") { onTunStack("system") }
                    Divider()
                    OptionRow(R.string.tun_stack_gvisor, state.tunStack == "gvisor") { onTunStack("gvisor") }
                    Divider()
                    OptionRow(R.string.tun_stack_mixed, state.tunStack == "mixed") { onTunStack("mixed") }
                    Divider()
                    OptionRow(R.string.tun_stack_mips, state.tunStack == "mips") { onTunStack("mips") }
                }
            }

            NetworkSettingsDesign.MenuKind.AccessControl -> CouiDialog(
                onDismissRequest = onMenuDismiss,
                confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.cancel), onMenuDismiss),
                title = context.getString(R.string.access_control_mode),
                material = dialogWindow.material,
                backdrop = dialogWindow.backdrop,
            ) {
                Column {
                    OptionRow(R.string.allow_all_apps, state.accessControlMode == AccessControlMode.AcceptAll) {
                        onAccessControl(AccessControlMode.AcceptAll)
                    }
                    Divider()
                    OptionRow(R.string.allow_selected_apps, state.accessControlMode == AccessControlMode.AcceptSelected) {
                        onAccessControl(AccessControlMode.AcceptSelected)
                    }
                    Divider()
                    OptionRow(R.string.deny_selected_apps, state.accessControlMode == AccessControlMode.DenySelected) {
                        onAccessControl(AccessControlMode.DenySelected)
                    }
                }
            }

            null -> Unit
        }
    }
}

private fun tunStackText(value: String): Int = when (value) {
    "gvisor" -> R.string.tun_stack_gvisor
    "mixed" -> R.string.tun_stack_mixed
    "mips" -> R.string.tun_stack_mips
    else -> R.string.tun_stack_system
}

private fun accessModeText(value: AccessControlMode): Int = when (value) {
    AccessControlMode.AcceptAll -> R.string.allow_all_apps
    AccessControlMode.AcceptSelected -> R.string.allow_selected_apps
    AccessControlMode.DenySelected -> R.string.deny_selected_apps
}

@Composable
private fun SwitchRow(
    title: String,
    summary: String?,
    icon: Int?,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        icon = icon?.let {
            {
                Image(
                    painter = painterResource(it),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.accent),
                    modifier = Modifier.size(CouiPageDefaults.iconSize),
                )
            }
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
private fun SelectRow(title: String, summary: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        summary = { Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.summary) },
        trailing = {
            Image(
                painter = painterResource(R.drawable.ic_coui_chevron),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                modifier = Modifier.size(18.dp),
            )
        },
        enabled = enabled,
        onClick = onClick,
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }
}

@Composable
private fun OptionRow(textRes: Int, selected: Boolean, onClick: () -> Unit) {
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
private fun MiuixNetworkSettingsScreen(
    state: NetworkSettingsDesign.State,
    running: Boolean,
    onBack: () -> Unit,
    onEnableVpn: (Boolean) -> Unit,
    onBypass: (Boolean) -> Unit,
    onDnsHijacking: (Boolean) -> Unit,
    onAllowBypass: (Boolean) -> Unit,
    onAllowIpv6: (Boolean) -> Unit,
    onSystemProxy: (Boolean) -> Unit,
    onTunStack: (String) -> Unit,
    onAccessControl: (AccessControlMode) -> Unit,
    onAccessControlList: () -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = androidx.compose.foundation.rememberScrollState()
    val dependenciesEnabled = !running && state.enableVpn
    val stackItems = listOf(
        "system" to context.getString(R.string.tun_stack_system),
        "gvisor" to context.getString(R.string.tun_stack_gvisor),
        "mixed" to context.getString(R.string.tun_stack_mixed),
        "mips" to context.getString(R.string.tun_stack_mips),
    )
    val accessItems = listOf(
        AccessControlMode.AcceptAll to context.getString(R.string.allow_all_apps),
        AccessControlMode.AcceptSelected to context.getString(R.string.allow_selected_apps),
        AccessControlMode.DenySelected to "Deny selected apps",
    )

    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.network),
            onBack = onBack,
        ) { backdrop, padding ->
            androidx.compose.foundation.layout.Column(
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 24.dp)
            ) {
                top.yukonga.miuix.kmp.basic.SmallTitle(
                    text = context.getString(R.string.vpn_service_options)
                )

                top.yukonga.miuix.kmp.basic.Card(
                    androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = "Enable VPN",
                        checked = state.enableVpn,
                        onCheckedChange = onEnableVpn,
                    )
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.bypass_private_network),
                        summary = context.getString(R.string.bypass_private_network_summary),
                        checked = state.bypassPrivateNetwork,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onBypass,
                    )
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.dns_hijacking),
                        summary = context.getString(R.string.dns_hijacking_summary),
                        checked = state.dnsHijacking,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onDnsHijacking,
                    )
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.allow_bypass),
                        summary = context.getString(R.string.allow_bypass_summary),
                        checked = state.allowBypass,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onAllowBypass,
                    )
                    com.github.kr328.clash.design.ui.MiuixSwitchRow(
                        title = context.getString(R.string.allow_ipv6),
                        summary = context.getString(R.string.allow_ipv6_summary),
                        checked = state.allowIpv6,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onAllowIpv6,
                    )
                    if (android.os.Build.VERSION.SDK_INT >= 29) {
                        com.github.kr328.clash.design.ui.MiuixSwitchRow(
                            title = context.getString(R.string.system_proxy),
                            summary = context.getString(R.string.system_proxy_summary),
                            checked = state.systemProxy,
                            enabled = dependenciesEnabled,
                            onCheckedChange = onSystemProxy,
                        )
                    }
                    MiuixEnumRow(
                        title = context.getString(R.string.tun_stack_mode),
                        items = stackItems.map { it.second },
                        selectedIndex = stackItems.indexOfFirst { it.first == state.tunStack }
                            .coerceAtLeast(0),
                        enabled = dependenciesEnabled,
                        backdrop = backdrop,
                    ) { index ->
                        onTunStack(stackItems[index].first)
                    }
                }

                top.yukonga.miuix.kmp.basic.SmallTitle(
                    text = context.getString(R.string.access_control)
                )

                top.yukonga.miuix.kmp.basic.Card(
                    androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixEnumRow(
                        title = context.getString(R.string.access_control_mode),
                        items = accessItems.map { it.second },
                        selectedIndex = accessItems.indexOfFirst { it.first == state.accessControlMode }
                            .coerceAtLeast(0),
                        enabled = dependenciesEnabled,
                        backdrop = backdrop,
                    ) { index ->
                        onAccessControl(accessItems[index].first)
                    }
                    top.yukonga.miuix.kmp.basic.BasicComponent(
                        title = context.getString(R.string.access_control_packages),
                        summary = context.getString(R.string.access_control_packages_summary),
                        onClick = onAccessControlList,
                    )
                }
            }
        }
    }
}
