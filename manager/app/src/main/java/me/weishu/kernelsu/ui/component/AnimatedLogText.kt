package me.weishu.kernelsu.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.delay

/**
 * 日志/输出页面的柔和渐显文本。
 *
 * 整块日志按行拆开，每行从透明缓缓浮现并轻微上浮，形成"从淡到浓"的逐行入场。
 * 动画走 [graphicsLayer]，只改绘制层不改布局：行位置始终固定，所以日志实时追加时
 * 不会因为渐显而上下跳动。
 *
 * 每行只播一次；新行按自身位置做小幅错落，不随总行数累加延迟，日志再长也不会越等越久。
 */
@Composable
fun AnimatedLogText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    fontFamily: FontFamily? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    color: Color = Color.Unspecified,
) {
    val lines = remember(text) { text.lineSequence().toList() }
    val resolvedStyle = if (fontSize != TextUnit.Unspecified) style.copy(fontSize = fontSize) else style
    Column(modifier = modifier) {
        lines.forEachIndexed { index, line ->
            key(index) {
                var started by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(16L + (index % 8) * 10L)
                    started = true
                }
                val alpha by animateFloatAsState(
                    targetValue = if (started) 1f else 0f,
                    animationSpec = tween(
                        durationMillis = 380,
                        easing = FastOutSlowInEasing,
                    ),
                    label = "logLineReveal",
                )
                Text(
                    text = line,
                    style = resolvedStyle,
                    fontFamily = fontFamily,
                    color = color,
                    modifier = Modifier.graphicsLayer {
                        this.alpha = alpha
                        translationY = (1f - alpha) * 5f
                    },
                )
            }
        }
    }
}
