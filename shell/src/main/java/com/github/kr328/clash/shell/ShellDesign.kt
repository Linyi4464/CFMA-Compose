package com.github.kr328.clash.shell

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.blur
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.core.util.trafficTotal
import com.github.kr328.clash.design.Design
import com.github.kr328.clash.design.R
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.github.kr328.clash.design.ui.CouiScaffold
import com.github.kr328.clash.design.ui.CouiTab
import com.github.kr328.clash.design.ui.CouiAppRoot
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.layoutInflater
import com.github.kr328.clash.design.util.DiagnosticTrace
import com.github.kr328.clash.design.util.toBytesString
import com.github.kr328.clash.design.util.toString
import com.github.kr328.clash.service.model.Profile
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.radiobutton.RadioButton
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiTextStyle
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.LargeTopAppBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * 单 Activity 的 Compose 外壳：首页 / 配置 / 设置 三个板块在同一棵 Compose 树里切换，
 * 不再依赖 Activity 跳转，因此底栏选中态和内容始终一致。
 */
class ShellDesign(context: Context) : Design<ShellDesign.Request>(context) {
    sealed class Request {
        object ToggleStatus : Request()
        object OpenProxy : Request()
        object OpenProviders : Request()
        object OpenLogs : Request()
        object OpenHelp : Request()
        object OpenAbout : Request()

        enum class SettingsPage { App, Network, Override, MetaFeature, AccessControl, Logs, Help }
        data class OpenSettings(val page: SettingsPage) : Request()

        object UpdateAll : Request()
        data class SetUiStyle(val style: com.github.kr328.clash.design.model.UiStyle) : Request()
        object Create : Request()
        data class Active(val profile: Profile) : Request()
        data class Update(val profile: Profile) : Request()
        data class Edit(val profile: Profile) : Request()
        data class Duplicate(val profile: Profile) : Request()
        data class ShareQrCode(val profile: Profile) : Request()
        data class Delete(val profile: Profile) : Request()
    }

    data class HomeState(
        val running: Boolean = false,
        val forwarded: String = "",
        val mode: String = "",
        val profileName: String? = null,
        val hasProviders: Boolean = false,
    )

    data class ProfilesState(
        val profiles: List<Profile> = emptyList(),
        val updatable: Boolean = false,
        val updating: Boolean = false,
        val now: Long = 0L,
        val menuProfile: Profile? = null,
    )

    data class UiState(
        val tab: CouiTab = CouiTab.Home,
        val home: HomeState = HomeState(),
        val profiles: ProfilesState = ProfilesState(),
        val uiStyle: com.github.kr328.clash.design.model.UiStyle = com.github.kr328.clash.design.model.UiStyle.Coui,
        val miuixFloatingNavBarState: Boolean = true,
        val miuixNavBarStyle: com.github.kr328.clash.design.model.MiuixNavBarStyle =
            com.github.kr328.clash.design.model.MiuixNavBarStyle.Floating,
        val aboutVersion: String? = null,
        val qrCode: android.graphics.Bitmap? = null,
    )

    private val state: MutableState<UiState> = mutableStateOf(UiState())

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent { ShellScreen(state.value, this@ShellDesign) }
    }

    override val root: View
        get() = content

    suspend fun setMiuixFloatingNavBar(floating: Boolean) = update {
        state.value = state.value.copy(miuixFloatingNavBarState = floating)
    }

    suspend fun setMiuixNavBarStyle(style: com.github.kr328.clash.design.model.MiuixNavBarStyle) = update {
        state.value = state.value.copy(miuixNavBarStyle = style)
    }

    suspend fun setUiStyle(style: com.github.kr328.clash.design.model.UiStyle) = update {
        state.value = state.value.copy(uiStyle = style)
    }

    fun showTab(tab: CouiTab) {
        DiagnosticTrace.append(context, "showTab $tab from=${state.value.tab}")
        state.value = state.value.copy(tab = tab)
    }

    internal val currentTab: CouiTab
        get() = state.value.tab

    suspend fun setClashRunning(running: Boolean) = update {
        state.value = state.value.copy(home = state.value.home.copy(running = running))
    }

    suspend fun setProfileName(name: String?) = update {
        state.value = state.value.copy(home = state.value.home.copy(profileName = name))
    }

    suspend fun setForwarded(value: Long) = update {
        state.value = state.value.copy(home = state.value.home.copy(forwarded = value.trafficTotal()))
    }

    suspend fun setMode(mode: TunnelState.Mode) = update {
        state.value = state.value.copy(
            home = state.value.home.copy(
                mode = when (mode) {
                    TunnelState.Mode.Direct -> context.getString(R.string.direct_mode)
                    TunnelState.Mode.Global -> context.getString(R.string.global_mode)
                    TunnelState.Mode.Rule -> context.getString(R.string.rule_mode)
                    else -> context.getString(R.string.rule_mode)
                }
            )
        )
    }

    suspend fun setHasProviders(has: Boolean) = update {
        state.value = state.value.copy(home = state.value.home.copy(hasProviders = has))
    }

    suspend fun patchProfiles(profiles: List<Profile>) {
        val updatable = withContext(Dispatchers.Default) {
            profiles.any { it.imported && it.type != Profile.Type.File }
        }
        update {
            state.value = state.value.copy(
                profiles = state.value.profiles.copy(
                    profiles = profiles,
                    updatable = updatable,
                    now = System.currentTimeMillis(),
                )
            )
        }
    }

    fun updateElapsed() {
        state.value = state.value.copy(
            profiles = state.value.profiles.copy(now = System.currentTimeMillis())
        )
    }

    fun finishUpdateAll() {
        state.value = state.value.copy(profiles = state.value.profiles.copy(updating = false))
    }

    fun showMenu(profile: Profile) {
        state.value = state.value.copy(profiles = state.value.profiles.copy(menuProfile = profile))
    }

    fun dismissMenu() {
        state.value = state.value.copy(profiles = state.value.profiles.copy(menuProfile = null))
    }

    suspend fun showAbout(versionName: String) = update {
        state.value = state.value.copy(aboutVersion = versionName)
    }

    internal fun dismissQrCode() {
        state.value = state.value.copy(qrCode = null)
    }

    private fun dismissAbout() {
        state.value = state.value.copy(aboutVersion = null)
    }

    private fun update(block: () -> Unit) {
        block()
    }

    fun request(request: Request) {
        requests.trySend(request)
    }

    suspend fun requestSave(profile: Profile) {
        showToast(R.string.active_unsaved_tips, com.github.kr328.clash.design.ui.ToastDuration.Long) {
            setAction(R.string.edit) {
                requests.trySend(Request.Edit(profile))
            }
        }
    }

    suspend fun showProfileQrCode(profile: Profile) {
        if (profile.type != Profile.Type.Url || profile.source.isBlank()) return

        val bitmap = try {
            withContext(Dispatchers.Default) {
                val matrix = com.google.zxing.qrcode.QRCodeWriter().encode(
                    profile.source,
                    com.google.zxing.BarcodeFormat.QR_CODE,
                    768,
                    768,
                    mapOf(com.google.zxing.EncodeHintType.CHARACTER_SET to "UTF-8")
                )
                val pixels = IntArray(matrix.width * matrix.height) { index ->
                    if (matrix[index % matrix.width, index / matrix.width]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                }
                android.graphics.Bitmap.createBitmap(
                    pixels, matrix.width, matrix.height, android.graphics.Bitmap.Config.ARGB_8888
                )
            }
        } catch (_: com.google.zxing.WriterException) {
            showToast(R.string.qr_code_generation_failed, com.github.kr328.clash.design.ui.ToastDuration.Long)
            return
        }

        withContext(Dispatchers.Main) {
            state.value = state.value.copy(qrCode = bitmap)
        }
    }

    @Composable
    private fun ShellScreen(state: UiState, design: ShellDesign) {
        val context = LocalContext.current

        val homeScroll = androidx.compose.foundation.rememberScrollState()
        val profilesScroll = androidx.compose.foundation.rememberScrollState()
        val settingsScroll = androidx.compose.foundation.rememberScrollState()
        if (state.uiStyle == com.github.kr328.clash.design.model.UiStyle.Material) {
            MaterialShell(state, design)
            return
        }
        if (state.uiStyle != com.github.kr328.clash.design.model.UiStyle.Coui) {
            MiuixShell(state, design)
            return
        }
        val pagerState = rememberShellTabPager(design) { design.showTab(it) }

        val homeBehavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(homeScroll)
        val profilesBehavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(profilesScroll)
        val settingsBehavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(settingsScroll)

        CouiAppRoot(dark = context.isCouiDarkTheme()) {
        CouiScaffold(
            selected = state.tab,
            onSelect = { tab -> design.showTab(tab) },
        ) { padding ->
            androidx.compose.foundation.pager.HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = CouiTab.entries.size - 1,
                overscrollEffect = null,
            ) { page ->
                val tab = CouiTab.entries[page]
                val behavior = when (tab) {
                    CouiTab.Home -> homeBehavior
                    CouiTab.Profiles -> profilesBehavior
                    CouiTab.Settings -> settingsBehavior
                }
                com.itos.coui.layout.Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .nestedScroll(behavior.nestedScrollConnection),
                    containerColor = CouiTheme.colorScheme.background,
                    topBar = { CouiPageTopBar(tab, state, design, behavior) },
                ) { pagePadding ->
                    val pagePaddingWithBottomBar = object : PaddingValues by pagePadding {
                        override fun calculateBottomPadding() =
                            padding.calculateBottomPadding()
                    }
                    val contentPadding = behavior.state.contentPadding(
                        pagePaddingWithBottomBar,
                        LocalDensity.current,
                    )
                    when (tab) {
                        CouiTab.Home -> HomeBody(state, homeScroll, contentPadding) { design.request(it) }
                        CouiTab.Profiles -> ProfilesBody(state, design, profilesScroll, contentPadding)
                        CouiTab.Settings -> SettingsBody(settingsScroll, contentPadding) { design.request(it) }
                    }
                }
            }
            val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

            state.qrCode?.let { bitmap ->
                CouiDialog(
                    onDismissRequest = { design.dismissQrCode() },
                    confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.close), {
                        design.dismissQrCode()
                    }),
                    title = context.getString(R.string.share_qr_code),
                    material = dialogWindow.material,
                    backdrop = dialogWindow.backdrop,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        androidx.compose.foundation.Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(240.dp),
                        )
                    }
                }
            }

            state.aboutVersion?.let { version ->
                CouiDialog(
                    onDismissRequest = { design.dismissAbout() },
                    confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(
                        context.getString(R.string.close),
                        { design.dismissAbout() }
                    ),
                    title = context.getString(R.string.application_name),
                    message = version,
                    material = dialogWindow.material,
                    backdrop = dialogWindow.backdrop,
                )
            }
        }
        }
    }

    @Composable
    private fun CouiPageTopBar(
        tab: CouiTab,
        state: UiState,
        design: ShellDesign,
        scrollBehavior: com.itos.coui.topappbar.CouiTopAppBarScrollBehavior,
    ) {
        val context = LocalContext.current
        LargeTopAppBar(
            title = {
                BasicText(
                    text = when (tab) {
                        CouiTab.Home -> context.getString(R.string.home_title)
                        CouiTab.Profiles -> context.getString(R.string.profile)
                        CouiTab.Settings -> context.getString(R.string.settings)
                    },
                    style = LocalCouiTextStyle.current.copy(color = CouiTheme.contentColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            actions = {
                when (tab) {
                    CouiTab.Home -> CouiTopBarButton(
                        icon = R.drawable.ic_baseline_settings,
                        onClick = { design.request(Request.OpenSettings(Request.SettingsPage.App)) },
                    )

                    CouiTab.Profiles -> {
                        if (state.profiles.updatable) {
                            CouiTopBarButton(
                                icon = R.drawable.ic_baseline_sync,
                                onClick = { design.request(Request.UpdateAll) },
                            )
                        }

                        CouiTopBarButton(
                            icon = R.drawable.ic_baseline_add,
                            onClick = { design.request(Request.Create) },
                        )
                    }

                    else -> Unit
                }
            },
            scrollBehavior = scrollBehavior,
        )
    }

    @Composable
    private fun HomeBody(
        state: UiState,
        scroll: androidx.compose.foundation.ScrollState,
        contentPadding: PaddingValues,
        onRequest: (Request) -> Unit,
    ) {
        val context = LocalContext.current
        val colors = CouiPageDefaults.themeColors()
        val home = state.home

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(scroll)
                .padding(contentPadding)
                .padding(bottom = 16.dp)
        ) {
            HeroCard(home, colors) { onRequest(Request.ToggleStatus) }

            Spacer(Modifier.height(4.dp))

            Group(title = context.getString(R.string.section_habit)) {
                SettingsRow(
                    context.getString(R.string.current_profile),
                    home.profileName?.let { context.getString(R.string.format_profile_activated, it) }
                        ?: context.getString(R.string.not_selected),
                    R.drawable.ic_baseline_view_list,
                ) { onRequest(Request.OpenProxy) }

                Divider()

                SettingsRow(
                    context.getString(R.string.proxy),
                    home.mode.ifEmpty { context.getString(R.string.rule_mode) },
                    R.drawable.ic_baseline_apps,
                ) { onRequest(Request.OpenProxy) }

                Divider()

                SettingsRow(
                    context.getString(R.string.access_control_packages),
                    context.getString(R.string.access_control_packages_summary),
                    R.drawable.ic_baseline_apps,
                ) { onRequest(Request.OpenSettings(Request.SettingsPage.AccessControl)) }



                if (home.hasProviders) {
                    Divider()

                    SettingsRow(
                        context.getString(R.string.providers),
                        context.getString(R.string.providers),
                        R.drawable.ic_baseline_dns,
                    ) { onRequest(Request.OpenProviders) }
                }

            }
        }
    }

    @Composable
    private fun HeroCard(
        home: HomeState,
        colors: com.itos.coui.layout.CouiPageColors,
        onToggle: () -> Unit,
    ) {
        val context = LocalContext.current

        Column(
            modifier = Modifier
                .padding(horizontal = CouiPageDefaults.horizontalMargin)
                .fillMaxWidth()
                .clip(CouiPageDefaults.shape)
                .background(colors.card)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(colors.summary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(
                        if (home.running) R.drawable.ic_outline_check_circle
                        else R.drawable.ic_outline_not_interested
                    ),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(if (home.running) colors.accent else colors.summary),
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = context.getString(if (home.running) R.string.running else R.string.stopped),
                kind = CouiTextKind.ItemSummary,
                color = colors.summary
            )

            Spacer(Modifier.height(6.dp))

            BasicText(
                text = context.getString(if (home.running) R.string.running else R.string.prepare_connect),
                style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = colors.title)
            )

            Spacer(Modifier.height(8.dp))

            if (!home.running) {
                Text(
                    text = context.getString(R.string.prepare_connect_desc),
                    kind = CouiTextKind.ItemSummary,
                    color = colors.summary,
                )

                Spacer(Modifier.height(6.dp))
            }

            if (home.running) {
                Text(
                    text = context.getString(R.string.format_traffic_forwarded, home.forwarded),
                    kind = CouiTextKind.ItemSummary,
                    color = colors.summary
                )
            }

            Spacer(Modifier.height(18.dp))

            com.itos.coui.button.Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onToggle,
                style = com.itos.coui.button.CouiButtonStyle.Primary,
                colors = if (home.running) {
                    com.itos.coui.button.CouiButtonDefaults.primaryColors(androidx.compose.ui.graphics.Color(0xFFE5484D))
                } else {
                    com.itos.coui.button.CouiButtonDefaults.primaryColors()
                },
            ) {
                com.itos.coui.icon.Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.ic_coui_power),
                    contentDescription = null,
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = context.getString(if (home.running) R.string.disconnect else R.string.connect),
                    kind = CouiTextKind.Button,
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                StatColumn(
                    context.getString(R.string.forwarded_traffic),
                    if (home.running) home.forwarded else "—",
                    colors,
                    Modifier.weight(1f)
                )
                StatColumn(
                    context.getString(R.string.running_mode),
                    if (home.running) home.mode else "—",
                    colors,
                    Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    @Composable
    private fun StatColumn(
        label: String,
        value: String,
        colors: com.itos.coui.layout.CouiPageColors,
        modifier: Modifier = Modifier,
    ) {
        Column(modifier) {
            Text(text = label, kind = CouiTextKind.ItemSummary, color = colors.summary)
            Spacer(Modifier.height(6.dp))
            BasicText(
                text = value,
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium, color = colors.title)
            )
        }
    }

    @Composable
    private fun ProfilesBody(
        state: UiState,
        design: ShellDesign,
        scroll: androidx.compose.foundation.ScrollState,
        contentPadding: PaddingValues,
    ) {
        val colors = CouiPageDefaults.themeColors()
        val profiles = state.profiles
        val context = LocalContext.current
        val deleteTarget = androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf<Profile?>(null)
        }
        val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

        deleteTarget.value?.let { target ->
            CouiDialog(
                onDismissRequest = { deleteTarget.value = null },
                confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(
                    context.getString(R.string.ok),
                    {
                        deleteTarget.value = null
                        design.request(Request.Delete(target))
                    },
                ),
                dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(
                    context.getString(R.string.cancel),
                    { deleteTarget.value = null },
                ),
                title = context.getString(R.string.delete),
                message = target.name,
                material = dialogWindow.material,
                backdrop = dialogWindow.backdrop,
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(scroll)
                .padding(contentPadding)
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CouiPageDefaults.horizontalMargin),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                profiles.profiles.forEach { profile ->
                    ProfileRow(
                        profile = profile,
                        now = profiles.now,
                        onClick = { design.request(Request.Active(profile)) },
                        onAction = { action ->
                            when (action) {
                                0 -> design.request(Request.Update(profile))
                                1 -> design.request(Request.Edit(profile))
                                2 -> design.request(Request.Duplicate(profile))
                                3 -> design.request(Request.ShareQrCode(profile))
                                4 -> deleteTarget.value = profile
                            }
                        },
                    )
                }
            }
        }


    }

    @Composable
    private fun ProfileRow(
        profile: Profile,
        now: Long,
        onClick: () -> Unit,
        onAction: (Int) -> Unit,
    ) {
        val context = LocalContext.current
        val colors = CouiPageDefaults.themeColors()

        val type = profile.type.toString(context)
        val summary = listOfNotNull(
            type,
            if (profile.download > 1) (profile.download + profile.upload).toBytesString() else null,
        ).joinToString(" · ")

        Box(
            Modifier
                .fillMaxWidth()
                .clip(CouiPageDefaults.shape)
                .background(colors.card)
        ) {
            Item(
                icon = {
                    RadioButton(
                        modifier = Modifier.size(24.dp),
                        selected = profile.active,
                    )
                },
                summary = {
                    Column {
                        Text(text = summary, kind = CouiTextKind.ItemSummary, color = colors.summary)

                        if (profile.total > 0) {
                            val used = (profile.upload + profile.download).coerceAtLeast(0)
                            val fraction = (used.toFloat() / profile.total.toFloat()).coerceIn(0f, 1f)

                            Spacer(Modifier.height(6.dp))

                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(colors.summary.copy(alpha = 0.15f))
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(fraction)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(colors.accent)
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = listOf(
                                    used.toBytesString(),
                                    profile.total.toBytesString(),
                                ).joinToString(" / "),
                                kind = CouiTextKind.ItemSummary,
                                color = colors.summary,
                            )
                        }
                    }
                },
                trailing = {
                    com.github.kr328.clash.design.ui.CouiMenuTrigger(
                        items = buildList {
                            if (profile.imported && profile.type != Profile.Type.File) {
                                add(
                                    com.itos.coui.menu.CouiMenuItem(
                                        0,
                                        context.getString(R.string.update),
                                        icon = ImageVector.vectorResource(R.drawable.ic_baseline_sync),
                                    )
                                )
                            }
                            add(
                                com.itos.coui.menu.CouiMenuItem(
                                    1,
                                    context.getString(R.string.edit),
                                    icon = ImageVector.vectorResource(R.drawable.ic_baseline_edit),
                                )
                            )
                            add(
                                com.itos.coui.menu.CouiMenuItem(
                                    2,
                                    context.getString(R.string.duplicate),
                                    icon = ImageVector.vectorResource(R.drawable.ic_baseline_content_copy),
                                )
                            )
                            if (profile.type == Profile.Type.Url && profile.source.isNotBlank()) {
                                add(
                                    com.itos.coui.menu.CouiMenuItem(
                                        3,
                                        context.getString(R.string.share_qr_code),
                                        icon = ImageVector.vectorResource(R.drawable.baseline_qr_code_scanner),
                                    )
                                )
                            }
                            add(
                                com.itos.coui.menu.CouiMenuItem(
                                    4,
                                    context.getString(R.string.delete),
                                    icon = ImageVector.vectorResource(R.drawable.ic_baseline_delete),
                                    iconTint = com.itos.coui.theme.CouiColor.Night.RED,
                                    dividerBefore = true,
                                )
                            )
                        },
                        onSelect = onAction,
                    ) { open ->
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(onClick = open),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_baseline_more_vert),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.summary),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
                onClick = onClick,
            ) {
                Text(text = profile.name, kind = CouiTextKind.ItemTitle, color = colors.title)
            }
        }
    }

    @Composable
    private fun SettingsBody(
        scroll: androidx.compose.foundation.ScrollState,
        contentPadding: PaddingValues,
        onRequest: (Request) -> Unit,
    ) {
        val context = LocalContext.current
        val colors = CouiPageDefaults.themeColors()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(scroll)
                .padding(contentPadding)
                .padding(bottom = 16.dp)
        ) {
            Group(title = context.getString(R.string.section_habit)) {
                SettingsRow(context.getString(R.string.app), context.getString(R.string.summary_app), R.drawable.ic_baseline_settings) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.App))
                }
                Divider()
                SettingsRow(context.getString(R.string.network), context.getString(R.string.summary_network), R.drawable.ic_baseline_dns) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.Network))
                }
                Divider()
                SettingsRow(context.getString(R.string.override), context.getString(R.string.summary_override), R.drawable.ic_baseline_extension) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.Override))
                }
                Divider()
                SettingsRow(context.getString(R.string.meta_features), context.getString(R.string.summary_meta), R.drawable.ic_baseline_meta) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.MetaFeature))
                }
            }

            Group(title = context.getString(R.string.section_routing)) {
                SettingsRow(context.getString(R.string.app_routing), context.getString(R.string.summary_access), R.drawable.ic_baseline_apps) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.AccessControl))
                }
                Divider()
                SettingsRow(context.getString(R.string.rule_manage), context.getString(R.string.summary_rule), R.drawable.ic_baseline_dns) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.Network))
                }
            }

            Group(title = context.getString(R.string.section_tools)) {
                SettingsRow(context.getString(R.string.logs), context.getString(R.string.summary_logs), R.drawable.ic_baseline_assignment) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.Logs))
                }
                Divider()
                SettingsRow(context.getString(R.string.help), context.getString(R.string.summary_help), R.drawable.ic_baseline_help_center) {
                    onRequest(Request.OpenSettings(Request.SettingsPage.Help))
                }
                Divider()
                SettingsRow(context.getString(R.string.about), context.getString(R.string.summary_about), R.drawable.ic_baseline_info) {
                    onRequest(Request.OpenAbout)
                }
            }
        }
    }

    @Composable
    private fun SettingsRow(
        title: String,
        summary: String?,
        icon: Int,
        onClick: () -> Unit,
    ) {
        val colors = CouiPageDefaults.themeColors()

        Item(
            icon = {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.accent),
                    modifier = Modifier.size(CouiPageDefaults.iconSize)
                )
            },
            summary = summary?.let { { Text(text = it, kind = CouiTextKind.ItemSummary, color = colors.summary) } },
            trailing = {
                Image(
                    painter = painterResource(R.drawable.ic_coui_chevron),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                    modifier = Modifier.size(18.dp)
                )
            },
            onClick = onClick,
        ) {
            Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
        }
    }

    @Composable
    private fun HeaderIcon(icon: Int, tint: Color, onClick: () -> Unit) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                colorFilter = ColorFilter.tint(tint),
                modifier = Modifier.size(22.dp)
            )
        }
    }

    @Composable
    private fun ProfileMenuDialog(profile: Profile, onAction: (Int) -> Unit, onDismiss: () -> Unit) {
        val context = LocalContext.current
        val dialogWindow = com.github.kr328.clash.design.ui.rememberCouiDialogWindow()

        CouiDialog(
            onDismissRequest = onDismiss,
            confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.close), onDismiss),
            title = profile.name,
            material = dialogWindow.material,
            backdrop = dialogWindow.backdrop,
        ) {
            Column {
                if (profile.imported && profile.type != Profile.Type.File) {
                    MenuRow(context.getString(R.string.update), R.drawable.ic_baseline_sync) { onAction(0) }
                    Divider()
                }
                MenuRow(context.getString(R.string.edit), R.drawable.ic_baseline_edit) { onAction(1) }
                Divider()
                MenuRow(context.getString(R.string.duplicate), R.drawable.ic_baseline_content_copy) { onAction(2) }
                if (profile.type == Profile.Type.Url && profile.source.isNotBlank()) {
                    Divider()
                    MenuRow(context.getString(R.string.share_qr_code), R.drawable.ic_baseline_publish) { onAction(3) }
                }
                Divider()
                MenuRow(
                    context.getString(R.string.delete),
                    R.drawable.ic_baseline_delete,
                    com.itos.coui.theme.CouiColor.Night.RED,
                ) { onAction(4) }
            }
        }
    }

    @Composable
    private fun MenuRow(
        title: String,
        icon: Int,
        tint: Color = CouiPageDefaults.themeColors().accent,
        onClick: () -> Unit,
    ) {
        val colors = CouiPageDefaults.themeColors()

        Item(
            icon = {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(tint),
                    modifier = Modifier.size(CouiPageDefaults.iconSize)
                )
            },
            onClick = onClick,
        ) {
            Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
        }
    }
}
