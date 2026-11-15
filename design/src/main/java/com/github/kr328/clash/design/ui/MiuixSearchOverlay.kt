package com.github.kr328.clash.design.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.Close
import top.yukonga.miuix.kmp.icon.basic.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

private const val SEARCH_TOP_BAR_BLUR_RADIUS = 50f

/** 官方 demo 的搜索模式缓动（把一秒的弹簧映射到 400ms）。 */
private val SearchModeEasing: Easing = run {
    val omega = 2.0 * PI / 0.75f
    val stiffness = (omega * omega).toFloat()
    val damping = (0.98f * 2.0 * omega).toFloat()
    val decay = -damping / 2f
    val frequency = sqrt(-(damping.toDouble() * damping - stiffness.toDouble() * 4)).toFloat() / 2f
    val sineCoefficient = decay / frequency
    Easing { fraction ->
        (
            1.0 + exp((decay * fraction).toDouble()) *
                (-cos((frequency * fraction).toDouble()) + sineCoefficient * sin((frequency * fraction).toDouble()))
            ).toFloat()
    }
}

/**
 * miuix 搜索模式：整页淡出后，顶部胶囊输入框展开、取消按钮从右侧滑入。
 * 入口动画与官方 Glass 组件示例一致（400ms 弹簧缓动）。
 */
@Composable
fun MiuixSearchOverlay(
    expanded: Boolean,
    label: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(String) -> Unit = {},
) {
    val transition = updateTransition(expanded, label = "miuixSearch")
    val progress = transition.animateFloat(
        transitionSpec = { tween(400, easing = SearchModeEasing) },
        label = "miuixSearchGeometry",
    ) { if (it) 1f else 0f }
    val cancelAlpha = transition.animateFloat(
        transitionSpec = {
            tween(150, delayMillis = if (targetState) 100 else 0, easing = LinearEasing)
        },
        label = "miuixSearchCancel",
    ) { if (it) 1f else 0f }

    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val direction = LocalLayoutDirection.current
    val density = LocalDensity.current
    val statusBarHeight = WindowInsets.statusBars.getTop(density)
    val active = expanded || transition.currentState || transition.isRunning

    LaunchedEffect(expanded) {
        query = ""
        if (expanded) {
            focusRequester.requestFocus()
            keyboard?.show()
        } else if (active) {
            focusManager.clearFocus()
            keyboard?.hide()
        }
    }
    if (!active) return

    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = expanded,
        onBackCompleted = onDismiss,
    )

    val colors = MiuixTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent {
                if (it.key == Key.Escape && it.type == KeyEventType.KeyUp) {
                    onDismiss()
                    true
                } else {
                    false
                }
            },
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(interactionSource = null, indication = null) { keyboard?.hide() },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress.value }
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = GlassTopAppBarDefaults.HorizontalPadding,
                        vertical = 4.dp,
                    )
                    .graphicsLayer { translationY = -statusBarHeight * (1f - progress.value) },
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    enabled = expanded,
                    singleLine = true,
                    textStyle = MiuixTheme.textStyles.body1.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { keyboard?.hide() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val endSpace = (54.dp.toPx() * progress.value).toInt()
                            val width = (constraints.maxWidth - endSpace).coerceAtLeast(0)
                            val placeable = measurable.measure(
                                constraints.copy(minWidth = width, maxWidth = width)
                            )
                            layout(constraints.maxWidth, placeable.height) {
                                placeable.placeRelative(0, 0)
                            }
                        }
                        .height(44.dp)
                        .focusRequester(focusRequester),
                    decorationBox = { field ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.surfaceContainerHigh, CircleShape)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = MiuixIcons.Basic.Search,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = colors.disabledOnSurface,
                            )
                            Box(Modifier.weight(1f)) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = label,
                                        color = colors.disabledOnSurface,
                                        style = MiuixTheme.textStyles.body1,
                                    )
                                }
                                field()
                            }
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        query = ""
                                        focusRequester.requestFocus()
                                    },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(
                                        imageVector = MiuixIcons.Basic.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = colors.disabledOnSurface,
                                    )
                                }
                            }
                        }
                    },
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .graphicsLayer {
                            val fraction = progress.value
                            translationX = 66.dp.toPx() * (1f - fraction) *
                                if (direction == LayoutDirection.Ltr) 1f else -1f
                            scaleX = fraction
                            scaleY = fraction
                            alpha = cancelAlpha.value
                            val blur = SEARCH_TOP_BAR_BLUR_RADIUS * (1f - cancelAlpha.value)
                            renderEffect = if (blur > 0.5f) {
                                BlurEffect(blur, blur, TileMode.Decal)
                            } else {
                                null
                            }
                        },
                ) {
                    IconButton(
                        onClick = onDismiss,
                        enabled = expanded,
                        modifier = Modifier
                            .size(44.dp)
                            .background(colors.surfaceContainerHigh, CircleShape),
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Basic.Close,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = colors.onSurface,
                        )
                    }
                }
            }

            content(query)
        }
    }
}

/** 搜索展开时给顶栏用的缩放/模糊过渡（官方示例同款）。 */
@Composable
fun Modifier.miuixSearchBarTransition(expanded: Boolean): Modifier {
    val transition = updateTransition(expanded, label = "miuixSearchBar")
    val scale = transition.animateFloat(
        transitionSpec = { tween(400, easing = SearchModeEasing) },
        label = "miuixSearchBarScale",
    ) { if (it) 0.9f else 1f }
    val blur = transition.animateFloat(
        transitionSpec = {
            tween(if (targetState) 150 else 120, easing = CubicBezierEasing(0.26f, 0f, 0.6f, 0.2f))
        },
        label = "miuixSearchBarBlur",
    ) { if (it) SEARCH_TOP_BAR_BLUR_RADIUS else 0f }

    return this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        val currentBlur = blur.value
        renderEffect = if (currentBlur > 0.5f) {
            BlurEffect(currentBlur, currentBlur, TileMode.Decal)
        } else {
            null
        }
    }
}

/** 未使用的占位，保持 abs/ceil 引用（编译期常量折叠）。 */
private val unavailable = abs(0f) + ceil(0f)
