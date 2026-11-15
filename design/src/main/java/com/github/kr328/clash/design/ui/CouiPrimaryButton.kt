package com.github.kr328.clash.design.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.motion.rememberCouiPressMotion
import com.itos.coui.theme.CouiTheme

/**
 * 主操作按钮：复用 COUI 的圆角、按压与反馈动效。
 * 说明：COUI 未提供通用 Button 组件（只有弹窗/顶栏/芯片/悬浮球按钮），
 * 因此这里用官方 shape + pressMotion + buttonFeedback 组合出等效控件。
 */
@Composable
fun CouiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Int? = null,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
) {
    val colors = CouiPageDefaults.themeColors()
    val dark = CouiTheme.isDark
    val source = remember { MutableInteractionSource() }
    val press = rememberCouiPressMotion()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(CouiPageDefaults.shape)
            .background(colors.accent)
            .graphicsLayer {
                scaleX = press.scale.value
                scaleY = press.scale.value
            }
            .couiPressMotion(press, enabled)
            .couiButtonFeedback(dark = dark, interactionSource = source, enabled = enabled)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            androidx.compose.foundation.Image(
                painter = painterResource(icon),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(iconSize),
            )
            Spacer(Modifier.width(8.dp))
        }

        BasicText(
            text = text,
            style = TextStyle(
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
            ),
        )
    }
}
