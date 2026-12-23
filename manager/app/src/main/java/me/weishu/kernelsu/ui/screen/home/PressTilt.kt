package me.weishu.kernelsu.ui.screen.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.flow.collect

/**
 * 按压 3D 倾斜状态：按住卡片某个方位，卡片就朝那个方向倾斜，松开弹回。
 * rotationX 由按 pressing 点的纵坐标决定，rotationY 由横坐标决定。
 */
internal data class PressTilt(
    val rotationX: Float,
    val rotationY: Float,
    val scale: Float,
    val pressed: Boolean,
)

/**
 * 收集 interactionSource 的按压坐标，换算成平滑的 3D 旋转。
 * @param size 卡片像素尺寸，用于把按压坐标归一化到 [-1, 1]。
 * @param maxTiltDeg 最大倾斜角度。
 * @param pressedScale 按下时的缩放。
 */
@Composable
internal fun rememberPressTilt(
    interactionSource: MutableInteractionSource,
    size: IntSize,
    maxTiltDeg: Float = 9f,
    pressedScale: Float = 0.97f,
): PressTilt {
    // 按压点：Press 事件带坐标，Release/Cancel 归零。
    val pressOffset by produceState<Offset?>(initialValue = null, interactionSource) {
        interactionSource.interactions.collect { interaction ->
            value = when (interaction) {
                is PressInteraction.Press -> interaction.pressPosition
                else -> null
            }
        }
    }

    val active = pressOffset
    val nx: Float
    val ny: Float
    if (active != null && size.width > 0 && size.height > 0) {
        nx = ((active.x / size.width) - 0.5f) * 2f   // 左 -1 → 右 +1
        ny = ((active.y / size.height) - 0.5f) * 2f  // 上 -1 → 下 +1
    } else {
        nx = 0f
        ny = 0f
    }

    // 按右侧 → 右侧下沉；按底部 → 底部下沉。
    // Compose 中 rotationX 正值是顶部向屏幕内倾、rotationY 正值是左侧向屏幕内倾，
    // 故按底部(ny>0)要负值、按右侧(nx>0)要正值。
    val targetRotX = -ny * maxTiltDeg
    val targetRotY = nx * maxTiltDeg
    val animSpec = spring<Float>(
        stiffness = Spring.StiffnessLow,
        dampingRatio = Spring.DampingRatioMediumBouncy,
    )
    val rotX by animateFloatAsState(targetRotX, animSpec, label = "pressTiltX")
    val rotY by animateFloatAsState(targetRotY, animSpec, label = "pressTiltY")
    val scale by animateFloatAsState(
        if (active != null) pressedScale else 1f,
        animSpec,
        label = "pressTiltScale",
    )
    return PressTilt(rotX, rotY, scale, active != null)
}

/**
 * 观察卡片按压状态，但只在 Initial pass 读取事件、不消费指针，因此不会干扰卡片自身的
 * clickable / ripple / 倾斜反馈。
 *
 * 卡片上的背景图是画在内容层里的独立 Box，用这个 modifier 拿到 pressed 后就能让图片
 * 在按动时也做缩放动画，而不是像贴在背景上一样纹丝不动。
 */
internal fun Modifier.observeCardPress(onPressedChange: (Boolean) -> Unit): Modifier =
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                onPressedChange(event.changes.any { it.pressed })
            }
        }
    }
