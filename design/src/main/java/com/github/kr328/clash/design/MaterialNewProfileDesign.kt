package com.github.kr328.clash.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.design.model.ProfileProvider
import com.github.kr328.clash.design.ui.MaterialBottomSpacer
import com.github.kr328.clash.design.ui.MaterialGroup
import com.github.kr328.clash.design.ui.MaterialPageScaffold
import com.github.kr328.clash.design.ui.MaterialRowDivider
import com.github.kr328.clash.design.ui.MaterialSection
import com.github.kr328.clash.design.ui.MaterialValueRow
import com.github.kr328.clash.design.ui.isCouiDarkTheme

/** Material You 版本的「新建配置」。 */
@Composable
internal fun MaterialNewProfileScreen(
    state: NewProfileDesign.UiState,
    title: String,
    onBack: () -> Unit,
    onCreate: (ProfileProvider) -> Unit,
    onDetail: (ProfileProvider.External) -> Unit,
) {
    val context = LocalContext.current
    val dark = context.isCouiDarkTheme()

    MaterialPageScaffold(
        title = title,
        dark = dark,
        onBack = onBack,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            MaterialSection(context.getString(R.string.import_))

            MaterialGroup {
                state.providers.forEachIndexed { index, provider ->
                    if (index > 0) MaterialRowDivider()
                    MaterialValueRow(
                        title = provider.summary,
                        onClick = {
                            if (provider is ProfileProvider.External) {
                                onDetail(provider)
                            } else {
                                onCreate(provider)
                            }
                        },
                    )
                }
            }

            MaterialBottomSpacer()
        }
    }
}
