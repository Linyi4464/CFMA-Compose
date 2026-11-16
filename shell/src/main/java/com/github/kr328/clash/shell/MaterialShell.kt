package com.github.kr328.clash.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.model.UiStyle
import com.github.kr328.clash.design.R
import com.github.kr328.clash.design.ui.CouiTab
import com.github.kr328.clash.design.ui.MaterialAppTheme
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialRowDivider
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.toString

/** Material You shell: Home / Profiles / Settings. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialShell(
    state: ShellDesign.UiState,
    design: ShellDesign,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val tabTitle = when (state.tab) {
        CouiTab.Home -> context.getString(R.string.application_name)
        CouiTab.Profiles -> context.getString(R.string.profile)
        CouiTab.Settings -> context.getString(R.string.settings)
    }

    MaterialAppTheme(dark = dark) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                LargeTopAppBar(
                    title = { Text(tabTitle) },
                    scrollBehavior = scrollBehavior,
                    actions = {
                        if (state.tab == CouiTab.Profiles) {
                            IconButton(onClick = { design.request(ShellDesign.Request.Create) }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_baseline_add),
                                    contentDescription = null,
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = state.tab == CouiTab.Home,
                        onClick = { design.showTab(CouiTab.Home) },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_coui_home),
                                contentDescription = null,
                            )
                        },
                        label = { Text(context.getString(R.string.home)) },
                    )
                    NavigationBarItem(
                        selected = state.tab == CouiTab.Profiles,
                        onClick = { design.showTab(CouiTab.Profiles) },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_baseline_view_list),
                                contentDescription = null,
                            )
                        },
                        label = { Text(context.getString(R.string.profile)) },
                    )
                    NavigationBarItem(
                        selected = state.tab == CouiTab.Settings,
                        onClick = { design.showTab(CouiTab.Settings) },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_baseline_settings),
                                contentDescription = null,
                            )
                        },
                        label = { Text(context.getString(R.string.settings)) },
                    )
                }
            },
        ) { padding ->
            when (state.tab) {
                CouiTab.Home -> MaterialHomeBody(state, padding, design)
                CouiTab.Profiles -> MaterialProfilesBody(state, padding, design)
                CouiTab.Settings -> MaterialSettingsBody(padding, design)
            }
        }

        // QR code share: COUI / Miuix render this themselves, Material must draw it too
        state.qrCode?.let { bitmap ->
            com.github.kr328.clash.design.ui.MaterialQrCodeDialog(
                bitmap = bitmap,
                onDismiss = { design.dismissQrCode() },
            )
        }
    }
}

@Composable
private fun MaterialHomeBody(
    state: ShellDesign.UiState,
    padding: PaddingValues,
    design: ShellDesign,
) {
    val context = LocalContext.current
    val home = state.home
    val container = if (home.running) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val content = if (home.running) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
            onClick = { design.request(ShellDesign.Request.ToggleStatus) },
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = if (home.running) {
                        context.getString(R.string.connected)
                    } else {
                        context.getString(R.string.not_connected)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = home.profileName ?: context.getString(R.string.not_selected),
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (home.running) {
                        context.getString(R.string.format_traffic_forwarded, home.forwarded)
                    } else {
                        context.getString(R.string.prepare_connect_desc)
                    },
                    fontSize = 14.sp,
                )
            }
        }

        MaterialSection(context.getString(R.string.proxy))

        MaterialGroup {
            MaterialItem(
                icon = R.drawable.ic_baseline_flash_on,
                title = context.getString(R.string.proxy),
            ) { design.request(ShellDesign.Request.OpenProxy) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_dns,
                title = context.getString(R.string.providers),
            ) { design.request(ShellDesign.Request.OpenProviders) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_assignment,
                title = context.getString(R.string.logs),
            ) { design.request(ShellDesign.Request.OpenLogs) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_help_center,
                title = context.getString(R.string.help),
            ) { design.request(ShellDesign.Request.OpenHelp) }
        }

        MaterialBottomSpacer()
    }
}

@Composable
private fun MaterialProfilesBody(
    state: ShellDesign.UiState,
    padding: PaddingValues,
    design: ShellDesign,
) {
    val context = LocalContext.current
    val profiles = state.profiles

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {
        if (profiles.profiles.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = context.getString(R.string.no_profile_selected),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Spacer(Modifier.height(8.dp))

            MaterialGroup {
                profiles.profiles.forEachIndexed { index, profile ->
                    if (index > 0) MaterialRowDivider()
                    var menuOpen by remember(profile.uuid) { mutableStateOf(false) }
                    ListItem(
                        headlineContent = { Text(profile.name, fontSize = 16.sp) },
                        supportingContent = {
                            Text(profile.type.toString(context), fontSize = 13.sp)
                        },
                        leadingContent = {
                            Checkbox(checked = profile.active, onCheckedChange = null)
                        },
                        trailingContent = {
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_baseline_more_vert),
                                        contentDescription = null,
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuOpen,
                                    onDismissRequest = { menuOpen = false },
                                    shape = RoundedCornerShape(20.dp),
                                    containerColor = com.github.kr328.clash.design.ui.materialMenuContainerColor(),
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(context.getString(R.string.update)) },
                                        onClick = {
                                            menuOpen = false
                                            design.request(ShellDesign.Request.Update(profile))
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(context.getString(R.string.edit)) },
                                        onClick = {
                                            menuOpen = false
                                            design.request(ShellDesign.Request.Edit(profile))
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(context.getString(R.string.duplicate)) },
                                        onClick = {
                                            menuOpen = false
                                            design.request(ShellDesign.Request.Duplicate(profile))
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(context.getString(R.string.share_qr_code))
                                        },
                                        onClick = {
                                            menuOpen = false
                                            design.request(
                                                ShellDesign.Request.ShareQrCode(profile)
                                            )
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                context.getString(R.string.delete),
                                                color = MaterialTheme.colorScheme.error,
                                            )
                                        },
                                        onClick = {
                                            menuOpen = false
                                            design.request(ShellDesign.Request.Delete(profile))
                                        },
                                    )
                                }
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable {
                            design.request(ShellDesign.Request.Active(profile))
                        },
                    )
                }
            }
        }

        MaterialBottomSpacer()
    }
}

@Composable
private fun MaterialSettingsBody(
    padding: PaddingValues,
    design: ShellDesign,
) {
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {
        MaterialSection(context.getString(R.string.section_habit))

        MaterialGroup {
            MaterialItem(
                icon = R.drawable.ic_baseline_settings,
                title = context.getString(R.string.app),
                summary = context.getString(R.string.summary_app),
            ) { design.request(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.App)) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_vpn_lock,
                title = context.getString(R.string.network),
                summary = context.getString(R.string.summary_network),
            ) { design.request(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Network)) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_restore,
                title = context.getString(R.string.override),
                summary = context.getString(R.string.summary_override),
            ) { design.request(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Override)) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_meta,
                title = context.getString(R.string.meta_features),
                summary = context.getString(R.string.summary_meta),
            ) { design.request(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.MetaFeature)) }
        }

        MaterialSection(context.getString(R.string.section_routing))

        MaterialGroup {
            MaterialItem(
                icon = R.drawable.ic_baseline_apps,
                title = context.getString(R.string.app_routing),
                summary = context.getString(R.string.summary_access),
            ) { design.request(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.AccessControl)) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_assignment,
                title = context.getString(R.string.logs),
                summary = context.getString(R.string.summary_logs),
            ) { design.request(ShellDesign.Request.OpenSettings(ShellDesign.Request.SettingsPage.Logs)) }
        }

        MaterialSection(context.getString(R.string.section_tools))

        MaterialGroup {
            MaterialItem(
                icon = R.drawable.ic_baseline_help_center,
                title = context.getString(R.string.help),
                summary = context.getString(R.string.summary_help),
            ) { design.request(ShellDesign.Request.OpenHelp) }
            MaterialRowDivider()
            MaterialItem(
                icon = R.drawable.ic_baseline_info,
                title = context.getString(R.string.about),
                summary = context.getString(R.string.summary_about),
            ) { design.request(ShellDesign.Request.OpenAbout) }
        }

        MaterialBottomSpacer()
    }
}

@Composable
private fun MaterialItem(
    icon: Int,
    title: String,
    summary: String? = null,
    onClick: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(title, fontSize = 16.sp) },
        supportingContent = summary?.let { { Text(it, fontSize = 13.sp) } },
        leadingContent = {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick),
    )
}
