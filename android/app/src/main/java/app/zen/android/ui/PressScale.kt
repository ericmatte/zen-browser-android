package app.zen.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Shrinks the element a little while it is pressed and springs it back on
 * release. It only watches the touch, so the element's own tap, hold and
 * slide handling keep working. Even a quick tap plays the full dip.
 */
fun Modifier.pressScale(pressed: Float = 0.82f, interactions: MutableInteractionSource? = null): Modifier = composed {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }.pointerInput(interactions) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val press = PressInteraction.Press(down.position)
            interactions?.tryEmit(press)
            val dip = scope.launch { scale.animateTo(pressed, spring(stiffness = 1400f)) }
            try {
                waitForUpOrCancellation(PointerEventPass.Initial)
            } finally {
                interactions?.tryEmit(PressInteraction.Release(press))
            }
            scope.launch {
                dip.join()
                scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 700f))
            }
        }
    }
}

/** Radius of the ripple under every button of the bar. */
val BarRippleRadius = 21.dp

/**
 * How every button of the bar answers a touch: it dips and a round ripple grows
 * under it for as long as it is held. It only watches the touch, so it fits
 * plain taps as well as the hold-and-slide buttons.
 */
fun Modifier.barPress(): Modifier = composed {
    val interactions = remember { MutableInteractionSource() }
    pressScale(interactions = interactions)
        .indication(interactions, ripple(bounded = false, radius = BarRippleRadius, color = MaterialTheme.colorScheme.onSurface))
}

/** A plain button of the bar (its tap has no ripple of its own: [barPress] draws it). */
@Composable
fun BarButton(onClick: () -> Unit, width: Dp = 48.dp, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(width, 48.dp)
            .barPress()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
