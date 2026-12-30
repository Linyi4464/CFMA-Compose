package com.github.kr328.clash.design

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.design.ui.MiuixCircleIconButton
import com.github.kr328.clash.design.ui.MiuixConfirmDialog
import com.github.kr328.clash.design.ui.MiuixSecondaryTopBar
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.rememberMiuixCollapsed
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** Meta 鐗规€ц缃殑 miuix 鐗堟湰銆?*/
@Composable
internal fun MiuixMetaFeatureScreen(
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
    val scroll = rememberScrollState()

    MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.meta_features),
            onBack = onBack,
            actions = {
                MiuixCircleIconButton(
                    onClick = onReset,
                    tint = MiuixTheme.colorScheme.primary,
                    iconRes = R.drawable.ic_baseline_restore,
                )
            },
            dialogs = { backdrop ->
                ageHelperHybrid?.let { hybrid ->
                    MiuixAgeKeyDialog(
                        hybrid = hybrid,
                        backdrop = backdrop,
                        onDismiss = { onEditAgeHelper(null) },
                        onCopy = onCopy,
                    )
                }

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
                SmallTitle(text = context.getString(R.string.age_key_category))

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixClickRow(
                        title = context.getString(R.string.age_key_type_x25519),
                        summary = context.getString(R.string.age_key_generate_summary),
                    ) { onEditAgeHelper(false) }
                    MiuixClickRow(
                        title = context.getString(R.string.age_key_type_hybrid),
                        summary = context.getString(R.string.age_key_generate_summary),
                    ) { onEditAgeHelper(true) }
                }

                SmallTitle(text = context.getString(R.string.settings))

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixTriRow(
                        title = context.getString(R.string.unified_delay),
                        value = configuration.unifiedDelay,
                        backdrop = backdrop,
                    ) {
                        configuration.unifiedDelay = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.geodata_mode),
                        value = configuration.geodataMode,
                        backdrop = backdrop,
                    ) {
                        configuration.geodataMode = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.tcp_concurrent),
                        value = configuration.tcpConcurrent,
                        backdrop = backdrop,
                    ) {
                        configuration.tcpConcurrent = it
                        invalidate()
                    }
                    MiuixEnumRow(
                        title = context.getString(R.string.find_process_mode),
                        items = listOf(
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
                        backdrop = backdrop,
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

                SmallTitle(text = context.getString(R.string.sniffer_setting))

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixTriRow(
                        title = context.getString(R.string.strategy),
                        value = configuration.sniffer.enable,
                        backdrop = backdrop,
                    ) {
                        configuration.sniffer.enable = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        title = context.getString(R.string.sniff_http_ports),
                        value = configuration.sniffer.sniff.http.ports,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.http.ports = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.sniff_http_override_destination),
                        value = configuration.sniffer.sniff.http.overrideDestination,
                        enabled = snifferEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.sniffer.sniff.http.overrideDestination = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        title = context.getString(R.string.sniff_tls_ports),
                        value = configuration.sniffer.sniff.tls.ports,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.tls.ports = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.sniff_tls_override_destination),
                        value = configuration.sniffer.sniff.tls.overrideDestination,
                        enabled = snifferEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.sniffer.sniff.tls.overrideDestination = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        title = context.getString(R.string.sniff_quic_ports),
                        value = configuration.sniffer.sniff.quic.ports,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.sniff.quic.ports = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.sniff_quic_override_destination),
                        value = configuration.sniffer.sniff.quic.overrideDestination,
                        enabled = snifferEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.sniffer.sniff.quic.overrideDestination = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.force_dns_mapping),
                        value = configuration.sniffer.forceDnsMapping,
                        enabled = snifferEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.sniffer.forceDnsMapping = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.parse_pure_ip),
                        value = configuration.sniffer.parsePureIp,
                        enabled = snifferEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.sniffer.parsePureIp = it
                        invalidate()
                    }
                    MiuixTriRow(
                        title = context.getString(R.string.override_destination),
                        value = configuration.sniffer.overrideDestination,
                        enabled = snifferEnabled,
                        backdrop = backdrop,
                    ) {
                        configuration.sniffer.overrideDestination = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        title = context.getString(R.string.force_domain),
                        value = configuration.sniffer.forceDomain,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.forceDomain = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        title = context.getString(R.string.skip_domain),
                        value = configuration.sniffer.skipDomain,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.skipDomain = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        title = context.getString(R.string.skip_src_address),
                        value = configuration.sniffer.skipSrcAddress,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.skipSrcAddress = it
                        invalidate()
                    }
                    MiuixLinesRow(
                        title = context.getString(R.string.skip_dst_address),
                        value = configuration.sniffer.skipDstAddress,
                        enabled = snifferEnabled,
                    ) {
                        configuration.sniffer.skipDstAddress = it
                        invalidate()
                    }
                }

                SmallTitle(text = context.getString(R.string.geox_files))

                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    MiuixClickRow(
                        title = context.getString(R.string.import_geoip_file),
                        summary = context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportGeoIp) }
                    MiuixClickRow(
                        title = context.getString(R.string.import_geosite_file),
                        summary = context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportGeoSite) }
                    MiuixClickRow(
                        title = context.getString(R.string.import_country_file),
                        summary = context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportCountry) }
                    MiuixClickRow(
                        title = context.getString(R.string.import_asn_file),
                        summary = context.getString(R.string.press_to_import),
                    ) { onRequest(MetaFeatureSettingsDesign.Request.ImportASN) }
                }
            }
        }
    }
}

/** 鐐瑰嚮鍚庤烦杞殑琛屻€?*/
@Composable
internal fun MiuixClickRow(
    title: String,
    summary: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    top.yukonga.miuix.kmp.preference.ArrowPreference(
        title = title,
        summary = summary,
        onClick = onClick,
        enabled = enabled,
    )
}


/** age key generator dialog (miuix glass style). */
@Composable
private fun MiuixAgeKeyDialog(
    hybrid: Boolean,
    backdrop: Backdrop?,
    onDismiss: () -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val context = LocalContext.current
    val secretState = rememberTextFieldState()
    val publicState = rememberTextFieldState()

    top.yukonga.miuix.kmp.glass.GlassDialog(
        show = true,
        onDismissRequest = onDismiss,
        backdrop = backdrop,
        title = context.getString(
            if (hybrid) R.string.age_key_type_hybrid else R.string.age_key_type_x25519
        ),
    ) {
        Column(Modifier.fillMaxWidth()) {
            top.yukonga.miuix.kmp.glass.GlassTextField(
                state = secretState,
                modifier = Modifier.fillMaxWidth(),
                label = context.getString(R.string.age_secret_key),
                useLabelAsPlaceholder = true,
                lineLimits = androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine,
            )

            Spacer(Modifier.height(8.dp))

            top.yukonga.miuix.kmp.glass.GlassTextField(
                state = publicState,
                modifier = Modifier.fillMaxWidth(),
                label = context.getString(R.string.age_public_key),
                useLabelAsPlaceholder = true,
                lineLimits = androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine,
            )

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                top.yukonga.miuix.kmp.glass.GlassDialogButton(
                    onClick = {
                        val pair = if (hybrid) {
                            Clash.genHybridKeyPair()
                        } else {
                            Clash.genX25519KeyPair()
                        }
                        secretState.setTextAndPlaceCursorAtEnd(pair.secretKey)
                        publicState.setTextAndPlaceCursorAtEnd(pair.publicKey)
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = context.getString(R.string.age_key_generate),
                        style = MiuixTheme.textStyles.button,
                    )
                }
                top.yukonga.miuix.kmp.glass.GlassDialogButton(
                    onClick = {
                        val public = Clash.toPublicKeys(secretState.text.toString())
                            .firstOrNull()
                            ?: ""
                        publicState.setTextAndPlaceCursorAtEnd(public)
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = context.getString(R.string.age_key_to_public),
                        style = MiuixTheme.textStyles.button,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            top.yukonga.miuix.kmp.glass.GlassDialogButton(
                onClick = { onCopy("age_secret_key", secretState.text.toString()) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = context.getString(R.string.age_key_copy) + " " +
                        context.getString(R.string.age_secret_key),
                    style = MiuixTheme.textStyles.button,
                )
            }

            Spacer(Modifier.height(8.dp))

            top.yukonga.miuix.kmp.glass.GlassDialogButton(
                onClick = { onCopy("age_public_key", publicState.text.toString()) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = context.getString(R.string.age_key_copy) + " " +
                        context.getString(R.string.age_public_key),
                    style = MiuixTheme.textStyles.button,
                )
            }

            Spacer(Modifier.height(12.dp))

            top.yukonga.miuix.kmp.glass.GlassDialogButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                role = top.yukonga.miuix.kmp.glass.GlassDialogButtonRole.Primary,
            ) {
                Text(
                    text = context.getString(R.string.close),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}