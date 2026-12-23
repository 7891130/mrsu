package me.weishu.kernelsu.ui.screen.themestore

import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import me.weishu.kernelsu.ui.theme.LocalBackgroundImagePath
import me.weishu.kernelsu.ui.theme.backgroundAwareColor
import me.weishu.kernelsu.ui.theme.isInDarkTheme

/**
 * Theme-store surfaces now derive from the shell's own color scheme instead of a
 * second, independently generated palette. Cards, the search field and the top bar
 * therefore follow the user's key color / appearance overlay exactly like every
 * other page, and turn translucent when a custom wallpaper is active.
 */
@Composable
internal fun themeStoreCardColor(): Color =
    backgroundAwareColor(MaterialTheme.colorScheme.surfaceContainerLow)

@Composable
internal fun themeStoreSearchColor(): Color =
    backgroundAwareColor(MaterialTheme.colorScheme.surfaceContainerHigh)

@Composable
internal fun themeStoreCardBorderColor(): Color {
    // A hairline border only: the old 0.4f outlineVariant stroke made every card
    // look like a heavy boxed panel next to the rest of the app.
    return if (LocalBackgroundImagePath.current.isNotEmpty()) {
        if (isInDarkTheme()) Color.White.copy(alpha = 0.14f)
        else Color.White.copy(alpha = 0.70f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.12f)
    }
}

@Composable
internal fun themeStoreTopBarIconColors(): IconButtonColors =
    IconButtonDefaults.iconButtonColors(
        containerColor = backgroundAwareColor(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
