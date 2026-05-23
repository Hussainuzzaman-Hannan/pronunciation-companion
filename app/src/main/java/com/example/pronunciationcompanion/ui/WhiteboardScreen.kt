package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

// ─── Data ─────────────────────────────────────────────────────────────────────

data class DrawnPath(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhiteboardScreen(navController: NavController) {

    val paths = remember { mutableStateListOf<DrawnPath>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }

    var selectedColor by remember { mutableStateOf(Color.Black) }
    var strokeWidth by remember { mutableStateOf(6f) }
    var showClearDialog by remember { mutableStateOf(false) }

    val penColors = listOf(
        Color.Black,
        Color(0xFFE53935), // Red
        Color(0xFF1E88E5), // Blue
        Color(0xFF43A047), // Green
        Color(0xFFFB8C00), // Orange
        Color(0xFF8E24AA), // Purple
        Color(0xFF00ACC1), // Cyan
        Color(0xFFFFB300), // Amber
        Color.White        // Eraser (white on white board)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Whiteboard ✏️", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Undo
                    IconButton(
                        onClick = { if (paths.isNotEmpty()) paths.removeLast() },
                        enabled = paths.isNotEmpty()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo",
                            tint = if (paths.isNotEmpty()) MaterialTheme.colorScheme.onSurface
                                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                    // Clear
                    IconButton(
                        onClick = { showClearDialog = true },
                        enabled = paths.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Clear",
                            tint = if (paths.isNotEmpty()) Color(0xFFE53935)
                                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // ── Drawing canvas ────────────────────────────────────────────────
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                currentPoints.add(change.position)
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    paths.add(
                                        DrawnPath(
                                            points = currentPoints.toList(),
                                            color = selectedColor,
                                            strokeWidth = strokeWidth
                                        )
                                    )
                                    currentPoints.clear()
                                }
                            },
                            onDragCancel = {
                                currentPoints.clear()
                            }
                        )
                    }
            ) {
                // Draw completed paths
                paths.forEach { drawnPath ->
                    if (drawnPath.points.size >= 2) {
                        val path = Path().apply {
                            moveTo(drawnPath.points.first().x, drawnPath.points.first().y)
                            for (i in 1 until drawnPath.points.size) {
                                val prev = drawnPath.points[i - 1]
                                val curr = drawnPath.points[i]
                                // Smooth curve using quadratic bezier
                                quadraticTo(
                                    prev.x, prev.y,
                                    (prev.x + curr.x) / 2f,
                                    (prev.y + curr.y) / 2f
                                )
                            }
                            lineTo(drawnPath.points.last().x, drawnPath.points.last().y)
                        }
                        drawPath(
                            path = path,
                            color = drawnPath.color,
                            style = Stroke(
                                width = drawnPath.strokeWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    } else if (drawnPath.points.size == 1) {
                        // Single dot
                        drawCircle(
                            color = drawnPath.color,
                            radius = drawnPath.strokeWidth / 2f,
                            center = drawnPath.points.first()
                        )
                    }
                }

                // Draw current in-progress path
                if (currentPoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(currentPoints.first().x, currentPoints.first().y)
                        for (i in 1 until currentPoints.size) {
                            val prev = currentPoints[i - 1]
                            val curr = currentPoints[i]
                            quadraticTo(
                                prev.x, prev.y,
                                (prev.x + curr.x) / 2f,
                                (prev.y + curr.y) / 2f
                            )
                        }
                        lineTo(currentPoints.last().x, currentPoints.last().y)
                    }
                    drawPath(
                        path = path,
                        color = selectedColor,
                        style = Stroke(
                            width = strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // ── Toolbar ───────────────────────────────────────────────────────
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Color picker row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        penColors.forEach { color ->
                            val isSelected = color == selectedColor
                            val displayColor = if (color == Color.White) Color(0xFFBDBDBD) else color
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 36.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(displayColor)
                                    .then(
                                        if (isSelected) Modifier.border(3.dp, Color(0xFF37474F), CircleShape)
                                        else Modifier.border(1.dp, Color(0xFFBDBDBD), CircleShape)
                                    )
                                    .clickable { selectedColor = color },
                                contentAlignment = Alignment.Center
                            ) {
                                if (color == Color.White) {
                                    Text("⌫", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    // Stroke width slider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "✏️",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.width(28.dp)
                        )
                        Slider(
                            value = strokeWidth,
                            onValueChange = { strokeWidth = it },
                            valueRange = 3f..40f,
                            modifier = Modifier.weight(1f)
                        )
                        // Preview dot
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size((strokeWidth / 2f).coerceIn(6f, 24f).dp)
                                .clip(CircleShape)
                                .background(if (selectedColor == Color.White) Color.Gray else selectedColor)
                        )
                    }
                }
            }
        }
    }

    // ── Clear confirmation dialog ─────────────────────────────────────────────
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("সব মুছে দেবো?") },
            text = { Text("Whiteboard-এর সব আঁকাবুকি মুছে যাবে।") },
            confirmButton = {
                TextButton(
                    onClick = {
                        paths.clear()
                        currentPoints.clear()
                        showClearDialog = false
                    }
                ) {
                    Text("হ্যাঁ, মুছে দাও", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("না")
                }
            }
        )
    }
}
