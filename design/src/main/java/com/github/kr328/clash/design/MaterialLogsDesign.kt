package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.model.LogFile
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialConfirmDialog
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialRowDivider
import com.github.kr328.clash.design.ui.MaterialValueRow
import com.github.kr328.clash.design.ui.isCouiDarkTheme

/** Material You 版本的「日志」。 */
@Composable
internal fun MaterialLogsScreen(
    logs: List<LogFile>,
    deletePrompt: Boolean,
    onBack: () -> Unit,
    onStartLogcat: () -> Unit,
    onDeleteAll: () -> Unit,
    onOpen: (LogFile) -> Unit,
    onDeleteAnswer: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    MaterialPageScaffold(
        title = context.getString(R.string.logs),
        dark = dark,
        onBack = onBack,
        actions = {
            IconButton(onClick = onStartLogcat) {
                Icon(
                    painter = painterResource(R.drawable.ic_baseline_assignment),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onDeleteAll) {
                Icon(
                    painter = painterResource(R.drawable.ic_baseline_clear_all),
                    contentDescription = null,
                )
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            if (logs.isEmpty()) {
                Text(
                    text = context.getString(R.string.proxy_empty_tips),
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                com.github.kr328.clash.design.ui.MaterialSection(
                    context.getString(R.string.logs)
                )
                MaterialGroup {
                    logs.forEachIndexed { index, file ->
                        if (index > 0) MaterialRowDivider()
                        MaterialValueRow(
                            title = file.fileName,
                            summary = file.date.toString(),
                            onClick = { onOpen(file) },
                        )
                    }
                }
            }

            MaterialBottomSpacer()
        }
    }

    if (deletePrompt) {
        MaterialConfirmDialog(
            title = context.getString(R.string.delete_all_logs),
            message = context.getString(R.string.delete_all_logs_warn),
            onConfirm = { onDeleteAnswer(true) },
            onDismiss = { onDeleteAnswer(false) },
        )
    }
}
