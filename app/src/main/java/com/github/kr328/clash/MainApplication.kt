package com.github.kr328.clash

import android.app.Application
import android.content.Context
import com.github.kr328.clash.common.Global
import com.github.kr328.clash.common.compat.currentProcessName
import com.github.kr328.clash.common.log.Log
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.service.util.sendServiceRecreated
import com.github.kr328.clash.util.clashDir
import java.io.File
import java.io.FileOutputStream

@Suppress("unused")
class MainApplication : Application() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)

        installCrashLogger()
        writeBootMarker()

        Global.init(this)
    }

    override fun onCreate() {
        super.onCreate()

        val processName = currentProcessName
        extractGeoFiles()

        Log.d("Process $processName started")

        if (processName == packageName) {
            Remote.launch()
        } else {
            sendServiceRecreated()
        }
    }

    private fun extractGeoFiles() {
        clashDir.mkdirs()

        val updateDate = packageManager.getPackageInfo(packageName, 0).lastUpdateTime
        val geoipFile = File(clashDir, "geoip.metadb")
        if (geoipFile.exists() && geoipFile.lastModified() < updateDate) {
            geoipFile.delete()
        }
        if (!geoipFile.exists()) {
            FileOutputStream(geoipFile).use {
                assets.open("geoip.metadb").copyTo(it)
            }
        }

        val geositeFile = File(clashDir, "geosite.dat")
        if (geositeFile.exists() && geositeFile.lastModified() < updateDate) {
            geositeFile.delete()
        }
        if (!geositeFile.exists()) {
            FileOutputStream(geositeFile).use {
                assets.open("geosite.dat").copyTo(it)
            }
        }

        val asnFile = File(clashDir, "ASN.mmdb")
        if (asnFile.exists() && asnFile.lastModified() < updateDate) {
            asnFile.delete()
        }
        if (!asnFile.exists()) {
            FileOutputStream(asnFile).use {
                assets.open("ASN.mmdb").copyTo(it)
            }
        }

        val bundleMRSFile = File(clashDir, "BundleMRS.7z")
        if (bundleMRSFile.exists() && bundleMRSFile.lastModified() < updateDate) {
            bundleMRSFile.delete()
        }
        if (!bundleMRSFile.exists()) {
            FileOutputStream(bundleMRSFile).use {
                assets.open("BundleMRS.7z").copyTo(it)
            }
        }
    }

    fun finalize() {
        Global.destroy()
    }

    private fun diagnosticsEnabled(): Boolean = runCatching {
        com.github.kr328.clash.design.store.UiStore(this).diagnosticLogs
    }.getOrDefault(false)

    private fun diagnosticsDir(): File =
        File(getExternalFilesDir(null) ?: filesDir, "logs").apply { mkdirs() }

    private fun writeDiagnostic(name: String, content: String) {
        if (!diagnosticsEnabled()) return
        runCatching {
            File(diagnosticsDir(), name).writeText(content)
        }
    }

    private fun installCrashLogger() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val text = android.util.Log.getStackTraceString(throwable)
            android.util.Log.e("ClashMetaForAndroid", "uncaught in " + thread.name, throwable)
            runCatching {
                File(diagnosticsDir(), "crash-last.txt").writeText(text)
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    private fun writeBootMarker() {
        if (!diagnosticsEnabled()) return
        try {
            val file = File(filesDir, "boot.txt")
            val builder = StringBuilder()
            builder.append("boot ").append(System.currentTimeMillis())
                .append(" sdk=").append(android.os.Build.VERSION.SDK_INT)
                .append(" proc=").append(currentProcessName).append('\n')

            // 上一次进程是怎么死的（Java 崩溃 / native 崩溃 / 被系统杀），下次启动时才能读到
            try {
                val am = getSystemService(android.app.ActivityManager::class.java)
                am.getHistoricalProcessExitReasons(packageName, 0, 5).forEach { info ->
                    builder.append("exit reason=").append(info.reason)
                        .append(" status=").append(info.status)
                        .append(" at=").append(info.timestamp)
                        .append(" proc=").append(info.processName ?: "?")
                        .append(" desc=").append(info.description ?: "")
                        .append('\n')

                    try {
                        info.traceInputStream?.use { stream ->
                            val bytes = stream.readBytes().take(512 * 1024).toByteArray()
                            if (bytes.isNotEmpty()) {
                                // tombstone 是二进制，按 base64 落盘，避免编码损坏
                                writeDiagnostic(
                                    "tombstone.txt",
                                    android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                                )
                                builder.append("--- trace base64 bytes=")
                                    .append(bytes.size).append(" ---\n")
                                builder.append(String(bytes, Charsets.ISO_8859_1))
                                builder.append("\n--- end trace ---\n")
                            }
                        }
                    } catch (_: Throwable) {
                    }
                }
            } catch (_: Throwable) {
            }

            file.appendText(builder.toString())
            writeDiagnostic("boot.txt", builder.toString())

            val trace = File(filesDir, "import-trace.txt")
            if (trace.exists()) {
                writeDiagnostic("import-trace.txt", trace.readText())
                trace.delete()
            }
        } catch (_: Throwable) {
        }
    }

    private fun exportToDownloads(name: String, content: String) {
        try {
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(
                    android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_DOWNLOADS
                )
            }
            val uri = contentResolver.insert(
                android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values
            ) ?: return
            contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
        } catch (_: Throwable) {
        }
    }
}
