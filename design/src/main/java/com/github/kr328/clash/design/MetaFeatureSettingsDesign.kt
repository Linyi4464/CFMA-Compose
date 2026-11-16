package com.github.kr328.clash.design

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.design.ui.ToastDuration
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class MetaFeatureSettingsDesign(
    context: Context,
    private val configuration: ConfigurationOverride,
) : Design<MetaFeatureSettingsDesign.Request>(context) {
    enum class Request {
        ResetOverride, ImportGeoIp, ImportGeoSite, ImportCountry, ImportASN
    }

    private var version by mutableStateOf(0)
    private var resetPrompt by mutableStateOf(false)
    private var resetContinuation: ((Boolean) -> Unit)? = null
    private var ageHelperHybrid by mutableStateOf<Boolean?>(null)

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
                MaterialMetaFeatureScreen(
                    version = version,
                    configuration = configuration,
                    resetPrompt = resetPrompt,
                    ageHelperHybrid = ageHelperHybrid,
                    onEditAgeHelper = { ageHelperHybrid = it },
                    onReset = { requestClear() },
                    onResetAnswer = { answer ->
                        resetPrompt = false
                        resetContinuation?.invoke(answer)
                        resetContinuation = null
                    },
                    onRequest = { requests.trySend(it) },
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onCopy = { label, value ->
                        if (value.isNotBlank()) {
                            val data = ClipData.newPlainText(label, value)
                            context.getSystemService<ClipboardManager>()?.setPrimaryClip(data)
                            launch { showToast(R.string.copied, ToastDuration.Short) }
                        }
                    },
                    invalidate = { version++ },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixMetaFeatureScreen(
                    version = version,
                    configuration = configuration,
                    resetPrompt = resetPrompt,
                    ageHelperHybrid = ageHelperHybrid,
                    onEditAgeHelper = { ageHelperHybrid = it },
                    onReset = { requestClear() },
                    onResetAnswer = { answer ->
                        resetPrompt = false
                        resetContinuation?.invoke(answer)
                        resetContinuation = null
                    },
                    onRequest = { requests.trySend(it) },
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onCopy = { label, value ->
                        if (value.isNotBlank()) {
                            val data = ClipData.newPlainText(label, value)
                            context.getSystemService<ClipboardManager>()?.setPrimaryClip(data)
                            launch { showToast(R.string.copied, ToastDuration.Short) }
                        }
                    },
                    invalidate = { version++ },
                )
                return@setContent
            }
            MetaFeatureScreen(
                version = version,
                configuration = configuration,
                resetPrompt = resetPrompt,
                ageHelperHybrid = ageHelperHybrid,
                onEditAgeHelper = { ageHelperHybrid = it },
                onReset = { requestClear() },
                onResetAnswer = { answer ->
                    resetPrompt = false
                    resetContinuation?.invoke(answer)
                    resetContinuation = null
                },
                onRequest = { requests.trySend(it) },
                onBack = { (context as? Activity)?.onBackPressed() },
                onCopy = { label, value ->
                    if (value.isNotBlank()) {
                        val data = ClipData.newPlainText(label, value)
                        context.getSystemService<ClipboardManager>()?.setPrimaryClip(data)
                        launch { showToast(R.string.copied, ToastDuration.Short) }
                    }
                },
                invalidate = { version++ },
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

@Composable
private fun MetaFeatureScreen(
    version: Int,
    configuration: ConfigurationOverride,
    resetPrompt: Boolean,
    ageHelperHybrid: Boolean?,
    onEditAgeHelper: (Boolean?) -> Unit,
    onReset: () -> Unit,
    onResetAnswer: (Boolean) -> Unit,
    onRequest: (MetaFeatureSettingsDesign.Request) -> Unit,
    onBack: () -> Unit,
    onCopy: (String, String) -> Unit,
    invalidate: () -> Unit,
) {
    val context = LocalContext.current

    @Suppress("UNUSED_EXPRESSION")
    version

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val snifferEnabled = configuration.sniffer.enable != false

        val backdrop = rememberCouiBackdrop()

        ProvideCouiBackdrop(backdrop) {
        Box(Modifier.fillMaxSize().background(colors.background)) {
            Box(Modifier.fillMaxSize().couiBackdrop(backdrop).background(colors.background)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 48.dp)
            ) {
                Spacer(Modifier.height(56.dp + com.github.kr328.clash.design.ui.couiStatusBarTop()))

                Group(title = context.getString(R.string.age_key_category)) {
                    SimpleClickRow(
                        context.getString(R.string.age_key_type_x25519),
                        context.getString(R.string.age_key_generate_summary),
                    ) { onEditAgeHelper(false) }

                    Divider()

                    SimpleClickRow(
                        context.getString(R.string.age_key_type_hybrid),
                        context.getString(R.string.age_key_generate_summary),
                    ) { onEditAgeHelper(true) }
                }

                Group(title = context.getString(R.string.settings)) {
                    TriRow(context.getString(R.string.unified_delay), configuration.unifiedDelay) {
                        configuration.unifiedDelay = it
                        invalidate()
                    }
                    Divider()
                    TriRow(context.getString(R.string.geodata_mode), configuration.geodataMode) {
                        configuration.geodataMode = it
                        invalidate()
                    }
                    Divider()
                    TriRow(context.getString(R.string.tcp_concurrent), configuration.tcpConcurrent) {
                        configuration.tcpConcurrent = it
                        invalidate()
                    }
                    Divider()
                    ChoiceOptionsRow(
                        title = context.getString(R.string.find_process_mode),
                        summary = when (configuration.findProcessMode) {
                            null -> context.getString(R.string.dont_modify)
                            ConfigurationOverride.FindProcessMode.Off -> context.getString(R.string.off)
                            ConfigurationOverride.FindProcessMode.Strict -> context.getString(R.string.strict)
                            ConfigurationOverride.FindProcessMode.Always -> context.getString(R.string.always)
                        },
                        options = listOf(
                            context.getString(R.string.dont_modify) to {
                                configuration.findProcessMode = null; invalidate()
                            },
                            context.getString(R.string.off) to {
                                configuration.findProcessMode = ConfigurationOverride.FindProcessMode.Off; invalidate()
                            },
                            context.getString(R.string.strict) to {
                                configuration.findProcessMode = ConfigurationOverride.FindProcessMode.Strict; invalidate()
                            },
                            context.getString(R.string.always) to {
                                configuration.findProcessMode = ConfigurationOverride.FindProcessMode.Always; invalidate()
                            },
                        ),
                    )
                }

                Group(title = context.getString(R.string.sniffer_setting)) {
                    ChoiceOptionsRow(
                        title = context.getString(R.string.strategy),
                        summary = when (configuration.sniffer.enable) {
                            null -> context.getString(R.string.dont_modify)
                            true -> context.getString(R.string.enabled)
                            false -> context.getString(R.string.disabled)
                        },
                        options = listOf(
                            context.getString(R.string.dont_modify) to {
                                configuration.sniffer.enable = null; invalidate()
                            },
                            context.getString(R.string.enabled) to {
                                configuration.sniffer.enable = true; invalidate()
                            },
                            context.getString(R.string.disabled) to {
                                configuration.sniffer.enable = false; invalidate()
                            },
                        ),
                    )
                    Divider()
                    LinesRow(
                        context.getString(R.string.sniff_http_ports),
                        configuration.sniffer.sniff.http.ports,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.http.ports = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.sniff_http_override_destination),
                        configuration.sniffer.sniff.http.overrideDestination,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.http.overrideDestination = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.sniff_tls_ports),
                        configuration.sniffer.sniff.tls.ports,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.tls.ports = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.sniff_tls_override_destination),
                        configuration.sniffer.sniff.tls.overrideDestination,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.tls.overrideDestination = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.sniff_quic_ports),
                        configuration.sniffer.sniff.quic.ports,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.quic.ports = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.sniff_quic_override_destination),
                        configuration.sniffer.sniff.quic.overrideDestination,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.quic.overrideDestination = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.force_dns_mapping),
                        configuration.sniffer.forceDnsMapping,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.forceDnsMapping = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.parse_pure_ip),
                        configuration.sniffer.parsePureIp,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.parsePureIp = it
                        invalidate()
                    }
                    Divider()
                    TriRow(
                        context.getString(R.string.override_destination),
                        configuration.sniffer.overrideDestination,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.overrideDestination = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.force_domain),
                        configuration.sniffer.forceDomain,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.forceDomain = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.skip_domain),
                        configuration.sniffer.skipDomain,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.skipDomain = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.skip_src_address),
                        configuration.sniffer.skipSrcAddress,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.skipSrcAddress = it
                        invalidate()
                    }
                    Divider()
                    LinesRow(
                        context.getString(R.string.skip_dst_address),
                        configuration.sniffer.skipDstAddress,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.skipDstAddress = it
                        invalidate()
                    }
                }

                Group(title = context.getString(R.string.geox_files)) {
                    SimpleClickRow(
                        context.getString(R.string.import_geoip_file),
                        context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportGeoIp) }
                    Divider()
                    SimpleClickRow(
                        context.getString(R.string.import_geosite_file),
                        context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportGeoSite) }
                    Divider()
                    SimpleClickRow(
                        context.getString(R.string.import_country_file),
                        context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportCountry) }
                    Divider()
                    SimpleClickRow(
                        context.getString(R.string.import_asn_file),
                        context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportASN) }
                }
            }
            }

            CouiTopBarActions(
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                onBack = onBack,
                title = {
                    BasicText(
                        text = context.getString(R.string.meta_features),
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
        }

        ageHelperHybrid?.let { hybrid ->
            AgeKeyDialog(
                hybrid = hybrid,
                onDismiss = { onEditAgeHelper(null) },
                onCopy = onCopy,
            )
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

@Composable
private fun SimpleClickRow(title: String, summary: String, onClick: () -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    Item(
        summary = { Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.summary) },
        trailing = { Chevron(colors) },
        onClick = onClick,
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
    }
}

@Composable
private fun AgeKeyDialog(hybrid: Boolean, onDismiss: () -> Unit, onCopy: (String, String) -> Unit) {
    val context = LocalContext.current
    val colors = CouiPageDefaults.themeColors()

    var secret by remember(hybrid) { mutableStateOf("") }
    var public by remember(hybrid) { mutableStateOf("") }

    CouiDialog(
        onDismissRequest = onDismiss,
        confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.close), onDismiss),
        title = context.getString(
            if (hybrid) R.string.age_key_type_hybrid else R.string.age_key_type_x25519
        ),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            KeyField(context.getString(R.string.age_secret_key), secret) { secret = it }

            Spacer(Modifier.height(10.dp))

            KeyField(context.getString(R.string.age_public_key), public) { public = it }

            Spacer(Modifier.height(12.dp))

            DialogActionRow(context.getString(R.string.age_key_generate)) {
                val pair = if (hybrid) Clash.genHybridKeyPair() else Clash.genX25519KeyPair()
                secret = pair.secretKey
                public = pair.publicKey
            }

            DialogActionRow(context.getString(R.string.age_key_to_public)) {
                public = Clash.toPublicKeys(secret).firstOrNull() ?: ""
            }

            DialogActionRow(context.getString(R.string.age_key_copy)) { onCopy("age_secret_key", secret) }

            DialogActionRow(context.getString(R.string.age_key_copy)) { onCopy("age_public_key", public) }
        }
    }
}

@Composable
private fun KeyField(hint: String, value: String, onValueChange: (String) -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(fontSize = 14.sp, color = colors.title),
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { inner ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.summary.copy(alpha = 0.10f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                if (value.isEmpty()) {
                    Text(text = hint, kind = CouiTextKind.ItemSummary, color = colors.summary)
                }
                inner()
            }
        },
    )
}

@Composable
private fun DialogActionRow(text: String, onClick: () -> Unit) {
    val colors = CouiPageDefaults.themeColors()

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Text(text = text, kind = CouiTextKind.ItemTitle, color = colors.accent)
    }
}

@Composable
private fun ChoiceOptionsRow(
    title: String,
    summary: String,
    options: List<Pair<String, () -> Unit>>,
    enabled: Boolean = true,
) {
    com.github.kr328.clash.design.ui.CouiMenuSelectRow(
        title = title,
        summary = summary,
        enabled = enabled,
        items = options.map { (text, action) ->
            com.itos.coui.menu.CouiMenuItem(value = action, text = text)
        },
        onSelect = { it() },
    )
}
