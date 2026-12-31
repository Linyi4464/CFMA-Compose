package com.github.kr328.clash.design.util

import android.content.Context
import com.github.kr328.clash.design.store.UiStore
import java.io.File

/**
 * 诊断日志功能里的 UI 事件轨迹。只有用户打开「诊断日志」时才写入，
 * 与 MainApplication 的 boot/crash/import 日志放在同一目录。
 */
object DiagnosticTrace {
    fun append(context: Context, message: String) {
        runCatching {
            if (!UiStore(context).diagnosticLogs) return

            val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "logs")
                .apply { mkdirs() }
            val file = File(dir, "ui-trace.txt")
            if (file.length() > 2L * 1024 * 1024) {
                file.writeText("")
            }
            file.appendText("${System.currentTimeMillis()} $message\n")
        }
    }
}
