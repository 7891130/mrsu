package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.ui.component.LocalAppBackgroundInfo

/** Blur strength for the frosted standard bar. */
const val FrostedBarBlurRadiusDp = 22f

/** Tint opacity layered over the blurred wallpaper so bar icons/labels stay legible. */
const val FrostedBarTintAlpha = 0.62f

/**
 * Frosted-glass backdrop for the STANDARD (non-floating) navigation bar only.
 *
 * The window layer already paints the wallpaper once (see AppBackground) and exposes the decoded
 * bitmap via [LocalAppBackgroundInfo]. Here we paint that same bitmap a second time *inside the
 * bar*, blur it, then lay a translucent tint on top. That gives a real frosted look without
 * relying on a captured layer backdrop -- the old backdrop approach sampled an empty layer over
 * custom wallpapers and turned the whole bar black, which is why it was removed.
 *
 * When no wallpaper is active there is nothing to blur, so the bar keeps its original opaque
 * [baseColor] and behaves exactly as before.
 *
 * The floating / liquid-glass `FloatingBottomBar` branch does NOT use this component.
 */
@Composable
fun FrostedBarBackground(
    baseColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val appBackground = LocalAppBackgroundInfo.current
    Box(modifier = modifier) {
        if (appBackground != null) {
            Image(
                bitmap = appBackground.bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .matchParentSize()
                    .blur(FrostedBarBlurRadiusDp.dp),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(baseColor.copy(alpha = FrostedBarTintAlpha))
            )
        }
        content()
    }
}
