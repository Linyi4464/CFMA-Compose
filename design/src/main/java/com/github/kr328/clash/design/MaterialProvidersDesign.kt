package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.ui.MaterialActionRow
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialRowDivider
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.isCouiDarkTheme

/** Material You 版本的「提供者」。 */
@Composable
internal fun MaterialProvidersScreen(
    rows: List<ProvidersDesign.Row>,
    onBack: () -> Unit,
    onUpdate: (ProvidersDesign.Row) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    MaterialPageScaffold(
        title = context.getString(R.string.providers),
        dark = dark,
        onBack = onBack,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            if (rows.isEmpty()) {
                Text(
                    text = context.getString(R.string.proxy_empty_tips),
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                MaterialSection(context.getString(R.string.providers))
                MaterialGroup {
                    rows.forEachIndexed { index, row ->
                        if (index > 0) MaterialRowDivider()
                        MaterialActionRow(
                            title = row.provider.name,
                            icon = R.drawable.ic_baseline_sync,
                            summary = if (row.updating) {
                                "更新中…"
                            } else {
                                android.text.format.DateUtils.getRelativeTimeSpanString(
                                    row.updatedAt
                                ).toString()
                            },
                            enabled = !row.updating,
                            onClick = { onUpdate(row) },
                        )
                    }
                }
            }

            MaterialBottomSpacer()
        }
    }
}
