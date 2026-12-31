package com.github.kr328.clash.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.R
import com.github.kr328.clash.design.ui.rememberMiuixIcon
import com.github.kr328.clash.design.ui.CouiTab
import com.github.kr328.clash.design.ui.currentUiStyle
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.toBytesString
import com.github.kr328.clash.design.util.toString
import com.github.kr328.clash.service.model.Profile
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.File
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.Help
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.ListView
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
internal fun MiuixShell(
    state: ShellDesign.UiState,
    design: ShellDesign,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scrollBehavior = MiuixScrollBehavior()
    val pagerState = rememberShellTabPager(design) { design.showTab(it) }

    val navOwner = remember {
        object : androidx.navigationevent.NavigationEventDispatcherOwner {
            override val navigationEventDispatcher =
                androidx.navigationevent.NavigationEventDispatcher()
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(
        androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner provides navOwner
    ) {
        MiuixTheme(controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)) {
            val blurSupported = isRuntimeShaderSupported()
            val menuProfile = remember {
                androidx.compose.runtime.mutableStateOf<Profile?>(null)
            }
            val menuShow = remember {
                androidx.compose.runtime.mutableStateOf(false)
            }
            // 每次点击 ⋯ 都递增，确保反复点击同一行时也能重新触发弹出
            val menuOpenTick = remember {
                androidx.compose.runtime.mutableStateOf(0)
            }
            val menuAnchor = rememberGlassPopupAnchor()
            val deleteTarget = remember {
                androidx.compose.runtime.mutableStateOf<Profile?>(null)
            }

            val surfaceColor = MiuixTheme.colorScheme.surface
            val profilesScroll = androidx.compose.foundation.rememberScrollState()
            val backdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)

            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                topBar = {
                    val barTitle = when (state.tab) {
                        CouiTab.Home -> context.getString(R.string.home_title)
                        CouiTab.Profiles -> context.getString(R.string.profile)
                        CouiTab.Settings -> context.getString(R.string.settings)
                    }
                    val barLargeTitle = when (state.tab) {
                        CouiTab.Home -> context.getString(R.string.home_title)
                        CouiTab.Profiles -> context.getString(R.string.profile)
                        CouiTab.Settings -> context.getString(R.string.settings)
                    }

                    top.yukonga.miuix.kmp.glass.GlassTopAppBar(
                        title = barTitle,
                        largeTitle = barLargeTitle,
                        scrollBehavior = scrollBehavior,
                        backdrop = backdrop,
                        progressiveBlur = blurSupported,
                        bandBrush = top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults.bandBrush(surfaceColor),
                        bandOverhang = top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults.BandOverhang,
                        actions = {
                            if (state.tab == CouiTab.Home) {
                                TooltipBox(text = context.getString(R.string.settings)) {
                                    top.yukonga.miuix.kmp.glass.GlassIconButton(
                                        onClick = {
                                            design.request(
                                                ShellDesign.Request.OpenSettings(
                                                    ShellDesign.Request.SettingsPage.App
                                                )
                                            )
                                        },
                                    ) {
                                        Image(
                                            imageVector = rememberMiuixIcon(MiuixIcons.Symbol.Settings),
                                            contentDescription = context.getString(R.string.settings),
                                            colorFilter = ColorFilter.tint(
                                                MiuixTheme.colorScheme.onSurface
                                            ),
                                        )
                                    }
                                }
                            }

                            if (state.tab == CouiTab.Profiles) {
                                TooltipBox(text = context.getString(R.string.new_profile)) {
                                    top.yukonga.miuix.kmp.glass.GlassIconButton(
                                        onClick = { design.request(ShellDesign.Request.Create) },
                                    ) {
                                        Image(
                                            imageVector = rememberMiuixIcon(MiuixIcons.Symbol.Add),
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(
                                                MiuixTheme.colorScheme.onSurface
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                    )
                },
                bottomBar = {
                    val navItems = listOf(
                        GlassNavigationItem(
                            icon = ImageVector.vectorResource(R.drawable.ic_coui_home),
                            label = context.getString(R.string.home),
                        ),
                        GlassNavigationItem(
                            icon = rememberMiuixIcon(MiuixIcons.Symbol.ListView),
                            label = context.getString(R.string.profile),
                        ),
                        GlassNavigationItem(
                            icon = rememberMiuixIcon(MiuixIcons.Symbol.Settings),
                            label = context.getString(R.string.settings),
                        ),
                    )

                    val navItemsForLiquid = listOf(
                        top.yukonga.miuix.kmp.basic.NavigationItem(
                            icon = ImageVector.vectorResource(R.drawable.ic_coui_home),
                            label = context.getString(R.string.home),
                        ),
                        top.yukonga.miuix.kmp.basic.NavigationItem(
                            icon = rememberMiuixIcon(MiuixIcons.Symbol.ListView),
                            label = context.getString(R.string.profile),
                        ),
                        top.yukonga.miuix.kmp.basic.NavigationItem(
                            icon = rememberMiuixIcon(MiuixIcons.Symbol.Settings),
                            label = context.getString(R.string.settings),
                        ),
                    )

                    when (state.miuixNavBarStyle) {
                        com.github.kr328.clash.design.model.MiuixNavBarStyle.Liquid -> {
                            com.github.kr328.clash.shell.liquid.IosLiquidGlassNavigationBar(
                                items = navItemsForLiquid,
                                selectedIndex = state.tab.ordinal,
                                onItemClick = { design.showTab(CouiTab.entries[it]) },
                                backdrop = backdrop,
                                isBlurActive = blurSupported,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        com.github.kr328.clash.design.model.MiuixNavBarStyle.Floating -> {
                            if (blurSupported) {
                                GlassNavigationBar(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp),
                                    items = navItems,
                                    selectedIndex = state.tab.ordinal,
                                    onSelect = { design.showTab(CouiTab.entries[it]) },
                                    backdrop = backdrop,
                                )
                            } else {
                                FloatingNavigationBar(
                                    color = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f)
                                ) {
                                    FloatingNavigationBarItem(
                                        selected = state.tab == CouiTab.Home,
                                        onClick = { design.showTab(CouiTab.Home) },
                                        icon = ImageVector.vectorResource(R.drawable.ic_coui_home),
                                        label = context.getString(R.string.home),
                                    )
                                    FloatingNavigationBarItem(
                                        selected = state.tab == CouiTab.Profiles,
                                        onClick = { design.showTab(CouiTab.Profiles) },
                                        icon = rememberMiuixIcon(MiuixIcons.Symbol.ListView),
                                        label = context.getString(R.string.profile),
                                    )
                                    FloatingNavigationBarItem(
                                        selected = state.tab == CouiTab.Settings,
                                        onClick = { design.showTab(CouiTab.Settings) },
                                        icon = rememberMiuixIcon(MiuixIcons.Symbol.Settings),
                                        label = context.getString(R.string.settings),
                                    )
                                }
                            }
                        }

                        com.github.kr328.clash.design.model.MiuixNavBarStyle.Standard -> {
                            NavigationBar(
                                modifier = if (blurSupported) {
                                    Modifier.textureBlur(
                                        backdrop = backdrop,
                                        shape = RectangleShape,
                                        blurRadius = 25f,
                                        colors = barBlurColors(),
                                    )
                                } else {
                                    Modifier
                                },
                                color = if (blurSupported) {
                                    Color.Transparent
                                } else {
                                    MiuixTheme.colorScheme.surfaceContainer
                                },
                            ) {
                                NavigationBarItem(
                                    selected = state.tab == CouiTab.Home,
                                    onClick = { design.showTab(CouiTab.Home) },
                                    icon = ImageVector.vectorResource(R.drawable.ic_coui_home),
                                    label = context.getString(R.string.home),
                                )
                                NavigationBarItem(
                                    selected = state.tab == CouiTab.Profiles,
                                    onClick = { design.showTab(CouiTab.Profiles) },
                                    icon = rememberMiuixIcon(MiuixIcons.Symbol.ListView),
                                    label = context.getString(R.string.profile),
                                )
                                NavigationBarItem(
                                    selected = state.tab == CouiTab.Settings,
                                    onClick = { design.showTab(CouiTab.Settings) },
                                    icon = rememberMiuixIcon(MiuixIcons.Symbol.Settings),
                                    label = context.getString(R.string.settings),
                                )
                            }
                        }
                    }
                },
            ) { padding ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                ) {
                    androidx.compose.foundation.pager.HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        beyondViewportPageCount = CouiTab.entries.size - 1,
                        overscrollEffect = null,
                    ) { page ->
                        when (CouiTab.entries[page]) {
                            CouiTab.Home -> MiuixHomeBody(state) { design.request(it) }
                            CouiTab.Profiles -> MiuixProfilesBody(
                                state = state,
                                design = design,
                                backdrop = backdrop,
                                menuAnchor = menuAnchor,
                                menuTarget = menuProfile.value,
                                scroll = profilesScroll,
                                onOpenMenu = {
                                    menuProfile.value = it
                                    menuShow.value = false
                                    menuOpenTick.value++
                                },
                            )
                            CouiTab.Settings -> MiuixSettingsBody { design.request(it) }
                        }
                    }
                }

                Box(Modifier.fillMaxSize()) {
                    val profile = menuProfile.value
                    // 等待锚点所在行完成布局后再显示菜单，避免菜单从上一行的位置弹出
                    androidx.compose.runtime.LaunchedEffect(profile, menuOpenTick.value) {
                        if (profile != null) {
                            androidx.compose.runtime.withFrameNanos { }
                            menuShow.value = true
                        }
                    }
                    val menuEntries = if (profile == null) {
                        emptyList()
                    } else {
                        listOf(
                            DropdownEntry(
                                listOf(
                                    DropdownItem(
                                        text = context.getString(R.string.update),
                                        enabled = profile.imported && profile.type != Profile.Type.File,
                                        onClick = {
                                            menuShow.value = false
                                            design.request(ShellDesign.Request.Update(profile))
                                        },
                                    ),
                                    DropdownItem(
                                        text = context.getString(R.string.edit),
                                        onClick = {
                                            menuShow.value = false
                                            design.request(ShellDesign.Request.Edit(profile))
                                        },
                                    ),
                                    DropdownItem(
                                        text = context.getString(R.string.duplicate),
                                        onClick = {
                                            menuShow.value = false
                                            design.request(ShellDesign.Request.Duplicate(profile))
                                        },
                                    ),
                                    DropdownItem(
                                        text = context.getString(R.string.share_qr_code),
                                        enabled = profile.type == Profile.Type.Url && profile.source.isNotBlank(),
                                        onClick = {
                                            menuShow.value = false
                                            design.request(ShellDesign.Request.ShareQrCode(profile))
                                        },
                                    ),
                                )
                            ),
                            DropdownEntry(
                                listOf(
                                    DropdownItem(
                                        text = context.getString(R.string.delete),
                                        onClick = {
                                            menuShow.value = false
                                            deleteTarget.value = profile
                                        },
                                    ),
                                )
                            ),
                        )
                    }

                    GlassIconDropdownMenu(
                        show = menuShow.value,
                        onDismissRequest = { menuShow.value = false },
                        anchor = menuAnchor,
                        anchorContent = {
                            Image(
                                imageVector = rememberMiuixIcon(MiuixIcons.Symbol.More),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        },
                        entries = menuEntries,
                        backdrop = backdrop,
                        collapseOnSelection = false,
                    )
                }

                deleteTarget.value?.let { target ->
                    com.github.kr328.clash.design.ui.MiuixConfirmDialog(
                        title = context.getString(R.string.delete),
                        message = target.name,
                        onConfirm = {
                            deleteTarget.value = null
                            design.request(ShellDesign.Request.Delete(target))
                        },
                        onDismiss = { deleteTarget.value = null },
                        destructive = true,
                        backdrop = backdrop,
                    )
                }

                state.qrCode?.let { bitmap ->
                    top.yukonga.miuix.kmp.glass.GlassDialog(
                        show = true,
                        onDismissRequest = { design.dismissQrCode() },
                        backdrop = backdrop,
                        title = context.getString(R.string.share_qr_code),
                    ) {
                        androidx.compose.foundation.layout.Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.size(240.dp),
                            )
                            androidx.compose.foundation.layout.Spacer(
                                Modifier.height(16.dp)
                            )
                            top.yukonga.miuix.kmp.glass.GlassDialogButton(
                                onClick = { design.dismissQrCode() },
                                modifier = Modifier.fillMaxWidth(),
                                role = top.yukonga.miuix.kmp.glass.GlassDialogButtonRole.Primary,
                            ) {
                                top.yukonga.miuix.kmp.basic.Text(
                                    text = context.getString(R.string.close),
                                    style = MiuixTheme.textStyles.button,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun barBlurColors(): BlurColors = BlurDefaults.blurColors(
    blendColors = listOf(
        BlendColorEntry(color = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f)),
    ),
)

@Composable
private fun RowIcon(icon: ImageVector) {
    Image(
        imageVector = icon,
        contentDescription = null,
        colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurface),
        modifier = Modifier.size(22.dp),
    )
}

@Composable
private fun MiuixHomeBody(
    state: ShellDesign.UiState,
    onRequest: (ShellDesign.Request) -> Unit,
) {
    val context = LocalContext.current
    val home = state.home

    val cardColor = if (home.running) Color(0xFFD7F5DF) else Color(0xFFFFE0E0)
    val cardContent = if (home.running) Color(0xFF0B3D20) else Color(0xFF5A1111)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 140.dp, bottom = 120.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            cornerRadius = 20.dp,
            colors = CardDefaults.defaultColors(color = cardColor, contentColor = cardContent),
            pressFeedbackType = PressFeedbackType.Tilt,
            onClick = { onRequest(ShellDesign.Request.ToggleStatus) },
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = if (home.running) {
                            context.getString(R.string.connected)
                        } else {
                            context.getString(R.string.not_connected)
                        },
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = cardContent,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = home.profileName ?: context.getString(R.string.not_selected),
                        fontSize = 15.sp,
                        color = cardContent.copy(alpha = 0.75f),
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (home.running) {
                            context.getString(R.string.format_traffic_forwarded, home.forwarded)
                        } else {
                            context.getString(R.string.prepare_connect_desc)
                        },
                        fontSize = 14.sp,
                        color = cardContent.copy(alpha = 0.7f),
                    )
                }

                Image(
                    painter = painterResource(
                        if (home.running) R.drawable.ic_outline_check_circle
                        else R.drawable.ic_outline_not_interested
                    ),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                        if (home.running) Color(0xFF00C853) else Color(0xFFE53935)
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 28.dp, y = 28.dp)
                        .size(104.dp),
                )
            }
        }

        SmallTitle(text = context.getString(R.string.section_habit))

        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 20.dp) {
            BasicComponent(
                title = context.getString(R.string.current_profile),
                summary = home.profileName?.let {
                    context.getString(R.string.format_profile_activated, it)
                } ?: context.getString(R.string.not_selected),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.ListView)) },
                onClick = { onRequest(ShellDesign.Request.OpenProxy) },
            )
            BasicComponent(
                title = context.getString(R.string.proxy),
                summary = home.mode.ifEmpty { context.getString(R.string.rule_mode) },
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Tune)) },
                onClick = { onRequest(ShellDesign.Request.OpenProxy) },
            )
            BasicComponent(
                title = context.getString(R.string.access_control_packages),
                summary = context.getString(R.string.access_control_packages_summary),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.File)) },
                onClick = {
                    onRequest(
                        ShellDesign.Request.OpenSettings(
                            ShellDesign.Request.SettingsPage.AccessControl
                        )
                    )
                },
            )
            if (home.hasProviders) {
                BasicComponent(
                    title = context.getString(R.string.providers),
                    startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Folder)) },
                    onClick = { onRequest(ShellDesign.Request.OpenProviders) },
                )
            }
        }

        SmallTitle(text = context.getString(R.string.section_tools))

        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 20.dp) {
            BasicComponent(
                title = context.getString(R.string.logs),
                summary = context.getString(R.string.summary_logs),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.File)) },
                onClick = {
                    onRequest(
                        ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Logs)
                    )
                },
            )
            BasicComponent(
                title = context.getString(R.string.help),
                summary = context.getString(R.string.summary_help),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Help)) },
                onClick = { onRequest(ShellDesign.Request.OpenHelp) },
            )
            BasicComponent(
                title = context.getString(R.string.about),
                summary = context.getString(R.string.summary_about),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Info)) },
                onClick = { onRequest(ShellDesign.Request.OpenAbout) },
            )
        }
    }
}

@Composable
private fun MiuixProfilesBody(
    state: ShellDesign.UiState,
    design: ShellDesign,
    backdrop: Backdrop?,
    menuAnchor: top.yukonga.miuix.kmp.glass.GlassPopupAnchor,
    menuTarget: Profile?,
    scroll: androidx.compose.foundation.ScrollState,
    onOpenMenu: (Profile) -> Unit,
) {
    val context = LocalContext.current
    val profiles = state.profiles

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(top = 140.dp, bottom = 120.dp)
        ) {
            Card(Modifier.fillMaxWidth().padding(16.dp), cornerRadius = 20.dp) {
                profiles.profiles.forEach { profile: Profile ->
                    val used = (profile.upload + profile.download).coerceAtLeast(0)
                    val total = profile.total
                    val fraction = if (total > 0) {
                        (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    BasicComponent(
                        title = profile.name,
                        summary = listOfNotNull(
                            profile.type.toString(context),
                            if (profile.download > 1) used.toBytesString() else null,
                        ).joinToString(" · "),
                        startAction = {
                            top.yukonga.miuix.kmp.basic.Checkbox(
                                state = androidx.compose.ui.state.ToggleableState(profile.active),
                                onClick = null,
                            )
                        },
                        bottomAction = if (total > 0) {
                            {
                                androidx.compose.foundation.layout.Column(
                                    androidx.compose.ui.Modifier.fillMaxWidth()
                                ) {
                                    androidx.compose.foundation.layout.Box(
                                        androidx.compose.ui.Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                                    ) {
                                        androidx.compose.foundation.layout.Box(
                                            androidx.compose.ui.Modifier
                                                .fillMaxWidth(fraction)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(MiuixTheme.colorScheme.primary)
                                        )
                                    }
                                    androidx.compose.foundation.layout.Spacer(
                                        androidx.compose.ui.Modifier.height(4.dp)
                                    )
                                    top.yukonga.miuix.kmp.basic.Text(
                                        text = used.toBytesString() + " / " + total.toBytesString(),
                                        fontSize = 12.sp,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        endActions = {
                            val active = menuTarget?.uuid == profile.uuid
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .then(
                                        if (active) {
                                            Modifier.glassPopupAnchor(menuAnchor, cornerRadius = 18.dp)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onOpenMenu(profile) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    imageVector = rememberMiuixIcon(MiuixIcons.Symbol.More),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(
                                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    ),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .then(
                                            if (active) {
                                                Modifier.glassPopupAnchorContent(menuAnchor)
                                            } else {
                                                Modifier
                                            }
                                        ),
                                )
                            }
                        },
                        onClick = { design.request(ShellDesign.Request.Active(profile)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun IconInMenu(icon: ImageVector, modifier: Modifier) {
    Image(
        imageVector = icon,
        contentDescription = null,
        colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onSurface),
        modifier = modifier,
    )
}

@Composable
private fun MiuixSettingsBody(
    onRequest: (ShellDesign.Request) -> Unit,
) {
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 140.dp, bottom = 120.dp)
    ) {
        SmallTitle(text = context.getString(R.string.section_habit))

        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 20.dp) {
            BasicComponent(
                title = context.getString(R.string.app),
                summary = context.getString(R.string.summary_app),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Settings)) },
                onClick = {
                    onRequest(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.App))
                },
            )
            BasicComponent(
                title = context.getString(R.string.network),
                summary = context.getString(R.string.summary_network),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Link)) },
                onClick = {
                    onRequest(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Network))
                },
            )
            BasicComponent(
                title = context.getString(R.string.override),
                summary = context.getString(R.string.summary_override),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Tune)) },
                onClick = {
                    onRequest(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Override))
                },
            )
            BasicComponent(
                title = context.getString(R.string.meta_features),
                summary = context.getString(R.string.summary_meta),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Info)) },
                onClick = {
                    onRequest(
                        ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.MetaFeature)
                    )
                },
            )
        }

        SmallTitle(text = context.getString(R.string.section_routing))

        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 20.dp) {
            BasicComponent(
                title = context.getString(R.string.app_routing),
                summary = context.getString(R.string.summary_access),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.ListView)) },
                onClick = {
                    onRequest(
                        ShellDesign.Request.OpenSettings(
                            ShellDesign.Request.SettingsPage.AccessControl
                        )
                    )
                },
            )
            BasicComponent(
                title = context.getString(R.string.rule_manage),
                summary = context.getString(R.string.summary_rule),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Link)) },
                onClick = {
                    onRequest(
                        ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Network)
                    )
                },
            )
        }

        SmallTitle(text = context.getString(R.string.section_tools))

        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 20.dp) {
            BasicComponent(
                title = context.getString(R.string.logs),
                summary = context.getString(R.string.summary_logs),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.File)) },
                onClick = {
                    onRequest(
                        ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Logs)
                    )
                },
            )
            BasicComponent(
                title = context.getString(R.string.help),
                summary = context.getString(R.string.summary_help),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Help)) },
                onClick = { onRequest(ShellDesign.Request.OpenHelp) },
            )
            BasicComponent(
                title = context.getString(R.string.about),
                summary = context.getString(R.string.summary_about),
                startAction = { RowIcon(rememberMiuixIcon(MiuixIcons.Symbol.Info)) },
                onClick = { onRequest(ShellDesign.Request.OpenAbout) },
            )
        }
    }
}
