package com.github.kr328.clash.design.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.R
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Item
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

/** 菜单型选择行：点击行后在该行位置弹出 COUI 菜单。 */
@Composable
fun <T> CouiMenuSelectRow(
    title: String,
    summary: String,
    icon: Int? = null,
    items: List<CouiMenuItem<T>>,
    enabled: Boolean = true,
    onSelect: (T) -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()

    Box {
        Item(
            modifier = Modifier.couiMenuAnchor(anchor),
            icon = icon?.let { res ->
                {
                    Image(
                        painter = painterResource(res),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.accent),
                        modifier = Modifier.size(CouiPageDefaults.iconSize),
                    )
                }
            },
            summary = { Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.summary) },
            trailing = {
                Image(
                    painter = painterResource(R.drawable.ic_coui_chevron),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                    modifier = Modifier.size(18.dp),
                )
            },
            enabled = enabled,
            onClick = { anchor.open { expanded = true } },
        ) {
            Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
        }

        Menu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = items,
            onItemClick = { item ->
                expanded = false
                onSelect(item.value)
            },
            anchor = anchor,
        )
    }
}

/** 一般操作菜单行（用于行尾「更多」等触发点）。 */
@Composable
fun <T> CouiMenuTrigger(
    items: List<CouiMenuItem<T>>,
    onSelect: (T) -> Unit,
    content: @Composable (open: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()

    Box {
        Box(Modifier.couiMenuAnchor(anchor)) {
            content { anchor.open { expanded = true } }
        }

        Menu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = items,
            onItemClick = { item ->
                expanded = false
                onSelect(item.value)
            },
            anchor = anchor,
        )
    }
}
