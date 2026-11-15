package com.github.kr328.clash

import com.github.kr328.clash.design.MiuixSettingsDesign
import kotlinx.coroutines.isActive
import kotlinx.coroutines.selects.select

class MiuixSettingsActivity : BaseActivity<MiuixSettingsDesign>() {
    override suspend fun main() {
        val design = MiuixSettingsDesign(this, uiStore)

        setContentDesign(design)

        while (isActive) {
            select<Unit> {
                design.requests.onReceive {
                    when (it) {
                        MiuixSettingsDesign.Request.Changed -> Unit
                    }
                }
            }
        }
    }
}
