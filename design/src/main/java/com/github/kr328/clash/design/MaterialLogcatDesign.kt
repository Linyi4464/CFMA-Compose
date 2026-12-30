package com.github.kr328.clash.design

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.model.LogMessage
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialTopBarIconButton
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import java.text.SimpleDateFormat

/** Material You 版本的「Logcat」。 */
@Composable
internal fun MaterialLogcatScreen(
    messages: List<LogMessage>,
    streaming: Boolean,
    timeFormat: SimpleDateFormat,
    onCopy: (String) -> Unit,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onStop: () -> Unit,
    onExport: () -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val listState = rememberLazyListState()

    // 流式输出时自动跟到最新一条
    LaunchedEffect(messages.size, streaming) {
        if (streaming && messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    MaterialPageScaffold(
        title = context.getString(R.string.logcat),
        dark = dark,
        onBack = onBack,
        actions = {
            if (streaming) {
                MaterialTopBarIconButton(
                    icon = R.drawable.ic_baseline_stop,
                    contentDescription = context.getString(R.string.stop),
                    onClick = onStop,
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            MaterialTopBarIconButton(
                icon = R.drawable.ic_baseline_delete,
                contentDescription = context.getString(R.string.delete),
                onClick = onDelete,
            )
            MaterialTopBarIconButton(
                icon = R.drawable.ic_baseline_publish,
                contentDescription = context.getString(R.string.export),
                onClick = onExport,
            )
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(messages) { message ->
                Card(
                    Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onCopy(message.message) }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${timeFormat.format(message.time)}  ${message.level.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LogLevelColor(message.level),
                        )
                        Text(
                            text = message.message,
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogLevelColor(level: LogMessage.Level): Color = when (level) {
    LogMessage.Level.Error -> MaterialTheme.colorScheme.error
    LogMessage.Level.Warning -> MaterialTheme.colorScheme.tertiary
    LogMessage.Level.Info -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
