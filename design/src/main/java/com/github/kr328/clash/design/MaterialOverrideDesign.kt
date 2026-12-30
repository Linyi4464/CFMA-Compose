package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialConfirmDialog
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialInputDialog
import com.github.kr328.clash.design.ui.MaterialMenuRow
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.MaterialTopBarIconButton
import com.github.kr328.clash.design.ui.MaterialValueRow
import com.github.kr328.clash.design.ui.isCouiDarkTheme

private const val M_MODE_DIRECT = "Direct"
private const val M_MODE_GLOBAL = "Global"
private const val M_MODE_SCRIPT = "Script"

/** Material You 版本的「覆写」。 */
@Composable
internal fun MaterialOverrideScreen(
    version: Int,
    configuration: ConfigurationOverride,
    resetPrompt: Boolean,
    onReset: () -> Unit,
    onResetAnswer: (Boolean) -> Unit,
    onBack: () -> Unit,
    invalidate: () -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    @Suppress("UNUSED_EXPRESSION")
    version

    val dnsEnabled = configuration.dns.enable != false
    val tri = listOf(
        context.getString(R.string.dont_modify),
        context.getString(R.string.enabled),
        context.getString(R.string.disabled),
    )

    MaterialPageScaffold(
        title = context.getString(R.string.override),
        dark = dark,
        onBack = onBack,
        actions = {
            MaterialTopBarIconButton(
                icon = R.drawable.ic_baseline_restore,
                contentDescription = context.getString(R.string.reset),
                onClick = onReset,
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            MaterialSection(context.getString(R.string.general))

            MaterialGroup {
                row {
                    MaterialPortRow(R.string.http_port, configuration.httpPort) {
                        configuration.httpPort = it
                        invalidate()
                    }
                }
                row {
                    MaterialPortRow(R.string.socks_port, configuration.socksPort) {
                        configuration.socksPort = it
                        invalidate()
                    }
                }
                row {
                    MaterialPortRow(R.string.redirect_port, configuration.redirectPort) {
                        configuration.redirectPort = it
                        invalidate()
                    }
                }
                row {
                    MaterialPortRow(R.string.tproxy_port, configuration.tproxyPort) {
                        configuration.tproxyPort = it
                        invalidate()
                    }
                }
                row {
                    MaterialPortRow(R.string.mixed_port, configuration.mixedPort) {
                        configuration.mixedPort = it
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.authentication),
                        value = configuration.authentication,
                    ) {
                        configuration.authentication = it
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.allow_lan),
                        value = configuration.allowLan,
                        options = tri,
                    ) {
                        configuration.allowLan = it
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.ipv6),
                        value = configuration.ipv6,
                        options = tri,
                    ) {
                        configuration.ipv6 = it
                        invalidate()
                    }
                }
                row {
                    OverrideTextRow(
                        title = context.getString(R.string.bind_address),
                        value = configuration.bindAddress,
                        emptyLabel = context.getString(R.string.default_),
                    ) {
                        configuration.bindAddress = it
                        invalidate()
                    }
                }
                row {
                    OverrideTextRow(
                        title = context.getString(R.string.external_controller),
                        value = configuration.externalController,
                        emptyLabel = context.getString(R.string.default_),
                    ) {
                        configuration.externalController = it
                        invalidate()
                    }
                }
                row {
                    OverrideTextRow(
                        title = context.getString(R.string.external_controller_tls),
                        value = configuration.externalControllerTLS,
                        emptyLabel = context.getString(R.string.default_),
                    ) {
                        configuration.externalControllerTLS = it
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.allow_origins),
                        value = configuration.externalControllerCors.allowOrigins,
                    ) {
                        configuration.externalControllerCors.allowOrigins = it
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.allow_private_network),
                        value = configuration.externalControllerCors.allowPrivateNetwork,
                        options = tri,
                    ) {
                        configuration.externalControllerCors.allowPrivateNetwork = it
                        invalidate()
                    }
                }
                row {
                    OverrideTextRow(
                        title = context.getString(R.string.secret),
                        value = configuration.secret,
                        emptyLabel = context.getString(R.string.default_),
                    ) {
                        configuration.secret = it
                        invalidate()
                    }
                }
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.mode),
                        options = listOf(
                            context.getString(R.string.dont_modify),
                            M_MODE_DIRECT,
                            M_MODE_GLOBAL,
                            context.getString(R.string.rule),
                            M_MODE_SCRIPT,
                        ),
                        selectedIndex = when (configuration.mode) {
                            null -> 0
                            TunnelState.Mode.Direct -> 1
                            TunnelState.Mode.Global -> 2
                            TunnelState.Mode.Rule -> 3
                            TunnelState.Mode.Script -> 4
                            else -> 0
                        },
                        value = when (configuration.mode) {
                            null -> context.getString(R.string.dont_modify)
                            TunnelState.Mode.Direct -> M_MODE_DIRECT
                            TunnelState.Mode.Global -> M_MODE_GLOBAL
                            TunnelState.Mode.Rule -> context.getString(R.string.rule)
                            TunnelState.Mode.Script -> M_MODE_SCRIPT
                            else -> context.getString(R.string.dont_modify)
                        },
                    ) { index ->
                        configuration.mode = when (index) {
                            1 -> TunnelState.Mode.Direct
                            2 -> TunnelState.Mode.Global
                            3 -> TunnelState.Mode.Rule
                            4 -> TunnelState.Mode.Script
                            else -> null
                        }
                        invalidate()
                    }
                }
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.log_level),
                        options = listOf(
                            context.getString(R.string.dont_modify),
                            context.getString(R.string.info),
                            context.getString(R.string.warning),
                            context.getString(R.string.error),
                            context.getString(R.string.debug),
                            context.getString(R.string.silent),
                        ),
                        selectedIndex = when (configuration.logLevel) {
                            null -> 0
                            LogMessage.Level.Info -> 1
                            LogMessage.Level.Warning -> 2
                            LogMessage.Level.Error -> 3
                            LogMessage.Level.Debug -> 4
                            LogMessage.Level.Silent -> 5
                            else -> 0
                        },
                        value = when (configuration.logLevel) {
                            null -> context.getString(R.string.dont_modify)
                            LogMessage.Level.Info -> context.getString(R.string.info)
                            LogMessage.Level.Warning -> context.getString(R.string.warning)
                            LogMessage.Level.Error -> context.getString(R.string.error)
                            LogMessage.Level.Debug -> context.getString(R.string.debug)
                            LogMessage.Level.Silent -> context.getString(R.string.silent)
                            else -> context.getString(R.string.dont_modify)
                        },
                    ) { index ->
                        configuration.logLevel = when (index) {
                            1 -> LogMessage.Level.Info
                            2 -> LogMessage.Level.Warning
                            3 -> LogMessage.Level.Error
                            4 -> LogMessage.Level.Debug
                            5 -> LogMessage.Level.Silent
                            else -> null
                        }
                        invalidate()
                    }
                }
                row {
                    MaterialMapRow(
                        title = context.getString(R.string.hosts),
                        value = configuration.hosts,
                    ) {
                        configuration.hosts = it
                        invalidate()
                    }
                }
            }

            MaterialSection(context.getString(R.string.dns))

            MaterialGroup {
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.strategy),
                        options = listOf(
                            context.getString(R.string.dont_modify),
                            context.getString(R.string.force_enable),
                            context.getString(R.string.use_built_in),
                        ),
                        selectedIndex = when (configuration.dns.enable) {
                            null -> 0
                            true -> 1
                            false -> 2
                        },
                        value = when (configuration.dns.enable) {
                            null -> context.getString(R.string.dont_modify)
                            true -> context.getString(R.string.force_enable)
                            false -> context.getString(R.string.use_built_in)
                        },
                    ) { index ->
                        configuration.dns.enable = when (index) {
                            1 -> true
                            2 -> false
                            else -> null
                        }
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.prefer_h3),
                        value = configuration.dns.preferH3,
                        options = tri,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.preferH3 = it
                        invalidate()
                    }
                }
                row {
                    OverrideTextRow(
                        title = context.getString(R.string.listen),
                        value = configuration.dns.listen,
                        emptyLabel = context.getString(R.string.disabled),
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.listen = it
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.append_system_dns),
                        value = configuration.app.appendSystemDns,
                        options = tri,
                        enabled = dnsEnabled,
                    ) {
                        configuration.app.appendSystemDns = it
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.ipv6),
                        value = configuration.dns.ipv6,
                        options = tri,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.ipv6 = it
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.use_hosts),
                        value = configuration.dns.useHosts,
                        options = tri,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.useHosts = it
                        invalidate()
                    }
                }
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.enhanced_mode),
                        options = listOf(
                            context.getString(R.string.dont_modify),
                            context.getString(R.string.disabled),
                            context.getString(R.string.fakeip),
                            context.getString(R.string.mapping),
                        ),
                        selectedIndex = when (configuration.dns.enhancedMode) {
                            null -> 0
                            ConfigurationOverride.DnsEnhancedMode.None -> 1
                            ConfigurationOverride.DnsEnhancedMode.FakeIp -> 2
                            ConfigurationOverride.DnsEnhancedMode.Mapping -> 3
                            else -> 0
                        },
                        value = when (configuration.dns.enhancedMode) {
                            null -> context.getString(R.string.dont_modify)
                            ConfigurationOverride.DnsEnhancedMode.None ->
                                context.getString(R.string.disabled)
                            ConfigurationOverride.DnsEnhancedMode.FakeIp ->
                                context.getString(R.string.fakeip)
                            ConfigurationOverride.DnsEnhancedMode.Mapping ->
                                context.getString(R.string.mapping)
                            else -> context.getString(R.string.dont_modify)
                        },
                        enabled = dnsEnabled,
                    ) { index ->
                        configuration.dns.enhancedMode = when (index) {
                            1 -> ConfigurationOverride.DnsEnhancedMode.None
                            2 -> ConfigurationOverride.DnsEnhancedMode.FakeIp
                            3 -> ConfigurationOverride.DnsEnhancedMode.Mapping
                            else -> null
                        }
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.name_server),
                        value = configuration.dns.nameServer,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.nameServer = it
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.fallback),
                        value = configuration.dns.fallback,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallback = it
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.default_name_server),
                        value = configuration.dns.defaultServer,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.defaultServer = it
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.fakeip_filter),
                        value = configuration.dns.fakeIpFilter,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fakeIpFilter = it
                        invalidate()
                    }
                }
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.fakeip_filter_mode),
                        options = listOf(
                            context.getString(R.string.dont_modify),
                            context.getString(R.string.blacklist),
                            context.getString(R.string.whitelist),
                            context.getString(R.string.rule),
                        ),
                        selectedIndex = when (configuration.dns.fakeIPFilterMode) {
                            null -> 0
                            ConfigurationOverride.FilterMode.BlackList -> 1
                            ConfigurationOverride.FilterMode.WhiteList -> 2
                            ConfigurationOverride.FilterMode.Rule -> 3
                            else -> 0
                        },
                        value = when (configuration.dns.fakeIPFilterMode) {
                            null -> context.getString(R.string.dont_modify)
                            ConfigurationOverride.FilterMode.BlackList ->
                                context.getString(R.string.blacklist)
                            ConfigurationOverride.FilterMode.WhiteList ->
                                context.getString(R.string.whitelist)
                            ConfigurationOverride.FilterMode.Rule -> context.getString(R.string.rule)
                            else -> context.getString(R.string.dont_modify)
                        },
                        enabled = dnsEnabled,
                    ) { index ->
                        configuration.dns.fakeIPFilterMode = when (index) {
                            1 -> ConfigurationOverride.FilterMode.BlackList
                            2 -> ConfigurationOverride.FilterMode.WhiteList
                            3 -> ConfigurationOverride.FilterMode.Rule
                            else -> null
                        }
                        invalidate()
                    }
                }
                row {
                    OverrideTriRow(
                        title = context.getString(R.string.geoip_fallback),
                        value = configuration.dns.fallbackFilter.geoIp,
                        options = tri,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.geoIp = it
                        invalidate()
                    }
                }
                row {
                    OverrideTextRow(
                        title = context.getString(R.string.geoip_fallback_code),
                        value = configuration.dns.fallbackFilter.geoIpCode,
                        emptyLabel = context.getString(R.string.raw_cn),
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.geoIpCode = it
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.domain_fallback),
                        value = configuration.dns.fallbackFilter.domain,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.domain = it
                        invalidate()
                    }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.ipcidr_fallback),
                        value = configuration.dns.fallbackFilter.ipcidr,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.ipcidr = it
                        invalidate()
                    }
                }
                row {
                    MaterialMapRow(
                        title = context.getString(R.string.name_server_policy),
                        value = configuration.dns.nameserverPolicy,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.nameserverPolicy = it
                        invalidate()
                    }
                }
            }

            MaterialBottomSpacer()
        }
    }

    if (resetPrompt) {
        MaterialConfirmDialog(
            title = context.getString(R.string.reset_override_settings),
            message = context.getString(R.string.reset_override_settings_message),
            onConfirm = { onResetAnswer(true) },
            onDismiss = { onResetAnswer(false) },
        )
    }
}

/** 端口行：数值输入 + 范围校验。 */
@Composable
private fun MaterialPortRow(titleRes: Int, value: Int?, onSet: (Int?) -> Unit) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    MaterialValueRow(
        title = context.getString(titleRes),
        value = value?.toString() ?: context.getString(R.string.dont_modify),
        onClick = { open = true },
    )

    if (open) {
        MaterialInputDialog(
            title = context.getString(titleRes),
            initial = value?.toString() ?: "",
            hint = context.getString(R.string.dont_modify),
            errorText = error ?: context.getString(R.string.invalid_port),
            validator = { text ->
                text.isBlank() || (text.toIntOrNull()?.let { it in 1..65535 } == true)
            },
            onDismiss = {
                open = false
                error = null
            },
            onConfirm = { text ->
                if (text.isBlank()) {
                    onSet(null)
                } else {
                    onSet(text.toIntOrNull())
                }
                open = false
                error = null
            },
        )
    }
}

/** 三态行。 */
@Composable
private fun OverrideTriRow(
    title: String,
    value: Boolean?,
    options: List<String>,
    enabled: Boolean = true,
    onSet: (Boolean?) -> Unit,
) {
    MaterialMenuRow(
        title = title,
        options = options,
        selectedIndex = when (value) {
            null -> 0
            true -> 1
            false -> 2
        },
        value = when (value) {
            null -> options[0]
            true -> options[1]
            false -> options[2]
        },
        enabled = enabled,
    ) { index ->
        onSet(
            when (index) {
                1 -> true
                2 -> false
                else -> null
            }
        )
    }
}

/** 单值文本行。 */
@Composable
private fun OverrideTextRow(
    title: String,
    value: String?,
    emptyLabel: String,
    enabled: Boolean = true,
    onSet: (String?) -> Unit,
) {
    var open by remember { mutableStateOf(false) }

    MaterialValueRow(
        title = title,
        value = value ?: emptyLabel,
        enabled = enabled,
        onClick = { open = true },
    )

    if (open) {
        MaterialInputDialog(
            title = title,
            initial = value ?: "",
            hint = emptyLabel,
            onDismiss = { open = false },
            onConfirm = { text ->
                onSet(text.ifBlank { null })
                open = false
            },
        )
    }
}

/** 多行列表行（每行一个条目）。 */
@Composable
private fun MaterialLinesRow(
    title: String,
    value: List<String>?,
    enabled: Boolean = true,
    onSet: (List<String>?) -> Unit,
) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val summary = value?.joinToString(", ")?.ifBlank { null }
        ?: context.getString(R.string.dont_modify)

    MaterialValueRow(
        title = title,
        value = summary,
        enabled = enabled,
        onClick = { open = true },
    )

    if (open) {
        MaterialInputDialog(
            title = title,
            initial = value?.joinToString("\n") ?: "",
            hint = context.getString(R.string.dont_modify),
            multiline = true,
            onDismiss = { open = false },
            onConfirm = { text ->
                val lines = text.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
                onSet(lines.ifEmpty { null })
                open = false
            },
        )
    }
}

/** 键值对行（每行 key=value）。 */
@Composable
private fun MaterialMapRow(
    title: String,
    value: Map<String, String>?,
    enabled: Boolean = true,
    onSet: (Map<String, String>?) -> Unit,
) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val text = value?.entries?.joinToString("\n") { "${it.key}=${it.value}" }

    MaterialValueRow(
        title = title,
        value = text ?: context.getString(R.string.dont_modify),
        enabled = enabled,
        onClick = { open = true },
    )

    if (open) {
        MaterialInputDialog(
            title = title,
            initial = text ?: "",
            hint = "key=value",
            multiline = true,
            onDismiss = { open = false },
            onConfirm = { input ->
                val map = input.split('\n')
                    .mapNotNull { line ->
                        val index = line.indexOf('=')
                        if (index <= 0) {
                            null
                        } else {
                            line.substring(0, index).trim() to line.substring(index + 1).trim()
                        }
                    }
                    .toMap()
                onSet(map.ifEmpty { null })
                open = false
            },
        )
    }
}
