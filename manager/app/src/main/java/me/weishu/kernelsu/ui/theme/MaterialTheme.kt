package me.weishu.kernelsu.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.webui.MonetColorsProvider

/** Wrap assistant UI that renders inside the Miuix shell with MD3 colors. */
@Composable
fun AiAssistantMaterialTheme(
    uiMode: UiMode = LocalUiMode.current,
    content: @Composable () -> Unit,
) {
    when (uiMode) {
        UiMode.Material -> content()
        UiMode.Miuix -> MaterialExpressivePalette(content)
    }
}

/**
 * Material 3 Expressive colours for pages that stay MD3 inside the Miuix shell
 * (the theme store and source management). Same pipeline as
 * [MaterialKernelSUTheme] so light/dark, AMOLED, key colour and monet follow the
 * manager's appearance settings, without touching the window bars the outer
 * shell already owns.
 */
@Composable
fun MaterialExpressivePalette(
    content: @Composable () -> Unit,
) {
    // Inherit the shell's color scheme instead of rebuilding one. The outer
    // MaterialKernelSUTheme already applies dynamic color, key color, AMOLED,
    // appearance overlays AND the translucent "wallpaper" treatment; generating a
    // fresh opaque scheme here used to make the theme store a flat grey slab that
    // ignored both the user's palette and the custom background image.
    MaterialExpressiveTheme(
        colorScheme = MaterialTheme.colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = Shapes,
        typography = Typography,
        content = content,
    )
}

@Composable
fun MaterialKernelSUTheme(
    appSettings: AppSettings,
    backgroundDim: Float? = null,
    cardDim: Float? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && systemDarkTheme)
    val amoledMode = appSettings.colorMode.isAmoled
    val dynamicColor = appSettings.keyColor == 0

    val colorScheme = rememberKernelSUColorScheme(
        seedColor = if (dynamicColor) Color.Unspecified else Color(appSettings.keyColor),
        isDark = darkTheme,
        isAmoled = amoledMode,
        paletteStyle = appSettings.paletteStyle,
        colorSpec = appSettings.colorSpec,
    )

    LaunchedEffect(darkTheme) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val animatedColorScheme = colorScheme.animateAsState()
    val backgroundAwareScheme = if (backgroundDim == null) {
        animatedColorScheme
    } else {
        // A custom background image is active: turn every page/container color into a
        // translucent black veil so the picture shows through the whole app.
        // Cards / sheets / bottom bars get their own darkness, the page backdrop is painted
        // once by AppBackground.
        val cardAlpha = (cardDim ?: backgroundDim).coerceIn(0f, 0.95f)
        val cardVeil = Color.Black.copy(alpha = cardAlpha)
        val pageOn = if (backgroundDim >= 0.45f) Color.White else animatedColorScheme.onBackground
        val cardOn = if (cardAlpha >= 0.45f) Color.White else animatedColorScheme.onSurface
        animatedColorScheme.copy(
            background = Color.Transparent,
            onBackground = pageOn,
            surface = cardVeil,
            onSurface = cardOn,
            onSurfaceVariant = cardOn.copy(alpha = 0.8f),
            surfaceContainerLowest = Color.Transparent,
            surfaceContainerLow = cardVeil,
            surfaceContainer = Color.Transparent,
            surfaceContainerHigh = cardVeil,
            surfaceContainerHighest = cardVeil,
        )
    }
    // SukiSU Nova appearance layer: explicit color tokens override the generated palette.
    val overlayTokens = appSettings.appearance?.colorsFor(darkTheme)
    val finalColorScheme = remember(backgroundAwareScheme, overlayTokens) {
        backgroundAwareScheme.withAppearance(overlayTokens)
    }

    MaterialExpressiveTheme(
        colorScheme = finalColorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = Shapes,
        typography = Typography,
        content = {
            MonetColorsProvider.UpdateCss(finalColorScheme)
            content()
        }
    )
}
