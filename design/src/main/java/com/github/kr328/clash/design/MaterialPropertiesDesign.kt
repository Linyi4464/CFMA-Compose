package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialConfirmDialog
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialInputDialog
import com.github.kr328.clash.design.ui.MaterialLoadingDialog
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.MaterialValueRow
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.Validator
import com.github.kr328.clash.service.model.Profile
import java.util.concurrent.TimeUnit

/** 属性编辑请求（Material You 版的数据载体）。 */
internal data class MaterialEditRequest(
    val title: String,
    val hint: String,
    val errorText: String,
    val initial: String,
    val validator: Validator,
    val apply: (String) -> Unit,
)

/** Material You 版本的「配置属性」。 */
@Composable
internal fun MaterialPropertiesScreen(
    profile: Profile,
    processing: Boolean,
    progressText: String?,
    editRequest: MaterialEditRequest?,
    exitPrompt: Boolean,
    onBack: () -> Unit,
    onCommit: () -> Unit,
    onBrowse: () -> Unit,
    onEditName: () -> Unit,
    onEditUrl: () -> Unit,
    onEditInterval: () -> Unit,
    onEditAgeKey: () -> Unit,
    onEditApply: (MaterialEditRequest, String) -> Unit,
    onEditDismiss: () -> Unit,
    onExitAnswer: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    MaterialPageScaffold(
        title = context.getString(R.string.properties),
        dark = dark,
        onBack = onBack,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            MaterialSection(context.getString(R.string.properties))

            MaterialGroup {
                row {
                    MaterialValueRow(
                        title = context.getString(R.string.name),
                        value = profile.name.ifBlank { "—" },
                        onClick = onEditName,
                    )
                }

                if (profile.type != Profile.Type.External) {
                    row {
                        MaterialValueRow(
                            title = context.getString(R.string.url),
                            value = profile.source.ifBlank { "—" },
                            onClick = onEditUrl,
                        )
                    }
                }

                if (profile.type == Profile.Type.Url) {
                    val minutes = TimeUnit.MILLISECONDS.toMinutes(profile.interval)
                    row {
                        MaterialValueRow(
                            title = context.getString(R.string.auto_update),
                            value = if (minutes == 0L) {
                                context.getString(R.string.disabled)
                            } else {
                                context.getString(R.string.format_minutes, minutes)
                            },
                            onClick = onEditInterval,
                        )
                    }
                }

                row {
                    MaterialValueRow(
                        title = context.getString(R.string.age_secret_key),
                        value = if (profile.ageSecretKey.isNullOrBlank()) "—" else "••••",
                        onClick = onEditAgeKey,
                    )
                }
            }

            Button(
                onClick = onCommit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(context.getString(R.string.ok))
            }

            if (profile.type == Profile.Type.File) {
                MaterialSection(context.getString(R.string.file_name))

                MaterialGroup {
                    row {
                        MaterialValueRow(
                            title = context.getString(R.string.browse_file),
                            onClick = onBrowse,
                        )
                    }
                }
            }

            MaterialBottomSpacer()
        }
    }

    if (processing) {
        MaterialLoadingDialog(progressText ?: context.getString(R.string.initializing))
    }

    editRequest?.let { request ->
        MaterialInputDialog(
            title = request.title,
            initial = request.initial,
            hint = request.hint,
            errorText = request.errorText,
            validator = request.validator,
            onDismiss = onEditDismiss,
            onConfirm = { onEditApply(request, it) },
        )
    }

    if (exitPrompt) {
        MaterialConfirmDialog(
            title = context.getString(R.string.exit_without_save),
            message = context.getString(R.string.exit_without_save_warning),
            onConfirm = { onExitAnswer(true) },
            onDismiss = { onExitAnswer(false) },
        )
    }
}
