package com.github.kr328.clash

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.github.kr328.clash.common.constants.Intents
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.common.util.setUUID
import com.github.kr328.clash.common.util.ticker
import com.github.kr328.clash.design.ui.ToastDuration
import com.github.kr328.clash.shell.ShellDesign
import com.github.kr328.clash.util.startClashService
import com.github.kr328.clash.util.stopClashService
import com.github.kr328.clash.util.withClash
import com.github.kr328.clash.util.withProfile
import com.github.kr328.clash.core.bridge.Bridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import com.github.kr328.clash.design.R as DesignR

class MainActivity : BaseActivity<ShellDesign>() {
    override suspend fun main() {
        val design = ShellDesign(this)

        setContentDesign(design)

        design.setUiStyle(uiStore.uiStyle)

        refresh(design)

        val trafficTicker = ticker(TimeUnit.SECONDS.toMillis(1))
        val profileTicker = ticker(TimeUnit.MINUTES.toMillis(1))

        while (isActive) {
            select<Unit> {
                events.onReceive {
                    when (it) {
                        Event.ActivityStart,
                        Event.ServiceRecreated,
                        Event.ClashStop, Event.ClashStart,
                        Event.ProfileLoaded, Event.ProfileChanged -> refresh(design)
                        else -> Unit
                    }
                }
                design.requests.onReceive {
                    handle(design, it)
                }
                if (clashRunning) {
                    trafficTicker.onReceive {
                        withClash { design.setForwarded(queryTrafficTotal()) }
                    }
                }
                if (activityStarted) {
                    profileTicker.onReceive {
                        design.updateElapsed()
                    }
                }
            }
        }
    }

    private suspend fun refresh(design: ShellDesign) {
        design.setUiStyle(uiStore.uiStyle)
        design.setMiuixFloatingNavBar(uiStore.miuixFloatingNavBar)
        design.setMiuixNavBarStyle(uiStore.miuixNavBarStyle)
        design.setClashRunning(clashRunning)

        val state = withClash { queryTunnelState() }
        val providers = withClash { queryProviders() }

        design.setMode(state.mode)
        design.setHasProviders(providers.isNotEmpty())

        withProfile {
            design.setProfileName(queryActive()?.name)
            design.patchProfiles(queryAll())
        }
    }

    private suspend fun handle(design: ShellDesign, request: ShellDesign.Request) {
        when (request) {
            ShellDesign.Request.ToggleStatus -> {
                if (clashRunning) stopClashService() else startClash(design)
            }

            is ShellDesign.Request.SetUiStyle -> {
                uiStore.uiStyle = request.style
                design.setUiStyle(request.style)
            }
            ShellDesign.Request.OpenProxy -> startActivity(ProxyActivity::class.intent)
            ShellDesign.Request.OpenProviders -> startActivity(ProvidersActivity::class.intent)
            ShellDesign.Request.OpenHelp -> startActivity(HelpActivity::class.intent)

            ShellDesign.Request.OpenLogs -> {
                if (LogcatService.running) startActivity(LogcatActivity::class.intent)
                else startActivity(LogsActivity::class.intent)
            }

            ShellDesign.Request.OpenAbout -> startActivity(AboutActivity::class.intent)

            is ShellDesign.Request.OpenSettings -> startActivity(
                when (request.page) {
                    ShellDesign.Request.SettingsPage.App -> AppSettingsActivity::class.intent
                    ShellDesign.Request.SettingsPage.Network -> NetworkSettingsActivity::class.intent
                    ShellDesign.Request.SettingsPage.Override -> OverrideSettingsActivity::class.intent
                    ShellDesign.Request.SettingsPage.MetaFeature -> MetaFeatureSettingsActivity::class.intent
                    ShellDesign.Request.SettingsPage.AccessControl -> AccessControlActivity::class.intent
                    ShellDesign.Request.SettingsPage.Logs -> LogsActivity::class.intent
                    ShellDesign.Request.SettingsPage.Help -> HelpActivity::class.intent
                }
            )

            ShellDesign.Request.Create -> startActivity(NewProfileActivity::class.intent)

            ShellDesign.Request.UpdateAll -> {
                withProfile {
                    try {
                        queryAll().forEach { p ->
                            if (p.imported && p.type != com.github.kr328.clash.service.model.Profile.Type.File)
                                update(p.uuid)
                        }
                    } finally {
                        withContext(Dispatchers.Main) { design.finishUpdateAll() }
                    }
                }
            }

            is ShellDesign.Request.Active -> {
                withProfile {
                    if (request.profile.imported) setActive(request.profile)
                    else design.requestSave(request.profile)
                }
                refresh(design)
            }

            is ShellDesign.Request.Update -> {
                withProfile { update(request.profile.uuid) }
                refresh(design)
            }

            is ShellDesign.Request.Edit ->
                startActivity(PropertiesActivity::class.intent.setUUID(request.profile.uuid))

            is ShellDesign.Request.Duplicate -> {
                val uuid = withProfile { clone(request.profile.uuid) }
                startActivity(PropertiesActivity::class.intent.setUUID(uuid))
            }

            is ShellDesign.Request.ShareQrCode -> design.showProfileQrCode(request.profile)

            is ShellDesign.Request.Delete -> {
                withProfile { delete(request.profile.uuid) }
                refresh(design)
            }
        }
    }

    private suspend fun startClash(design: ShellDesign) {
        val active = withProfile { queryActive() }

        if (active == null || !active.imported) {
            design.showToast(DesignR.string.no_profile_selected, ToastDuration.Long) {
                setAction(DesignR.string.profiles) {
                    design.showTab(com.github.kr328.clash.design.ui.CouiTab.Profiles)
                }
            }
            return
        }

        val vpnRequest = startClashService()

        try {
            if (vpnRequest != null) {
                val result = startActivityForResult(
                    ActivityResultContracts.StartActivityForResult(),
                    vpnRequest
                )

                if (result.resultCode == RESULT_OK) startClashService()
            }
        } catch (e: Exception) {
            design.showToast(DesignR.string.unable_to_start_vpn, ToastDuration.Long)
        }
    }

    private suspend fun queryAppVersionName(): String {
        return withContext(Dispatchers.IO) {
            packageManager.getPackageInfo(packageName, 0).versionName + "\n" +
                Bridge.nativeCoreVersion().replace("_", "-")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val requestPermissionLauncher =
                registerForActivityResult(RequestPermission()) { }
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        setupShortcuts()
    }

    private fun setupShortcuts() {
        if (uiStore.hideAppIcon) return

        val flags = Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
            Intent.FLAG_ACTIVITY_NO_ANIMATION

        val toggle = ShortcutInfoCompat.Builder(this, "toggle_clash")
            .setShortLabel(getString(DesignR.string.shortcut_toggle_short))
            .setLongLabel(getString(DesignR.string.shortcut_toggle_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_all))
            .setIntent(
                Intent(Intents.ACTION_TOGGLE_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags)
            )
            .setRank(0)
            .build()

        val start = ShortcutInfoCompat.Builder(this, "start_clash")
            .setShortLabel(getString(DesignR.string.shortcut_start_short))
            .setLongLabel(getString(DesignR.string.shortcut_start_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_on))
            .setIntent(
                Intent(Intents.ACTION_START_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags)
            )
            .setRank(1)
            .build()

        val stop = ShortcutInfoCompat.Builder(this, "stop_clash")
            .setShortLabel(getString(DesignR.string.shortcut_stop_short))
            .setLongLabel(getString(DesignR.string.shortcut_stop_long))
            .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_off))
            .setIntent(
                Intent(Intents.ACTION_STOP_CLASH)
                    .setClassName(this, ExternalControlActivity::class.java.name)
                    .addFlags(flags)
            )
            .setRank(2)
            .build()

        ShortcutManagerCompat.setDynamicShortcuts(this, listOf(toggle, start, stop))
    }
}
