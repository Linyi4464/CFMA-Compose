package com.github.kr328.clash.design

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.design.model.ProfileProvider
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NewProfileDesign(context: Context) : Design<NewProfileDesign.Request>(context) {
    sealed class Request {
        data class Create(val provider: ProfileProvider) : Request()
        data class OpenDetail(val provider: ProfileProvider.External) : Request()
        data class LaunchScanner(val provider: ProfileProvider.QR) : Request()
    }

    data class UiState(val providers: List<ProfileProvider> = emptyList())

    private val state: MutableState<UiState> = mutableStateOf(UiState())

    private val title = (context as? Activity)?.title?.toString()
        ?: context.getString(R.string.import_)

    private val content = ComposeView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            if (com.github.kr328.clash.design.ui.currentUiStyle(context)
                == com.github.kr328.clash.design.model.UiStyle.Material
            ) {
                MaterialNewProfileScreen(
                    state = state.value,
                    title = title,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onCreate = { requestCreate(it) },
                    onDetail = { requests.trySend(Request.OpenDetail(it)) },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixNewProfileScreen(
                    state = state.value,
                    title = title,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onCreate = { requestCreate(it) },
                    onDetail = { requests.trySend(Request.OpenDetail(it)) },
                )
            } else {
                NewProfileScreen(
                    state = state.value,
                    title = title,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onCreate = { requestCreate(it) },
                    onDetail = { requests.trySend(Request.OpenDetail(it)) },
                )
            }
        }
    }

    override val root: View
        get() = content

    suspend fun patchProviders(providers: List<ProfileProvider>) {
        withContext(Dispatchers.Main) {
            state.value = state.value.copy(providers = providers)
        }
    }

    private fun requestCreate(provider: ProfileProvider) {
        if (provider is ProfileProvider.QR) {
            requests.trySend(Request.LaunchScanner(provider))
        } else {
            requests.trySend(Request.Create(provider))
        }
    }
}

@Composable
private fun NewProfileScreen(
    state: NewProfileDesign.UiState,
    title: String,
    onBack: () -> Unit,
    onCreate: (ProfileProvider) -> Unit,
    onDetail: (ProfileProvider.External) -> Unit,
) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val backdrop = rememberCouiBackdrop()

        Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .couiBackdrop(backdrop)
                        .background(colors.background)
                .background(colors.background)
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Spacer(Modifier.height(56.dp + com.github.kr328.clash.design.ui.couiStatusBarTop()))

            Group {
                state.providers.forEachIndexed { index, provider ->
                    if (index > 0) Divider()

                    Item(
                        icon = {
                            Image(
                                painter = painterResource(iconOf(provider)),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.accent),
                                modifier = Modifier.size(CouiPageDefaults.iconSize)
                            )
                        },
                        summary = {
                            Text(
                                text = provider.summary,
                                kind = CouiTextKind.ItemSummary,
                                color = colors.summary
                            )
                        },
                        trailing = {
                            if (provider is ProfileProvider.External) {
                                Image(
                                    painter = painterResource(R.drawable.ic_coui_chevron),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onDetail(provider) }
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.ic_coui_chevron),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        onClick = { onCreate(provider) },
                    ) {
                        Text(
                            text = provider.name,
                            kind = CouiTextKind.ItemTitle,
                            color = colors.title
                        )
                    }
                }
            }
        }
        }

        CouiTopBarActions(
            backdrop = backdrop,
            modifier = Modifier.align(Alignment.TopCenter),
            onBack = onBack,
            title = {
                BasicText(
                    text = title,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.title,
                    ),
                )
            },
        ) { }
    }
    }
}

private fun iconOf(provider: ProfileProvider): Int = when (provider) {
    is ProfileProvider.File -> R.drawable.ic_baseline_attach_file
    is ProfileProvider.Url -> R.drawable.ic_baseline_cloud_download
    is ProfileProvider.QR -> R.drawable.baseline_qr_code_scanner
    is ProfileProvider.External -> R.drawable.ic_baseline_extension
}

@Composable
private fun MiuixNewProfileScreen(
    state: NewProfileDesign.UiState,
    title: String,
    onBack: () -> Unit,
    onCreate: (ProfileProvider) -> Unit,
    onDetail: (ProfileProvider.External) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = androidx.compose.foundation.rememberScrollState()

    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = title,
            onBack = onBack,
        ) { _, padding ->
            androidx.compose.foundation.layout.Column(
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(top = padding.calculateTopPadding(), bottom = 24.dp)
            ) {
                top.yukonga.miuix.kmp.basic.Card(
                    androidx.compose.ui.Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    cornerRadius = 20.dp,
                ) {
                    state.providers.forEach { provider ->
                        top.yukonga.miuix.kmp.basic.BasicComponent(
                            title = provider.summary,
                            startAction = {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(
                                        iconOf(provider)
                                    ),
                                    contentDescription = null,
                                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                        top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface
                                    ),
                                    modifier = androidx.compose.ui.Modifier.size(22.dp),
                                )
                            },
                            endActions = if (provider is ProfileProvider.External) {
                                {
                                    androidx.compose.foundation.Image(
                                        painter = androidx.compose.ui.res.painterResource(
                                            R.drawable.ic_coui_chevron
                                        ),
                                        contentDescription = null,
                                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                            top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurfaceVariantSummary
                                        ),
                                        modifier = androidx.compose.ui.Modifier.size(16.dp),
                                    )
                                }
                            } else null,
                            onClick = {
                                if (provider is ProfileProvider.External) onDetail(provider)
                                else onCreate(provider)
                            },
                        )
                    }
                }
            }
        }
    }
}
