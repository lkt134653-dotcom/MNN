package com.example.liquidglass.ui.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/** One tab of [LiquidBottomTabs]. */
data class LiquidTab(
    val label: String,
    val icon: ImageVector
)

/**
 * iOS 26 / 酷安 style liquid-glass bottom bar built on top of
 * [com.kyant.backdrop].
 *
 * Three stacked layers:
 *  1. capsule track — samples the page, vibrancy + blur + lens,
 *  2. icon row — recorded into its own layer so the slider can refract it,
 *  3. slider — samples the combination of page + icons, jellies while dragged.
 *
 * @param backdrop the layer backdrop that owns everything *behind* the bar;
 * the page content must be tagged with `Modifier.layerBackdrop(...)` of the
 * same instance, and the bar must be composed after it.
 */
@Composable
fun LiquidBottomTabs(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<LiquidTab>,
    backdrop: Backdrop,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return

    val capability = rememberGlassCapability()
    val isLightTheme = !isSystemInDarkTheme()
    val accentColor = if (isLightTheme) Color(0xFF0088FF) else Color(0xFF0091FF)
    val containerColor =
        if (isLightTheme) Color(0xFFFAFAFA).copy(alpha = 0.4f)
        else Color(0xFF121212).copy(alpha = 0.4f)

    val tabsBackdrop = rememberLayerBackdrop()
    val sliderBackdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop)

    val tabsCount = tabs.size
    val animationScope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier
            .navigationBarsPadding()
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val trackHeight = 64.dp
        val tabHeight = 56.dp
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - 8.dp.toPx()) / tabsCount
        }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) { 4.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction)) }
            }
        }

        var currentIndex by remember { mutableIntStateOf(selectedIndex) }

        val dampedDragAnimation = remember(animationScope, tabsCount) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = currentIndex.toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 78f / 56f,
                onDragStarted = {},
                onDragStopped = {
                    val nearest = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    currentIndex = nearest
                    animateToValue(nearest.toFloat())
                    animationScope.launch {
                        offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f))
                    }
                },
                onDrag = { _, dragAmount ->
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth).fastCoerceIn(
                            0f,
                            (tabsCount - 1).toFloat()
                        )
                    )
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            )
        }

        // Keep the slider glued to the selection when it changes from outside.
        LaunchedEffect(selectedIndex) {
            snapshotFlow { selectedIndex }.collectLatest { index ->
                if (index != currentIndex) {
                    currentIndex = index
                    dampedDragAnimation.animateToValue(index.toFloat())
                }
            }
        }

        // Dragging past half a tab switches the selection immediately.
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow {
                val nearest = dampedDragAnimation.value.fastRoundToInt()
                    .fastCoerceIn(0, tabsCount - 1)
                nearest
            }.drop(1).collectLatest { index ->
                if (index != currentIndex) {
                    currentIndex = index
                    onTabSelected(index)
                }
            }
        }

        // ---- Layer 1: capsule track -------------------------------------
        Box(
            Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .graphicsLayer { translationX = panelOffset }
                .then(
                    if (capability == GlassCapability.FALLBACK) {
                        Modifier.background(containerColor.copy(alpha = 0.85f), Capsule())
                    } else {
                        Modifier.drawBackdrop(
                            backdrop = backdrop,
                            shape = { Capsule() },
                            effects = {
                                vibrancy()
                                blur(
                                    if (capability == GlassCapability.BLUR_ONLY) 16.dp.toPx()
                                    else 8.dp.toPx()
                                )
                                if (capability.supportsLens) {
                                    lens(24.dp.toPx(), 24.dp.toPx())
                                }
                            },
                            onDrawSurface = { drawRect(containerColor) }
                        )
                    }
                )
        )

        // ---- Layer 2: icon row (also the slider's texture source) --------
        Row(
            Modifier
                .fillMaxWidth()
                .height(tabHeight)
                .padding(horizontal = 4.dp)
                .graphicsLayer { translationX = panelOffset }
                .layerBackdrop(tabsBackdrop)
                .graphicsLayer { colorFilter = ColorFilter.tint(accentColor) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == currentIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = Color.White,
                        modifier = Modifier.alpha(if (selected) 1f else 0.72f)
                    )
                    Text(
                        text = tab.label,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.alpha(if (selected) 1f else 0.72f)
                    )
                }
            }
        }

        // ---- Layer 3: selection slider -----------------------------------
        val progressProvider = { dampedDragAnimation.pressProgress }
        Box(
            Modifier
                .padding(horizontal = 4.dp)
                .height(tabHeight)
                .fillMaxWidth(1f / tabsCount)
                .graphicsLayer {
                    translationX = dampedDragAnimation.value * tabWidth + panelOffset
                }
                .then(dampedDragAnimation.modifier)
                .then(
                    if (capability == GlassCapability.FALLBACK) {
                        Modifier
                            .padding(6.dp)
                            .background(Color.White.copy(alpha = 0.12f), Capsule())
                    } else {
                        Modifier.drawBackdrop(
                            backdrop = sliderBackdrop,
                            shape = { Capsule() },
                            effects = {
                                val progress = progressProvider()
                                if (capability.supportsLens) {
                                    lens(
                                        refractionHeight = 10.dp.toPx() * progress,
                                        refractionAmount = 14.dp.toPx() * progress,
                                        chromaticAberration = true
                                    )
                                }
                            },
                            highlight = {
                                Highlight.Default.copy(alpha = progressProvider())
                            },
                            shadow = {
                                Shadow(alpha = progressProvider())
                            },
                            innerShadow = {
                                InnerShadow(
                                    radius = 8.dp * progressProvider(),
                                    alpha = progressProvider()
                                )
                            },
                            layerBlock = {
                                scaleX = dampedDragAnimation.scaleX
                                scaleY = dampedDragAnimation.scaleY
                                val velocity = dampedDragAnimation.velocity / 10f
                                scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                                scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                            },
                            onDrawSurface = {
                                val progress = progressProvider()
                                drawRect(
                                    if (isLightTheme) Color.Black.copy(alpha = 0.1f)
                                    else Color.White.copy(alpha = 0.1f),
                                    alpha = 1f - progress
                                )
                                drawRect(Color.Black.copy(alpha = 0.03f * progress))
                            }
                        )
                    }
                )
        )
    }
}
