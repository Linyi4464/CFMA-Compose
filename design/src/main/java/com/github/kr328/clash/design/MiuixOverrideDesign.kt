package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.ui.MiuixCircleIconButton
import com.github.kr328.clash.design.ui.MiuixConfirmDialog
import com.github.kr328.clash.design.ui.MiuixInputDialog
import com.github.kr328.clash.design.ui.MiuixSecondaryTopBar
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.rememberMiuixCollapsed
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** 覆写设置的 miuix 版本（与 COUI 版本完全独立）。 */
@Composable
internal fun MiuixOverrideScreen(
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
    val scroll = rememberScrollState()
    MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.override),
            onBack = onBack,
            actions = {
                MiuixCircleIconButton(
                    onClick = onReset,
                    tint = MiuixTheme.colorScheme.primary,
                    iconRes = R.drawable.ic_baseline_restore,
                )
            },
            dialogs = { _ ->
                if (resetPrompt) {
                    MiuixConfirmDialog(
                        title = context.getString(R.string.reset_override_settings),
                        message = context.getString(R.string.reset_override_settings_message),
                        onConfirm = { onResetAnswer(true) },
                        onDismiss = { onResetAnswer(false) },
                        destructive = true,
                    )
                }
            },
        ) { backdrop, padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 32.dp)
            ) {
                SmallTitle(text = context.getString(R.string.general))

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixPortRow(R.string.http_port, configuration.httpPort) {
                        configuration.httpPort = it
                        invalidate()
                    }
                    MiuixPortRow(R.string.socks_port, configuration.socksPort) {
                        configuration.socksPort = it
                        invalidate()
                    }
                    MiuixPortRow(R.string.redirect_port, configuration.redirectPort) {
                        configuration.redirectPort = it
                        invalidate()
                    }
                    MiuixPortRow(R.string.tproxy_port, configuration.tproxyPort) {
                        configuration.tproxyPort = it
                        invalidate()
                    }
                    MiuixPortRow(R.string.mixed_port, configuration.mixedPort) {
                        configuration.mixedPort = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.authentication),
                        configuration.authentication,
                    ) {
                        configuration.authentication = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.allow_lan),
                        value = configuration.allowLan,
                        backdrop = backdrop,
                    ) {
                        configuration.allowLan = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.ipv6),
                        value = configuration.ipv6,
                        backdrop = backdrop,
                    ) {
                        configuration.ipv6 = it
                        invalidate()
                    }
                    MiuixTextRow(
                        context.getString(R.string.bind_address),
                        configuration.bindAddress,
                        context.getString(R.string.default_),
                    ) {
                        configuration.bindAddress = it
                        invalidate()
                    }
                    MiuixTextRow(
                        context.getString(R.string.external_controller),
                        configuration.externalController,
                        context.getString(R.string.default_),
                    ) {
                        configuration.externalController = it
                        invalidate()
                    }
                    MiuixTextRow(
                        context.getString(R.string.external_controller_tls),
                        configuration.externalControllerTLS,
                        context.getString(R.string.default_),
                    ) {
                        configuration.externalControllerTLS = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.allow_origins),
                        configuration.externalControllerCors.allowOrigins,
                    ) {
                        configuration.externalControllerCors.allowOrigins = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.allow_private_network),
                        value = configuration.externalControllerCors.allowPrivateNetwork,
                        backdrop = backdrop,
                    ) {
                        configuration.externalControllerCors.allowPrivateNetwork = it
                        invalidate()
                    }
                    MiuixTextRow(
                        context.getString(R.string.secret),
                        configuration.secret,
                        context.getString(R.string.default_),
                    ) {
                        configuration.secret = it
                        invalidate()
                    }
                    MiuixEnumRow(
                        title = context.getString(R.string.mode),
                        items = listOf(
                            context.getString(R.string.dont_modify),
                            MODE_DIRECT,
                            MODE_GLOBAL,
                            context.getString(R.string.rule),
                            MODE_SCRIPT,
                        ),
                        selectedIndex = when (configuration.mode) {
                            null -> 0
                            TunnelState.Mode.Direct -> 1
                            TunnelState.Mode.Global -> 2
                            TunnelState.Mode.Rule -> 3
                            TunnelState.Mode.Script -> 4
                            else -> 0
                        },
                        backdrop = backdrop,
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
                    MiuixEnumRow(
                        title = context.getString(R.string.log_level),
                        items = listOf(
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
                        backdrop = backdrop,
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
                    MiuixMapRow(
                        context.getString(R.string.hosts),
                        configuration.hosts,
                    ) {
                        configuration.hosts = it
                        invalidate()
                    }
                }

                SmallTitle(text = context.getString(R.string.dns))

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixEnumRow(
                        title = context.getString(R.string.strategy),
                        items = listOf(
                            context.getString(R.string.dont_modify),
                            context.getString(R.string.force_enable),
                            context.getString(R.string.use_built_in),
                        ),
                        selectedIndex = when (configuration.dns.enable) {
                            null -> 0
                            true -> 1
                            false -> 2
                        },
                        backdrop = backdrop,
                    ) { index ->
                        configuration.dns.enable = when (index) {
                            1 -> true
                            2 -> false
                            else -> null
                        }
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.prefer_h3),
                        value = configuration.dns.preferH3,
                        enabled = dnsEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.dns.preferH3 = it
                        invalidate()
                    }
                    MiuixTextRow(
                        context.getString(R.string.listen),
                        configuration.dns.listen,
                        context.getString(R.string.disabled),
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.listen = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.append_system_dns),
                        value = configuration.app.appendSystemDns,
                        enabled = dnsEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.app.appendSystemDns = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.ipv6),
                        value = configuration.dns.ipv6,
                        enabled = dnsEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.dns.ipv6 = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.use_hosts),
                        value = configuration.dns.useHosts,
                        enabled = dnsEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.dns.useHosts = it
                        invalidate()
                    }
                    MiuixEnumRow(
                        title = context.getString(R.string.enhanced_mode),
                        items = listOf(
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
                        enabled = dnsEnabled,
                        backdrop = backdrop,
                    ) { index ->
                        configuration.dns.enhancedMode = when (index) {
                            1 -> ConfigurationOverride.DnsEnhancedMode.None
                            2 -> ConfigurationOverride.DnsEnhancedMode.FakeIp
                            3 -> ConfigurationOverride.DnsEnhancedMode.Mapping
                            else -> null
                        }
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.name_server),
                        configuration.dns.nameServer,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.nameServer = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.fallback),
                        configuration.dns.fallback,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallback = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.default_name_server),
                        configuration.dns.defaultServer,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.defaultServer = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.fakeip_filter),
                        configuration.dns.fakeIpFilter,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fakeIpFilter = it
                        invalidate()
                    }
                    MiuixEnumRow(
                        title = context.getString(R.string.fakeip_filter_mode),
                        items = listOf(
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
                        enabled = dnsEnabled,
                        backdrop = backdrop,
                    ) { index ->
                        configuration.dns.fakeIPFilterMode = when (index) {
                            1 -> ConfigurationOverride.FilterMode.BlackList
                            2 -> ConfigurationOverride.FilterMode.WhiteList
                            3 -> ConfigurationOverride.FilterMode.Rule
                            else -> null
                        }
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.geoip_fallback),
                        value = configuration.dns.fallbackFilter.geoIp,
                        enabled = dnsEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.dns.fallbackFilter.geoIp = it
                        invalidate()
                    }
                    MiuixTextRow(
                        context.getString(R.string.geoip_fallback_code),
                        configuration.dns.fallbackFilter.geoIpCode,
                        context.getString(R.string.raw_cn),
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.geoIpCode = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.domain_fallback),
                        configuration.dns.fallbackFilter.domain,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.domain = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        context.getString(R.string.ipcidr_fallback),
                        configuration.dns.fallbackFilter.ipcidr,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.ipcidr = it
                        invalidate()
                    }
                    MiuixMapRow(
                        context.getString(R.string.name_server_policy),
                        configuration.dns.nameserverPolicy,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.nameserverPolicy = it
                        invalidate()
                    }
                }
            }
        }
    }
}

private const val MODE_DIRECT = "Direct"
private const val MODE_GLOBAL = "Global"
private const val MODE_SCRIPT = "Script"

/** 端口行：数值输入 + 范围校验。 */
@Composable
internal fun MiuixPortRow(titleRes: Int, value: Int?, onSet: (Int?) -> Unit) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    ArrowPreference(
        title = context.getString(titleRes),
        summary = value?.toString() ?: context.getString(R.string.dont_modify),
        onClick = { open = true },
    )

    if (open) {
        MiuixInputDialog(
            title = context.getString(titleRes),
            initial = value?.toString() ?: "",
            hint = context.getString(R.string.dont_modify),
            error = error,
            onDismiss = {
                open = false
                error = null
            },
            onConfirm = { text ->
                if (text.isBlank()) {
                    onSet(null)
                    open = false
                    error = null
                } else {
                    val port = text.toIntOrNull()
                    if (port == null || port !in 1..65535) {
                        error = context.getString(R.string.invalid_port)
                    } else {
                        onSet(port)
                        open = false
                        error = null
                    }
                }
            },
        )
    }
}

/** 三态行：不修改 / 启用 / 禁用。 */
@Composable
internal fun MiuixTriRow(
    title: String,
    value: Boolean?,
    enabled: Boolean = true,
    triLabel: String? = null,
    backdrop: Backdrop?,
    onTri: (Boolean?) -> Unit,
) {
    val context = LocalContext.current

    GlassDropdownPreference(
        onSelectedIndexChange = { index ->
            when (index) {
                1 -> onTri(true)
                2 -> onTri(false)
                else -> onTri(null)
            }
        },
        items = listOf(
            context.getString(R.string.dont_modify),
            context.getString(R.string.enabled),
            context.getString(R.string.disabled),
        ),
        selectedIndex = when (value) {
            null -> 0
            true -> 1
            false -> 2
        },
        title = title,
        backdrop = backdrop,
        summary = triLabel,
        enabled = enabled,
    )
}

/** 枚举行：由调用方提供选项与选中下标。 */
@Composable
internal fun MiuixEnumRow(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    enabled: Boolean = true,
    backdrop: Backdrop?,
    onSelect: (Int) -> Unit,
) {
    GlassDropdownPreference(
        onSelectedIndexChange = onSelect,
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = backdrop,
        enabled = enabled,
    )
}

/** 单值文本行。 */
@Composable
internal fun MiuixTextRow(
    title: String,
    value: String?,
    emptyLabel: String,
    enabled: Boolean = true,
    onSet: (String?) -> Unit,
) {
    var open by remember { mutableStateOf(false) }

    ArrowPreference(
        title = title,
        summary = value ?: emptyLabel,
        onClick = { open = true },
        enabled = enabled,
    )

    if (open) {
        MiuixInputDialog(
            title = title,
            initial = value ?: "",
            hint = emptyLabel,
            error = null,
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
internal fun MiuixLinesRow(
    title: String,
    value: List<String>?,
    enabled: Boolean = true,
    onSet: (List<String>?) -> Unit,
) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val summary = value?.joinToString(", ")?.ifBlank { null }
        ?: context.getString(R.string.dont_modify)

    ArrowPreference(
        title = title,
        summary = summary,
        onClick = { open = true },
        enabled = enabled,
    )

    if (open) {
        MiuixInputDialog(
            title = title,
            initial = value?.joinToString("\n") ?: "",
            hint = context.getString(R.string.dont_modify),
            error = null,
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
internal fun MiuixMapRow(
    title: String,
    value: Map<String, String>?,
    enabled: Boolean = true,
    onSet: (Map<String, String>?) -> Unit,
) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val text = value?.entries?.joinToString("\n") { "${it.key}=${it.value}" }

    ArrowPreference(
        title = title,
        summary = text ?: context.getString(R.string.dont_modify),
        onClick = { open = true },
        enabled = enabled,
    )

    if (open) {
        MiuixInputDialog(
            title = title,
            initial = text ?: "",
            hint = "key=value",
            error = null,
            multiline = true,
            onDismiss = { open = false },
            onConfirm = { input ->
                val map = input.split('\n')
                    .mapNotNull { line ->
                        val index = line.indexOf('=')
                        if (index <= 0) null
                        else line.substring(0, index).trim() to line.substring(index + 1).trim()
                    }
                    .toMap()
                onSet(map.ifEmpty { null })
                open = false
            },
        )
    }
}