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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex

class DragReorderState(
    private val listState: LazyListState,
    private val onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    private val onDragEnd: () -> Unit
) {
    var draggedKey by mutableStateOf<Any?>(null)
        private set

    var draggedIndex by mutableStateOf<Int?>(null)
        private set

    var draggedOffsetY by mutableFloatStateOf(0f)
        private set

    fun startDrag(key: Any, index: Int) {
        draggedKey = key
        draggedIndex = index
        draggedOffsetY = 0f
    }

    fun onDrag(deltaY: Float) {
        val currentIndex = draggedIndex ?: return
        draggedOffsetY += deltaY

        val visibleItems = listState.layoutInfo.visibleItemsInfo
        val currentInfo = visibleItems.firstOrNull { it.index == currentIndex } ?: return
        val draggedCenter = currentInfo.offset + currentInfo.size / 2f + draggedOffsetY

        val targetInfo = visibleItems.firstOrNull { item ->
            item.index != currentIndex &&
                draggedCenter in item.offset.toFloat()..(item.offset + item.size).toFloat()
        }

        if (targetInfo != null) {
            val offsetDiff = targetInfo.offset - currentInfo.offset
            onMove(currentIndex, targetInfo.index)
            draggedIndex = targetInfo.index
            draggedOffsetY -= offsetDiff
        }
    }

    fun finishDrag() {
        if (draggedKey != null) {
            draggedKey = null
            draggedIndex = null
            draggedOffsetY = 0f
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
            translationY = if (isDragging) state.draggedOffsetY else 0f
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
    this.pointerInput(itemKey, state) {
        detectVerticalDragGestures(
            onDragStart = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                state.startDrag(itemKey, latestIndex)
            },
            onDragEnd = { state.finishDrag() },
            onDragCancel = { state.finishDrag() },
            onVerticalDrag = { change, dragAmount ->
                change.consume()
                state.onDrag(dragAmount)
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
    this.pointerInput(itemKey, state) {
        detectDragGesturesAfterLongPress(
            onDragStart = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                state.startDrag(itemKey, latestIndex)
            },
            onDragEnd = { state.finishDrag() },
            onDragCancel = { state.finishDrag() },
            onDrag = { change, dragAmount ->
                change.consume()
                state.onDrag(dragAmount.y)
            }
        )
    }
}
