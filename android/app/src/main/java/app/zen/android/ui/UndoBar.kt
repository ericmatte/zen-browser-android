package app.zen.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val UNDO_MILLIS = 5_000L

/** "Archived · title  Undo" after a swipe, "Cleared · 4 tabs  Undo" after Clear, "Pinned to Work · title  Undo" after a pin. */
@Composable
fun UndoBar(vm: BrowserViewModel, modifier: Modifier) {
    val closed = vm.undoNotice
    // Kept while the bar slides out, so its text does not vanish before it does.
    var shown by remember { mutableStateOf(closed) }
    if (closed != null) shown = closed
    AnimatedVisibility(
        closed != null,
        // Sits above the address bar instead of covering it.
        modifier = modifier.navigationBarsPadding().padding(start = 12.dp, end = 12.dp, bottom = BarHeight + barBottomMargin() + 12.dp),
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        val notice = shown ?: return@AnimatedVisibility
        val first = notice.tabs.first()
        val drag = remember(notice) { Animatable(Offset.Zero, Offset.VectorConverter) }
        val scope = rememberCoroutineScope()
        var width by remember { mutableIntStateOf(1) }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.inverseSurface,
            shadowElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .onSizeChanged { width = it.width }
                .graphicsLayer {
                    translationX = drag.value.x
                    translationY = drag.value.y
                    alpha = 1f - (maxOf(abs(drag.value.x) / width, drag.value.y / (size.height * 1.5f))).coerceIn(0f, 0.9f)
                }
                .pointerInput(notice) {
                    detectDragGestures(
                        onDrag = { change, amount ->
                            change.consume()
                            scope.launch { drag.snapTo(Offset(drag.value.x + amount.x, (drag.value.y + amount.y).coerceAtLeast(0f))) }
                        },
                        onDragEnd = {
                            scope.launch {
                                val (x, y) = drag.value
                                when {
                                    abs(x) > width * 0.3f -> drag.animateTo(Offset(sign(x) * width * 1.2f, y), tween(180))
                                    y > size.height * 0.6f -> drag.animateTo(Offset(x, size.height * 2.5f), tween(180))
                                    else -> {
                                        drag.animateTo(Offset.Zero, spring(dampingRatio = 0.8f))
                                        return@launch
                                    }
                                }
                                vm.dismissUndo()
                            }
                        },
                    )
                },
        ) {
            Row(Modifier.padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Favicon(first.url, first.icon, 18.dp)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(notice.action, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (notice.tabs.size == 1) first.title.ifBlank { first.url } else "${notice.tabs.size} tabs",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(onClick = vm::undo) {
                    Text("Undo", color = MaterialTheme.colorScheme.inversePrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    LaunchedEffect(closed) {
        if (closed == null) return@LaunchedEffect
        delay(UNDO_MILLIS)
        vm.dismissUndo()
    }
}
