package com.github.kr328.clash.design.ui

import androidx.compose.runtime.Composable
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.theme.CouiTheme

/** 主操作按钮：强调色底 + 白色文字。 */
@Composable
fun couiPrimaryAction(text: String, onClick: () -> Unit): CouiDialogAction =
    CouiDialogAction(
        text = text,
        onClick = onClick,
        style = CouiDialogActionStyle.Primary,
        colors = CouiDialogDefaults.primaryActionColors(CouiTheme.colorScheme.accent),
    )

/** 次要操作按钮：使用默认 Secondary 样式。 */
@Composable
fun couiSecondaryAction(text: String, onClick: () -> Unit): CouiDialogAction =
    CouiDialogAction(text = text, onClick = onClick)
