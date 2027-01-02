package com.tracker.core.designsystem.components

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex

class DragReorderState(
    internal val listState: LazyListState,
    private val onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    private val onDragEnd: () -> Unit
) {
    var draggedKey by mutableStateOf<Any?>(null)
        private set

    var draggedIndex by mutableStateOf<Int?>(null)
        private set

    var desiredCenterInList by mutableFloatStateOf(0f)
        private set

    private var initialCenterInList: Float = 0f
    private var startRootY: Float = 0f

    fun startDrag(key: Any, fallbackIndex: Int, startRootY: Float) {
        val visibleItems = listState.layoutInfo.visibleItemsInfo
        val info = visibleItems.firstOrNull { it.key == key }
            ?: visibleItems.firstOrNull { it.index == fallbackIndex }
            ?: return

        draggedKey = key
        draggedIndex = info.index
        initialCenterInList = info.offset + info.size / 2f
        this.startRootY = startRootY
        desiredCenterInList = initialCenterInList
    }

    fun onDragToRootY(currentRootY: Float) {
        val key = draggedKey ?: return
        val expectedIndex = draggedIndex ?: return

        val fingerDeltaY = currentRootY - startRootY
        desiredCenterInList = initialCenterInList + fingerDeltaY

        val visibleItems = listState.layoutInfo.visibleItemsInfo
        if (visibleItems.isEmpty()) return
        val currentInfo = visibleItems.firstOrNull { it.key == key } ?: return

        // Wait for Compose to finish laying out the previous swap before evaluating another swap.
        if (currentInfo.index != expectedIndex) return

        val minY = visibleItems.first().offset.toFloat()
        val maxY = (visibleItems.last().offset + visibleItems.last().size).toFloat() - 1f
        val probeY = desiredCenterInList.coerceIn(minY, maxY.coerceAtLeast(minY))

        val targetInfo = visibleItems.firstOrNull { item ->
            item.key != key &&
                probeY in item.offset.toFloat()..(item.offset + item.size).toFloat()
        } ?: return

        val fromIndex = currentInfo.index
        val toIndex = targetInfo.index
        val keepTopAnchored = (fromIndex == 0 || toIndex == 0) &&
            listState.firstVisibleItemIndex == 0 &&
            listState.firstVisibleItemScrollOffset == 0

        onMove(fromIndex, toIndex)
        draggedIndex = toIndex

        if (keepTopAnchored) {
            listState.requestScrollToItem(0, 0)
        }
    }

    fun currentTranslationY(itemKey: Any): Float {
        if (draggedKey != itemKey) return 0f
        val currentInfo = listState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == itemKey } ?: return 0f
        val layoutCenter = currentInfo.offset + currentInfo.size / 2f
        return desiredCenterInList - layoutCenter
    }

    fun finishDrag() {
        if (draggedKey != null) {
            draggedKey = null
            draggedIndex = null
            desiredCenterInList = 0f
            initialCenterInList = 0f
            startRootY = 0f
            onDragEnd()
        }
    }
}

@Composable
fun rememberDragReorderState(
    listState: LazyListState,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    onDragEnd: () -> Unit
): DragReorderState {
    val latestOnMove by rememberUpdatedState(onMove)
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)
    return remember(listState) {
        DragReorderState(
            listState = listState,
            onMove = { from, to -> latestOnMove(from, to) },
            onDragEnd = { latestOnDragEnd() }
        )
    }
}

fun Modifier.draggableItemContainer(
    itemKey: Any,
    state: DragReorderState
): Modifier {
    val isDragging = state.draggedKey == itemKey
    return this
        .zIndex(if (isDragging) 1f else 0f)
        .graphicsLayer {
            translationY = if (isDragging) state.currentTranslationY(itemKey) else 0f
            alpha = if (isDragging) 0.92f else 1f
        }
}

fun Modifier.dragHandleGesture(
    itemKey: Any,
    currentIndex: Int,
    state: DragReorderState
): Modifier = composed {
    val latestIndex by rememberUpdatedState(currentIndex)
    val haptic = LocalHapticFeedback.current
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    this
        .onGloballyPositioned { coordinates = it }
        .pointerInput(itemKey, state) {
            detectVerticalDragGestures(
                onDragStart = { startOffset ->
                    val rootY = toRootY(coordinates, startOffset) ?: return@detectVerticalDragGestures
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    state.startDrag(itemKey, latestIndex, rootY)
                },
                onDragEnd = { state.finishDrag() },
                onDragCancel = { state.finishDrag() },
                onVerticalDrag = { change, _ ->
                    change.consume()
                    val rootY = toRootY(coordinates, change.position) ?: return@detectVerticalDragGestures
                    state.onDragToRootY(rootY)
                }
            )
        }
}

fun Modifier.longPressDragGesture(
    itemKey: Any,
    currentIndex: Int,
    state: DragReorderState
): Modifier = composed {
    val latestIndex by rememberUpdatedState(currentIndex)
    val haptic = LocalHapticFeedback.current
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    this
        .onGloballyPositioned { coordinates = it }
        .pointerInput(itemKey, state) {
            detectDragGesturesAfterLongPress(
                onDragStart = { startOffset ->
                    val rootY = toRootY(coordinates, startOffset) ?: return@detectDragGesturesAfterLongPress
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    state.startDrag(itemKey, latestIndex, rootY)
                },
                onDragEnd = { state.finishDrag() },
                onDragCancel = { state.finishDrag() },
                onDrag = { change, _ ->
                    change.consume()
                    val rootY = toRootY(coordinates, change.position) ?: return@detectDragGesturesAfterLongPress
                    state.onDragToRootY(rootY)
                }
            )
        }
}

private fun toRootY(coordinates: LayoutCoordinates?, localOffset: Offset): Float? {
    val attached = coordinates?.takeIf { it.isAttached } ?: return null
    return attached.localToRoot(localOffset).y
}
