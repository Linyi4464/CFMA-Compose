package com.github.kr328.clash.design

import androidx.compose.foundation.verticalScroll
import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.github.kr328.clash.core.model.Provider
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.elapsedIntervalString
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.github.kr328.clash.design.ui.CouiTopBarButton
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProvidersDesign(
    context: Context,
    providers: List<Provider>,
) : Design<ProvidersDesign.Request>(context) {
    sealed class Request {
        data class Update(val index: Int, val provider: Provider) : Request()
    }

    data class Row(
        val provider: Provider,
        val updatedAt: Long,
        val updating: Boolean,
    )

    private var rows by mutableStateOf(
        providers.sorted().map { Row(it, it.updatedAt, false) }
    )
    private var now by mutableStateOf(System.currentTimeMillis())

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
                MaterialProvidersScreen(
                    rows = rows,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onUpdate = { row ->
                        requests.trySend(Request.Update(rows.indexOf(row), row.provider))
                    },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixProvidersScreen(
                    rows = rows,
                    onBack = { (context as? Activity)?.onBackPressed() },
                    onUpdate = { row -> requests.trySend(Request.Update(rows.indexOf(row), row.provider)) },
                )
                return@setContent
            }
            ProvidersScreen(
                rows = rows,
                now = now,
                onBack = { (context as? Activity)?.onBackPressed() },
                onUpdateAll = { requestUpdateAll() },
                onUpdate = { index ->
                    val row = rows.getOrNull(index)
                    if (row != null) {
                        rows = rows.toMutableList().also {
                            it[index] = row.copy(updating = true)
                        }
                        requests.trySend(Request.Update(index, row.provider))
                    }
                },
            )
        }
    }

    override val root: View
        get() = content

    fun updateElapsed() {
        now = System.currentTimeMillis()
    }

    suspend fun notifyUpdated(index: Int) {
        withContext(Dispatchers.Main) {
            rows = rows.toMutableList().also {
                if (index in it.indices) it[index] = it[index].copy(updating = false)
            }
        }
    }

    suspend fun notifyChanged(index: Int) {
        withContext(Dispatchers.Main) {
            rows = rows.toMutableList().also {
                if (index in it.indices) {
                    it[index] = it[index].copy(updating = false, updatedAt = System.currentTimeMillis())
                }
            }
        }
    }

    fun requestUpdateAll() {
        val updated = rows.toMutableList()
        updated.forEachIndexed { index, row ->
            if (!row.updating && row.provider.vehicleType != Provider.VehicleType.Inline) {
                updated[index] = row.copy(updating = true)
                requests.trySend(Request.Update(index, row.provider))
            }
        }
        rows = updated
    }
}

@Composable
private fun ProvidersScreen(
    rows: List<ProvidersDesign.Row>,
    now: Long,
    onBack: () -> Unit,
    onUpdateAll: () -> Unit,
    onUpdate: (Int) -> Unit,
) {
    val context = LocalContext.current

    com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
        val colors = CouiPageDefaults.themeColors()
        val backdrop = rememberCouiBackdrop()
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        val behavior =
            com.itos.coui.topappbar.CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(listState)

        Box(
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .nestedScroll(behavior.nestedScrollConnection)
        ) {
        Box(Modifier.fillMaxSize().couiBackdrop(backdrop).background(colors.background)) {
        Column(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = CouiPageDefaults.horizontalMargin,
                    end = CouiPageDefaults.horizontalMargin,
                    top = 110.dp + com.github.kr328.clash.design.ui.couiStatusBarTop(),
                    bottom = 32.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(rows, key = { it.provider.name }) { row ->
                    val index = rows.indexOf(row)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(CouiPageDefaults.shape)
                            .background(colors.card)
                    ) {
                        Item(
                            icon = {
                                Image(
                                    painter = painterResource(
                                        if (row.provider.type == Provider.Type.Proxy)
                                            R.drawable.ic_baseline_apps
                                        else
                                            R.drawable.ic_baseline_dns
                                    ),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.accent),
                                    modifier = Modifier.size(CouiPageDefaults.iconSize),
                                )
                            },
                            summary = {
                                val elapsed = (now - row.updatedAt).coerceAtLeast(0)
                                Text(
                                    text = elapsed.elapsedIntervalString(context),
                                    kind = CouiTextKind.ItemSummary,
                                    color = colors.summary,
                                )
                            },
                            trailing = {
                                if (row.provider.vehicleType != Provider.VehicleType.Inline) {
                                    Box(
                                        Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = !row.updating) { onUpdate(index) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            painter = painterResource(
                                                if (row.updating) R.drawable.ic_baseline_sync
                                                else R.drawable.ic_baseline_sync
                                            ),
                                            contentDescription = context.getString(R.string.update),
                                            colorFilter = ColorFilter.tint(
                                                if (row.updating) colors.summary else colors.accent
                                            ),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            },
                        ) {
                            Text(
                                text = row.provider.name,
                                kind = CouiTextKind.ItemTitle,
                                color = colors.title,
                            )
                        }
                    }
                }
            }
        }
        }

        com.github.kr328.clash.design.ui.CouiLargeTopBarActions(
            backdrop = backdrop,
            scrollBehavior = behavior,
            modifier = Modifier.align(Alignment.TopCenter),
            onBack = onBack,
            title = context.getString(R.string.providers),
        ) {
            CouiTopBarButton(
                icon = R.drawable.ic_baseline_sync,
                onClick = onUpdateAll,
                tint = colors.accent,
            )
        }
    }
}
}

@Composable
private fun MiuixProvidersScreen(
    rows: List<ProvidersDesign.Row>,
    onBack: () -> Unit,
    onUpdate: (ProvidersDesign.Row) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scroll = androidx.compose.foundation.rememberScrollState()

    top.yukonga.miuix.kmp.theme.MiuixTheme(
        controller = com.github.kr328.clash.design.ui.rememberMiuixThemeController(dark)
    ) {
        com.github.kr328.clash.design.ui.MiuixSecondaryPageScaffold(
            title = context.getString(R.string.providers),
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
                    rows.forEach { row ->
                        top.yukonga.miuix.kmp.basic.BasicComponent(
                            title = row.provider.name,
                            summary = if (row.updating) {
                                "更新中…"
                            } else {
                                android.text.format.DateUtils.getRelativeTimeSpanString(
                                    row.updatedAt
                                ).toString()
                            },
                            endActions = {
                                top.yukonga.miuix.kmp.basic.IconButton(
                                    onClick = { onUpdate(row) },
                                    enabled = !row.updating,
                                ) {
                                    androidx.compose.foundation.Image(
                                        painter = androidx.compose.ui.res.painterResource(
                                            R.drawable.ic_baseline_sync
                                        ),
                                        contentDescription = null,
                                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                            top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary
                                        ),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
