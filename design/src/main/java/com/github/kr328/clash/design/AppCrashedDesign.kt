package com.github.kr328.clash.design

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

class AppCrashedDesign(context: Context) : Design<Unit>(context) {
    private var logs by mutableStateOf("")

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            CrashedScreen(logs)
        }
    }

    override val root: View
        get() = content

    fun setAppLogs(logs: String) {
        this.logs = logs
    }
}

@Composable
private fun CrashedScreen(logs: String) {
    val context = LocalContext.current

    CouiTheme(darkTheme = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()

        Column(
            Modifier
                .fillMaxSize()
                .background(colors.background).systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CouiPageDefaults.horizontalMargin, vertical = 16.dp)
        ) {
            Text(
                text = context.getString(R.string.application_crashed),
                kind = CouiTextKind.TopBar,
                color = colors.title,
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = context.getString(R.string.application_broken_tips),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary,
            )

            Spacer(Modifier.height(16.dp))

            BasicText(
                text = logs,
                style = TextStyle(
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    color = colors.summary,
                ),
            )
        }
    }
}
