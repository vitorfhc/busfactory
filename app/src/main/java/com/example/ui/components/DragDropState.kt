package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

val LocalDragDropState = compositionLocalOf<DragDropState> { error("No DragDropState") }

class DragDropState {
    var isDragging by mutableStateOf(false)
    var dragPosition by mutableStateOf(Offset.Zero)
    var dragItem by mutableStateOf<DragItem?>(null)
    var dropBounds by mutableStateOf(Rect.Zero)
    var onDrop: ((DragItem) -> Unit)? = null
}

sealed class DragItem {
    data class ColorItem(val color: Color) : DragItem()
    data class WindowItem(val type: String) : DragItem()
    data class WheelItem(val type: String) : DragItem()
}

@Composable
fun DragDropProvider(content: @Composable () -> Unit) {
    val state = remember { DragDropState() }
    CompositionLocalProvider(LocalDragDropState provides state) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
            if (state.isDragging && state.dragItem != null) {
                Box(
                    modifier = Modifier.offset { 
                        IntOffset(
                            state.dragPosition.x.toInt() - 100,
                            state.dragPosition.y.toInt() - 100
                        )
                    }
                ) {
                    DragItemPreview(state.dragItem!!)
                }
            }
        }
    }
}

@Composable
fun DragItemPreview(item: DragItem) {
    val size = 80.dp
    when (item) {
        is DragItem.ColorItem -> {
            Box(
                Modifier
                    .size(size)
                    .background(item.color, CircleShape)
            )
        }
        is DragItem.WindowItem -> {
            WindowShape(type = item.type, modifier = Modifier.size(size))
        }
        is DragItem.WheelItem -> {
            WheelShape(type = item.type, modifier = Modifier.size(size))
        }
    }
}

fun Modifier.draggableItem(item: DragItem): Modifier = this.composed {
    val state = LocalDragDropState.current
    var currentPosition by remember { mutableStateOf(Offset.Zero) }

    this
        .onGloballyPositioned { coordinates ->
            currentPosition = coordinates.positionInWindow()
        }
        .pointerInput(item) {
            detectDragGestures(
                onDragStart = { offset ->
                    state.isDragging = true
                    state.dragItem = item
                    state.dragPosition = currentPosition + offset
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    state.dragPosition += dragAmount
                },
                onDragEnd = {
                    if (state.dropBounds.contains(state.dragPosition)) {
                        state.onDrop?.invoke(item)
                    }
                    state.isDragging = false
                    state.dragItem = null
                },
                onDragCancel = {
                    state.isDragging = false
                    state.dragItem = null
                }
            )
        }
}

fun Modifier.dropTarget(onDrop: (DragItem) -> Unit): Modifier = this.composed {
    val state = LocalDragDropState.current
    
    this.onGloballyPositioned { coordinates ->
        val pos = coordinates.positionInWindow()
        val size = coordinates.size
        state.dropBounds = Rect(pos.x, pos.y, pos.x + size.width, pos.y + size.height)
        state.onDrop = onDrop
    }
}
