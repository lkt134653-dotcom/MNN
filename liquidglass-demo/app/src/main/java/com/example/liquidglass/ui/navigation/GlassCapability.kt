package com.example.liquidglass.ui.navigation

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * What the device can actually do with the glass layers.
 *
 * The Backdrop library already skips unsupported effects internally, but the
 * bar layout and the fallback surface look different enough that the decision
 * is made once, here, and shared by all three layers.
 */
enum class GlassCapability {
    /** API 33+: vibrancy + blur + lens (AGSL RuntimeShader). */
    FULL,

    /** API 31–32: RenderEffect blur is available, AGSL is not. */
    BLUR_ONLY,

    /** Below API 31: plain translucent surface, no backdrop sampling. */
    FALLBACK;

    val supportsLens: Boolean get() = this == FULL

    val supportsBlur: Boolean get() = this != FALLBACK
}

@Composable
fun rememberGlassCapability(): GlassCapability = remember {
    when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> GlassCapability.FULL
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> GlassCapability.BLUR_ONLY
        else -> GlassCapability.FALLBACK
    }
}
