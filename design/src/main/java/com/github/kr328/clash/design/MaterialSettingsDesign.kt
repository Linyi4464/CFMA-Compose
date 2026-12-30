package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.design.model.UiStyle
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialMenuRow
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.MaterialSwitchRow
import com.github.kr328.clash.design.ui.MaterialValueRow
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.service.model.AccessControlMode

/** Material You 版本的「应用设置」。 */
@Composable
internal fun MaterialAppSettingsScreen(
    autoRestart: Boolean,
    darkMode: DarkMode,
    hideAppIcon: Boolean,
    hideFromRecents: Boolean,
    dynamicNotification: Boolean,
    uiStyle: UiStyle,
    diagnosticLogs: Boolean,
    onBack: () -> Unit,
    onAutoRestart: (Boolean) -> Unit,
    onUiStyle: (UiStyle) -> Unit,
    onDarkMode: (DarkMode) -> Unit,
    onHideAppIcon: (Boolean) -> Unit,
    onHideFromRecents: (Boolean) -> Unit,
    onDynamicNotification: (Boolean) -> Unit,
    onDiagnosticLogs: (Boolean) -> Unit,
    onOpenMiuixSettings: () -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = rememberScrollState()

    MaterialPageScaffold(
        title = context.getString(R.string.app),
        dark = dark,
        onBack = onBack,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scroll)
        ) {
            MaterialSection(context.getString(R.string.general))

            MaterialGroup {
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.auto_restart),
                        summary = context.getString(R.string.allow_clash_auto_restart),
                        checked = autoRestart,
                        onCheckedChange = onAutoRestart,
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.show_traffic_summary),
                        checked = dynamicNotification,
                        onCheckedChange = onDynamicNotification,
                    )
                }
            }

            MaterialSection(context.getString(R.string.interface_))

            MaterialGroup {
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.ui_style),
                        options = listOf("COUI (ColorOS)", "Miuix", "Material You"),
                        selectedIndex = when (uiStyle) {
                            UiStyle.Coui -> 0
                            UiStyle.Miuix -> 1
                            UiStyle.Material -> 2
                        },
                        value = when (uiStyle) {
                            UiStyle.Coui -> "COUI"
                            UiStyle.Miuix -> "Miuix"
                            UiStyle.Material -> "Material You"
                        },
                        onSelect = { index ->
                            onUiStyle(
                                when (index) {
                                    1 -> UiStyle.Miuix
                                    2 -> UiStyle.Material
                                    else -> UiStyle.Coui
                                }
                            )
                        },
                    )
                }
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.dark_mode),
                        options = listOf(
                            context.getString(R.string.follow_system_android_10),
                            context.getString(R.string.always_light),
                            context.getString(R.string.always_dark),
                        ),
                        selectedIndex = when (darkMode) {
                            DarkMode.Auto -> 0
                            DarkMode.ForceLight -> 1
                            DarkMode.ForceDark -> 2
                        },
                        value = when (darkMode) {
                            DarkMode.Auto -> context.getString(R.string.follow_system_android_10)
                            DarkMode.ForceLight -> context.getString(R.string.always_light)
                            DarkMode.ForceDark -> context.getString(R.string.always_dark)
                        },
                        onSelect = { index ->
                            onDarkMode(
                                when (index) {
                                    1 -> DarkMode.ForceLight
                                    2 -> DarkMode.ForceDark
                                    else -> DarkMode.Auto
                                }
                            )
                        },
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.hide_app_icon_title),
                        summary = context.getString(R.string.hide_app_icon_desc),
                        checked = hideAppIcon,
                        onCheckedChange = onHideAppIcon,
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.hide_from_recents_title),
                        checked = hideFromRecents,
                        onCheckedChange = onHideFromRecents,
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.diagnostic_logs),
                        summary = context.getString(R.string.diagnostic_logs_summary),
                        checked = diagnosticLogs,
                        onCheckedChange = onDiagnosticLogs,
                    )
                }
            }

            if (uiStyle == UiStyle.Miuix) {
                MaterialSection("Miuix")

                MaterialGroup {
                    row {
                        MaterialValueRow(
                            title = "Miuix 设置",
                            summary = "底栏样式与动态取色",
                            onClick = onOpenMiuixSettings,
                        )
                    }
                }
            }

            MaterialBottomSpacer()
        }
    }
}

/** Material You 版本的「网络设置」。 */
@Composable
internal fun MaterialNetworkSettingsScreen(
    enableVpn: Boolean,
    bypassPrivateNetwork: Boolean,
    dnsHijacking: Boolean,
    allowBypass: Boolean,
    allowIpv6: Boolean,
    systemProxy: Boolean,
    tunStack: String,
    accessControlMode: AccessControlMode,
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
    val scroll = rememberScrollState()
    val dependenciesEnabled = !running && enableVpn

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

    MaterialPageScaffold(
        title = context.getString(R.string.network),
        dark = dark,
        onBack = onBack,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scroll)
        ) {
            MaterialSection(context.getString(R.string.vpn_service_options))

            MaterialGroup {
                row {
                    MaterialSwitchRow(
                        title = "Enable VPN",
                        checked = enableVpn,
                        onCheckedChange = onEnableVpn,
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.bypass_private_network),
                        summary = context.getString(R.string.bypass_private_network_summary),
                        checked = bypassPrivateNetwork,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onBypass,
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.dns_hijacking),
                        summary = context.getString(R.string.dns_hijacking_summary),
                        checked = dnsHijacking,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onDnsHijacking,
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.allow_bypass),
                        summary = context.getString(R.string.allow_bypass_summary),
                        checked = allowBypass,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onAllowBypass,
                    )
                }
                row {
                    MaterialSwitchRow(
                        title = context.getString(R.string.allow_ipv6),
                        summary = context.getString(R.string.allow_ipv6_summary),
                        checked = allowIpv6,
                        enabled = dependenciesEnabled,
                        onCheckedChange = onAllowIpv6,
                    )
                }
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    row {
                        MaterialSwitchRow(
                            title = context.getString(R.string.system_proxy),
                            summary = context.getString(R.string.system_proxy_summary),
                            checked = systemProxy,
                            enabled = dependenciesEnabled,
                            onCheckedChange = onSystemProxy,
                        )
                    }
                }
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.tun_stack_mode),
                        options = stackItems.map { it.second },
                        selectedIndex = stackItems.indexOfFirst { it.first == tunStack }.coerceAtLeast(0),
                        value = stackItems.firstOrNull { it.first == tunStack }?.second ?: tunStack,
                        enabled = dependenciesEnabled,
                        onSelect = { index -> onTunStack(stackItems[index].first) },
                    )
                }
            }

            MaterialSection(context.getString(R.string.access_control))

            MaterialGroup {
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.access_control_mode),
                        options = accessItems.map { it.second },
                        selectedIndex = accessItems.indexOfFirst { it.first == accessControlMode }
                            .coerceAtLeast(0),
                        value = accessItems.firstOrNull { it.first == accessControlMode }?.second
                            ?: accessControlMode.name,
                        enabled = dependenciesEnabled,
                        onSelect = { index -> onAccessControl(accessItems[index].first) },
                    )
                }
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.access_control_packages),
                        summary = context.getString(R.string.access_control_packages_summary),
                        onClick = onAccessControlList,
                    )
                }
            }

            MaterialBottomSpacer()
        }
    }
}
