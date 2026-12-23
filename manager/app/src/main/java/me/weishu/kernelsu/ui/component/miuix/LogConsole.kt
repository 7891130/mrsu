package me.weishu.kernelsu.ui.component.miuix

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.ui.component.AnimatedLogText
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

@Composable
fun LogConsole(
    text: String,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        AnimatedLogText(
            modifier = Modifier.padding(16.dp),
            text = text,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = colorScheme.onSurfaceContainer,
        )
    }
}
