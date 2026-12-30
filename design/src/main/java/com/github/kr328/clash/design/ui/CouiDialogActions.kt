package com.github.kr328.clash.design.ui

import androidx.compose.runtime.Composable
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiDialogMaterial
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.theme.CouiTheme

/** 主操作按钮：强调色底 + 白色文字。 */
@Composable
fun couiPrimaryAction(text: String, onClick: () -> Unit): CouiDialogAction =
    CouiDialogAction(
        text = text,
        onClick = onClick,
        style = CouiDialogActionStyle.Primary,
    )

/** 次要操作按钮：使用默认 Secondary 样式。 */
@Composable
fun couiSecondaryAction(text: String, onClick: () -> Unit): CouiDialogAction =
    CouiDialogAction(text = text, onClick = onClick)

/**
 * 弹窗材质与窗口背景源。不包含弹窗自身的窗口源由根部 ProvideCouiMenuBackdrop 提供，
 * 必须传给 Dialog / InputDialog / LoadingDialog 才会启用新版的窗口模糊材质。
 */
data class CouiDialogWindow(
    val material: CouiDialogMaterial?,
    val backdrop: CouiBackdrop?,
)

@Composable
fun rememberCouiDialogWindow(): CouiDialogWindow {
    val backdrop = rememberCouiWindowBackdrop()
    val material = if (backdrop != null && CouiDialogDefaults.isMaterialSupported()) {
        CouiDialogDefaults.material(CouiTheme.isDark)
    } else {
        null
    }
    return CouiDialogWindow(material = material, backdrop = backdrop)
}
