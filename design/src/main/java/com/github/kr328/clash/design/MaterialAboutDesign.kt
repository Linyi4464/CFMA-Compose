package com.github.kr328.clash.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.kr328.clash.design.ui.MaterialAppTheme
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialRowDivider
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.isCouiDarkTheme

/** Material You 版本的「关于」页（试点）。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialAboutScreen(
    version: String?,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    MaterialAppTheme(dark = dark) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                LargeTopAppBar(
                    title = { Text(context.getString(R.string.about)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(R.drawable.ic_baseline_arrow_back),
                                contentDescription = null,
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AndroidView(
                        factory = { ctx ->
                            android.widget.ImageView(ctx).apply {
                                setImageDrawable(ctx.applicationInfo.loadIcon(ctx.packageManager))
                                val px = (96 * ctx.resources.displayMetrics.density).toInt()
                                layoutParams = android.view.ViewGroup.LayoutParams(px, px)
                                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                            }
                        },
                        modifier = Modifier.size(96.dp),
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = context.getString(R.string.application_name),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineSmall,
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = version?.let { "v$it" } ?: "",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(Modifier.height(8.dp))

                MaterialSection("开源项目")

                MaterialGroup {
                    MaterialLinkRow(
                        title = "CMFA Compose（本项目）",
                        url = "github.com/Linyi4464/CFMA-Compose",
                    ) { onOpenLink("https://github.com/Linyi4464/CFMA-Compose") }
                    MaterialRowDivider()
                    MaterialLinkRow(
                        title = "Clash Meta for Android（上游）",
                        url = "github.com/MetaCubeX/ClashMetaForAndroid",
                    ) { onOpenLink("https://github.com/MetaCubeX/ClashMetaForAndroid") }
                    MaterialRowDivider()
                    MaterialLinkRow(
                        title = "COUI",
                        url = "github.com/ItosEO/COUI-Kit",
                    ) { onOpenLink("https://github.com/ItosEO/COUI-Kit") }
                    MaterialRowDivider()
                    MaterialLinkRow(
                        title = "Miuix",
                        url = "github.com/compose-miuix-ui/miuix",
                    ) { onOpenLink("https://github.com/compose-miuix-ui/miuix") }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = context.getString(R.string.tips_help_plain),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MaterialLinkRow(
    title: String,
    url: String,
    onClick: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(title, fontSize = 15.sp) },
        supportingContent = {
            Text(
                text = url,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            Icon(
                painter = painterResource(R.drawable.ic_coui_chevron),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(onClick = onClick),
    )
}
