package com.github.kr328.clash

import android.content.Intent
import android.net.Uri
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.design.AboutDesign
import kotlinx.coroutines.isActive
import kotlinx.coroutines.selects.select

class AboutActivity : BaseActivity<AboutDesign>() {
    override suspend fun main() {
        val design = AboutDesign(this, queryAppVersionName())

        setContentDesign(design)

        while (isActive) {
            select<Unit> {
                design.requests.onReceive {
                    when (it) {
                        is AboutDesign.Request.OpenLink -> {
                            runCatching {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it.url)))
                            }
                        }
                    }
                }
            }
        }
    }

    private fun queryAppVersionName(): String? = runCatching {
        packageManager.getPackageInfo(packageName, 0).versionName
    }.getOrNull()
}
