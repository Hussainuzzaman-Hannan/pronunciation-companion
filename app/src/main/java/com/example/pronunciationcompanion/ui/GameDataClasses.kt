package com.example.pronunciationcompanion.ui

import androidx.compose.ui.geometry.Offset

data class DraggableItem(
    val id: Int,
    val text: String,
    var isDropped: Boolean = false,
    var currentOffset: Offset = Offset.Zero
)

data class DropTarget(
    val id: Int,
    var expectedText: String = "",
    var isOccupied: Boolean = false,
    var occupiedBy: DraggableItem? = null,
    var bounds: Rect = Rect(Offset.Zero, Offset.Zero)
)

data class Rect(val topLeft: Offset, val bottomRight: Offset) {
    fun contains(point: Offset): Boolean {
        return point.x >= topLeft.x && point.x <= bottomRight.x &&
                point.y >= topLeft.y && point.y <= bottomRight.y
    }
}