package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.design.ui.MaterialAppTheme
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

/** Material You 版本的「Meta 特性」。 */
@Composable
internal fun MaterialMetaFeatureScreen(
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
    val dark = context.isCouiDarkTheme()
    @Suppress("UNUSED_EXPRESSION")
    version

    val snifferEnabled = configuration.sniffer.enable != false
    val triOptions = listOf(
        context.getString(R.string.dont_modify),
        context.getString(R.string.enabled),
        context.getString(R.string.disabled),
    )

    MaterialPageScaffold(
        title = context.getString(R.string.meta_features),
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
            MaterialSection(context.getString(R.string.age_key_category))

            MaterialGroup {
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.age_key_type_x25519),
                        summary = context.getString(R.string.age_key_generate_summary),
                        onClick = { onEditAgeHelper(false) },
                    )
                }
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.age_key_type_hybrid),
                        summary = context.getString(R.string.age_key_generate_summary),
                        onClick = { onEditAgeHelper(true) },
                    )
                }
            }

            MaterialSection(context.getString(R.string.settings))

            MaterialGroup {
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.unified_delay),
                        value = configuration.unifiedDelay,
                        options = triOptions,
                    ) { configuration.unifiedDelay = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.geodata_mode),
                        value = configuration.geodataMode,
                        options = triOptions,
                    ) { configuration.geodataMode = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.tcp_concurrent),
                        value = configuration.tcpConcurrent,
                        options = triOptions,
                    ) { configuration.tcpConcurrent = it; invalidate() }
                }
                row {
                    MaterialMenuRow(
                        title = context.getString(R.string.find_process_mode),
                        options = listOf(
                            context.getString(R.string.dont_modify),
                            context.getString(R.string.off),
                            context.getString(R.string.strict),
                            context.getString(R.string.always),
                        ),
                        selectedIndex = when (configuration.findProcessMode) {
                            null -> 0
                            ConfigurationOverride.FindProcessMode.Off -> 1
                            ConfigurationOverride.FindProcessMode.Strict -> 2
                            ConfigurationOverride.FindProcessMode.Always -> 3
                            else -> 0
                        },
                        value = when (configuration.findProcessMode) {
                            null -> context.getString(R.string.dont_modify)
                            ConfigurationOverride.FindProcessMode.Off -> context.getString(R.string.off)
                            ConfigurationOverride.FindProcessMode.Strict ->
                                context.getString(R.string.strict)
                            ConfigurationOverride.FindProcessMode.Always ->
                                context.getString(R.string.always)
                            else -> context.getString(R.string.dont_modify)
                        },
                    ) { index ->
                        configuration.findProcessMode = when (index) {
                            1 -> ConfigurationOverride.FindProcessMode.Off
                            2 -> ConfigurationOverride.FindProcessMode.Strict
                            3 -> ConfigurationOverride.FindProcessMode.Always
                            else -> null
                        }
                        invalidate()
                    }
                }
            }

            MaterialSection(context.getString(R.string.sniffer_setting))

            MaterialGroup {
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.strategy),
                        value = configuration.sniffer.enable,
                        options = triOptions,
                    ) { configuration.sniffer.enable = it; invalidate() }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.sniff_http_ports),
                        value = configuration.sniffer.sniff.http.ports,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.sniff.http.ports = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.sniff_http_override_destination),
                        value = configuration.sniffer.sniff.http.overrideDestination,
                        options = triOptions,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.sniff.http.overrideDestination = it; invalidate() }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.sniff_tls_ports),
                        value = configuration.sniffer.sniff.tls.ports,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.sniff.tls.ports = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.sniff_tls_override_destination),
                        value = configuration.sniffer.sniff.tls.overrideDestination,
                        options = triOptions,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.sniff.tls.overrideDestination = it; invalidate() }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.sniff_quic_ports),
                        value = configuration.sniffer.sniff.quic.ports,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.sniff.quic.ports = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.sniff_quic_override_destination),
                        value = configuration.sniffer.sniff.quic.overrideDestination,
                        options = triOptions,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.sniff.quic.overrideDestination = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.force_dns_mapping),
                        value = configuration.sniffer.forceDnsMapping,
                        options = triOptions,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.forceDnsMapping = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.parse_pure_ip),
                        value = configuration.sniffer.parsePureIp,
                        options = triOptions,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.parsePureIp = it; invalidate() }
                }
                row {
                    MaterialTriRow(
                        title = context.getString(R.string.override_destination),
                        value = configuration.sniffer.overrideDestination,
                        options = triOptions,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.overrideDestination = it; invalidate() }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.force_domain),
                        value = configuration.sniffer.forceDomain,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.forceDomain = it; invalidate() }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.skip_domain),
                        value = configuration.sniffer.skipDomain,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.skipDomain = it; invalidate() }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.skip_src_address),
                        value = configuration.sniffer.skipSrcAddress,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.skipSrcAddress = it; invalidate() }
                }
                row {
                    MaterialLinesRow(
                        title = context.getString(R.string.skip_dst_address),
                        value = configuration.sniffer.skipDstAddress,
                        enabled = snifferEnabled,
                    ) { configuration.sniffer.skipDstAddress = it; invalidate() }
                }
            }

            MaterialSection(context.getString(R.string.geox_files))

            MaterialGroup {
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.import_geoip_file),
                        summary = context.getString(R.string.press_to_import),
                        onClick = { onRequest(MetaFeatureSettingsDesign.Request.ImportGeoIp) },
                    )
                }
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.import_geosite_file),
                        summary = context.getString(R.string.press_to_import),
                        onClick = { onRequest(MetaFeatureSettingsDesign.Request.ImportGeoSite) },
                    )
                }
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.import_country_file),
                        summary = context.getString(R.string.press_to_import),
                        onClick = { onRequest(MetaFeatureSettingsDesign.Request.ImportCountry) },
                    )
                }
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.import_asn_file),
                        summary = context.getString(R.string.press_to_import),
                        onClick = { onRequest(MetaFeatureSettingsDesign.Request.ImportASN) },
                    )
                }
            }

            MaterialBottomSpacer()
        }
    }

    ageHelperHybrid?.let { hybrid ->
        MaterialAgeKeyDialog(
            hybrid = hybrid,
            onDismiss = { onEditAgeHelper(null) },
            onCopy = onCopy,
        )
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

/** 三态行：不修改 / 开 / 关。 */
@Composable
private fun MaterialTriRow(
    title: String,
    value: Boolean?,
    options: List<String>,
    enabled: Boolean = true,
    onChange: (Boolean?) -> Unit,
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
        onSelect = { index ->
            onChange(
                when (index) {
                    1 -> true
                    2 -> false
                    else -> null
                }
            )
        },
    )
}

/** 列表行：逗号分隔编辑。 */
@Composable
private fun MaterialLinesRow(
    title: String,
    value: List<String>?,
    enabled: Boolean = true,
    onChange: (List<String>?) -> Unit,
) {
    var editing by remember { mutableStateOf(false) }
    val summary = if (value.isNullOrEmpty()) {
        "—"
    } else {
        value.take(3).joinToString(", ") + if (value.size > 3) "…" else ""
    }

    MaterialValueRow(
        title = title,
        value = summary,
        enabled = enabled,
        onClick = { editing = true },
    )

    if (editing) {
        MaterialInputDialog(
            title = title,
            initial = value?.joinToString(",") ?: "",
            hint = "逗号分隔",
            onDismiss = { editing = false },
            onConfirm = { text ->
                val lines = text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                onChange(lines.ifEmpty { null })
                editing = false
            },
        )
    }
}

/** age 密钥生成弹窗。 */
@Composable
private fun MaterialAgeKeyDialog(
    hybrid: Boolean,
    onDismiss: () -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val context = LocalContext.current
    var secret by remember(hybrid) { mutableStateOf("") }
    var public by remember(hybrid) { mutableStateOf("") }

    MaterialAppTheme(dark = context.isCouiDarkTheme()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    context.getString(
                        if (hybrid) {
                            R.string.age_key_type_hybrid
                        } else {
                            R.string.age_key_type_x25519
                        }
                    )
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = secret,
                        onValueChange = { secret = it },
                        label = { Text(context.getString(R.string.age_secret_key)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = public,
                        onValueChange = { public = it },
                        label = { Text(context.getString(R.string.age_public_key)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = {
                                val pair = if (hybrid) {
                                    Clash.genHybridKeyPair()
                                } else {
                                    Clash.genX25519KeyPair()
                                }
                                secret = pair.secretKey
                                public = pair.publicKey
                            }
                            ) { Text(context.getString(R.string.age_key_generate)) }
                        TextButton(
                            onClick = {
                                public = Clash.toPublicKeys(secret).firstOrNull() ?: ""
                            }
                        ) { Text(context.getString(R.string.age_key_to_public)) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = {
                                onCopy("age_secret_key", secret)
                            }
                        ) {
                            Text(
                                context.getString(R.string.age_key_copy) + " " +
                                    context.getString(R.string.age_secret_key),
                            )
                        }
                        TextButton(
                            onClick = {
                                onCopy("age_public_key", public)
                            }
                        ) {
                            Text(
                                context.getString(R.string.age_key_copy) + " " +
                                    context.getString(R.string.age_public_key),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(context.getString(R.string.close))
                }
            },
        )
    }
}
