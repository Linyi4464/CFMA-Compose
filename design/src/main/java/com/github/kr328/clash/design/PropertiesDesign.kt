package com.github.kr328.clash.design

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.kr328.clash.core.model.FetchStatus
import com.github.kr328.clash.design.ui.isCouiDarkTheme
import com.github.kr328.clash.design.util.Validator
import com.github.kr328.clash.design.util.ValidatorAcceptAll
import com.github.kr328.clash.design.util.ValidatorAgeSecretKey
import com.github.kr328.clash.design.util.ValidatorAutoUpdateInterval
import com.github.kr328.clash.design.util.ValidatorHttpUrl
import com.github.kr328.clash.design.util.ValidatorNotBlank
import com.github.kr328.clash.service.model.Profile
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.dialog.InputDialog
import com.github.kr328.clash.design.ui.CouiTopBarActions
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/** 配置导入/编辑表单，Compose + COUI 实现，对外 API 与原 View 版本保持一致。 */
class PropertiesDesign(context: Context) : Design<PropertiesDesign.Request>(context) {
    private fun emptyProfile() = Profile(
        uuid = java.util.UUID.randomUUID(),
        name = "",
        type = Profile.Type.Url,
        source = "",
        active = false,
        interval = 0,
        upload = 0,
        download = 0,
        total = 0,
        expire = 0,
        updatedAt = 0,
        imported = false,
        pending = false,
        ageSecretKey = null,
    )

    sealed class Request {
        object Commit : Request()
        object BrowseFiles : Request()
    }

    private data class EditRequest(
        val title: String,
        val hint: String,
        val errorText: String,
        val initial: String,
        val validator: Validator,
        val apply: (String) -> Unit,
    )

    private data class State(
        val profile: Profile,
        val processing: Boolean = false,
        val progressText: String? = null,
    )

    private val state: MutableState<State> = mutableStateOf(State(profile = emptyProfile()))

    private var editRequest: MutableState<EditRequest?> = mutableStateOf(null)
    private var exitPrompt: MutableState<Boolean> = mutableStateOf(false)
    private var exitContinuation: ((Boolean) -> Unit)? = null

    var profile: Profile
        get() = state.value.profile
        set(value) {
            state.value = state.value.copy(profile = value)
        }

    val progressing: Boolean
        get() = state.value.processing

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
                MaterialPropertiesScreen(
                    profile = state.value.profile,
                    processing = state.value.processing,
                    progressText = state.value.progressText,
                    editRequest = editRequest.value?.let { request ->
                        MaterialEditRequest(
                            title = request.title,
                            hint = request.hint,
                            errorText = request.errorText,
                            initial = request.initial,
                            validator = request.validator,
                            apply = request.apply,
                        )
                    },
                    exitPrompt = exitPrompt.value,
                    onBack = { (context as? android.app.Activity)?.onBackPressed() },
                    onCommit = { requestCommit() },
                    onBrowse = { requestBrowseFiles() },
                    onEditName = { inputName() },
                    onEditUrl = { inputUrl() },
                    onEditInterval = { inputInterval() },
                    onEditAgeKey = { inputAgeSecretKey() },
                    onEditApply = { request, value ->
                        request.apply(value)
                        editRequest.value = null
                    },
                    onEditDismiss = { editRequest.value = null },
                    onExitAnswer = { answer ->
                        exitPrompt.value = false
                        exitContinuation?.invoke(answer)
                        exitContinuation = null
                    },
                )
                return@setContent
            }
            if (com.github.kr328.clash.design.ui.currentIsMiuix(context)
            ) {
                MiuixPropertiesScreen(
                    profile = state.value.profile,
                    processing = state.value.processing,
                    progressText = state.value.progressText,
                    editRequest = editRequest.value?.let { request ->
                        MiuixEditRequest(
                            title = request.title,
                            hint = request.hint,
                            errorText = request.errorText,
                            initial = request.initial,
                            validator = request.validator,
                            apply = request.apply,
                        )
                    },
                    exitPrompt = exitPrompt.value,
                    onBack = { (context as? android.app.Activity)?.onBackPressed() },
                    onCommit = { requestCommit() },
                    onBrowse = { requestBrowseFiles() },
                    onEditName = { inputName() },
                    onEditUrl = { inputUrl() },
                    onEditInterval = { inputInterval() },
                    onEditAgeKey = { inputAgeSecretKey() },
                    onEditApply = { request, value ->
                        request.apply(value)
                        editRequest.value = null
                    },
                    onEditDismiss = { editRequest.value = null },
                    onExitAnswer = { answer ->
                        exitPrompt.value = false
                        exitContinuation?.invoke(answer)
                        exitContinuation = null
                    },
                )
                return@setContent
            }
            FormScreen(
                state = state.value,
                editRequest = editRequest.value,
                exitPrompt = exitPrompt.value,
                onEditDismiss = { editRequest.value = null },
                onEditApply = { request, value ->
                    request.apply(value)
                    editRequest.value = null
                },
                onExitAnswer = { answer ->
                    exitPrompt.value = false
                    exitContinuation?.invoke(answer)
                    exitContinuation = null
                },
                onCommit = { requestCommit() },
                onBrowse = { requestBrowseFiles() },
                onEditName = { inputName() },
                onEditUrl = { inputUrl() },
                onEditInterval = { inputInterval() },
                onEditAgeKey = { inputAgeSecretKey() },
                onBack = { (context as? android.app.Activity)?.onBackPressed() },
            )
        }
    }

    override val root: View
        get() = content

    suspend fun withProcessing(executeTask: suspend (suspend (FetchStatus) -> Unit) -> Unit) {
        state.value = state.value.copy(processing = true, progressText = context.getString(R.string.initializing))
        try {
            withContext(Dispatchers.Main) {
                executeTask { status ->
                    state.value = state.value.copy(progressText = progressTextOf(status))
                }
            }
        } finally {
            state.value = state.value.copy(processing = false, progressText = null)
        }
    }

    private fun progressTextOf(status: FetchStatus): String = when (status.action) {
        FetchStatus.Action.FetchConfiguration ->
            context.getString(R.string.format_fetching_configuration, status.args[0])
        FetchStatus.Action.FetchProviders ->
            context.getString(R.string.format_fetching_provider, status.args[0])
        FetchStatus.Action.SubscriptionInfo -> context.getString(R.string.initializing)
        FetchStatus.Action.Verifying -> context.getString(R.string.verifying)
    }

    suspend fun requestExitWithoutSaving(): Boolean {
        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation ->
                exitContinuation = { answer ->
                    if (continuation.isActive) continuation.resume(answer)
                }
                exitPrompt.value = true
                continuation.invokeOnCancellation { exitContinuation = null }
            }
        }
    }

    fun inputName() {
        editRequest.value = EditRequest(
            title = context.getString(R.string.name),
            hint = context.getString(R.string.properties),
            errorText = context.getString(R.string.should_not_be_blank),
            initial = profile.name,
            validator = ValidatorNotBlank,
        ) { profile = profile.copy(name = it) }
    }

    fun inputUrl() {
        if (profile.type == Profile.Type.External) return

        editRequest.value = EditRequest(
            title = context.getString(R.string.url),
            hint = context.getString(R.string.profile_url),
            errorText = context.getString(R.string.accept_http_content),
            initial = profile.source,
            validator = ValidatorHttpUrl,
        ) { profile = profile.copy(source = it) }
    }

    fun inputAgeSecretKey() {
        editRequest.value = EditRequest(
            title = context.getString(R.string.age_secret_key),
            hint = context.getString(R.string.age_secret_key_hint),
            errorText = context.getString(R.string.age_secret_key_error),
            initial = profile.ageSecretKey ?: "",
            validator = ValidatorAgeSecretKey,
        ) { profile = profile.copy(ageSecretKey = it.ifBlank { null }) }
    }

    fun inputInterval() {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(profile.interval)

        editRequest.value = EditRequest(
            title = context.getString(R.string.auto_update),
            hint = context.getString(R.string.auto_update_minutes),
            errorText = context.getString(R.string.at_least_15_minutes),
            initial = if (minutes == 0L) "" else minutes.toString(),
            validator = ValidatorAutoUpdateInterval,
        ) {
            profile = profile.copy(interval = TimeUnit.MINUTES.toMillis(it.toLongOrNull() ?: 0))
        }
    }

    fun requestCommit() {
        requests.trySend(Request.Commit)
    }

    fun requestBrowseFiles() {
        requests.trySend(Request.BrowseFiles)
    }

    @Composable
    private fun FormScreen(
        state: State,
        editRequest: EditRequest?,
        exitPrompt: Boolean,
        onEditDismiss: () -> Unit,
        onEditApply: (EditRequest, String) -> Unit,
        onExitAnswer: (Boolean) -> Unit,
        onCommit: () -> Unit,
        onBrowse: () -> Unit,
        onEditName: () -> Unit,
        onEditUrl: () -> Unit,
        onEditInterval: () -> Unit,
        onEditAgeKey: () -> Unit,
        onBack: () -> Unit,
    ) {
        val context = LocalContext.current

        com.github.kr328.clash.design.ui.CouiAppRoot(dark = context.isCouiDarkTheme()) {
            val colors = CouiPageDefaults.themeColors()
            val profile = state.profile
            val backdrop = com.itos.coui.backdrop.rememberCouiBackdrop()

            Box(Modifier.fillMaxSize().background(colors.background)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .couiBackdrop(backdrop)
                        .background(colors.background)
                ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 32.dp)
                ) {
                    Spacer(Modifier.height(56.dp + com.github.kr328.clash.design.ui.couiStatusBarTop()))

                    Group {
                        FormRow(
                            context.getString(R.string.name),
                            profile.name.ifBlank { "—" },
                            R.drawable.ic_baseline_edit,
                            onEditName,
                        )

                        Divider()

                        if (profile.type != Profile.Type.External) {
                            FormRow(
                                context.getString(R.string.url),
                                profile.source.ifBlank { "—" },
                                R.drawable.ic_baseline_cloud_download,
                                onEditUrl,
                            )
                            Divider()
                        }

                        if (profile.type == Profile.Type.Url) {
                            val minutes = TimeUnit.MILLISECONDS.toMinutes(profile.interval)
                            FormRow(
                                context.getString(R.string.auto_update),
                                if (minutes == 0L) context.getString(R.string.disabled)
                                else context.getString(R.string.format_minutes, minutes),
                                R.drawable.ic_baseline_sync,
                                onEditInterval,
                            )
                            Divider()
                        }

                        FormRow(
                            context.getString(R.string.age_secret_key),
                            if (profile.ageSecretKey.isNullOrBlank()) "—" else "••••",
                            R.drawable.ic_baseline_key,
                            onEditAgeKey,
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    val commitSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    val commitPress = com.itos.coui.motion.rememberCouiPressMotion()

                    Row(
                        Modifier
                            .padding(horizontal = CouiPageDefaults.horizontalMargin)
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(CouiPageDefaults.shape)
                            .background(colors.accent)
                            .graphicsLayer {
                                scaleX = 1f + (commitPress.scale.value - 1f) * 2.2f
                                scaleY = 1f + (commitPress.scale.value - 1f) * 2.2f
                            }
                            .couiPressMotion(commitPress, true)
                            .couiButtonFeedback(
                                dark = CouiTheme.isDark,
                                interactionSource = commitSource,
                            )
                            .clickable(
                                interactionSource = commitSource,
                                indication = null,
                                role = androidx.compose.ui.semantics.Role.Button,
                                onClick = onCommit,
                            )
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        BasicText(
                            text = context.getString(R.string.ok),
                            style = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = androidx.compose.ui.graphics.Color.White,
                            ),
                        )
                    }

                    if (profile.type == Profile.Type.File) {
                        Spacer(Modifier.height(12.dp))

                        Group {
                            Item(
                                icon = {
                                    Image(
                                        painter = painterResource(R.drawable.ic_baseline_attach_file),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.accent),
                                        modifier = Modifier.size(CouiPageDefaults.iconSize),
                                    )
                                },
                                trailing = {
                                    Image(
                                        painter = painterResource(R.drawable.ic_coui_chevron),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                onClick = onBrowse,
                            ) {
                                Text(
                                    text = context.getString(R.string.browse_file),
                                    kind = CouiTextKind.ItemTitle,
                                    color = colors.title,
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
                            text = context.getString(R.string.properties),
                            style = TextStyle(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.title,
                            ),
                        )
                    },
                ) { }

                com.itos.coui.dialog.LoadingDialog(
                    visible = state.processing,
                    message = state.progressText ?: context.getString(R.string.initializing),
                    dark = context.isCouiDarkTheme(),
                )
            }

            editRequest?.let { request ->
                EditDialog(request, onEditDismiss, onEditApply)
            }

            if (exitPrompt) {
                CouiDialog(
                    onDismissRequest = { onExitAnswer(false) },
                    confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.ok), { onExitAnswer(true) }),
                    dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(context.getString(R.string.cancel), { onExitAnswer(false) }),
                    title = context.getString(R.string.exit_without_save),
                    message = context.getString(R.string.exit_without_save_warning),
                )
            }
        }
    }

    @Composable
    private fun EditDialog(
        request: EditRequest,
        onDismiss: () -> Unit,
        onApply: (EditRequest, String) -> Unit,
    ) {
        val context = LocalContext.current
        var value by remember(request) { mutableStateOf(TextFieldValue(request.initial)) }
        var error by remember(request) { mutableStateOf<String?>(null) }

        InputDialog(
            value = value,
            onValueChange = {
                value = it
                error = null
            },
            onDismissRequest = onDismiss,
            confirmAction = com.github.kr328.clash.design.ui.couiPrimaryAction(context.getString(R.string.ok), {
                if (request.validator(value.text)) {
                    onApply(request, value.text)
                } else {
                    error = request.errorText
                }
            }),
            clearContentDescription = context.getString(R.string.clear),
            title = request.title,
            placeholder = request.hint,
            message = error,
            counter = null,
            dismissAction = com.github.kr328.clash.design.ui.couiSecondaryAction(context.getString(R.string.cancel), onDismiss),
            material = com.itos.coui.dialog.CouiDialogDefaults.material(com.itos.coui.theme.CouiTheme.isDark),
            backdrop = com.itos.coui.backdrop.rememberCouiBackdrop(),
        )
    }

    @Composable
    private fun FormRow(title: String, value: String, icon: Int, onClick: () -> Unit) {
        val colors = CouiPageDefaults.themeColors()

        Item(
            icon = {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.accent),
                    modifier = Modifier.size(CouiPageDefaults.iconSize),
                )
            },
            trailing = {
                Image(
                    painter = painterResource(R.drawable.ic_coui_chevron),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.summary.copy(alpha = 0.7f)),
                    modifier = Modifier.size(18.dp),
                )
            },
            onClick = onClick,
        ) {
            Column {
                Text(text = title, kind = CouiTextKind.ItemTitle, color = colors.title)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = value,
                    kind = CouiTextKind.ItemSummary,
                    color = colors.summary,
                )
            }
        }
    }
}