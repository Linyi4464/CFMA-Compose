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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import androidx.compose.ui.text.font.FontWeight
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class OverrideSettingsDesign(
    context: Context,
    private val configuration: ConfigurationOverride,
) : Design<OverrideSettingsDesign.Request>(context) {
    enum class Request {
        ResetOverride
    }

    sealed interface Editor {
        data class Choice(
            val title: String,
            val options: List<Pair<String, () -> Unit>>,
        ) : Editor

        data class Text(
            val title: String,
            val hint: String?,
            val initial: String,
            val multiline: Boolean,
            val error: String? = null,
            val apply: (String) -> Unit,
        ) : Editor
    }

    private val version: MutableState<Int> = mutableStateOf(0)
    private var editor: Editor? by mutableStateOf(null)
    private var resetPrompt by mutableStateOf(false)
    private var resetContinuation: ((Boolean) -> Unit)? = null

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            if (com.github.kr328.clash.design.ui.currentUiStyle(context)
                == com.github.kr328.clash.design.model.UiStyle.Material
            ) {
                MaterialOverrideScreen(
                    version = version.value,
                    configuration = configuration,
                    resetPrompt = resetPrompt,
                    onReset = { requestClear() },
                    onResetAnswer = { answer ->
                        resetPrompt = false
                        resetContinuation?.invoke(answer)
                        resetContinuation = null
                    },
                    onBack = { (context as? Activity)?.onBackPressed() },
                    invalidate = { version.value++ },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixOverrideScreen(
                    version = version.value,
                    configuration = configuration,
                    resetPrompt = resetPrompt,
                    onReset = { requestClear() },
                    onResetAnswer = { answer ->
                        resetPrompt = false
                        resetContinuation?.invoke(answer)
                        resetContinuation = null
                    },
                    onBack = { (context as? Activity)?.onBackPressed() },
                    invalidate = { version.value++ },
                )
                return@setContent
            }
            OverrideScreen(
                version = version.value,
                configuration = configuration,
                editor = editor,
                resetPrompt = resetPrompt,
                onEdit = { editor = it },
                onEditDismiss = { editor = null },
                onReset = { requestClear() },
                onResetAnswer = { answer ->
                    resetPrompt = false
                    resetContinuation?.invoke(answer)
                    resetContinuation = null
                },
                onBack = { (context as? Activity)?.onBackPressed() },
                invalidate = { version.value++ },
            )
        }
    }

    override val root: View
        get() = content

    suspend fun requestResetConfirm(): Boolean = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { continuation ->
            resetContinuation = { answer ->
                if (continuation.isActive) continuation.resume(answer)
            }
            resetPrompt = true
            continuation.invokeOnCancellation { resetContinuation = null }
        }
    }

    fun requestClear() {
        requests.trySend(Request.ResetOverride)
    }
}

private const val LABEL_UNCHANGED = -1

@Composable
private fun OverrideScreen(
    version: Int,
    configuration: ConfigurationOverride,
    editor: OverrideSettingsDesign.Editor?,
    resetPrompt: Boolean,
    onEdit: (OverrideSettingsDesign.Editor) -> Unit,
    onEditDismiss: () -> Unit,
    onReset: () -> Unit,
    onResetAnswer: (Boolean) -> Unit,
    onBack: () -> Unit,
    invalidate: () -> Unit,
) {
    val context = LocalContext.current

    // version 参与读取，保证修改后重组
    @Suppress("UNUSED_EXPRESSION")
    version

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val dnsEnabled = configuration.dns.enable != false

        val backdrop = com.itos.coui.backdrop.rememberCouiBackdrop()
        val statusTop = com.github.kr328.clash.design.ui.couiStatusBarTop()

        Box(Modifier.fillMaxSize().background(colors.background)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .couiBackdrop(backdrop)
                    .background(colors.background)
            ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 48.dp)
            ) {
                Spacer(Modifier.height(56.dp + statusTop))

                Group(title = context.getString(R.string.general)) {
                    PortRow(R.string.http_port, configuration.httpPort) {
                        configuration.httpPort = it
                        invalidate()
                    }
                    Divider()
                    PortRow(R.string.socks_port, configuration.socksPort) {
                        configuration.socksPort = it
                        invalidate()
                    }
                    Divider()
                    PortRow(R.string.redirect_port, configuration.redirectPort) {
                        configuration.redirectPort = it
                        invalidate()
                    }
                    Divider()
                    PortRow(R.string.tproxy_port, configuration.tproxyPort) {
                        configuration.tproxyPort = it
                        invalidate()
                    }
                    Divider()
                    PortRow(R.string.mixed_port, configuration.mixedPort) {
                        configuration.mixedPort = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(context.getString(R.string.authentication), configuration.authentication) {
                        configuration.authentication = it
                        invalidate()
                    }
                    Divider()
                    TriRow(context.getString(R.string.allow_lan), configuration.allowLan) {
                        configuration.allowLan = it
                        invalidate()
                    }
                    Divider()
                    TriRow(context.getString(R.string.ipv6), configuration.ipv6) {
                        configuration.ipv6 = it
                        invalidate()
                    }
                    Divider()
                    TextRow(
                        context.getString(R.string.bind_address),
                        configuration.bindAddress,
                        context.getString(R.string.default_),
                    ) {
                        configuration.bindAddress = it
                        invalidate()
                    }
                    Divider()
                    TextRow(
                        context.getString(R.string.external_controller),
                        configuration.externalController,
                        context.getString(R.string.default_),
                    ) {
                        configuration.externalController = it
                        invalidate()
                    }
                    Divider()
                    TextRow(
                        context.getString(R.string.external_controller_tls),
                        configuration.externalControllerTLS,
                        context.getString(R.string.default_),
                    ) {
                        configuration.externalControllerTLS = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.allow_origins),
                        configuration.externalControllerCors.allowOrigins,
                    ) {
                        configuration.externalControllerCors.allowOrigins = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.allow_private_network),
                        configuration.externalControllerCors.allowPrivateNetwork,
                    ) {
                        configuration.externalControllerCors.allowPrivateNetwork = it
                        invalidate()
                    }
                    Divider()
                    TextRow(
                        context.getString(R.string.secret),
                        configuration.secret,
                        context.getString(R.string.default_),
                    ) {
                        configuration.secret = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.mode),
                        configuration.mode != null,
                        triLabel = configuration.mode?.let { modeText(it) } ?: context.getString(R.string.dont_modify),
                        onTri = { enabled ->
                            if (enabled == true) {
                                configuration.mode = TunnelState.Mode.Rule
                            } else {
                                configuration.mode = null
                            }
                            invalidate()
                        },
                    )
                    Divider()
                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.log_level),
                        summary = configuration.logLevel?.let { levelText(it) } ?: context.getString(R.string.dont_modify),
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.logLevel = null; invalidate() },
                                text = context.getString(R.string.dont_modify),
                                selected = configuration.logLevel == null,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.logLevel = LogMessage.Level.Info; invalidate() },
                                text = context.getString(R.string.info),
                                selected = configuration.logLevel == LogMessage.Level.Info,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.logLevel = LogMessage.Level.Warning; invalidate() },
                                text = context.getString(R.string.warning),
                                selected = configuration.logLevel == LogMessage.Level.Warning,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.logLevel = LogMessage.Level.Error; invalidate() },
                                text = context.getString(R.string.error),
                                selected = configuration.logLevel == LogMessage.Level.Error,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.logLevel = LogMessage.Level.Debug; invalidate() },
                                text = context.getString(R.string.debug),
                                selected = configuration.logLevel == LogMessage.Level.Debug,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.logLevel = LogMessage.Level.Silent; invalidate() },
                                text = context.getString(R.string.silent),
                                selected = configuration.logLevel == LogMessage.Level.Silent,
                            ),
                        ),
                        onSelect = { it() },
                    )
                    Divider()
                    MapRow(context.getString(R.string.hosts), configuration.hosts) {
                        configuration.hosts = it
                        invalidate()
                    }
                }

                Group(title = context.getString(R.string.dns)) {
                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.strategy),
                        summary = when (configuration.dns.enable) {
                            null -> context.getString(R.string.dont_modify)
                            true -> context.getString(R.string.force_enable)
                            false -> context.getString(R.string.use_built_in)
                        },
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.enable = null; invalidate() },
                                text = context.getString(R.string.dont_modify),
                                selected = configuration.dns.enable == null,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.enable = true; invalidate() },
                                text = context.getString(R.string.force_enable),
                                selected = configuration.dns.enable == true,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.enable = false; invalidate() },
                                text = context.getString(R.string.use_built_in),
                                selected = configuration.dns.enable == false,
                            ),
                        ),
                        onSelect = { it() },
                    )
                    Divider()
                    TriRow(context.getString(R.string.prefer_h3), configuration.dns.preferH3, enabled = dnsEnabled) {
                        configuration.dns.preferH3 = it
                        invalidate()
                    }
                    Divider()
                    TextRow(
                        context.getString(R.string.listen),
                        configuration.dns.listen,
                        context.getString(R.string.disabled),
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.listen = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.append_system_dns),
                        configuration.app.appendSystemDns,
                        enabled = dnsEnabled,
                    ) {
                        configuration.app.appendSystemDns = it
                        invalidate()
                    }
                    Divider()
                    TriRow(context.getString(R.string.ipv6), configuration.dns.ipv6, enabled = dnsEnabled) {
                        configuration.dns.ipv6 = it
                        invalidate()
                    }
                    Divider()
                    TriRow(context.getString(R.string.use_hosts), configuration.dns.useHosts, enabled = dnsEnabled) {
                        configuration.dns.useHosts = it
                        invalidate()
                    }
                    Divider()
                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.enhanced_mode),
                        summary = when (configuration.dns.enhancedMode) {
                            null -> context.getString(R.string.dont_modify)
                            ConfigurationOverride.DnsEnhancedMode.None -> context.getString(R.string.disabled)
                            ConfigurationOverride.DnsEnhancedMode.FakeIp -> context.getString(R.string.fakeip)
                            ConfigurationOverride.DnsEnhancedMode.Mapping -> context.getString(R.string.mapping)
                        },
                        enabled = dnsEnabled,
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.enhancedMode = null; invalidate() },
                                text = context.getString(R.string.dont_modify),
                                selected = configuration.dns.enhancedMode == null,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.enhancedMode = ConfigurationOverride.DnsEnhancedMode.None; invalidate() },
                                text = context.getString(R.string.disabled),
                                selected = configuration.dns.enhancedMode == ConfigurationOverride.DnsEnhancedMode.None,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.enhancedMode = ConfigurationOverride.DnsEnhancedMode.FakeIp; invalidate() },
                                text = context.getString(R.string.fakeip),
                                selected = configuration.dns.enhancedMode == ConfigurationOverride.DnsEnhancedMode.FakeIp,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.enhancedMode = ConfigurationOverride.DnsEnhancedMode.Mapping; invalidate() },
                                text = context.getString(R.string.mapping),
                                selected = configuration.dns.enhancedMode == ConfigurationOverride.DnsEnhancedMode.Mapping,
                            ),
                        ),
                        onSelect = { it() },
                    )
                    Divider()
                    LinesRow(
                        context.getString(R.string.name_server),
                        configuration.dns.nameServer,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.nameServer = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(context.getString(R.string.fallback), configuration.dns.fallback, enabled = dnsEnabled) {
                        configuration.dns.fallback = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.default_name_server),
                        configuration.dns.defaultServer,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.defaultServer = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.fakeip_filter),
                        configuration.dns.fakeIpFilter,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fakeIpFilter = it
                        invalidate()
                    }
                    Divider()
                    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
                        title = context.getString(R.string.fakeip_filter_mode),
                        summary = when (configuration.dns.fakeIPFilterMode) {
                            null -> context.getString(R.string.dont_modify)
                            ConfigurationOverride.FilterMode.BlackList -> context.getString(R.string.blacklist)
                            ConfigurationOverride.FilterMode.WhiteList -> context.getString(R.string.whitelist)
                            ConfigurationOverride.FilterMode.Rule -> context.getString(R.string.rule)
                        },
                        enabled = dnsEnabled,
                        items = listOf(
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.fakeIPFilterMode = null; invalidate() },
                                text = context.getString(R.string.dont_modify),
                                selected = configuration.dns.fakeIPFilterMode == null,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.fakeIPFilterMode = ConfigurationOverride.FilterMode.BlackList; invalidate() },
                                text = context.getString(R.string.blacklist),
                                selected = configuration.dns.fakeIPFilterMode == ConfigurationOverride.FilterMode.BlackList,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.fakeIPFilterMode = ConfigurationOverride.FilterMode.WhiteList; invalidate() },
                                text = context.getString(R.string.whitelist),
                                selected = configuration.dns.fakeIPFilterMode == ConfigurationOverride.FilterMode.WhiteList,
                            ),
                            com.itos.coui.menu.CouiMenuItem<() -> Unit>(
                                value = { configuration.dns.fakeIPFilterMode = ConfigurationOverride.FilterMode.Rule; invalidate() },
                                text = context.getString(R.string.rule),
                                selected = configuration.dns.fakeIPFilterMode == ConfigurationOverride.FilterMode.Rule,
                            ),
                        ),
                        onSelect = { it() },
                    )
                    Divider()
                    TriRow(
                        context.getString(R.string.geoip_fallback),
                        configuration.dns.fallbackFilter.geoIp,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.geoIp = it
                        invalidate()
                    }
                    Divider()
                    TextRow(
                        context.getString(R.string.geoip_fallback_code),
                        configuration.dns.fallbackFilter.geoIpCode,
                        context.getString(R.string.raw_cn),
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.geoIpCode = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.domain_fallback),
                        configuration.dns.fallbackFilter.domain,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.domain = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.ipcidr_fallback),
                        configuration.dns.fallbackFilter.ipcidr,
                        enabled = dnsEnabled,
                    ) {
                        configuration.dns.fallbackFilter.ipcidr = it
                        invalidate()
                    }
                    Divider()
                    MapRow(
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

            CouiTopBarActions(
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                onBack = onBack,
                title = {
                    androidx.compose.foundation.text.BasicText(
                        text = context.getString(R.string.override),
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.title,
                        ),
                    )
                },
            ) {
                CouiTopBarButton(
                    icon = R.drawable.ic_baseline_restore,
                    onClick = onReset,
                    tint = colors.accent,
                )
            }
        }

        editor?.let {
            when (it) {
                is OverrideSettingsDesign.Editor.Choice -> OptionDialog(it.title, it.options, onEditDismiss)
                is OverrideSettingsDesign.Editor.Text -> EditorDialog(
                    title = it.title,
                    initial = it.initial,
                    hint = it.hint,
                    error = it.error,
                    multiline = it.multiline,
                    onDismiss = onEditDismiss,
                    onConfirm = { text -> it.apply(text) },
                )
            }
        }

        if (resetPrompt) {
            CouiDialog(
                onDismissRequest = { onResetAnswer(false) },
                confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.ok), { onResetAnswer(true) }),
                dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(context.getString(R.string.cancel), { onResetAnswer(false) }),
                title = context.getString(R.string.reset_override_settings),
                message = context.getString(R.string.reset_override_settings_message),
            )
        }
    }
}

private fun modeText(mode: TunnelState.Mode): String = when (mode) {
    TunnelState.Mode.Direct -> "Direct"
    TunnelState.Mode.Global -> "Global"
    TunnelState.Mode.Rule -> "Rule"
    else -> mode.name
}

private fun levelText(level: LogMessage.Level): String = level.name


@Composable
internal fun PortRow(titleRes: Int, value: Int?, onSet: (Int?) -> Unit) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()
    var open by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Item(
        summary = {
            Text(
                text = value?.toString() ?: context.getString(R.string.dont_modify),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
            )
        },
        trailing = { Chevron(colors) },
        onClick = { open = true },
    ) {
        Text(text = context.getString(titleRes), kind = CouiTextKind.ItemTitle, color = colors.title)
    }

    if (open) {
        EditorDialog(
            title = context.getString(titleRes),
            initial = value?.toString() ?: "",
            hint = context.getString(R.string.dont_modify),
            error = error,
            onDismiss = { open = false; error = null },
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

@Composable
internal fun Chevron(colors: com.itos.coui.layout.CouiPageColors) {
    Image(
        painter = painterResource(R.drawable.ic_coui_chevron),
        contentDescription = null,
        colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
        modifier = Modifier.size(18.dp),
    )
}

@Composable
internal fun TriRow(
    title: String,
    value: Boolean?,
    enabled: Boolean = true,
    triLabel: String? = null,
    onTri: (Boolean?) -> Unit,
) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
        title = title,
        summary = triLabel ?: when (value) {
            null -> context.getString(R.string.dont_modify)
            true -> context.getString(R.string.enabled)
            false -> context.getString(R.string.disabled)
        },
        enabled = enabled,
        items = listOf(
            com.itos.coui.menu.CouiMenuItem<Boolean?>(
                null,
                context.getString(R.string.dont_modify),
                selected = value == null,
            ),
            com.itos.coui.menu.CouiMenuItem<Boolean?>(
                true,
                context.getString(R.string.enabled),
                selected = value == true,
            ),
            com.itos.coui.menu.CouiMenuItem<Boolean?>(
                false,
                context.getString(R.string.disabled),
                selected = value == false,
            ),
        ),
        onSelect = onTri,
    )
}

@Composable
internal fun TextRow(
    title: String,
    value: String?,
    emptyLabel: String,
    enabled: Boolean = true,
    onSet: (String?) -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()
    var open by remember { mutableStateOf(false) }

    Item(
        summary = {
            Text(text = value ?: emptyLabel, kind = CouiTextKind.ItemSummary, color = colors.summary)
        },
        trailing = { Chevron(colors) },
        enabled = enabled,
        onClick = { open = true },
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }

    if (open) {
        EditorDialog(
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

@Composable
internal fun LinesRow(
    title: String,
    value: List<String>?,
    enabled: Boolean = true,
    onSet: (List<String>?) -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }

    Item(
        summary = {
            Text(
                text = value?.joinToString(", ")?.ifBlank { context.getString(R.string.dont_modify) }
                    ?: context.getString(R.string.dont_modify),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
            )
        },
        trailing = { Chevron(colors) },
        enabled = enabled,
        onClick = { open = true },
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }

    if (open) {
        EditorDialog(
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

@Composable
internal fun MapRow(
    title: String,
    value: Map<String, String>?,
    enabled: Boolean = true,
    onSet: (Map<String, String>?) -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val text = value?.entries?.joinToString("\n") { "${it.key}=${it.value}" }

    Item(
        summary = {
            Text(
                text = text ?: context.getString(R.string.dont_modify),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
            )
        },
        trailing = { Chevron(colors) },
        enabled = enabled,
        onClick = { open = true },
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }

    if (open) {
        EditorDialog(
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

@Composable
internal fun ChoiceRow(title: String, summary: String, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        summary = { Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.summary) },
        trailing = { Chevron(colors) },
        enabled = enabled,
        onClick = onClick,
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }
}

@Composable
internal fun OptionDialog(title: String, options: List<Pair<String, () -> Unit>>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()

    CouiDialog(
        onDismissRequest = onDismiss,
        confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.cancel), onDismiss),
        title = title,
    ) {
        Column {
            options.forEachIndexed { index, pair ->
                if (index > 0) Divider()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { pair.second(); onDismiss() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(text = pair.first, kind = CouiTextKind.ItemTitle, color = colors.title)
                }
            }
        }
    }
}

@Composable
internal fun EditorDialog(
    title: String,
    initial: String,
    hint: String?,
    error: String?,
    multiline: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()

    if (!multiline) {
        var textValue by remember(initial) {
            mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(initial))
        }

        com.itos.coui.dialog.InputDialog(
            value = textValue,
            onValueChange = { textValue = it },
            onDismissRequest = onDismiss,
            confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(
                context.getString(R.string.ok),
                { onConfirm(textValue.text) },
            ),
            clearContentDescription = context.getString(R.string.clear),
            title = title,
            placeholder = hint,
            message = error,
            dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(
                context.getString(R.string.cancel),
                onDismiss,
            ),
            material = com.itos.coui.dialog.CouiDialogDefaults.material(com.itos.coui.theme.CouiTheme.isDark),
            backdrop = com.itos.coui.backdrop.rememberCouiBackdrop(),
        )
        return
    }

    var value by remember(initial) { mutableStateOf(initial) }

    CouiDialog(
        onDismissRequest = onDismiss,
        confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.ok), { onConfirm(value) }),
        dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(context.getString(R.string.cancel), onDismiss),
        title = title,
        message = error,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            BasicTextField(
                value = value,
                onValueChange = { value = it },
                textStyle = TextStyle(fontSize = 15.sp, color = colors.title),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions.Default,
                maxLines = if (multiline) 12 else 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (multiline) 140.dp else 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.summary.copy(alpha = 0.10f))
                    .padding(12.dp),
            )
            if (hint != null) {
                Spacer(Modifier.height(6.dp))
                Text(text = hint, kind = CouiTextKind.ItemSummary, color = colors.summary)
            }
        }
    }
}
