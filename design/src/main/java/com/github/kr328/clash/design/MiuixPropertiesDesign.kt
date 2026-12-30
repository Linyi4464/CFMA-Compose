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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.design.ui.MiuixConfirmDialog
import com.github.kr328.clash.design.ui.MiuixInputDialog
import com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.Validator
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import java.util.concurrent.TimeUnit

/** 属性编辑请求（miuix 版使用的数据载体）。 */
internal data class MiuixEditRequest(
    val title: String,
    val hint: String,
    val errorText: String,
    val initial: String,
    val validator: Validator,
    val apply: (String) -> Unit,
)

/** 配置属性页的 miuix 版本。 */
@Composable
internal fun MiuixPropertiesScreen(
    profile: Profile,
    processing: Boolean,
    progressText: String?,
    editRequest: MiuixEditRequest?,
    exitPrompt: Boolean,
    onBack: () -> Unit,
    onCommit: () -> Unit,
    onBrowse: () -> Unit,
    onEditName: () -> Unit,
    onEditUrl: () -> Unit,
    onEditInterval: () -> Unit,
    onEditAgeKey: () -> Unit,
    onEditApply: (MiuixEditRequest, String) -> Unit,
    onEditDismiss: () -> Unit,
    onExitAnswer: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = rememberScrollState()

    MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        MiuixSecondaryPageScaffold(
            title = context.getString(R.string.properties),
            onBack = onBack,
            dialogs = { _ ->
                editRequest?.let { request ->
                    MiuixInputDialog(
                        title = request.title,
                        initial = request.initial,
                        hint = request.hint,
                        error = null,
                        validator = { value ->
                            if (request.validator(value)) null else request.errorText
                        },
                        onDismiss = onEditDismiss,
                        onConfirm = { onEditApply(request, it) },
                    )
                }

                if (exitPrompt) {
                    MiuixConfirmDialog(
                        title = context.getString(R.string.exit_without_save),
                        message = context.getString(R.string.exit_without_save_warning),
                        onConfirm = { onExitAnswer(true) },
                        onDismiss = { onExitAnswer(false) },
                    )
                }
            },
        ) { _, padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 32.dp)
            ) {
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    cornerRadius = 20.dp,
                ) {
                    ArrowPreference(
                        title = context.getString(R.string.name),
                        summary = profile.name.ifBlank { "—" },
                        onClick = onEditName,
                    )

                    if (profile.type != Profile.Type.External) {
                        ArrowPreference(
                            title = context.getString(R.string.url),
                            summary = profile.source.ifBlank { "—" },
                            onClick = onEditUrl,
                        )
                    }

                    if (profile.type == Profile.Type.Url) {
                        val minutes = TimeUnit.MILLISECONDS.toMinutes(profile.interval)
                        ArrowPreference(
                            title = context.getString(R.string.auto_update),
                            summary = if (minutes == 0L) {
                                context.getString(R.string.disabled)
                            } else {
                                context.getString(R.string.format_minutes, minutes)
                            },
                            onClick = onEditInterval,
                        )
                    }

                    ArrowPreference(
                        title = context.getString(R.string.age_secret_key),
                        summary = if (profile.ageSecretKey.isNullOrBlank()) "—" else "••••",
                        onClick = onEditAgeKey,
                    )
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onCommit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = top.yukonga.miuix.kmp.basic.ButtonDefaults.buttonColors(
                        color = MiuixTheme.colorScheme.primary,
                        contentColor = MiuixTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(text = context.getString(R.string.ok))
                }

                if (profile.type == Profile.Type.File) {
                    SmallTitle(text = context.getString(R.string.file_name))

                    Card(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                    ) {
                        ArrowPreference(
                            title = context.getString(R.string.browse_file),
                            onClick = onBrowse,
                        )
                    }
                }
            }

            if (processing) {
                com.github.kr328.clash.design.ui.MiuixLoadingDialog(
                    message = progressText ?: context.getString(R.string.initializing),
                )
            }
        }
    }
}
