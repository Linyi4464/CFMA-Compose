package com.github.kr328.clash.design.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import android.content.Context
import android.util.TypedValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.R
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

/** COUI 页面骨架：页面底色、系统栏留白、返回按钮与标题。 */
@Composable
fun CouiPage(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    CouiTheme(darkTheme = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .systemBarsPadding()
                .padding(horizontal = CouiPageDefaults.horizontalMargin)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_baseline_arrow_back),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.title),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(Modifier.width(8.dp))
                }

                Text(
                    text = title,
                    kind = CouiTextKind.TopBar,
                    color = colors.title
                )
            }

            content()
        }
    }
}

/** 跟随 Activity 主题（应用内深色模式），而不是只看系统 uiMode。 */
fun Context.isCouiDarkTheme(): Boolean {
    val typed = TypedValue()
    val light = theme.resolveAttribute(android.R.attr.isLightTheme, typed, true) && typed.data != 0
    return !light
}
